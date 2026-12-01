package com.k34.toolbox.core.backup

import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.K34ToolboxDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.sql.DriverManager
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/// Copias de seguridad .zip: BD + carpeta attachments/ + manifest.json.
///
/// Restaurar sigue este orden, y no toca nada del usuario hasta el paso 3:
///  1. Extrae el .zip en una carpeta temporal, rechazando cualquier entrada
///     que salga de ella (zip-slip).
///  2. Valida manifest.json y la BD extraída: el user_version real tiene que
///     coincidir con el manifest y no puede ser posterior al de esta app.
///  3. Cierra la BD, guarda la BD y los adjuntos actuales como
///     <nombre>.<timestamp>.bak, y coloca los nuevos. Si algo falla, devuelve
///     los .bak a su sitio. Los .bak se conservan como red de seguridad.
///  4. Reabre la BD (Database.reopen migra si la copia es de un esquema anterior).
actual class BackupManager(
    private val database: Database,
    private val dataFolderPath: String,
    private val dbFilePath: String,
    private val appVersion: String,
    private val currentSchemaVersion: Long = K34ToolboxDatabase.Schema.version,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val dbEntryName get() = File(dbFilePath).name

    actual suspend fun createBackup(destinationPath: String): Unit = withContext(Dispatchers.IO) {
        val destination = File(destinationPath)
        val snapshot = File(dataFolderPath, "backup-snapshot-${now()}.db")
        val partial = File(destination.absoluteFile.parentFile, destination.name + ".part")
        try {
            destination.absoluteFile.parentFile?.mkdirs()
            // VACUUM INTO produce una copia consistente aunque la app esté
            // escribiendo, a diferencia de copiar el archivo .db en bruto.
            database.sqlDriver.execute(null, "VACUUM INTO ?", 1) { bindString(0, snapshot.absolutePath) }
            val liveVersion = readLiveUserVersion()
            writeUserVersion(snapshot, liveVersion)

            val manifest = BackupManifest(
                appVersion = appVersion,
                schemaVersion = liveVersion.toInt(),
                createdAt = java.time.Instant.ofEpochMilli(now()).toString(),
            )

            ZipOutputStream(partial.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(dbEntryName))
                snapshot.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()

                val attachments = File(dataFolderPath, ATTACHMENTS_DIR)
                if (attachments.isDirectory) addFolderToZip(attachments, zip, ATTACHMENTS_DIR)

                zip.putNextEntry(ZipEntry(MANIFEST_NAME))
                zip.write(json.encodeToString(BackupManifest.serializer(), manifest).toByteArray())
                zip.closeEntry()
            }
            Files.move(partial.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } catch (e: BackupException) {
            throw e
        } catch (e: Exception) {
            throw BackupException(BackupFailure.CREATE_FAILED, e)
        } finally {
            snapshot.delete()
            partial.delete()
        }
    }

    actual suspend fun restoreBackup(zipPath: String): Unit = withContext(Dispatchers.IO) {
        val zipFile = File(zipPath)
        if (!zipFile.isFile) throw BackupException(BackupFailure.INVALID_BACKUP)

        val timestamp = now()
        val tempDir = File(dataFolderPath, "temp-restore-$timestamp")
        tempDir.mkdirs()
        try {
            extractSafely(zipFile, tempDir)

            val manifest = readManifest(File(tempDir, MANIFEST_NAME))
            val restoredDb = File(tempDir, dbEntryName)
            if (!restoredDb.isFile) throw BackupException(BackupFailure.INVALID_BACKUP)

            val dbVersion = try {
                readUserVersion(restoredDb)
            } catch (e: Exception) {
                throw BackupException(BackupFailure.INVALID_BACKUP, e)
            }
            if (dbVersion > currentSchemaVersion || manifest.schemaVersion > currentSchemaVersion) {
                throw BackupException(BackupFailure.NEWER_SCHEMA)
            }
            if (dbVersion < 1 || dbVersion != manifest.schemaVersion.toLong()) {
                throw BackupException(BackupFailure.INVALID_BACKUP)
            }

            swapIn(restoredDb, File(tempDir, ATTACHMENTS_DIR), timestamp)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    /// Extrae [zipFile] en [targetDir]. Normaliza cada ruta y rechaza la copia
    /// entera si alguna entrada queda fuera de [targetDir] (p. ej. "../x").
    private fun extractSafely(zipFile: File, targetDir: File) {
        val base = targetDir.canonicalFile
        try {
            ZipInputStream(zipFile.inputStream()).use { zipIn ->
                var entry = zipIn.nextEntry
                while (entry != null) {
                    val target = File(base, entry.name).canonicalFile
                    if (!target.toPath().startsWith(base.toPath()) || target == base) {
                        throw BackupException(BackupFailure.UNSAFE_ENTRY)
                    }
                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile?.mkdirs()
                        target.outputStream().use { out -> zipIn.copyTo(out) }
                    }
                    zipIn.closeEntry()
                    entry = zipIn.nextEntry
                }
            }
        } catch (e: BackupException) {
            throw e
        } catch (e: Exception) {
            throw BackupException(BackupFailure.INVALID_BACKUP, e)
        }
    }

    private fun readManifest(file: File): BackupManifest {
        if (!file.isFile) throw BackupException(BackupFailure.INVALID_BACKUP)
        val manifest = try {
            json.decodeFromString(BackupManifest.serializer(), file.readText())
        } catch (e: Exception) {
            throw BackupException(BackupFailure.INVALID_BACKUP, e)
        }
        if (manifest.appVersion.isBlank() || manifest.createdAt.isBlank()) {
            throw BackupException(BackupFailure.INVALID_BACKUP)
        }
        return manifest
    }

    private fun swapIn(newDb: File, newAttachments: File, timestamp: Long) {
        val dbFile = File(dbFilePath)
        val attachments = File(dataFolderPath, ATTACHMENTS_DIR)
        val dbBackup = File(dbFile.parentFile, "${dbFile.name}.$timestamp.bak")
        val attachmentsBackup = File(dataFolderPath, "$ATTACHMENTS_DIR.$timestamp.bak")

        database.close()
        var dbReplaced = false
        var attachmentsMovedAside = false
        try {
            if (dbFile.exists()) {
                Files.copy(dbFile.toPath(), dbBackup.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
            Files.copy(newDb.toPath(), dbFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
            dbReplaced = true

            if (attachments.exists()) {
                Files.move(attachments.toPath(), attachmentsBackup.toPath())
                attachmentsMovedAside = true
            }
            if (newAttachments.isDirectory) {
                Files.move(newAttachments.toPath(), attachments.toPath())
            }
        } catch (e: Exception) {
            if (dbReplaced && dbBackup.exists()) {
                runCatching { Files.copy(dbBackup.toPath(), dbFile.toPath(), StandardCopyOption.REPLACE_EXISTING) }
            }
            if (attachmentsMovedAside) {
                runCatching {
                    attachments.deleteRecursively()
                    Files.move(attachmentsBackup.toPath(), attachments.toPath())
                }
            }
            throw BackupException(BackupFailure.RESTORE_FAILED, e)
        } finally {
            database.reopen()
        }
    }

    private fun readLiveUserVersion(): Long =
        database.sqlDriver.executeQuery(
            identifier = null,
            sql = "PRAGMA user_version",
            mapper = { cursor -> app.cash.sqldelight.db.QueryResult.Value(if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L) },
            parameters = 0,
        ).value

    private fun addFolderToZip(folder: File, zipOut: ZipOutputStream, parentPath: String) {
        folder.listFiles()?.forEach { file ->
            val entryPath = "$parentPath/${file.name}"
            if (file.isDirectory) {
                zipOut.putNextEntry(ZipEntry("$entryPath/"))
                zipOut.closeEntry()
                addFolderToZip(file, zipOut, entryPath)
            } else {
                zipOut.putNextEntry(ZipEntry(entryPath))
                file.inputStream().use { it.copyTo(zipOut) }
                zipOut.closeEntry()
            }
        }
    }

    companion object {
        const val MANIFEST_NAME = "manifest.json"
        const val ATTACHMENTS_DIR = "attachments"

        /// PRAGMA user_version de un archivo .db sin pasar por SQLDelight.
        /// Lanza SQLException si el archivo no es una BD SQLite.
        fun readUserVersion(dbFile: File): Long =
            DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}").use { conn ->
                conn.createStatement().use { st ->
                    st.executeQuery("PRAGMA user_version").use { rs -> if (rs.next()) rs.getLong(1) else 0L }
                }
            }

        fun writeUserVersion(dbFile: File, version: Long) {
            DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}").use { conn ->
                conn.createStatement().use { st -> st.execute("PRAGMA user_version = $version") }
            }
        }
    }
}

package com.k34.toolbox

import com.k34.toolbox.core.backup.BackupException
import com.k34.toolbox.core.backup.BackupFailure
import com.k34.toolbox.core.backup.BackupManager
import com.k34.toolbox.core.db.K34ToolboxDatabase
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/// [B-2]: restauración segura de copias (zip-slip, manifest, esquema futuro,
/// ida y vuelta, .bak previo).
class BackupManagerTest {
    private val folder = TestDataFolder()
    private val manager = BackupManager(
        database = folder.database,
        dataFolderPath = folder.dir.absolutePath,
        dbFilePath = folder.dbFile.absolutePath,
        appVersion = "1.0.0-test",
    )
    private val currentVersion = K34ToolboxDatabase.Schema.version

    @AfterTest
    fun tearDown() = folder.cleanup()

    private fun clientNames() =
        folder.database.k34Database.budgetsQueries.selectAllClients().executeAsList().map { it.name }

    private fun addClient(name: String) =
        folder.database.k34Database.budgetsQueries.insertClient(name, "", "", 0)

    private fun zipOf(file: File, entries: Map<String, ByteArray>): File {
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name)); zip.write(bytes); zip.closeEntry()
            }
        }
        return file
    }

    private fun manifest(schema: Long) =
        """{"appVersion":"9.9.9","schemaVersion":$schema,"createdAt":"2026-01-01T00:00:00Z"}""".toByteArray()

    @Test
    fun `backup and restore round trip brings data and attachments back and keeps a bak`() = runBlocking {
        addClient("Cliente original")
        File(folder.dir, "attachments/note/1").mkdirs()
        File(folder.dir, "attachments/note/1/a.txt").writeText("adjunto original")
        val zip = File(folder.dir, "copia.zip")

        manager.createBackup(zip.absolutePath)

        addClient("Cliente posterior")
        File(folder.dir, "attachments/note/1/a.txt").writeText("modificado")
        assertEquals(2, clientNames().size)

        manager.restoreBackup(zip.absolutePath)

        assertEquals(listOf("Cliente original"), clientNames())
        assertEquals("adjunto original", File(folder.dir, "attachments/note/1/a.txt").readText())
        val baks = folder.dir.listFiles()!!.map { it.name }
        assertTrue(baks.any { it.startsWith("k34toolbox.db.") && it.endsWith(".bak") }, baks.toString())
        assertTrue(baks.any { it.startsWith("attachments.") && it.endsWith(".bak") }, baks.toString())
    }

    @Test
    fun `manifest records the real app and schema version`() = runBlocking {
        val zip = File(folder.dir, "copia.zip")
        manager.createBackup(zip.absolutePath)
        val manifest = java.util.zip.ZipFile(zip).use { z ->
            z.getInputStream(z.getEntry("manifest.json")).readBytes().decodeToString()
        }
        assertTrue("\"appVersion\":\"1.0.0-test\"" in manifest, manifest)
        assertTrue("\"schemaVersion\":$currentVersion" in manifest, manifest)
    }

    @Test
    fun `zip slip entry is rejected and nothing is written outside`() = runBlocking {
        addClient("Intacto")
        val escaped = File(folder.dir.parentFile, "k34-zip-slip-${System.nanoTime()}.txt")
        val zip = zipOf(
            File(folder.dir, "malo.zip"),
            mapOf("manifest.json" to manifest(currentVersion), "../../${escaped.name}" to "x".toByteArray()),
        )

        val e = assertFailsWith<BackupException> { manager.restoreBackup(zip.absolutePath) }

        assertEquals(BackupFailure.UNSAFE_ENTRY, e.failure)
        assertFalse(escaped.exists())
        assertFalse(File(folder.dir.parentFile.parentFile, escaped.name).exists())
        assertEquals(listOf("Intacto"), clientNames())
    }

    @Test
    fun `missing or invalid manifest is rejected`() = runBlocking {
        val dbBytes = folder.dbFile.readBytes()
        val noManifest = zipOf(File(folder.dir, "a.zip"), mapOf("k34toolbox.db" to dbBytes))
        val badManifest = zipOf(File(folder.dir, "b.zip"), mapOf("k34toolbox.db" to dbBytes, "manifest.json" to "{no".toByteArray()))
        val notADb = zipOf(File(folder.dir, "c.zip"), mapOf("k34toolbox.db" to "hola".toByteArray(), "manifest.json" to manifest(currentVersion)))

        for (zip in listOf(noManifest, badManifest, notADb)) {
            val e = assertFailsWith<BackupException>(zip.name) { manager.restoreBackup(zip.absolutePath) }
            assertEquals(BackupFailure.INVALID_BACKUP, e.failure, zip.name)
        }
    }

    @Test
    fun `backup from a newer schema is rejected`() = runBlocking {
        addClient("Intacto")
        val futureDb = File(folder.dir, "futura.db")
        folder.dbFile.copyTo(futureDb)
        BackupManager.writeUserVersion(futureDb, currentVersion + 1)
        val zip = zipOf(
            File(folder.dir, "futura.zip"),
            mapOf("k34toolbox.db" to futureDb.readBytes(), "manifest.json" to manifest(currentVersion + 1)),
        )

        val e = assertFailsWith<BackupException> { manager.restoreBackup(zip.absolutePath) }

        assertEquals(BackupFailure.NEWER_SCHEMA, e.failure)
        assertEquals(listOf("Intacto"), clientNames())
    }
}

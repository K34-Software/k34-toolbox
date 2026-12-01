package com.k34.toolbox.core.backup

import kotlinx.serialization.Serializable

/// Contenido de manifest.json dentro de cada copia .zip.
/// [schemaVersion] es el PRAGMA user_version real de la BD copiada.
@Serializable
data class BackupManifest(
    val appVersion: String,
    val schemaVersion: Int,
    val createdAt: String,
)

/// Motivo por el que una copia no se pudo crear o restaurar. La UI lo traduce
/// a un mensaje localizado; nunca se muestra el texto técnico de la excepción.
enum class BackupFailure {
    /// El .zip no existe, está dañado, le falta manifest.json o la BD, o el
    /// manifest no coincide con la BD que acompaña.
    INVALID_BACKUP,

    /// La copia es de una versión de la app más nueva (esquema posterior).
    NEWER_SCHEMA,

    /// Alguna entrada del .zip intenta escribir fuera de la carpeta temporal
    /// (zip-slip). Se rechaza la copia entera.
    UNSAFE_ENTRY,

    /// Falló la sustitución de archivos; se volvió al estado anterior.
    RESTORE_FAILED,

    /// No se pudo escribir la copia en el destino elegido.
    CREATE_FAILED,
}

class BackupException(val failure: BackupFailure, cause: Throwable? = null) :
    Exception(failure.name, cause)

expect class BackupManager {
    /// Escribe en [destinationPath] un .zip con la BD, los adjuntos copiados y
    /// manifest.json. Lanza [BackupException] (CREATE_FAILED) si falla.
    suspend fun createBackup(destinationPath: String)

    /// Valida y restaura la copia [zipPath]. Antes de sustituir nada guarda la
    /// BD y los adjuntos actuales como .bak con marca de tiempo. Lanza
    /// [BackupException] si la copia no es válida o la sustitución falla.
    suspend fun restoreBackup(zipPath: String)
}

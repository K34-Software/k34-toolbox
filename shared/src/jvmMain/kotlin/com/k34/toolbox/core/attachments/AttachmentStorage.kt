package com.k34.toolbox.core.attachments

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

class AttachmentStorageImpl(private val dataFolderPath: String) : AttachmentStorage {
    override suspend fun store(
        sourcePath: String,
        ownerType: String,
        ownerId: Long,
        mode: String,
    ): AttachmentResult {
        val sourceFile = File(sourcePath)
        val mimeType = Files.probeContentType(sourceFile.toPath())
        val sizeBytes = sourceFile.length()

        return when (mode) {
            "link" -> AttachmentResult(filePath = sourceFile.absolutePath, mimeType = mimeType, sizeBytes = sizeBytes)

            "copy" -> {
                val relativeFolder = "attachments/${sanitizeSegment(ownerType)}/$ownerId"
                val destFolder = File(dataFolderPath, relativeFolder)
                destFolder.mkdirs()

                val fileName = "${UUID.randomUUID()}_${sanitizeSegment(sourceFile.name)}"
                val destFile = File(destFolder, fileName)
                // Sin REPLACE_EXISTING: el uuid garantiza un nombre nuevo, y si por
                // algún motivo existiera, preferimos fallar a sobrescribir otro adjunto.
                Files.copy(sourceFile.toPath(), destFile.toPath())

                AttachmentResult(filePath = "$relativeFolder/$fileName", mimeType = mimeType, sizeBytes = sizeBytes)
            }

            else -> throw IllegalArgumentException("Unknown mode: $mode")
        }
    }

    override fun resolve(storedPath: String, storageMode: String): String {
        val file = File(storedPath)
        return if (storageMode == "copy" && !file.isAbsolute) File(dataFolderPath, storedPath).absolutePath else storedPath
    }

    override fun deleteCopy(storedPath: String) {
        val dataFolder = File(dataFolderPath).canonicalFile
        val target = File(resolve(storedPath, "copy")).canonicalFile
        // Nunca borra nada fuera de la carpeta de datos de la app.
        if (target.toPath().startsWith(dataFolder.toPath())) target.delete()
    }

    override fun exists(filePath: String): Boolean = File(filePath).exists()

    // Un solo segmento de ruta seguro: sin separadores ni caracteres reservados,
    // conservando letras acentuadas.
    private fun sanitizeSegment(name: String): String =
        name.trim()
            .replace(Regex("""[^\p{L}\p{N} ._-]"""), "_")
            .trim(' ', '.')
            .take(80)
            .ifBlank { "adjunto" }
}

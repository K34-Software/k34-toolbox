package com.k34.toolbox.core.attachments

data class AttachmentResult(
    /// Modo "copy": ruta RELATIVA a la carpeta de datos
    /// ("attachments/note/12/<uuid>_logo.png"), para que una copia de seguridad
    /// restaurada en otro equipo o con otro usuario siga encontrando el archivo.
    /// Modo "link": ruta absoluta del archivo original del usuario.
    val filePath: String,
    val mimeType: String?,
    val sizeBytes: Long,
)

interface AttachmentStorage {
    /// Modo "copy": copia el archivo a attachments/<ownerType>/<ownerId>/<uuid>_<nombre>.
    /// El uuid impide que dos adjuntos con el mismo nombre se pisen.
    /// Modo "link": solo registra la ruta original; no copia nada.
    suspend fun store(
        sourcePath: String,
        ownerType: String,
        ownerId: Long,
        mode: String,
    ): AttachmentResult

    /// Ruta absoluta utilizable para abrir el archivo de un adjunto guardado.
    fun resolve(storedPath: String, storageMode: String): String

    /// Borra el archivo físico de una copia propia de la app (nunca un enlace).
    fun deleteCopy(storedPath: String)

    fun exists(filePath: String): Boolean
}

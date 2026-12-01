package com.k34.toolbox.core.attachments

import kotlinx.coroutines.flow.Flow

/// Compartido entre módulos (notas, presupuestos...) — ownerType/ownerId
/// identifican al dueño (p.ej. "note"/noteId) sin FK real, igual que ya
/// documenta Attachments.sq (SQLite no soporta FK polimórficas).
interface AttachmentsRepository {
    /// [Attachment.filePath] llega ya resuelto a ruta absoluta.
    fun observeAttachmentsForOwner(ownerType: String, ownerId: Long): Flow<List<Attachment>>
    suspend fun addAttachment(
        ownerType: String,
        ownerId: Long,
        sourcePath: String,
        mode: String,
    ): Attachment
    /// En modo "copy" borra también el archivo, salvo que otro adjunto apunte
    /// a la misma ruta.
    suspend fun deleteAttachment(id: Long)
}

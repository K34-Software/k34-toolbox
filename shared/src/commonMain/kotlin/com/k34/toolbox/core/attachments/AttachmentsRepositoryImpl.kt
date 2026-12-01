package com.k34.toolbox.core.attachments

import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.Attachment as DbAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.time.Instant
import java.time.Instant as JavaInstant

class AttachmentsRepositoryImpl(
    private val database: Database,
    private val attachmentStorage: AttachmentStorage,
) : AttachmentsRepository {

    // Señal genérica: algo cambió en los adjuntos de ALGÚN dueño.
    // observeAttachmentsForOwner reconsulta filtrando por su propio
    // ownerType/ownerId en cada señal — mismo patrón que
    // BudgetsRepositoryImpl.observeLinesForBudget con _linesChanged.
    private val _attachmentsChanged = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 64)

    override fun observeAttachmentsForOwner(ownerType: String, ownerId: Long): Flow<List<Attachment>> =
        _attachmentsChanged
            .onStart { emit(Unit) }
            .map {
                database.k34Database.attachmentsQueries
                    .selectAttachmentsForOwner(ownerType, ownerId)
                    .executeAsList()
                    .map(::mapDbAttachmentToAttachment)
            }

    override suspend fun addAttachment(
        ownerType: String,
        ownerId: Long,
        sourcePath: String,
        mode: String,
    ): Attachment =
        withContext(Dispatchers.IO) {
            val result = attachmentStorage.store(sourcePath, ownerType, ownerId, mode)
            val fileName = File(sourcePath).name
            val now = JavaInstant.now().toEpochMilli()

            val id = database.k34Database.attachmentsQueries.transactionWithResult {
                database.k34Database.attachmentsQueries.insertAttachment(
                    owner_type = ownerType,
                    owner_id = ownerId,
                    file_name = fileName,
                    file_path = result.filePath,
                    storage_mode = mode,
                    mime_type = result.mimeType,
                    size_bytes = result.sizeBytes,
                    created_at = now,
                )
                database.k34Database.attachmentsQueries.lastInsertRowId().executeAsOne()
            }
            _attachmentsChanged.tryEmit(Unit)

            Attachment(
                id = id,
                ownerType = ownerType,
                ownerId = ownerId,
                fileName = fileName,
                filePath = attachmentStorage.resolve(result.filePath, mode),
                storageMode = mode,
                mimeType = result.mimeType,
                sizeBytes = result.sizeBytes,
                createdAt = Instant.fromEpochMilliseconds(now),
            )
        }

    override suspend fun deleteAttachment(id: Long) {
        withContext(Dispatchers.IO) {
            val row = database.k34Database.attachmentsQueries.selectAttachmentById(id).executeAsOneOrNull()
            database.k34Database.attachmentsQueries.deleteAttachment(id)
            // Solo se borra el archivo físico si era una copia propia de la app (en
            // modo "link" el archivo es del usuario) y ningún otro adjunto lo usa.
            if (row != null && row.storage_mode == "copy") {
                val stillUsed = database.k34Database.attachmentsQueries
                    .countAttachmentsWithPath(row.file_path)
                    .executeAsOne() > 0
                if (!stillUsed) runCatching { attachmentStorage.deleteCopy(row.file_path) }
            }
            _attachmentsChanged.tryEmit(Unit)
        }
    }

    private fun mapDbAttachmentToAttachment(row: DbAttachment): Attachment = Attachment(
        id = row.id,
        ownerType = row.owner_type,
        ownerId = row.owner_id,
        fileName = row.file_name,
        filePath = attachmentStorage.resolve(row.file_path, row.storage_mode),
        storageMode = row.storage_mode,
        mimeType = row.mime_type,
        sizeBytes = row.size_bytes,
        createdAt = Instant.fromEpochMilliseconds(row.created_at),
    )
}

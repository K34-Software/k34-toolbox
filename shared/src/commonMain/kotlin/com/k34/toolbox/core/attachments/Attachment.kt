package com.k34.toolbox.core.attachments

import kotlin.time.Instant

data class Attachment(
    val id: Long = 0L,
    val ownerType: String,
    val ownerId: Long,
    val fileName: String,
    val filePath: String,
    val storageMode: String, // "copy" o "link" — ver AttachmentStorage.store()
    val mimeType: String?,
    val sizeBytes: Long?,
    val createdAt: Instant,
)

package com.k34.toolbox.notes.domain.model

import kotlin.time.Instant

data class Note(
    val id: Long = 0L,
    val title: String,
    val contentMd: String,
    val notebookId: Long? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
)

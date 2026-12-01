package com.k34.toolbox.core.bridge

import kotlinx.coroutines.flow.Flow

data class LinkedNoteSummary(
    val id: Long,
    val title: String,
    val updatedAt: Long,
    val contentMd: String = "",
    val notebookId: Long? = null,
)

data class NotebookSummary(
    val id: Long,
    val name: String,
)

interface NotesBridge {
    fun observeNotesForEvent(eventId: Long): Flow<List<LinkedNoteSummary>>
    suspend fun createNoteLinkedToEvent(eventId: Long, title: String, content: String = ""): Long
    suspend fun linkExistingNoteToEvent(noteId: Long, eventId: Long)
    fun observeAllNotesForPicker(): Flow<List<LinkedNoteSummary>>
    fun searchNotesForPicker(query: String): Flow<List<LinkedNoteSummary>>
    suspend fun updateNoteContent(noteId: Long, title: String, contentMd: String)
    fun observeNotebooks(): Flow<List<NotebookSummary>>
    fun observeNotebooksForEvent(eventId: Long): Flow<List<NotebookSummary>>
    suspend fun createNotebook(name: String): Long
    suspend fun getNotebookById(notebookId: Long): NotebookSummary?
    suspend fun linkNoteToNotebook(noteId: Long, notebookId: Long)
    suspend fun linkNotebookToEvent(notebookId: Long, eventId: Long)
    suspend fun unlinkNotebookFromEvent(notebookId: Long, eventId: Long)
    suspend fun updateNotebookName(notebookId: Long, name: String)
    suspend fun deleteNotebook(notebookId: Long)
    suspend fun unlinkNoteFromEvent(noteId: Long, eventId: Long)
}

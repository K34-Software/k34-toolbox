package com.k34.toolbox.notes.domain.repository

import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.model.Notebook
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun observeAllNotes(): Flow<List<Note>>
    fun observeNotesByNotebook(notebookId: Long): Flow<List<Note>>
    fun observeLooseNotes(): Flow<List<Note>>
    fun observeNotesByEvent(eventId: Long): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    fun searchNotes(query: String): Flow<List<Note>>
    suspend fun saveNote(note: Note): Long
    suspend fun deleteNote(id: Long)

    fun observeNotebooks(): Flow<List<Notebook>>
    fun observeNotebooksByEvent(eventId: Long): Flow<List<Notebook>>
    suspend fun saveNotebook(name: String): Long
    suspend fun updateNotebook(notebook: Notebook)
    suspend fun getNotebookById(id: Long): Notebook?
    suspend fun deleteNotebook(id: Long)


    suspend fun linkNoteToEvent(noteId: Long, eventId: Long)
    suspend fun unlinkNoteFromEvent(noteId: Long, eventId: Long)
    suspend fun linkNotebookToEvent(notebookId: Long, eventId: Long)
    suspend fun unlinkNotebookFromEvent(notebookId: Long, eventId: Long)
}

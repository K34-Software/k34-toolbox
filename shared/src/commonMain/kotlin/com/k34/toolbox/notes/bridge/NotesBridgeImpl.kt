package com.k34.toolbox.notes.bridge

import com.k34.toolbox.core.bridge.LinkedNoteSummary
import com.k34.toolbox.core.bridge.NotesBridge
import com.k34.toolbox.core.bridge.NotebookSummary
import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.model.Notebook
import com.k34.toolbox.notes.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotesBridgeImpl(private val repository: NotesRepository) : NotesBridge {

    override fun observeNotesForEvent(eventId: Long): Flow<List<LinkedNoteSummary>> =
        repository.observeNotesByEvent(eventId).map { notes ->
            notes.map { it.toSummary() }
        }

    override suspend fun createNoteLinkedToEvent(eventId: Long, title: String, content: String): Long {
        val now = kotlin.time.Clock.System.now()
        val note = Note(
            title = title,
            contentMd = content,
            notebookId = null,
            createdAt = now,
            updatedAt = now,
        )
        val savedId = repository.saveNote(note)
        repository.linkNoteToEvent(savedId, eventId)
        return savedId
    }

    override suspend fun linkExistingNoteToEvent(noteId: Long, eventId: Long) {
        repository.linkNoteToEvent(noteId, eventId)
    }

override fun observeAllNotesForPicker(): Flow<List<LinkedNoteSummary>> =
        repository.observeAllNotes().map { notes ->
            notes.map { it.toSummary() }
        }

    override fun searchNotesForPicker(query: String): Flow<List<LinkedNoteSummary>> =
        repository.searchNotes(query).map { notes ->
            notes.map { it.toSummary() }
        }

    override suspend fun updateNoteContent(noteId: Long, title: String, contentMd: String) {
        val note = repository.getNoteById(noteId) ?: return
        val now = kotlin.time.Clock.System.now()
        val updated = note.copy(title = title, contentMd = contentMd, updatedAt = now)
        repository.saveNote(updated)
    }

    override fun observeNotebooks(): Flow<List<NotebookSummary>> =
        repository.observeNotebooks().map { notebooks ->
            notebooks.map { it.toSummary() }
        }

    override fun observeNotebooksForEvent(eventId: Long): Flow<List<NotebookSummary>> =
        repository.observeNotebooksByEvent(eventId).map { notebooks ->
            notebooks.map { it.toSummary() }
        }

    override suspend fun createNotebook(name: String): Long {
        return repository.saveNotebook(name)
    }

    override suspend fun getNotebookById(notebookId: Long): NotebookSummary? {
        val notebook = repository.getNotebookById(notebookId)
        return notebook?.toSummary()
    }

    override suspend fun linkNoteToNotebook(noteId: Long, notebookId: Long) {
        val note = repository.getNoteById(noteId) ?: return
        val updated = note.copy(notebookId = notebookId)
        repository.saveNote(updated)
    }

    private fun Note.toSummary() = LinkedNoteSummary(
        id = this.id,
        title = this.title.ifBlank { "(untitled)" },
        updatedAt = this.updatedAt.toEpochMilliseconds(),
        contentMd = this.contentMd,
        notebookId = this.notebookId,
    )

    private fun Notebook.toSummary() = NotebookSummary(
        id = this.id,
        name = this.name,
    )

    override suspend fun linkNotebookToEvent(notebookId: Long, eventId: Long) {
        repository.linkNotebookToEvent(notebookId, eventId)
    }

    override suspend fun unlinkNotebookFromEvent(notebookId: Long, eventId: Long) {
        repository.unlinkNotebookFromEvent(notebookId, eventId)
    }

    override suspend fun updateNotebookName(notebookId: Long, name: String) {
        val notebook = repository.getNotebookById(notebookId) ?: return
        val updated = notebook.copy(name = name)
        repository.updateNotebook(updated)
    }

    override suspend fun deleteNotebook(notebookId: Long) {
        repository.deleteNotebook(notebookId)
    }

    override suspend fun unlinkNoteFromEvent(noteId: Long, eventId: Long) {
        repository.unlinkNoteFromEvent(noteId, eventId)
    }
}

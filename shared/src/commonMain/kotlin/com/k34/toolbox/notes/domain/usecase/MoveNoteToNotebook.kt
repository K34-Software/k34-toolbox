package com.k34.toolbox.notes.domain.usecase

import com.k34.toolbox.notes.domain.repository.NotesRepository

class MoveNoteToNotebook(private val repository: NotesRepository) {
    suspend operator fun invoke(noteId: Long, notebookId: Long?) {
        val note = repository.getNoteById(noteId) ?: return
        repository.saveNote(note.copy(notebookId = notebookId))
    }
}

package com.k34.toolbox.notes.domain.usecase

import com.k34.toolbox.notes.domain.repository.NotesRepository

class DeleteNote(private val repository: NotesRepository) {
    suspend operator fun invoke(noteId: Long) {
        repository.deleteNote(noteId)
    }
}

package com.k34.toolbox.notes.domain.usecase

import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.repository.NotesRepository

class UpdateNote(private val repository: NotesRepository) {
    suspend operator fun invoke(note: Note) {
        repository.saveNote(note)
    }
}

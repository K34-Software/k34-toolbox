package com.k34.toolbox.notes.domain.usecase

import com.k34.toolbox.notes.domain.repository.NotesRepository

class LinkNoteToEvent(private val repository: NotesRepository) {
    suspend operator fun invoke(noteId: Long, eventId: Long) {
        repository.linkNoteToEvent(noteId, eventId)
    }
}

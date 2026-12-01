package com.k34.toolbox.notes.domain.usecase

import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow

class SearchNotes(private val repository: NotesRepository) {
    operator fun invoke(query: String): Flow<List<Note>> =
        repository.searchNotes(query)
}

package com.k34.toolbox.notes.domain.usecase

import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.repository.NotesRepository
import kotlin.time.Clock

class CreateNote(private val repository: NotesRepository) {
    suspend operator fun invoke(
        title: String,
        contentMd: String = "",
        notebookId: Long? = null,
    ): Long {
        val now = Clock.System.now()
        val note = Note(
            title = title,
            contentMd = contentMd,
            notebookId = notebookId,
            createdAt = now,
            updatedAt = now,
        )
        val id = repository.saveNote(note)
        return id
    }
}

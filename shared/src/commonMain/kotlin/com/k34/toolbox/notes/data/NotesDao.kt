package com.k34.toolbox.notes.data

import com.k34.toolbox.core.db.Note as DbNote
import com.k34.toolbox.core.db.Notebook as DbNotebook
import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.model.Notebook
import kotlin.time.Instant

class NotesDao {
    fun mapDbNoteToNote(dbNote: DbNote): Note =
        Note(
            id = dbNote.id,
            title = dbNote.title,
            contentMd = dbNote.content_md,
            notebookId = dbNote.notebook_id,
            createdAt = Instant.fromEpochMilliseconds(dbNote.created_at),
            updatedAt = Instant.fromEpochMilliseconds(dbNote.updated_at),
        )

    fun mapDbNotebookToNotebook(dbNotebook: DbNotebook): Notebook =
        Notebook(
            id = dbNotebook.id,
            name = dbNotebook.name,
        )

}

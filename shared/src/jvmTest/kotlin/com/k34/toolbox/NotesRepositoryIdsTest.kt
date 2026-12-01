package com.k34.toolbox

import com.k34.toolbox.notes.data.NotesDao
import com.k34.toolbox.notes.data.NotesRepositoryImpl
import com.k34.toolbox.notes.domain.model.Note
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.time.Instant

/// [I-4]: los ids de notas y carpetas recién creadas deben salir de
/// lastInsertRowId, no de buscar por título.
class NotesRepositoryIdsTest {
    private val folder = TestDataFolder()
    private val repo = NotesRepositoryImpl(NotesDao(), folder.database)

    @AfterTest
    fun tearDown() = folder.cleanup()

    private fun note(title: String, createdAt: Long) = Note(
        title = title,
        contentMd = "contenido $createdAt",
        notebookId = null,
        createdAt = Instant.fromEpochMilliseconds(createdAt),
        updatedAt = Instant.fromEpochMilliseconds(createdAt),
    )

    @Test
    fun `two notes with the same title get distinct and correct ids`() = runBlocking {
        // La segunda tiene un created_at ANTERIOR: el código viejo devolvía el id de la primera.
        val idA = repo.saveNote(note("Sin título", createdAt = 2_000))
        val idB = repo.saveNote(note("Sin título", createdAt = 1_000))

        assertNotEquals(idA, idB)
        val rows = folder.database.k34Database.notesQueries.selectAllNotes().executeAsList().associateBy { it.id }
        assertEquals("contenido 2000", rows.getValue(idA).content_md)
        assertEquals("contenido 1000", rows.getValue(idB).content_md)
    }

    @Test
    fun `two notebooks with the same name get distinct ids`() = runBlocking {
        val idA = repo.saveNotebook("Clientes")
        val idB = repo.saveNotebook("Clientes")

        assertNotEquals(idA, idB)
        val ids = folder.database.k34Database.notesQueries.selectAllNotebooks().executeAsList().map { it.id }.toSet()
        assertEquals(setOf(idA, idB), ids)
    }
}

package com.k34.toolbox

import app.cash.turbine.test
import com.k34.toolbox.notes.data.NotesDao
import com.k34.toolbox.notes.data.NotesRepositoryImpl
import com.k34.toolbox.notes.domain.model.Note
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

/// Comportamiento del repositorio de notas sobre una BD real (esquema 1.0.0).
class NotesRepositoryTest {
    private val folder = TestDataFolder()
    private val repo = NotesRepositoryImpl(NotesDao(), folder.database)

    @AfterTest
    fun tearDown() = folder.cleanup()

    private fun note(title: String, content: String = "", notebookId: Long? = null, at: Long = 1_000) = Note(
        title = title,
        contentMd = content,
        notebookId = notebookId,
        createdAt = Instant.fromEpochMilliseconds(at),
        updatedAt = Instant.fromEpochMilliseconds(at),
    )

    private fun insertEvent(): Long {
        val q = folder.database.k34Database.calendarQueries
        return q.transactionWithResult {
            q.insertEvent("Reunión", 0, 3_600_000, null, null, 0, 0)
            folder.database.k34Database.notesQueries.lastInsertRowId().executeAsOne()
        }
    }

    @Test
    fun `search matches title and content`() = runBlocking {
        repo.saveNote(note("Lista de la compra", "leche y pan"))
        repo.saveNote(note("Ideas", "comprar un libro"))
        repo.saveNote(note("Otra", "nada"))

        assertEquals(setOf("Lista de la compra", "Ideas"), repo.searchNotes("compr").first().map { it.title }.toSet())
        assertEquals(listOf("Lista de la compra"), repo.searchNotes("leche").first().map { it.title })
    }

    @Test
    fun `deleting a notebook keeps its notes as loose notes`() = runBlocking {
        val notebookId = repo.saveNotebook("Trabajo")
        val noteId = repo.saveNote(note("Acta", notebookId = notebookId))

        repo.deleteNotebook(notebookId)

        assertNull(repo.getNoteById(noteId)!!.notebookId)
        assertEquals(listOf(noteId), repo.observeLooseNotes().first().map { it.id })
    }

    @Test
    fun `notes linked to an event, directly or through their notebook, update live`() = runBlocking {
        val eventId = insertEvent()
        val direct = repo.saveNote(note("Directa", at = 1))
        val notebookId = repo.saveNotebook("Proyecto")
        val inNotebook = repo.saveNote(note("En carpeta", notebookId = notebookId, at = 2))

        repo.observeNotesByEvent(eventId).test {
            assertEquals(emptyList(), awaitItem())
            repo.linkNoteToEvent(direct, eventId)
            assertEquals(listOf(direct), awaitItem().map { it.id })
            repo.linkNotebookToEvent(notebookId, eventId)
            assertEquals(listOf(direct, inNotebook), awaitItem().map { it.id })
            repo.unlinkNoteFromEvent(direct, eventId)
            assertEquals(listOf(inNotebook), awaitItem().map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleting a note removes it and its event links`() = runBlocking {
        val eventId = insertEvent()
        val noteId = repo.saveNote(note("Temporal"))
        repo.linkNoteToEvent(noteId, eventId)

        repo.deleteNote(noteId)

        assertNull(repo.getNoteById(noteId))
        assertEquals(emptyList(), repo.observeNotesByEvent(eventId).first())
    }
}

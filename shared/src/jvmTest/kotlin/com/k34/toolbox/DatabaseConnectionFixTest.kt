package com.k34.toolbox

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.k34.toolbox.calendar.data.CalendarDao
import com.k34.toolbox.calendar.data.CalendarRepositoryImpl
import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.openDriver
import com.k34.toolbox.notes.data.NotesDao
import com.k34.toolbox.notes.data.NotesRepositoryImpl
import kotlinx.coroutines.runBlocking
import kotlin.time.Instant
import java.io.File
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Reproduce el bug de lastInsertRowId()=0 y foreign_keys inconsistente causado por
 * JdbcSqliteDriver.ThreadedConnectionManager (una conexión física nueva por hilo, cerrada
 * tras cada query fuera de una transacción). Usa un archivo real (no :memory:) porque solo
 * ThreadedConnectionManager expone el bug; StaticConnectionManager (in-memory) usa una única
 * conexión y lo enmascararía.
 */
class DatabaseConnectionFixTest {

    private fun newTestDatabase(): Pair<Database, File> {
        val dbFile = File.createTempFile("k34toolbox_test_", ".db")
        dbFile.deleteOnExit()
        dbFile.delete() // openDriver crea el esquema solo en un archivo nuevo o vacío
        return Database(openDriver(dbFile)) to dbFile
    }

    @Test
    fun `lastInsertRowId within transaction returns correct distinct ids for sequential events`() { runBlocking {
        val (database, dbFile) = newTestDatabase()
        val calendarRepo = CalendarRepositoryImpl(CalendarDao(database), database)

        fun eventAt(title: String, minute: Long) = Event(
            id = 0L,
            title = title,
            startAt = Instant.fromEpochMilliseconds(minute * 60_000),
            endAt = Instant.fromEpochMilliseconds(minute * 60_000 + 3_600_000),
            categoryId = null,
            recurrenceRuleId = null,
            createdAt = Instant.fromEpochMilliseconds(0),
            updatedAt = Instant.fromEpochMilliseconds(0),
        )

        // Simula Test 3: eventos A, B, C creados secuencialmente
        val idA = calendarRepo.saveEvent(eventAt("Evento A", 1))
        val idB = calendarRepo.saveEvent(eventAt("Evento B", 2))
        val idC = calendarRepo.saveEvent(eventAt("Evento C", 3))


        assertTrue(idA > 0, "idA debe ser > 0, fue $idA")
        assertTrue(idB > 0, "idB debe ser > 0, fue $idB")
        assertTrue(idC > 0, "idC debe ser > 0, fue $idC")
        assertNotEquals(idA, idB)
        assertNotEquals(idB, idC)
        assertNotEquals(idA, idC)

        // Confirmar contra una query directa e independiente que los IDs son correctos
        val eventA = calendarRepo.getEventById(idA)
        val eventB = calendarRepo.getEventById(idB)
        val eventC = calendarRepo.getEventById(idC)
        assertEquals("Evento A", eventA?.title)
        assertEquals("Evento B", eventB?.title)
        assertEquals("Evento C", eventC?.title)

        dbFile.delete()
    } }

    @Test
    fun `six sequential events all get correct unique ids`() { runBlocking {
        val (database, dbFile) = newTestDatabase()
        val calendarRepo = CalendarRepositoryImpl(CalendarDao(database), database)

        val ids = (1..6).map { i ->
            calendarRepo.saveEvent(
                Event(
                    id = 0L,
                    title = "Evento $i",
                    startAt = Instant.fromEpochMilliseconds(i * 60_000L),
                    endAt = Instant.fromEpochMilliseconds(i * 60_000L + 3_600_000),
                    categoryId = null,
                    recurrenceRuleId = null,
                    createdAt = Instant.fromEpochMilliseconds(0),
                    updatedAt = Instant.fromEpochMilliseconds(0),
                )
            )
        }

        assertTrue(ids.all { it > 0 }, "Ningún ID debe ser 0 o negativo: $ids")
        assertEquals(ids.size, ids.toSet().size, "Todos los IDs deben ser únicos: $ids")

        for ((index, id) in ids.withIndex()) {
            val fetched = calendarRepo.getEventById(id)
            assertEquals("Evento ${index + 1}", fetched?.title, "El evento con id=$id debe ser 'Evento ${index + 1}'")
        }

        dbFile.delete()
    } }

    @Test
    fun `foreign_keys ON DELETE SET NULL fires when deleting a notebook`() { runBlocking {
        val (database, dbFile) = newTestDatabase()
        val notesRepo = NotesRepositoryImpl(NotesDao(), database)

        val notebookId = notesRepo.saveNotebook("Carpeta destructiva")
        assertTrue(notebookId > 0, "notebookId debe ser > 0, fue $notebookId")

        val noteId = notesRepo.saveNote(
            com.k34.toolbox.notes.domain.model.Note(
                title = "Nota en carpeta",
                contentMd = "contenido",
                notebookId = notebookId,
                createdAt = Instant.fromEpochMilliseconds(0),
                updatedAt = Instant.fromEpochMilliseconds(0),
            )
        )
        assertTrue(noteId > 0, "noteId debe ser > 0, fue $noteId")

        val beforeDelete = notesRepo.getNoteById(noteId)
        assertEquals(notebookId, beforeDelete?.notebookId, "La nota debe estar vinculada a la carpeta antes de borrarla")

        // Borrar la carpeta: si el PRAGMA foreign_keys está activo en la conexión que ejecuta
        // este DELETE, el ON DELETE SET NULL debe poner notebook_id de la nota a NULL.
        notesRepo.deleteNotebook(notebookId)

        val afterDelete = notesRepo.getNoteById(noteId)
        assertNull(afterDelete?.notebookId, "notebook_id de la nota debe quedar NULL tras el ON DELETE SET NULL")

        dbFile.delete()
    } }
}

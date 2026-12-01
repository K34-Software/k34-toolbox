package com.k34.toolbox.notes.data

import com.k34.toolbox.core.db.Database
import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.repository.NotesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import java.time.Instant as JavaInstant

class NotesRepositoryImpl(
    private val dao: NotesDao,
    private val database: Database,
) : NotesRepository {
    private val _notesUpdates = MutableSharedFlow<List<Note>>(replay = 0, extraBufferCapacity = 64)
    private val _notebooksUpdates = MutableSharedFlow<List<com.k34.toolbox.notes.domain.model.Notebook>>(replay = 0, extraBufferCapacity = 64)

    // Señal genérica: algo cambió en los vínculos nota-evento o carpeta-evento.
    // observeNotesByEvent/observeNotebooksByEvent re-consultan la BD filtrada por su
    // propio eventId en cada señal, evitando la contaminación cruzada de usar
    // _notesUpdates/_notebooksUpdates (que llevan listas SIN filtrar, pensadas para
    // observeAllNotes()/observeNotebooks()).
    private val _eventLinksChanged = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 64)

    override fun observeAllNotes(): Flow<List<Note>> =
        flow {
            val dbNotes = database.k34Database.notesQueries
                .selectAllNotes()
                .executeAsList()
            val mapped = dbNotes.map(dao::mapDbNoteToNote)
            emit(mapped)
            emitAll(_notesUpdates)
        }
            .flowOn(Dispatchers.Default)

    override fun observeNotesByNotebook(notebookId: Long): Flow<List<Note>> =
        flow {
            val dbNotes = database.k34Database.notesQueries
                .selectNotesByNotebook(notebookId)
                .executeAsList()
            emit(dbNotes.map(dao::mapDbNoteToNote))
        }
            .flowOn(Dispatchers.Default)

    override fun observeLooseNotes(): Flow<List<Note>> =
        flow {
            val dbNotes = database.k34Database.notesQueries
                .selectLooseNotes()
                .executeAsList()
            emit(dbNotes.map(dao::mapDbNoteToNote))
        }
            .flowOn(Dispatchers.Default)

    override fun observeNotesByEvent(eventId: Long): Flow<List<Note>> =
        _eventLinksChanged
            .onStart { emit(Unit) }
            .map {
                database.k34Database.notesQueries
                    .selectNotesByEvent(eventId)
                    .executeAsList()
                    .map(dao::mapDbNoteToNote)
            }
            .flowOn(Dispatchers.Default)

    override suspend fun getNoteById(id: Long): Note? =
        withContext(Dispatchers.IO) {
            database.k34Database.notesQueries
                .selectNoteById(id)
                .executeAsOneOrNull()
                ?.let(dao::mapDbNoteToNote)
        }

    override fun searchNotes(query: String): Flow<List<Note>> =
        flow {
            val dbNotes = database.k34Database.notesQueries
                .searchNotes(query)
                .executeAsList()
            emit(dbNotes.map(dao::mapDbNoteToNote))
        }
            .flowOn(Dispatchers.Default)

    override suspend fun saveNote(note: Note): Long =
        withContext(Dispatchers.IO) {
            val now = JavaInstant.now().toEpochMilli()
            if (note.id == 0L) {
                // insert + lastInsertRowId en la misma transacción (misma conexión
                // JDBC), igual que el resto de repositorios. Antes se buscaba la nota
                // por título, lo que devolvía otra nota si había dos con el mismo.
                val id = database.k34Database.notesQueries.transactionWithResult {
                    database.k34Database.notesQueries.insertNote(
                        title = note.title,
                        content_md = note.contentMd,
                        notebook_id = note.notebookId,
                        created_at = note.createdAt.toEpochMilliseconds(),
                        updated_at = now,
                    )
                    database.k34Database.notesQueries.lastInsertRowId().executeAsOne()
                }
                emitNotesUpdate()
                id
            } else {
                database.k34Database.notesQueries.updateNote(
                    title = note.title,
                    content_md = note.contentMd,
                    notebook_id = note.notebookId,
                    updated_at = now,
                    id = note.id,
                )
                emitNotesUpdate()
                note.id
            }
        }

    override suspend fun deleteNote(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.notesQueries.deleteNote(id)
            emitNotesUpdate()
        }
    }

    private fun emitNotesUpdate() {
        val dbNotes = database.k34Database.notesQueries
            .selectAllNotes()
            .executeAsList()
        _notesUpdates.tryEmit(dbNotes.map(dao::mapDbNoteToNote))
    }

    override fun observeNotebooks(): Flow<List<com.k34.toolbox.notes.domain.model.Notebook>> =
        flow {
            val dbNotebooks = database.k34Database.notesQueries
                .selectAllNotebooks()
                .executeAsList()
            val mapped = dbNotebooks.map(dao::mapDbNotebookToNotebook)
            emit(mapped)
            emitAll(_notebooksUpdates)
        }
            .flowOn(Dispatchers.Default)

    override fun observeNotebooksByEvent(eventId: Long): Flow<List<com.k34.toolbox.notes.domain.model.Notebook>> =
        _eventLinksChanged
            .onStart { emit(Unit) }
            .map {
                database.k34Database.notesQueries
                    .selectNotebooksByEvent(eventId)
                    .executeAsList()
                    .map(dao::mapDbNotebookToNotebook)
            }
            .flowOn(Dispatchers.Default)

    override suspend fun saveNotebook(name: String): Long =
        withContext(Dispatchers.IO) {
            val now = JavaInstant.now().toEpochMilli()
            val id = database.k34Database.notesQueries.transactionWithResult {
                database.k34Database.notesQueries.insertNotebook(name, now)
                database.k34Database.notesQueries.lastInsertRowId().executeAsOne()
            }
            emitNotebooksUpdate()
            id
        }

    override suspend fun updateNotebook(notebook: com.k34.toolbox.notes.domain.model.Notebook) {
        withContext(Dispatchers.IO) {
            database.k34Database.notesQueries.updateNotebook(notebook.name, notebook.id)
            emitNotebooksUpdate()
        }
    }

    override suspend fun deleteNotebook(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.notesQueries.deleteNotebook(id)
            emitNotebooksUpdate()
        }
    }

    override suspend fun getNotebookById(id: Long): com.k34.toolbox.notes.domain.model.Notebook? =
        withContext(Dispatchers.IO) {
            val allNotebooks = database.k34Database.notesQueries
                .selectAllNotebooks()
                .executeAsList()
            allNotebooks
                .map { dao.mapDbNotebookToNotebook(it) }
                .find { it.id == id }
        }

    private fun emitNotebooksUpdate() {
        val dbNotebooks = database.k34Database.notesQueries
            .selectAllNotebooks()
            .executeAsList()
        _notebooksUpdates.tryEmit(dbNotebooks.map(dao::mapDbNotebookToNotebook))
    }

    override suspend fun linkNoteToEvent(noteId: Long, eventId: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.notesQueries.linkNoteToEvent(noteId, eventId)
            _eventLinksChanged.tryEmit(Unit)
        }
    }

    override suspend fun unlinkNoteFromEvent(noteId: Long, eventId: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.notesQueries.unlinkNoteFromEvent(noteId, eventId)
            _eventLinksChanged.tryEmit(Unit)
        }
    }

    override suspend fun linkNotebookToEvent(notebookId: Long, eventId: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.notesQueries.linkNotebookToEvent(notebookId, eventId)
            _eventLinksChanged.tryEmit(Unit)
        }
    }

    override suspend fun unlinkNotebookFromEvent(notebookId: Long, eventId: Long) {
        withContext(Dispatchers.IO) {
            // Quitar la carpeta del evento también quita del evento todas sus notas
            // (aunque alguna tuviera además su propio vínculo directo nota-evento),
            // para que "quitar carpeta" se sienta como una sola acción coherente.
            database.k34Database.notesQueries.unlinkNotesInNotebookFromEvent(eventId, notebookId)
            database.k34Database.notesQueries.unlinkNotebookFromEvent(notebookId, eventId)
            _eventLinksChanged.tryEmit(Unit)
        }
    }
}

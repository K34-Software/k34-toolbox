package com.k34.toolbox.notes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k34.toolbox.core.attachments.Attachment
import com.k34.toolbox.core.attachments.AttachmentsRepository
import com.k34.toolbox.core.bridge.CalendarBridge
import com.k34.toolbox.core.bridge.EventSummary
import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.model.Notebook
import com.k34.toolbox.notes.domain.repository.NotesRepository
import com.k34.toolbox.notes.domain.usecase.CreateNote
import com.k34.toolbox.notes.domain.usecase.DeleteNote
import com.k34.toolbox.notes.domain.usecase.LinkNoteToEvent
import com.k34.toolbox.notes.domain.usecase.MoveNoteToNotebook
import com.k34.toolbox.notes.domain.usecase.SearchNotes
import com.k34.toolbox.notes.domain.usecase.UpdateNote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class NotesViewModel(
    private val repository: NotesRepository,
    private val createNoteUseCase: CreateNote,
    private val updateNote: UpdateNote,
    private val deleteNote: DeleteNote,
    private val moveNoteToNotebookUseCase: MoveNoteToNotebook,
    private val searchNotes: SearchNotes,
    private val linkNoteToEventUseCase: LinkNoteToEvent,
    private val calendarBridge: CalendarBridge,
    private val attachmentsRepository: AttachmentsRepository,
) : ViewModel() {
    val allNotes: StateFlow<List<Note>> = repository.observeAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEvents: StateFlow<List<EventSummary>> = calendarBridge.observeAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notebooks: StateFlow<List<Notebook>> = repository.observeNotebooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedNote = MutableStateFlow<Note?>(null)
    val selectedNote: StateFlow<Note?> = _selectedNote.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Note>>(emptyList())
    val searchResults: StateFlow<List<Note>> = _searchResults.asStateFlow()

    private val _selectedNotebook = MutableStateFlow<Long?>(null)
    val selectedNotebook: StateFlow<Long?> = _selectedNotebook.asStateFlow()

    // Señal para un indicador de "Guardando…" en la UI: true mientras haya al menos
    // una escritura en vuelo. No cubre observeAllNotes/observeNotebooks/search (son
    // observación en vivo sin fin, no una operación puntual).
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()
    private var pendingSaves = 0

    private fun launchSaving(block: suspend () -> Unit): Job {
        return viewModelScope.launch {
            pendingSaves++
            _isSaving.value = true
            try {
                block()
            } finally {
                pendingSaves--
                if (pendingSaves <= 0) {
                    pendingSaves = 0
                    _isSaving.value = false
                }
            }
        }
    }

    fun selectNote(note: Note) {
        _selectedNote.value = note
    }

    fun clearSelection() {
        _selectedNote.value = null
    }

    fun createNote(title: String, contentMd: String = "", notebookId: Long? = null) {
        launchSaving {
            createNoteUseCase(title, contentMd, notebookId)
        }
    }

    fun updateSelectedNote(title: String, contentMd: String) {
        val note = _selectedNote.value ?: return
        launchSaving {
            updateNote(note.copy(title = title, contentMd = contentMd))
        }
}

    fun deleteSelectedNote() {
        val note = _selectedNote.value ?: return
        launchSaving {
            deleteNote(note.id)
            _selectedNote.value = null
        }
    }

    fun moveNoteToNotebook(noteId: Long, notebookId: Long?) {
        launchSaving {
            moveNoteToNotebookUseCase(noteId, notebookId)
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            searchNotes(query).collectLatest { results ->
                _searchResults.value = results
            }
        }
    }

    fun linkNoteToEvent(noteId: Long, eventId: Long?): Job? {
        if (eventId == null) return null
        return launchSaving {
            linkNoteToEventUseCase(noteId, eventId)
        }
    }

    // Eventos vinculados a una nota puntual (título + fecha), para mostrarlos en
    // el encabezado del editor. Consulta puntual, no reactiva — quien la llame
    // debe repetirla tras enlazar/desenlazar la nota con un evento.
    suspend fun getEventsForNote(noteId: Long): List<EventSummary> {
        return calendarBridge.getEventsForNote(noteId)
    }

    fun selectNotebook(notebookId: Long?) {
        _selectedNotebook.value = notebookId
    }

    fun createNotebook(name: String) {
        launchSaving {
            repository.saveNotebook(name)
        }
    }

    fun renameNotebook(notebookId: Long, name: String) {
        launchSaving {
            repository.updateNotebook(Notebook(id = notebookId, name = name))
        }
    }

    fun deleteNotebook(notebookId: Long) {
        launchSaving {
            repository.deleteNotebook(notebookId)
        }
    }

    fun observeAttachmentsForNote(noteId: Long): Flow<List<Attachment>> =
        attachmentsRepository.observeAttachmentsForOwner("note", noteId)

    fun addAttachmentToNote(noteId: Long, sourcePath: String, mode: String): Job =
        launchSaving {
            attachmentsRepository.addAttachment("note", noteId, sourcePath, mode)
        }

    fun deleteAttachment(id: Long) {
        launchSaving { attachmentsRepository.deleteAttachment(id) }
    }
}

package com.k34.toolbox.calendar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.model.RecurrenceRule
import com.k34.toolbox.calendar.domain.repository.CalendarCategory
import com.k34.toolbox.calendar.domain.repository.CalendarRepository
import com.k34.toolbox.calendar.domain.usecase.DeleteEvent
import com.k34.toolbox.calendar.domain.usecase.GetEventsForMonth
import com.k34.toolbox.calendar.domain.usecase.SaveEvent
import com.k34.toolbox.calendar.domain.usecase.groupEventsByDay
import com.k34.toolbox.core.bridge.LinkedNoteSummary
import com.k34.toolbox.core.bridge.NotesBridge
import com.k34.toolbox.core.bridge.NotebookSummary
import com.k34.toolbox.core.settings.AppSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import java.time.YearMonth

class CalendarViewModel(
    private val getEventsForMonth: GetEventsForMonth,
    private val saveEvent: SaveEvent,
    private val deleteEvent: DeleteEvent,
    private val calendarRepository: CalendarRepository,
    private val appSettingsRepository: AppSettingsRepository,
    private val notesBridge: NotesBridge,
) : ViewModel() {
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()

    // Todos los eventos (sin filtrar por mes), para el botón "ver todo" del panel.
    private val _allEvents = MutableStateFlow<List<Event>>(emptyList())
    val allEvents: StateFlow<List<Event>> = _allEvents.asStateFlow()

    private val _eventsByDay = MutableStateFlow<Map<Int, List<Event>>>(emptyMap())
    val eventsByDay: StateFlow<Map<Int, List<Event>>> = _eventsByDay.asStateFlow()

    private val _categories = MutableStateFlow<List<CalendarCategory>>(emptyList())
    val categories: StateFlow<List<CalendarCategory>> = _categories.asStateFlow()

    private val _selectedEvent = MutableStateFlow<Event?>(null)
    val selectedEvent: StateFlow<Event?> = _selectedEvent.asStateFlow()

    private val _showEventOverlay = MutableStateFlow(false)
    val showEventOverlay: StateFlow<Boolean> = _showEventOverlay.asStateFlow()

    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate: StateFlow<LocalDate?> = _selectedDate.asStateFlow()

    private val _firstDayOfWeek = MutableStateFlow("MONDAY")
    val firstDayOfWeek: StateFlow<String> = _firstDayOfWeek.asStateFlow()

    private val _upcomingEvents = MutableStateFlow<List<Event>>(emptyList())
    val upcomingEvents: StateFlow<List<Event>> = _upcomingEvents.asStateFlow()

    // Evento "borrador": se crea en BD apenas se abre el formulario de creación,
    // así CreateEventForm puede vincular notas/carpetas en vivo con un event.id real,
    // igual que EventDetailCard.
    private val _draftEvent = MutableStateFlow<Event?>(null)
    val draftEvent: StateFlow<Event?> = _draftEvent.asStateFlow()

    // Señal para un indicador de "Guardando…" en la UI: true mientras haya al menos
    // una escritura en vuelo. No cubre los loaders (observeEventsBetween/observeCategories
    // etc.), que son observación en vivo sin fin, no una operación puntual.
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()
    private var pendingSaves = 0

    private fun launchSaving(block: suspend () -> Unit) {
        viewModelScope.launch {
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

    init {
        // Barre borradores abandonados de sesiones anteriores (kill del proceso o
        // back del SO con CreateEventForm abierto) antes de pintar el mes.
        viewModelScope.launch {
            val purged = calendarRepository.purgeBlankDraftEvents()
            if (purged > 0) {
                loadEventsForCurrentMonth()
                loadUpcomingEvents()
            }
        }
        loadEventsForCurrentMonth()
        loadCategories()
        loadFirstDayOfWeek()
        loadUpcomingEvents()
        loadAllEvents()
    }

    // observeAllEvents es one-shot (no reactivo): se recarga junto al mes tras
    // cada mutación.
    private fun loadAllEvents() {
        viewModelScope.launch {
            _allEvents.value = calendarRepository.observeAllEvents().first().sortedBy { it.startAt }
        }
    }

    private fun loadFirstDayOfWeek() {
        viewModelScope.launch {
            appSettingsRepository.observeSettings().collectLatest { settings ->
                _firstDayOfWeek.value = settings.firstDayOfWeek
                loadEventsForCurrentMonth()
            }
        }
    }

    private fun loadUpcomingEvents() {
        viewModelScope.launch {
            val todayDate = java.time.LocalDate.now().let { javaDate ->
                LocalDate(javaDate.year, java.time.Month.of(javaDate.monthValue).value, javaDate.dayOfMonth)
            }
            val today = todayDate.atStartOfDayIn(TimeZone.UTC)
            val futureDate = todayDate.plus(DatePeriod(days = 30)).atStartOfDayIn(TimeZone.UTC)
            calendarRepository.observeEventsBetween(today, futureDate).collectLatest { events ->
                _upcomingEvents.value = events.take(10)
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            calendarRepository.observeCategories().collectLatest { categoryList ->
                _categories.value = categoryList
            }
        }
    }

    private fun loadEventsForCurrentMonth() {
        loadAllEvents()
        viewModelScope.launch {
            val yearMonth = _currentMonth.value
            getEventsForMonth(yearMonth.year, yearMonth.monthValue)
                .collectLatest { events ->
                    _events.value = events
                    // Un evento de varios días aparece en cada día que cubre.
                    _eventsByDay.value = groupEventsByDay(events, yearMonth.year, yearMonth.monthValue)
                }
        }
    }

    fun previousMonth() {
        val current = _currentMonth.value
        _currentMonth.value = current.minusMonths(1)
        loadEventsForCurrentMonth()
    }

    fun nextMonth() {
        val current = _currentMonth.value
        _currentMonth.value = current.plusMonths(1)
        loadEventsForCurrentMonth()
    }

    fun goToToday() {
        val today = YearMonth.now()
        _currentMonth.value = today
        loadEventsForCurrentMonth()
    }

    fun openEventOverlay(event: Event? = null, date: LocalDate? = null) {
        _selectedEvent.value = event
        _selectedDate.value = date
        _showEventOverlay.value = true
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun clearSelectedDate() {
        _selectedDate.value = null
    }

    fun selectEvent(event: Event) {
        _selectedEvent.value = event
    }

    fun clearSelectedEvent() {
        _selectedEvent.value = null
    }

    fun closeEventOverlay() {
        _showEventOverlay.value = false
        _selectedEvent.value = null
        _selectedDate.value = null
    }

    fun saveEventAndRefresh(event: Event) {
        launchSaving {
            saveEvent(event)
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
            closeEventOverlay()
        }
    }

    // Actualiza un evento existente (p.ej. fecha/hora) sin cerrar el detalle abierto
    fun updateEvent(event: Event) {
        launchSaving {
            saveEvent(event)
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
            if (_selectedEvent.value?.id == event.id) {
                // Re-lee de BD para reflejar cualquier corrección de SaveEvent
                // (p. ej. fin < inicio → inicio + 30 min).
                _selectedEvent.value = calendarRepository.getEventById(event.id) ?: event
            }
        }
    }

    fun deleteEventById(id: Long) {
        launchSaving {
            deleteEvent(id)
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
        }
    }

    fun saveCategory(name: String, colorHex: String) {
        launchSaving {
            calendarRepository.saveCategory(name, colorHex)
            loadCategories()
        }
    }

    // Crea una categoría y la asigna al evento en el mismo paso (editor de
    // categoría de EventDetailCard), para no obligar a crear y luego seleccionar.
    fun addCategoryAndAssignToEvent(eventId: Long, name: String, colorHex: String) {
        launchSaving {
            val categoryId = calendarRepository.saveCategory(name, colorHex)
            // Refrescar la lista de categorías de forma SÍNCRONA (no solo lanzar el
            // colector) para que _categories ya contenga la nueva antes de propagar
            // el cambio del evento — si no, la UI recompone con un categoryId que aún
            // no está en la lista y no muestra el nombre / la selección.
            _categories.value = calendarRepository.observeCategories().first()
            val target = calendarRepository.getEventById(eventId) ?: return@launchSaving
            val updated = target.copy(categoryId = categoryId)
            saveEvent(updated)
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
            if (_selectedEvent.value?.id == eventId) {
                _selectedEvent.value = updated
            }
        }
    }

    // Renombra / recolorea una categoría existente. Refresca _categories síncrono
    // y recarga el mes para que los eventos que la usan se repinten al instante.
    fun updateCategory(id: Long, name: String, colorHex: String) {
        launchSaving {
            calendarRepository.updateCategory(id, name, colorHex)
            _categories.value = calendarRepository.observeCategories().first()
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
        }
    }

    fun deleteCategory(id: Long) {
        launchSaving {
            calendarRepository.deleteCategory(id)
            _categories.value = calendarRepository.observeCategories().first()
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
            // El esquema hace ON DELETE SET NULL; si el evento del detalle usaba
            // esta categoría, refleja el cambio en memoria.
            val sel = _selectedEvent.value
            if (sel?.categoryId == id) {
                _selectedEvent.value = calendarRepository.getEventById(sel.id) ?: sel.copy(categoryId = null)
            }
        }
    }

    // Métodos wrapper para NotesBridge
    fun observeNotesForEvent(eventId: Long): kotlinx.coroutines.flow.Flow<List<LinkedNoteSummary>> {
        return notesBridge.observeNotesForEvent(eventId)
    }

    fun createNoteLinkedToEvent(eventId: Long, title: String) {
        launchSaving {
            notesBridge.createNoteLinkedToEvent(eventId, title)
        }
    }

    fun observeNotebooks(): kotlinx.coroutines.flow.Flow<List<NotebookSummary>> {
        return notesBridge.observeNotebooks()
    }

    fun observeNotebooksForEvent(eventId: Long): kotlinx.coroutines.flow.Flow<List<NotebookSummary>> {
        return notesBridge.observeNotebooksForEvent(eventId)
    }

    fun createNotebook(name: String) {
        launchSaving {
            notesBridge.createNotebook(name)
        }
    }

    fun createNotebookLinkedToEvent(eventId: Long, name: String) {
        launchSaving {
            val notebookId = notesBridge.createNotebook(name)
            if (notebookId > 0) {
                notesBridge.linkNotebookToEvent(notebookId, eventId)
            }
        }
    }

    fun linkNoteToNotebook(noteId: Long, notebookId: Long) {
        launchSaving {
            notesBridge.linkNoteToNotebook(noteId, notebookId)
        }
    }

    fun linkNotebookToEvent(notebookId: Long, eventId: Long) {
        launchSaving {
            notesBridge.linkNotebookToEvent(notebookId, eventId)
        }
    }

    fun unlinkNotebookFromEvent(notebookId: Long, eventId: Long) {
        launchSaving {
            notesBridge.unlinkNotebookFromEvent(notebookId, eventId)
        }
    }

    fun createNoteLinkedToEventAndNotebook(eventId: Long, title: String, content: String = "", notebookId: Long? = null) {
        launchSaving {
            val noteId = notesBridge.createNoteLinkedToEvent(eventId, title, content)
            if (notebookId != null && noteId > 0) {
                notesBridge.linkNoteToNotebook(noteId, notebookId)
            }
        }
    }

    fun observeAllNotesForPicker(): kotlinx.coroutines.flow.Flow<List<LinkedNoteSummary>> {
        return notesBridge.observeAllNotesForPicker()
    }

    fun linkExistingNoteToEvent(noteId: Long, eventId: Long) {
        launchSaving {
            notesBridge.linkExistingNoteToEvent(noteId, eventId)
        }
    }

    fun updateNotebookName(notebookId: Long, name: String) {
        launchSaving {
            notesBridge.updateNotebookName(notebookId, name)
        }
    }

    fun unlinkNoteFromEvent(noteId: Long, eventId: Long) {
        launchSaving {
            notesBridge.unlinkNoteFromEvent(noteId, eventId)
        }
    }

    // Guarda síncrono contra la carrera de dos startDraftEvent() seguidos: launchSaving
    // suspende en saveEvent() antes de fijar _draftEvent, así que sin este flag dos taps
    // rápidos insertan dos placeholders y solo uno queda referenciado (el otro, huérfano).
    private var creatingDraft = false

    // Crea el evento borrador en BD con valores provisionales y lo expone en draftEvent,
    // para que CreateEventForm pueda vincular notas/carpetas de inmediato.
    fun startDraftEvent(startAt: Instant, endAt: Instant) {
        if (_draftEvent.value == null && creatingDraft) return
        if (_draftEvent.value == null) creatingDraft = true
        launchSaving {
            val existingDraft = _draftEvent.value
            if (existingDraft != null) {
                // Ya había un borrador abierto (el usuario cambió de día en el
                // calendario sin cancelar ni crear): solo se actualiza la fecha del
                // MISMO evento, sin borrar y recrear — así no se pierden las notas
                // ni carpetas ya vinculadas a este borrador.
                val updated = existingDraft.copy(startAt = startAt, endAt = endAt)
                saveEvent(updated)
                _draftEvent.value = updated
                loadEventsForCurrentMonth()
                loadUpcomingEvents()
                return@launchSaving
            }
            val placeholder = Event(
                id = 0L,
                title = "",
                startAt = startAt,
                endAt = endAt,
                categoryId = null,
                recurrenceRuleId = null,
                createdAt = Clock.System.now(),
                updatedAt = Clock.System.now(),
            )
            val id = saveEvent(placeholder)
            _draftEvent.value = placeholder.copy(id = id)
            creatingDraft = false
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
        }
    }

    // Descarta el borrador: elimina el evento (cascada elimina sus vínculos note_event/
    // notebook_event). Las notas y carpetas creadas durante el borrador NO se borran,
    // quedan como notas/carpetas sueltas en el módulo de Notas.
    fun discardDraftEvent() {
        creatingDraft = false
        val draft = _draftEvent.value ?: return
        _draftEvent.value = null
        launchSaving {
            deleteEvent(draft.id)
            // Recoge también cualquier placeholder huérfano de una carrera anterior.
            calendarRepository.purgeBlankDraftEvents()
            // observeEventsBetween es one-shot (no reactivo): hay que recargar el
            // mes a mano o el día se queda marcado con el evento borrador ya borrado.
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
        }
    }

    // Confirma el borrador con los datos finales del formulario.
    fun finalizeDraftEvent(
        title: String,
        startAt: Instant,
        endAt: Instant,
        categoryId: Long?,
    ) {
        val draft = _draftEvent.value ?: return
        launchSaving {
            saveEvent(
                draft.copy(
                    title = title,
                    startAt = startAt,
                    endAt = endAt,
                    categoryId = categoryId,
                )
            )
            _draftEvent.value = null
            loadEventsForCurrentMonth()
            loadUpcomingEvents()
            closeEventOverlay()
        }
    }

    // Para exportar a .ics: todos los eventos "base" (una fila por evento, sin
    // expandir recurrencias — a diferencia de GetEventsForMonth, que sí expande,
    // .ics necesita el evento maestro con su RRULE, no una fila por ocurrencia)
    // junto con las reglas de recurrencia que de verdad usan, indexadas por id.
    suspend fun getAllEventsWithRecurrenceRules(): Pair<List<Event>, Map<Long, RecurrenceRule>> {
        val allEvents = calendarRepository.observeAllEvents().first()
        val rules = allEvents
            .mapNotNull { it.recurrenceRuleId }
            .distinct()
            .mapNotNull { ruleId -> calendarRepository.getRecurrenceRuleById(ruleId)?.let { ruleId to it } }
            .toMap()
        return allEvents to rules
    }
}

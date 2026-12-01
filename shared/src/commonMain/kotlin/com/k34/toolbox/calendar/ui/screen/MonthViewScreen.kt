package com.k34.toolbox.calendar.ui.screen

import com.k34.toolbox.core.i18n.commonStrings
import com.k34.toolbox.core.util.formatHourMinute
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.onClick
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.ui.viewmodel.CalendarViewModel
import com.k34.toolbox.calendar.ui.screen.event_detail.EventDetailCard
import com.k34.toolbox.calendar.ui.screen.event_detail.dialogs.CreateEventForm
import com.k34.toolbox.calendar.ui.screen.event_detail.dialogs.SettingsCalendar
import com.k34.toolbox.calendar.i18n.calendarMainStrings
import com.k34.toolbox.core.bridge.LinkedNoteSummary
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.EmptyState
import com.k34.toolbox.core.components.fromHex
import com.k34.toolbox.core.components.SavingIndicator
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.designsystem.readableOn
import com.k34.toolbox.core.designsystem.K34Theme
import com.k34.toolbox.core.designsystem.K34ThemeMode
import com.k34.toolbox.core.util.parseDateTimeOrNull
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.koinInject
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_ajustes
import toolbox.shared.generated.resources.ic_arrow_left
import toolbox.shared.generated.resources.ic_calendar
import toolbox.shared.generated.resources.ic_arrow_right
import toolbox.shared.generated.resources.ic_check
import toolbox.shared.generated.resources.ic_view
import toolbox.shared.generated.resources.ic_menu_dots
import toolbox.shared.generated.resources.ic_note_folio
import toolbox.shared.generated.resources.ic_plus
import toolbox.shared.generated.resources.ic_settings
import toolbox.shared.generated.resources.ic_today
import java.time.YearMonth
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

// ========================================
// MAIN CALENDAR SCREEN COMPOSABLE
// ========================================
@Composable
fun MonthViewScreen(
    viewModel: CalendarViewModel = koinInject(),
) {
    val strings = calendarMainStrings()

    // State collections from ViewModel
    val currentMonth = viewModel.currentMonth.collectAsState()
    val eventsByDay = viewModel.eventsByDay.collectAsState()
    val selectedEvent = viewModel.selectedEvent.collectAsState()
    val selectedDate = viewModel.selectedDate.collectAsState()
    val firstDayOfWeek = viewModel.firstDayOfWeek.collectAsState()
    val upcomingEvents = viewModel.upcomingEvents.collectAsState()
    val categories = viewModel.categories.collectAsState()
    val draftEvent = viewModel.draftEvent.collectAsState()
    val isSaving = viewModel.isSaving.collectAsState()
    val allEvents = viewModel.allEvents.collectAsState()

    // Local state for showing Calendar Settings in the left column
    var showSettings by remember { mutableStateOf(false) }

    // El botón del ojo pone el panel derecho en "ver todos los eventos". Se apaga
    // en cuanto el usuario selecciona un día / un evento / abre el formulario.
    var showAllEvents by remember { mutableStateOf(false) }
    // Filtro de la lista "ver todo": buscador por título + categoría, se abren
    // desde un DropdownMenu anclado al mismo botón del ojo.
    var showEventFilterMenu by remember { mutableStateOf(false) }
    var eventSearchQuery by remember { mutableStateOf("") }
    var eventFilterCategoryId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(draftEvent.value, selectedEvent.value, selectedDate.value) {
        if (draftEvent.value != null || selectedEvent.value != null || selectedDate.value != null) {
            showAllEvents = false
            eventSearchQuery = ""
            eventFilterCategoryId = null
        }
    }

    // Campos locales del formulario de creación (el evento borrador en sí vive en el ViewModel)
    var formTitle by remember { mutableStateOf("") }
    var formStartDate by remember { mutableStateOf("") }
    var formStartTime by remember { mutableStateOf("") }
    var formEndDate by remember { mutableStateOf("") }
    var formEndTime by remember { mutableStateOf("") }
    var formSelectedCategoryId by remember { mutableStateOf<Long?>(null) }

    fun clearFormFields() {
        formTitle = ""
        formStartDate = ""
        formStartTime = ""
        formEndDate = ""
        formEndTime = ""
        formSelectedCategoryId = null
    }

    // Abre (o retarget-ea) el borrador de evento para `date`. Si ya había un
    // borrador en curso (el usuario está cambiando de día a mitad de creación,
    // no empezando de cero), NO se resetea título/hora/recordatorio/categoría —
    // solo la fecha cambia, sin perder nada de lo ya cargado.
    //
    // `date == null` = "crear sin día seleccionado": el formulario abre con los
    // campos de fecha vacíos para que el usuario los rellene. El evento borrador
    // aún necesita un instante en BD, así que se usa hoy como marcador; al
    // confirmar, finalizeDraftEvent usa las fechas reales del formulario.
    fun openDraftFor(date: LocalDate?) {
        if (draftEvent.value == null) {
            formTitle = ""
            formStartTime = "09:00"
            formEndTime = "10:00"
            formSelectedCategoryId = null
        }
        formStartDate = date?.toString() ?: ""
        formEndDate = date?.toString() ?: ""
        val placeholderDate = date ?: LocalDate(
            java.time.LocalDate.now().year,
            Month(java.time.LocalDate.now().monthValue),
            java.time.LocalDate.now().dayOfMonth
        )
        val startAt = parseDateTimeOrNull(placeholderDate.toString(), formStartTime)
        val endAt = parseDateTimeOrNull(placeholderDate.toString(), formEndTime)
        if (startAt != null && endAt != null) {
            viewModel.startDraftEvent(startAt, endAt)
        }
    }

    // Si se abandona la pantalla del calendario con CreateEventForm abierto (back del
    // SO, cambio de módulo) sin pulsar Cancelar/Crear, el evento borrador quedaría en BD
    // como evento vacío. Al salir de composición se descarta.
    DisposableEffect(Unit) {
        onDispose {
            if (viewModel.draftEvent.value != null) {
                viewModel.discardDraftEvent()
            }
        }
    }

    // ========================================
    // ROOT CONTAINER
    // ========================================
    Box(
        modifier = Modifier.fillMaxSize(),
    )
    {
        // ========================================
        // TWO-COLUMN LAYOUT: Calendar (2f) + Events (1f)
        // ========================================
        Row(
            modifier = Modifier.fillMaxSize()
                .padding(K34Spacing.md),
        ) {
            // ========================================
            // LEFT COLUMN: Calendar (weight 2f)
            // ========================================
            Column(modifier = Modifier.fillMaxHeight().weight(2f))
            {
              if (showSettings) {
                SettingsCalendar(
                    onBack = { showSettings = false },
                    viewModel = viewModel,
                )
              } else {
                // ========================================
                // SECTION 1: HEADER CARD WITH NAVIGATION
                // ========================================
                Card(
                    modifier =
                        Modifier.shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(28.dp),
                            clip = false
                        ).height(80.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    elevation = CardDefaults.cardElevation(16.dp),
                    border = BorderStroke( 1.dp,MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                )
                {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(K34Spacing.md),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous month button
                        IconButton(onClick = viewModel::previousMonth) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_arrow_left),
                                contentDescription = strings.previousMonthDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(24.dp)
                            )
                        }

                        // Month/Year text
                        Text(
                            text = "${commonStrings().monthName(currentMonth.value.month)} ${currentMonth.value.year}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = K34Spacing.md),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )

                        // Next month button
                        IconButton(onClick = viewModel::nextMonth) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_arrow_right),
                                contentDescription = strings.nextMonthDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(24.dp)
                            )
                        }

                        // Today button
                        IconButton(onClick = viewModel::goToToday) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_today),
                                contentDescription = strings.goToTodayDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(24.dp)
                            )
                        }

                        // Settings button
                        IconButton(onClick = { showSettings = true }) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_ajustes),
                                contentDescription = strings.settingsDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(24.dp)
                            )
                        }
                    }
                }

                  Spacer(modifier = Modifier.height(K34Spacing.md))

                // ========================================
                // SECTION 2: CALENDAR CARD (Headers + Grid)
                // ========================================
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp)
                        .fillMaxHeight(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(6.dp),
                    border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.outline)
                ){
                    // ========================================
                    // DAY HEADERS ROW (Mon, Tue, Wed...)
                    // ========================================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(brush = Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surfaceContainerLow,
                                    MaterialTheme.colorScheme.surface
                                )
                            ))
                            .border(1.dp, MaterialTheme.colorScheme.outline)
                            .padding(K34Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val dayHeadersOrdered = getDayHeadersInOrder(firstDayOfWeek.value, strings.dayHeaders)
                        dayHeadersOrdered.forEach { day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // ========================================
                    // CALENDAR GRID (6 weeks × 7 days)
                    // ========================================
                    // Desliza en la dirección de navegación (mes siguiente entra por la
                    // derecha, mes anterior por la izquierda) — refuerza qué botón se tocó,
                    // igual que un slide de página real.
                    AnimatedContent(
                        targetState = currentMonth.value,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        transitionSpec = {
                            val offsetSpec = spring<IntOffset>(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            )
                            if (targetState > initialState) {
                                (slideInHorizontally(offsetSpec) { it } + fadeIn(tween(200))) togetherWith
                                    (slideOutHorizontally(offsetSpec) { -it } + fadeOut(tween(150)))
                            } else {
                                (slideInHorizontally(offsetSpec) { -it } + fadeIn(tween(200))) togetherWith
                                    (slideOutHorizontally(offsetSpec) { it } + fadeOut(tween(150)))
                            }
                        },
                        label = "MonthGrid",
                    ) { month ->
                        val calendar = buildMonthCalendar(month, firstDayOfWeek.value)
                        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                            for (weekIndex in calendar.indices step 7) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    for (dayIndex in weekIndex until minOf(weekIndex + 7, calendar.size)) {
                                        val dayInfo = calendar[dayIndex]
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .padding(4.dp)
                                        ) {
                                            if (dayInfo.dayOfMonth > 0) {
                                                val dayEvents = eventsByDay.value[dayInfo.dayOfMonth] ?: emptyList()
                                                val dayEventChips = dayEvents.map { ev ->
                                                    DayEventChip(
                                                        title = ev.title,
                                                        categoryColorHex = ev.categoryId?.let { id ->
                                                            categories.value.find { it.id == id }?.colorHex
                                                        }
                                                    )
                                                }
                                                val date = LocalDate(
                                                    month.year,
                                                    Month(month.monthValue),
                                                    dayInfo.dayOfMonth,
                                                )
                                                val isSelected = selectedDate.value == date
                                                CalendarDayCard(
                                                    dayNumber = dayInfo.dayOfMonth,
                                                    isCurrentMonth = dayInfo.isCurrentMonth,
                                                    isToday = dayInfo.isToday,
                                                    isSelected = isSelected,
                                                    events = dayEventChips,
                                                    onClick = {
                                                        if (dayInfo.isCurrentMonth) {
                                                            // Clear event detail when selecting a new day
                                                            viewModel.clearSelectedEvent()

                                                            // Siempre marcar el día como seleccionado, tenga o no eventos
                                                            viewModel.selectDate(date)

                                                            if (dayEvents.isEmpty()) {
                                                                // Sin eventos: abrir el formulario de creación (borrador)
                                                                openDraftFor(date)
                                                            } else {
                                                                // Con eventos: no se crea borrador. Si había uno abierto
                                                                // (de un día vacío anterior) se descarta, si no queda
                                                                // huérfano y ese día parece "seleccionado" para siempre.
                                                                viewModel.discardDraftEvent()
                                                                clearFormFields()
                                                            }
                                                        }
                                                    }
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
              }
            }

            // RIGHT COLUMN - Events List (filtered by selected day)
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(K34Spacing.md, Alignment.CenterVertically)
            ) {

                // ========================================
                // EVENTS HEADER WITH ADD BUTTON
                // ========================================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .padding(horizontal = K34Spacing.md)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(28.dp),
                            clip = false
                        )
                        .clip(shape = RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border((
                                1.dp ),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            , shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = K34Spacing.md)
                    ,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = if (selectedDate.value != null)
                            strings.eventsForDay(selectedDate.value!!.day)
                        else
                            strings.eventsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                    )
                    Box {
                        IconButton(
                            onClick = {
                                // Cierra el formulario de creación / el detalle, muestra
                                // la lista completa de todos los eventos y abre el menú
                                // de búsqueda/filtro anclado a este mismo botón.
                                viewModel.discardDraftEvent()
                                clearFormFields()
                                viewModel.clearSelectedEvent()
                                viewModel.clearSelectedDate()
                                showAllEvents = true
                                showEventFilterMenu = true
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(painter = painterResource(Res.drawable.ic_view),
                                contentDescription = commonStrings().seeAll,
                                modifier= Modifier.size(18.dp) )
                        }
                        DropdownMenu(
                            expanded = showEventFilterMenu,
                            onDismissRequest = { showEventFilterMenu = false },
                        ) {
                            Box(modifier = Modifier.padding(horizontal = K34Spacing.md, vertical = K34Spacing.xs)) {
                                BorderlessField(
                                    value = eventSearchQuery,
                                    onValueChange = { eventSearchQuery = it },
                                    placeholder = strings.searchEventsPlaceholder,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.width(220.dp),
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(strings.allCategoriesFilterOption) },
                                trailingIcon = {
                                    if (eventFilterCategoryId == null) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_check),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                onClick = { eventFilterCategoryId = null },
                                contentPadding = PaddingValues(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
                                modifier = Modifier.height(32.dp),
                            )
                            categories.value.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(Color.fromHex(cat.colorHex), CircleShape)
                                        )
                                    },
                                    trailingIcon = {
                                        if (eventFilterCategoryId == cat.id) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_check),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        eventFilterCategoryId = if (eventFilterCategoryId == cat.id) null else cat.id
                                    },
                                    contentPadding = PaddingValues(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
                                    modifier = Modifier.height(32.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(K34Spacing.md))
                    IconButton(
                        onClick = {
                            openDraftFor(selectedDate.value)
                        },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(painter = painterResource(Res.drawable.ic_plus),
                            contentDescription = commonStrings().add,
                            modifier= Modifier.size(18.dp) )
                    }
                }


                // Panel derecho: todos los eventos (botón ojo) / eventos del día
                // seleccionado / próximos eventos.
                val displayedEvents = when {
                    showAllEvents -> allEvents.value.filter { event ->
                        (eventSearchQuery.isBlank() || event.title.contains(eventSearchQuery, ignoreCase = true)) &&
                            (eventFilterCategoryId == null || event.categoryId == eventFilterCategoryId)
                    }
                    selectedDate.value != null -> eventsByDay.value[selectedDate.value!!.day] ?: emptyList()
                    else -> upcomingEvents.value
                }

                // Show CreateEventForm if a draft event is open, otherwise show EventDetailCard or events list
                val currentDraftEvent = draftEvent.value
                val rightPanelKey = when {
                    currentDraftEvent != null -> "create"
                    selectedEvent.value != null -> "detail-${selectedEvent.value!!.id}"
                    displayedEvents.isEmpty() -> "empty"
                    else -> "list"
                }
                AnimatedContent(
                    targetState = rightPanelKey,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                            fadeOut(tween(140))
                    },
                    label = "RightPanel",
                ) {
                    when {
                        currentDraftEvent != null -> CreateEventForm(
                            event = currentDraftEvent,
                            title = formTitle,
                            startDate = formStartDate,
                            startTime = formStartTime,
                            endDate = formEndDate,
                            endTime = formEndTime,
                            selectedCalendarCategoryId = formSelectedCategoryId,
                            categories = categories.value,
                            onTitleChange = { formTitle = it },
                            onStartDateChange = { formStartDate = it },
                            onStartTimeChange = { formStartTime = it },
                            onEndDateChange = { formEndDate = it },
                            onEndTimeChange = { formEndTime = it },
                            onCalendarCategorySelect = { formSelectedCategoryId = it },
                            onAddCalendarCategory = { categoryName, categoryColor ->
                                viewModel.saveCategory(categoryName, categoryColor)
                            },
                            onCancel = {
                                viewModel.discardDraftEvent()
                                clearFormFields()
                            },
                            onCreate = {
                                val startAt = parseDateTimeOrNull(formStartDate, formStartTime)
                                val parsedEnd = parseDateTimeOrNull(formEndDate, formEndTime)
                                if (formTitle.isNotBlank() && startAt != null) {
                                    // Fin antes/igual que el inicio (o sin fecha de fin válida) → inicio + 30 min
                                    val endAt = if (parsedEnd == null || parsedEnd <= startAt) {
                                        startAt + 30.minutes
                                    } else {
                                        parsedEnd
                                    }
                                    viewModel.finalizeDraftEvent(
                                        title = formTitle,
                                        startAt = startAt,
                                        endAt = endAt,
                                        categoryId = formSelectedCategoryId,
                                    )
                                    clearFormFields()
                                }
                            },
                            viewModel = viewModel
                        )

                        selectedEvent.value != null -> EventDetailCard(
                            event = selectedEvent.value!!,
                            viewModel = viewModel,
                            onClose = {
                                viewModel.clearSelectedEvent()
                            }
                        )

                        displayedEvents.isEmpty() -> EmptyState(
                            icon = Res.drawable.ic_calendar,
                            message = if (selectedDate.value != null)
                                strings.noEventsThisDay
                            else
                                strings.noUpcomingEvents,
                        )

                        else -> Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm),
                            modifier = Modifier.verticalScroll(ScrollState(0))) {
                            displayedEvents.forEach { event ->
                                val category = event.categoryId?.let { catId ->
                                    categories.value.find { it.id == catId }
                                }
                                val linkedNotes by viewModel.observeNotesForEvent(event.id)
                                    .collectAsState(emptyList())
                                Box(modifier = Modifier.padding(horizontal = K34Spacing.md)) {
                                    EventCard(
                                        title = event.title,
                                        date = event.startAt.toLocalDateTime(TimeZone.UTC).date.toString(),
                                        time = formatTimeRange(event.startAt, event.endAt),
                                        categoryName = category?.name,
                                        categoryColorHex = category?.colorHex,
                                        noteTitle = linkedNotes.firstOrNull()?.title,
                                        onClick = {
                                            // Select event to show EventDetailCard instead of opening dialog
                                            viewModel.selectEvent(event)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SavingIndicator(
            isSaving = isSaving.value,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(K34Spacing.md),
        )


    }

    // ========================================
    // EVENT DETAIL OVERLAY (Create/Edit/Delete) - DISABLED: Using CreateEventForm instead
    // ========================================
    // EventDetailOverlay is now replaced by CreateEventForm in the RIGHT COLUMN
    // if (showEventOverlay.value) {
    //     EventDetailOverlay(...)
    // }
}

// ========================================
// HELPER DATA CLASSES & FUNCTIONS
// ========================================

// Data class to represent calendar grid cells
private data class DayInfo(
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
)

// Builds the calendar grid for the month, including padding days from previous/next months
// This function respects the firstDayOfWeek setting (Monday or Sunday)
private fun buildMonthCalendar(yearMonth: YearMonth, firstDayOfWeek: String): List<DayInfo> {
    val days = mutableListOf<DayInfo>()
    val firstDay = LocalDate(yearMonth.year, Month(yearMonth.monthValue), 1)
    val lastDay = LocalDate(
        if (yearMonth.monthValue == 12) yearMonth.year + 1 else yearMonth.year,
        Month(if (yearMonth.monthValue == 12) 1 else yearMonth.monthValue + 1),
        1,
    ).minus(DatePeriod(days = 1))

    val today = getCurrentDate()

    // Calculate start day based on firstDayOfWeek setting
    val firstDayOrdinal = if (firstDayOfWeek == "SUNDAY") 6 else 0  // Sunday=6, Monday=0
    val currentDayOrdinal = firstDay.dayOfWeek.ordinal
    val startDay = ((currentDayOrdinal - firstDayOrdinal + 7) % 7) + 1

    for (i in 1 until startDay) {
        days.add(DayInfo(dayOfMonth = -1, isCurrentMonth = false, isToday = false))
    }

    // Add days of current month
    var current = firstDay
    while (current <= lastDay) {
        days.add(
            DayInfo(
                dayOfMonth = current.day,
                isCurrentMonth = true,
                isToday = current == today,
            )
        )
        current = current.plus(DatePeriod(days = 1))
    }

    // Add padding from next month to fill grid
    while (days.size % 7 != 0) {
        days.add(DayInfo(dayOfMonth = -1, isCurrentMonth = false, isToday = false))
    }

    return days
}

// Returns day headers (localized, Monday-first as passed in) reordered based on firstDayOfWeek setting
private fun getDayHeadersInOrder(firstDayOfWeek: String, dayHeaders: List<String>): List<String> {
    return if (firstDayOfWeek == "SUNDAY") {
        listOf(dayHeaders[6]) + dayHeaders.subList(0, 6)
    } else {
        dayHeaders
    }
}

// Gets the current date as a LocalDate
private fun getCurrentDate(): LocalDate {
    return java.time.LocalDate.now().let { javaDate ->
        LocalDate(javaDate.year, Month(javaDate.monthValue), javaDate.dayOfMonth)
    }
}


// "09:00 – 10:00" (o solo "09:00" si empieza y acaba a la misma hora)
private fun formatTimeRange(startAt: kotlin.time.Instant, endAt: kotlin.time.Instant): String {
    val start = formatHourMinute(startAt)
    val end = formatHourMinute(endAt)
    return if (end == start) start else "$start – $end"
}

// ========================================
// COMPOSABLE COMPONENTS
// ========================================

// EventCard: tarjeta compacta de evento para la lista lateral.
// Muestra: título, categoría (si la hay, tiñe el fondo de la tarjeta con su
// color), título de la primera nota vinculada (si la hay), y fecha + hora.
@Composable
fun EventCard(
    title: String,
    date: String,
    time: String,
    categoryName: String? = null,
    categoryColorHex: String? = null,
    noteTitle: String? = null,
    onClick: () -> Unit = {}
)
{
    val categoryColor = categoryColorHex?.let { Color.fromHex(it) }
    val hasCategory = categoryColor != null

    // Con categoría: el relleno es el color de la categoría (dos matices para dar
    // profundidad) y el texto pasa a un tono fijo legible según su luminancia —
    // así funciona tanto con los pasteles nuevos como con categorías antiguas
    // guardadas con colores más saturados.
    val onCategory = when {
        categoryColor == null -> MaterialTheme.colorScheme.onSurface
        categoryColor.luminance() > 0.45f -> Color(0xFF23282F)
        else -> Color(0xFFF5F5F5)
    }
    val metaColor = if (hasCategory) onCategory.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant

    CutCornerSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerSize = 8.dp,
        elevation = 6.dp,
        gradientColors = if (categoryColor != null) {
            listOf(lerp(categoryColor, Color.White, 0.10f), lerp(categoryColor, Color.Black, 0.06f))
        } else {
            listOf(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.colorScheme.surface)
        },
        borderColor = if (categoryColor != null) {
            lerp(categoryColor, Color.Black, 0.22f)
        } else {
            MaterialTheme.colorScheme.outline
        },
        contentPadding = K34Spacing.md,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)
        ) {
            // Título + chip de categoría
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = onCategory,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )
                if (categoryName != null) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = onCategory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                        modifier = Modifier
                            .padding(start = K34Spacing.sm)
                            .background(
                                onCategory.copy(alpha = 0.12f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = K34Spacing.xs, vertical = 2.dp)
                    )
                }
            }

            // Título de la primera nota vinculada
            if (!noteTitle.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_note_folio),
                        contentDescription = null,
                        tint = metaColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = noteTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = metaColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                        modifier = Modifier.padding(start = K34Spacing.xs)
                    )
                }
            }

            // Fecha + hora
            Text(
                text = if (time.isBlank()) date else "$date · $time",
                style = MaterialTheme.typography.labelSmall,
                color = metaColor,
                maxLines = 1
            )
        }
    }
}


// Un evento tal como se pinta en una celda del calendario: título + color de su
// categoría (para subrayarlo), o null si no tiene categoría.
data class DayEventChip(
    val title: String,
    val categoryColorHex: String?,
)

// CalendarDayCard: celda de día del grid.
// - Número del día (centrado si el día está vacío; arriba-derecha y pequeño si tiene eventos)
// - Hasta 2 títulos de evento, cada uno subrayado con el color de su categoría
// - "+N" si hay más eventos ese día
// - Resalta hoy / día seleccionado / días con evento con color de fondo y borde
@Composable
fun CalendarDayCard(
    dayNumber: Int,
    isCurrentMonth: Boolean = true,
    isToday: Boolean = false,
    isSelected: Boolean = false,
    events: List<DayEventChip> = emptyList(),
    onClick: () -> Unit = {}
) {
    val hasEvents = events.isNotEmpty()
    // Es una app de mouse: un hover sutil (borde + elevación) da feedback antes
    // del click, en vez de que el día solo reaccione al soltar.
    val hoverInteraction = remember { MutableInteractionSource() }
    val isHovered by hoverInteraction.collectIsHoveredAsState()

    val scheme = MaterialTheme.colorScheme

    // Si TODOS los eventos con categoría del día comparten color, el día se tiñe
    // con ese color; si hay categorías mezcladas (o ninguna), se usa el acento.
    val dominantCategory: Color? = run {
        val cols = events.mapNotNull { it.categoryColorHex }.distinct()
        if (cols.size == 1) Color.fromHex(cols.first()) else null
    }

    // Fondo (gradiente vertical sutil) + borde por estado. Todo derivado de la
    // paleta del tema (cian + navy), sin roles Material sin definir como tertiary.
    val (targetGradientStart, targetGradientEnd, targetBorderColor) = when {
        isSelected -> Triple(
            scheme.primary.copy(alpha = 0.06f),
            scheme.surface,
            scheme.primary, // borde cian sólido, más grueso — distingue de "hoy"
        )
        isToday -> Triple(
            scheme.primary.copy(alpha = 0.14f),
            scheme.primaryContainer.copy(alpha = 0.10f),
            scheme.primary,
        )
        hasEvents && dominantCategory != null -> Triple(
            dominantCategory.copy(alpha = 0.12f),
            scheme.surface,
            dominantCategory.copy(alpha = 0.40f),
        )
        hasEvents -> Triple(
            scheme.primary.copy(alpha = 0.05f),
            scheme.surface,
            scheme.primary.copy(alpha = 0.22f),
        )
        isHovered && isCurrentMonth -> Triple(
            scheme.surfaceVariant,
            scheme.surface,
            scheme.onSurfaceVariant.copy(alpha = 0.5f),
        )
        else -> Triple(
            scheme.surfaceVariant,
            scheme.surface,
            scheme.outline,
        )
    }

    // Los colores de selección/hoy/con-evento/hover cruzan suavemente en vez de
    // saltar, así navegar el grid con el mouse o el teclado se siente continuo.
    val gradientStart by animateColorAsState(targetGradientStart, label = "DayGradientStart")
    val gradientEnd by animateColorAsState(targetGradientEnd, label = "DayGradientEnd")
    val borderColor by animateColorAsState(targetBorderColor, label = "DayBorderColor")
    val baseElevation = if (isToday) 12.dp else 8.dp
    val hoverElevationBoost by animateDpAsState(
        targetValue = if (isHovered && isCurrentMonth && !isSelected) 4.dp else 0.dp,
        label = "DayHoverElevation",
    )

    CutCornerSurface(
        modifier = Modifier.fillMaxWidth().fillMaxHeight().hoverable(hoverInteraction, enabled = isCurrentMonth),
        cornerSize = 8.dp,
        elevation = baseElevation + hoverElevationBoost,
        gradientColors = listOf(gradientStart, gradientEnd),
        borderColor = borderColor,
        borderWidth = if (isSelected) 3.dp else 2.dp,
        contentPadding = K34Spacing.sm,
        onClick = onClick,
        clickEnabled = isCurrentMonth,
    ) {
        if (hasEvents) {
            // Layout con eventos: número del día arriba-derecha (pequeño), lista debajo
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = dayNumber.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alpha(if (isCurrentMonth) 0.7f else 0.4f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth().weight(1f)
                        .padding(horizontal = 4.dp)
                        .alpha(if (isCurrentMonth) 1f else 0.6f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val shown = events.take(2)
                    shown.forEach { ev ->
                        val catColor = ev.categoryColorHex?.let { Color.fromHex(it) }

                        // Pill translúcido: fondo = color de la categoría al 22 % (o un
                        // gris neutro si no tiene), texto = el mismo color, oscurecido
                        // (tema claro) o aclarado (oscuro) hasta 4,5:1 sobre el fondo
                        // real del pill: los pasteles de categoría sobre blanco daban 1,4:1.
                        val chipBg = catColor?.copy(alpha = 0.22f)
                            ?: scheme.onSurfaceVariant.copy(alpha = 0.12f)
                        val chipBackgrounds = listOf(
                            chipBg.compositeOver(scheme.surface),
                            chipBg.compositeOver(targetGradientStart.compositeOver(scheme.surface)),
                        )
                        val chipText = readableOn(
                            catColor ?: if (isToday) scheme.primary else scheme.onSurface,
                            chipBackgrounds,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(chipBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ev.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = chipText,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false,
                            )
                        }
                    }
                    if (events.size > shown.size) {
                        Text(
                            text = "+${events.size - shown.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            // Layout without event: centered day number
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = if (isToday)
                    MaterialTheme.colorScheme.primary
                else if (isCurrentMonth)
                    MaterialTheme.colorScheme.onSurface
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alpha(if (isCurrentMonth) 1f else 0.5f)
            )
        }
    }
}

// ========================================
// HELPER FUNCTIONS
// ========================================



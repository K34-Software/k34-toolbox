package com.k34.toolbox.calendar.i18n

import com.k34.toolbox.core.util.DateNameStyle
import com.k34.toolbox.core.util.dayOfWeekName
import java.time.DayOfWeek
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.k34.toolbox.core.i18n.AppLanguage
import com.k34.toolbox.core.i18n.LocalAppLanguage

/// Textos de las pantallas principales de Calendario: MonthViewScreen,
/// EventDetailCard, SettingsCalendar y CreateEventForm.
data class CalendarMainStrings(
    // MonthViewScreen
    val previousMonthDescription: String,
    val nextMonthDescription: String,
    val goToTodayDescription: String,
    val settingsDescription: String,
    val dayHeaders: List<String>,
    val eventsForDay: (day: Int) -> String,
    val eventsTitle: String,
    val noEventsThisDay: String,
    val noUpcomingEvents: String,
    val searchEventsPlaceholder: String,
    val allCategoriesFilterOption: String,

    // Compartidos entre EventDetailCard y CreateEventForm
    val start: String,
    val end: String,
    val cancel: String,
    val save: String,
    val noLinkedNotes: String,
    val colorLabel: String,
    val categoryNamePlaceholder: String,

    // EventDetailCard — borrado de evento
    val deleteEventDescription: String,
    val deleteEventTitle: String,
    val deleteEventMessage: (title: String) -> String,
    val deleteEventConfirm: String,

    // CreateEventForm — aviso de campos obligatorios
    val missingFieldsTitle: String,
    val missingFieldsMessage: String,
    val missingFieldsConfirm: String,

    // EventDetailCard — editar / borrar categoría
    val editCategoryDescription: String,
    val deleteCategoryDescription: String,
    val editCategoryTitle: String,
    val deleteCategoryTitle: String,
    val deleteCategoryMessage: (name: String) -> String,

    // CreateEventForm
    val eventTitleLabel: String,
    val eventTitlePlaceholder: String,
    val categoryLabel: String,
    val noCategories: String,
    val newCategory: String,
    val addCategoryButton: String,
    val removeCategoryButton: String,
    val createEventButton: String,

    // SettingsCalendar
    val calendarSettingsTitle: String,
    val backToCalendarDescription: String,
    val firstDayOfWeekLabel: String,
    val weekdayName: (code: String) -> String,
    val addCategoryLabel: String,
    val createCategoryButton: String,
    val categoriesLabel: String,
    val exportSectionLabel: String,
    val exportIcsButton: String,
    val exportDialogTitle: String,
    val exportSuccessMessage: (count: Int, fileName: String) -> String,
    val exportErrorMessage: (error: String?) -> String,
)

private val calendarMainStringsEs = CalendarMainStrings(
    previousMonthDescription = "Mes anterior",
    nextMonthDescription = "Mes siguiente",
    goToTodayDescription = "Ir a hoy",
    settingsDescription = "Configuración",
    dayHeaders = DayOfWeek.entries.map { dayOfWeekName(it, AppLanguage.ES, DateNameStyle.SHORT) },
    eventsForDay = { day -> "Eventos del $day" },
    eventsTitle = "Eventos",
    noEventsThisDay = "Sin eventos en este día",
    noUpcomingEvents = "No hay eventos próximos",
    searchEventsPlaceholder = "Buscar por título...",
    allCategoriesFilterOption = "Todas las categorías",

    start = "Inicio",
    end = "Fin",
    cancel = "Cancelar",
    save = "Guardar",
    noLinkedNotes = "Sin notas enlazadas",
    colorLabel = "Color",
    categoryNamePlaceholder = "Nombre de la categoría",

    deleteEventDescription = "Eliminar evento",
    deleteEventTitle = "Eliminar evento",
    deleteEventMessage = { title ->
        if (title.isBlank()) "¿Seguro que quieres eliminar este evento? Esta acción no se puede deshacer."
        else "¿Seguro que quieres eliminar «$title»? Esta acción no se puede deshacer."
    },
    deleteEventConfirm = "Eliminar",

    missingFieldsTitle = "Faltan datos",
    missingFieldsMessage = "Para crear el evento necesitas el título y la fecha y hora de inicio.",
    missingFieldsConfirm = "Entendido",

    editCategoryDescription = "Editar categoría",
    deleteCategoryDescription = "Eliminar categoría",
    editCategoryTitle = "Editar categoría",
    deleteCategoryTitle = "Eliminar categoría",
    deleteCategoryMessage = { name ->
        "¿Seguro que quieres eliminar la categoría «$name»? Los eventos que la usan quedarán sin categoría."
    },

    eventTitleLabel = "Título del evento",
    eventTitlePlaceholder = "Ej: Reunión de equipo",
    categoryLabel = "Categoría",
    noCategories = "Sin categorías",
    newCategory = "Nueva categoría",
    addCategoryButton = "+ Añadir categoría",
    removeCategoryButton = "Sin categoría",
    createEventButton = "Crear Evento",

    calendarSettingsTitle = "Configuración de calendario",
    backToCalendarDescription = "Volver al calendario",
    firstDayOfWeekLabel = "Primer día de la semana",
    weekdayName = { code -> dayOfWeekName(DayOfWeek.valueOf(code), AppLanguage.ES) },
    addCategoryLabel = "Agregar categoría",
    createCategoryButton = "Crear categoría",
    categoriesLabel = "Categorías",
    exportSectionLabel = "Exportar",
    exportIcsButton = "Exportar a .ics",
    exportDialogTitle = "Guardar calendario como .ics",
    exportSuccessMessage = { count, fileName -> "Exportado $count eventos a $fileName" },
    exportErrorMessage = { error -> "Error al exportar: $error" },
)

private val calendarMainStringsEn = CalendarMainStrings(
    previousMonthDescription = "Previous month",
    nextMonthDescription = "Next month",
    goToTodayDescription = "Go to today",
    settingsDescription = "Settings",
    dayHeaders = DayOfWeek.entries.map { dayOfWeekName(it, AppLanguage.EN, DateNameStyle.SHORT) },
    eventsForDay = { day -> "Events for day $day" },
    eventsTitle = "Events",
    noEventsThisDay = "No events on this day",
    noUpcomingEvents = "No upcoming events",
    searchEventsPlaceholder = "Search by title...",
    allCategoriesFilterOption = "All categories",

    start = "Start",
    end = "End",
    cancel = "Cancel",
    save = "Save",
    noLinkedNotes = "No linked notes",
    colorLabel = "Color",
    categoryNamePlaceholder = "Category name",

    deleteEventDescription = "Delete event",
    deleteEventTitle = "Delete event",
    deleteEventMessage = { title ->
        if (title.isBlank()) "Are you sure you want to delete this event? This action cannot be undone."
        else "Are you sure you want to delete \"$title\"? This action cannot be undone."
    },
    deleteEventConfirm = "Delete",

    missingFieldsTitle = "Missing information",
    missingFieldsMessage = "To create the event you need a title and a start date and time.",
    missingFieldsConfirm = "Got it",

    editCategoryDescription = "Edit category",
    deleteCategoryDescription = "Delete category",
    editCategoryTitle = "Edit category",
    deleteCategoryTitle = "Delete category",
    deleteCategoryMessage = { name ->
        "Delete the category \"$name\"? Events using it will be left without a category."
    },

    eventTitleLabel = "Event title",
    eventTitlePlaceholder = "E.g.: Team meeting",
    categoryLabel = "Category",
    noCategories = "No categories",
    newCategory = "New category",
    addCategoryButton = "+ Add category",
    removeCategoryButton = "No category",
    createEventButton = "Create Event",

    calendarSettingsTitle = "Calendar Settings",
    backToCalendarDescription = "Back to calendar",
    firstDayOfWeekLabel = "First Day of Week",
    weekdayName = { code -> dayOfWeekName(DayOfWeek.valueOf(code), AppLanguage.EN) },
    addCategoryLabel = "Add Category",
    createCategoryButton = "Create Category",
    categoriesLabel = "Categories",
    exportSectionLabel = "Export",
    exportIcsButton = "Export to .ics",
    exportDialogTitle = "Save calendar as .ics",
    exportSuccessMessage = { count, fileName -> "Exported $count events to $fileName" },
    exportErrorMessage = { error -> "Export failed: $error" },
)

@Composable
@ReadOnlyComposable
fun calendarMainStrings(): CalendarMainStrings =
    if (LocalAppLanguage.current == AppLanguage.EN) calendarMainStringsEn else calendarMainStringsEs

package com.k34.toolbox.calendar.ui.screen.event_detail.dialogs

import com.k34.toolbox.core.i18n.commonStrings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.repository.CalendarCategory
import com.k34.toolbox.core.designsystem.K34Spacing
import androidx.compose.material3.IconButton
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.k34.toolbox.calendar.ui.screen.event_detail.components.NotebooksSection
import com.k34.toolbox.calendar.ui.screen.event_detail.components.LooseNotesSection
import com.k34.toolbox.calendar.ui.screen.event_detail.components.NotesMenuHeader
import com.k34.toolbox.calendar.ui.screen.event_detail.components.SelectNoteDialog
import com.k34.toolbox.calendar.ui.viewmodel.CalendarViewModel
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.ColorSwatchRow
import com.k34.toolbox.core.components.ConfirmDialog
import com.k34.toolbox.core.components.CutCornerButton
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.EmptyState
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_note_folio
import com.k34.toolbox.core.components.K34_CATEGORY_COLOR_OPTIONS
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.components.fromHex
import com.k34.toolbox.calendar.i18n.calendarMainStrings
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.ic_close
import toolbox.shared.generated.resources.ic_delete
import toolbox.shared.generated.resources.ic_edit

// Revelado de secciones (categoría nueva, formularios inline): sin rebote, es una
// aparición utilitaria, no un gesto con momentum. Mismo spec que EventDetailCard
// para que ambas pantallas se sientan como una sola (consistencia espacial).
private val sectionRevealEnter = expandVertically(
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
) + fadeIn(tween(200))
private val sectionRevealExit = shrinkVertically(
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
) + fadeOut(tween(150))

/// Formulario de creación de evento. Opera sobre un evento "borrador" ya persistido
/// en base de datos (creado por el ViewModel antes de mostrar este formulario), así
/// las notas y carpetas se vinculan en vivo con los mismos métodos que EventDetailCard.
@Composable
fun CreateEventForm(
    event: Event,
    title: String,
    startDate: String,
    startTime: String,
    endDate: String,
    endTime: String,
    selectedCalendarCategoryId: Long?,
    categories: List<CalendarCategory>,
    onTitleChange: (String) -> Unit,
    onStartDateChange: (String) -> Unit,
    onStartTimeChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
    onEndTimeChange: (String) -> Unit,
    onCalendarCategorySelect: (Long?) -> Unit,
    onAddCalendarCategory: (String, String) -> Unit,
    onCancel: () -> Unit,
    onCreate: () -> Unit,
    viewModel: CalendarViewModel,
) {
    val strings = calendarMainStrings()
    var showAddCalendarCategory by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryColor by remember { mutableStateOf("FF5722") }
    // Aviso cuando se intenta crear sin título o sin fecha/hora de inicio.
    var showMissingFieldsDialog by remember { mutableStateOf(false) }
    // null = el formulario crea una categoría nueva; != null = edita esa categoría.
    var editingCategoryId by remember { mutableStateOf<Long?>(null) }
    var categoryPendingDelete by remember { mutableStateOf<CalendarCategory?>(null) }

    // Notas y carpetas del evento borrador, en vivo desde la BD (igual que EventDetailCard)
    val linkedNotes by viewModel.observeNotesForEvent(event.id).collectAsState(emptyList())
    val notebooks by viewModel.observeNotebooksForEvent(event.id).collectAsState(emptyList())
    val allNotebooks by viewModel.observeNotebooks().collectAsState(emptyList())
    val allNotes by viewModel.observeAllNotesForPicker().collectAsState(emptyList())

    var newNoteTitle by remember { mutableStateOf("") }
    var newNoteContent by remember { mutableStateOf("") }
    var newNotebookName by remember { mutableStateOf("") }
    var selectedNotebookIdForNewNote by remember { mutableStateOf<Long?>(null) }
    var showNotebookDropdown by remember { mutableStateOf(false) }

    var showNewNoteForm by remember { mutableStateOf(false) }
    var showNewNotebookForm by remember { mutableStateOf(false) }
    var showFolderMenu by remember { mutableStateOf(false) }
    var showNotesSueltasMenu by remember { mutableStateOf(false) }
    var showNotesMenu by remember { mutableStateOf(false) }
    var showSelectNoteDialog by remember { mutableStateOf(false) }

    // Agrupar notas por notebook: las notas sin notebook (null) son "sueltas"
    val notesByNotebook = linkedNotes.groupBy { it.notebookId }
    val looseNotes = notesByNotebook[null] ?: emptyList()
    val notesInNotebooks = notesByNotebook.filter { it.key != null }

    // Carpetas a mostrar: las vinculadas oficialmente al evento (notebooks), más
    // cualquiera que tenga al menos una nota vinculada individualmente al evento
    // aunque la carpeta en sí no esté vinculada — así seleccionar UNA nota de una
    // carpeta no arrastra visualmente el resto de notas de esa carpeta.
    val notebooksToShow = (notebooks.map { it.id }.toSet() + notesInNotebooks.keys.filterNotNull())
        .mapNotNull { id -> notebooks.find { it.id == id } ?: allNotebooks.find { it.id == id } }

    CutCornerSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = K34Spacing.md)
        ,
        gradientColors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surfaceContainerLow
        ),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(K34Spacing.md),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Título
           Row(verticalAlignment = Alignment.CenterVertically,
               horizontalArrangement = Arrangement.Center){
               Spacer(modifier = Modifier.weight(1f))
            IconButton(
                modifier = Modifier.size(18.dp),
                onClick = {
                        // Cerrar directamente si no hay cambios
                    onCancel()
                },
            ) {
                Icon(painter = painterResource(Res.drawable.ic_close),
                    contentDescription = commonStrings().close,
                    modifier = Modifier.size(18.dp))
            }}
            Spacer(modifier = Modifier.fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline))

            Text(strings.eventTitleLabel, style = MaterialTheme.typography.labelLarge,
                textDecoration = TextDecoration.Underline)
            BorderlessField(
                value = title,
                onValueChange = onTitleChange,
                placeholder = strings.eventTitlePlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
            )

            // Fecha y Hora de Inicio
            Text(strings.start, style = MaterialTheme.typography.labelLarge,
                textDecoration = TextDecoration.Underline)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                BorderlessField(
                    value = startDate,
                    onValueChange = onStartDateChange,
                    placeholder = "YYYY-MM-DD",
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                BorderlessField(
                    value = startTime,
                    onValueChange = onStartTimeChange,
                    placeholder = "HH:mm",
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(0.6f)
                )
            }

            // Fecha y Hora de Fin
            Text(strings.end, style = MaterialTheme.typography.labelLarge,
                textDecoration = TextDecoration.Underline)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                BorderlessField(
                    value = endDate,
                    onValueChange = onEndDateChange,
                    placeholder = "YYYY-MM-DD",
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                BorderlessField(
                    value = endTime,
                    onValueChange = onEndTimeChange,
                    placeholder = "HH:mm",
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(0.6f)
                )
            }

            // Categoría
            Text(strings.categoryLabel, style = MaterialTheme.typography.labelLarge,
                textDecoration = TextDecoration.Underline)

            categoryPendingDelete?.let { cat ->
                ConfirmDialog(
                    title = strings.deleteCategoryTitle,
                    message = strings.deleteCategoryMessage(cat.name),
                    confirmText = strings.deleteEventConfirm,
                    cancelText = strings.cancel,
                    isDestructive = true,
                    onConfirm = {
                        viewModel.deleteCategory(cat.id)
                        if (selectedCalendarCategoryId == cat.id) onCalendarCategorySelect(null)
                        if (editingCategoryId == cat.id) {
                            editingCategoryId = null
                            showAddCalendarCategory = false
                            newCategoryName = ""
                            newCategoryColor = "FF5722"
                        }
                        categoryPendingDelete = null
                    },
                    onCancel = { categoryPendingDelete = null },
                )
            }

            if (categories.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = strings.noCategories)
                }
            } else {
                categories.forEach { category ->
                    val isSelected = selectedCalendarCategoryId == category.id
                    SelectableOptionRow(
                        isSelected = isSelected,
                        onClick = { onCalendarCategorySelect(category.id) },
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(end = K34Spacing.sm)
                                .background(
                                    Color.fromHex(category.colorHex),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(4.dp)
                        )
                        Text(
                            category.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                editingCategoryId = category.id
                                newCategoryName = category.name
                                newCategoryColor = category.colorHex.removePrefix("#")
                                showAddCalendarCategory = true
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_edit),
                                contentDescription = strings.editCategoryDescription,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.size(K34Spacing.sm))
                        IconButton(
                            onClick = { categoryPendingDelete = category },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_delete),
                                contentDescription = strings.deleteCategoryDescription,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = showAddCalendarCategory,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "AddCategoryToggle",
            ) { isAdding ->
                if (isAdding) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerLow,
                                RoundedCornerShape(6.dp)
                            )
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(K34Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)
                    ) {
                        Text(
                            if (editingCategoryId != null) strings.editCategoryTitle else strings.newCategory,
                            style = MaterialTheme.typography.labelMedium,
                        )

                        BorderlessField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            placeholder = strings.categoryNamePlaceholder,
                            textStyle = MaterialTheme.typography.bodySmall
                        )

                        Text(strings.colorLabel, style = MaterialTheme.typography.labelSmall)
                        ColorSwatchRow(
                            colorOptions = K34_CATEGORY_COLOR_OPTIONS,
                            selectedColor = newCategoryColor,
                            onColorSelected = { newCategoryColor = it },
                            checkTextStyle = MaterialTheme.typography.labelSmall,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showAddCalendarCategory = false
                                    editingCategoryId = null
                                    newCategoryName = ""
                                    newCategoryColor = "FF5722"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.cancel)
                            }
                            Button(
                                onClick = {
                                    if (newCategoryName.isNotBlank() && newCategoryColor.isNotBlank()) {
                                        val editId = editingCategoryId
                                        if (editId != null) {
                                            viewModel.updateCategory(editId, newCategoryName, newCategoryColor)
                                        } else {
                                            onAddCalendarCategory(newCategoryName, newCategoryColor)
                                        }
                                        editingCategoryId = null
                                        newCategoryName = ""
                                        newCategoryColor = "FF5722"
                                        showAddCalendarCategory = false
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.save)
                            }
                        }
                    }
                } else {


                     Row(modifier = Modifier.fillMaxWidth()
                        , verticalAlignment = Alignment.CenterVertically
                        , horizontalArrangement = Arrangement.spacedBy(K34Spacing.md)) {
                        Text(
                            strings.addCategoryButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable {
                                    editingCategoryId = null
                                    newCategoryName = ""
                                    newCategoryColor = "FF5722"
                                    showAddCalendarCategory = true
                                }
                                .padding(vertical = K34Spacing.xs),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )
                        // Solo si el evento tiene una categoría seleccionada ahora mismo.
                        if (selectedCalendarCategoryId != null) {
                            Text(
                                text = strings.removeCategoryButton,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clickable { onCalendarCategorySelect(null) }
                                    .padding(vertical = K34Spacing.xs),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }
                    }






                }
            }

            // Encabezado de sección de notas: muestra contador y menú para crear
            NotesMenuHeader(
                linkedNotesCount = linkedNotes.size,
                showNotesMenu = showNotesMenu,
                onMenuToggle = { showNotesMenu = !showNotesMenu },
                onNewNotebook = { showNewNotebookForm = true },
                onNewNote = { showNewNoteForm = true },
                onSelectNote = { showSelectNoteDialog = true }
            )

            if (linkedNotes.isEmpty() && !showNewNoteForm && !showNewNotebookForm) {
                EmptyState(icon = Res.drawable.ic_note_folio, message = strings.noLinkedNotes)
            }

            // Crear carpeta — diálogo modal (CutCornerDialog), montado solo si toca
            if (showNewNotebookForm) {
                CreateNotebookForm(
                    notebookName = newNotebookName,
                    onNameChange = { newNotebookName = it },
                    onCancel = {
                        showNewNotebookForm = false
                        newNotebookName = ""
                    },
                    onCreate = {
                        if (newNotebookName.isNotBlank()) {
                            viewModel.createNotebookLinkedToEvent(event.id, newNotebookName)
                            newNotebookName = ""
                            showNewNotebookForm = false
                        }
                    }
                )
            }
            // Diálogo de selección de notas existentes
            AnimatedVisibility(visible = showSelectNoteDialog, enter = sectionRevealEnter, exit = sectionRevealExit) {
                SelectNoteDialog(
                    allNotes = allNotes,
                    allNotebooks = allNotebooks,
                    linkedNoteIds = linkedNotes.map { it.id }.toSet(),
                    onNoteSelected = { note ->
                        // Vincular solo la nota seleccionada (no toda su carpeta):
                        // su carpeta se sigue mostrando agrupada gracias a notebooksToShow.
                        viewModel.linkExistingNoteToEvent(note.id, event.id)
                        showSelectNoteDialog = false
                    },
                    onDismiss = { showSelectNoteDialog = false }
                )
            }
            // Create Note Form
            AnimatedVisibility(visible = showNewNoteForm, enter = sectionRevealEnter, exit = sectionRevealExit) {
                CreateNoteForm(
                    noteTitle = newNoteTitle,
                    noteContent = newNoteContent,
                    notebookName = newNotebookName,
                    selectedNotebookId = selectedNotebookIdForNewNote,
                    notebooks = allNotebooks,
                    showNotebookDropdown = showNotebookDropdown,
                    onTitleChange = { newNoteTitle = it },
                    onContentChange = { newNoteContent = it },
                    onNotebookNameChange = { newNotebookName = it },
                    onNotebookDropdownToggle = { showNotebookDropdown = !showNotebookDropdown },
                    onNotebookSelect = { selectedNotebookIdForNewNote = it; showNotebookDropdown = false },
                    onCreateNotebook = { notebookName ->
                        viewModel.createNotebookLinkedToEvent(event.id, notebookName)
                    },
                    onNoteCreated = { _, _, _ -> },
                    onFolderCreated = { },
                    onCancel = {
                        showNewNoteForm = false
                        newNoteTitle = ""
                        newNoteContent = ""
                        newNotebookName = ""
                        selectedNotebookIdForNewNote = null
                    },
                    onCreate = {
                        if (newNoteTitle.isNotBlank()) {
                            viewModel.createNoteLinkedToEventAndNotebook(event.id, newNoteTitle, newNoteContent, selectedNotebookIdForNewNote)
                            newNoteTitle = ""
                            newNoteContent = ""
                            newNotebookName = ""
                            selectedNotebookIdForNewNote = null
                            showNewNoteForm = false
                        }
                    }
                )
            }

            // Sección de carpetas: muestra notas organizadas en carpetas
            NotebooksSection(
                notesInNotebooks = notesInNotebooks,
                notebooks = notebooksToShow,
                showFolderMenu = showFolderMenu,
                onFolderMenuToggle = { showFolderMenu = !showFolderMenu },
                onUnlinkFolder = { notebookId -> viewModel.unlinkNotebookFromEvent(notebookId, event.id); showFolderMenu = false },
                onNewNoteInFolder = { showNewNoteForm = true },
                onUnlinkNoteFromEvent = { noteId -> viewModel.unlinkNoteFromEvent(noteId, event.id) }
            )

            // Sección de notas sueltas: notas sin carpeta asignada
            if (looseNotes.isNotEmpty()) {
                LooseNotesSection(
                    looseNotes = looseNotes,
                    notebooks = notebooksToShow,
                    showNotesSueltasMenu = showNotesSueltasMenu,
                    onMenuToggle = { showNotesSueltasMenu = !showNotesSueltasMenu },
                    onNewNoteClick = { showNewNoteForm = true },
                    viewModel = viewModel,
                    onUnlinkNoteFromEvent = { noteId -> viewModel.unlinkNoteFromEvent(noteId, event.id) }
                )
            }
            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
            ) {


                CutCornerButton(
                    text = strings.cancel,
                    enabled = true,
                    onClick = { onCancel() },
                    modifier = Modifier.weight(1f)
                )
                CutCornerButton(
                    text = strings.createEventButton,
                    enabled = true,
                    onClick = {
                        if (title.isNotBlank() && startDate.isNotBlank() && startTime.isNotBlank()) {
                            onCreate()
                        } else {
                            showMissingFieldsDialog = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

            }
        }
    }

    if (showMissingFieldsDialog) {
        ConfirmDialog(
            title = strings.missingFieldsTitle,
            message = strings.missingFieldsMessage,
            confirmText = strings.missingFieldsConfirm,
            cancelText = strings.cancel,
            onConfirm = { showMissingFieldsDialog = false },
            onCancel = { showMissingFieldsDialog = false },
        )
    }
}

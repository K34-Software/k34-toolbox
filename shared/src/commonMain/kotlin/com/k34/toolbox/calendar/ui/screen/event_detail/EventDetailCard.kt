package com.k34.toolbox.calendar.ui.screen.event_detail

import com.k34.toolbox.core.i18n.commonStrings
import com.k34.toolbox.core.util.formatHourMinute
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.repository.CalendarCategory
import com.k34.toolbox.calendar.ui.viewmodel.CalendarViewModel
import com.k34.toolbox.core.util.parseDateTimeOrNull
import com.k34.toolbox.core.components.ConfirmDialog
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.EmptyState
import com.k34.toolbox.core.designsystem.K34Spacing
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_note_folio
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.k34.toolbox.calendar.ui.screen.event_detail.components.NotebooksSection
import com.k34.toolbox.calendar.ui.screen.event_detail.components.LooseNotesSection
import com.k34.toolbox.calendar.ui.screen.event_detail.components.NotesMenuHeader
import com.k34.toolbox.calendar.ui.screen.event_detail.components.SelectNoteDialog
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.calendar.ui.screen.event_detail.dialogs.CreateNoteForm
import com.k34.toolbox.calendar.ui.screen.event_detail.dialogs.CreateNotebookForm
import com.k34.toolbox.calendar.i18n.calendarMainStrings
import com.k34.toolbox.core.components.ColorSwatchRow
import com.k34.toolbox.core.components.K34_CATEGORY_COLOR_OPTIONS
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.components.fromHex
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.ic_close
import toolbox.shared.generated.resources.ic_delete
import toolbox.shared.generated.resources.ic_edit
import toolbox.shared.generated.resources.ic_menu_dots
import toolbox.shared.generated.resources.ic_today

// Revelado de secciones (editor de fecha, formularios inline): sin rebote, es una
// aparición utilitaria, no un gesto con momentum.
private val sectionRevealEnter = expandVertically(
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
) + fadeIn(tween(200))
private val sectionRevealExit = shrinkVertically(
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
) + fadeOut(tween(150))

/// Tarjeta de detalle de evento con notas, carpetas y control de cambios
/// Permite editar notas, crear nuevas, y guardar/descartar cambios
@Composable
fun EventDetailCard(
    event: Event,
    viewModel: CalendarViewModel,
    onClose: () -> Unit = {}
) {
    val strings = calendarMainStrings()

    // Observar notas y carpetas vinculadas al evento desde el viewModel
    val linkedNotes by viewModel.observeNotesForEvent(event.id).collectAsState(emptyList())
    val notebooks by viewModel.observeNotebooksForEvent(event.id).collectAsState(emptyList())
    val allNotebooks by viewModel.observeNotebooks().collectAsState(emptyList())
    val allNotes by viewModel.observeAllNotesForPicker().collectAsState(emptyList())
    val categories by viewModel.categories.collectAsState()

    // Estados para formularios de creación
    var showNewNoteForm by remember { mutableStateOf(false) }
    var newNoteTitle by remember { mutableStateOf("") }
    var newNoteContent by remember { mutableStateOf("") }
    var newNotebookName by remember { mutableStateOf("") }
    var showNewNotebookForm by remember { mutableStateOf(false) }
    var selectedNotebookIdForNewNote by remember { mutableStateOf<Long?>(null) }

    // Estados para menús desplegables
    var showNotebookDropdown by remember { mutableStateOf(false) }
    var showFolderMenu by remember { mutableStateOf(false) }
    var showNotesSueltasMenu by remember { mutableStateOf(false) }
    var showNotesMenu by remember { mutableStateOf(false) }
    var showSelectNoteDialog by remember { mutableStateOf(false) }
    var showEditTimeDate by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditCategory by remember { mutableStateOf(false) }


    // Estados de edición de fecha/hora: se reinician si cambia el evento seleccionado
    var editStartDate by remember(event.id) { mutableStateOf(event.startAt.toLocalDateTime(TimeZone.UTC).date.toString()) }
    var editStartTime by remember(event.id) { mutableStateOf(formatHourMinute(event.startAt)) }
    var editEndDate by remember(event.id) { mutableStateOf(event.endAt.toLocalDateTime(TimeZone.UTC).date.toString()) }
    var editEndTime by remember(event.id) { mutableStateOf(formatHourMinute(event.endAt)) }

    // Categoría del evento (edición en vivo, igual que la fecha): parte del id real
    // del evento y se reinicia si cambia el evento seleccionado.
    val editSelectedCategoryId = event.categoryId
    var showAddCategory by remember(event.id) { mutableStateOf(false) }
    var newCategoryName by remember(event.id) { mutableStateOf("") }
    var newCategoryColor by remember(event.id) { mutableStateOf("FF5722") }
    // null = el formulario crea una categoría nueva; != null = edita esa categoría.
    var editingCategoryId by remember(event.id) { mutableStateOf<Long?>(null) }
    var categoryPendingDelete by remember(event.id) { mutableStateOf<CalendarCategory?>(null) }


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

    // Nombre de la categoría actual del evento (null = sin categoría / categoría
    // aún no cargada en `categories`).
    val currentCategoryName = event.categoryId
        ?.let { catId -> categories.find { it.id == catId }?.name }

    CutCornerSurface(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = K34Spacing.md),
        gradientColors = listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = K34Spacing.lg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(K34Spacing.md)
        ) {
            // Encabezado: título del evento + botones de guardar y cerrar
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(event.title, style = MaterialTheme.typography.headlineSmall)
                    // Categoría actual (o invitación a añadir). Al pulsar despliega el editor.
                    Text(
                        text = currentCategoryName ?: strings.addCategoryButton,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.clickable { showEditCategory = !showEditCategory }
                    )
                }
                // Resto de botones a la derecha

                // Botón cerrar: las notas/fecha se guardan en vivo, no hace falta confirmar
                Row {
                    IconButton(
                        onClick = { showDeleteConfirm = true }, modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_delete),
                            contentDescription = strings.deleteEventDescription,
                            modifier = Modifier.size(18.dp),
                            tint = Color.Red
                        )
                    }
                    Spacer(modifier = Modifier.width(K34Spacing.md))
                    IconButton(
                        onClick = onClose, modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_close),
                            contentDescription = commonStrings().close,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline))

            if (showDeleteConfirm) {
                ConfirmDialog(
                    title = strings.deleteEventTitle,
                    message = strings.deleteEventMessage(event.title),
                    confirmText = strings.deleteEventConfirm,
                    cancelText = strings.cancel,
                    isDestructive = true,
                    onConfirm = {
                        showDeleteConfirm = false
                        viewModel.deleteEventById(event.id)
                        onClose()
                    },
                    onCancel = { showDeleteConfirm = false },
                )
            }

            // Fecha clickeable
            Row(
                modifier = Modifier.clickable { showEditTimeDate = !showEditTimeDate },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_today),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "${event.startAt.toLocalDateTime(TimeZone.UTC).date}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(
                visible = showEditTimeDate,
                enter = sectionRevealEnter,
                exit = sectionRevealExit,
            )
            {
                Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                    // Fecha y Hora de Inicio
                    Text(strings.start, style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                        BorderlessField(
                            value = editStartDate,
                            onValueChange = { editStartDate = it },
                            placeholder = "YYYY-MM-DD",
                            textStyle = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        BorderlessField(
                            value = editStartTime,
                            onValueChange = { editStartTime = it },
                            placeholder = "HH:mm",
                            textStyle = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(0.6f)
                        )
                    }

                    // Fecha y Hora de Fin
                    Text(strings.end, style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                        BorderlessField(
                            value = editEndDate,
                            onValueChange = { editEndDate = it },
                            placeholder = "YYYY-MM-DD",
                            textStyle = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        BorderlessField(
                            value = editEndTime,
                            onValueChange = { editEndTime = it },
                            placeholder = "HH:mm",
                            textStyle = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(0.6f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            strings.cancel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable {
                                    editStartDate = event.startAt.toLocalDateTime(TimeZone.UTC).date.toString()
                                    editStartTime = formatHourMinute(event.startAt)
                                    editEndDate = event.endAt.toLocalDateTime(TimeZone.UTC).date.toString()
                                    editEndTime = formatHourMinute(event.endAt)
                                    showEditTimeDate = false
                                }
                                .padding(K34Spacing.sm)
                        )
                        Text(
                            strings.save,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable {
                                    val newStartAt = parseDateTimeOrNull(editStartDate, editStartTime)
                                    val newEndAt = parseDateTimeOrNull(editEndDate, editEndTime)
                                    if (newStartAt != null && newEndAt != null) {
                                        viewModel.updateEvent(event.copy(startAt = newStartAt, endAt = newEndAt))
                                        showEditTimeDate = false
                                    }
                                }
                                .padding(K34Spacing.sm)
                        )
                    }
                }
            }


            // Editar / añadir categoría — edición en vivo, igual que la fecha.
            AnimatedVisibility(
                visible = showEditCategory,
                enter = sectionRevealEnter,
                exit = sectionRevealExit,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                    Text(strings.categoryLabel, style = MaterialTheme.typography.labelMedium)

                    categoryPendingDelete?.let { cat ->
                        ConfirmDialog(
                            title = strings.deleteCategoryTitle,
                            message = strings.deleteCategoryMessage(cat.name),
                            confirmText = strings.deleteEventConfirm,
                            cancelText = strings.cancel,
                            isDestructive = true,
                            onConfirm = {
                                viewModel.deleteCategory(cat.id)
                                if (editingCategoryId == cat.id) {
                                    editingCategoryId = null
                                    showAddCategory = false
                                    newCategoryName = ""
                                    newCategoryColor = "FF5722"
                                }
                                categoryPendingDelete = null
                            },
                            onCancel = { categoryPendingDelete = null },
                        )
                    }

                    categories.forEach { category ->
                        val isSelected = editSelectedCategoryId == category.id
                        SelectableOptionRow(
                            isSelected = isSelected,
                            onClick = {
                                // Volver a pulsar la categoría activa la quita.
                                val newId = if (isSelected) null else category.id
                                viewModel.updateEvent(event.copy(categoryId = newId))
                                showEditCategory = false
                            },
                        ) {

                            Box(
                                modifier = Modifier
                                    .padding(end = K34Spacing.sm)
                                    .size(14.dp)
                                    .background(Color.fromHex(category.colorHex), RoundedCornerShape(4.dp))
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
                                    showAddCategory = true
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_edit),
                                    contentDescription = strings.editCategoryDescription,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(K34Spacing.sm))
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

                    // Formulario inline: crea una categoría nueva o edita una existente
                    AnimatedVisibility(visible = showAddCategory, enter = sectionRevealEnter, exit = sectionRevealExit) {
                        Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                            Text(
                                if (editingCategoryId != null) strings.editCategoryTitle else strings.newCategory,
                                style = MaterialTheme.typography.labelMedium,
                            )
                            BorderlessField(
                                value = newCategoryName,
                                onValueChange = { newCategoryName = it },
                                placeholder = strings.categoryNamePlaceholder,
                                textStyle = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(strings.colorLabel, style = MaterialTheme.typography.labelSmall)
                            ColorSwatchRow(
                                colorOptions = K34_CATEGORY_COLOR_OPTIONS,
                                selectedColor = newCategoryColor,
                                onColorSelected = { newCategoryColor = it },
                                checkTextStyle = MaterialTheme.typography.labelSmall,
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Text(
                                    strings.cancel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clickable {
                                            showAddCategory = false
                                            editingCategoryId = null
                                            newCategoryName = ""
                                            newCategoryColor = "FF5722"
                                        }
                                        .padding(K34Spacing.sm)
                                )
                                Text(
                                    strings.save,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable {
                                            if (newCategoryName.isNotBlank()) {
                                                val editId = editingCategoryId
                                                if (editId != null) {
                                                    viewModel.updateCategory(editId, newCategoryName, newCategoryColor)
                                                } else {
                                                    // Crea + asigna al evento; al recomponerse queda seleccionada.
                                                    viewModel.addCategoryAndAssignToEvent(event.id, newCategoryName, newCategoryColor)
                                                    showEditCategory = false
                                                }
                                                editingCategoryId = null
                                                newCategoryName = ""
                                                newCategoryColor = "FF5722"
                                                showAddCategory = false
                                            }
                                        }
                                        .padding(K34Spacing.sm)
                                )
                            }
                        }
                    }

                    if (!showAddCategory) {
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
                                    showAddCategory = true
                                }
                                .padding(vertical = K34Spacing.xs),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )
                            // Solo tiene sentido si el evento tiene categoría ahora mismo.
                            if (editSelectedCategoryId != null) {
                                Text(
                                    text = strings.removeCategoryButton,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clickable {
                                            viewModel.updateEvent(event.copy(categoryId = null))
                                            showEditCategory = false
                                        }
                                        .padding(vertical = K34Spacing.xs),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    softWrap = false
                                )
                            }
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

            // Mostrar mensaje si no hay notas enlazadas y no estamos en modo creación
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
                    onNoteCreated = { title, content, folderId ->
                        // Las notas se crean cuando se presiona onCreate
                    },
                    onFolderCreated = { folderName ->
                        // Las carpetas se crean cuando se presiona onCreate
                    },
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
        }
    }
}




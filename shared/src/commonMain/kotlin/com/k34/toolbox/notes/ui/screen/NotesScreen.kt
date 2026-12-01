package com.k34.toolbox.notes.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.mouse.mouseScrollFilter
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.roundToInt
import com.k34.toolbox.core.attachments.Attachment
import com.k34.toolbox.core.bridge.EventSummary
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.ConfirmDialog
import com.k34.toolbox.core.components.CutCornerDialog
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.EmptyState
import com.k34.toolbox.core.components.SavingIndicator
import com.k34.toolbox.core.components.SearchableSelectionDialog
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.ui.viewmodel.SettingsCoreViewModel
import com.k34.toolbox.notes.domain.model.Note
import com.k34.toolbox.notes.domain.model.Notebook
import com.k34.toolbox.notes.i18n.NotesStrings
import com.k34.toolbox.notes.i18n.notesStrings
import com.k34.toolbox.notes.ui.viewmodel.NotesViewModel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_attachment
import toolbox.shared.generated.resources.ic_calendar
import toolbox.shared.generated.resources.ic_clipboard
import toolbox.shared.generated.resources.ic_delete
import toolbox.shared.generated.resources.ic_edit
import toolbox.shared.generated.resources.ic_folder
import toolbox.shared.generated.resources.ic_link
import toolbox.shared.generated.resources.ic_menu_dots
import toolbox.shared.generated.resources.ic_minus
import toolbox.shared.generated.resources.ic_note
import toolbox.shared.generated.resources.ic_pin
import toolbox.shared.generated.resources.ic_plus
import toolbox.shared.generated.resources.ic_save_document
import toolbox.shared.generated.resources.ic_view
import toolbox.shared.generated.resources.ic_warning
import java.awt.Desktop
import java.awt.FileDialog
import java.io.File

// Revelado de secciones (formularios inline, notas de una carpeta expandida): sin
// rebote, es una aparición utilitaria. Mismo spec que el módulo Calendario
// (EventDetailCard/CreateEventForm) para que ambos módulos se sientan como una app.
private val sectionRevealEnter = expandVertically(
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
) + fadeIn(tween(200))
private val sectionRevealExit = shrinkVertically(
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
) + fadeOut(tween(150))

/// Vista de Notas conectada a datos reales vía NotesViewModel (creación,
/// edición, borrado de notas y carpetas). Pantalla real del módulo Notas,
/// enganchada en AppNavigator en sustitución de la antigua NotesLibraryScreen.
@Composable
fun NotesScreen(
    viewModel: NotesViewModel = koinInject(),
    settingsViewModel: SettingsCoreViewModel = koinInject(),
){
    val strings = notesStrings()
    val scope = rememberCoroutineScope()
    val allNotes by viewModel.allNotes.collectAsState()
    val notebooks by viewModel.notebooks.collectAsState()
    val selectedNote by viewModel.selectedNote.collectAsState()
    val appSettings by settingsViewModel.settings.collectAsState()
    val clipboard = LocalClipboard.current

    // Adjuntos de la nota seleccionada: se recrea el Flow solo cuando cambia el
    // id de nota (no en cada recomposición), collectAsState se encarga de
    // suscribirse/cancelar según el ciclo de vida del composable.
    val attachments by remember(selectedNote?.id) {
        selectedNote?.id?.let { viewModel.observeAttachmentsForNote(it) } ?: flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    // Adjuntar archivo: tras elegir el archivo con FileDialog, se pide confirmar
    // el modo (copiar/enlazar) en un CutCornerDialog antes de guardarlo de verdad.
    var pendingAttachmentPath by remember { mutableStateOf<String?>(null) }

    // Mensaje breve de confirmación para Compartir/Adjuntar — no hay Snackbar en
    // el proyecto todavía, mismo patrón ya usado en SettingsCalendar (export .ics).
    var noteActionMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(noteActionMessage) {
        if (noteActionMessage != null) {
            kotlinx.coroutines.delay(4000)
            noteActionMessage = null
        }
    }

    var expandedFolderIds by remember { mutableStateOf(setOf<Long>()) }
    var editTitle by remember(selectedNote?.id) { mutableStateOf(selectedNote?.title ?: "") }
    var editContent by remember(selectedNote?.id) { mutableStateOf(selectedNote?.contentMd ?: "") }
    // Ver (Markdown renderizado) o editar (texto). Una nota con contenido se abre
    // en modo lectura; una vacía (recién creada), directamente para escribir.
    var isEditingContent by remember(selectedNote?.id) { mutableStateOf(selectedNote?.contentMd.isNullOrBlank()) }

    var showHeaderMenu by remember { mutableStateOf(false) }
    var showEditorMenu by remember { mutableStateOf(false) }
    var expandedFolderMenuId by remember { mutableStateOf<Long?>(null) }

    // Creación inline de carpeta/nota suelta desde el menú del header
    var creatingFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var creatingLooseNote by remember { mutableStateOf(false) }
    var newLooseNoteTitle by remember { mutableStateOf("") }

    // Creación inline de una nota dentro de una carpeta concreta
    var creatingNoteInFolderId by remember { mutableStateOf<Long?>(null) }
    var newNoteInFolderTitle by remember { mutableStateOf("") }

    // Edición inline del nombre de una carpeta
    var editingFolderId by remember { mutableStateOf<Long?>(null) }
    var editingFolderName by remember { mutableStateOf("") }

    // Confirmación antes de borrar (ConfirmDialog, componente reutilizable)
    var confirmDeleteFolderId by remember { mutableStateOf<Long?>(null) }
    var confirmDeleteNoteRequested by remember { mutableStateOf(false) }

    // Enlazar nota con evento (SearchableSelectionDialog, componente reutilizable)
    var showLinkEventDialog by remember { mutableStateOf(false) }
    val allEvents by viewModel.allEvents.collectAsState()

    // Evento(s) vinculados a la nota seleccionada, para mostrar título + fecha en
    // el encabezado del editor. Se vuelve a consultar al cambiar de nota o justo
    // después de enlazar una (linkedEventsRefreshTrigger), ya que no es reactivo.
    var linkedEvents by remember { mutableStateOf<List<EventSummary>>(emptyList()) }
    var linkedEventsRefreshTrigger by remember { mutableStateOf(0) }
    LaunchedEffect(selectedNote?.id, linkedEventsRefreshTrigger) {
        val noteId = selectedNote?.id
        linkedEvents = if (noteId != null) viewModel.getEventsForNote(noteId) else emptyList()
    }

    fun selectNote(note: Note) {
        viewModel.selectNote(note)
    }

    // ---- Arrastrar-y-soltar notas entre carpetas / sueltas ----
    // Zonas de drop: key = notebookId destino (null = "sin carpeta"); valor = bounds
    // en coordenadas de ventana. Cada cabecera de carpeta y la de "sin carpeta" se
    // registran aquí con Modifier.onGloballyPositioned.
    val dropZones = remember { mutableStateMapOf<Long?, Rect>() }
    var draggingNote by remember { mutableStateOf<Note?>(null) }
    var dragPointer by remember { mutableStateOf(Offset.Zero) }        // en ventana
    var dragOverKey by remember { mutableStateOf<Long?>(null) }        // key de la zona bajo el cursor
    var dragOverSomeZone by remember { mutableStateOf(false) }         // desambigua "null = sueltas" de "ninguna"
    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var listCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val listScroll = rememberScrollState()

    fun onNoteDragMove(windowPos: Offset) {
        dragPointer = windowPos
        val hit = dropZones.entries.firstOrNull { it.value.contains(windowPos) }
        dragOverKey = hit?.key
        dragOverSomeZone = hit != null
    }
    fun onNoteDragEnd() {
        val n = draggingNote
        if (n != null && dragOverSomeZone && dragOverKey != n.notebookId) {
            viewModel.moveNoteToNotebook(n.id, dragOverKey)
        }
        draggingNote = null
        dragOverSomeZone = false
        dragOverKey = null
    }

    // Auto-scroll de la lista mientras se arrastra cerca de un borde.
    LaunchedEffect(draggingNote != null) {
        if (draggingNote == null) return@LaunchedEffect
        while (draggingNote != null) {
            withFrameNanos { }
            val b = listCoords?.boundsInWindow() ?: continue
            val edge = 56f
            val delta = when {
                dragPointer.y < b.top + edge -> -14f
                dragPointer.y > b.bottom - edge -> 14f
                else -> 0f
            }
            if (delta != 0f) listScroll.scrollBy(delta)
        }
    }

    val isSaving by viewModel.isSaving.collectAsState()

    Box(modifier = Modifier.fillMaxSize().onGloballyPositioned { rootCoords = it }) {
    Row(modifier = Modifier.fillMaxSize()
        .padding(K34Spacing.md)) {

        // ========================================
        // Bloque 1: Lista de notas y carpetas
        // ========================================
        Column(modifier = Modifier.fillMaxHeight().weight(1f))
        {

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
                    verticalAlignment = Alignment.CenterVertically


                ){
                    Text(
                        text = strings.notesTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                    Box {
                        IconButton(
                            modifier = Modifier.size(20.dp),
                            onClick = { showHeaderMenu = true }) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_plus),
                                contentDescription = strings.newNoteOrFolderContentDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showHeaderMenu,
                            onDismissRequest = { showHeaderMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.newFolderMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_folder),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    creatingFolder = true
                                    creatingLooseNote = false
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
                                modifier = Modifier.height(32.dp)
                            )
                            DropdownMenuItem(
                                text = { Text(strings.newLooseNoteMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_note),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    creatingLooseNote = true
                                    creatingFolder = false
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
                                modifier = Modifier.height(32.dp)
                            )
                        }

                }
            }
            Spacer(modifier = Modifier.height(K34Spacing.md))
            Card(
                modifier = Modifier.padding(horizontal = 16.dp)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(6.dp),
                border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { listCoords = it }
                        .padding(K34Spacing.md)
                        .verticalScroll(listScroll),
                    verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)
                ) {
                    var query by remember { mutableStateOf("") }
                    val isSearching = query.isNotBlank()

                    // Notas cuyo título coincide con la búsqueda (sueltas o en carpeta).
                    // Sin búsqueda, son todas.
                    val matchingNotes = if (isSearching) {
                        allNotes.filter { it.title.contains(query, ignoreCase = true) }
                    } else {
                        allNotes
                    }

                    // Carpetas a mostrar: si no hay búsqueda, todas. Si la hay, las que
                    // coinciden por nombre O contienen al menos una nota que coincide —
                    // así una nota no se "esconde" solo porque el nombre de su carpeta
                    // no matcheó la búsqueda.
                    val visibleFolders = if (!isSearching) {
                        notebooks
                    } else {
                        notebooks.filter { notebook ->
                            notebook.name.contains(query, ignoreCase = true) ||
                                matchingNotes.any { it.notebookId == notebook.id }
                        }
                    }

                    val looseNotes = matchingNotes.filter { it.notebookId == null }

                    BorderlessField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = strings.searchPlaceholder,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (visibleFolders.isEmpty() && looseNotes.isEmpty()) {
                        EmptyState(
                            icon = Res.drawable.ic_folder,
                            message = if (isSearching) strings.noResultsFor(query) else strings.emptyNotesAndFolders,
                        )
                    }

                    // Una carpeta = un CutCornerSurface, igual que en Calendar (NotebooksSection)
                    visibleFolders.forEach { notebook ->
                        // Al buscar, la carpeta se muestra expandida automáticamente para
                        // que el resultado se vea sin tener que tocarla; el estado manual
                        // del usuario (expandedFolderIds) queda intacto para cuando borre
                        // la búsqueda.
                        val isExpanded = notebook.id in expandedFolderIds || isSearching
                        // "Seleccionada" = abierta manualmente por el usuario (no al
                        // expandirse sola por una búsqueda), para resaltarla del resto.
                        val isFolderSelected = notebook.id in expandedFolderIds
                        // Si la carpeta matcheó por nombre, se muestran todas sus notas;
                        // si solo está acá porque contiene una nota que matcheó, se
                        // muestran solo las notas que matchearon.
                        val notesInFolder = if (!isSearching || notebook.name.contains(query, ignoreCase = true)) {
                            allNotes.filter { it.notebookId == notebook.id }
                        } else {
                            matchingNotes.filter { it.notebookId == notebook.id }
                        }
                        // El relleno visible de CutCornerSurface es `gradientColors` (se
                        // pinta encima de backgroundColor), así que el resaltado va aquí.
                        val folderSelectedTint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
                        val dropHoverTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                        // ¿Se está arrastrando una nota sobre esta carpeta (y no es su carpeta actual)?
                        val isDropHovered = draggingNote != null && dragOverSomeZone &&
                            dragOverKey == notebook.id && draggingNote?.notebookId != notebook.id
                        CutCornerSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { dropZones[notebook.id] = it.boundsInWindow() },
                            gradientColors = when {
                                isDropHovered -> listOf(dropHoverTint, dropHoverTint)
                                isFolderSelected -> listOf(folderSelectedTint, folderSelectedTint)
                                else -> listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceContainerLow)
                            },
                            borderColor = if (isFolderSelected || isDropHovered) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            contentPadding = K34Spacing.md,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm),
                                ) {
                                    // Zona clicable: expandir / colapsar la carpeta.
                                    // Un Row con .clickable, no un IconButton (que recorta
                                    // el contenido a un target de icono de 40dp y centra).
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                expandedFolderIds = if (isExpanded) expandedFolderIds - notebook.id else expandedFolderIds + notebook.id
                                            }
                                            .padding(vertical = K34Spacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
                                    ) {
                                        Icon(
                                            painter = painterResource(if (isExpanded) Res.drawable.ic_minus else Res.drawable.ic_plus),
                                            contentDescription = if (isExpanded) strings.collapseFolderContentDescription else strings.expandFolderContentDescription,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_folder),
                                            contentDescription = strings.folderContentDescription,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            notebook.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            overflow = TextOverflow.Ellipsis,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(start = K34Spacing.xs)
                                        )
                                    }

                                    Box {
                                        IconButton(
                                            modifier = Modifier.size(20.dp),
                                            onClick = { expandedFolderMenuId = notebook.id }) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_menu_dots),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                                contentDescription = strings.folderMenuContentDescription
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = expandedFolderMenuId == notebook.id,
                                            onDismissRequest = { expandedFolderMenuId = null },
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(strings.addNoteMenuItem) },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_note),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                onClick = {
                                                    creatingNoteInFolderId = notebook.id
                                                    expandedFolderIds = expandedFolderIds + notebook.id
                                                    expandedFolderMenuId = null
                                                },
                                                contentPadding = PaddingValues(
                                                    horizontal = K34Spacing.md,
                                                    vertical = K34Spacing.sm
                                                ),
                                                modifier = Modifier.height(32.dp)
                                            )
                                            DropdownMenuItem(
                                                text = { Text(strings.editFolderMenuItem) },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_edit),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                onClick = {
                                                    editingFolderId = notebook.id
                                                    editingFolderName = notebook.name
                                                    expandedFolderMenuId = null
                                                },
                                                contentPadding = PaddingValues(
                                                    horizontal = K34Spacing.md,
                                                    vertical = K34Spacing.sm
                                                ),
                                                modifier = Modifier.height(32.dp)
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        strings.deleteFolderMenuItem,
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_delete),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                onClick = {
                                                    confirmDeleteFolderId = notebook.id
                                                    expandedFolderMenuId = null
                                                },
                                                contentPadding = PaddingValues(
                                                    horizontal = K34Spacing.md,
                                                    vertical = K34Spacing.sm
                                                ),
                                                modifier = Modifier.height(32.dp)
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = isExpanded, enter = sectionRevealEnter, exit = sectionRevealExit) {
                                    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
                                        notesInFolder.forEach { note ->
                                            NoteRow(
                                                note = note,
                                                isSelected = selectedNote?.id == note.id,
                                                notebooks = notebooks,
                                                strings = strings,
                                                indentStart = K34Spacing.lg,
                                                dragEnabled = !isSearching,
                                                onSelect = { selectNote(note) },
                                                onMove = { targetId -> viewModel.moveNoteToNotebook(note.id, targetId) },
                                                onDragStart = { draggingNote = note },
                                                onDrag = ::onNoteDragMove,
                                                onDragEnd = ::onNoteDragEnd,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Notas sueltas: sin carpeta. La cabecera se dibuja siempre (aunque
                    // no haya notas sueltas) para que exista una zona de drop "quitar
                    // de la carpeta" mientras se arrastra.
                    val draggingFromFolder = draggingNote?.notebookId != null
                    if (looseNotes.isNotEmpty() || draggingFromFolder) {
                        Spacer(modifier = Modifier.height(K34Spacing.sm))
                        val looseDropHovered = draggingNote != null && dragOverSomeZone &&
                            dragOverKey == null && draggingFromFolder
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { dropZones[null] = it.boundsInWindow() }
                                .clip(RoundedCornerShape(6.dp))
                                .then(
                                    if (looseDropHovered) Modifier
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
                                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                                    else Modifier
                                )
                                .padding(vertical = K34Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_pin),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                strings.noFolderLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }
                        looseNotes.forEach { note ->
                            NoteRow(
                                note = note,
                                isSelected = selectedNote?.id == note.id,
                                notebooks = notebooks,
                                strings = strings,
                                indentStart = 0.dp,
                                dragEnabled = !isSearching,
                                onSelect = { selectNote(note) },
                                onMove = { targetId -> viewModel.moveNoteToNotebook(note.id, targetId) },
                                onDragStart = { draggingNote = note },
                                onDrag = ::onNoteDragMove,
                                onDragEnd = ::onNoteDragEnd,
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(K34Spacing.md))

        // ========================================
        // Bloque 2: Editor de nota + adjuntos
        // ========================================
        Column(modifier = Modifier.fillMaxHeight().weight(3f))
        {

            CutCornerSurface(
                modifier = Modifier.fillMaxWidth().weight(3f),
                gradientColors = listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceContainerLow),
                contentPadding = K34Spacing.lg,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        if(selectedNote != null){

                        // Evento vinculado a la nota seleccionada (título + fecha), si tiene alguno
                        if (linkedEvents.isNotEmpty()) {
                            Row(
                                modifier = Modifier.weight(1f, fill = false),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_calendar),
                                    contentDescription = strings.linkedEventContentDescription,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    buildString {
                                        append(linkedEvents.first().title)
                                        append(" · ")
                                        append(formatEventDate(linkedEvents.first().startAt))
                                        if (linkedEvents.size > 1) {
                                            append(strings.moreLinkedEvents(linkedEvents.size - 1))
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }

                        IconButton(
                            onClick = { isEditingContent = !isEditingContent },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                painter = painterResource(if (isEditingContent) Res.drawable.ic_view else Res.drawable.ic_edit),
                                contentDescription = if (isEditingContent) strings.viewNoteContentDescription else strings.editNoteContentDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(K34Spacing.sm))

                        Box {
                            IconButton(
                                onClick = { showEditorMenu = true },
                                enabled = selectedNote != null,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_menu_dots),
                                    contentDescription = strings.noteMenuContentDescription,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                    )
                            }
                            DropdownMenu(
                                expanded = showEditorMenu,
                                onDismissRequest = { showEditorMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.linkToEventMenuItem) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_link),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        showLinkEventDialog = true
                                        showEditorMenu = false
                                    },
                                    contentPadding = PaddingValues(
                                        horizontal = K34Spacing.md,
                                        vertical = K34Spacing.sm
                                    )
                                    , modifier = Modifier.height(32.dp)
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.copyToClipboardMenuItem) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_clipboard),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        selectedNote?.let { note ->
                                            val text = "${note.title}\n\n${note.contentMd}"
                                            scope.launch { clipboard.setClipEntry(plainTextClipEntry(text)) }
                                            noteActionMessage = strings.copiedToClipboardMessage
                                        }
                                        showEditorMenu = false
                                    },
                                    contentPadding = PaddingValues(
                                        horizontal = K34Spacing.md,
                                        vertical = K34Spacing.sm
                                    )
                                    , modifier = Modifier.height(32.dp)
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.exportAsMdMenuItem) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_save_document),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        selectedNote?.let { note ->
                                            // FileDialog.isVisible bloquea hasta elegir/cancelar — diálogo AWT
                                            // modal, se llama directo en el hilo del click (Compose/EDT), nunca
                                            // envuelto en withContext(Dispatchers.IO) (eso sí produce el freeze:
                                            // AWT no es thread-safe fuera del EDT). Mismo patrón que .ics.
                                            val fileDialog = FileDialog(null as java.awt.Frame?, strings.exportMdDialogTitle, FileDialog.SAVE)
                                            fileDialog.file = "${sanitizeFileName(note.title)}.md"
                                            fileDialog.isVisible = true
                                            val directory = fileDialog.directory
                                            val fileName = fileDialog.file
                                            if (directory != null && fileName != null) {
                                                runCatching {
                                                    File(directory, fileName).writeText("# ${note.title}\n\n${note.contentMd}")
                                                }.onSuccess {
                                                    noteActionMessage = strings.exportedToMessage(fileName)
                                                }.onFailure { e ->
                                                    noteActionMessage = strings.exportErrorMessage(e.message ?: "")
                                                }
                                            }
                                        }
                                        showEditorMenu = false
                                    },
                                    contentPadding = PaddingValues(
                                        horizontal = K34Spacing.md,
                                        vertical = K34Spacing.sm
                                    )
                                    , modifier = Modifier.height(32.dp)
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.attachFileMenuItem) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_attachment),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        val fileDialog = FileDialog(null as java.awt.Frame?, strings.chooseFileToAttachDialogTitle, FileDialog.LOAD)
                                        fileDialog.isVisible = true
                                        val directory = fileDialog.directory
                                        val fileName = fileDialog.file
                                        if (directory != null && fileName != null) {
                                            pendingAttachmentPath = File(directory, fileName).absolutePath
                                        }
                                        showEditorMenu = false
                                    },
                                    contentPadding = PaddingValues(
                                        horizontal = K34Spacing.md,
                                        vertical = K34Spacing.sm
                                    )
                                    , modifier = Modifier.height(32.dp)
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            strings.deleteNoteMenuItem,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_delete),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        confirmDeleteNoteRequested = true
                                        showEditorMenu = false
                                    },
                                    contentPadding = PaddingValues(
                                        horizontal = K34Spacing.md,
                                        vertical = K34Spacing.sm
                                    )
                                    , modifier = Modifier.height(32.dp)
                                )
                            }
                        }

                    }

                    }
                    Spacer(modifier = Modifier.fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline))
                    AnimatedContent(
                        targetState = selectedNote?.id,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                                fadeOut(tween(140))
                        },
                        label = "NoteEditorPanel",
                    ) {
                    if (selectedNote == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            EmptyState(icon = Res.drawable.ic_note, message = strings.selectOrCreateNoteMessage)
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
,                            verticalArrangement = Arrangement.spacedBy(K34Spacing.md)
                        ) {
                            BorderlessField(
                                value = editTitle,
                                onValueChange = {
                                    editTitle = it
                                    viewModel.updateSelectedNote(it, editContent)
                                },
                                placeholder = strings.noteTitlePlaceholder,
                                textStyle = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (isEditingContent) {
                                BorderlessField(
                                    value = editContent,
                                    onValueChange = {
                                        editContent = it
                                        viewModel.updateSelectedNote(editTitle, it)
                                    },
                                    placeholder = strings.noteContentPlaceholder,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    fillHeight = true,
                                    minLines = 3,
                                )
                            } else {
                                NoteMarkdownView(
                                    content = editContent,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    }
                }
            }
            Spacer(modifier = Modifier.height(K34Spacing.md))
            CutCornerSurface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                gradientColors = listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceContainerLow),
                contentPadding = K34Spacing.lg,
            ) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            strings.attachmentsLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        noteActionMessage?.let { message ->
                            Text(
                                message,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(K34Spacing.sm))
                    if (attachments.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                strings.noAttachmentsMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
                            attachments.forEach { attachment ->
                                AttachmentRow(
                                    attachment = attachment,
                                    onDelete = { viewModel.deleteAttachment(attachment.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

        SavingIndicator(
            isSaving = isSaving,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(K34Spacing.md),
        )

        // Fantasma que sigue al cursor mientras se arrastra una nota.
        draggingNote?.let { n ->
            val local = rootCoords?.windowToLocal(dragPointer) ?: dragPointer
            Box(
                modifier = Modifier
                    .absoluteOffset {
                        IntOffset((local.x + 14f).roundToInt(), (local.y + 6f).roundToInt())
                    }
                    .alpha(0.95f)
                    .shadow(8.dp, RoundedCornerShape(6.dp), clip = false)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    n.title.ifBlank { strings.noteContentDescription },
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                )
            }
        }
    }
    // Editar el nombre de una carpeta (diálogo modal)
    if (editingFolderId != null) {
        fun dismissEdit() { editingFolderId = null; editingFolderName = "" }
        fun saveEdit() {
            val id = editingFolderId
            if (id != null && editingFolderName.isNotBlank()) {
                viewModel.renameNotebook(id, editingFolderName.trim())
            }
            dismissEdit()
        }
        CutCornerDialog(
            onDismissRequest = { dismissEdit() },
            title = strings.editFolderDialogTitle,
            actions = {
                OutlinedButton(
                    onClick = { dismissEdit() },
                    modifier = Modifier.weight(1f),
                ) { Text(strings.cancelButton) }
                Button(
                    onClick = { saveEdit() },
                    enabled = editingFolderName.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) { Text(strings.saveButton) }
            },
        ) {
            BorderlessField(
                value = editingFolderName,
                onValueChange = { editingFolderName = it },
                placeholder = strings.folderNamePlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                onSubmit = { saveEdit() },
            )
        }
    }

    // Crear carpeta nueva
    if (creatingFolder) {
        CutCornerDialog(
            onDismissRequest = { creatingFolder = false; newFolderName = "" },
            title = strings.newFolderDialogTitle,
            actions = {
                OutlinedButton(
                    onClick = { creatingFolder = false; newFolderName = "" },
                    modifier = Modifier.weight(1f),
                ) { Text(strings.cancelButton) }
                Button(
                    onClick = {
                        if (newFolderName.isNotBlank()) {
                            viewModel.createNotebook(newFolderName)
                            newFolderName = ""
                            creatingFolder = false
                        }
                    },
                    enabled = newFolderName.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) { Text(strings.createButton) }
            },
        ) {
            BorderlessField(
                value = newFolderName,
                onValueChange = { newFolderName = it },
                placeholder = strings.folderNamePlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                onSubmit = {
                    if (newFolderName.isNotBlank()) {
                        viewModel.createNotebook(newFolderName)
                        newFolderName = ""
                        creatingFolder = false
                    }
                },
            )
        }
    }

    // Crear nota suelta
    if (creatingLooseNote) {
        CutCornerDialog(
            onDismissRequest = { creatingLooseNote = false; newLooseNoteTitle = "" },
            title = strings.newNoteDialogTitle,
            actions = {
                OutlinedButton(
                    onClick = { creatingLooseNote = false; newLooseNoteTitle = "" },
                    modifier = Modifier.weight(1f),
                ) { Text(strings.cancelButton) }
                Button(
                    onClick = {
                        if (newLooseNoteTitle.isNotBlank()) {
                            viewModel.createNote(newLooseNoteTitle, "", null)
                            newLooseNoteTitle = ""
                            creatingLooseNote = false
                        }
                    },
                    enabled = newLooseNoteTitle.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) { Text(strings.createButton) }
            },
        ) {
            BorderlessField(
                value = newLooseNoteTitle,
                onValueChange = { newLooseNoteTitle = it },
                placeholder = strings.noteTitlePlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                onSubmit = {
                    if (newLooseNoteTitle.isNotBlank()) {
                        viewModel.createNote(newLooseNoteTitle, "", null)
                        newLooseNoteTitle = ""
                        creatingLooseNote = false
                    }
                },
            )
        }
    }

    // Crear nota dentro de una carpeta concreta
    val folderForNewNote = creatingNoteInFolderId?.let { id -> notebooks.find { it.id == id } }
    if (folderForNewNote != null) {
        CutCornerDialog(
            onDismissRequest = { creatingNoteInFolderId = null; newNoteInFolderTitle = "" },
            title = strings.newNoteInFolderDialogTitle(folderForNewNote.name),
            actions = {
                OutlinedButton(
                    onClick = { creatingNoteInFolderId = null; newNoteInFolderTitle = "" },
                    modifier = Modifier.weight(1f),
                ) { Text(strings.cancelButton) }
                Button(
                    onClick = {
                        if (newNoteInFolderTitle.isNotBlank()) {
                            viewModel.createNote(newNoteInFolderTitle, "", folderForNewNote.id)
                            newNoteInFolderTitle = ""
                            creatingNoteInFolderId = null
                        }
                    },
                    enabled = newNoteInFolderTitle.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) { Text(strings.createButton) }
            },
        ) {
            BorderlessField(
                value = newNoteInFolderTitle,
                onValueChange = { newNoteInFolderTitle = it },
                placeholder = strings.noteTitlePlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                onSubmit = {
                    if (newNoteInFolderTitle.isNotBlank()) {
                        viewModel.createNote(newNoteInFolderTitle, "", folderForNewNote.id)
                        newNoteInFolderTitle = ""
                        creatingNoteInFolderId = null
                    }
                },
            )
        }
    }


    // Confirmación de borrado de carpeta: las notas dentro no se borran,
    // quedan sueltas (ON DELETE SET NULL en notebook_id).
    val folderPendingDeletion = confirmDeleteFolderId?.let { id -> notebooks.find { it.id == id } }
    if (folderPendingDeletion != null) {
        ConfirmDialog(
            title = strings.deleteFolderDialogTitle,
            message = strings.deleteFolderConfirmMessage(folderPendingDeletion.name),
            confirmText = strings.deleteButton,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteNotebook(folderPendingDeletion.id)
                confirmDeleteFolderId = null
            },
            onCancel = { confirmDeleteFolderId = null },
        )
    }

    // Confirmación de borrado de nota
    if (confirmDeleteNoteRequested && selectedNote != null) {
        ConfirmDialog(
            title = strings.deleteNoteDialogTitle,
            message = strings.deleteNoteConfirmMessage(selectedNote!!.title),
            confirmText = strings.deleteButton,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteSelectedNote()
                confirmDeleteNoteRequested = false
            },
            onCancel = { confirmDeleteNoteRequested = false },
        )
    }

    // Enlazar la nota seleccionada con un evento: buscador + selección + confirmar
    if (showLinkEventDialog && selectedNote != null) {
        SearchableSelectionDialog(
            title = strings.linkToEventDialogTitle,
            items = allEvents,
            matches = { event, query -> event.title.contains(query, ignoreCase = true) },
            searchPlaceholder = strings.searchEventPlaceholder,
            confirmText = strings.linkButton,
            emptyMessage = if (allEvents.isEmpty()) strings.noEventsCreatedMessage else strings.noResultsMessage,
            onConfirm = { event ->
                val job = viewModel.linkNoteToEvent(selectedNote!!.id, event.id)
                scope.launch {
                    job?.join()
                    linkedEventsRefreshTrigger++
                }
                showLinkEventDialog = false
            },
            onDismissRequest = { showLinkEventDialog = false },
        ) { event ->
            Column(modifier = Modifier.weight(1f)) {
                Text(event.title, style = MaterialTheme.typography.bodyMedium)
                Row {
                    Text(
                        formatEventDate(event.startAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (event.categoryName != null) {
                        Text(
                            " · ${event.categoryName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,

                        )
                    }
                }
            }
        }
    }

    // Confirmar modo (copiar/enlazar) antes de guardar el adjunto de verdad.
    // Preseleccionado según AppSettings.defaultAttachmentMode, no hardcodeado.
    val pathToAttach = pendingAttachmentPath
    if (pathToAttach != null && selectedNote != null) {
        AttachFileDialog(
            filePath = pathToAttach,
            initialMode = appSettings?.defaultAttachmentMode ?: "copy",
            onDismissRequest = { pendingAttachmentPath = null },
            onConfirm = { mode ->
                viewModel.addAttachmentToNote(selectedNote!!.id, pathToAttach, mode)
                pendingAttachmentPath = null
            },
        )
    }
}

@Composable
private fun AttachFileDialog(
    filePath: String,
    initialMode: String,
    onDismissRequest: () -> Unit,
    onConfirm: (mode: String) -> Unit,
) {
    val strings = notesStrings()
    var mode by remember(filePath) { mutableStateOf(initialMode) }

    CutCornerDialog(
        onDismissRequest = onDismissRequest,
        title = strings.attachFileDialogTitle,
        actions = {
            OutlinedButton(onClick = onDismissRequest, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            Button(onClick = { onConfirm(mode) }, modifier = Modifier.weight(1f)) {
                Text(strings.confirmButton)
            }
        },
    ) {
        Text(File(filePath).name, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(K34Spacing.sm))
        SelectableOptionRow(isSelected = mode == "copy", onClick = { mode = "copy" }) {
            Text(strings.copyFileOption, modifier = Modifier.weight(1f))
        }
        SelectableOptionRow(isSelected = mode == "link", onClick = { mode = "link" }) {
            Text(strings.linkLocationOnlyOption, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AttachmentRow(attachment: Attachment, onDelete: () -> Unit) {
    val strings = notesStrings()
    val fileMissing = attachment.storageMode == "link" && !File(attachment.filePath).exists()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(attachment.fileName, style = MaterialTheme.typography.bodyMedium)
            if (fileMissing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_warning),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        strings.fileNotFoundBrokenLinkStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            } else {
                Text(
                    if (attachment.storageMode == "link") strings.linkedStatus else strings.copiedStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        IconButton(
            onClick = { runCatching { Desktop.getDesktop().open(File(attachment.filePath).parentFile) } },
            enabled = !fileMissing,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_folder),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onDelete) {
            Text("✕", color = MaterialTheme.colorScheme.error)
        }
    }
}

/// Fila de nota en la barra lateral. Doble mecanismo para reorganizar:
///  - Arrastrar SOLO desde el asa (⠿) hasta la cabecera de otra carpeta o de
///    "sin carpeta" — así un clic en el resto de la fila siempre abre la nota,
///    sin depender de la velocidad del clic.
///  - Menú de tres puntos → "Mover a..." con la lista de destinos.
/// Ambos llaman al mismo `onMove(targetNotebookId)` (null = quitar de la carpeta).
@Composable
private fun NoteRow(
    note: Note,
    isSelected: Boolean,
    notebooks: List<Notebook>,
    strings: NotesStrings,
    indentStart: Dp,
    dragEnabled: Boolean,
    onSelect: () -> Unit,
    onMove: (Long?) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (windowPos: Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    var handleCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var menuOpen by remember { mutableStateOf(false) }

    SelectableOptionRow(
        isSelected = isSelected,
        onClick = onSelect,
        modifier = Modifier.padding(start = indentStart),
    ) {
        if (dragEnabled) {
            // Asa de arrastre: el único sitio que inicia el drag.
            Box(
                modifier = Modifier
                    .size(width = 18.dp, height = 28.dp)
                    .onGloballyPositioned { handleCoords = it }
                    .pointerInput(note.id) {
                        detectDragGestures(
                            onDragStart = { onDragStart() },
                            onDrag = { change, _ ->
                                change.consume()
                                handleCoords?.let { c ->
                                    onDrag(c.positionInWindow() + change.position)
                                }
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "⠿",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            }
            Spacer(modifier = Modifier.width(K34Spacing.xs))
        }
        Icon(
            painter = painterResource(Res.drawable.ic_note),
            contentDescription = strings.noteContentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(K34Spacing.sm))
        Text(
            note.title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false
        )
        Box {
            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(24.dp)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_menu_dots),
                    contentDescription = strings.noteMenuDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
                    modifier = Modifier.padding(horizontal = K34Spacing.md, vertical = K34Spacing.xs),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_folder),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        strings.moveNoteMenuItem,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (note.notebookId != null) {
                    DropdownMenuItem(
                        text = { Text(strings.moveToLooseOption) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(Res.drawable.ic_pin),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = { onMove(null); menuOpen = false },
                        contentPadding = PaddingValues(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
                        modifier = Modifier.height(32.dp),
                    )
                }
                notebooks.filter { it.id != note.notebookId }.forEach { nb ->
                    DropdownMenuItem(
                        text = { Text(nb.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(Res.drawable.ic_folder),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = { onMove(nb.id); menuOpen = false },
                        contentPadding = PaddingValues(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
                        modifier = Modifier.height(32.dp),
                    )
                }
            }
        }
    }
}

private fun sanitizeFileName(name: String): String =
    name.trim().ifBlank { "nota" }.replace(Regex("[^A-Za-z0-9 _-]"), "_")

private fun formatEventDate(epochMillis: Long): String {
    val date = Instant.fromEpochMilliseconds(epochMillis)
        .toLocalDateTime(TimeZone.UTC)
        .date
    return date.toString()
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
private fun plainTextClipEntry(text: String): ClipEntry =
    ClipEntry(java.awt.datatransfer.StringSelection(text))

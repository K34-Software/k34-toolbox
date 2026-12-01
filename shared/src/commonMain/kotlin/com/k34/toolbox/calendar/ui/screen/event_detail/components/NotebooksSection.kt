package com.k34.toolbox.calendar.ui.screen.event_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.i18n.calendarComponentsStrings
import com.k34.toolbox.core.bridge.LinkedNoteSummary
import com.k34.toolbox.core.bridge.NotebookSummary
import com.k34.toolbox.core.designsystem.K34Spacing
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_close
import toolbox.shared.generated.resources.ic_folder
import toolbox.shared.generated.resources.ic_link
import toolbox.shared.generated.resources.ic_menu_dots
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

/// Sección que muestra notas organizadas en carpetas (notebooks)
/// Permite crear notas y desvincular carpetas/notas del evento.
/// Eliminar carpetas o notas por completo solo es posible desde el módulo de Notas.
@Composable
fun NotebooksSection(
    notesInNotebooks: Map<Long?, List<LinkedNoteSummary>>,
    notebooks: List<NotebookSummary>,
    showFolderMenu: Boolean,
    onFolderMenuToggle: () -> Unit,
    onUnlinkFolder: (notebookId: Long) -> Unit,
    onNewNoteInFolder: () -> Unit,
    onUnlinkNoteFromEvent: (noteId: Long) -> Unit = { }
) {
    val strings = calendarComponentsStrings()
    // Rastrea cuál carpeta tiene el menú abierto (solo una a la vez)
    var expandedFolderId by remember { mutableStateOf<Long?>(null) }
    // Rastrea cuál carpeta está en modo eliminar notas
    var deleteModeFolderId by remember { mutableStateOf<Long?>(null) }

    // Mostrar todas las carpetas del evento (aunque estén vacías)
    notebooks.forEach { notebook ->
        // Obtener notas de esta carpeta (puede estar vacía)
        val notesInFolder = notesInNotebooks[notebook.id] ?: emptyList()

        // Mostrar la carpeta incluso si no tiene notas
        Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .border(1.dp,color= MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(8.dp))
                    .padding(K34Spacing.md),
                verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)
            ) {
                // Encabezado de carpeta: icono + nombre + menú
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // Icono de carpeta
                    Icon(
                        painter = painterResource(Res.drawable.ic_folder),
                        contentDescription = strings.folderIconDescription,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(18.dp).height(18.dp)
                    )
                    Spacer(Modifier.width(K34Spacing.sm))
                    // Nombre de la carpeta
                    Text(notebook.name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    // Botón de menú
                    Box {
                        IconButton(
                            onClick = { expandedFolderId = if (expandedFolderId == notebook.id) null else notebook.id },
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_menu_dots),
                                contentDescription = strings.folderMenuDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        // Menú desplegable con opciones de carpeta
                        DropdownMenu(
                            expanded = expandedFolderId == notebook.id,
                            onDismissRequest = { expandedFolderId = null },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {

                            // Opción para quitar notas de la carpeta del evento (toggle)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (deleteModeFolderId == notebook.id) strings.cancelWithEmoji else strings.unlinkNoteFromEventOption,
                                        style = if (deleteModeFolderId == notebook.id)
                                            MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        else
                                            MaterialTheme.typography.labelSmall
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(
                                            if (deleteModeFolderId == notebook.id) Res.drawable.ic_close else Res.drawable.ic_link
                                        ),
                                        contentDescription = null,
                                        tint = if (deleteModeFolderId == notebook.id)
                                            MaterialTheme.colorScheme.error
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    deleteModeFolderId = if (deleteModeFolderId == notebook.id) null else notebook.id
                                },
                                contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md,
                                    vertical = K34Spacing.sm
                                )
                                , modifier = Modifier.height(32.dp)
                            )

                            // Si está en ese modo, mostrar lista de notas de esta carpeta
                            if (deleteModeFolderId == notebook.id && notesInFolder.isNotEmpty()) {
                                HorizontalDivider(
                                    Modifier,
                                    DividerDefaults.Thickness,
                                    DividerDefaults.color
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 250.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    notesInFolder.forEach { note ->
                                        DropdownMenuItem(
                                            text = { Text(note.title) },
                                            onClick = {
                                                onUnlinkNoteFromEvent(note.id)
                                                deleteModeFolderId = null
                                                expandedFolderId = null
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

                            DropdownMenuItem(
                                text = { Text(strings.unlinkFolderFromEventOption) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_link),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    onUnlinkFolder(notebook.id)
                                    expandedFolderId = null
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

                // Mostrar todas las notas dentro de esta carpeta
                // Cada nota puede ser editada
                notesInFolder.forEach { note ->
                    MostrarNota(
                        noteId = note.id,
                        currentTitle = note.title,
                        currentContent = note.contentMd,
                        onUnlinkFromEvent = onUnlinkNoteFromEvent
                    )
                }
            }
        }
    }


package com.k34.toolbox.calendar.ui.screen.event_detail.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.i18n.calendarComponentsStrings
import com.k34.toolbox.calendar.ui.viewmodel.CalendarViewModel
import com.k34.toolbox.core.bridge.LinkedNoteSummary
import com.k34.toolbox.core.bridge.NotebookSummary
import com.k34.toolbox.core.designsystem.K34Spacing
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_attachment
import toolbox.shared.generated.resources.ic_close
import toolbox.shared.generated.resources.ic_folder
import toolbox.shared.generated.resources.ic_link
import toolbox.shared.generated.resources.ic_menu_dots
import toolbox.shared.generated.resources.ic_note
import toolbox.shared.generated.resources.ic_pin

/// Sección que muestra notas sin carpeta asignada (notas sueltas)
/// Permite crear nuevas notas, desvincularlas del evento y vincularlas a carpetas.
/// Eliminar notas por completo solo es posible desde el módulo de Notas.
@Composable
fun LooseNotesSection(
    looseNotes: List<LinkedNoteSummary>,
    notebooks: List<NotebookSummary> = emptyList(),
    showNotesSueltasMenu: Boolean,
    onMenuToggle: () -> Unit,
    onNewNoteClick: () -> Unit,
    viewModel: CalendarViewModel,
    onUnlinkNoteFromEvent: (noteId: Long) -> Unit = { }
) {
    val strings = calendarComponentsStrings()
    // Controla si el usuario está en modo eliminar
    var showItemDelete by remember { mutableStateOf(false) }
    // Controla si el usuario está en modo vincular
    var showItemVincular by remember { mutableStateOf(false) }
    // Nota seleccionada para vincular a una carpeta
    var selectedNoteForLinking by remember { mutableStateOf<LinkedNoteSummary?>(null) }

    Column(modifier = Modifier.fillMaxWidth()
        , verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        // Encabezado: titulo + botón de menú
        Row(Modifier.fillMaxWidth()


            , verticalAlignment = Alignment.CenterVertically) {
            // Título de sección: "Notas sueltas"
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_pin),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(12.dp).height(12.dp)
                )
                Text(
                    strings.looseNotesTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // Botón de menú para crear, eliminar o vincular notas
            Box {
                IconButton(
                    onClick = onMenuToggle,
                    modifier = Modifier.width(40.dp).height(40.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_menu_dots),
                        contentDescription = strings.looseNotesMenuDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(20.dp).height(20.dp)
                    )
                }
                // Menú desplegable con opciones
                DropdownMenu(
                    expanded = showNotesSueltasMenu,
                    onDismissRequest = onMenuToggle,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    // Mostrar opción de eliminar solo si hay notas
                    if(looseNotes.isNotEmpty()) {
                        // Botón toggle: cambia texto entre "Quitar nota" y "Cancelar"
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (showItemDelete) strings.cancelWithEmoji else strings.unlinkNoteFromEventOption,
                                    style = if (showItemDelete)
                                        MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    else
                                        MaterialTheme.typography.labelSmall
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(if (showItemDelete) Res.drawable.ic_close else Res.drawable.ic_link),
                                    contentDescription = null,
                                    tint = if (showItemDelete) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(18.dp).height(18.dp)
                                )
                            },
                            onClick = {
                                showItemDelete = !showItemDelete
                                if (showItemDelete) {
                                    showItemVincular = false
                                    selectedNoteForLinking = null
                                }
                            }
                        )

                        // Si está en ese modo, mostrar lista de notas para seleccionar cuál quitar
                        if (showItemDelete) {
                            HorizontalDivider(
                                Modifier,
                                DividerDefaults.Thickness,
                                DividerDefaults.color
                            )
                            // Lista scrolleable de notas para quitar (máximo 250.dp de altura)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 250.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                looseNotes.forEach { note ->
                                    DropdownMenuItem(
                                        text = { Text(note.title) },
                                        onClick = {
                                            // Quitar nota del evento (no la borra)
                                            onUnlinkNoteFromEvent(note.id)
                                            showItemDelete = false
                                            onMenuToggle()
                                        }
                                    )
                                }
                            }
                        }

                        // Separador entre opciones
                        HorizontalDivider(
                            Modifier,
                            DividerDefaults.Thickness,
                            DividerDefaults.color
                        )

                        // Botón toggle: cambia texto entre "Vincular a carpeta" y "Cancelar"
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (showItemVincular) strings.cancelWithEmoji else strings.linkToFolderOption,
                                    style = if (showItemVincular)
                                        MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    else
                                        MaterialTheme.typography.labelSmall
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(if (showItemVincular) Res.drawable.ic_close else Res.drawable.ic_attachment),
                                    contentDescription = null,
                                    tint = if (showItemVincular) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(18.dp).height(18.dp)
                                )
                            },
                            onClick = {
                                showItemVincular = !showItemVincular
                                if (showItemVincular) {
                                    showItemDelete = false
                                } else {
                                    selectedNoteForLinking = null
                                }
                            }
                        )

                        // Si está en modo vincular y NO hay nota seleccionada: mostrar lista de notas
                        if (showItemVincular && selectedNoteForLinking == null) {
                            HorizontalDivider(
                                Modifier,
                                DividerDefaults.Thickness,
                                DividerDefaults.color
                            )
                            // Subtítulo: seleccionar nota a vincular
                            DropdownMenuItem(
                                text = { Text(strings.selectNotePrompt, style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_note),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(16.dp).height(16.dp)
                                    )
                                },
                                onClick = {}
                            )
                            // Lista scrolleable de notas para vincular (máximo 200.dp de altura)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                looseNotes.forEach { note ->
                                    DropdownMenuItem(
                                        text = { Text(strings.noteLineItem(note.title), style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            // Guardar nota seleccionada y mostrar carpetas
                                            selectedNoteForLinking = note
                                        }
                                    )
                                }
                            }
                        }

                        // Si está en modo vincular y HAY nota seleccionada: mostrar lista de carpetas
                        if (showItemVincular && selectedNoteForLinking != null && notebooks.isNotEmpty()) {
                            HorizontalDivider(
                                Modifier,
                                DividerDefaults.Thickness,
                                DividerDefaults.color
                            )
                            // Mostrar nota seleccionada
                            DropdownMenuItem(
                                text = { Text(strings.selectedNoteLabel(selectedNoteForLinking!!.title), style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_note),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(16.dp).height(16.dp)
                                    )
                                },
                                onClick = {
                                    // Permitir cambiar la nota seleccionada
                                    selectedNoteForLinking = null
                                }
                            )
                            // Subtítulo: seleccionar carpeta
                            DropdownMenuItem(
                                text = { Text(strings.selectFolderPrompt, style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_folder),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(16.dp).height(16.dp)
                                    )
                                },
                                onClick = {}
                            )
                            // Lista scrolleable de carpetas (máximo 200.dp de altura)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                notebooks.forEach { notebook ->
                                    DropdownMenuItem(
                                        text = { Text(strings.noteLineItem(notebook.name), style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            // Vincular nota a carpeta
                                            viewModel.linkNoteToNotebook(selectedNoteForLinking!!.id, notebook.id)
                                            selectedNoteForLinking = null
                                            showItemVincular = false
                                            onMenuToggle()
                                        }
                                    )
                                }
                            }
                        }

                    }

                    // Separador
                    if (looseNotes.isNotEmpty()) {
                        HorizontalDivider(
                            Modifier,
                            DividerDefaults.Thickness,
                            DividerDefaults.color
                        )
                    }
                }
            }
        }
        // Mostrar componentes edibles para cada nota suelta
        looseNotes.forEach { note ->
            MostrarNota(
                noteId = note.id,
                currentTitle = note.title,
                currentContent = note.contentMd,
                onUnlinkFromEvent = onUnlinkNoteFromEvent
            )
        }
    }
}

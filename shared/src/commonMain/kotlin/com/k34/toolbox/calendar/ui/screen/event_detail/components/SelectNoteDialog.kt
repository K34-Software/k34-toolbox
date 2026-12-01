package com.k34.toolbox.calendar.ui.screen.event_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.i18n.calendarComponentsStrings
import com.k34.toolbox.core.bridge.LinkedNoteSummary
import com.k34.toolbox.core.bridge.NotebookSummary
import com.k34.toolbox.core.designsystem.K34Spacing
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_folder
import toolbox.shared.generated.resources.ic_pin

@Composable
fun SelectNoteDialog(
    allNotes: List<LinkedNoteSummary>,
    allNotebooks: List<NotebookSummary>,
    linkedNoteIds: Set<Long>,
    onNoteSelected: (LinkedNoteSummary) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = calendarComponentsStrings()
    // Agrupar notas por notebook
    val notesByNotebook = allNotes.groupBy { it.notebookId }
    val looseNotes = notesByNotebook[null] ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(K34Spacing.md),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                       onDismiss()
                }
            ) {
                Text("✕", style = MaterialTheme.typography.headlineMedium)
            }
        }
                // Título
                Text(
                    strings.selectNoteDialogTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider()

                // Carpetas con sus notas
                allNotebooks.forEach { notebook ->
                    val notesInNotebook = notesByNotebook[notebook.id] ?: emptyList()
                    val availableNotes = notesInNotebook.filterNot { it.id in linkedNoteIds }

                    if (availableNotes.isNotEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Nombre de la carpeta
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
                                modifier = Modifier.padding(start = K34Spacing.md)
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_folder),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.height(12.dp).width(12.dp)
                                )
                                Text(
                                    notebook.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            // Notas de la carpeta
                            availableNotes.forEach { note ->
                                Text(
                                    strings.noteLineItem(note.title),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNoteSelected(note) }
                                        .padding(K34Spacing.md, K34Spacing.sm)
                                )
                            }
                        }
                    }
                }

                // Separador si hay carpetas
                if (allNotebooks.any { (notesByNotebook[it.id] ?: emptyList()).any { note -> note.id !in linkedNoteIds } }) {
                    HorizontalDivider()
                }

                // Notas sueltas
                val availableLooseNotes = looseNotes.filterNot { it.id in linkedNoteIds }
                if (availableLooseNotes.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
                        modifier = Modifier.padding(start = K34Spacing.md)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_pin),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.height(12.dp).width(12.dp)
                        )
                        Text(
                            strings.looseNotesTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    availableLooseNotes.forEach { note ->
                        Text(
                            strings.noteLineItem(note.title),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNoteSelected(note) }
                                .padding(K34Spacing.md, K34Spacing.sm)
                        )
                    }
                }

                // Mensaje si no hay notas disponibles
                if (allNotes.all { it.id in linkedNoteIds }) {
                    Text(
                        strings.allNotesLinkedMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(K34Spacing.md)
                    )
                }


            }
    }

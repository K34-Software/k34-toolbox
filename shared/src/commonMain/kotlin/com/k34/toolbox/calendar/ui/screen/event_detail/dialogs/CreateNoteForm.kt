package com.k34.toolbox.calendar.ui.screen.event_detail.dialogs

import com.k34.toolbox.core.i18n.commonStrings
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
import androidx.compose.foundation.onClick
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MovableContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.i18n.calendarComponentsStrings
import com.k34.toolbox.core.bridge.NotebookSummary
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.designsystem.K34Spacing
import org.jetbrains.compose.resources.painterResource
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_close

@Composable
fun CreateNoteForm(
    noteTitle: String,
    noteContent:String,
    notebookName: String,
    selectedNotebookId: Long?,
    notebooks: List<NotebookSummary>,
    showNotebookDropdown: Boolean,
    onTitleChange: (String) -> Unit,
    onContentChange: (String)-> Unit,
    onNotebookNameChange: (String) -> Unit,
    onNotebookDropdownToggle: () -> Unit,
    onNotebookSelect: (Long?) -> Unit,
    onCreateNotebook: (String) -> Unit,
    onCancel: () -> Unit,
    onCreate: () -> Unit,
    onNoteCreated: (String, String, Long?) -> Unit = { _, _, _ -> },
    onFolderCreated: (String) -> Unit = {}
) {
    val strings = calendarComponentsStrings()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .padding(K34Spacing.md),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center) {
        Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                    onCancel()
                },
                modifier = Modifier.size(20.dp)
            ) {
                Icon(painter = painterResource(Res.drawable.ic_close),
                    contentDescription = commonStrings().close,
                    modifier = Modifier.size(18.dp))
            }
        }



        // Selector de carpeta
        Text(strings.folderOptionalLabel, style = MaterialTheme.typography.labelMedium, textDecoration = TextDecoration.Underline)

        Column(modifier = Modifier.fillMaxWidth()) {
            // Opción "Sin carpeta"
            val isNoneSelected = selectedNotebookId == null
            SelectableOptionRow(
                isSelected = isNoneSelected,
                onClick = { onNotebookSelect(null) },
            ) {
                Text(
                    strings.noFolderOption,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                if (isNoneSelected) {
                    Text(text = "✓", style = MaterialTheme.typography.labelMedium)
                }
            }

            // Carpetas disponibles (si ya existe alguna)
            if (notebooks.isNotEmpty()) {
                Spacer(modifier = Modifier.padding(K34Spacing.xs))
                notebooks.forEach { notebook ->
                    val isSelected = selectedNotebookId == notebook.id
                    SelectableOptionRow(
                        isSelected = isSelected,
                        onClick = { onNotebookSelect(notebook.id) },
                    ) {
                        Text(
                            notebook.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (isSelected){
                        Text(text = "✕",
                            modifier = Modifier.clickable(
                                enabled = true,
                                onClick = {
                                    onNotebookSelect(null)
                                }
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )}
                    }
                }
            }

            // "+ Añadir carpeta" siempre disponible, exista o no una carpeta previa
            var crearCarpeta by remember { mutableStateOf(false) }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {

                Text(text =if (!crearCarpeta){ strings.addFolderToggleOn}else{strings.cancelButton},
                    modifier = Modifier
                        .clickable(enabled = true , onClick = {
                            crearCarpeta= !crearCarpeta
                        }))
            }
                if (crearCarpeta) {
                    CreateNotebookForm(
                        notebookName = notebookName,
                        onNameChange = onNotebookNameChange,
                        onCancel = {
                            crearCarpeta = false
                            onNotebookNameChange("")
                        },
                        onCreate = {
                            if (notebookName.isNotBlank()) {
                                onCreateNotebook(notebookName)
                                onFolderCreated(notebookName)
                                onNotebookNameChange("")
                                crearCarpeta = false
                            }
                        },
                    )
                }

        }
        Text(strings.noteNameLabel, style = MaterialTheme.typography.labelMedium
            , textDecoration = TextDecoration.Underline)
        BorderlessField(
            value = noteTitle,
            onValueChange = onTitleChange,
            placeholder = strings.noteNamePlaceholder,
            textStyle = MaterialTheme.typography.bodySmall
        )

        Text(strings.noteDescriptionLabel, style = MaterialTheme.typography.labelMedium
            , textDecoration = TextDecoration.Underline)

        BorderlessField(
            value = noteContent,
            onValueChange = onContentChange,
            placeholder = strings.noteDescriptionPlaceholder,
            textStyle = MaterialTheme.typography.bodySmall,
            minLines = 4
        )


        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(K34Spacing.sm)) {

            CutCornerSurface(
                modifier = Modifier.fillMaxWidth(),
                gradientColors = listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center,
                onClick = {
                    if (noteTitle.isNotBlank()) {
                        onNoteCreated(noteTitle, noteContent, selectedNotebookId)
                        onCreate()
                    }
                },
            ) {
                Text(strings.createButton)
            }

        }
    }
}
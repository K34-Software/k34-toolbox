package com.k34.toolbox.calendar.ui.screen.event_detail.dialogs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.k34.toolbox.calendar.i18n.calendarComponentsStrings
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.CutCornerDialog

/// Diálogo modal para crear una carpeta (notebook) vinculada a un evento.
/// Antes era un panel inline; ahora usa CutCornerDialog, como el resto de
/// diálogos de la app. Se monta solo cuando debe verse (nada de AnimatedVisibility
/// alrededor: CutCornerDialog es un Dialog real con su propia animación).
@Composable
fun CreateNotebookForm(
    notebookName: String,
    onNameChange: (String) -> Unit,
    onCancel: () -> Unit,
    onCreate: () -> Unit,
) {
    val strings = calendarComponentsStrings()
    CutCornerDialog(
        onDismissRequest = onCancel,
        title = strings.newFolderDialogTitle,
        scrollable = false,
        actions = {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            Button(
                onClick = onCreate,
                enabled = notebookName.isNotBlank(),
                modifier = Modifier.weight(1f),
            ) {
                Text(strings.createButton)
            }
        },
    ) {

        BorderlessField(
            value = notebookName,
            onValueChange = onNameChange,
            placeholder = strings.notebookNameFieldLabel,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
            onSubmit = { if (notebookName.isNotBlank()) onCreate() },
        )
    }
}

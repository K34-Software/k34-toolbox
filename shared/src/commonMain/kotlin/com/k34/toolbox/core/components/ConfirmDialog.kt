package com.k34.toolbox.core.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.k34.toolbox.core.i18n.commonDialogStrings

/// Aviso de confirmación con 2 botones (cancelar / confirmar), construido
/// sobre CutCornerDialog. Pensado sobre todo para confirmar antes de borrar
/// (isDestructive = true tiñe el botón de confirmar en rojo), pero sirve
/// para cualquier confirmación de 2 opciones.
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    confirmText: String = commonDialogStrings().confirm,
    cancelText: String = commonDialogStrings().cancel,
    isDestructive: Boolean = false,
) {
    CutCornerDialog(
        onDismissRequest = onCancel,
        title = title,
        showCloseButton = false,
        scrollable = false,
        actions = {
            ConfirmDialogActions(
                onConfirm = onConfirm,
                onCancel = onCancel,
                confirmText = confirmText,
                cancelText = cancelText,
                isDestructive = isDestructive,
            )
        },
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun RowScope.ConfirmDialogActions(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    confirmText: String,
    cancelText: String,
    isDestructive: Boolean,
) {
    OutlinedButton(
        onClick = onCancel,
        modifier = Modifier.weight(1f),
    ) {
        Text(cancelText)
    }
    Button(
        onClick = onConfirm,
        modifier = Modifier.weight(1f),
        colors = if (isDestructive) {
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        } else {
            ButtonDefaults.buttonColors()
        },
    ) {
        Text(confirmText)
    }
}

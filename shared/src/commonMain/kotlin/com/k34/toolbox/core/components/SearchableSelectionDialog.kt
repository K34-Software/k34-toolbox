package com.k34.toolbox.core.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.i18n.commonDialogStrings

/// Diálogo con buscador para filtrar una lista, seleccionar un elemento y
/// confirmarlo con un botón — a diferencia de SelectionDialog (que
/// selecciona y cierra al primer click), aquí elegir una fila solo la
/// resalta; el diálogo se cierra al pulsar "Cancelar" o el botón de
/// confirmar. Pensado para listas largas (eventos, notas) donde conviene
/// filtrar antes de comprometerse a una elección.
@Composable
fun <T> SearchableSelectionDialog(
    title: String,
    items: List<T>,
    matches: (item: T, query: String) -> Boolean,
    onConfirm: (T) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    searchPlaceholder: String = commonDialogStrings().searchPlaceholder,
    confirmText: String = commonDialogStrings().select,
    cancelText: String = commonDialogStrings().cancel,
    emptyMessage: String = commonDialogStrings().noResults,
    itemContent: @Composable RowScope.(item: T) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<T?>(null) }
    val filtered = if (query.isBlank()) items else items.filter { matches(it, query) }

    CutCornerDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        actions = {
            OutlinedButton(
                onClick = onDismissRequest,
                modifier = Modifier.weight(1f),
            ) {
                Text(cancelText)
            }
            Button(
                onClick = { selected?.let(onConfirm) },
                enabled = selected != null,
                modifier = Modifier.weight(1f),
            ) {
                Text(confirmText)
            }
        },
    ) {
        BorderlessField(
            value = query,
            onValueChange = { query = it },
            placeholder = searchPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(K34Spacing.sm))
        if (filtered.isEmpty()) {
            Text(
                emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            filtered.forEach { item ->
                SelectableOptionRow(
                    isSelected = selected == item,
                    onClick = { selected = item },
                ) {
                    itemContent(item)
                }
            }
        }
    }
}

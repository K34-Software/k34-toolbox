package com.k34.toolbox.core.components

import com.k34.toolbox.core.i18n.commonStrings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.k34.toolbox.core.designsystem.K34Spacing

/// Diálogo para elegir un elemento de una lista (eventos, notas, carpetas...),
/// construido sobre CutCornerDialog. itemContent dibuja cada fila; el propio
/// diálogo solo se encarga del click y del estado vacío.
@Composable
fun <T> SelectionDialog(
    title: String,
    items: List<T>,
    onItemSelected: (T) -> Unit,
    onDismissRequest: () -> Unit,
    emptyMessage: String = commonStrings().noItemsAvailable,
    itemContent: @Composable (T) -> Unit,
) {
    CutCornerDialog(
        onDismissRequest = onDismissRequest,
        title = title,
    ) {
        if (items.isEmpty()) {
            Text(
                emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            items.forEach { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemSelected(item) }
                        .padding(vertical = K34Spacing.sm),
                ) {
                    itemContent(item)
                }
            }
        }
    }
}

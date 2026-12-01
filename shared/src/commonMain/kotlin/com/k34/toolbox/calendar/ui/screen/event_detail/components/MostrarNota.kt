package com.k34.toolbox.calendar.ui.screen.event_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.i18n.calendarComponentsStrings
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.notes.ui.screen.NoteMarkdownView

/// Nota vinculada a un evento, en solo lectura: título y contenido con el
/// Markdown renderizado por el mismo componente que el módulo de Notas (enlaces
/// desactivados, sin descargar imágenes). Las notas se editan en Notas; aquí
/// solo se puede desvincular del evento.
@Composable
fun MostrarNota(
    noteId: Long,
    currentTitle: String,
    currentContent: String,
    onUnlinkFromEvent: (noteId: Long) -> Unit = {},
) {
    val strings = calendarComponentsStrings()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .border(1.dp, color = MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(8.dp))
            .padding(K34Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.xs),
    ) {
        Text(
            text = currentTitle.ifBlank { strings.titlePlaceholder },
            style = MaterialTheme.typography.labelMedium,
            color = if (currentTitle.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
        )
        if (currentContent.isNotBlank()) {
            // El panel del evento ya hace scroll: la vista no añade el suyo.
            NoteMarkdownView(content = currentContent, scrollable = false)
        }
    }
}

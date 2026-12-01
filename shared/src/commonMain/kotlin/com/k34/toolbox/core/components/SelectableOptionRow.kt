package com.k34.toolbox.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.designsystem.K34Spacing

/// Fila de opción con borde que resalta cuando está seleccionada. Único punto de
/// verdad para el patrón repetido tres veces en CreateEventForm (selector de
/// categoría, toggle "Nueva Nota", toggle "Seleccionar Nota"), y reusado en
/// CreateNoteForm (selector de carpeta), NotesScreen (lista de notas),
/// SearchableSelectionDialog y el paso de tema del onboarding.
///
/// El grosor y color del borde cruzan con un spring en vez de saltar de golpe,
/// igual que CalendarDayCard — mismo patrón "elegir uno de N", mismo tratamiento
/// en toda la app.
@Composable
fun SelectableOptionRow(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(6.dp),
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable RowScope.() -> Unit,
) {
    val borderWidth by animateDpAsState(if (isSelected) 2.dp else 1.dp, label = "SelectableRowBorderWidth")
    val borderColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        label = "SelectableRowBorderColor",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp,shape=shape, clip = (false))
            .clip(shape)
            .background(backgroundColor, shape)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(K34Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )



}

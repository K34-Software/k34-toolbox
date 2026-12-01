package com.k34.toolbox.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.designsystem.K34Spacing

/// Contenedor con esquina cortada (CutCornerShape) + sombra + gradiente + borde.
/// Único punto de verdad para el patrón visual repetido en EventCard, EventDetailCard,
/// CalendarDayCard, CreateEventForm y SettingsCalendar, cada uno con su propia copia
/// inline del mismo Box(shadow+background+border).
@Composable
fun CutCornerSurface(
    modifier: Modifier = Modifier,
    cornerSize: Dp = 12.dp,
    elevation: Dp = 12.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    gradientColors: List<Color> = listOf(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.surfaceContainerLow,
    ),
    borderColor: Color = MaterialTheme.colorScheme.outline,
    borderWidth: Dp = 2.dp,
    contentPadding: Dp = K34Spacing.md,
    contentAlignment: Alignment = Alignment.TopStart,
    onClick: (() -> Unit)? = null,
    clickEnabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = CutCornerShape(topStart = cornerSize, bottomEnd = cornerSize)
    // El relleno es el gradiente que pasa cada caller (CutCornerButton lo usa para
    // pintar el color primario/deshabilitado). backgroundColor queda como base sólida
    // debajo por si el gradiente lleva alpha. Un gradiente de un solo color = sólido.
    val fillBrush = when {
        gradientColors.size >= 2 -> Brush.linearGradient(gradientColors)
        gradientColors.size == 1 -> Brush.linearGradient(listOf(gradientColors[0], gradientColors[0]))
        else -> Brush.linearGradient(listOf(backgroundColor, backgroundColor))
    }
    Box(
        modifier = modifier
            .shadow(elevation, shape = shape, clip = false)
            .clip(shape)
            .background(color = backgroundColor, shape = shape)
            .background(brush = fillBrush, shape = shape)
            .border(borderWidth, borderColor, shape)
            .let { if (onClick != null) it.clickable(enabled = clickEnabled, onClick = onClick) else it }
            .padding(contentPadding),
        contentAlignment = contentAlignment,
        content = content,
    )
}

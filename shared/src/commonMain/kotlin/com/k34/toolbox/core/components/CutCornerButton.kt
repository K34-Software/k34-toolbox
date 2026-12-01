package com.k34.toolbox.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.designsystem.K34Spacing

/// Botón de acción primaria con el estilo CutCornerSurface: relleno de color primario
/// cuando está habilitado, superficie neutra cuando no. Único punto de verdad para el
/// patrón repetido en formularios (crear categoría, crear evento, etc.) en vez de que
/// cada pantalla arme su propio CutCornerSurface + condicional de colores a mano.
///
/// Feedback táctil: la respuesta al toque ocurre en pointer-down (no al soltar) mediante
/// un ligero scale-down, y tanto el scale como el cruce de color habilitado/deshabilitado
/// usan springs críticamente amortiguados (sin rebote — este no es un gesto con momentum)
/// en vez de una transición de duración fija, para que sean interrumpibles y arranquen
/// siempre desde su valor visual actual si el estado cambia a mitad de animación.
@Composable
fun CutCornerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    cornerSize: Dp = 12.dp,
    elevation: Dp = 12.dp,
    contentPadding: Dp = K34Spacing.md,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Respuesta instantánea al presionar: spring rápido, sin rebote (no es un gesto con
    // momentum, es un tap). stiffness alto = "response" corto, ratio 1.0 = sin overshoot.
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "CutCornerButtonPressScale",
    )

    val colorSpec = spring<androidx.compose.ui.graphics.Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = colorSpec,
        label = "CutCornerButtonBackground",
    )
    val contentColor by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = colorSpec,
        label = "CutCornerButtonContent",
    )

    CutCornerSurface(
        modifier = modifier
            .scale(pressScale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        cornerSize = cornerSize,
        elevation = elevation,
        gradientColors = listOf(backgroundColor, backgroundColor),
        contentAlignment = Alignment.Center,
        contentPadding = contentPadding,
    ) {
        Text(text, color = contentColor
        , maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false)
    }
}

package com.k34.toolbox.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.designsystem.K34Spacing

/// Fila de círculos/swatches de color seleccionables, con check visible sobre el
/// elegido. Único punto de verdad para el selector de color repetido en
/// CreateEventForm y SettingsCalendar (que además dibujaban cada uno con su
/// propia conversión hex→Color, una de ellas con bug).
@Composable
fun ColorSwatchRow(
    colorOptions: List<String>,
    selectedColor: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    swatchSize: Dp = 40.dp,
    showBorder: Boolean = false,
    showShadow: Boolean = false,
    checkTextStyle: TextStyle? = null,
    horizontalSpacing: Dp = K34Spacing.xs,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = K34Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
    ) {
        colorOptions.forEach { color ->
            val swatchColor = Color.fromHex(color)
            // Texto/check legible sobre el swatch: negro sobre tonos claros, blanco
            // sobre oscuros. Los pasteles de la paleta caen todos en "negro".
            val onSwatch = if (swatchColor.luminance() > 0.4f) Color.Black else Color.White
            Box(
                modifier = Modifier
                    .size(swatchSize)
                    .let { if (showShadow) it.shadow(12.dp, shape = shape, clip = false) else it }
                    .background(color = swatchColor, shape = shape)
                    // Borde fino siempre: los pasteles claros se pierden contra la
                    // superficie sin él. `showBorder` añade además uno grueso.
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), shape)
                    .let { if (showBorder) it.border(2.dp, MaterialTheme.colorScheme.outline, shape) else it }
                    .clickable { onColorSelected(color) }
                    .padding(K34Spacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                if (selectedColor == color) {
                    if (checkTextStyle != null) {
                        Text("✓", color = onSwatch, style = checkTextStyle)
                    } else {
                        Text("✓", color = onSwatch)
                    }
                }
            }
        }
    }
}

package com.k34.toolbox.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.designsystem.K34Spacing

/// Campo de texto sin borde visible salvo al enfocarlo; muestra un placeholder
/// mientras está vacío. Único punto de verdad para este patrón en toda la app.
///
/// [onSubmit] es opt-in: cuando se pasa, Enter lo dispara en vez de insertar un
/// salto de línea — solo tiene sentido en campos de una línea ("nombre de la
/// carpeta", "título de la nota"), por eso no es el comportamiento por defecto
/// (rompería el salto de línea real en campos multilínea como el contenido).
@Composable
fun BorderlessField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    fillHeight: Boolean = false,
    onSubmit: (() -> Unit)? = null,
    singleLine: Boolean = false
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(4.dp)
    val borderColor = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
    val backgroundColor by animateColorAsState(
        if (isFocused) MaterialTheme.colorScheme.surfaceContainerLow else Color.Transparent ,
        label = "BorderlessFieldBackground",
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .border(1.5.dp, borderColor, RoundedCornerShape(4.dp))
            .padding(if (isFocused) K34Spacing.sm else K34Spacing.xs),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
            minLines = minLines,
            singleLine = singleLine,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)      // ← NUEVO
                .then(if (fillHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier)  // ← NUEVO
                .onFocusChanged { isFocused = it.isFocused }
                .let { base ->
                    if (onSubmit == null) base else base.onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                            onSubmit()
                            true
                        } else {
                            false
                        }
                    }
                },
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = textStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false
                        )
                    }
                    innerTextField()
                }
            },

        )
    }
}

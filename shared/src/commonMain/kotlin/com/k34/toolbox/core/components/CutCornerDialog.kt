package com.k34.toolbox.core.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.k34.toolbox.core.designsystem.K34Spacing

/// Shell modal único para toda la app: envuelve un Dialog real (por encima del
/// resto de la pantalla, con scrim) en un CutCornerSurface, con título/botón
/// de cerrar opcionales, cuerpo desplazable y una fila de acciones opcional.
/// Base para ConfirmDialog (avisos con 2 botones) y SelectionDialog (listas
/// de eventos, notas, etc.); úsalo directamente para cualquier otro caso.
///
/// Al aparecer, "materializa" con fade+scale (Compose Desktop no anima Dialog
/// por sí solo — sin esto el diálogo aparecía de golpe). La animación de salida
/// solo cubre el botón ✕/Escape/click-afuera (los tres pasan por
/// onDismissRequest); los botones de "actions" (confirmar/cancelar) siguen
/// cerrando al instante porque no tienen forma de pedir el cierre animado —
/// ver auditoría de UI para la mejora pendiente.
@Composable
fun CutCornerDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    showCloseButton: Boolean = true,
    scrollable: Boolean = true,
    maxWidth: Dp = 480.dp,
    maxHeight: Dp = 640.dp,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val visibleState = remember { MutableTransitionState(false) }
    LaunchedEffect(Unit) { visibleState.targetState = true }

    // Al pedir cierre por ✕/Escape/click-afuera: primero se reproduce la salida,
    // y solo cuando termina se llama al onDismissRequest real (que desmonta el
    // Dialog en el padre). Sin este intermedio, la salida nunca se vería.
    LaunchedEffect(visibleState.currentState, visibleState.targetState) {
        if (visibleState.isIdle && !visibleState.targetState) {
            onDismissRequest()
        }
    }

    Dialog(onDismissRequest = { visibleState.targetState = false }) {
        AnimatedVisibility(
            visibleState = visibleState,
            enter = fadeIn(tween(180)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
            ),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(140)),
        ) {
            CutCornerSurface(
                modifier = modifier
                    .widthIn(max = maxWidth)
                    .heightIn(max = maxHeight),
                gradientColors = listOf(
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                contentPadding = K34Spacing.lg,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (title != null || showCloseButton) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (title != null) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            if (showCloseButton) {
                                IconButton(onClick = { visibleState.targetState = false }) {
                                    Text("✕", style = MaterialTheme.typography.headlineMedium)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(K34Spacing.md))
                    }

                    Column(
                        modifier = if (scrollable) {
                            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                        } else {
                            Modifier
                        },
                        verticalArrangement = Arrangement.spacedBy(K34Spacing.sm),
                        content = content,
                    )

                    if (actions != null) {
                        Spacer(modifier = Modifier.height(K34Spacing.md))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm),
                            content = actions,
                        )
                    }
                }
            }
        }
    }
}

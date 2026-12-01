package com.k34.toolbox

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.k34.toolbox.core.startup.StartupErrorScreen
import com.k34.toolbox.core.startup.startApp
import java.awt.Dimension
import java.awt.GraphicsEnvironment

const val APP_DISPLAY_NAME = "K34 Toolbox"

/// Tamaño mínimo de la ventana. 640 de alto es el maxHeight de CutCornerDialog
/// (el elemento de altura fija más grande); 1000 de ancho deja ~90 dp por día
/// en el calendario (reparto 2:1 con la lista de eventos). En coordenadas AWT,
/// que en Compose Desktop equivalen a dp en macOS y en Windows con escalado.
private val MIN_WINDOW_SIZE = Dimension(1000, 640)

/// Tamaño al salir de maximizada.
private val RESTORED_WINDOW_SIZE = DpSize(1280.dp, 800.dp)

fun main() {
    val startupError = startApp()
    application {
        val windowState = rememberWindowState(
            placement = WindowPlacement.Maximized,
            size = RESTORED_WINDOW_SIZE,
        )
        Window(onCloseRequest = ::exitApplication, title = APP_DISPLAY_NAME, state = windowState) {
            LaunchedEffect(Unit) {
                window.minimumSize = minimumWindowSize(usableScreenArea())
            }
            if (startupError == null) App() else StartupErrorScreen(startupError)
        }
    }
}

/// El mínimo nunca puede ser mayor que el área útil de la pantalla (sin barra de
/// tareas ni barra de menús): en un portátil 1366x768 con escalado al 125 %
/// quedan ~1093x582 y la ventana se saldría de la pantalla.
internal fun minimumWindowSize(usable: Dimension?): Dimension =
    if (usable == null) {
        MIN_WINDOW_SIZE
    } else {
        Dimension(minOf(MIN_WINDOW_SIZE.width, usable.width), minOf(MIN_WINDOW_SIZE.height, usable.height))
    }

private fun usableScreenArea(): Dimension? =
    runCatching { GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds.size }.getOrNull()

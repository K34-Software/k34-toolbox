package com.k34.toolbox.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

/**
 * Refleja el ajuste "tema" de app_settings (Fase 0 del roadmap).
 * SYSTEM sigue la preferencia de tema del sistema operativo.
 */
enum class K34ThemeMode { LIGHT, DARK, SYSTEM }

/**
 * --card-radius: 6px en global.css. Es el único radio documentado en los
 * tokens de k34.es; el resto de la escala (extraSmall/large) son valores
 * razonables por proximidad, no vienen de global.css.
 */
private val K34Shapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),  // card-radius real
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

/**
 * Tema raíz de K34 Toolbox. Envuelve cualquier pantalla:
 *
 *   K34Theme(themeMode = settings.theme) {
 *       MonthViewScreen()
 *   }
 *
 * Ya existen las dos paletas (K34Color.kt): k34DarkColorScheme() mapea
 * los tokens reales de global.css; k34LightColorScheme() es una paleta
 * derivada, no un token oficial de k34.es — ver la nota en K34Color.kt
 * si algún día hay que sustituirla por una paleta clara de verdad.
 */
@Composable
fun K34Theme(
    themeMode: K34ThemeMode = K34ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        K34ThemeMode.DARK -> true
        K34ThemeMode.LIGHT -> false
        K34ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) k34DarkColorScheme() else k34LightColorScheme()

    CompositionLocalProvider(LocalK34IsDark provides useDark) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = K34Typography,
            shapes = K34Shapes,
            content = content,
        )
    }
}

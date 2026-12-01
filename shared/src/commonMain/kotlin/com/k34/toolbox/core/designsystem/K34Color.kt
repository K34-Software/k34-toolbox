package com.k34.toolbox.core.designsystem


import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Expone si el tema activo ES en la práctica oscuro o claro, ya resuelto
 * (K34ThemeMode.SYSTEM incluido) — lo fija K34Theme() en K34Theme.kt.
 * No se lee directamente casi nunca; sirve de soporte a K34SemanticColors.
 */
internal val LocalK34IsDark = compositionLocalOf { true }

/**
 * Colores en crudo, copiados 1:1 de global.css (k34.es, v2).
 * No los uses directamente en composables — pasa siempre por
 * MaterialTheme.colorScheme o por K34SemanticColors.
 */
internal object K34Palette {
    val Bg = Color(0xFF161E24)
    val Deep = Color(0xFF0F1820)
    val CyanNeon = Color(0xFF00E5FF)
    val CyanMid = Color(0xFF00B8CC)
    val CyanSoft = Color(0xFF007A8A)
    val White = Color(0xFFE8F4F8)
    val WhiteMuted = Color(0xFFB0CDD6)

    val Success = Color(0xFF27AE60)
    val Error = Color(0xFFE74C3C)
    val Amber = Color(0xFFF5A623)

    // rgba(0, 229, 255, 0.03) / 0.15 — mismos valores que --card-fill / --card-border
    val CardFill = Color(0x0800E5FF)
    val CardBorder = Color(0x2600E5FF)
}

/**
 * Colores con significado, para casos que Material3 no cubre con un rol propio
 * (p. ej. no existe ColorScheme.warning). A diferencia de K34Palette, sí
 * reaccionan al tema activo — se leen dentro de un @Composable, dentro de
 * K34Theme { ... }:
 *
 *   Text("Límite superado", color = K34SemanticColors.warning())
 */
object K34SemanticColors {
    @Composable
    fun success() = if (LocalK34IsDark.current) K34Palette.Success else K34LightPalette.Success

    @Composable
    fun warning() = if (LocalK34IsDark.current) K34Palette.Amber else K34LightPalette.Amber

    @Composable
    fun error() = if (LocalK34IsDark.current) K34Palette.Error else K34LightPalette.Error

    @Composable
    fun cardFill() = if (LocalK34IsDark.current) K34Palette.CardFill else K34LightPalette.CardFill

    @Composable
    fun cardBorder() = if (LocalK34IsDark.current) K34Palette.CardBorder else K34LightPalette.CardBorder
}

/**
 * Paleta clara — no existe en global.css (k34.es solo documenta el tema
 * oscuro), así que se ha diseñado por derivación de la paleta oscura en
 * vez de inventar colores nuevos, para que ambos temas se sientan de la
 * misma marca:
 *   - El fondo y el texto se intercambian: K34Palette.Bg (#161E24), que en
 *     oscuro es el fondo, pasa a ser el color de texto en claro. El blanco
 *     cálido de texto (White) se convierte en el fondo.
 *   - El cian sigue siendo el acento, pero oscurecido: CyanNeon (#00E5FF)
 *     solo funciona como "glow" sobre fondo oscuro — sobre blanco pierde
 *     casi todo el contraste. Se usa una versión más saturada y oscura del
 *     mismo tono (~185°) para que el texto/iconos en cian sigan siendo
 *     legibles en fondo claro.
 *   - success/error/warning se oscurecen ligeramente por el mismo motivo:
 *     los tonos elegidos para brillar sobre #161E24 no dan suficiente
 *     contraste como texto sobre blanco.
 *
 * Pendiente de validar con diseño real de k34.es si esta paleta llega a
 * producción — es una extrapolación razonada, no un token oficial.
 */
internal object K34LightPalette {
    val Bg = Color(0xFFF6FAFB)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFE6EEF1)

    val Ink = K34Palette.Bg              // texto principal = el fondo oscuro, invertido
    val InkMuted = Color(0xFF52707C)     // texto secundario, tono derivado de WhiteMuted

    val CyanPrimary = Color(0xFF00737F)       // CyanSoft oscurecido para contraste en claro
    val CyanPrimaryContainer = Color(0xFFCDEFF4)
    val OnCyanPrimaryContainer = Color(0xFF00323A)
    val CyanSecondary = Color(0xFF0099AD)     // CyanMid oscurecido

    val Success = Color(0xFF1E7E44)
    val Error = Color(0xFFC0392B)
    val Amber = Color(0xFFB7791F)

    val CardFill = Color(0x0A00737F)   // rgba(0,115,127,0.04)
    val CardBorder = Color(0x2E00737F) // rgba(0,115,127,0.18)
}

fun k34LightColorScheme(): ColorScheme = lightColorScheme(
    primary = K34LightPalette.CyanPrimary,
    onPrimary = Color.White,
    primaryContainer = K34LightPalette.CyanPrimaryContainer,
    onPrimaryContainer = K34LightPalette.OnCyanPrimaryContainer,

    secondary = K34LightPalette.CyanSecondary,
    onSecondary = Color.White,

    background = K34LightPalette.Bg,
    onBackground = K34LightPalette.Ink,

    surface = K34LightPalette.Surface,
    onSurface = K34LightPalette.Ink,
    surfaceVariant = K34LightPalette.SurfaceVariant,
    onSurfaceVariant = K34LightPalette.InkMuted,

    surfaceContainer = K34LightPalette.SurfaceVariant,
    surfaceContainerHigh = Color(0xFFDCE6E9),
    surfaceContainerLow = K34LightPalette.Surface,

    outline = K34LightPalette.CardBorder,
    outlineVariant = K34LightPalette.CardFill,

    error = K34LightPalette.Error,
    onError = Color.White,
)

// ColorScheme oscuro — mapea 1:1 los tokens reales de global.css (k34.es, v2).
fun k34DarkColorScheme(): ColorScheme = darkColorScheme(
    primary = K34Palette.CyanNeon,
    onPrimary = K34Palette.Deep,
    primaryContainer = K34Palette.CyanSoft,
    onPrimaryContainer = K34Palette.White,

    secondary = K34Palette.CyanMid,
    onSecondary = K34Palette.Deep,

    background = K34Palette.Bg,
    onBackground = K34Palette.White,

    surface = K34Palette.Bg,
    onSurface = K34Palette.White,
    surfaceVariant = K34Palette.Deep,
    onSurfaceVariant = K34Palette.WhiteMuted,

    surfaceContainer = K34Palette.Deep,
    surfaceContainerHigh = K34Palette.Deep,
    surfaceContainerLow = K34Palette.Bg,

    outline = K34Palette.CardBorder,
    outlineVariant = K34Palette.CardFill,

    error = K34Palette.Error,
    onError = K34Palette.White,
)

package com.k34.toolbox.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Escala tomada de global.css (k34.es, v2):
 *   text-xs 12 · text-sm 14 · text-base 16 · text-lg 20 · text-xl 24 · text-2xl 32 · text-4xl 48
 *   fw-normal 700 · fw-bold 800 · fw-black 900
 *   lh-tight 1.2 · lh-normal 1.5 · lh-loose 1.6
 *   ls-normal 0 · ls-nav 1sp · ls-title 2sp
 *
 * Los pesos 700/800/900 son la identidad de marca (títulos, nav, acentos).
 * Día 8, entrada 20: en texto denso (formularios, tablas, listas largas de
 * Presupuestos/Gastos/Notas) ese peso cansa la vista, así que se añaden dos
 * pesos intermedios que k34.es no usa en la web pero que la app sí necesita.
 * Estos NO están en el Typography de Material3 (que tiene 15 slots fijos) —
 * van en K34DenseTextStyles, aparte.
 */
private const val LH_TIGHT = 1.2f
private const val LH_NORMAL = 1.5f
private const val LH_LOOSE = 1.6f

private fun k34Style(
    size: Int,
    weight: FontWeight,
    lineHeightRatio: Float = LH_NORMAL,
    letterSpacing: Int = 0,
) = TextStyle(
    fontSize = size.sp,
    fontWeight = weight,
    lineHeight = (size * lineHeightRatio).sp,
    letterSpacing = letterSpacing.sp,
)

val K34Typography = Typography(
    // text-4xl 48 · fw-black 900 · hero, mega título (uso puntual, no en pantallas densas)
    displayLarge = k34Style(48, FontWeight.Black, LH_TIGHT, letterSpacing = 2),

    // text-2xl 32 · fw-bold 800 · h2 de sección
    headlineLarge = k34Style(32, FontWeight.ExtraBold, LH_TIGHT, letterSpacing = 2),

    // text-xl 24 · fw-bold 800 · h3
    headlineSmall = k34Style(24, FontWeight.ExtraBold, LH_TIGHT, letterSpacing = 2),

    // text-lg 20 · fw-bold 800 · h4, subtítulos, cabeceras de pantalla (MonthView, Dashboard...)
    titleLarge = k34Style(20, FontWeight.ExtraBold, LH_TIGHT),

    // text-base 16 · fw-normal 700 · título de card/fila destacada
    titleMedium = k34Style(16, FontWeight.Bold, LH_NORMAL),

    // text-base 16 · fw-normal 700 · cuerpo de lectura corto (descripciones, blurbs)
    bodyLarge = k34Style(16, FontWeight.Bold, LH_LOOSE),

    // text-sm 14 · fw-normal 700 · nav, metadatos, labels secundarios
    bodyMedium = k34Style(14, FontWeight.Bold, LH_NORMAL, letterSpacing = 1),

    // text-xs 12 · fw-normal 700 · labels, chips, texto auxiliar
    labelSmall = k34Style(12, FontWeight.Bold, LH_NORMAL, letterSpacing = 1),
)

/**
 * Estilos de texto denso (Día 8, entrada 20) — para el editor de notas,
 * las tablas de partidas de Presupuestos y los listados de Gastos.
 * Se usan directamente, no a través de MaterialTheme.typography:
 *   Text("...", style = K34DenseTextStyles.body)
 */
object K34DenseTextStyles {
    // Cuerpo denso general: párrafos de nota, filas de tabla
    val body = k34Style(16, FontWeight.Medium, LH_NORMAL)

    // Variante más pequeña: celdas de tabla estrechas, texto auxiliar denso
    val bodySmall = k34Style(14, FontWeight.Normal, LH_NORMAL)
}

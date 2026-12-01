package com.k34.toolbox.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/// Contraste mínimo de WCAG 2.x (AA) para texto normal.
const val MIN_TEXT_CONTRAST = 4.5f

/// Ratio de contraste WCAG entre dos colores opacos (de 1 a 21).
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/// Devuelve [fg] tal cual si ya contrasta al menos [min] con todos los
/// [backgrounds] (opacos); si no, lo oscurece (fondos claros) o lo aclara
/// (fondos oscuros) lo justo para llegar. Así el texto conserva el tono de la
/// categoría siempre que se pueda.
fun readableOn(fg: Color, backgrounds: List<Color>, min: Float = MIN_TEXT_CONTRAST): Color {
    fun ok(c: Color) = backgrounds.all { contrastRatio(c, it) >= min }
    if (ok(fg)) return fg
    val towards = if (backgrounds.maxOf { it.luminance() } > 0.18f) Color.Black else Color.White
    for (step in 1..20) {
        val candidate = lerp(fg, towards, step / 20f)
        if (ok(candidate)) return candidate
    }
    return towards
}

package com.k34.toolbox

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.k34.toolbox.core.components.K34_CATEGORY_COLOR_OPTIONS
import com.k34.toolbox.core.components.fromHex
import com.k34.toolbox.core.designsystem.K34LightPalette
import com.k34.toolbox.core.designsystem.K34Palette
import com.k34.toolbox.core.designsystem.MIN_TEXT_CONTRAST
import com.k34.toolbox.core.designsystem.contrastRatio
import com.k34.toolbox.core.designsystem.k34DarkColorScheme
import com.k34.toolbox.core.designsystem.k34LightColorScheme
import com.k34.toolbox.core.designsystem.readableOn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/// Texto de las etiquetas de evento del calendario: cada color de categoría,
/// en claro y en oscuro, sobre el fondo real del pill (categoría al 22 % sobre
/// la celda, que a su vez lleva la categoría al 12 %).
class ContrastTest {
    private fun chipBackgrounds(cat: Color, surface: Color): List<Color> {
        val chipBg = cat.copy(alpha = 0.22f)
        return listOf(
            chipBg.compositeOver(surface),
            chipBg.compositeOver(cat.copy(alpha = 0.12f).compositeOver(surface)),
        )
    }

    @Test
    fun `event chip text reaches 4_5 to 1 for every category in both themes`() {
        for ((theme, surface) in listOf("claro" to k34LightColorScheme().surface, "oscuro" to k34DarkColorScheme().surface)) {
            for (hex in K34_CATEGORY_COLOR_OPTIONS) {
                val cat = Color.fromHex(hex)
                val bgs = chipBackgrounds(cat, surface)
                val text = readableOn(cat, bgs)
                val before = bgs.minOf { contrastRatio(cat, it) }
                val after = bgs.minOf { contrastRatio(text, it) }
                println("contraste $theme #$hex: antes %.2f, después %.2f".format(before, after))
                assertTrue(after >= MIN_TEXT_CONTRAST, "$theme #$hex: $after")
            }
        }
    }

    @Test
    fun `selected tab and budget status filter labels reach 4_5 to 1`() {
        for ((theme, scheme) in listOf("claro" to k34LightColorScheme(), "oscuro" to k34DarkColorScheme())) {
            // Pestaña Mes/Trimestre/Año seleccionada: primary sobre primary al 15 %.
            val tabBg = scheme.primary.copy(alpha = 0.15f).compositeOver(scheme.surface)
            val tab = contrastRatio(readableOn(scheme.primary, listOf(tabBg)), tabBg)
            assertTrue(tab >= MIN_TEXT_CONTRAST, "$theme pestaña: $tab")
        }
        val statusColors = listOf(
            "claro" to listOf(K34LightPalette.Amber, K34LightPalette.Success, K34LightPalette.Error) to k34LightColorScheme().surface,
            "oscuro" to listOf(K34Palette.Amber, K34Palette.Success, K34Palette.Error) to k34DarkColorScheme().surface,
        )
        for ((themeAndColors, surface) in statusColors) {
            val (theme, colors) = themeAndColors
            for (c in colors) {
                val r = contrastRatio(readableOn(c, listOf(surface)), surface)
                assertTrue(r >= MIN_TEXT_CONTRAST, "$theme estado $c: $r")
            }
        }
    }

    @Test
    fun `colour that already contrasts is left untouched`() {
        val dark = Color(0xFF161E24)
        assertEquals(Color.White, readableOn(Color.White, listOf(dark)))
    }

    @Test
    fun `wcag reference values`() {
        assertEquals(21f, contrastRatio(Color.Black, Color.White), 0.01f)
        assertEquals(1f, contrastRatio(Color.White, Color.White), 0.01f)
    }
}

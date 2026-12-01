package com.k34.toolbox.core.components

import androidx.compose.ui.graphics.Color

/// Paleta por defecto para categorías/etiquetas. Fuente única (CreateEventForm,
/// SettingsCalendar, ExpensesScreen).
///
/// Estos 10 tonos están pensados como **color de fondo**: EventCard rellena la
/// tarjeta con el color de la categoría del evento, así que son pasteles claros
/// (luminancia relativa ≈ 0.60 para los 10, normalizada) sobre los que un texto
/// oscuro fijo (#23282F) da ≥9:1 de contraste en ambos temas. El check de
/// ColorSwatchRow y los puntos de color de otras pantallas eligen texto
/// negro/blanco según la luminancia del swatch, así que también funcionan con
/// estos pasteles.
///
/// Los 10 matices están repartidos cada 36° en la rueda de color con la misma
/// saturación (45%) y luminancia normalizada por matiz — antes varios pares
/// (p. ej. el salmón y el melocotón, o los dos verdes menta) quedaban a menos
/// de 25° de distancia con saturación/luminancia casi idénticas y eran
/// prácticamente indistinguibles a simple vista en la lista de categorías.
/// Al añadir o quitar colores, mantén el reparto uniforme (360°/n) en vez de
/// insertar tonos sueltos cerca de los existentes.
///
/// Nota: cambiar estos valores NO reescribe las categorías ya guardadas (cada
/// una tiene su hex propio en BD); las existentes conservan su color anterior
/// hasta que se vuelvan a editar.
val K34_CATEGORY_COLOR_OPTIONS = listOf(
    "E8C2C2", "DEC9A8", "C4D28A", "A6D899", "9CD9B4",
    "96D7D7", "BCCCE6", "CEC7EA", "E0C1E8", "E7C1D8"
)

/// Convierte un hex RRGGBB (con o sin '#') a Color, forzando alpha opaco.
/// Único punto de verdad: antes había 3 copias con comportamiento distinto
/// (una crasheaba con hex inválido, otra corrompía cualquier color que
/// empezara por "FF" al confundir el canal rojo con un prefijo de alpha).
fun Color.Companion.fromHex(hex: String): Color {
    return try {
        if (hex.isEmpty()) return Color(0xFFFF5722)

        val cleanHex = hex.removePrefix("#")
        val paddedHex = if (cleanHex.length < 6) {
            cleanHex.padStart(6, '0')
        } else {
            cleanHex.take(6)
        }

        val colorValue: Long = paddedHex.toLong(16).or(0xFF000000L)
        Color(colorValue)
    } catch (e: Exception) {
        Color(0xFFFF5722)
    }
}

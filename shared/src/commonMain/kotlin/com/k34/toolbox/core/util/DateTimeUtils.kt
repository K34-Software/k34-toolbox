package com.k34.toolbox.core.util

/// Parsea fecha ("YYYY-MM-DD") y hora ("HH:mm") a Instant, o null si el formato
/// es inválido. Único punto de verdad: antes había 3 copias de esta lógica
/// (MonthViewScreen, EventDetailCard, EventDetailOverlay) y ninguna capturaba
/// excepciones — un formato mal escrito por el usuario lanzaba
/// NumberFormatException sin capturar dentro de un onClick/coroutine. Movida de
/// calendar/ui/screen/ a core/util/ porque Presupuestos y Gastos la necesitan
/// igual que Calendario.
fun parseDateTimeOrNull(dateStr: String, timeStr: String): kotlin.time.Instant? {
    return try {
        val dateParts = dateStr.split("-")
        val timeParts = timeStr.split(":")
        if (dateParts.size != 3 || timeParts.size != 2) return null

        val (year, month, day) = dateParts.map { it.toInt() }
        val (hour, minute) = timeParts.map { it.toInt() }
        val javaLocalDateTime = java.time.LocalDateTime.of(year, month, day, hour, minute)
        val instant = javaLocalDateTime.atZone(java.time.ZoneId.of("UTC")).toInstant()
        kotlin.time.Instant.fromEpochMilliseconds(instant.toEpochMilli())
    } catch (e: Exception) {
        null
    }
}

/// Parsea solo fecha ("YYYY-MM-DD") a Instant (medianoche UTC), o null si el
/// formato es inválido. Para campos que no piden hora (fecha de un movimiento
/// de Gastos, por ejemplo) sin forzar a reutilizar parseDateTimeOrNull con una
/// hora fija arbitraria.
fun parseDateOnlyOrNull(dateStr: String): kotlin.time.Instant? = parseDateTimeOrNull(dateStr, "00:00")

/// "HH:mm" de un Instant. Único formateador de hora de la app: las horas se
/// guardan como hora de pared codificada en UTC (ver parseDateTimeOrNull), así
/// que se leen también en UTC.
fun formatHourMinute(instant: kotlin.time.Instant): String {
    val t = java.time.Instant.ofEpochMilli(instant.toEpochMilliseconds()).atZone(java.time.ZoneOffset.UTC)
    return "${t.hour.toString().padStart(2, '0')}:${t.minute.toString().padStart(2, '0')}"
}

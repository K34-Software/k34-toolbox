package com.k34.toolbox.calendar.domain.usecase

import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.model.RecurrenceRule
import com.k34.toolbox.calendar.domain.repository.CalendarCategory
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

/// Genera el contenido de un archivo .ics (iCalendar, RFC 5545) a partir de
/// eventos "base" (sin expandir recurrencias — un VEVENT maestro con su propio
/// RRULE, no una fila por ocurrencia) más las reglas de recurrencia que
/// realmente usan.
///
/// Vive en calendar/domain/usecase/ (no en core/) porque opera sobre los
/// modelos de dominio propios de Calendario (Event, RecurrenceRule,
/// CalendarCategory) y, de momento, ningún otro módulo necesita exportar a
/// iCalendar — si en el futuro Gastos/Presupuestos necesitaran algo similar,
/// sería el momento de extraer la parte genérica (escapado de texto, formato
/// de fecha UTC) a core/util/, no antes.
///
/// Limitación conocida y deliberada: no implementa el "line folding" de líneas
/// largas (>75 octetos) que exige el RFC completo — para los campos que
/// generamos (título, nombre de categoría) es una simplificación aceptable;
/// un parser estricto que exija folding con títulos muy largos podría
/// rechazarlo, pero los parsers reales probados (Google Calendar, Calendario
/// de macOS) lo aceptan igual.
class ExportEventsToIcs {
    operator fun invoke(
        events: List<Event>,
        recurrenceRules: Map<Long, RecurrenceRule>,
        categories: Map<Long, CalendarCategory> = emptyMap(),
        now: Instant = Clock.System.now(),
    ): String {
        val builder = StringBuilder()
        fun line(text: String) {
            builder.append(text).append("\r\n")
        }

        line("BEGIN:VCALENDAR")
        line("VERSION:2.0")
        line("PRODID:-//K34 Software//K34 Toolbox//ES")

        events.forEach { event ->
            line("BEGIN:VEVENT")
            line("UID:${event.id}@k34toolbox")
            line("DTSTAMP:${formatUtc(now)}")
            line("DTSTART:${formatFloating(event.startAt)}")
            line("DTEND:${formatFloating(event.endAt)}")
            line("SUMMARY:${escapeText(event.title)}")

            event.categoryId
                ?.let { categoryId -> categories[categoryId] }
                ?.let { category -> line("CATEGORIES:${escapeText(category.name)}") }

            event.recurrenceRuleId
                ?.let { ruleId -> recurrenceRules[ruleId] }
                ?.let { rule -> line("RRULE:${buildRRule(rule)}") }

            line("END:VEVENT")
        }

        line("END:VCALENDAR")
        return builder.toString()
    }

    private fun buildRRule(rule: RecurrenceRule): String {
        val parts = mutableListOf("FREQ=${rule.frequency.uppercase()}", "INTERVAL=${rule.interval}")
        if (rule.frequency.equals("WEEKLY", ignoreCase = true) && !rule.byDay.isNullOrBlank()) {
            parts.add("BYDAY=${rule.byDay}")
        }
        rule.endsAt?.let { until ->
            parts.add("UNTIL=${formatFloating(until)}")
        }
        return parts.joinToString(";")
    }

    /// TEXT (RFC 5545 §3.3.11): escapa backslash, coma, punto y coma y saltos de
    /// línea con "\" delante. El orden importa — backslash va primero, para no
    /// escapar dos veces las barras que las demás reglas introducen.
    private fun escapeText(text: String): String =
        text
            .replace("\\", "\\\\")
            .replace(",", "\\,")
            .replace(";", "\\;")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace("\r", "\\n")

    /// Hora "flotante" del RFC 5545 (§3.3.5, forma 1): "YYYYMMDDTHHMMSS", sin Z.
    /// La app guarda la hora de pared que escribe el usuario (09:00) codificada
    /// como si fuera UTC (ver core/util/DateTimeUtils.kt). Exportarla con Z hacía
    /// que Google/Apple Calendar la desplazaran a la zona local (09:00 -> 10:00 u
    /// 11:00 en Madrid). Como hora flotante, cualquier calendario la muestra a las
    /// 09:00 en la zona de quien la importa, que es lo que el usuario ve en la app.
    /// UNTIL usa el mismo formato porque el RFC exige que coincida con DTSTART.
    private fun formatFloating(instant: Instant): String = formatDateTime(instant)

    /// DATE-TIME en UTC ("...Z"): solo para DTSTAMP, que el RFC exige en UTC.
    private fun formatUtc(instant: Instant): String = formatDateTime(instant) + "Z"

    private fun formatDateTime(instant: Instant): String {
        val dt = instant.toLocalDateTime(TimeZone.UTC)
        val year = dt.year.toString().padStart(4, '0')
        val month = dt.month.number.toString().padStart(2, '0')
        val day = dt.day.toString().padStart(2, '0')
        val hour = dt.hour.toString().padStart(2, '0')
        val minute = dt.minute.toString().padStart(2, '0')
        val second = dt.second.toString().padStart(2, '0')
        return "$year$month${day}T$hour$minute$second"
    }
}

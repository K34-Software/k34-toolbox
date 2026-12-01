package com.k34.toolbox.calendar.domain.usecase

import com.k34.toolbox.calendar.domain.model.Event
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.milliseconds

/// Reparte los eventos por día del mes [year]/[month]: un evento de varios días
/// aparece en cada día que cubre dentro de ese mes. El fin es exclusivo (un
/// evento que acaba a las 00:00 no ocupa ese día). Fechas en UTC, como el resto
/// del calendario.
fun groupEventsByDay(events: List<Event>, year: Int, month: Int): Map<Int, List<Event>> {
    val monthStart = LocalDate(year, Month(month), 1)
    val monthEnd = monthStart.plus(DatePeriod(months = 1)).minus(DatePeriod(days = 1))
    val byDay = mutableMapOf<Int, MutableList<Event>>()
    for (event in events) {
        val lastInstant = if (event.endAt > event.startAt) event.endAt - 1.milliseconds else event.startAt
        val first = maxOf(event.startAt.toLocalDateTime(TimeZone.UTC).date, monthStart)
        val last = minOf(lastInstant.toLocalDateTime(TimeZone.UTC).date, monthEnd)
        var day = first
        while (day <= last) {
            byDay.getOrPut(day.day) { mutableListOf() }.add(event)
            day = day.plus(DatePeriod(days = 1))
        }
    }
    return byDay
}

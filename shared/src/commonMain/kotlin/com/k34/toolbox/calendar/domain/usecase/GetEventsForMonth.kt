package com.k34.toolbox.calendar.domain.usecase

import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.model.RecurrenceRule
import com.k34.toolbox.calendar.domain.repository.CalendarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transform
import kotlinx.datetime.DatePeriod
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class GetEventsForMonth(private val repository: CalendarRepository) {
    operator fun invoke(year: Int, month: Int): Flow<List<Event>> {
        val startDate = LocalDate(year, Month(month), 1)
        val endDate = if (month == 12) {
            LocalDate(year + 1, Month(1), 1)
        } else {
            LocalDate(year, Month(month + 1), 1)
        }

        val startInstant = startDate.atStartOfDayIn(TimeZone.UTC)
        val endInstant = endDate.atStartOfDayIn(TimeZone.UTC)

        return repository.observeEventsBetween(startInstant, endInstant)
            .transform { events ->
                emit(expandRecurringEvents(events, startInstant, endInstant))
            }
    }

    private suspend fun expandRecurringEvents(
        events: List<Event>,
        from: Instant,
        to: Instant,
    ): List<Event> {
        val expanded = mutableListOf<Event>()

        for (event in events) {
            if (event.recurrenceRuleId == null) {
                // Evento no recurrente: se añade si solapa con el mes (incluye
                // los de varios días que empezaron el mes anterior).
                if (event.startAt < to && event.endAt > from) {
                    expanded.add(event)
                }
            } else {
                // Load recurrence rule and expand
                val rule = repository.getRecurrenceRuleById(event.recurrenceRuleId)
                if (rule != null) {
                    // Get the base date from event start time
                    val baseDate = event.startAt
                        .toLocalDateTime(TimeZone.UTC)
                        .date

                    // Check if this rule has already ended
                    if (rule.endsAt != null && rule.endsAt < from) {
                        // Rule ended before this month, skip
                        continue
                    }

                    // Determine the range for expansion
                    val expansionTo = if (rule.endsAt != null && rule.endsAt < to) {
                        rule.endsAt
                    } else {
                        to
                    }

                    // Generate all occurrence dates for this rule in the month
                    val occurrenceDates = generateRecurrenceDates(
                        baseDate = baseDate,
                        frequency = rule.frequency,
                        interval = rule.interval,
                        byDay = rule.byDay,
                        startInstant = from,
                        endInstant = expansionTo,
                    )

                    // Create an event instance for each occurrence
                    for (occurrenceDate in occurrenceDates) {
                        val duration = event.endAt.toEpochMilliseconds() - event.startAt.toEpochMilliseconds()

                        // Get the time of day (hour, minute, second, ms) from original event
                        val baseStartMillis = event.startAt.toEpochMilliseconds()
                        val dayStartMillis = occurrenceDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
                        val timeOfDay = baseStartMillis % (24 * 60 * 60 * 1000)

                        val occurrenceStartMillis = dayStartMillis + timeOfDay
                        val occurrenceStart = Instant.fromEpochMilliseconds(occurrenceStartMillis)
                        val occurrenceEnd = Instant.fromEpochMilliseconds(occurrenceStartMillis + duration)

                        expanded.add(
                            event.copy(
                                startAt = occurrenceStart,
                                endAt = occurrenceEnd,
                            )
                        )
                    }
                } else {
                    // Rule not found, add event as-is if in range
                    if (event.startAt >= from && event.startAt < to) {
                        expanded.add(event)
                    }
                }
            }
        }

        return expanded.sortedBy { it.startAt }
    }

    // Helper to generate recurrence dates
    private fun generateRecurrenceDates(
        baseDate: LocalDate,
        frequency: String,
        interval: Int,
        byDay: String?,
        startInstant: Instant,
        endInstant: Instant,
    ): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()
        var current = baseDate

        val maxIterations = 1000 // Safety limit
        var iterations = 0

        while (current.atStartOfDayIn(TimeZone.UTC) < endInstant && iterations < maxIterations) {
            if (current.atStartOfDayIn(TimeZone.UTC) >= startInstant) {
                // Check if this date matches the recurrence pattern
                val matches = when (frequency.uppercase()) {
                    "DAILY" -> true
                    "WEEKLY" -> matchesByDay(current, byDay)
                    "MONTHLY" -> current.day == baseDate.day
                    "YEARLY" -> current.month.number == baseDate.month.number && current.day == baseDate.day
                    else -> false
                }

                if (matches) {
                    dates.add(current)
                }
            }

            current = when (frequency.uppercase()) {
                "DAILY" -> current.plus(DatePeriod(days = interval))
                "WEEKLY" -> current.plus(DatePeriod(days = interval * 7))
                "MONTHLY" -> current.plus(DatePeriod(months = interval))
                "YEARLY" -> current.plus(DatePeriod(years = interval))
                else -> current.plus(DatePeriod(days = 1))
            }

            iterations++
        }

        return dates
    }

    private fun matchesByDay(date: LocalDate, byDay: String?): Boolean {
        if (byDay == null) return true

        val dayNames = mapOf(
            "MO" to 1, "TU" to 2, "WE" to 3, "TH" to 4,
            "FR" to 5, "SA" to 6, "SU" to 7
        )

        val requiredDays = byDay.split(",")
            .mapNotNull { dayNames[it.trim().uppercase()] }

        // Sunday in kotlinx.datetime is 7, but in isoDay it's also 7, so this should work
        val currentDayIso = if (date.dayOfWeek.ordinal == 6) 7 else date.dayOfWeek.ordinal + 1

        return requiredDays.contains(currentDayIso)
    }
}

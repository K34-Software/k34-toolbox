package com.k34.toolbox.calendar.data

import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.model.RecurrenceRule
import com.k34.toolbox.calendar.domain.repository.CalendarCategory
import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.Calendar_category
import com.k34.toolbox.core.db.Event as DbEvent
import com.k34.toolbox.core.db.Recurrence_rule
import kotlin.time.Instant

class CalendarDao(private val database: Database) {
    fun mapDbEventToEvent(dbEvent: DbEvent): Event =
        Event(
            id = dbEvent.id,
            title = dbEvent.title,
            startAt = Instant.fromEpochMilliseconds(dbEvent.start_at),
            endAt = Instant.fromEpochMilliseconds(dbEvent.end_at),
            categoryId = dbEvent.category_id,
            recurrenceRuleId = dbEvent.recurrence_rule_id,
            createdAt = Instant.fromEpochMilliseconds(dbEvent.created_at),
            updatedAt = Instant.fromEpochMilliseconds(dbEvent.updated_at),
        )

    fun mapDbCategoryToCalendarCategory(dbCategory: Calendar_category): CalendarCategory =
        CalendarCategory(
            id = dbCategory.id,
            name = dbCategory.name,
            colorHex = dbCategory.color_hex,
        )

    fun mapDbRecurrenceRuleToRecurrenceRule(dbRule: Recurrence_rule): RecurrenceRule =
        RecurrenceRule(
            id = dbRule.id,
            frequency = dbRule.frequency,
            interval = dbRule.interval.toInt(),
            byDay = dbRule.by_day,
            endsAt = dbRule.ends_at?.let { Instant.fromEpochMilliseconds(it) },
        )
}

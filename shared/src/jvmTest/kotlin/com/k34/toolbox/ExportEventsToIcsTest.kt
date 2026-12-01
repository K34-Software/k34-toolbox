package com.k34.toolbox

import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.model.RecurrenceRule
import com.k34.toolbox.calendar.domain.usecase.ExportEventsToIcs
import com.k34.toolbox.core.util.parseDateTimeOrNull
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

/// [I-5]: un evento a las 09:00 debe exportarse a las 09:00 (hora flotante).
class ExportEventsToIcsTest {
    private val export = ExportEventsToIcs()

    private fun event(title: String, start: String, end: String, ruleId: Long? = null) = Event(
        id = 1,
        title = title,
        startAt = parseDateTimeOrNull("2026-09-15", start)!!,
        endAt = parseDateTimeOrNull("2026-09-15", end)!!,
        categoryId = null,
        recurrenceRuleId = ruleId,
        createdAt = Instant.fromEpochMilliseconds(0),
        updatedAt = Instant.fromEpochMilliseconds(0),
    )

    @Test
    fun `event at 09 00 is exported at 09 00 as floating time`() {
        val ics = export(listOf(event("Reunión", "09:00", "10:30")), emptyMap(), now = Instant.fromEpochMilliseconds(0))

        assertTrue("DTSTART:20260915T090000\r\n" in ics, ics)
        assertTrue("DTEND:20260915T103000\r\n" in ics, ics)
        assertFalse(Regex("DTSTART:[0-9T]+Z").containsMatchIn(ics))
        assertTrue("DTSTAMP:19700101T000000Z\r\n" in ics, "DTSTAMP debe seguir en UTC")
    }

    @Test
    fun `text is escaped and until matches dtstart format`() {
        val rule = RecurrenceRule(
            id = 5,
            frequency = "WEEKLY",
            interval = 1,
            byDay = "MO",
            endsAt = parseDateTimeOrNull("2026-12-31", "09:00"),
        )
        val ics = export(listOf(event("Café, té; y\nmás", "09:00", "10:00", ruleId = 5)), mapOf(5L to rule))

        assertTrue("SUMMARY:Café\\, té\\; y\\nmás\r\n" in ics, ics)
        assertTrue("RRULE:FREQ=WEEKLY;INTERVAL=1;BYDAY=MO;UNTIL=20261231T090000\r\n" in ics, ics)
    }
}

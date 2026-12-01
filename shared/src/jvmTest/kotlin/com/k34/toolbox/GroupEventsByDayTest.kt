package com.k34.toolbox

import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.usecase.groupEventsByDay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

/// Vista mensual: un evento de varios días aparece en cada día que cubre.
class GroupEventsByDayTest {
    private fun event(id: Long, start: String, end: String) = Event(
        id = id,
        title = "Evento $id",
        startAt = Instant.parse(start),
        endAt = Instant.parse(end),
        categoryId = null,
        recurrenceRuleId = null,
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
    )

    private fun days(map: Map<Int, List<Event>>, id: Long) =
        map.filterValues { list -> list.any { it.id == id } }.keys.sorted()

    @Test
    fun `single day event stays on its day`() {
        val map = groupEventsByDay(listOf(event(1, "2026-12-10T09:00:00Z", "2026-12-10T10:00:00Z")), 2026, 12)
        assertEquals(listOf(10), days(map, 1))
    }

    @Test
    fun `multi day event appears on every day it covers`() {
        val map = groupEventsByDay(listOf(event(1, "2026-12-17T10:00:00Z", "2026-12-19T18:00:00Z")), 2026, 12)
        assertEquals(listOf(17, 18, 19), days(map, 1))
    }

    @Test
    fun `end at midnight does not occupy that day`() {
        val map = groupEventsByDay(listOf(event(1, "2026-12-17T00:00:00Z", "2026-12-19T00:00:00Z")), 2026, 12)
        assertEquals(listOf(17, 18), days(map, 1))
    }

    @Test
    fun `event crossing month boundaries is clipped to the month`() {
        val fromNovember = event(1, "2026-11-29T09:00:00Z", "2026-12-02T09:00:00Z")
        val intoJanuary = event(2, "2026-12-30T09:00:00Z", "2027-01-03T09:00:00Z")
        val map = groupEventsByDay(listOf(fromNovember, intoJanuary), 2026, 12)
        assertEquals(listOf(1, 2), days(map, 1))
        assertEquals(listOf(30, 31), days(map, 2))
    }

    @Test
    fun `events keep their order within a day`() {
        val long = event(1, "2026-12-09T08:00:00Z", "2026-12-11T08:00:00Z")
        val short = event(2, "2026-12-10T09:00:00Z", "2026-12-10T10:00:00Z")
        val map = groupEventsByDay(listOf(long, short), 2026, 12)
        assertEquals(listOf(1L, 2L), map.getValue(10).map { it.id })
    }
}

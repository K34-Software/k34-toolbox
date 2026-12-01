package com.k34.toolbox.calendar.domain.usecase

import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.repository.CalendarRepository
import kotlin.time.Duration.Companion.minutes

class SaveEvent(private val repository: CalendarRepository) {
    suspend operator fun invoke(event: Event): Long {
        // Si la hora de fin queda antes (o igual) que la de inicio, se corrige a
        // inicio + 30 min en vez de rechazar el guardado y dejar el evento sin crear.
        val safe = if (event.endAt <= event.startAt) {
            event.copy(endAt = event.startAt + 30.minutes)
        } else {
            event
        }
        return repository.saveEvent(safe)
    }
}

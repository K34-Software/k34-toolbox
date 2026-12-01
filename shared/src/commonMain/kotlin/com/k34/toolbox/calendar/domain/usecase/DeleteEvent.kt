package com.k34.toolbox.calendar.domain.usecase

import com.k34.toolbox.calendar.domain.repository.CalendarRepository

class DeleteEvent(private val repository: CalendarRepository) {
    suspend operator fun invoke(id: Long) {
        repository.deleteEvent(id)
    }
}

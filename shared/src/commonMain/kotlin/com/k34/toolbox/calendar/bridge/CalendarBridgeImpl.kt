package com.k34.toolbox.calendar.bridge

import com.k34.toolbox.calendar.domain.repository.CalendarRepository
import com.k34.toolbox.core.bridge.CalendarBridge
import com.k34.toolbox.core.bridge.EventSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class CalendarBridgeImpl(private val repository: CalendarRepository) : CalendarBridge {

    override fun observeAllEvents(): Flow<List<EventSummary>> =
        combine(repository.observeAllEvents(), repository.observeCategories()) { events, categories ->
            events.map { event ->
                EventSummary(
                    id = event.id,
                    title = event.title,
                    startAt = event.startAt.toEpochMilliseconds(),
                    categoryName = event.categoryId?.let { catId -> categories.find { it.id == catId }?.name },
                )
            }
        }

    override suspend fun getEventsForNote(noteId: Long): List<EventSummary> {
        val categories = repository.observeCategories().first()
        return repository.getEventsForNote(noteId).map { event ->
            EventSummary(
                id = event.id,
                title = event.title,
                startAt = event.startAt.toEpochMilliseconds(),
                categoryName = event.categoryId?.let { catId -> categories.find { it.id == catId }?.name },
            )
        }
    }
}

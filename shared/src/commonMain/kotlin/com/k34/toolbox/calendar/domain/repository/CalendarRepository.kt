package com.k34.toolbox.calendar.domain.repository

import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.model.RecurrenceRule
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

data class CalendarCategory(
    val id: Long,
    val name: String,
    val colorHex: String,
)

interface CalendarRepository {
    fun observeEventsBetween(from: Instant, to: Instant): Flow<List<Event>>
    fun observeAllEvents(): Flow<List<Event>>
    suspend fun getEventsForNote(noteId: Long): List<Event>
    suspend fun getEventById(id: Long): Event?
    suspend fun getRecurrenceRuleById(id: Long): RecurrenceRule?
    suspend fun saveEvent(event: Event): Long
    suspend fun deleteEvent(id: Long)
    /// Borra los eventos "borrador" abandonados (title == "") y sus vínculos a
    /// notas/carpetas. Devuelve cuántos se borraron. Se llama al arrancar el módulo.
    suspend fun purgeBlankDraftEvents(): Int
    fun observeCategories(): Flow<List<CalendarCategory>>
    suspend fun saveCategory(name: String, colorHex: String): Long
    suspend fun updateCategory(id: Long, name: String, colorHex: String)
    suspend fun deleteCategory(id: Long)
}

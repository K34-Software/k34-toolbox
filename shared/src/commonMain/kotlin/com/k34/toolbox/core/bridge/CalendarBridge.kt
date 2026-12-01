package com.k34.toolbox.core.bridge

import kotlinx.coroutines.flow.Flow

data class EventSummary(
    val id: Long,
    val title: String,
    val startAt: Long,
    val categoryName: String? = null,
)

/// Puente simétrico a NotesBridge: permite a otros módulos (Notas) leer
/// eventos de Calendar sin depender directamente de sus tipos internos.
interface CalendarBridge {
    fun observeAllEvents(): Flow<List<EventSummary>>
    suspend fun getEventsForNote(noteId: Long): List<EventSummary>
}

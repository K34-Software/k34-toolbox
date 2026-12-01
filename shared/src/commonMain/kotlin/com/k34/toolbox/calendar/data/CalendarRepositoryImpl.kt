package com.k34.toolbox.calendar.data

import app.cash.sqldelight.coroutines.asFlow
import com.k34.toolbox.calendar.domain.model.Event
import com.k34.toolbox.calendar.domain.model.RecurrenceRule
import com.k34.toolbox.calendar.domain.repository.CalendarCategory
import com.k34.toolbox.calendar.domain.repository.CalendarRepository
import com.k34.toolbox.core.db.Database
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Instant

class CalendarRepositoryImpl(
    private val dao: CalendarDao,
    private val database: Database,
) : CalendarRepository {
    private val _categoriesUpdates = MutableSharedFlow<List<CalendarCategory>>(replay = 1)
    override fun observeEventsBetween(from: Instant, to: Instant): Flow<List<Event>> =
        flow {
            val dbEvents = database.k34Database.calendarQueries
                .selectEventsBetween(from.toEpochMilliseconds(), to.toEpochMilliseconds())
                .executeAsList()
            emit(dbEvents.map(dao::mapDbEventToEvent))
        }
            .flowOn(Dispatchers.Default)

    override fun observeAllEvents(): Flow<List<Event>> =
        flow {
            val dbEvents = database.k34Database.calendarQueries
                .selectAllEvents()
                .executeAsList()
            emit(dbEvents.map(dao::mapDbEventToEvent))
        }
            .flowOn(Dispatchers.Default)

    override suspend fun getEventsForNote(noteId: Long): List<Event> =
        withContext(Dispatchers.IO) {
            database.k34Database.calendarQueries
                .selectEventsForNote(noteId)
                .executeAsList()
                .map(dao::mapDbEventToEvent)
        }

    override suspend fun getEventById(id: Long): Event? =
        withContext(Dispatchers.IO) {
            database.k34Database.calendarQueries
                .selectEventById(id)
                .executeAsOneOrNull()
                ?.let(dao::mapDbEventToEvent)
        }

    override suspend fun getRecurrenceRuleById(id: Long): RecurrenceRule? =
        withContext(Dispatchers.IO) {
            database.k34Database.calendarQueries
                .selectRecurrenceRuleById(id)
                .executeAsOneOrNull()
                ?.let(dao::mapDbRecurrenceRuleToRecurrenceRule)
        }

    override suspend fun saveEvent(event: Event): Long =
        withContext(Dispatchers.IO) {
            val now = java.lang.System.currentTimeMillis()
            if (event.id == 0L) {
                val savedEventId = database.k34Database.calendarQueries.transactionWithResult {
                    database.k34Database.calendarQueries.insertEvent(
                        title = event.title,
                        start_at = event.startAt.toEpochMilliseconds(),
                        end_at = event.endAt.toEpochMilliseconds(),
                        category_id = event.categoryId,
                        recurrence_rule_id = event.recurrenceRuleId,
                        created_at = now,
                        updated_at = now,
                    )
                    database.k34Database.calendarQueries.lastInsertRowId().executeAsOne()
                }
                savedEventId
            } else {
                database.k34Database.calendarQueries.updateEvent(
                    title = event.title,
                    start_at = event.startAt.toEpochMilliseconds(),
                    end_at = event.endAt.toEpochMilliseconds(),
                    category_id = event.categoryId,
                    recurrence_rule_id = event.recurrenceRuleId,
                    updated_at = now,
                    id = event.id,
                )
                event.id
            }
        }

    override suspend fun deleteEvent(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.calendarQueries.deleteEvent(id)
        }
    }

    override suspend fun purgeBlankDraftEvents(): Int =
        withContext(Dispatchers.IO) {
            val queries = database.k34Database.calendarQueries
            queries.transactionWithResult {
                val count = queries.selectBlankTitleEventIds().executeAsList().size
                queries.deleteNoteLinksForBlankTitleEvents()
                queries.deleteNotebookLinksForBlankTitleEvents()
                queries.deleteBlankTitleEvents()
                count
            }
        }

    override fun observeCategories(): Flow<List<CalendarCategory>> =
        flow {
            val dbCategories = database.k34Database.calendarQueries
                .selectAllCategories()
                .executeAsList()
            emit(dbCategories.map(dao::mapDbCategoryToCalendarCategory))
            emitAll(_categoriesUpdates)
        }
            .flowOn(Dispatchers.Default)

    override suspend fun saveCategory(name: String, colorHex: String): Long =
        withContext(Dispatchers.IO) {
            val id = database.k34Database.calendarQueries.transactionWithResult {
                database.k34Database.calendarQueries.insertCategory(name, colorHex)
                database.k34Database.calendarQueries.lastInsertRowId().executeAsOne()
            }
            emitCategoriesUpdate()
            id
        }

    override suspend fun updateCategory(id: Long, name: String, colorHex: String) {
        withContext(Dispatchers.IO) {
            database.k34Database.calendarQueries.updateCategory(name, colorHex, id)
            emitCategoriesUpdate()
        }
    }

    override suspend fun deleteCategory(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.calendarQueries.deleteCategory(id)
            emitCategoriesUpdate()
        }
    }

    private fun emitCategoriesUpdate() {
        val dbCategories = database.k34Database.calendarQueries
            .selectAllCategories()
            .executeAsList()
        _categoriesUpdates.tryEmit(dbCategories.map(dao::mapDbCategoryToCalendarCategory))
    }
}

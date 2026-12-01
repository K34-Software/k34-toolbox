package com.k34.toolbox.expenses.data

import com.k34.toolbox.expenses.domain.model.Expense
import com.k34.toolbox.expenses.domain.model.ExpenseCategory
import com.k34.toolbox.expenses.domain.repository.ExpensesRepository
import com.k34.toolbox.core.db.Database
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import java.time.Instant as JavaInstant

class ExpensesRepositoryImpl(
    private val dao: ExpensesDao,
    private val database: Database,
) : ExpensesRepository {

    private val _categoriesUpdates = MutableSharedFlow<List<ExpenseCategory>>(replay = 0, extraBufferCapacity = 64)

    // Señal genérica: algo cambió en los movimientos. observeExpensesBetween
    // reconsulta con su propio rango en cada señal — mismo patrón que
    // BudgetsRepositoryImpl.observeLinesForBudget con _linesChanged.
    private val _expensesChanged = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 64)

    override fun observeCategories(): Flow<List<ExpenseCategory>> =
        flow {
            val cats = database.k34Database.expensesQueries.selectAllExpenseCategories().executeAsList()
            emit(cats.map(dao::mapDbCategoryToCategory))
            emitAll(_categoriesUpdates)
        }.flowOn(Dispatchers.Default)

    override suspend fun saveCategory(name: String, colorHex: String, monthlyLimitCents: Long): Long =
        withContext(Dispatchers.IO) {
            // insert + lastInsertRowId deben ir en la misma transacción: el driver
            // abre una conexión JDBC nueva por cada consulta suelta, y
            // lastInsertRowId() en una conexión que nunca insertó nada devuelve 0
            // (mismo bug ya corregido en BudgetsRepositoryImpl).
            val id = database.k34Database.expensesQueries.transactionWithResult {
                database.k34Database.expensesQueries.insertExpenseCategory(name, colorHex, monthlyLimitCents)
                database.k34Database.expensesQueries.lastInsertRowId().executeAsOne()
            }
            emitCategoriesUpdate()
            id
        }

    override suspend fun updateCategory(id: Long, name: String, colorHex: String, monthlyLimitCents: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.expensesQueries.updateExpenseCategory(name, colorHex, monthlyLimitCents, id)
            emitCategoriesUpdate()
        }
    }

    override suspend fun deleteCategory(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.expensesQueries.deleteExpenseCategory(id)
            emitCategoriesUpdate()
        }
    }

    private fun emitCategoriesUpdate() {
        val cats = database.k34Database.expensesQueries.selectAllExpenseCategories().executeAsList()
        _categoriesUpdates.tryEmit(cats.map(dao::mapDbCategoryToCategory))
    }

    override fun observeExpensesBetween(from: Instant, to: Instant): Flow<List<Expense>> =
        _expensesChanged
            .onStart { emit(Unit) }
            .map {
                database.k34Database.expensesQueries
                    .selectExpensesBetween(from.toEpochMilliseconds(), to.toEpochMilliseconds())
                    .executeAsList()
                    .map(dao::mapDbExpenseToExpense)
            }
            .flowOn(Dispatchers.Default)

    override suspend fun getExpenseById(id: Long): Expense? =
        withContext(Dispatchers.IO) {
            database.k34Database.expensesQueries.selectExpenseById(id).executeAsOneOrNull()?.let(dao::mapDbExpenseToExpense)
        }

    override suspend fun saveExpense(expense: Expense): Long =
        withContext(Dispatchers.IO) {
            val now = JavaInstant.now().toEpochMilli()
            val id = if (expense.id == 0L) {
                database.k34Database.expensesQueries.transactionWithResult {
                    database.k34Database.expensesQueries.insertExpense(
                        category_id = expense.categoryId,
                        type = expense.type,
                        amount_cents = expense.amountCents,
                        date = expense.date.toEpochMilliseconds(),
                        note = expense.note,
                        created_at = now,
                        frequency = expense.frequency,
                        recurrence_group_id = expense.recurrenceGroupId,
                    )
                    val newId = database.k34Database.expensesQueries.lastInsertRowId().executeAsOne()
                    // Nueva serie recurrente (frequency != "once", sin grupo todavía):
                    // su propio id pasa a ser el id de grupo de toda la serie.
                    if (expense.frequency != "once" && expense.recurrenceGroupId == null) {
                        database.k34Database.expensesQueries.updateRecurrenceGroupId(newId, newId)
                    }
                    newId
                }
            } else {
                // Un movimiento existente que hasta ahora era puntual pasa a ser
                // recurrente (frequency != "once" y todavía sin grupo): arranca su
                // propia serie usando su propio id, igual que al crear uno nuevo.
                val groupId = expense.recurrenceGroupId
                    ?: if (expense.frequency != "once") expense.id else null
                database.k34Database.expensesQueries.updateExpense(
                    category_id = expense.categoryId,
                    type = expense.type,
                    amount_cents = expense.amountCents,
                    date = expense.date.toEpochMilliseconds(),
                    note = expense.note,
                    frequency = expense.frequency,
                    recurrence_group_id = groupId,
                    id = expense.id,
                )
                expense.id
            }
            _expensesChanged.tryEmit(Unit)
            id
        }

    override suspend fun deleteExpense(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.expensesQueries.deleteExpense(id)
            _expensesChanged.tryEmit(Unit)
        }
    }

    override suspend fun sumByCategoryBetween(from: Instant, to: Instant): Map<Long, Long> =
        withContext(Dispatchers.IO) {
            database.k34Database.expensesQueries
                .sumByCategoryBetween(from.toEpochMilliseconds(), to.toEpochMilliseconds())
                .executeAsList()
                .mapNotNull { row -> row.category_id?.let { categoryId -> categoryId to (row.total_cents ?: 0L) } }
                .toMap()
        }

    override suspend fun generateDueRecurrences(now: Instant) {
        withContext(Dispatchers.IO) {
            // Todo en UTC, igual que el formulario (parseDateOnlyOrNull guarda la
            // medianoche UTC) y que la lista y los totales del mes. Con la zona del
            // sistema, en España cada instancia generada caía a las 23:00Z del día
            // anterior y se mostraba y contaba en el día (o el mes) anterior.
            val today = now.toLocalDateTime(TimeZone.UTC).date
            var generatedAny = false

            database.k34Database.expensesQueries.selectLatestPerRecurrenceGroup()
                .executeAsList()
                .filter { it.frequency != "once" }
                .forEach { latest ->
                    var currentDate = Instant.fromEpochMilliseconds(latest.date)
                        .toLocalDateTime(TimeZone.UTC).date
                    // Tope defensivo: evita un bucle descontrolado si algo deja una
                    // fecha corrupta en el pasado remoto; en uso normal nunca se acerca.
                    var safety = 0
                    while (safety < 500) {
                        val nextDate = currentDate.plus(periodFor(latest.frequency))
                        if (nextDate > today) break
                        database.k34Database.expensesQueries.insertExpense(
                            category_id = latest.category_id,
                            type = latest.type,
                            amount_cents = latest.amount_cents,
                            date = nextDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
                            note = latest.note,
                            created_at = JavaInstant.now().toEpochMilli(),
                            frequency = latest.frequency,
                            recurrence_group_id = latest.recurrence_group_id,
                        )
                        currentDate = nextDate
                        generatedAny = true
                        safety++
                    }
                }

            if (generatedAny) _expensesChanged.tryEmit(Unit)
        }
    }

    private fun periodFor(frequency: String): DatePeriod = when (frequency) {
        "monthly" -> DatePeriod(months = 1)
        "quarterly" -> DatePeriod(months = 3)
        "yearly" -> DatePeriod(years = 1)
        else -> DatePeriod(months = 1)
    }
}

package com.k34.toolbox.expenses.domain.repository

import com.k34.toolbox.expenses.domain.model.Expense
import com.k34.toolbox.expenses.domain.model.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface ExpensesRepository {
    fun observeCategories(): Flow<List<ExpenseCategory>>
    suspend fun saveCategory(name: String, colorHex: String, monthlyLimitCents: Long): Long
    suspend fun updateCategory(id: Long, name: String, colorHex: String, monthlyLimitCents: Long)
    suspend fun deleteCategory(id: Long)

    fun observeExpensesBetween(from: Instant, to: Instant): Flow<List<Expense>>
    suspend fun getExpenseById(id: Long): Expense?
    suspend fun saveExpense(expense: Expense): Long
    suspend fun deleteExpense(id: Long)

    suspend fun sumByCategoryBetween(from: Instant, to: Instant): Map<Long, Long>

    // Pone al día las series recurrentes (frequency != "once"): por cada serie,
    // genera todas las instancias que deberían existir entre la última guardada
    // y "now" (backfill si la app estuvo cerrada varios periodos). Idempotente:
    // llamarla de nuevo sin que haya pasado un periodo no genera nada nuevo.
    suspend fun generateDueRecurrences(now: Instant = kotlin.time.Clock.System.now())
}

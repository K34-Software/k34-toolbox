package com.k34.toolbox.expenses.data

import com.k34.toolbox.expenses.domain.model.Expense
import com.k34.toolbox.expenses.domain.model.ExpenseCategory
import com.k34.toolbox.core.db.Expense_category as DbCategory
import com.k34.toolbox.core.db.Expense as DbExpense
import kotlin.time.Instant

class ExpensesDao {
    fun mapDbCategoryToCategory(row: DbCategory): ExpenseCategory = ExpenseCategory(
        id = row.id,
        name = row.name,
        colorHex = row.color_hex,
        monthlyLimitCents = row.monthly_limit_cents ?: 0L,
    )

    fun mapDbExpenseToExpense(row: DbExpense): Expense = Expense(
        id = row.id,
        categoryId = row.category_id ?: 0L,
        type = row.type,
        amountCents = row.amount_cents,
        date = Instant.fromEpochMilliseconds(row.date),
        note = row.note ?: "",
        frequency = row.frequency,
        recurrenceGroupId = row.recurrence_group_id,
    )
}

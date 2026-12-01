package com.k34.toolbox.expenses.domain.usecase

import com.k34.toolbox.expenses.domain.model.ExpenseCategory

/// Categorías cuyo gasto acumulado del mes (categoryTotals, ya agrupado por
/// categoría a partir de los movimientos de tipo "expense") supera su
/// monthlyLimitCents. monthlyLimitCents <= 0 significa "sin límite configurado".
class CheckBudgetLimitAlerts {
    operator fun invoke(categories: List<ExpenseCategory>, categoryTotals: Map<Long, Long>): List<ExpenseCategory> {
        return categories.filter { category ->
            category.monthlyLimitCents > 0 && (categoryTotals[category.id] ?: 0L) > category.monthlyLimitCents
        }
    }
}

package com.k34.toolbox.expenses.domain.usecase

import com.k34.toolbox.expenses.domain.model.Expense

/// Ingresos, gastos y balance de una lista de movimientos ya cargada (un mes).
/// Puro cálculo en memoria: no toca la BD, para que el resumen del dashboard se
/// derive reactivamente de la misma lista que ya observa la pantalla, sin una
/// consulta aparte que pueda desincronizarse.
class GetMonthlySummary {
    operator fun invoke(expenses: List<Expense>): Triple<Long, Long, Long> {
        var income = 0L
        var expense = 0L
        expenses.forEach { movement ->
            if (movement.type == "income") income += movement.amountCents else expense += movement.amountCents
        }
        return Triple(income, expense, income - expense)
    }
}

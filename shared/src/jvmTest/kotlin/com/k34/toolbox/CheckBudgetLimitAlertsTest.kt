package com.k34.toolbox

import com.k34.toolbox.expenses.domain.model.ExpenseCategory
import com.k34.toolbox.expenses.domain.usecase.CheckBudgetLimitAlerts
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckBudgetLimitAlertsTest {
    private val check = CheckBudgetLimitAlerts()
    private val food = ExpenseCategory(id = 1, name = "Comida", monthlyLimitCents = 10_000)
    private val rent = ExpenseCategory(id = 2, name = "Alquiler", monthlyLimitCents = 50_000)
    private val noLimit = ExpenseCategory(id = 3, name = "Varios", monthlyLimitCents = 0)

    @Test
    fun `only categories strictly over their limit are reported`() {
        val totals = mapOf(1L to 10_001L, 2L to 50_000L, 3L to 999_999L)
        assertEquals(listOf(food), check(listOf(food, rent, noLimit), totals))
    }

    @Test
    fun `categories without spending or without limit never alert`() {
        assertEquals(emptyList(), check(listOf(food, rent, noLimit), emptyMap()))
        assertEquals(emptyList(), check(listOf(noLimit), mapOf(3L to 1L)))
    }
}

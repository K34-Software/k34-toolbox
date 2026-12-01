package com.k34.toolbox

import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.usecase.BudgetMath
import kotlin.test.Test
import kotlin.test.assertEquals

/// Campo "Ret. %" del formulario de líneas de presupuesto.
class BudgetWithholdingInputTest {
    @Test
    fun `valid percentages are kept`() {
        assertEquals(15, BudgetMath.withholdingPercentFromInput("15"))
        assertEquals(7, BudgetMath.withholdingPercentFromInput(" 7 "))
        assertEquals(19, BudgetMath.withholdingPercentFromInput("19%"))
        assertEquals(0, BudgetMath.withholdingPercentFromInput("0"))
    }

    @Test
    fun `empty or invalid input means no withholding`() {
        assertEquals(0, BudgetMath.withholdingPercentFromInput(""))
        assertEquals(0, BudgetMath.withholdingPercentFromInput("abc"))
        assertEquals(0, BudgetMath.withholdingPercentFromInput("15,5"))
    }

    @Test
    fun `out of range input is clamped to 0-100`() {
        assertEquals(0, BudgetMath.withholdingPercentFromInput("-5"))
        assertEquals(100, BudgetMath.withholdingPercentFromInput("150"))
    }

    @Test
    fun `typed withholding reaches the totals on the taxable base`() {
        // 8 × 180,00 € con IVA 21 % y "15" en Ret. %: base 1.440,00, IVA 302,40,
        // retención 216,00 (15 % de la base), total 1.526,40.
        val line = BudgetLine(
            budgetId = 1,
            concept = "Maquetación",
            quantity = 8,
            unitPriceCents = 18_000,
            vatPercentage = 21,
            witholdingPercentage = BudgetMath.withholdingPercentFromInput("15"),
            lineTotalCents = 0,
        )
        val totals = BudgetMath.totals(listOf(line))
        assertEquals(144_000, totals.baseCents)
        assertEquals(30_240, totals.vatCents)
        assertEquals(21_600, totals.withholdingCents)
        assertEquals(152_640, totals.totalCents)
    }
}

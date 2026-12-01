package com.k34.toolbox.budgets.domain.usecase

import com.k34.toolbox.budgets.domain.model.BudgetLine
import java.math.BigDecimal
import java.math.RoundingMode

/// Importes de una línea, en céntimos.
data class LineAmounts(val baseCents: Long, val vatCents: Long, val withholdingCents: Long) {
    val totalCents: Long get() = baseCents + vatCents - withholdingCents
}

/// Totales de un presupuesto, en céntimos. Es lo que se guarda en la tabla
/// budget (total_*_cents) y lo que muestran la pantalla y el PDF.
data class BudgetTotals(val baseCents: Long, val vatCents: Long, val withholdingCents: Long) {
    val totalCents: Long get() = baseCents + vatCents - withholdingCents

    companion object {
        val ZERO = BudgetTotals(0, 0, 0)
    }
}

/// Único cálculo de importes de presupuestos (pantalla, PDF y BD):
///  - base      = cantidad × precio unitario
///  - IVA       = base × % IVA, redondeado a céntimos (half-up)
///  - retención = base × % retención, redondeado a céntimos (half-up). La
///    retención de IRPF se aplica sobre la base imponible, nunca sobre base + IVA.
///  - total     = base + IVA − retención
/// Se redondea por línea y los totales son la suma de las líneas, así que los
/// totales por línea del PDF siempre suman el total del documento. Un descuento
/// es una línea con precio negativo; half-up redondea igual en positivo y en
/// negativo (alejándose de cero en el medio céntimo).
object BudgetMath {
    fun line(quantity: Long, unitPriceCents: Long, vatPercent: Long, withholdingPercent: Long): LineAmounts {
        val base = Math.multiplyExact(quantity, unitPriceCents)
        return LineAmounts(base, percentOf(base, vatPercent), percentOf(base, withholdingPercent))
    }

    fun line(line: BudgetLine): LineAmounts =
        line(line.quantity, line.unitPriceCents, line.vatPercentage, line.witholdingPercentage)

    fun totals(lines: List<BudgetLine>): BudgetTotals = lines.map(::line).fold(BudgetTotals.ZERO) { acc, l ->
        BudgetTotals(acc.baseCents + l.baseCents, acc.vatCents + l.vatCents, acc.withholdingCents + l.withholdingCents)
    }

    /// % de retención tecleado en el formulario de línea: entero de 0 a 100;
    /// vacío o no numérico = 0 (sin retención), fuera de rango se acota.
    fun withholdingPercentFromInput(text: String): Long =
        text.trim().removeSuffix("%").trim().toLongOrNull()?.coerceIn(0, 100) ?: 0

    /// [percent] % de [amountCents], redondeado a céntimos con half-up.
    fun percentOf(amountCents: Long, percent: Long): Long =
        BigDecimal.valueOf(amountCents)
            .multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
            .longValueExact()
}

class RecalculateBudgetTotals {
    operator fun invoke(lines: List<BudgetLine>): BudgetTotals = BudgetMath.totals(lines)
}

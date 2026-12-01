package com.k34.toolbox

import com.k34.toolbox.budgets.data.BudgetsDao
import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.model.Client
import com.k34.toolbox.budgets.domain.usecase.BudgetMath
import com.k34.toolbox.budgets.domain.usecase.BudgetTotals
import com.k34.toolbox.budgets.domain.usecase.RecalculateBudgetTotals
import com.k34.toolbox.budgets.pdf.BudgetPdfData
import com.k34.toolbox.budgets.pdf.BudgetPdfGenerator
import com.k34.toolbox.budgets.pdf.budgetPdfStrings
import com.k34.toolbox.core.db.Budget_line
import com.k34.toolbox.core.i18n.AppLanguage
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/// Importes de presupuestos: un único cálculo (BudgetMath) para pantalla, PDF y BD.
/// La retención va sobre la base imponible; IVA y retención se redondean half-up
/// a céntimos por línea.
class BudgetMathTest {
    private fun line(quantity: Long, unitPriceCents: Long, vat: Long, withholding: Long = 0) = BudgetLine(
        budgetId = 1,
        concept = "Concepto",
        quantity = quantity,
        unitPriceCents = unitPriceCents,
        vatPercentage = vat,
        witholdingPercentage = withholding,
        lineTotalCents = 0,
    )

    @Test
    fun `withholding is applied to the taxable base, not base plus vat`() {
        // Base 1.000 €, IVA 21 %, retención 15 % -> retención 150,00 €, total 1.060,00 €.
        val totals = RecalculateBudgetTotals()(listOf(line(1, 100_000, vat = 21, withholding = 15)))

        assertEquals(BudgetTotals(baseCents = 100_000, vatCents = 21_000, withholdingCents = 15_000), totals)
        assertEquals(106_000, totals.totalCents)
    }

    @Test
    fun `several vat rates and withholding only on some lines`() {
        val totals = BudgetMath.totals(
            listOf(
                line(2, 30_000, vat = 21, withholding = 15), // base 600,00  IVA 126,00  ret 90,00
                line(1, 15_000, vat = 10),                   // base 150,00  IVA  15,00
                line(3, 2_000, vat = 4),                     // base  60,00  IVA   2,40
            ),
        )
        assertEquals(BudgetTotals(baseCents = 81_000, vatCents = 14_340, withholdingCents = 9_000), totals)
        assertEquals(86_340, totals.totalCents)
    }

    @Test
    fun `a discount is a negative line and reduces base, vat and withholding`() {
        val totals = BudgetMath.totals(
            listOf(
                line(1, 100_000, vat = 21, withholding = 15),
                line(1, -10_000, vat = 21, withholding = 15), // descuento de 100,00 €
            ),
        )
        assertEquals(BudgetTotals(baseCents = 90_000, vatCents = 18_900, withholdingCents = 13_500), totals)
        assertEquals(95_400, totals.totalCents)
    }

    @Test
    fun `vat and withholding round half up to cents instead of truncating`() {
        // 0,50 € al 21 % = 10,5 céntimos -> 11 (truncando eran 10).
        assertEquals(11, BudgetMath.line(1, 50, vatPercent = 21, withholdingPercent = 0).vatCents)
        // 0,05 € al 21 % = 1,05 -> 1; 0,10 € al 21 % = 2,1 -> 2.
        assertEquals(1, BudgetMath.line(1, 5, vatPercent = 21, withholdingPercent = 0).vatCents)
        assertEquals(2, BudgetMath.line(1, 10, vatPercent = 21, withholdingPercent = 0).vatCents)
        // Retención 15 % de 0,10 € = 1,5 -> 2.
        assertEquals(2, BudgetMath.line(1, 10, vatPercent = 21, withholdingPercent = 15).withholdingCents)
        // En negativo (descuentos) se redondea igual, alejándose de cero: -10,5 -> -11.
        assertEquals(-11, BudgetMath.line(1, -50, vatPercent = 21, withholdingPercent = 0).vatCents)
        // 33,33 € al 21 % = 699,93 céntimos -> 700; 19,99 € x 3 al 10 % = 599,7 -> 600.
        assertEquals(700, BudgetMath.line(1, 3_333, vatPercent = 21, withholdingPercent = 0).vatCents)
        assertEquals(600, BudgetMath.line(3, 1_999, vatPercent = 10, withholdingPercent = 0).vatCents)
    }

    @Test
    fun `totals are the sum of rounded lines so the pdf line totals add up`() {
        val lines = List(3) { line(1, 50, vat = 21) } // cada línea: IVA 10,5 -> 11 céntimos
        val totals = BudgetMath.totals(lines)
        assertEquals(33, totals.vatCents)
        assertEquals(totals.totalCents, lines.sumOf { BudgetMath.line(it).totalCents })
    }

    @Test
    fun `line total read from the database uses the same calculation`() {
        val row = Budget_line(
            id = 1, budget_id = 1, concept = "Servicio", description = "",
            quantity = 1.0, unit_price_cents = 100_000, vat_rate = 21.0, withholding_rate = 15.0, sort_order = 0,
        )
        assertEquals(106_000, BudgetsDao().mapDbLineToLine(row).lineTotalCents)
    }

    @Test
    fun `pdf shows vat and withholding in separate rows`() = runBlocking {
        val dir = Files.createTempDirectory("k34toolbox_pdf_totals_").toFile()
        try {
            val lines = listOf(line(1, 100_000, vat = 21, withholding = 15).copy(lineTotalCents = 106_000))
            val totals = BudgetMath.totals(lines)
            val budget = Budget(
                id = 3, clientId = 1,
                totalBaseCents = totals.baseCents, totalVatCents = totals.vatCents,
                totalWithholdingCents = totals.withholdingCents, totalAmountCents = totals.totalCents,
                createdAt = Instant.fromEpochMilliseconds(0), updatedAt = Instant.fromEpochMilliseconds(0),
            )
            for ((lang, expected) in listOf(
                AppLanguage.ES to listOf("IVA 210,00 €", "Retención -150,00 €", "Total 1060,00 €"),
                AppLanguage.EN to listOf("VAT 210,00 €", "Withholding -150,00 €", "Total 1060,00 €"),
            )) {
                val out = java.io.File(dir, "$lang.pdf")
                BudgetPdfGenerator().generate(
                    out.absolutePath,
                    BudgetPdfData(
                        budget = budget, lines = lines,
                        client = Client(id = 1, name = "Cliente", nif = "", address = ""),
                        companyName = "Empresa", companyNif = "", companyAddress = "",
                        companyLogoPath = null, validUntil = null, strings = budgetPdfStrings(lang),
                    ),
                )
                val text = org.openpdf.text.pdf.PdfReader(out.absolutePath).use { reader ->
                    val extractor = org.openpdf.text.pdf.parser.PdfTextExtractor(reader)
                    (1..reader.numberOfPages).joinToString("\n") { extractor.getTextFromPage(it) }
                }
                expected.forEach { assertTrue(it in text, "'$it' no está en el PDF $lang: $text") }
            }
        } finally {
            dir.deleteRecursively()
        }
    }
}

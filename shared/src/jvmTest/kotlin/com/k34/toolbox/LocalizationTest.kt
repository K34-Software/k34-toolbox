package com.k34.toolbox

import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.Client
import com.k34.toolbox.budgets.pdf.BudgetPdfData
import com.k34.toolbox.budgets.pdf.BudgetPdfGenerator
import com.k34.toolbox.budgets.pdf.budgetPdfStrings
import com.k34.toolbox.core.i18n.AppLanguage
import com.k34.toolbox.core.i18n.commonStrings
import com.k34.toolbox.core.navigation.K34Module
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.time.Month
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

class LocalizationTest {
    @Test
    fun `month and module names follow the app language`() {
        val es = commonStrings(AppLanguage.ES)
        val en = commonStrings(AppLanguage.EN)
        assertEquals("Septiembre", es.monthName(Month.SEPTEMBER))
        assertEquals("September", en.monthName(Month.SEPTEMBER))
        assertEquals("Configuración", es.moduleName(K34Module.SETTINGS))
        assertEquals("Settings", en.moduleName(K34Module.SETTINGS))
    }

    @Test
    fun `budget pdf is written in the app language with the invoice disclaimer`() = runBlocking {
        val dir = Files.createTempDirectory("k34toolbox_pdf_").toFile()
        try {
            for ((lang, expected) in listOf(
                AppLanguage.ES to listOf("Presupuesto", "Documento sin validez como factura"),
                AppLanguage.EN to listOf("Quote No. 7", "Not valid as an invoice"),
            )) {
                val out = File(dir, "$lang.pdf")
                BudgetPdfGenerator().generate(out.absolutePath, pdfData(lang))
                val text = pdfText(out)
                expected.forEach { assertTrue(it in text, "'$it' no está en el PDF $lang: $text") }
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    private fun pdfData(lang: AppLanguage) = BudgetPdfData(
        budget = Budget(id = 7, clientId = 1, createdAt = Instant.fromEpochMilliseconds(0), updatedAt = Instant.fromEpochMilliseconds(0)),
        lines = emptyList(),
        client = Client(id = 1, name = "Cliente", nif = "", address = ""),
        companyName = "Empresa",
        companyNif = "",
        companyAddress = "",
        companyLogoPath = null,
        validUntil = null,
        strings = budgetPdfStrings(lang),
    )

    private fun pdfText(file: File): String =
        org.openpdf.text.pdf.PdfReader(file.absolutePath).use { reader ->
            val extractor = org.openpdf.text.pdf.parser.PdfTextExtractor(reader)
            (1..reader.numberOfPages).joinToString("\n") { extractor.getTextFromPage(it) }
        }
}

package com.k34.toolbox.budgets.pdf

import kotlinx.datetime.number
import com.k34.toolbox.core.util.formatAsCurrency
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.openpdf.text.Document
import org.openpdf.text.Element
import org.openpdf.text.Font
import org.openpdf.text.FontFactory
import org.openpdf.text.PageSize
import org.openpdf.text.Paragraph
import org.openpdf.text.Phrase
import org.openpdf.text.Rectangle
import org.openpdf.text.pdf.ColumnText
import org.openpdf.text.pdf.PdfPCell
import org.openpdf.text.pdf.PdfPageEventHelper
import org.openpdf.text.pdf.PdfPTable
import org.openpdf.text.pdf.PdfWriter
import java.awt.Color
import java.io.File
import java.io.FileOutputStream

actual class BudgetPdfGenerator actual constructor() {
    actual suspend fun generate(destinationPath: String, data: BudgetPdfData) {
        withContext(Dispatchers.IO) {
            val t = data.strings
            val file = File(destinationPath)
            file.parentFile?.mkdirs()

            val titleFont = FontFactory.getFont(FontFactory.HELVETICA, 20f, Font.BOLD, Color(30, 30, 30))
            val headingFont = FontFactory.getFont(FontFactory.HELVETICA, 11f, Font.BOLD, Color(60, 60, 60))
            val bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10f, Font.NORMAL, Color(20, 20, 20))
            val mutedFont = FontFactory.getFont(FontFactory.HELVETICA, 9f, Font.NORMAL, Color(120, 120, 120))

            val document = Document(PageSize.A4, 40f, 40f, 50f, 50f)
            FileOutputStream(file).use { output ->
                val writer = PdfWriter.getInstance(document, output)
                // Pie en todas las páginas: un presupuesto no es una factura.
                writer.pageEvent = FooterEvent(data.strings.footer, mutedFont)
                document.open()

                data.companyLogoPath?.let { logoPath ->
                    runCatching {
                        val logo = org.openpdf.text.Image.getInstance(logoPath)
                        // Reduce el logo a una altura razonable de cabecera manteniendo
                        // proporción, en vez de incrustarlo a su tamaño original (que
                        // suele ser demasiado grande para una cabecera de PDF).
                        val maxHeight = 60f
                        if (logo.scaledHeight > maxHeight) {
                            logo.scalePercent(maxHeight / logo.scaledHeight * 100f)
                        }
                        document.add(logo)
                    }
                }

                document.add(Paragraph(t.title(data.budget.id), titleFont))
                document.add(Paragraph(t.status(t.statusLabel(data.budget.status)), mutedFont))
                document.add(Paragraph(t.date(formatInstant(data.budget.createdAt)), mutedFont))
                data.validUntil?.let { validUntil ->
                    document.add(Paragraph(t.validUntil(formatLocalDate(validUntil)), mutedFont))
                }
                document.add(Paragraph(" "))

                document.add(buildPartiesTable(data, headingFont, bodyFont, mutedFont))
                document.add(buildLinesTable(data, headingFont, bodyFont, mutedFont))
                document.add(Paragraph(" "))
                document.add(buildTotalsTable(data, mutedFont, headingFont))

                if (data.budget.note.isNotBlank()) {
                    document.add(Paragraph(" "))
                    document.add(Paragraph(t.note, headingFont))
                    document.add(Paragraph(data.budget.note, bodyFont))
                }

                document.close()
            }
        }
    }

    private fun buildPartiesTable(
        data: BudgetPdfData,
        headingFont: Font,
        bodyFont: Font,
        mutedFont: Font,
    ): PdfPTable {
        val table = PdfPTable(2)
        table.widthPercentage = 100f
        table.setSpacingBefore(10f)
        table.setSpacingAfter(16f)

        val companyCell = PdfPCell()
        companyCell.border = Rectangle.NO_BORDER
        companyCell.addElement(Paragraph(data.strings.from, headingFont))
        companyCell.addElement(Paragraph(data.companyName.ifBlank { "—" }, bodyFont))
        if (data.companyNif.isNotBlank()) companyCell.addElement(Paragraph(data.companyNif, mutedFont))
        if (data.companyAddress.isNotBlank()) companyCell.addElement(Paragraph(data.companyAddress, mutedFont))
        table.addCell(companyCell)

        val clientCell = PdfPCell()
        clientCell.border = Rectangle.NO_BORDER
        clientCell.addElement(Paragraph(data.strings.to, headingFont))
        clientCell.addElement(Paragraph(data.client.name, bodyFont))
        if (data.client.nif.isNotBlank()) clientCell.addElement(Paragraph(data.client.nif, mutedFont))
        if (data.client.address.isNotBlank()) clientCell.addElement(Paragraph(data.client.address, mutedFont))
        table.addCell(clientCell)

        return table
    }

    private fun buildLinesTable(data: BudgetPdfData, headingFont: Font, bodyFont: Font, mutedFont: Font): PdfPTable {
        val table = PdfPTable(floatArrayOf(3f, 1f, 1.3f, 0.8f, 1.3f))
        table.widthPercentage = 100f

        with(data.strings) { listOf(concept, quantity, unitPrice, vatPercent, total) }.forEach { header ->
            val cell = PdfPCell(Phrase(header, headingFont))
            cell.backgroundColor = Color(235, 235, 235)
            cell.setPadding(6f)
            table.addCell(cell)
        }

        data.lines.forEach { line ->
            val conceptCell = PdfPCell()
            conceptCell.setPadding(6f)
            conceptCell.addElement(Paragraph(line.concept, bodyFont))
            if (line.description.isNotBlank()) {
                conceptCell.addElement(Paragraph(line.description, mutedFont))
            }
            table.addCell(conceptCell)
            table.addCell(cell(line.quantity.toString(), bodyFont, Element.ALIGN_RIGHT))
            table.addCell(cell(line.unitPriceCents.formatAsCurrency(), bodyFont, Element.ALIGN_RIGHT))
            table.addCell(cell("${line.vatPercentage}%", bodyFont, Element.ALIGN_RIGHT))
            table.addCell(cell(line.lineTotalCents.formatAsCurrency(), bodyFont, Element.ALIGN_RIGHT))
        }

        return table
    }

    private fun buildTotalsTable(data: BudgetPdfData, mutedFont: Font, headingFont: Font): PdfPTable {
        val table = PdfPTable(2)
        table.widthPercentage = 45f
        table.horizontalAlignment = Element.ALIGN_RIGHT

        table.addCell(cell(data.strings.base, mutedFont, Element.ALIGN_LEFT, border = false))
        table.addCell(cell(data.budget.totalBaseCents.formatAsCurrency(), mutedFont, Element.ALIGN_RIGHT, border = false))
        // Totales guardados en BD, calculados con BudgetMath (el mismo cálculo que
        // la pantalla). La retención se muestra en negativo porque se resta.
        table.addCell(cell(data.strings.vat, mutedFont, Element.ALIGN_LEFT, border = false))
        table.addCell(cell(data.budget.totalVatCents.formatAsCurrency(), mutedFont, Element.ALIGN_RIGHT, border = false))
        table.addCell(cell(data.strings.withholding, mutedFont, Element.ALIGN_LEFT, border = false))
        table.addCell(cell((-data.budget.totalWithholdingCents).formatAsCurrency(), mutedFont, Element.ALIGN_RIGHT, border = false))
        table.addCell(cell(data.strings.total, headingFont, Element.ALIGN_LEFT, border = false))
        table.addCell(cell(data.budget.totalAmountCents.formatAsCurrency(), headingFont, Element.ALIGN_RIGHT, border = false))

        return table
    }

    private fun cell(text: String, font: Font, alignment: Int, border: Boolean = true): PdfPCell {
        val pdfCell = PdfPCell(Phrase(text, font))
        pdfCell.horizontalAlignment = alignment
        pdfCell.setPadding(6f)
        if (!border) pdfCell.border = Rectangle.NO_BORDER
        return pdfCell
    }


    private fun formatInstant(instant: kotlin.time.Instant): String {
        val date = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
        return formatLocalDate(date)
    }

    private fun formatLocalDate(date: kotlinx.datetime.LocalDate): String =
        "${date.day.toString().padStart(2, '0')}/${date.month.number.toString().padStart(2, '0')}/${date.year}"
}

/// Dibuja [text] centrado al pie de cada página.
private class FooterEvent(private val text: String, private val font: Font) : PdfPageEventHelper() {
    override fun onEndPage(writer: PdfWriter, document: Document) {
        val x = (document.left() + document.right()) / 2
        val y = document.bottom() - 20f
        ColumnText.showTextAligned(writer.directContent, Element.ALIGN_CENTER, Phrase(text, font), x, y, 0f)
    }
}

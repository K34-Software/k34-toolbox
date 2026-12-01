package com.k34.toolbox.budgets.pdf

import com.k34.toolbox.core.i18n.AppLanguage

/// Textos del PDF de presupuesto. Se generan en el idioma de la app, no en
/// el del sistema.
data class BudgetPdfStrings(
    val title: (budgetId: Long) -> String,
    val status: (label: String) -> String,
    val date: (formatted: String) -> String,
    val validUntil: (formatted: String) -> String,
    val statusLabel: (status: String) -> String,
    val from: String,
    val to: String,
    val concept: String,
    val quantity: String,
    val unitPrice: String,
    val vatPercent: String,
    val total: String,
    val base: String,
    val vat: String,
    val withholding: String,
    val note: String,
    val footer: String,
)

private val budgetPdfStringsEs = BudgetPdfStrings(
    title = { id -> "Presupuesto Nº $id" },
    status = { label -> "Estado: $label" },
    date = { d -> "Fecha: $d" },
    validUntil = { d -> "Válido hasta: $d" },
    statusLabel = { status ->
        when (status) {
            "sent" -> "Enviado"
            "accepted" -> "Aceptado"
            "rejected" -> "Rechazado"
            else -> "Borrador"
        }
    },
    from = "De",
    to = "Para",
    concept = "Concepto",
    quantity = "Cant.",
    unitPrice = "Precio unit.",
    vatPercent = "IVA %",
    total = "Total",
    base = "Base",
    vat = "IVA",
    withholding = "Retención",
    note = "Nota",
    footer = "Documento sin validez como factura",
)

private val budgetPdfStringsEn = BudgetPdfStrings(
    title = { id -> "Quote No. $id" },
    status = { label -> "Status: $label" },
    date = { d -> "Date: $d" },
    validUntil = { d -> "Valid until: $d" },
    statusLabel = { status ->
        when (status) {
            "sent" -> "Sent"
            "accepted" -> "Accepted"
            "rejected" -> "Rejected"
            else -> "Draft"
        }
    },
    from = "From",
    to = "To",
    concept = "Item",
    quantity = "Qty",
    unitPrice = "Unit price",
    vatPercent = "VAT %",
    total = "Total",
    base = "Subtotal",
    vat = "VAT",
    withholding = "Withholding",
    note = "Note",
    footer = "Not valid as an invoice",
)

fun budgetPdfStrings(language: AppLanguage): BudgetPdfStrings =
    if (language == AppLanguage.EN) budgetPdfStringsEn else budgetPdfStringsEs

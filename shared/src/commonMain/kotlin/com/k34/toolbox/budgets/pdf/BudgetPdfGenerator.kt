package com.k34.toolbox.budgets.pdf

import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.model.Client
import kotlinx.datetime.LocalDate

/// Todo lo que necesita el PDF de un presupuesto: el propio presupuesto y sus
/// líneas, el cliente, los datos de la empresa emisora (vienen de AppSettings,
/// no del dominio de Budgets) y la fecha de validez ya calculada (createdAt +
/// budgetValidityDays de AppSettings) — null si no hay validez configurada.
data class BudgetPdfData(
    val budget: Budget,
    val lines: List<BudgetLine>,
    val client: Client,
    val companyName: String,
    val companyNif: String,
    val companyAddress: String,
    val companyLogoPath: String?,
    val validUntil: LocalDate?,
    val strings: BudgetPdfStrings,
)

/// Genera el PDF de un presupuesto con OpenPDF. JVM-only (como el resto del
/// proyecto: un solo target `jvm()`), pero se mantiene expect/actual por
/// consistencia con BackupManager.
expect class BudgetPdfGenerator() {
    suspend fun generate(destinationPath: String, data: BudgetPdfData)
}

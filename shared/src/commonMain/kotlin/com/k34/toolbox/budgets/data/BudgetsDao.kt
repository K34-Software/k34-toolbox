package com.k34.toolbox.budgets.data

import com.k34.toolbox.budgets.domain.usecase.BudgetMath
import com.k34.toolbox.budgets.domain.model.Article
import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.model.Client
import com.k34.toolbox.core.db.Client as DbClient
import com.k34.toolbox.core.db.Budget as DbBudget
import com.k34.toolbox.core.db.Budget_line as DbBudgetLine
import com.k34.toolbox.core.db.Article as DbArticle
import kotlin.time.Instant

class BudgetsDao {
    fun mapDbClientToClient(row: DbClient): Client = Client(
        id = row.id,
        name = row.name,
        nif = row.tax_id ?: "",
        address = row.address ?: "",
    )

    fun mapDbBudgetToBudget(row: DbBudget): Budget = Budget(
        id = row.id,
        clientId = row.client_id ?: 0L,
        status = row.status,
        isTemplate = row.is_template != 0L,
        totalBaseCents = row.total_base_cents,
        totalVatCents = row.total_vat_cents,
        totalWithholdingCents = row.total_withholding_cents,
        totalAmountCents = row.total_amount_cents,
        createdAt = Instant.fromEpochMilliseconds(row.created_at),
        updatedAt = Instant.fromEpochMilliseconds(row.updated_at),
        note = row.note,
    )

    fun mapDbLineToLine(row: DbBudgetLine): BudgetLine = BudgetLine(
        id = row.id,
        budgetId = row.budget_id,
        concept = row.concept,
        description = row.description,
        quantity = row.quantity.toLong(),
        unitPriceCents = row.unit_price_cents,
        vatPercentage = row.vat_rate.toLong(),
        witholdingPercentage = row.withholding_rate.toLong(),
        lineTotalCents = BudgetMath.line(
            quantity = row.quantity.toLong(),
            unitPriceCents = row.unit_price_cents,
            vatPercent = row.vat_rate.toLong(),
            withholdingPercent = row.withholding_rate.toLong(),
        ).totalCents,
    )

    fun mapDbArticleToArticle(row: DbArticle): Article = Article(
        id = row.id,
        concept = row.concept,
        description = row.description,
        unitPriceCents = row.unit_price_cents,
        vatPercentage = row.vat_rate.toLong(),
    )
}

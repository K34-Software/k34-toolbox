package com.k34.toolbox.budgets.domain.model

data class BudgetLine(
    val id: Long = 0L,
    val budgetId: Long,
    val concept: String,
    val description: String = "", // descripción del producto/servicio de la línea
    val quantity: Long, // cantidad
    val unitPriceCents: Long, // precio unitario en céntimos
    val vatPercentage: Long, // % IVA (0-100)
    val witholdingPercentage: Long, // % retención (0-100)
    val lineTotalCents: Long, // total de la línea en céntimos
)

package com.k34.toolbox.budgets.domain.model

// Plantilla reutilizable de línea de presupuesto: guarda concepto/descripción/
// precio/IVA una vez y se reutiliza al añadir líneas en cualquier presupuesto.
data class Article(
    val id: Long = 0L,
    val concept: String,
    val description: String = "",
    val unitPriceCents: Long,
    val vatPercentage: Long,
)

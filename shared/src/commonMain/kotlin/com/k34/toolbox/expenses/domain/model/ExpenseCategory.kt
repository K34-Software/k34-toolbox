package com.k34.toolbox.expenses.domain.model

data class ExpenseCategory(
    val id: Long = 0L,
    val name: String,
    val colorHex: String = "#FF9800",
    val monthlyLimitCents: Long = 0L,
)

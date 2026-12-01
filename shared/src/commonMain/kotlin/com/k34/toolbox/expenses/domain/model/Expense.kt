package com.k34.toolbox.expenses.domain.model

import kotlin.time.Instant

data class Expense(
    val id: Long = 0L,
    val categoryId: Long,
    val type: String = "expense", // income, expense
    val amountCents: Long,
    val date: Instant,
    val note: String = "",
    val frequency: String = "once", // once, monthly, quarterly, yearly
    val recurrenceGroupId: Long? = null,
)

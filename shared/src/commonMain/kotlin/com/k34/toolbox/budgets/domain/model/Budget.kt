package com.k34.toolbox.budgets.domain.model

import kotlin.time.Instant

data class Budget(
    val id: Long = 0L,
    val clientId: Long,
    val status: String = "draft", // draft, sent, accepted, rejected
    val isTemplate: Boolean = false,
    val totalBaseCents: Long = 0L,
    val totalVatCents: Long = 0L,
    val totalWithholdingCents: Long = 0L,
    val totalAmountCents: Long = 0L,
    val createdAt: Instant,
    val updatedAt: Instant,
    val note: String = "",
)

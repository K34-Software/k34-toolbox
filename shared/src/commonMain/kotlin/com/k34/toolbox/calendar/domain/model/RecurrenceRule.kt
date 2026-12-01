package com.k34.toolbox.calendar.domain.model

import kotlin.time.Instant

data class RecurrenceRule(
    val id: Long,
    val frequency: String,
    val interval: Int,
    val byDay: String?,
    val endsAt: Instant?,
)

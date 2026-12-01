package com.k34.toolbox.calendar.domain.model

import kotlin.time.Instant

data class Event(
    val id: Long,
    val title: String,
    val startAt: Instant,
    val endAt: Instant,
    val categoryId: Long?,
    val recurrenceRuleId: Long?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

package com.k34.toolbox.budgets.domain.model

data class Client(
    val id: Long = 0L,
    val name: String,
    val nif: String,
    val address: String,
)

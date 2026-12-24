package com.finpulse.core.model

data class Account(
    val id: Long = 0L,
    val name: String,
    val balance: Long = 0L,
    val currency: Currency = Currency.RUB,
    val colorHex: String = "#4F7CFF",
)

package com.finpulse.core.model

enum class CategoryType { INCOME, EXPENSE }

data class Category(
    val id: Long = 0L,
    val title: String,
    val type: CategoryType,
    val iconName: String,
    val colorHex: String,
)

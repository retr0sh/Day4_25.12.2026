package com.finpulse.core.model

enum class Currency(
    val isoCode: String,
    val symbol: String,
    val displayName: String,
) {
    RUB("RUB", "₽", "Российский рубль"),
    USD("USD", "$", "Доллар США"),
    EUR("EUR", "€", "Евро");

    companion object {
        fun fromCode(code: String?): Currency =
            entries.firstOrNull { it.isoCode.equals(code, ignoreCase = true) } ?: RUB
    }
}

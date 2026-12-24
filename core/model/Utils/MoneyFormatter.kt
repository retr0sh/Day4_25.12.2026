package com.finpulse.core.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

object MoneyFormatter {
    private val RU: Locale = Locale.forLanguageTag("ru-RU")
    private val inputPattern = Regex("""^\d{1,15}(,\d{0,2})?$""")

    fun format(minor: Long, currency: Currency, withSign: Boolean = false): String {
        val major = BigDecimal.valueOf(minor).movePointLeft(2).setScale(2, RoundingMode.HALF_UP)
        val nf = NumberFormat.getNumberInstance(RU).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
            isGroupingUsed = true
        }
        val body = nf.format(major).replace('\u00A0', ' ').replace('\u202F', ' ')
        val sign = when {
            minor < 0L -> "\u2212"
            withSign && minor > 0L -> "+"
            else -> ""
        }
        val unsignedBody = if (minor < 0L) body.removePrefix("-") else body
        return "$sign$unsignedBody ${currency.symbol}"
    }

    fun formatPlain(minor: Long): String =
        BigDecimal.valueOf(minor).movePointLeft(2).setScale(2, RoundingMode.HALF_UP)
            .toPlainString().replace('.', ',')

    fun parseToMinor(input: String): Long? {
        val cleaned = input.trim()
            .replace('\u00A0', ' ')
            .replace(" ", "")
            .replace('.', ',')
        if (cleaned.isEmpty() || !inputPattern.matches(cleaned)) return null
        return try {
            BigDecimal(cleaned.replace(',', '.'))
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun minorToInput(minor: Long): String =
        BigDecimal.valueOf(minor).movePointLeft(2).setScale(2, RoundingMode.HALF_UP)
            .toPlainString().replace('.', ',')
}

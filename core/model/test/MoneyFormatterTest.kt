package com.finpulse.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun formatsRublesWithTwoDecimalsAndSymbol() {
        assertEquals("1 234,50 ₽", MoneyFormatter.format(123450L, Currency.RUB))
    }

    @Test
    fun formatsNegativeWithMinusSign() {
        assertEquals("\u22121 234,50 ₽", MoneyFormatter.format(-123450L, Currency.RUB))
    }

    @Test
    fun formatsPositiveSignWhenRequested() {
        assertEquals("+1 234,50 ₽", MoneyFormatter.format(123450L, Currency.RUB, withSign = true))
    }

    @Test
    fun formatsZero() {
        assertEquals("0,00 ₽", MoneyFormatter.format(0L, Currency.RUB))
    }

    @Test
    fun parsesCommaAndDot() {
        assertEquals(123450L, MoneyFormatter.parseToMinor("1234,5"))
        assertEquals(123450L, MoneyFormatter.parseToMinor("1234.50"))
        assertEquals(100000L, MoneyFormatter.parseToMinor("1000"))
        assertEquals(100005L, MoneyFormatter.parseToMinor("1000,05"))
    }

    @Test
    fun rejectsInvalidInput() {
        assertNull(MoneyFormatter.parseToMinor(""))
        assertNull(MoneyFormatter.parseToMinor("12,345"))
        assertNull(MoneyFormatter.parseToMinor("abc"))
        assertNull(MoneyFormatter.parseToMinor("-10"))
        assertNull(MoneyFormatter.parseToMinor("1 000 000 000 000 000"))
    }

    @Test
    fun minorToInputKeepsTwoDecimals() {
        assertEquals("1234,50", MoneyFormatter.minorToInput(123450L))
        assertEquals("0,05", MoneyFormatter.minorToInput(5L))
    }

    @Test
    fun parseRoundTrip() {
        val minor = 9876543L
        assertEquals(minor, MoneyFormatter.parseToMinor(MoneyFormatter.minorToInput(minor)))
    }
}

package com.finpulse.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetMathTest {

    @Test
    fun calculatesPercent() {
        assertEquals(0, BudgetMath.percent(0L, 2_500_000L))
        assertEquals(80, BudgetMath.percent(2_000_000L, 2_500_000L))
        assertEquals(100, BudgetMath.percent(2_500_000L, 2_500_000L))
        assertEquals(120, BudgetMath.percent(3_000_000L, 2_500_000L))
        assertEquals(0, BudgetMath.percent(100L, 0L))
    }

    @Test
    fun resolvesStates() {
        val limit = 2_500_000L
        assertEquals(BudgetState.OK, BudgetMath.state(1_000_000L, limit, 80))
        assertEquals(BudgetState.WARNING, BudgetMath.state(2_000_000L, limit, 80))
        assertEquals(BudgetState.EXCEEDED, BudgetMath.state(2_500_000L, limit, 80))
        assertEquals(BudgetState.EXCEEDED, BudgetMath.state(3_100_000L, limit, 80))
    }
}

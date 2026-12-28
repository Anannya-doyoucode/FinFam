package com.example.finfam.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SavingsGoalTest {
    private fun progress(saved: Double, target: Double) =
        SavingsGoal(userId = 1, name = "Books", targetAmount = target, savedAmount = saved)
            .progressPercentage

    @Test
    fun exactPercentagesAreNotTruncatedByFloatingPointError() {
        assertEquals(29, progress(290.0, 1000.0))
        assertEquals(58, progress(5.80, 10.0))
    }

    @Test
    fun fractionalPercentagesStillRoundDown() {
        assertEquals(28, progress(289.99, 1000.0))
        assertEquals(99, progress(999.99, 1000.0))
    }

    @Test
    fun progressStaysWithinBounds() {
        assertEquals(0, progress(-1.0, 100.0))
        assertEquals(0, progress(10.0, 0.0))
        assertEquals(100, progress(100.0, 100.0))
        assertEquals(100, progress(120.0, 100.0))
    }
}

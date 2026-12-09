package com.example.data.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CrashAnalyticsTest {
    @Test
    fun parsesOnlyFiniteCrashMultipliersAtLeastOne() {
        assertEquals(
            listOf(1.2, 2.5, 3.0),
            CrashAnalytics.parseMultipliers("1.2, NaN, 0.9, 2.5, Infinity, 3.0")
        )
    }

    @Test
    fun calculatesDescriptiveStatistics() {
        val result = CrashAnalytics.analyze(listOf(1.0, 2.0, 3.0, 4.0))
        requireNotNull(result)

        assertEquals(4, result.count)
        assertEquals(2.5, result.median, 0.0001)
        assertEquals(4.0, result.percentile90, 0.0001)
        assertEquals(1.25, result.variance, 0.0001)
        assertEquals(1.1180339887, result.standardDeviation, 0.0001)
        assertEquals(75.0, result.rateAtLeast2x, 0.0001)
        assertEquals(0.0, result.rateAtLeast5x, 0.0001)
    }

    @Test
    fun calculatesTrailingWindowAndStreakInEnteredOrder() {
        val result = CrashAnalytics.analyze(listOf(3.0, 1.5, 1.2, 1.8))
        requireNotNull(result)

        assertEquals(1.875, result.trailingAverage10, 0.0001)
        assertEquals(3, result.trailingBelow2xStreak)
    }

    @Test
    fun emptyOrInvalidInputHasNoSummary() {
        assertNull(CrashAnalytics.analyze(emptyList()))
        assertNull(CrashAnalytics.analyze(listOf(Double.NaN, 0.5, Double.POSITIVE_INFINITY)))
    }
}

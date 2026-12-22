package com.example.data.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LimboAnalyticsTest {
    @Test
    fun parsesOnlyFiniteMultipliersAtLeastOne() {
        assertEquals(
            listOf(1.2, 2.5, 3.0),
            LimboAnalytics.parseMultipliers("1.2x, NaN, 0.9\\n2.5X\\tInfinity 3.0")
        )
    }

    @Test
    fun computesTheoreticalHitProbabilities() {
        assertEquals(1.0, LimboAnalytics.theoreticalHitProbability(1.0)!!, 0.0000001)
        assertEquals(0.49, LimboAnalytics.theoreticalHitProbability(2.0)!!, 0.0000001)
        assertEquals(0.0098, LimboAnalytics.theoreticalHitProbability(100.0)!!, 0.0000001)
        assertNull(LimboAnalytics.theoreticalHitProbability(0.5))
        assertNull(LimboAnalytics.theoreticalHitProbability(Double.NaN))
    }

    @Test
    fun computesDescriptiveStatistics() {
        val result = LimboAnalytics.analyze(listOf(1.0, 2.0, 3.0, 4.0, 10.0))
        requireNotNull(result)
        assertEquals(5, result.count)
        assertEquals(3.0, result.median, 0.000001)
        assertEquals(10.0, result.percentile90, 0.000001)
        assertEquals(80.0, result.rateAtLeast2x, 0.000001)
        assertEquals(20.0, result.rateAtLeast5x, 0.000001)
        assertEquals(20.0, result.rateAtLeast10x, 0.000001)
        assertEquals(0.0, result.rateAtLeast100x, 0.000001)
    }

    @Test
    fun empiricalRateUsesOnlyValidValues() {
        assertEquals(
            2.0 / 3.0,
            LimboAnalytics.empiricalHitRate(listOf(1.0, 2.0, Double.NaN, 3.0), 2.0)!!,
            0.000001
        )
        assertNull(LimboAnalytics.empiricalHitRate(emptyList(), 2.0))
    }

    @Test
    fun calculatesTrailingAverageAndLowResultStreak() {
        val result = LimboAnalytics.analyze(listOf(3.0, 1.5, 1.2, 1.8))
        requireNotNull(result)
        assertEquals(1.875, result.trailingAverage10, 0.000001)
        assertEquals(3, result.trailingBelow2xStreak)
    }

    @Test
    fun emptyOrInvalidInputHasNoSummary() {
        assertNull(LimboAnalytics.analyze(emptyList()))
        assertNull(LimboAnalytics.analyze(listOf(Double.NaN, 0.5, Double.POSITIVE_INFINITY)))
    }
}

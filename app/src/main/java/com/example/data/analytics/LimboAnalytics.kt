package com.example.data.analytics

import kotlin.math.ceil

/**
 * Descriptive Limbo statistics. This describes supplied historical outcomes;
 * it does not forecast independent future outcomes.
 */
data class LimboAnalyticsSummary(
    val count: Int,
    val median: Double,
    val percentile90: Double,
    val rateAtLeast2x: Double,
    val rateAtLeast5x: Double,
    val rateAtLeast10x: Double,
    val rateAtLeast100x: Double,
    val trailingAverage10: Double,
    val trailingBelow2xStreak: Int
)

object LimboAnalytics {
    fun parseMultipliers(input: String): List<Double> =
        input.split(",", "\\n", "\\r", "\\t", " ")
            .mapNotNull { it.trim().removeSuffix("x").removeSuffix("X").toDoubleOrNull() }
            .filter { it.isFinite() && it >= 1.0 }

    /** BC.GAME's published 98% RTP model: P(result >= target) ≈ 0.98 / target. */
    fun theoreticalHitProbability(targetMultiplier: Double): Double? {
        if (!targetMultiplier.isFinite() || targetMultiplier < 1.0) return null
        return if (targetMultiplier <= 1.0) 1.0 else (0.98 / targetMultiplier).coerceIn(0.0, 1.0)
    }

    fun empiricalHitRate(values: List<Double>, targetMultiplier: Double): Double? {
        if (!targetMultiplier.isFinite() || targetMultiplier < 1.0) return null
        val valid = values.filter { it.isFinite() && it >= 1.0 }
        if (valid.isEmpty()) return null
        return valid.count { it >= targetMultiplier }.toDouble() / valid.size
    }

    fun analyze(values: List<Double>): LimboAnalyticsSummary? {
        val valid = values.filter { it.isFinite() && it >= 1.0 }
        if (valid.isEmpty()) return null
        val sorted = valid.sorted()
        val count = valid.size
        fun rate(threshold: Double) =
            valid.count { it >= threshold }.toDouble() * 100.0 / count

        val trailing = valid.takeLast(10)
        var streak = 0
        for (value in valid.asReversed()) {
            if (value < 2.0) streak++ else break
        }

        return LimboAnalyticsSummary(
            count = count,
            median = median(sorted),
            percentile90 = percentile(sorted, 0.90),
            rateAtLeast2x = rate(2.0),
            rateAtLeast5x = rate(5.0),
            rateAtLeast10x = rate(10.0),
            rateAtLeast100x = rate(100.0),
            trailingAverage10 = trailing.average(),
            trailingBelow2xStreak = streak
        )
    }

    private fun median(sorted: List<Double>): Double {
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 0) {
            (sorted[middle - 1] + sorted[middle]) / 2.0
        } else sorted[middle]
    }

    private fun percentile(sorted: List<Double>, quantile: Double): Double {
        val rank = ceil(quantile * sorted.size).toInt().coerceIn(1, sorted.size)
        return sorted[rank - 1]
    }
}

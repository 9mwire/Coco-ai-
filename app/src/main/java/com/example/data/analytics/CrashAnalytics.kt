package com.example.data.analytics

import kotlin.math.sqrt

/**
 * Descriptive statistics for manually supplied Crash multipliers.
 *
 * Values are treated in the order entered (oldest to newest) for the
 * trailing streak and rolling-window calculations. These metrics describe
 * historical data; they do not forecast independent future rounds.
 */
data class CrashAnalyticsSummary(
    val count: Int,
    val median: Double,
    val percentile90: Double,
    val variance: Double,
    val standardDeviation: Double,
    val rateAtLeast2x: Double,
    val rateAtLeast5x: Double,
    val rateAtLeast10x: Double,
    val trailingAverage10: Double,
    val trailingBelow2xStreak: Int
)

object CrashAnalytics {
    fun parseMultipliers(input: String): List<Double> =
        input.split(",")
            .mapNotNull { token -> token.trim().toDoubleOrNull() }
            .filter { value -> value.isFinite() && value >= 1.0 }

    fun analyze(values: List<Double>): CrashAnalyticsSummary? {
        val valid = values.filter { it.isFinite() && it >= 1.0 }
        if (valid.isEmpty()) return null

        val sorted = valid.sorted()
        val count = valid.size
        val mean = valid.average()
        val variance = valid.sumOf { value ->
            val difference = value - mean
            difference * difference
        } / count

        fun rateAtLeast(threshold: Double): Double =
            valid.count { it >= threshold }.toDouble() * 100.0 / count

        val trailing = valid.takeLast(10)
        var streak = 0
        for (value in valid.asReversed()) {
            if (value < 2.0) streak++ else break
        }

        return CrashAnalyticsSummary(
            count = count,
            median = median(sorted),
            percentile90 = percentile(sorted, 0.90),
            variance = variance,
            standardDeviation = sqrt(variance),
            rateAtLeast2x = rateAtLeast(2.0),
            rateAtLeast5x = rateAtLeast(5.0),
            rateAtLeast10x = rateAtLeast(10.0),
            trailingAverage10 = trailing.average(),
            trailingBelow2xStreak = streak
        )
    }

    private fun median(sorted: List<Double>): Double {
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 0) {
            (sorted[middle - 1] + sorted[middle]) / 2.0
        } else {
            sorted[middle]
        }
    }

    /** Nearest-rank percentile (1-based rank, clamped to the sample). */
    private fun percentile(sorted: List<Double>, quantile: Double): Double {
        val rank = kotlin.math.ceil(quantile * sorted.size).toInt().coerceIn(1, sorted.size)
        return sorted[rank - 1]
    }
}

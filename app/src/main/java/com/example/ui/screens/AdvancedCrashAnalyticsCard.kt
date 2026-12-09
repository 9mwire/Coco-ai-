package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.analytics.CrashAnalytics
import com.example.ui.theme.CocoGreen
import com.example.ui.theme.DeepSwampBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SwampCard
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun AdvancedCrashAnalyticsCard(input: String, modifier: Modifier = Modifier) {
    val summary = CrashAnalytics.analyze(CrashAnalytics.parseMultipliers(input))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SwampCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "ADVANCED CRASH STATISTICS",
                style = MaterialTheme.typography.titleSmall,
                color = GoldAccent
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (summary == null) {
                Text(
                    text = "Enter valid multipliers (1.00x or higher) to calculate advanced statistics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                Text(
                    text = "Based on ${summary.count} entered rounds",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                MetricRow("Median", "${format(summary.median)}x")
                MetricRow("90th percentile", "${format(summary.percentile90)}x")
                MetricRow("Standard deviation", "${format(summary.standardDeviation)}x")
                MetricRow("Variance", format(summary.variance))
                MetricRow("At least 2.00x", "${format(summary.rateAtLeast2x)}%")
                MetricRow("At least 5.00x", "${format(summary.rateAtLeast5x)}%")
                MetricRow("At least 10.00x", "${format(summary.rateAtLeast10x)}%")
                MetricRow("Last 10 average", "${format(summary.trailingAverage10)}x")
                MetricRow("Current below-2x streak", summary.trailingBelow2xStreak.toString())
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Historical description only. Crash rounds may be independent; a streak or past multiplier does not make a higher or lower next result due, and these statistics cannot guarantee a prediction.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextLight)
        Text(value, style = MaterialTheme.typography.bodySmall, color = CocoGreen)
    }
}

private fun format(value: Double): String = String.format(java.util.Locale.US, "%.2f", value)

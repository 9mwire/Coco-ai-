package com.example.ui.screens


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CocoGreen
import com.example.ui.theme.DeepSwampBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonAccent
import com.example.ui.theme.SwampCard
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun CrashScreen(
    viewModel: com.example.ui.viewmodel.CocoViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val stats = viewModel.crashStats
    val context = LocalContext.current
    val savedRounds by viewModel.savedCrashRounds.collectAsState()
    val savedRoundCount by viewModel.savedCrashRoundCount.collectAsState()
    val savedSummary = androidx.compose.runtime.remember(savedRounds) {
        com.example.data.analytics.CrashAnalytics.analyze(savedRounds.map { it.multiplier })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSwampBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Title block
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = "Crash Predictor",
                tint = CocoGreen,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "CRASH PREDICTOR",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Analyze multiplier cycles and compute trend bounds",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Info card explaining game rules & provably fair
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info",
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Crash is a high-speed multiplier game. It can crash instantly (1.00x) or run up to 1000x+. Coco uses historical intervals to perform mathematical probability mapping and suggests safe auto-cashout targets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // History input card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Enter Recent Crash Multipliers",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Separate values with commas (e.g. 1.25, 4.80, 1.02)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = viewModel.crashInputText,
                    onValueChange = {
                        viewModel.crashInputText = it
                        viewModel.calculateCrashStats()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crash_input_field"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CocoGreen,
                        unfocusedBorderColor = Color(0xFF2E3D42),
                        focusedContainerColor = DeepSwampBg,
                        unfocusedContainerColor = DeepSwampBg,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    placeholder = { Text("e.g. 2.10, 1.15, 5.00", color = TextMuted) },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.getCrashPrediction() },
                    colors = ButtonDefaults.buttonColors(containerColor = CocoGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_crash_analyze"),
                    enabled = !viewModel.isCrashLoading,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (viewModel.isCrashLoading) {
                        CircularProgressIndicator(
                            color = DeepSwampBg,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Sifting Swamp Algorithms...", color = DeepSwampBg, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Analytics, contentDescription = null, tint = DeepSwampBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Neuro-Analyze Sequence", color = DeepSwampBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live statistics breakdown card
        stats?.let { s ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SwampCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "LOCAL MATHEMATICAL METRICS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatItem(label = "Count", value = s.count.toString(), modifier = Modifier.weight(1f))
                        StatItem(label = "Average", value = String.format("%.2fx", s.average), modifier = Modifier.weight(1f))
                        StatItem(label = "Cold Run (Streak <2x)", value = "${s.coldStreak} rounds", modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Multiplier Distribution",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Custom styled distribution bars
                    DistributionProgressBar(
                        label = "Instant Bust (<1.2x)",
                        percentage = s.instantCrashPercent.toFloat(),
                        barColor = Color(0xFFEF4444)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DistributionProgressBar(
                        label = "Safe Zone (1.2x - 2.0x)",
                        percentage = s.lowCrashPercent.toFloat(),
                        barColor = CocoGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DistributionProgressBar(
                        label = "Medium Risk (2.0x - 10.0x)",
                        percentage = s.mediumCrashPercent.toFloat(),
                        barColor = GoldAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DistributionProgressBar(
                        label = "Mega Whales (>10.0x)",
                        percentage = s.highCrashPercent.toFloat(),
                        barColor = NeonAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Additional descriptive analytics (local calculations only).
        AdvancedCrashAnalyticsCard(input = viewModel.crashInputText)

        // Persistent Crash history statistics and CSV export.
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth()
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "SAVED CRASH HISTORY",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$savedRoundCount verified-source rounds stored locally (maximum 10,000).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                savedSummary?.let { summary ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatItem("Median", String.format("%.2fx", summary.median), Modifier.weight(1f))
                        StatItem("90th percentile", String.format("%.2fx", summary.percentile90), Modifier.weight(1f))
                        StatItem("Std. deviation", String.format("%.2f", summary.standardDeviation), Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatItem("At least 2x", String.format("%.1f%%", summary.rateAtLeast2x), Modifier.weight(1f))
                        StatItem("At least 5x", String.format("%.1f%%", summary.rateAtLeast5x), Modifier.weight(1f))
                        StatItem("At least 10x", String.format("%.1f%%", summary.rateAtLeast10x), Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.exportCrashRounds(context) },
                    enabled = savedRounds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = CocoGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = DeepSwampBg)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export $savedRoundCount Rounds as CSV", color = DeepSwampBg, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Statistics describe recorded history only; they do not predict the next round.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // AI prediction report panel
        if (viewModel.crashAiPrediction.isNotEmpty()) {
            Text(
                text = "NEURAL PREDICTION REPORT",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SwampCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CocoGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CocoGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🐊", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Coco's Neural Forecast",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CocoGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = viewModel.crashAiPrediction,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepSwampBg, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Log automatically saved to history tab",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextLight,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun DistributionProgressBar(
    label: String,
    percentage: Float,
    barColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextLight)
            Text(text = "${String.format("%.1f", percentage)}%", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF233033))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (percentage > 0f) percentage / 100f else 0.01f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
    }
}

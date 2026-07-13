package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MultilineChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
fun PlinkoScreen(
    viewModel: com.example.ui.viewmodel.CocoViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val probs = viewModel.getPlinkoBinProbabilities()
    val multipliers = viewModel.getPlinkoMultipliers()
    val expectedValue = viewModel.getPlinkoExpectedValue()

    // House Edge = 100% - Expected Value %
    val houseEdge = (1.0 - expectedValue) * 100.0

    val risks = listOf("Low", "Medium", "High")
    val selectedRiskIndex = risks.indexOf(viewModel.plinkoRisk).coerceIn(0, 2)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSwampBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Title Block
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.MultilineChart,
                contentDescription = "Plinko Analyzer",
                tint = NeonAccent,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "PLINKO MATHEMATICS",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Binomial distribution model and house edge calculators",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Configuration Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "PLINKO RISK CONFIGURATION",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Risk Tabs
                TabRow(
                    selectedTabIndex = selectedRiskIndex,
                    containerColor = DeepSwampBg,
                    contentColor = NeonAccent,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedRiskIndex]),
                            color = NeonAccent
                        )
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(8.dp))
                ) {
                    risks.forEachIndexed { index, risk ->
                        Tab(
                            selected = viewModel.plinkoRisk == risk,
                            onClick = { viewModel.plinkoRisk = risk },
                            text = { Text(text = risk, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("plinko_tab_$risk")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Rows Slider
                Text(
                    text = "Plinko Pin Rows: ${viewModel.plinkoRows}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextLight,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = viewModel.plinkoRows.toFloat(),
                    onValueChange = { viewModel.plinkoRows = it.toInt() },
                    valueRange = 8.0f..16.0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plinko_rows_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = NeonAccent,
                        activeTrackColor = NeonAccent,
                        inactiveTrackColor = Color(0xFF2E3D42)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Calculations Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepSwampBg, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Expected Value (EV)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "${String.format("%.2f", expectedValue * 100.0)}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeonAccent
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Swamp House Edge", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "${String.format("%.2f", houseEdge)}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Total Buckets", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "${viewModel.plinkoRows + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Custom Visual: Probability Bell Curve drawn on Canvas
        Text(
            text = "BINOMIAL PROBABILITY BELL CURVE",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val pointsCount = probs.size
                    val stepX = w / (pointsCount - 1).toFloat()

                    // Find max probability to scale height
                    val maxProb = probs.maxOrNull() ?: 1.0f

                    // Draw grid lines
                    val gridLines = 4
                    for (i in 1 until gridLines) {
                        val y = h * (i.toFloat() / gridLines)
                        drawLine(
                            color = Color(0xFF1F2E31),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                    }

                    // Draw neon bell curve path
                    val path = Path()
                    probs.forEachIndexed { index, p ->
                        val x = index * stepX
                        // scale y so max prob takes 85% of height
                        val y = h - (p / maxProb) * (h * 0.85f)
                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }

                        // Draw small dot on peak
                        drawCircle(
                            color = if (index == pointsCount / 2) GoldAccent else NeonAccent,
                            radius = 4f,
                            center = Offset(x, y)
                        )
                    }

                    drawPath(
                        path = path,
                        color = NeonAccent,
                        style = Stroke(width = 4f)
                    )

                    // Draw gradient fill beneath the curve
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(NeonAccent.copy(alpha = 0.25f), Color.Transparent)
                        )
                    )
                }

                // Bell Curve Labels
                Text(
                    text = "Center Peak\n(Most Likely)",
                    fontSize = 10.sp,
                    color = GoldAccent,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                Text(
                    text = "Outlier Edge\n(Rare Mega Win)",
                    fontSize = 9.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Left,
                    modifier = Modifier.align(Alignment.BottomStart)
                )

                Text(
                    text = "Outlier Edge\n(Rare Mega Win)",
                    fontSize = 9.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Multipliers List
        Text(
            text = "EXPECTED MULTIPLIERS BY LANDING SLOT",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Lists out bucket indices, landing probabilities, and payout multipliers
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Bucket (L to R)", style = MaterialTheme.typography.labelMedium, color = TextMuted, modifier = Modifier.weight(1.2f))
                    Text(text = "Landing Prob", style = MaterialTheme.typography.labelMedium, color = TextMuted, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                    Text(text = "Multiplier", style = MaterialTheme.typography.labelMedium, color = TextMuted, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Display up to 9 rows or scrollable? Let's show all bucket info
                multipliers.forEachIndexed { index, mult ->
                    val prob = probs.getOrNull(index) ?: 0f
                    val isEdge = index == 0 || index == multipliers.lastIndex

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Slot #$index ${if (isEdge) "🏆" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isEdge) FontWeight.Bold else FontWeight.Normal,
                            color = if (isEdge) GoldAccent else TextLight,
                            modifier = Modifier.weight(1.2f)
                        )
                        Text(
                            text = "${String.format("%.3f", prob * 100f)}%",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = TextLight,
                            modifier = Modifier.weight(1.2f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${mult}x",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isEdge) GoldAccent else NeonAccent,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

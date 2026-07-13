package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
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
import com.example.ui.theme.WarningOrange

@Composable
fun MinesScreen(
    viewModel: com.example.ui.viewmodel.CocoViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val totalCells = 25
    val clearedCount = viewModel.minesClearedCells.size
    val remainingCells = totalCells - clearedCount
    val totalMines = viewModel.minesCount

    // Dynamic probability computation of hitting a mine on the next tap
    // Formula: (Remaining Mines) / (Remaining Tiles)
    val mineProbability = if (remainingCells > 0) {
        (totalMines.toFloat() / remainingCells.toFloat()) * 100f
    } else {
        100f
    }

    // Dynamic payout multiplier estimation for current cleared count (standard casino design)
    // Formula approximation: payout = 0.99 * (25 choose clearedCount) / ((25 - totalMines) choose clearedCount)
    val currentMultiplier = calculateMinesMultiplier(totalMines, clearedCount)
    val nextMultiplier = calculateMinesMultiplier(totalMines, clearedCount + 1)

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
                imageVector = Icons.Default.GridOn,
                contentDescription = "Mines Analyzer",
                tint = WarningOrange,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "MINES RADAR AI",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Map safe path clusters and dynamic tile probabilities",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Grid Configuration Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Configured Mines: $totalMines",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Box(
                        modifier = Modifier
                            .clickable { viewModel.clearMinesGrid() }
                            .background(Color(0xFF233033), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("btn_mines_reset")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Reset Grid", style = MaterialTheme.typography.labelMedium, color = WarningOrange)
                        }
                    }
                }

                Slider(
                    value = viewModel.minesCount.toFloat(),
                    onValueChange = {
                        viewModel.minesCount = it.toInt()
                        viewModel.clearMinesGrid()
                    },
                    valueRange = 1.0f..24.0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mines_count_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = WarningOrange,
                        activeTrackColor = WarningOrange,
                        inactiveTrackColor = Color(0xFF2E3D42)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Calculations Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepSwampBg, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Cleared Tiles", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "$clearedCount / 25",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextLight
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Risk on Next Tap", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "${String.format("%.1f", mineProbability)}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = getMinesProbabilityColor(mineProbability)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Current Multiplier", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "${String.format("%.2f", currentMultiplier)}x",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // The 5x5 Mines grid with interactive tiles
        Text(
            text = "MINESWEAPER RADAR BOARD",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp
        )
        Text(
            text = "Tap tiles to simulate cleared cells. Radar computes real-time tap risk overlay.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Draw the 5x5 grid using columns & rows
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SwampCard, RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (r in 0 until 5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until 5) {
                        val index = r * 5 + c
                        val isCleared = viewModel.minesClearedCells.contains(index)
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCleared) CocoGreen.copy(alpha = 0.35f) else Color(0xFF0E1416)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isCleared) CocoGreen else Color(0xFF233033),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.toggleMinesCell(index) }
                                .testTag("mines_tile_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCleared) {
                                // Safe gem
                                Text(text = "💎", fontSize = 18.sp)
                            } else {
                                // Overlay risk percentage
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${mineProbability.toInt()}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = getMinesProbabilityColor(mineProbability).copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = "Risk",
                                        fontSize = 8.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Strategy generator button
        Button(
            onClick = { viewModel.getMinesStrategy() },
            colors = ButtonDefaults.buttonColors(containerColor = WarningOrange),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("btn_mines_analyze"),
            enabled = !viewModel.isMinesLoading,
            shape = RoundedCornerShape(8.dp)
        ) {
            if (viewModel.isMinesLoading) {
                CircularProgressIndicator(
                    color = DeepSwampBg,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Simulating mine configurations...", color = DeepSwampBg, fontWeight = FontWeight.Bold)
            } else {
                Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = DeepSwampBg)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Coco Mines Strategy", color = DeepSwampBg, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Strategy output card
        if (viewModel.minesAiPrediction.isNotEmpty()) {
            Text(
                text = "NEURAL MINES RADAR REPORT",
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
                    .border(1.dp, WarningOrange.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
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
                                .background(WarningOrange.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🐊", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Coco's Minefield Tactics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = WarningOrange
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = viewModel.minesAiPrediction,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// Math helper for Mines payout estimation
fun calculateMinesMultiplier(minesCount: Int, clearedCount: Int): Double {
    if (clearedCount == 0) return 1.0
    if (clearedCount > 25 - minesCount) return 0.0
    
    // Payout factor = 0.99 * (25 choose clearedCount) / ((25 - minesCount) choose clearedCount)
    var combination25 = 1.0
    var combinationSafe = 1.0
    
    for (i in 1..clearedCount) {
        combination25 *= (25.0 - i + 1.0) / i.toDouble()
        combinationSafe *= ((25.0 - minesCount) - i + 1.0) / i.toDouble()
    }
    
    val base = combination25 / combinationSafe
    return base * 0.99
}

fun getMinesProbabilityColor(prob: Float): Color {
    return when {
        prob < 15f -> CocoGreen
        prob < 35f -> GoldAccent
        else -> Color(0xFFEF4444)
    }
}

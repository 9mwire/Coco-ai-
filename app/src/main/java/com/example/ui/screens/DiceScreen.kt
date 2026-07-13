package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
fun DiceScreen(
    viewModel: com.example.ui.viewmodel.CocoViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val stats = viewModel.diceStats

    // BC.Game standard formula: Payout multiplier = 99.0 / win chance %
    val winChance = if (viewModel.diceIsOver) {
        100.0f - viewModel.diceTargetValue
    } else {
        viewModel.diceTargetValue
    }
    val payoutMultiplier = if (winChance > 0f) 99.0f / winChance else 0f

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
                imageVector = Icons.Default.Casino,
                contentDescription = "Dice Predictor",
                tint = GoldAccent,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "DICE CYCLER AI",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Predict over/under standard deviation sweeps",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // History entry panel
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Enter Recent Dice Rolls (0-100)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Separate rolls with commas (e.g. 45, 89, 12, 67)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = viewModel.diceInputText,
                    onValueChange = {
                        viewModel.diceInputText = it
                        viewModel.calculateDiceStats()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dice_input_field"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = Color(0xFF2E3D42),
                        focusedContainerColor = DeepSwampBg,
                        unfocusedContainerColor = DeepSwampBg,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    placeholder = { Text("e.g. 50, 22, 98, 14", color = TextMuted) },
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Config Panel
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DICE OUTCOME CONFIGURATION",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Condition toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Condition: Roll ${if (viewModel.diceIsOver) "OVER" else "UNDER"}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Toggle condition for roll check",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = viewModel.diceIsOver,
                        onCheckedChange = { viewModel.diceIsOver = it },
                        modifier = Modifier.testTag("dice_condition_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepSwampBg,
                            checkedTrackColor = GoldAccent,
                            uncheckedThumbColor = DeepSwampBg,
                            uncheckedTrackColor = Color(0xFF2E3D42)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Slider
                Text(
                    text = "Target Roll Boundary: ${viewModel.diceTargetValue.toInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Slider(
                    value = viewModel.diceTargetValue,
                    onValueChange = { viewModel.diceTargetValue = it },
                    valueRange = 1.0f..99.0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dice_target_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = GoldAccent,
                        activeTrackColor = GoldAccent,
                        inactiveTrackColor = Color(0xFF2E3D42)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Calculated stats row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepSwampBg, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Win Chance", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "${String.format("%.2f", winChance)}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeonAccent
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Payout Multiplier", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "${String.format("%.4f", payoutMultiplier)}x",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.getDicePrediction() },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_dice_analyze"),
                    enabled = !viewModel.isDiceLoading,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (viewModel.isDiceLoading) {
                        CircularProgressIndicator(
                            color = DeepSwampBg,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Simulating roll dynamics...", color = DeepSwampBg, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Casino, contentDescription = null, tint = DeepSwampBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyze Cycles & Predict", color = DeepSwampBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // History logs statistics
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
                        text = "HISTORICAL SEQUENCE STATISTICS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatItem(label = "Count", value = s.count.toString(), modifier = Modifier.weight(1f))
                        StatItem(label = "Avg Roll", value = String.format("%.1f", s.average), modifier = Modifier.weight(1f))
                        StatItem(label = "Highest", value = s.max.toString(), modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "High Rolls (>50) Rate", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            Text(
                                text = "${String.format("%.1f", s.over50Percent)}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeonAccent
                            )
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Low Rolls (<50) Rate", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            Text(
                                text = "${String.format("%.1f", s.under50Percent)}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CocoGreen
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Neural Forecast Card
        if (viewModel.diceAiPrediction.isNotEmpty()) {
            Text(
                text = "NEURAL CYCLES FORECAST",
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
                    .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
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
                                .background(GoldAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🐊", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Coco's Dice Recommendation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = viewModel.diceAiPrediction,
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

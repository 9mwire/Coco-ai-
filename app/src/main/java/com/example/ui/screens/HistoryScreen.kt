package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TrashCan
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.database.PredictionEntity
import com.example.ui.theme.CocoGreen
import com.example.ui.theme.DeepSwampBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonAccent
import com.example.ui.theme.SwampCard
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted
import java.util.Calendar

@Composable
fun HistoryScreen(
    viewModel: com.example.ui.viewmodel.CocoViewModel,
    modifier: Modifier = Modifier
) {
    val predictions by viewModel.savedPredictions.collectAsState()

    // Calculate rating statistics
    val ratedTotal = predictions.count { it.feedback != 0 }
    val correctTotal = predictions.count { it.feedback == 1 }
    val accuracy = if (ratedTotal > 0) {
        (correctTotal.toFloat() / ratedTotal.toFloat()) * 100f
    } else {
        0.0f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSwampBg)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "Logs",
                    tint = GoldAccent,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "PREDICTION LOGS",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                    Text(
                        text = "Track statistical recommendations and accuracy",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            if (predictions.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearAllPredictionLogs() },
                    modifier = Modifier.testTag("btn_clear_all_logs")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear All",
                        tint = Color(0xFFEF4444)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Accuracy Scoreboard Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "FORECAST ACCURACY SCOREBOARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coco AI accuracy rate based on rated logs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        AccuracyStat(label = "Rated", value = "$ratedTotal")
                        Spacer(modifier = Modifier.width(16.dp))
                        AccuracyStat(label = "Correct", value = "$correctTotal")
                    }
                }

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(CocoGreen.copy(alpha = 0.15f))
                        .border(width = 2.dp, color = CocoGreen, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (ratedTotal > 0) "${accuracy.toInt()}%" else "--",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = CocoGreen
                        )
                        Text(
                            text = "Accuracy",
                            fontSize = 9.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Logs list
        if (predictions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🐊", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Swamp logs are empty!",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Run any game predictor to save logs here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(predictions, key = { it.id }) { log ->
                    PredictionLogItem(
                        log = log,
                        onDelete = { viewModel.deletePredictionLog(log) },
                        onFeedback = { feedback -> viewModel.updatePredictionFeedback(log, feedback) }
                    )
                }
            }
        }
    }
}

@Composable
fun AccuracyStat(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "$label: ", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextLight)
    }
}

@Composable
fun PredictionLogItem(
    log: PredictionEntity,
    onDelete: () -> Unit,
    onFeedback: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    // Format date
    val calendar = Calendar.getInstance().apply { timeInMillis = log.timestamp }
    val dateString = DateFormat.format("MMMM dd, yyyy - hh:mm a", calendar).toString()

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SwampCard),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (expanded) CocoGreen.copy(alpha = 0.5f) else Color(0xFF1E2D32),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Game type, Timestamp & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = when (log.gameType) {
                                    "Crash" -> CocoGreen.copy(alpha = 0.2f)
                                    "Dice" -> GoldAccent.copy(alpha = 0.2f)
                                    "Mines" -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                                    else -> NeonAccent.copy(alpha = 0.2f)
                                },
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = log.gameType.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when (log.gameType) {
                                "Crash" -> CocoGreen
                                "Dice" -> GoldAccent
                                "Mines" -> Color(0xFFF59E0B)
                                else -> NeonAccent
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("btn_delete_log_${log.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.TrashCan,
                        contentDescription = "Delete",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Inputs / Sequence
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Sequence: ",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = log.inputs,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Prediction Preview / Expand Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expanded) "Collapse Forecast Report" else "Expand Forecast Report",
                    style = MaterialTheme.typography.bodySmall,
                    color = CocoGreen,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = CocoGreen,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = Color(0xFF1F2E31), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = log.predictionResult,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextLight,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = Color(0xFF1F2E31), thickness = 1.dp)

            Spacer(modifier = Modifier.height(10.dp))

            // Feedback Controls (Did it predict correctly?)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Did Coco estimate correctly?",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Row {
                    // Correct (Thumbs Up)
                    IconButton(
                        onClick = { onFeedback(if (log.feedback == 1) 0 else 1) },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (log.feedback == 1) CocoGreen.copy(alpha = 0.2f) else Color.Transparent
                            )
                            .testTag("btn_feedback_up_${log.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = "Correct",
                            tint = if (log.feedback == 1) CocoGreen else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Incorrect (Thumbs Down)
                    IconButton(
                        onClick = { onFeedback(if (log.feedback == -1) 0 else -1) },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (log.feedback == -1) Color(0xFFEF4444).copy(alpha = 0.2f) else Color.Transparent
                            )
                            .testTag("btn_feedback_down_${log.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbDown,
                            contentDescription = "Incorrect",
                            tint = if (log.feedback == -1) Color(0xFFEF4444) else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CocoGreen
import com.example.ui.theme.DeepSwampBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonAccent
import com.example.ui.theme.SwampCard
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun DashboardScreen(onNavigateToGame: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().background(DeepSwampBg).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("COCO AI", style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold, color = CocoGreen, letterSpacing = 1.5.sp)
                Text("BC.Game Crash analytics", style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted)
            }
            Icon(Icons.Default.Security, contentDescription = "Security",
                tint = NeonAccent, modifier = Modifier.size(28.dp))
        }

        Card(shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(190.dp)
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = SwampCard)) {
            Box(Modifier.fillMaxSize()) {
                Image(painter = painterResource(R.drawable.coco_mascot_banner),
                    contentDescription = "Coco mascot", contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text("COCO CRASH ANALYST", color = CocoGreen,
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("Understand the history. Respect the uncertainty.",
                        color = TextLight, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Card(shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth().clickable { onNavigateToGame("Crash") }
                .testTag("btn_navigate_crash")
                .border(1.dp, CocoGreen.copy(alpha = 0.55f), RoundedCornerShape(14.dp))) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = CocoGreen,
                    modifier = Modifier.size(38.dp))
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("Crash Analytics", color = TextLight,
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Enter multipliers, inspect advanced statistics and save analysis history.",
                        color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Default.PlayArrow, contentDescription = "Open Crash", tint = CocoGreen)
            }
        }

        Card(shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth().clickable { onNavigateToGame("History") }
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = GoldAccent,
                    modifier = Modifier.size(30.dp))
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("Crash History", color = TextLight, fontWeight = FontWeight.Bold)
                    Text("Review saved entries and analysis reports.", color = TextMuted,
                        style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TextMuted)
            }
        }

        Card(shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SwampCard),
            modifier = Modifier.fillMaxWidth().clickable { onNavigateToGame("Chat") }
                .border(1.dp, Color(0xFF1E2D32), RoundedCornerShape(12.dp))) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = CocoGreen,
                    modifier = Modifier.size(30.dp))
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("Ask Coco", color = TextLight, fontWeight = FontWeight.Bold)
                    Text("Ask about crash statistics and probability concepts.",
                        color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TextMuted)
            }
        }

        Spacer(Modifier.weight(1f))
        Text("Historical analysis only. Independent crash rounds are not made predictable by past results.",
            color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

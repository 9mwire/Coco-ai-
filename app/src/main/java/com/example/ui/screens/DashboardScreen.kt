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
                Text("BC.Game Crash and Limbo analytics", style = MaterialTheme.typography.bodyMedium,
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
                    Text("COCO AI ANALYST", color = CocoGreen,
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("Understand the history. Respect the uncertainty.",
                        color = TextLight, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        GameCard("Crash Analytics", "Enter multipliers, inspect advanced statistics and save analysis history.",
            Icons.Default.TrendingUp, CocoGreen, "Crash", onNavigateToGame, "btn_navigate_crash")
        GameCard("Limbo Analytics", "Analyse Limbo multipliers, target probabilities and historical patterns.",
            Icons.Default.TrendingUp, CocoGreen, "Limbo", onNavigateToGame, "btn_navigate_limbo")
        GameCard("Crash History", "Review saved entries and analysis reports.",
            Icons.Default.History, GoldAccent, "History", onNavigateToGame)
        GameCard("Ask Coco", "Ask about statistics and probability concepts.",
            Icons.AutoMirrored.Filled.Chat, CocoGreen, "Chat", onNavigateToGame)

        Spacer(Modifier.weight(1f))
        Text("Historical analysis only. Past independent results do not predict future outcomes.",
            color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun GameCard(
    title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color, route: String, onNavigate: (String) -> Unit, tag: String? = null
) {
    Card(shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SwampCard),
        modifier = Modifier.fillMaxWidth().clickable { onNavigate(route) }
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(14.dp))) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(34.dp))
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(title, color = TextLight, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Text(description, color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Default.PlayArrow, contentDescription = "Open $title", tint = tint)
        }
    }
}

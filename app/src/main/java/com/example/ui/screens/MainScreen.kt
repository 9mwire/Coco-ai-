package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MultilineChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.CocoGreen
import com.example.ui.theme.DeepSwampBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SwampCard
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@Composable
fun MainScreen(
    viewModel: com.example.ui.viewmodel.CocoViewModel,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf("Dashboard") }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = DeepSwampBg,
        bottomBar = {
            // Display Bottom Bar only for main screens
            if (currentScreen in listOf("Dashboard", "Crash", "Dice", "Mines", "Plinko")) {
                NavigationBar(
                    containerColor = SwampCard,
                    tonalElevation = 8.dp
                ) {
                    val items = listOf(
                        Triple("Dashboard", "Home", Icons.Default.Home),
                        Triple("Crash", "Crash", Icons.Default.TrendingUp),
                        Triple("Dice", "Dice", Icons.Default.Casino),
                        Triple("Mines", "Mines", Icons.Default.GridOn),
                        Triple("Plinko", "Plinko", Icons.Default.MultilineChart)
                    )

                    items.forEach { (route, label, icon) ->
                        val selected = currentScreen == route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentScreen = route },
                            icon = { Icon(imageVector = icon, contentDescription = label) },
                            label = { Text(text = label) },
                            modifier = Modifier.testTag("nav_item_${route.lowercase()}"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepSwampBg,
                                selectedTextColor = CocoGreen,
                                indicatorColor = CocoGreen,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "Dashboard" -> DashboardScreen(
                    onNavigateToGame = { screen -> currentScreen = screen }
                )
                "Crash" -> CrashScreen(viewModel = viewModel)
                "Dice" -> DiceScreen(viewModel = viewModel)
                "Mines" -> MinesScreen(viewModel = viewModel)
                "Plinko" -> PlinkoScreen(viewModel = viewModel)
                "Chat" -> ChatScreen(viewModel = viewModel)
                "History" -> HistoryScreen(viewModel = viewModel)
            }
        }
    }
}

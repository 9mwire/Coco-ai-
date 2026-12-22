package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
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
import com.example.ui.theme.CocoGreen
import com.example.ui.theme.DeepSwampBg
import com.example.ui.theme.SwampCard
import com.example.ui.theme.TextMuted

@Composable
fun MainScreen(viewModel: com.example.ui.viewmodel.CocoViewModel, modifier: Modifier = Modifier) {
    var currentScreen by remember { mutableStateOf("Dashboard") }
    Scaffold(
        modifier = modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
        containerColor = DeepSwampBg,
        bottomBar = {
            if (currentScreen == "Dashboard" || currentScreen == "Crash") {
                NavigationBar(containerColor = SwampCard, tonalElevation = 8.dp) {
                    listOf(
                        Triple("Dashboard", "Home", Icons.Default.Home),
                        Triple("Crash", "Crash", Icons.Default.TrendingUp)
                    ).forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentScreen == route,
                            onClick = { currentScreen = route },
                            icon = { Icon(imageVector = icon, contentDescription = label) },
                            label = { Text(label) },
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
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            when (currentScreen) {
                "Dashboard" -> DashboardScreen(onNavigateToGame = { currentScreen = it })
                "Crash" -> CrashScreen(viewModel = viewModel)
                "Limbo" -> LimboScreen()
                "Chat" -> ChatScreen(viewModel = viewModel)
                "History" -> HistoryScreen(viewModel = viewModel)
            }
        }
    }
}

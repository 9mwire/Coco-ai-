package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CocoColorScheme = darkColorScheme(
    primary = CocoGreen,
    onPrimary = DeepSwampBg,
    primaryContainer = CharcoalBorder,
    onPrimaryContainer = TextLight,
    secondary = NeonAccent,
    onSecondary = DeepSwampBg,
    tertiary = GoldAccent,
    onTertiary = DeepSwampBg,
    background = DeepSwampBg,
    onBackground = TextLight,
    surface = SwampCard,
    onSurface = TextLight,
    surfaceVariant = CharcoalBorder,
    onSurfaceVariant = TextMuted,
    error = DangerRed,
    onError = TextLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark Theme for casino styling
    dynamicColor: Boolean = false, // Disable dynamic colors to keep design branded and pristine
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CocoColorScheme,
        typography = Typography,
        content = content
    )
}

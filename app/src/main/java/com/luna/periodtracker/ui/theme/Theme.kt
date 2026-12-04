package com.luna.periodtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Lavender = Color(0xFFB39DDB)
val LavenderDark = Color(0xFF7E57C2)
val PastelPink = Color(0xFFF8BBD0)
val Cream = Color(0xFFFFF8E7)
val Mint = Color(0xFFB2DFDB)
val PeriodRed = Color(0xFFE57373)
val FertileGreen = Color(0xFF81C784)
val OvulationPurple = Color(0xFFBA68C8)
val LowRiskBlue = Color(0xFF64B5F6)

private val LightColorScheme = lightColorScheme(
    primary = LavenderDark,
    onPrimary = Color.White,
    primaryContainer = Lavender,
    onPrimaryContainer = Color(0xFF2D1B4E),
    secondary = PastelPink,
    onSecondary = Color(0xFF4A2C3A),
    secondaryContainer = Color(0xFFFFE4EC),
    tertiary = Mint,
    onTertiary = Color(0xFF1B3A37),
    background = Cream,
    onBackground = Color(0xFF1C1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF3EDF7),
    onSurfaceVariant = Color(0xFF49454F),
    error = PeriodRed,
    outline = Color(0xFF7A757F)
)

@Composable
fun LunaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Force light theme for healthcare premium feel
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}

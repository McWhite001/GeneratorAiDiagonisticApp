package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IndustrialDarkColorScheme = darkColorScheme(
    primary = SafetyYellowPrimary,
    onPrimary = Color.Black,
    primaryContainer = SteelBlueField,
    onPrimaryContainer = CarbonSlatePrimaryText,
    secondary = SafetyYellowAccent,
    onSecondary = Color.Black,
    background = CarbonSlateDarkBg,
    onBackground = CarbonSlatePrimaryText,
    surface = CarbonSlateCardBg,
    onSurface = CarbonSlatePrimaryText,
    outline = BorderSlateGrid,
    error = SafetyOrangeAlert
)

private val IndustrialLightColorScheme = lightColorScheme(
    primary = Color(0xFFE5A900), // Slightly darker yellow for daylight contrast
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3F4F6),
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFFC69200),
    onSecondary = Color.White,
    background = Color(0xFFECEFF1),
    onBackground = Color(0xFF263238),
    surface = Color.White,
    onSurface = Color(0xFF263238),
    outline = Color(0xFFCFD8DC),
    error = Color(0xFFD32F2F)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) IndustrialDarkColorScheme else IndustrialDarkColorScheme // Default to Industrial Dark for amazing tough vibe!

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

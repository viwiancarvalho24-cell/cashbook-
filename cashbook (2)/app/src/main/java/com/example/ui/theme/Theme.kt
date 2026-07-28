package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RetroTealDark,
    secondary = RetroCoralDark,
    tertiary = RetroYellow,
    background = RetroCreamBgDark,
    surface = RetroWhiteSurfaceDark,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color(0xFFECE6DB),
    onSurface = Color(0xFFECE6DB),
    surfaceVariant = Color(0xFF2E2C27)
)

private val LightColorScheme = lightColorScheme(
    primary = RetroTeal,
    secondary = RetroCoral,
    tertiary = RetroYellow,
    background = RetroCreamBg,
    surface = RetroWhiteSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = RetroOutline,
    onSurface = RetroOutline,
    surfaceVariant = Color(0xFFF0EAE1)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PremiumGold,
    onPrimary = DarkSophisticatedBg,
    primaryContainer = PremiumGoldAlpha,
    onPrimaryContainer = PremiumGoldLight,
    background = DarkSophisticatedBg,
    onBackground = Slate50,
    surface = DarkSophisticatedSurface,
    onSurface = Slate100,
    surfaceVariant = DarkSophisticatedSurfaceSec,
    onSurfaceVariant = Slate300,
    secondary = Slate400,
    onSecondary = DarkSophisticatedBg,
    error = CoralExpense,
    onError = Color.Black
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFC59B27), // Gold dark for readability
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF4D0),
    onPrimaryContainer = Color(0xFF5E4500),
    background = LightSophisticatedBg,
    onBackground = Color(0xFF1E293B),
    surface = LightSophisticatedSurface,
    onSurface = Color(0xFF1E293B),
    surfaceVariant = LightSophisticatedSurfaceSec,
    onSurfaceVariant = Color(0xFF455A64),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    error = Color(0xFFDC2626),
    onError = Color.White
)


@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Defaults to our curated "Sophisticated Dark"
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

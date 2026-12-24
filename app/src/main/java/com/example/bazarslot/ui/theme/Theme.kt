package com.example.bazarslot.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7ED9A2),
    onPrimary = Color(0xFF00391A),
    primaryContainer = Color(0xFF115E32),
    onPrimaryContainer = Color(0xFFD5F0DD),
    secondary = Color(0xFF9BD0AD),
    background = Color(0xFF101410),
    surface = Color(0xFF161B17),
)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenContainer,
    onPrimaryContainer = GreenOnContainer,
    secondary = Color(0xFF4C6B57),
    onSecondary = Color.White,
    secondaryContainer = GreenContainer,
    onSecondaryContainer = GreenOnContainer,
    tertiary = Color(0xFF3F6375),
    background = GreenBackground,
    onBackground = Color(0xFF191C1A),
    surface = GreenSurface,
    onSurface = Color(0xFF191C1A),
    surfaceVariant = Color(0xFFE3EAE4),
    onSurfaceVariant = Color(0xFF434944),
    error = Color(0xFFB3261E),
    outline = Color(0xFF737973),
)

@Composable
fun BazarSlotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}

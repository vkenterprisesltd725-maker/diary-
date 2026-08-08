package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SunnyOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF422115),
    onPrimaryContainer = DarkCitrusText,
    secondary = SunnyYellow,
    onSecondary = DarkCharcoal,
    secondaryContainer = Color(0xFF3B331A),
    onSecondaryContainer = DarkCitrusText,
    background = DarkCitrusBackground,
    onBackground = DarkCitrusText,
    surface = DarkCitrusCard,
    onSurface = DarkCitrusText,
    surfaceVariant = DarkCitrusSurface,
    onSurfaceVariant = DarkCitrusSoftText,
    tertiary = FreshMint,
    onTertiary = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = SunnyOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEBD9),
    onPrimaryContainer = DarkCharcoal,
    secondary = SunnyYellow,
    onSecondary = DarkCharcoal,
    secondaryContainer = Color(0xFFFFF6D6),
    onSecondaryContainer = DarkCharcoal,
    background = WarmCream,
    onBackground = DarkCharcoal,
    surface = GlassSurface,
    onSurface = DarkCharcoal,
    surfaceVariant = Color(0xFFFBF2E6),
    onSurfaceVariant = MutedCharcoal,
    tertiary = FreshMint,
    onTertiary = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}


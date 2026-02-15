package com.example.passguardofflinepasswordriskanalyzer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Cyan400,
    onPrimary = Slate900,
    primaryContainer = Cyan600,
    onPrimaryContainer = Color.White,
    secondary = Emerald400,
    onSecondary = Slate900,
    tertiary = Amber400,
    background = DarkSurface,
    onBackground = Slate100,
    surface = DarkCard,
    onSurface = Slate100,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = Slate300,
    outline = DarkBorder,
    error = Rose400,
    onError = Slate900
)

private val LightColorScheme = lightColorScheme(
    primary = Cyan600,
    onPrimary = Color.White,
    primaryContainer = Cyan400,
    onPrimaryContainer = Slate900,
    secondary = Emerald500,
    onSecondary = Color.White,
    tertiary = Amber400,
    background = LightBackground,
    onBackground = Slate800,
    surface = LightSurface,
    onSurface = Slate800,
    surfaceVariant = Slate50,
    onSurfaceVariant = Slate600,
    outline = LightBorder,
    error = Rose500,
    onError = Color.White
)

private val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PassGuardOfflinePasswordRiskAnalyzerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
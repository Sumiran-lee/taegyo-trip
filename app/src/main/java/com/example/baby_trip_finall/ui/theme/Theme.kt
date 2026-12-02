package com.example.baby_trip_finall.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BabyTripColorScheme = lightColorScheme(
    primary = AccentGreen,
    onPrimary = Color.White,
    primaryContainer = AccentGreenSoft,
    onPrimaryContainer = AccentGreenDark,
    secondary = AccentGreen,
    onSecondary = Color.White,
    tertiary = AccentGreen,
    onTertiary = Color.White,
    error = ErrorRed,
    onError = Color.White,
    background = AppBackground,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = AccentGreenSoft,
    onSurfaceVariant = TextGray,
    outline = NeutralBorder
)

@Composable
fun BabyTripTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BabyTripColorScheme,
        typography = AppTypography,
        content = content
    )
}

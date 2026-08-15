package com.iqbalansyori.shaum.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ShaumDarkColorScheme = darkColorScheme(
    primary = ShaumColors.Primary,
    onPrimary = ShaumColors.PrimaryForeground,
    secondary = ShaumColors.Secondary,
    onSecondary = ShaumColors.Foreground,
    background = ShaumColors.Background,
    onBackground = ShaumColors.Foreground,
    surface = ShaumColors.Card,
    onSurface = ShaumColors.Foreground,
    surfaceVariant = ShaumColors.Muted,
    onSurfaceVariant = ShaumColors.MutedForeground,
    error = ShaumColors.Destructive,
    onError = ShaumColors.Foreground,
    outline = ShaumColors.Border,
    outlineVariant = ShaumColors.Border,
    tertiary = ShaumColors.Accent,
    onTertiary = ShaumColors.Foreground
)

@Composable
fun ShaumTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShaumDarkColorScheme,
        typography = ShaumTypography,
        shapes = ShaumShapes,
        content = content
    )
}

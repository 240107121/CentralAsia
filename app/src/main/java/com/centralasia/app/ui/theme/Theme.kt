package com.centralasia.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BrandColors.Red,
    onPrimary = Color.White,
    primaryContainer = BrandColors.RedTint,
    onPrimaryContainer = BrandColors.Red,
    secondary = BrandColors.Ink,
    onSecondary = Color.White,
    secondaryContainer = BrandColors.RedTint,
    onSecondaryContainer = BrandColors.Red,
    background = BrandColors.Background,
    onBackground = BrandColors.Ink,
    surface = BrandColors.Background,
    onSurface = BrandColors.Ink,
    surfaceVariant = BrandColors.SurfaceMuted,
    onSurfaceVariant = BrandColors.TextSecondary,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = BrandColors.SurfaceMuted,
    outline = BrandColors.Divider,
    outlineVariant = BrandColors.Divider,
    error = BrandColors.Error,
)

private val AppShapes = Shapes(
    extraSmall = Radius.Small,
    small = Radius.Small,
    medium = Radius.Medium,
    large = Radius.Large,
    extraLarge = Radius.Large,
)

/**
 * The brand is intentionally light-only: pure white background, red accent, dark text.
 */
@Composable
fun CentralAsiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

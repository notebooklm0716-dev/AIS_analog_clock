package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AtelierDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBg,
    primaryContainer = ChampagneGoldDim,
    onPrimaryContainer = TextOnDark,
    secondary = VermilionAccent,
    onSecondary = TextOnDark,
    secondaryContainer = ObsidianSurfaceHighest,
    onSecondaryContainer = TextOnDark,
    tertiary = LumeCyan,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextOnDark,
    surface = ObsidianSurface,
    onSurface = TextOnDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextOnDarkMuted,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AnalogClockTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AtelierDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

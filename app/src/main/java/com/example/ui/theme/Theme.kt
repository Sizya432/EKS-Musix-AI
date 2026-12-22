package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EksDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianVoid,
    primaryContainer = ChampagneGoldContainer,
    onPrimaryContainer = ChampagneGoldBright,
    secondary = StudioTeal,
    onSecondary = ObsidianVoid,
    secondaryContainer = StudioTealContainer,
    onSecondaryContainer = StudioTeal,
    tertiary = EmeraldLive,
    onTertiary = ObsidianVoid,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianBg,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder.copy(alpha = 0.6f),
    error = CrimsonAlert,
    onError = ObsidianVoid,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

val EksShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EKSMusicTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EksDarkColorScheme,
        typography = Typography,
        shapes = EksShapes,
        content = content
    )
}

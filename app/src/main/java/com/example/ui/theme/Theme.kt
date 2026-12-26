package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MissionColorScheme = darkColorScheme(
    primary = OlivePrimary,
    onPrimary = ObsidianBlack,
    primaryContainer = OliveContainer,
    onPrimaryContainer = OlivePrimary,
    secondary = GoldAccent,
    onSecondary = ObsidianBlack,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldBright,
    tertiary = TacticalTeal,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = OffWhite,
    surface = NavySurface,
    onSurface = OffWhite,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = SteelMuted,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavySurfaceElevated,
    surfaceContainerHigh = NavySurfaceHigh,
    surfaceContainerHighest = NavyBorder,
    outline = NavyBorder,
    outlineVariant = NavySurfaceHigh,
    error = SignalRed,
    onError = PureWhite,
    errorContainer = SignalRedContainer,
    onErrorContainer = SignalRed
)

private val MissionShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MissionTheme(
    isHindi: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MissionColorScheme,
        typography = buildMissionTypography(isHindi),
        shapes = MissionShapes,
        content = content
    )
}

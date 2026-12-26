package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PlayVerseDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = OnNeonGreen,
    primaryContainer = NeonGreenTint,
    onPrimaryContainer = NeonGreen,
    secondary = CyberEmerald,
    onSecondary = OnNeonGreen,
    secondaryContainer = EmeraldDim,
    onSecondaryContainer = CyberEmerald,
    tertiary = SteamCyan,
    onTertiary = OnSteamCyan,
    tertiaryContainer = SteamDeepBlue,
    onTertiaryContainer = SteamCyan,
    background = VoidBlack,
    onBackground = PureOffWhite,
    surface = DeepObsidian,
    onSurface = PureOffWhite,
    surfaceVariant = ElevatedCharcoal,
    onSurfaceVariant = MutedSlateGreen,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = DeepObsidian,
    surfaceContainer = ElevatedCharcoal,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceHighest,
    outline = SubtleOutline,
    outlineVariant = StrongOutline,
    error = ErrorCrimson,
    onError = VoidBlack,
    errorContainer = ErrorCrimsonBg,
    onErrorContainer = ErrorCrimson
)

val PlayVerseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun PlayVerseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PlayVerseDarkColorScheme,
        typography = PlayVerseTypography,
        shapes = PlayVerseShapes,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VidPulseDarkColorScheme = darkColorScheme(
    primary = ElectricCoral,
    onPrimary = Color.White,
    primaryContainer = CoralContainer,
    onPrimaryContainer = OnCoralContainer,
    secondary = NeonCyan,
    onSecondary = Color(0xFF001F29),
    secondaryContainer = CyanContainer,
    onSecondaryContainer = OnCyanContainer,
    tertiary = WarmAmber,
    onTertiary = Color(0xFF2B1B00),
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = MidnightSurface,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedCardSurface,
    onSurfaceVariant = SoftSlate,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = ElevatedCardSurface,
    surfaceContainerHigh = HighSurface,
    outline = SubtleBorder,
    outlineVariant = Color(0xFF222A42),
    error = ErrorRed,
    onError = Color(0xFF3B080C),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFDAD9)
)

private val VidPulseLightColorScheme = lightColorScheme(
    primary = ElectricCoralDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = Color(0xFF3E001A),
    secondary = Color(0xFF006780),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB8EAFF),
    onSecondaryContainer = Color(0xFF001F28),
    tertiary = Color(0xFF8C5A00),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = InkDark,
    surface = LightSurface,
    onSurface = InkDark,
    surfaceVariant = LightCardSurface,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFD0D6E8)
)

val VidPulseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VidPulseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VidPulseDarkColorScheme else VidPulseLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = VidPulseShapes,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixElevated = androidx.compose.ui.graphics.Color(0xFF1F2D4B)

private val NovaDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = CyanMuted,
    onPrimaryContainer = CyanGlow,
    secondary = QuantumViolet,
    onSecondary = TextPrimary,
    secondaryContainer = VioletMuted,
    onSecondaryContainer = VioletGlow,
    tertiary = NovaMint,
    onTertiary = ObsidianVoid,
    tertiaryContainer = MintMuted,
    onTertiaryContainer = NovaMint,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = ColorMixElevated,
    outline = HairlineBorder,
    outlineVariant = HairlineCyan,
    error = CrimsonPulse,
    onError = ObsidianVoid,
    errorContainer = CrimsonMuted,
    onErrorContainer = CrimsonPulse
)

private val NovaLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightSurface,
    secondary = LightSecondary,
    onSecondary = LightSurface,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightCard,
    onSurfaceVariant = TextSecondary
)

val NovaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NovaPyqTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NovaDarkColorScheme else NovaLightColorScheme,
        typography = NovaTypography,
        shapes = NovaShapes,
        content = content
    )
}

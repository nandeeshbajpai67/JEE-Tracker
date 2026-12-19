package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val OrbitDarkColorScheme = darkColorScheme(
    primary = OrbitPrimary,
    onPrimary = Color(0xFF071124),
    primaryContainer = Color(0xFF1A2948),
    onPrimaryContainer = OrbitPrimary,
    secondary = PhysicsCyan,
    onSecondary = Color(0xFF051C22),
    secondaryContainer = Color(0xFF112C35),
    onSecondaryContainer = PhysicsCyan,
    tertiary = MathsLavender,
    onTertiary = Color(0xFF1D1030),
    tertiaryContainer = Color(0xFF2B1D42),
    onTertiaryContainer = MathsLavender,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianElevated,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF161C2B),
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderStrong,
    outlineVariant = GlassBorder,
    error = OverdueCoral,
    onError = Color(0xFF2B0E0B)
)

val OrbitShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun OrbitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OrbitDarkColorScheme,
        typography = OrbitTypography,
        shapes = OrbitShapes,
        content = content
    )
}

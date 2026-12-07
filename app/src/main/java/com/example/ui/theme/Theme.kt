package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SurakshaGreen,
    onPrimary = PureWhite,
    primaryContainer = SurakshaGreenSoft,
    onPrimaryContainer = SurakshaGreenDark,
    secondary = SurakshaOrange,
    onSecondary = PureWhite,
    secondaryContainer = SurakshaOrangeSoft,
    onSecondaryContainer = SurakshaOrangeDark,
    tertiary = SurakshaOrange,
    onTertiary = PureWhite,
    background = SoftCanvas,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = SurakshaGreenBorder,
    outlineVariant = SurakshaOrangeBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = SurakshaGreen,
    onPrimary = PureWhite,
    primaryContainer = SurakshaGreenDark,
    onPrimaryContainer = PureWhite,
    secondary = SurakshaOrange,
    onSecondary = PureWhite,
    secondaryContainer = SurakshaOrangeDark,
    onSecondaryContainer = PureWhite,
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = SurakshaGreenDark,
    outlineVariant = SurakshaOrangeDark
)

val WalkSurakshaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WalkSurakshaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WalkSurakshaTypography,
        shapes = WalkSurakshaShapes,
        content = content
    )
}

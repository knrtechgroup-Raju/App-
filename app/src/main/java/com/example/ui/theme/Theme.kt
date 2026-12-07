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
    primary = RefBlue,
    onPrimary = PureWhite,
    primaryContainer = RefBlueSoft,
    onPrimaryContainer = RefBlueDark,
    secondary = RefGreen,
    onSecondary = PureWhite,
    secondaryContainer = RefGreenSoft,
    onSecondaryContainer = RefGreenDark,
    tertiary = RefOrange,
    onTertiary = PureWhite,
    tertiaryContainer = RefGoldCardBg,
    onTertiaryContainer = InkPrimary,
    background = RefCanvasBg,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = RefGoldCardBg,
    onSurfaceVariant = InkSecondary,
    outline = RefBlueBorder,
    outlineVariant = RefGoldBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = StepWinGreen,
    onPrimary = PureWhite,
    primaryContainer = StepWinGreenDark,
    onPrimaryContainer = PureWhite,
    secondary = StepWinGreenLight,
    onSecondary = PureWhite,
    secondaryContainer = StepWinGreenDark,
    onSecondaryContainer = PureWhite,
    tertiary = StepWinOrange,
    onTertiary = PureWhite,
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = StepWinGreen,
    outlineVariant = StepWinOrangeDark
)

val WalkSurakshaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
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

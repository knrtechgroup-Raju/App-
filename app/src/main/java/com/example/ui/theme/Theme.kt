package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class WalkSurakshaPalette(
    val isDark: Boolean,
    val heroTop: Color,
    val heroMid: Color,
    val heroBottom: Color,
    val limeAccent: Color,
    val limeBright: Color,
    val limeInk: Color,
    val limeSoft: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val cardMuted: Color,
    val cardBorder: Color,
    val canvasBg: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val goldAccent: Color,
    val goldSoft: Color,
    val goldBorder: Color,
    val goldInk: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val navBarSurface: Color
)

private val LightWalkPalette = WalkSurakshaPalette(
    isDark = false,
    heroTop = ForestGreenHeroTop,
    heroMid = ForestGreenPrimary,
    heroBottom = ForestGreenHeroBottom,
    limeAccent = LimeAccent,
    limeBright = LimeBright,
    limeInk = LimeDeepInk,
    limeSoft = LimeSoft,
    cardSurface = PureWhite,
    cardElevated = PureWhite,
    cardMuted = SurfaceMuted,
    cardBorder = ForestGreenBorder,
    canvasBg = RefCanvasBg,
    inkPrimary = InkPrimary,
    inkSecondary = InkSecondary,
    goldAccent = RefGold,
    goldSoft = RefGoldCardBg,
    goldBorder = RefGoldBorder,
    goldInk = RefGoldInk,
    emerald = EmeraldProgress,
    emeraldSoft = ForestGreenSoft,
    navBarSurface = PureWhite
)

private val DarkWalkPalette = WalkSurakshaPalette(
    isDark = true,
    heroTop = Color(0xFF0A4226),
    heroMid = Color(0xFF07311C),
    heroBottom = Color(0xFF041F12),
    limeAccent = LimeAccent,
    limeBright = LimeBright,
    limeInk = Color(0xFF072411),
    limeSoft = Color(0xFF1F3C15),
    cardSurface = DarkSurface,
    cardElevated = DarkSurfaceElevated,
    cardMuted = Color(0xFF12291C),
    cardBorder = DarkSurfaceBorder,
    canvasBg = DarkCanvas,
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    goldAccent = RefGold,
    goldSoft = Color(0xFF2B210B),
    goldBorder = Color(0xFF5A4212),
    goldInk = Color(0xFFFDE68A),
    emerald = Color(0xFF4ADE80),
    emeraldSoft = Color(0xFF113521),
    navBarSurface = DarkSurface
)

val LocalWalkColors = staticCompositionLocalOf { LightWalkPalette }

object WalkTheme {
    val colors: WalkSurakshaPalette
        @Composable
        get() = LocalWalkColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = PureWhite,
    primaryContainer = ForestGreenSoft,
    onPrimaryContainer = ForestGreenDeep,
    secondary = LimeBright,
    onSecondary = LimeDeepInk,
    secondaryContainer = LimeSoft,
    onSecondaryContainer = ForestGreenDeep,
    tertiary = RefGold,
    onTertiary = InkPrimary,
    tertiaryContainer = RefGoldCardBg,
    onTertiaryContainer = RefGoldInk,
    background = RefCanvasBg,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = ForestGreenBorder,
    outlineVariant = RefGoldBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = LimeBright,
    onPrimary = LimeDeepInk,
    primaryContainer = ForestGreenPrimary,
    onPrimaryContainer = DarkInkPrimary,
    secondary = LimeAccent,
    onSecondary = LimeDeepInk,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = DarkInkPrimary,
    tertiary = RefGold,
    onTertiary = InkPrimary,
    tertiaryContainer = Color(0xFF2B210B),
    onTertiaryContainer = Color(0xFFFDE68A),
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkSurfaceBorder,
    outlineVariant = Color(0xFF2A5840)
)

val WalkSurakshaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WalkSurakshaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    teluguPrimary: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val palette = if (darkTheme) DarkWalkPalette else LightWalkPalette
    val typography = if (teluguPrimary) {
        buildWalkSurakshaTypography(teluguPrimary = true)
    } else {
        WalkSurakshaTypography
    }

    CompositionLocalProvider(LocalWalkColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = WalkSurakshaShapes,
            content = content
        )
    }
}

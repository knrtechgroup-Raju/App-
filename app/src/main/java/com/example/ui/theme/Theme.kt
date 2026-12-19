package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AppDestination

/**
 * Locked Global Dark Green Gradient Background (#0A3D2A top -> #0F5C3F bottom).
 * Used on every screen in WalkSuraksha so existing and future screens share one visual foundation.
 */
val WalkSurakshaBackgroundBrush: Brush = Brush.verticalGradient(
    colors = listOf(WalkBgTop, WalkBgBottom)
)

fun Modifier.walkSurakshaBackground(): Modifier =
    this.background(brush = WalkSurakshaBackgroundBrush)

@Composable
fun WalkSurakshaScreenBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .walkSurakshaBackground(),
        content = content
    )
}

@Immutable
data class WalkGlobalNavCallbacks(
    val onNavigate: (AppDestination) -> Unit = {},
    val onOpenDrawer: () -> Unit = {},
    val onOpenNotifications: () -> Unit = { onNavigate(AppDestination.Settings) }
)

val LocalWalkGlobalNav = staticCompositionLocalOf { WalkGlobalNavCallbacks() }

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
    val headingOnDark: Color,
    val subTextOnDark: Color,
    val goldAccent: Color,
    val goldSoft: Color,
    val goldBorder: Color,
    val goldInk: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val navBarSurface: Color,
    val navInactiveGrey: Color
)

private val UnifiedWalkPalette = WalkSurakshaPalette(
    isDark = false,
    heroTop = WalkBgTop,
    heroMid = WalkBgMid,
    heroBottom = WalkBgBottom,
    limeAccent = LimeAccent,
    limeBright = WalkLimeGreen,
    limeInk = WalkDarkGreenText,
    limeSoft = LimeSoft,
    cardSurface = PureWhite,
    cardElevated = PureWhite,
    cardMuted = SurfaceMuted,
    cardBorder = ForestGreenBorder,
    canvasBg = WalkBgTop,
    inkPrimary = WalkCardInk,
    inkSecondary = InkSecondary,
    headingOnDark = WalkHeadingWhite,
    subTextOnDark = WalkSubLightGreen,
    goldAccent = WalkGoldCoin,
    goldSoft = RefGoldCardBg,
    goldBorder = RefGoldBorder,
    goldInk = RefGoldInk,
    emerald = EmeraldProgress,
    emeraldSoft = ForestGreenSoft,
    navBarSurface = PureWhite,
    navInactiveGrey = WalkNavInactiveGrey
)

val LocalWalkColors = staticCompositionLocalOf { UnifiedWalkPalette }

object WalkTheme {
    val colors: WalkSurakshaPalette
        @Composable
        get() = LocalWalkColors.current
}

private val UnifiedColorScheme = lightColorScheme(
    primary = WalkLimeGreen,
    onPrimary = WalkDarkGreenText,
    primaryContainer = ForestGreenSoft,
    onPrimaryContainer = WalkDarkGreenText,
    secondary = WalkLimeGreen,
    onSecondary = WalkDarkGreenText,
    secondaryContainer = LimeSoft,
    onSecondaryContainer = WalkDarkGreenText,
    tertiary = WalkGoldCoin,
    onTertiary = WalkCardInk,
    tertiaryContainer = RefGoldCardBg,
    onTertiaryContainer = RefGoldInk,
    background = WalkBgTop,
    onBackground = PureWhite,
    surface = PureWhite,
    onSurface = WalkCardInk,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = ForestGreenBorder,
    outlineVariant = RefGoldBorder
)

private val UnifiedDarkColorScheme = darkColorScheme(
    primary = WalkLimeGreen,
    onPrimary = WalkDarkGreenText,
    primaryContainer = ForestGreenSoft,
    onPrimaryContainer = WalkDarkGreenText,
    secondary = WalkLimeGreen,
    onSecondary = WalkDarkGreenText,
    secondaryContainer = LimeSoft,
    onSecondaryContainer = WalkDarkGreenText,
    tertiary = WalkGoldCoin,
    onTertiary = WalkCardInk,
    tertiaryContainer = RefGoldCardBg,
    onTertiaryContainer = RefGoldInk,
    background = WalkBgTop,
    onBackground = PureWhite,
    surface = PureWhite,
    onSurface = WalkCardInk,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = ForestGreenBorder,
    outlineVariant = RefGoldBorder
)

val WalkSurakshaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WalkGlobalCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    border: BorderStroke? = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = PureWhite,
        shadowElevation = 5.dp,
        border = border,
        content = content
    )
}

@Composable
fun WalkGlobalPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = WalkLimeGreen,
            contentColor = WalkDarkGreenText,
            disabledContainerColor = WalkLimeGreen.copy(alpha = 0.45f),
            disabledContentColor = WalkDarkGreenText.copy(alpha = 0.6f)
        ),
        contentPadding = contentPadding,
        modifier = modifier.heightIn(min = 48.dp),
        content = content
    )
}

@Composable
fun WalkGlobalSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDarkBackground: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val tint = if (onDarkBackground) PureWhite else WalkDarkGreenText
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.2.dp, if (onDarkBackground) PureWhite.copy(alpha = 0.85f) else WalkBgBottom),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = tint
        ),
        contentPadding = contentPadding,
        modifier = modifier.heightIn(min = 48.dp),
        content = content
    )
}

@Composable
fun WalkSurakshaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    teluguPrimary: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) UnifiedDarkColorScheme else UnifiedColorScheme
    val typography = if (teluguPrimary) {
        buildWalkSurakshaTypography(teluguPrimary = true)
    } else {
        WalkSurakshaTypography
    }

    CompositionLocalProvider(LocalWalkColors provides UnifiedWalkPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = WalkSurakshaShapes,
            content = content
        )
    }
}

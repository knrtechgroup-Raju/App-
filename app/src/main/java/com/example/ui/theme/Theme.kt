package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.WaterDrop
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AppDestination

/**
 * Locked Global 135-Degree Dark Green Gradient Brush:
 * #0A3D2A (top-left) -> #0C4D35 (mid) -> #0F5C3F (bottom-right)
 */
val WalkSurakshaBackgroundBrush: Brush = Brush.linearGradient(
    colorStops = arrayOf(
        0.0f to WalkBgTop,
        0.52f to WalkBgMid,
        1.0f to WalkBgBottom
    ),
    start = Offset.Zero,
    end = Offset(1100f, 1900f)
)

/**
 * Locked Premium Gold Gradient for Coins, Premium Upgrade & Reward Buttons (#D4AF37).
 */
val WalkPremiumGoldBrush: Brush = Brush.horizontalGradient(
    colors = listOf(WalkGoldLight, WalkGoldCoin, WalkGoldDark)
)

/**
 * Locked Dark Green Card Gradient for Safety & Coins highlight cards.
 */
val WalkSafetyCardBrush: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF003B36), Color(0xFF005248), Color(0xFF006B58))
)

/**
 * Single consistent line/rounded icon registry used across WalkSuraksha.
 */
object WalkPremiumIcons {
    val Walk: ImageVector = Icons.AutoMirrored.Rounded.DirectionsWalk
    val Health: ImageVector = Icons.Rounded.FavoriteBorder
    val SafetyShield: ImageVector = Icons.Outlined.Shield
    val Ai: ImageVector = Icons.Rounded.AutoAwesome
    val Location: ImageVector = Icons.Rounded.LocationOn
    val Water: ImageVector = Icons.Rounded.WaterDrop
    val Sleep: ImageVector = Icons.Rounded.Bedtime
    val Progress: ImageVector = Icons.AutoMirrored.Rounded.TrendingUp
    val Trophy: ImageVector = Icons.Rounded.EmojiEvents
    val Bell: ImageVector = Icons.Outlined.Notifications
    val Settings: ImageVector = Icons.Outlined.Settings
}

fun Modifier.walkSurakshaBackground(): Modifier =
    this.drawBehind {
        // Exact 135-degree diagonal dark emerald gradient scaled to container dimensions
        drawRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to WalkBgTop,
                    0.50f to WalkBgMid,
                    1.0f to WalkBgBottom
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
        // Subtle luminous golden silk aura (top-right behind bell & hero)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    WalkGoldCoin.copy(alpha = 0.14f),
                    WalkBgBottom.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.width * 0.65f
            ),
            center = Offset(size.width * 0.85f, size.height * 0.08f),
            radius = size.width * 0.65f
        )
        // Subtle warm champagne glow (mid-left / coins accent warmth)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    WalkGoldCoin.copy(alpha = 0.09f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.10f, size.height * 0.34f),
                radius = size.width * 0.56f
            ),
            center = Offset(size.width * 0.10f, size.height * 0.34f),
            radius = size.width * 0.56f
        )
        // Deep jade-emerald lower glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    WalkBgBottom.copy(alpha = 0.32f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.90f),
                radius = size.width * 0.78f
            ),
            center = Offset(size.width * 0.5f, size.height * 0.90f),
            radius = size.width * 0.78f
        )
    }

/**
 * Root locked container applied to all existing and future WalkSuraksha screens:
 * 135° dark green gradient (#0A3D2A -> #0F5C3F) + subtle botanical leaf glow.
 */
@Composable
fun WalkSurakshaScreenBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .walkSurakshaBackground()
    ) {
        // Subtle decorative botanical leaves at screen edges for premium depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val topRightLeaf = Path().apply {
                moveTo(w * 1.03f, h * 0.02f)
                cubicTo(w * 0.80f, h * 0.01f, w * 0.74f, h * 0.12f, w * 0.84f, h * 0.18f)
                cubicTo(w * 0.95f, h * 0.14f, w * 1.03f, h * 0.08f, w * 1.03f, h * 0.02f)
                close()
            }
            drawPath(
                path = topRightLeaf,
                brush = Brush.linearGradient(
                    colors = listOf(
                        WalkGoldCoin.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    start = Offset(w * 0.78f, h * 0.14f),
                    end = Offset(w, 0f)
                )
            )
            drawPath(
                path = topRightLeaf,
                color = WalkGoldCoin.copy(alpha = 0.14f),
                style = Stroke(width = 1.1.dp.toPx())
            )

            // Delicate luminous golden silk wave matching the reference header glow
            val silkWave = Path().apply {
                moveTo(-w * 0.05f, h * 0.13f)
                cubicTo(w * 0.25f, h * 0.06f, w * 0.55f, h * 0.16f, w * 1.05f, h * 0.08f)
            }
            drawPath(
                path = silkWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        WalkGoldCoin.copy(alpha = 0.20f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 1.2.dp.toPx())
            )

            val bottomLeftLeaf = Path().apply {
                moveTo(-w * 0.04f, h * 0.86f)
                cubicTo(w * 0.16f, h * 0.80f, w * 0.24f, h * 0.90f, w * 0.14f, h * 0.98f)
                cubicTo(w * 0.04f, h * 0.96f, -w * 0.04f, h * 0.91f, -w * 0.04f, h * 0.86f)
                close()
            }
            drawPath(
                path = bottomLeftLeaf,
                brush = Brush.linearGradient(
                    colors = listOf(
                        WalkLimeGreen.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    start = Offset(0f, h * 0.96f),
                    end = Offset(w * 0.2f, h * 0.84f)
                )
            )
        }
        content()
    }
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
    limeInk = PureWhite,
    limeSoft = LimeSoft,
    cardSurface = WalkCardWhite,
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
    navBarSurface = WalkGlassWhiteNav,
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
    onTertiary = WalkDarkGreenText,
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
    onTertiary = WalkDarkGreenText,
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
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Standard White Card: #FFFFFF, Rounded 20dp, soft shadow.
 */
@Composable
fun WalkGlobalCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    border: BorderStroke? = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.72f)),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = WalkCardWhite,
        shadowElevation = 6.dp,
        border = border,
        content = content
    )
}

/**
 * Dark Green Card for Safety Status, Coins Summary & Featured Highlights.
 */
@Composable
fun WalkSafetyCoinsCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    goldAccentBorder: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 8.dp,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (goldAccentBorder) WalkGoldCoin.copy(alpha = 0.65f) else WalkLimeGreen.copy(alpha = 0.45f)
        )
    ) {
        Box(
            modifier = Modifier.background(WalkSafetyCardBrush),
            content = content
        )
    }
}

/**
 * AI Insight Card with soft luminous lime/emerald glow & crisp surface.
 */
@Composable
fun WalkAiInsightCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier.shadow(
            elevation = 8.dp,
            shape = shape,
            spotColor = WalkLimeGreen.copy(alpha = 0.42f),
            ambientColor = WalkLimeGreen.copy(alpha = 0.25f)
        ),
        shape = shape,
        color = Color(0xFFF6FBF7),
        border = BorderStroke(1.2.dp, WalkLimeGreen.copy(alpha = 0.6f)),
        content = content
    )
}

/**
 * Locked Primary Button: Lime #A8E063, dark green #0A3D2A text,
 * rounded 16dp, height 52dp, soft lime glow shadow.
 */
@Composable
fun WalkGlobalPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = WalkLimeGreen,
            contentColor = PureWhite,
            disabledContainerColor = WalkLimeGreen.copy(alpha = 0.45f),
            disabledContentColor = PureWhite.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 52.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                spotColor = WalkLimeGreen.copy(alpha = 0.55f),
                ambientColor = WalkLimeGreen.copy(alpha = 0.3f)
            ),
        content = content
    )
}

/**
 * Locked Secondary Button: Crisp White #FFFFFF fill, dark green #0A3D2A text, rounded 16dp, height 52dp.
 */
@Composable
fun WalkGlobalSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDarkBackground: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = if (!onDarkBackground) BorderStroke(1.dp, ForestGreenBorder) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = PureWhite,
            contentColor = WalkDarkGreenText
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
        contentPadding = contentPadding,
        modifier = modifier.heightIn(min = 52.dp),
        content = content
    )
}

/**
 * Locked Outline Button: Transparent fill, Lime #A8E063 border, Lime text, rounded 16dp, height 52dp.
 */
@Composable
fun WalkGlobalOutlineButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.4.dp, WalkLimeGreen),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = WalkLimeGreen
        ),
        contentPadding = contentPadding,
        modifier = modifier.heightIn(min = 52.dp),
        content = content
    )
}

/**
 * Semantic Button Tones so every WalkSuraksha feature uses a distinct, attractive, related color.
 */
enum class WalkButtonTone(
    val startColor: Color,
    val endColor: Color,
    val solidColor: Color,
    val contentColor: Color,
    val glowColor: Color
) {
    WALK(BtnWalkStart, BtnWalkEnd, WalkLimeGreen, PureWhite, BtnWalkEnd),
    WATER(BtnWaterStart, BtnWaterEnd, BtnWaterSolid, PureWhite, BtnWaterStart),
    SLEEP(BtnSleepStart, BtnSleepEnd, BtnSleepSolid, PureWhite, BtnSleepStart),
    HEALTH(BtnHealthStart, BtnHealthEnd, BtnHealthSolid, PureWhite, BtnHealthStart),
    ENERGY(BtnEnergyStart, BtnEnergyEnd, BtnEnergySolid, PureWhite, BtnEnergyStart),
    SAFETY(BtnSafetyStart, BtnSafetyEnd, BtnSafetySolid, PureWhite, BtnSafetyStart),
    INSURANCE(BtnInsuranceStart, BtnInsuranceEnd, BtnInsuranceSolid, PureWhite, BtnInsuranceStart),
    GOLD(BtnGoldStart, BtnGoldEnd, BtnGoldSolid, BtnGoldInk, WalkGoldCoin),
    WHATSAPP(BtnWhatsAppStart, BtnWhatsAppEnd, BtnWhatsAppSolid, PureWhite, BtnWhatsAppStart),
    AI(BtnAiStart, BtnAiEnd, BtnAiSolid, PureWhite, WalkGoldCoin),
    SOS(BtnSosStart, BtnSosEnd, BtnSosSolid, PureWhite, BtnSosEnd);

    val brush: Brush
        get() = Brush.horizontalGradient(listOf(startColor, endColor))
}

/**
 * Attractive Semantic Gradient Button with soft color-matched glow shadow.
 */
@Composable
fun WalkSemanticGradientButton(
    onClick: () -> Unit,
    tone: WalkButtonTone,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp,
    height: Dp = 52.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = Color.Transparent,
        shadowElevation = if (enabled) 6.dp else 0.dp,
        modifier = modifier
            .heightIn(min = height)
            .shadow(
                elevation = if (enabled) 7.dp else 0.dp,
                shape = shape,
                spotColor = tone.glowColor.copy(alpha = 0.45f),
                ambientColor = tone.glowColor.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(
                brush = if (enabled) tone.brush
                else Brush.horizontalGradient(
                    listOf(tone.startColor.copy(alpha = 0.45f), tone.endColor.copy(alpha = 0.45f))
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides tone.contentColor
        ) {
            Row(
                modifier = Modifier.padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

/**
 * Locked Premium Gold Gradient Button for Coins, Rewards & Upgrade actions (#D4AF37).
 */
@Composable
fun WalkGlobalPremiumGoldButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    WalkSemanticGradientButton(
        onClick = onClick,
        tone = WalkButtonTone.GOLD,
        modifier = modifier,
        enabled = enabled,
        contentPadding = contentPadding,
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

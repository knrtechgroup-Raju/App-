package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.LocalWalkGlobalNav
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkBgTop
import com.example.ui.theme.WalkGoldCoin
import com.example.ui.theme.WalkLimeGreen
import com.example.ui.theme.WalkPremiumIcons
import com.example.ui.theme.WalkSubLightGreen
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText

/**
 * Official Locked WalkSuraksha Brand Mark:
 * Shield + Footprint + Fresh Sprouting Leaf with subtle lime aura glow.
 */
@Composable
fun WalkSurakshaShieldFootprintLeafLogo(
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.app_logo),
        contentDescription = "WalkSuraksha Logo",
        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        modifier = modifier
    )
}

/**
 * Alias kept compatible across all existing screens — renders the locked
 * Shield + Footprint + Leaf emblem everywhere in WalkSuraksha.
 */
@Composable
fun WalkingManWithLeavesLogo(
    modifier: Modifier = Modifier
) {
    WalkSurakshaShieldFootprintLeafLogo(modifier = modifier)
}

/**
 * Brand Wordmark: "Walk" (White, Poppins Bold) + "Suraksha" (Lime #A8E063, Poppins Bold)
 * with Telugu tagline "వాక్ సురక్ష" below.
 */
@Composable
fun WalkSurakshaBrandWordmark(
    subtitle: String = "వాక్ సురక్ష",
    fontSizeSp: Float = 17f,
    centered: Boolean = false
) {
    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Walk")
                }
                withStyle(
                    SpanStyle(
                        color = WalkGoldCoin,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Suraksha")
                }
            },
            fontSize = fontSizeSp.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = bilingualText(subtitle),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NotoSansTeluguFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            ),
            color = WalkSubLightGreen,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
    }
}

/**
 * Top Brand Header with Shield+Footprint+Leaf logo, Walk(white)/Suraksha(lime),
 * and Telugu tagline below.
 */
@Composable
fun WalkSurakshaBrandTopHeader(
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    if (compact) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite.copy(alpha = 0.09f),
            border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.35f)),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalkSurakshaShieldFootprintLeafLogo(modifier = Modifier.size(40.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    WalkSurakshaBrandWordmark(
                        subtitle = "నడవండి • ఆరోగ్యంగా ఉండండి • బహుమతులు పొందండి",
                        fontSizeSp = 17f
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WalkSurakshaShieldFootprintLeafLogo(modifier = Modifier.size(86.dp))
            WalkSurakshaBrandWordmark(
                subtitle = "వాక్ సురక్ష • నడవండి • సురక్షితంగా ఉండండి",
                fontSizeSp = 28f,
                centered = true
            )
            Text(
                text = "Walk • Stay Safe • Earn Rewards",
                style = MaterialTheme.typography.labelSmall,
                color = WalkSubLightGreen,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Unified Dark Forest Green Top Header used across all WalkSuraksha screens:
 * Left: Optional Back + WalkSuraksha Shield-Footprint-Leaf Logo + Screen Title / Telugu Subtitle
 * Right: Optional Coins Pill (#D4AF37 Gold) + Gold Bell Icon + Profile Avatar
 */
@Composable
fun WalkForestTopBar(
    title: String,
    subtitle: String = "",
    onBack: () -> Unit,
    onOpenDrawer: (() -> Unit)? = null,
    coins: Int? = null,
    modifier: Modifier = Modifier,
    titleTestTag: String? = null,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    bottomContent: (@Composable () -> Unit)? = null
) {
    val walkPalette = WalkTheme.colors
    val globalNav = LocalWalkGlobalNav.current
    val logoAction = onOpenDrawer ?: globalNav.onOpenDrawer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = logoAction),
                    contentAlignment = Alignment.Center
                ) {
                    WalkSurakshaShieldFootprintLeafLogo(modifier = Modifier.size(38.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (titleTestTag != null) Modifier.testTag(titleTestTag) else Modifier
                    )
                    Text(
                        text = bilingualText(subtitle.ifBlank { "వాక్ సురక్ష • ఆరోగ్యం & రక్షణ" }),
                        style = MaterialTheme.typography.labelSmall,
                        color = WalkSubLightGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (coins != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, WalkGoldCoin.copy(alpha = 0.78f)),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(WalkGoldCoin),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "₹",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep
                                )
                            }
                            Text(
                                text = "$coins",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = PureWhite
                            )
                        }
                    }
                }

                if (trailingActions != null) {
                    trailingActions()
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        IconButton(onClick = globalNav.onOpenNotifications) {
                            Icon(
                                imageVector = WalkPremiumIcons.Bell,
                                contentDescription = "Notifications",
                                tint = WalkGoldCoin,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-10).dp, y = 11.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LimeBright)
                                .border(1.dp, WalkBgTop, CircleShape)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clickable { globalNav.onNavigate(AppDestination.Account) },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                        contentDescription = "Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.8.dp, walkPalette.goldAccent, CircleShape)
                    )
                }
            }
        }

        if (bottomContent != null) {
            bottomContent()
        }
    }
}

@Composable
fun WalkSurakshaUnifiedBrandTopHeader(
    subtitle: String = "వాక్ సురక్ష • ఆరోగ్యం & రక్షణ",
    hasAlerts: Boolean = true,
    onLogoOrMenuClick: () -> Unit,
    onBack: (() -> Unit)? = null,
    onBellClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (onBack != null) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onLogoOrMenuClick)
                    .padding(end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WalkSurakshaShieldFootprintLeafLogo(modifier = Modifier.size(40.dp))
                WalkSurakshaBrandWordmark(subtitle = subtitle, fontSizeSp = 18f)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconButton(onClick = onBellClick) {
                    Icon(
                        imageVector = WalkPremiumIcons.Bell,
                        contentDescription = "Notifications",
                        tint = WalkGoldCoin,
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (hasAlerts) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 11.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .border(1.2.dp, WalkBgTop, CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(2.dp, WalkGoldCoin, CircleShape)
                )
            }
        }
    }
}

/**
 * Locked Primary Lime CTA Button (#A8E063, Rounded 16dp, Height 52dp, soft lime glow shadow).
 */
@Composable
fun LimeGradientPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagName: String? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val baseModifier = if (testTagName != null) modifier.testTag(testTagName) else modifier
    Surface(
        shape = shape,
        shadowElevation = if (enabled) 6.dp else 0.dp,
        modifier = baseModifier
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                spotColor = WalkLimeGreen.copy(alpha = 0.55f),
                ambientColor = WalkLimeGreen.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(
                brush = if (enabled) {
                    Brush.horizontalGradient(colors = listOf(LimeAccent, LimeBright))
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            LimeAccent.copy(alpha = 0.45f),
                            LimeBright.copy(alpha = 0.45f)
                        )
                    )
                }
            )
            .clickable(enabled = enabled, onClick = onClick),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = bilingualText(text),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = LimeDeepInk,
                maxLines = 1,
                softWrap = false
            )
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(6.dp))
                trailingContent()
            }
        }
    }
}

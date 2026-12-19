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
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Menu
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkBgTop
import com.example.ui.theme.WalkGoldCoin
import com.example.ui.theme.WalkSubLightGreen
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText

/**
 * Custom Canvas emblem: Dynamic walking man silhouette flanked by fresh green leaves,
 * matching the Walk & Suraksha - RevInsure brand header.
 */
@Composable
fun WalkingManWithLeavesLogo(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft lime aura glow behind walker
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LimeAccent.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.48f),
                radius = w * 0.52f
            ),
            center = Offset(w * 0.5f, h * 0.48f),
            radius = w * 0.52f
        )

        // Left curving green leaf
        val leftLeaf = Path().apply {
            moveTo(w * 0.34f, h * 0.72f)
            cubicTo(w * 0.08f, h * 0.64f, w * 0.05f, h * 0.38f, w * 0.24f, h * 0.26f)
            cubicTo(w * 0.36f, h * 0.36f, w * 0.38f, h * 0.56f, w * 0.34f, h * 0.72f)
            close()
        }
        drawPath(
            path = leftLeaf,
            brush = Brush.linearGradient(
                colors = listOf(LimeAccent, LimeBright, EmeraldProgress),
                start = Offset(w * 0.1f, h * 0.3f),
                end = Offset(w * 0.36f, h * 0.72f)
            )
        )
        drawLine(
            color = ForestGreenDeep.copy(alpha = 0.55f),
            start = Offset(w * 0.32f, h * 0.68f),
            end = Offset(w * 0.21f, h * 0.34f),
            strokeWidth = (w * 0.028f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )

        // Right curving green leaf
        val rightLeaf = Path().apply {
            moveTo(w * 0.66f, h * 0.72f)
            cubicTo(w * 0.92f, h * 0.64f, w * 0.95f, h * 0.38f, w * 0.76f, h * 0.26f)
            cubicTo(w * 0.64f, h * 0.36f, w * 0.62f, h * 0.56f, w * 0.66f, h * 0.72f)
            close()
        }
        drawPath(
            path = rightLeaf,
            brush = Brush.linearGradient(
                colors = listOf(LimeAccent, LimeBright, EmeraldProgress),
                start = Offset(w * 0.9f, h * 0.3f),
                end = Offset(w * 0.64f, h * 0.72f)
            )
        )
        drawLine(
            color = ForestGreenDeep.copy(alpha = 0.55f),
            start = Offset(w * 0.68f, h * 0.68f),
            end = Offset(w * 0.79f, h * 0.34f),
            strokeWidth = (w * 0.028f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )

        // Small bright sprout leaf below
        val groundArc = Path().apply {
            moveTo(w * 0.22f, h * 0.86f)
            quadraticTo(w * 0.50f, h * 0.76f, w * 0.78f, h * 0.86f)
        }
        drawPath(
            path = groundArc,
            color = LimeAccent.copy(alpha = 0.85f),
            style = Stroke(width = (w * 0.045f).coerceAtLeast(2f), cap = StrokeCap.Round)
        )

        // Walking Man Silhouette (Head + Torso + Striding Arms & Legs)
        drawCircle(
            color = PureWhite,
            radius = w * 0.095f,
            center = Offset(w * 0.54f, h * 0.22f)
        )

        drawLine(
            color = PureWhite,
            start = Offset(w * 0.52f, h * 0.33f),
            end = Offset(w * 0.48f, h * 0.57f),
            strokeWidth = (w * 0.095f).coerceAtLeast(4f),
            cap = StrokeCap.Round
        )

        val forwardArm = Path().apply {
            moveTo(w * 0.52f, h * 0.36f)
            lineTo(w * 0.64f, h * 0.45f)
            lineTo(w * 0.70f, h * 0.39f)
        }
        drawPath(
            path = forwardArm,
            color = PureWhite,
            style = Stroke(
                width = (w * 0.065f).coerceAtLeast(3f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val backArm = Path().apply {
            moveTo(w * 0.51f, h * 0.36f)
            lineTo(w * 0.39f, h * 0.46f)
            lineTo(w * 0.34f, h * 0.53f)
        }
        drawPath(
            path = backArm,
            color = LimeAccent,
            style = Stroke(
                width = (w * 0.062f).coerceAtLeast(3f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val frontLeg = Path().apply {
            moveTo(w * 0.49f, h * 0.56f)
            lineTo(w * 0.61f, h * 0.68f)
            lineTo(w * 0.64f, h * 0.81f)
        }
        drawPath(
            path = frontLeg,
            color = PureWhite,
            style = Stroke(
                width = (w * 0.075f).coerceAtLeast(3.5f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val backLeg = Path().apply {
            moveTo(w * 0.48f, h * 0.56f)
            lineTo(w * 0.39f, h * 0.70f)
            lineTo(w * 0.32f, h * 0.80f)
        }
        drawPath(
            path = backLeg,
            color = LimeAccent,
            style = Stroke(
                width = (w * 0.072f).coerceAtLeast(3.5f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Top Brand Header with Walking Man + Leaves logo, "Walk & Suraksha RevInsure",
 * and tagline "Every Step. More Rewards. • Walk • Earn • Stay Healthy • Stay Protected".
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
                WalkingManWithLeavesLogo(modifier = Modifier.size(38.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Walk & Suraksha",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LimeAccent
                        ) {
                            Text(
                                text = "RevInsure",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = LimeDeepInk,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "Every Step. More Rewards.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LimeAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Walk • Earn • Stay Healthy • Stay Protected",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = PureWhite.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
            WalkingManWithLeavesLogo(modifier = Modifier.size(86.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Walk & Suraksha",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LimeAccent
                ) {
                    Text(
                        text = "RevInsure",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = LimeDeepInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "Every Step. More Rewards.",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = LimeAccent,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Walk • Earn • Stay Healthy • Stay Protected",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Unified Dark Forest Green Top Header (#0A3D2A -> #0F5C3F) used across all screens:
 * Left: WalkSuraksha Logo (+ Back button & screen Title / #C8E6C9 Subtitle)
 * Right: Optional Coins / Trailing Actions + Bell + Profile Avatar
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
                        .background(PureWhite.copy(alpha = 0.10f))
                        .clickable(onClick = logoAction),
                    contentAlignment = Alignment.Center
                ) {
                    WalkingManWithLeavesLogo(modifier = Modifier.size(32.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (titleTestTag != null) Modifier.testTag(titleTestTag) else Modifier
                    )
                    Text(
                        text = bilingualText(subtitle.ifBlank { "WalkSuraksha • ఆరోగ్యం & రక్షణ" }),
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
                        border = BorderStroke(1.dp, WalkGoldCoin.copy(alpha = 0.70f)),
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
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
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
                            .border(1.6.dp, walkPalette.limeBright.copy(alpha = 0.9f), CircleShape)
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
    subtitle: String = "నడవండి • ఆరోగ్యం • రక్షణ",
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
                WalkingManWithLeavesLogo(modifier = Modifier.size(38.dp))
                Column {
                    Text(
                        text = "WalkSuraksha",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PureWhite,
                        maxLines = 1
                    )
                    Text(
                        text = bilingualText(subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = WalkSubLightGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconButton(onClick = onBellClick) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = PureWhite,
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
                        .border(2.dp, LimeBright, CircleShape)
                )
            }
        }
    }
}

/**
 * Signature Lime Green gradient CTA Pill Button (#C6F16D -> #A8E063) with dark forest ink.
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
    val shape = RoundedCornerShape(50)
    val baseModifier = if (testTagName != null) modifier.testTag(testTagName) else modifier
    Surface(
        shape = shape,
        shadowElevation = if (enabled) 4.dp else 0.dp,
        modifier = baseModifier
            .height(52.dp)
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
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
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


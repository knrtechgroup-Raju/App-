package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeaderboardFilter
import com.example.data.LeaderboardParticipant
import com.example.data.LeaderboardPeriod
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.RefGold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

internal val GoldCrownColor = Color(0xFFFFC107)
internal val GoldBorderColor = Color(0xFFFFD54F)
internal val SilverCrownColor = Color(0xFFE2E8F0)
internal val SilverBorderColor = Color(0xFFCBD5E1)
internal val BronzeCrownColor = Color(0xFFD97706)
internal val BronzeBorderColor = Color(0xFFF59E0B)

internal data class RankedWalkerDisplay(
    val rank: Int,
    val participant: LeaderboardParticipant,
    val displaySteps: Int,
    val displayCoins: Int
)

@DrawableRes
internal fun leaderboardAvatarRes(avatarKey: String): Int = when (avatarKey) {
    "arjun", "ramesh" -> R.drawable.img_ramesh_avatar_1797412449484
    "priya" -> R.drawable.img_priya_avatar_1797412124877
    "rahul", "amit", "vikram", "suresh" -> R.drawable.img_aarav_adult_avatar_1797412450196
    else -> R.drawable.img_ananya_avatar_1797412450797
}

@Composable
fun LeaderboardTopBar(
    period: LeaderboardPeriod,
    lastSyncedLabel: String,
    onBack: () -> Unit,
    onBellClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Back Arrow + Leaderboard Title & Gold Trophy + Bell with Red/Orange dot
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = PureWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("leaderboard_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Leaderboard",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    ),
                    color = PureWhite,
                    modifier = Modifier.testTag("leaderboard_title")
                )
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Leaderboard Trophy",
                    tint = GoldCrownColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Surface(
                onClick = onBellClick,
                shape = CircleShape,
                color = Color(0xFF145038),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.28f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("leaderboard_bell_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Leaderboard notifications",
                        tint = PureWhite,
                        modifier = Modifier.size(21.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 10.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .border(1.dp, PureWhite, CircleShape)
                    )
                }
            }
        }

        // Row 2: WalkSuraksha logo left + Right Gold Badge "This Week - 14 Apr - 20 Apr" with Trophy
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF165B3F),
                    border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.7f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = stringResource(R.string.brand_title),
                            tint = LimeBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = PureWhite,
                        maxLines = 1
                    )
                    Text(
                        text = "Every Step. More Rewards.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = LimeAccent,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF104932),
                border = BorderStroke(1.2.dp, GoldBorderColor.copy(alpha = 0.75f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = GoldCrownColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = when (period) {
                                LeaderboardPeriod.WEEKLY -> "This Week"
                                LeaderboardPeriod.MONTHLY -> "This Month"
                                LeaderboardPeriod.ALL_TIME -> "All Time"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite,
                            maxLines = 1
                        )
                        Text(
                            text = period.badgeDateRange,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LimeAccent,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardPeriodTabsRow(
    selectedPeriod: LeaderboardPeriod,
    onSelectPeriod: (LeaderboardPeriod) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0D442F),
        border = BorderStroke(1.dp, Color(0xFF286C4F)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_period_tabs")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LeaderboardPeriod.entries.forEach { period ->
                val isSelected = period == selectedPeriod
                Surface(
                    onClick = { onSelectPeriod(period) },
                    shape = RoundedCornerShape(11.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("leaderboard_tab_${period.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(listOf(LimeAccent, LimeBright))
                                } else {
                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (period == LeaderboardPeriod.WEEKLY || isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (isSelected) ForestGreenDeep else PureWhite.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = period.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = if (isSelected) ForestGreenDeep else PureWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardFiltersRow(
    selectedFilter: LeaderboardFilter,
    onSelectFilter: (LeaderboardFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_filter_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LeaderboardFilter.entries.forEach { filter ->
            val isSelected = filter == selectedFilter
            val icon = when (filter) {
                LeaderboardFilter.GLOBAL -> Icons.Rounded.Public
                LeaderboardFilter.FRIENDS -> Icons.Rounded.Group
                LeaderboardFilter.FAMILY -> Icons.Rounded.Groups
            }
            Surface(
                onClick = { onSelectFilter(filter) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) PureWhite else Color(0xFF0E4932),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) PureWhite else Color(0xFF2E7557)
                ),
                shadowElevation = if (isSelected) 3.dp else 0.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("leaderboard_filter_${filter.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = filter.label,
                        tint = if (isSelected) ForestGreenDeep else PureWhite.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        color = if (isSelected) ForestGreenDeep else PureWhite
                    )
                }
            }
        }
    }
}

@Composable
internal fun TopThreePodiumSection(
    first: RankedWalkerDisplay?,
    second: RankedWalkerDisplay?,
    third: RankedWalkerDisplay?,
    formatter: NumberFormat,
    onParticipantClick: (RankedWalkerDisplay) -> Unit
) {
    val sparkleTransition = rememberInfiniteTransition(label = "podium_sparkles")
    val sparklePulse by sparkleTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_podium_card")
    ) {
        // Gold Sparkles & Laurels Canvas backdrop behind the 3 podium pillars
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            val w = size.width
            val h = size.height

            // Center Gold Aura Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldCrownColor.copy(alpha = 0.22f * sparklePulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.30f),
                    radius = w * 0.42f
                ),
                center = Offset(w * 0.5f, h * 0.30f),
                radius = w * 0.42f
            )

            // Left & Right Golden Laurel Arcs
            val laurelColor = Color(0xFFB4A446).copy(alpha = 0.42f)
            for (side in listOf(-1f, 1f)) {
                val centerX = if (side < 0f) w * 0.16f else w * 0.84f
                for (i in 0..6) {
                    val angle = if (side < 0f) (-0.9f + i * 0.22f) else (Math.PI.toFloat() + 0.9f - i * 0.22f)
                    val px = centerX + cos(angle) * (w * 0.10f)
                    val py = h * 0.48f + sin(angle) * (h * 0.24f)
                    drawCircle(
                        color = laurelColor,
                        radius = 4.5.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }

            // Sparkle Stars around Top 3
            val sparkles = listOf(
                Offset(w * 0.28f, h * 0.08f) to 5f,
                Offset(w * 0.50f, h * 0.03f) to 7f,
                Offset(w * 0.72f, h * 0.09f) to 5f,
                Offset(w * 0.36f, h * 0.19f) to 4f,
                Offset(w * 0.64f, h * 0.18f) to 4.5f,
                Offset(w * 0.14f, h * 0.22f) to 4f,
                Offset(w * 0.86f, h * 0.24f) to 4f
            )
            sparkles.forEachIndexed { idx, (pos, baseR) ->
                val alpha = if (idx % 2 == 0) sparklePulse else (1.4f - sparklePulse).coerceIn(0.3f, 1f)
                val r = baseR * 1.4f
                drawLine(
                    color = GoldBorderColor.copy(alpha = alpha),
                    start = Offset(pos.x - r, pos.y),
                    end = Offset(pos.x + r, pos.y),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = GoldBorderColor.copy(alpha = alpha),
                    start = Offset(pos.x, pos.y - r),
                    end = Offset(pos.x, pos.y + r),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // 3 Podium Columns: Left = #2 Silver, Center = #1 Tallest Gold, Right = #3 Bronze
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (second != null) {
                PodiumPillarCard(
                    item = second,
                    rankBadgeColor = Color(0xFF94A3B8),
                    crownColor = SilverCrownColor,
                    ringBorderColor = SilverBorderColor,
                    pillarBrush = Brush.verticalGradient(
                        listOf(Color(0xFF475569), Color(0xFF1E293B))
                    ),
                    avatarSize = 68.dp,
                    pillarHeight = 122.dp,
                    coinsTextColor = LimeAccent,
                    formatter = formatter,
                    onClick = { onParticipantClick(second) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(Modifier.weight(1f))
            }

            if (first != null) {
                PodiumPillarCard(
                    item = first,
                    rankBadgeColor = GoldCrownColor,
                    crownColor = GoldCrownColor,
                    ringBorderColor = GoldBorderColor,
                    pillarBrush = Brush.verticalGradient(
                        listOf(Color(0xFF2B6F29), Color(0xFF124624))
                    ),
                    avatarSize = 84.dp,
                    pillarHeight = 148.dp,
                    coinsTextColor = GoldBorderColor,
                    formatter = formatter,
                    onClick = { onParticipantClick(first) },
                    modifier = Modifier.weight(1.12f)
                )
            } else {
                Spacer(Modifier.weight(1.12f))
            }

            if (third != null) {
                PodiumPillarCard(
                    item = third,
                    rankBadgeColor = BronzeCrownColor,
                    crownColor = BronzeCrownColor,
                    ringBorderColor = BronzeBorderColor,
                    pillarBrush = Brush.verticalGradient(
                        listOf(Color(0xFF7C441E), Color(0xFF45210B))
                    ),
                    avatarSize = 66.dp,
                    pillarHeight = 114.dp,
                    coinsTextColor = LimeAccent,
                    formatter = formatter,
                    onClick = { onParticipantClick(third) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PodiumPillarCard(
    item: RankedWalkerDisplay,
    rankBadgeColor: Color,
    crownColor: Color,
    ringBorderColor: Color,
    pillarBrush: Brush,
    avatarSize: Dp,
    pillarHeight: Dp,
    coinsTextColor: Color,
    formatter: NumberFormat,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Crown Icon on top
        CrownCanvasBadge(
            color = crownColor,
            modifier = Modifier.size(width = 30.dp, height = 20.dp)
        )

        Spacer(Modifier.height(2.dp))

        // Circular Portrait + Overlapping Rank Circle
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier.height(avatarSize + 10.dp)
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(3.dp, ringBorderColor),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(avatarSize)
                    .align(Alignment.TopCenter)
            ) {
                Image(
                    painter = painterResource(id = leaderboardAvatarRes(item.participant.avatarKey)),
                    contentDescription = item.participant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Surface(
                shape = CircleShape,
                color = rankBadgeColor,
                border = BorderStroke(1.8.dp, PureWhite),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(26.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${item.rank}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (item.rank == 1) ForestGreenDeep else PureWhite
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Podium Pillar Card
        Surface(
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
            color = Color.Transparent,
            border = BorderStroke(1.2.dp, ringBorderColor.copy(alpha = 0.7f)),
            shadowElevation = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(pillarHeight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(pillarBrush)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = item.participant.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (item.rank == 1) 13.5.sp else 12.sp
                        ),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = PureWhite.copy(alpha = 0.8f),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = item.participant.city,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = PureWhite.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }

                    HorizontalDivider(
                        color = PureWhite.copy(alpha = 0.16f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = LimeAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${formatter.format(item.displaySteps)} Steps",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = PureWhite,
                            maxLines = 1
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GoldCoinDot(size = 13.dp)
                        Text(
                            text = "${formatter.format(item.displayCoins)} Coins",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = coinsTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrownCanvasBadge(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.25f)
            lineTo(w * 0.25f, h * 0.58f)
            lineTo(w * 0.50f, 0f)
            lineTo(w * 0.75f, h * 0.58f)
            lineTo(w, h * 0.25f)
            lineTo(w, h)
            close()
        }
        drawPath(path = path, color = color)
        drawPath(
            path = path,
            color = PureWhite.copy(alpha = 0.45f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
internal fun RankListWhiteCard(
    rows: List<RankedWalkerDisplay>,
    formatter: NumberFormat,
    onRowClick: (RankedWalkerDisplay) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFE4ECE7)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_rank_list_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            if (rows.isEmpty()) {
                Text(
                    text = "All circle members are already on the podium above!",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            } else {
                rows.forEachIndexed { idx, row ->
                    RankRowItem(
                        row = row,
                        formatter = formatter,
                        onClick = { onRowClick(row) }
                    )
                    if (idx < rows.lastIndex) {
                        HorizontalDivider(
                            color = Color(0xFFEDF2EF),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankRowItem(
    row: RankedWalkerDisplay,
    formatter: NumberFormat,
    onClick: () -> Unit
) {
    val isYou = row.participant.isYou
    val rowBgModifier = if (isYou) {
        Modifier.background(
            Brush.horizontalGradient(
                listOf(Color(0xFFE8FAAD), Color(0xFFBDF174), Color(0xFFDFF8B6))
            )
        )
    } else {
        Modifier.background(PureWhite)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(rowBgModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(if (isYou) "leaderboard_you_row" else "leaderboard_row_${row.rank}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "${row.rank}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                ),
                color = ForestGreenPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(26.dp)
            )

            Surface(
                shape = CircleShape,
                border = BorderStroke(
                    width = if (isYou) 2.dp else 1.2.dp,
                    color = if (isYou) ForestGreenPrimary else Color(0xFFDCE5DF)
                ),
                modifier = Modifier.size(40.dp)
            ) {
                Image(
                    painter = painterResource(id = leaderboardAvatarRes(row.participant.avatarKey)),
                    contentDescription = row.participant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = row.participant.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isYou) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFB5EC6E),
                            border = BorderStroke(0.8.dp, ForestGreenPrimary.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "You",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = ForestGreenDeep,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${row.participant.city} \u2022 ${formatter.format(row.displaySteps)} Steps",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isYou) ForestGreenDeep.copy(alpha = 0.8f) else InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Up Green Arrow / Down Red Arrow + Rank Change Number
            val isUp = row.participant.rankDelta >= 0
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = if (isUp) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                    contentDescription = if (isUp) "Rank up" else "Rank down",
                    tint = if (isUp) Color(0xFF16A34A) else RefCoralRed,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${kotlin.math.abs(row.participant.rankDelta)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isUp) Color(0xFF15803D) else RefCoralRed
                )
            }

            // Gold Coin Icon + Coins Bold
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GoldCoinDot(size = 16.dp)
                Text(
                    text = formatter.format(row.displayCoins),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "View ${row.participant.name}",
                tint = InkMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun BottomYourRankCard(
    yourRank: Int,
    yourSteps: Int,
    yourCoins: Int,
    stepsToNextRankText: String,
    progressToNext: Float,
    formatter: NumberFormat,
    onClimbUpClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.6.dp, GoldBorderColor),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_your_rank_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0A3D2A), Color(0xFF125A3C), Color(0xFF0D4730))
                    )
                )
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Photo with Rank Badge
                    Box(modifier = Modifier.size(54.dp)) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(2.dp, LimeBright),
                            modifier = Modifier
                                .size(50.dp)
                                .align(Alignment.BottomStart)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                                contentDescription = "Your profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = LimeBright,
                            border = BorderStroke(1.5.dp, ForestGreenDeep),
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.TopEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$yourRank",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    ),
                                    color = ForestGreenDeep
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Your Rank #$yourRank",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite,
                            maxLines = 1
                        )
                        Text(
                            text = "${formatter.format(yourCoins)} Coins \u2022 ${formatter.format(yourSteps)} Steps",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite.copy(alpha = 0.88f),
                            maxLines = 1
                        )

                        // Progress Bar towards next rank
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF072D1E))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressToNext.coerceIn(0.18f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(LimeAccent, LimeBright)))
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stepsToNextRankText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = ForestGreenDeep,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GoldCoinDot(size = 14.dp)
                            Text(
                                text = "Coins = Steps / 50 \u2022 +50 Bonus on Rank Up",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = GoldBorderColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = onClimbUpClick,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("leaderboard_climb_up_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Climb Up",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ConfettiCelebrationOverlay(
    bannerText: String,
    onDismiss: () -> Unit
) {
    val confettiTransition = rememberInfiniteTransition(label = "confetti_fall")
    val fallProgress by confettiTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_y"
    )
    val confettiColors = remember {
        listOf(
            Color(0xFFFFD54F),
            Color(0xFFA8E063),
            Color(0xFF38BDF8),
            Color(0xFFF472B6),
            Color(0xFFFB923C),
            Color(0xFF4ADE80)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 42) {
                val xFrac = ((i * 37 + 13) % 100) / 100f
                val speedMul = 0.7f + (i % 4) * 0.22f
                val yNorm = ((fallProgress * speedMul + (i % 7) * 0.14f) % 1.0f)
                val px = xFrac * w + sin(yNorm * 10f + i) * 14f
                val py = yNorm * h * 0.75f
                drawCircle(
                    color = confettiColors[i % confettiColors.size],
                    radius = (4 + (i % 3) * 2).dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            border = BorderStroke(2.dp, GoldBorderColor),
            shadowElevation = 10.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 18.dp, vertical = 74.dp)
                .testTag("leaderboard_rank_up_confetti_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFEF3C7),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Rank Up",
                            tint = GoldCrownColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                    Text(
                        text = "Rank & coins saved to Firebase!",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    color = LimeBright,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = "Awesome!",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun GoldCoinDot(size: Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFFFEA8A), RefGold, Color(0xFFD97706))))
            .border(0.8.dp, Color(0xFF92400E), CircleShape)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = Color(0xFF78350F),
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun LeaderboardBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color(0xFFE4ECE7))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LeaderboardNavTab("Home", Icons.Rounded.Home, false, onHomeClick)
            LeaderboardNavTab("Activity", Icons.AutoMirrored.Rounded.DirectionsWalk, false, onActivityClick)
            LeaderboardNavTab("Leaderboard", Icons.Rounded.EmojiEvents, true, {})
            LeaderboardNavTab("Rewards", Icons.Rounded.CardGiftcard, false, onRewardsClick)
            LeaderboardNavTab("Profile", Icons.Rounded.AccountCircle, false, onProfileClick)
        }
    }
}

@Composable
private fun LeaderboardNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag("leaderboard_nav_${label.lowercase()}")
    ) {
        if (selected) {
            Surface(
                shape = CircleShape,
                color = LimeBright,
                border = BorderStroke(1.5.dp, ForestGreenPrimary),
                shadowElevation = 3.dp,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = InkSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            ),
            color = if (selected) ForestGreenPrimary else InkSecondary
        )
    }
}

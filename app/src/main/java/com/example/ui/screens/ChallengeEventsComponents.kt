package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.ChallengeEventCategory
import com.example.data.ChallengeEventFilter
import com.example.data.ChallengeEventItem
import com.example.data.ChallengeEventLifecycle
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefOrange
import java.text.NumberFormat
import java.util.Locale

private val CategoryGold = Color(0xFFD97706)
private val CategoryPurple = Color(0xFF7C3AED)
private val CategoryOrange = Color(0xFFEA580C)
private val NotificationDotRed = Color(0xFFEF4444)

@Composable
fun ChallengeEventsHeader(
    joinedCount: Int,
    onBack: () -> Unit,
    onBellClick: () -> Unit,
    onTrophyClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("challenge_events_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column {
                Text(
                    text = "Challenges",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp
                    ),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Upcoming Events",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = LimeBright,
                    maxLines = 1
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onBellClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("challenge_events_bell_button")
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Reminders and Alerts",
                                tint = PureWhite,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(if (joinedCount > 0) 11.dp else 9.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(NotificationDotRed)
                                .border(1.2.dp, ForestGreenDeep, CircleShape)
                        )
                    }
                }

                IconButton(
                    onClick = onTrophyClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("challenge_events_trophy_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Leaderboard",
                        tint = RefGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = "WalkSuraksha Logo",
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "WalkSuraksha",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "Every Step. More Rewards.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.5.sp
                        ),
                        color = LimeBright
                    )
                }
            }
        }
    }
}

@Composable
fun ChallengeFilterRow(
    activeFilter: ChallengeEventFilter,
    onSelectFilter: (ChallengeEventFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChallengeEventFilter.entries.forEach { filter ->
            val selected = filter == activeFilter
            val icon = when (filter) {
                ChallengeEventFilter.ALL -> Icons.AutoMirrored.Rounded.DirectionsWalk
                ChallengeEventFilter.FRIENDS -> Icons.Rounded.Groups
                else -> null
            }

            Surface(
                onClick = { onSelectFilter(filter) },
                shape = RoundedCornerShape(50),
                color = if (selected) LimeBright else PureWhite,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) LimeBright else ForestGreenBorder.copy(alpha = 0.7f)
                ),
                shadowElevation = if (selected) 4.dp else 2.dp,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("challenge_filter_${filter.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = filter.label,
                            tint = if (selected) LimeDeepInk else ForestGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = if (selected) LimeDeepInk else InkPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedChallengeBannerCard(
    onExploreAllClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("featured_challenge_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            // Real scenic walking photo anchored right
            Image(
                painter = painterResource(R.drawable.img_splash_joggers_1797356541223),
                contentDescription = "Group Walking Featured Challenge",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .fillMaxHeight()
                    .align(Alignment.CenterEnd)
            )

            // Smooth Deep Forest Green scrim from left into photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to ForestGreenDeep,
                                0.48f to Color(0xF00B412D),
                                0.78f to Color(0x990F5C3F),
                                1.0f to Color(0x330A3D2A)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = RefGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "FEATURED CHALLENGE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = RefGold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Walk Together,",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            lineHeight = 24.sp
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "Win Together!",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            lineHeight = 24.sp
                        ),
                        color = LimeBright
                    )
                    Text(
                        text = "Join city challenges, earn more coins\n& walk with your friends.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp
                        ),
                        color = PureWhite.copy(alpha = 0.92f)
                    )
                }

                Button(
                    onClick = onExploreAllClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("featured_explore_all_button")
                ) {
                    Text(
                        text = "Explore All",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Gold Coins Pile accent bottom-right
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ForestGreenDeep.copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, RefGold),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_gold_coins_pile_1797363511721),
                        contentDescription = "Gold Coins Prize",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Win Coins",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = RefGold
                    )
                }
            }
        }
    }
}

@Composable
fun MyJoinedChallengesBanner(
    joinedEvents: List<ChallengeEventItem>,
    savedToFirebase: Boolean,
    onOpenLiveTracking: (ChallengeEventItem) -> Unit
) {
    if (joinedEvents.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFECFCCB),
        border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("my_joined_challenges_strip")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "My Challenges (${joinedEvents.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }
                Text(
                    text = if (savedToFirebase) "Firebase + 1h Alerts ON" else "1h Reminder Active",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenPrimary
                )
            }

            joinedEvents.take(3).forEach { evt ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = evt.title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = evt.reminderTimeLabel.ifBlank { evt.timeLabel },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        onClick = { onOpenLiveTracking(evt) },
                        shape = RoundedCornerShape(10.dp),
                        color = ForestGreenPrimary,
                        modifier = Modifier
                            .height(48.dp)
                            .padding(vertical = 6.dp)
                            .testTag("my_challenge_live_map_${evt.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "Open Event Day Live Map",
                                tint = LimeBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Live Map",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengeEventCard(
    event: ChallengeEventItem,
    onJoinClick: () -> Unit,
    onEventDayLiveMapClick: () -> Unit
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    val photoDrawable = when (event.photoKey) {
        "family" -> R.drawable.img_indian_family_insurance_1797363932816
        "sprint" -> R.drawable.img_splash_joggers_1797356541223
        else -> R.drawable.img_closing_family_sunset_1797410161262
    }

    val (catColor, catIcon, badgeBg) = when (event.category) {
        ChallengeEventCategory.STEP_CHALLENGE -> Triple(
            CategoryGold,
            Icons.Rounded.EmojiEvents,
            Color(0xFFEAB308)
        )
        ChallengeEventCategory.WEEKEND_CHALLENGE -> Triple(
            CategoryPurple,
            Icons.Rounded.Eco,
            Color(0xFF7C3AED)
        )
        ChallengeEventCategory.CITY_CHALLENGE -> Triple(
            CategoryOrange,
            Icons.Rounded.LocalFireDepartment,
            Color(0xFFEA580C)
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(
            width = 1.dp,
            color = if (event.isJoined) EmeraldProgress.copy(alpha = 0.5f) else ForestGreenBorder.copy(alpha = 0.55f)
        ),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("challenge_event_card_${event.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left Real Photo + Date Badge + Category Pill
                Box(
                    modifier = Modifier
                        .width(106.dp)
                        .height(142.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    Image(
                        painter = painterResource(photoDrawable),
                        contentDescription = event.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top Left Date Badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ForestGreenDeep.copy(alpha = 0.90f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = event.dateMonth,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = LimeBright
                            )
                            Text(
                                text = event.dateDay,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = PureWhite
                            )
                            if (event.dateWeekday.isNotBlank()) {
                                Text(
                                    text = event.dateWeekday,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = PureWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    // Bottom Left Category Badge
                    Surface(
                        shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp),
                        color = badgeBg,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = event.category.badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Right Content Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = null,
                            tint = catColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = event.category.headerLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            ),
                            color = catColor,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            lineHeight = 18.sp
                        ),
                        color = InkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Location + Time Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (event.location.contains("Anywhere", ignoreCase = true)) {
                                Icons.Rounded.Public
                            } else {
                                Icons.Rounded.LocationOn
                            },
                            contentDescription = null,
                            tint = EmeraldProgress,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = event.timeLabel,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Gold Coins Prize Pool + Overlapping Friends Avatars + Joined Count
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_gold_coins_pile_1797363511721),
                                contentDescription = "Coins Prize",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text(
                                    text = "${formatter.format(event.prizeCoins)} Coins",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    ),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Prize Pool",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = InkMuted
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OverlappingFriendsAvatars(sizeDp = 22)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = event.joinedCountLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = InkPrimary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = ForestGreenPrimary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = event.friendsGoingLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = InkSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Joined confirmation strip + Event Day Live Blue/Red Route launcher
            if (event.isJoined) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "1 hour reminder active",
                                tint = ForestGreenPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "You Joined! • Added to My Challenges • 1h Reminder Set",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = ForestGreenDeep
                            )
                        }

                        if (event.lifecycle != ChallengeEventLifecycle.COMPLETED) {
                            Surface(
                                onClick = onEventDayLiveMapClick,
                                shape = RoundedCornerShape(8.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, Color(0xFF2563EB)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .padding(vertical = 8.dp)
                                    .testTag("event_day_live_map_${event.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2563EB))
                                    )
                                    Text(
                                        text = "Event Day Map",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        ),
                                        color = Color(0xFF1D4ED8)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Row: Steps/KM Green Pill + Join Now Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = event.stepsGoalPill,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = ForestGreenDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                when {
                    event.lifecycle == ChallengeEventLifecycle.ONGOING || event.isEventDayToday -> {
                        Button(
                            onClick = onEventDayLiveMapClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LimeBright,
                                contentColor = LimeDeepInk
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("challenge_live_track_btn_${event.id}")
                        ) {
                            Text(
                                text = "Live Track",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    event.isJoined -> {
                        Surface(
                            onClick = onEventDayLiveMapClick,
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFDCFCE7),
                            border = BorderStroke(1.2.dp, EmeraldProgress),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("challenge_joined_btn_${event.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Joined",
                                    tint = ForestGreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Joined ✓",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep
                                )
                            }
                        }
                    }

                    event.isPrimaryFillButton -> {
                        Button(
                            onClick = onJoinClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LimeBright,
                                contentColor = LimeDeepInk
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("challenge_join_btn_${event.id}")
                        ) {
                            Text(
                                text = "Join Now",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    else -> {
                        OutlinedButton(
                            onClick = onJoinClick,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.3.dp, ForestGreenPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PureWhite,
                                contentColor = ForestGreenDeep
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("challenge_join_btn_${event.id}")
                        ) {
                            Text(
                                text = "Join Now",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlappingFriendsAvatars(
    sizeDp: Int = 24,
    showFour: Boolean = false
) {
    val drawables = if (showFour) {
        listOf(
            R.drawable.img_priya_avatar_1797412124877,
            R.drawable.img_ananya_avatar_1797412450797,
            R.drawable.img_ramesh_avatar_1797412449484,
            R.drawable.img_aarav_adult_avatar_1797412450196
        )
    } else {
        listOf(
            R.drawable.img_ramesh_avatar_1797412449484,
            R.drawable.img_priya_avatar_1797412124877,
            R.drawable.img_aarav_adult_avatar_1797412450196
        )
    }

    val stepPx = (sizeDp * 0.66f).dp
    Box(
        modifier = Modifier
            .width(sizeDp.dp + stepPx * (drawables.size - 1))
            .height(sizeDp.dp)
    ) {
        drawables.forEachIndexed { idx, resId ->
            Image(
                painter = painterResource(resId),
                contentDescription = "Friend Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offset(x = stepPx * idx)
                    .size(sizeDp.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, PureWhite, CircleShape)
            )
        }
    }
}

@Composable
fun EventDayLiveRoutePreviewCard(
    joinedEvent: ChallengeEventItem,
    onLaunchFullMap: () -> Unit
) {
    Surface(
        onClick = onLaunchFullMap,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_day_live_preview_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2563EB))
                    )
                    Text(
                        text = "Event Day Live Map Preview",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                }
                Text(
                    text = "Blue + Red Route >",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenPrimary
                )
            }

            // Blue Completed + Red Remaining Line Map Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(color = Color(0xFFEFF6EE))
                    drawRect(
                        color = Color(0xFFBAE6FD),
                        topLeft = Offset(w * 0.62f, 0f),
                        size = androidx.compose.ui.geometry.Size(w * 0.38f, h * 0.45f)
                    )

                    val startPt = Offset(w * 0.12f, h * 0.72f)
                    val currentPt = Offset(w * 0.50f, h * 0.42f)
                    val finishPt = Offset(w * 0.88f, h * 0.24f)

                    // Solid Blue Completed Route
                    val completedPath = Path().apply {
                        moveTo(startPt.x, startPt.y)
                        quadraticTo(w * 0.28f, h * 0.36f, currentPt.x, currentPt.y)
                    }
                    drawPath(
                        path = completedPath,
                        color = Color(0xFF2563EB),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Dashed Red Remaining Route
                    val remainingPath = Path().apply {
                        moveTo(currentPt.x, currentPt.y)
                        quadraticTo(w * 0.68f, h * 0.52f, finishPt.x, finishPt.y)
                    }
                    drawPath(
                        path = remainingPath,
                        color = Color(0xFFEF4444),
                        style = Stroke(
                            width = 4.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
                        )
                    )

                    drawCircle(color = EmeraldProgress, radius = 6.dp.toPx(), center = startPt)
                    drawCircle(color = PureWhite, radius = 8.dp.toPx(), center = currentPt)
                    drawCircle(color = Color(0xFF2563EB), radius = 5.5.dp.toPx(), center = currentPt)
                    drawCircle(color = Color(0xFF111827), radius = 6.dp.toPx(), center = finishPt)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureWhite.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "${joinedEvent.title} • Blue: Done | Red: Left",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun FriendsAreInBannerCard(
    onInviteClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("friends_are_in_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ForestGreenPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = "Friends",
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Your Friends Are In!",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    ),
                    color = InkPrimary,
                    maxLines = 1
                )
                Text(
                    text = "Walk together & earn bonus 50 Coins",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OverlappingFriendsAvatars(sizeDp = 24, showFour = true)

            Button(
                onClick = onInviteClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeBright,
                    contentColor = LimeDeepInk
                ),
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("friends_invite_button")
            ) {
                Text(
                    text = "Invite",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun ChallengeEventsBottomNavBar(
    onNavigate: (AppDestination) -> Unit
) {
    val navItems = listOf(
        Triple("Home", Icons.Rounded.Home, AppDestination.WalkAndRun),
        Triple("Activity", Icons.AutoMirrored.Rounded.DirectionsRun, AppDestination.LiveGpsTracker),
        Triple("Challenges", Icons.Rounded.EmojiEvents, AppDestination.ChallengeEvents),
        Triple("Rewards", Icons.Rounded.CardGiftcard, AppDestination.Reward),
        Triple("Insurance", Icons.Rounded.Security, AppDestination.InsurancePlans),
        Triple("Profile", Icons.Outlined.Person, AppDestination.Account)
    )

    Surface(
        color = PureWhite,
        shadowElevation = 12.dp,
        border = BorderStroke(0.5.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { (label, icon, dest) ->
                val selected = dest == AppDestination.ChallengeEvents
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onNavigate(dest) }
                        .testTag("challenge_nav_${label.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(LimeBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = ForestGreenDeep,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                        ),
                        color = if (selected) ForestGreenPrimary else InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

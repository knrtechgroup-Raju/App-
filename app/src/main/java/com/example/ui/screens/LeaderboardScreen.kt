package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLightYellow
import com.example.ui.theme.StepWinGreen
import com.example.ui.theme.StepWinGreenBorder
import com.example.ui.theme.StepWinGreenDark
import com.example.ui.theme.StepWinGreenSoft
import com.example.ui.theme.StepWinOrange
import com.example.ui.theme.StepWinOrangeBorder
import com.example.ui.theme.StepWinYellow
import com.example.ui.theme.SurfaceMuted
import java.text.NumberFormat
import java.util.Locale

private data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val steps: Int,
    val rewardCoins: Int,
    val avatarColor: Color
)

@Composable
fun LeaderboardScreen(
    currentUserName: String,
    currentUserWeeklySteps: Int,
    coins: Int,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onSosClick: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    val userLabel = currentUserName.ifBlank { "Sai" }
    val firstPlaceSteps = maxOf(14820, currentUserWeeklySteps + 2821)

    val top1 = LeaderboardEntry(1, userLabel, firstPlaceSteps, 100, StepWinGreen)
    val top2 = LeaderboardEntry(2, "Priya Sharma", 12450, 75, StepWinOrange)
    val top3 = LeaderboardEntry(3, "Nira Patel", 11210, 50, Color(0xFF2997E8))

    val runnersUp = remember {
        listOf(
            LeaderboardEntry(4, "Rohan Verma", 10840, 25, Color(0xFF6D4AFF)),
            LeaderboardEntry(5, "Ananya Reddy", 9920, 20, Color(0xFF0D9488)),
            LeaderboardEntry(6, "Vikram Rao", 9410, 18, StepWinGreen),
            LeaderboardEntry(7, "Kavya Nair", 8750, 15, StepWinOrange),
            LeaderboardEntry(8, "Arjun Mehta", 8120, 12, Color(0xFF2997E8)),
            LeaderboardEntry(9, "Meera Iyer", 7690, 10, Color(0xFFE91E63)),
            LeaderboardEntry(10, "Karthik Joshi", 7210, 10, Color(0xFF559922))
        )
    }

    Scaffold(
        containerColor = PureWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = "Weekly Leaderboard",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("leaderboard_title")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftLightYellow,
                        border = BorderStroke(1.dp, StepWinOrangeBorder),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(StepWinYellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("₹", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = PureWhite)
                            }
                            Text(
                                text = "$coins",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkPrimary
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenDrawer,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.Leaderboard,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onReportsClick = { onNavigate(AppDestination.Challenges) },
                onFriendsClick = { onNavigate(AppDestination.FamilyGroup) },
                onStoreClick = { onNavigate(AppDestination.Reward) },
                onProClick = { onNavigate(AppDestination.Upgrade) },
                onWalkClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onSosClick = onSosClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top 3 Podium Card (1st higher in center, 2nd left, 3rd right)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SoftLightYellow,
                    border = BorderStroke(1.dp, StepWinOrangeBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_podium_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        PodiumColumn(
                            entry = top2,
                            podiumHeight = 76.dp,
                            podiumColor = StepWinGreenSoft,
                            badgeColor = StepWinGreen,
                            isFirst = false,
                            formatter = formatter,
                            modifier = Modifier.weight(1f)
                        )
                        PodiumColumn(
                            entry = top1,
                            podiumHeight = 104.dp,
                            podiumColor = StepWinYellow.copy(alpha = 0.25f),
                            badgeColor = StepWinOrange,
                            isFirst = true,
                            formatter = formatter,
                            modifier = Modifier.weight(1.1f)
                        )
                        PodiumColumn(
                            entry = top3,
                            podiumHeight = 64.dp,
                            podiumColor = PureWhite,
                            badgeColor = Color(0xFF2997E8),
                            isFirst = false,
                            formatter = formatter,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Rank 4 to 10 List
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, Color(0xFFF0F2EE)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        runnersUp.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SurfaceMuted)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#${entry.rank}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkSecondary,
                                        modifier = Modifier.widthIn(min = 28.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(entry.avatarColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = entry.name.first().uppercaseChar().toString(),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = entry.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatter.format(entry.steps)} steps",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SoftLightYellow,
                                    border = BorderStroke(1.dp, StepWinOrangeBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clip(CircleShape)
                                                .background(StepWinYellow),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("₹", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = PureWhite)
                                        }
                                        Text(
                                            text = "${entry.rewardCoins}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    entry: LeaderboardEntry,
    podiumHeight: Dp,
    podiumColor: Color,
    badgeColor: Color,
    isFirst: Boolean,
    formatter: NumberFormat,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isFirst) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "1st Place",
                tint = StepWinYellow,
                modifier = Modifier.size(26.dp)
            )
        }

        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                shape = CircleShape,
                color = entry.avatarColor,
                border = BorderStroke(2.5.dp, if (isFirst) StepWinYellow else PureWhite),
                shadowElevation = 3.dp,
                modifier = Modifier.size(if (isFirst) 60.dp else 48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = entry.name.first().uppercaseChar().toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = PureWhite
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = badgeColor,
                border = BorderStroke(1.5.dp, PureWhite),
                modifier = Modifier.size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${entry.rank}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                        color = PureWhite
                    )
                }
            }
        }

        Text(
            text = entry.name.substringBefore(" "),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = formatter.format(entry.steps),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = StepWinGreenDark,
            maxLines = 1
        )

        Surface(
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
            color = podiumColor,
            border = BorderStroke(1.dp, if (isFirst) StepWinOrangeBorder else StepWinGreenBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(podiumHeight)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isFirst) StepWinOrange else InkSecondary
                )
            }
        }
    }
}

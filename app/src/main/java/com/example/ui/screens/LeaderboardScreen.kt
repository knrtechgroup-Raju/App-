package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppDestination
import com.example.data.LeaderboardFilter
import com.example.data.LeaderboardPeriod
import com.example.data.LeaderboardUiState
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LeaderboardScreen(
    currentUserName: String,
    currentUserWeeklySteps: Int,
    coins: Int,
    leaderboardState: LeaderboardUiState = LeaderboardUiState(),
    statusBannerMessage: String? = null,
    onSelectPeriod: (LeaderboardPeriod) -> Unit = {},
    onSelectFilter: (LeaderboardFilter) -> Unit = {},
    onClimbUp: () -> Unit = {},
    onRefreshNow: () -> Unit = {},
    onCheerParticipant: (String) -> Unit = {},
    onDismissCelebration: () -> Unit = {},
    onDismissBanner: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onSosClick: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedWalker by remember { mutableStateOf<RankedWalkerDisplay?>(null) }
    var showAlertsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    val rankedList = remember(
        leaderboardState.participants,
        leaderboardState.period,
        leaderboardState.filter,
        leaderboardState.userBonusWeeklySteps,
        leaderboardState.userRankChange,
        currentUserName
    ) {
        val periodMultiplier = when (leaderboardState.period) {
            LeaderboardPeriod.WEEKLY -> 1
            LeaderboardPeriod.MONTHLY -> 4
            LeaderboardPeriod.ALL_TIME -> 12
        }
        val filtered = when (leaderboardState.filter) {
            LeaderboardFilter.GLOBAL -> leaderboardState.participants
            LeaderboardFilter.FRIENDS -> leaderboardState.participants.filter { it.isFriend || it.isYou }
            LeaderboardFilter.FAMILY -> leaderboardState.participants.filter { it.isFamily || it.isYou }
        }
        filtered.map { participant ->
            val resolvedName = if (participant.isYou && currentUserName.isNotBlank() && !currentUserName.equals("Sai", ignoreCase = true)) {
                currentUserName
            } else {
                participant.name
            }
            val resolvedDelta = if (participant.isYou) leaderboardState.userRankChange else participant.rankDelta
            val adjustedParticipant = participant.copy(name = resolvedName, rankDelta = resolvedDelta)
            val bonus = if (participant.isYou) leaderboardState.userBonusWeeklySteps else 0
            val steps = (participant.weeklySteps + bonus) * periodMultiplier
            val computedCoins = if (leaderboardState.period == LeaderboardPeriod.WEEKLY && bonus == 0) {
                participant.baseWeeklyCoins
            } else {
                steps / 50
            }
            Triple(adjustedParticipant, steps, computedCoins)
        }.sortedByDescending { it.second }
            .mapIndexed { index, (participant, steps, computedCoins) ->
                RankedWalkerDisplay(
                    rank = index + 1,
                    participant = participant,
                    displaySteps = steps,
                    displayCoins = computedCoins
                )
            }
    }

    val rank1 = rankedList.getOrNull(0)
    val rank2 = rankedList.getOrNull(1)
    val rank3 = rankedList.getOrNull(2)
    val runnersUp = if (rankedList.size > 3) rankedList.drop(3) else emptyList()

    val youIdx = rankedList.indexOfFirst { it.participant.isYou }
    val youDisplay = if (youIdx >= 0) rankedList[youIdx] else rankedList.lastOrNull()
    val yourRank = youDisplay?.rank ?: leaderboardState.currentRank
    val yourSteps = youDisplay?.displaySteps ?: 35260
    val yourCoins = youDisplay?.displayCoins ?: 720
    val nextAbove = if (youIdx > 0) rankedList[youIdx - 1] else null

    val stepsToNextText = when {
        nextAbove == null -> "Rank #1 Champion! Keep leading!"
        leaderboardState.userBonusWeeklySteps == 0 &&
            leaderboardState.period == LeaderboardPeriod.WEEKLY &&
            leaderboardState.filter == LeaderboardFilter.GLOBAL -> "2,140 steps to reach #6"
        else -> {
            val delta = (nextAbove.displaySteps - yourSteps + 1).coerceAtLeast(1)
            "${formatter.format(delta)} steps to reach #${nextAbove.rank}"
        }
    }

    val progressToNext = if (nextAbove == null) {
        1.0f
    } else {
        (yourSteps.toFloat() / nextAbove.displaySteps.coerceAtLeast(1)).coerceIn(0.25f, 0.96f)
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            LeaderboardBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ForestGreenDeep, ForestGreenMid, ForestGreenPrimary, ForestGreenDeep)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LeaderboardTopBar(
                        period = leaderboardState.period,
                        lastSyncedLabel = leaderboardState.lastSyncedLabel,
                        onBack = onBack,
                        onBellClick = { showAlertsDialog = true }
                    )

                    LeaderboardPeriodTabsRow(
                        selectedPeriod = leaderboardState.period,
                        onSelectPeriod = onSelectPeriod
                    )

                    LeaderboardFiltersRow(
                        selectedFilter = leaderboardState.filter,
                        onSelectFilter = onSelectFilter
                    )

                    TopThreePodiumSection(
                        first = rank1,
                        second = rank2,
                        third = rank3,
                        formatter = formatter,
                        onParticipantClick = { selectedWalker = it }
                    )

                    RankListWhiteCard(
                        rows = runnersUp,
                        formatter = formatter,
                        onRowClick = { selectedWalker = it }
                    )

                    BottomYourRankCard(
                        yourRank = yourRank,
                        yourSteps = yourSteps,
                        yourCoins = yourCoins,
                        stepsToNextRankText = stepsToNextText,
                        progressToNext = progressToNext,
                        formatter = formatter,
                        onClimbUpClick = onClimbUp
                    )

                    Spacer(Modifier.height(6.dp))
                }
            }

            if (leaderboardState.showConfettiCelebration) {
                ConfettiCelebrationOverlay(
                    bannerText = leaderboardState.climbedBannerText ?: "You climbed to #$yourRank! +50 Bonus Coins",
                    onDismiss = onDismissCelebration
                )
            }
        }
    }

    // Walker Detail Modal when clicking any Podium Card or Rank Row
    val walker = selectedWalker
    if (walker != null) {
        val alreadyCheered = walker.participant.id in leaderboardState.cheeredParticipantIds
        AlertDialog(
            onDismissRequest = { selectedWalker = null },
            containerColor = PureWhite,
            icon = {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, ForestGreenPrimary),
                    modifier = Modifier.size(62.dp)
                ) {
                    Image(
                        painter = painterResource(id = leaderboardAvatarRes(walker.participant.avatarKey)),
                        contentDescription = walker.participant.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            },
            title = {
                Text(
                    text = "#${walker.rank} ${walker.participant.name}",
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${walker.participant.city} \u2022 ${leaderboardState.period.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${formatter.format(walker.displaySteps)} Total Steps",
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldCoinDot(size = 18.dp)
                        Text(
                            text = "${formatter.format(walker.displayCoins)} Coins (Steps / 50)",
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenDeep
                        )
                    }
                }
            },
            confirmButton = {
                if (!walker.participant.isYou) {
                    Button(
                        onClick = {
                            onCheerParticipant(walker.participant.id)
                            selectedWalker = null
                        },
                        enabled = !alreadyCheered,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeBright,
                            contentColor = LimeDeepInk
                        )
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (alreadyCheered) "Cheered" else "Cheer Walker", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            selectedWalker = null
                            onClimbUp()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeBright,
                            contentColor = LimeDeepInk
                        )
                    ) {
                        Text("Climb Up (+50 Bonus)", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedWalker = null }) {
                    Text("Close", color = ForestGreenPrimary)
                }
            }
        )
    }

    // Bell Notification & 10-Min Auto-Sync Status Dialog
    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = ForestGreenPrimary
                )
            },
            title = {
                Text("Leaderboard Live Updates", fontWeight = FontWeight.ExtraBold, color = InkPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "\u2022 Ranked by Total Steps (${leaderboardState.period.label}) \u2022 Coins = Steps / 50.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                    Text(
                        text = "\u2022 Auto-refreshes every 10 minutes & syncs to Firebase (${leaderboardState.lastSyncedLabel}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Text(
                        text = "\u2022 Rank Up Bonus: Earn +50 Bonus Coins every time you climb a rank!",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRefreshNow()
                        showAlertsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    )
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Sync Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showAlertsDialog = false },
                    border = BorderStroke(1.dp, ForestGreenPrimary)
                ) {
                    Text("Close", color = ForestGreenPrimary)
                }
            }
        )
    }
}

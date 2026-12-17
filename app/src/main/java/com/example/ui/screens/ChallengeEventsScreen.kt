package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
import com.example.data.ChallengeEventFilter
import com.example.data.ChallengeEventItem
import com.example.data.ChallengeEventLifecycle
import com.example.data.ChallengeEventsUiState
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefCanvasBg

@Composable
fun ChallengeEventsScreen(
    state: ChallengeEventsUiState,
    statusBannerMessage: String? = null,
    onSelectFilter: (ChallengeEventFilter) -> Unit,
    onToggleSeeAll: () -> Unit,
    onJoinEvent: (String) -> Unit,
    onStartEventDayLiveTracking: (ChallengeEventItem) -> Unit,
    onInviteFriends: () -> Unit,
    onDismissBanner: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    BackHandler {
        if (state.activeFilter != ChallengeEventFilter.ALL) {
            onSelectFilter(ChallengeEventFilter.ALL)
        } else {
            onBack()
        }
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showRemindersDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    val filteredEvents = remember(state.events, state.activeFilter, state.showAllExpanded) {
        when (state.activeFilter) {
            ChallengeEventFilter.ALL -> {
                if (state.showAllExpanded) state.events
                else state.events.filter { it.lifecycle == ChallengeEventLifecycle.UPCOMING }
            }
            ChallengeEventFilter.ONGOING -> state.events.filter { it.lifecycle == ChallengeEventLifecycle.ONGOING }
            ChallengeEventFilter.UPCOMING -> state.events.filter { it.lifecycle == ChallengeEventLifecycle.UPCOMING }
            ChallengeEventFilter.COMPLETED -> state.events.filter { it.lifecycle == ChallengeEventLifecycle.COMPLETED }
            ChallengeEventFilter.FRIENDS -> state.events.filter { it.hasFriendsJoined }
        }
    }

    val joinedEvents = state.myJoinedEvents
    val eventDayCandidate = remember(state.events) {
        state.events.firstOrNull { it.isJoined && it.lifecycle != ChallengeEventLifecycle.COMPLETED }
            ?: state.events.first()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = { ChallengeEventsBottomNavBar(onNavigate = onNavigate) },
        containerColor = ForestGreenDeep
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(ForestGreenDeep, ForestGreenPrimary, ForestGreenDeep)
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                ChallengeEventsHeader(
                    joinedCount = joinedEvents.size,
                    onBack = onBack,
                    onBellClick = { showRemindersDialog = true },
                    onTrophyClick = { onNavigate(AppDestination.Leaderboard) }
                )

                ChallengeFilterRow(
                    activeFilter = state.activeFilter,
                    onSelectFilter = onSelectFilter
                )

                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FeaturedChallengeBannerCard(
                        onExploreAllClick = {
                            onSelectFilter(ChallengeEventFilter.ALL)
                            if (!state.showAllExpanded) {
                                onToggleSeeAll()
                            }
                        }
                    )

                    // Rounded Mint-White Content Sheet matching reference
                    Surface(
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        color = RefCanvasBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = when (state.activeFilter) {
                                        ChallengeEventFilter.ONGOING -> "Ongoing Challenges"
                                        ChallengeEventFilter.COMPLETED -> "Completed Events"
                                        ChallengeEventFilter.FRIENDS -> "Friends Challenges"
                                        else -> "Upcoming Events"
                                    },
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 19.sp
                                    ),
                                    color = ForestGreenDeep
                                )

                                Row(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onToggleSeeAll)
                                        .padding(horizontal = 6.dp)
                                        .testTag("challenge_see_all_button"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (state.showAllExpanded) "Upcoming Only" else "See All",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = InkSecondary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "See All Events",
                                        tint = InkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            MyJoinedChallengesBanner(
                                joinedEvents = joinedEvents,
                                savedToFirebase = state.savedToFirebase,
                                onOpenLiveTracking = onStartEventDayLiveTracking
                            )

                            filteredEvents.forEach { event ->
                                ChallengeEventCard(
                                    event = event,
                                    onJoinClick = { onJoinEvent(event.id) },
                                    onEventDayLiveMapClick = { onStartEventDayLiveTracking(event) }
                                )
                            }

                            if (state.activeFilter == ChallengeEventFilter.ONGOING || joinedEvents.isNotEmpty()) {
                                EventDayLiveRoutePreviewCard(
                                    joinedEvent = eventDayCandidate,
                                    onLaunchFullMap = { onStartEventDayLiveTracking(eventDayCandidate) }
                                )
                            }

                            FriendsAreInBannerCard(
                                onInviteClick = {
                                    val shareMsg = "🏃 Join me in WalkSuraksha's Upcoming Challenges (Hyderabad Morning Walk Marathon & more)! Earn Gold Coins together & claim +50 Bonus Coins!"
                                    SafetyLocationHelper.launchWhatsAppOrShare(
                                        context = context,
                                        message = shareMsg,
                                        chooserTitle = "Invite Friends to WalkSuraksha"
                                    )
                                    onInviteFriends()
                                }
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }

    if (showRemindersDialog) {
        AlertDialog(
            onDismissRequest = { showRemindersDialog = false },
            containerColor = PureWhite,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = ForestGreenPrimary
                    )
                    Text(
                        text = "My Challenges & Reminders",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (joinedEvents.isEmpty()) {
                        Text(
                            text = "Tap 'Join Now' on any upcoming event to add it to My Challenges and automatically set a 1-hour-before reminder.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    } else {
                        joinedEvents.forEach { evt ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ForestGreenSoft,
                                border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = evt.title,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = ForestGreenDeep
                                        )
                                        Text(
                                            text = evt.reminderTimeLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Joined",
                                        tint = EmeraldProgress,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRemindersDialog = false
                        onStartEventDayLiveTracking(eventDayCandidate)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    )
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Event Day Live Map", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemindersDialog = false }) {
                    Text("Close", color = InkSecondary)
                }
            }
        )
    }
}

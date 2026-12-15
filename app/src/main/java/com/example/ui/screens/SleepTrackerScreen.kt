package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.AccentSleepPurple
import com.example.ui.theme.AccentSleepPurpleDark
import com.example.ui.theme.AccentSleepPurpleSoft
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldBorder
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.RefGoldInk
import com.example.ui.theme.RefOrange
import kotlin.math.abs
import kotlin.math.roundToInt

private val SleepDeepIndigo = Color(0xFF3949AB)
private val SleepDeepIndigoSoft = Color(0xFFE8EAF6)
private val SleepRemCyan = Color(0xFF0EA5E9)
private val SleepAwakeAmber = Color(0xFFF59E0B)
private val SleepAwakeSoft = Color(0xFFFEF3C7)

private data class SleepDaySample(
    val dayShort: String,
    val label: String,
    val durationHours: Float,
    val score: Int,
    val bedtime: String,
    val wakeUp: String
)

@Composable
fun SleepTrackerScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onLogSleep: (Float, String) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    var draftHours by remember(uiState.sleepHours) { mutableFloatStateOf(uiState.sleepHours) }
    var selectedSchedule by remember(uiState.sleepTimeRange) { mutableStateOf(uiState.sleepTimeRange) }
    var showEditDialog by remember { mutableStateOf(false) }

    val scheduleParts = remember(selectedSchedule) {
        val split = selectedSchedule.split("-").map { it.trim() }
        val bed = split.getOrNull(0)?.takeIf { it.isNotBlank() } ?: "10:30 PM"
        val wake = split.getOrNull(1)?.takeIf { it.isNotBlank() } ?: "6:02 AM"
        bed to wake
    }
    val bedtimeLabel = scheduleParts.first
    val wakeUpLabel = scheduleParts.second

    val totalMinutes = remember(draftHours) { (draftHours * 60f).roundToInt().coerceIn(240, 660) }
    val totalSleepText = remember(totalMinutes) { formatDurationHm(totalMinutes) }

    // Default 7h 32m (452 mins) cleanly yields Deep 2h 10m (130m), Light 4h 5m (245m), Awake 1h 17m (77m)
    val stageDurations = remember(totalMinutes) {
        if (abs(totalMinutes - 452) <= 2) {
            Triple(130, 245, 77)
        } else {
            val deep = (totalMinutes * 0.288f).roundToInt()
            val light = (totalMinutes * 0.542f).roundToInt()
            val awake = (totalMinutes - deep - light).coerceAtLeast(15)
            Triple(deep, light, awake)
        }
    }
    val deepSleepText = formatDurationHm(stageDurations.first)
    val lightSleepText = formatDurationHm(stageDurations.second)
    val awakeText = formatDurationHm(stageDurations.third)

    val sleepScore = remember(totalMinutes) {
        if (abs(totalMinutes - 452) <= 4) {
            82
        } else {
            ((totalMinutes / 480f) * 86f).roundToInt().coerceIn(48, 98)
        }
    }
    val sleepRating = when {
        sleepScore >= 85 -> "Excellent"
        sleepScore >= 75 -> "Good"
        sleepScore >= 60 -> "Fair"
        else -> "Low"
    }

    val weeklySamples = remember(draftHours, sleepScore, bedtimeLabel, wakeUpLabel) {
        listOf(
            SleepDaySample("M", "Mon", 6.8f, 76, "11:00 PM", "5:48 AM"),
            SleepDaySample("T", "Tue", 7.1f, 79, "10:45 PM", "5:51 AM"),
            SleepDaySample("W", "Wed", 7.8f, 86, "10:15 PM", "6:03 AM"),
            SleepDaySample("T", "Thu", 7.0f, 78, "10:50 PM", "5:50 AM"),
            SleepDaySample("F", "Fri", 8.0f, 88, "10:00 PM", "6:00 AM"),
            SleepDaySample("S", "Sat", 7.4f, 81, "10:40 PM", "6:04 AM"),
            SleepDaySample("S", "Last Night", draftHours, sleepScore, bedtimeLabel, wakeUpLabel)
        )
    }
    var selectedNightIdx by remember { mutableIntStateOf(6) }
    val activeNight = weeklySamples.getOrElse(selectedNightIdx) { weeklySamples.last() }

    if (showEditDialog) {
        val presets = listOf(
            "10:30 PM - 6:02 AM" to 7.5333f,
            "10 PM - 6 AM" to 8.0f,
            "11 PM - 6:30 AM" to 7.5f
        )
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Update Sleep Schedule",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Duration: ${formatDurationHm((draftHours * 60f).roundToInt())}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenPrimary
                    )
                    Slider(
                        value = draftHours,
                        onValueChange = { raw ->
                            draftHours = (raw * 4f).roundToInt() / 4f
                        },
                        valueRange = 4f..10f,
                        colors = SliderDefaults.colors(
                            thumbColor = ForestGreenPrimary,
                            activeTrackColor = LimeBright,
                            inactiveTrackColor = ForestGreenSoft
                        )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        presets.forEach { (slot, hrs) ->
                            FilterChip(
                                selected = selectedSchedule == slot,
                                onClick = {
                                    selectedSchedule = slot
                                    draftHours = hrs
                                },
                                label = {
                                    Text(
                                        text = slot,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreenSoft,
                                    selectedLabelColor = ForestGreenDeep
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEditDialog = false
                        onLogSleep(draftHours, selectedSchedule)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Sleep", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.SleepTracker,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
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
            // Atmospheric starlight glow behind Sleep Score ring and moon
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LimeAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.16f),
                        radius = size.width * 0.52f
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.16f),
                    radius = size.width * 0.52f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RefGold.copy(alpha = 0.11f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.14f),
                        radius = size.width * 0.45f
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.14f),
                    radius = size.width * 0.45f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Top Header: "Sleeping Tracker - Last Night" + Settings icon
                    SleepTrackerTopBar(
                        onBack = onBack,
                        onSettingsClick = { onNavigate(AppDestination.Settings) }
                    )

                    // Night Selector Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = {
                                selectedNightIdx = (selectedNightIdx - 1).coerceAtLeast(0)
                            },
                            shape = CircleShape,
                            color = PureWhite.copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Previous night",
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite,
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = null,
                                    tint = ForestGreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${activeNight.label} • ${formatDurationHm((activeNight.durationHours * 60f).roundToInt())}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ForestGreenDeep
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                selectedNightIdx = (selectedNightIdx + 1).coerceAtMost(weeklySamples.lastIndex)
                            },
                            shape = CircleShape,
                            color = PureWhite.copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Next night",
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // 2. Hero: Sleep Score Ring (82 / 100 - Good) + Total Sleep 7h 32m
                    SleepScoreHeroSection(
                        sleepScore = if (selectedNightIdx == 6) sleepScore else activeNight.score,
                        sleepRating = sleepRating,
                        totalSleepText = if (selectedNightIdx == 6) totalSleepText else formatDurationHm((activeNight.durationHours * 60f).roundToInt()),
                        userName = uiState.userName.ifBlank { "Friend" }
                    )

                    // 3. Three White Cards: Deep Sleep 2h 10m | Light Sleep 4h 5m | Awake 1h 17m
                    SleepThreeStageCardsRow(
                        deepSleepText = deepSleepText,
                        lightSleepText = lightSleepText,
                        awakeText = awakeText
                    )

                    // 4. Sleep Graph Card: Deep, Light, REM, Awake lines from 10 PM to 6 AM
                    SleepStagesHypnogramCard(
                        totalSleepText = totalSleepText,
                        deepSleepText = deepSleepText,
                        lightSleepText = lightSleepText,
                        awakeText = awakeText
                    )

                    // 5. Below: Bedtime 10:30 PM | Wake Up 6:02 AM (White Rounded Card)
                    SleepBedtimeWakeUpCard(
                        bedtime = if (selectedNightIdx == 6) bedtimeLabel else activeNight.bedtime,
                        wakeUp = if (selectedNightIdx == 6) wakeUpLabel else activeNight.wakeUp,
                        onEditClick = { showEditDialog = true }
                    )

                    // 6. Weekly Sleep Bar Chart (matching reference)
                    WeeklySleepBarsCard(
                        samples = weeklySamples,
                        selectedIdx = selectedNightIdx,
                        onSelectDay = { selectedNightIdx = it }
                    )

                    // 7. Gold Sleep Bonus Strip + Lime Green Button: "Add Sleep + Earn 10 Coins"
                    SleepBonusAndPrimaryActionSection(
                        rewardClaimed = uiState.sleepRewardClaimed,
                        onAddSleepClick = {
                            onLogSleep(draftHours, selectedSchedule)
                        }
                    )

                    // 8. Sleep Tip Card: "Manche nidra = Manche Arogyam"
                    SleepTipHighlightCard()

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun SleepTrackerTopBar(
    onBack: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = PureWhite.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
            modifier = Modifier
                .size(44.dp)
                .testTag("sleep_back_button")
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

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.NightsStay,
                contentDescription = null,
                tint = LimeAccent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Sleeping Tracker - Last Night",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            onClick = onSettingsClick,
            shape = CircleShape,
            color = PureWhite.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
            modifier = Modifier
                .size(44.dp)
                .testTag("sleep_settings_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SleepScoreHeroSection(
    sleepScore: Int,
    sleepRating: String,
    totalSleepText: String,
    userName: String
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (sleepScore / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "sleepScoreRing"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "moonTwinkle")
    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starAlpha"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = PureWhite.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.18f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Sleep Score Ring (82 / 100 - Good)
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .testTag("sleep_score_ring"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 12.dp.toPx()
                    val inset = strokeW / 2f + 3.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)

                    // Glow
                    drawArc(
                        color = LimeAccent.copy(alpha = 0.18f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW + 6.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Track
                    drawArc(
                        color = PureWhite.copy(alpha = 0.16f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )

                    // Active Score Arc
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(EmeraldProgress, LimeBright, LimeAccent)),
                        startAngle = 135f,
                        sweepAngle = 270f * animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = LimeAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$sleepScore",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = PureWhite
                        )
                        Text(
                            text = " / 100",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeBright,
                        modifier = Modifier.testTag("sleep_score_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = LimeDeepInk,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = sleepRating,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = LimeDeepInk
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right: Moon+Stars + Total Sleep: 7h 32m in big text
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(RefGold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = "Moon",
                            tint = RefGold.copy(alpha = starAlpha),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = null,
                        tint = LimeAccent.copy(alpha = starAlpha),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "Total Sleep",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = LimeAccent
                )

                Text(
                    text = totalSleepText,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = PureWhite,
                    modifier = Modifier.testTag("sleep_hours_text")
                )

                Text(
                    text = "Good Night, $userName!\nYou slept well last night",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.85f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun SleepThreeStageCardsRow(
    deepSleepText: String,
    lightSleepText: String,
    awakeText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SleepStageKpiCard(
            icon = Icons.Rounded.Bedtime,
            iconTint = SleepDeepIndigo,
            iconBg = SleepDeepIndigoSoft,
            title = "Deep Sleep",
            duration = deepSleepText,
            valueColor = SleepDeepIndigo,
            modifier = Modifier
                .weight(1f)
                .testTag("sleep_deep_card")
        )
        SleepStageKpiCard(
            icon = Icons.Rounded.Hotel,
            iconTint = AccentSleepPurpleDark,
            iconBg = AccentSleepPurpleSoft,
            title = "Light Sleep",
            duration = lightSleepText,
            valueColor = AccentSleepPurpleDark,
            modifier = Modifier
                .weight(1f)
                .testTag("sleep_light_card")
        )
        SleepStageKpiCard(
            icon = Icons.Rounded.WbSunny,
            iconTint = RefGoldInk,
            iconBg = SleepAwakeSoft,
            title = "Awake",
            duration = awakeText,
            valueColor = RefGoldInk,
            modifier = Modifier
                .weight(1f)
                .testTag("sleep_awake_card")
        )
    }
}

@Composable
private fun SleepStageKpiCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    duration: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = duration,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor,
                maxLines = 1
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SleepStagesHypnogramCard(
    totalSleepText: String,
    deepSleepText: String,
    lightSleepText: String,
    awakeText: String
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sleep_graph_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sleep Graph",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, ForestGreenBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = null,
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$totalSleepText Total",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenDeep
                        )
                    }
                }
            }

            // Segmented Stages Bar (Awake | REM | Light | Deep)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(50)),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(modifier = Modifier.weight(0.16f).fillMaxHeight().clip(RoundedCornerShape(50)).background(SleepAwakeAmber))
                Box(modifier = Modifier.weight(0.20f).fillMaxHeight().clip(RoundedCornerShape(50)).background(SleepRemCyan))
                Box(modifier = Modifier.weight(0.36f).fillMaxHeight().clip(RoundedCornerShape(50)).background(AccentSleepPurple))
                Box(modifier = Modifier.weight(0.28f).fillMaxHeight().clip(RoundedCornerShape(50)).background(SleepDeepIndigo))
            }

            // Hypnogram Chart: Deep, Light, REM, Awake lines from 10 PM to 6 AM
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Y-axis Stage Labels
                Column(
                    modifier = Modifier
                        .width(46.dp)
                        .height(126.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(
                        "Awake" to SleepAwakeAmber,
                        "REM" to SleepRemCyan,
                        "Light" to AccentSleepPurple,
                        "Deep" to SleepDeepIndigo
                    ).forEach { (stage, color) ->
                        Text(
                            text = stage,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = color
                        )
                    }
                }

                // Multi-line Stage Curves (10 PM -> 6 AM)
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(126.dp)
                        .semantics {
                            contentDescription = "Sleep stages graph from 10 PM to 6 AM showing Awake, REM, Light, and Deep sleep"
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val topPad = 10.dp.toPx()
                    val bottomPad = 10.dp.toPx()
                    val usableH = h - topPad - bottomPad

                    // Level Y positions: 0f=Awake, 0.33f=REM, 0.66f=Light, 1.0f=Deep
                    fun levelY(level: Float): Float = topPad + usableH * level

                    val guideLevels = listOf(0f to SleepAwakeAmber, 0.33f to SleepRemCyan, 0.66f to AccentSleepPurple, 1.0f to SleepDeepIndigo)
                    guideLevels.forEach { (lvl, clr) ->
                        val y = levelY(lvl)
                        drawLine(
                            color = clr.copy(alpha = 0.22f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }

                    // Hypnogram points across 10 PM .. 6 AM (17 samples every 30 mins)
                    val pointsRatio = listOf(
                        0.00f to 0.05f, // 10:00 PM Awake
                        0.06f to 0.65f, // 10:30 PM Light
                        0.13f to 0.96f, // 11:00 PM Deep
                        0.20f to 0.96f, // 11:30 PM Deep
                        0.27f to 0.66f, // 12:00 AM Light
                        0.33f to 0.33f, // 12:30 AM REM
                        0.40f to 0.68f, // 1:00 AM Light
                        0.47f to 0.95f, // 1:30 AM Deep
                        0.53f to 0.66f, // 2:00 AM Light
                        0.60f to 0.06f, // 2:30 AM Brief Awake
                        0.66f to 0.66f, // 3:00 AM Light
                        0.73f to 0.92f, // 3:30 AM Deep
                        0.80f to 0.33f, // 4:00 AM REM
                        0.87f to 0.64f, // 4:45 AM Light
                        0.93f to 0.33f, // 5:15 AM REM
                        1.00f to 0.05f  // 6:02 AM Wake Up
                    )

                    val curvePath = Path()
                    val fillPath = Path()
                    val coords = pointsRatio.map { (xr, yr) -> Offset(xr * w, levelY(yr)) }

                    coords.forEachIndexed { idx, pt ->
                        if (idx == 0) {
                            curvePath.moveTo(pt.x, pt.y)
                            fillPath.moveTo(pt.x, h)
                            fillPath.lineTo(pt.x, pt.y)
                        } else {
                            val prev = coords[idx - 1]
                            val midX = (prev.x + pt.x) / 2f
                            curvePath.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                            fillPath.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                        }
                    }
                    fillPath.lineTo(w, h)
                    fillPath.close()

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                LimeBright.copy(alpha = 0.42f),
                                EmeraldProgress.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
                    drawPath(
                        path = curvePath,
                        brush = Brush.horizontalGradient(
                            listOf(ForestGreenPrimary, EmeraldProgress, LimeBright, ForestGreenPrimary)
                        ),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Key stage highlight dots
                    listOf(
                        coords[2] to SleepDeepIndigo,
                        coords[5] to SleepRemCyan,
                        coords[9] to SleepAwakeAmber,
                        coords[13] to AccentSleepPurple
                    ).forEach { (pt, dotColor) ->
                        drawCircle(color = PureWhite, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = dotColor, radius = 3.3.dp.toPx(), center = pt)
                    }
                }
            }

            // X-axis Time Labels: 10 PM to 6 AM
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 46.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("10 PM", "12 AM", "2 AM", "4 AM", "6 AM").forEach { timeTick ->
                    Text(
                        text = timeTick,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = InkSecondary
                    )
                }
            }

            // Stage Legend Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SleepLegendDot(color = SleepDeepIndigo, label = "Deep $deepSleepText")
                SleepLegendDot(color = AccentSleepPurple, label = "Light $lightSleepText")
                SleepLegendDot(color = SleepRemCyan, label = "REM 42m")
                SleepLegendDot(color = SleepAwakeAmber, label = "Awake $awakeText")
            }
        }
    }
}

@Composable
private fun SleepLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            color = InkSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun SleepBedtimeWakeUpCard(
    bedtime: String,
    wakeUp: String,
    onEditClick: () -> Unit
) {
    Surface(
        onClick = onEditClick,
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sleep_bedtime_wakeup_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ForestGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Bedtime",
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Bedtime",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = InkSecondary
                    )
                    Text(
                        text = bedtime,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(ForestGreenBorder)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SleepAwakeSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Wake Up",
                        tint = RefOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wake Up",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = InkSecondary
                    )
                    Text(
                        text = wakeUp,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit sleep schedule",
                    tint = ForestGreenPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklySleepBarsCard(
    samples: List<SleepDaySample>,
    selectedIdx: Int,
    onSelectDay: (Int) -> Unit
) {
    val active = samples.getOrElse(selectedIdx) { samples.last() }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "This Week",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ForestGreenDeep
                ) {
                    Text(
                        text = "${active.label}: ${formatDurationHm((active.durationHours * 60f).roundToInt())}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LimeAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                // 8h Goal dashed line
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .align(Alignment.TopCenter)
                ) {
                    val yGoal = size.height * (1f - (8.0f / 9.5f))
                    drawLine(
                        color = ForestGreenPrimary.copy(alpha = 0.25f),
                        start = Offset(0f, yGoal),
                        end = Offset(size.width, yGoal),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    samples.forEachIndexed { idx, day ->
                        val isSelected = idx == selectedIdx
                        val barRatio = (day.durationHours / 9.5f).coerceIn(0.15f, 1f)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectDay(idx) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .fillMaxHeight(barRatio)
                                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                        .background(
                                            if (isSelected) {
                                                Brush.verticalGradient(listOf(LimeAccent, EmeraldProgress))
                                            } else {
                                                Brush.verticalGradient(
                                                    listOf(
                                                        EmeraldProgress.copy(alpha = 0.48f),
                                                        ForestGreenPrimary.copy(alpha = 0.35f)
                                                    )
                                                )
                                            }
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = day.dayShort,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = if (isSelected) ForestGreenDeep else InkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepBonusAndPrimaryActionSection(
    rewardClaimed: Boolean,
    onAddSleepClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Gold Bonus Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = RefGoldCardBg,
            border = BorderStroke(1.dp, RefGoldBorder),
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(RefGold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = null,
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sleep Bonus",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = RefGoldInk
                    )
                    Text(
                        text = "+10 Coins for 7+ hours restful sleep",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (rewardClaimed) LimeBright else RefGold
                ) {
                    Text(
                        text = if (rewardClaimed) "Earned" else "+10 Coins",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Primary Lime Green Button: "Add Sleep + Earn 10 Coins"
        Surface(
            shape = RoundedCornerShape(50),
            shadowElevation = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(colors = listOf(LimeAccent, LimeBright))
                )
                .clickable(onClick = onAddSleepClick)
                .testTag("log_sleep_button"),
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = null,
                    tint = LimeDeepInk,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Sleep + Earn 10 Coins",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = LimeDeepInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(ForestGreenDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = LimeAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SleepTipHighlightCard() {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestGreenDeep, ForestGreenPrimary, ForestGreenMid)
                )
            )
            .testTag("sleep_tip_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(LimeBright),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = "Sleep Tip",
                    tint = LimeDeepInk,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Sleep Tip",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = LimeAccent
                )
                Text(
                    text = "Manche nidra = Manche Arogyam",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
                Text(
                    text = "Consistent sleep improves recovery, energy & heart health.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.86f)
                )
            }
        }
    }
}

private fun formatDurationHm(totalMinutes: Int): String {
    val safeMins = totalMinutes.coerceAtLeast(0)
    val h = safeMins / 60
    val m = safeMins % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

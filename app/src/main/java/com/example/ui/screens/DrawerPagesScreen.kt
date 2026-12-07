package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.window.Dialog
import kotlin.random.Random
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VoucherItem
import com.example.data.WalkSurakshaCatalog
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.components.WeeklySummaryChartCard
import com.example.ui.theme.AccentChallengesPink
import com.example.ui.theme.AccentChallengesPinkDark
import com.example.ui.theme.AccentChallengesPinkSoft
import com.example.ui.theme.AccentQuizYellowButtonText
import com.example.ui.theme.AccentRewardGold
import com.example.ui.theme.AccentRewardGoldInk
import com.example.ui.theme.AccentRewardGoldSoft
import com.example.ui.theme.AccentSleepPurple
import com.example.ui.theme.AccentSleepPurpleDark
import com.example.ui.theme.AccentSleepPurpleSoft
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.AccentWaterBlueDark
import com.example.ui.theme.AccentWaterBlueSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubPageScaffold(
    title: String,
    subtitle: String,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    Row {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = PureWhite
                            )
                        }
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = PureWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurakshaGreen)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun WaterTrackerScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onUpdateWater: (Int) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    SubPageScaffold(
        title = strings.waterTitle,
        subtitle = strings.waterTeluguPrompt,
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) {
        val progress = (uiState.waterGlasses.toFloat() / uiState.waterGoal).coerceIn(0f, 1f)
        val goalComplete = uiState.waterGlasses >= uiState.waterGoal

        AccentLeftBorderCard(
            accentColor = AccentWaterBlue,
            cornerRadius = 22.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 20.dp, top = 20.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimatedWaterGlassVisual(
                    fillRatio = progress,
                    isComplete = goalComplete
                )

                Text(
                    text = "Today: ${uiState.waterGlasses} / ${uiState.waterGoal} Glasses",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AccentWaterBlueDark,
                    modifier = Modifier.testTag("water_count_text")
                )

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AccentWaterBlue,
                    trackColor = AccentWaterBlueSoft
                )

                Text(
                    text = "${strings.waterTeluguPrompt} • 8 Glasses = +5 Coins",
                    style = MaterialTheme.typography.titleSmall,
                    color = AccentWaterBlueDark
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onUpdateWater(-1) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AccentWaterBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentWaterBlueDark)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("-1 Glass")
                    }
                    Button(
                        onClick = { onUpdateWater(1) },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .testTag("water_add_glass_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentWaterBlue,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Add Glass")
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = goalComplete,
            enter = fadeIn() + scaleIn()
        ) {
            AccentLeftBorderCard(
                accentColor = AccentWaterBlue,
                cornerRadius = 20.dp,
                modifier = Modifier.testTag("water_complete_card")
            ) {
                Row(
                    modifier = Modifier.padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(AccentWaterBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Target Complete! 8/8 Glasses = +5 Coins 💧🎉",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AccentWaterBlueDark
                        )
                        Text(
                            text = "Shabash! Ee roju hydration goal complete chesaru.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedWaterGlassVisual(
    fillRatio: Float,
    isComplete: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waterWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Box(
        modifier = Modifier.size(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 4.dp.toPx()
            drawCircle(
                color = AccentWaterBlueSoft,
                radius = radius
            )
            if (fillRatio > 0f) {
                val waterTopY = size.height * (1f - fillRatio.coerceIn(0f, 1f))
                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, waterTopY)
                    val steps = 20
                    for (i in 0..steps) {
                        val x = (i / steps.toFloat()) * size.width
                        val waveOffset = sin(wavePhase + i * 0.5f) * 5.dp.toPx()
                        lineTo(x, (waterTopY + waveOffset).coerceIn(0f, size.height))
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(
                    path = path,
                    color = if (isComplete) AccentWaterBlue else Color(0xFF42A5F5)
                )
            }
            drawCircle(
                color = AccentWaterBlue,
                radius = radius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
            )
        }
        Icon(
            imageVector = Icons.Rounded.WaterDrop,
            contentDescription = "Water Drinking Celebration",
            tint = if (fillRatio > 0.35f) PureWhite else AccentWaterBlue,
            modifier = Modifier.size(42.dp)
        )
    }
}

@Composable
fun SleepTrackerScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onLogSleep: (Float, String) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var draftHours by remember(uiState.sleepHours) { mutableFloatStateOf(uiState.sleepHours) }
    var selectedSchedule by remember(uiState.sleepTimeRange) { mutableStateOf(uiState.sleepTimeRange) }
    val schedules = listOf("10 PM - 6 AM", "10:30 PM - 6:30 AM", "11 PM - 6 AM")

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sleepStars")
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starPulse"
    )

    SubPageScaffold(
        title = strings.sleepTitle,
        subtitle = strings.sleepTeluguPrompt,
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) {
        AccentLeftBorderCard(
            accentColor = AccentSleepPurple,
            cornerRadius = 22.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 20.dp, top = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(AccentSleepPurpleSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = "Moon Icon",
                            tint = AccentSleepPurple,
                            modifier = Modifier.size((32 * (0.9f + 0.1f * starPulse)).dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Last Night: ${formatSleepHours(draftHours)} Hours",
                            style = MaterialTheme.typography.headlineSmall,
                            color = AccentSleepPurpleDark,
                            modifier = Modifier.testTag("sleep_hours_text")
                        )
                        Text(
                            text = "Target: 7-8 Hours • +5 Coins",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentSleepPurple
                        )
                    }
                }

                // Purple Progress Bar toward 8-hour sleep target
                LinearProgressIndicator(
                    progress = { (draftHours / 8.0f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("sleep_progress_bar"),
                    color = AccentSleepPurple,
                    trackColor = AccentSleepPurpleSoft
                )

                // Sleep Time: 10 PM - 6 AM with Purple Moon Icon
                Surface(
                    color = AccentSleepPurpleSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AccentSleepPurple.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = "Moon",
                            tint = AccentSleepPurple
                        )
                        Column {
                            Text(
                                text = "Sleep Time: $selectedSchedule",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AccentSleepPurpleDark
                            )
                            Text(
                                text = "Manchi Nidra = Manchi Arogyam",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    schedules.forEach { slot ->
                        FilterChip(
                            selected = selectedSchedule == slot,
                            onClick = { selectedSchedule = slot },
                            label = {
                                Text(
                                    text = slot,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentSleepPurpleSoft,
                                selectedLabelColor = AccentSleepPurpleDark
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Slider(
                    value = draftHours,
                    onValueChange = { raw ->
                        draftHours = kotlin.math.round(raw * 2f) / 2f
                    },
                    valueRange = 4f..10f,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentSleepPurple,
                        activeTrackColor = AccentSleepPurple,
                        inactiveTrackColor = AccentSleepPurpleSoft
                    )
                )

                Button(
                    onClick = { onLogSleep(draftHours, selectedSchedule) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("log_sleep_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentSleepPurple,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Sleep", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.sleepRewardClaimed || (uiState.sleepHours in 7.0f..8.5f),
            enter = fadeIn() + scaleIn()
        ) {
            AccentLeftBorderCard(
                accentColor = AccentSleepPurple,
                cornerRadius = 20.dp,
                modifier = Modifier.testTag("sleep_complete_card")
            ) {
                Row(
                    modifier = Modifier.padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(AccentSleepPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = "Sleeping Celebration",
                            tint = PureWhite,
                            modifier = Modifier.size((28 * (0.85f + 0.15f * starPulse)).dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Target Complete! 7-8 Hours = +5 Coins 🌙✨",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AccentSleepPurpleDark
                        )
                        Text(
                            text = "Manchi Nidra = Manchi Arogyam! Morning walk ki full energy ready.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

private fun formatSleepHours(hours: Float): String {
    return if (hours % 1f == 0f) hours.toInt().toString() else String.format(Locale.US, "%.1f", hours)
}

@Composable
fun ChallengesScreen(
    uiState: WalkSurakshaUiState,
    onUpdateWeeklyGoal: (Int) -> Unit,
    onAddSteps: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    var showWeeklyGoalDialog by remember { mutableStateOf(false) }

    if (showWeeklyGoalDialog) {
        WeeklyGoalPickerDialog(
            currentGoal = uiState.weeklyStepGoal,
            onDismiss = { showWeeklyGoalDialog = false },
            onSaveGoal = {
                onUpdateWeeklyGoal(it)
                showWeeklyGoalDialog = false
            }
        )
    }

    SubPageScaffold(
        title = "Challenges & Weekly Goal",
        subtitle = "Weekly Step Target + Bonus Coins",
        onOpenDrawer = onOpenDrawer,
        onBack = onBack
    ) {
        WeeklyGoalProgressRingCard(
            uiState = uiState,
            onEditGoalClick = { showWeeklyGoalDialog = true },
            accentColor = AccentChallengesPink
        )

        WeeklySummaryChartCard(
            metrics = uiState.last7DaysMetrics,
            totalSteps = uiState.weeklyTotalSteps,
            totalDistanceKm = uiState.weeklySummaryTotalDistanceKm,
            totalCalories = uiState.weeklySummaryTotalCalories,
            accentColor = AccentChallengesPink
        )

        WalkSurakshaCatalog.challenges.forEach { challenge ->
            val progress = (uiState.weeklyTotalSteps.toFloat() / challenge.targetSteps).coerceIn(0f, 1f)
            AccentLeftBorderCard(
                accentColor = AccentChallengesPink,
                cornerRadius = 18.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = AccentChallengesPink
                            )
                            Text(
                                text = challenge.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AccentChallengesPinkDark
                            )
                        }
                        Surface(color = AccentChallengesPinkSoft, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "+${challenge.rewardCoins} Coins",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AccentChallengesPinkDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = challenge.descriptionTenglish,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = AccentChallengesPink,
                        trackColor = AccentChallengesPinkSoft
                    )
                }
            }
        }

        Button(
            onClick = { onAddSteps(1000) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentChallengesPink,
                contentColor = PureWhite
            )
        ) {
            Text("+1,000 Steps Walk Log")
        }
    }
}

@Composable
fun RewardScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onRedeemVoucher: (VoucherItem) -> Unit,
    onDismissVoucherCelebration: () -> Unit,
    onClaimVoucherShareBonus: (String) -> Unit,
    onOpenRewardAd: () -> Unit,
    onNavigateRefer: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    val celebratedVoucher = uiState.lastRedeemedVoucher
    if (celebratedVoucher != null) {
        VoucherRedeemedCelebrationDialog(
            voucher = celebratedVoucher,
            celebrationText = strings.redeemCelebrationText,
            shareBonusClaimed = uiState.voucherShareRewardedIds.contains(celebratedVoucher.id),
            onCopyCode = {
                clipboard.setText(AnnotatedString(celebratedVoucher.code))
                scope.launch { snackbarHostState.showSnackbar("Voucher code ${celebratedVoucher.code} copied!") }
            },
            onShareWhatsApp = {
                SafetyLocationHelper.launchWhatsAppOrShare(
                    context = context,
                    message = "🎉 ${strings.redeemCelebrationText} Naaku ${celebratedVoucher.brand} (Rs ${celebratedVoucher.valueRs}) FREE voucher vachindhi Walk & Suraksha lo! Code: ${celebratedVoucher.code}",
                    chooserTitle = "Share Voucher on WhatsApp"
                )
                onClaimVoucherShareBonus(celebratedVoucher.id)
            },
            onDismiss = onDismissVoucherCelebration
        )
    }

    SubPageScaffold(
        title = "${strings.redeemPageTitlePrefix}: ${uiState.coins}",
        subtitle = "Gift Vouchers Only • Amazon, Flipkart, Recharge, Checkup, Zomato",
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) {
        AccentLeftBorderCard(
            accentColor = AccentRewardGold,
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AccentRewardGoldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "Gold Coins",
                            tint = AccentRewardGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "${strings.redeemPageTitlePrefix}: ${uiState.coins}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = AccentRewardGoldInk,
                        modifier = Modifier.testTag("redeem_title_coins")
                    )
                }
                Text(
                    text = "Gift Vouchers maatrame — Meeru walk & quiz tho gelichina coins tho vouchers redeem cheyandi!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onOpenRewardAd,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentRewardGold),
                    modifier = Modifier.testTag("reward_watch_ad_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = AccentRewardGoldInk, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.watchAdGetCoins, color = AccentRewardGoldInk)
                }
            }
        }

        WalkSurakshaCatalog.voucherCatalog.forEach { voucher ->
            val redeemedCode = uiState.redeemedVoucherCodes[voucher.id]
            val shareBonusDone = uiState.voucherShareRewardedIds.contains(voucher.id)
            AccentLeftBorderCard(
                accentColor = AccentRewardGold,
                cornerRadius = 18.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = voucher.brand,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = voucher.titleTenglish,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AccentRewardGoldInk
                            )
                        }
                        Surface(color = AccentRewardGoldSoft, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "${voucher.costCoins} Coins",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = AccentRewardGoldInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (redeemedCode != null) {
                        Surface(
                            color = AccentRewardGoldSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AccentRewardGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🎉 ${strings.redeemCelebrationText}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = AccentRewardGoldInk
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AccentRewardGoldInk)
                                        Text(
                                            text = redeemedCode,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = AccentRewardGoldInk
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(redeemedCode))
                                            scope.launch { snackbarHostState.showSnackbar("Voucher code copied!") }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy")
                                    }
                                }
                                Button(
                                    onClick = {
                                        SafetyLocationHelper.launchWhatsAppOrShare(
                                            context = context,
                                            message = "🎉 ${strings.redeemCelebrationText} ${voucher.brand} Code: $redeemedCode",
                                            chooserTitle = "Share WhatsApp"
                                        )
                                        onClaimVoucherShareBonus(voucher.id)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentRewardGold,
                                        contentColor = AccentQuizYellowButtonText
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (shareBonusDone) "Shared on WhatsApp ✓" else "Share WhatsApp (+5 Coins)")
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { onRedeemVoucher(voucher) },
                            enabled = uiState.coins >= voucher.costCoins,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("redeem_btn_${voucher.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentRewardGold,
                                contentColor = AccentQuizYellowButtonText
                            )
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.coins >= voucher.costCoins) {
                                    "Redeem (${voucher.costCoins} Coins)"
                                } else {
                                    "Need ${voucher.costCoins - uiState.coins} more Coins"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onNavigateRefer,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AccentRewardGold)
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, tint = AccentRewardGoldInk)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refer & Earn +50 Coins", color = AccentRewardGoldInk)
        }
    }
}

@Composable
private fun VoucherRedeemedCelebrationDialog(
    voucher: VoucherItem,
    celebrationText: String,
    shareBonusClaimed: Boolean,
    onCopyCode: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voucherConfetti")
    val fallProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200)),
        label = "voucherConfettiFall"
    )
    val giftScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "giftBounce"
    )
    val confetti = remember {
        List(24) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat(),
                listOf(SurakshaGreen, SurakshaOrange, Color(0xFFFFD600), Color(0xFFE91E63))[it % 4]
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(2.dp, SurakshaOrange)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    confetti.forEachIndexed { idx, (xFrac, offset, color) ->
                        val y = ((fallProgress + offset) % 1f) * size.height
                        val x = xFrac * size.width
                        rotate(fallProgress * 360f + idx * 15f, pivot = Offset(x, y)) {
                            drawRoundRect(
                                color = color.copy(alpha = 0.7f),
                                topLeft = Offset(x, y),
                                size = Size(10f, 18f),
                                cornerRadius = CornerRadius(3f, 3f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size((72 * giftScale).dp)
                            .clip(CircleShape)
                            .background(SurakshaOrangeSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = SurakshaOrange, modifier = Modifier.size(40.dp))
                    }

                    Text(
                        text = celebrationText,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = SurakshaGreenDark
                    )

                    Text(
                        text = "${voucher.brand} • Rs ${voucher.valueRs} FREE",
                        style = MaterialTheme.typography.titleMedium,
                        color = SurakshaOrange
                    )

                    Surface(
                        color = SurakshaGreenSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, SurakshaGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(voucher.code, style = MaterialTheme.typography.titleLarge, color = SurakshaGreenDark)
                            OutlinedButton(onClick = onCopyCode) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy")
                            }
                        }
                    }

                    Button(
                        onClick = onShareWhatsApp,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (shareBonusClaimed) "Share WhatsApp ✓" else "Share WhatsApp = +5 Coins")
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, SurakshaOrange)
                    ) {
                        Text("Close", color = SurakshaOrange)
                    }
                }
            }
        }
    }
}


@Composable
fun ReferEarnScreen(
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val referralCode = "SURAKSHA145"

    SubPageScaffold(
        title = "Refer & Earn",
        subtitle = "Friends ni invite cheste iddariki ₹50 FREE Voucher",
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) {
        AccentLeftBorderCard(
            accentColor = SurakshaOrange,
            cornerRadius = 22.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 20.dp, top = 20.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Share & Earn +50 Coins = ₹50 Voucher FREE!",
                    style = MaterialTheme.typography.titleLarge,
                    color = SurakshaGreenDark
                )
                Text(
                    text = "Mee friend ee code tho Walk & Suraksha join ayyi first 2,000 steps nadiste, meeku & mee friend ki iddariki +50 Coins gift voucher vastundi!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = SurakshaOrangeSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, SurakshaOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mee Referral Code",
                                style = MaterialTheme.typography.labelSmall,
                                color = SurakshaOrange
                            )
                            Text(
                                text = referralCode,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(referralCode))
                                scope.launch { snackbarHostState.showSnackbar("Code $referralCode copied!") }
                            }
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy code", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy")
                        }
                    }
                }

                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Namaste! Walk & Suraksha - RevInsure lo join avvandi. Daily walk chesi FREE gift vouchers gelavandi! Na code: $referralCode"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Refer Friends"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("refer_share_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SurakshaOrange,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share with Friends")
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDestination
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
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.RefGoldInk
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

private val BreathAquaRing = Color(0xFF38BDF8)
private val BreathTealRing = Color(0xFF14B8A6)
private val BreathGlassBg = Color(0xFF0B4631)
private val BreathStopDarkBg = Color(0xFF0A3323)
private val TipCreamBg = Color(0xFFFDFBF2)
private val TipGoldIconBg = Color(0xFFFEF3C7)

private enum class BreathingStage(
    val headline: String,
    val subText: String
) {
    INHALE("Breathe In...", "Lungs expanding • Feel the calm"),
    HOLD("Hold Gently...", "Keep still • Mind calming down"),
    EXHALE("Breathe Out...", "Releasing tension • Feel lighter"),
    PAUSED("Session Paused", "Tap Resume when ready to continue"),
    COMPLETED("Session Complete!", "Great focus • Calm restored")
}

@Composable
fun BreathingTrackerScreen(
    statusBannerMessage: String? = null,
    onSessionCompleted: (earnedCoins: Int, calmScore: Int) -> Unit,
    onDismissBanner: () -> Unit = {},
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var sessionDurationSec by remember { mutableIntStateOf(300) } // 05:00 default
    var remainingSec by remember { mutableIntStateOf(300) }
    var isRunning by remember { mutableStateOf(true) }
    var isCompleted by remember { mutableStateOf(false) }

    var inhaleSec by remember { mutableIntStateOf(4) }
    var holdSec by remember { mutableIntStateOf(4) }
    var exhaleSec by remember { mutableIntStateOf(6) }

    var stage by remember { mutableStateOf(BreathingStage.INHALE) }
    var stageElapsedSec by remember { mutableIntStateOf(0) }
    var stageTotalSec by remember { mutableIntStateOf(4) }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var showStopConfirmDialog by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }

    val cycleLengthSec = (inhaleSec + holdSec + exhaleSec).coerceAtLeast(1)
    val breathsPerMin = (60f / cycleLengthSec).toInt().coerceIn(4, 12)
    val elapsedSec = (sessionDurationSec - remainingSec).coerceAtLeast(0)
    val calmScore = (92 + (elapsedSec / 38)).coerceIn(92, 99)

    val cycleProgress = remember(stage, stageElapsedSec, stageTotalSec) {
        when (stage) {
            BreathingStage.INHALE -> ((stageElapsedSec + 1).toFloat() / stageTotalSec.coerceAtLeast(1)).coerceIn(0.15f, 1f)
            BreathingStage.HOLD -> 1f
            BreathingStage.EXHALE -> (1f - ((stageElapsedSec).toFloat() / stageTotalSec.coerceAtLeast(1))).coerceIn(0.15f, 1f)
            BreathingStage.PAUSED -> 0.5f
            BreathingStage.COMPLETED -> 1f
        }
    }

    val sessionProgress = remember(remainingSec, sessionDurationSec) {
        if (sessionDurationSec <= 0) 0f
        else ((sessionDurationSec - remainingSec).toFloat() / sessionDurationSec.toFloat()).coerceIn(0.12f, 1f)
    }

    val circleScale by animateFloatAsState(
        targetValue = when {
            !isRunning -> 0.78f
            stage == BreathingStage.INHALE -> 1.0f
            stage == BreathingStage.HOLD -> 1.04f
            stage == BreathingStage.EXHALE -> 0.68f
            else -> 0.84f
        },
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "breathCircleScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "breathAmbient")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breathWavePhase"
    )
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathAuraAlpha"
    )

    fun finishSessionAndReward() {
        isRunning = false
        isCompleted = true
        stage = BreathingStage.COMPLETED
        showCompletionDialog = true
        onSessionCompleted(20, calmScore)
    }

    // Real 1-second session & 4-4-6 breathing phase loop
    LaunchedEffect(isRunning, isCompleted, inhaleSec, holdSec, exhaleSec) {
        if (!isRunning || isCompleted) return@LaunchedEffect
        var cycleTick = 0
        while (isRunning && remainingSec > 0) {
            val posInCycle = cycleTick % cycleLengthSec
            when {
                posInCycle < inhaleSec -> {
                    stage = BreathingStage.INHALE
                    stageElapsedSec = posInCycle
                    stageTotalSec = inhaleSec
                }
                posInCycle < inhaleSec + holdSec -> {
                    stage = BreathingStage.HOLD
                    stageElapsedSec = posInCycle - inhaleSec
                    stageTotalSec = holdSec
                }
                else -> {
                    stage = BreathingStage.EXHALE
                    stageElapsedSec = posInCycle - inhaleSec - holdSec
                    stageTotalSec = exhaleSec
                }
            }
            delay(1000L)
            if (isRunning && remainingSec > 0) {
                remainingSec -= 1
                cycleTick += 1
            }
        }
        if (isRunning && remainingSec <= 0) {
            finishSessionAndReward()
        }
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBannerMessage)
            onDismissBanner()
        }
    }

    // Dialogs
    if (showCompletionDialog) {
        AlertDialog(
            onDismissRequest = { showCompletionDialog = false },
            containerColor = PureWhite,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = RefGold, modifier = Modifier.size(28.dp))
                    Text(
                        text = "Session Complete!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = RefGoldCardBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, RefGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Great Job! You earned +20 Coins",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = RefGoldInk,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Calm Score: $calmScore / 100",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep
                            )
                        }
                    }
                    Text(
                        text = "Daily 5-minute breathing improves focus, lowers stress, and supports heart health.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCompletionDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeBright, contentColor = LimeDeepInk),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("breathing_complete_ok_button")
                ) {
                    Text("Awesome!", fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    if (showStopConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showStopConfirmDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Finish Breathing Session?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Text(
                    text = "You can complete the session now to record your Calm Score ($calmScore / 100) and earn +20 Coins, or reset back to 05:00.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStopConfirmDialog = false
                        finishSessionAndReward()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeBright, contentColor = LimeDeepInk)
                ) {
                    Text("Finish (+20 Coins)", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showStopConfirmDialog = false
                        isRunning = false
                        isCompleted = false
                        remainingSec = sessionDurationSec
                        stage = BreathingStage.PAUSED
                    }
                ) {
                    Text("Reset Timer", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Breathing Session Settings",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Session Duration",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenDeep
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(180 to "3 min", 300 to "5 min", 600 to "10 min").forEach { (sec, label) ->
                            FilterChip(
                                selected = sessionDurationSec == sec,
                                onClick = {
                                    sessionDurationSec = sec
                                    remainingSec = sec
                                    isCompleted = false
                                    isRunning = true
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LimeSoft,
                                    selectedLabelColor = ForestGreenDeep
                                ),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }

                    Text(
                        text = "Breathing Rhythm",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenDeep
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple(4, 4, 6) to "Calm Balance (4s • 4s • 6s)",
                            Triple(4, 7, 8) to "Deep Sleep (4s • 7s • 8s)",
                            Triple(4, 4, 4) to "Box Focus (4s • 4s • 4s)"
                        ).forEach { (rhythm, title) ->
                            val selected = inhaleSec == rhythm.first && holdSec == rhythm.second && exhaleSec == rhythm.third
                            Surface(
                                onClick = {
                                    inhaleSec = rhythm.first
                                    holdSec = rhythm.second
                                    exhaleSec = rhythm.third
                                },
                                color = if (selected) LimeSoft else ForestGreenSoft,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) LimeBright else ForestGreenBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ForestGreenDeep,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            showSettingsDialog = false
                            finishSessionAndReward()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Complete Session Now (+20 Coins)", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSettingsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeBright, contentColor = LimeDeepInk)
                ) {
                    Text("Done", fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Calm Breathing Guide",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "1. Sit Comfortably" to "Keep your back straight, shoulders relaxed, and eyes gently closed.",
                        "2. Breathe In (${inhaleSec}s)" to "Inhale slowly and deeply through your nose so your belly rises.",
                        "3. Hold (${holdSec}s)" to "Hold softly without tension to let oxygen absorb calmly.",
                        "4. Breathe Out (${exhaleSec}s)" to "Exhale steadily through your mouth, letting stress melt away."
                    ).forEach { (stepTitle, desc) ->
                        Surface(
                            color = ForestGreenSoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(stepTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreenDeep)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGuideDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeBright, contentColor = LimeDeepInk)
                ) {
                    Text("Got It", fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        bottomBar = {
            BreathingBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onBreatheClick = {},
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
                        colors = listOf(
                            ForestGreenDeep,
                            ForestGreenMid,
                            ForestGreenPrimary
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. TOP BAR: Back + "Breathing Tracker" + Settings icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = PureWhite,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("breathing_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = "Breathing Tracker",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            ),
                            color = PureWhite
                        )

                        Surface(
                            onClick = { showSettingsDialog = true },
                            shape = CircleShape,
                            color = PureWhite.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("breathing_settings_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Breathing Settings",
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Sub-text: "Calm Mind, Healthy Life" + "Live Session" badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = LimeBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Calm Mind, Healthy Life",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = PureWhite.copy(alpha = 0.92f)
                            )
                        }

                        Surface(
                            color = PureWhite.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCompleted -> RefGold
                                                isRunning -> EmeraldProgress
                                                else -> LimeAccent
                                            }
                                        )
                                )
                                Text(
                                    text = when {
                                        isCompleted -> "Completed"
                                        isRunning -> "Live Session"
                                        else -> "Paused"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    // 2. MIDDLE: Big Breathing Circle Animation with Meditating Person + 4s Inhale / Hold / 6s Exhale
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("breathing_circle_hero"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.size(262.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BreathingConcentricCircleCanvas(
                                circleScale = circleScale,
                                auraAlpha = auraAlpha,
                                cycleProgress = cycleProgress,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Top Text: "4s\nInhale"
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 6.dp)
                            ) {
                                Text(
                                    text = "${inhaleSec}s\nInhale",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 14.sp
                                    ),
                                    color = if (stage == BreathingStage.INHALE) LimeBright else PureWhite,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Right Text: "Hold"
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 6.dp)
                            ) {
                                Text(
                                    text = "${holdSec}s\nHold",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 14.sp
                                    ),
                                    color = if (stage == BreathingStage.HOLD) LimeBright else PureWhite,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Bottom Text: "6s\nExhale"
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 6.dp)
                            ) {
                                Text(
                                    text = "${exhaleSec}s\nExhale",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 14.sp
                                    ),
                                    color = if (stage == BreathingStage.EXHALE) LimeBright else PureWhite,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Below Circle: "Breathe In..." + "Lungs expanding • Feel the calm" + Progress bar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val activeStage = if (!isRunning && !isCompleted) BreathingStage.PAUSED else stage
                        Text(
                            text = activeStage.headline,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 27.sp
                            ),
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = activeStage.subText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Glowing horizontal progress bar with bright marker dot
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(PureWhite.copy(alpha = 0.2f))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(sessionProgress)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(listOf(EmeraldProgress, LimeBright))
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(sessionProgress),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(PureWhite)
                                        .border(2.dp, LimeBright, CircleShape)
                                )
                            }
                        }
                    }

                    // Completion Banner Card ("Great Job! You earned +20 Coins" + Calm Score)
                    AnimatedVisibility(
                        visible = isCompleted,
                        enter = fadeIn() + scaleIn()
                    ) {
                        Surface(
                            color = RefGoldCardBg,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, RefGold),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("breathing_completion_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(RefGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "Session Reward",
                                        tint = ForestGreenDeep,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Great Job! You earned +20 Coins",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RefGoldInk
                                    )
                                    Text(
                                        text = "Calm Score: $calmScore / 100 • Mind & Heart Refreshed",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ForestGreenDeep
                                    )
                                }
                            }
                        }
                    }

                    // 3. THREE METRIC CARDS: Breaths Per Minute 6 /min, Session Timer Remaining 05:00, Calm Score 92 /100
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BreathingStatCard(
                            icon = Icons.Rounded.Air,
                            iconTint = LimeBright,
                            topSubtitle = null,
                            bigValue = "$breathsPerMin",
                            unitSuffix = "/min",
                            bottomLabel = "Breaths Per Minute",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("breathing_bpm_card")
                        )
                        BreathingStatCard(
                            icon = Icons.Rounded.Schedule,
                            iconTint = PureWhite,
                            topSubtitle = "Remaining",
                            bigValue = formatSecondsMmSs(remainingSec),
                            unitSuffix = "",
                            bottomLabel = "Session Timer",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("breathing_timer_card")
                        )
                        BreathingStatCard(
                            icon = Icons.Rounded.Favorite,
                            iconTint = EmeraldProgress,
                            topSubtitle = null,
                            bigValue = "$calmScore",
                            unitSuffix = "/100",
                            bottomLabel = "Calm Score",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("breathing_calm_score_card")
                        )
                    }

                    // 4. BUTTONS: Lime Green "Pause" button, Dark "Stop" button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isCompleted) {
                                    remainingSec = sessionDurationSec
                                    isCompleted = false
                                    isRunning = true
                                } else {
                                    isRunning = !isRunning
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LimeBright,
                                contentColor = LimeDeepInk
                            ),
                            shape = RoundedCornerShape(18.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("breathing_pause_resume_button")
                        ) {
                            Icon(
                                imageVector = if (isRunning && !isCompleted) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = LimeDeepInk
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isCompleted -> "Restart"
                                    isRunning -> "Pause"
                                    else -> "Resume"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }

                        Surface(
                            onClick = {
                                if (!isCompleted) {
                                    isRunning = false
                                    showStopConfirmDialog = true
                                }
                            },
                            color = BreathStopDarkBg,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("breathing_stop_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = null,
                                    tint = PureWhite
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Stop",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    // 5. BREATH WAVE GRAPH: Deep • Slow • Relaxed with wave line
                    Surface(
                        color = BreathGlassBg.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("breath_wave_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Breath Wave",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Text(
                                    text = "Deep • Slow • Relaxed",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = LimeBright
                                )
                            }

                            BreathWaveGraphCanvas(
                                phase = if (isRunning) wavePhase else 0.8f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                            )
                        }
                    }

                    // 6. CALM BREATHING GUIDE WHITE CARD - 4 Steps in a row
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calm_breathing_guide_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Spa,
                                        contentDescription = null,
                                        tint = ForestGreenPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Calm Breathing Guide",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ForestGreenDeep
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showGuideDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ForestGreenSoft,
                                        border = BorderStroke(1.dp, ForestGreenBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "View All",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ForestGreenDeep
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = "View all steps",
                                                tint = ForestGreenDeep,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 4 Steps in a row with dotted connectors
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                CalmGuideStepNode(
                                    stepNumber = 1,
                                    icon = Icons.Rounded.SelfImprovement,
                                    circleColor = ForestGreenDeep,
                                    badgeColor = ForestGreenPrimary,
                                    title = "Sit Comfortably",
                                    subtitle = "Back straight, eyes closed",
                                    modifier = Modifier.weight(1f)
                                )
                                DottedConnector()
                                CalmGuideStepNode(
                                    stepNumber = 2,
                                    icon = Icons.Rounded.Air,
                                    circleColor = BreathTealRing,
                                    badgeColor = EmeraldProgress,
                                    title = "Breathe In",
                                    subtitle = "Slowly through nose",
                                    modifier = Modifier.weight(1f)
                                )
                                DottedConnector()
                                CalmGuideStepNode(
                                    stepNumber = 3,
                                    icon = Icons.Rounded.Pause,
                                    circleColor = BreathAquaRing,
                                    badgeColor = EmeraldProgress,
                                    title = "Hold",
                                    subtitle = "Hold for 4 seconds",
                                    modifier = Modifier.weight(1f)
                                )
                                DottedConnector()
                                CalmGuideStepNode(
                                    stepNumber = 4,
                                    icon = Icons.Rounded.Spa,
                                    circleColor = LimeBright,
                                    badgeColor = ForestGreenPrimary,
                                    iconTint = ForestGreenDeep,
                                    title = "Breathe Out",
                                    subtitle = "Gently through mouth",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 7. TIP OF THE DAY CARD
                    Surface(
                        color = TipCreamBg,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.55f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("breathing_tip_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = TipGoldIconBg,
                                shape = CircleShape,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = "Tip of the Day",
                                        tint = RefGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tip of the Day",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep
                                )
                                Text(
                                    text = "Practice 5 minutes daily for better focus, lower stress & improved heart health.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun BreathingConcentricCircleCanvas(
    circleScale: Float,
    auraAlpha: Float,
    cycleProgress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = size.minDimension * 0.45f

        // Outer ambient lime-aqua aura glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LimeBright.copy(alpha = auraAlpha * 0.65f),
                    BreathTealRing.copy(alpha = auraAlpha * 0.35f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = maxR * 1.15f
            ),
            radius = maxR * 1.15f,
            center = Offset(cx, cy)
        )

        // Outer dotted breath ring
        drawCircle(
            color = LimeBright.copy(alpha = 0.42f),
            radius = maxR * 0.94f,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
            )
        )

        // Expanding / shrinking main rings
        val ringRadius = maxR * 0.78f * circleScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BreathTealRing.copy(alpha = 0.42f),
                    ForestGreenPrimary.copy(alpha = 0.55f),
                    LimeBright.copy(alpha = 0.25f)
                ),
                center = Offset(cx, cy),
                radius = ringRadius
            ),
            radius = ringRadius,
            center = Offset(cx, cy)
        )

        drawCircle(
            color = LimeBright.copy(alpha = 0.85f),
            radius = ringRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.4.dp.toPx())
        )

        // Curved cycle progress arc around ring
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(LimeBright, BreathAquaRing, EmeraldProgress, LimeBright),
                center = Offset(cx, cy)
            ),
            startAngle = -90f,
            sweepAngle = 360f * cycleProgress,
            useCenter = false,
            topLeft = Offset(cx - maxR * 0.76f, cy - maxR * 0.76f),
            size = Size(maxR * 1.52f, maxR * 1.52f),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )

        // Inner meditating sanctuary disc
        val innerDiscR = maxR * 0.52f * (0.85f + 0.15f * circleScale)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ForestGreenMid, ForestGreenDeep),
                center = Offset(cx, cy),
                radius = innerDiscR
            ),
            radius = innerDiscR,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = PureWhite.copy(alpha = 0.4f),
            radius = innerDiscR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Meditating person silhouette + lotus inside center
        drawMeditatingSilhouette(
            center = Offset(cx, cy),
            scale = innerDiscR * 0.75f
        )
    }
}

private fun DrawScope.drawMeditatingSilhouette(center: Offset, scale: Float) {
    // Glowing halo behind head
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(LimeBright.copy(alpha = 0.35f), Color.Transparent),
            center = Offset(center.x, center.y - scale * 0.1f),
            radius = scale * 0.9f
        ),
        radius = scale * 0.9f,
        center = Offset(center.x, center.y - scale * 0.1f)
    )

    // Side gentle breath leaves
    val leftLeaf = Path().apply {
        moveTo(center.x - scale * 0.65f, center.y + scale * 0.25f)
        quadraticTo(center.x - scale * 0.95f, center.y - scale * 0.05f, center.x - scale * 0.75f, center.y - scale * 0.25f)
        quadraticTo(center.x - scale * 0.55f, center.y - scale * 0.05f, center.x - scale * 0.65f, center.y + scale * 0.25f)
        close()
    }
    drawPath(path = leftLeaf, color = LimeBright.copy(alpha = 0.8f))

    val rightLeaf = Path().apply {
        moveTo(center.x + scale * 0.65f, center.y + scale * 0.25f)
        quadraticTo(center.x + scale * 0.95f, center.y - scale * 0.05f, center.x + scale * 0.75f, center.y - scale * 0.25f)
        quadraticTo(center.x + scale * 0.55f, center.y - scale * 0.05f, center.x + scale * 0.65f, center.y + scale * 0.25f)
        close()
    }
    drawPath(path = rightLeaf, color = EmeraldProgress.copy(alpha = 0.8f))

    // Head
    drawCircle(
        color = PureWhite,
        radius = scale * 0.18f,
        center = Offset(center.x, center.y - scale * 0.50f)
    )

    // Torso & folded lotus arms/legs
    val bodyPath = Path().apply {
        moveTo(center.x, center.y - scale * 0.28f)
        lineTo(center.x + scale * 0.26f, center.y - scale * 0.05f)
        lineTo(center.x + scale * 0.44f, center.y + scale * 0.22f)
        lineTo(center.x + scale * 0.52f, center.y + scale * 0.36f)
        quadraticTo(center.x, center.y + scale * 0.48f, center.x - scale * 0.52f, center.y + scale * 0.36f)
        lineTo(center.x - scale * 0.44f, center.y + scale * 0.22f)
        lineTo(center.x - scale * 0.26f, center.y - scale * 0.05f)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(PureWhite, LimeSoft),
            startY = center.y - scale * 0.3f,
            endY = center.y + scale * 0.45f
        )
    )

    // Small glowing lotus seat at bottom
    val lotusPetalCenter = Path().apply {
        moveTo(center.x, center.y + scale * 0.42f)
        quadraticTo(center.x + scale * 0.16f, center.y + scale * 0.54f, center.x, center.y + scale * 0.68f)
        quadraticTo(center.x - scale * 0.16f, center.y + scale * 0.54f, center.x, center.y + scale * 0.42f)
        close()
    }
    drawPath(path = lotusPetalCenter, color = LimeBright)
}

@Composable
private fun BreathWaveGraphCanvas(
    phase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h * 0.56f

        // Baseline
        drawLine(
            color = PureWhite.copy(alpha = 0.14f),
            start = Offset(0f, midY),
            end = Offset(w, midY),
            strokeWidth = 1.dp.toPx()
        )

        val primaryWave = Path()
        val secondaryWave = Path()
        val fillWave = Path()

        val steps = 64
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = t * w
            val y1 = midY - sin(t * 2.8f * PI.toFloat() + phase) * (h * 0.32f)
            val y2 = midY - sin(t * 2.2f * PI.toFloat() + phase + 1.2f) * (h * 0.20f)
            if (i == 0) {
                primaryWave.moveTo(x, y1)
                secondaryWave.moveTo(x, y2)
                fillWave.moveTo(x, h)
                fillWave.lineTo(x, y1)
            } else {
                primaryWave.lineTo(x, y1)
                secondaryWave.lineTo(x, y2)
                fillWave.lineTo(x, y1)
            }
        }
        fillWave.lineTo(w, h)
        fillWave.close()

        drawPath(
            path = fillWave,
            brush = Brush.verticalGradient(
                colors = listOf(LimeBright.copy(alpha = 0.28f), Color.Transparent),
                startY = 0f,
                endY = h
            )
        )
        drawPath(
            path = secondaryWave,
            color = BreathTealRing.copy(alpha = 0.7f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = primaryWave,
            color = LimeBright,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun BreathingStatCard(
    icon: ImageVector,
    iconTint: Color,
    topSubtitle: String?,
    bigValue: String,
    unitSuffix: String,
    bottomLabel: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BreathGlassBg.copy(alpha = 0.88f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.16f)),
        modifier = modifier.height(94.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (topSubtitle != null) {
                Text(
                    text = topSubtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = PureWhite.copy(alpha = 0.75f),
                    maxLines = 1
                )
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = bottomLabel,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = bigValue,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = PureWhite,
                    maxLines = 1
                )
                if (unitSuffix.isNotEmpty()) {
                    Text(
                        text = unitSuffix,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = PureWhite.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                }
            }

            Text(
                text = bottomLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = PureWhite.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CalmGuideStepNode(
    stepNumber: Int,
    icon: ImageVector,
    circleColor: Color,
    badgeColor: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconTint: Color = PureWhite
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(50.dp)) {
            Surface(
                color = circleColor,
                shape = CircleShape,
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.Center)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Surface(
                color = badgeColor,
                shape = CircleShape,
                border = BorderStroke(1.5.dp, PureWhite),
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.TopEnd)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$stepNumber",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PureWhite
                    )
                }
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            ),
            color = InkPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp
            ),
            color = InkSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun DottedConnector() {
    Canvas(
        modifier = Modifier
            .width(12.dp)
            .padding(top = 24.dp)
            .height(2.dp)
    ) {
        drawLine(
            color = ForestGreenBorder,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
        )
    }
}

@Composable
private fun BreathingBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onBreatheClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    Surface(
        color = walkPalette.navBarSurface,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BreathingNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = false,
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_home_button")
            )
            BreathingNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = false,
                onClick = onActivityClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_activity_button")
            )
            BreathingNavTab(
                icon = Icons.Rounded.Spa,
                label = "Breathe",
                selected = true,
                onClick = onBreatheClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_breathe_button")
            )
            BreathingNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = false,
                onClick = onRewardsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_rewards_button")
            )
            BreathingNavTab(
                icon = Icons.Rounded.Person,
                label = "Profile",
                selected = false,
                onClick = onProfileClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_profile_button")
            )
        }
    }
}

@Composable
private fun BreathingNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkPalette = WalkTheme.colors
    val activeInk = if (walkPalette.isDark) LimeAccent else ForestGreenPrimary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            if (walkPalette.isDark) walkPalette.emeraldSoft else LimeAccent.copy(alpha = 0.28f)
        } else {
            Color.Transparent
        },
        modifier = modifier.height(52.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeInk else walkPalette.inkSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) activeInk else walkPalette.inkSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatSecondsMmSs(totalSec: Int): String {
    val clamped = totalSec.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

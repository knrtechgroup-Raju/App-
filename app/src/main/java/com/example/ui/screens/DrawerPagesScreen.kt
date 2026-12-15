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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import kotlin.random.Random
import com.example.data.AppDestination
import com.example.data.FamilyMemberUi
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VoucherItem
import com.example.data.WalkSurakshaCatalog
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.AccentRewardGold
import com.example.ui.theme.AccentRewardGoldInk
import com.example.ui.theme.AccentSleepPurple
import com.example.ui.theme.AccentSleepPurpleDark
import com.example.ui.theme.AccentSleepPurpleSoft
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.AccentWaterBlueDark
import com.example.ui.theme.AccentWaterBlueSoft
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldBorder
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.RefOrange
import com.example.ui.theme.SoftLightYellow
import com.example.ui.theme.StepWinGreen
import com.example.ui.theme.StepWinGreenBorder
import com.example.ui.theme.StepWinGreenDark
import com.example.ui.theme.StepWinGreenLight
import com.example.ui.theme.StepWinGreenSoft
import com.example.ui.theme.StepWinOrange
import com.example.ui.theme.StepWinOrangeBorder
import com.example.ui.theme.StepWinYellow
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.sin

@Composable
private fun SubPageScaffold(
    title: String,
    subtitle: String,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    coins: Int? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    bottomBar: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onBack)
    val walkPalette = WalkTheme.colors

    Scaffold(
        containerColor = walkPalette.canvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(walkPalette.heroTop, walkPalette.heroMid)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
                        color = PureWhite.copy(alpha = 0.16f),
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

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (coins != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, walkPalette.goldAccent.copy(alpha = 0.55f)),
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
                                        .background(walkPalette.goldAccent),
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
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onOpenDrawer,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.16f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open menu",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(walkPalette.canvasBg)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    content()
                    Spacer(modifier = Modifier.height(8.dp))
                }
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
        val walkPalette = WalkTheme.colors
        val progress = (uiState.waterGlasses.toFloat() / uiState.waterGoal).coerceIn(0f, 1f)
        val goalComplete = uiState.waterGlasses >= uiState.waterGoal
        val waterTitleColor = if (walkPalette.isDark) Color(0xFF7DD3FC) else AccentWaterBlueDark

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
                    color = waterTitleColor,
                    modifier = Modifier.testTag("water_count_text")
                )

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AccentWaterBlue,
                    trackColor = if (walkPalette.isDark) AccentWaterBlue.copy(alpha = 0.22f) else AccentWaterBlueSoft
                )

                Text(
                    text = "${strings.waterTeluguPrompt} • 8 Glasses = +5 Coins",
                    style = MaterialTheme.typography.titleSmall,
                    color = walkPalette.inkSecondary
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
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = waterTitleColor)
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
                            color = waterTitleColor
                        )
                        Text(
                            text = "Shabash! Ee roju hydration goal complete chesaru.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = walkPalette.inkPrimary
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
        val walkPalette = WalkTheme.colors
        val sleepInk = if (walkPalette.isDark) Color(0xFFC4B5FD) else AccentSleepPurpleDark
        val sleepSoftBg = if (walkPalette.isDark) AccentSleepPurple.copy(alpha = 0.2f) else AccentSleepPurpleSoft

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
                            .background(sleepSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = "Moon Icon",
                            tint = if (walkPalette.isDark) Color(0xFFC4B5FD) else AccentSleepPurple,
                            modifier = Modifier.size((32 * (0.9f + 0.1f * starPulse)).dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Last Night: ${formatSleepHours(draftHours)} Hours",
                            style = MaterialTheme.typography.headlineSmall,
                            color = sleepInk,
                            modifier = Modifier.testTag("sleep_hours_text")
                        )
                        Text(
                            text = "Target: 7-8 Hours • +5 Coins",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (walkPalette.isDark) Color(0xFFA78BFA) else AccentSleepPurple
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { (draftHours / 8.0f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("sleep_progress_bar"),
                    color = AccentSleepPurple,
                    trackColor = sleepSoftBg
                )

                Surface(
                    color = sleepSoftBg,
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
                            tint = sleepInk
                        )
                        Column {
                            Text(
                                text = "Sleep Time: $selectedSchedule",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = sleepInk
                            )
                            Text(
                                text = "Manchi Nidra = Manchi Arogyam",
                                style = MaterialTheme.typography.bodyMedium,
                                color = walkPalette.inkSecondary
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
                                selectedContainerColor = sleepSoftBg,
                                selectedLabelColor = sleepInk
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
                        inactiveTrackColor = sleepSoftBg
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
                            color = sleepInk
                        )
                        Text(
                            text = "Manchi Nidra = Manchi Arogyam! Morning walk ki full energy ready.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = walkPalette.inkPrimary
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

private enum class ReportRangeTab(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month")
}

@Composable
fun ChallengesScreen(
    uiState: WalkSurakshaUiState,
    onUpdateWeeklyGoal: (Int) -> Unit,
    onAddSteps: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    var showWeeklyGoalDialog by remember { mutableStateOf(false) }
    var selectedRange by remember { mutableStateOf(ReportRangeTab.WEEK) }
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }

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

    val rangeSteps: Int
    val rangeCalories: Int
    val rangeCoins: Int
    val chartBars: List<Pair<String, Int>>

    when (selectedRange) {
        ReportRangeTab.DAY -> {
            rangeSteps = uiState.todaySteps
            rangeCalories = (uiState.todaySteps * 0.0448f).toInt()
            rangeCoins = (uiState.todaySteps / 100).coerceAtLeast(15)
            chartBars = listOf(
                "6a" to (uiState.todaySteps * 0.14f).toInt(),
                "9a" to (uiState.todaySteps * 0.34f).toInt(),
                "12p" to (uiState.todaySteps * 0.18f).toInt(),
                "3p" to (uiState.todaySteps * 0.12f).toInt(),
                "6p" to (uiState.todaySteps * 0.22f).toInt()
            )
        }
        ReportRangeTab.WEEK -> {
            rangeSteps = uiState.weeklyTotalSteps
            rangeCalories = (uiState.weeklyTotalSteps * 0.0436f).toInt()
            rangeCoins = uiState.coins
            val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            chartBars = uiState.last7DaysMetrics.mapIndexed { idx, metric ->
                dayLabels.getOrElse(idx) { metric.dayShortLabel } to metric.steps
            }
        }
        ReportRangeTab.MONTH -> {
            rangeSteps = uiState.weeklyTotalSteps * 4 + uiState.todaySteps
            rangeCalories = (rangeSteps * 0.0436f).toInt()
            rangeCoins = uiState.coins * 4
            chartBars = listOf(
                "W1" to (uiState.weeklyTotalSteps * 0.88f).toInt(),
                "W2" to (uiState.weeklyTotalSteps * 1.05f).toInt(),
                "W3" to (uiState.weeklyTotalSteps * 0.94f).toInt(),
                "W4" to uiState.weeklyTotalSteps
            )
        }
    }

    val maxBarValue = (chartBars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val highestIndex = chartBars.indices.maxByOrNull { chartBars[it].second } ?: 0

    var selectedChallengeTab by remember { mutableStateOf("Active") }

    SubPageScaffold(
        title = "Challenge",
        subtitle = "Active Goals & Reports",
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        coins = uiState.coins,
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.Challenges,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) {
        val walkPalette = WalkTheme.colors
        val accentForest = if (walkPalette.isDark) walkPalette.limeAccent else ForestGreenPrimary

        // Active / Upcoming / Completed Tabs
        Surface(
            color = walkPalette.cardSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Active", "Upcoming", "Completed").forEach { tab ->
                    val isSelected = selectedChallengeTab == tab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedChallengeTab = tab }
                            .padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) accentForest else walkPalette.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(3.dp)
                                .background(if (isSelected) accentForest else Color.Transparent)
                        )
                    }
                }
            }
        }

        // Forest + Gold Hero Banner Card ("Daily Challenge")
        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, walkPalette.goldBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = if (walkPalette.isDark) {
                                listOf(walkPalette.heroTop, walkPalette.heroMid)
                            } else {
                                listOf(ForestGreenPrimary, ForestGreenDeep)
                            }
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Daily Challenge",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = LimeAccent
                        )
                        Text(
                            text = "10,000 Steps Challenge",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite
                        )
                        Text(
                            text = "Ends in  05 : 18 : 45",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(walkPalette.goldAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Trophy",
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }

        // Leaderboard Preview Card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Leaderboard",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = walkPalette.inkPrimary
            )
            Text(
                text = "View All",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accentForest,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onNavigate(AppDestination.Leaderboard) }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Triple(1, "Aarav", "12,100 Steps" to 500),
                Triple(2, "Priya", "10,850 Steps" to 300),
                Triple(3, "Karthik", "10,500 Steps" to 200),
                Triple(12, "${uiState.userName.ifBlank { "Sai" }} (You)", "${formatter.format(uiState.todaySteps)} Steps" to 15)
            ).forEach { (rank, name, stats) ->
                val isUser = rank == 12
                Surface(
                    onClick = { onNavigate(AppDestination.Leaderboard) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isUser) walkPalette.emeraldSoft else walkPalette.cardSurface,
                    border = BorderStroke(1.dp, if (isUser) accentForest.copy(alpha = 0.55f) else walkPalette.cardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "$rank",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (rank <= 3) walkPalette.goldAccent else accentForest,
                                modifier = Modifier.width(22.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isUser) ForestGreenPrimary else walkPalette.emeraldSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name.first().uppercaseChar().toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUser) PureWhite else accentForest
                                )
                            }
                            Column {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = walkPalette.inkPrimary
                                )
                                Text(
                                    text = stats.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = walkPalette.inkSecondary
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(walkPalette.goldAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("₹", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreenDeep)
                            }
                            Text(
                                text = "${stats.second}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = walkPalette.inkPrimary
                            )
                        }
                    }
                }
            }
        }

        // Day / Week / Month pill selector
        Surface(
            color = walkPalette.cardMuted,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ReportRangeTab.entries.forEach { tab ->
                    val selected = selectedRange == tab
                    Surface(
                        onClick = { selectedRange = tab },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) ForestGreenPrimary else Color.Transparent,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) PureWhite else walkPalette.inkSecondary
                            )
                        }
                    }
                }
            }
        }

        // Top 3 Stat Cards: Total Steps, Total Coins, Total Kcal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReportStatMiniCard(
                label = "Total Steps",
                value = formatter.format(rangeSteps),
                accentColor = LimeBright,
                modifier = Modifier.weight(1f)
            )
            ReportStatMiniCard(
                label = "Total Coins",
                value = "$rangeCoins",
                accentColor = walkPalette.goldAccent,
                modifier = Modifier.weight(1f)
            )
            ReportStatMiniCard(
                label = "Total Kcal",
                value = "$rangeCalories",
                accentColor = RefOrange,
                modifier = Modifier.weight(1f)
            )
        }

        // 7 Days Bar Chart (Mon-Sun)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_bar_chart_card")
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
                        text = "Steps Overview",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = walkPalette.inkPrimary
                    )
                    Surface(
                        color = walkPalette.emeraldSoft,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Peak ${formatter.format(maxBarValue)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accentForest,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    chartBars.forEachIndexed { idx, (label, value) ->
                        val ratio = (value.toFloat() / maxBarValue).coerceIn(0.10f, 1f)
                        val isHighest = idx == highestIndex
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (isHighest) {
                                Surface(
                                    color = walkPalette.limeSoft,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = formatter.format(value),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (walkPalette.isDark) LimeAccent else ForestGreenDeep,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Text(
                                    text = if (value >= 1000) String.format(Locale.US, "%.1fk", value / 1000f) else "$value",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                    color = walkPalette.inkSecondary,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .fillMaxHeight(ratio)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(if (isHighest) ForestGreenPrimary else LimeBright)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isHighest) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isHighest) walkPalette.inkPrimary else walkPalette.inkSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Daily List with Date, Steps, Coins Earned
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Daily Activity Log",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = walkPalette.inkPrimary
                )

                uiState.last7DaysMetrics.reversed().forEachIndexed { idx, metric ->
                    val coinsEarned = (metric.steps / 100).coerceAtLeast(10)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (idx == 0) walkPalette.emeraldSoft else walkPalette.cardMuted)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (idx == 0) "${metric.isoDate} • Today" else "${metric.isoDate} • ${metric.dayShortLabel}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = walkPalette.inkPrimary
                            )
                            Text(
                                text = "${formatter.format(metric.steps)} steps • ${metric.caloriesKcal} Kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = walkPalette.inkSecondary
                            )
                        }

                        Surface(
                            color = walkPalette.goldSoft,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, walkPalette.goldBorder)
                        ) {
                            Text(
                                text = "+$coinsEarned Coins",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = walkPalette.goldInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        WeeklyGoalProgressRingCard(
            uiState = uiState,
            onEditGoalClick = { showWeeklyGoalDialog = true },
            accentColor = ForestGreenPrimary
        )

        Button(
            onClick = { onAddSteps(1000) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LimeAccent,
                contentColor = LimeDeepInk
            )
        ) {
            Text("+1,000 Steps Walk Log", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReportStatMiniCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val walkPalette = WalkTheme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = walkPalette.cardSurface,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = walkPalette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = walkPalette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onSosClick: () -> Unit = {},
    onOpenMobileRechargeDialog: () -> Unit = {},
    onDismissMobileRechargeDialog: () -> Unit = {},
    onRechargeSubmit: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    if (uiState.showMobileRechargeDialog) {
        MobileRechargeDialog(
            onDismiss = onDismissMobileRechargeDialog,
            onSubmit = onRechargeSubmit
        )
    }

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
                    message = "🎉 ${strings.redeemCelebrationText} Naaku ${celebratedVoucher.brand} (Rs ${celebratedVoucher.valueRs}) FREE voucher vachindhi WalkSuraksha lo! Code: ${celebratedVoucher.code}",
                    chooserTitle = "Share Voucher on WhatsApp"
                )
                onClaimVoucherShareBonus(celebratedVoucher.id)
            },
            onDismiss = onDismissVoucherCelebration
        )
    }

    val walkPalette = WalkTheme.colors
    val accentForest = if (walkPalette.isDark) walkPalette.limeAccent else ForestGreenPrimary
    val totalEarnedDisplay = 500 + (uiState.coins - 250).coerceAtLeast(0)
    val totalSpentDisplay = 220 + (uiState.redeemedVoucherCodes.size * 100)
    var selectedFilter by remember { mutableStateOf("All") }

    val transactionItems = remember {
        listOf(
            RewardTransactionUi(
                title = "Daily Walk Bonus",
                dateTime = "Today, 9:00 AM",
                amountLabel = "+25 Coins",
                isCredit = true,
                category = "Streak",
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                badgeColor = RefOrange
            ),
            RewardTransactionUi(
                title = "Quiz Reward",
                dateTime = "Yesterday",
                amountLabel = "+50 Coins",
                isCredit = true,
                category = "Quiz",
                icon = Icons.Rounded.EmojiEvents,
                badgeColor = AccentWaterBlue
            ),
            RewardTransactionUi(
                title = "Referral Bonus",
                dateTime = "12 Apr 2025",
                amountLabel = "+100 Coins",
                isCredit = true,
                category = "Referral",
                icon = Icons.Rounded.PersonAdd,
                badgeColor = AccentSleepPurple
            ),
            RewardTransactionUi(
                title = "Streak Bonus",
                dateTime = "10 Apr 2025",
                amountLabel = "+25 Coins",
                isCredit = true,
                category = "Streak",
                icon = Icons.Rounded.LocalFireDepartment,
                badgeColor = EmeraldProgress
            ),
            RewardTransactionUi(
                title = "Redeemed Gift Card",
                dateTime = "05 Apr 2025",
                amountLabel = "-100 Coins",
                isCredit = false,
                category = "Streak",
                icon = Icons.Rounded.CardGiftcard,
                badgeColor = RefOrange
            )
        )
    }

    val visibleTransactions = remember(selectedFilter, transactionItems) {
        if (selectedFilter == "All") transactionItems else transactionItems.filter { it.category == selectedFilter }
    }

    BackHandler(onBack = onBack)
    val rewardScrollState = rememberScrollState()

    Scaffold(
        containerColor = walkPalette.canvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.Reward,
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
                .background(walkPalette.canvasBg)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rewardScrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Full-bleed curved Deep Forest Green My Coins Hero Header (#0A3D2A -> #0F5C3F)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(walkPalette.heroTop, walkPalette.heroMid, walkPalette.heroBottom)
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(LimeAccent.copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.42f),
                                radius = size.maxDimension * 0.58f
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.42f),
                            radius = size.maxDimension * 0.58f
                        )
                    }

                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top Bar: Back + My Coins + Drawer Menu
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
                                Surface(
                                    onClick = onBack,
                                    shape = CircleShape,
                                    color = PureWhite.copy(alpha = 0.16f),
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
                                Column {
                                    Text(
                                        text = "My Coins",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Rewards & History",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LimeAccent.copy(alpha = 0.9f)
                                    )
                                }
                            }

                            Surface(
                                onClick = onOpenDrawer,
                                shape = CircleShape,
                                color = PureWhite.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Open menu",
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        StackedGoldCoinsEmblem(modifier = Modifier.size(96.dp))

                        Text(
                            text = "${uiState.coins}",
                            style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                            color = PureWhite,
                            modifier = Modifier.testTag("redeem_title_coins")
                        )

                        Text(
                            text = "Walking Coins",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite.copy(alpha = 0.88f)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Gold Banner Pill: "Walk More Earn More"
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFFFCD34D), Color(0xFFF59E0B), Color(0xFFFBBF24))
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(ForestGreenDeep),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "₹",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RefGold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Walk More Earn More",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ForestGreenDeep
                                    )
                                    Text(
                                        text = "1,000 Steps = +10 Coins • Instant Vouchers",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestGreenDeep.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // How to Earn? 2x3 Grid (Reference My Coins)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "How to Earn?",
                            style = MaterialTheme.typography.titleLarge,
                            color = walkPalette.inkPrimary
                        )
                        Text(
                            text = "View History →",
                            style = MaterialTheme.typography.labelLarge,
                            color = accentForest,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    scope.launch { rewardScrollState.animateScrollTo(820) }
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

        val earnWays = listOf(
            Triple("Walking\nCoins", Icons.AutoMirrored.Rounded.DirectionsWalk, ForestGreenPrimary to { onNavigate(AppDestination.LiveGpsTracker) }),
            Triple("Running\nCoins", Icons.Rounded.DirectionsRun, EmeraldProgress to { onNavigate(AppDestination.LiveGpsTracker) }),
            Triple("Quiz\nRewards", Icons.Rounded.Quiz, Color(0xFFE11D48) to { onNavigate(AppDestination.DailyQuiz) }),
            Triple("Referral\nRewards", Icons.Rounded.PersonAdd, AccentWaterBlue to { onNavigateRefer() }),
            Triple("Daily Login\nBonus", Icons.Rounded.Stars, RefOrange to onOpenRewardAd),
            Triple("Streak\nRewards", Icons.Rounded.LocalFireDepartment, RefGold to { onNavigate(AppDestination.Challenges) })
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            earnWays.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (label, icon, colorAndAction) ->
                        val (badgeColor, onTileClick) = colorAndAction
                        Surface(
                            onClick = onTileClick,
                            shape = RoundedCornerShape(18.dp),
                            color = walkPalette.cardSurface,
                            border = BorderStroke(1.dp, walkPalette.cardBorder),
                            shadowElevation = 1.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor.copy(alpha = if (walkPalette.isDark) 0.24f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label.replace("\n", " "),
                                        tint = badgeColor,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = walkPalette.inkPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Lime Green Primary Redeem CTA
        Button(
            onClick = {
                val firstAffordable = WalkSurakshaCatalog.voucherCatalog.firstOrNull { uiState.coins >= it.costCoins }
                if (firstAffordable != null) {
                    onRedeemVoucher(firstAffordable)
                } else {
                    scope.launch { snackbarHostState.showSnackbar("Collect 50+ Coins to redeem gift cards!") }
                }
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = LimeDeepInk
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(LimeAccent, LimeBright)))
                .testTag("wallet_redeem_now_button")
        ) {
            Text(
                text = "Redeem Gift Voucher",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }

        // Redeem & Win Quick Brand Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Redeem & Win",
                style = MaterialTheme.typography.titleLarge,
                color = walkPalette.inkPrimary
            )
            Text(
                text = "View all",
                style = MaterialTheme.typography.labelLarge,
                color = accentForest
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("Recharge", "50c", ForestGreenSoft to ForestGreenPrimary),
                Triple("Amazon", "100c", RefGoldCardBg to RefOrange),
                Triple("Flipkart", "100c", AccentWaterBlueSoft to AccentWaterBlueDark),
                Triple("Paytm", "50c", ForestGreenSoft to EmeraldProgress)
            ).forEachIndexed { idx, (brand, cost, colors) ->
                Surface(
                    onClick = {
                        val voucher = WalkSurakshaCatalog.voucherCatalog.getOrNull(idx)
                        if (voucher != null && uiState.coins >= voucher.costCoins) {
                            onRedeemVoucher(voucher)
                        } else {
                            scope.launch { snackbarHostState.showSnackbar("Collect $cost Coins to redeem $brand!") }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = walkPalette.cardSurface,
                    border = BorderStroke(1.dp, walkPalette.cardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (walkPalette.isDark) colors.second.copy(alpha = 0.22f) else colors.first),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = brand.first().toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.second
                            )
                        }
                        Text(
                            text = brand,
                            style = MaterialTheme.typography.labelSmall,
                            color = walkPalette.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Two Cards: Total Earned & Total Spent
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = walkPalette.emeraldSoft,
                border = BorderStroke(1.dp, walkPalette.cardBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "$totalEarnedDisplay",
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        color = walkPalette.inkPrimary
                    )
                    Text(
                        text = "Total Earned",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentForest
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = walkPalette.goldSoft,
                border = BorderStroke(1.dp, walkPalette.goldBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "$totalSpentDisplay",
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        color = walkPalette.inkPrimary
                    )
                    Text(
                        text = "Total Spent",
                        style = MaterialTheme.typography.labelSmall,
                        color = walkPalette.goldInk
                    )
                }
            }
        }

        // Rewards & Transaction History Card with All / Streak / Quiz / Referral Filter Chips (Reference #8)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Rewards History",
                    style = MaterialTheme.typography.titleLarge,
                    color = walkPalette.inkPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("All", "Streak", "Quiz", "Referral").forEach { filter ->
                        val selected = selectedFilter == filter
                        Surface(
                            onClick = { selectedFilter = filter },
                            shape = RoundedCornerShape(50),
                            color = if (selected) ForestGreenPrimary else walkPalette.cardMuted,
                            border = if (selected) null else BorderStroke(1.dp, walkPalette.cardBorder),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = filter,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) PureWhite else walkPalette.inkSecondary
                                )
                            }
                        }
                    }
                }

                visibleTransactions.forEach { tx ->
                    WalletTransactionRow(
                        title = tx.title,
                        dateTime = tx.dateTime,
                        amountLabel = tx.amountLabel,
                        isCredit = tx.isCredit,
                        icon = tx.icon,
                        badgeColor = tx.badgeColor
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onOpenRewardAd,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, walkPalette.goldBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = walkPalette.goldSoft),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("reward_watch_ad_button")
        ) {
            Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = RefOrange, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(bilingualText(strings.watchAdGetCoins), style = MaterialTheme.typography.labelLarge, color = walkPalette.inkPrimary)
        }

        Text(
            text = "Gift Vouchers Store",
            style = MaterialTheme.typography.titleLarge,
            color = walkPalette.inkPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )

        WalkSurakshaCatalog.voucherCatalog.forEach { voucher ->
            val redeemedCode = uiState.redeemedVoucherCodes[voucher.id]
            val shareBonusDone = uiState.voucherShareRewardedIds.contains(voucher.id)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = walkPalette.cardSurface,
                border = BorderStroke(1.dp, walkPalette.cardBorder),
                shadowElevation = 1.dp,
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val brandSymbol = when {
                                voucher.brand.contains("Amazon", ignoreCase = true) -> "🛒"
                                voucher.brand.contains("Flipkart", ignoreCase = true) -> "🛍️"
                                voucher.brand.contains("Zomato", ignoreCase = true) -> "🍔"
                                voucher.brand.contains("Recharge", ignoreCase = true) -> "📱"
                                else -> "🩺"
                            }
                            val brandBg = when {
                                voucher.brand.contains("Amazon", ignoreCase = true) -> Color(0xFFFF9900).copy(alpha = 0.18f)
                                voucher.brand.contains("Flipkart", ignoreCase = true) -> Color(0xFF2874F0).copy(alpha = 0.18f)
                                voucher.brand.contains("Zomato", ignoreCase = true) -> Color(0xFFE23744).copy(alpha = 0.18f)
                                voucher.brand.contains("Recharge", ignoreCase = true) -> Color(0xFF10B981).copy(alpha = 0.18f)
                                else -> Color(0xFFE91E63).copy(alpha = 0.18f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(brandBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = brandSymbol,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Column {
                                Text(
                                    text = voucher.brand,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = walkPalette.inkPrimary
                                )
                                Text(
                                    text = bilingualText(voucher.titleTenglish),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = walkPalette.inkSecondary
                                )
                            }
                        }
                        Surface(
                            color = walkPalette.goldSoft,
                            border = BorderStroke(1.dp, walkPalette.goldBorder),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${voucher.costCoins} Coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = walkPalette.goldInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (redeemedCode != null) {
                        Surface(
                            color = walkPalette.goldSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, walkPalette.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🎉 ${strings.redeemCelebrationText}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = walkPalette.goldInk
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
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = walkPalette.goldInk)
                                        Text(
                                            text = redeemedCode,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = walkPalette.goldInk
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
                                        containerColor = ForestGreenPrimary,
                                        contentColor = PureWhite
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
                        val isRecharge = voucher.brand.contains("Recharge", ignoreCase = true)
                        Button(
                            onClick = {
                                if (isRecharge) {
                                    onOpenMobileRechargeDialog()
                                } else {
                                    onRedeemVoucher(voucher)
                                }
                            },
                            enabled = uiState.coins >= voucher.costCoins,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("redeem_btn_${voucher.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreenPrimary,
                                contentColor = PureWhite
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
                                style = MaterialTheme.typography.labelLarge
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
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = walkPalette.cardSurface)
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, tint = accentForest)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refer & Earn +10 Coins", style = MaterialTheme.typography.labelLarge, color = accentForest)
        }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private data class RewardTransactionUi(
    val title: String,
    val dateTime: String,
    val amountLabel: String,
    val isCredit: Boolean,
    val category: String,
    val icon: ImageVector,
    val badgeColor: Color
)

@Composable
private fun StackedGoldCoinsEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Left stack (3 coins)
        for (i in 0..2) {
            val cy = h * (0.76f - i * 0.12f)
            drawOval(
                color = Color(0xFFD97706),
                topLeft = Offset(w * 0.10f, cy),
                size = Size(w * 0.34f, h * 0.14f)
            )
            drawOval(
                color = Color(0xFFFDE047),
                topLeft = Offset(w * 0.10f, cy - h * 0.03f),
                size = Size(w * 0.34f, h * 0.12f)
            )
        }

        // Center tall stack (5 coins)
        for (i in 0..4) {
            val cy = h * (0.80f - i * 0.12f)
            drawOval(
                color = Color(0xFFB45309),
                topLeft = Offset(w * 0.33f, cy),
                size = Size(w * 0.36f, h * 0.15f)
            )
            drawOval(
                color = Color(0xFFFACC15),
                topLeft = Offset(w * 0.33f, cy - h * 0.03f),
                size = Size(w * 0.36f, h * 0.12f)
            )
        }

        // Right stack (4 coins)
        for (i in 0..3) {
            val cy = h * (0.78f - i * 0.12f)
            drawOval(
                color = Color(0xFFD97706),
                topLeft = Offset(w * 0.56f, cy),
                size = Size(w * 0.34f, h * 0.14f)
            )
            drawOval(
                color = Color(0xFFFDE047),
                topLeft = Offset(w * 0.56f, cy - h * 0.03f),
                size = Size(w * 0.34f, h * 0.12f)
            )
        }

        // Sparkle stars
        drawCircle(color = LimeAccent, radius = w * 0.035f, center = Offset(w * 0.18f, h * 0.25f))
        drawCircle(color = Color(0xFFFEF08A), radius = w * 0.03f, center = Offset(w * 0.84f, h * 0.20f))
    }
}

@Composable
private fun WalletTransactionRow(
    title: String,
    dateTime: String,
    amountLabel: String,
    isCredit: Boolean,
    icon: ImageVector = Icons.Rounded.Stars,
    badgeColor: Color = RefOrange
) {
    val walkPalette = WalkTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(walkPalette.cardMuted)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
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
                    .background(badgeColor.copy(alpha = if (walkPalette.isDark) 0.24f else 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = walkPalette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = walkPalette.inkSecondary
                )
            }
        }

        Text(
            text = amountLabel,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = if (isCredit) RefOrange else walkPalette.inkSecondary
        )
    }
}

@Composable
private fun MobileRechargeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val walkPalette = WalkTheme.colors
    var phoneInput by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
            border = BorderStroke(2.dp, ForestGreenPrimary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(walkPalette.emeraldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(32.dp))
                }
                Text(
                    text = "Mobile Recharge (₹50)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = walkPalette.inkPrimary
                )
                Text(
                    text = "Enter your 10-digit mobile number for instant Rs 50 top-up (Jio, Airtel, Vi, BSNL):",
                    style = MaterialTheme.typography.bodyMedium,
                    color = walkPalette.inkSecondary
                )
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { inputStr -> if (inputStr.length <= 10 && inputStr.all { c -> c.isDigit() }) phoneInput = inputStr },
                    placeholder = { Text("9876543210") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSubmit(phoneInput) },
                    enabled = phoneInput.length == 10,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary, contentColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Recharge Now (1000 Coins)", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = walkPalette.inkSecondary)
                }
            }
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
    val walkPalette = WalkTheme.colors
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
                listOf(ForestGreenPrimary, LimeAccent, RefGold, Color(0xFFE91E63))[it % 4]
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = walkPalette.cardSurface),
            border = BorderStroke(2.dp, ForestGreenPrimary)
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
                            .background(walkPalette.goldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = RefOrange, modifier = Modifier.size(40.dp))
                    }

                    Text(
                        text = celebrationText,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = walkPalette.inkPrimary
                    )

                    Text(
                        text = "${voucher.brand} • Rs ${voucher.valueRs} FREE",
                        style = MaterialTheme.typography.titleMedium,
                        color = RefOrange
                    )

                    Surface(
                        color = walkPalette.emeraldSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, ForestGreenPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(voucher.code, style = MaterialTheme.typography.titleLarge, color = walkPalette.inkPrimary)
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
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary, contentColor = PureWhite),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (shareBonusClaimed) "Share WhatsApp ✓" else "Share WhatsApp = +5 Coins")
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, walkPalette.cardBorder)
                    ) {
                        Text("Close", color = walkPalette.inkSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun ReferEarnScreen(
    coins: Int,
    userName: String,
    familyMembers: List<FamilyMemberUi>,
    onOpenLeaderboard: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val walkPalette = WalkTheme.colors
    val accentForest = if (walkPalette.isDark) walkPalette.limeAccent else ForestGreenPrimary
    val referralCode = "Nira7195"

    val shareReferral: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Hey! Join WalkSuraksha using my referral code $referralCode and earn 10 Coins + rewards for walking daily!"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Invite Link"))
    }

    val inviteItems = remember(familyMembers) {
        if (familyMembers.isNotEmpty()) {
            familyMembers
        } else {
            listOf(
                FamilyMemberUi(id = "inv_1", name = "Priya Sharma", phone = "", relation = "Friend", lastUpdatedText = "Joined today"),
                FamilyMemberUi(id = "inv_2", name = "Nira Patel", phone = "", relation = "Friend", lastUpdatedText = "Active 5m ago")
            )
        }
    }

    SubPageScaffold(
        title = "Refer & Earn",
        subtitle = "Invite Friends & Win Together",
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        coins = coins,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.ReferEarn,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onInsuranceClick = { onNavigate(AppDestination.InsurancePlans) },
                onProfileClick = { onNavigate(AppDestination.Account) }
            )
        }
    ) {
        // Gift Box + Gold Coins Hero Card (Reference Refer & Earn #7)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReferralGiftBoxHeroArt(modifier = Modifier.size(110.dp))

                Text(
                    text = "Invite Friends &\nEarn 10 Coins",
                    style = MaterialTheme.typography.headlineMedium,
                    color = walkPalette.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Your friends get bonus coins on signup, and you earn 10 Coins per invite!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = walkPalette.inkSecondary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Your Referral Code",
                    style = MaterialTheme.typography.labelSmall,
                    color = walkPalette.inkSecondary
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (walkPalette.isDark) walkPalette.cardMuted else ForestGreenSoft)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = if (walkPalette.isDark) LimeAccent else ForestGreenPrimary,
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = referralCode,
                            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.2.sp),
                            color = walkPalette.inkPrimary
                        )

                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(referralCode))
                                scope.launch { snackbarHostState.showSnackbar("Code $referralCode copied!") }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreenPrimary,
                                contentColor = PureWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Copy", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Bright WhatsApp Forest Green Share Pill Button
                Button(
                    onClick = shareReferral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("refer_share_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF169C4C),
                        contentColor = PureWhite
                    )
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share via WhatsApp",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Weekly Leaderboard Quick Access Card
        Surface(
            onClick = onOpenLeaderboard,
            shape = RoundedCornerShape(20.dp),
            color = walkPalette.goldSoft,
            border = BorderStroke(1.dp, walkPalette.goldBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_leaderboard_button")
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
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(walkPalette.goldAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Leaderboard,
                        contentDescription = "Weekly Leaderboard",
                        tint = ForestGreenDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Weekly Leaderboard",
                        style = MaterialTheme.typography.titleMedium,
                        color = walkPalette.inkPrimary
                    )
                    Text(
                        text = "Top 3 Podium & Rank 1 to 10",
                        style = MaterialTheme.typography.bodyMedium,
                        color = walkPalette.inkSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = walkPalette.inkSecondary
                )
            }
        }

        // Section: "My Invites"
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "My Invites (${inviteItems.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = walkPalette.inkPrimary
                )

                inviteItems.forEachIndexed { idx, friend ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(walkPalette.cardMuted)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (idx % 2 == 0) ForestGreenPrimary else EmeraldProgress),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = friend.name.firstOrNull()?.uppercaseChar()?.toString() ?: "F",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                            }
                            Column {
                                Text(
                                    text = friend.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = walkPalette.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = friend.lastUpdatedText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = walkPalette.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = walkPalette.goldSoft,
                            border = BorderStroke(1.dp, walkPalette.goldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(walkPalette.goldAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("₹", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreenDeep)
                                }
                                Text(
                                    text = "+10",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = walkPalette.inkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferralGiftBoxHeroArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft mint-lime aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LimeAccent.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.52f),
                radius = w * 0.52f
            ),
            center = Offset(w * 0.5f, h * 0.52f),
            radius = w * 0.52f
        )

        // Gift box base
        drawRoundRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(w * 0.26f, h * 0.42f),
            size = Size(w * 0.48f, h * 0.42f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )
        // Gift box lid
        drawRoundRect(
            color = Color(0xFFDC2626),
            topLeft = Offset(w * 0.22f, h * 0.30f),
            size = Size(w * 0.56f, h * 0.14f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        // Gold vertical & horizontal ribbon
        drawRect(
            color = Color(0xFFFACC15),
            topLeft = Offset(w * 0.455f, h * 0.30f),
            size = Size(w * 0.09f, h * 0.54f)
        )
        drawOval(
            color = Color(0xFFFACC15),
            topLeft = Offset(w * 0.34f, h * 0.19f),
            size = Size(w * 0.16f, h * 0.12f)
        )
        drawOval(
            color = Color(0xFFFACC15),
            topLeft = Offset(w * 0.50f, h * 0.19f),
            size = Size(w * 0.16f, h * 0.12f)
        )

        // Floating gold coins
        drawCircle(color = Color(0xFFF59E0B), radius = w * 0.085f, center = Offset(w * 0.18f, h * 0.68f))
        drawCircle(color = Color(0xFFFDE047), radius = w * 0.065f, center = Offset(w * 0.18f, h * 0.68f))
        drawCircle(color = Color(0xFFF59E0B), radius = w * 0.09f, center = Offset(w * 0.82f, h * 0.72f))
        drawCircle(color = Color(0xFFFDE047), radius = w * 0.07f, center = Offset(w * 0.82f, h * 0.72f))
        drawCircle(color = Color(0xFFFACC15), radius = w * 0.065f, center = Offset(w * 0.78f, h * 0.26f))
    }
}

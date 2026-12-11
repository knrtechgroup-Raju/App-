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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.AccentQuizYellowButtonText
import com.example.ui.theme.AccentRewardGold
import com.example.ui.theme.AccentRewardGoldInk
import com.example.ui.theme.AccentSleepPurple
import com.example.ui.theme.AccentSleepPurpleDark
import com.example.ui.theme.AccentSleepPurpleSoft
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.AccentWaterBlueDark
import com.example.ui.theme.AccentWaterBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueDark
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefCanvasBg
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldBorder
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.RefGreen
import com.example.ui.theme.RefGreenSoft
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
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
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

    Scaffold(
        containerColor = RefCanvasBg,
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
                    .background(PureWhite)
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

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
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
                                    Text(
                                        text = "₹",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PureWhite
                                    )
                                }
                                Text(
                                    text = "$coins",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkPrimary
                                )
                            }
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
        bottomBar = bottomBar
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RefCanvasBg)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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
                onReportsClick = { onNavigate(AppDestination.Challenges) },
                onFriendsClick = { onNavigate(AppDestination.FamilyGroup) },
                onStoreClick = { onNavigate(AppDestination.Reward) },
                onProClick = { onNavigate(AppDestination.Upgrade) },
                onWalkClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onSosClick = onSosClick
            )
        }
    ) {
        // Active / Upcoming / Completed Tabs (matching reference style)
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(16.dp),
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
                            color = if (isSelected) RefBlue else InkSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(3.dp)
                                .background(if (isSelected) RefBlue else Color.Transparent)
                        )
                    }
                }
            }
        }

        // Gold Gradient Hero Banner Card ("Daily Challenge")
        Surface(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, RefGoldBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFF7DC), Color(0xFFFFE59E))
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
                            color = RefOrange
                        )
                        Text(
                            text = "10,000 Steps Challenge",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary
                        )
                        Text(
                            text = "Ends in  05 : 18 : 45",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD86B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Trophy",
                            tint = Color(0xFFB36B00),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }
        }

        // Leaderboard Preview Card (matching reference style)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Leaderboard",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = InkPrimary
            )
            Text(
                text = "View All",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = RefBlue,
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
                    color = if (isUser) RefBlueSoft else PureWhite,
                    border = if (isUser) BorderStroke(1.dp, RefBlue.copy(alpha = 0.4f)) else null,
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
                                color = if (rank <= 3) RefGold else RefBlue,
                                modifier = Modifier.width(22.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isUser) RefBlue else RefGreenSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name.first().uppercaseChar().toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUser) PureWhite else RefGreen
                                )
                            }
                            Column {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = stats.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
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
                                    .background(RefGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("₹", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = PureWhite)
                            }
                            Text(
                                text = "${stats.second}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkPrimary
                            )
                        }
                    }
                }
            }
        }

        // Day / Week / Month pill selector ("Week" selected in Green #7AC142)
        Surface(
            color = SurfaceMuted,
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
                        color = if (selected) StepWinGreen else Color.Transparent,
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
                                color = if (selected) PureWhite else InkSecondary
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
                accentColor = StepWinGreen,
                modifier = Modifier.weight(1f)
            )
            ReportStatMiniCard(
                label = "Total Coins",
                value = "$rangeCoins",
                accentColor = StepWinYellow,
                modifier = Modifier.weight(1f)
            )
            ReportStatMiniCard(
                label = "Total Kcal",
                value = "$rangeCalories",
                accentColor = StepWinOrange,
                modifier = Modifier.weight(1f)
            )
        }

        // 7 Days Bar Chart (Mon-Sun), Green bars, highest bar highlighted with value label
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Color(0xFFF0F2EE)),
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
                        color = InkPrimary
                    )
                    Surface(
                        color = StepWinGreenSoft,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Peak ${formatter.format(maxBarValue)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StepWinGreenDark,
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
                                    color = StepWinGreenSoft,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = formatter.format(value),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = StepWinGreenDark,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Text(
                                    text = if (value >= 1000) String.format(Locale.US, "%.1fk", value / 1000f) else "$value",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = InkSecondary,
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
                                        .background(if (isHighest) StepWinGreen else StepWinGreenLight)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isHighest) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isHighest) InkPrimary else InkSecondary,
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
            color = PureWhite,
            border = BorderStroke(1.dp, Color(0xFFF0F2EE)),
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
                    color = InkPrimary
                )

                uiState.last7DaysMetrics.reversed().forEachIndexed { idx, metric ->
                    val coinsEarned = (metric.steps / 100).coerceAtLeast(10)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (idx == 0) SoftLightYellow else SurfaceMuted)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (idx == 0) "${metric.isoDate} • Today" else "${metric.isoDate} • ${metric.dayShortLabel}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = "${formatter.format(metric.steps)} steps • ${metric.caloriesKcal} Kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }

                        Surface(
                            color = SoftLightYellow,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, StepWinOrangeBorder)
                        ) {
                            Text(
                                text = "+$coinsEarned Coins",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentRewardGoldInk,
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
            accentColor = StepWinGreen
        )

        Button(
            onClick = { onAddSteps(1000) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = StepWinGreen,
                contentColor = PureWhite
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
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SoftLightYellow,
        border = BorderStroke(1.dp, StepWinOrangeBorder),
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
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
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

    val walletDecimalCoins = uiState.coins + 30.07f
    val totalEarnedDisplay = 500 + (uiState.coins - 250).coerceAtLeast(0)
    val totalSpentDisplay = 220 + (uiState.redeemedVoucherCodes.size * 100)

    SubPageScaffold(
        title = "Rewards",
        subtitle = "Coins & Redeem Vouchers",
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        coins = uiState.coins,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.Reward,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onReportsClick = { onNavigate(AppDestination.Challenges) },
                onFriendsClick = { onNavigate(AppDestination.FamilyGroup) },
                onStoreClick = { onNavigate(AppDestination.Reward) },
                onProClick = { onNavigate(AppDestination.Upgrade) },
                onWalkClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onSosClick = onSosClick
            )
        }
    ) {
        // Royal Blue Wallet Card (matching Bottom-Right Reference Style)
        Surface(
            onClick = {
                val firstAffordable = WalkSurakshaCatalog.voucherCatalog.firstOrNull { uiState.coins >= it.costCoins }
                if (firstAffordable != null) {
                    onRedeemVoucher(firstAffordable)
                } else {
                    scope.launch { snackbarHostState.showSnackbar("Collect 50+ Coins to redeem gift cards!") }
                }
            },
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wallet_redeem_now_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(RefBlue, RefBlueDark)))
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Your Coins",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(RefGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("₹", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = PureWhite)
                            }
                            Text(
                                text = "${uiState.coins}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite,
                                modifier = Modifier.testTag("redeem_title_coins")
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = "Redeem Rewards",
                                tint = RefGold,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = PureWhite
                        )
                    }
                }
            }
        }

        // Redeem & Win Quick Brand Row (4 Tiles matching reference screenshot)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Redeem & Win",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = InkPrimary
            )
            Text(
                text = "View all",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = RefBlue
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("Recharge", "50c", RefBlueSoft to RefBlue),
                Triple("Amazon", "100c", RefGoldCardBg to RefOrange),
                Triple("Flipkart", "100c", RefBlueSoft to RefBlueDark),
                Triple("Paytm", "50c", RefGreenSoft to RefGreen)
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
                    color = PureWhite,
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
                                .background(colors.first),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = brand.first().toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.second
                            )
                        }
                        Text(
                            text = brand,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Two Cards: Total Earned 500, Total Spent 220
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StepWinGreenSoft,
                border = BorderStroke(1.dp, StepWinGreenBorder),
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
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Total Earned",
                        style = MaterialTheme.typography.labelMedium,
                        color = StepWinGreenDark
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SoftLightYellow,
                border = BorderStroke(1.dp, StepWinOrangeBorder),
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
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Total Spent",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                }
            }
        }

        // Transaction History Card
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Transaction History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )

                WalletTransactionRow(
                    title = "Daily Steps Reward",
                    dateTime = "Today • 08:30 AM",
                    amountLabel = "+10",
                    isCredit = true
                )
                WalletTransactionRow(
                    title = "Referral Bonus",
                    dateTime = "Yesterday • 06:15 PM",
                    amountLabel = "+10",
                    isCredit = true
                )
                WalletTransactionRow(
                    title = "Redeemed Gift Card",
                    dateTime = "05 Dec • 02:40 PM",
                    amountLabel = "-100",
                    isCredit = false
                )
            }
        }

        OutlinedButton(
            onClick = onOpenRewardAd,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, StepWinOrangeBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftLightYellow),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("reward_watch_ad_button")
        ) {
            Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = StepWinOrange, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.watchAdGetCoins, color = InkPrimary, fontWeight = FontWeight.Bold)
        }

        Text(
            text = "Gift Vouchers Store",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )

        WalkSurakshaCatalog.voucherCatalog.forEach { voucher ->
            val redeemedCode = uiState.redeemedVoucherCodes[voucher.id]
            val shareBonusDone = uiState.voucherShareRewardedIds.contains(voucher.id)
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
                        val brandIcon = Icons.Rounded.CardGiftcard
                        val brandBg = when {
                            voucher.brand.contains("Amazon", ignoreCase = true) -> Color(0xFFFF9900).copy(alpha = 0.15f)
                            voucher.brand.contains("Flipkart", ignoreCase = true) -> Color(0xFF2874F0).copy(alpha = 0.15f)
                            voucher.brand.contains("Zomato", ignoreCase = true) -> Color(0xFFE23744).copy(alpha = 0.15f)
                            voucher.brand.contains("Recharge", ignoreCase = true) -> Color(0xFF10B981).copy(alpha = 0.15f)
                            else -> Color(0xFFE91E63).copy(alpha = 0.15f)
                        }
                        val brandTint = when {
                            voucher.brand.contains("Amazon", ignoreCase = true) -> Color(0xFFFF9900)
                            voucher.brand.contains("Flipkart", ignoreCase = true) -> Color(0xFF2874F0)
                            voucher.brand.contains("Zomato", ignoreCase = true) -> Color(0xFFE23744)
                            voucher.brand.contains("Recharge", ignoreCase = true) -> Color(0xFF10B981)
                            else -> Color(0xFFE91E63)
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(brandBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = brandIcon,
                                contentDescription = voucher.brand,
                                tint = brandTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                            Column {
                                Text(
                                    text = voucher.brand,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = voucher.titleTenglish,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                        Surface(color = SoftLightYellow, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "${voucher.costCoins} Coins",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentRewardGoldInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (redeemedCode != null) {
                        Surface(
                            color = SoftLightYellow,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StepWinYellow),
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
                                        containerColor = StepWinOrange,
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
                                containerColor = StepWinOrange,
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
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, StepWinGreenBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite)
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, tint = StepWinGreenDark)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refer & Earn +10 Coins", color = StepWinGreenDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WalletTransactionRow(
    title: String,
    dateTime: String,
    amountLabel: String,
    isCredit: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceMuted)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
            Text(
                text = dateTime,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
        }

        Text(
            text = amountLabel,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isCredit) StepWinGreenDark else StepWinOrange
        )
    }
}

@Composable
private fun MobileRechargeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var phoneInput by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(2.dp, Color(0xFF10B981))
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
                        .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(32.dp))
                }
                Text(
                    text = "Mobile Recharge (₹50)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary
                )
                Text(
                    text = "Enter your 10-digit mobile number for instant Rs 50 top-up (Jio, Airtel, Vi, BSNL):",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Recharge Now (1000 Coins)", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = InkSecondary)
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
        title = "Friends",
        subtitle = "Invite & Win Together",
        onOpenDrawer = onOpenDrawer,
        onBack = onBack,
        coins = coins,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.ReferEarn,
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onReportsClick = { onNavigate(AppDestination.Challenges) },
                onFriendsClick = { onNavigate(AppDestination.FamilyGroup) },
                onStoreClick = { onNavigate(AppDestination.Reward) },
                onProClick = { onNavigate(AppDestination.Upgrade) },
                onWalkClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onSosClick = onSosClick
            )
        }
    ) {
        // Header: "Refer your friend & earn 10 Coins"
        Text(
            text = "Refer your friend\n& earn 10 Coins",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = InkPrimary
        )

        // Referral Code Box: Dashed border box with code "Nira7195" and Green Copy button
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Your Referral Code",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SoftLightYellow)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = StepWinOrange,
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
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary
                        )

                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(referralCode))
                                scope.launch { snackbarHostState.showSnackbar("Code $referralCode copied!") }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StepWinGreen,
                                contentColor = PureWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Copy", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Big Black Share Button: "Share Invite Link"
                Button(
                    onClick = shareReferral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("refer_share_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InkPrimary,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share Invite Link",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Weekly Leaderboard Quick Access Card
        Surface(
            onClick = onOpenLeaderboard,
            shape = RoundedCornerShape(20.dp),
            color = SoftLightYellow,
            border = BorderStroke(1.dp, StepWinOrangeBorder),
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
                        .background(StepWinYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Leaderboard,
                        contentDescription = "Weekly Leaderboard",
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Weekly Leaderboard",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Top 3 Podium & Rank 1 to 10",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = InkSecondary
                )
            }
        }

        // Section: "My Invites (2)"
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "My Invites (${inviteItems.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )

                inviteItems.forEachIndexed { idx, friend ->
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
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (idx % 2 == 0) StepWinGreen else StepWinOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = friend.name.firstOrNull()?.uppercaseChar()?.toString() ?: "F",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                            }
                            Column {
                                Text(
                                    text = friend.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = friend.lastUpdatedText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SoftLightYellow,
                            border = BorderStroke(1.dp, StepWinOrangeBorder)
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
                                        .background(StepWinYellow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("₹", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = PureWhite)
                                }
                                Text(
                                    text = "+10",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

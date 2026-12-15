package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.LocalizedStrings
import com.example.data.WaterDayHistoryItem
import com.example.data.WaterIntakeEntry
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.AccentWaterBlueDark
import com.example.ui.theme.AccentWaterBlueSoft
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
import com.example.ui.theme.WalkTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val WaterCyanGlow = Color(0xFF38BDF8)
private val WaterAquaLight = Color(0xFF7DD3FC)
private val WaterDeepFill = Color(0xFF0284C7)

@Composable
fun WaterTrackerScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onUpdateWater: (Int) -> Unit,
    onAddWaterMl: (Int, String) -> Unit = { ml, _ -> onUpdateWater((ml / 250).coerceAtLeast(1)) },
    onRemoveWaterLog: (String, Int) -> Unit = { _, _ -> },
    onToggleWaterReminder: (Boolean) -> Unit = {},
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val walkPalette = WalkTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    var selectedQuickMl by remember { mutableIntStateOf(250) }
    var showCustomMlDialog by remember { mutableStateOf(false) }
    var customMlText by remember { mutableStateOf("300") }
    var showAllLogs by remember { mutableStateOf(false) }

    val goalMl = uiState.waterGoalMl.coerceAtLeast(2000)
    val drunkMl = uiState.waterIntakeMl.coerceAtLeast(0)
    val remainingMl = (goalMl - drunkMl).coerceAtLeast(0)
    val goalGlasses = uiState.waterGoal.coerceAtLeast(8)
    val loggedGlasses = uiState.waterGlasses.coerceAtLeast(0)
    val rawProgress = (drunkMl.toFloat() / goalMl.toFloat()).coerceIn(0f, 1f)
    val goalPercent = (rawProgress * 100f).toInt().coerceIn(0, 100)
    val goalComplete = drunkMl >= goalMl

    val coinsEarnedDisplay = if (uiState.waterCoinsEarnedToday > 0) {
        uiState.waterCoinsEarnedToday
    } else if (uiState.doubleCoinsActive) {
        20
    } else {
        10
    }

    val historyItems = remember(uiState.water7DayHistory, drunkMl, goalMl) {
        if (uiState.water7DayHistory.isNotEmpty()) {
            uiState.water7DayHistory
        } else {
            listOf(
                WaterDayHistoryItem("Mon", 1250, goalMl, false),
                WaterDayHistoryItem("Tue", 1750, goalMl, false),
                WaterDayHistoryItem("Wed", 2000, goalMl, false),
                WaterDayHistoryItem("Thu", 1500, goalMl, false),
                WaterDayHistoryItem("Fri", 1750, goalMl, false),
                WaterDayHistoryItem("Sat", 2000, goalMl, false),
                WaterDayHistoryItem("Sun", drunkMl, goalMl, true)
            )
        }
    }

    if (showCustomMlDialog) {
        AlertDialog(
            onDismissRequest = { showCustomMlDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Add Custom Water Intake",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter how much water you drank in milliliters (ml).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    OutlinedTextField(
                        value = customMlText,
                        onValueChange = { input ->
                            customMlText = input.filter { it.isDigit() }.take(4)
                        },
                        label = { Text("Amount (ml)") },
                        placeholder = { Text("e.g. 300") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("water_custom_ml_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customMlText.toIntOrNull()?.coerceIn(50, 1500) ?: 250
                        onAddWaterMl(parsed, "Custom")
                        showCustomMlDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeBright,
                        contentColor = LimeDeepInk
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Add Water", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomMlDialog = false }) {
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
                activeDestination = AppDestination.WaterTracker,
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
            // Subtle atmospheric radial glows matching the reference dark green aesthetic
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LimeAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.14f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.22f, size.height * 0.14f),
                    radius = size.width * 0.55f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WaterCyanGlow.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.19f),
                        radius = size.width * 0.50f
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.19f),
                    radius = size.width * 0.50f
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
                    // 1. Top Bar: Back + "Water Tracker" + Bell + Settings
                    WaterTrackerTopBar(
                        title = strings.waterTitle.ifBlank { "Water Tracker" },
                        reminderEnabled = uiState.waterReminderEnabled,
                        onBack = onBack,
                        onBellClick = {
                            onToggleWaterReminder(!uiState.waterReminderEnabled)
                        },
                        onSettingsClick = { onNavigate(AppDestination.Settings) }
                    )

                    // 2. Hero Card / Section: Big Animated Water Bottle + "6 / 8 Glasses" + Daily Goal Ring 75%
                    WaterHeroBottleAndRingSection(
                        loggedGlasses = loggedGlasses,
                        goalGlasses = goalGlasses,
                        drunkMl = drunkMl,
                        goalMl = goalMl,
                        progress = rawProgress,
                        goalPercent = goalPercent,
                        coinsEarned = coinsEarnedDisplay,
                        goalComplete = goalComplete
                    )

                    // 3. Three Crisp White Rounded KPI Cards: 1500 ml Drunk | 500 ml Remaining | +10 Coins Earned
                    WaterThreeKpiCardsRow(
                        drunkMl = drunkMl,
                        remainingMl = remainingMl,
                        coinsEarned = coinsEarnedDisplay
                    )

                    // 4. Primary Lime Green Button "+ Add 1 Glass" + Quick Intake Chips Card
                    WaterPrimaryAddCard(
                        selectedQuickMl = selectedQuickMl,
                        onSelectQuickMl = { selectedQuickMl = it },
                        onOpenCustomDialog = { showCustomMlDialog = true },
                        onAddOneGlass = { onUpdateWater(1) },
                        onRemoveOneGlass = { onUpdateWater(-1) },
                        onAddQuickAmount = { ml ->
                            onAddWaterMl(ml, "+${ml} ml Quick Add")
                        },
                        canUndo = drunkMl > 0
                    )

                    // Goal Complete Banner when 8/8 glasses reached
                    AnimatedVisibility(
                        visible = goalComplete,
                        enter = fadeIn() + scaleIn()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = RefGoldCardBg,
                            border = BorderStroke(1.5.dp, RefGoldBorder),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("water_complete_card")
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
                                        imageVector = Icons.Rounded.WaterDrop,
                                        contentDescription = null,
                                        tint = ForestGreenDeep,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Target Complete! $loggedGlasses/$goalGlasses Glasses = +$coinsEarnedDisplay Coins",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RefGoldInk
                                    )
                                    Text(
                                        text = "Shabash! Ee roju hydration goal complete chesaru.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }

                    // 5. 7-Day Water History Bar Chart (Mon to Sun)
                    WaterSevenDayHistoryCard(history = historyItems)

                    // 6. Hydration Tip Card: "Roju 8 glasses water tagandi"
                    HydrationTipBannerCard()

                    // 7. Today's Intake Log Card
                    TodaysWaterIntakeLogCard(
                        logs = uiState.waterIntakeLogs,
                        expanded = showAllLogs,
                        onToggleExpand = { showAllLogs = !showAllLogs },
                        onDeleteEntry = onRemoveWaterLog
                    )

                    // 8. Water Reminder Toggle Card
                    WaterReminderToggleCard(
                        enabled = uiState.waterReminderEnabled,
                        onToggle = onToggleWaterReminder
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun WaterTrackerTopBar(
    title: String,
    reminderEnabled: Boolean,
    onBack: () -> Unit,
    onBellClick: () -> Unit,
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
                .testTag("water_back_button")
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            // Centered feel between left and right action buttons
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Water Tracker",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Rounded.WaterDrop,
                contentDescription = null,
                tint = WaterCyanGlow,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onBellClick,
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("water_bell_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Water Reminder Notifications",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    if (reminderEnabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LimeBright)
                        )
                    }
                }
            }

            Surface(
                onClick = onSettingsClick,
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("water_settings_button")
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
}

@Composable
private fun WaterHeroBottleAndRingSection(
    loggedGlasses: Int,
    goalGlasses: Int,
    drunkMl: Int,
    goalMl: Int,
    progress: Float,
    goalPercent: Int,
    coinsEarned: Int,
    goalComplete: Boolean
) {
    val animatedFill by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bottleFill"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = PureWhite.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.18f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Big Animated Water Bottle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BigAnimatedWaterBottle(
                        fillRatio = animatedFill,
                        isGoalComplete = goalComplete,
                        modifier = Modifier
                            .width(106.dp)
                            .height(178.dp)
                            .testTag("water_animated_bottle")
                    )
                    Text(
                        text = "$drunkMl / $goalMl ml",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = WaterAquaLight
                    )
                }

                // Right Column: Daily Goal Ring 75% + "6 / 8 Glasses" + Bonus Coins pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WaterDailyGoalRing(
                        progress = animatedFill,
                        goalPercent = goalPercent,
                        modifier = Modifier
                            .size(126.dp)
                            .testTag("water_goal_ring")
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeBright,
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = "$loggedGlasses / $goalGlasses Glasses",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = LimeDeepInk,
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                                .testTag("water_count_text")
                        )
                    }

                    // Gold Coin Reward pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, RefGold.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(RefGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stars,
                                    contentDescription = null,
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = "+$coinsEarned Coins Today",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            // 8 Mini Glasses Progress Row (matching reference visual row)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (slot in 1..goalGlasses) {
                    val isFilled = slot <= loggedGlasses
                    MiniWaterGlassSlot(isFilled = isFilled)
                }
            }
        }
    }
}

@Composable
private fun BigAnimatedWaterBottle(
    fillRatio: Float,
    isGoalComplete: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bottleWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val bubbleLift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubbleLift"
    )

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Animated water bottle showing ${(fillRatio * 100).toInt()} percent filled"
        }
    ) {
        val w = size.width
        val h = size.height

        // Bottle geometry
        val capWidth = w * 0.34f
        val capHeight = h * 0.085f
        val capLeft = (w - capWidth) / 2f
        val neckBottomY = h * 0.16f
        val shoulderBottomY = h * 0.25f
        val bodyLeft = w * 0.14f
        val bodyRight = w * 0.86f
        val bodyBottom = h * 0.96f
        val cornerR = w * 0.14f

        val bottleBodyPath = Path().apply {
            moveTo(w * 0.36f, capHeight + h * 0.015f)
            lineTo(w * 0.64f, capHeight + h * 0.015f)
            lineTo(w * 0.64f, neckBottomY)
            cubicTo(w * 0.66f, shoulderBottomY * 0.84f, bodyRight, shoulderBottomY * 0.90f, bodyRight, shoulderBottomY)
            lineTo(bodyRight, bodyBottom - cornerR)
            arcTo(
                rect = Rect(bodyRight - cornerR * 2f, bodyBottom - cornerR * 2f, bodyRight, bodyBottom),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(bodyLeft + cornerR, bodyBottom)
            arcTo(
                rect = Rect(bodyLeft, bodyBottom - cornerR * 2f, bodyLeft + cornerR * 2f, bodyBottom),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            lineTo(bodyLeft, shoulderBottomY)
            cubicTo(bodyLeft, shoulderBottomY * 0.90f, w * 0.34f, shoulderBottomY * 0.84f, w * 0.36f, neckBottomY)
            close()
        }

        // Subtle bottle glass backdrop
        drawPath(
            path = bottleBodyPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    PureWhite.copy(alpha = 0.22f),
                    PureWhite.copy(alpha = 0.10f)
                )
            )
        )

        // Clipped animated water fill inside bottle
        val clampedFill = fillRatio.coerceIn(0f, 1f)
        if (clampedFill > 0.01f) {
            clipPath(bottleBodyPath) {
                val liquidBottom = bodyBottom
                val liquidTopRange = bodyBottom - (capHeight + h * 0.03f)
                val waterSurfaceY = liquidBottom - (liquidTopRange * clampedFill)

                // Back wave layer (slightly lighter translucent wave)
                val backWave = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, waterSurfaceY)
                    val steps = 24
                    for (i in 0..steps) {
                        val x = (i / steps.toFloat()) * w
                        val yOffset = cos(wavePhase + i * 0.45f) * 4.5.dp.toPx()
                        lineTo(x, waterSurfaceY + yOffset)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = backWave,
                    color = WaterAquaLight.copy(alpha = 0.45f)
                )

                // Front main gradient wave
                val frontWave = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, waterSurfaceY)
                    val steps = 24
                    for (i in 0..steps) {
                        val x = (i / steps.toFloat()) * w
                        val yOffset = sin(wavePhase + i * 0.45f) * 5.dp.toPx()
                        lineTo(x, waterSurfaceY + yOffset)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = frontWave,
                    brush = Brush.verticalGradient(
                        colors = if (isGoalComplete) {
                            listOf(LimeAccent, WaterCyanGlow, WaterDeepFill)
                        } else {
                            listOf(WaterAquaLight, WaterCyanGlow, WaterDeepFill)
                        },
                        startY = waterSurfaceY,
                        endY = liquidBottom
                    )
                )

                // Rising bubbles inside liquid
                val bubbleTravel = (liquidBottom - waterSurfaceY).coerceAtLeast(16f)
                val bubbleSpecs = listOf(
                    Triple(0.32f, 0.0f, 3.2.dp.toPx()),
                    Triple(0.52f, 0.35f, 4.2.dp.toPx()),
                    Triple(0.66f, 0.65f, 2.8.dp.toPx()),
                    Triple(0.42f, 0.82f, 3.0.dp.toPx())
                )
                bubbleSpecs.forEach { (xRatio, phaseOffset, r) ->
                    val cycle = (bubbleLift + phaseOffset) % 1f
                    val by = liquidBottom - cycle * (bubbleTravel * 0.88f) - 6.dp.toPx()
                    if (by > waterSurfaceY + 6.dp.toPx()) {
                        val bx = w * xRatio + sin(cycle * 6.28f) * 3.dp.toPx()
                        drawCircle(
                            color = PureWhite.copy(alpha = (1f - cycle) * 0.65f),
                            radius = r,
                            center = Offset(bx, by)
                        )
                    }
                }
            }
        }

        // Bottle measurement tick marks on right side
        val tickLevels = listOf(0.25f, 0.50f, 0.75f)
        tickLevels.forEach { level ->
            val ty = bodyBottom - (bodyBottom - shoulderBottomY) * level
            drawLine(
                color = PureWhite.copy(alpha = 0.55f),
                start = Offset(bodyRight - 14.dp.toPx(), ty),
                end = Offset(bodyRight - 4.dp.toPx(), ty),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Crisp bottle specular highlight streak on left
        drawLine(
            color = PureWhite.copy(alpha = 0.42f),
            start = Offset(bodyLeft + 9.dp.toPx(), shoulderBottomY + 10.dp.toPx()),
            end = Offset(bodyLeft + 9.dp.toPx(), bodyBottom - 16.dp.toPx()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Bottle glass outline
        drawPath(
            path = bottleBodyPath,
            color = PureWhite.copy(alpha = 0.85f),
            style = Stroke(width = 2.6.dp.toPx())
        )

        // Bottle cap (Lime green accent cap matching Walk & Suraksha palette)
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(LimeAccent, LimeBright)),
            topLeft = Offset(capLeft, 0f),
            size = Size(capWidth, capHeight),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawRoundRect(
            color = PureWhite.copy(alpha = 0.7f),
            topLeft = Offset(capLeft, 0f),
            size = Size(capWidth, capHeight),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Composable
private fun WaterDailyGoalRing(
    progress: Float,
    goalPercent: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 11.dp.toPx()
            val inset = strokeW / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Outer soft glow ring
            drawArc(
                color = LimeAccent.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW + 6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Background track
            drawArc(
                color = PureWhite.copy(alpha = 0.18f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            // Active glowing gradient arc
            if (progress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(WaterCyanGlow, LimeAccent, LimeBright, WaterCyanGlow)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$goalPercent%",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = PureWhite
            )
            Text(
                text = "Daily Goal",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = LimeAccent
            )
        }
    }
}

@Composable
private fun MiniWaterGlassSlot(isFilled: Boolean) {
    Canvas(modifier = Modifier.size(width = 22.dp, height = 28.dp)) {
        val w = size.width
        val h = size.height
        val glassPath = Path().apply {
            moveTo(w * 0.12f, h * 0.10f)
            lineTo(w * 0.88f, h * 0.10f)
            lineTo(w * 0.76f, h * 0.92f)
            lineTo(w * 0.24f, h * 0.92f)
            close()
        }
        if (isFilled) {
            val fillPath = Path().apply {
                moveTo(w * 0.16f, h * 0.28f)
                lineTo(w * 0.84f, h * 0.28f)
                lineTo(w * 0.76f, h * 0.92f)
                lineTo(w * 0.24f, h * 0.92f)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(listOf(WaterAquaLight, WaterDeepFill))
            )
        }
        drawPath(
            path = glassPath,
            color = if (isFilled) PureWhite.copy(alpha = 0.92f) else PureWhite.copy(alpha = 0.35f),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
}

@Composable
private fun WaterThreeKpiCardsRow(
    drunkMl: Int,
    remainingMl: Int,
    coinsEarned: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Card 1: 1500 ml Drunk
        WaterKpiWhiteCard(
            icon = Icons.Rounded.WaterDrop,
            iconTint = AccentWaterBlue,
            iconBg = AccentWaterBlueSoft,
            valueText = "$drunkMl ml",
            labelText = "Drunk",
            valueColor = AccentWaterBlueDark,
            modifier = Modifier
                .weight(1f)
                .testTag("water_drunk_card")
        )

        // Card 2: 500 ml Remaining
        WaterKpiWhiteCard(
            icon = Icons.Rounded.HourglassBottom,
            iconTint = ForestGreenPrimary,
            iconBg = ForestGreenSoft,
            valueText = "$remainingMl ml",
            labelText = "Remaining",
            valueColor = ForestGreenDeep,
            modifier = Modifier
                .weight(1f)
                .testTag("water_remaining_card")
        )

        // Card 3: +10 Coins Earned
        WaterKpiWhiteCard(
            icon = Icons.Rounded.Stars,
            iconTint = RefGoldInk,
            iconBg = RefGold,
            valueText = "+$coinsEarned Coins",
            labelText = "Earned",
            valueColor = RefGoldInk,
            modifier = Modifier
                .weight(1f)
                .testTag("water_coins_card")
        )
    }
}

@Composable
private fun WaterKpiWhiteCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    valueText: String,
    labelText: String,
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    contentDescription = labelText,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = InkSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WaterPrimaryAddCard(
    selectedQuickMl: Int,
    onSelectQuickMl: (Int) -> Unit,
    onOpenCustomDialog: () -> Unit,
    onAddOneGlass: () -> Unit,
    onRemoveOneGlass: () -> Unit,
    onAddQuickAmount: (Int) -> Unit,
    canUndo: Boolean
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
        shadowElevation = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Add Water Intake",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ForestGreenSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "1 Glass = 250 ml",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenPrimary
                        )
                    }
                }
            }

            // Primary Lime Green "+ Add 1 Glass" Button + compact Undo "-1"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onRemoveOneGlass,
                    enabled = canUndo,
                    shape = RoundedCornerShape(16.dp),
                    color = if (canUndo) ForestGreenSoft else ForestGreenSoft.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, ForestGreenBorder),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("water_remove_glass_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Remove 1 Glass",
                            tint = if (canUndo) ForestGreenDeep else InkSecondary.copy(alpha = 0.4f)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(listOf(LimeAccent, LimeBright))
                        )
                        .clickable(onClick = onAddOneGlass)
                        .testTag("water_add_glass_button"),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = LimeDeepInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+ Add 1 Glass",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = LimeDeepInk,
                            maxLines = 1
                        )
                    }
                }
            }

            // Quick Add Chips (+100 mL, +250 mL, +500 mL, Custom mL) inspired by reference
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickAmounts = listOf(100, 250, 500)
                quickAmounts.forEach { ml ->
                    val isSelected = selectedQuickMl == ml
                    Surface(
                        onClick = {
                            onSelectQuickMl(ml)
                            onAddQuickAmount(ml)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) LimeBright.copy(alpha = 0.25f) else AccentWaterBlueSoft.copy(alpha = 0.45f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ForestGreenPrimary else AccentWaterBlue.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("water_quick_${ml}_button")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = AccentWaterBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "+$ml ml",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    onClick = onOpenCustomDialog,
                    shape = RoundedCornerShape(14.dp),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, ForestGreenBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("water_custom_ml_button")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Custom",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenDeep,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WaterSevenDayHistoryCard(
    history: List<WaterDayHistoryItem>
) {
    val defaultIndex = remember(history) {
        val idx = history.indexOfFirst { it.isToday }
        if (idx >= 0) idx else history.lastIndex.coerceAtLeast(0)
    }
    var selectedIdx by remember(history.size, defaultIndex) { mutableIntStateOf(defaultIndex) }
    val activeDay = history.getOrElse(selectedIdx) { WaterDayHistoryItem("Sun", 1500, 2000, true) }
    val maxScaleMl = remember(history) {
        (history.maxOfOrNull { maxOf(it.intakeMl, it.goalMl) } ?: 2000).coerceAtLeast(2000)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("water_7day_history_card")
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
                Column {
                    Text(
                        text = "7-Day Water History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                    Text(
                        text = "${activeDay.dayLabel}: ${activeDay.intakeMl} ml (${activeDay.intakeMl / 250} glasses)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentWaterBlueDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, ForestGreenBorder)
                ) {
                    Text(
                        text = "Mon - Sun",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Bar Chart Mon to Sun
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                // Goal dashed line at 2000ml
                val goalRatio = (2000f / maxScaleMl.toFloat()).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(114.dp)
                        .align(Alignment.TopCenter)
                ) {
                    val yGoal = size.height * (1f - goalRatio)
                    drawLine(
                        color = ForestGreenPrimary.copy(alpha = 0.25f),
                        start = Offset(0f, yGoal),
                        end = Offset(size.width, yGoal),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    history.forEachIndexed { index, item ->
                        val ratio = (item.intakeMl.toFloat() / maxScaleMl.toFloat()).coerceIn(0.06f, 1f)
                        val animatedRatio by animateFloatAsState(
                            targetValue = ratio,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "waterBar_$index"
                        )
                        val isSelected = index == selectedIdx
                        val reachedGoal = item.intakeMl >= item.goalMl
                        val barColor = when {
                            item.isToday -> Brush.verticalGradient(listOf(LimeBright, AccentWaterBlue))
                            isSelected -> Brush.verticalGradient(listOf(WaterCyanGlow, AccentWaterBlueDark))
                            reachedGoal -> Brush.verticalGradient(listOf(EmeraldProgress, ForestGreenPrimary))
                            else -> Brush.verticalGradient(
                                listOf(
                                    AccentWaterBlue.copy(alpha = 0.42f),
                                    AccentWaterBlue.copy(alpha = 0.28f)
                                )
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedIdx = index }
                                .padding(horizontal = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (item.isToday) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = "Today",
                                    tint = AccentWaterBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(13.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .fillMaxHeight(animatedRatio)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(barColor)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = item.dayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (item.isToday || isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = if (item.isToday || isSelected) ForestGreenDeep else InkSecondary,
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
private fun HydrationTipBannerCard() {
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
            .testTag("water_hydration_tip_card")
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
                    contentDescription = "Hydration Tip",
                    tint = LimeDeepInk,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Hydration Tip",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = LimeAccent
                )
                Text(
                    text = "Roju 8 glasses water tagandi",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
                Text(
                    text = "Drink a glass of water 30 mins before meals to boost metabolism & earn daily coins!",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.86f)
                )
            }
        }
    }
}

@Composable
private fun TodaysWaterIntakeLogCard(
    logs: List<WaterIntakeEntry>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onDeleteEntry: (String, Int) -> Unit
) {
    val displayedLogs = if (expanded) logs else logs.take(3)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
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
                    text = "Today's Intake",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
                if (logs.size > 3) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleExpand)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expanded) "Show Less" else "View All",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (displayedLogs.isEmpty()) {
                Text(
                    text = "No water logged yet today. Tap + Add 1 Glass above to start!",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            } else {
                displayedLogs.forEachIndexed { idx, entry ->
                    if (idx > 0) {
                        HorizontalDivider(color = ForestGreenSoft)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AccentWaterBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = AccentWaterBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${entry.amountMl} ml",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "${entry.timeLabel} • ${entry.noteLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            onClick = { onDeleteEntry(entry.id, entry.amountMl) },
                            shape = CircleShape,
                            color = ForestGreenSoft,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove entry",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LimeBright.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, LimeBright)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = ForestGreenPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Logged",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ForestGreenDeep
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
private fun WaterReminderToggleCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("water_reminder_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AccentWaterBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = AccentWaterBlue,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Water Reminder",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
                Text(
                    text = "Every 2 hours • 9 AM - 9 PM",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = ForestGreenPrimary,
                    uncheckedThumbColor = PureWhite,
                    uncheckedTrackColor = InkSecondary.copy(alpha = 0.3f)
                ),
                modifier = Modifier.testTag("water_reminder_switch")
            )
        }
    }
}

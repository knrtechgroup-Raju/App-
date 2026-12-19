package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.WalkSurakshaUiState
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.AccentWaterBlueSoft
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.RefCoralSoft
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefOrange
import com.example.ui.theme.RefOrangeDark
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Curved Deep Forest Green Top Hero matching the international fitness-rewards UI:
 * - Top bar: Menu, Location pill, Gemini AI, Notification Bell, Settings, Coins Pill
 * - Greeting: "Good Morning, <Name>!" + "Walk for a Better Tomorrow"
 * - Centered glowing Lime-to-Emerald circular step ring with 42sp ExtraBold step counter
 * - 3-column KM / Kcal / Min metric strip + Start Walk / +500 Steps / Sync controls
 */
@Composable
fun HomeForestHeroDashboard(
    uiState: WalkSurakshaUiState,
    onOpenDrawer: () -> Unit,
    onOpenAccount: () -> Unit,
    onRewardsClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGeminiAgent: () -> Unit,
    onStartWalking: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onRequestPedometerSync: () -> Unit,
    onHealthScoreClick: () -> Unit = {},
    onYourProgressClick: () -> Unit = {},
    onDailyQuizClick: () -> Unit = {}
) {
    val walkPalette = WalkTheme.colors
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    val cities = remember { listOf("Hyderabad", "Bhadradri • TS", "Warangal", "Vijayawada", "Visakhapatnam") }
    var selectedCity by remember { mutableStateOf("Hyderabad") }
    var cityMenuExpanded by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.stepProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "heroStepRingProgress"
    )

    val distanceKm = remember(uiState.todaySteps) {
        String.format(Locale.US, "%.1f", uiState.todaySteps * 0.000711f)
    }
    val caloriesLabel = remember(uiState.todaySteps) {
        "${(uiState.todaySteps * 0.04112f).toInt()}"
    }
    val minutesLabel = remember(uiState.todaySteps) {
        val mins = ((uiState.todaySteps * 0.467f) / 60f).toInt().coerceAtLeast(if (uiState.todaySteps > 0) 1 else 0)
        "$mins"
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Subtle sunlit radial glow behind the step ring
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LimeAccent.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.34f),
                    radius = size.width * 0.56f
                ),
                radius = size.width * 0.56f,
                center = Offset(size.width * 0.5f, size.height * 0.34f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Top Bar: Menu + Location "Hyderabad v" + AI / Bell / Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = onOpenDrawer,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hamburger_menu_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "WalkSuraksha Menu",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { cityMenuExpanded = true },
                            shape = RoundedCornerShape(50),
                            color = PureWhite.copy(alpha = 0.10f),
                            modifier = Modifier.testTag("home_location_selector")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "Location",
                                    tint = PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = selectedCity,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Select city",
                                    tint = PureWhite.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = cityMenuExpanded,
                            onDismissRequest = { cityMenuExpanded = false }
                        ) {
                            cities.forEach { city ->
                                DropdownMenuItem(
                                    text = { Text(city) },
                                    onClick = {
                                        selectedCity = city
                                        cityMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onOpenGeminiAgent,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("home_gemini_agent_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Ask Gemini AI Agent",
                                tint = LimeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenAccount,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("home_profile_account_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications & Account",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 9.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(LimeAccent)
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenAccount,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, LimeAccent),
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("home_profile_avatar_button")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ramesh_avatar_1797412449484),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Surface(
                        onClick = onOpenSettings,
                        shape = CircleShape,
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("home_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Greeting + Compact Walk & Suraksha Brand Crest
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAccount)
                ) {
                    Text(
                        text = "Good Morning!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Walk for a Better Tomorrow",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        WalkingManWithLeavesLogo(modifier = Modifier.size(20.dp))
                        Text(
                            text = "RevInsure",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LimeAccent,
                            maxLines = 1
                        )
                    }
                }
            }

            // Middle: Big Green Glowing Progress Ring - "4,500 / 10,000 Steps"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_steps_hero_card"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onStartWalking),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 15.dp.toPx()
                        val inset = strokePx / 2f + 4.dp.toPx()
                        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                        val sweep = (360f * animatedProgress).coerceAtLeast(10f)

                        // Ambient green radial glow inside/around ring
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    LimeAccent.copy(alpha = 0.16f),
                                    LimeBright.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.width * 0.54f
                            ),
                            radius = size.width * 0.54f,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )

                        // Track arc
                        drawArc(
                            color = PureWhite.copy(alpha = 0.16f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        // Outer soft lime glow halos
                        drawArc(
                            color = LimeAccent.copy(alpha = 0.20f),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx + 12.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = LimeBright.copy(alpha = 0.34f),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx + 5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Crisp glowing Lime-to-Emerald progress arc
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    LimeAccent,
                                    LimeBright,
                                    EmeraldProgress,
                                    LimeAccent
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        // Bright luminous tip dot
                        val endAngleRad = Math.toRadians((-90f + sweep).toDouble())
                        val radius = arcSize.width / 2f
                        val tipX = size.width / 2f + (cos(endAngleRad) * radius).toFloat()
                        val tipY = size.height / 2f + (sin(endAngleRad) * radius).toFloat()
                        drawCircle(
                            color = LimeAccent.copy(alpha = 0.45f),
                            radius = 10.dp.toPx(),
                            center = Offset(tipX, tipY)
                        )
                        drawCircle(
                            color = PureWhite,
                            radius = 4.5.dp.toPx(),
                            center = Offset(tipX, tipY)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = "Walking Man",
                            tint = PureWhite,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = formatter.format(uiState.todaySteps),
                            style = MaterialTheme.typography.displayLarge,
                            color = PureWhite,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "/ ${formatter.format(uiState.stepGoal)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "Steps",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            // Below Ring: 3 Metric Cards (KM | Kcal | Min)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroStatMiniCard(
                    icon = Icons.Rounded.LocationOn,
                    tint = LimeAccent,
                    value = distanceKm,
                    label = "KM",
                    modifier = Modifier.weight(1f)
                )
                HeroStatMiniCard(
                    icon = Icons.Rounded.LocalFireDepartment,
                    tint = RefGold,
                    value = caloriesLabel,
                    label = "Kcal",
                    modifier = Modifier.weight(1f)
                )
                HeroStatMiniCard(
                    icon = Icons.Rounded.Timer,
                    tint = LimeAccent,
                    value = minutesLabel,
                    label = "Min",
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick Walk Controls (Start Walk | +500 Steps | Sync)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onStartWalking,
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(LimeAccent, LimeBright)))
                        .testTag("start_walking_cta_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = LimeDeepInk,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Start Walk",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = LimeDeepInk,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    onClick = { onAddSteps(500) },
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1.05f)
                        .height(42.dp)
                        .testTag("add_steps_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = "+500 Steps",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    onClick = onRequestPedometerSync,
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .weight(0.85f)
                        .height(42.dp)
                        .testTag("sync_sensor_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sensors,
                            contentDescription = null,
                            tint = LimeAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (uiState.pedometer.isLiveListening) "Live" else "Sync",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Below: 2 Small White Cards (Daily Coins & Health Score)
            DailyCoinsAndHealthScoreRow(
                coins = uiState.coins,
                healthScore = uiState.healthScore,
                healthStatusLabel = uiState.healthStatusLabel,
                onCoinsClick = onRewardsClick,
                onHealthScoreClick = onHealthScoreClick
            )

            // Below: Your Progress Bar (45% with remaining steps left)
            YourProgressGoalCard(
                uiState = uiState,
                onClick = onYourProgressClick,
                onDarkHero = true
            )

            // Below: Daily Quiz White Card with Gift Box Image
            HomeDailyQuizBannerCard(
                quizCompletedToday = uiState.quizCompletedToday,
                completedCount = uiState.completedDailyQuizCount,
                totalQuestions = uiState.dailyQuizQuestions.size,
                totalCoins = uiState.dailyQuizQuestions.sumOf { it.rewardCoins },
                onQuizClick = onDailyQuizClick
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun HeroStatMiniCard(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.16f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = PureWhite,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.82f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun GoldCoinsStackIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Left stack of 3 gold coins
        for (i in 0 until 3) {
            val cy = h * (0.76f - i * 0.13f)
            drawOval(
                color = RefOrangeDark,
                topLeft = Offset(w * 0.08f, cy - h * 0.07f),
                size = Size(w * 0.44f, h * 0.22f)
            )
            drawOval(
                brush = Brush.linearGradient(listOf(Color(0xFFFDE047), RefGold)),
                topLeft = Offset(w * 0.08f, cy - h * 0.11f),
                size = Size(w * 0.44f, h * 0.20f)
            )
        }

        // Tall right stack of 5 gold coins
        for (i in 0 until 5) {
            val cy = h * (0.76f - i * 0.12f)
            drawOval(
                color = RefOrangeDark,
                topLeft = Offset(w * 0.44f, cy - h * 0.07f),
                size = Size(w * 0.46f, h * 0.22f)
            )
            drawOval(
                brush = Brush.linearGradient(listOf(Color(0xFFFEF08A), RefGold)),
                topLeft = Offset(w * 0.44f, cy - h * 0.11f),
                size = Size(w * 0.46f, h * 0.20f)
            )
        }

        // Front tilted shiny coin badge
        drawCircle(
            color = RefOrangeDark,
            radius = w * 0.20f,
            center = Offset(w * 0.34f, h * 0.68f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), RefGold, RefOrange)),
            radius = w * 0.18f,
            center = Offset(w * 0.34f, h * 0.66f)
        )
    }
}

@Composable
fun DailyCoinsAndHealthScoreRow(
    coins: Int,
    healthScore: Int,
    healthStatusLabel: String,
    onCoinsClick: () -> Unit,
    onHealthScoreClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onCoinsClick,
            shape = RoundedCornerShape(18.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.goldBorder),
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1f)
                .testTag("home_daily_coins_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(walkPalette.goldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    GoldCoinsStackIcon(modifier = Modifier.size(34.dp))
                }
                Column {
                    Text(
                        text = "Daily Coins",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = walkPalette.inkSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "$coins",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            color = walkPalette.inkPrimary,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(RefGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "₹",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LimeDeepInk
                            )
                        }
                    }
                }
            }
        }

        Surface(
            onClick = onHealthScoreClick,
            shape = RoundedCornerShape(18.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1f)
                .testTag("home_health_score_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(RefCoralSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Health Score Heart",
                        tint = RefCoralRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "Health Score",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = walkPalette.inkSecondary
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 23.sp,
                                    color = walkPalette.inkPrimary
                                )
                            ) {
                                append("$healthScore")
                            }
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = walkPalette.inkSecondary
                                )
                            ) {
                                append(" /100")
                            }
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun YourProgressGoalCard(
    uiState: WalkSurakshaUiState,
    onClick: () -> Unit,
    onDarkHero: Boolean = false
) {
    val walkPalette = WalkTheme.colors
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }

    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onDarkHero) Modifier.padding(horizontal = 4.dp, vertical = 2.dp) else Modifier.padding(16.dp)),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Progress",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (onDarkHero) PureWhite else walkPalette.inkPrimary
                )
                Text(
                    text = "${uiState.stepPercent}%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (onDarkHero) PureWhite else walkPalette.emerald
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(LimeAccent, EmeraldProgress))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = LimeDeepInk
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (onDarkHero) PureWhite.copy(alpha = 0.22f) else walkPalette.cardMuted)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(uiState.stepProgress.coerceAtLeast(0.06f))
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(LimeBright, LimeAccent)))
                    )
                }

                Text(
                    text = "${formatter.format(uiState.remainingSteps)} left",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (onDarkHero) PureWhite else walkPalette.inkPrimary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    if (onDarkHero) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .testTag("home_your_progress_card")
        ) {
            content()
        }
    } else {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_your_progress_card")
        ) {
            content()
        }
    }
}

@Composable
fun HomeDailyQuizBannerCard(
    quizCompletedToday: Boolean,
    completedCount: Int = 0,
    totalQuestions: Int = 5,
    totalCoins: Int = 25,
    onQuizClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    val allDone = quizCompletedToday || (totalQuestions > 0 && completedCount >= totalQuestions)
    Surface(
        onClick = onQuizClick,
        shape = RoundedCornerShape(20.dp),
        color = walkPalette.cardSurface,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_quiz_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Daily Quiz",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = walkPalette.inkPrimary
                )
                Text(
                    text = when {
                        allDone -> "All $totalQuestions Completed Today ✓"
                        completedCount > 0 -> "$completedCount/$totalQuestions Done • Win $totalCoins Coins"
                        else -> "Win $totalCoins Coins"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (allDone) walkPalette.emerald else walkPalette.inkSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(walkPalette.emeraldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.img_quiz_gift_box_1797357053585),
                    contentDescription = "Daily Quiz Gift Box",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }
        }
    }
}

@Composable
fun FamilySafetyStatusBannerCard(
    memberCount: Int,
    onClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_family_safety_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Family Safety Status • $memberCount Members",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenPrimary
                )
                Text(
                    text = "All Family Members are Safe ✓",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = walkPalette.inkPrimary
                )
            }

            Surface(
                shape = CircleShape,
                color = ForestGreenDeep,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Family Safe Shield",
                        tint = LimeAccent,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyChallengePromoCard(
    onJoinChallenge: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    Surface(
        onClick = onJoinChallenge,
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_challenge_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(RefGold.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Daily Challenge",
                    tint = RefGold,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Daily Challenge",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenPrimary
                )
                Text(
                    text = "10,000 Steps Challenge",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = walkPalette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Ends in",
                        style = MaterialTheme.typography.labelSmall,
                        color = walkPalette.inkSecondary
                    )
                    CountdownChip("05")
                    Text(":", style = MaterialTheme.typography.labelSmall, color = walkPalette.inkSecondary)
                    CountdownChip("18")
                    Text(":", style = MaterialTheme.typography.labelSmall, color = walkPalette.inkSecondary)
                    CountdownChip("45")
                }
            }

            Surface(
                onClick = onJoinChallenge,
                shape = RoundedCornerShape(50),
                color = LimeAccent,
                modifier = Modifier.height(40.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Join",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownChip(value: String) {
    val walkPalette = WalkTheme.colors
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = walkPalette.cardSurface,
        border = BorderStroke(1.dp, walkPalette.goldBorder)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = walkPalette.inkPrimary,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun PrizeAndParticipantsRow(
    onPrizeClick: () -> Unit,
    onParticipantsClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            onClick = onPrizeClick,
            shape = RoundedCornerShape(18.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .weight(1f)
                .testTag("home_prize_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RefCoralSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Prize",
                        tint = RefCoralRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "Prize Pool",
                        style = MaterialTheme.typography.labelSmall,
                        color = walkPalette.inkSecondary
                    )
                    Text(
                        text = "₹ 5,000",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = walkPalette.inkPrimary
                    )
                }
            }
        }

        Surface(
            onClick = onParticipantsClick,
            shape = RoundedCornerShape(18.dp),
            color = walkPalette.cardSurface,
            border = BorderStroke(1.dp, walkPalette.cardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .weight(1f)
                .testTag("home_leaderboard_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    ParticipantBubble("S", ForestGreenPrimary)
                    ParticipantBubble("P", LimeBright)
                    ParticipantBubble("N", RefOrange)
                }
                Column {
                    Text(
                        text = "256",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = walkPalette.inkPrimary
                    )
                    Text(
                        text = "Walkers",
                        style = MaterialTheme.typography.labelSmall,
                        color = walkPalette.inkSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ParticipantBubble(letter: String, color: Color) {
    Surface(
        shape = CircleShape,
        color = color,
        border = BorderStroke(1.5.dp, PureWhite),
        modifier = Modifier.size(26.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
        }
    }
}

@Composable
fun TodaysHealthCardsRow(
    waterGlasses: Int,
    waterGoal: Int,
    onAddGlass: () -> Unit,
    onOpenWaterScreen: () -> Unit,
    onOpenBpSugarScreen: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    val totalSlots = waterGoal.coerceAtLeast(8)
    val filledCount = waterGlasses.coerceIn(0, totalSlots)
    val waterLiters = String.format(Locale.US, "%.1f", filledCount * 0.25f)
    val goalLiters = String.format(Locale.US, "%.1f", totalSlots * 0.25f)
    val waterProgress = (filledCount.toFloat() / totalSlots.toFloat()).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Health",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenWaterScreen)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "View all",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = LimeAccent
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = LimeAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Drink Water Card
            Surface(
                onClick = onOpenWaterScreen,
                shape = RoundedCornerShape(18.dp),
                color = walkPalette.cardSurface,
                border = BorderStroke(1.dp, walkPalette.cardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_water_intake_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentWaterBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = "Water",
                                tint = AccentWaterBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Drink Water",
                                style = MaterialTheme.typography.titleMedium,
                                color = walkPalette.inkPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "$waterLiters / $goalLiters L",
                                style = MaterialTheme.typography.labelSmall,
                                color = walkPalette.inkSecondary
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = AccentWaterBlue,
                        trackColor = AccentWaterBlueSoft
                    )

                    Button(
                        onClick = onAddGlass,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeAccent,
                            contentColor = ForestGreenDeep
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("home_water_add_glass_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add Water",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Right: Heart Rate / Vitals Card
            Surface(
                onClick = onOpenBpSugarScreen,
                shape = RoundedCornerShape(18.dp),
                color = walkPalette.cardSurface,
                border = BorderStroke(1.dp, walkPalette.cardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_heart_rate_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(RefCoralSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Heart Rate",
                                tint = RefCoralRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Heart Rate",
                                style = MaterialTheme.typography.titleMedium,
                                color = walkPalette.inkPrimary,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "72 BPM",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = walkPalette.inkPrimary
                                )
                                Text(
                                    text = "Normal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = walkPalette.emerald
                                )
                            }
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    ) {
                        val w = size.width
                        val mid = size.height / 2f
                        val path = Path().apply {
                            moveTo(0f, mid)
                            lineTo(w * 0.25f, mid)
                            lineTo(w * 0.35f, 0f)
                            lineTo(w * 0.45f, size.height)
                            lineTo(w * 0.55f, mid)
                            lineTo(w, mid)
                        }
                        drawPath(
                            path = path,
                            color = RefCoralRed,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Button(
                        onClick = onOpenBpSugarScreen,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeAccent,
                            contentColor = ForestGreenDeep
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("home_measure_heart_button")
                    ) {
                        Text(
                            text = "Measure",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SosHoldEmergencyCard(
    onSosTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val latestOnTriggered by rememberUpdatedState(onSosTriggered)

    var isPressed by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var secondsLeft by remember { mutableIntStateOf(3) }
    var showTapHint by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (!isPressed) {
            holdProgress = 0f
            secondsLeft = 3
            return@LaunchedEffect
        }
        showTapHint = false
        val startMs = System.currentTimeMillis()
        val totalMs = 3000L
        while (isPressed) {
            val elapsed = System.currentTimeMillis() - startMs
            holdProgress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            secondsLeft = (((totalMs - elapsed) + 999L) / 1000L).toInt().coerceIn(1, 3)
            if (elapsed >= totalMs) {
                isPressed = false
                holdProgress = 0f
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                latestOnTriggered()
                break
            }
            delay(25L)
        }
    }

    LaunchedEffect(showTapHint) {
        if (showTapHint) {
            delay(2200L)
            showTapHint = false
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AccentSosRedSoft,
        border = BorderStroke(1.5.dp, AccentSosRed),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    val downMs = System.currentTimeMillis()
                    isPressed = true
                    val upEvent = try {
                        waitForUpOrCancellation()
                    } finally {
                        isPressed = false
                    }
                    val heldMs = System.currentTimeMillis() - downMs
                    if (upEvent != null && heldMs in 40L..2900L) {
                        showTapHint = true
                        Toast.makeText(
                            context,
                            "Hold SOS button for 3 seconds to alert Indu & Sathish",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .testTag("home_sos_hold_button")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
        ) {
            if (holdProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(holdProgress)
                        .height(62.dp)
                        .background(AccentSosRed)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (holdProgress > 0.3f) PureWhite else AccentSosRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "SOS Hold 3 Seconds",
                            tint = if (holdProgress > 0.3f) AccentSosRed else PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = when {
                                isPressed -> "Hold SOS... ${secondsLeft}s"
                                showTapHint -> "Press & Hold 3 Seconds!"
                                else -> "SOS Emergency • Hold 3 Sec"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (holdProgress > 0.55f) PureWhite else AccentSosRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isPressed) {
                                "Sending alert + Kothagudem location to Indu & Sathish..."
                            } else {
                                "Alert Indu & Sathish + Kothagudem GPS"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (holdProgress > 0.55f) PureWhite.copy(alpha = 0.92f) else ForestGreenDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isPressed) PureWhite else AccentSosRed
                ) {
                    Text(
                        text = if (isPressed) "${secondsLeft}s" else "HOLD 3s",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isPressed) AccentSosRed else PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeBottomNavigationBar(
    activeDestination: AppDestination = AppDestination.WalkAndRun,
    onHomeClick: () -> Unit,
    onReportsClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onStoreClick: () -> Unit = {},
    onProClick: () -> Unit = {},
    onWalkClick: () -> Unit = onProClick,
    onSosClick: () -> Unit = {},
    onActivityClick: () -> Unit = onWalkClick,
    onRewardsClick: () -> Unit = onStoreClick,
    onInsuranceClick: () -> Unit = onFriendsClick,
    onProfileClick: () -> Unit = onProClick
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
            BottomBarNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = activeDestination == AppDestination.WalkAndRun,
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_home_button")
            )

            BottomBarNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = activeDestination == AppDestination.LiveGpsTracker ||
                    activeDestination == AppDestination.Challenges,
                onClick = onActivityClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_activity_button")
            )

            BottomBarNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = activeDestination == AppDestination.Reward ||
                    activeDestination == AppDestination.ReferEarn ||
                    activeDestination == AppDestination.Leaderboard,
                onClick = onRewardsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_rewards_button")
            )

            BottomBarNavTab(
                icon = Icons.Rounded.VerifiedUser,
                label = "Insurance",
                selected = activeDestination == AppDestination.InsurancePlans,
                onClick = onInsuranceClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_insurance_button")
            )

            BottomBarNavTab(
                icon = Icons.Rounded.Person,
                label = "Profile",
                selected = activeDestination == AppDestination.Account ||
                    activeDestination == AppDestination.Settings,
                onClick = onProfileClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_profile_button")
            )
        }
    }
}

@Composable
private fun BottomBarNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeInk = ForestGreenDeep
    val inactiveGrey = Color(0xFF6B7280)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) LimeBright else Color.Transparent,
        modifier = modifier.height(52.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeInk else inactiveGrey,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) activeInk else inactiveGrey,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

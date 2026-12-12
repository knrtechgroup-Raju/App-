package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.data.AppDestination
import com.example.data.WalkSurakshaUiState
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefBlue
import com.example.ui.theme.RefBlueBorder
import com.example.ui.theme.RefBlueDark
import com.example.ui.theme.RefBlueSoft
import com.example.ui.theme.RefCoralRed
import com.example.ui.theme.RefCoralSoft
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldBorder
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.RefGreen
import com.example.ui.theme.RefGreenBorder
import com.example.ui.theme.RefGreenDark
import com.example.ui.theme.RefGreenSoft
import com.example.ui.theme.RefOrange
import com.example.ui.theme.RefOrangeDark
import com.example.ui.theme.SurfaceMuted
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeTopHeaderBar(
    userName: String,
    coins: Int,
    onOpenDrawer: () -> Unit,
    onOpenAccount: () -> Unit,
    onSosClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGeminiAgent: () -> Unit = {}
) {
    val displayName = userName.ifBlank { "Sai" }
    val brandTitle = remember {
        buildAnnotatedString {
            withStyle(SpanStyle(color = RefBlue, fontWeight = FontWeight.ExtraBold)) {
                append("Walk")
            }
            withStyle(SpanStyle(color = RefGreen, fontWeight = FontWeight.ExtraBold)) {
                append("Suraksha")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Menu | WalkSuraksha Brand | Notification Bell + Settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onOpenDrawer,
                shape = CircleShape,
                color = PureWhite,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("hamburger_menu_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open menu",
                        tint = InkPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Text(
                text = brandTitle,
                fontSize = 21.sp,
                letterSpacing = (-0.3).sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    onClick = onOpenGeminiAgent,
                    shape = CircleShape,
                    color = RefBlueSoft,
                    border = BorderStroke(1.dp, RefBlueBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("home_gemini_agent_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ask Gemini AI Agent",
                            tint = RefBlue,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Surface(
                    onClick = onOpenAccount,
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("home_profile_account_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Account & Alerts",
                            tint = InkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 7.dp, end = 8.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(RefCoralRed)
                        )
                    }
                }

                Surface(
                    onClick = onOpenSettings,
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("home_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Row 2: Greeting + Gold Coin Balance Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenAccount)
                    .padding(vertical = 2.dp)
            ) {
                Text(
                    text = "Good Morning, $displayName 👋",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp
                    ),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onRewardsClick,
                shape = RoundedCornerShape(50),
                color = PureWhite,
                border = BorderStroke(1.dp, RefGoldBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .height(36.dp)
                    .testTag("coins_voucher_card")
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(RefGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "₹",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }
                    Text(
                        text = "$coins Coins",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun FamilySafetyStatusBannerCard(
    memberCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_family_safety_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(RefBlue, RefBlueDark)
                    )
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Family Safety Status • $memberCount Members",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "All Family Members are Safe ✓",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        ),
                        color = PureWhite
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "Family Safe Shield",
                            tint = RefGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeroStepsProgressSection(
    uiState: WalkSurakshaUiState,
    onStartWalking: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onRequestPedometerSync: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.stepProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "stepRingProgress"
    )
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    val distanceKm = remember(uiState.todaySteps) {
        String.format(Locale.US, "%.2f Km", uiState.todaySteps * 0.0007533f)
    }
    val caloriesLabel = remember(uiState.todaySteps) {
        String.format(Locale.US, "%.1f kcal", uiState.todaySteps * 0.04478f)
    }
    val timeLabel = remember(uiState.todaySteps) {
        val totalSecs = (uiState.todaySteps * 0.78f).toInt().coerceAtLeast(60)
        val mins = totalSecs / 60
        val secs = totalSecs % 60
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_steps_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left: Green Circular Step Ring
                Box(
                    modifier = Modifier
                        .size(142.dp)
                        .clickable(onClick = onStartWalking),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 12.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)

                        drawArc(
                            color = Color(0xFFEDF1F5),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        drawArc(
                            color = RefGreen,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = "Steps",
                            tint = RefBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "TODAY'S STEPS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary,
                            letterSpacing = 0.3.sp
                        )
                        Text(
                            text = formatter.format(uiState.todaySteps),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "/ ${formatter.format(uiState.stepGoal)} Steps",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }

                // Right: Distance, Calories, Time
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StepMetricLine(
                        icon = Icons.Rounded.LocationOn,
                        iconTint = RefBlue,
                        iconBg = RefBlueSoft,
                        label = "Distance",
                        value = distanceLabelOrFallback(distanceKm)
                    )
                    StepMetricLine(
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = RefCoralRed,
                        iconBg = RefCoralSoft,
                        label = "Calories",
                        value = caloriesLabel
                    )
                    StepMetricLine(
                        icon = Icons.Rounded.Timer,
                        iconTint = RefGreen,
                        iconBg = RefGreenSoft,
                        label = "Time",
                        value = timeLabel
                    )
                }
            }

            // Compact Walk Action Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onStartWalking,
                    shape = RoundedCornerShape(12.dp),
                    color = RefOrange,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(40.dp)
                        .testTag("start_walking_cta_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Start Walk",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = { onAddSteps(500) },
                    shape = RoundedCornerShape(12.dp),
                    color = RefGreenSoft,
                    border = BorderStroke(1.dp, RefGreenBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("add_steps_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+500 Steps",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = RefGreenDark,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onRequestPedometerSync,
                    shape = RoundedCornerShape(12.dp),
                    color = RefBlueSoft,
                    border = BorderStroke(1.dp, RefBlueBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("sync_sensor_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sensors,
                            contentDescription = null,
                            tint = RefBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (uiState.pedometer.isLiveListening) "Live" else "Sync",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = RefBlueDark,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun distanceLabelOrFallback(value: String): String = value

@Composable
private fun StepMetricLine(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DailyChallengePromoCard(
    onJoinChallenge: () -> Unit
) {
    Surface(
        onClick = onJoinChallenge,
        shape = RoundedCornerShape(20.dp),
        color = RefGoldCardBg,
        border = BorderStroke(1.dp, RefGoldBorder),
        shadowElevation = 2.dp,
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
                    .background(Color(0xFFFFECC2)),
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
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = RefOrangeDark
                )
                Text(
                    text = "10,000 Steps Challenge",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkPrimary,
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
                        color = InkSecondary
                    )
                    CountdownChip("05")
                    Text(":", fontWeight = FontWeight.Bold, color = InkSecondary, fontSize = 13.sp)
                    CountdownChip("18")
                    Text(":", fontWeight = FontWeight.Bold, color = InkSecondary, fontSize = 13.sp)
                    CountdownChip("45")
                }
            }

            Surface(
                onClick = onJoinChallenge,
                shape = RoundedCornerShape(50),
                color = RefOrange,
                modifier = Modifier.height(34.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "Join",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownChip(value: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, RefGoldBorder)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun PrizeAndParticipantsRow(
    onPrizeClick: () -> Unit,
    onParticipantsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            onClick = onPrizeClick,
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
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
                        text = "Prize",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                    Text(
                        text = "₹ 5,000",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                }
            }
        }

        Surface(
            onClick = onParticipantsClick,
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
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
                    ParticipantBubble("S", RefBlue)
                    ParticipantBubble("P", RefGreen)
                    ParticipantBubble("N", RefOrange)
                }
                Column {
                    Text(
                        text = "256",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Participants",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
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
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = InkPrimary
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
                    color = RefBlue
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = RefBlue,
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
                color = PureWhite,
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
                                .background(RefBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = "Water",
                                tint = RefBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Drink Water",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "$waterLiters / $goalLiters L",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = RefBlue,
                        trackColor = RefBlueSoft
                    )

                    Button(
                        onClick = onAddGlass,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RefBlue,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("home_water_add_glass_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Add Water",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }

            // Right: Heart Rate / Vitals Card
            Surface(
                onClick = onOpenBpSugarScreen,
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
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
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "72 BPM",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Normal",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RefGreenDark
                                )
                            }
                        }
                    }

                    // Mini ECG pulse line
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
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RefCoralRed,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("home_measure_heart_button")
                    ) {
                        Text(
                            text = "Measure",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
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
                            color = if (holdProgress > 0.55f) PureWhite.copy(alpha = 0.92f) else InkPrimary,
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
    onReportsClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onStoreClick: () -> Unit = {},
    onProClick: () -> Unit = {},
    onWalkClick: () -> Unit = onProClick,
    onSosClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val latestOnSosClick by rememberUpdatedState(onSosClick)

    var isHoldingFooterSos by remember { mutableStateOf(false) }
    var footerHoldProgress by remember { mutableFloatStateOf(0f) }
    var footerSecondsLeft by remember { mutableIntStateOf(3) }
    var showFooterHoldHint by remember { mutableStateOf(false) }

    LaunchedEffect(isHoldingFooterSos) {
        if (!isHoldingFooterSos) {
            footerHoldProgress = 0f
            footerSecondsLeft = 3
            return@LaunchedEffect
        }
        showFooterHoldHint = false
        val startMs = System.currentTimeMillis()
        val totalMs = 3000L
        while (isHoldingFooterSos) {
            val elapsed = System.currentTimeMillis() - startMs
            footerHoldProgress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            footerSecondsLeft = (((totalMs - elapsed) + 999L) / 1000L).toInt().coerceIn(1, 3)
            if (elapsed >= totalMs) {
                isHoldingFooterSos = false
                footerHoldProgress = 0f
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                latestOnSosClick()
                break
            }
            delay(25L)
        }
    }

    LaunchedEffect(showFooterHoldHint) {
        if (showFooterHoldHint) {
            delay(2200L)
            showFooterHoldHint = false
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedVisibility(visible = isHoldingFooterSos || showFooterHoldHint) {
            Surface(
                color = AccentSosRed,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("footer_sos_hold_banner")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isHoldingFooterSos) {
                            "🚨 Hold SOS ${footerSecondsLeft}s to alert Indu & Sathish..."
                        } else {
                            "Press & hold SOS button for 3 seconds to send emergency alert"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isHoldingFooterSos) {
                        LinearProgressIndicator(
                            progress = { footerHoldProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PureWhite,
                            trackColor = PureWhite.copy(alpha = 0.28f)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                color = PureWhite,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, Color(0xFFE8ECF2))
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
                        icon = Icons.Rounded.Group,
                        label = "Family",
                        selected = activeDestination == AppDestination.FamilyGroup || activeDestination == AppDestination.ReferEarn,
                        onClick = onFriendsClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("footer_friends_button")
                    )

                    // Center spacer for floating circular Walk button
                    Spacer(modifier = Modifier.width(68.dp))

                    BottomBarNavTab(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "Challenge",
                        selected = activeDestination == AppDestination.Challenges || activeDestination == AppDestination.Leaderboard,
                        onClick = onReportsClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("footer_reports_button")
                    )

                    // Footer SOS Emergency Button (Hold 3 seconds)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isHoldingFooterSos) AccentSosRed else AccentSosRedSoft,
                        border = BorderStroke(1.5.dp, AccentSosRed),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    val downMs = System.currentTimeMillis()
                                    isHoldingFooterSos = true
                                    val upEvent = try {
                                        waitForUpOrCancellation()
                                    } finally {
                                        isHoldingFooterSos = false
                                    }
                                    val heldMs = System.currentTimeMillis() - downMs
                                    if (upEvent != null && heldMs in 40L..2900L) {
                                        showFooterHoldHint = true
                                        Toast.makeText(
                                            context,
                                            "Hold SOS for 3 seconds",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                            .testTag("footer_sos_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (footerHoldProgress > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(footerHoldProgress)
                                        .fillMaxSize()
                                        .background(AccentSosRed)
                                )
                            }
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = "Hold 3s for Emergency SOS",
                                    tint = if (isHoldingFooterSos) PureWhite else AccentSosRed,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = if (isHoldingFooterSos) "${footerSecondsLeft}s" else "SOS 3s",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isHoldingFooterSos) PureWhite else AccentSosRed,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Center Floating Circular Orange Walk Button (matching reference style)
            Surface(
                onClick = onWalkClick,
                shape = CircleShape,
                color = RefOrange,
                border = BorderStroke(3.dp, PureWhite),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .navigationBarsPadding()
                    .offset(y = (-14).dp)
                    .size(56.dp)
                    .testTag("footer_walk_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = "Start Walking",
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) RefBlueSoft else Color.Transparent,
        modifier = modifier.height(50.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) RefBlue else InkSecondary,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = if (selected) RefBlue else InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

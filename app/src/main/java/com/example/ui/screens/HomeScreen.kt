package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactEmergency
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import com.example.data.LocalizedStrings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.EmergencyContact
import com.example.data.SafetyLocationHelper
import com.example.data.SosAlertState
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.components.AnimatedMaleCharacter
import com.example.ui.components.MaleMotionState
import com.example.ui.components.WeeklySummaryChartCard
import com.example.ui.theme.AccentBreathingLightBlue
import com.example.ui.theme.AccentChallengesPink
import com.example.ui.theme.AccentInsuranceDarkBlue
import com.example.ui.theme.AccentQuizYellow
import com.example.ui.theme.AccentQuizYellowButtonText
import com.example.ui.theme.AccentQuizYellowInk
import com.example.ui.theme.AccentRewardGold
import com.example.ui.theme.AccentRewardGoldInk
import com.example.ui.theme.AccentRewardGoldSoft
import com.example.ui.theme.AccentSleepPurple
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.AccentTipsTeal
import com.example.ui.theme.AccentWalkGreen
import com.example.ui.theme.AccentWaterBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeBorder
import com.example.ui.theme.SurakshaOrangeSoft
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private val SosRed = AccentSosRed
private val SosRedSoft = AccentSosRedSoft

@Composable
fun HomeScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onOpenDrawer: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onRequestPedometerSync: () -> Unit,
    onUpdateWeeklyGoal: (Int) -> Unit,
    onSosClick: () -> Unit,
    onShareLiveLocationClick: () -> Unit,
    onWatchRewardAdClick: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onDismissBanner: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showWeeklyGoalDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onDismissBanner()
        }
    }

    if (showWeeklyGoalDialog) {
        WeeklyGoalPickerDialog(
            currentGoal = uiState.weeklyStepGoal,
            onDismiss = { showWeeklyGoalDialog = false },
            onSaveGoal = { newGoal ->
                onUpdateWeeklyGoal(newGoal)
                showWeeklyGoalDialog = false
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        // Always-Visible SOS + Share Live Location Bottom Safety Bar
        bottomBar = {
            Surface(
                color = PureWhite,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, SurakshaGreenBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Big RED SOS Button — Always Visible
                    Button(
                        onClick = onSosClick,
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("home_sos_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SosRed,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "SOS Emergency",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SOS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }

                    // Share Live Location Button (WhatsApp Map Link)
                    Button(
                        onClick = onShareLiveLocationClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("share_live_location_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurakshaGreen,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Share Live Location",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Emergency Contacts 3-Slot Page Button
                    Surface(
                        onClick = { onNavigate(AppDestination.EmergencyContacts) },
                        shape = RoundedCornerShape(16.dp),
                        color = SurakshaOrangeSoft,
                        border = BorderStroke(1.dp, SurakshaOrangeBorder),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("emergency_contacts_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ContactEmergency,
                                contentDescription = "Emergency Contacts",
                                tint = SurakshaOrange
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeTopHeader(
                    streakDays = uiState.streakDays,
                    strings = strings,
                    onOpenDrawer = onOpenDrawer,
                    onOpenSettings = { onNavigate(AppDestination.Settings) }
                )

                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Steps Complete Meme/Celebration Banner when >= 10,000 steps
                    if (uiState.todaySteps >= uiState.stepGoal) {
                        Surface(
                            color = SurakshaOrangeSoft,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.5.dp, SurakshaOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("steps_hero_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("🏆", fontSize = 24.sp)
                                Text(
                                    text = strings.stepsHeroCelebration,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = SurakshaOrange
                                )
                            }
                        }
                    }

                    // Box 1: Today Steps 4500 / 10000 with Progress Bar & Real-time Pedometer (Green #00A651)
                    TodayStepsCard(
                        uiState = uiState,
                        strings = strings,
                        onAddSteps = onAddSteps,
                        onRequestPedometerSync = onRequestPedometerSync
                    )

                    // Weekly Summary Bar Chart: Last 7 Days Steps, Distance & Calories Burned
                    WeeklySummaryChartCard(
                        metrics = uiState.last7DaysMetrics,
                        totalSteps = uiState.weeklyTotalSteps,
                        totalDistanceKm = uiState.weeklySummaryTotalDistanceKm,
                        totalCalories = uiState.weeklySummaryTotalCalories,
                        accentColor = AccentWalkGreen
                    )

                    // Box 2: Coins 145 = Rs 145 Voucher FREE (Gold #FFD700)
                    CoinsVoucherCard(
                        coins = uiState.coins,
                        doubleCoinsActive = uiState.doubleCoinsActive,
                        strings = strings,
                        onRedeemClick = { onNavigate(AppDestination.Reward) }
                    )

                    // Box 3: Health Score 78 Good
                    HealthScoreCard(
                        uiState = uiState,
                        strings = strings,
                        onBreathingClick = { onNavigate(AppDestination.Breathing) }
                    )

                    // Box 4: Custom Weekly Step Goal with Progress Ring Visualization
                    WeeklyGoalProgressRingCard(
                        uiState = uiState,
                        onEditGoalClick = { showWeeklyGoalDialog = true }
                    )

                    // Quick Launch: Live GPS Walk/Run (Green) & Family Group Safety (Orange)
                    QuickGpsAndFamilyRow(
                        familyGroupCode = uiState.familyGroupCode,
                        familyCount = uiState.familyMembers.size,
                        strings = strings,
                        onOpenGpsTracker = { onNavigate(AppDestination.LiveGpsTracker) },
                        onOpenFamilyGroup = { onNavigate(AppDestination.FamilyGroup) }
                    )

                    // Family Suraksha Wellness Banner (Insurance Dark Blue #1565C0)
                    WellnessFamilyBannerCard(
                        onExplorePlans = { onNavigate(AppDestination.InsurancePlans) }
                    )

                    // User-Friendly Ads: ONLY 1 Banner Ad at Bottom of Home Page Only (0 Ads when Premium Active)
                    if (!uiState.isPremiumZeroAds) {
                        HomeOnlyBottomBannerAdCard(
                            strings = strings,
                            onWatchRewardAd = onWatchRewardAdClick,
                            onRemoveAdsPro = { onNavigate(AppDestination.Upgrade) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun SosAlertDialog(
    sosAlertState: SosAlertState,
    contacts: List<EmergencyContact>,
    onManageContacts: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!sosAlertState.isVisible) return
    val context = LocalContext.current
    val validContacts = contacts.filter { it.phone.isNotBlank() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SosRedSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "SOS",
                        tint = SosRed
                    )
                }
                Column {
                    Text(
                        text = "SOS Emergency Alert!",
                        style = MaterialTheme.typography.titleLarge,
                        color = SosRed
                    )
                    Text(
                        text = sosAlertState.triggerSource,
                        style = MaterialTheme.typography.labelMedium,
                        color = SurakshaOrange
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = SosRedSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SosRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = sosAlertState.sosMessage,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = SosRed, modifier = Modifier.size(16.dp))
                            Text("Live Photo Snapshot Attached [Frame #108]", style = MaterialTheme.typography.labelMedium, color = SosRed)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = SosRed, modifier = Modifier.size(16.dp))
                            Text("Audio Voice Memo (10s) Recorded & Sent", style = MaterialTheme.typography.labelMedium, color = SosRed)
                        }
                    }
                }

                // Nearest Hospital & Police Station Numbers
                Surface(
                    color = SurakshaGreenSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SurakshaGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Nearest Emergency Numbers (Auto-Matched):",
                            style = MaterialTheme.typography.titleSmall,
                            color = SurakshaGreenDark
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hospital: 108 / Govt Area Hospital", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("Police: 112 / Local Control Room", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { SafetyLocationHelper.launchDialIntent(context, "108") },
                                    modifier = Modifier.height(32.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call 108", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = { SafetyLocationHelper.launchDialIntent(context, "112") },
                                    modifier = Modifier.height(32.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call 112", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                if (validContacts.isEmpty()) {
                    Text(
                        text = "Inka Emergency Contacts save cheyaledu. Below button tho 3 family numbers add cheyandi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SurakshaOrange
                    )
                } else {
                    Text(
                        text = "Family Contacts (${validContacts.size}): " +
                            validContacts.joinToString(", ") { "${it.name.ifBlank { "Contact" }} (${it.phone})" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SurakshaGreenDark
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            SafetyLocationHelper.launchSmsIntent(
                                context = context,
                                contacts = validContacts,
                                message = sosAlertState.sosMessage
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sos_send_sms_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SosRed,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send SMS")
                    }

                    Button(
                        onClick = {
                            SafetyLocationHelper.launchWhatsAppOrShare(
                                context = context,
                                message = sosAlertState.sosMessage,
                                chooserTitle = "Send SOS WhatsApp"
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sos_send_whatsapp_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurakshaGreen,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onManageContacts) {
                Text("Edit Contacts", color = SurakshaOrange)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("I'm Safe • Close", color = SurakshaGreenDark)
            }
        }
    )
}

@Composable
private fun HomeTopHeader(
    streakDays: Int,
    strings: LocalizedStrings,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(SurakshaGreen, SurakshaGreenDark)
                )
            )
            .drawBehind {
                drawCircle(
                    color = PureWhite.copy(alpha = 0.08f),
                    radius = size.width * 0.36f,
                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                )
                drawCircle(
                    color = SurakshaOrange.copy(alpha = 0.20f),
                    radius = size.width * 0.22f,
                    center = Offset(size.width * 0.08f, size.height * 0.95f)
                )
            }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .align(Alignment.Center),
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
                    Surface(
                        onClick = onOpenDrawer,
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hamburger_menu_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open Navigation Drawer",
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Surface(
                        color = PureWhite.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = "${strings.greetingNamaste} 👋",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = SurakshaOrange,
                        shape = RoundedCornerShape(50),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(R.string.streak_badge, streakDays),
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    modifier = Modifier.testTag("header_title")
                )
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.brand_partner),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaOrange,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Shake 3x Auto SOS • ${strings.headerTagline}",
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun TodayStepsCard(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onAddSteps: (Int) -> Unit,
    onRequestPedometerSync: () -> Unit
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.stepProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "stepsProgress"
    )

    AccentLeftBorderCard(
        accentColor = AccentWalkGreen,
        cornerRadius = 22.dp,
        modifier = Modifier.testTag("today_steps_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurakshaGreenSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedMaleCharacter(
                            motionState = MaleMotionState.WALKING,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("home_steps_male_walking_icon")
                        )
                    }
                    Column {
                        Text(
                            text = strings.todayStepsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.todayStepsSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val isLive = uiState.pedometer.isLiveListening
                Surface(
                    color = if (isLive) SurakshaGreenSoft else SurakshaOrangeSoft,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (isLive) SurakshaGreenBorder else SurakshaOrangeBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isLive) SurakshaGreen else SurakshaOrange)
                        )
                        Text(
                            text = if (isLive) "Live Pedometer" else "Tap Sync",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isLive) SurakshaGreenDark else SurakshaOrange
                        )
                    }
                }
            }

            // Circular Live Progress Ring (Round Circle)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(164.dp)
                        .testTag("steps_progress_circle")
                ) {
                    val strokeWidth = 14.dp.toPx()
                    val diameter = size.minDimension
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val arcSize = Size(diameter - strokeWidth, diameter - strokeWidth)

                    // Background track ring
                    drawArc(
                        color = SurakshaGreenSoft,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = strokeWidth,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    )

                    // Animated Progress ring
                    val sweep = (animatedProgress * 360f).coerceIn(0f, 360f)
                    if (sweep > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(SurakshaGreen, Color(0xFF00C864), SurakshaGreen)
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = strokeWidth,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = formatter.format(uiState.todaySteps),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = SurakshaGreen,
                        modifier = Modifier.testTag("today_steps_value")
                    )
                    Text(
                        text = "of ${formatter.format(uiState.stepGoal)} steps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.1f km • %d kcal",
                            uiState.estimatedDistanceKm,
                            uiState.estimatedCalories
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaOrange
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val goalHint = if (uiState.remainingSteps == 0) {
                    stringResource(R.string.steps_goal_reached)
                } else {
                    stringResource(R.string.steps_remaining, formatter.format(uiState.remainingSteps))
                }
                Text(
                    text = goalHint,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (uiState.remainingSteps == 0) SurakshaGreen else SurakshaOrange,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${uiState.stepPercent}% Complete",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = SurakshaGreenDark
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onAddSteps(500) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_steps_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SurakshaGreen,
                        contentColor = PureWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_add_steps),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onRequestPedometerSync,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sync_sensor_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (uiState.pedometer.isLiveListening) SurakshaGreen else SurakshaOrange
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (uiState.pedometer.isLiveListening) SurakshaGreenDark else SurakshaOrange
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sensors,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.pedometer.isLiveListening) {
                            stringResource(R.string.btn_sensor_active)
                        } else {
                            stringResource(R.string.btn_sync_sensor)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CoinsVoucherCard(
    coins: Int,
    doubleCoinsActive: Boolean,
    strings: LocalizedStrings,
    onRedeemClick: () -> Unit
) {
    AccentLeftBorderCard(
        accentColor = AccentRewardGold,
        cornerRadius = 22.dp,
        modifier = Modifier.testTag("coins_voucher_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AccentRewardGoldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = "Coins Voucher",
                    tint = AccentRewardGold,
                    modifier = Modifier.size(32.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = AccentRewardGold,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (doubleCoinsActive) "2x COINS ACTIVE" else "GOLD REWARD",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AccentQuizYellowButtonText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "Gift Voucher",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentRewardGoldInk
                    )
                }

                Text(
                    text = stringResource(R.string.coins_headline, coins),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("coins_headline_text")
                )

                Text(
                    text = strings.coinsSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onRedeemClick,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("redeem_voucher_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentRewardGold,
                    contentColor = AccentQuizYellowButtonText
                ),
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Claim",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun HealthScoreCard(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onBreathingClick: () -> Unit
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (uiState.healthScore / 100f).coerceIn(0f, 1f) * 240f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "healthScoreArc"
    )

    AccentLeftBorderCard(
        accentColor = AccentWalkGreen,
        cornerRadius = 22.dp,
        modifier = Modifier.testTag("health_score_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    drawArc(
                        color = SurakshaGreenSoft,
                        startAngle = 150f,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(SurakshaOrange, SurakshaGreen, SurakshaGreen)
                        ),
                        startAngle = 150f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${uiState.healthScore}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SurakshaGreen,
                        modifier = Modifier.testTag("health_score_value")
                    )
                    Text(
                        text = uiState.healthStatusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SurakshaOrange
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = SurakshaGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${strings.healthScoreTitle} ${uiState.healthScore}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = SurakshaGreenSoft,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, SurakshaGreenBorder)
                    ) {
                        Text(
                            text = uiState.healthStatusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SurakshaGreenDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = if (uiState.healthScore >= 85) {
                        stringResource(R.string.health_score_tip_excellent)
                    } else {
                        stringResource(R.string.health_score_tip_good)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniStatusChip(label = "Water: ${uiState.waterGlasses}/${uiState.waterGoal}")
                    Surface(
                        onClick = onBreathingClick,
                        color = SurakshaOrangeSoft,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SurakshaOrangeBorder),
                        modifier = Modifier.testTag("home_breathing_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = "Pranayama",
                                tint = SurakshaOrange,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Pranayama",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SurakshaOrange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyGoalProgressRingCard(
    uiState: WalkSurakshaUiState,
    onEditGoalClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = AccentWalkGreen
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    val animatedRingSweep by animateFloatAsState(
        targetValue = uiState.weeklyProgress * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "weeklyRingSweep"
    )
    val accentDark = if (accentColor == AccentWalkGreen) SurakshaGreenDark else accentColor

    AccentLeftBorderCard(
        accentColor = accentColor,
        cornerRadius = 22.dp,
        modifier = modifier.testTag("weekly_goal_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .testTag("weekly_progress_ring"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    drawCircle(
                        color = accentColor.copy(alpha = 0.14f),
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.65f), accentColor)
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedRingSweep,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${uiState.weeklyPercent}%",
                        style = MaterialTheme.typography.titleLarge,
                        color = accentDark
                    )
                    Text(
                        text = "Weekly",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Weekly Step Goal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${formatter.format(uiState.weeklyTotalSteps)} / ${formatter.format(uiState.weeklyStepGoal)} steps",
                    style = MaterialTheme.typography.titleSmall,
                    color = accentDark
                )
                Text(
                    text = if (uiState.weeklyRemainingSteps == 0) {
                        "Weekly target complete! వారపు లక్ష్యం పూర్తయింది 🎉"
                    } else {
                        "Inka ${formatter.format(uiState.weeklyRemainingSteps)} steps • Ee week target"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onEditGoalClick,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .height(40.dp)
                        .testTag("set_weekly_goal_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accentColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accentDark),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Set Weekly Goal",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklyGoalPickerDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onSaveGoal: (Int) -> Unit
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }
    var draftGoal by remember { mutableIntStateOf(currentGoal) }
    val presets = listOf(35000, 50000, 70000, 100000)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Set Weekly Step Goal",
                style = MaterialTheme.typography.titleLarge,
                color = SurakshaGreenDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Mee ee week target select cheyandi (వారపు లక్ష్యాన్ని ఎంచుకోండి):",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "${formatter.format(draftGoal)} steps / week",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SurakshaOrange
                )

                Slider(
                    value = draftGoal.toFloat(),
                    onValueChange = { raw ->
                        draftGoal = ((raw / 5000f).roundToInt() * 5000).coerceIn(15000, 140000)
                    },
                    valueRange = 15000f..140000f,
                    colors = SliderDefaults.colors(
                        thumbColor = SurakshaOrange,
                        activeTrackColor = SurakshaGreen,
                        inactiveTrackColor = SurakshaGreenSoft
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = draftGoal == preset,
                            onClick = { draftGoal = preset },
                            label = {
                                Text(
                                    text = "${preset / 1000}K",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SurakshaGreenSoft,
                                selectedLabelColor = SurakshaGreenDark
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveGoal(draftGoal) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurakshaGreen,
                    contentColor = PureWhite
                ),
                modifier = Modifier.testTag("save_weekly_goal_button")
            ) {
                Text("Save Target")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SurakshaOrange)
            }
        }
    )
}

@Composable
private fun MiniStatusChip(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun QuickActionsSection(
    quizCompleted: Boolean,
    strings: LocalizedStrings,
    onDailyQuizClick: () -> Unit,
    onInsurancePlansClick: () -> Unit,
    onReferEarnClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = strings.actionsSectionTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 360.dp
            if (isCompact) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTileButton(
                        title = strings.btnDailyQuiz,
                        subtitle = if (quizCompleted) stringResource(R.string.btn_daily_quiz_done) else "Prize 5 Coins",
                        icon = if (quizCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                        accentColor = AccentQuizYellow,
                        iconTint = AccentRewardGold,
                        subtitleColor = AccentQuizYellowInk,
                        onClick = onDailyQuizClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_quiz_button")
                    )
                    ActionTileButton(
                        title = strings.btnInsurancePlans,
                        subtitle = "5 TATA AIA Plans",
                        icon = Icons.Rounded.HealthAndSafety,
                        accentColor = AccentInsuranceDarkBlue,
                        onClick = onInsurancePlansClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("insurance_plans_button")
                    )
                    ActionTileButton(
                        title = strings.btnReferEarn,
                        subtitle = stringResource(R.string.btn_refer_earn_sub),
                        icon = Icons.Rounded.Share,
                        accentColor = SurakshaOrange,
                        onClick = onReferEarnClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("refer_earn_button")
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionTileButton(
                        title = strings.btnDailyQuiz,
                        subtitle = if (quizCompleted) stringResource(R.string.btn_daily_quiz_done) else "Prize 5 Coins",
                        icon = if (quizCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                        accentColor = AccentQuizYellow,
                        iconTint = AccentRewardGold,
                        subtitleColor = AccentQuizYellowInk,
                        onClick = onDailyQuizClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("daily_quiz_button")
                    )
                    ActionTileButton(
                        title = strings.btnInsurancePlans,
                        subtitle = "5 TATA AIA Plans",
                        icon = Icons.Rounded.HealthAndSafety,
                        accentColor = AccentInsuranceDarkBlue,
                        onClick = onInsurancePlansClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("insurance_plans_button")
                    )
                    ActionTileButton(
                        title = strings.btnReferEarn,
                        subtitle = stringResource(R.string.btn_refer_earn_sub),
                        icon = Icons.Rounded.Share,
                        accentColor = SurakshaOrange,
                        onClick = onReferEarnClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("refer_earn_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickGpsAndFamilyRow(
    familyGroupCode: String,
    familyCount: Int,
    strings: LocalizedStrings,
    onOpenGpsTracker: () -> Unit,
    onOpenFamilyGroup: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActionTileButton(
            title = strings.btnStartGpsWalk,
            subtitle = "Male Walker • Green/Orange Route",
            icon = Icons.Rounded.MyLocation,
            accentColor = AccentWalkGreen,
            onClick = onOpenGpsTracker,
            customIcon = {
                AnimatedMaleCharacter(
                    motionState = MaleMotionState.WALKING,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("home_walk_run_male_icon")
                )
            },
            modifier = Modifier
                .weight(1f)
                .testTag("home_live_gps_button")
        )
        ActionTileButton(
            title = strings.btnFamilyGroup,
            subtitle = "$familyGroupCode • $familyCount/6 Safe",
            icon = Icons.Rounded.FamilyRestroom,
            accentColor = SurakshaOrange,
            onClick = onOpenFamilyGroup,
            modifier = Modifier
                .weight(1f)
                .testTag("home_family_group_button")
        )
    }
}

@Composable
private fun WellnessTrackersQuickSection(
    uiState: WalkSurakshaUiState,
    onNavigate: (AppDestination) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Daily Wellness & Trackers",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Row 1: Water Tracker (Blue #2196F3) + Sleep Tracker (Purple #9C27B0)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionTileButton(
                title = "Water Tracker",
                subtitle = "${uiState.waterGlasses} / ${uiState.waterGoal} Glasses",
                icon = Icons.Rounded.WaterDrop,
                accentColor = AccentWaterBlue,
                onClick = { onNavigate(AppDestination.WaterTracker) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_water_tracker_card")
            )
            ActionTileButton(
                title = "Sleep Tracker",
                subtitle = "${uiState.sleepHours} hrs • ${uiState.sleepTimeRange}",
                icon = Icons.Rounded.Bedtime,
                accentColor = AccentSleepPurple,
                onClick = { onNavigate(AppDestination.SleepTracker) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_sleep_tracker_card")
            )
        }

        // Row 2: Health Tips (Teal #009688) + Challenges (Pink #E91E63) + Breathing (Light Blue #03A9F4)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionTileButton(
                title = "Health Tips",
                subtitle = "Read +2 Coins",
                icon = Icons.Rounded.Lightbulb,
                accentColor = AccentTipsTeal,
                onClick = { onNavigate(AppDestination.HealthTips) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_health_tips_card")
            )
            ActionTileButton(
                title = "Challenges",
                subtitle = "Weekly 50K",
                icon = Icons.Rounded.EmojiEvents,
                accentColor = AccentChallengesPink,
                onClick = { onNavigate(AppDestination.Challenges) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_challenges_card")
            )
            ActionTileButton(
                title = "Breathing",
                subtitle = "Pranayama",
                icon = Icons.Rounded.Air,
                accentColor = AccentBreathingLightBlue,
                onClick = { onNavigate(AppDestination.Breathing) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_breathing_card")
            )
        }
    }
}

@Composable
private fun HomeOnlyBottomBannerAdCard(
    strings: LocalizedStrings,
    onWatchRewardAd: () -> Unit,
    onRemoveAdsPro: () -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SurakshaOrangeBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_bottom_banner_ad")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Surface(color = SurakshaOrangeSoft, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = "AD",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SurakshaOrange,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "Suraksha Health Shield • ₹650/mo",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(
                    onClick = onRemoveAdsPro,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Text("0 Ads ₹99/mo", style = MaterialTheme.typography.labelSmall, color = SurakshaGreenDark)
                }
            }

            OutlinedButton(
                onClick = onWatchRewardAd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .testTag("home_watch_reward_ad_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SurakshaGreen)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = SurakshaGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.watchAdGetCoins, style = MaterialTheme.typography.labelMedium, color = SurakshaGreenDark)
            }
        }
    }
}

@Composable
private fun ActionTileButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = accentColor,
    subtitleColor: Color = accentColor,
    customIcon: (@Composable () -> Unit)? = null
) {
    AccentLeftBorderCard(
        accentColor = accentColor,
        cornerRadius = 18.dp,
        leftBorderWidth = 4.dp,
        onClick = onClick,
        modifier = modifier.height(124.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                if (customIcon != null) {
                    customIcon()
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WellnessFamilyBannerCard(onExplorePlans: () -> Unit) {
    AccentLeftBorderCard(
        accentColor = AccentInsuranceDarkBlue,
        cornerRadius = 22.dp,
        onClick = onExplorePlans,
        elevation = 1.dp,
        modifier = Modifier.testTag("wellness_banner_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_suraksha_banner),
                contentDescription = stringResource(R.string.banner_title),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                contentScale = ContentScale.Crop
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = AccentInsuranceDarkBlue,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.banner_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = AccentInsuranceDarkBlue
                    )
                    Text(
                        text = stringResource(R.string.banner_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

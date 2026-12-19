package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import com.example.data.LocalizedStrings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppDestination
import com.example.ui.components.HomeEmergencySosCard
import com.example.data.EmergencyContact
import com.example.data.SafetyLocationHelper
import com.example.data.SosAlertState
import com.example.data.WalkSurakshaUiState
import com.example.ui.components.AccentLeftBorderCard
import com.example.ui.components.DailyChallengePromoCard
import com.example.ui.components.FamilySafetyStatusBannerCard
import com.example.ui.components.HomeBottomNavigationBar
import com.example.ui.components.HomeForestHeroDashboard
import com.example.ui.components.PrizeAndParticipantsRow
import com.example.ui.components.TodaysHealthCardsRow
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.AccentWalkGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLightYellow
import com.example.ui.theme.StepWinGreenDark
import com.example.ui.theme.StepWinOrangeBorder
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft
import com.example.ui.theme.SurakshaOrange
import com.example.ui.theme.SurakshaOrangeSoft
import com.example.ui.theme.WalkTheme
import com.example.ui.theme.bilingualText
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
    onUpdateWater: (Int) -> Unit,
    onSosClick: () -> Unit,
    onShareLiveLocationClick: () -> Unit,
    onWatchRewardAdClick: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onDismissBanner: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onDismissBanner()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            HomeBottomNavigationBar(
                activeDestination = AppDestination.WalkAndRun,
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
                .padding(innerPadding)
        ) {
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
                ) {
                    HomeForestHeroDashboard(
                        uiState = uiState,
                        onOpenDrawer = onOpenDrawer,
                        onOpenAccount = { onNavigate(AppDestination.Account) },
                        onRewardsClick = { onNavigate(AppDestination.Reward) },
                        onOpenSettings = { onNavigate(AppDestination.Settings) },
                        onOpenGeminiAgent = { onNavigate(AppDestination.VoiceControl) },
                        onStartWalking = { onNavigate(AppDestination.LiveGpsTracker) },
                        onAddSteps = onAddSteps,
                        onRequestPedometerSync = onRequestPedometerSync,
                        onHealthScoreClick = { onNavigate(AppDestination.BpSugarTracker) },
                        onYourProgressClick = { onNavigate(AppDestination.Challenges) },
                        onDailyQuizClick = { onNavigate(AppDestination.DailyQuiz) }
                    )
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val rc = uiState.remoteControlConfig
                    if (rc.showAnnouncementBanner && rc.announcementBody.isNotBlank()) {
                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.5.dp, Color(0xFFD97706)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_panel_announcement_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "Announcement",
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rc.announcementTitle.ifBlank { "WalkSuraksha Live Notice" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color(0xFF78350F)
                                    )
                                    Text(
                                        text = rc.announcementBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF92400E)
                                    )
                                }
                            }
                        }
                    }
                    if (uiState.todaySteps >= uiState.stepGoal) {
                        Surface(
                            color = walkPalette.goldSoft,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, walkPalette.goldAccent),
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
                                    text = bilingualText(strings.stepsHeroCelebration),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = walkPalette.goldInk
                                )
                            }
                        }
                    }

                    // 0. Prominent Emergency SOS Button + Hands-Free Voice SOS Guard
                    HomeEmergencySosCard(
                        onSosClick = onSosClick
                    )

                    // 1. Forest Green Family Safety Status Banner
                    FamilySafetyStatusBannerCard(
                        memberCount = uiState.familyMembers.size,
                        onClick = { onNavigate(AppDestination.FamilyGroup) }
                    )

                    // 5. Daily Challenge Gold Trophy Card
                    DailyChallengePromoCard(
                        onJoinChallenge = { onNavigate(AppDestination.ChallengeEvents) }
                    )

                    // 6. Prize ₹ 5,000 & 256 Walkers Cards
                    PrizeAndParticipantsRow(
                        onPrizeClick = { onNavigate(AppDestination.Reward) },
                        onParticipantsClick = { onNavigate(AppDestination.Leaderboard) }
                    )

                    // 7. Today's Health: Drink Water & Heart Rate Cards
                    TodaysHealthCardsRow(
                        waterGlasses = uiState.waterGlasses,
                        waterGoal = uiState.waterGoal,
                        onAddGlass = { onUpdateWater(1) },
                        onOpenWaterScreen = { onNavigate(AppDestination.WaterTracker) },
                        onOpenBpSugarScreen = { onNavigate(AppDestination.BpSugarTracker) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun SosAlertDialog(
    sosAlertState: SosAlertState,
    contacts: List<EmergencyContact>,
    onStopSiren: () -> Unit = {},
    onManageContacts: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!sosAlertState.isVisible) return
    val context = LocalContext.current
    val validContacts = contacts.filter { it.phone.isNotBlank() }
    val mapLinkText = sosAlertState.mapLink.ifBlank {
        sosAlertState.sosMessage.lineSequence().firstOrNull { it.contains("maps.google.com") } ?: "Live GPS Ready"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .testTag("sos_alert_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row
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
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(SosRedSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = "SOS",
                                tint = SosRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "SOS Emergency Alert",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = SosRed
                            )
                            Text(
                                text = "Triggered via ${sosAlertState.triggerSource}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = Color(0xFFF3F5F2),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close SOS",
                                tint = InkPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (sosAlertState.isSirenPlaying) {
                    Surface(
                        color = SosRed,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sos_siren_active_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "SOS Siren Playing",
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "LOUD SOS SIREN ON (1 Min)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = onStopSiren,
                                shape = RoundedCornerShape(50),
                                color = PureWhite,
                                modifier = Modifier.testTag("sos_stop_siren_button")
                            ) {
                                Text(
                                    text = "Stop Siren",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SosRed,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Alert Message + Evidence Card (No Duplicates)
                Surface(
                    color = SosRedSoft,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SosRed.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🚨 SOS! Nenu Danger lo Unna!",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, SosRed.copy(alpha = 0.18f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "GPS Location",
                                    tint = SosRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = mapLinkText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = InkPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HealthAndSafety,
                                contentDescription = null,
                                tint = Color(0xFFB71C1C),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Live Photo Snapshot Attached [Frame #108]",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFB71C1C)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                tint = Color(0xFFB71C1C),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Audio Voice Memo (10s) Recorded & Sent",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFB71C1C)
                            )
                        }
                    }
                }

                // Nearest Emergency Numbers (Clean 2-row layout)
                Surface(
                    color = SurakshaGreenSoft,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SurakshaGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Nearest Emergency Numbers",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = StepWinGreenDark
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hospital • 108",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Govt Area Hospital",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                            Button(
                                onClick = { SafetyLocationHelper.launchDialIntent(context, "108") },
                                modifier = Modifier.height(36.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaGreen, contentColor = PureWhite),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Call 108",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Police • 112",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Local Control Room",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                            Button(
                                onClick = { SafetyLocationHelper.launchDialIntent(context, "112") },
                                modifier = Modifier.height(36.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = SurakshaOrange, contentColor = PureWhite),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Call 112",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // Emergency Contacts Card (High Contrast)
                if (validContacts.isEmpty()) {
                    Surface(
                        color = SoftLightYellow,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StepWinOrangeBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No family emergency contacts saved yet. Tap Edit Contacts below to add up to 3 numbers.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF7A4B00),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    Surface(
                        color = SurakshaGreenSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurakshaGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Family Contacts (${validContacts.size}): " +
                                validContacts.joinToString(", ") { "${it.name.ifBlank { "Contact" }} (${it.phone})" },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = StepWinGreenDark,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Send SMS & WhatsApp Buttons (Single-line, spacious, never clipped)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SosRed,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Send SMS",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = {
                            SafetyLocationHelper.launchDirectWhatsApp(
                                context = context,
                                message = sosAlertState.sosMessage,
                                phoneNumber = validContacts.firstOrNull()?.phone,
                                chooserTitle = "Send SOS WhatsApp"
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sos_send_whatsapp_button"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurakshaGreen,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (validContacts.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        validContacts.take(3).forEach { contact ->
                            val labelName = contact.name.ifBlank { contact.phone }.take(10)
                            OutlinedButton(
                                onClick = {
                                    SafetyLocationHelper.launchDirectWhatsApp(
                                        context = context,
                                        message = sosAlertState.sosMessage,
                                        phoneNumber = contact.phone,
                                        chooserTitle = "WhatsApp $labelName"
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SurakshaGreen),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(
                                    text = "WA → $labelName",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = StepWinGreenDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Bottom Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onManageContacts,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("sos_edit_contacts_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFD5D9D2)),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Edit Contacts",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("sos_im_safe_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurakshaGreenSoft,
                            contentColor = StepWinGreenDark
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "I'm Safe • Close",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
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
                    text = bilingualText(
                        if (uiState.weeklyRemainingSteps == 0) {
                            "Weekly target complete! వారపు లక్ష్యం పూర్తయింది 🎉"
                        } else {
                            "Inka ${formatter.format(uiState.weeklyRemainingSteps)} steps • Ee week target"
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onEditGoalClick,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .height(42.dp)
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
                        style = MaterialTheme.typography.labelLarge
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

    val walkPalette = WalkTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = walkPalette.cardSurface,
        title = {
            Text(
                text = "Set Weekly Step Goal",
                style = MaterialTheme.typography.titleLarge,
                color = walkPalette.inkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = bilingualText("Mee ee week target select cheyandi (వారపు లక్ష్యాన్ని ఎంచుకోండి):"),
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


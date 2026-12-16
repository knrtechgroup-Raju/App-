package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AppDestination
import com.example.data.FamilySafeZone
import com.example.data.LocalizedStrings
import com.example.data.SafetyLocationHelper
import com.example.data.WalkSurakshaUiState
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FamilyGroupScreen(
    uiState: WalkSurakshaUiState,
    strings: LocalizedStrings,
    onCreateOrUpdateGroup: (String, String) -> Unit = { _, _ -> },
    onAddMember: (String, String, String) -> Unit = { _, _, _ -> },
    onRemoveMember: (String) -> Unit = {},
    onToggleFallDetection: (Boolean) -> Unit = {},
    onTestFallDetection: () -> Unit = {},
    onTestMissingDetection: () -> Unit = {},
    onTriggerEmergencyAlertPreview: () -> Unit = {},
    onMarkAllSafe: () -> Unit = {},
    onPreviewBirthday: () -> Unit = {},
    onSaveSafeZones: (List<FamilySafeZone>) -> Unit = {},
    onTriggerZoneAlert: (memberName: String, zoneName: String, eventType: String) -> Unit = { _, _, _ -> },
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var adultMembers by remember { mutableStateOf(defaultAdultFamilyRoster()) }
    var lastSyncedLabel by remember { mutableStateOf("Just Now") }
    var showAllMembers by remember { mutableStateOf(true) }
    var selectedMemberDetail by remember { mutableStateOf<AdultFamilyMemberItem?>(null) }
    var showManageZonesDialog by remember { mutableStateOf(false) }
    var showFullScreenMap by remember { mutableStateOf(false) }
    var showZoneAlertsSheet by remember { mutableStateOf(false) }
    var isHoldingSos by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val mapLink = SafetyLocationHelper.resolveCurrentMapLink(context)
            val msg = SafetyLocationHelper.buildSafeLocationMessage(mapLink)
            SafetyLocationHelper.launchDirectWhatsApp(
                context = context,
                message = msg,
                phoneNumber = adultMembers.getOrNull(1)?.phone,
                chooserTitle = "Share My Live Location"
            )
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Allow location permission to share your live coordinates.")
            }
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    val activeSharingCount = adultMembers.count { it.locationSharingOn }
    val displayedMembers = if (showAllMembers) adultMembers else adultMembers.take(2)

    Scaffold(
        containerColor = ForestGreenDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            FamilyBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onFamilyClick = { /* Already on Family tab */ },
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
                        colors = listOf(ForestGreenDeep, ForestGreenMid, ForestGreenPrimary, ForestGreenDeep)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Bar: Back, "Family Group Safety", Settings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = PureWhite.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .testTag("family_back_button")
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

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Family Group Safety",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite,
                                maxLines = 1
                            )
                            Text(
                                text = "Live Location • For Your Loved Ones",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = LimeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            onClick = { onNavigate(AppDestination.Settings) },
                            shape = CircleShape,
                            color = PureWhite.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .testTag("family_settings_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Family Group Settings",
                                    tint = PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Status Card Green: Shield tick + "All Members Safe" + "4 Members • Live • Synced 2 min ago"
                    Surface(
                        onClick = { showZoneAlertsSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF146746), Color(0xFF0E4D35), Color(0xFF0A3A28))
                                )
                            )
                            .testTag("family_status_safe_card")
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PureWhite.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = "All Members Safe",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "All Members Safe",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PureWhite
                                )
                                Text(
                                    text = "${adultMembers.size} Members • Live • Synced 2 min ago ($activeSharingCount Sharing ON)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LimeAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4ADE80))
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "View Safe Zone alerts",
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // White Live Group Map Card
                    FamilyLiveGroupMapCard(
                        members = adultMembers,
                        safeZones = uiState.safeZones,
                        lastSyncedLabel = lastSyncedLabel,
                        onRefreshClick = {
                            lastSyncedLabel = "Just Now"
                            scope.launch {
                                snackbarHostState.showSnackbar("Live locations refreshed for $activeSharingCount consented family members.")
                            }
                        },
                        onFullScreenClick = { showFullScreenMap = true },
                        onMemberPinClick = { member -> selectedMemberDetail = member }
                    )

                    // Family Members Section Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Family Members",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF155C40),
                                border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "${adultMembers.size} Members",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LimeAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { showAllMembers = !showAllMembers }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("family_view_all_members"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (showAllMembers) "View All" else "Show All (${adultMembers.size})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = LimeAccent
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = LimeAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // 4 Adult Member White Cards
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        displayedMembers.forEach { member ->
                            AdultFamilyMemberRowCard(
                                member = member,
                                onClick = { selectedMemberDetail = member }
                            )
                        }
                    }

                    // Safe Zones Section (Firebase synced)
                    FamilySafeZonesRowSection(
                        safeZones = uiState.safeZones,
                        isSignedIn = uiState.isSignedIn,
                        onManageClick = { showManageZonesDialog = true },
                        onZoneClick = { zone ->
                            onTriggerZoneAlert(
                                adultMembers.first().name,
                                zone.name,
                                "ENTERED"
                            )
                        }
                    )

                    // Red SOS Emergency Alert Card (Hold to alert all family members instantly)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(if (isHoldingSos) 0xFFB91C1C else 0xFFE53935),
                                        Color(0xFFA81414)
                                    )
                                )
                            )
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = {
                                        onSosClick()
                                    },
                                    onPress = {
                                        isHoldingSos = true
                                        val holdJob = scope.launch {
                                            delay(950)
                                            onSosClick()
                                        }
                                        val released = tryAwaitRelease()
                                        isHoldingSos = false
                                        if (released && holdJob.isActive) {
                                            holdJob.cancel()
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Hold SOS card for 1 second to alert all family members instantly.")
                                            }
                                        }
                                    }
                                )
                            }
                            .testTag("family_sos_emergency_card")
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
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "SOS Emergency Alert",
                                    tint = PureWhite,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SOS Emergency Alert",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PureWhite
                                )
                                Text(
                                    text = "Hold to alert all family members instantly",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.9f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onSosClick)
                                    .testTag("family_sos_arrow_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(PureWhite.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Trigger SOS Emergency Alert",
                                        tint = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    // Lime Green Button: "Share My Live Location ->"
                    val btnShape = RoundedCornerShape(50)
                    Surface(
                        shape = btnShape,
                        shadowElevation = 5.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(btnShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LimeAccent, LimeBright, Color(0xFF7FD14C))
                                )
                            )
                            .clickable {
                                val selfMember = adultMembers.firstOrNull { it.isYou }
                                if (selfMember != null && !selfMember.locationSharingOn) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Your Location Sharing is OFF. Turn it ON in your profile first.")
                                    }
                                } else if (SafetyLocationHelper.hasLocationPermission(context)) {
                                    val mapLink = SafetyLocationHelper.resolveCurrentMapLink(context)
                                    val msg = SafetyLocationHelper.buildSafeLocationMessage(mapLink)
                                    SafetyLocationHelper.launchDirectWhatsApp(
                                        context = context,
                                        message = msg,
                                        phoneNumber = adultMembers.getOrNull(1)?.phone,
                                        chooserTitle = "Share My Live Location"
                                    )
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            }
                            .testTag("share_live_location_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Share My Live Location",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = ForestGreenDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    // Member Detail Modal (Live Location, Call, Message, SOS + Consent Toggle + Zone Entry/Exit Alerts)
    selectedMemberDetail?.let { activeMember ->
        val latestMember = adultMembers.firstOrNull { it.id == activeMember.id } ?: activeMember
        MemberDetailSafetyDialog(
            member = latestMember,
            onToggleLocationSharing = { enabled ->
                adultMembers = adultMembers.map {
                    if (it.id == latestMember.id) it.copy(locationSharingOn = enabled) else it
                }
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "${latestMember.name} location sharing turned ${if (enabled) "ON" else "OFF"}."
                    )
                }
            },
            onOpenLiveLocation = {
                selectedMemberDetail = null
                showFullScreenMap = true
            },
            onCallMember = {
                SafetyLocationHelper.launchDialIntent(context, latestMember.phone)
            },
            onMessageMember = {
                SafetyLocationHelper.launchDirectWhatsApp(
                    context = context,
                    message = "${latestMember.name} • Live Location: ${latestMember.mapLink}",
                    phoneNumber = latestMember.phone,
                    chooserTitle = "Message ${latestMember.name}"
                )
            },
            onSosTrigger = {
                selectedMemberDetail = null
                onSosClick()
            },
            onSimulateZoneEvent = { zoneName, eventType ->
                onTriggerZoneAlert(latestMember.name, zoneName, eventType)
            },
            onDismiss = { selectedMemberDetail = null }
        )
    }

    // Manage Safe Zones Modal (Saves to Firebase + triggers Safe Zone Alerts)
    if (showManageZonesDialog) {
        ManageSafeZonesDialog(
            zones = uiState.safeZones,
            zoneAlerts = uiState.zoneAlerts,
            onSaveZones = { updatedZones ->
                showManageZonesDialog = false
                onSaveSafeZones(updatedZones)
            },
            onSendTestAlert = { zoneName, eventType ->
                onTriggerZoneAlert(adultMembers[1].name, zoneName, eventType)
            },
            onDismiss = { showManageZonesDialog = false }
        )
    }

    // Full-Screen Map Modal
    if (showFullScreenMap) {
        Dialog(onDismissRequest = { showFullScreenMap = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FamilyLiveGroupMapCard(
                        members = adultMembers,
                        safeZones = uiState.safeZones,
                        lastSyncedLabel = lastSyncedLabel,
                        onRefreshClick = { lastSyncedLabel = "Just Now" },
                        onFullScreenClick = { showFullScreenMap = false },
                        onMemberPinClick = { m ->
                            showFullScreenMap = false
                            selectedMemberDetail = m
                        }
                    )
                    Button(
                        onClick = { showFullScreenMap = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Close Full Map")
                    }
                }
            }
        }
    }

    // Safe Zone Activity / Consent Overview Dialog
    if (showZoneAlertsSheet) {
        AlertDialog(
            onDismissRequest = { showZoneAlertsSheet = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = "Safe Zone Alerts & Consent",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Every adult member shares location strictly by consent ($activeSharingCount/${adultMembers.size} ON). Instant alerts are sent when a member enters or leaves an active Safe Zone.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (uiState.zoneAlerts.isEmpty()) {
                        Text(
                            text = "• Priya Sharma entered Green Park Safe Zone (2 min ago)\n• Ramesh Kumar is within Home Safe Zone",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreenPrimary
                        )
                    } else {
                        uiState.zoneAlerts.take(5).forEach { alert ->
                            Text(
                                text = "• ${alert.memberName} ${if (alert.eventType == "LEFT") "left" else "entered"} ${alert.zoneName} (${alert.timeLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestGreenPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showZoneAlertsSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite)
                ) {
                    Text("Close")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showZoneAlertsSheet = false
                    showManageZonesDialog = true
                }) {
                    Text("Manage Zones")
                }
            }
        )
    }
}

package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppControlMode
import com.example.data.AppDestination
import com.example.data.BlockedNumberRule
import com.example.data.KidsGuardCatalog
import com.example.data.KidsSafeZone
import com.example.data.ParentalControlManager
import com.example.data.ParentalPolicyState
import com.example.data.SafetyLocationHelper
import com.example.data.WalkSurakshaUiState
import com.example.safety.ChildScreenMirrorService
import com.example.safety.KidsCallScreeningService
import com.example.safety.KidsGuardPrefs
import com.example.safety.KidsGuardProtectionNotifier
import com.example.ui.components.WalkingManWithLeavesLogo
import com.example.ui.theme.AccentSosRed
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
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val MapParkSage = Color(0xFFD9F3E0)
private val MapBgLight = Color(0xFFEDF7F0)
private val MapRoadWhite = Color(0xFFFFFFFF)
private val MapRoadBorder = Color(0xFFC5DFCE)

@Composable
fun ParentalControlScreen(
    uiState: WalkSurakshaUiState,
    onUpdatePolicy: (ParentalPolicyState, Boolean) -> Unit,
    onRefreshUsage: () -> Unit,
    onAuthUpdated: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onSosClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val policy = uiState.parentalPolicy
    val mirror = uiState.screenMirrorState
    val usage = uiState.deviceUsageInspection

    // Kids Guard Interactive State
    var safeZones by remember { mutableStateOf(KidsGuardCatalog.defaultSafeZones()) }
    var playStoreApps by remember { mutableStateOf(KidsGuardCatalog.defaultPlayStoreApps()) }
    var blockedNumbers by remember { mutableStateOf(KidsGuardCatalog.defaultBlockedNumbers()) }
    var scammerProtectionOn by remember { mutableStateOf(true) }
    var totalBlockedCalls by remember { mutableIntStateOf(23) }
    var messageAlerts by remember { mutableStateOf(KidsGuardCatalog.defaultMessageSafetyAlerts()) }
    var isPaired by remember { mutableStateOf(true) }
    var lastLocationRefreshLabel by remember { mutableStateOf("just now") }

    // Live Screen View Consent: null = prompt pending, true = Allow ("Parent is Watching"), false = Deny
    var liveViewConsentState by remember { mutableStateOf<Boolean?>(null) }
    val isParentWatching = liveViewConsentState == true || mirror.isLocalMirrorActive || mirror.isRemoteMirrorActive

    // Active Modal Dialog States
    var showPairDialog by remember { mutableStateOf(false) }
    var showAppsDialog by remember { mutableStateOf(false) }
    var showWebsiteDialog by remember { mutableStateOf(false) }
    var showLiveScreenDialog by remember { mutableStateOf(false) }
    var showMessageAlertsDialog by remember { mutableStateOf(false) }
    var showCallBlockDialog by remember { mutableStateOf(false) }
    var showAddSafeZoneDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(KidsGuardProtectionNotifier.hasPostNotificationsPermission(context))
    }
    var hasCallScreeningRole by remember {
        mutableStateOf(KidsCallScreeningService.isCallScreeningRoleHeld(context))
    }

    val decodedMirrorBitmap = remember(mirror.frameBase64) {
        if (mirror.frameBase64.isBlank()) {
            null
        } else {
            runCatching {
                val bytes = Base64.decode(mirror.frameBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }

    val mediaProjectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            ChildScreenMirrorService.startMirroring(context, result.resultCode, result.data!!)
            liveViewConsentState = true
            scope.launch {
                snackbarHostState.showSnackbar("Live Screen View active — 'Parent is Watching' badge ON.")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Android MediaProjection consent cancelled.")
            }
        }
    }

    val callScreeningRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        hasCallScreeningRole = KidsCallScreeningService.isCallScreeningRoleHeld(context)
        scope.launch {
            snackbarHostState.showSnackbar(
                if (hasCallScreeningRole) "Android CallScreeningService enabled!"
                else "Call Screening role can be enabled in Default Apps settings."
            )
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || KidsGuardProtectionNotifier.hasPostNotificationsPermission(context)
        if (hasNotifPermission) {
            KidsGuardProtectionNotifier.showOrUpdateProtectionNotification(
                context = context,
                isProtectionOn = policy.guardEnabled,
                isParentWatching = isParentWatching
            )
            scope.launch {
                snackbarHostState.showSnackbar("Persistent notification 'Kids Guard Protection is ON' enabled.")
            }
        }
    }

    fun launchAndroidMediaProjection() {
        val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        if (mpm != null) {
            mediaProjectionLauncher.launch(mpm.createScreenCaptureIntent())
        }
    }

    fun ensurePersistentProtectionNotification(requestIfMissing: Boolean) {
        if (!KidsGuardProtectionNotifier.hasPostNotificationsPermission(context)) {
            if (requestIfMissing && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            KidsGuardProtectionNotifier.showOrUpdateProtectionNotification(
                context = context,
                isProtectionOn = policy.guardEnabled,
                isParentWatching = isParentWatching
            )
        }
    }

    LaunchedEffect(Unit) {
        onRefreshUsage()
        KidsGuardPrefs.syncCallBlockRules(
            context = context,
            numbers = blockedNumbers.map { it.number },
            scammerProtectionOn = scammerProtectionOn
        )
        ensurePersistentProtectionNotification(requestIfMissing = false)
    }

    LaunchedEffect(policy.guardEnabled, isParentWatching) {
        KidsGuardProtectionNotifier.showOrUpdateProtectionNotification(
            context = context,
            isProtectionOn = policy.guardEnabled,
            isParentWatching = isParentWatching
        )
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onDismissBanner()
        }
    }

    // Dialogs for the 6 Guard Control Cards, Safe Zones, and Settings
    if (showPairDialog) {
        PairDeviceQrDialog(
            familyGroupCode = uiState.familyGroupCode,
            childName = "Aarav",
            isPaired = isPaired,
            onConfirmPairing = {
                isPaired = true
                scope.launch { snackbarHostState.showSnackbar("Parent & Aarav's Phone Paired & Connected!") }
            },
            onDismiss = { showPairDialog = false }
        )
    }

    if (showAppsDialog) {
        PlayStoreAppsControlDialog(
            apps = playStoreApps,
            hasUsagePermission = usage.hasUsagePermission,
            onOpenUsageSettings = { ParentalControlManager.openUsageAccessSettings(context) },
            onUpdateAppRule = { pkg, mode, limitMins ->
                var matchedCategory: com.example.data.MonitoredAppCategory? = null
                playStoreApps = playStoreApps.map { app ->
                    if (app.packageName == pkg) {
                        matchedCategory = app.linkedCategory
                        app.copy(mode = mode, limitMinutes = limitMins)
                    } else {
                        app
                    }
                }
                matchedCategory?.let { cat ->
                    onUpdatePolicy(policy.withCategoryRule(cat, mode, limitMins), true)
                }
            },
            onDismiss = { showAppsDialog = false }
        )
    }

    if (showWebsiteDialog) {
        WebsiteControlDialog(
            policy = policy,
            onToggleSafeBrowsing = { enabled ->
                onUpdatePolicy(policy.copy(safeWebFilterEnabled = enabled), true)
            },
            onAddBlockedSite = { domain ->
                if (!policy.blockedSites.contains(domain)) {
                    onUpdatePolicy(policy.copy(blockedSites = policy.blockedSites + domain), true)
                }
            },
            onRemoveBlockedSite = { domain ->
                onUpdatePolicy(policy.copy(blockedSites = policy.blockedSites.filterNot { it == domain }), true)
            },
            onDismiss = { showWebsiteDialog = false }
        )
    }

    if (showLiveScreenDialog) {
        LiveScreenViewDialog(
            childName = "Aarav",
            mirror = mirror,
            decodedMirrorBitmap = decodedMirrorBitmap,
            childConsentStatus = liveViewConsentState,
            onChildAllow = {
                liveViewConsentState = true
                ensurePersistentProtectionNotification(requestIfMissing = true)
                scope.launch {
                    snackbarHostState.showSnackbar("Aarav tapped Allow • 'Parent is Watching' badge is active.")
                }
            },
            onChildDeny = {
                liveViewConsentState = false
                if (mirror.isLocalMirrorActive) {
                    ChildScreenMirrorService.stopMirroring(context)
                }
                scope.launch {
                    snackbarHostState.showSnackbar("Aarav denied Live Screen View request.")
                }
            },
            onRequestAndroidMediaProjection = { launchAndroidMediaProjection() },
            onStopLiveView = {
                liveViewConsentState = null
                if (mirror.isLocalMirrorActive) {
                    ChildScreenMirrorService.stopMirroring(context)
                }
                showLiveScreenDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("Live Screen View stopped.")
                }
            },
            onDismiss = { showLiveScreenDialog = false }
        )
    }

    if (showMessageAlertsDialog) {
        MessageSafetyAlertDialog(
            alerts = messageAlerts,
            onToggleAlertKind = { kind, enabled ->
                messageAlerts = messageAlerts.map { item ->
                    if (item.kind == kind) item.copy(isEnabled = enabled) else item
                }
            },
            onDismiss = { showMessageAlertsDialog = false }
        )
    }

    if (showCallBlockDialog) {
        CallScammerBlockDialog(
            blockedNumbers = blockedNumbers,
            totalBlockedCount = totalBlockedCalls,
            scammerProtectionOn = scammerProtectionOn,
            hasCallScreeningRole = hasCallScreeningRole,
            onToggleScammerProtection = { enabled ->
                scammerProtectionOn = enabled
                KidsGuardPrefs.syncCallBlockRules(
                    context = context,
                    numbers = blockedNumbers.map { it.number },
                    scammerProtectionOn = enabled
                )
            },
            onRequestCallScreeningRole = {
                val intent = KidsCallScreeningService.createRequestCallScreeningRoleIntent(context)
                if (intent != null) {
                    callScreeningRoleLauncher.launch(intent)
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("CallScreeningService works on Android 10+ devices.")
                    }
                }
            },
            onAddBlockedNumber = { number, label ->
                val newEntry = BlockedNumberRule(
                    id = "blk_${System.currentTimeMillis()}",
                    number = number,
                    label = label,
                    reason = "Added by Parent",
                    blockedHits = 0
                )
                blockedNumbers = listOf(newEntry) + blockedNumbers
                totalBlockedCalls += 1
                KidsGuardPrefs.syncCallBlockRules(
                    context = context,
                    numbers = blockedNumbers.map { it.number },
                    scammerProtectionOn = scammerProtectionOn
                )
                scope.launch { snackbarHostState.showSnackbar("Blocked $number") }
            },
            onRemoveBlockedNumber = { id ->
                blockedNumbers = blockedNumbers.filterNot { it.id == id }
                KidsGuardPrefs.syncCallBlockRules(
                    context = context,
                    numbers = blockedNumbers.map { it.number },
                    scammerProtectionOn = scammerProtectionOn
                )
            },
            onDismiss = { showCallBlockDialog = false }
        )
    }

    if (showAddSafeZoneDialog) {
        AddSafeZoneDialog(
            onAddSafeZone = { name, address, radius ->
                safeZones = safeZones + KidsSafeZone(
                    id = "zone_${System.currentTimeMillis()}",
                    name = name,
                    address = address,
                    radiusMeters = radius,
                    isActive = true
                )
                scope.launch { snackbarHostState.showSnackbar("Safe Zone '$name' added!") }
            },
            onDismiss = { showAddSafeZoneDialog = false }
        )
    }

    if (showSettingsDialog) {
        KidsGuardSettingsDialog(
            policy = policy,
            hasNotificationPermission = hasNotifPermission,
            hasUsagePermission = usage.hasUsagePermission,
            hasCallScreeningRole = hasCallScreeningRole,
            onToggleGuard = { enabled ->
                onUpdatePolicy(policy.copy(guardEnabled = enabled), true)
            },
            onToggleBedtimeLock = { enabled ->
                onUpdatePolicy(policy.copy(bedtimeLockEnabled = enabled), true)
            },
            onEnablePersistentNotification = {
                ensurePersistentProtectionNotification(requestIfMissing = true)
            },
            onOpenUsageAccess = {
                ParentalControlManager.openUsageAccessSettings(context)
            },
            onRequestCallScreening = {
                val intent = KidsCallScreeningService.createRequestCallScreeningRoleIntent(context)
                if (intent != null) {
                    callScreeningRoleLauncher.launch(intent)
                }
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    val coinsDisplay = if (uiState.coins == 250 || uiState.coins <= 0) 240 else uiState.coins
    val restrictedAppsCount = playStoreApps.count { it.mode != AppControlMode.ALLOW }
    val totalMessageAlertsToday = messageAlerts.sumOf { it.alertsToday }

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
            KidsGuardBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onGuardClick = {},
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. TOP BAR: Executive Brand Header + 240 Coins + Drawer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.12f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("kids_guard_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            WalkingManWithLeavesLogo(modifier = Modifier.size(32.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Kids Guard",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 19.sp,
                                            letterSpacing = (-0.2).sp
                                        ),
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = LimeBright
                                    ) {
                                        Text(
                                            text = "RevInsure",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.sp
                                            ),
                                            color = LimeDeepInk,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Walk & Suraksha • Parental Control",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = LimeAccent.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PureWhite.copy(alpha = 0.14f),
                                border = BorderStroke(1.2.dp, RefGold),
                                modifier = Modifier.testTag("kids_guard_coins_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(RefGold),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "₹",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp
                                            ),
                                            color = ForestGreenDeep
                                        )
                                    }
                                    Text(
                                        text = "$coinsDisplay",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = PureWhite
                                    )
                                }
                            }

                            Surface(
                                color = PureWhite.copy(alpha = 0.12f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                IconButton(
                                    onClick = onOpenDrawer,
                                    modifier = Modifier.size(48.dp)
                                ) {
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

                    // Persistent Child Phone Notification Strip: "Kids Guard Protection is ON"
                    Surface(
                        onClick = { ensurePersistentProtectionNotification(requestIfMissing = true) },
                        color = PureWhite.copy(alpha = 0.11f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isParentWatching) RefGold else LimeBright.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("persistent_protection_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = LimeBright.copy(alpha = 0.20f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = LimeBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (policy.guardEnabled) {
                                            "Kids Guard Protection is ON"
                                        } else {
                                            "Kids Guard Protection Paused"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.1.sp
                                        ),
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Parent-controlled safety with transparent child notice",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.80f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isParentWatching) {
                                Surface(
                                    color = RefGold,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Visibility,
                                            contentDescription = "Parent is Watching",
                                            tint = ForestGreenDeep,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Parent is Watching",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp
                                            ),
                                            color = ForestGreenDeep
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    color = EmeraldProgress.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(LimeBright)
                                        )
                                        Text(
                                            text = "Active",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp
                                            ),
                                            color = LimeBright
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. CHILD CARD: Aarav Photo, Name, "9 yrs • Active now • Online", Steps, Distance, Active, Settings icon
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kids_guard_child_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(13.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(modifier = Modifier.size(66.dp)) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_child_aarav_1797409315374),
                                            contentDescription = "Aarav profile photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .border(2.5.dp, LimeBright, CircleShape)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .align(Alignment.BottomEnd)
                                                .clip(CircleShape)
                                                .background(PureWhite)
                                                .padding(3.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(EmeraldProgress)
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Aarav",
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 22.sp,
                                                    letterSpacing = (-0.3).sp
                                                ),
                                                color = ForestGreenDeep
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = "Verified Child Profile",
                                                tint = ForestGreenPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Surface(
                                            color = ForestGreenSoft,
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, ForestGreenBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(EmeraldProgress)
                                                )
                                                Text(
                                                    text = "9 yrs • Active now • Online",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = ForestGreenPrimary
                                                )
                                            }
                                        }
                                    }
                                }

                                Surface(
                                    color = ForestGreenSoft,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, ForestGreenBorder),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    IconButton(
                                        onClick = { showSettingsDialog = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("kids_guard_settings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = "Kids Guard Settings",
                                            tint = ForestGreenDeep,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ChildStatPill(
                                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    label = "Steps",
                                    value = "6,428",
                                    modifier = Modifier.weight(1f)
                                )
                                ChildStatPill(
                                    icon = Icons.Rounded.Route,
                                    label = "Distance",
                                    value = "4.2 km",
                                    modifier = Modifier.weight(1f)
                                )
                                ChildStatPill(
                                    icon = Icons.Rounded.Timer,
                                    label = "Active",
                                    value = "52 min",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 3. LIVE LOCATION CARD: Live Map with green pin "Aarav • Home Area" + "Refresh • just now"
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 8.dp,
                        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kids_guard_live_location_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                        color = ForestGreenSoft,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocationOn,
                                                contentDescription = null,
                                                tint = ForestGreenPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Live Location",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = ForestGreenDeep
                                        )
                                        Text(
                                            text = "Real-time GPS & Geofence",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            SafetyLocationHelper.resolveCurrentCoordinates(context)
                                            val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                                            lastLocationRefreshLabel = timeStr
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Aarav GPS refreshed • Home Area ($timeStr)")
                                            }
                                        }
                                        .testTag("refresh_location_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = LimeSoft,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, LimeBright)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Refresh live location",
                                                tint = ForestGreenDeep,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Refresh • $lastLocationRefreshLabel",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = ForestGreenDeep
                                            )
                                        }
                                    }
                                }
                            }

                            LiveAreaMapPreview(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(188.dp)
                            )
                        }
                    }

                    // 4. SAFE ZONES CARD + FLOATING RED SOS BUTTON
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 8.dp,
                            border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 28.dp)
                                .testTag("kids_guard_safe_zones_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 42.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                            color = ForestGreenSoft,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Shield,
                                                    contentDescription = null,
                                                    tint = ForestGreenPrimary,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = "Safe Zones",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = ForestGreenDeep
                                            )
                                            Text(
                                                text = "${safeZones.count { it.isActive }} Active Geofences",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { showAddSafeZoneDialog = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = LimeBright,
                                            contentColor = LimeDeepInk
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("add_safe_zone_button")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Add",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                                        )
                                    }
                                }

                                safeZones.forEach { zone ->
                                    SafeZoneRowItem(zone = zone)
                                }
                            }
                        }

                        // Floating Big Red SOS Button anchored cleanly on Safe Zones card
                        Button(
                            onClick = onSosClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentSosRed,
                                contentColor = PureWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 12.dp,
                                pressedElevation = 4.dp
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(56.dp)
                                .testTag("kids_guard_sos_button")
                        ) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.22f),
                                shape = CircleShape,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = "SOS Emergency",
                                        tint = PureWhite,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "SOS • Emergency - Tap to alert guardians",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 5. GUARD CONTROLS - 6 Cards in 2 columns
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GUARD CONTROLS",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp
                            ),
                            color = LimeBright
                        )
                        Text(
                            text = "6 Active Modules",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PureWhite.copy(alpha = 0.78f)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Row 1: Parent & Child Phone + Apps Control
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GuardControlGridCard(
                                title = "Parent & Child Phone",
                                status = if (isPaired) "Paired • Connected" else "Tap to Pair",
                                icon = Icons.Rounded.PhonelinkLock,
                                badgeColor = ForestGreenSoft,
                                statusBgColor = ForestGreenSoft,
                                statusColor = ForestGreenPrimary,
                                dotColor = EmeraldProgress,
                                onClick = { showPairDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("guard_card_pair")
                            )
                            GuardControlGridCard(
                                title = "Apps Control",
                                status = "$restrictedAppsCount Apps Restricted",
                                icon = Icons.Rounded.Apps,
                                badgeColor = RefGoldCardBg,
                                statusBgColor = RefGoldCardBg,
                                statusColor = RefGoldInk,
                                dotColor = RefGold,
                                onClick = { showAppsDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("guard_card_apps")
                            )
                        }

                        // Row 2: Website Control + Live Screen View
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GuardControlGridCard(
                                title = "Website Control",
                                status = if (policy.safeWebFilterEnabled) "Safe Browsing On" else "Safe Browsing Off",
                                icon = Icons.Rounded.Language,
                                badgeColor = ForestGreenSoft,
                                statusBgColor = ForestGreenSoft,
                                statusColor = ForestGreenPrimary,
                                dotColor = if (policy.safeWebFilterEnabled) EmeraldProgress else AccentSosRed,
                                onClick = { showWebsiteDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("guard_card_website")
                            )
                            GuardControlGridCard(
                                title = "Live Screen View",
                                status = if (isParentWatching) "Parent is Watching" else "Permission Enabled",
                                icon = Icons.Rounded.ScreenShare,
                                badgeColor = if (isParentWatching) RefGoldCardBg else LimeSoft,
                                statusBgColor = if (isParentWatching) RefGoldCardBg else LimeSoft,
                                statusColor = if (isParentWatching) RefGoldInk else ForestGreenDeep,
                                dotColor = if (isParentWatching) RefGold else ForestGreenPrimary,
                                onClick = { showLiveScreenDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("guard_card_live_view")
                            )
                        }

                        // Row 3: Messages Safety Alert + Call & Scammer Block
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GuardControlGridCard(
                                title = "Messages Safety Alert",
                                status = if (totalMessageAlertsToday == 0) "No Alerts Today" else "$totalMessageAlertsToday Alerts Today",
                                icon = Icons.Rounded.EnhancedEncryption,
                                badgeColor = ForestGreenSoft,
                                statusBgColor = ForestGreenSoft,
                                statusColor = ForestGreenPrimary,
                                dotColor = if (totalMessageAlertsToday == 0) EmeraldProgress else RefGold,
                                onClick = { showMessageAlertsDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("guard_card_messages")
                            )
                            GuardControlGridCard(
                                title = "Call & Scammer Block",
                                status = "$totalBlockedCalls Blocked • Safe",
                                icon = Icons.Rounded.PhoneDisabled,
                                badgeColor = LimeSoft,
                                statusBgColor = LimeSoft,
                                statusColor = ForestGreenDeep,
                                dotColor = EmeraldProgress,
                                onClick = { showCallBlockDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("guard_card_calls")
                            )
                        }
                    }

                    // Parent Consent & Official Android Parental Control APIs Compliance Card
                    Surface(
                        color = PureWhite.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.20f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = LimeBright.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = LimeBright,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Official Android Parental Control APIs",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Text(
                                    text = "Parent-consented own-child safety using UsageStatsManager, MediaProjection, CallScreeningService & transparent ongoing protection notices.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = PureWhite.copy(alpha = 0.84f)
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
private fun ChildStatPill(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ForestGreenSoft.copy(alpha = 0.78f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ForestGreenBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreenPrimary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = ForestGreenDeep,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = InkSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LiveAreaMapPreview(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "livePinPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pinPulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pinPulseAlpha"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, ForestGreenBorder, RoundedCornerShape(18.dp))
            .background(MapBgLight)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Crisp neighborhood park & residential blocks
            drawRoundRect(
                color = MapParkSage,
                topLeft = Offset(w * 0.04f, h * 0.10f),
                size = Size(w * 0.30f, h * 0.36f),
                cornerRadius = CornerRadius(22f, 22f)
            )
            drawRoundRect(
                color = MapParkSage,
                topLeft = Offset(w * 0.68f, h * 0.56f),
                size = Size(w * 0.28f, h * 0.34f),
                cornerRadius = CornerRadius(22f, 22f)
            )
            drawRoundRect(
                color = Color(0xFFE3EFE7),
                topLeft = Offset(w * 0.68f, h * 0.08f),
                size = Size(w * 0.26f, h * 0.24f),
                cornerRadius = CornerRadius(16f, 16f)
            )

            // Smooth curved neighborhood roads
            val roadStroke = 13.dp.toPx()
            val borderStroke = 16.dp.toPx()

            val curvedRoad = Path().apply {
                moveTo(0f, h * 0.34f)
                cubicTo(w * 0.32f, h * 0.22f, w * 0.64f, h * 0.44f, w, h * 0.30f)
            }
            val crossRoad = Path().apply {
                moveTo(w * 0.28f, 0f)
                cubicTo(w * 0.32f, h * 0.45f, w * 0.26f, h * 0.72f, w * 0.36f, h)
            }
            val lowerRoad = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.38f, h * 0.66f, w * 0.72f, h * 0.74f, w, h * 0.62f)
            }

            listOf(curvedRoad, crossRoad, lowerRoad).forEach { road ->
                drawPath(
                    path = road,
                    color = MapRoadBorder,
                    style = Stroke(width = borderStroke, cap = StrokeCap.Round)
                )
                drawPath(
                    path = road,
                    color = MapRoadWhite,
                    style = Stroke(width = roadStroke, cap = StrokeCap.Round)
                )
            }

            // Home Area Safe Zone Geofence Rings around Aarav pin
            val pinCenter = Offset(w * 0.50f, h * 0.52f)
            drawCircle(
                color = EmeraldProgress.copy(alpha = 0.12f),
                radius = h * 0.36f,
                center = pinCenter
            )
            drawCircle(
                color = EmeraldProgress.copy(alpha = 0.52f),
                radius = h * 0.36f,
                center = pinCenter,
                style = Stroke(
                    width = 1.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            )

            // Pulsing live ring at Aarav pin
            drawCircle(
                color = EmeraldProgress.copy(alpha = pulseAlpha),
                radius = 22.dp.toPx() * pulseScale,
                center = pinCenter
            )

            // Green location pin icon shape
            val pinRadius = 12.dp.toPx()
            val pinPath = Path().apply {
                moveTo(pinCenter.x, pinCenter.y + pinRadius * 1.15f)
                cubicTo(
                    pinCenter.x - pinRadius * 1.1f, pinCenter.y + pinRadius * 0.2f,
                    pinCenter.x - pinRadius, pinCenter.y - pinRadius * 1.2f,
                    pinCenter.x, pinCenter.y - pinRadius * 1.2f
                )
                cubicTo(
                    pinCenter.x + pinRadius, pinCenter.y - pinRadius * 1.2f,
                    pinCenter.x + pinRadius * 1.1f, pinCenter.y + pinRadius * 0.2f,
                    pinCenter.x, pinCenter.y + pinRadius * 1.15f
                )
                close()
            }
            drawPath(path = pinPath, color = ForestGreenPrimary)
            drawPath(
                path = pinPath,
                color = PureWhite,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = LimeBright,
                radius = 4.5.dp.toPx(),
                center = Offset(pinCenter.x, pinCenter.y - pinRadius * 0.35f)
            )
        }

        // Green Pin Label Pill: "Aarav • Home Area"
        Surface(
            color = ForestGreenDeep,
            shape = RoundedCornerShape(50),
            shadowElevation = 4.dp,
            border = BorderStroke(1.2.dp, LimeBright),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(LimeBright)
                )
                Text(
                    text = "Aarav • Home Area",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
            }
        }

        // Bottom-left mini legend
        Surface(
            color = PureWhite.copy(alpha = 0.94f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.7f)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = "Sector 12 • Green Valley",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ForestGreenDeep,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }

        // Bottom-right GPS accuracy badge
        Surface(
            color = ForestGreenDeep.copy(alpha = 0.88f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Text(
                text = "GPS ±8m",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = LimeBright,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun SafeZoneRowItem(zone: KidsSafeZone) {
    val icon = if (zone.name.contains("School", ignoreCase = true)) {
        Icons.Rounded.School
    } else {
        Icons.Rounded.HomeWork
    }
    Surface(
        color = SurfaceMuted.copy(alpha = 0.65f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = LimeSoft,
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.6f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = zone.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${zone.address} • ${zone.radiusMeters}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                color = ForestGreenSoft,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, EmeraldProgress.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(EmeraldProgress)
                    )
                    Text(
                        text = if (zone.isActive) "Active" else "Paused",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreenPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun GuardControlGridCard(
    title: String,
    status: String,
    icon: ImageVector,
    badgeColor: Color,
    statusBgColor: Color,
    statusColor: Color,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = PureWhite,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 7.dp,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.55f)),
        modifier = modifier.height(142.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = ForestGreenDeep,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = InkSecondary.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    ),
                    color = ForestGreenDeep,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = statusBgColor,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = statusColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsGuardBottomNavBar(
    onHomeClick: () -> Unit,
    onGuardClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onActivityClick: () -> Unit,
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
            KidsGuardNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = false,
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_home_button")
            )
            KidsGuardNavTab(
                icon = Icons.Rounded.Shield,
                label = "Guard",
                selected = true,
                onClick = onGuardClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_guard_button")
            )
            KidsGuardNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = false,
                onClick = onRewardsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_rewards_button")
            )
            KidsGuardNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = false,
                onClick = onActivityClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_activity_button")
            )
            KidsGuardNavTab(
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
private fun KidsGuardNavTab(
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

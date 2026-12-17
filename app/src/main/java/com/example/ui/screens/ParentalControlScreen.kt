package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.graphics.BitmapFactory
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PhonelinkSetup
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppControlMode
import com.example.data.AppDestination
import com.example.data.BlockedNumberRule
import com.example.data.KidsGuardCatalog
import com.example.data.ParentalControlManager
import com.example.data.ParentalPolicyState
import com.example.data.WalkSurakshaUiState
import com.example.safety.ChildScreenMirrorService
import com.example.safety.KidsCallScreeningService
import com.example.safety.KidsGuardPrefs
import com.example.safety.KidsGuardProtectionNotifier
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.launch

// Reference card icon tile accents
private val TileDarkForest = Brush.linearGradient(listOf(Color(0xFF0A3D2A), Color(0xFF14593E)))
private val TileMirrorBlue = Brush.linearGradient(listOf(Color(0xFF2196F3), Color(0xFF0D63C7)))
private val TileAppsLime = Brush.linearGradient(listOf(Color(0xFF91E043), Color(0xFF4CAF26)))
private val TileWebRoyalBlue = Brush.linearGradient(listOf(Color(0xFF2377EA), Color(0xFF0E53C2)))
private val TileWhatsAppGreen = Brush.linearGradient(listOf(Color(0xFF2CD868), Color(0xFF16A34A)))
private val TileCallBlockRed = Brush.linearGradient(listOf(Color(0xFFF04747), Color(0xFFC81E1E)))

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

    // State supporting the 6 requested Parental Control features
    var playStoreApps by remember { mutableStateOf(KidsGuardCatalog.defaultPlayStoreApps()) }
    var blockedNumbers by remember { mutableStateOf(KidsGuardCatalog.defaultBlockedNumbers()) }
    var scammerProtectionOn by remember { mutableStateOf(true) }
    var totalBlockedCalls by remember { mutableIntStateOf(23) }
    var messageAlerts by remember { mutableStateOf(KidsGuardCatalog.defaultMessageSafetyAlerts()) }
    var isPaired by remember { mutableStateOf(true) }

    // Live Screen Mirroring Consent: null = prompt pending, true = Allow, false = Deny
    var liveViewConsentState by remember { mutableStateOf<Boolean?>(null) }
    val isParentWatching = liveViewConsentState == true || mirror.isLocalMirrorActive || mirror.isRemoteMirrorActive

    // Dialog states strictly for the 6 features + Top Gear Settings
    var showPairDialog by remember { mutableStateOf(false) }
    var showLiveScreenDialog by remember { mutableStateOf(false) }
    var showAppsDialog by remember { mutableStateOf(false) }
    var showWebsiteDialog by remember { mutableStateOf(false) }
    var showMessageAlertsDialog by remember { mutableStateOf(false) }
    var showCallBlockDialog by remember { mutableStateOf(false) }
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
                snackbarHostState.showSnackbar("Live Screen Mirroring active — 'Parent is Watching' badge ON.")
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

    // 1. Parent Phone Child Phone Setup -> QR Code Pairing Dialog
    if (showPairDialog) {
        PairDeviceQrDialog(
            familyGroupCode = uiState.familyGroupCode,
            childName = "Child",
            isPaired = isPaired,
            onConfirmPairing = {
                isPaired = true
                scope.launch { snackbarHostState.showSnackbar("Parent & Child Phone Linked!") }
            },
            onDismiss = { showPairDialog = false }
        )
    }

    // 2. Live Screen Mirroring Dialog
    if (showLiveScreenDialog) {
        LiveScreenViewDialog(
            childName = "Child",
            mirror = mirror,
            decodedMirrorBitmap = decodedMirrorBitmap,
            childConsentStatus = liveViewConsentState,
            onChildAllow = {
                liveViewConsentState = true
                ensurePersistentProtectionNotification(requestIfMissing = true)
                scope.launch {
                    snackbarHostState.showSnackbar("Child tapped Allow • Live Screen Mirroring active.")
                }
            },
            onChildDeny = {
                liveViewConsentState = false
                if (mirror.isLocalMirrorActive) {
                    ChildScreenMirrorService.stopMirroring(context)
                }
                scope.launch {
                    snackbarHostState.showSnackbar("Live Screen Mirroring denied by child.")
                }
            },
            onRequestAndroidMediaProjection = { launchAndroidMediaProjection() },
            onStopLiveView = {
                liveViewConsentState = null
                if (mirror.isLocalMirrorActive) {
                    ChildScreenMirrorService.stopMirroring(context)
                }
                showLiveScreenDialog = false
            },
            onDismiss = { showLiveScreenDialog = false }
        )
    }

    // 3. Apps Control -> All Play Store Apps list with Allow / Block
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

    // 4. Website Control Dialog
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

    // 5. WhatsApp Chats & SMS Check Dialog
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

    // 6. Phone Number Blocks & Scammer Block Dialog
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

    // Settings dialog from top-right gear icon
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
            ParentalBottomNavBar(
                onHomeClick = { onNavigate(AppDestination.WalkAndRun) },
                onActivityClick = { onNavigate(AppDestination.LiveGpsTracker) },
                onRewardsClick = { onNavigate(AppDestination.Reward) },
                onParentalClick = {},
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
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // TOP APP BAR: Back + "Parental Control" + Settings gear
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = "Parental Control",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            ),
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("parental_control_title")
                        )

                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("kids_guard_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Parental Control Settings",
                                tint = PureWhite,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }

                    // HERO CARD: "Your Child. Your Control." + "Stay connected to your child's digital world, the smart way." + Parent Phone -> Child Phone diagram
                    ParentalHeroBanner(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parental_hero_banner")
                    )

                    // ONLY THE 6 FEATURES - IN EXACT ORDER:

                    // 1. Parent Phone Child Phone Setup
                    ParentalFeatureCard(
                        iconBrush = TileDarkForest,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.PhonelinkSetup,
                                contentDescription = "Parent Phone Child Phone Setup",
                                tint = LimeAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        title = "Parent Phone Child Phone Setup",
                        subtitle = "Link parent & child phone in minutes",
                        onClick = { showPairDialog = true },
                        trailing = {
                            Button(
                                onClick = { showPairDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimeBright,
                                    contentColor = LimeDeepInk
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .height(48.dp)
                                    .testTag("setup_qr_button")
                            ) {
                                Text(
                                    text = "Set Up",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        modifier = Modifier.testTag("guard_card_pair")
                    )

                    // 2. Live Screen Mirroring
                    ParentalFeatureCard(
                        iconBrush = TileMirrorBlue,
                        iconContent = {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ScreenShare,
                                    contentDescription = "Live Screen Mirroring",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = LimeAccent,
                                    modifier = Modifier
                                        .size(13.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 3.dp, y = 3.dp)
                                )
                            }
                        },
                        title = "Live Screen Mirroring",
                        subtitle = "View your child's screen in real time",
                        onClick = { showLiveScreenDialog = true },
                        trailing = { ArrowCircleChevron() },
                        modifier = Modifier.testTag("guard_card_live_view")
                    )

                    // 3. Apps Control
                    ParentalFeatureCard(
                        iconBrush = TileAppsLime,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = "Apps Control",
                                tint = PureWhite,
                                modifier = Modifier.size(27.dp)
                            )
                        },
                        title = "Apps Control",
                        subtitle = "For all Play Store Apps",
                        onClick = { showAppsDialog = true },
                        trailing = { ArrowCircleChevron() },
                        modifier = Modifier.testTag("guard_card_apps")
                    )

                    // 4. Website Control
                    ParentalFeatureCard(
                        iconBrush = TileWebRoyalBlue,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = "Website Control",
                                tint = PureWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        title = "Website Control",
                        subtitle = "Block unsafe & manage allowed sites",
                        onClick = { showWebsiteDialog = true },
                        trailing = { ArrowCircleChevron() },
                        modifier = Modifier.testTag("guard_card_website")
                    )

                    // 5. WhatsApp Chats & SMS Check
                    ParentalFeatureCard(
                        iconBrush = TileWhatsAppGreen,
                        iconContent = {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubble,
                                    contentDescription = "WhatsApp Chats & SMS Check",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = null,
                                    tint = LimeAccent,
                                    modifier = Modifier
                                        .size(13.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 4.dp, y = 3.dp)
                                )
                            }
                        },
                        title = "WhatsApp Chats & SMS Check",
                        subtitle = "Check chats & messages safely",
                        onClick = { onNavigate(AppDestination.KidsGuardChatCheck) },
                        trailing = { ArrowCircleChevron() },
                        modifier = Modifier.testTag("guard_card_messages")
                    )

                    // 6. Phone Number Blocks & Scammer Block
                    ParentalFeatureCard(
                        iconBrush = TileCallBlockRed,
                        iconContent = {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneDisabled,
                                    contentDescription = "Phone Number Blocks & Scammer Block",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = LimeAccent,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 4.dp, y = 4.dp)
                                )
                            }
                        },
                        title = "Phone Number Blocks & Scammer Block",
                        subtitle = "Block unwanted & scammer calls",
                        onClick = { showCallBlockDialog = true },
                        trailing = { ArrowCircleChevron() },
                        modifier = Modifier.testTag("guard_card_calls")
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // BOTTOM BUTTON: "Keep My Child Safe" in lime green (#A8E063)
                    val pillShape = RoundedCornerShape(50)
                    Surface(
                        shape = pillShape,
                        shadowElevation = 8.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(pillShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LimeBright, LimeAccent)
                                )
                            )
                            .clickable {
                                onUpdatePolicy(policy.copy(guardEnabled = true), true)
                                ensurePersistentProtectionNotification(requestIfMissing = true)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Parental Control active — keeping your child safe!")
                                }
                            }
                            .testTag("keep_child_safe_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Shield Check",
                                tint = LimeDeepInk,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Keep My Child Safe",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                ),
                                color = LimeDeepInk
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun ParentalHeroBanner(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.28f)),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF072E20),
                            Color(0xFF0E4F37),
                            Color(0xFF0B3F2C)
                        )
                    )
                )
        ) {
            // Subtle glowing emerald/lime wave sweep along the bottom of the hero card
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LimeBright.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(w * 0.16f, h * 0.30f),
                        radius = w * 0.36f
                    ),
                    radius = w * 0.36f,
                    center = Offset(w * 0.16f, h * 0.30f)
                )
                val wavePath = Path().apply {
                    moveTo(0f, h * 0.85f)
                    cubicTo(w * 0.30f, h * 0.65f, w * 0.68f, h * 1.02f, w, h * 0.78f)
                }
                drawPath(
                    path = wavePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LimeBright.copy(alpha = 0.45f),
                            LimeAccent.copy(alpha = 0.25f)
                        )
                    ),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left: Family Shield crest + Hero copy
                Column(
                    modifier = Modifier.weight(1.12f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Parental Control Family Shield",
                                tint = LimeBright,
                                modifier = Modifier.fillMaxSize()
                            )
                            Icon(
                                imageVector = Icons.Rounded.FamilyRestroom,
                                contentDescription = null,
                                tint = ForestGreenDeep,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.ExtraBold)) {
                                    append("Your Child.\n")
                                }
                                withStyle(SpanStyle(color = LimeBright, fontWeight = FontWeight.ExtraBold)) {
                                    append("Your Control.")
                                }
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                lineHeight = 21.sp
                            )
                        )
                    }

                    Text(
                        text = "Stay connected to your child's digital world, the smart way.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = PureWhite.copy(alpha = 0.90f)
                    )
                }

                // Right: Parent Phone <-> Child Phone Diagram
                ParentChildPhoneDiagram(
                    modifier = Modifier.weight(0.88f)
                )
            }
        }
    }
}

@Composable
private fun ParentChildPhoneDiagram(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            MiniDevicePreview(accentColor = LimeBright)

            Canvas(
                modifier = Modifier
                    .width(26.dp)
                    .height(14.dp)
            ) {
                val y = size.height * 0.5f
                drawLine(
                    color = LimeBright,
                    start = Offset(3f, y),
                    end = Offset(size.width - 3f, y),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f),
                    cap = StrokeCap.Round
                )
            }

            MiniDevicePreview(accentColor = EmeraldProgress)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DiagramPhoneLabelChip(text = "Parent\nPhone")
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Connected to",
                tint = LimeBright,
                modifier = Modifier.size(13.dp)
            )
            DiagramPhoneLabelChip(text = "Child\nPhone")
        }
    }
}

@Composable
private fun MiniDevicePreview(accentColor: Color) {
    Surface(
        color = Color(0xFF0A2A1E),
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f)),
        modifier = Modifier
            .width(42.dp)
            .height(64.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PureWhite.copy(alpha = 0.55f))
            )
            // Mini app grid dots inside phone
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniAppDot(LimeBright)
                    MiniAppDot(Color(0xFF38BDF8))
                    MiniAppDot(Color(0xFFFBBF24))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniAppDot(Color(0xFF4ADE80))
                    MiniAppDot(Color(0xFFF87171))
                    MiniAppDot(Color(0xFFA78BFA))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniAppDot(Color(0xFF60A5FA))
                    MiniAppDot(LimeAccent)
                    MiniAppDot(Color(0xFFFB923C))
                }
            }
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
    }
}

@Composable
private fun MiniAppDot(color: Color) {
    Box(
        modifier = Modifier
            .size(6.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
    )
}

@Composable
private fun DiagramPhoneLabelChip(text: String) {
    Surface(
        color = PureWhite.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, LimeBright.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold
            ),
            color = PureWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ParentalFeatureCard(
    iconBrush: Brush,
    iconContent: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = PureWhite,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, ForestGreenBorder.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        lineHeight = 18.sp
                    ),
                    color = InkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            trailing()
        }
    }
}

@Composable
private fun ArrowCircleChevron() {
    Surface(
        color = SurfaceMuted,
        shape = CircleShape,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Open",
                tint = ForestGreenDeep,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ParentalBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onParentalClick: () -> Unit,
    onInsuranceClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    Surface(
        color = walkPalette.navBarSurface,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ParentalBottomTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = false,
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_home_button")
            )
            ParentalBottomTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = false,
                onClick = onActivityClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_activity_button")
            )
            ParentalBottomTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = false,
                onClick = onRewardsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_rewards_button")
            )
            ParentalBottomTab(
                icon = Icons.Rounded.FamilyRestroom,
                label = "Parental",
                selected = true,
                onClick = onParentalClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_parental_button")
            )
            ParentalBottomTab(
                icon = Icons.Rounded.VerifiedUser,
                label = "Insurance",
                selected = false,
                onClick = onInsuranceClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_insurance_button")
            )
            ParentalBottomTab(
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
private fun ParentalBottomTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkPalette = WalkTheme.colors
    val activeInk = if (walkPalette.isDark) LimeAccent else ForestGreenDeep
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 1.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = ForestGreenDeep,
                    border = BorderStroke(1.5.dp, LimeBright),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = walkPalette.inkSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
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

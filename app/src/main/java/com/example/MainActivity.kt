package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.data.AppDestination
import com.example.data.AppStringsProvider
import com.example.data.AppThemeMode
import com.example.data.FallCrashEventType
import com.example.data.FirebaseManager
import com.example.data.GpsWalkMode
import com.example.data.SafetyLocationHelper
import com.example.data.configureAppCheck
import com.example.safety.VoiceSosGuardService
import com.example.safety.VoiceSosServiceBridge
import com.example.ui.WalkSurakshaViewModel
import com.example.ui.components.WalkSurakshaAnimatedDrawerOverlay
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminCrmScreen
import com.example.ui.screens.AutomationAndWatchScreen
import com.example.ui.screens.BirthdayCelebrationFullScreen
import com.example.ui.screens.BmiCalculatorScreen
import com.example.ui.screens.BpSugarTrackerScreen
import com.example.ui.screens.BreathingTrackerScreen
import com.example.ui.screens.ChallengeEventsScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.ClosingScreen
import com.example.ui.screens.DailyQuizScreen
import com.example.ui.screens.EmergencyContactsScreen
import com.example.ui.screens.FallCrashDetectionScreen
import com.example.ui.screens.FallDetectionCountdownDialog
import com.example.ui.screens.FamilyGroupScreen
import com.example.ui.screens.FoodDietScreen
import com.example.ui.screens.FullScreenRedEmergencyAlert
import com.example.ui.screens.HealthTipsScreen
import com.example.ui.screens.HealthTipsV2Screen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsurancePlansScreen
import com.example.ui.screens.KidsGuardChatCheckScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LiveGpsTrackerScreen
import com.example.ui.screens.MissingCheckDialog
import com.example.ui.screens.MobileOtpLoginScreen
import com.example.ui.screens.ParentalControlScreen
import com.example.ui.screens.PlayStoreBuildScreen
import com.example.ui.screens.VoiceControlScreen
import com.example.ui.screens.MedicationReminderScreen
import com.example.ui.screens.ReferEarnScreen
import com.example.ui.screens.RewardAdWatchDialog
import com.example.ui.screens.RewardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepTrackerScreen
import com.example.ui.screens.SmartWatchConnectScreen
import com.example.ui.screens.SosAlertDialog
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TsApEmergencyScreen
import com.example.ui.screens.UpgradeScreen
import com.example.ui.screens.WaterTrackerScreen
import com.example.ui.screens.WhatsAppVoiceAgentSosScreen
import com.example.data.VoiceCommandAction
import com.example.data.VoiceCommandResult
import com.example.ui.components.GlobalVoiceAssistantOverlay
import com.example.ui.theme.LocalWalkGlobalNav
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.WalkGlobalNavCallbacks
import com.example.ui.theme.WalkSurakshaScreenBox
import com.example.ui.theme.WalkSurakshaTheme
import androidx.compose.runtime.CompositionLocalProvider
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
    private val viewModel: WalkSurakshaViewModel by viewModels()

    private var volumeDownPressCount = 0
    private var lastVolumeDownTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        handleVoiceSosIntent(intent)
        setContent {
            val rootUiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDarkTheme = when (rootUiState.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            WalkSurakshaTheme(
                darkTheme = isDarkTheme,
                teluguPrimary = rootUiState.language == com.example.data.AppLanguage.TELUGU
            ) {
                WalkSurakshaApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleVoiceSosIntent(intent)
    }

    private fun handleVoiceSosIntent(intent: android.content.Intent?) {
        if (intent?.getBooleanExtra(VoiceSosGuardService.EXTRA_VOICE_SOS_TRIGGERED, false) == true) {
            val phrase = intent.getStringExtra(VoiceSosGuardService.EXTRA_VOICE_SOS_PHRASE)
                ?: "Voice SOS"
            intent.removeExtra(VoiceSosGuardService.EXTRA_VOICE_SOS_TRIGGERED)
            viewModel.triggerVoiceSosEmergency(
                matchedPhrase = phrase,
                transcript = "Hands-free emergency trigger ($phrase)"
            )
        }
    }

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (event.keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN && event.action == android.view.KeyEvent.ACTION_DOWN) {
            val now = System.currentTimeMillis()
            if (now - lastVolumeDownTime > 3500L) {
                volumeDownPressCount = 0
            }
            lastVolumeDownTime = now
            volumeDownPressCount++
            if (volumeDownPressCount >= 3) {
                volumeDownPressCount = 0
                viewModel.triggerSosAlert("Power/Volume Button 3x Press (Emergency SOS)")
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        viewModel.onPaymentSuccess(
            paymentId = razorpayPaymentId ?: paymentData?.paymentId.orEmpty(),
            methodLabel = null
        )
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        viewModel.onPaymentFailed("Payment Failed - Try Again")
    }
}

@Composable
fun WalkSurakshaApp(
    viewModel: WalkSurakshaViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.language) { AppStringsProvider.forLanguage(uiState.language) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var isDrawerOpen by remember { mutableStateOf(false) }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var pendingLocationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        FirebaseManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { viewModel.refreshAuthState() },
            onUnauthenticated = { },
            scope = scope
        )
    }

    LaunchedEffect(Unit) {
        VoiceSosServiceBridge.events.collect { event ->
            viewModel.triggerVoiceSosEmergency(
                matchedPhrase = event.matchedPhrase,
                transcript = event.transcript
            )
        }
    }

    // Real-time pedometer + triple-shake + fall detector accelerometer lifecycle binding
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onStartSensorsLifecycle()
                Lifecycle.Event.ON_PAUSE -> viewModel.onStopSensorsLifecycle()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activityRecognitionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onActivityRecognitionPermissionResult(granted)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        pendingLocationAction?.invoke()
        pendingLocationAction = null
    }

    val runWithLocationPermission: (() -> Unit) -> Unit = { action ->
        if (SafetyLocationHelper.hasLocationPermission(context)) {
            action()
        } else {
            pendingLocationAction = action
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val openDrawer: () -> Unit = {
        isDrawerOpen = true
    }

    val requestPedometerSync: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val alreadyGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
            if (alreadyGranted) {
                viewModel.onActivityRecognitionPermissionResult(true)
            } else {
                activityRecognitionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        } else {
            viewModel.onActivityRecognitionPermissionResult(true)
        }
    }

    val triggerFooterSos: () -> Unit = {
        viewModel.triggerThreeSecondSosAlert("Footer SOS Button (3s Hold)")
    }

    if (!showSplash && uiState.isMobileOtpLoggedIn) {
        // Global Safety & Celebration Overlays
        SosAlertDialog(
            sosAlertState = uiState.sosAlertState,
            contacts = uiState.emergencyContacts,
            onStopSiren = { viewModel.stopSosSirenOnly() },
            onManageContacts = {
                viewModel.dismissSosAlert()
                viewModel.navigateTo(AppDestination.EmergencyContacts)
            },
            onDismiss = { viewModel.dismissSosAlert() }
        )

        FallDetectionCountdownDialog(
            state = uiState.fallAlertState,
            onConfirmSafe = { viewModel.confirmSafeFromFall() },
            onTriggerNow = { viewModel.sendFallCrashSosNow() }
        )

        MissingCheckDialog(
            state = uiState.missingCheckState,
            onConfirmSafe = { viewModel.confirmSafeFromMissingCheck() },
            onTriggerFamilyAlert = {
                viewModel.confirmSafeFromMissingCheck()
                viewModel.triggerFullScreenEmergencyAlert("EMERGENCY! 2 Hours No Movement Alert!")
            }
        )

        FullScreenRedEmergencyAlert(
            state = uiState.fullScreenEmergencyAlert,
            onAcknowledgeAndStopSiren = { viewModel.dismissFullScreenEmergencyAlert() }
        )

        WhatsAppVoiceAgentSosScreen(
            state = uiState.whatsAppVoiceAgent,
            onFamilyComingToHelp = { viewModel.onVoiceAgentFamilyComing() },
            onCall112 = { viewModel.onVoiceAgentCall112() },
            onResendWhatsAppLocation = { viewModel.resendVoiceAgentWhatsAppLocation() },
            onReplayAiVoice = { viewModel.replayVoiceAgentTranscript() },
            onEndCallSafe = { viewModel.dismissWhatsAppVoiceAgent() }
        )

        BirthdayCelebrationFullScreen(
            state = uiState.birthdayCelebration,
            onClaimCoins = { viewModel.claimBirthdayGift() },
            onDismiss = { viewModel.dismissBirthdayCelebration() }
        )

        RewardAdWatchDialog(
            isVisible = uiState.showRewardAdDialog,
            onDismiss = { viewModel.closeRewardAdDialog() },
            onCompleted = { viewModel.completeRewardAdAndEarnCoins() }
        )
    }

    CompositionLocalProvider(
        LocalWalkGlobalNav provides WalkGlobalNavCallbacks(
            onNavigate = { dest -> viewModel.navigateTo(dest) },
            onOpenDrawer = openDrawer,
            onOpenNotifications = { viewModel.navigateTo(AppDestination.HealthTips) }
        )
    ) {
        WalkSurakshaScreenBox {
            AnimatedContent(
                targetState = when {
                    showSplash -> 0
                    uiState.isAuthLoading -> 1
                    !uiState.isMobileOtpLoggedIn -> 2
                    else -> 3
                },
                transitionSpec = {
                    (fadeIn(tween(420)) + scaleIn(initialScale = 0.96f))
                        .togetherWith(fadeOut(tween(260)))
                },
                label = "authGateTransition"
            ) { gateState ->
                if (gateState == 0) {
                    SplashScreen(
                        onGetStarted = { showSplash = false }
                    )
                } else if (gateState == 1) {
                    WalkSurakshaScreenBox {}
                } else if (gateState == 2) {
                    MobileOtpLoginScreen(
                        initialName = uiState.userName,
                        initialMobile = uiState.userMobile,
                        onLoginSuccess = { name, mobile ->
                            viewModel.completeMobileOtpLogin(name, mobile)
                        },
                        onRegisterSuccess = { name, mobile, birthdayMmDd ->
                            viewModel.completeMobileOtpRegistration(name, mobile, birthdayMmDd)
                        }
                    )
                } else {
                    WalkSurakshaAnimatedDrawerOverlay(
                        isOpen = isDrawerOpen,
                        currentDestination = uiState.activeDestination,
                        userName = uiState.signedInUserName ?: uiState.userName,
                        userMobile = uiState.userMobile,
                        isPremium = uiState.isPremiumZeroAds,
                        coins = uiState.coins,
                        strings = strings,
                        onClose = { isDrawerOpen = false },
                        onSelectDestination = { destination ->
                            isDrawerOpen = false
                            viewModel.navigateTo(destination)
                        },
                        onConfirmLogout = {
                            isDrawerOpen = false
                            VoiceSosGuardService.stop(context)
                            FirebaseManager.signOut(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = {
                                    viewModel.refreshAuthState()
                                }
                            )
                            viewModel.logoutMobileOtpSession()
                        }
                    ) {
                        WalkSurakshaScreenBox {
                            AnimatedContent(
                                targetState = uiState.activeDestination,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "screenNavigation"
                            ) { destination ->
            when (destination) {
                AppDestination.WalkAndRun -> {
                    HomeScreen(
                        uiState = uiState,
                        strings = strings,
                        onOpenDrawer = openDrawer,
                        onAddSteps = { delta -> viewModel.addWalkSteps(delta) },
                        onRequestPedometerSync = requestPedometerSync,
                        onUpdateWeeklyGoal = { goal -> viewModel.updateWeeklyStepGoal(goal) },
                        onUpdateWater = { delta -> viewModel.updateWaterGlasses(delta) },
                        onSosClick = {
                            viewModel.triggerVoiceSosEmergency(
                                matchedPhrase = "SOS Button",
                                transcript = "Home Screen Emergency SOS"
                            )
                        },
                        onShareLiveLocationClick = {
                            runWithLocationPermission {
                                viewModel.shareSafeLiveLocation()
                            }
                        },
                        onWatchRewardAdClick = { viewModel.openRewardAdDialog() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onDismissBanner = { viewModel.clearStatusMessage() }
                    )
                }

                AppDestination.LiveGpsTracker -> {
                    val primaryContactPhone = uiState.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone
                        ?: uiState.familyMembers.firstOrNull { it.phone.isNotBlank() }?.phone
                    LiveGpsTrackerScreen(
                        session = uiState.liveGpsSession,
                        strings = strings,
                        primaryContactPhone = primaryContactPhone,
                        statusBannerMessage = uiState.statusBannerMessage,
                        dailyStepsTotal = uiState.todaySteps,
                        onWebViewLocationUpdate = { lat, lng, acc ->
                            viewModel.onWebViewGeoLocationUpdate(lat, lng, acc)
                        },
                        onSelectMode = { mode -> viewModel.selectGpsWalkMode(mode) },
                        onResetRoute = { viewModel.resetGpsRoutePreview() },
                        onStartWalk = {
                            runWithLocationPermission {
                                viewModel.startLiveGpsSession(GpsWalkMode.WALK)
                            }
                        },
                        onStartRun = {
                            runWithLocationPermission {
                                viewModel.startLiveGpsSession(GpsWalkMode.RUN)
                            }
                        },
                        onPause = { viewModel.pauseLiveGpsSession() },
                        onResume = { viewModel.resumeLiveGpsSession() },
                        onSimulateStep = { viewModel.simulateGpsMovementStep() },
                        onStop = { viewModel.stopLiveGpsSession() },
                        onShareSummarySocial = { viewModel.claimGpsSummaryShareBonus() },
                        onDismissSummary = { viewModel.clearGpsSummary() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.FamilyGroup -> {
                    FamilyGroupScreen(
                        uiState = uiState,
                        strings = strings,
                        onCreateOrUpdateGroup = { code, name ->
                            viewModel.createOrUpdateFamilyGroup(code, name)
                        },
                        onAddMember = { name, phone, rel ->
                            viewModel.addFamilyMember(name, phone, rel)
                        },
                        onRemoveMember = { id -> viewModel.removeFamilyMember(id) },
                        onToggleFallDetection = { enabled -> viewModel.setFallDetectionEnabled(enabled) },
                        onTestFallDetection = { viewModel.startFallDetectionCountdown() },
                        onTestMissingDetection = { viewModel.startMissingDetectionPrompt(2) },
                        onTriggerEmergencyAlertPreview = {
                            runWithLocationPermission {
                                viewModel.triggerFullScreenEmergencyAlert("EMERGENCY! Nanna Padipoyaru!")
                            }
                        },
                        onMarkAllSafe = { viewModel.markAllFamilySafe() },
                        onPreviewBirthday = { viewModel.openBirthdayCelebrationPreview() },
                        onSaveSafeZones = { zones -> viewModel.saveFamilySafeZones(zones) },
                        onTriggerZoneAlert = { memberName, zoneName, eventType ->
                            viewModel.triggerSafeZoneAlert(memberName, zoneName, eventType)
                        },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSosClick = triggerFooterSos
                    )
                }

                AppDestination.WaterTracker -> {
                    WaterTrackerScreen(
                        uiState = uiState,
                        strings = strings,
                        onUpdateWater = { delta -> viewModel.updateWaterGlasses(delta) },
                        onAddWaterMl = { ml, note -> viewModel.addWaterIntakeMl(ml, note) },
                        onRemoveWaterLog = { id, ml -> viewModel.removeWaterIntakeLog(id, ml) },
                        onToggleWaterReminder = { enabled -> viewModel.setWaterReminderEnabled(enabled) },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.SleepTracker -> {
                    SleepTrackerScreen(
                        uiState = uiState,
                        strings = strings,
                        onLogSleep = { hrs, schedule -> viewModel.logSleep(hrs, schedule) },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.Breathing -> {
                    BreathingTrackerScreen(
                        statusBannerMessage = uiState.statusBannerMessage,
                        onSessionCompleted = { coins, calmScore ->
                            viewModel.completeBreathingSession(coins, calmScore)
                        },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.HealthTips -> {
                    HealthTipsV2Screen(
                        uiState = uiState,
                        onReadTip = { tip -> viewModel.markHealthTipRead(tip) },
                        onShareTipBonus = { tip -> viewModel.claimHealthTipShareBonus(tip) },
                        onToggleBookmark = { tipKey, tipTitle ->
                            viewModel.toggleHealthTipBookmark(tipKey, tipTitle)
                        },
                        onGenerateTodayTip = { viewModel.generateDailyAiContent() },
                        onTest6AmNotification = { viewModel.sendDailyTipNotificationPreview() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.DailyQuiz -> {
                    DailyQuizScreen(
                        quizAlreadyCompleted = uiState.quizCompletedToday,
                        onQuizCompleted = { coins -> viewModel.completeDailyQuiz(coins) },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        activeQuestion = uiState.activeDailyQuiz,
                        questions = uiState.dailyQuizQuestions,
                        completedQuestionIds = uiState.completedQuizQuestionIds,
                        onQuestionCompleted = { question ->
                            viewModel.completeDailyQuizQuestion(question)
                        },
                        onQuizAnswerLogged = { questionTitle, selectedOption, correct ->
                            viewModel.logQuizAnswer(questionTitle, selectedOption, correct)
                        }
                    )
                }

                AppDestination.Challenges -> {
                    ChallengesScreen(
                        uiState = uiState,
                        onUpdateWeeklyGoal = { goal -> viewModel.updateWeeklyStepGoal(goal) },
                        onAddSteps = { delta -> viewModel.addWalkSteps(delta) },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSosClick = triggerFooterSos
                    )
                }

                AppDestination.InsurancePlans -> {
                    InsurancePlansScreen(
                        uiState = uiState,
                        onSubmitQuoteLead = { plan, name, age, phone, city ->
                            viewModel.submitQuoteLead(plan, name, age, phone, city)
                        },
                        onResetLeadState = { viewModel.resetLeadSubmissionState() },
                        onAuthUpdated = { viewModel.refreshAuthState() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.Reward -> {
                    RewardScreen(
                        uiState = uiState,
                        strings = strings,
                        onRedeemVoucher = { voucher -> viewModel.redeemVoucher(voucher) },
                        onDismissVoucherCelebration = { viewModel.dismissRedeemedVoucherCelebration() },
                        onClaimVoucherShareBonus = { id -> viewModel.claimVoucherWhatsAppShareBonus(id) },
                        onOpenRewardAd = { viewModel.openRewardAdDialog() },
                        onNavigateRefer = { viewModel.navigateTo(AppDestination.ReferEarn) },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSosClick = triggerFooterSos,
                        onOpenMobileRechargeDialog = { viewModel.openMobileRechargeDialog() },
                        onDismissMobileRechargeDialog = { viewModel.dismissMobileRechargeDialog() },
                        onRechargeSubmit = { phone -> viewModel.submitMobileRecharge(phone) }
                    )
                }

                AppDestination.Upgrade -> {
                    UpgradeScreen(
                        isPremiumZeroAds = uiState.isPremiumZeroAds,
                        activePlanId = uiState.activePlanId,
                        freeTrialUsed = uiState.freeTrialUsed,
                        trialExpiresAtMs = uiState.trialExpiresAtMs,
                        isSignedIn = uiState.isSignedIn,
                        userName = uiState.userName,
                        userMobile = uiState.userMobile,
                        paymentUiState = uiState.paymentUiState,
                        strings = strings,
                        onSelectPlan = { plan -> viewModel.selectUpgradePlan(plan) },
                        onActivateFreeTrial = { viewModel.activateFreeTrial() },
                        onSelectPaymentMode = { mode -> viewModel.selectPaymentMode(mode) },
                        onSelectPaymentMethod = { method -> viewModel.selectPaymentMethod(method) },
                        onBeginProcessing = { method -> viewModel.beginPaymentProcessing(method) },
                        onOpenTestSandbox = { method -> viewModel.openTestSandboxPayment(method) },
                        onDismissTestSandbox = { viewModel.dismissTestSandboxPrompt() },
                        onPaymentSuccess = { paymentId, methodLabel ->
                            viewModel.onPaymentSuccess(paymentId, methodLabel)
                        },
                        onPaymentFailed = { detail -> viewModel.onPaymentFailed(detail) },
                        onDismissCelebration = { viewModel.dismissPremiumCelebration() },
                        onAuthUpdated = { viewModel.refreshAuthState() },
                        onExplorePlans = { viewModel.navigateTo(AppDestination.InsurancePlans) },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSosClick = triggerFooterSos
                    )
                }

                AppDestination.ReferEarn -> {
                    ReferEarnScreen(
                        coins = uiState.coins,
                        userName = uiState.userName,
                        familyMembers = uiState.familyMembers,
                        onOpenLeaderboard = { viewModel.navigateTo(AppDestination.Leaderboard) },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSosClick = triggerFooterSos
                    )
                }

                AppDestination.Leaderboard -> {
                    LeaderboardScreen(
                        currentUserName = uiState.userName,
                        currentUserWeeklySteps = uiState.weeklyTotalSteps,
                        coins = uiState.coins,
                        leaderboardState = uiState.leaderboard,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onSelectPeriod = { period -> viewModel.selectLeaderboardPeriod(period) },
                        onSelectFilter = { filter -> viewModel.selectLeaderboardFilter(filter) },
                        onClimbUp = { viewModel.climbLeaderboardUp() },
                        onRefreshNow = { viewModel.refreshLeaderboardNow() },
                        onCheerParticipant = { id -> viewModel.cheerLeaderboardParticipant(id) },
                        onDismissCelebration = { viewModel.dismissLeaderboardCelebration() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSosClick = triggerFooterSos
                    )
                }

                AppDestination.Account -> {
                    AccountScreen(
                        uiState = uiState,
                        onSaveUserProfile = { name, phone, bday ->
                            viewModel.saveUserProfile(name, phone, bday)
                        },
                        onLogoutMobileOtp = { viewModel.logoutMobileOtpSession() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.EmergencyContacts -> {
                    EmergencyContactsScreen(
                        contacts = uiState.emergencyContacts,
                        locationSharingDuringSos = uiState.locationSharingDuringSos,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onSaveContacts = { list -> viewModel.saveEmergencyContacts(list) },
                        onToggleLocationSharing = { enabled -> viewModel.setLocationSharingDuringSos(enabled) },
                        onSosHold3SecondsComplete = {
                            viewModel.triggerEmergencyContactsSosHold3Sec(uiState.locationSharingDuringSos)
                        },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.BmiCalculator -> {
                    BmiCalculatorScreen(
                        statusBannerMessage = uiState.statusBannerMessage,
                        bmiHistory = uiState.bmiHistory,
                        isSignedIn = uiState.isSignedIn,
                        onSaveBmiRecord = { h, w, bmi, cat, adv, gender, age, goalMin, goalMax ->
                            viewModel.saveBmiRecord(h, w, bmi, cat, adv, gender, age, goalMin, goalMax)
                        },
                        onAuthUpdated = { viewModel.refreshAuthState() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.BpSugarTracker -> {
                    BpSugarTrackerScreen(
                        coins = uiState.coins,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onSaveBpSugarRecord = { sys, dia, sug, bpStat, sugarStat -> viewModel.saveBpSugarRecord(sys, dia, sug, bpStat, sugarStat) },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.Settings -> {
                    SettingsScreen(
                        uiState = uiState,
                        strings = strings,
                        onSelectLanguage = { lang -> viewModel.setLanguage(lang) },
                        onSelectThemeMode = { mode -> viewModel.setThemeMode(mode) },
                        onSaveUserProfile = { name, phone, bday ->
                            viewModel.saveUserProfile(name, phone, bday)
                        },
                        onToggleNotifications = { enabled -> viewModel.setNotificationsEnabled(enabled) },
                        onAuthUpdated = { viewModel.refreshAuthState() },
                        onLogoutMobileOtp = { viewModel.logoutMobileOtpSession() },
                        onOpenRewardAd = { viewModel.openRewardAdDialog() },
                        onToggleZeroAdsPro = { enabled -> viewModel.activatePremiumZeroAds(enabled) },
                        onPreviewBirthday = { viewModel.openBirthdayCelebrationPreview() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.AdminCrm -> {
                    AdminCrmScreen(
                        uiState = uiState,
                        onRefreshCrm = { viewModel.refreshCrmDashboard() },
                        onApproveRedeem = { id, voucherType ->
                            viewModel.approveRedeemRequest(id, voucherType)
                        },
                        onRejectRedeem = { id -> viewModel.rejectRedeemRequest(id) },
                        onToggleLeadCallStatus = { id, markDone ->
                            viewModel.toggleLeadCallStatus(id, markDone)
                        },
                        onToggleSosStatus = { id, markResolved ->
                            viewModel.toggleSosStatus(id, markResolved)
                        },
                        onSaveRemoteControl = { cfg ->
                            viewModel.saveRemoteControlConfig(cfg)
                        },
                        onAuthUpdated = { viewModel.refreshAuthState() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.AutomationAndWatch -> {
                    AutomationAndWatchScreen(
                        uiState = uiState,
                        healthConnectPermissions = viewModel.healthConnectPermissions,
                        onGenerateDailyAiContent = { viewModel.generateDailyAiContent() },
                        onSyncSmartWatch = { viewModel.syncSmartWatch() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.PlayStoreBuild -> {
                    PlayStoreBuildScreen(
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.VoiceControl -> {
                    VoiceControlScreen(
                        uiState = uiState,
                        strings = strings,
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSendPrompt = { query -> viewModel.sendGeminiAgentMessage(query) },
                        onExecuteAction = { action -> viewModel.executeAiAgentAction(action) },
                        onToggleVoiceOutput = { viewModel.toggleAiAgentVoiceOutput() },
                        onSpeakMessage = { text -> viewModel.speakAiAgentMessage(text) },
                        onClearChat = { viewModel.clearAiAgentConversation() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onSosClick = triggerFooterSos,
                        onSetFeedback = { msgId, vote -> viewModel.setAiMessageFeedback(msgId, vote) },
                        onVoiceCommand = { result ->
                            when (val act = result.action) {
                                is VoiceCommandAction.Navigate -> viewModel.navigateTo(act.destination)
                                is VoiceCommandAction.StartWalkGps -> {
                                    viewModel.navigateTo(AppDestination.LiveGpsTracker)
                                    runWithLocationPermission {
                                        viewModel.startLiveGpsSession(GpsWalkMode.WALK)
                                    }
                                }
                                is VoiceCommandAction.PauseWalkGps -> viewModel.pauseLiveGpsSession()
                                is VoiceCommandAction.ResumeWalkGps -> viewModel.resumeLiveGpsSession()
                                is VoiceCommandAction.StopWalkGps -> viewModel.stopLiveGpsSession()
                                is VoiceCommandAction.LogWater -> viewModel.updateWaterGlasses(act.glasses)
                                is VoiceCommandAction.AddSteps -> viewModel.addWalkSteps(act.steps)
                                is VoiceCommandAction.TriggerSos -> viewModel.triggerThreeSecondSosAlert("Voice Assistant SOS")
                                is VoiceCommandAction.ShareLiveLocation -> runWithLocationPermission {
                                    viewModel.shareSafeLiveLocation()
                                }
                                is VoiceCommandAction.ReadDailyStatus -> { /* Spoken feedback already played */ }
                                is VoiceCommandAction.SwitchLanguage -> viewModel.setLanguage(act.language)
                                is VoiceCommandAction.GoBackHome -> viewModel.navigateHome()
                                is VoiceCommandAction.AskGeminiAi -> viewModel.sendGeminiAgentMessage(act.prompt)
                            }
                        }
                    )
                }

                AppDestination.MedicationReminder -> {
                    MedicationReminderScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.TsApEmergencyDirectory -> {
                    TsApEmergencyScreen(
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.ParentalControl -> {
                    ParentalControlScreen(
                        uiState = uiState,
                        onUpdatePolicy = { policy, silent ->
                            viewModel.updateParentalPolicy(policy, silent)
                        },
                        onRefreshUsage = { viewModel.refreshDeviceUsageInspection() },
                        onAuthUpdated = { viewModel.refreshAuthState() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onSosClick = triggerFooterSos
                    )
                }

                AppDestination.Closing -> {
                    ClosingScreen(
                        onBack = { viewModel.navigateHome() },
                        onContinueHome = { viewModel.navigateHome() }
                    )
                }

                AppDestination.SmartWatchConnect -> {
                    SmartWatchConnectScreen(
                        watchState = uiState.smartWatchConnect,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onToggleBluetooth = { enabled -> viewModel.toggleSmartWatchBluetooth(enabled) },
                        onSearchDevices = { viewModel.scanNearbySmartWatches() },
                        onConnectDevice = { dev -> viewModel.connectSmartWatch(dev) },
                        onDisconnectDevice = { viewModel.disconnectSmartWatch() },
                        onReconnectDevice = { viewModel.reconnectSelectedSmartWatch() },
                        onToggleAutoSync = { enabled -> viewModel.toggleWatchAutoSync(enabled) },
                        onToggleSleepTracking = { enabled -> viewModel.toggleWatchSleepTracking(enabled) },
                        onSyncNow = { viewModel.syncSmartWatch() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) },
                        onBack = { viewModel.navigateHome() }
                    )
                }

                AppDestination.FoodDiet -> {
                    FoodDietScreen(
                        foodDietState = uiState.foodDiet,
                        waterGlasses = uiState.waterGlasses,
                        waterGoal = uiState.waterGoal,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onToggleMealLogged = { mealId -> viewModel.toggleDietMealLogged(mealId) },
                        onAddIndianFood = { food, slot, servings ->
                            viewModel.addIndianFoodToDiet(food, slot, servings)
                        },
                        onRemoveCustomFood = { id -> viewModel.removeCustomDietFood(id) },
                        onUpdateMealPlan = { mealId, summary, kcal, protein ->
                            viewModel.updateDietMealPlan(mealId, summary, kcal, protein)
                        },
                        onAddWaterGlass = { viewModel.addWaterGlassFromFoodDiet() },
                        onCycleHealthyTip = { viewModel.cycleDietHealthyTip() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onOpenDrawer = openDrawer,
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.KidsGuardChatCheck -> {
                    KidsGuardChatCheckScreen(
                        state = uiState.kidsGuardChatCheck,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onSelectFilter = { filter -> viewModel.selectKidsGuardChatFilter(filter) },
                        onSelectSmsSubFilter = { subFilter -> viewModel.selectKidsGuardSmsSubFilter(subFilter) },
                        onOpenAlertDetails = { alertId -> viewModel.openKidsGuardAlertDetails(alertId) },
                        onPerformAction = { alertId, action ->
                            viewModel.performKidsGuardAlertAction(alertId, action)
                        },
                        onToggleAutoProtection = { enabled ->
                            viewModel.toggleKidsGuardAutoProtection(enabled)
                        },
                        onRunOnDeviceScan = { viewModel.runOnDeviceSafetyCheckScan() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onBack = { viewModel.navigateTo(AppDestination.ParentalControl) },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.FallCrashDetection -> {
                    FallCrashDetectionScreen(
                        state = uiState.fallCrashDetection,
                        fallAlertState = uiState.fallAlertState,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onToggleProtection = { enabled ->
                            viewModel.toggleFallCrashProtectionActive(enabled)
                        },
                        onToggleFallDetection = { enabled ->
                            viewModel.toggleFallDetectionSubSwitch(enabled)
                        },
                        onToggleCrashDetection = { enabled ->
                            viewModel.toggleCrashDetectionSubSwitch(enabled)
                        },
                        onSelectSensitivity = { level ->
                            viewModel.selectFallCrashSensitivity(level)
                        },
                        onRefreshLocation = {
                            runWithLocationPermission {
                                viewModel.refreshFallCrashLiveLocation()
                            }
                        },
                        onAddContact = { name, relation, phone, isPrimary ->
                            viewModel.addFallCrashEmergencyContact(name, relation, phone, isPrimary)
                        },
                        onTestFallDetection = {
                            viewModel.startFallOrCrashCountdown(FallCrashEventType.FALL)
                        },
                        onTestCrashDetection = {
                            viewModel.startFallOrCrashCountdown(FallCrashEventType.CRASH)
                        },
                        onHoldSos3Sec = { viewModel.sendFallCrashSosNow() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }

                AppDestination.ChallengeEvents -> {
                    ChallengeEventsScreen(
                        state = uiState.challengeEvents,
                        statusBannerMessage = uiState.statusBannerMessage,
                        onSelectFilter = { filter -> viewModel.selectChallengeEventFilter(filter) },
                        onToggleSeeAll = { viewModel.toggleChallengeSeeAllExpanded() },
                        onJoinEvent = { eventId -> viewModel.joinChallengeEvent(eventId) },
                        onStartEventDayLiveTracking = { evt ->
                            runWithLocationPermission {
                                viewModel.startChallengeEventDayLiveTracking(evt)
                            }
                        },
                        onInviteFriends = { viewModel.recordChallengeInviteSent() },
                        onDismissBanner = { viewModel.clearStatusMessage() },
                        onBack = { viewModel.navigateHome() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }
            }
                        }
                        GlobalVoiceAssistantOverlay(
                            visible = uiState.activeDestination != AppDestination.VoiceControl &&
                                uiState.activeDestination != AppDestination.Closing,
                            todaySteps = uiState.todaySteps,
                            stepGoal = uiState.stepGoal,
                            waterGlasses = uiState.waterGlasses,
                            waterGoal = uiState.waterGoal,
                            coins = uiState.coins,
                            onSpeak = { text -> viewModel.speakAiAgentMessage(text) },
                            onOpenFullAiScreen = { viewModel.navigateTo(AppDestination.VoiceControl) },
                            onExecuteCommand = { result: VoiceCommandResult ->
                                when (val act = result.action) {
                                    is VoiceCommandAction.Navigate -> viewModel.navigateTo(act.destination)
                                    is VoiceCommandAction.StartWalkGps -> {
                                        viewModel.navigateTo(AppDestination.LiveGpsTracker)
                                        runWithLocationPermission {
                                            viewModel.startLiveGpsSession(GpsWalkMode.WALK)
                                        }
                                    }
                                    is VoiceCommandAction.PauseWalkGps -> viewModel.pauseLiveGpsSession()
                                    is VoiceCommandAction.ResumeWalkGps -> viewModel.resumeLiveGpsSession()
                                    is VoiceCommandAction.StopWalkGps -> viewModel.stopLiveGpsSession()
                                    is VoiceCommandAction.LogWater -> viewModel.updateWaterGlasses(act.glasses)
                                    is VoiceCommandAction.AddSteps -> viewModel.addWalkSteps(act.steps)
                                    is VoiceCommandAction.TriggerSos -> viewModel.triggerThreeSecondSosAlert("Voice Assistant SOS")
                                    is VoiceCommandAction.ShareLiveLocation -> runWithLocationPermission {
                                        viewModel.shareSafeLiveLocation()
                                    }
                                    is VoiceCommandAction.ReadDailyStatus -> { /* Spoken aloud already */ }
                                    is VoiceCommandAction.SwitchLanguage -> viewModel.setLanguage(act.language)
                                    is VoiceCommandAction.GoBackHome -> viewModel.navigateHome()
                                    is VoiceCommandAction.AskGeminiAi -> {
                                        viewModel.navigateTo(AppDestination.VoiceControl)
                                        viewModel.sendGeminiAgentMessage(act.prompt)
                                    }
                                }
                            },
                            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomEnd)
                        )
                        if (uiState.remoteControlConfig.maintenanceMode && !uiState.isAdminUser) {
                            androidx.compose.material3.Surface(
                                color = androidx.compose.ui.graphics.Color(0xFF062E2B),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                androidx.compose.foundation.layout.Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(28.dp),
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                                ) {
                                    androidx.compose.material3.Text(
                                        text = "WalkSuraksha Maintenance",
                                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                                        ),
                                        color = androidx.compose.ui.graphics.Color(0xFFA8E063)
                                    )
                                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(10.dp))
                                    androidx.compose.material3.Text(
                                        text = uiState.remoteControlConfig.announcementBody.ifBlank {
                                            "App is temporarily paused from the Web Control Panel for updates. Please check back shortly!"
                                        },
                                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                        color = androidx.compose.ui.graphics.Color.White,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}


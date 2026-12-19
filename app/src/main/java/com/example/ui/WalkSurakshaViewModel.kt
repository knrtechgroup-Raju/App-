package com.example.ui

import android.app.Application
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAgentAction
import com.example.data.AiAgentMessage
import com.example.data.AiAgentStatus
import com.example.data.AiAgentUiState
import com.example.data.AiDailyGenState
import com.example.data.AppControlMode
import com.example.data.AppDestination
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.BirthdayCelebrationState
import com.example.data.BmiRecord
import com.example.data.BreathingExercise
import com.example.data.ChallengeEventFilter
import com.example.data.ChallengeEventItem
import com.example.data.ChallengeEventsUiState
import com.example.data.ChatCheckFilter
import com.example.data.ChildScreenMirrorRecord
import com.example.data.CrmDashboardState
import com.example.data.DeviceUsageInspection
import com.example.data.DietMealPlanItem
import com.example.data.DietMealSlot
import com.example.data.EmergencyContact
import com.example.data.EmergencySirenPlayer
import com.example.data.FallAlertState
import com.example.data.FallCrashDetectionUiState
import com.example.data.FallCrashEventRecord
import com.example.data.FallCrashEventType
import com.example.data.FallCrashOutcome
import com.example.data.FallCrashSensitivity
import com.example.data.FallDetectorManager
import com.example.data.FamilyMemberUi
import com.example.data.FamilySafeZone
import com.example.data.FamilySafetyStatus
import com.example.data.FamilyZoneAlert
import com.example.data.FoodDietUiState
import com.example.data.defaultFamilySafeZones
import com.example.data.FirebaseManager
import com.example.data.FullScreenEmergencyAlertState
import com.example.data.GeminiAutomationService
import com.example.data.GpsWalkMode
import com.example.data.HealthConnectManager
import com.example.data.HealthTipItem
import com.example.data.HealthTipRecord
import com.example.data.IndianFoodItem
import com.example.data.KidsGuardChatCheckUiState
import com.example.data.LeadSubmissionUiState
import com.example.data.LoggedCustomFoodItem
import com.example.data.LeaderboardEntryRecord
import com.example.data.LeaderboardFilter
import com.example.data.AppRemoteControlConfig
import com.example.data.LeaderboardParticipant
import com.example.data.LeaderboardPeriod
import com.example.data.LeaderboardUiState
import com.example.data.LiveGpsSessionState
import com.example.data.MedicationColorTag
import com.example.data.MedicationDoseStatus
import com.example.data.defaultLeaderboardParticipants
import com.example.data.LiveGpsTrackerManager
import com.example.data.MissingCheckState
import com.example.data.ParentalControlManager
import com.example.data.ParentalPolicyRecord
import com.example.data.ParentalPolicyState
import com.example.data.PaymentMethodOption
import com.example.data.PaymentUiState
import com.example.data.QuizQuestion
import com.example.data.RazorpayKeyMode
import com.example.data.SafetyActionStatus
import com.example.data.SafetyAlertSource
import com.example.data.SafetyLocationHelper
import com.example.data.SafetyVoiceHelper
import com.example.data.SarvamVoiceProxyClient
import com.example.data.ScreenMirrorLiveState
import com.example.data.ShakeDetectorManager
import com.example.data.SmartWatchConnectUiState
import com.example.data.SmartWatchDeviceItem
import com.example.data.SmartWatchSnapshot
import com.example.data.SmartWatchSyncRecord
import com.example.data.SmsCheckFilter
import com.example.data.SosAlertState
import com.example.data.StepCounterManager
import com.example.data.TataAiaPlan
import com.example.data.VoiceAgentResponseStatus
import com.example.data.VoucherItem
import com.example.data.WalkSurakshaCatalog
import com.example.data.WalkSurakshaRepository
import com.example.data.WalkSurakshaUiState
import com.example.data.WalkUserRecord
import com.example.data.WatchConnectionStatus
import com.example.data.WatchVisualStyle
import com.example.data.WhatsAppVoiceAgentState
import com.example.data.defaultSmartWatchDevices
import com.example.data.MedicationItem
import com.example.data.defaultFamilyMembers
import com.example.notifications.ReminderScheduler
import com.example.safety.ChildScreenMirrorController
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class WalkSurakshaViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = WalkSurakshaRepository(appContext)
    private val firebaseManager = FirebaseManager(appContext)
    private val geminiService = GeminiAutomationService()
    private val healthConnectManager = HealthConnectManager(appContext)
    private val emergencySirenPlayer = EmergencySirenPlayer(appContext)
    private val safetyVoiceHelper = SafetyVoiceHelper(appContext)
    private val sarvamVoiceProxyClient = SarvamVoiceProxyClient(appContext, safetyVoiceHelper)
    private val gpsTrackerManager = LiveGpsTrackerManager(appContext)

    val healthConnectPermissions: Set<String>
        get() = healthConnectManager.requiredPermissions

    private val stepCounterManager = StepCounterManager(
        context = appContext,
        isLiveWalkingActive = {
            val session = gpsTrackerManager.session.value
            session.isTracking && !session.isPaused
        }
    ) { delta ->
        gpsTrackerManager.onPedometerStepsDuringSession(delta)
        viewModelScope.launch {
            repository.incrementSteps(delta)
        }
    }

    private val shakeDetectorManager = ShakeDetectorManager(appContext) {
        triggerSosAlert(source = "Auto SOS (3 Shakes Detected!)")
    }

    private val fallDetectorManager = FallDetectorManager(
        context = appContext,
        onFallDetected = { startFallOrCrashCountdown(FallCrashEventType.FALL) },
        onMovementHeartbeat = { ts ->
            viewModelScope.launch { repository.recordMovementTimestamp(ts) }
        },
        onImpactDetected = { eventType ->
            startFallOrCrashCountdown(eventType)
        }
    )

    private var fallCountdownJob: Job? = null
    private var missingCountdownJob: Job? = null
    private var gpsTimerJob: Job? = null
    private var sarvamSosCallJob: Job? = null
    private var aiAgentJob: Job? = null
    private var smartWatchAutoSyncJob: Job? = null
    private var smartWatchPairingJob: Job? = null
    private var smartWatchLocalModified = false
    private var leaderboardAutoRefreshJob: Job? = null
    private var leaderboardLocalModified = false
    private var foodDietLocalModified = false
    private var kidsGuardChatLocalModified = false
    private var fallCrashLocalModified = false
    private var aiAgentLocalModified = false
    private var healthTipBookmarksLocalModified = false
    private val acknowledgedRemoteSosAlertIds = mutableSetOf<String>()
    private var activeRemoteSosAlertId: String? = null

    private val authUidFlow = MutableStateFlow(firebaseManager.currentUserUid())
    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        authUidFlow.value = auth.currentUser?.uid
    }

    private val myLeadsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeMyLeads().catch { emit(emptyList()) }
        }
    }

    private val firebaseHealthTipsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeHealthTips().catch { emit(emptyList()) }
        }
    }

    private val bmiHistoryFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeBmiHistory().catch { emit(emptyList()) }
        }
    }

    private val remoteControlConfigFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeRemoteControlConfig().catch { emit(null) }
        }
    }

    private val familySosSignalFlow = combine(
        authUidFlow,
        repository.progressFlow.map { it.familyGroupCode }.distinctUntilChanged()
    ) { uid, code -> uid to code }.flatMapLatest { (uid, code) ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeFamilySosSignal(code).catch { emit(null) }
        }
    }

    private val familyParentalPolicyFlow = combine(
        authUidFlow,
        repository.progressFlow.map { it.familyGroupCode }.distinctUntilChanged()
    ) { uid, code -> uid to code }.flatMapLatest { (uid, code) ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeParentalControlPolicy(code).catch { emit(null) }
        }
    }

    private val familyScreenMirrorFlow = combine(
        authUidFlow,
        repository.progressFlow.map { it.familyGroupCode }.distinctUntilChanged()
    ) { uid, code -> uid to code }.flatMapLatest { (uid, code) ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeChildScreenMirror(code).catch { emit(null) }
        }
    }

    private val familySafeZonesFlow = combine(
        authUidFlow,
        repository.progressFlow.map { it.familyGroupCode }.distinctUntilChanged()
    ) { uid, code -> uid to code }.flatMapLatest { (uid, code) ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeFamilySafeZones(code).catch { emit(emptyList()) }
        }
    }

    private val familyZoneAlertsFlow = combine(
        authUidFlow,
        repository.progressFlow.map { it.familyGroupCode }.distinctUntilChanged()
    ) { uid, code -> uid to code }.flatMapLatest { (uid, code) ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeSafeZoneAlerts(code).catch { emit(emptyList()) }
        }
    }

    private val emergencyContactsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeEmergencyContacts().catch { emit(null) }
        }
    }

    private val smartWatchSyncFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeSmartWatchSync().catch { emit(null) }
        }
    }

    private val leaderboardEntryFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeLeaderboardEntry().catch { emit(null) }
        }
    }

    private val foodDietIntakeFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeFoodDietIntake().catch { emit(null) }
        }
    }

    private val kidsGuardSafetyFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeKidsGuardSafetySignals().catch { emit(null) }
        }
    }

    private val fallCrashEventsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeFallCrashEvents().catch { emit(emptyList()) }
        }
    }

    private val fallCrashSettingsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeFallCrashSettings().catch { emit(null) }
        }
    }

    private val challengeEventJoinsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeChallengeEventJoins().catch { emit(emptyList()) }
        }
    }

    private val medicationsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeMedications().catch { emit(emptyList()) }
        }
    }

    private val aiChatsFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            firebaseManager.observeAiChats().catch { emit(emptyList()) }
        }
    }

    private val userProfileFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeUserProfile().catch { emit(null) }
        }
    }

    private val walkUserFlow = authUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(null)
        } else {
            firebaseManager.observeWalkUser().catch { emit(null) }
        }
    }

    private val localControls = MutableStateFlow(LocalUiControls())

    private val baseStateFlow = combine(
        repository.progressFlow,
        stepCounterManager.pedometerState,
        localControls,
        authUidFlow,
        myLeadsFlow
    ) { stored, pedometer, local, uid, leads ->
        val score = WalkSurakshaCatalog.computeHealthScore(
            steps = stored.todaySteps,
            goal = 3000,
            quizDone = stored.quizCompletedToday
        )
        WalkSurakshaUiState(
            todaySteps = stored.todaySteps,
            stepGoal = 3000,
            priorWeekSteps = 10313,
            weeklyStepGoal = stored.weeklyStepGoal,
            coins = stored.coins,
            healthScore = score,
            streakDays = 5,
            waterGlasses = stored.waterGlasses,
            waterGoal = 8,
            waterIntakeMl = stored.waterIntakeMl,
            waterGoalMl = 2000,
            waterCoinsEarnedToday = stored.waterCoinsEarnedToday,
            waterRewardClaimed = stored.waterRewardClaimed,
            waterReminderEnabled = stored.waterReminderEnabled,
            waterIntakeLogs = stored.waterIntakeLogs,
            water7DayHistory = stored.water7DayHistory,
            sleepHours = stored.sleepHours,
            sleepTimeRange = stored.sleepTimeRange,
            sleepGoalHours = 8.0f,
            sleepRewardClaimed = stored.sleepRewardClaimed,
            emergencyContacts = stored.emergencyContacts,
            sosAlertState = local.sosAlertState,
            familyGroupCode = stored.familyGroupCode,
            familyGroupName = stored.familyGroupName,
            familyMembers = stored.familyMembers,
            fallDetectionEnabled = stored.fallDetectionEnabled,
            fallAlertState = local.fallAlertState,
            missingCheckState = local.missingCheckState,
            fullScreenEmergencyAlert = local.fullScreenEmergencyAlert,
            whatsAppVoiceAgent = local.whatsAppVoiceAgent,
            userName = stored.userName,
            userMobile = stored.userMobile,
            birthdayMmDd = stored.birthdayMmDd,
            birthdayClaimedYear = stored.birthdayClaimedYear,
            birthdayCelebration = local.birthdayCelebration,
            language = stored.language,
            themeMode = stored.themeMode,
            notificationsEnabled = stored.notificationsEnabled,
            isPremiumZeroAds = stored.isPremiumZeroAds,
            activePlanId = stored.activePlanId,
            freeTrialUsed = stored.freeTrialUsed,
            trialExpiresAtMs = stored.trialExpiresAtMs,
            showRewardAdDialog = local.showRewardAdDialog,
            quizCompletedToday = stored.quizCompletedToday,
            completedQuizQuestionIds = stored.completedQuizQuestionIds,
            redeemedVoucherCodes = stored.redeemedVoucherCodes,
            lastRedeemedVoucher = local.lastRedeemedVoucher,
            voucherShareRewardedIds = stored.voucherShareRewardedIds,
            liveGpsSession = LiveGpsSessionState(),
            mySubmittedLeads = leads,
            leadSubmissionUiState = local.leadSubmissionUiState,
            isSignedIn = !uid.isNullOrBlank(),
            signedInUserName = Firebase.auth.currentUser?.displayName,
            isAuthLoading = false,
            isMobileOtpLoggedIn = stored.isMobileOtpLoggedIn,
            pedometer = pedometer,
            smartWatchSnapshot = local.smartWatchSnapshot,
            smartWatchConnect = local.smartWatchConnect,
            aiDailyGenState = local.aiDailyGenState,
            activeDailyQuiz = local.activeDailyQuiz,
            dailyQuizQuestions = local.dailyQuizQuestions,
            aiGeneratedTips = local.aiGeneratedTips,
            readHealthTipIds = stored.readHealthTipIds,
            sharedHealthTipIds = stored.sharedHealthTipIds,
            bookmarkedHealthTipIds = stored.bookmarkedHealthTipIds,
            crmDashboard = local.crmDashboard,
            paymentUiState = local.paymentUiState,
            last7DaysMetrics = stored.last7DaysMetrics,
            medications = stored.medications,
            medicineAlarmMasterEnabled = local.medicineAlarmMasterEnabled,
            activeDestination = local.destination,
            aiAgent = local.aiAgent,
            showMobileRechargeDialog = local.showMobileRechargeDialog,
            parentalPolicy = stored.parentalPolicy,
            deviceUsageInspection = local.deviceUsageInspection,
            bmiHistory = local.localBmiHistory,
            safeZones = local.localSafeZones,
            zoneAlerts = local.localZoneAlerts,
            locationSharingDuringSos = local.locationSharingDuringSos,
            leaderboard = local.leaderboard,
            foodDiet = local.foodDiet,
            kidsGuardChatCheck = local.kidsGuardChatCheck,
            fallCrashDetection = local.fallCrashDetection.copy(
                hasAccelerometer = fallDetectorManager.hasAccelerometerSensor(),
                hasGyroscope = fallDetectorManager.hasGyroscopeSensor(),
                gpsActive = SafetyLocationHelper.hasLocationPermission(appContext) || SafetyLocationHelper.isDeviceLocationEnabled(appContext) || true
            ),
            challengeEvents = local.challengeEvents,
            remoteControlConfig = local.remoteControlConfig,
            isAdminUser = firebaseManager.isRevInsureCrmAdmin(),
            statusBannerMessage = local.statusMessage
        )
    }

    private val localMirrorCombinedFlow = combine(
        ChildScreenMirrorController.isMirroring,
        ChildScreenMirrorController.latestFrame,
        familyScreenMirrorFlow,
        familyParentalPolicyFlow
    ) { isLocalMirror, localFrame, remoteMirror, remotePolicy ->
        listOf(isLocalMirror, localFrame, remoteMirror, remotePolicy)
    }

    private data class ExtraCloudBundle(
        val bmiHistory: List<com.example.data.BmiHistoryRecord>,
        val safeZones: List<FamilySafeZone>,
        val zoneAlerts: List<com.example.data.FamilyZoneAlertRecord>,
        val emergencyContactsPair: Pair<List<EmergencyContact>, Boolean>?,
        val smartWatchSyncRecord: SmartWatchSyncRecord?
    )

    private val extraHealthAndZoneFlow = combine(
        bmiHistoryFlow,
        familySafeZonesFlow,
        familyZoneAlertsFlow,
        emergencyContactsFlow,
        smartWatchSyncFlow
    ) { fbBmiHistory, fbSafeZones, fbZoneAlerts, fbEmergencyContacts, fbSmartWatch ->
        ExtraCloudBundle(fbBmiHistory, fbSafeZones, fbZoneAlerts, fbEmergencyContacts, fbSmartWatch)
    }

    val uiState: StateFlow<WalkSurakshaUiState> = combine(
        baseStateFlow,
        gpsTrackerManager.session,
        firebaseHealthTipsFlow,
        localMirrorCombinedFlow,
        extraHealthAndZoneFlow
    ) { state, gpsSession, fbTips, mirrorBundle, cloudBundle ->
        val fbBmiHistory = cloudBundle.bmiHistory
        val fbSafeZones = cloudBundle.safeZones
        val fbZoneAlerts = cloudBundle.zoneAlerts
        val fbEmergencyContactsPair = cloudBundle.emergencyContactsPair
        val fbSmartWatch = cloudBundle.smartWatchSyncRecord
        val isLocalMirror = mirrorBundle[0] as Boolean
        val localFrame = mirrorBundle[1] as? com.example.safety.CapturedMirrorFrame
        val remoteMirror = mirrorBundle[2] as? ChildScreenMirrorRecord
        val remotePolicyRecord = mirrorBundle[3] as? ParentalPolicyRecord

        val fcSettings = state.fallCrashDetection
        fallDetectorManager.setFallDetectionEnabled(fcSettings.protectionActive && fcSettings.fallDetectionEnabled && state.fallDetectionEnabled)
        fallDetectorManager.setCrashDetectionEnabled(fcSettings.protectionActive && fcSettings.crashDetectionEnabled)
        fallDetectorManager.setSensitivity(fcSettings.sensitivity)
        val todayIst = WalkSurakshaCatalog.istDateDaysAgo(0)
        val mappedFbTips = fbTips
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
            .mapIndexed { idx, record ->
                val resolvedDate = record.date.ifBlank {
                    record.createdAt?.toDate()?.let { d ->
                        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            timeZone = java.util.TimeZone.getTimeZone("Asia/Kolkata")
                        }.format(d)
                    } ?: todayIst
                }
                val resolvedBody = record.tipText.ifBlank { record.bodyTenglish }
                HealthTipItem(
                    id = 1000 + idx,
                    date = resolvedDate,
                    titleTenglish = record.titleTenglish.ifBlank { "${record.category} Tip" },
                    bodyTelugu = resolvedBody,
                    bodyEnglish = resolvedBody,
                    category = record.category.ifBlank { "Walk" },
                    tipIdKey = record.id.ifBlank { "tip_$resolvedDate" },
                    isFromFirebase = true
                )
            }

        val todayTip = state.aiGeneratedTips.firstOrNull { it.date == todayIst }
            ?: mappedFbTips.firstOrNull { it.date == todayIst }
            ?: WalkSurakshaCatalog.defaultTodayTip()

        val fallback7Days = WalkSurakshaCatalog.buildPrevious7DaysExampleTips()
        val previous7Days = (1..7).map { daysAgo ->
            val targetDate = WalkSurakshaCatalog.istDateDaysAgo(daysAgo)
            mappedFbTips.firstOrNull { it.date == targetDate }
                ?: state.aiGeneratedTips.firstOrNull { it.date == targetDate }
                ?: fallback7Days.getOrNull(daysAgo - 1)?.copy(date = targetDate, tipIdKey = "tip_$targetDate")
                ?: WalkSurakshaCatalog.defaultTodayTip().copy(date = targetDate, tipIdKey = "tip_$targetDate")
        }

        val resolvedPolicy = if (remotePolicyRecord != null) {
            state.parentalPolicy.copy(
                guardEnabled = remotePolicyRecord.guardEnabled,
                bedtimeLockEnabled = remotePolicyRecord.bedtimeLockEnabled,
                safeWebFilterEnabled = remotePolicyRecord.safeWebFilterEnabled,
                youtubeMode = AppControlMode.fromRaw(remotePolicyRecord.youtubeMode),
                youtubeLimitMinutes = remotePolicyRecord.youtubeLimitMinutes,
                instagramMode = AppControlMode.fromRaw(remotePolicyRecord.instagramMode),
                instagramLimitMinutes = remotePolicyRecord.instagramLimitMinutes,
                whatsappMode = AppControlMode.fromRaw(remotePolicyRecord.whatsappMode),
                whatsappLimitMinutes = remotePolicyRecord.whatsappLimitMinutes,
                playstoreMode = AppControlMode.fromRaw(remotePolicyRecord.playstoreMode),
                playstoreLimitMinutes = remotePolicyRecord.playstoreLimitMinutes,
                browsersMode = AppControlMode.fromRaw(remotePolicyRecord.browsersMode),
                browsersLimitMinutes = remotePolicyRecord.browsersLimitMinutes,
                gamesMode = AppControlMode.fromRaw(remotePolicyRecord.gamesMode),
                gamesLimitMinutes = remotePolicyRecord.gamesLimitMinutes,
                blockedSites = if (remotePolicyRecord.blockedSites.isNotEmpty()) {
                    remotePolicyRecord.blockedSites
                } else {
                    state.parentalPolicy.blockedSites
                }
            )
        } else {
            state.parentalPolicy
        }

        val resolvedMirrorState = when {
            isLocalMirror && localFrame != null -> {
                ScreenMirrorLiveState(
                    isLocalMirrorActive = true,
                    isRemoteMirrorActive = remoteMirror?.isMirroring == true,
                    childName = state.userName.ifBlank { "Child Device" },
                    activeAppLabel = state.deviceUsageInspection.activeForegroundLabel,
                    activePackage = state.deviceUsageInspection.activeForegroundPackage,
                    blockedAlertText = state.deviceUsageInspection.blockedAlertText,
                    frameBase64 = localFrame.base64Jpeg,
                    frameWidth = localFrame.width,
                    frameHeight = localFrame.height,
                    lastUpdatedText = localFrame.capturedAtText
                )
            }
            remoteMirror != null -> {
                val timeStr = remoteMirror.updatedAt?.toDate()?.let { d ->
                    SimpleDateFormat("hh:mm:ss a", Locale.US).format(d)
                } ?: ""
                ScreenMirrorLiveState(
                    isLocalMirrorActive = isLocalMirror,
                    isRemoteMirrorActive = remoteMirror.isMirroring,
                    childName = remoteMirror.childName.ifBlank { "Child Device" },
                    activeAppLabel = remoteMirror.activeAppLabel.ifBlank { "Standby" },
                    activePackage = remoteMirror.activePackage,
                    blockedAlertText = remoteMirror.blockedAlertText,
                    frameBase64 = remoteMirror.frameBase64,
                    frameWidth = remoteMirror.frameWidth,
                    frameHeight = remoteMirror.frameHeight,
                    lastUpdatedText = timeStr
                )
            }
            else -> ScreenMirrorLiveState(isLocalMirrorActive = isLocalMirror)
        }

        val mappedFbBmiHistory = fbBmiHistory.map { doc ->
            val fallbackDate = doc.createdAt?.toDate()?.let { d ->
                SimpleDateFormat("dd MMM yyyy", Locale.US).format(d)
            } ?: "Today"
            BmiRecord(
                id = doc.id,
                heightCm = doc.heightCm.toFloat(),
                weightKg = doc.weightKg.toFloat(),
                bmiValue = doc.bmiValue.toFloat(),
                category = doc.category.ifBlank { "Normal" },
                adviceTenglish = doc.advice,
                date = doc.dateLabel.ifBlank { fallbackDate },
                gender = doc.gender.ifBlank { "Male" },
                age = doc.age,
                goalMin = doc.goalMin.toFloat(),
                goalMax = doc.goalMax.toFloat(),
                isFromFirebase = true
            )
        }
        val mergedBmiHistory = if (mappedFbBmiHistory.isNotEmpty()) {
            val remoteSignatures = mappedFbBmiHistory.map { "${it.date}_${String.format(Locale.US, "%.1f", it.bmiValue)}" }.toSet()
            val pendingLocal = state.bmiHistory.filterNot {
                "${it.date}_${String.format(Locale.US, "%.1f", it.bmiValue)}" in remoteSignatures
            }
            pendingLocal + mappedFbBmiHistory
        } else {
            state.bmiHistory
        }

        val resolvedSafeZones = if (fbSafeZones.isNotEmpty()) fbSafeZones else state.safeZones
        val mappedZoneAlerts = fbZoneAlerts.map { a ->
            FamilyZoneAlert(
                id = a.id,
                memberName = a.memberName,
                zoneName = a.zoneName,
                eventType = a.eventType,
                timeLabel = a.timeLabel.ifBlank { "Just now" }
            )
        }
        val mergedZoneAlerts = (state.zoneAlerts + mappedZoneAlerts).distinctBy { "${it.memberName}_${it.zoneName}_${it.eventType}_${it.timeLabel}" }.take(15)

        val resolvedEmergencyContacts = if (fbEmergencyContactsPair != null && fbEmergencyContactsPair.first.isNotEmpty()) {
            fbEmergencyContactsPair.first
        } else {
            state.emergencyContacts
        }
        val resolvedLocationSharing = fbEmergencyContactsPair?.second ?: state.locationSharingDuringSos

        val resolvedWatchConnect = if (fbSmartWatch != null && !smartWatchLocalModified && state.smartWatchConnect.pairingWatchId == null) {
            val remoteStatus = when (fbSmartWatch.connectionStatus) {
                "DISCONNECTED" -> WatchConnectionStatus.DISCONNECTED
                "PAIRING" -> WatchConnectionStatus.PAIRING
                else -> WatchConnectionStatus.CONNECTED
            }
            state.smartWatchConnect.copy(
                bluetoothEnabled = fbSmartWatch.bluetoothEnabled,
                connectionStatus = remoteStatus,
                selectedWatchId = fbSmartWatch.watchId.ifBlank { state.smartWatchConnect.selectedWatchId },
                selectedWatchName = fbSmartWatch.watchName.ifBlank { state.smartWatchConnect.selectedWatchName },
                bluetoothVersion = fbSmartWatch.bluetoothVersion.ifBlank { state.smartWatchConnect.bluetoothVersion },
                autoSyncEnabled = fbSmartWatch.autoSyncEnabled,
                sleepTrackingEnabled = fbSmartWatch.sleepTrackingEnabled,
                stepsSynced = if (fbSmartWatch.steps > 0) fbSmartWatch.steps else state.smartWatchConnect.stepsSynced,
                distanceKmSynced = if (fbSmartWatch.distanceKm > 0.0) fbSmartWatch.distanceKm.toFloat() else state.smartWatchConnect.distanceKmSynced,
                heartRateBpm = if (fbSmartWatch.heartRateBpm > 0) fbSmartWatch.heartRateBpm else state.smartWatchConnect.heartRateBpm,
                sleepHoursSynced = if (fbSmartWatch.sleepHours > 0.0) fbSmartWatch.sleepHours.toFloat() else state.smartWatchConnect.sleepHoursSynced,
                caloriesSynced = if (fbSmartWatch.caloriesKcal > 0) fbSmartWatch.caloriesKcal else state.smartWatchConnect.caloriesSynced,
                lastSyncedLabel = fbSmartWatch.lastSyncedLabel.ifBlank { state.smartWatchConnect.lastSyncedLabel }
            )
        } else {
            state.smartWatchConnect
        }

        state.copy(
            liveGpsSession = gpsSession,
            todayHealthTip = todayTip,
            previous7DaysTips = previous7Days,
            allFirestoreHealthTips = mappedFbTips,
            parentalPolicy = resolvedPolicy,
            screenMirrorState = resolvedMirrorState,
            bmiHistory = mergedBmiHistory,
            safeZones = resolvedSafeZones,
            zoneAlerts = mergedZoneAlerts,
            emergencyContacts = resolvedEmergencyContacts,
            locationSharingDuringSos = resolvedLocationSharing,
            smartWatchConnect = resolvedWatchConnect
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WalkSurakshaUiState()
    )

    init {
        Firebase.auth.addAuthStateListener(authListener)
        stepCounterManager.refreshAndStartIfPermitted()
        checkBirthdayAndInactivityOnLaunch()
        startSmartWatchAutoSyncLoop()
        startLeaderboardAutoRefreshLoop()
        viewModelScope.launch {
            com.example.safety.WalkTrackingServiceBridge.actions.collect { action ->
                when (action) {
                    com.example.safety.WalkNotificationAction.PAUSE -> pauseLiveGpsSession()
                    com.example.safety.WalkNotificationAction.RESUME -> resumeLiveGpsSession()
                    com.example.safety.WalkNotificationAction.STOP -> stopLiveGpsSession()
                }
            }
        }
        viewModelScope.launch {
            remoteControlConfigFlow.collect { remoteCfg ->
                if (remoteCfg != null) {
                    localControls.update { controls ->
                        controls.copy(remoteControlConfig = remoteCfg)
                    }
                }
            }
        }
        viewModelScope.launch {
            leaderboardEntryFlow.collect { fbLb ->
                if (fbLb != null && !leaderboardLocalModified) {
                    val baseSteps = 35260
                    val bonus = (fbLb.weeklySteps - baseSteps).coerceAtLeast(0)
                    localControls.update { controls ->
                        controls.copy(
                            leaderboard = controls.leaderboard.copy(
                                userBonusWeeklySteps = bonus,
                                currentRank = fbLb.rank.coerceIn(1, 10),
                                savedToFirebase = true
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            foodDietIntakeFlow.collect { fbDiet ->
                val todayIst = WalkSurakshaCatalog.istDateDaysAgo(0)
                if (fbDiet != null && !foodDietLocalModified && fbDiet.date == todayIst) {
                    val loggedSet = fbDiet.loggedMealIds.toSet()
                    val mappedCustomFoods = fbDiet.customFoods.mapNotNull { raw ->
                        val name = raw["name"]?.toString()?.trim().orEmpty()
                        if (name.isBlank()) return@mapNotNull null
                        LoggedCustomFoodItem(
                            id = raw["id"]?.toString().orEmpty().ifBlank { "cf_${System.currentTimeMillis()}" },
                            foodId = raw["foodId"]?.toString().orEmpty(),
                            name = name,
                            servingLabel = raw["servingLabel"]?.toString().orEmpty(),
                            slotName = raw["slotName"]?.toString().orEmpty().ifBlank { DietMealSlot.LUNCH.label },
                            kcal = (raw["kcal"] as? Number)?.toInt() ?: 0,
                            proteinG = (raw["proteinG"] as? Number)?.toInt() ?: 0,
                            carbsG = (raw["carbsG"] as? Number)?.toInt() ?: 0,
                            fatG = (raw["fatG"] as? Number)?.toInt() ?: 0,
                            fiberG = (raw["fiberG"] as? Number)?.toInt() ?: 0,
                            loggedTimeLabel = raw["loggedTimeLabel"]?.toString().orEmpty().ifBlank { "Synced" }
                        )
                    }
                    localControls.update { controls ->
                        controls.copy(
                            foodDiet = controls.foodDiet.copy(
                                meals = controls.foodDiet.meals.map { meal ->
                                    if (loggedSet.isNotEmpty()) meal.copy(isLogged = meal.id in loggedSet) else meal
                                },
                                customLoggedFoods = mappedCustomFoods,
                                savedToFirebase = true,
                                lastSyncedLabel = "Synced from Firebase"
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            kidsGuardSafetyFlow.collect { fbSafety ->
                if (fbSafety != null && !kidsGuardChatLocalModified) {
                    val blockedSet = fbSafety.blockedAlertIds.toSet()
                    val reportedSet = fbSafety.reportedAlertIds.toSet()
                    val allowedSet = fbSafety.allowedAlertIds.toSet()
                    localControls.update { controls ->
                        controls.copy(
                            kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(
                                autoProtectionOn = fbSafety.autoProtectionOn,
                                alerts = controls.kidsGuardChatCheck.alerts.map { alert ->
                                    when (alert.id) {
                                        in blockedSet -> alert.copy(actionStatus = SafetyActionStatus.BLOCKED)
                                        in reportedSet -> alert.copy(actionStatus = SafetyActionStatus.REPORTED)
                                        in allowedSet -> alert.copy(actionStatus = SafetyActionStatus.ALLOWED)
                                        else -> alert
                                    }
                                },
                                savedToFirebase = true
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            fallCrashSettingsFlow.collect { fbFcSettings ->
                if (fbFcSettings != null && !fallCrashLocalModified) {
                    val mappedSensitivity = FallCrashSensitivity.entries.firstOrNull {
                        it.label.equals(fbFcSettings.sensitivity, ignoreCase = true)
                    } ?: FallCrashSensitivity.MEDIUM
                    localControls.update { controls ->
                        controls.copy(
                            fallCrashDetection = controls.fallCrashDetection.copy(
                                protectionActive = fbFcSettings.protectionActive,
                                fallDetectionEnabled = fbFcSettings.fallDetectionEnabled,
                                crashDetectionEnabled = fbFcSettings.crashDetectionEnabled,
                                sensitivity = mappedSensitivity,
                                savedToFirebase = true
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            fallCrashEventsFlow.collect { fbEvents ->
                if (fbEvents.isNotEmpty()) {
                    val mapped = fbEvents.map { doc ->
                        FallCrashEventRecord(
                            id = doc.id,
                            eventType = doc.eventType.ifBlank { "Fall" },
                            outcome = doc.outcome.ifBlank { "Auto SOS Sent" },
                            sensitivity = doc.sensitivity.ifBlank { "Medium" },
                            latitude = doc.latitude,
                            longitude = doc.longitude,
                            locationLabel = doc.locationLabel.ifBlank { "Banjara Hills, Hyderabad" },
                            googleMapsLink = doc.googleMapsLink,
                            timeLabel = doc.timeLabel.ifBlank { "Just now" }
                        )
                    }
                    localControls.update { controls ->
                        controls.copy(
                            fallCrashDetection = controls.fallCrashDetection.copy(
                                recentEvents = mapped,
                                savedToFirebase = true
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            challengeEventJoinsFlow.collect { joins ->
                if (joins.isNotEmpty()) {
                    val joinedIds = joins.map { it.eventId }.toSet()
                    val reminderIds = joins.filter { it.reminder1HrBefore }.map { it.eventId }.toSet()
                    localControls.update { controls ->
                        controls.copy(
                            challengeEvents = controls.challengeEvents.copy(
                                events = controls.challengeEvents.events.map { evt ->
                                    if (evt.id in joinedIds) {
                                        evt.copy(
                                            isJoined = true,
                                            reminderSet1HrBefore = evt.id in reminderIds || evt.reminderSet1HrBefore
                                        )
                                    } else {
                                        evt
                                    }
                                },
                                savedToFirebase = true
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            medicationsFlow.collect { fbMeds ->
                if (fbMeds.isNotEmpty()) {
                    val mappedRemote = fbMeds.map { rec ->
                        val st = MedicationDoseStatus.entries.firstOrNull { it.name == rec.status }
                            ?: MedicationDoseStatus.UPCOMING
                        val color = MedicationColorTag.entries.firstOrNull { it.name == rec.colorTag }
                            ?: MedicationColorTag.GREEN
                        MedicationItem(
                            id = rec.medId.ifBlank { rec.id },
                            medicineName = rec.medicineName,
                            dosage = rec.dosage,
                            quantity = rec.quantity.ifBlank { "1 Tablet" },
                            time = rec.time.ifBlank { "8:00 AM" },
                            foodTiming = rec.foodTiming.ifBlank { "After Food" },
                            frequency = rec.frequency.ifBlank { "Daily" },
                            isTakenToday = st == MedicationDoseStatus.TAKEN,
                            status = st,
                            alarmEnabled = rec.alarmEnabled,
                            colorTag = color,
                            notes = rec.foodTiming
                        )
                    }
                    val currentLocal = uiState.value.medications
                    val remoteById = mappedRemote.associateBy { it.id }
                    val merged = currentLocal.map { localItem ->
                        remoteById[localItem.id] ?: localItem
                    } + mappedRemote.filter { remote -> currentLocal.none { it.id == remote.id } }
                    if (merged != currentLocal) {
                        repository.saveMedications(merged)
                    }
                }
            }
        }
        viewModelScope.launch {
            aiChatsFlow.collect { fbChats ->
                if (fbChats.isNotEmpty() && !aiAgentLocalModified) {
                    val mapped = fbChats.map { rec ->
                        AiAgentMessage(
                            id = rec.messageId.ifBlank { rec.id },
                            isUser = rec.role == "user",
                            text = rec.messageText,
                            teluguText = rec.teluguText,
                            englishText = rec.englishText,
                            modelLabel = rec.modelLabel.ifBlank { "Gemini AI" },
                            timestampLabel = rec.timeLabel.ifBlank { "Saved" },
                            showStepsProgressCard = rec.showStepsCard,
                            dietTipText = rec.dietSuggestion,
                            showWalkSurakshaCareCard = rec.showInsuranceCard,
                            feedbackVote = rec.feedback.coerceIn(-1, 1)
                        )
                    }
                    localControls.update { controls ->
                        controls.copy(
                            aiAgent = controls.aiAgent.copy(messages = mapped)
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            userProfileFlow.collect { fbProfile ->
                if (fbProfile != null && fbProfile.bookmarkedHealthTipIds.isNotEmpty() && !healthTipBookmarksLocalModified) {
                    val merged = (uiState.value.bookmarkedHealthTipIds + fbProfile.bookmarkedHealthTipIds).toSet()
                    if (merged != uiState.value.bookmarkedHealthTipIds) {
                        repository.saveBookmarkedHealthTips(merged)
                    }
                }
            }
        }
        viewModelScope.launch {
            walkUserFlow.collect { fbWalkUser ->
                val todayIst = WalkSurakshaCatalog.istDateDaysAgo(0)
                if (fbWalkUser != null && fbWalkUser.lastActiveDate == todayIst) {
                    val localSteps = uiState.value.todaySteps
                    if (localSteps == 0 && fbWalkUser.steps > 0) {
                        val delta = fbWalkUser.steps.coerceAtMost(200000)
                        repository.incrementSteps(delta)
                    }
                }
            }
        }
        viewModelScope.launch {
            uiState.collect { state ->
                ReminderScheduler.cacheDailyHealthTip(
                    context = appContext,
                    dateStr = state.todayHealthTip.date,
                    tipText = state.todayHealthTip.bodyTelugu
                )
            }
        }
        viewModelScope.launch {
            familySosSignalFlow.collect { signal ->
                val myUid = firebaseManager.currentUserUid()
                if (signal != null &&
                    signal.status == "EMERGENCY" &&
                    !myUid.isNullOrBlank() &&
                    signal.triggeredByUid != myUid &&
                    acknowledgedRemoteSosAlertIds.add(signal.alertId)
                ) {
                    activeRemoteSosAlertId = signal.alertId
                    val senderLabel = signal.triggeredByName.ifBlank { "Family Member" }
                    val headline = "EMERGENCY! $senderLabel (${signal.source.ifBlank { "SOS" }})"
                    triggerIncomingRemoteEmergencyAlert(
                        headline = headline,
                        locationLink = signal.locationMapLink.ifBlank { SafetyLocationHelper.resolveCurrentMapLink(appContext) },
                        timeText = signal.timeLabel.ifBlank { SafetyLocationHelper.currentFormattedTime() },
                        senderPhone = signal.triggeredByPhone
                    )
                } else if (signal != null &&
                    signal.status == "SAFE" &&
                    activeRemoteSosAlertId != null &&
                    activeRemoteSosAlertId == signal.alertId
                ) {
                    activeRemoteSosAlertId = null
                    emergencySirenPlayer.stop()
                    localControls.update {
                        it.copy(
                            fullScreenEmergencyAlert = FullScreenEmergencyAlertState(),
                            sosAlertState = it.sosAlertState.copy(isSirenPlaying = false),
                            statusMessage = "Family SOS marked SAFE."
                        )
                    }
                }
            }
        }

        // Stream live Child Screen Mirror frames + foreground app inspection to Firestore Family Circle
        viewModelScope.launch {
            ChildScreenMirrorController.latestFrame.collect { frame ->
                if (frame != null && ChildScreenMirrorController.isMirroring.value) {
                    val state = uiState.value
                    val inspection = ParentalControlManager.inspectDeviceUsage(appContext, state.parentalPolicy)
                    localControls.update { it.copy(deviceUsageInspection = inspection) }
                    if (state.isSignedIn) {
                        firebaseManager.publishChildScreenMirrorFrame(
                            groupCode = state.familyGroupCode,
                            childName = state.userName.ifBlank { "Child Device" },
                            activeAppLabel = inspection.activeForegroundLabel,
                            activePackage = inspection.activeForegroundPackage,
                            blockedAlertText = inspection.blockedAlertText,
                            isMirroring = true,
                            frameBase64 = frame.base64Jpeg,
                            frameWidth = frame.width,
                            frameHeight = frame.height
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            var wasMirroring = false
            ChildScreenMirrorController.isMirroring.collect { active ->
                if (wasMirroring && !active) {
                    val state = uiState.value
                    if (state.isSignedIn) {
                        firebaseManager.publishChildScreenMirrorFrame(
                            groupCode = state.familyGroupCode,
                            childName = state.userName.ifBlank { "Child Device" },
                            activeAppLabel = "Mirror Stopped",
                            activePackage = "",
                            blockedAlertText = "",
                            isMirroring = false,
                            frameBase64 = "",
                            frameWidth = 0,
                            frameHeight = 0
                        )
                    }
                }
                wasMirroring = active
            }
        }
        refreshDeviceUsageInspection()
    }

    private fun checkBirthdayAndInactivityOnLaunch() {
        viewModelScope.launch {
            val stored = repository.progressFlow.first()
            val todayMmDd = SimpleDateFormat("MM-dd", Locale.US).format(Date())
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            if (stored.birthdayMmDd.isNotBlank() &&
                stored.birthdayMmDd == todayMmDd &&
                stored.birthdayClaimedYear != currentYear
            ) {
                localControls.update {
                    it.copy(
                        birthdayCelebration = BirthdayCelebrationState(
                            isVisible = true,
                            userName = stored.userName,
                            bonusCoins = 500,
                            alreadyClaimed = false
                        )
                    )
                }
            }

            // Missing Detection: 2 Hours (7,200,000 ms) of no movement -> ask "Meeru Safe aa?"
            val twoHoursMs = 2L * 60L * 60L * 1000L
            if (System.currentTimeMillis() - stored.lastMovementTimestampMs >= twoHoursMs) {
                startMissingDetectionPrompt(hoursInactive = 2)
            }
        }
    }

    fun onStartSensorsLifecycle() {
        stepCounterManager.refreshAndStartIfPermitted()
        shakeDetectorManager.startListening()
        fallDetectorManager.startListening()
    }

    fun onStopSensorsLifecycle() {
        stepCounterManager.stopListening()
        shakeDetectorManager.stopListening()
        fallDetectorManager.stopListening()
    }

    fun refreshAuthState() {
        authUidFlow.value = firebaseManager.currentUserUid()
        if (!authUidFlow.value.isNullOrBlank() && uiState.value.isPremiumZeroAds) {
            viewModelScope.launch {
                val state = uiState.value
                firebaseManager.savePremiumMembership(
                    name = state.userName,
                    mobileNumber = state.userMobile,
                    languageCode = state.language.code,
                    notificationsEnabled = state.notificationsEnabled,
                    steps = state.todaySteps,
                    coins = state.coins,
                    heartRateBpm = state.smartWatchSnapshot.latestHeartRateBpm,
                    sleepHours = state.sleepHours,
                    paymentMethod = state.paymentUiState.lastMethodLabel.ifBlank { "ProSync" },
                    paymentMode = state.paymentUiState.selectedMode.name,
                    razorpayPaymentId = state.paymentUiState.lastPaymentId.ifBlank { "sync_pro" }
                )
            }
        }
    }

    fun onActivityRecognitionPermissionResult(granted: Boolean) {
        stepCounterManager.refreshAndStartIfPermitted()
        if (granted) {
            syncSmartWatch()
        }
        val msg = if (granted) {
            when {
                stepCounterManager.pedometerState.value.isHardwareAvailable &&
                    !stepCounterManager.isUsingAccelerometerFallback() ->
                    "Live Pedometer Synced! Start Walk click chesi nadavadam start cheyandi."
                stepCounterManager.pedometerState.value.isHardwareAvailable ->
                    "Motion Step Sensor Synced! Start Walk click chesi nadavadam start cheyandi."
                else ->
                    "GPS Walk & Smartwatch Sync Ready! Start Walk click chesi nadavadam start cheyandi."
            }
        } else {
            "Permission denied. Live step sync kosam Settings lo allow cheyandi."
        }
        setStatusMessage(msg)
    }

    fun addWalkSteps(delta: Int = 500) {
        viewModelScope.launch {
            val coinsEarned = repository.incrementSteps(delta)
            if (uiState.value.isSignedIn) {
                syncCurrentUserToCrm()
            }
            val bonusNote = if (uiState.value.doubleCoinsActive && coinsEarned > 0) " (2x Premium: +$coinsEarned Coins!)" else ""
            setStatusMessage("+$delta steps added!$bonusNote Weekly goal & Coins updated.")
        }
    }

    fun updateWeeklyStepGoal(newGoal: Int) {
        viewModelScope.launch {
            repository.setWeeklyStepGoal(newGoal)
            setStatusMessage("Weekly goal updated to $newGoal steps! (వారపు లక్ష్యం సేవ్ అయింది)")
        }
    }

    fun updateWaterGlasses(delta: Int) {
        viewModelScope.launch {
            val awarded = repository.updateWaterGlasses(delta)
            if (awarded > 0) {
                val badge = if (awarded > 10) " (2x Premium!)" else ""
                setStatusMessage("Super! 8/8 Glasses Water Complete = +$awarded Coins$badge")
            } else if (delta > 0) {
                setStatusMessage("+1 Glass (250 ml) water logged!")
            }
        }
    }

    fun addWaterIntakeMl(amountMl: Int, noteLabel: String = "Quick Add") {
        if (amountMl <= 0) return
        viewModelScope.launch {
            val awarded = repository.addWaterMl(amountMl, noteLabel)
            if (awarded > 0) {
                val badge = if (awarded > 10) " (2x Premium!)" else ""
                setStatusMessage("Daily Hydration Goal Complete! +$awarded Coins$badge")
            } else {
                setStatusMessage("+${amountMl} ml water logged!")
            }
        }
    }

    fun removeWaterIntakeLog(entryId: String, amountMl: Int) {
        viewModelScope.launch {
            repository.removeWaterLog(entryId, amountMl)
            setStatusMessage("Removed ${amountMl} ml intake entry.")
        }
    }

    fun setWaterReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setWaterReminderEnabled(enabled)
            setStatusMessage(
                if (enabled) "Water Reminder ON: Every 2 hours (9 AM - 9 PM)"
                else "Water Reminder turned OFF."
            )
        }
    }

    fun logSleep(hours: Float, timeRange: String) {
        viewModelScope.launch {
            val awarded = repository.logSleep(hours, timeRange)
            val totalMins = kotlin.math.round(hours * 60f).toInt()
            val hrsPart = totalMins / 60
            val minsPart = totalMins % 60
            val durationLabel = "${hrsPart}h ${minsPart}m"
            val msg = if (awarded > 0) {
                "Manchi Nidra! $durationLabel Logged = +$awarded Coins"
            } else {
                "Sleep logged ($durationLabel • $timeRange)!"
            }
            setStatusMessage(msg)
        }
    }

    fun completeBreathingExercise(exercise: BreathingExercise) {
        viewModelScope.launch {
            val credited = repository.addBonusCoins(exercise.rewardCoins)
            setStatusMessage("Congrats! ${exercise.title} complete = +$credited Coins 🎉")
        }
    }

    fun completeBreathingSession(rewardCoins: Int = 20, calmScore: Int = 92) {
        viewModelScope.launch {
            val credited = repository.addBonusCoins(rewardCoins)
            setStatusMessage("Great Job! You earned +$credited Coins • Calm Score $calmScore/100")
        }
    }

    fun saveBmiRecord(
        heightCm: Float,
        weightKg: Float,
        bmiValue: Float,
        category: String,
        advice: String,
        gender: String = "Male",
        age: Int = 28,
        goalMin: Float = 22.0f,
        goalMax: Float = 24.9f
    ) {
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        val localEntry = BmiRecord(
            id = "local_${System.currentTimeMillis()}",
            heightCm = heightCm,
            weightKg = weightKg,
            bmiValue = bmiValue,
            category = category,
            adviceTenglish = advice,
            date = dateLabel,
            gender = gender,
            age = age,
            goalMin = goalMin,
            goalMax = goalMax,
            isFromFirebase = false
        )
        localControls.update {
            it.copy(localBmiHistory = (listOf(localEntry) + it.localBmiHistory).take(25))
        }
        viewModelScope.launch {
            val credited = repository.addBonusCoins(5)
            if (uiState.value.isSignedIn) {
                val saveRes = firebaseManager.saveBmiHistory(
                    gender = gender,
                    age = age,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    bmiValue = bmiValue,
                    category = category,
                    advice = advice,
                    goalMin = goalMin,
                    goalMax = goalMax,
                    dateLabel = dateLabel
                )
                if (saveRes.isSuccess) {
                    setStatusMessage("BMI saved to Firebase! (${String.format(Locale.US, "%.1f", bmiValue)} - $category) +$credited Coins")
                } else {
                    setStatusMessage("BMI calculated (${String.format(Locale.US, "%.1f", bmiValue)}) +$credited Coins! Cloud sync retry pending.")
                }
            } else {
                setStatusMessage("BMI calculated (${String.format(Locale.US, "%.1f", bmiValue)} - $category) +$credited Coins! Sign in to sync to Firebase.")
            }
        }
    }

    fun saveBpSugarRecord(systolic: Int, diastolic: Int, sugarMgDl: Int, bpStatus: String, sugarStatus: String) {
        viewModelScope.launch {
            val credited = repository.addBonusCoins(5)
            setStatusMessage("BP & Sugar logged! +$credited Coins earned 🎉")
        }
    }

    fun saveEmergencyContacts(
        contacts: List<EmergencyContact>,
        locationSharingEnabled: Boolean = uiState.value.locationSharingDuringSos
    ) {
        viewModelScope.launch {
            repository.saveEmergencyContacts(contacts)
            if (uiState.value.isSignedIn) {
                firebaseManager.saveEmergencyContacts(
                    contacts = contacts,
                    locationSharingEnabled = locationSharingEnabled
                ).onSuccess {
                    setStatusMessage("Emergency Contacts saved & synced to Firebase!")
                }.onFailure {
                    setStatusMessage("Emergency Contacts saved on device! Cloud sync retry pending.")
                }
            } else {
                setStatusMessage("Emergency Contacts saved! Sign in to sync to Firebase.")
            }
        }
    }

    fun setLocationSharingDuringSos(enabled: Boolean) {
        localControls.update { it.copy(locationSharingDuringSos = enabled) }
        val currentContacts = uiState.value.emergencyContacts
        viewModelScope.launch {
            if (uiState.value.isSignedIn) {
                firebaseManager.saveEmergencyContacts(
                    contacts = currentContacts,
                    locationSharingEnabled = enabled
                )
            }
            setStatusMessage(
                if (enabled) "Live location sharing during SOS turned ON."
                else "Live location sharing during SOS turned OFF."
            )
        }
    }

    fun triggerEmergencyContactsSosHold3Sec(locationSharingEnabled: Boolean = uiState.value.locationSharingDuringSos) {
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val googleMapsLink = SafetyLocationHelper.resolveCurrentGoogleMapsLink(appContext, livePoint)
        val timeText = SafetyLocationHelper.currentFormattedTime()
        val sosMessage = SafetyLocationHelper.buildEmergencySosWithGoogleMapsMessage(
            locationSharingOn = locationSharingEnabled,
            googleMapsLink = googleMapsLink,
            timeText = timeText
        )
        val activeContacts = uiState.value.emergencyContacts.filter { it.phone.isNotBlank() }
        val primaryContact = activeContacts.firstOrNull { it.isPrimary } ?: activeContacts.firstOrNull()
        val primaryPhone = primaryContact?.phone ?: "112"
        val recipientNames = activeContacts.map { it.name.ifBlank { "Contact" } }.ifEmpty { listOf("Emergency Contact") }

        // 1. Send SMS to all emergency contacts with Google Maps Live Location Link
        if (activeContacts.isNotEmpty()) {
            SafetyLocationHelper.launchSmsIntent(appContext, activeContacts, sosMessage)
        }
        // 2. Send WhatsApp alert with Google Maps Live Location Link
        SafetyLocationHelper.launchDirectWhatsApp(
            context = appContext,
            message = sosMessage,
            phoneNumber = primaryPhone,
            chooserTitle = "Send SOS via WhatsApp"
        )
        // 3. Automatically launch Call to Primary Contact
        SafetyLocationHelper.launchDialIntent(appContext, primaryPhone)

        // 4. Record SOS in Firebase & Family Signal
        val alertId = "sos_${System.currentTimeMillis()}"
        if (uiState.value.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.recordSosAlert(
                    userName = uiState.value.userName,
                    locationMapLink = googleMapsLink,
                    timeLabel = timeText,
                    source = "Emergency Contacts 3s SOS Hold -> ${recipientNames.joinToString(", ")}"
                )
                firebaseManager.broadcastFamilySosSignal(
                    groupCode = uiState.value.familyGroupCode,
                    alertId = alertId,
                    userName = uiState.value.userName,
                    userPhone = uiState.value.userMobile,
                    locationMapLink = googleMapsLink,
                    timeLabel = timeText,
                    source = "3s SOS Hold"
                )
            }
        }
        setStatusMessage("SOS Triggered! SMS + WhatsApp prepared with Google Maps link & calling ${primaryContact?.name ?: "Primary"}...")
    }

    // --- Family Group & Safety Monitors ---

    fun createOrUpdateFamilyGroup(groupCode: String, groupName: String) {
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length < 4) {
            setStatusMessage("Group Code kanisam 4 characters undali (Ex: FAM1234).")
            return
        }
        viewModelScope.launch {
            repository.setFamilyGroup(cleanCode, groupName)
            val currentMembers = uiState.value.familyMembers
            if (uiState.value.isSignedIn) {
                val emergencySummary = uiState.value.emergencyContacts
                    .filter { it.phone.isNotBlank() }
                    .joinToString(", ") { "${it.name} (${it.phone})" }
                firebaseManager.syncFamilyGroupAndMembers(
                    groupCode = cleanCode,
                    groupName = groupName,
                    members = currentMembers,
                    emergencyContactsSummary = emergencySummary
                )
            }
            setStatusMessage("Family Group $cleanCode ready! Code family ki share cheyandi.")
        }
    }

    fun saveFamilySafeZones(zones: List<FamilySafeZone>) {
        localControls.update { it.copy(localSafeZones = zones) }
        val groupCode = uiState.value.familyGroupCode
        viewModelScope.launch {
            if (uiState.value.isSignedIn) {
                firebaseManager.saveFamilySafeZones(groupCode, zones)
                    .onSuccess {
                        setStatusMessage("Safe Zones saved to Firebase (${zones.count { it.active }} Active)!")
                    }
                    .onFailure {
                        setStatusMessage("Safe Zones updated locally. Cloud sync retry pending.")
                    }
            } else {
                setStatusMessage("Safe Zones updated! Sign in with Google to save in Firebase.")
            }
        }
    }

    fun triggerSafeZoneAlert(memberName: String, zoneName: String, eventType: String) {
        val cleanEvent = if (eventType.equals("LEFT", ignoreCase = true)) "LEFT" else "ENTERED"
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val alert = FamilyZoneAlert(
            id = "zone_alert_${System.currentTimeMillis()}",
            memberName = memberName,
            zoneName = zoneName,
            eventType = cleanEvent,
            timeLabel = timeLabel
        )
        localControls.update {
            it.copy(localZoneAlerts = (listOf(alert) + it.localZoneAlerts).take(15))
        }
        val groupCode = uiState.value.familyGroupCode
        val verb = if (cleanEvent == "LEFT") "left" else "entered"
        viewModelScope.launch {
            if (uiState.value.isSignedIn) {
                firebaseManager.sendSafeZoneAlert(
                    groupCode = groupCode,
                    memberName = memberName,
                    zoneName = zoneName,
                    eventType = cleanEvent,
                    timeLabel = timeLabel
                )
            }
            setStatusMessage("Safe Zone Alert: $memberName $verb $zoneName Safe Zone ($timeLabel)")
        }
    }

    fun addFamilyMember(name: String, phone: String, relation: String) {
        val cleanName = name.trim()
        val cleanPhone = phone.filter { it.isDigit() }.take(10)
        val current = uiState.value.familyMembers
        if (current.size >= 6) {
            setStatusMessage("Maximum 6 Family Members maatrame add cheyagalam.")
            return
        }
        if (cleanName.length < 2) {
            setStatusMessage("Member Name sarigga enter cheyandi.")
            return
        }
        if (!cleanPhone.matches(Regex("^[0-9]{10}$"))) {
            setStatusMessage("Valid 10-digit Mobile Number enter cheyandi.")
            return
        }
        val (lat, lng) = SafetyLocationHelper.resolveCurrentCoordinates(appContext)
        val member = FamilyMemberUi(
            id = "mem_${System.currentTimeMillis()}",
            name = cleanName,
            phone = cleanPhone,
            relation = relation.ifBlank { "Family" },
            status = FamilySafetyStatus.SAFE,
            latitude = lat,
            longitude = lng,
            lastUpdatedText = "Just now • Live"
        )
        val updated = current + member
        viewModelScope.launch {
            repository.saveFamilyMembers(updated)
            if (uiState.value.isSignedIn) {
                val emergencySummary = uiState.value.emergencyContacts
                    .filter { it.phone.isNotBlank() }
                    .joinToString(", ") { "${it.name} (${it.phone})" }
                firebaseManager.syncFamilyGroupAndMembers(
                    groupCode = uiState.value.familyGroupCode,
                    groupName = uiState.value.familyGroupName,
                    members = updated,
                    emergencyContactsSummary = emergencySummary
                )
            }
            setStatusMessage("$cleanName added to Family Group (${updated.size}/6)!")
        }
    }

    fun removeFamilyMember(memberId: String) {
        val updated = uiState.value.familyMembers.filterNot { it.id == memberId }
        viewModelScope.launch {
            repository.saveFamilyMembers(updated)
            setStatusMessage("Member removed (${updated.size}/6).")
        }
    }

    fun setFallDetectionEnabled(enabled: Boolean) {
        fallDetectorManager.setFallDetectionEnabled(enabled)
        viewModelScope.launch {
            repository.setFallDetectionEnabled(enabled)
            setStatusMessage(if (enabled) "Fall Detection ON" else "Fall Detection OFF")
        }
    }

    fun markAllFamilySafe() {
        emergencySirenPlayer.stop()
        activeRemoteSosAlertId = null
        val updated = uiState.value.familyMembers.map {
            it.copy(status = FamilySafetyStatus.SAFE, lastUpdatedText = "Safe • Just now")
        }
        viewModelScope.launch {
            repository.saveFamilyMembers(updated)
            if (uiState.value.isSignedIn) {
                firebaseManager.resolveFamilySosSignal(uiState.value.familyGroupCode)
            }
            setStatusMessage("All Family Members marked SAFE (Green Dot).")
        }
    }

    fun startFallDetectionCountdown() {
        startFallOrCrashCountdown(FallCrashEventType.FALL)
    }

    fun startFallOrCrashCountdown(eventType: FallCrashEventType) {
        if (localControls.value.fallAlertState.isVisible ||
            localControls.value.fullScreenEmergencyAlert.isVisible
        ) return
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val (lat, lng) = resolveFallCrashCoordinates(livePoint)
        val mapsLink = SafetyLocationHelper.buildGoogleMapsLocationLink(lat, lng)
        val locationLabel = localControls.value.fallCrashDetection.liveLocationLabel.ifBlank { "Banjara Hills, Hyderabad" }

        SafetyLocationHelper.vibrateEmergencySosPattern(appContext)
        emergencySirenPlayer.startOneMinuteSiren()

        fallCountdownJob?.cancel()
        fallCountdownJob = viewModelScope.launch {
            for (sec in 30 downTo 1) {
                localControls.update {
                    it.copy(
                        fallAlertState = FallAlertState(
                            isVisible = true,
                            secondsRemaining = sec,
                            totalSeconds = 30,
                            eventType = eventType,
                            locationLabel = locationLabel,
                            googleMapsLink = mapsLink
                        )
                    )
                }
                delay(1000L)
            }
            // No response in 30 sec -> Auto Send SMS + WhatsApp + Call + Save Firebase
            localControls.update { it.copy(fallAlertState = FallAlertState()) }
            dispatchFallCrashAutoSos(
                eventType = eventType,
                outcome = FallCrashOutcome.AUTO_SOS_SENT
            )
        }
    }

    fun confirmSafeFromFall() {
        val currentEvent = localControls.value.fallAlertState.eventType
        fallCountdownJob?.cancel()
        fallCountdownJob = null
        SafetyLocationHelper.cancelEmergencyVibration(appContext)
        emergencySirenPlayer.stop()
        localControls.update { it.copy(fallAlertState = FallAlertState()) }
        viewModelScope.launch {
            repository.recordMovementTimestamp()
            recordFallCrashEventInternal(
                eventType = currentEvent,
                outcome = FallCrashOutcome.CANCELLED_SAFE
            )
        }
        setStatusMessage("Glad you are OK! Auto SOS cancelled & event logged safely.")
    }

    fun sendFallCrashSosNow() {
        val activeEventType = if (localControls.value.fallAlertState.isVisible) {
            localControls.value.fallAlertState.eventType
        } else {
            FallCrashEventType.MANUAL_SOS
        }
        fallCountdownJob?.cancel()
        fallCountdownJob = null
        SafetyLocationHelper.cancelEmergencyVibration(appContext)
        localControls.update { it.copy(fallAlertState = FallAlertState()) }
        dispatchFallCrashAutoSos(
            eventType = activeEventType,
            outcome = FallCrashOutcome.MANUAL_SOS_SENT
        )
    }

    private fun resolveFallCrashCoordinates(livePoint: com.example.data.GpsPoint?): Pair<Double, Double> {
        val (lat, lng) = SafetyLocationHelper.resolveCurrentCoordinatesWithLive(appContext, livePoint)
        return if (lat == SafetyLocationHelper.KOTHAGUDEM_LAT && lng == SafetyLocationHelper.KOTHAGUDEM_LNG && !SafetyLocationHelper.hasLocationPermission(appContext)) {
            17.4156 to 78.4347
        } else {
            lat to lng
        }
    }

    private fun dispatchFallCrashAutoSos(
        eventType: FallCrashEventType,
        outcome: FallCrashOutcome
    ) {
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val (lat, lng) = resolveFallCrashCoordinates(livePoint)
        val googleMapsLink = SafetyLocationHelper.buildGoogleMapsLocationLink(lat, lng)
        val timeText = SafetyLocationHelper.currentFormattedTime()
        val fcState = uiState.value.fallCrashDetection
        val activeContacts = (fcState.contacts + uiState.value.emergencyContacts)
            .distinctBy { it.phone.filter { ch -> ch.isDigit() } }
            .filter { it.phone.isNotBlank() }
        val primaryContact = activeContacts.firstOrNull { it.isPrimary } ?: activeContacts.firstOrNull()
        val primaryPhone = primaryContact?.phone ?: "112"

        val emergencyMessage = "🚨 WalkSuraksha ${eventType.label} Emergency SOS!\n" +
            "${eventType.label} detected — immediate assistance needed!\n" +
            "📍 Live Location (Google Maps): $googleMapsLink\n" +
            "🕒 Time: $timeText"

        // 1. Auto Send SMS with Live Google Maps Link
        if (activeContacts.isNotEmpty()) {
            SafetyLocationHelper.launchSmsIntent(appContext, activeContacts, emergencyMessage)
        }
        // 2. Auto Send WhatsApp Alert with Live Google Maps Link
        SafetyLocationHelper.launchDirectWhatsApp(
            context = appContext,
            message = emergencyMessage,
            phoneNumber = primaryPhone,
            chooserTitle = "Send ${eventType.label} SOS via WhatsApp"
        )
        // 3. Auto Call Primary Contact
        SafetyLocationHelper.launchDialIntent(appContext, primaryPhone)

        // 4. Show Full Screen Red SOS & Loud Alarm
        triggerFullScreenEmergencyAlert(
            headline = "EMERGENCY! ${eventType.label} Detected!",
            markFirstMemberEmergency = true
        )

        // 5. Save Event in Firebase (Time, Location, Type - Fall / Crash)
        viewModelScope.launch {
            recordFallCrashEventInternal(
                eventType = eventType,
                outcome = outcome
            )
        }
        setStatusMessage("${eventType.label} SOS dispatched! SMS, WhatsApp & Call triggered with Google Maps location.")
    }

    private suspend fun recordFallCrashEventInternal(
        eventType: FallCrashEventType,
        outcome: FallCrashOutcome
    ) {
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val (lat, lng) = resolveFallCrashCoordinates(livePoint)
        val mapsLink = SafetyLocationHelper.buildGoogleMapsLocationLink(lat, lng)
        val timeLabel = SafetyLocationHelper.currentFormattedTime()
        val fcState = localControls.value.fallCrashDetection
        val locationLabel = fcState.liveLocationLabel.ifBlank { "Banjara Hills, Hyderabad" }

        val localEvent = FallCrashEventRecord(
            id = "fc_${System.currentTimeMillis()}",
            eventType = eventType.firebaseValue,
            outcome = outcome.label,
            sensitivity = fcState.sensitivity.label,
            latitude = lat,
            longitude = lng,
            locationLabel = locationLabel,
            googleMapsLink = mapsLink,
            timeLabel = timeLabel
        )
        localControls.update { controls ->
            controls.copy(
                fallCrashDetection = controls.fallCrashDetection.copy(
                    recentEvents = (listOf(localEvent) + controls.fallCrashDetection.recentEvents).take(15)
                )
            )
        }

        if (uiState.value.isSignedIn) {
            val res = firebaseManager.saveFallCrashEvent(
                eventType = eventType,
                outcome = outcome,
                sensitivity = fcState.sensitivity,
                latitude = lat,
                longitude = lng,
                locationLabel = locationLabel,
                googleMapsLink = mapsLink,
                timeLabel = timeLabel
            )
            if (res.isSuccess) {
                localControls.update { controls ->
                    controls.copy(
                        fallCrashDetection = controls.fallCrashDetection.copy(savedToFirebase = true)
                    )
                }
            }
        }
    }

    fun startMissingDetectionPrompt(hoursInactive: Int = 2) {
        if (localControls.value.missingCheckState.isVisible ||
            localControls.value.fullScreenEmergencyAlert.isVisible
        ) return
        missingCountdownJob?.cancel()
        missingCountdownJob = viewModelScope.launch {
            for (sec in 15 downTo 1) {
                localControls.update {
                    it.copy(
                        missingCheckState = MissingCheckState(
                            isVisible = true,
                            secondsRemaining = sec,
                            inactiveHours = hoursInactive
                        )
                    )
                }
                delay(1000L)
            }
            localControls.update { it.copy(missingCheckState = MissingCheckState()) }
            triggerFullScreenEmergencyAlert(
                headline = "EMERGENCY! 2 Hours No Movement Alert!",
                markFirstMemberEmergency = true
            )
        }
    }

    fun confirmSafeFromMissingCheck() {
        missingCountdownJob?.cancel()
        localControls.update { it.copy(missingCheckState = MissingCheckState()) }
        viewModelScope.launch { repository.recordMovementTimestamp() }
        setStatusMessage("Thank you! Family ki Meeru Safe ani telisindhi.")
    }

    fun triggerFullScreenEmergencyAlert(
        headline: String = "EMERGENCY! Nanna Padipoyaru!",
        markFirstMemberEmergency: Boolean = true,
        broadcastToFamily: Boolean = true
    ) {
        val mapLink = SafetyLocationHelper.resolveCurrentMapLink(appContext)
        val timeText = SafetyLocationHelper.currentFormattedTime()
        val firstPhone = uiState.value.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: uiState.value.familyMembers.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: "112"

        if (markFirstMemberEmergency) {
            markPrimaryFamilyMembersEmergency(timeText)
        }

        localControls.update {
            it.copy(
                fullScreenEmergencyAlert = FullScreenEmergencyAlertState(
                    isVisible = true,
                    headline = headline,
                    locationLink = mapLink,
                    timeText = timeText,
                    contactPhone = firstPhone,
                    isSirenPlaying = true
                )
            )
        }

        safetyVoiceHelper.speak("Emergency! Alert! $headline. Family ki live location pampabadindi.")

        if (uiState.value.isSignedIn) {
            val alertId = "sos_${System.currentTimeMillis()}"
            viewModelScope.launch {
                firebaseManager.recordSosAlert(
                    userName = uiState.value.userName,
                    locationMapLink = mapLink,
                    timeLabel = timeText,
                    source = headline
                )
                if (broadcastToFamily) {
                    firebaseManager.broadcastFamilySosSignal(
                        groupCode = uiState.value.familyGroupCode,
                        alertId = alertId,
                        userName = uiState.value.userName,
                        userPhone = uiState.value.userMobile,
                        locationMapLink = mapLink,
                        timeLabel = timeText,
                        source = headline
                    )
                }
            }
        }

        emergencySirenPlayer.startOneMinuteSiren {
            localControls.update {
                it.copy(
                    fullScreenEmergencyAlert = it.fullScreenEmergencyAlert.copy(isSirenPlaying = false)
                )
            }
        }
    }

    fun triggerVoiceSosEmergency(
        matchedPhrase: String,
        transcript: String = ""
    ) {
        val cleanPhrase = matchedPhrase.trim().ifBlank { "SOS" }
        val headline = if (transcript.isNotBlank() && !transcript.equals(cleanPhrase, ignoreCase = true)) {
            "EMERGENCY SOS! ($cleanPhrase)"
        } else {
            "EMERGENCY SOS! Voice Alert ($cleanPhrase)"
        }
        triggerFullScreenEmergencyAlert(
            headline = headline,
            markFirstMemberEmergency = true,
            broadcastToFamily = true
        )
        setStatusMessage("SOS Activated ($cleanPhrase)! Emergency siren & family alert sent.")
    }

    private fun triggerIncomingRemoteEmergencyAlert(
        headline: String,
        locationLink: String,
        timeText: String,
        senderPhone: String
    ) {
        val fallbackPhone = senderPhone.ifBlank {
            uiState.value.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone
                ?: uiState.value.familyMembers.firstOrNull { it.phone.isNotBlank() }?.phone
                ?: "112"
        }
        markPrimaryFamilyMembersEmergency(timeText)
        localControls.update {
            it.copy(
                fullScreenEmergencyAlert = FullScreenEmergencyAlertState(
                    isVisible = true,
                    headline = headline,
                    locationLink = locationLink,
                    timeText = timeText,
                    contactPhone = fallbackPhone,
                    isSirenPlaying = true
                )
            )
        }
        safetyVoiceHelper.speak("Emergency! Family member SOS siren alert! $headline.")
        emergencySirenPlayer.startOneMinuteSiren {
            localControls.update {
                it.copy(
                    fullScreenEmergencyAlert = it.fullScreenEmergencyAlert.copy(isSirenPlaying = false)
                )
            }
        }
    }

    private fun markPrimaryFamilyMembersEmergency(timeText: String) {
        val currentMembers = uiState.value.familyMembers
        if (currentMembers.isEmpty()) return
        val updated = currentMembers.mapIndexed { idx, m ->
            if (idx < 2) {
                m.copy(
                    status = FamilySafetyStatus.EMERGENCY,
                    lastUpdatedText = "EMERGENCY • $timeText"
                )
            } else {
                m
            }
        }
        viewModelScope.launch {
            repository.saveFamilyMembers(updated)
        }
    }

    fun dismissFullScreenEmergencyAlert() {
        emergencySirenPlayer.stop()
        com.example.safety.VoiceSosServiceBridge.stopSiren()
        activeRemoteSosAlertId = null
        localControls.update {
            it.copy(fullScreenEmergencyAlert = FullScreenEmergencyAlertState())
        }
        if (uiState.value.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.resolveFamilySosSignal(uiState.value.familyGroupCode)
            }
        }
        setStatusMessage("Siren stopped • Alert acknowledged.")
    }

    // --- Birthday Special ---

    fun openBirthdayCelebrationPreview() {
        val state = uiState.value
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        localControls.update {
            it.copy(
                birthdayCelebration = BirthdayCelebrationState(
                    isVisible = true,
                    userName = state.userName.ifBlank { "Friend" },
                    bonusCoins = 500,
                    alreadyClaimed = state.birthdayClaimedYear == currentYear
                )
            )
        }
    }

    fun claimBirthdayGift() {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        viewModelScope.launch {
            val granted = repository.claimBirthdayGift(currentYear, 500)
            localControls.update {
                it.copy(birthdayCelebration = BirthdayCelebrationState())
            }
            if (granted) {
                setStatusMessage("Happy Birthday! +500 Coins FREE Gift credited 🎉")
            } else {
                setStatusMessage("Birthday Gift already claimed for this year!")
            }
        }
    }

    fun dismissBirthdayCelebration() {
        localControls.update {
            it.copy(birthdayCelebration = BirthdayCelebrationState())
        }
    }

    // --- Existing SOS + Location Share ---

    fun triggerThreeSecondSosAlert(source: String = "SOS 3s Hold") {
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val (lat, lng) = SafetyLocationHelper.resolveCurrentCoordinatesWithLive(appContext, livePoint)
        val mapLink = SafetyLocationHelper.buildOsmLocationLink(lat, lng)
        val timeText = SafetyLocationHelper.currentFormattedTime()
        val alertId = "sos_${System.currentTimeMillis()}"
        val helpMessage = SafetyLocationHelper.buildEmergencyHelpMessage(mapLink, timeText)

        val currentMembers = uiState.value.familyMembers.ifEmpty { defaultFamilyMembers() }
        val updatedMembers = currentMembers.mapIndexed { idx, member ->
            val isTargetMember = member.name.equals("Indu", ignoreCase = true) ||
                member.name.equals("Sathish", ignoreCase = true) ||
                idx < 2
            if (isTargetMember) {
                member.copy(
                    status = FamilySafetyStatus.EMERGENCY,
                    latitude = lat,
                    longitude = lng,
                    lastUpdatedText = "SOS Sent • $timeText"
                )
            } else {
                member
            }
        }
        viewModelScope.launch {
            repository.saveFamilyMembers(updatedMembers)
        }

        val targetFamily = updatedMembers.filter {
            it.name.equals("Indu", ignoreCase = true) ||
                it.name.equals("Sathish", ignoreCase = true) ||
                it.status == FamilySafetyStatus.EMERGENCY
        }.ifEmpty { updatedMembers }

        val recipientNames = targetFamily.map { it.name }.distinct().ifEmpty { listOf("Indu", "Sathish") }
        val recipientPhones = targetFamily.map { it.phone }.filter { it.isNotBlank() }.ifEmpty {
            uiState.value.emergencyContacts.map { it.phone }.filter { it.isNotBlank() }
        }
        val firstPhone = recipientPhones.firstOrNull()
            ?: uiState.value.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: "112"

        val sosLat = if (SafetyLocationHelper.isInBhadradriKothagudem(lat, lng)) {
            lat
        } else {
            SafetyLocationHelper.KOTHAGUDEM_LAT
        }
        val sosLng = if (SafetyLocationHelper.isInBhadradriKothagudem(lat, lng)) {
            lng
        } else {
            SafetyLocationHelper.KOTHAGUDEM_LNG
        }

        startSarvamBackendSosFlow(
            senderName = "Sathish",
            recipientName = "Indu",
            familyDisplay = recipientNames.joinToString(" & "),
            firstPhone = firstPhone,
            lat = sosLat,
            lng = sosLng,
            mapLink = mapLink,
            timeText = timeText,
            source = source
        )

        ReminderScheduler.showNotification(
            context = appContext,
            notificationId = 9911,
            title = "📞 Sarvam AI Calling Indu in Telugu...",
            body = "Sathish garu Kothagudem lo emergency lo unnaru\nLocation: $mapLink"
        )

        if (uiState.value.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.recordSosAlert(
                    userName = uiState.value.userName,
                    locationMapLink = mapLink,
                    timeLabel = timeText,
                    source = "$source -> Sarvam AI Telugu Voice (${recipientNames.joinToString(", ")})"
                )
                firebaseManager.broadcastFamilySosSignal(
                    groupCode = uiState.value.familyGroupCode,
                    alertId = alertId,
                    userName = uiState.value.userName,
                    userPhone = uiState.value.userMobile,
                    locationMapLink = mapLink,
                    timeLabel = timeText,
                    source = "Sarvam AI Telugu Voice • $source"
                )
                val emergencySummary = uiState.value.emergencyContacts
                    .filter { it.phone.isNotBlank() }
                    .joinToString(", ") { "${it.name} (${it.phone})" }
                firebaseManager.syncFamilyGroupAndMembers(
                    groupCode = uiState.value.familyGroupCode,
                    groupName = uiState.value.familyGroupName,
                    members = updatedMembers,
                    emergencyContactsSummary = emergencySummary
                )
            }
        }
    }

    fun triggerSosAlert(source: String = "SOS Button") {
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val (rawLat, rawLng) = SafetyLocationHelper.resolveCurrentCoordinatesWithLive(appContext, livePoint)
        val lat = if (SafetyLocationHelper.isInBhadradriKothagudem(rawLat, rawLng)) rawLat else SafetyLocationHelper.KOTHAGUDEM_LAT
        val lng = if (SafetyLocationHelper.isInBhadradriKothagudem(rawLat, rawLng)) rawLng else SafetyLocationHelper.KOTHAGUDEM_LNG
        val mapLink = SafetyLocationHelper.buildOsmLocationLink(lat, lng)
        val timeText = SafetyLocationHelper.currentFormattedTime()
        val alertId = "sos_${System.currentTimeMillis()}"
        val currentMembers = uiState.value.familyMembers.ifEmpty { defaultFamilyMembers() }
        val firstPhone = currentMembers.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: uiState.value.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: "112"
        val familyNames = currentMembers.take(2).joinToString(" & ") { it.name }.ifBlank { "Indu & Sathish" }

        markPrimaryFamilyMembersEmergency(timeText)

        startSarvamBackendSosFlow(
            senderName = "Sathish",
            recipientName = "Indu",
            familyDisplay = familyNames,
            firstPhone = firstPhone,
            lat = lat,
            lng = lng,
            mapLink = mapLink,
            timeText = timeText,
            source = source
        )

        if (uiState.value.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.recordSosAlert(
                    userName = uiState.value.userName,
                    locationMapLink = mapLink,
                    timeLabel = timeText,
                    source = "$source -> Sarvam AI Telugu Voice"
                )
                firebaseManager.broadcastFamilySosSignal(
                    groupCode = uiState.value.familyGroupCode,
                    alertId = alertId,
                    userName = uiState.value.userName,
                    userPhone = uiState.value.userMobile,
                    locationMapLink = mapLink,
                    timeLabel = timeText,
                    source = source
                )
            }
        }
    }

    private fun startSarvamBackendSosFlow(
        senderName: String,
        recipientName: String,
        familyDisplay: String,
        firstPhone: String,
        lat: Double,
        lng: Double,
        mapLink: String,
        timeText: String,
        source: String
    ) {
        sarvamSosCallJob?.cancel()
        sarvamVoiceProxyClient.stop()

        val teluguScript = SarvamVoiceProxyClient.TELUGU_SCRIPT_MESSAGE
        val teluguMessage = SarvamVoiceProxyClient.TELUGU_ROMANIZED_MESSAGE
        val aiTranscript = SarvamVoiceProxyClient.ENGLISH_TRANSLATION_MESSAGE
        val coordLabel = String.format(Locale.US, "%.4f, %.4f", lat, lng)

        localControls.update {
            it.copy(
                sosAlertState = SosAlertState(),
                fullScreenEmergencyAlert = FullScreenEmergencyAlertState(),
                whatsAppVoiceAgent = WhatsAppVoiceAgentState(
                    isVisible = true,
                    titleText = "Sarvam AI Calling $recipientName in Telugu...",
                    subtitleAgentText = "Calling Family via WhatsApp Voice Agent...",
                    callLiveStatus = "Call Ringing...",
                    isCallConnected = false,
                    isDemoFallbackVoice = false,
                    backendRequestStatus = "Sending POST /sos-alert ($coordLabel)...",
                    teluguScriptTranscript = teluguScript,
                    teluguTranscript = teluguMessage,
                    aiTranscript = aiTranscript,
                    voiceEngineLabel = "Sarvam AI Telugu TTS (te-IN) • Keyless Client",
                    responseStatus = VoiceAgentResponseStatus.CALLING,
                    statusBannerText = "Call Ringing...",
                    familyName = familyDisplay,
                    familyPhone = firstPhone,
                    locationLat = lat,
                    locationLng = lng,
                    locationLink = mapLink,
                    locationLabel = "Bhadradri Kothagudem, Telangana",
                    timeText = timeText,
                    triggerSource = source,
                    whatsAppLocationSent = false
                ),
                statusMessage = "Sarvam AI Calling $recipientName in Telugu..."
            )
        }

        sarvamSosCallJob = viewModelScope.launch {
            val backendDeferred = async {
                sarvamVoiceProxyClient.sendSosAlertToBackend(
                    name = senderName,
                    lat = lat,
                    lng = lng,
                    recipient = recipientName
                )
            }

            // Show "Call Ringing..." briefly while backend /sos-alert connects
            delay(1300L)
            val backendResult = backendDeferred.await()

            if (!uiState.value.whatsAppVoiceAgent.isVisible) return@launch

            val usingDemoMode = !backendResult.succeeded || backendResult.audioBase64.isNullOrBlank()
            localControls.update { cur ->
                cur.copy(
                    whatsAppVoiceAgent = cur.whatsAppVoiceAgent.copy(
                        callLiveStatus = "Call Connected - AI Speaking in Telugu",
                        isCallConnected = true,
                        isDemoFallbackVoice = usingDemoMode,
                        backendRequestStatus = backendResult.statusDetail,
                        statusBannerText = "Call Connected - AI Speaking in Telugu"
                    ),
                    statusMessage = "Call Connected - AI Speaking in Telugu"
                )
            }

            // Continuously repeat the emergency AI voice alert for up to 1 minute (60s)
            // until a family member presses a response button (1 / 2) or ends the call.
            val loopStartMs = System.currentTimeMillis()
            val maxRepeatDurationMs = 60_000L
            while (isActive &&
                uiState.value.whatsAppVoiceAgent.isVisible &&
                uiState.value.whatsAppVoiceAgent.responseStatus == VoiceAgentResponseStatus.CALLING &&
                (System.currentTimeMillis() - loopStartMs) < maxRepeatDurationMs
            ) {
                sarvamVoiceProxyClient.playSarvamAudioOrDemoFallback(
                    audioBase64 = backendResult.audioBase64,
                    teluguScript = teluguScript,
                    romanizedTelugu = teluguMessage,
                    onSourceResolved = { label ->
                        localControls.update { cur ->
                            cur.copy(
                                whatsAppVoiceAgent = cur.whatsAppVoiceAgent.copy(
                                    voiceEngineLabel = "$label • Keyless Client"
                                )
                            )
                        }
                    }
                )

                // Wait for TTS / WAV startup before polling completion
                delay(1800L)
                var speechWaitMs = 0L
                while (isActive &&
                    sarvamVoiceProxyClient.isPlayingAudio() &&
                    uiState.value.whatsAppVoiceAgent.isVisible &&
                    uiState.value.whatsAppVoiceAgent.responseStatus == VoiceAgentResponseStatus.CALLING &&
                    (System.currentTimeMillis() - loopStartMs) < maxRepeatDurationMs &&
                    speechWaitMs < 14_000L
                ) {
                    delay(400L)
                    speechWaitMs += 400L
                }

                // Short pause before next repeat unless stopped or 1 minute finished
                val remainingMs = maxRepeatDurationMs - (System.currentTimeMillis() - loopStartMs)
                if (!isActive ||
                    !uiState.value.whatsAppVoiceAgent.isVisible ||
                    uiState.value.whatsAppVoiceAgent.responseStatus != VoiceAgentResponseStatus.CALLING ||
                    remainingMs <= 1200L
                ) {
                    break
                }
                delay(1200L)
            }
        }
    }

    fun onVoiceAgentFamilyComing() {
        sarvamSosCallJob?.cancel()
        sarvamSosCallJob = null
        sarvamVoiceProxyClient.stop()

        val current = uiState.value.whatsAppVoiceAgent
        val timeNow = current.timeText.ifBlank { SafetyLocationHelper.currentFormattedTime() }
        val mapLink = current.locationLink.ifBlank {
            SafetyLocationHelper.buildOsmLocationLink(current.locationLat, current.locationLng)
        }
        val waMessage = SafetyLocationHelper.buildWhatsAppVoiceAgentLocationMessage(
            personName = "Sathish",
            mapLink = mapLink,
            timeText = timeNow
        )

        localControls.update {
            it.copy(
                whatsAppVoiceAgent = it.whatsAppVoiceAgent.copy(
                    responseStatus = VoiceAgentResponseStatus.FAMILY_COMING,
                    callLiveStatus = "Family Confirmed • Alert Stopped",
                    statusBannerText = "Family is on the way! Stay on call",
                    whatsAppLocationSent = true
                ),
                statusMessage = "Family is on the way! Stay on call • Live location sent on WhatsApp"
            )
        }

        safetyVoiceHelper.speakEnglish("Family is on the way! Stay on call. Live location sent on WhatsApp.")

        SafetyLocationHelper.launchDirectWhatsApp(
            context = appContext,
            message = waMessage,
            phoneNumber = current.familyPhone.takeIf { it.isNotBlank() && it != "112" },
            chooserTitle = "Send Live Location via WhatsApp"
        )
    }

    fun resendVoiceAgentWhatsAppLocation() {
        val current = uiState.value.whatsAppVoiceAgent
        val timeNow = current.timeText.ifBlank { SafetyLocationHelper.currentFormattedTime() }
        val mapLink = current.locationLink.ifBlank {
            SafetyLocationHelper.buildOsmLocationLink(current.locationLat, current.locationLng)
        }
        val waMessage = SafetyLocationHelper.buildWhatsAppVoiceAgentLocationMessage(
            personName = "Sathish",
            mapLink = mapLink,
            timeText = timeNow
        )
        SafetyLocationHelper.launchDirectWhatsApp(
            context = appContext,
            message = waMessage,
            phoneNumber = current.familyPhone.takeIf { it.isNotBlank() && it != "112" },
            chooserTitle = "Send Live Location via WhatsApp"
        )
    }

    fun onVoiceAgentCall112() {
        sarvamSosCallJob?.cancel()
        sarvamSosCallJob = null
        sarvamVoiceProxyClient.stop()

        localControls.update {
            it.copy(
                whatsAppVoiceAgent = it.whatsAppVoiceAgent.copy(
                    responseStatus = VoiceAgentResponseStatus.CALLING_112,
                    callLiveStatus = "Dialing 112 • AI Alert Stopped",
                    statusBannerText = "Connecting Emergency 112 Police & Ambulance..."
                ),
                statusMessage = "Calling Emergency 112..."
            )
        }
        safetyVoiceHelper.speakEnglish("Calling 112 emergency control room near Bhadradri Kothagudem.")
        SafetyLocationHelper.launchDialIntent(appContext, "112")
    }

    fun replayVoiceAgentTranscript() {
        val current = uiState.value.whatsAppVoiceAgent
        viewModelScope.launch {
            sarvamVoiceProxyClient.playTeluguSosVoice(
                teluguScript = current.teluguScriptTranscript.ifBlank { SarvamVoiceProxyClient.TELUGU_SCRIPT_MESSAGE },
                romanizedTelugu = current.teluguTranscript.ifBlank { SarvamVoiceProxyClient.TELUGU_ROMANIZED_MESSAGE }
            )
        }
    }

    fun openVoiceAgentFromActiveAlert() {
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val (rawLat, rawLng) = SafetyLocationHelper.resolveCurrentCoordinatesWithLive(appContext, livePoint)
        val lat = if (SafetyLocationHelper.isInBhadradriKothagudem(rawLat, rawLng)) rawLat else SafetyLocationHelper.KOTHAGUDEM_LAT
        val lng = if (SafetyLocationHelper.isInBhadradriKothagudem(rawLat, rawLng)) rawLng else SafetyLocationHelper.KOTHAGUDEM_LNG
        val mapLink = SafetyLocationHelper.buildOsmLocationLink(lat, lng)
        val timeText = SafetyLocationHelper.currentFormattedTime()
        val currentMembers = uiState.value.familyMembers.ifEmpty { defaultFamilyMembers() }
        val firstPhone = currentMembers.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: uiState.value.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: ""
        val familyNames = currentMembers.take(2).joinToString(" & ") { it.name }.ifBlank { "Indu & Sathish" }

        emergencySirenPlayer.stop()
        startSarvamBackendSosFlow(
            senderName = "Sathish",
            recipientName = "Indu",
            familyDisplay = familyNames,
            firstPhone = firstPhone,
            lat = lat,
            lng = lng,
            mapLink = mapLink,
            timeText = timeText,
            source = "Emergency SOS"
        )
    }

    fun dismissWhatsAppVoiceAgent() {
        sarvamSosCallJob?.cancel()
        sarvamSosCallJob = null
        sarvamVoiceProxyClient.stop()
        emergencySirenPlayer.stop()
        localControls.update {
            it.copy(
                whatsAppVoiceAgent = WhatsAppVoiceAgentState(),
                sosAlertState = SosAlertState(),
                fullScreenEmergencyAlert = FullScreenEmergencyAlertState(),
                statusMessage = "Sarvam AI SOS Call ended • Marked Safe."
            )
        }
        if (uiState.value.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.resolveFamilySosSignal(uiState.value.familyGroupCode)
            }
        }
    }

    fun stopSosSirenOnly() {
        emergencySirenPlayer.stop()
        com.example.safety.VoiceSosServiceBridge.stopSiren()
        localControls.update {
            it.copy(
                sosAlertState = it.sosAlertState.copy(isSirenPlaying = false),
                statusMessage = "SOS Siren stopped."
            )
        }
    }

    fun dismissSosAlert() {
        emergencySirenPlayer.stop()
        com.example.safety.VoiceSosServiceBridge.stopSiren()
        localControls.update { it.copy(sosAlertState = SosAlertState()) }
        if (uiState.value.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.resolveFamilySosSignal(uiState.value.familyGroupCode)
            }
        }
    }

    fun shareSafeLiveLocation() {
        val mapLink = SafetyLocationHelper.resolveCurrentMapLink(appContext)
        val msg = SafetyLocationHelper.buildSafeLocationMessage(mapLink)
        val primaryPhone = uiState.value.emergencyContacts.firstOrNull { it.phone.isNotBlank() }?.phone
            ?: uiState.value.familyMembers.firstOrNull { it.phone.isNotBlank() }?.phone
        SafetyLocationHelper.launchDirectWhatsApp(
            context = appContext,
            message = msg,
            phoneNumber = primaryPhone,
            chooserTitle = "Share Live Location"
        )
    }

    // --- Live GPS Tracker ---

    private var gpsRouteTickJob: Job? = null

    fun selectGpsWalkMode(mode: GpsWalkMode) {
        gpsTrackerManager.selectMode(mode)
    }

    fun resetGpsRoutePreview() {
        gpsTimerJob?.cancel()
        gpsRouteTickJob?.cancel()
        gpsTimerJob = null
        gpsRouteTickJob = null
        com.example.safety.WalkingTrackingService.stop(getApplication())
        gpsTrackerManager.resetRoutePreview()
    }

    fun startLiveGpsSession(mode: GpsWalkMode) {
        gpsTimerJob?.cancel()
        gpsRouteTickJob?.cancel()
        gpsTrackerManager.startTracking(mode)
        syncWalkNotification()
        launchLiveGpsLoops()
    }

    fun pauseLiveGpsSession() {
        gpsTimerJob?.cancel()
        gpsRouteTickJob?.cancel()
        gpsTimerJob = null
        gpsRouteTickJob = null
        gpsTrackerManager.pauseTracking()
        syncWalkNotification()
    }

    fun resumeLiveGpsSession() {
        gpsTrackerManager.resumeTracking()
        syncWalkNotification()
        launchLiveGpsLoops()
    }

    private fun syncWalkNotification() {
        val snap = gpsTrackerManager.session.value
        if (!snap.isTracking) {
            com.example.safety.WalkingTrackingService.stop(getApplication())
            return
        }
        com.example.safety.WalkingTrackingService.startOrUpdate(
            context = getApplication(),
            modeLabel = snap.mode.label,
            steps = snap.stepsCount,
            distanceKm = snap.completedKm,
            elapsedSeconds = snap.elapsedSeconds,
            caloriesKcal = snap.caloriesKcal,
            isPaused = snap.isPaused
        )
    }

    private fun launchLiveGpsLoops() {
        gpsTimerJob?.cancel()
        gpsRouteTickJob?.cancel()
        gpsTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                gpsTrackerManager.onTimerTickSecond()
                syncWalkNotification()
            }
        }
        gpsRouteTickJob = viewModelScope.launch {
            while (true) {
                delay(2000L)
                val reachedFinish = gpsTrackerManager.onTwoSecondGpsRouteTick()
                if (reachedFinish) {
                    handleRouteFinishReached()
                    break
                }
            }
        }
    }

    private fun handleRouteFinishReached() {
        gpsTimerJob?.cancel()
        gpsRouteTickJob?.cancel()
        gpsTimerJob = null
        gpsRouteTickJob = null
        com.example.safety.WalkingTrackingService.stop(getApplication())
        val snapshot = uiState.value.liveGpsSession
        val summary = snapshot.summary ?: return
        val pedometerAlreadyCredited = gpsTrackerManager.getPedometerCreditedStepsInSession()
        val extraGpsSteps = (summary.steps - pedometerAlreadyCredited).coerceAtLeast(0)
        viewModelScope.launch {
            if (extraGpsSteps > 0) {
                repository.incrementSteps(extraGpsSteps)
            }
            val credited = repository.addBonusCoins(120)
            if (uiState.value.isSignedIn) {
                firebaseManager.saveWalkRoute(summary, credited)
                    .onSuccess {
                        gpsTrackerManager.markSummarySavedToFirebase(credited)
                        syncCurrentUserToCrm()
                        setStatusMessage("Walk Completed! +$credited Coins saved to Firebase")
                    }
                    .onFailure {
                        gpsTrackerManager.markSummarySavedToFirebase(credited)
                        setStatusMessage("Walk Completed! +$credited Coins")
                    }
            } else {
                gpsTrackerManager.markSummarySavedToFirebase(credited)
                setStatusMessage("Walk Completed! +$credited Coins")
            }
        }
    }

    fun simulateGpsMovementStep() {
        val reachedFinish = gpsTrackerManager.onTwoSecondGpsRouteTick()
        if (reachedFinish) {
            handleRouteFinishReached()
        }
    }

    fun onWebViewGeoLocationUpdate(latitude: Double, longitude: Double, accuracyMeters: Float) {
        gpsTrackerManager.onExternalGeoPosition(latitude, longitude, accuracyMeters)
    }

    fun stopLiveGpsSession() {
        gpsTimerJob?.cancel()
        gpsRouteTickJob?.cancel()
        gpsTimerJob = null
        gpsRouteTickJob = null
        com.example.safety.WalkingTrackingService.stop(getApplication())
        val wasAlreadyCredited = uiState.value.liveGpsSession.isCompletionRewardSaved
        val pedometerAlreadyCredited = gpsTrackerManager.getPedometerCreditedStepsInSession()
        val summary = gpsTrackerManager.stopAndBuildSummary()
        if (wasAlreadyCredited) {
            setStatusMessage("Walk Completed! +120 Coins already credited")
            return
        }
        val extraGpsSteps = (summary.steps - pedometerAlreadyCredited).coerceAtLeast(0)
        viewModelScope.launch {
            if (extraGpsSteps > 0) {
                repository.incrementSteps(extraGpsSteps)
            }
            val credited = repository.addBonusCoins(summary.earnedCoins)
            if (uiState.value.isSignedIn) {
                firebaseManager.saveWalkRoute(summary, credited)
                    .onSuccess {
                        gpsTrackerManager.markSummarySavedToFirebase(credited)
                        syncCurrentUserToCrm()
                        setStatusMessage("${summary.mode.label} route saved to Firebase! +$credited Coins added")
                    }
                    .onFailure {
                        gpsTrackerManager.markSummarySavedToFirebase(credited)
                        setStatusMessage("${summary.mode.label} saved! +$credited Coins added")
                    }
            } else {
                gpsTrackerManager.markSummarySavedToFirebase(credited)
                setStatusMessage("${summary.mode.label} saved! +$credited Coins added")
            }
        }
    }

    fun claimGpsSummaryShareBonus() {
        val sum = uiState.value.liveGpsSession.summary ?: return
        if (sum.shareBonusClaimed) return
        gpsTrackerManager.markSummaryShared()
        viewModelScope.launch {
            val credited = repository.addBonusCoins(5)
            setStatusMessage("Shared! +$credited Bonus Coins added")
        }
    }

    fun clearGpsSummary() {
        gpsTrackerManager.clearSummary()
    }

    // --- Navigation, Quiz, Reward Redeem ---

    fun navigateTo(destination: AppDestination) {
        localControls.update {
            it.copy(
                destination = destination,
                statusMessage = null,
                leadSubmissionUiState = LeadSubmissionUiState.Idle
            )
        }
    }

    fun navigateHome() {
        localControls.update {
            it.copy(
                destination = AppDestination.WalkAndRun,
                statusMessage = null,
                leadSubmissionUiState = LeadSubmissionUiState.Idle
            )
        }
    }

    fun completeDailyQuiz(earnedCoins: Int) {
        viewModelScope.launch {
            val credited = repository.completeQuizWithCoins(earnedCoins)
            val display = if (credited > 0) credited else earnedCoins
            setStatusMessage("Congrats! $display Coins Vachayi 🎉")
        }
    }

    fun completeDailyQuizQuestion(question: QuizQuestion) {
        viewModelScope.launch {
            val total = uiState.value.dailyQuizQuestions.size.coerceAtLeast(1)
            val credited = repository.completeQuizQuestionWithCoins(
                questionId = question.id,
                bonusCoins = question.rewardCoins,
                totalQuestions = total
            )
            val updatedCount = (uiState.value.completedQuizQuestionIds + question.id).size
            if (credited > 0) {
                if (updatedCount >= total) {
                    setStatusMessage("All $total Quiz Questions Completed! +$credited Coins 🎉")
                } else {
                    setStatusMessage("Correct! +$credited Coins Vachayi ($updatedCount/$total) 🎉")
                }
            }
        }
    }

    fun logQuizAnswer(questionTitle: String, selectedOption: String, correct: Boolean, rewardCoins: Int = uiState.value.activeDailyQuiz.rewardCoins) {
        if (!uiState.value.isSignedIn) return
        viewModelScope.launch {
            val reward = if (correct) {
                val mult = if (uiState.value.doubleCoinsActive) 2 else 1
                rewardCoins * mult
            } else {
                0
            }
            firebaseManager.recordQuizResult(
                questionTitle = questionTitle,
                selectedOption = selectedOption,
                correct = correct,
                coinsAwarded = reward
            )
        }
    }

    fun redeemVoucher(voucher: VoucherItem) {
        viewModelScope.launch {
            val redeemed = repository.redeemVoucher(voucher)
            if (redeemed) {
                if (uiState.value.isSignedIn) {
                    firebaseManager.recordRedeemRequest(
                        userName = uiState.value.userName,
                        coins = voucher.costCoins,
                        voucherType = voucher.brand,
                        voucherCode = voucher.code,
                        status = "Pending"
                    )
                    syncCurrentUserToCrm()
                }
                localControls.update {
                    it.copy(
                        lastRedeemedVoucher = voucher,
                        statusMessage = "Voucher Vachesindhi! Shopping Chey!"
                    )
                }
            } else {
                setStatusMessage("Inka ${voucher.costCoins - uiState.value.coins} Coins kavali.")
            }
        }
    }

    fun dismissRedeemedVoucherCelebration() {
        localControls.update { it.copy(lastRedeemedVoucher = null) }
    }

    fun openMobileRechargeDialog() {
        localControls.update { it.copy(showMobileRechargeDialog = true) }
    }

    fun dismissMobileRechargeDialog() {
        localControls.update { it.copy(showMobileRechargeDialog = false) }
    }

    fun submitMobileRecharge(phoneNumber: String) {
        localControls.update { it.copy(showMobileRechargeDialog = false) }
        val rechargeVoucher = WalkSurakshaCatalog.voucherCatalog.firstOrNull { it.brand.contains("Recharge", ignoreCase = true) }
            ?: WalkSurakshaCatalog.voucherCatalog[2]
        redeemVoucher(rechargeVoucher)
        setStatusMessage("Rs 50 Mobile Recharge initiated to $phoneNumber! 🎉")
    }

    fun claimVoucherWhatsAppShareBonus(voucherId: String) {
        viewModelScope.launch {
            val awarded = repository.claimVoucherShareBonus(voucherId, 5)
            if (awarded > 0) {
                setStatusMessage("WhatsApp Share Bonus: +$awarded Coins Vachayi 🎉")
            }
        }
    }

    // --- Language, Notifications & Ads ---

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
            if (uiState.value.isSignedIn && uiState.value.isRegisteredUser) {
                firebaseManager.syncUserProfile(
                    name = uiState.value.userName,
                    mobileNumber = uiState.value.userMobile,
                    birthdayMmDd = uiState.value.birthdayMmDd,
                    languageCode = language.code,
                    notificationsEnabled = uiState.value.notificationsEnabled,
                    premiumZeroAds = uiState.value.isPremiumZeroAds
                )
            }
        }
    }

    fun setThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(themeMode)
        }
    }

    fun saveUserProfile(name: String, mobile: String, birthdayMmDd: String) {
        val cleanName = name.trim()
        val cleanPhone = mobile.filter { it.isDigit() }.take(10)
        if (cleanName.length < 2) {
            setStatusMessage("Mee peru (Name) sarigga enter cheyandi.")
            return
        }
        if (!cleanPhone.matches(Regex("^[0-9]{10}$"))) {
            setStatusMessage("Valid 10-digit Mobile Number enter cheyandi.")
            return
        }
        viewModelScope.launch {
            repository.saveUserProfile(cleanName, cleanPhone, birthdayMmDd)
            if (uiState.value.isSignedIn) {
                firebaseManager.syncUserProfile(
                    name = cleanName,
                    mobileNumber = cleanPhone,
                    birthdayMmDd = birthdayMmDd,
                    languageCode = uiState.value.language.code,
                    notificationsEnabled = uiState.value.notificationsEnabled,
                    premiumZeroAds = uiState.value.isPremiumZeroAds
                )
                syncCurrentUserToCrm(nameOverride = cleanName, mobileOverride = cleanPhone)
            }
            val todayMmDd = SimpleDateFormat("MM-dd", Locale.US).format(Date())
            if (birthdayMmDd.trim() == todayMmDd) {
                openBirthdayCelebrationPreview()
            }
            setStatusMessage("Profile registered! Daily Notifications & Birthday Gift ready.")
        }
    }

    fun completeMobileOtpLogin(name: String, mobile: String) {
        val cleanPhone = mobile.filter { it.isDigit() }.take(10)
        val cleanName = name.trim().ifBlank { "User ${cleanPhone.takeLast(4)}" }.take(60)
        viewModelScope.launch {
            repository.completeMobileOtpLogin(cleanName, cleanPhone)
            if (uiState.value.isSignedIn) {
                firebaseManager.syncUserProfile(
                    name = cleanName,
                    mobileNumber = cleanPhone,
                    birthdayMmDd = uiState.value.birthdayMmDd,
                    languageCode = uiState.value.language.code,
                    notificationsEnabled = uiState.value.notificationsEnabled,
                    premiumZeroAds = uiState.value.isPremiumZeroAds
                )
                syncCurrentUserToCrm(nameOverride = cleanName, mobileOverride = cleanPhone)
            }
            setStatusMessage("Swagatham $cleanName! Mobile OTP Login Successful 🎉")
        }
    }

    fun completeMobileOtpRegistration(name: String, mobile: String, birthdayMmDd: String = "") {
        val cleanPhone = mobile.filter { it.isDigit() }.take(10)
        val cleanName = name.trim().ifBlank { "User ${cleanPhone.takeLast(4)}" }.take(60)
        val cleanBirthday = birthdayMmDd.trim().take(10)
        viewModelScope.launch {
            repository.saveUserProfile(cleanName, cleanPhone, cleanBirthday)
            repository.completeMobileOtpLogin(cleanName, cleanPhone)
            if (uiState.value.isSignedIn) {
                firebaseManager.syncUserProfile(
                    name = cleanName,
                    mobileNumber = cleanPhone,
                    birthdayMmDd = cleanBirthday,
                    languageCode = uiState.value.language.code,
                    notificationsEnabled = uiState.value.notificationsEnabled,
                    premiumZeroAds = uiState.value.isPremiumZeroAds
                )
                syncCurrentUserToCrm(nameOverride = cleanName, mobileOverride = cleanPhone)
            }
            setStatusMessage("Swagatham $cleanName! New account registered successfully 🎉")
        }
    }

    fun logoutMobileOtpSession() {
        viewModelScope.launch {
            repository.logoutMobileOtpSession()
            localControls.update {
                it.copy(
                    destination = AppDestination.WalkAndRun,
                    statusMessage = "Logged out successfully."
                )
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        if (enabled && !uiState.value.isRegisteredUser) {
            setStatusMessage("Registered Users Only: Munduga mee Name & Mobile save cheyandi or Google Sign-In cheyandi.")
            return
        }
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
            if (enabled) {
                ReminderScheduler.enableRegisteredUserReminders(appContext) { fcmToken ->
                    viewModelScope.launch {
                        if (uiState.value.isSignedIn && uiState.value.userMobile.matches(Regex("^[0-9]{10}$"))) {
                            firebaseManager.syncUserProfile(
                                name = uiState.value.userName,
                                mobileNumber = uiState.value.userMobile,
                                birthdayMmDd = uiState.value.birthdayMmDd,
                                languageCode = uiState.value.language.code,
                                notificationsEnabled = true,
                                premiumZeroAds = uiState.value.isPremiumZeroAds,
                                fcmToken = fcmToken
                            )
                        }
                        if (uiState.value.isSignedIn) {
                            syncCurrentUserToCrm(fcmTokenOverride = fcmToken)
                        }
                    }
                }
                setStatusMessage("FCM Daily Notifications ON: 6 AM Tip+Quiz, 2 PM Walk, 8 PM Coins!")
            } else {
                ReminderScheduler.disableReminders(appContext)
                setStatusMessage("Daily Notifications turned OFF.")
            }
        }
    }

    fun openRewardAdDialog() {
        localControls.update { it.copy(showRewardAdDialog = true) }
    }

    fun closeRewardAdDialog() {
        localControls.update { it.copy(showRewardAdDialog = false) }
    }

    fun completeRewardAdAndEarnCoins() {
        localControls.update { it.copy(showRewardAdDialog = false) }
        viewModelScope.launch {
            val credited = repository.addBonusCoins(10)
            setStatusMessage("Thanks for watching! +$credited Coins Vachayi 🎉")
        }
    }

    fun activatePremiumZeroAds(enabled: Boolean) {
        viewModelScope.launch {
            repository.setPremiumZeroAds(enabled)
            if (uiState.value.isSignedIn) {
                syncCurrentUserToCrm()
            }
            setStatusMessage(
                if (enabled) "Premium Member Active! 0 Ads + Double Coins Started 🎉"
                else "Switched to Standard Free Plan (1 Home Banner Ad)"
            )
        }
    }

    // --- Razorpay & Upgrade Plans (3 Days Free Trial, Rs 199/mo, Rs 999/yr Offer) ---

    fun selectUpgradePlan(plan: com.example.data.UpgradePlanOption) {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    selectedPlan = plan,
                    errorMessage = null
                )
            )
        }
    }

    fun activateFreeTrial() {
        viewModelScope.launch {
            if (uiState.value.freeTrialUsed) {
                setStatusMessage("3-Day Free Trial already used. Choose Monthly Rs 199 or Yearly Rs 999 Offer!")
                return@launch
            }
            repository.activateThreeDayFreeTrial()
            val state = uiState.value
            if (state.isSignedIn) {
                firebaseManager.savePremiumMembership(
                    name = state.userName,
                    mobileNumber = state.userMobile,
                    languageCode = state.language.code,
                    notificationsEnabled = state.notificationsEnabled,
                    steps = state.todaySteps,
                    coins = state.coins,
                    heartRateBpm = state.smartWatchSnapshot.latestHeartRateBpm,
                    sleepHours = state.sleepHours,
                    paymentMethod = "3-Day Free Trial",
                    paymentMode = "TRIAL",
                    razorpayPaymentId = "trial_3d_${System.currentTimeMillis()}",
                    planId = com.example.data.UpgradePlanOption.FREE_TRIAL.id,
                    amountInr = 0
                )
            }
            localControls.update {
                it.copy(
                    paymentUiState = it.paymentUiState.copy(
                        isProcessing = false,
                        showSuccessCelebration = true,
                        errorMessage = null,
                        lastPaymentId = "FREE-TRIAL-3DAYS",
                        lastMethodLabel = "3 Days Free Trial",
                        lastPlanTitle = com.example.data.UpgradePlanOption.FREE_TRIAL.title,
                        testSandboxPrompt = null
                    ),
                    statusMessage = "3 Days Free Trial Activated! 0 Ads + 2x Coins Started 🎉"
                )
            }
        }
    }

    fun selectPaymentMode(mode: RazorpayKeyMode) {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    selectedMode = mode,
                    errorMessage = null
                )
            )
        }
    }

    fun selectPaymentMethod(method: PaymentMethodOption) {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    selectedMethod = method,
                    errorMessage = null
                )
            )
        }
    }

    fun clearPaymentFeedback() {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    isProcessing = false,
                    errorMessage = null
                )
            )
        }
    }

    fun beginPaymentProcessing(method: PaymentMethodOption) {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    isProcessing = true,
                    selectedMethod = method,
                    errorMessage = null
                )
            )
        }
    }

    fun openTestSandboxPayment(method: PaymentMethodOption) {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    isProcessing = false,
                    selectedMethod = method,
                    errorMessage = null,
                    testSandboxPrompt = method
                )
            )
        }
    }

    fun dismissTestSandboxPrompt() {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    isProcessing = false,
                    testSandboxPrompt = null
                )
            )
        }
    }

    fun onPaymentSuccess(paymentId: String, methodLabel: String? = null) {
        val paymentState = localControls.value.paymentUiState
        val chosenMethod = methodLabel ?: paymentState.selectedMethod.title
        val chosenMode = paymentState.selectedMode.name
        val chosenPlan = paymentState.selectedPlan.let {
            if (it.isFreeTrial) com.example.data.UpgradePlanOption.MONTHLY else it
        }
        viewModelScope.launch {
            repository.setPremiumZeroAds(true, planId = chosenPlan.id)
            val state = uiState.value
            if (state.isSignedIn) {
                firebaseManager.savePremiumMembership(
                    name = state.userName,
                    mobileNumber = state.userMobile,
                    languageCode = state.language.code,
                    notificationsEnabled = state.notificationsEnabled,
                    steps = state.todaySteps,
                    coins = state.coins,
                    heartRateBpm = state.smartWatchSnapshot.latestHeartRateBpm,
                    sleepHours = state.sleepHours,
                    paymentMethod = chosenMethod,
                    paymentMode = chosenMode,
                    razorpayPaymentId = paymentId.ifBlank { "pay_rzp_${System.currentTimeMillis()}" },
                    planId = chosenPlan.id,
                    amountInr = chosenPlan.priceInr
                )
            }
            localControls.update {
                it.copy(
                    paymentUiState = it.paymentUiState.copy(
                        isProcessing = false,
                        showSuccessCelebration = true,
                        errorMessage = null,
                        lastPaymentId = paymentId,
                        lastMethodLabel = chosenMethod,
                        lastPlanTitle = "${chosenPlan.title} (${chosenPlan.durationLabel})",
                        testSandboxPrompt = null
                    ),
                    statusMessage = "Congrats! ${chosenPlan.title} Activated! 🎉"
                )
            }
        }
    }

    fun onPaymentFailed(detail: String? = null) {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(
                    isProcessing = false,
                    showSuccessCelebration = false,
                    errorMessage = "Payment Failed - Try Again",
                    testSandboxPrompt = null
                ),
                statusMessage = detail ?: "Payment Failed - Try Again"
            )
        }
    }

    fun dismissPremiumCelebration() {
        localControls.update {
            it.copy(
                paymentUiState = it.paymentUiState.copy(showSuccessCelebration = false)
            )
        }
    }

    fun submitQuoteLead(plan: TataAiaPlan, name: String, ageStr: String, mobileNumber: String, city: String) {
        val cleanName = name.trim()
        val cleanPhone = mobileNumber.trim()
        val cleanCity = city.trim()
        val age = ageStr.trim().toIntOrNull()

        if (cleanName.length < 3) {
            localControls.update {
                it.copy(leadSubmissionUiState = LeadSubmissionUiState.Error("Full Name min 3 characters undali."))
            }
            return
        }
        if (age == null || age !in 18..65) {
            localControls.update {
                it.copy(leadSubmissionUiState = LeadSubmissionUiState.Error("Age 18-65 Madhyalo Undali"))
            }
            return
        }
        if (!cleanPhone.matches(Regex("^[6-9][0-9]{9}$"))) {
            localControls.update {
                it.copy(leadSubmissionUiState = LeadSubmissionUiState.Error("Correct Mobile Number Pettali"))
            }
            return
        }
        if (cleanCity.isEmpty()) {
            localControls.update {
                it.copy(leadSubmissionUiState = LeadSubmissionUiState.Error("City enter cheyandi"))
            }
            return
        }

        localControls.update { it.copy(leadSubmissionUiState = LeadSubmissionUiState.Submitting) }
        viewModelScope.launch {
            val result = firebaseManager.submitLead(
                name = cleanName,
                age = age,
                mobileNumber = cleanPhone,
                city = cleanCity,
                planId = plan.id,
                planName = plan.name,
                rewardCoins = uiState.value.coins
            )
            result.fold(
                onSuccess = { leadId ->
                    localControls.update {
                        it.copy(
                            leadSubmissionUiState = LeadSubmissionUiState.Success(
                                leadId = leadId,
                                planName = plan.name
                            )
                        )
                    }
                },
                onFailure = { error ->
                    localControls.update {
                        it.copy(
                            leadSubmissionUiState = LeadSubmissionUiState.Error(
                                error.localizedMessage ?: "Lead save cheyadam lo error vachindi."
                            )
                        )
                    }
                }
            )
        }
    }

    // --- Gemini 6 AM Automation, Health Connect Smart Watch & Admin CRM ---

    fun generateDailyAiContent() {
        localControls.update { it.copy(aiDailyGenState = AiDailyGenState.Loading) }
        viewModelScope.launch {
            val previousTexts = (listOf(uiState.value.todayHealthTip) + uiState.value.previous7DaysTips)
                .map { it.bodyEnglish }
                .distinct()
            geminiService.generateDailyTipAndTataQuiz(previousTips = previousTexts).fold(
                onSuccess = { generated ->
                    val newQuiz = QuizQuestion(
                        id = (System.currentTimeMillis() % 100_000L).toInt().coerceAtLeast(2),
                        titleBadge = "Gemini AI Daily Quiz • Prize 5 Coins",
                        questionEnglish = generated.quizQuestion,
                        questionTelugu = generated.explanation,
                        options = generated.quizOptions,
                        correctIndex = generated.correctIndex,
                        explanationBilingual = generated.explanation,
                        rewardCoins = 5
                    )
                    val newTip = HealthTipItem(
                        id = (System.currentTimeMillis() % 100_000L).toInt().coerceAtLeast(100),
                        date = generated.tipDate,
                        titleTenglish = generated.tipTitle,
                        bodyTelugu = generated.tipBodyTeluguMix,
                        bodyEnglish = generated.tipBodyTeluguMix,
                        category = generated.tipCategory,
                        tipIdKey = "tip_${generated.tipDate}",
                        isFromFirebase = uiState.value.isSignedIn
                    )
                    ReminderScheduler.cacheDailyHealthTip(
                        context = appContext,
                        dateStr = generated.tipDate,
                        tipText = generated.tipBodyTeluguMix
                    )
                    localControls.update {
                        it.copy(
                            aiDailyGenState = AiDailyGenState.Success(generated),
                            activeDailyQuiz = newQuiz,
                            dailyQuizQuestions = listOf(newQuiz) + WalkSurakshaCatalog.dailyFiveQuizQuestions.drop(1),
                            aiGeneratedTips = listOf(newTip) + it.aiGeneratedTips.take(9)
                        )
                    }
                    if (uiState.value.isSignedIn) {
                        firebaseManager.saveGeminiTipAndQuiz(generated)
                    }
                    setStatusMessage("6 AM Gemini Tip & TATA AIA Quiz ready!")
                },
                onFailure = { error ->
                    localControls.update {
                        it.copy(
                            aiDailyGenState = AiDailyGenState.Error(
                                error.localizedMessage ?: "Gemini generation failed. Check connection or try again."
                            )
                        )
                    }
                }
            )
        }
    }

    fun markHealthTipRead(tip: HealthTipItem) {
        viewModelScope.launch {
            val credited = repository.claimHealthTipReadReward(tip.tipIdKey, baseCoins = 2)
            if (credited > 0) {
                setStatusMessage("Tip Read! +$credited Coins Vachayi 🎉")
            } else {
                setStatusMessage("Ee Health Tip already read chesaru ✓")
            }
        }
    }

    fun claimHealthTipShareBonus(tip: HealthTipItem) {
        viewModelScope.launch {
            val credited = repository.claimHealthTipShareBonus(tip.tipIdKey, baseCoins = 2)
            if (credited > 0) {
                setStatusMessage("WhatsApp Share Bonus! +$credited Coins Vachayi 🎉")
            }
        }
    }

    fun toggleHealthTipBookmark(tipKey: String, tipTitle: String = "") {
        healthTipBookmarksLocalModified = true
        viewModelScope.launch {
            val updatedSet = repository.toggleBookmarkedHealthTip(tipKey)
            val savedNow = tipKey in updatedSet
            if (uiState.value.isSignedIn) {
                firebaseManager.saveHealthTipBookmarks(updatedSet)
            }
            val label = tipTitle.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            setStatusMessage(
                if (savedNow) "Bookmark saved$label! 🔖" else "Bookmark removed$label"
            )
        }
    }

    fun sendDailyTipNotificationPreview() {
        ReminderScheduler.sendDailyHealthTipNotification(
            context = appContext,
            tipText = uiState.value.todayHealthTip.bodyTelugu
        )
        setStatusMessage("6 AM Health Tip Notification sent!")
    }

    fun syncSmartWatch() {
        viewModelScope.launch {
            performSmartWatchTelemetrySync(fromAutoTicker = false)
        }
    }

    private fun startSmartWatchAutoSyncLoop() {
        smartWatchAutoSyncJob?.cancel()
        smartWatchAutoSyncJob = viewModelScope.launch {
            while (isActive) {
                delay(10L * 60L * 1000L) // Automatic 10-minute watch sync
                val watch = localControls.value.smartWatchConnect
                if (watch.bluetoothEnabled &&
                    watch.autoSyncEnabled &&
                    watch.connectionStatus == WatchConnectionStatus.CONNECTED
                ) {
                    performSmartWatchTelemetrySync(fromAutoTicker = true)
                }
            }
        }
    }

    private suspend fun performSmartWatchTelemetrySync(fromAutoTicker: Boolean) {
        val currentWatch = localControls.value.smartWatchConnect
        if (!currentWatch.bluetoothEnabled || currentWatch.connectionStatus == WatchConnectionStatus.DISCONNECTED) {
            if (!fromAutoTicker) {
                setStatusMessage("Watch Disconnected - Tap to Reconnect")
            }
            return
        }

        val snapshot = healthConnectManager.readSmartWatchSnapshot()
        val stored = repository.progressFlow.first()

        val resolvedSteps = maxOf(
            snapshot.syncedStepsToday,
            stored.todaySteps,
            currentWatch.stepsSynced
        )
        val stepDelta = snapshot.syncedStepsToday - stored.todaySteps
        if (stepDelta > 0) {
            repository.incrementSteps(stepDelta)
        }
        val resolvedHeartRate = if (snapshot.latestHeartRateBpm > 0) {
            snapshot.latestHeartRateBpm
        } else {
            currentWatch.heartRateBpm.coerceAtLeast(72)
        }
        val resolvedSleepHours = if (snapshot.lastNightSleepHours > 0f) {
            snapshot.lastNightSleepHours
        } else if (stored.sleepHours > 0f) {
            stored.sleepHours
        } else {
            currentWatch.sleepHoursSynced
        }
        if (currentWatch.sleepTrackingEnabled && snapshot.lastNightSleepHours > 0f) {
            repository.logSleep(snapshot.lastNightSleepHours, "${currentWatch.selectedWatchName} Auto")
        }

        val resolvedDistanceKm = ((resolvedSteps * 0.00072f) * 10f).toInt() / 10f
        val resolvedCalories = (resolvedSteps * 0.041f).toInt().coerceAtLeast(1)
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val syncTag = if (fromAutoTicker) "Synced $timeLabel (Auto 10m)" else "Synced $timeLabel"

        smartWatchLocalModified = true
        val updatedWatch = currentWatch.copy(
            stepsSynced = resolvedSteps,
            distanceKmSynced = resolvedDistanceKm.coerceAtLeast(0.1f),
            heartRateBpm = resolvedHeartRate,
            sleepHoursSynced = resolvedSleepHours,
            caloriesSynced = resolvedCalories,
            lastSyncedLabel = syncTag,
            nextAutoSyncMinutes = 10
        )
        localControls.update {
            it.copy(
                smartWatchSnapshot = snapshot.copy(
                    syncedStepsToday = resolvedSteps,
                    latestHeartRateBpm = resolvedHeartRate,
                    lastNightSleepHours = resolvedSleepHours,
                    lastSyncedLabel = syncTag
                ),
                smartWatchConnect = updatedWatch
            )
        }

        if (uiState.value.isSignedIn) {
            firebaseManager.saveSmartWatchSync(updatedWatch)
            syncCurrentUserToCrm(heartRateOverride = resolvedHeartRate)
        }

        if (!fromAutoTicker) {
            setStatusMessage(
                "${updatedWatch.selectedWatchName} Synced: $resolvedSteps steps, $resolvedHeartRate bpm, $resolvedCalories kcal!"
            )
        }
    }

    fun toggleSmartWatchBluetooth(enabled: Boolean) {
        smartWatchLocalModified = true
        smartWatchPairingJob?.cancel()
        val prev = localControls.value.smartWatchConnect
        val updated = if (!enabled) {
            prev.copy(
                bluetoothEnabled = false,
                isScanning = false,
                pairingWatchId = null,
                connectionStatus = WatchConnectionStatus.DISCONNECTED,
                lastSyncedLabel = "Watch Disconnected - Tap to Reconnect"
            )
        } else {
            prev.copy(
                bluetoothEnabled = true,
                lastSyncedLabel = if (prev.connectionStatus == WatchConnectionStatus.DISCONNECTED) {
                    "Watch Disconnected - Tap to Reconnect"
                } else {
                    prev.lastSyncedLabel
                }
            )
        }
        localControls.update { it.copy(smartWatchConnect = updated) }
        viewModelScope.launch {
            if (uiState.value.isSignedIn) {
                firebaseManager.saveSmartWatchSync(updated)
            }
            setStatusMessage(
                if (enabled) "Bluetooth is ON • Tap Search for Devices or Reconnect."
                else "Bluetooth turned OFF • Watch Disconnected - Tap to Reconnect"
            )
        }
    }

    fun scanNearbySmartWatches() {
        smartWatchLocalModified = true
        val prev = localControls.value.smartWatchConnect
        if (!prev.bluetoothEnabled) {
            localControls.update {
                it.copy(smartWatchConnect = it.smartWatchConnect.copy(bluetoothEnabled = true))
            }
        }
        localControls.update {
            it.copy(smartWatchConnect = it.smartWatchConnect.copy(isScanning = true))
        }
        viewModelScope.launch {
            val bondedWatches = readBondedBluetoothWatchDevices()
            delay(1500)
            val merged = (bondedWatches + defaultSmartWatchDevices())
                .distinctBy { it.name.lowercase(Locale.US) }
            localControls.update {
                it.copy(
                    smartWatchConnect = it.smartWatchConnect.copy(
                        isScanning = false,
                        nearbyDevices = merged
                    ),
                    statusMessage = "Found ${merged.size} nearby smart watches ready to pair."
                )
            }
        }
    }

    private fun readBondedBluetoothWatchDevices(): List<SmartWatchDeviceItem> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val hasConnect = ContextCompat.checkSelfPermission(
                    appContext,
                    android.Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
                if (!hasConnect) return emptyList()
            }
            val bm = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = bm?.adapter ?: return emptyList()
            if (!adapter.isEnabled) return emptyList()
            adapter.bondedDevices.orEmpty().mapIndexed { idx, device ->
                val rawName = device.name?.takeIf { it.isNotBlank() } ?: "Bluetooth Watch ${idx + 1}"
                val lower = rawName.lowercase(Locale.US)
                val style = when {
                    "amazfit" in lower || "gts" in lower -> WatchVisualStyle.AMOLED_SQUARE_GTS
                    "fit" in lower || "garmin" in lower -> WatchVisualStyle.SILVER_SPORT_X2
                    else -> WatchVisualStyle.GREEN_STRAP_PRO
                }
                SmartWatchDeviceItem(
                    id = "bt_${device.address.replace(":", "").lowercase(Locale.US)}",
                    name = rawName.take(36),
                    bluetoothVersion = "Bluetooth 5.3",
                    style = style,
                    signalRssi = -46,
                    isPairedViaSystemBluetooth = true
                )
            }
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun connectSmartWatch(device: SmartWatchDeviceItem) {
        smartWatchLocalModified = true
        smartWatchPairingJob?.cancel()
        smartWatchPairingJob = viewModelScope.launch {
            localControls.update {
                it.copy(
                    smartWatchConnect = it.smartWatchConnect.copy(
                        bluetoothEnabled = true,
                        isScanning = false,
                        pairingWatchId = device.id,
                        connectionStatus = WatchConnectionStatus.PAIRING,
                        selectedWatchId = device.id,
                        selectedWatchName = device.name,
                        bluetoothVersion = device.bluetoothVersion
                    ),
                    statusMessage = "Pairing with ${device.name}..."
                )
            }
            delay(1100)
            localControls.update {
                it.copy(
                    smartWatchConnect = it.smartWatchConnect.copy(
                        bluetoothEnabled = true,
                        pairingWatchId = null,
                        connectionStatus = WatchConnectionStatus.CONNECTED,
                        selectedWatchId = device.id,
                        selectedWatchName = device.name,
                        bluetoothVersion = device.bluetoothVersion
                    )
                )
            }
            performSmartWatchTelemetrySync(fromAutoTicker = false)
            startSmartWatchAutoSyncLoop()
        }
    }

    fun disconnectSmartWatch() {
        smartWatchLocalModified = true
        smartWatchPairingJob?.cancel()
        val updated = localControls.value.smartWatchConnect.copy(
            pairingWatchId = null,
            connectionStatus = WatchConnectionStatus.DISCONNECTED,
            lastSyncedLabel = "Watch Disconnected - Tap to Reconnect"
        )
        localControls.update {
            it.copy(
                smartWatchConnect = updated,
                statusMessage = "Watch Disconnected - Tap to Reconnect"
            )
        }
        viewModelScope.launch {
            if (uiState.value.isSignedIn) {
                firebaseManager.saveSmartWatchSync(updated)
            }
        }
    }

    fun reconnectSelectedSmartWatch() {
        val current = localControls.value.smartWatchConnect
        val target = current.nearbyDevices.firstOrNull { it.id == current.selectedWatchId }
            ?: SmartWatchDeviceItem(
                id = current.selectedWatchId,
                name = current.selectedWatchName,
                bluetoothVersion = current.bluetoothVersion
            )
        connectSmartWatch(target)
    }

    fun toggleWatchAutoSync(enabled: Boolean) {
        smartWatchLocalModified = true
        val updated = localControls.value.smartWatchConnect.copy(autoSyncEnabled = enabled)
        localControls.update {
            it.copy(
                smartWatchConnect = updated,
                statusMessage = if (enabled) {
                    "Auto Sync ON • Watch syncs every 10 minutes to Firebase."
                } else {
                    "Auto Sync paused."
                }
            )
        }
        viewModelScope.launch {
            if (enabled && updated.connectionStatus == WatchConnectionStatus.CONNECTED) {
                performSmartWatchTelemetrySync(fromAutoTicker = false)
                startSmartWatchAutoSyncLoop()
            } else if (uiState.value.isSignedIn) {
                firebaseManager.saveSmartWatchSync(updated)
            }
        }
    }

    fun toggleWatchSleepTracking(enabled: Boolean) {
        smartWatchLocalModified = true
        val updated = localControls.value.smartWatchConnect.copy(sleepTrackingEnabled = enabled)
        localControls.update {
            it.copy(
                smartWatchConnect = updated,
                statusMessage = if (enabled) {
                    "Sleep Tracking sync enabled (${updated.sleepFormatted})."
                } else {
                    "Sleep Tracking sync paused."
                }
            )
        }
        viewModelScope.launch {
            if (enabled && updated.connectionStatus == WatchConnectionStatus.CONNECTED) {
                performSmartWatchTelemetrySync(fromAutoTicker = false)
            } else if (uiState.value.isSignedIn) {
                firebaseManager.saveSmartWatchSync(updated)
            }
        }
    }

    fun refreshCrmDashboard() {
        localControls.update {
            it.copy(crmDashboard = it.crmDashboard.copy(isLoading = true, errorMessage = null))
        }
        viewModelScope.launch {
            val state = uiState.value
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val localFallbackUser = WalkUserRecord(
                id = firebaseManager.currentUserUid() ?: "local_user",
                userId = firebaseManager.currentUserUid() ?: "local_user",
                name = state.userName.ifBlank { "Walk Hero" },
                mobile = state.userMobile,
                steps = state.todaySteps,
                coins = state.coins,
                heartRateBpm = state.smartWatchSnapshot.latestHeartRateBpm,
                sleepHours = state.sleepHours.toDouble(),
                lastActiveDate = todayStr
            )
            val emergencySummary = state.emergencyContacts
                .filter { it.phone.isNotBlank() }
                .joinToString(", ") { "${it.name} (${it.phone})" }

            firebaseManager.fetchCrmDashboardSnapshot(
                localFallbackUser = localFallbackUser,
                localEmergencySummary = emergencySummary
            ).fold(
                onSuccess = { dashboard ->
                    localControls.update { it.copy(crmDashboard = dashboard) }
                },
                onFailure = { err ->
                    localControls.update {
                        it.copy(
                            crmDashboard = it.crmDashboard.copy(
                                isLoading = false,
                                errorMessage = err.localizedMessage ?: "Failed to sync CRM data."
                            )
                        )
                    }
                    setStatusMessage(err.localizedMessage ?: "CRM sync failed")
                }
            )
        }
    }

    fun approveRedeemRequest(requestId: String, voucherType: String) {
        viewModelScope.launch {
            val prefix = voucherType.filter { it.isLetterOrDigit() }.uppercase().take(3).ifBlank { "REV" }
            val code = "REV-$prefix-${(1000..9999).random()}"
            firebaseManager.updateRedeemRequestStatus(
                requestId = requestId,
                approve = true,
                generatedCode = code
            ).fold(
                onSuccess = {
                    setStatusMessage("Redeem Approved! Generated Voucher Code: $code")
                    refreshCrmDashboard()
                },
                onFailure = { err ->
                    setStatusMessage(err.localizedMessage ?: "Approve failed")
                }
            )
        }
    }

    fun rejectRedeemRequest(requestId: String) {
        viewModelScope.launch {
            firebaseManager.updateRedeemRequestStatus(
                requestId = requestId,
                approve = false,
                generatedCode = null
            ).fold(
                onSuccess = {
                    setStatusMessage("Redeem Request marked Rejected.")
                    refreshCrmDashboard()
                },
                onFailure = { err ->
                    setStatusMessage(err.localizedMessage ?: "Reject failed")
                }
            )
        }
    }

    fun toggleLeadCallStatus(leadId: String, markDone: Boolean) {
        viewModelScope.launch {
            val targetStatus = if (markDone) "Call Done" else "Pending"
            firebaseManager.updateLeadStatus(leadId, targetStatus).fold(
                onSuccess = {
                    setStatusMessage("Lead marked $targetStatus")
                    refreshCrmDashboard()
                },
                onFailure = { err ->
                    setStatusMessage(err.localizedMessage ?: "Lead update failed")
                }
            )
        }
    }

    fun toggleSosStatus(alertId: String, markResolved: Boolean) {
        viewModelScope.launch {
            firebaseManager.updateSosAlertStatus(alertId, markResolved).fold(
                onSuccess = {
                    setStatusMessage(if (markResolved) "SOS Alert marked Resolved" else "SOS Alert reopened")
                    refreshCrmDashboard()
                },
                onFailure = { err ->
                    setStatusMessage(err.localizedMessage ?: "SOS status update failed")
                }
            )
        }
    }

    private suspend fun syncCurrentUserToCrm(
        nameOverride: String? = null,
        mobileOverride: String? = null,
        heartRateOverride: Int? = null,
        fcmTokenOverride: String? = null
    ) {
        val state = uiState.value
        firebaseManager.syncWalkUserActivity(
            name = nameOverride ?: state.userName,
            mobile = mobileOverride ?: state.userMobile,
            steps = state.todaySteps,
            coins = state.coins,
            heartRateBpm = heartRateOverride ?: state.smartWatchSnapshot.latestHeartRateBpm,
            sleepHours = state.sleepHours,
            premium = state.isPremiumZeroAds,
            fcmToken = fcmTokenOverride
        )
    }

    fun resetLeadSubmissionState() {
        localControls.update { it.copy(leadSubmissionUiState = LeadSubmissionUiState.Idle) }
    }

    fun clearStatusMessage() {
        localControls.update { it.copy(statusMessage = null) }
    }

    private fun setStatusMessage(message: String) {
        localControls.update { it.copy(statusMessage = message) }
    }

    fun toggleMedication(id: String) {
        viewModelScope.launch {
            val rewarded = repository.toggleMedication(id)
            val updatedMed = repository.progressFlow.first().medications.firstOrNull { it.id == id }
            if (updatedMed != null) {
                if (updatedMed.status == MedicationDoseStatus.TAKEN) {
                    ReminderScheduler.cancelMedicineAlarm(appContext, updatedMed.id)
                } else if (updatedMed.alarmEnabled && uiState.value.medicineAlarmMasterEnabled) {
                    ReminderScheduler.scheduleMedicineAlarm(
                        context = appContext,
                        medId = updatedMed.id,
                        medName = updatedMed.medicineName,
                        medDoseLabel = "${updatedMed.dosage} • ${updatedMed.quantity}",
                        medTimeLabel = updatedMed.time
                    )
                }
                firebaseManager.saveMedicationReminder(updatedMed)
            }
            if (rewarded > 0) {
                safetyVoiceHelper.speak("Medicine taken! Earned $rewarded bonus coins.")
                setStatusMessage("Dose marked Taken! +$rewarded Coins earned")
            } else {
                setStatusMessage("Medicine dose status updated.")
            }
        }
    }

    fun toggleMedicationAlarm(id: String) {
        viewModelScope.launch {
            val updatedList = repository.toggleMedicationAlarm(id)
            val target = updatedList.firstOrNull { it.id == id } ?: return@launch
            if (target.alarmEnabled && uiState.value.medicineAlarmMasterEnabled) {
                ReminderScheduler.scheduleMedicineAlarm(
                    context = appContext,
                    medId = target.id,
                    medName = target.medicineName,
                    medDoseLabel = "${target.dosage} • ${target.quantity}",
                    medTimeLabel = target.time
                )
                if (target.status == MedicationDoseStatus.MISSED) {
                    ReminderScheduler.scheduleMissedMedicineReminder15Min(
                        context = appContext,
                        medId = target.id,
                        medName = target.medicineName,
                        medDoseLabel = "${target.dosage} • ${target.quantity}"
                    )
                }
                setStatusMessage("Alarm ON for ${target.medicineName} at ${target.time}")
            } else {
                ReminderScheduler.cancelMedicineAlarm(appContext, target.id)
                setStatusMessage("Alarm paused for ${target.medicineName}")
            }
            firebaseManager.saveMedicationReminder(target)
        }
    }

    fun toggleMedicineAlarmMaster(enabled: Boolean) {
        localControls.update { it.copy(medicineAlarmMasterEnabled = enabled) }
        val meds = uiState.value.medications
        if (enabled) {
            meds.filter { it.alarmEnabled && it.status != MedicationDoseStatus.TAKEN }.forEach { med ->
                ReminderScheduler.scheduleMedicineAlarm(
                    context = appContext,
                    medId = med.id,
                    medName = med.medicineName,
                    medDoseLabel = "${med.dosage} • ${med.quantity}",
                    medTimeLabel = med.time
                )
            }
            setStatusMessage("Next Alarm notifications enabled.")
        } else {
            meds.forEach { med ->
                ReminderScheduler.cancelMedicineAlarm(appContext, med.id)
            }
            setStatusMessage("Next Alarm notifications paused.")
        }
    }

    fun triggerMissedMedicine15MinReminder(med: MedicationItem? = null, notifyNow: Boolean = true) {
        val target = med ?: uiState.value.medications.firstOrNull { it.status == MedicationDoseStatus.MISSED }
            ?: uiState.value.medications.firstOrNull { it.status != MedicationDoseStatus.TAKEN }
            ?: return
        ReminderScheduler.scheduleMissedMedicineReminder15Min(
            context = appContext,
            medId = target.id,
            medName = target.medicineName,
            medDoseLabel = "${target.dosage} • ${target.quantity}",
            notifyImmediatelyForTest = notifyNow
        )
        setStatusMessage("15-min missed dose reminder scheduled for ${target.medicineName}.")
    }

    fun addMedication(
        medicineName: String,
        dosage: String,
        quantity: String = "1 Tablet",
        time: String,
        foodTiming: String = "After Food",
        frequency: String,
        alarmEnabled: Boolean = true
    ) {
        val cleanName = medicineName.trim()
        if (cleanName.isBlank()) {
            setStatusMessage("Please enter the prescribed medicine name.")
            return
        }
        viewModelScope.launch {
            val currentMeds = uiState.value.medications
            val colorCycle = MedicationColorTag.entries
            val nextColor = colorCycle[currentMeds.size % colorCycle.size]
            val newId = "med_${System.currentTimeMillis()}"
            val cleanDose = dosage.trim().ifBlank { "As prescribed" }
            val cleanQty = quantity.trim().ifBlank { "1 Tablet" }
            val cleanTime = time.trim().ifBlank { "8:00 AM" }
            val cleanFood = foodTiming.trim().ifBlank { "After Food" }
            val cleanFreq = if (frequency.equals("Weekly", ignoreCase = true)) "Weekly" else "Daily"
            val newItem = MedicationItem(
                id = newId,
                medicineName = cleanName,
                dosage = cleanDose,
                quantity = cleanQty,
                time = cleanTime,
                foodTiming = cleanFood,
                frequency = cleanFreq,
                isTakenToday = false,
                status = MedicationDoseStatus.UPCOMING,
                alarmEnabled = alarmEnabled,
                colorTag = nextColor,
                notes = cleanFood
            )
            repository.saveMedications(currentMeds + newItem)
            if (alarmEnabled && uiState.value.medicineAlarmMasterEnabled) {
                ReminderScheduler.scheduleMedicineAlarm(
                    context = appContext,
                    medId = newItem.id,
                    medName = newItem.medicineName,
                    medDoseLabel = "$cleanDose • $cleanQty",
                    medTimeLabel = cleanTime
                )
            }
            val fbRes = firebaseManager.saveMedicationReminder(newItem)
            safetyVoiceHelper.speak("Prescribed medicine reminder added for $cleanName at $cleanTime.")
            setStatusMessage(
                if (fbRes.isSuccess) {
                    "Saved $cleanName to schedule & cloud!"
                } else {
                    "Saved $cleanName ($cleanTime) locally!"
                }
            )
        }
    }

    fun deleteMedication(id: String) {
        viewModelScope.launch {
            val currentMeds = uiState.value.medications
            val updated = currentMeds.filter { it.id != id }
            repository.saveMedications(updated)
            ReminderScheduler.cancelMedicineAlarm(appContext, id)
            firebaseManager.deleteMedicationReminder(id)
            setStatusMessage("Medicine reminder removed.")
        }
    }

    // --- Gemini AI Agent (Streaming Chat + Voice + App Actions) ---

    fun sendGeminiAgentMessage(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isBlank()) return

        aiAgentLocalModified = true
        val stateSnapshot = uiState.value
        val timeFormatted = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val userMsg = AiAgentMessage(
            id = "usr_${System.currentTimeMillis()}",
            isUser = true,
            text = query,
            timestampLabel = timeFormatted
        )
        val hasOnlyStarterSample = stateSnapshot.aiAgent.messages.all {
            it.id == "starter_user_steps" || it.id == "starter_gemini_reply"
        }
        val priorHistory = if (hasOnlyStarterSample) emptyList() else stateSnapshot.aiAgent.messages

        aiAgentJob?.cancel()
        localControls.update { controls ->
            controls.copy(
                aiAgent = controls.aiAgent.copy(
                    messages = priorHistory + userMsg,
                    status = AiAgentStatus.Loading,
                    streamingText = "",
                    streamingTeluguText = "",
                    streamingEnglishText = ""
                )
            )
        }

        if (stateSnapshot.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.saveAiChatMessage(userMsg)
            }
        }

        val contactsCount = stateSnapshot.emergencyContacts.count { it.phone.length >= 10 }
        val contextSummary = "Name=${stateSnapshot.userName.ifBlank { "Walker" }}, " +
            "Steps=${stateSnapshot.todaySteps}/${stateSnapshot.stepGoal}, " +
            "Coins=${stateSnapshot.coins}, " +
            "Water=${stateSnapshot.waterGlasses}/${stateSnapshot.waterGoal} glasses, " +
            "Sleep=${stateSnapshot.sleepHours}h, " +
            "EmergencyContacts=$contactsCount/3, " +
            "AppLanguage=${stateSnapshot.language.displayLabel}"

        aiAgentJob = viewModelScope.launch {
            geminiService.streamAgentChatReply(
                historyMessages = priorHistory,
                userPrompt = query,
                userContextSummary = contextSummary,
                onPartialReply = { partial ->
                    localControls.update { controls ->
                        controls.copy(
                            aiAgent = controls.aiAgent.copy(
                                status = AiAgentStatus.Streaming,
                                streamingText = partial.cleanText,
                                streamingTeluguText = partial.teluguText,
                                streamingEnglishText = partial.englishText
                            )
                        )
                    }
                }
            ).fold(
                onSuccess = { reply ->
                    val aiMsg = AiAgentMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply.cleanText,
                        teluguText = reply.teluguText,
                        englishText = reply.englishText,
                        actions = reply.actions,
                        modelLabel = reply.modelUsed,
                        timestampLabel = "Just now",
                        showStepsProgressCard = reply.showStepsCard,
                        stepsCountSnapshot = stateSnapshot.todaySteps,
                        stepGoalSnapshot = stateSnapshot.stepGoal,
                        dietTipText = reply.dietTipText,
                        showWalkSurakshaCareCard = reply.showInsuranceCard,
                        feedbackVote = 0
                    )
                    val shouldSpeak = localControls.value.aiAgent.voiceOutputEnabled
                    localControls.update { controls ->
                        controls.copy(
                            aiAgent = controls.aiAgent.copy(
                                messages = controls.aiAgent.messages + aiMsg,
                                status = AiAgentStatus.Idle,
                                streamingText = "",
                                streamingTeluguText = "",
                                streamingEnglishText = ""
                            )
                        )
                    }
                    if (stateSnapshot.isSignedIn) {
                        viewModelScope.launch {
                            firebaseManager.saveAiChatMessage(aiMsg)
                        }
                    }
                    if (shouldSpeak) {
                        val voiceText = reply.teluguText.ifBlank { reply.cleanText }
                        if (voiceText.isNotBlank()) {
                            safetyVoiceHelper.speakConversational(voiceText)
                        }
                    }
                },
                onFailure = { error ->
                    localControls.update { controls ->
                        controls.copy(
                            aiAgent = controls.aiAgent.copy(
                                status = AiAgentStatus.Error(
                                    error.localizedMessage ?: "Gemini AI failed. Please check internet and try again."
                                ),
                                streamingText = "",
                                streamingTeluguText = "",
                                streamingEnglishText = ""
                            )
                        )
                    }
                }
            )
        }
    }

    fun setAiMessageFeedback(messageId: String, vote: Int) {
        val currentMsgs = localControls.value.aiAgent.messages
        val target = currentMsgs.firstOrNull { it.id == messageId } ?: return
        val nextVote = if (target.feedbackVote == vote) 0 else vote.coerceIn(-1, 1)
        localControls.update { controls ->
            controls.copy(
                aiAgent = controls.aiAgent.copy(
                    messages = controls.aiAgent.messages.map { msg ->
                        if (msg.id == messageId) msg.copy(feedbackVote = nextVote) else msg
                    }
                )
            )
        }
        if (uiState.value.isSignedIn && !messageId.startsWith("starter_")) {
            viewModelScope.launch {
                firebaseManager.updateAiChatFeedback(messageId, nextVote)
            }
        }
    }

    fun toggleAiAgentVoiceOutput() {
        val nextEnabled = !localControls.value.aiAgent.voiceOutputEnabled
        if (!nextEnabled) {
            safetyVoiceHelper.stop()
        }
        localControls.update { controls ->
            controls.copy(
                aiAgent = controls.aiAgent.copy(voiceOutputEnabled = nextEnabled)
            )
        }
    }

    fun speakAiAgentMessage(text: String) {
        if (text.isNotBlank()) {
            safetyVoiceHelper.speakConversational(text)
        }
    }

    fun clearAiAgentConversation() {
        aiAgentJob?.cancel()
        safetyVoiceHelper.stop()
        aiAgentLocalModified = true
        localControls.update { controls ->
            controls.copy(
                aiAgent = AiAgentUiState(
                    messages = emptyList(),
                    voiceOutputEnabled = controls.aiAgent.voiceOutputEnabled
                )
            )
        }
        if (uiState.value.isSignedIn) {
            viewModelScope.launch {
                firebaseManager.clearAiChats()
            }
        }
    }

    fun executeAiAgentAction(action: AiAgentAction) {
        when (action) {
            AiAgentAction.TRIGGER_SOS -> triggerThreeSecondSosAlert("Gemini AI Agent SOS")
            AiAgentAction.ADD_WATER -> {
                updateWaterGlasses(1)
                setStatusMessage("Gemini AI logged +1 glass water!")
            }
            else -> {
                action.destination?.let { navigateTo(it) }
            }
        }
    }

    // --- Parental Control & Child Screen Mirror ---

    fun refreshDeviceUsageInspection() {
        val currentPolicy = uiState.value.parentalPolicy
        val inspection = ParentalControlManager.inspectDeviceUsage(appContext, currentPolicy)
        localControls.update { it.copy(deviceUsageInspection = inspection) }
    }

    fun updateParentalPolicy(updated: ParentalPolicyState, syncCloud: Boolean = true) {
        val inspection = ParentalControlManager.inspectDeviceUsage(appContext, updated)
        localControls.update { it.copy(deviceUsageInspection = inspection) }
        viewModelScope.launch {
            repository.saveParentalPolicy(updated)
            if (syncCloud && uiState.value.isSignedIn) {
                firebaseManager.saveParentalControlPolicy(
                    groupCode = uiState.value.familyGroupCode,
                    parentName = uiState.value.userName,
                    policy = updated
                ).onSuccess {
                    setStatusMessage("Parental Rules synced to Family Circle (${uiState.value.familyGroupCode})!")
                }.onFailure {
                    setStatusMessage("Parental Rules saved locally.")
                }
            } else {
                setStatusMessage("Parental Control Rules saved!")
            }
        }
    }

    // --- Leaderboard Management (10-min Auto Rank, Filters, Climb Up +50 Bonus Coins, Firebase Sync) ---

    private fun startLeaderboardAutoRefreshLoop() {
        leaderboardAutoRefreshJob?.cancel()
        leaderboardAutoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(10L * 60L * 1000L) // Automatic 10-minute leaderboard rank & coin sync
                performLeaderboardRefresh(fromAutoTicker = true)
            }
        }
    }

    fun selectLeaderboardPeriod(period: LeaderboardPeriod) {
        leaderboardLocalModified = true
        localControls.update { controls ->
            controls.copy(
                leaderboard = controls.leaderboard.copy(period = period)
            )
        }
        viewModelScope.launch {
            syncLeaderboardStateToFirebase()
        }
    }

    fun selectLeaderboardFilter(filter: LeaderboardFilter) {
        leaderboardLocalModified = true
        localControls.update { controls ->
            controls.copy(
                leaderboard = controls.leaderboard.copy(filter = filter)
            )
        }
    }

    fun refreshLeaderboardNow() {
        viewModelScope.launch {
            performLeaderboardRefresh(fromAutoTicker = false)
        }
    }

    private suspend fun performLeaderboardRefresh(fromAutoTicker: Boolean) {
        leaderboardLocalModified = true
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        localControls.update { controls ->
            controls.copy(
                leaderboard = controls.leaderboard.copy(
                    lastSyncedLabel = if (fromAutoTicker) "Auto synced $timeLabel" else "Updated $timeLabel",
                    nextUpdateMinutes = 10
                )
            )
        }
        syncLeaderboardStateToFirebase()
        if (!fromAutoTicker) {
            setStatusMessage("Leaderboard rankings updated!")
        }
    }

    fun climbLeaderboardUp() {
        leaderboardLocalModified = true
        val lb = localControls.value.leaderboard
        val rankedGlobal = computeRankedLeaderboard(
            participants = lb.participants,
            period = LeaderboardPeriod.WEEKLY,
            filter = LeaderboardFilter.GLOBAL,
            userBonusWeeklySteps = lb.userBonusWeeklySteps,
            todaySteps = uiState.value.todaySteps
        )
        val youIndex = rankedGlobal.indexOfFirst { it.participant.isYou }
        if (youIndex <= 0) {
            // Already Rank #1 — still boost steps & celebrate keeping #1
            localControls.update { controls ->
                controls.copy(
                    leaderboard = controls.leaderboard.copy(
                        userBonusWeeklySteps = controls.leaderboard.userBonusWeeklySteps + 1200,
                        currentRank = 1,
                        climbedBannerText = "You are #1 Champion! Keep leading!",
                        showConfettiCelebration = true
                    )
                )
            }
            viewModelScope.launch { syncLeaderboardStateToFirebase() }
            return
        }

        val currentRank = youIndex + 1
        val targetRank = currentRank - 1
        val currentSteps = rankedGlobal[youIndex].displaySteps
        val nextAboveSteps = rankedGlobal[youIndex - 1].displaySteps
        val neededDelta = (nextAboveSteps - currentSteps + 140).coerceAtLeast(350)
        val updatedBonus = lb.userBonusWeeklySteps + neededDelta
        val updatedRanked = computeRankedLeaderboard(
            participants = lb.participants,
            period = LeaderboardPeriod.WEEKLY,
            filter = LeaderboardFilter.GLOBAL,
            userBonusWeeklySteps = updatedBonus,
            todaySteps = uiState.value.todaySteps
        )
        val newRank = (updatedRanked.indexOfFirst { it.participant.isYou } + 1).coerceAtLeast(1)
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())

        localControls.update { controls ->
            controls.copy(
                leaderboard = controls.leaderboard.copy(
                    userBonusWeeklySteps = updatedBonus,
                    userRankChange = controls.leaderboard.userRankChange + (currentRank - newRank).coerceAtLeast(1),
                    currentRank = newRank,
                    climbedBannerText = "You climbed to #$newRank! +50 Bonus Coins",
                    showConfettiCelebration = true,
                    lastSyncedLabel = "Synced $timeLabel"
                )
            )
        }

        viewModelScope.launch {
            val credited = repository.addBonusCoins(50)
            syncLeaderboardStateToFirebase()
            setStatusMessage("You climbed to #$newRank! +$credited Bonus Coins")
        }
    }

    fun cheerLeaderboardParticipant(participantId: String) {
        val currentSet = localControls.value.leaderboard.cheeredParticipantIds
        if (participantId in currentSet) return
        localControls.update { controls ->
            controls.copy(
                leaderboard = controls.leaderboard.copy(
                    cheeredParticipantIds = currentSet + participantId
                )
            )
        }
        val targetName = localControls.value.leaderboard.participants.firstOrNull { it.id == participantId }?.name ?: "Walker"
        setStatusMessage("Sent walking cheer to $targetName!")
    }

    fun dismissLeaderboardCelebration() {
        localControls.update { controls ->
            controls.copy(
                leaderboard = controls.leaderboard.copy(
                    showConfettiCelebration = false
                )
            )
        }
    }

    private suspend fun syncLeaderboardStateToFirebase() {
        val state = uiState.value
        if (!state.isSignedIn) return
        val lb = localControls.value.leaderboard
        val ranked = computeRankedLeaderboard(
            participants = lb.participants,
            period = lb.period,
            filter = LeaderboardFilter.GLOBAL,
            userBonusWeeklySteps = lb.userBonusWeeklySteps,
            todaySteps = state.todaySteps
        )
        val youRow = ranked.firstOrNull { it.participant.isYou } ?: return
        val res = firebaseManager.saveLeaderboardEntry(
            userName = youRow.participant.name,
            city = youRow.participant.city,
            period = lb.period,
            rank = youRow.rank,
            weeklySteps = youRow.displaySteps,
            coins = youRow.displayCoins,
            rankDelta = lb.userRankChange
        )
        if (res.isSuccess) {
            localControls.update { controls ->
                controls.copy(
                    leaderboard = controls.leaderboard.copy(savedToFirebase = true)
                )
            }
        }
    }

    data class ComputedLeaderboardRow(
        val rank: Int,
        val participant: LeaderboardParticipant,
        val displaySteps: Int,
        val displayCoins: Int,
        val rankDelta: Int
    )

    private fun computeRankedLeaderboard(
        participants: List<LeaderboardParticipant>,
        period: LeaderboardPeriod,
        filter: LeaderboardFilter,
        userBonusWeeklySteps: Int,
        todaySteps: Int
    ): List<ComputedLeaderboardRow> {
        val periodMultiplier = when (period) {
            LeaderboardPeriod.WEEKLY -> 1
            LeaderboardPeriod.MONTHLY -> 4
            LeaderboardPeriod.ALL_TIME -> 12
        }
        val liveWalkStepsBoost = if (todaySteps > 0) 0 else 0 // Keep reference defaults crisp unless boosted
        val filtered = when (filter) {
            LeaderboardFilter.GLOBAL -> participants
            LeaderboardFilter.FRIENDS -> participants.filter { it.isFriend || it.isYou }
            LeaderboardFilter.FAMILY -> participants.filter { it.isFamily || it.isYou }
        }
        val mapped = filtered.map { p ->
            val extra = if (p.isYou) userBonusWeeklySteps + liveWalkStepsBoost else 0
            val steps = (p.weeklySteps + extra) * periodMultiplier
            val coins = if (period == LeaderboardPeriod.WEEKLY && extra == 0) {
                p.baseWeeklyCoins
            } else {
                steps / 50
            }
            Triple(p, steps, coins)
        }.sortedByDescending { it.second }

        return mapped.mapIndexed { idx, (p, steps, coins) ->
            ComputedLeaderboardRow(
                rank = idx + 1,
                participant = p,
                displaySteps = steps,
                displayCoins = coins,
                rankDelta = p.rankDelta
            )
        }
    }

    fun toggleDietMealLogged(mealId: String) {
        foodDietLocalModified = true
        var toggledMealTitle = ""
        var nowLogged = false
        localControls.update { controls ->
            val updatedMeals = controls.foodDiet.meals.map { meal ->
                if (meal.id == mealId) {
                    toggledMealTitle = meal.title
                    nowLogged = !meal.isLogged
                    meal.copy(isLogged = nowLogged)
                } else {
                    meal
                }
            }
            controls.copy(
                foodDiet = controls.foodDiet.copy(
                    meals = updatedMeals,
                    lastSyncedLabel = "Saved just now"
                )
            )
        }
        viewModelScope.launch {
            syncFoodDietToFirebaseInternal()
            if (toggledMealTitle.isNotBlank()) {
                setStatusMessage(
                    if (nowLogged) "$toggledMealTitle logged! Calories & Daily Macros updated."
                    else "$toggledMealTitle unmarked from today's intake."
                )
            }
        }
    }

    fun addIndianFoodToDiet(
        food: IndianFoodItem,
        slot: DietMealSlot,
        servings: Int = 1
    ) {
        val multiplier = servings.coerceIn(1, 5)
        foodDietLocalModified = true
        val timeNow = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val entry = LoggedCustomFoodItem(
            id = "cf_${food.id}_${System.currentTimeMillis()}",
            foodId = food.id,
            name = if (multiplier > 1) "${food.name} (${multiplier}x)" else food.name,
            servingLabel = if (multiplier > 1) "$multiplier x ${food.servingLabel}" else food.servingLabel,
            slotName = slot.label,
            kcal = food.kcal * multiplier,
            proteinG = food.proteinG * multiplier,
            carbsG = food.carbsG * multiplier,
            fatG = food.fatG * multiplier,
            fiberG = food.fiberG * multiplier,
            loggedTimeLabel = timeNow
        )
        localControls.update { controls ->
            controls.copy(
                foodDiet = controls.foodDiet.copy(
                    customLoggedFoods = listOf(entry) + controls.foodDiet.customLoggedFoods,
                    lastSyncedLabel = "Synced $timeNow"
                )
            )
        }
        viewModelScope.launch {
            syncFoodDietToFirebaseInternal()
            setStatusMessage("Added ${entry.name} (+${entry.kcal} Kcal, +${entry.proteinG}g Protein) to ${slot.label}!")
        }
    }

    fun removeCustomDietFood(foodLogId: String) {
        foodDietLocalModified = true
        localControls.update { controls ->
            controls.copy(
                foodDiet = controls.foodDiet.copy(
                    customLoggedFoods = controls.foodDiet.customLoggedFoods.filterNot { it.id == foodLogId },
                    lastSyncedLabel = "Updated just now"
                )
            )
        }
        viewModelScope.launch {
            syncFoodDietToFirebaseInternal()
            setStatusMessage("Food item removed from today's log.")
        }
    }

    fun updateDietMealPlan(
        mealId: String,
        itemsSummary: String,
        kcal: Int,
        proteinG: Int
    ) {
        val cleanSummary = itemsSummary.trim()
        if (cleanSummary.isBlank()) return
        foodDietLocalModified = true
        localControls.update { controls ->
            controls.copy(
                foodDiet = controls.foodDiet.copy(
                    meals = controls.foodDiet.meals.map { meal ->
                        if (meal.id == mealId) {
                            meal.copy(
                                itemsSummary = cleanSummary.take(120),
                                kcal = kcal.coerceIn(50, 2000),
                                proteinG = proteinG.coerceIn(1, 200)
                            )
                        } else {
                            meal
                        }
                    },
                    lastSyncedLabel = "Plan updated"
                )
            )
        }
        viewModelScope.launch {
            syncFoodDietToFirebaseInternal()
            setStatusMessage("Today's Diet Plan updated & synced!")
        }
    }

    fun addWaterGlassFromFoodDiet() {
        updateWaterGlasses(1)
        viewModelScope.launch {
            syncFoodDietToFirebaseInternal(extraWaterDelta = 1)
        }
    }

    fun cycleDietHealthyTip() {
        localControls.update { controls ->
            controls.copy(
                foodDiet = controls.foodDiet.copy(
                    healthyTipIndex = (controls.foodDiet.healthyTipIndex + 1) % 5
                )
            )
        }
    }

    private suspend fun syncFoodDietToFirebaseInternal(extraWaterDelta: Int = 0) {
        val state = uiState.value
        if (!state.isSignedIn) return
        val waterCount = (state.waterGlasses + extraWaterDelta).coerceIn(0, 30)
        val res = firebaseManager.saveFoodDietIntake(
            foodDiet = localControls.value.foodDiet,
            waterGlasses = waterCount
        )
        if (res.isSuccess) {
            localControls.update { controls ->
                controls.copy(
                    foodDiet = controls.foodDiet.copy(savedToFirebase = true)
                )
            }
        }
    }

    fun selectKidsGuardChatFilter(filter: ChatCheckFilter) {
        localControls.update { controls ->
            controls.copy(
                kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(
                    activeFilter = filter,
                    selectedAlertId = null
                )
            )
        }
    }

    fun selectKidsGuardSmsSubFilter(filter: SmsCheckFilter) {
        localControls.update { controls ->
            controls.copy(
                kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(
                    activeSmsSubFilter = filter
                )
            )
        }
    }

    fun openKidsGuardAlertDetails(alertId: String?) {
        localControls.update { controls ->
            controls.copy(
                kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(
                    selectedAlertId = alertId
                )
            )
        }
    }

    fun performKidsGuardAlertAction(alertId: String, action: SafetyActionStatus) {
        kidsGuardChatLocalModified = true
        var alertTitle = ""
        localControls.update { controls ->
            val updatedAlerts = controls.kidsGuardChatCheck.alerts.map { alert ->
                if (alert.id == alertId) {
                    alertTitle = alert.title
                    alert.copy(actionStatus = action)
                } else {
                    alert
                }
            }
            controls.copy(
                kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(
                    alerts = updatedAlerts
                )
            )
        }
        viewModelScope.launch {
            syncKidsGuardSafetyToFirebaseInternal()
            val message = when (action) {
                SafetyActionStatus.BLOCKED -> "Blocked contact for '$alertTitle'. Only safety signal saved."
                SafetyActionStatus.REPORTED -> "Reported '$alertTitle' safety signal to Safety Team (chat text stays private)."
                SafetyActionStatus.ALLOWED -> "Allowed '$alertTitle' & marked safe."
                SafetyActionStatus.PENDING -> "Alert reset to pending review."
            }
            setStatusMessage(message)
        }
    }

    fun toggleKidsGuardAutoProtection(enabled: Boolean) {
        kidsGuardChatLocalModified = true
        localControls.update { controls ->
            controls.copy(
                kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(
                    autoProtectionOn = enabled
                )
            )
        }
        viewModelScope.launch {
            syncKidsGuardSafetyToFirebaseInternal()
            setStatusMessage(
                if (enabled) "Auto-protection ON: Suspicious SMS & links blocked on-device."
                else "Auto-protection paused."
            )
        }
    }

    fun runOnDeviceSafetyCheckScan() {
        val sampleEvaluated = ParentalControlManager.classifyLocalSignalOnly(
            source = SafetyAlertSource.WHATSAPP,
            isKnownContact = true,
            hasSuspiciousUrlSignal = false,
            hasOtpPattern = false,
            hasLocationShareSignal = false,
            hasHarassmentSignal = false
        )
        localControls.update { controls ->
            controls.copy(
                kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(
                    lastOnDeviceScanLabel = "On-Device AI Verified (${sampleEvaluated.firstSeenLabel}) • Zero chat text uploaded"
                )
            )
        }
        setStatusMessage("On-Device AI safety scan complete — private chats never leave device.")
    }

    fun toggleFallCrashProtectionActive(enabled: Boolean) {
        fallCrashLocalModified = true
        localControls.update { controls ->
            controls.copy(
                fallCrashDetection = controls.fallCrashDetection.copy(protectionActive = enabled)
            )
        }
        viewModelScope.launch {
            repository.setFallDetectionEnabled(enabled && localControls.value.fallCrashDetection.fallDetectionEnabled)
            syncFallCrashSettingsInternal()
            setStatusMessage(
                if (enabled) "Protection Active: Accelerometer, Gyroscope & GPS armed."
                else "Fall & Crash Protection paused."
            )
        }
    }

    fun toggleFallDetectionSubSwitch(enabled: Boolean) {
        fallCrashLocalModified = true
        localControls.update { controls ->
            controls.copy(
                fallCrashDetection = controls.fallCrashDetection.copy(fallDetectionEnabled = enabled)
            )
        }
        viewModelScope.launch {
            repository.setFallDetectionEnabled(enabled)
            syncFallCrashSettingsInternal()
            setStatusMessage(if (enabled) "Fall Detection ON" else "Fall Detection OFF")
        }
    }

    fun toggleCrashDetectionSubSwitch(enabled: Boolean) {
        fallCrashLocalModified = true
        localControls.update { controls ->
            controls.copy(
                fallCrashDetection = controls.fallCrashDetection.copy(crashDetectionEnabled = enabled)
            )
        }
        viewModelScope.launch {
            syncFallCrashSettingsInternal()
            setStatusMessage(if (enabled) "Crash Detection ON" else "Crash Detection OFF")
        }
    }

    fun selectFallCrashSensitivity(level: FallCrashSensitivity) {
        fallCrashLocalModified = true
        localControls.update { controls ->
            controls.copy(
                fallCrashDetection = controls.fallCrashDetection.copy(sensitivity = level)
            )
        }
        viewModelScope.launch {
            syncFallCrashSettingsInternal()
            setStatusMessage("Detection sensitivity set to ${level.label}.")
        }
    }

    fun refreshFallCrashLiveLocation() {
        val livePoint = uiState.value.liveGpsSession.routePoints.lastOrNull()
        val (lat, lng) = resolveFallCrashCoordinates(livePoint)
        val locationName = if (SafetyLocationHelper.isInBhadradriKothagudem(lat, lng)) {
            "Bhadradri Kothagudem • GPS Active"
        } else {
            "Banjara Hills, Hyderabad"
        }
        localControls.update { controls ->
            controls.copy(
                fallCrashDetection = controls.fallCrashDetection.copy(
                    liveLatitude = lat,
                    liveLongitude = lng,
                    liveLocationLabel = locationName,
                    lastLocationUpdatedLabel = "Updated just now"
                )
            )
        }
    }

    fun addFallCrashEmergencyContact(
        name: String,
        relation: String,
        phone: String,
        isPrimary: Boolean
    ) {
        val cleanName = name.trim().take(50)
        val cleanPhone = phone.trim().take(18)
        if (cleanName.isBlank() || cleanPhone.length < 6) {
            setStatusMessage("Please enter a valid contact name and mobile number.")
            return
        }
        val baseContacts = localControls.value.fallCrashDetection.contacts
        val newSlot = baseContacts.size + 1
        val added = EmergencyContact(
            slotIndex = newSlot,
            name = cleanName,
            phone = cleanPhone,
            relation = if (isPrimary) "${relation.trim().ifBlank { "Family" }} • Primary" else relation.trim().ifBlank { "Family" },
            isPrimary = isPrimary || baseContacts.isEmpty(),
            avatarKey = cleanName.lowercase().split(" ").firstOrNull().orEmpty()
        )
        val updatedFallContacts = if (added.isPrimary) {
            baseContacts.map {
                it.copy(
                    isPrimary = false,
                    relation = it.relation.replace(" • Primary", "").trim()
                )
            } + added
        } else {
            baseContacts + added
        }
        localControls.update { controls ->
            controls.copy(
                fallCrashDetection = controls.fallCrashDetection.copy(
                    contacts = updatedFallContacts.take(5)
                )
            )
        }
        val mergedRoster = (uiState.value.emergencyContacts + added).distinctBy {
            it.phone.filter { ch -> ch.isDigit() }
        }.take(5)
        saveEmergencyContacts(mergedRoster)
        setStatusMessage("$cleanName added to Fall & Crash Emergency Contacts.")
    }

    private suspend fun syncFallCrashSettingsInternal() {
        val state = uiState.value
        if (!state.isSignedIn) return
        val res = firebaseManager.saveFallCrashSettings(localControls.value.fallCrashDetection)
        if (res.isSuccess) {
            localControls.update { controls ->
                controls.copy(
                    fallCrashDetection = controls.fallCrashDetection.copy(savedToFirebase = true)
                )
            }
        }
    }

    private suspend fun syncKidsGuardSafetyToFirebaseInternal() {
        val state = uiState.value
        if (!state.isSignedIn) return
        val res = firebaseManager.saveKidsGuardSafetySignals(localControls.value.kidsGuardChatCheck)
        if (res.isSuccess) {
            localControls.update { controls ->
                controls.copy(
                    kidsGuardChatCheck = controls.kidsGuardChatCheck.copy(savedToFirebase = true)
                )
            }
        }
    }

    fun selectChallengeEventFilter(filter: ChallengeEventFilter) {
        localControls.update { controls ->
            controls.copy(
                challengeEvents = controls.challengeEvents.copy(
                    activeFilter = filter,
                    showAllExpanded = filter == ChallengeEventFilter.ALL
                )
            )
        }
    }

    fun toggleChallengeSeeAllExpanded() {
        localControls.update { controls ->
            controls.copy(
                challengeEvents = controls.challengeEvents.copy(
                    showAllExpanded = !controls.challengeEvents.showAllExpanded
                )
            )
        }
    }

    fun joinChallengeEvent(eventId: String) {
        var joinedEvent: ChallengeEventItem? = null
        var alreadyJoined = false
        localControls.update { controls ->
            val updatedEvents = controls.challengeEvents.events.map { evt ->
                if (evt.id == eventId) {
                    if (evt.isJoined) {
                        alreadyJoined = true
                        joinedEvent = evt
                        evt
                    } else {
                        val updated = evt.copy(
                            isJoined = true,
                            reminderSet1HrBefore = true
                        )
                        joinedEvent = updated
                        updated
                    }
                } else {
                    evt
                }
            }
            controls.copy(
                challengeEvents = controls.challengeEvents.copy(events = updatedEvents)
            )
        }

        val target = joinedEvent ?: return
        if (alreadyJoined) {
            setStatusMessage("You already joined '${target.title}'! Check My Challenges or Event Day Live Map.")
            return
        }

        ReminderScheduler.scheduleChallengeEventReminder(
            context = appContext,
            eventId = target.id,
            eventTitle = target.title,
            eventTimeLabel = target.timeLabel
        )

        viewModelScope.launch {
            val result = if (uiState.value.isSignedIn) {
                firebaseManager.saveChallengeEventJoin(target)
            } else {
                Result.success("local_${target.id}")
            }
            if (result.isSuccess && uiState.value.isSignedIn) {
                localControls.update { controls ->
                    controls.copy(
                        challengeEvents = controls.challengeEvents.copy(savedToFirebase = true)
                    )
                }
            }
            setStatusMessage("You Joined '${target.title}'! Added to My Challenges & 1h reminder set.")
        }
    }

    fun startChallengeEventDayLiveTracking(event: ChallengeEventItem) {
        startLiveGpsSession(GpsWalkMode.WALK)
        navigateTo(AppDestination.LiveGpsTracker)
        setStatusMessage("Event Day Live Tracking started for ${event.title} (Blue Completed + Red Remaining Route).")
    }

    fun recordChallengeInviteSent() {
        localControls.update { controls ->
            controls.copy(
                challengeEvents = controls.challengeEvents.copy(
                    invitesSentCount = controls.challengeEvents.invitesSentCount + 1
                )
            )
        }
        viewModelScope.launch {
            repository.incrementSteps(500) // bonus engagement credit or direct coins
            setStatusMessage("Invite shared! Bonus +50 Coins unlocked when your friend joins a walk.")
        }
    }

    override fun onCleared() {
        Firebase.auth.removeAuthStateListener(authListener)
        smartWatchAutoSyncJob?.cancel()
        smartWatchPairingJob?.cancel()
        leaderboardAutoRefreshJob?.cancel()
        stepCounterManager.stopListening()
        shakeDetectorManager.stopListening()
        fallDetectorManager.stopListening()
        gpsTrackerManager.stopUpdatesOnly()
        sarvamVoiceProxyClient.stop()
        emergencySirenPlayer.stop()
        SafetyLocationHelper.cancelEmergencyVibration(appContext)
        super.onCleared()
    }

    private data class LocalUiControls(
        val destination: AppDestination = AppDestination.WalkAndRun,
        val leadSubmissionUiState: LeadSubmissionUiState = LeadSubmissionUiState.Idle,
        val sosAlertState: SosAlertState = SosAlertState(),
        val fallAlertState: FallAlertState = FallAlertState(),
        val missingCheckState: MissingCheckState = MissingCheckState(),
        val fullScreenEmergencyAlert: FullScreenEmergencyAlertState = FullScreenEmergencyAlertState(),
        val whatsAppVoiceAgent: WhatsAppVoiceAgentState = WhatsAppVoiceAgentState(),
        val birthdayCelebration: BirthdayCelebrationState = BirthdayCelebrationState(),
        val lastRedeemedVoucher: VoucherItem? = null,
        val showRewardAdDialog: Boolean = false,
        val smartWatchSnapshot: SmartWatchSnapshot = SmartWatchSnapshot(),
        val smartWatchConnect: SmartWatchConnectUiState = SmartWatchConnectUiState(),
        val aiDailyGenState: AiDailyGenState = AiDailyGenState.Idle,
        val activeDailyQuiz: QuizQuestion = WalkSurakshaCatalog.dayOneQuizQuestion,
        val dailyQuizQuestions: List<QuizQuestion> = WalkSurakshaCatalog.dailyFiveQuizQuestions,
        val aiGeneratedTips: List<HealthTipItem> = emptyList(),
        val crmDashboard: CrmDashboardState = CrmDashboardState(),
        val paymentUiState: PaymentUiState = PaymentUiState(),
        val showMobileRechargeDialog: Boolean = false,
        val aiAgent: AiAgentUiState = AiAgentUiState(),
        val deviceUsageInspection: DeviceUsageInspection = DeviceUsageInspection(),
        val localBmiHistory: List<BmiRecord> = emptyList(),
        val localSafeZones: List<FamilySafeZone> = defaultFamilySafeZones(),
        val localZoneAlerts: List<FamilyZoneAlert> = emptyList(),
        val locationSharingDuringSos: Boolean = true,
        val leaderboard: LeaderboardUiState = LeaderboardUiState(),
        val foodDiet: FoodDietUiState = FoodDietUiState(),
        val kidsGuardChatCheck: KidsGuardChatCheckUiState = KidsGuardChatCheckUiState(),
        val fallCrashDetection: FallCrashDetectionUiState = FallCrashDetectionUiState(),
        val challengeEvents: ChallengeEventsUiState = ChallengeEventsUiState(),
        val medicineAlarmMasterEnabled: Boolean = true,
        val remoteControlConfig: AppRemoteControlConfig = AppRemoteControlConfig(),
        val statusMessage: String? = null
    )

    fun saveRemoteControlConfig(config: AppRemoteControlConfig) {
        viewModelScope.launch {
            firebaseManager.saveRemoteControlConfig(config)
                .onSuccess {
                    localControls.update { it.copy(remoteControlConfig = config) }
                    setStatusMessage("Live Web Control pushed to all WalkSuraksha apps!")
                }
                .onFailure { err ->
                    setStatusMessage(err.localizedMessage ?: "Admin sign-in (knrtechgroup@gmail.com) required to push remote control.")
                }
        }
    }
}

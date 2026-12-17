package com.example.data

import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String, val displayLabel: String) {
    TELUGU("telugu", "తెలుగు (Telugu)"),
    ENGLISH("english", "English"),
    MIX("mix", "Telugu + English Mix");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: MIX
    }
}

enum class AppThemeMode(val code: String, val displayLabel: String) {
    SYSTEM("system", "System Default"),
    LIGHT("light", "Light Mode"),
    DARK("dark", "Dark Mode");

    companion object {
        fun fromCode(code: String?): AppThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

sealed interface AppDestination {
    data object WalkAndRun : AppDestination
    data object LiveGpsTracker : AppDestination
    data object FamilyGroup : AppDestination
    data object WaterTracker : AppDestination
    data object SleepTracker : AppDestination
    data object Breathing : AppDestination
    data object HealthTips : AppDestination
    data object DailyQuiz : AppDestination
    data object Challenges : AppDestination
    data object InsurancePlans : AppDestination
    data object Reward : AppDestination
    data object Upgrade : AppDestination
    data object ReferEarn : AppDestination
    data object Leaderboard : AppDestination
    data object Account : AppDestination
    data object EmergencyContacts : AppDestination
    data object BmiCalculator : AppDestination
    data object BpSugarTracker : AppDestination
    data object Settings : AppDestination
    data object AdminCrm : AppDestination
    data object AutomationAndWatch : AppDestination
    data object PlayStoreBuild : AppDestination
    data object VoiceControl : AppDestination
    data object MedicationReminder : AppDestination
    data object TsApEmergencyDirectory : AppDestination
    data object ParentalControl : AppDestination
    data object Closing : AppDestination
    data object SmartWatchConnect : AppDestination
}

@Immutable
data class MedicationItem(
    val id: String = "",
    val medicineName: String = "",
    val dosage: String = "", // e.g., "500mg", "1 Tablet"
    val time: String = "08:00 AM", // e.g., "08:00 AM"
    val frequency: String = "Daily", // Daily, Alternate, Weekly
    val isTakenToday: Boolean = false,
    val notes: String = ""
)

fun defaultMedicationItems(): List<MedicationItem> = listOf(
    MedicationItem(
        id = "med_1",
        medicineName = "Multivitamin & Vitamin C",
        dosage = "1 Tablet",
        time = "08:00 AM",
        frequency = "Daily",
        isTakenToday = true,
        notes = "After breakfast"
    ),
    MedicationItem(
        id = "med_2",
        medicineName = "Blood Pressure Tablet (Amlodipine)",
        dosage = "5mg",
        time = "09:00 AM",
        frequency = "Daily",
        isTakenToday = false,
        notes = "Morning prescribed by doctor"
    ),
    MedicationItem(
        id = "med_3",
        medicineName = "Calcium + D3",
        dosage = "1 Tablet",
        time = "08:00 PM",
        frequency = "Daily",
        isTakenToday = false,
        notes = "After dinner"
    )
)

@Immutable
data class QuizQuestion(
    val id: Int,
    val titleBadge: String,
    val questionEnglish: String,
    val questionTelugu: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationBilingual: String,
    val rewardCoins: Int = 5
)

@Immutable
data class TataAiaPlan(
    val id: String,
    val name: String,
    val planCategory: String,
    val premiumLabel: String,
    val coverOrIncomeLabel: String,
    val rewardVoucherLabel: String,
    val featuresEnglish: String,
    val featuresTelugu: String,
    val isFlagship: Boolean = false
)

@Immutable
data class VoucherItem(
    val id: String,
    val brand: String,
    val titleTenglish: String,
    val costCoins: Int,
    val valueRs: Int,
    val code: String
)

@Immutable
data class HealthTipItem(
    val id: Int,
    val date: String = "",
    val titleTenglish: String,
    val bodyTelugu: String,
    val bodyEnglish: String,
    val category: String,
    val tipIdKey: String = if (date.isNotBlank()) "tip_$date" else "tip_$id",
    val isFromFirebase: Boolean = false
)

@Immutable
data class ChallengeItem(
    val id: String,
    val title: String,
    val descriptionTenglish: String,
    val targetSteps: Int,
    val rewardCoins: Int
)

@Immutable
data class DailyFitnessMetric(
    val isoDate: String,
    val dayShortLabel: String,
    val steps: Int,
    val distanceKm: Float,
    val caloriesKcal: Int
)

@Immutable
data class WaterIntakeEntry(
    val id: String,
    val amountMl: Int,
    val timeLabel: String,
    val noteLabel: String
)

@Immutable
data class WaterDayHistoryItem(
    val dayLabel: String,
    val intakeMl: Int,
    val goalMl: Int = 2000,
    val isToday: Boolean = false
)

@Immutable
data class BreathingExercise(
    val id: String,
    val title: String,
    val subtitleTenglish: String,
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int,
    val postHoldSec: Int,
    val totalRounds: Int,
    val rewardCoins: Int = 5
)

@Immutable
data class EmergencyContact(
    val slotIndex: Int,
    val name: String = "",
    val phone: String = "",
    val relation: String = "",
    val isPrimary: Boolean = false,
    val avatarKey: String = ""
)

fun defaultEmergencyContactsRoster(): List<EmergencyContact> = listOf(
    EmergencyContact(
        slotIndex = 1,
        name = "Priya Sharma",
        phone = "+91 98765 43210",
        relation = "Wife • Primary Contact",
        isPrimary = true,
        avatarKey = "priya"
    ),
    EmergencyContact(
        slotIndex = 2,
        name = "Ramesh Kumar",
        phone = "+91 98123 45678",
        relation = "Brother",
        isPrimary = false,
        avatarKey = "ramesh"
    ),
    EmergencyContact(
        slotIndex = 3,
        name = "Rajesh Kumar",
        phone = "+91 99887 76655",
        relation = "Father",
        isPrimary = false,
        avatarKey = "rajesh"
    ),
    EmergencyContact(
        slotIndex = 4,
        name = "Dr. Ananya Mehta",
        phone = "+91 96543 21098",
        relation = "Family Doctor",
        isPrimary = false,
        avatarKey = "ananya"
    )
)

@Immutable
data class BmiRecord(
    val id: String = "",
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val bmiValue: Float = 24.2f,
    val category: String = "Normal",
    val adviceTenglish: String = "Maintain this with daily walking and balanced diet.",
    val date: String = "",
    val gender: String = "Male",
    val age: Int = 28,
    val goalMin: Float = 22.0f,
    val goalMax: Float = 24.9f,
    val isFromFirebase: Boolean = false
)

@Immutable
data class BpSugarRecord(
    val id: String = "",
    val systolic: Int = 120,
    val diastolic: Int = 80,
    val bloodSugarMgDl: Int = 100,
    val bpStatus: String = "Normal BP",
    val sugarStatus: String = "Normal Sugar",
    val date: String = ""
)

enum class FamilySafetyStatus(val label: String) {
    SAFE("SAFE"),
    EMERGENCY("EMERGENCY");

    companion object {
        fun fromRaw(raw: String?): FamilySafetyStatus =
            entries.firstOrNull { it.name == raw } ?: SAFE
    }
}

@Immutable
data class FamilyMemberUi(
    val id: String,
    val name: String,
    val phone: String,
    val relation: String,
    val status: FamilySafetyStatus = FamilySafetyStatus.SAFE,
    val latitude: Double = 17.5525,
    val longitude: Double = 80.6235,
    val lastUpdatedText: String = "Just now"
) {
    val mapLink: String
        get() = "https://maps.google.com/?q=$latitude,$longitude"
}

@Immutable
data class FamilySafeZone(
    val id: String,
    val name: String,
    val radiusMeters: Int = 500,
    val active: Boolean = true,
    val zoneType: String = "HOME", // HOME, OFFICE, PARK
    val latitude: Double = 17.4401,
    val longitude: Double = 78.3489
)

@Immutable
data class FamilyZoneAlert(
    val id: String = "",
    val memberName: String = "",
    val zoneName: String = "",
    val eventType: String = "ENTERED", // ENTERED or LEFT
    val timeLabel: String = "Just now"
)

fun defaultFamilySafeZones(): List<FamilySafeZone> = listOf(
    FamilySafeZone(
        id = "zone_home",
        name = "Home",
        radiusMeters = 500,
        active = true,
        zoneType = "HOME",
        latitude = 17.4418,
        longitude = 78.3472
    ),
    FamilySafeZone(
        id = "zone_office_school",
        name = "Office / School",
        radiusMeters = 300,
        active = true,
        zoneType = "OFFICE",
        latitude = 17.4452,
        longitude = 78.3526
    ),
    FamilySafeZone(
        id = "zone_green_park",
        name = "Green Park",
        radiusMeters = 400,
        active = true,
        zoneType = "PARK",
        latitude = 17.4375,
        longitude = 78.3538
    )
)

@Immutable
data class FallAlertState(
    val isVisible: Boolean = false,
    val secondsRemaining: Int = 10
)

@Immutable
data class MissingCheckState(
    val isVisible: Boolean = false,
    val secondsRemaining: Int = 15,
    val inactiveHours: Int = 2
)

@Immutable
data class FullScreenEmergencyAlertState(
    val isVisible: Boolean = false,
    val headline: String = "SOS Sent",
    val alertMessage: String = "Emergency! I need help",
    val locationLink: String = "https://www.openstreetmap.org/?mlat=17.5525&mlon=80.6235#map=15/17.5525/80.6235",
    val locationLat: Double = 17.5525,
    val locationLng: Double = 80.6235,
    val timeText: String = "",
    val contactPhone: String = "",
    val recipientNames: List<String> = emptyList(),
    val recipientPhones: List<String> = emptyList(),
    val isSosSentMode: Boolean = false,
    val isSirenPlaying: Boolean = false
)

enum class VoiceAgentResponseStatus {
    CALLING,
    FAMILY_COMING,
    CALLING_112
}

@Immutable
data class WhatsAppVoiceAgentState(
    val isVisible: Boolean = false,
    val titleText: String = "Sarvam AI Calling Indu in Telugu...",
    val subtitleAgentText: String = "Calling Family via WhatsApp Voice Agent...",
    val callLiveStatus: String = "Call Ringing...",
    val isCallConnected: Boolean = false,
    val isDemoFallbackVoice: Boolean = false,
    val backendRequestStatus: String = "Sending POST /sos-alert...",
    val teluguScriptTranscript: String = SarvamVoiceProxyClient.TELUGU_SCRIPT_MESSAGE,
    val teluguTranscript: String = SarvamVoiceProxyClient.TELUGU_ROMANIZED_MESSAGE,
    val aiTranscript: String = "Hello, I am Walk Suraksh AI. Sathish needs help near Kothagudem. Are you able to help?",
    val voiceEngineLabel: String = "Sarvam AI Telugu TTS (te-IN) • Keyless Client",
    val responseStatus: VoiceAgentResponseStatus = VoiceAgentResponseStatus.CALLING,
    val statusBannerText: String = "Call Ringing...",
    val familyName: String = "Indu",
    val familyPhone: String = "",
    val locationLat: Double = SafetyLocationHelper.KOTHAGUDEM_LAT,
    val locationLng: Double = SafetyLocationHelper.KOTHAGUDEM_LNG,
    val locationLink: String = "https://www.openstreetmap.org/?mlat=17.5525&mlon=80.6235#map=15/17.5525/80.6235",
    val locationLabel: String = "Bhadradri Kothagudem, Telangana",
    val timeText: String = "",
    val triggerSource: String = "SOS Button",
    val whatsAppLocationSent: Boolean = false
)

@Immutable
data class BirthdayCelebrationState(
    val isVisible: Boolean = false,
    val userName: String = "Friend",
    val bonusCoins: Int = 500,
    val alreadyClaimed: Boolean = false
)

@Immutable
data class GpsPoint(
    val latitude: Double,
    val longitude: Double,
    val timestampMs: Long = System.currentTimeMillis()
)

enum class GpsWalkMode(val label: String) {
    WALK("Walk"),
    RUN("Run")
}

@Immutable
data class GpsWalkSummary(
    val mode: GpsWalkMode,
    val distanceKm: Float,
    val durationMinutes: Int,
    val caloriesKcal: Int,
    val steps: Int,
    val earnedCoins: Int = 10,
    val shareBonusClaimed: Boolean = false,
    val routePoints: List<GpsPoint> = emptyList(),
    val date: String = WalkSurakshaCatalog.istDateDaysAgo(0),
    val savedToFirebase: Boolean = false
)

@Immutable
data class LiveGpsSessionState(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val mode: GpsWalkMode = GpsWalkMode.WALK,
    val routePoints: List<GpsPoint> = emptyList(),
    val distanceKm: Float = 0f,
    val elapsedSeconds: Int = 0,
    val speedKmHr: Float = 0f,
    val caloriesKcal: Int = 0,
    val stepsCount: Int = 0,
    val hasGpsFix: Boolean = false,
    val gpsStatusText: String = "Ready for GPS Walk or Run",
    val summary: GpsWalkSummary? = null
)

@Immutable
data class PedometerState(
    val isHardwareAvailable: Boolean = false,
    val isPermissionGranted: Boolean = false,
    val isLiveListening: Boolean = false,
    val sensorLabel: String = "Checking sensor...",
    val liveStepsDetected: Int = 0
)

sealed interface LeadSubmissionUiState {
    data object Idle : LeadSubmissionUiState
    data object Submitting : LeadSubmissionUiState
    data class Success(val leadId: String, val planName: String) : LeadSubmissionUiState
    data class Error(val message: String) : LeadSubmissionUiState
}

@Immutable
data class SosAlertState(
    val isVisible: Boolean = false,
    val triggerSource: String = "Button",
    val mapLink: String = "",
    val sosMessage: String = "",
    val isSirenPlaying: Boolean = false
)

sealed interface AiDailyGenState {
    data object Idle : AiDailyGenState
    data object Loading : AiDailyGenState
    data class Success(val content: GeminiDailyContent) : AiDailyGenState
    data class Error(val message: String) : AiDailyGenState
}

@Immutable
data class CrmDashboardState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val users: List<WalkUserRecord> = emptyList(),
    val redeemRequests: List<RedeemRequestRecord> = emptyList(),
    val leads: List<LeadRecord> = emptyList(),
    val sosAlerts: List<SosAlertRecord> = emptyList(),
    val familyGroups: List<FamilyGroupRecord> = emptyList(),
    val healthTips: List<HealthTipRecord> = emptyList(),
    val quizResultsCount: Int = 0,
    val dailyActive30Days: List<Int> = emptyList(),
    val lastRefreshedLabel: String = ""
)

enum class AiAgentAction(
    val token: String,
    val buttonLabel: String,
    val destination: AppDestination?
) {
    START_WALK("START_WALK", "Start Live Walk", AppDestination.LiveGpsTracker),
    TRIGGER_SOS("TRIGGER_SOS", "Trigger Family SOS", null),
    ADD_WATER("ADD_WATER", "Log +1 Glass Water", AppDestination.WaterTracker),
    OPEN_BP_SUGAR("OPEN_BP_SUGAR", "BP & Sugar Diet", AppDestination.BpSugarTracker),
    OPEN_TS_AP_EMERGENCY("OPEN_TS_AP_EMERGENCY", "TS & AP Nearby Help", AppDestination.TsApEmergencyDirectory),
    OPEN_EMERGENCY_CONTACTS("OPEN_EMERGENCY_CONTACTS", "Emergency Contacts", AppDestination.EmergencyContacts),
    OPEN_QUIZ("OPEN_QUIZ", "Daily Quiz (+5 Coins)", AppDestination.DailyQuiz),
    OPEN_MEDS("OPEN_MEDS", "Tablet Reminders", AppDestination.MedicationReminder),
    OPEN_FAMILY("OPEN_FAMILY", "Family Safety Group", AppDestination.FamilyGroup),
    OPEN_REWARDS("OPEN_REWARDS", "Redeem Rewards", AppDestination.Reward),
    OPEN_TIPS("OPEN_TIPS", "Health Tips", AppDestination.HealthTips);

    companion object {
        fun fromToken(raw: String): AiAgentAction? =
            entries.firstOrNull { it.token.equals(raw.trim(), ignoreCase = true) }
    }
}

sealed interface AiAgentStatus {
    data object Idle : AiAgentStatus
    data object Loading : AiAgentStatus
    data object Streaming : AiAgentStatus
    data class Error(val message: String) : AiAgentStatus
}

@Immutable
data class AiAgentMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val teluguText: String = "",
    val englishText: String = "",
    val actions: List<AiAgentAction> = emptyList(),
    val modelLabel: String = "Gemini AI"
)

@Immutable
data class AiAgentUiState(
    val messages: List<AiAgentMessage> = listOf(
        AiAgentMessage(
            id = "welcome_gemini",
            isUser = false,
            text = "నమస్తే! నేను మీ జెమిని ఏఐ ని. ఏ విషయమైనా తెలుగు లేదా ఇంగ్లీష్ లో అడగండి.\n\nHello! I am your Gemini AI. Ask me anything in Telugu or English.",
            teluguText = "నమస్తే! నేను మీ జెమిని ఏఐ ని. జనరల్ నాలెడ్జ్, చదువు, కోడింగ్, వంటలు, వ్యవసాయం, ఆరోగ్యం లేదా ఏ విషయమైనా తెలుగు లేదా ఇంగ్లీష్ లో అడగండి. వెంటనే సమాధానం చెబుతాను.",
            englishText = "Hello! I am your Gemini AI assistant. Ask me anything about general knowledge, studies, coding, recipes, farming, health, or daily life in Telugu or English.",
            actions = emptyList(),
            modelLabel = "Gemini AI"
        )
    ),
    val status: AiAgentStatus = AiAgentStatus.Idle,
    val streamingText: String = "",
    val streamingTeluguText: String = "",
    val streamingEnglishText: String = "",
    val voiceOutputEnabled: Boolean = true
)

@Immutable
data class WalkSurakshaUiState(
    val todaySteps: Int = 0,
    val stepGoal: Int = 3000,
    val priorWeekSteps: Int = 10313,
    val weeklyStepGoal: Int = 50000,
    val coins: Int = 250,
    val healthScore: Int = 78,
    val streakDays: Int = 5,
    val waterGlasses: Int = 6,
    val waterGoal: Int = 8,
    val waterIntakeMl: Int = 1500,
    val waterGoalMl: Int = 2000,
    val waterCoinsEarnedToday: Int = 10,
    val waterRewardClaimed: Boolean = false,
    val waterReminderEnabled: Boolean = true,
    val waterIntakeLogs: List<WaterIntakeEntry> = emptyList(),
    val water7DayHistory: List<WaterDayHistoryItem> = emptyList(),
    val sleepHours: Float = 7.5333f,
    val sleepTimeRange: String = "10:30 PM - 6:02 AM",
    val sleepGoalHours: Float = 8.0f,
    val sleepRewardClaimed: Boolean = false,
    val emergencyContacts: List<EmergencyContact> = defaultEmergencyContactsRoster(),
    val locationSharingDuringSos: Boolean = true,
    val sosAlertState: SosAlertState = SosAlertState(),
    val familyGroupCode: String = "FAM1234",
    val familyGroupName: String = "WalkSuraksha Circle",
    val familyMembers: List<FamilyMemberUi> = emptyList(),
    val fallDetectionEnabled: Boolean = true,
    val fallAlertState: FallAlertState = FallAlertState(),
    val missingCheckState: MissingCheckState = MissingCheckState(),
    val fullScreenEmergencyAlert: FullScreenEmergencyAlertState = FullScreenEmergencyAlertState(),
    val whatsAppVoiceAgent: WhatsAppVoiceAgentState = WhatsAppVoiceAgentState(),
    val userName: String = "Sai",
    val userMobile: String = "",
    val birthdayMmDd: String = "",
    val birthdayClaimedYear: Int = 0,
    val birthdayCelebration: BirthdayCelebrationState = BirthdayCelebrationState(),
    val language: AppLanguage = AppLanguage.MIX,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = false,
    val isPremiumZeroAds: Boolean = false,
    val activePlanId: String = "",
    val freeTrialUsed: Boolean = false,
    val trialExpiresAtMs: Long = 0L,
    val showRewardAdDialog: Boolean = false,
    val quizCompletedToday: Boolean = false,
    val completedQuizQuestionIds: Set<Int> = emptySet(),
    val redeemedVoucherCodes: Map<String, String> = emptyMap(),
    val lastRedeemedVoucher: VoucherItem? = null,
    val voucherShareRewardedIds: Set<String> = emptySet(),
    val liveGpsSession: LiveGpsSessionState = LiveGpsSessionState(),
    val mySubmittedLeads: List<LeadRecord> = emptyList(),
    val leadSubmissionUiState: LeadSubmissionUiState = LeadSubmissionUiState.Idle,
    val isSignedIn: Boolean = false,
    val signedInUserName: String? = null,
    val isAuthLoading: Boolean = true,
    val isMobileOtpLoggedIn: Boolean = false,
    val pedometer: PedometerState = PedometerState(),
    val smartWatchSnapshot: SmartWatchSnapshot = SmartWatchSnapshot(),
    val smartWatchConnect: SmartWatchConnectUiState = SmartWatchConnectUiState(),
    val aiDailyGenState: AiDailyGenState = AiDailyGenState.Idle,
    val activeDailyQuiz: QuizQuestion = WalkSurakshaCatalog.dayOneQuizQuestion,
    val dailyQuizQuestions: List<QuizQuestion> = WalkSurakshaCatalog.dailyFiveQuizQuestions,
    val aiGeneratedTips: List<HealthTipItem> = emptyList(),
    val todayHealthTip: HealthTipItem = WalkSurakshaCatalog.defaultTodayTip(),
    val previous7DaysTips: List<HealthTipItem> = WalkSurakshaCatalog.buildPrevious7DaysExampleTips(),
    val readHealthTipIds: Set<String> = emptySet(),
    val sharedHealthTipIds: Set<String> = emptySet(),
    val crmDashboard: CrmDashboardState = CrmDashboardState(),
    val paymentUiState: PaymentUiState = PaymentUiState(),
    val last7DaysMetrics: List<DailyFitnessMetric> = emptyList(),
    val medications: List<MedicationItem> = defaultMedicationItems(),
    val activeDestination: AppDestination = AppDestination.WalkAndRun,
    val aiAgent: AiAgentUiState = AiAgentUiState(),
    val showMobileRechargeDialog: Boolean = false,
    val parentalPolicy: ParentalPolicyState = ParentalPolicyState(),
    val deviceUsageInspection: DeviceUsageInspection = DeviceUsageInspection(),
    val screenMirrorState: ScreenMirrorLiveState = ScreenMirrorLiveState(),
    val bmiHistory: List<BmiRecord> = emptyList(),
    val safeZones: List<FamilySafeZone> = defaultFamilySafeZones(),
    val zoneAlerts: List<FamilyZoneAlert> = emptyList(),
    val statusBannerMessage: String? = null
) {
    val doubleCoinsActive: Boolean
        get() = isPremiumZeroAds

    val isRegisteredUser: Boolean
        get() = isSignedIn || isMobileOtpLoggedIn || (userName.isNotBlank() && userMobile.matches(Regex("^[0-9]{10}$")))

    val stepProgress: Float
        get() = (todaySteps.toFloat() / stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    val stepPercent: Int
        get() = ((todaySteps.toFloat() / stepGoal.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)

    val remainingSteps: Int
        get() = (stepGoal - todaySteps).coerceAtLeast(0)

    val weeklyTotalSteps: Int
        get() = if (last7DaysMetrics.isNotEmpty()) {
            last7DaysMetrics.sumOf { it.steps }
        } else {
            priorWeekSteps + todaySteps
        }

    val weeklySummaryTotalDistanceKm: Float
        get() = if (last7DaysMetrics.isNotEmpty()) {
            last7DaysMetrics.sumOf { it.distanceKm.toDouble() }.toFloat()
        } else {
            weeklyTotalSteps * 0.00075f
        }

    val weeklySummaryTotalCalories: Int
        get() = if (last7DaysMetrics.isNotEmpty()) {
            last7DaysMetrics.sumOf { it.caloriesKcal }
        } else {
            (weeklyTotalSteps * 0.04f).toInt()
        }

    val weeklyProgress: Float
        get() = (weeklyTotalSteps.toFloat() / weeklyStepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    val weeklyPercent: Int
        get() = ((weeklyTotalSteps.toFloat() / weeklyStepGoal.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)

    val weeklyRemainingSteps: Int
        get() = (weeklyStepGoal - weeklyTotalSteps).coerceAtLeast(0)

    val estimatedDistanceKm: Float
        get() = todaySteps * 0.00075f

    val estimatedCalories: Int
        get() = (todaySteps * 0.04f).toInt()

    val healthStatusLabel: String
        get() = when {
            healthScore >= 85 -> "Excellent"
            healthScore >= 70 -> "Good"
            else -> "Improving"
        }

    val completedDailyQuizCount: Int
        get() {
            val matched = dailyQuizQuestions.count { it.id in completedQuizQuestionIds }
            return if (quizCompletedToday && matched == 0) dailyQuizQuestions.size else matched
        }
}

object WalkSurakshaCatalog {
    val dailyFiveQuizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            titleBadge = "Daily Quiz • 5 Questions",
            questionEnglish = "Walking for at least 30 minutes daily can help:",
            questionTelugu = "రోజు కనీసం 30 నిమిషాలు నడవడం వల్ల ఏ లాభం కలుగుతుంది?",
            options = listOf(
                "Improve heart health",
                "Increase weight",
                "Reduce sleep",
                "Increase stress"
            ),
            correctIndex = 0,
            explanationBilingual = "Super! Roju 30 nimishalu nadavadam valla heart strong ga untundi & BP, stress taggutayi!",
            rewardCoins = 10
        ),
        QuizQuestion(
            id = 2,
            titleBadge = "Daily Quiz • 5 Questions",
            questionEnglish = "How many glasses of water are recommended daily for good health?",
            questionTelugu = "రోజు మంచి ఆరోగ్యం కోసం ఎన్ని గ్లాసుల నీళ్లు తాగాలి?",
            options = listOf(
                "2 Glasses",
                "4 Glasses",
                "8 Glasses (2 Liters)",
                "15 Glasses"
            ),
            correctIndex = 2,
            explanationBilingual = "Super! Roju minimum 8 glasses neellu tagadam valla body hydrated ga untundi & immunity peruguthundi!",
            rewardCoins = 10
        ),
        QuizQuestion(
            id = 3,
            titleBadge = "Daily Quiz • 5 Questions",
            questionEnglish = "How many hours of quality sleep do adults need every night?",
            questionTelugu = "పెద్దవారికి ప్రతి రాత్రి ఎన్ని గంటల మంచి నిద్ర అవసరం?",
            options = listOf(
                "3 to 4 Hours",
                "7 to 8 Hours",
                "12 to 14 Hours",
                "2 Hours only"
            ),
            correctIndex = 1,
            explanationBilingual = "Correct! Roju 7-8 hours nidra pothe body recovery, memory & heart health chala baguntayi!",
            rewardCoins = 10
        ),
        QuizQuestion(
            id = 4,
            titleBadge = "Daily Quiz • 5 Questions",
            questionEnglish = "Which simple habit after dinner helps keep blood sugar balanced?",
            questionTelugu = "రాత్రి భోజనం తర్వాత బ్లడ్ షుగర్ బ్యాలెన్స్ కావడానికి ఏ అలవాటు మంచిది?",
            options = listOf(
                "Sleeping immediately",
                "Eating extra sweets",
                "Drinking sugary soda",
                "A 10-minute gentle walk"
            ),
            correctIndex = 3,
            explanationBilingual = "Awesome! Ratri tinnaka 10 nimishalu slow ga nadisthe digestion & blood sugar control lo untayi!",
            rewardCoins = 10
        ),
        QuizQuestion(
            id = 5,
            titleBadge = "Daily Quiz • 5 Questions",
            questionEnglish = "Why are Emergency SOS & Family Insurance important for every household?",
            questionTelugu = "ప్రతి కుటుంబానికి ఎమర్జెన్సీ SOS మరియు లైఫ్ ఇన్సూరెన్స్ ఎందుకు ముఖ్యం?",
            options = listOf(
                "Instant safety help & financial protection",
                "To increase phone battery drain",
                "Only for long vacations",
                "Not useful for families"
            ),
            correctIndex = 0,
            explanationBilingual = "Great answer! Emergency SOS immediate help istundi, Life Suraksha mee family ki full protection istundi!",
            rewardCoins = 10
        )
    )

    val dayOneQuizQuestion: QuizQuestion = dailyFiveQuizQuestions.first()

    val breathingExercises = listOf(
        BreathingExercise(
            id = "sleep_478",
            title = "4-7-8 Breathing for Sleep",
            subtitleTenglish = "Inhale 4 Sec • Hold 7 Sec • Exhale 8 Sec • 4 Rounds = 5 Coins",
            inhaleSec = 4,
            holdSec = 7,
            exhaleSec = 8,
            postHoldSec = 0,
            totalRounds = 4,
            rewardCoins = 5
        ),
        BreathingExercise(
            id = "box_stress",
            title = "Box Breathing for Stress",
            subtitleTenglish = "Inhale 4 • Hold 4 • Exhale 4 • Hold 4 • 5 Rounds = 5 Coins",
            inhaleSec = 4,
            holdSec = 4,
            exhaleSec = 4,
            postHoldSec = 4,
            totalRounds = 5,
            rewardCoins = 5
        ),
        BreathingExercise(
            id = "deep_morning",
            title = "Deep Breathing Morning",
            subtitleTenglish = "Inhale 5 Sec • Exhale 5 Sec • 10 Times = 5 Coins",
            inhaleSec = 5,
            holdSec = 0,
            exhaleSec = 5,
            postHoldSec = 0,
            totalRounds = 10,
            rewardCoins = 5
        )
    )

    val tataAiaPlans = listOf(
        // 1. Term Insurance Plans
        TataAiaPlan(
            id = "parama_raksha_life",
            name = "Parama Raksha Life",
            planCategory = "Term Insurance",
            premiumLabel = "Min Rs 2000/month",
            coverOrIncomeLabel = "Cover Rs 1 Crore",
            rewardVoucherLabel = "Reward: 145 Coins = Rs 145 Voucher FREE",
            featuresEnglish = "• Comprehensive Rs 1 Crore Life Cover\n• Critical Illness & Accidental Death Benefit Riders\n• Tax Benefits u/s 80C & 10(10D)\n• Free Gift Voucher Reward Only",
            featuresTelugu = "• సమగ్ర ₹1 కోటి జీవిత బీమా కవర్\n• క్రిటికల్ ఇల్నెస్ & యాక్సిడెంటల్ డెత్ బెనిఫిట్ రైడర్స్\n• పన్ను మినహాయింపు u/s 80C & 10(10D)\n• ఉచిత గిఫ్ట్ వోచర్ రివార్డ్",
            isFlagship = true
        ),
        TataAiaPlan(
            id = "sampoorna_raksha_promise",
            name = "Sampoorna Raksha Promise",
            planCategory = "Term Insurance",
            premiumLabel = "Rs 650/month",
            coverOrIncomeLabel = "Cover Rs 50 Lakhs",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Pure Protection Term Plan\n• Affordable & Fixed Premium rates\n• High Sum Assured for complete family security\n• Tax Savings u/s 80C",
            featuresTelugu = "• ప్యూర్ ప్రొటెక్షన్ టర్మ్ ప్లాన్\n• అత్యంత తక్కువ స్థిరమైన ప్రీమియం\n• కుటుంబ భద్రతకు ₹50 లక్షల పెద్ద కవరేజ్\n• పన్ను ఆదా u/s 80C"
        ),
        TataAiaPlan(
            id = "maha_raksha_supreme_select",
            name = "Maha Raksha Supreme Select",
            planCategory = "Term Insurance",
            premiumLabel = "Rs 900/month",
            coverOrIncomeLabel = "Cover Rs 75 Lakhs",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Premium Term Insurance with flexible payout options\n• Terminal illness benefit included\n• High coverage at nominal rates",
            featuresTelugu = "• ఫ్లెక్సిబుల్ పేఅవుట్ ఆప్షన్లతో ప్రీమియం టర్మ్ ఇన్సూరెన్స్\n• టెర్మినల్ ఇల్నెస్ బెనిఫిట్ చేర్చబడింది\n• నామమాత్రపు రేట్లలో అత్యధిక కవరేజ్"
        ),
        TataAiaPlan(
            id = "saral_jeevan_bima",
            name = "Saral Jeevan Bima",
            planCategory = "Term Insurance",
            premiumLabel = "Rs 500/month",
            coverOrIncomeLabel = "Cover Rs 25-50 Lakhs",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Standardized Individual Term Life Insurance Plan\n• Simple terms & hassle-free claim settlement\n• Pure risk cover for family protection",
            featuresTelugu = "• స్టాండర్డైజ్డ్ ఇండివిడ్యువల్ టర్మ్ లైఫ్ ఇన్సూరెన్స్\n• సరళమైన నిబంధనలు & సులభమైన క్లెయిమ్ సెటిల్మెంట్\n• కుటుంబ రక్షణకు స్వచ్ఛమైన రిస్క్ కవర్"
        ),
        TataAiaPlan(
            id = "sampoorna_raksha_supreme",
            name = "Sampoorna Raksha Supreme",
            planCategory = "Term Insurance",
            premiumLabel = "Rs 1200/month",
            coverOrIncomeLabel = "Cover Rs 1 Crore+",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Advanced Term Insurance with Life Stage Benefits\n• Option to increase cover on major milestones\n• Comprehensive accident and disability riders",
            featuresTelugu = "• లైఫ్ స్టేజ్ బెనిఫిట్లతో కూడిన అడ్వాన్స్‌డ్ టర్మ్ ఇన్సూరెన్స్\n• ముఖ్యమైన మైలురాళ్ల వద్ద కవర్ పెంచుకునే అవకాశం\n• సమగ్ర యాక్సిడెంట్ మరియు డిసేబిలిటీ రైడర్స్"
        ),
        TataAiaPlan(
            id = "bharat_suraksha_cover",
            name = "Bharat Suraksha Cover",
            planCategory = "Term Insurance",
            premiumLabel = "Rs 400/month",
            coverOrIncomeLabel = "Cover Rs 20 Lakhs",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Pocket-friendly term protection for every Indian household\n• Guaranteed death benefit for nominees\n• Easy online onboarding",
            featuresTelugu = "• ప్రతి భారతీయ కుటుంబానికి పాకెట్ ఫ్రెండ్లీ టర్మ్ ప్రొటెక్షన్\n• నామినీలకు గ్యారెంటీడ్ డెత్ బెనిఫిట్\n• సులభమైన ఆన్‌లైన్ ఆన్‌బోర్డింగ్"
        ),

        // 2. Savings & Guaranteed Income Plans
        TataAiaPlan(
            id = "fortune_guarantee_plus",
            name = "Fortune Guarantee Plus",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 2500/month",
            coverOrIncomeLabel = "Guaranteed Income Payouts",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• 100% Guaranteed Income Payouts\n• Choice of Income Period up to 30 years\n• Life Insurance protection + Tax benefits u/s 10(10D)",
            featuresTelugu = "• 100% గ్యారెంటీడ్ ఆదాయ పేఅవుట్స్\n• 30 సంవత్సరాల వరకు ఆదాయ కాలపరిమితి ఎంపిక\n• లైఫ్ ఇన్సూరెన్స్ రక్షణ + పన్ను ప్రయోజనాలు"
        ),
        TataAiaPlan(
            id = "fortune_guarantee_secure",
            name = "Fortune Guarantee Secure",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 2000/month",
            coverOrIncomeLabel = "Guaranteed Maturity Booster",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Secure savings with guaranteed additions\n• Lump-sum maturity payout + life cover\n• Complete financial safety for family goals",
            featuresTelugu = "• గ్యారెంటీడ్ అడిషన్స్‌తో కూడిన సురక్షిత సేవింగ్స్\n• లంప్-సమ్ మెచ్యూరిటీ పేఅవుట్ + లైఫ్ కవర్\n• కుటుంబ లక్ష్యాలకు పూర్తి ఆర్థిక భద్రత"
        ),
        TataAiaPlan(
            id = "fortune_guarantee_supreme",
            name = "Fortune Guarantee Supreme",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 3500/month",
            coverOrIncomeLabel = "Supreme Regular Income",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• High return guaranteed income plan\n• Enhanced life cover multiplier options\n• Regular cash flows for lifestyle needs",
            featuresTelugu = "• అత్యధిక లాభాలు ఇచ్చే గ్యారెంటీడ్ ఆదాయ ప్రణాళిక\n• మెరుగైన లైఫ్ కవర్ మల్టిప్లైయర్ ఆప్షన్లు\n• జీవనశైలి అవసరాలకు రెగ్యులర్ క్యాష్ ఫ్లోస్"
        ),
        TataAiaPlan(
            id = "guaranteed_return_insurance_plan",
            name = "Guaranteed Return Insurance Plan",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 1800/month",
            coverOrIncomeLabel = "Assured Lump-Sum Return",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Assured lump-sum returns at maturity\n• Zero market volatility risk\n• Built-in life protection for family",
            featuresTelugu = "• మెచ్యూరిటీ సమయంలో నిర్ధారిత ఏకమొత్తం రిటర్న్స్\n• సున్నా మార్కెట్ అస్థిరత రిస్క్\n• కుటుంబం కోసం ఇన్‌బిల్ట్ లైఫ్ ప్రొటెక్షన్"
        ),
        TataAiaPlan(
            id = "shubh_flexi_income",
            name = "Shubh Flexi Income",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 2000/month",
            coverOrIncomeLabel = "Income Rs 2000/month from 11th Year",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Flexible Long-Term Income starting 11th Year\n• Guaranteed Regular Payouts + Life Cover\n• Choice of payout periods & Milestones",
            featuresTelugu = "• 11వ సంవత్సరం నుండి ప్రారంభమయ్యే ఫ్లెక్సిబుల్ లాంగ్ టర్మ్ ఆదాయం\n• గ్యారెంటీడ్ రెగ్యులర్ పేఅవుట్స్ + లైఫ్ కవర్\n• ఆదాయ కాలపరిమితి ఎంపిక"
        ),
        TataAiaPlan(
            id = "shubh_maha_life",
            name = "Shubh Maha Life",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 2200/month",
            coverOrIncomeLabel = "Maha Life Endowment Cover",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Endowment savings plan with annual bonuses\n• Enhanced family protection cover\n• Guaranteed survival benefits",
            featuresTelugu = "• వార్షిక బోనస్‌లతో కూడిన ఎండోమెంట్‌ సేవింగ్స్‌ ప్లాన్‌\n• మెరుగైన కుటుంబ రక్షణ కవర్‌\n• గ్యారెంటీడ్ సర్వైవల్ బెనిఫిట్స్"
        ),
        TataAiaPlan(
            id = "smart_income_plan",
            name = "Smart Income Plan",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 1500/month",
            coverOrIncomeLabel = "Yearly Income + Maturity",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Guaranteed Yearly Income Payouts\n• Lumpsum Maturity Benefit at end of term\n• Dual benefit of Savings & Life Insurance",
            featuresTelugu = "• ప్రతి సంవత్సరం గ్యారెంటీ ఆదాయం\n• టర్మ్ ముగిశాక మెచ్యూరిటీ సమయంలో భారీ మొత్తం\n• సేవింగ్స్ + జీవిత బీమా రెండూ కలిసి"
        ),
        TataAiaPlan(
            id = "smart_value_income",
            name = "Smart Value Income",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 1200/month",
            coverOrIncomeLabel = "Value Payouts + Protection",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Value-packed guaranteed savings and income\n• Affordable premiums with robust life cover\n• Regular cash milestones",
            featuresTelugu = "• విలువైన గ్యారెంటీడ్ సేవింగ్స్ మరియు ఆదాయం\n• బలమైన లైఫ్ కవర్‌తో సరసమైన ప్రీమియాలు\n• రెగ్యులర్ క్యాష్ మైలురాళ్లు"
        ),
        TataAiaPlan(
            id = "value_income_plan",
            name = "Value Income Plan",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 1000/month",
            coverOrIncomeLabel = "Assured Value Income",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• High value guaranteed income generation\n• Low investment threshold\n• Comprehensive death and maturity benefits",
            featuresTelugu = "• అధిక విలువ గ్యారెంటీడ్ ఆదాయ ఉత్పత్తి\n• తక్కువ పెట్టుబడి పరిమితి\n• సమగ్ర మరణ మరియు మెచ్యూరిటీ ప్రయోజనాలు"
        ),
        TataAiaPlan(
            id = "diamond_savings_plan",
            name = "Diamond Savings Plan",
            planCategory = "Savings & Income",
            premiumLabel = "Rs 4000/month",
            coverOrIncomeLabel = "Elite Diamond Maturity",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Premium elite savings plan with high wealth multiplier\n• Special loyalty additions & bonuses\n• Ultimate financial security for HNW individuals",
            featuresTelugu = "• అధిక వెల్త్ మల్టిప్లైయర్‌తో కూడిన ప్రీమియం ఎలైట్ సేవింగ్స్ ప్లాన్\n• ప్రత్యేక లాయల్టీ అడిషన్స్ & బోనస్‌లు\n• అత్యున్నత ఆర్థిక భద్రత"
        ),

        // 3. Wealth Creation & ULIP Plans
        TataAiaPlan(
            id = "smart_sip",
            name = "Smart SIP",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 3000/month",
            coverOrIncomeLabel = "Market Linked Growth + Life Cover",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Market-linked wealth creation via Systematic Investment\n• Built-in life insurance cover during investment tenure\n• Multiple fund switching options",
            featuresTelugu = "• సిస్టమాటిక్ ఇన్వెస్ట్‌మెంట్ ద్వారా మార్కెట్-లింక్డ్ సంపద సృష్టి\n• పెట్టుబడి కాలంలో ఇన్‌బిల్ట్ లైఫ్ ఇన్సూరెన్స్ కవర్\n• బహుళ ఫండ్ స్విచ్చింగ్ ఆప్షన్లు"
        ),
        TataAiaPlan(
            id = "shubh_sip",
            name = "Shubh SIP",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 2500/month",
            coverOrIncomeLabel = "Shubh Wealth Builder",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Disciplined SIP investing in equity & debt funds\n• Life cover protection for family's future\n• Wealth boosters at regular intervals",
            featuresTelugu = "• ఈక్విటీ & డెత్ ఫండ్లలో క్రమశిక్షణతో కూడిన SIP పెట్టుబడి\n• కుటుంబ భవిష్యత్తు కోసం లైఫ్ కవర్ రక్షణ\n• క్రమమైన అంతరాలలో వెల్త్ బూస్టర్స్"
        ),
        TataAiaPlan(
            id = "shubh_invest_protect",
            name = "Shubh Invest Protect",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 3000/month",
            coverOrIncomeLabel = "Investment + Protection ULIP",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Dual power of market investment and risk protection\n• Portfolio rebalancing strategies\n• Tax-free capital gains u/s 10(10D)",
            featuresTelugu = "• మార్కెట్ పెట్టుబడి మరియు రిస్క్ రక్షణ యొక్క ద్వంద్వ శక్తి\n• పోర్ట్‌ఫోలియో రీబాలెన్సింగ్ వ్యూహాలు\n• పన్ను రహిత క్యాపిటల్ గెయిన్స్ u/s 10(10D)"
        ),
        TataAiaPlan(
            id = "smart_fortune_plus",
            name = "Smart Fortune Plus",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 4000/month",
            coverOrIncomeLabel = "Smart Fortune Growth",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• High growth ULIP plan with elite fund choices\n• Guaranteed wealth boosters added to fund value\n• Comprehensive life cover",
            featuresTelugu = "• ఎలైట్ ఫండ్ ఎంపికలతో కూడిన హై గ్రోత్ ULIP ప్లాన్\n• ఫండ్ విలువకు జోడించబడిన గ్యారెంటీడ్ వెల్త్ బూస్టర్స్\n• సమగ్ర జీవిత బీమా కవర్"
        ),
        TataAiaPlan(
            id = "wealth_pro",
            name = "Wealth Pro",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 5000/month",
            coverOrIncomeLabel = "Professional Wealth Accumulation",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Professional wealth creation with zero allocation charges\n• Premium redirection & automatic portfolio management\n• Maximize returns on equity funds",
            featuresTelugu = "• సున్నా అలొకేషన్ చార్జీలతో ప్రొఫెషనల్ వెల్త్ క్రియేషన్\n• ప్రీమియం రీడైరెక్షన్ & ఆటోమేటిక్ పోర్ట్‌ఫోలియో మేనేజ్‌మెంట్\n• ఈక్విటీ ఫండ్లపై గరిష్ట రిటర్న్స్"
        ),
        TataAiaPlan(
            id = "fortune_pro",
            name = "Fortune Pro",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 4500/month",
            coverOrIncomeLabel = "Fortune Accumulator",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Robust ULIP designed for massive wealth accumulation\n• Loyalty additions added every 5 years\n• Life cover protection",
            featuresTelugu = "• భారీ సంపద కూడబెట్టుకోవడానికి రూపొందించబడిన బలమైన ULIP\n• ప్రతి 5 సంవత్సరాలకు లాయల్టీ అడిషన్స్\n• లైఫ్ కవర్ రక్షణ"
        ),
        TataAiaPlan(
            id = "fortune_maxima",
            name = "Fortune Maxima",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 6000/month",
            coverOrIncomeLabel = "Maximum Growth Portfolio",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Maximum fund allocation to growth-oriented equities\n• Special wealth additions and return accelerators\n• Life assurance protection",
            featuresTelugu = "• గ్రోత్-ఓరియెంటెడ్ ఈక్విటీలకు గరిష్ట ఫండ్ కేటాయింపు\n• ప్రత్యేక వెల్త్ అడిషన్స్ & రిటర్న్ యాక్సిలరేటర్స్\n• లైఫ్ అస్యూరెన్స్ ప్రొటెక్షన్"
        ),
        TataAiaPlan(
            id = "wealth_maxima",
            name = "Wealth Maxima",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 7500/month",
            coverOrIncomeLabel = "Ultimate Wealth Maxima",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Elite ULIP for high-net-worth individuals\n• Top-tier fund management and wealth compounding\n• Comprehensive family security cover",
            featuresTelugu = "• హెచ్‌ఎన్‌డబ్ల్యూ వ్యక్తుల కోసం ఎలైట్ ULIP\n• టాప్-టైర్ ఫండ్ మేనేజ్‌మెంట్ మరియు వెల్త్ కంపౌండింగ్\n• సమగ్ర కుటుంబ భద్రతా కవర్"
        ),
        TataAiaPlan(
            id = "shubh_wealth",
            name = "Shubh Wealth",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 3500/month",
            coverOrIncomeLabel = "Shubh Prosperity Portfolio",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Balanced market investment and life insurance\n• Prosperity boosters at maturity\n• Tax-efficient growth strategy",
            featuresTelugu = "• బ్యాలెన్సెడ్ మార్కెట్ ఇన్వెస్ట్‌మెంట్ మరియు లైఫ్ ఇన్సూరెన్స్\n• మెచ్యూరిటీ వద్ద ప్రాస్పిరిటీ బూస్టర్స్\n• పన్ను-సమర్థవంతమైన వృద్ధి వ్యూహం"
        ),
        TataAiaPlan(
            id = "isystematic_insurance_plan",
            name = "iSystematic Insurance Plan",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 3000/month",
            coverOrIncomeLabel = "Systematic Wealth ULIP",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Automated systematic unit allocation\n• Safeguards against market timing risks\n• Life cover + long-term capital appreciation",
            featuresTelugu = "• ఆటోమేటెడ్ సిస్టమాటిక్ యూనిట్ అలొకేషన్\n• మార్కెట్ టైమింగ్ రిస్క్‌ల నుండి రక్షణ\n• లైఫ్ కవర్ + దీర్ఘకాలిక మూలధన వృద్ధి"
        ),
        TataAiaPlan(
            id = "smart_sampoorna_raksha_supreme",
            name = "Smart Sampoorna Raksha Supreme",
            planCategory = "Wealth & ULIP",
            premiumLabel = "Rs 5000/month",
            coverOrIncomeLabel = "Supreme Linked Protection",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Ultimate combination of high term cover and market wealth building\n• Dual benefits in a single comprehensive plan\n• Complete peace of mind",
            featuresTelugu = "• అత్యధిక టర్మ్ కవర్ మరియు మార్కెట్ వెల్త్ బిల్డింగ్ యొక్క అద్భుతమైన కలయిక\n• ఒకే సమగ్ర ప్రణాళికలో ద్వంద్వ ప్రయోజనాలు\n• పూర్తి మనశ్శాంతి"
        ),

        // 4. Child Insurance Plans
        TataAiaPlan(
            id = "child_fortune_guarantee_plus",
            name = "Fortune Guarantee Plus (Child Special)",
            planCategory = "Child Insurance",
            premiumLabel = "Rs 3000/month",
            coverOrIncomeLabel = "Child Higher Education Fund",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Guaranteed payouts for child's higher education & career\n• Built-in Premium Waiver Benefit (future premiums waived on parent's demise)\n• Complete financial security for kids",
            featuresTelugu = "• పిల్లల ఉన్నత విద్య & కెరీర్ కోసం గ్యారెంటీడ్ పేఅవుట్స్\n• ఇన్‌బిల్ట్ ప్రీమియం వేవర్ బెనిఫిట్ (తల్లిదండ్రుల మరణిస్తే భవిష్యత్ ప్రీమియంలు మాఫీ)\n• పిల్లలకు పూర్తి ఆర్థిక భద్రత"
        ),
        TataAiaPlan(
            id = "child_fortune_guarantee_secure",
            name = "Fortune Guarantee Secure (Child Special)",
            planCategory = "Child Insurance",
            premiumLabel = "Rs 2500/month",
            coverOrIncomeLabel = "Child Milestone Security",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Secure fund accumulation for child's milestones\n• Guaranteed lump-sum at key ages (18, 21)\n• Parent death protection rider",
            featuresTelugu = "• పిల్లల మైలురాళ్ల కోసం సురక్షిత నిధి సమకూర్పు\n• కీలక వయసులలో (18, 21) గ్యారెంటీడ్ లంప్-సమ్\n• పేరెంట్ డెత్ ప్రొటెక్షన్ రైడర్"
        ),
        TataAiaPlan(
            id = "child_shubh_flexi_income",
            name = "Shubh Flexi Income (Child Plan)",
            planCategory = "Child Insurance",
            premiumLabel = "Rs 2000/month",
            coverOrIncomeLabel = "Child Income Support",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Flexible annual income support during child's college years\n• Life cover protection ensuring child's dreams never stop\n• Tax-free benefits",
            featuresTelugu = "• పిల్లల కాలేజీ సంవత్సరాలలో ఫ్లెక్సిబుల్ వార్షిక ఆదాయ మద్దతు\n• పిల్లల కలలు ఆగకుండా చూసే లైఫ్ కవర్ రక్షణ\n• పన్ను రహిత ప్రయోజనాలు"
        ),
        TataAiaPlan(
            id = "child_guaranteed_return_plan",
            name = "Guaranteed Return Insurance Plan (Child)",
            planCategory = "Child Insurance",
            premiumLabel = "Rs 2200/month",
            coverOrIncomeLabel = "Assured Child Corpus",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Assured returns for child's professional courses\n• Zero market risk corpus building\n• Waiver of premium on unfortunate events",
            featuresTelugu = "• పిల్లల ప్రొఫెషనల్ కోర్సుల కోసం నిర్ధారిత రిటర్న్స్\n• సున్నా మార్కెట్ రిస్క్ కార్పస్ బిల్డింగ్\n• దురదృష్టకర సంఘటనలలో ప్రీమియం మాఫీ"
        ),
        TataAiaPlan(
            id = "child_smart_income_plan",
            name = "Smart Income Plan (Child Edition)",
            planCategory = "Child Insurance",
            premiumLabel = "Rs 1800/month",
            coverOrIncomeLabel = "Smart Child Payouts",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Guaranteed annual payouts matching academic fees\n• Maturity bonus for career launch\n• Absolute financial backing",
            featuresTelugu = "• అకడమిక్ ఫీజులకు సరిపోయే గ్యారెంటీడ్ వార్షిక పేఅవుట్స్\n• కెరీర్ లాంచ్ కోసం మెచ్యూరిటీ బోనస్\n• సంపూర్ణ ఆర్థిక మద్దతు"
        ),

        // 5. Retirement & Pension Plans
        TataAiaPlan(
            id = "fortune_guarantee_pension",
            name = "Fortune Guarantee Pension",
            planCategory = "Retirement & Pension",
            premiumLabel = "Rs 3000/month",
            coverOrIncomeLabel = "Guaranteed Life Pension",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Guaranteed pension payouts for life post-retirement\n• Choice of single or joint life annuity\n• Financial independence in golden years",
            featuresTelugu = "• రిటైర్మెంట్ తర్వాత జీవితాంతం గ్యారెంటీడ్ పెన్షన్ పేఅవుట్స్\n• సింగిల్ లేదా జాయింట్ లైఫ్ యాన్యుటీ ఎంపిక\n• సువర్ణ సంవత్సరాలలో ఆర్థిక స్వాతంత్ర్యం"
        ),
        TataAiaPlan(
            id = "saral_pension",
            name = "Saral Pension",
            planCategory = "Retirement & Pension",
            premiumLabel = "Rs 2000/month",
            coverOrIncomeLabel = "Standardized Pension",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Simple, standardized immediate annuity plan\n• 100% purchase price return to nominees on death\n• Zero complexity retirement solution",
            featuresTelugu = "• సరళమైన, స్టాండర్డైజ్డ్ ఇమ్మీడియట్ యాన్యుటీ ప్లాన్\n• మరణంపై నామినీలకు 100% పర్చేస్ ప్రైస్ రిటర్న్\n• సున్నా సంక్లిష్టత రిటైర్మెంట్ సొల్యూషన్"
        ),
        TataAiaPlan(
            id = "smart_annuity_plan",
            name = "Smart Annuity Plan",
            planCategory = "Retirement & Pension",
            premiumLabel = "Rs 2500/month",
            coverOrIncomeLabel = "Smart Annuity Stream",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Flexible annuity options with deferred or immediate payouts\n• Higher pension rates for higher purchase prices\n• Lifetime income security",
            featuresTelugu = "• డిఫర్డ్ లేదా ఇమ్మీడియట్ పేఅవుట్లతో ఫ్లెక్సిబుల్ యాన్యుటీ ఆప్షన్లు\n• అధిక కొనుగోలు ధరలకు అధిక పెన్షన్ రేట్లు\n• జీవితకాల ఆదాయ భద్రత"
        ),
        TataAiaPlan(
            id = "smart_pension_secure",
            name = "Smart Pension Secure",
            planCategory = "Retirement & Pension",
            premiumLabel = "Rs 2200/month",
            coverOrIncomeLabel = "Secure Pension Shield",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Secure retirement income with return of purchase price\n• Protection against inflation and market crashes\n• Regular monthly/yearly pension",
            featuresTelugu = "• పర్చేస్ ప్రైస్ రిటర్న్‌తో సురక్షిత రిటైర్మెంట్ ఆదాయం\n• ద్రవ్యోల్బణం మరియు మార్కెట్ క్రాష్‌ల నుండి రక్షణ\n• రెగ్యులర్ నెలవారీ/వార్షిక పెన్షన్"
        ),
        TataAiaPlan(
            id = "shubh_flexi_pension",
            name = "Shubh Flexi Pension",
            planCategory = "Retirement & Pension",
            premiumLabel = "Rs 2000/month",
            coverOrIncomeLabel = "Flexi Retirement Builder",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Flexible retirement corpus accumulation\n• Freedom to choose retirement age (50-75)\n• Guaranteed annuity conversion",
            featuresTelugu = "• ఫ్లెక్సిబుల్ రిటైర్మెంట్ కార్పస్ అక్యుములేషన్\n• రిటైర్మెంట్ వయస్సును ఎంచుకునే స్వేచ్ఛ (50-75)\n• గ్యారెంటీడ్ యాన్యుటీ కన్వర్షన్"
        ),
        TataAiaPlan(
            id = "shubh_smart_retire",
            name = "Shubh Smart Retire",
            planCategory = "Retirement & Pension",
            premiumLabel = "Rs 2800/month",
            coverOrIncomeLabel = "Smart Retirement Income",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Smart retirement planning with bonus additions\n• Steady pension flow to maintain lifestyle\n• Comprehensive post-retirement support",
            featuresTelugu = "• బోనస్ అడిషన్స్‌తో స్మార్ట్ రిటైర్మెంట్ ప్లానింగ్\n• జీవనశైలిని కాపాడుకోవడానికి స్థిరమైన పెన్షన్ ప్రవాహం\n• సమగ్ర రిటైర్మెంట్ అనంతర మద్దతు"
        ),
        TataAiaPlan(
            id = "fortune_guarantee_retirement_ready",
            name = "Fortune Guarantee Retirement Ready",
            planCategory = "Retirement & Pension",
            premiumLabel = "Rs 3500/month",
            coverOrIncomeLabel = "Retirement Ready Corpus",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Ultimate retirement readiness plan with guaranteed additions\n• Large lump-sum plus lifelong pension option\n• Complete peace of mind",
            featuresTelugu = "• గ్యారెంటీడ్ అడిషన్స్‌తో కూడిన అల్టిమేట్ రిటైర్మెంట్ రెడీనెస్ ప్లాన్\n• పెద్ద లంప్-సమ్ ప్లస్ లైఫ్‌లాంగ్ పెన్షన్ ఆప్షన్\n• పూర్తి మనశ్శాంతి"
        ),

        // 6. Health Insurance Plans
        TataAiaPlan(
            id = "profit",
            name = "Pro-Fit",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 1000/month",
            coverOrIncomeLabel = "Health & Wellness Cover",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Comprehensive health protection + wellness rewards for walking\n• OPD and hospitalization benefits\n• Cashless claim network",
            featuresTelugu = "• సమగ్ర ఆరోగ్య రక్షణ + వాకింగ్ కోసం వెల్‌నెస్ రివార్డ్స్\n• OPD మరియు హాస్పిటలైజేషన్ ప్రయోజనాలు\n• క్యాష్‌లెస్ క్లెయిమ్ నెట్‌వర్క్"
        ),
        TataAiaPlan(
            id = "vitahealth",
            name = "VitaHealth",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 1200/month",
            coverOrIncomeLabel = "Hospitalization & Medical Cover",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Robust health insurance covering major surgeries & treatments\n• No claim bonus multipliers\n• Critical illness cover add-on",
            featuresTelugu = "• ప్రధాన సర్జరీలు & చికిత్సలను కవర్ చేసే బలమైన హెల్త్ ఇన్సూరెన్స్\n• నో క్లెయిమ్ బోనస్ మల్టిప్లైయర్స్\n• క్రిటికల్ ఇల్నెస్ కవర్ యాడ్-ఆన్"
        ),
        TataAiaPlan(
            id = "health_pro",
            name = "Health Pro",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 1500/month",
            coverOrIncomeLabel = "Professional Health Shield",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Professional health shield with annual health checkups\n• Room rent sub-limit waiver options\n• AYUSH treatment coverage",
            featuresTelugu = "• వార్షిక ఆరోగ్య పరీక్షలతో కూడిన ప్రొఫెషనల్ హెల్త్ షీల్డ్\n• రూమ్ రెంట్ సబ్-లిమిట్ వేవర్ ఆప్షన్లు\n• ఆయుష్ చికిత్స కవరేజ్"
        ),
        TataAiaPlan(
            id = "vitality_protect_advance",
            name = "Vitality Protect Advance",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 1800/month",
            coverOrIncomeLabel = "Advanced Vitality Health",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Advanced health protection linked with active lifestyle\n• Earn discounts on premiums by walking and staying fit\n• Comprehensive medical cover",
            featuresTelugu = "• చురుకైన జీవనశైలితో ముడిపడిన అడ్వాన్స్‌డ్ ఆరోగ్య రక్షణ\n• వాకింగ్ మరియు ఫిట్‌గా ఉండటం ద్వారా ప్రీమియంలలో డిస్కౌంట్లు\n• సమగ్ర వైద్య కవర్"
        ),
        TataAiaPlan(
            id = "smart_health",
            name = "Smart Health",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 1100/month",
            coverOrIncomeLabel = "Smart Medical Protection",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Smart health insurance with restoration of sum insured\n• Day care treatment coverage\n• Emergency ambulance charges included",
            featuresTelugu = "• సమ్ ఇన్సూర్డ్ పునరుద్ధరణతో కూడిన స్మార్ట్ హెల్త్ ఇన్సూరెన్స్\n• డే కేర్ చికిత్స కవరేజ్\n• ఎమర్జెన్సీ ఆంబులెన్స్ ఛార్జీలు చేర్చబడ్డాయి"
        ),
        TataAiaPlan(
            id = "health_buddy",
            name = "Health Buddy",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 800/month",
            coverOrIncomeLabel = "Family Health Buddy Cover",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Family floater health insurance plan\n• Affordable protection for spouse and children\n• Preventive health check-up benefits",
            featuresTelugu = "• ఫ్యామిలీ ఫ్లోటర్ హెల్త్ ఇన్సూరెన్స్ ప్లాన్\n• జీవిత భాగస్వామి మరియు పిల్లల కోసం సరసమైన రక్షణ\n• నివారణ ఆరోగ్య తనిఖీ ప్రయోజనాలు"
        ),
        TataAiaPlan(
            id = "health_sip",
            name = "Health SIP",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 900/month",
            coverOrIncomeLabel = "Systematic Health Savings",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Systematic premium payments for long-term health cover\n• Accumulate wellness rewards\n• Guaranteed renewability benefits",
            featuresTelugu = "• దీర్ఘకాలిక ఆరోగ్య కవర్ కోసం సిస్టమాటిక్ ప్రీమియం చెల్లింపులు\n• వెల్‌నెస్ రివార్డ్‌లను కూడబెట్టుకోండి\n• గ్యారెంటీడ్ రెన్యూవబిలిటీ ప్రయోజనాలు"
        ),
        TataAiaPlan(
            id = "sampoorna_care_cancer",
            name = "Sampoorna Care Cancer",
            planCategory = "Health Insurance",
            premiumLabel = "Rs 700/month",
            coverOrIncomeLabel = "Dedicated Cancer Shield",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Specialized cancer insurance cover at all stages (early & major)\n• Lump-sum payout on diagnosis for treatment expenses\n• Premium waiver benefits",
            featuresTelugu = "• అన్ని దశలలో (ప్రారంభ & మేజర్) ప్రత్యేక క్యాన్సర్ ఇన్సూరెన్స్ కవర్\n• చికిత్స ఖర్చుల కోసం నిర్ధారణపై లంప్-సమ్ పేఅవుట్\n• ప్రీమియం మాఫీ ప్రయోజనాలు"
        ),

        // 7. Group Insurance Plans
        TataAiaPlan(
            id = "group_term_life",
            name = "Group Term Life",
            planCategory = "Group Insurance",
            premiumLabel = "Employer / Group Sponsored",
            coverOrIncomeLabel = "Group Sum Assured",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Cost-effective group term life insurance for employees & members\n• High volume coverage with minimal underwriting\n• Quick claim settlement",
            featuresTelugu = "• ఉద్యోగులు & సభ్యుల కోసం తక్కువ ఖర్చుతో కూడిన గ్రూప్ టర్మ్ లైఫ్ ఇన్సూరెన్స్\n• తక్కువ అండర్ రైటింగ్‌తో అధిక వాల్యూమ్ కవరేజ్\n• త్వరిత క్లెయిమ్ సెటిల్మెంట్"
        ),
        TataAiaPlan(
            id = "group_loan_protect",
            name = "Group Loan Protect",
            planCategory = "Group Insurance",
            premiumLabel = "Loan Linked Premium",
            coverOrIncomeLabel = "Outstanding Loan Protection",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Protects family from loan liabilities on borrower's unfortunate demise\n• Covers housing, personal, and business loans\n• Peace of mind for borrowers",
            featuresTelugu = "• రుణగ్రహీత దురదృష్టకర మరణంపై రుణ బాధ్యతల నుండి కుటుంబాన్ని రక్షిస్తుంది\n• హౌసింగ్, పర్సనల్ మరియు బిజినెస్ లోన్లను కవర్ చేస్తుంది\n• రుణగ్రహీతలకు మనశ్శాంతి"
        ),
        TataAiaPlan(
            id = "group_employee_benefit_plan",
            name = "Group Employee Benefit Plan",
            planCategory = "Group Insurance",
            premiumLabel = "Corporate Sponsored",
            coverOrIncomeLabel = "Employee Welfare Cover",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Comprehensive employee welfare and insurance benefits\n• Tailored for corporate organizations\n• Enhances employee retention and satisfaction",
            featuresTelugu = "• సమగ్ర ఉద్యోగ సంక్షేమ మరియు బీమా ప్రయోజనాలు\n• కార్పొరేట్ సంస్థల కోసం ప్రత్యేకంగా రూపొందించబడింది\n• ఉద్యోగుల నిలుపుదల మరియు సంతృప్తిని మెరుగుపరుస్తుంది"
        ),
        TataAiaPlan(
            id = "group_sampoorna_raksha",
            name = "Group Sampoorna Raksha",
            planCategory = "Group Insurance",
            premiumLabel = "Group Sponsored",
            coverOrIncomeLabel = "Group Protection Shield",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Group protection plan for associations, societies, and groups\n• Affordable group rates with robust death benefits\n• Seamless administration",
            featuresTelugu = "• అసోసియేషన్లు, సొసైటీలు మరియు గ్రూప్‌ల కోసం గ్రూప్ ప్రొటెక్షన్ ప్లాన్\n• బలమైన మరణ ప్రయోజనాలతో సరసమైన గ్రూప్ రేట్లు\n• సులభమైన నిర్వహణ"
        ),
        TataAiaPlan(
            id = "group_sampoorna_raksha_supreme",
            name = "Group Sampoorna Raksha Supreme",
            planCategory = "Group Insurance",
            premiumLabel = "Group Sponsored",
            coverOrIncomeLabel = "Supreme Group Cover",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Premium group term insurance with accidental riders\n• High sum assured options for large corporate groups\n• Dedicated support",
            featuresTelugu = "• యాక్సిడెంటల్ రైడర్లతో కూడిన ప్రీమియం గ్రూప్ టర్మ్ ఇన్సూరెన్స్\n• పెద్ద కార్పొరేట్ గ్రూప్‌ల కోసం అధిక సమ్ అష్యూర్డ్ ఆప్షన్లు\n• ప్రత్యేక మద్దతు"
        ),
        TataAiaPlan(
            id = "group_micro_raksha_supreme",
            name = "Group Micro Raksha Supreme",
            planCategory = "Group Insurance",
            premiumLabel = "Micro Group Rates",
            coverOrIncomeLabel = "Micro Insurance Shield",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Micro-insurance protection for grassroot communities & SHGs\n• Highly affordable contributions with guaranteed benefits\n• Financial inclusion",
            featuresTelugu = "• అట్టడుగు వర్గాలు & SHGల కోసం మైక్రో-ఇన్సూరెన్స్ రక్షణ\n• గ్యారెంటీడ్ ప్రయోజనాలతో అత్యంత సరసమైన విరాళాలు\n• ఆర్థిక చేరిక"
        ),
        TataAiaPlan(
            id = "traditional_group_corporate_benefit_plan",
            name = "Traditional Group Corporate Benefit Plan",
            planCategory = "Group Insurance",
            premiumLabel = "Corporate Sponsored",
            coverOrIncomeLabel = "Traditional Corporate Benefits",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "• Traditional gratuity, leave encashment, and superannuation group solutions\n• Complies with statutory requirements\n• Trusted corporate backing",
            featuresTelugu = "• ట్రెడిషనల్ గ్రాట్యుటీ, లీవ్ ఎన్‌క్యాష్‌మెంట్ మరియు సూపర్ యానియేషన్ గ్రూప్ సొల్యూషన్స్\n• చట్టబద్ధమైన అవసరాలకు అనుగుణంగా ఉంటుంది\n• విశ్వసనీయ కార్పొరేట్ మద్దతు"
        )
    )

    val voucherCatalog = listOf(
        VoucherItem(
            id = "amazon_1000",
            brand = "Amazon Voucher",
            titleTenglish = "1000 Coins = Rs 50 Voucher",
            costCoins = 1000,
            valueRs = 50,
            code = "AMZ-WS-1050"
        ),
        VoucherItem(
            id = "flipkart_1000",
            brand = "Flipkart Voucher",
            titleTenglish = "1000 Coins = Rs 50 Voucher",
            costCoins = 1000,
            valueRs = 50,
            code = "FLK-WS-1050"
        ),
        VoucherItem(
            id = "mobile_recharge_1000",
            brand = "Mobile Recharge",
            titleTenglish = "1000 Coins = Rs 50 Recharge",
            costCoins = 1000,
            valueRs = 50,
            code = "RCH-WS-1050"
        ),
        VoucherItem(
            id = "health_checkup_1000",
            brand = "Health Checkup",
            titleTenglish = "1000 Coins = Free BP + Sugar Checkup",
            costCoins = 1000,
            valueRs = 50,
            code = "HLTH-WS-1050"
        ),
        VoucherItem(
            id = "zomato_1000",
            brand = "Zomato",
            titleTenglish = "1000 Coins = Rs 50 Voucher",
            costCoins = 1000,
            valueRs = 50,
            code = "ZMT-WS-1050"
        )
    )

    fun istDateDaysAgo(daysAgo: Int): String {
        val tz = java.util.TimeZone.getTimeZone("Asia/Kolkata")
        val cal = java.util.Calendar.getInstance(tz).apply {
            add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
        }
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
            timeZone = tz
        }
        return sdf.format(cal.time)
    }

    fun formatDisplayDate(isoDate: String): String {
        return try {
            val tz = java.util.TimeZone.getTimeZone("Asia/Kolkata")
            val parser = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { timeZone = tz }
            val formatter = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).apply { timeZone = tz }
            val date = parser.parse(isoDate)
            if (date != null) formatter.format(date) else isoDate
        } catch (_: Exception) {
            isoDate
        }
    }

    fun dayShortLabelForIstDaysAgo(daysAgo: Int): String {
        if (daysAgo == 0) return "Today"
        val tz = java.util.TimeZone.getTimeZone("Asia/Kolkata")
        val cal = java.util.Calendar.getInstance(tz).apply {
            add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
        }
        val sdf = java.text.SimpleDateFormat("EEE", java.util.Locale.US).apply {
            timeZone = tz
        }
        return sdf.format(cal.time)
    }

    val healthTips = listOf(
        HealthTipItem(
            id = 1,
            date = istDateDaysAgo(0),
            titleTenglish = "Morning Walk = Strong Heart",
            bodyEnglish = "Udayam 6 AM ki 20 nimishalu brisk walk cheyandi.\nRoju nadisthe heart strong ga untundi & BP control lo untundi.",
            bodyTelugu = "Udayam 6 AM ki 20 nimishalu brisk walk cheyandi.\nRoju nadisthe heart strong ga untundi & BP control lo untundi.",
            category = "Walk"
        ),
        HealthTipItem(
            id = 2,
            date = istDateDaysAgo(1),
            titleTenglish = "8 Glasses Neellu Rule",
            bodyEnglish = "Bhojanam mundu 1 glass clean water thagandi.\nRoju 8 glasses neellu thagithe sugar & digestion baguntayi.",
            bodyTelugu = "Bhojanam mundu 1 glass clean water thagandi.\nRoju 8 glasses neellu thagithe sugar & digestion baguntayi.",
            category = "Water"
        ),
        HealthTipItem(
            id = 3,
            date = istDateDaysAgo(2),
            titleTenglish = "10 PM - 6 AM Manchi Nidra",
            bodyEnglish = "Ratri 10 PM ki phone pakkana petti padukondi.\n7-8 hours nidra pothe body ki full strength & stress taggutundi.",
            bodyTelugu = "Ratri 10 PM ki phone pakkana petti padukondi.\n7-8 hours nidra pothe body ki full strength & stress taggutundi.",
            category = "Sleep"
        ),
        HealthTipItem(
            id = 4,
            date = istDateDaysAgo(3),
            titleTenglish = "Fresh Food & Raagi/Millet",
            bodyEnglish = "Roju bhojanam lo fresh vegetables, pappu & millets tinnandi.\nEkkuva uppu, oil taggisthe BP & Heart safe ga untayi.",
            bodyTelugu = "Roju bhojanam lo fresh vegetables, pappu & millets tinnandi.\nEkkuva uppu, oil taggisthe BP & Heart safe ga untayi.",
            category = "Food"
        ),
        HealthTipItem(
            id = 5,
            date = istDateDaysAgo(4),
            titleTenglish = "Pranayama Deep Breathing",
            bodyEnglish = "Udayam 5 nimishalu slow ga deep breath teesukoni vadalandi.\nPranayama chesthe lungs clean avuthayi & BP normal untundi.",
            bodyTelugu = "Udayam 5 nimishalu slow ga deep breath teesukoni vadalandi.\nPranayama chesthe lungs clean avuthayi & BP normal untundi.",
            category = "Breathing"
        ),
        HealthTipItem(
            id = 6,
            date = istDateDaysAgo(5),
            titleTenglish = "Post-Dinner 10-Min Walk",
            bodyEnglish = "Ratri tinnaka 10 nimishalu intlo or veedhi lo nadavandi.\nEe chinna walk sugar levels ni balance chestundi.",
            bodyTelugu = "Ratri tinnaka 10 nimishalu intlo or veedhi lo nadavandi.\nEe chinna walk sugar levels ni balance chestundi.",
            category = "Sugar"
        ),
        HealthTipItem(
            id = 7,
            date = istDateDaysAgo(6),
            titleTenglish = "Heart & Stress Care",
            bodyEnglish = "Udayam endalo 10 mins nadisthe Vitamin D vastundi.\nNavvuthoo family tho matladithe stress & heart risk taggutayi.",
            bodyTelugu = "Udayam endalo 10 mins nadisthe Vitamin D vastundi.\nNavvuthoo family tho matladithe stress & heart risk taggutayi.",
            category = "Heart"
        ),
        HealthTipItem(
            id = 8,
            date = istDateDaysAgo(7),
            titleTenglish = "Salt Less = BP Safe",
            bodyEnglish = "Pachadi & papad lo ekkuva uppu thagginchandi.\nRoju 8 glasses neellu + 30 mins walk chesthe BP control lo untundi.",
            bodyTelugu = "Pachadi & papad lo ekkuva uppu thagginchandi.\nRoju 8 glasses neellu + 30 mins walk chesthe BP control lo untundi.",
            category = "BP"
        )
    )

    fun defaultTodayTip(): HealthTipItem = healthTips.first()

    fun buildPrevious7DaysExampleTips(): List<HealthTipItem> = healthTips.drop(1)

    val challenges = listOf(
        ChallengeItem(
            id = "weekly_50k",
            title = "Weekly 50K Suraksha Target",
            descriptionTenglish = "Ee week 50,000 steps complete chesi +50 Bonus Coins gelavandi!",
            targetSteps = 50000,
            rewardCoins = 50
        ),
        ChallengeItem(
            id = "morning_walker",
            title = "Sunrise 5-Day Streak",
            descriptionTenglish = "Daily 8,000 steps for 5 days = +30 Coins FREE Voucher!",
            targetSteps = 40000,
            rewardCoins = 30
        ),
        ChallengeItem(
            id = "weekend_sprint",
            title = "Weekend 15K Walkathon",
            descriptionTenglish = "Saturday & Sunday kalipi 15,000 steps walk cheyandi.",
            targetSteps = 15000,
            rewardCoins = 25
        )
    )

    fun computeHealthScore(steps: Int, goal: Int, quizDone: Boolean): Int {
        val stepRatio = (steps.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1.2f)
        val stepComponent = ((stepRatio - 0.45f) * 28f).toInt()
        val quizBonus = if (quizDone) 5 else 0
        return (78 + stepComponent + quizBonus).coerceIn(55, 99)
    }
}

enum class WatchConnectionStatus {
    CONNECTED,
    PAIRING,
    DISCONNECTED
}

enum class WatchVisualStyle {
    GREEN_STRAP_PRO,
    SILVER_SPORT_X2,
    AMOLED_SQUARE_GTS,
    CLASSIC_ROUND
}

@Immutable
data class SmartWatchDeviceItem(
    val id: String,
    val name: String,
    val bluetoothVersion: String,
    val style: WatchVisualStyle = WatchVisualStyle.GREEN_STRAP_PRO,
    val signalRssi: Int = -54,
    val isPairedViaSystemBluetooth: Boolean = false
)

fun defaultSmartWatchDevices(): List<SmartWatchDeviceItem> = listOf(
    SmartWatchDeviceItem(
        id = "walkband_pro",
        name = "WalkBand Pro",
        bluetoothVersion = "Bluetooth 5.3",
        style = WatchVisualStyle.GREEN_STRAP_PRO,
        signalRssi = -48,
        isPairedViaSystemBluetooth = true
    ),
    SmartWatchDeviceItem(
        id = "fitwatch_x2",
        name = "FitWatch X2",
        bluetoothVersion = "Bluetooth 5.2",
        style = WatchVisualStyle.SILVER_SPORT_X2,
        signalRssi = -58
    ),
    SmartWatchDeviceItem(
        id = "amazfit_gts",
        name = "Amazfit GTS",
        bluetoothVersion = "Bluetooth 5.0",
        style = WatchVisualStyle.AMOLED_SQUARE_GTS,
        signalRssi = -63
    ),
    SmartWatchDeviceItem(
        id = "noise_colorfit",
        name = "Noise ColorFit Ultra",
        bluetoothVersion = "Bluetooth 5.3",
        style = WatchVisualStyle.CLASSIC_ROUND,
        signalRssi = -66
    ),
    SmartWatchDeviceItem(
        id = "boat_wave_call",
        name = "boAt Wave Call 2",
        bluetoothVersion = "Bluetooth 5.1",
        style = WatchVisualStyle.GREEN_STRAP_PRO,
        signalRssi = -69
    )
)

@Immutable
data class SmartWatchConnectUiState(
    val bluetoothEnabled: Boolean = true,
    val connectionStatus: WatchConnectionStatus = WatchConnectionStatus.CONNECTED,
    val selectedWatchId: String = "walkband_pro",
    val selectedWatchName: String = "WalkBand Pro",
    val bluetoothVersion: String = "Bluetooth 5.3",
    val pairingWatchId: String? = null,
    val isScanning: Boolean = false,
    val autoSyncEnabled: Boolean = true,
    val sleepTrackingEnabled: Boolean = false,
    val stepsSynced: Int = 4500,
    val distanceKmSynced: Float = 3.2f,
    val heartRateBpm: Int = 78,
    val sleepHoursSynced: Float = 7.4f,
    val caloriesSynced: Int = 185,
    val lastSyncedLabel: String = "Synced just now",
    val nextAutoSyncMinutes: Int = 10,
    val nearbyDevices: List<SmartWatchDeviceItem> = defaultSmartWatchDevices()
) {
    val sleepFormatted: String
        get() {
            val h = sleepHoursSynced.toInt().coerceAtLeast(0)
            val m = ((sleepHoursSynced - h) * 60f).toInt().coerceIn(0, 59)
            return "${h}h ${m}m"
        }
}

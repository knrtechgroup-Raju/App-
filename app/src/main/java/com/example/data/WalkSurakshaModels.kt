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
    val phone: String = ""
)

@Immutable
data class BmiRecord(
    val id: String = "",
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val bmiValue: Float = 24.2f,
    val category: String = "Normal Weight",
    val adviceTenglish: String = "Arogyamga unnaru!",
    val date: String = ""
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
    val todaySteps: Int = 1686,
    val stepGoal: Int = 3000,
    val priorWeekSteps: Int = 10313,
    val weeklyStepGoal: Int = 50000,
    val coins: Int = 250,
    val healthScore: Int = 78,
    val streakDays: Int = 5,
    val waterGlasses: Int = 2,
    val waterGoal: Int = 8,
    val waterRewardClaimed: Boolean = false,
    val sleepHours: Float = 7.0f,
    val sleepTimeRange: String = "10 PM - 6 AM",
    val sleepGoalHours: Float = 8.0f,
    val sleepRewardClaimed: Boolean = false,
    val emergencyContacts: List<EmergencyContact> = listOf(
        EmergencyContact(1, "", ""),
        EmergencyContact(2, "", ""),
        EmergencyContact(3, "", "")
    ),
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
    val notificationsEnabled: Boolean = false,
    val isPremiumZeroAds: Boolean = false,
    val activePlanId: String = "",
    val freeTrialUsed: Boolean = false,
    val trialExpiresAtMs: Long = 0L,
    val showRewardAdDialog: Boolean = false,
    val quizCompletedToday: Boolean = false,
    val redeemedVoucherCodes: Map<String, String> = emptyMap(),
    val lastRedeemedVoucher: VoucherItem? = null,
    val voucherShareRewardedIds: Set<String> = emptySet(),
    val liveGpsSession: LiveGpsSessionState = LiveGpsSessionState(),
    val mySubmittedLeads: List<LeadRecord> = emptyList(),
    val leadSubmissionUiState: LeadSubmissionUiState = LeadSubmissionUiState.Idle,
    val isSignedIn: Boolean = false,
    val signedInUserName: String? = null,
    val pedometer: PedometerState = PedometerState(),
    val smartWatchSnapshot: SmartWatchSnapshot = SmartWatchSnapshot(),
    val aiDailyGenState: AiDailyGenState = AiDailyGenState.Idle,
    val activeDailyQuiz: QuizQuestion = WalkSurakshaCatalog.dayOneQuizQuestion,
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
    val statusBannerMessage: String? = null
) {
    val doubleCoinsActive: Boolean
        get() = isPremiumZeroAds

    val isRegisteredUser: Boolean
        get() = isSignedIn || (userName.isNotBlank() && userMobile.matches(Regex("^[0-9]{10}$")))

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
}

object WalkSurakshaCatalog {
    val dayOneQuizQuestion = QuizQuestion(
        id = 1,
        titleBadge = "Daily Health Quiz • Prize 5 Coins",
        questionEnglish = "How many glasses of water are recommended daily for good health?",
        questionTelugu = "Roju manchi arogyam kosam enni glassula neellu tagali?",
        options = listOf(
            "A) 2 Glasses",
            "B) 4 Glasses",
            "C) 8 Glasses (2 Liters)",
            "D) 15 Glasses"
        ),
        correctIndex = 2,
        explanationBilingual = "Super! Roju minimum 8 glasses neellu tagadam valla body hydrated ga untundi & immunity peruguthundi!",
        rewardCoins = 5
    )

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
        TataAiaPlan(
            id = "parama_raksha_life",
            name = "Parama Raksha Life",
            planCategory = "Term Plan",
            premiumLabel = "Min Rs 2000/month",
            coverOrIncomeLabel = "Cover Rs 1 Crore",
            rewardVoucherLabel = "Reward: 145 Coins = Rs 145 Voucher FREE",
            featuresEnglish = "Life Cover + Critical Illness + Accidental",
            featuresTelugu = "జీవిత బీమా + తీవ్రమైన వ్యాధుల రక్షణ + ప్రమాద కవరేజ్ (గిఫ్ట్ వోచర్ మాత్రమే)",
            isFlagship = true
        ),
        TataAiaPlan(
            id = "sampoorna_raksha_promise",
            name = "Sampoorna Raksha Promise",
            planCategory = "Term Plan",
            premiumLabel = "Rs 650/month",
            coverOrIncomeLabel = "Cover Rs 50 Lakhs",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "NO Return Pure Protection • Affordable family safety shield",
            featuresTelugu = "రిటర్న్ లేని ప్యూర్ ప్రొటెక్షన్ • తక్కువ ప్రీమియంతో ₹50 లక్షల కుటుంబ రక్షణ"
        ),
        TataAiaPlan(
            id = "shubh_flexi_income_plus",
            name = "Shubh Flexi Income Plus",
            planCategory = "Income Plan",
            premiumLabel = "Rs 2000/month",
            coverOrIncomeLabel = "Income Rs 2000/month from 11th Year",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "Flexible long-term income starting 11th year + Life Cover",
            featuresTelugu = "11వ సంవత్సరం నుండి నెలకు ₹2000 ఆదాయం + జీవిత బీమా రక్షణ"
        ),
        TataAiaPlan(
            id = "supreme_guarantee_income",
            name = "Supreme Guarantee Income Plan",
            planCategory = "Guarantee Plan",
            premiumLabel = "Rs 3000/month",
            coverOrIncomeLabel = "Income Rs 3500/month Life Long",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "Guaranteed Rs 3500/month life-long income + Family Suraksha",
            featuresTelugu = "జీవితాంతం నెలకు ₹3500 గ్యారెంటీ ఆదాయం + కుటుంబ సురక్ష"
        ),
        TataAiaPlan(
            id = "smart_income_plan",
            name = "Smart Income Plan",
            planCategory = "Savings Plan",
            premiumLabel = "Rs 1500/month",
            coverOrIncomeLabel = "Yearly Income + Maturity",
            rewardVoucherLabel = "Reward: Voucher FREE",
            featuresEnglish = "Guaranteed yearly income payouts + lumpsum maturity benefit",
            featuresTelugu = "ప్రతి సంవత్సరం ఆదాయం + మెచ్యూరిటీ సమయంలో పూర్తి మొత్తం"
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

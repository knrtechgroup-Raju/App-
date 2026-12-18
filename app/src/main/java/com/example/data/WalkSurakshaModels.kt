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
    data object FoodDiet : AppDestination
    data object KidsGuardChatCheck : AppDestination
    data object FallCrashDetection : AppDestination
    data object ChallengeEvents : AppDestination
}

enum class MedicationDoseStatus(val label: String) {
    TAKEN("Taken"),
    MISSED("Missed"),
    UPCOMING("Upcoming")
}

enum class MedicationColorTag {
    GREEN, BLUE, ORANGE, PURPLE
}

@Immutable
data class MedicationItem(
    val id: String = "",
    val medicineName: String = "",
    val dosage: String = "", // e.g., "500 mg", "60,000 IU", "10 mg"
    val quantity: String = "1 Tablet", // e.g., "1 Tablet", "1 Capsule"
    val time: String = "8:00 AM",
    val foodTiming: String = "After Breakfast", // Before Food, After Food, After Breakfast, After Lunch, With Water, After Dinner
    val frequency: String = "Daily", // Daily, Weekly
    val isTakenToday: Boolean = false,
    val status: MedicationDoseStatus = if (isTakenToday) MedicationDoseStatus.TAKEN else MedicationDoseStatus.UPCOMING,
    val alarmEnabled: Boolean = false,
    val colorTag: MedicationColorTag = MedicationColorTag.GREEN,
    val notes: String = ""
)

fun defaultMedicationItems(): List<MedicationItem> = listOf(
    MedicationItem(
        id = "med_paracetamol",
        medicineName = "Paracetamol",
        dosage = "500 mg",
        quantity = "1 Tablet",
        time = "8:00 AM",
        foodTiming = "After Breakfast",
        frequency = "Daily",
        isTakenToday = true,
        status = MedicationDoseStatus.TAKEN,
        alarmEnabled = false,
        colorTag = MedicationColorTag.GREEN,
        notes = "After Breakfast"
    ),
    MedicationItem(
        id = "med_vit_d3",
        medicineName = "Vitamin D3",
        dosage = "60,000 IU",
        quantity = "1 Capsule",
        time = "9:00 AM",
        foodTiming = "After Lunch",
        frequency = "Weekly",
        isTakenToday = true,
        status = MedicationDoseStatus.TAKEN,
        alarmEnabled = false,
        colorTag = MedicationColorTag.BLUE,
        notes = "After Lunch"
    ),
    MedicationItem(
        id = "med_omega3",
        medicineName = "Omega 3",
        dosage = "1000 mg",
        quantity = "1 Capsule",
        time = "2:00 PM",
        foodTiming = "With Water",
        frequency = "Daily",
        isTakenToday = false,
        status = MedicationDoseStatus.MISSED,
        alarmEnabled = true,
        colorTag = MedicationColorTag.ORANGE,
        notes = "With Water"
    ),
    MedicationItem(
        id = "med_atorvastatin",
        medicineName = "Atorvastatin",
        dosage = "10 mg",
        quantity = "1 Tablet",
        time = "8:00 PM",
        foodTiming = "After Dinner",
        frequency = "Daily",
        isTakenToday = false,
        status = MedicationDoseStatus.UPCOMING,
        alarmEnabled = true,
        colorTag = MedicationColorTag.PURPLE,
        notes = "After Dinner"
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

enum class HealthTipV2Category(
    val labelEn: String,
    val labelTe: String
) {
    ALL("All", ""),
    NUTRITION("Nutrition", "పోషణ"),
    FITNESS("Fitness", "ఫిట్‌నెస్"),
    SLEEP("Sleep", "నిద్ర"),
    MINDFULNESS("Mindfulness", "మైండ్‌ఫుల్‌నెస్"),
    HYDRATION("Hydration", "హైడ్రేషన్");

    companion object {
        fun fromRawCategory(raw: String): HealthTipV2Category {
            val lower = raw.trim().lowercase()
            return when {
                "water" in lower || "hydr" in lower -> HYDRATION
                "sleep" in lower || "nidra" in lower -> SLEEP
                "food" in lower || "nutr" in lower || "fruit" in lower || "diet" in lower -> NUTRITION
                "breath" in lower || "mind" in lower || "stress" in lower || "medit" in lower -> MINDFULNESS
                "walk" in lower || "fit" in lower || "heart" in lower || "step" in lower -> FITNESS
                else -> FITNESS
            }
        }
    }
}

@Immutable
data class HealthTipV2Article(
    val tipKey: String,
    val titleEn: String,
    val titleTe: String,
    val summaryEn: String,
    val summaryTe: String,
    val detailGuide: String,
    val readMinutes: Int,
    val category: HealthTipV2Category,
    val imageRes: Int,
    val isFeatured: Boolean = false,
    val isFromFirestore: Boolean = false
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
    val secondsRemaining: Int = 30,
    val totalSeconds: Int = 30,
    val eventType: FallCrashEventType = FallCrashEventType.FALL,
    val locationLabel: String = "Banjara Hills, Hyderabad",
    val googleMapsLink: String = "https://maps.google.com/?q=17.4156,78.4347"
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
    val routePoints: List<GpsPoint> = HyderabadWalkingRoute.pointsForProgress(1.20f / 2.10f),
    val distanceKm: Float = 2.10f,
    val targetDistanceKm: Float = 2.10f,
    val completedKm: Float = 1.20f,
    val remainingKm: Float = 0.90f,
    val elapsedSeconds: Int = 1518, // 00:25:18
    val speedKmHr: Float = 5.2f,
    val caloriesKcal: Int = 118,
    val stepsCount: Int = 2845,
    val heartRateBpm: Int = 82,
    val accuracyMeters: Int = 3,
    val paceLabel: String = "7:30",
    val paceSamples: List<Float> = listOf(7.8f, 7.2f, 7.0f, 7.4f, 6.8f, 6.5f, 7.0f, 7.2f),
    val priyaAheadMeters: Int = 120,
    val routeReachedFinish: Boolean = false,
    val isCompletionRewardSaved: Boolean = false,
    val hasGpsFix: Boolean = true,
    val gpsStatusText: String = "GPS Active • Accuracy ±3 m",
    val summary: GpsWalkSummary? = null
)

object HyderabadWalkingRoute {
    // 11-node Hyderabad walking route: MG Road -> KBR Park -> Banjara Hills -> Raj Bhavan Rd -> Necklace Sagar Lake
    val waypoints: List<Pair<Double, Double>> = listOf(
        17.4065 to 78.3860, // 0.00 Start - MG Road
        17.4084 to 78.3935, // 0.10
        17.4106 to 78.4018, // 0.20 KBR Park Edge
        17.4125 to 78.4102, // 0.30
        17.4148 to 78.4190, // 0.40
        17.4169 to 78.4275, // 0.50
        17.4188 to 78.4362, // 0.60 Live Junction (~1.20 km)
        17.4204 to 78.4448, // 0.70 Banjara Hills / Raj Bhavan Rd
        17.4216 to 78.4535, // 0.80
        17.4225 to 78.4618, // 0.90 Necklace Rd
        17.4232 to 78.4695  // 1.00 Finish - Necklace Sagar Lake
    )

    fun interpolateCoordinate(progress: Float): Pair<Double, Double> {
        val clamped = progress.coerceIn(0f, 1f)
        val scaled = clamped * (waypoints.size - 1)
        val idx = scaled.toInt().coerceIn(0, waypoints.lastIndex - 1)
        val localT = (scaled - idx).coerceIn(0f, 1f)
        val a = waypoints[idx]
        val b = waypoints[idx + 1]
        val lat = a.first + (b.first - a.first) * localT
        val lng = a.second + (b.second - a.second) * localT
        return lat to lng
    }

    fun pointsForProgress(progress: Float): List<GpsPoint> {
        val clamped = progress.coerceIn(0f, 1f)
        val list = mutableListOf<GpsPoint>()
        val scaled = clamped * (waypoints.size - 1)
        val fullIdx = scaled.toInt().coerceIn(0, waypoints.lastIndex)
        for (i in 0..fullIdx) {
            val pt = waypoints[i]
            list.add(GpsPoint(pt.first, pt.second))
        }
        val interp = interpolateCoordinate(clamped)
        if (list.lastOrNull()?.latitude != interp.first || list.lastOrNull()?.longitude != interp.second) {
            list.add(GpsPoint(interp.first, interp.second))
        }
        return list
    }
}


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
    OPEN_INSURANCE("OPEN_INSURANCE", "WalkSuraksha Insurance", AppDestination.InsurancePlans),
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
    val modelLabel: String = "Gemini AI",
    val timestampLabel: String = "Just now",
    val showStepsProgressCard: Boolean = false,
    val stepsCountSnapshot: Int? = null,
    val stepGoalSnapshot: Int? = null,
    val dietTipText: String = "",
    val showWalkSurakshaCareCard: Boolean = false,
    val feedbackVote: Int = 0
)

fun defaultStarterAiMessages(): List<AiAgentMessage> = listOf(
    AiAgentMessage(
        id = "starter_user_steps",
        isUser = true,
        text = "Nenu ee roju 7500 steps nadicha, inka em cheyali?\nI walked 7500 steps today, what more should I do?",
        timestampLabel = "9:38 AM"
    ),
    AiAgentMessage(
        id = "starter_gemini_reply",
        isUser = false,
        text = "Superb! Meeku inka konchem undi. Idigo mee progress: 👏",
        teluguText = "సూపర్బ్! మీకు ఇంకా కొంచెం ఉంది. ఇదిగో మీ ప్రోగ్రెస్: ఈ రోజు 7,500 అడుగులు వేశారు. రాత్రి భోజనం తర్వాత 15-20 నిమిషాలు నడిస్తే 10,000 అడుగుల లక్ష్యం పూర్తవుతుంది.",
        englishText = "Superb! You're almost there. Walk 15-20 minutes after dinner to complete 10,000 steps. Light dinner with salad, dal & curd, plus 2 glasses of water before bed. Explore WalkSuraksha Care for OPD, hospital & wellness cover.",
        actions = listOf(AiAgentAction.START_WALK, AiAgentAction.ADD_WATER),
        modelLabel = "Gemini AI",
        timestampLabel = "Just now",
        showStepsProgressCard = true,
        stepsCountSnapshot = 7500,
        stepGoalSnapshot = 10000,
        dietTipText = "Light dinner with salad, dal & curd. Drink 2 glasses of water before bed.",
        showWalkSurakshaCareCard = true,
        feedbackVote = 0
    )
)

@Immutable
data class AiAgentUiState(
    val messages: List<AiAgentMessage> = defaultStarterAiMessages(),
    val status: AiAgentStatus = AiAgentStatus.Idle,
    val streamingText: String = "",
    val streamingTeluguText: String = "",
    val streamingEnglishText: String = "",
    val voiceOutputEnabled: Boolean = false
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
    val allFirestoreHealthTips: List<HealthTipItem> = emptyList(),
    val readHealthTipIds: Set<String> = emptySet(),
    val sharedHealthTipIds: Set<String> = emptySet(),
    val bookmarkedHealthTipIds: Set<String> = emptySet(),
    val crmDashboard: CrmDashboardState = CrmDashboardState(),
    val paymentUiState: PaymentUiState = PaymentUiState(),
    val last7DaysMetrics: List<DailyFitnessMetric> = emptyList(),
    val medications: List<MedicationItem> = defaultMedicationItems(),
    val medicineAlarmMasterEnabled: Boolean = true,
    val activeDestination: AppDestination = AppDestination.WalkAndRun,
    val aiAgent: AiAgentUiState = AiAgentUiState(),
    val showMobileRechargeDialog: Boolean = false,
    val parentalPolicy: ParentalPolicyState = ParentalPolicyState(),
    val deviceUsageInspection: DeviceUsageInspection = DeviceUsageInspection(),
    val screenMirrorState: ScreenMirrorLiveState = ScreenMirrorLiveState(),
    val bmiHistory: List<BmiRecord> = emptyList(),
    val safeZones: List<FamilySafeZone> = defaultFamilySafeZones(),
    val zoneAlerts: List<FamilyZoneAlert> = emptyList(),
    val leaderboard: LeaderboardUiState = LeaderboardUiState(),
    val foodDiet: FoodDietUiState = FoodDietUiState(),
    val kidsGuardChatCheck: KidsGuardChatCheckUiState = KidsGuardChatCheckUiState(),
    val fallCrashDetection: FallCrashDetectionUiState = FallCrashDetectionUiState(),
    val challengeEvents: ChallengeEventsUiState = ChallengeEventsUiState(),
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

enum class LeaderboardPeriod(val label: String, val badgeDateRange: String) {
    WEEKLY("Weekly", "14 Apr - 20 Apr"),
    MONTHLY("Monthly", "April 2026"),
    ALL_TIME("All Time", "All Seasons")
}

enum class LeaderboardFilter(val label: String) {
    GLOBAL("Global"),
    FRIENDS("Friends"),
    FAMILY("Family")
}

@Immutable
data class LeaderboardParticipant(
    val id: String,
    val name: String,
    val city: String,
    val weeklySteps: Int,
    val baseWeeklyCoins: Int,
    val rankDelta: Int,
    val avatarKey: String,
    val isYou: Boolean = false,
    val isFriend: Boolean = false,
    val isFamily: Boolean = false
)

fun defaultLeaderboardParticipants(currentUserName: String = "Ramesh Kumar"): List<LeaderboardParticipant> {
    val resolvedName = currentUserName.trim().let {
        if (it.isBlank() || it.equals("Sai", ignoreCase = true)) "Ramesh Kumar" else it
    }
    return listOf(
        LeaderboardParticipant(
            id = "lb_arjun",
            name = "Arjun Sharma",
            city = "Hyderabad",
            weeklySteps = 52480,
            baseWeeklyCoins = 1250,
            rankDelta = 1,
            avatarKey = "arjun",
            isFriend = true,
            isFamily = false
        ),
        LeaderboardParticipant(
            id = "lb_priya",
            name = "Priya Patel",
            city = "Bengaluru",
            weeklySteps = 48320,
            baseWeeklyCoins = 1100,
            rankDelta = 1,
            avatarKey = "priya",
            isFriend = true,
            isFamily = true
        ),
        LeaderboardParticipant(
            id = "lb_rahul",
            name = "Rahul Verma",
            city = "Chennai",
            weeklySteps = 45670,
            baseWeeklyCoins = 980,
            rankDelta = 2,
            avatarKey = "rahul",
            isFriend = true,
            isFamily = false
        ),
        LeaderboardParticipant(
            id = "lb_sneha",
            name = "Sneha Reddy",
            city = "Pune",
            weeklySteps = 42150,
            baseWeeklyCoins = 875,
            rankDelta = 2,
            avatarKey = "sneha",
            isFriend = true,
            isFamily = false
        ),
        LeaderboardParticipant(
            id = "lb_amit",
            name = "Amit Kumar",
            city = "Delhi",
            weeklySteps = 39840,
            baseWeeklyCoins = 820,
            rankDelta = 1,
            avatarKey = "amit",
            isFriend = true,
            isFamily = false
        ),
        LeaderboardParticipant(
            id = "lb_kavitha",
            name = "Kavitha Nair",
            city = "Kochi",
            weeklySteps = 37920,
            baseWeeklyCoins = 760,
            rankDelta = 1,
            avatarKey = "kavitha",
            isFriend = false,
            isFamily = true
        ),
        LeaderboardParticipant(
            id = "lb_you",
            name = resolvedName,
            city = "Hyderabad",
            weeklySteps = 35260,
            baseWeeklyCoins = 720,
            rankDelta = 2,
            avatarKey = "ramesh",
            isYou = true,
            isFriend = true,
            isFamily = true
        ),
        LeaderboardParticipant(
            id = "lb_vikram",
            name = "Vikram Singh",
            city = "Jaipur",
            weeklySteps = 33410,
            baseWeeklyCoins = 680,
            rankDelta = -1,
            avatarKey = "vikram",
            isFriend = true,
            isFamily = false
        ),
        LeaderboardParticipant(
            id = "lb_ananya",
            name = "Ananya Iyer",
            city = "Mumbai",
            weeklySteps = 31780,
            baseWeeklyCoins = 640,
            rankDelta = 1,
            avatarKey = "ananya",
            isFriend = false,
            isFamily = true
        ),
        LeaderboardParticipant(
            id = "lb_suresh",
            name = "Suresh Gupta",
            city = "Lucknow",
            weeklySteps = 30120,
            baseWeeklyCoins = 600,
            rankDelta = -2,
            avatarKey = "suresh",
            isFriend = false,
            isFamily = true
        )
    )
}

@Immutable
data class LeaderboardUiState(
    val period: LeaderboardPeriod = LeaderboardPeriod.WEEKLY,
    val filter: LeaderboardFilter = LeaderboardFilter.GLOBAL,
    val participants: List<LeaderboardParticipant> = defaultLeaderboardParticipants(),
    val userBonusWeeklySteps: Int = 0,
    val userRankChange: Int = 2,
    val currentRank: Int = 7,
    val climbedBannerText: String? = null,
    val showConfettiCelebration: Boolean = false,
    val cheeredParticipantIds: Set<String> = emptySet(),
    val lastSyncedLabel: String = "Updated just now",
    val nextUpdateMinutes: Int = 10,
    val savedToFirebase: Boolean = false
)

enum class DietMealSlot(val label: String, val defaultTime: String) {
    BREAKFAST("Breakfast", "7:30 AM"),
    LUNCH("Lunch", "1:00 PM"),
    EVENING_SNACK("Evening Snack", "5:00 PM"),
    DINNER("Dinner", "8:00 PM")
}

enum class DietFoodCategory(val label: String) {
    ALL("All"),
    SOUTH_INDIAN("South Indian"),
    MEALS_DAL("Rice, Roti & Dal"),
    PROTEIN_SNACKS("Protein & Snacks"),
    DRINKS_SALAD("Salads & Drinks")
}

@Immutable
data class IndianFoodItem(
    val id: String,
    val name: String,
    val category: DietFoodCategory,
    val servingLabel: String,
    val kcal: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
    val defaultSlot: DietMealSlot
)

@Immutable
data class DietMealPlanItem(
    val id: String,
    val slot: DietMealSlot,
    val title: String,
    val timeLabel: String,
    val itemsSummary: String,
    val kcal: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
    val isLogged: Boolean
)

@Immutable
data class LoggedCustomFoodItem(
    val id: String = "",
    val foodId: String = "",
    val name: String = "",
    val servingLabel: String = "",
    val slotName: String = DietMealSlot.LUNCH.label,
    val kcal: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val fiberG: Int = 0,
    val loggedTimeLabel: String = "Just now"
)

fun defaultDietMeals(): List<DietMealPlanItem> = listOf(
    DietMealPlanItem(
        id = "meal_breakfast",
        slot = DietMealSlot.BREAKFAST,
        title = "Breakfast",
        timeLabel = "7:30 AM",
        itemsSummary = "Idli (2), Sambar, Chutney, Sprouts Salad",
        kcal = 320,
        proteinG = 12,
        carbsG = 48,
        fatG = 7,
        fiberG = 6,
        isLogged = true
    ),
    DietMealPlanItem(
        id = "meal_lunch",
        slot = DietMealSlot.LUNCH,
        title = "Lunch",
        timeLabel = "1:00 PM",
        itemsSummary = "Brown Rice, Dal, Sabzi, Roti (2), Curd, Salad",
        kcal = 540,
        proteinG = 24,
        carbsG = 74,
        fatG = 15,
        fiberG = 9,
        isLogged = true
    ),
    DietMealPlanItem(
        id = "meal_snack",
        slot = DietMealSlot.EVENING_SNACK,
        title = "Evening Snack",
        timeLabel = "5:00 PM",
        itemsSummary = "Roasted Makhana, Mixed Nuts, Green Tea",
        kcal = 150,
        proteinG = 6,
        carbsG = 18,
        fatG = 6,
        fiberG = 3,
        isLogged = false
    ),
    DietMealPlanItem(
        id = "meal_dinner",
        slot = DietMealSlot.DINNER,
        title = "Dinner",
        timeLabel = "8:00 PM",
        itemsSummary = "Veg Khichdi, Paneer Tikka, Salad, Buttermilk",
        kcal = 380,
        proteinG = 18,
        carbsG = 52,
        fatG = 10,
        fiberG = 5,
        isLogged = false
    )
)

fun defaultIndianFoodDatabase(): List<IndianFoodItem> = listOf(
    IndianFoodItem(
        id = "food_idli",
        name = "Idli (2 pcs) with Sambar",
        category = DietFoodCategory.SOUTH_INDIAN,
        servingLabel = "2 pcs + 1 bowl",
        kcal = 180,
        proteinG = 7,
        carbsG = 32,
        fatG = 2,
        fiberG = 4,
        defaultSlot = DietMealSlot.BREAKFAST
    ),
    IndianFoodItem(
        id = "food_plain_dosa",
        name = "Plain Dosa with Chutney",
        category = DietFoodCategory.SOUTH_INDIAN,
        servingLabel = "1 dosa",
        kcal = 210,
        proteinG = 5,
        carbsG = 36,
        fatG = 5,
        fiberG = 2,
        defaultSlot = DietMealSlot.BREAKFAST
    ),
    IndianFoodItem(
        id = "food_masala_dosa",
        name = "Masala Dosa",
        category = DietFoodCategory.SOUTH_INDIAN,
        servingLabel = "1 crisp dosa",
        kcal = 340,
        proteinG = 8,
        carbsG = 52,
        fatG = 11,
        fiberG = 4,
        defaultSlot = DietMealSlot.BREAKFAST
    ),
    IndianFoodItem(
        id = "food_poha",
        name = "Kanda Poha with Peanuts",
        category = DietFoodCategory.SOUTH_INDIAN,
        servingLabel = "1 bowl (200g)",
        kcal = 250,
        proteinG = 6,
        carbsG = 42,
        fatG = 6,
        fiberG = 3,
        defaultSlot = DietMealSlot.BREAKFAST
    ),
    IndianFoodItem(
        id = "food_upma",
        name = "Vegetable Rava Upma",
        category = DietFoodCategory.SOUTH_INDIAN,
        servingLabel = "1 bowl (200g)",
        kcal = 230,
        proteinG = 6,
        carbsG = 38,
        fatG = 6,
        fiberG = 3,
        defaultSlot = DietMealSlot.BREAKFAST
    ),
    IndianFoodItem(
        id = "food_moong_chilla",
        name = "Moong Dal Chilla (2 pcs)",
        category = DietFoodCategory.PROTEIN_SNACKS,
        servingLabel = "2 chillas",
        kcal = 240,
        proteinG = 14,
        carbsG = 30,
        fatG = 6,
        fiberG = 5,
        defaultSlot = DietMealSlot.BREAKFAST
    ),
    IndianFoodItem(
        id = "food_brown_rice",
        name = "Brown Rice (Steamed)",
        category = DietFoodCategory.MEALS_DAL,
        servingLabel = "1 cup (180g)",
        kcal = 215,
        proteinG = 5,
        carbsG = 44,
        fatG = 2,
        fiberG = 4,
        defaultSlot = DietMealSlot.LUNCH
    ),
    IndianFoodItem(
        id = "food_steamed_rice",
        name = "Steamed White Rice",
        category = DietFoodCategory.MEALS_DAL,
        servingLabel = "1 cup (180g)",
        kcal = 205,
        proteinG = 4,
        carbsG = 45,
        fatG = 1,
        fiberG = 1,
        defaultSlot = DietMealSlot.LUNCH
    ),
    IndianFoodItem(
        id = "food_roti",
        name = "Whole Wheat Roti / Chapati",
        category = DietFoodCategory.MEALS_DAL,
        servingLabel = "2 rotis",
        kcal = 170,
        proteinG = 6,
        carbsG = 34,
        fatG = 2,
        fiberG = 4,
        defaultSlot = DietMealSlot.LUNCH
    ),
    IndianFoodItem(
        id = "food_dal_tadka",
        name = "Toor Dal Tadka",
        category = DietFoodCategory.MEALS_DAL,
        servingLabel = "1 katori (150g)",
        kcal = 180,
        proteinG = 9,
        carbsG = 24,
        fatG = 5,
        fiberG = 5,
        defaultSlot = DietMealSlot.LUNCH
    ),
    IndianFoodItem(
        id = "food_veg_khichdi",
        name = "Moong Veg Khichdi",
        category = DietFoodCategory.MEALS_DAL,
        servingLabel = "1 bowl (250g)",
        kcal = 290,
        proteinG = 11,
        carbsG = 46,
        fatG = 6,
        fiberG = 6,
        defaultSlot = DietMealSlot.DINNER
    ),
    IndianFoodItem(
        id = "food_rajma_chawal",
        name = "Rajma Masala Bowl",
        category = DietFoodCategory.MEALS_DAL,
        servingLabel = "1 katori (180g)",
        kcal = 220,
        proteinG = 11,
        carbsG = 32,
        fatG = 5,
        fiberG = 7,
        defaultSlot = DietMealSlot.LUNCH
    ),
    IndianFoodItem(
        id = "food_paneer_tikka",
        name = "Grilled Paneer Tikka",
        category = DietFoodCategory.PROTEIN_SNACKS,
        servingLabel = "150g (6 cubes)",
        kcal = 265,
        proteinG = 18,
        carbsG = 8,
        fatG = 17,
        fiberG = 2,
        defaultSlot = DietMealSlot.DINNER
    ),
    IndianFoodItem(
        id = "food_sprouts_salad",
        name = "Moong Sprouts Salad",
        category = DietFoodCategory.DRINKS_SALAD,
        servingLabel = "1 bowl (120g)",
        kcal = 135,
        proteinG = 9,
        carbsG = 20,
        fatG = 2,
        fiberG = 6,
        defaultSlot = DietMealSlot.BREAKFAST
    ),
    IndianFoodItem(
        id = "food_roasted_makhana",
        name = "Roasted Makhana & Almonds",
        category = DietFoodCategory.PROTEIN_SNACKS,
        servingLabel = "1 cup (40g)",
        kcal = 150,
        proteinG = 6,
        carbsG = 18,
        fatG = 6,
        fiberG = 3,
        defaultSlot = DietMealSlot.EVENING_SNACK
    ),
    IndianFoodItem(
        id = "food_curd",
        name = "Fresh Home Curd (Dahi)",
        category = DietFoodCategory.DRINKS_SALAD,
        servingLabel = "1 katori (150g)",
        kcal = 98,
        proteinG = 6,
        carbsG = 8,
        fatG = 4,
        fiberG = 0,
        defaultSlot = DietMealSlot.LUNCH
    ),
    IndianFoodItem(
        id = "food_buttermilk",
        name = "Spiced Buttermilk (Chaas)",
        category = DietFoodCategory.DRINKS_SALAD,
        servingLabel = "1 tall glass (250ml)",
        kcal = 55,
        proteinG = 3,
        carbsG = 5,
        fatG = 2,
        fiberG = 0,
        defaultSlot = DietMealSlot.DINNER
    ),
    IndianFoodItem(
        id = "food_fruit_bowl",
        name = "Seasonal Fruit Bowl (Guava, Apple, Papaya)",
        category = DietFoodCategory.DRINKS_SALAD,
        servingLabel = "1 bowl (180g)",
        kcal = 110,
        proteinG = 2,
        carbsG = 26,
        fatG = 1,
        fiberG = 5,
        defaultSlot = DietMealSlot.EVENING_SNACK
    )
)

@Immutable
data class FoodDietUiState(
    val date: String = WalkSurakshaCatalog.istDateDaysAgo(0),
    val calorieGoal: Int = 2000,
    val proteinGoalG: Int = 120,
    val carbsGoalG: Int = 250,
    val fatGoalG: Int = 70,
    val fiberGoalG: Int = 30,
    // Baseline mid-morning nutrition (protein shake + fruit bowl = 380 Kcal, 42g P, 23g C, 16g F, 3g Fiber)
    // Combined with default Breakfast (320) + Lunch (540), starts cleanly at 1,240 / 2,000 Kcal (62%),
    // 78g / 120g Protein (65%), 145g / 250g Carbs (58%), 38g / 70g Fat (54%), 18g / 30g Fiber.
    val baselineKcal: Int = 380,
    val baselineProteinG: Int = 42,
    val baselineCarbsG: Int = 23,
    val baselineFatG: Int = 16,
    val baselineFiberG: Int = 3,
    val meals: List<DietMealPlanItem> = defaultDietMeals(),
    val customLoggedFoods: List<LoggedCustomFoodItem> = emptyList(),
    val indianFoodsCatalog: List<IndianFoodItem> = defaultIndianFoodDatabase(),
    val healthyTipIndex: Int = 0,
    val savedToFirebase: Boolean = false,
    val lastSyncedLabel: String = "Synced just now"
) {
    val totalKcal: Int
        get() = baselineKcal + meals.filter { it.isLogged }.sumOf { it.kcal } + customLoggedFoods.sumOf { it.kcal }

    val remainingKcal: Int
        get() = (calorieGoal - totalKcal).coerceAtLeast(0)

    val caloriePercent: Int
        get() = ((totalKcal.toFloat() / calorieGoal.coerceAtLeast(1)) * 100f).toInt().coerceIn(0, 100)

    val calorieProgress: Float
        get() = (totalKcal.toFloat() / calorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    val proteinG: Int
        get() = baselineProteinG + meals.filter { it.isLogged }.sumOf { it.proteinG } + customLoggedFoods.sumOf { it.proteinG }

    val carbsG: Int
        get() = baselineCarbsG + meals.filter { it.isLogged }.sumOf { it.carbsG } + customLoggedFoods.sumOf { it.carbsG }

    val fatG: Int
        get() = baselineFatG + meals.filter { it.isLogged }.sumOf { it.fatG } + customLoggedFoods.sumOf { it.fatG }

    val fiberG: Int
        get() = baselineFiberG + meals.filter { it.isLogged }.sumOf { it.fiberG } + customLoggedFoods.sumOf { it.fiberG }

    val dietHealthScore: Int
        get() {
            val loggedCount = meals.count { it.isLogged }
            val extraCount = customLoggedFoods.size.coerceAtMost(4)
            return (74 + loggedCount * 4 + extraCount * 2).coerceIn(60, 98)
        }
}

enum class ChatCheckFilter(val label: String) {
    ALL_ALERTS("All Alerts"),
    WHATSAPP("WhatsApp"),
    SMS("SMS")
}

enum class SmsCheckFilter(val label: String) {
    ALL("All"),
    SPAM("Spam"),
    STRANGER("Stranger"),
    LINKS("Links")
}

enum class SafetyAlertSource(val label: String) {
    WHATSAPP("WhatsApp"),
    SMS("SMS")
}

enum class SafetyRiskLevel(val badgeLabel: String) {
    HIGH("HIGH RISK"),
    MEDIUM("MEDIUM"),
    LOW("LOW RISK")
}

enum class SafetyAlertCategory {
    UNKNOWN_CONTACT,
    INAPPROPRIATE_WORDS,
    LOCATION_SHARING,
    NEW_GROUP,
    SUSPICIOUS_LINK,
    OTP_SHARING,
    STRANGER_SMS,
    BULLYING
}

enum class SafetySenderType(val label: String) {
    UNKNOWN("Unknown"),
    KNOWN("Known")
}

enum class SafetyActionStatus(val label: String) {
    PENDING("Pending"),
    BLOCKED("Blocked"),
    REPORTED("Reported"),
    ALLOWED("Allowed")
}

@Immutable
data class KidsGuardChatAlert(
    val id: String,
    val source: SafetyAlertSource,
    val title: String,
    val category: SafetyAlertCategory,
    val riskLevel: SafetyRiskLevel,
    val senderType: SafetySenderType,
    val firstSeenLabel: String,
    val maskedPreviewLabel: String,
    val riskSignalSummary: String,
    val useBlockPrimaryAction: Boolean,
    val smsSubTags: Set<SmsCheckFilter> = emptySet(),
    val actionStatus: SafetyActionStatus = SafetyActionStatus.PENDING
)

fun defaultKidsGuardChatAlerts(): List<KidsGuardChatAlert> = listOf(
    KidsGuardChatAlert(
        id = "alert_wa_unknown",
        source = SafetyAlertSource.WHATSAPP,
        title = "Unknown Contact",
        category = SafetyAlertCategory.UNKNOWN_CONTACT,
        riskLevel = SafetyRiskLevel.HIGH,
        senderType = SafetySenderType.UNKNOWN,
        firstSeenLabel = "Today, 8:24 AM",
        maskedPreviewLabel = "Chat preview hidden for privacy",
        riskSignalSummary = "Stranger contact + suspicious link",
        useBlockPrimaryAction = true
    ),
    KidsGuardChatAlert(
        id = "alert_wa_words",
        source = SafetyAlertSource.WHATSAPP,
        title = "Inappropriate Words Detected",
        category = SafetyAlertCategory.INAPPROPRIATE_WORDS,
        riskLevel = SafetyRiskLevel.MEDIUM,
        senderType = SafetySenderType.KNOWN,
        firstSeenLabel = "Today, 7:15 AM",
        maskedPreviewLabel = "Content masked • Tap to review safely",
        riskSignalSummary = "On-device word safety flag (Sender: Known)",
        useBlockPrimaryAction = false
    ),
    KidsGuardChatAlert(
        id = "alert_wa_location",
        source = SafetyAlertSource.WHATSAPP,
        title = "Location Sharing Attempt",
        category = SafetyAlertCategory.LOCATION_SHARING,
        riskLevel = SafetyRiskLevel.HIGH,
        senderType = SafetySenderType.UNKNOWN,
        firstSeenLabel = "Yesterday, 6:40 PM",
        maskedPreviewLabel = "Shared location hidden for safety",
        riskSignalSummary = "Live GPS pin request from Unknown sender",
        useBlockPrimaryAction = true
    ),
    KidsGuardChatAlert(
        id = "alert_wa_group",
        source = SafetyAlertSource.WHATSAPP,
        title = "New Group Added",
        category = SafetyAlertCategory.NEW_GROUP,
        riskLevel = SafetyRiskLevel.LOW,
        senderType = SafetySenderType.KNOWN,
        firstSeenLabel = "Yesterday, 4:12 PM",
        maskedPreviewLabel = "Group name hidden • Safe preview",
        riskSignalSummary = "Added to new chat group (Sender: Known)",
        useBlockPrimaryAction = false
    ),
    KidsGuardChatAlert(
        id = "alert_sms_link",
        source = SafetyAlertSource.SMS,
        title = "Suspicious Link in SMS",
        category = SafetyAlertCategory.SUSPICIOUS_LINK,
        riskLevel = SafetyRiskLevel.HIGH,
        senderType = SafetySenderType.UNKNOWN,
        firstSeenLabel = "Today, 9:02 AM",
        maskedPreviewLabel = "Message & link hidden for safety",
        riskSignalSummary = "Phishing short-link signal from Unknown sender",
        useBlockPrimaryAction = true,
        smsSubTags = setOf(SmsCheckFilter.SPAM, SmsCheckFilter.LINKS)
    ),
    KidsGuardChatAlert(
        id = "alert_sms_otp",
        source = SafetyAlertSource.SMS,
        title = "OTP Sharing Attempt",
        category = SafetyAlertCategory.OTP_SHARING,
        riskLevel = SafetyRiskLevel.HIGH,
        senderType = SafetySenderType.UNKNOWN,
        firstSeenLabel = "Today, 8:17 AM",
        maskedPreviewLabel = "Sensitive content protected",
        riskSignalSummary = "OTP / verification code lure detected locally",
        useBlockPrimaryAction = true,
        smsSubTags = setOf(SmsCheckFilter.SPAM, SmsCheckFilter.STRANGER)
    ),
    KidsGuardChatAlert(
        id = "alert_sms_stranger",
        source = SafetyAlertSource.SMS,
        title = "Unknown Number Message",
        category = SafetyAlertCategory.STRANGER_SMS,
        riskLevel = SafetyRiskLevel.MEDIUM,
        senderType = SafetySenderType.UNKNOWN,
        firstSeenLabel = "Yesterday, 7:28 PM",
        maskedPreviewLabel = "Number masked • Preview hidden",
        riskSignalSummary = "Unsaved number SMS ping (Sender: Unknown)",
        useBlockPrimaryAction = false,
        smsSubTags = setOf(SmsCheckFilter.STRANGER)
    ),
    KidsGuardChatAlert(
        id = "alert_sms_bullying",
        source = SafetyAlertSource.SMS,
        title = "Bullying Language Detected",
        category = SafetyAlertCategory.BULLYING,
        riskLevel = SafetyRiskLevel.MEDIUM,
        senderType = SafetySenderType.KNOWN,
        firstSeenLabel = "Yesterday, 5:03 PM",
        maskedPreviewLabel = "Content masked • Tap to review safely",
        riskSignalSummary = "Harassment tone flagged on-device (Sender: Known)",
        useBlockPrimaryAction = false,
        smsSubTags = setOf(SmsCheckFilter.SPAM)
    )
)

@Immutable
data class KidsGuardChatCheckUiState(
    val activeFilter: ChatCheckFilter = ChatCheckFilter.ALL_ALERTS,
    val activeSmsSubFilter: SmsCheckFilter = SmsCheckFilter.ALL,
    val selectedAlertId: String? = null,
    val alerts: List<KidsGuardChatAlert> = defaultKidsGuardChatAlerts(),
    val autoProtectionOn: Boolean = true,
    val lastOnDeviceScanLabel: String = "On-Device AI Active • Privacy Protected",
    val savedToFirebase: Boolean = false
) {
    val unreviewedAlertsCount: Int
        get() = alerts.count { it.actionStatus == SafetyActionStatus.PENDING }

    val unreviewedSmsCount: Int
        get() = alerts.count { it.source == SafetyAlertSource.SMS && it.actionStatus == SafetyActionStatus.PENDING }
}

enum class FallCrashEventType(val label: String, val firebaseValue: String) {
    FALL("Fall", "Fall"),
    CRASH("Crash", "Crash"),
    MANUAL_SOS("Manual SOS", "Manual SOS")
}

enum class FallCrashSensitivity(
    val label: String,
    val freeFallThresholdG: Float,
    val fallImpactThresholdG: Float,
    val crashImpactThresholdG: Float,
    val gyroRotationThresholdRad: Float
) {
    LOW("Low", 0.35f, 3.10f, 4.80f, 5.2f),
    MEDIUM("Medium", 0.45f, 2.65f, 4.00f, 4.0f),
    HIGH("High", 0.56f, 2.20f, 3.30f, 3.1f)
}

enum class FallCrashOutcome(val label: String) {
    AUTO_SOS_SENT("Auto SOS Sent"),
    MANUAL_SOS_SENT("Manual SOS Sent"),
    CANCELLED_SAFE("Cancelled (I am OK)")
}

@Immutable
data class FallCrashEventRecord(
    val id: String = "",
    val eventType: String = "Fall",
    val outcome: String = "Auto SOS Sent",
    val sensitivity: String = "Medium",
    val latitude: Double = 17.4156,
    val longitude: Double = 78.4347,
    val locationLabel: String = "Banjara Hills, Hyderabad",
    val googleMapsLink: String = "https://maps.google.com/?q=17.4156,78.4347",
    val timeLabel: String = ""
)

fun defaultFallCrashContacts(): List<EmergencyContact> = listOf(
    EmergencyContact(
        slotIndex = 1,
        name = "Priya Sharma",
        phone = "+91 98765 43210",
        relation = "Wife • Primary",
        isPrimary = true,
        avatarKey = "priya"
    ),
    EmergencyContact(
        slotIndex = 2,
        name = "Rahul Kumar",
        phone = "+91 98123 45678",
        relation = "Son",
        isPrimary = false,
        avatarKey = "rahul"
    ),
    EmergencyContact(
        slotIndex = 3,
        name = "Asha Devi",
        phone = "+91 99887 76655",
        relation = "Mother",
        isPrimary = false,
        avatarKey = "asha"
    )
)

@Immutable
data class FallCrashDetectionUiState(
    val protectionActive: Boolean = true,
    val fallDetectionEnabled: Boolean = true,
    val crashDetectionEnabled: Boolean = true,
    val sensitivity: FallCrashSensitivity = FallCrashSensitivity.MEDIUM,
    val autoAlertSeconds: Int = 30,
    val liveLatitude: Double = 17.4156,
    val liveLongitude: Double = 78.4347,
    val liveLocationLabel: String = "Banjara Hills, Hyderabad",
    val lastLocationUpdatedLabel: String = "Updated just now",
    val contacts: List<EmergencyContact> = defaultFallCrashContacts(),
    val recentEvents: List<FallCrashEventRecord> = emptyList(),
    val hasAccelerometer: Boolean = true,
    val hasGyroscope: Boolean = true,
    val gpsActive: Boolean = true,
    val savedToFirebase: Boolean = false
) {
    val allSensorsOn: Boolean
        get() = protectionActive && (fallDetectionEnabled || crashDetectionEnabled)
}

enum class ChallengeEventFilter(val label: String) {
    ALL("All"),
    ONGOING("Ongoing"),
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    FRIENDS("Friends")
}

enum class ChallengeEventCategory(
    val headerLabel: String,
    val badgeLabel: String
) {
    STEP_CHALLENGE("STEP CHALLENGE", "FEATURED"),
    WEEKEND_CHALLENGE("WEEKEND CHALLENGE", "FAMILY"),
    CITY_CHALLENGE("CITY CHALLENGE", "CITY")
}

enum class ChallengeEventLifecycle {
    ONGOING,
    UPCOMING,
    COMPLETED
}

@Immutable
data class ChallengeEventItem(
    val id: String,
    val title: String,
    val dateMonth: String,
    val dateDay: String,
    val dateWeekday: String = "",
    val category: ChallengeEventCategory,
    val lifecycle: ChallengeEventLifecycle,
    val location: String,
    val timeLabel: String,
    val prizeCoins: Int,
    val joinedCountLabel: String,
    val friendsGoingLabel: String,
    val stepsGoalPill: String,
    val targetSteps: Int,
    val distanceKm: Float,
    val hasFriendsJoined: Boolean = true,
    val isJoined: Boolean = false,
    val reminderSet1HrBefore: Boolean = false,
    val reminderTimeLabel: String = "",
    val isPrimaryFillButton: Boolean = false,
    val isEventDayToday: Boolean = false,
    val photoKey: String = "marathon"
)

fun defaultChallengeEvents(): List<ChallengeEventItem> = listOf(
    ChallengeEventItem(
        id = "hyderabad_morning_walk_2026",
        title = "Hyderabad Morning Walk Marathon",
        dateMonth = "APR",
        dateDay = "20",
        dateWeekday = "SUN",
        category = ChallengeEventCategory.STEP_CHALLENGE,
        lifecycle = ChallengeEventLifecycle.UPCOMING,
        location = "Hussain Sagar, Hyderabad",
        timeLabel = "6:00 AM Onwards",
        prizeCoins = 500,
        joinedCountLabel = "+2.4k Joined",
        friendsGoingLabel = "Friends Going",
        stepsGoalPill = "10,000 Steps • 5 KM",
        targetSteps = 10000,
        distanceKm = 5.0f,
        hasFriendsJoined = true,
        isJoined = false,
        reminderSet1HrBefore = false,
        reminderTimeLabel = "Apr 20 • 5:00 AM (1 hr before)",
        isPrimaryFillButton = true,
        isEventDayToday = false,
        photoKey = "marathon"
    ),
    ChallengeEventItem(
        id = "weekend_family_walk_2026",
        title = "Weekend Family Walk Fest",
        dateMonth = "APR",
        dateDay = "27",
        dateWeekday = "",
        category = ChallengeEventCategory.WEEKEND_CHALLENGE,
        lifecycle = ChallengeEventLifecycle.UPCOMING,
        location = "PVNR Marg, Hyderabad",
        timeLabel = "7:00 AM • Sat-Sun",
        prizeCoins = 300,
        joinedCountLabel = "+1.8k Joined",
        friendsGoingLabel = "Friends Going",
        stepsGoalPill = "5,000 Steps • Family Friendly",
        targetSteps = 5000,
        distanceKm = 2.8f,
        hasFriendsJoined = true,
        isJoined = false,
        reminderSet1HrBefore = false,
        reminderTimeLabel = "Apr 27 • 6:00 AM (1 hr before)",
        isPrimaryFillButton = false,
        isEventDayToday = false,
        photoKey = "family"
    ),
    ChallengeEventItem(
        id = "seven_day_step_sprint_2026",
        title = "7-Day Step Sprint Challenge",
        dateMonth = "MAY",
        dateDay = "04",
        dateWeekday = "",
        category = ChallengeEventCategory.CITY_CHALLENGE,
        lifecycle = ChallengeEventLifecycle.UPCOMING,
        location = "Anywhere • Virtual",
        timeLabel = "Apr 28 – May 04",
        prizeCoins = 1000,
        joinedCountLabel = "+5.1k Joined",
        friendsGoingLabel = "3 Friends Joined",
        stepsGoalPill = "50,000 Steps in 7 Days",
        targetSteps = 50000,
        distanceKm = 35.0f,
        hasFriendsJoined = true,
        isJoined = false,
        reminderSet1HrBefore = false,
        reminderTimeLabel = "Apr 28 • 5:00 AM (1 hr before)",
        isPrimaryFillButton = false,
        isEventDayToday = false,
        photoKey = "sprint"
    ),
    ChallengeEventItem(
        id = "necklaceroad_event_day_live_2026",
        title = "Necklace Road Sunrise Event Walk",
        dateMonth = "LIVE",
        dateDay = "NOW",
        dateWeekday = "TODAY",
        category = ChallengeEventCategory.STEP_CHALLENGE,
        lifecycle = ChallengeEventLifecycle.ONGOING,
        location = "Necklace Road, Hyderabad",
        timeLabel = "Ongoing • Live GPS Track",
        prizeCoins = 400,
        joinedCountLabel = "+1.2k Walking",
        friendsGoingLabel = "4 Friends Active",
        stepsGoalPill = "6,000 Steps • 3.2 KM",
        targetSteps = 6000,
        distanceKm = 3.2f,
        hasFriendsJoined = true,
        isJoined = true,
        reminderSet1HrBefore = true,
        reminderTimeLabel = "Event Day Active Now",
        isPrimaryFillButton = true,
        isEventDayToday = true,
        photoKey = "marathon"
    ),
    ChallengeEventItem(
        id = "kbr_park_completed_walk_2026",
        title = "KBR Park Morning Heritage Walk",
        dateMonth = "APR",
        dateDay = "13",
        dateWeekday = "DONE",
        category = ChallengeEventCategory.CITY_CHALLENGE,
        lifecycle = ChallengeEventLifecycle.COMPLETED,
        location = "KBR Park, Jubilee Hills",
        timeLabel = "Completed • Apr 13",
        prizeCoins = 350,
        joinedCountLabel = "3.0k Finished",
        friendsGoingLabel = "2 Friends Completed",
        stepsGoalPill = "8,000 Steps • Completed ✓",
        targetSteps = 8000,
        distanceKm = 4.2f,
        hasFriendsJoined = true,
        isJoined = true,
        reminderSet1HrBefore = false,
        reminderTimeLabel = "Reward Credited",
        isPrimaryFillButton = false,
        isEventDayToday = false,
        photoKey = "sprint"
    )
)

@Immutable
data class ChallengeEventsUiState(
    val activeFilter: ChallengeEventFilter = ChallengeEventFilter.ALL,
    val events: List<ChallengeEventItem> = defaultChallengeEvents(),
    val showAllExpanded: Boolean = false,
    val showMyChallengesSheet: Boolean = false,
    val invitesSentCount: Int = 0,
    val savedToFirebase: Boolean = false
) {
    val myJoinedEvents: List<ChallengeEventItem>
        get() = events.filter { it.isJoined }
}

enum class InsurancePlanFilter(val label: String) {
    ALL("All"),
    LIFE("Life"),
    HEALTH("Health"),
    TERM("Term"),
    FAMILY("Family")
}

enum class InsurancePlanIconStyle {
    SHIELD_FAMILY,
    HEART_PULSE,
    HOME_HEART,
    SENIOR_COUPLE
}

@Immutable
data class InsurancePlanStat(
    val value: String,
    val label: String
)

@Immutable
data class InsuranceProductPlan(
    val id: String,
    val title: String,
    val badgeTag: String,
    val subtitle: String,
    val categories: Set<InsurancePlanFilter>,
    val isMostPopular: Boolean = false,
    val iconStyle: InsurancePlanIconStyle,
    val stat1: InsurancePlanStat,
    val stat2: InsurancePlanStat,
    val stat3: InsurancePlanStat,
    val monthlyPremiumNumeric: Int,
    val coverAmountLabel: String,
    val keyBenefits: List<String>,
    val exclusions: List<String>,
    val rewardCoins: Int = 145
) {
    fun toTataAiaPlan(): TataAiaPlan = TataAiaPlan(
        id = id,
        name = title,
        planCategory = badgeTag,
        premiumLabel = stat2.value,
        coverOrIncomeLabel = "${stat1.value} ${stat1.label}",
        rewardVoucherLabel = "Earn +$rewardCoins WalkSuraksha Voucher Coins",
        featuresEnglish = keyBenefits.joinToString("\n") { "• $it" },
        featuresTelugu = "",
        isFlagship = isMostPopular
    )
}

fun defaultInsuranceProductPlans(): List<InsuranceProductPlan> = listOf(
    InsuranceProductPlan(
        id = "suraksha_term_life",
        title = "Suraksha Term Life Plan",
        badgeTag = "TERM LIFE",
        subtitle = "Pure protection for your family's future",
        categories = setOf(InsurancePlanFilter.ALL, InsurancePlanFilter.LIFE, InsurancePlanFilter.TERM),
        isMostPopular = true,
        iconStyle = InsurancePlanIconStyle.SHIELD_FAMILY,
        stat1 = InsurancePlanStat("₹1 Cr", "Life Cover"),
        stat2 = InsurancePlanStat("₹499/mo*", "Premium"),
        stat3 = InsurancePlanStat("Up to 99 Yrs", "Coverage Till"),
        monthlyPremiumNumeric = 499,
        coverAmountLabel = "₹1 Crore",
        keyBenefits = listOf(
            "100% lump-sum life payout to family nominees",
            "Accidental Death & Terminal Illness rider option",
            "Tax savings up to ₹1.5L u/s 80C & 10(10D)",
            "Fast 24-hour dedicated claim settlement support"
        ),
        exclusions = listOf(
            "Suicide within first 12 months of policy inception",
            "Pre-existing conditions not disclosed at application",
            "Participation in hazardous sports or illegal acts"
        ),
        rewardCoins = 145
    ),
    InsuranceProductPlan(
        id = "healthy_family_health",
        title = "Healthy Family Health Plan",
        badgeTag = "HEALTH",
        subtitle = "Complete health cover for you & your family",
        categories = setOf(InsurancePlanFilter.ALL, InsurancePlanFilter.HEALTH, InsurancePlanFilter.FAMILY),
        isMostPopular = false,
        iconStyle = InsurancePlanIconStyle.HEART_PULSE,
        stat1 = InsurancePlanStat("₹5 Lakh", "Sum Insured"),
        stat2 = InsurancePlanStat("₹899/mo*", "Premium"),
        stat3 = InsurancePlanStat("4 Members", "Family Cover"),
        monthlyPremiumNumeric = 899,
        coverAmountLabel = "₹5 Lakh (Floater)",
        keyBenefits = listOf(
            "Cashless hospitalization across 12,000+ hospitals",
            "Pre & post-hospitalization expenses (60 & 90 days)",
            "Free annual preventive health checkup for family",
            "No-Claim Bonus up to 100% sum insured boost"
        ),
        exclusions = listOf(
            "24-month waiting period for listed pre-existing illnesses",
            "Cosmetic, dental aesthetics & non-medical consumables",
            "Initial 30-day waiting period (except accidents)"
        ),
        rewardCoins = 145
    ),
    InsuranceProductPlan(
        id = "family_protector_life",
        title = "Family Protector Life Plan",
        badgeTag = "LIFE + HEALTH",
        subtitle = "Life cover + health benefits in one plan",
        categories = setOf(InsurancePlanFilter.ALL, InsurancePlanFilter.LIFE, InsurancePlanFilter.HEALTH, InsurancePlanFilter.FAMILY),
        isMostPopular = false,
        iconStyle = InsurancePlanIconStyle.HOME_HEART,
        stat1 = InsurancePlanStat("₹50 Lakh", "Life Cover"),
        stat2 = InsurancePlanStat("₹799/mo*", "Premium"),
        stat3 = InsurancePlanStat("Health Add-on", "Included"),
        monthlyPremiumNumeric = 799,
        coverAmountLabel = "₹50 Lakh + Health",
        keyBenefits = listOf(
            "Dual Life Protection + Critical Illness hospital benefit",
            "Premium waiver on accidental disability",
            "Child education protection milestone payout",
            "Zero medical paperwork for eligible healthy walkers"
        ),
        exclusions = listOf(
            "90-day survival clause on critical illness rider",
            "Self-inflicted injury or undisclosed medical history",
            "War, nuclear hazard, or unapproved experimental care"
        ),
        rewardCoins = 145
    ),
    InsuranceProductPlan(
        id = "senior_suraksha_plan",
        title = "Senior Suraksha Plan",
        badgeTag = "SENIOR CARE",
        subtitle = "Special care & support after 60",
        categories = setOf(InsurancePlanFilter.ALL, InsurancePlanFilter.HEALTH, InsurancePlanFilter.FAMILY),
        isMostPopular = false,
        iconStyle = InsurancePlanIconStyle.SENIOR_COUPLE,
        stat1 = InsurancePlanStat("₹10 Lakh", "Health Cover"),
        stat2 = InsurancePlanStat("₹1,299/mo*", "Premium"),
        stat3 = InsurancePlanStat("Lifetime", "Renewable"),
        monthlyPremiumNumeric = 1299,
        coverAmountLabel = "₹10 Lakh (Senior)",
        keyBenefits = listOf(
            "Covers ages 60–80 with lifetime renewal guarantee",
            "Home nursing, physiotherapy & daycare procedures",
            "Dedicated 24/7 Senior Care Tele-doctor & ambulance",
            "Automatic 100% restoration of sum insured once a year"
        ),
        exclusions = listOf(
            "12–24 month waiting period on pre-existing ailments",
            "Non-allopathic experimental or unproven treatments",
            "Routine outpatient spectacles or hearing-aid repairs"
        ),
        rewardCoins = 145
    )
)







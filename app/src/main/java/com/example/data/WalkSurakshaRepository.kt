package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.walkSurakshaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "walk_suraksha_prefs"
)

data class StoredProgress(
    val todaySteps: Int = 0,
    val weeklyStepGoal: Int = 50000,
    val coins: Int = 250,
    val waterGlasses: Int = 6,
    val waterIntakeMl: Int = 1500,
    val waterCoinsEarnedToday: Int = 10,
    val waterRewardClaimed: Boolean = false,
    val waterReminderEnabled: Boolean = true,
    val waterIntakeLogs: List<WaterIntakeEntry> = defaultWaterIntakeLogs(),
    val water7DayHistory: List<WaterDayHistoryItem> = emptyList(),
    val sleepHours: Float = 7.5333f,
    val sleepTimeRange: String = "10:30 PM - 6:02 AM",
    val sleepRewardClaimed: Boolean = false,
    val emergencyContacts: List<EmergencyContact> = defaultEmergencyContactsRoster(),
    val familyGroupCode: String = "FAM1234",
    val familyGroupName: String = "WalkSuraksha Circle",
    val familyMembers: List<FamilyMemberUi> = defaultFamilyMembers(),
    val fallDetectionEnabled: Boolean = true,
    val lastMovementTimestampMs: Long = System.currentTimeMillis(),
    val userName: String = "Sai",
    val userMobile: String = "",
    val isMobileOtpLoggedIn: Boolean = false,
    val birthdayMmDd: String = "",
    val birthdayClaimedYear: Int = 0,
    val language: AppLanguage = AppLanguage.MIX,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = false,
    val isPremiumZeroAds: Boolean = false,
    val activePlanId: String = "",
    val freeTrialUsed: Boolean = false,
    val trialExpiresAtMs: Long = 0L,
    val quizCompletedToday: Boolean = false,
    val completedQuizQuestionIds: Set<Int> = emptySet(),
    val redeemedVoucherCodes: Map<String, String> = emptyMap(),
    val voucherShareRewardedIds: Set<String> = emptySet(),
    val readHealthTipIds: Set<String> = emptySet(),
    val sharedHealthTipIds: Set<String> = emptySet(),
    val bookmarkedHealthTipIds: Set<String> = emptySet(),
    val last7DaysMetrics: List<DailyFitnessMetric> = emptyList(),
    val medications: List<MedicationItem> = defaultMedicationItems(),
    val parentalPolicy: ParentalPolicyState = ParentalPolicyState()
)

fun defaultFamilyMembers(): List<FamilyMemberUi> = listOf(
    FamilyMemberUi(
        id = "fam_indu",
        name = "Indu",
        phone = "9848012345",
        relation = "Family",
        status = FamilySafetyStatus.SAFE,
        latitude = 17.5568,
        longitude = 80.6192,
        lastUpdatedText = "Bhadradri Kothagudem • Safe"
    ),
    FamilyMemberUi(
        id = "fam_sathish",
        name = "Sathish",
        phone = "9848054321",
        relation = "Family",
        status = FamilySafetyStatus.SAFE,
        latitude = 17.5486,
        longitude = 80.6288,
        lastUpdatedText = "Bhadradri Kothagudem • Live"
    )
)

fun defaultWaterIntakeLogs(): List<WaterIntakeEntry> = listOf(
    WaterIntakeEntry("w_seed_1", 250, "8:00 AM", "Morning"),
    WaterIntakeEntry("w_seed_2", 250, "10:00 AM", "Mid Morning"),
    WaterIntakeEntry("w_seed_3", 250, "12:00 PM", "Before Lunch"),
    WaterIntakeEntry("w_seed_4", 250, "1:30 PM", "After Lunch"),
    WaterIntakeEntry("w_seed_5", 250, "3:30 PM", "Afternoon"),
    WaterIntakeEntry("w_seed_6", 250, "5:00 PM", "Pre-Walk")
)

class WalkSurakshaRepository(private val context: Context) {

    private object Keys {
        val TODAY_STEPS = intPreferencesKey("today_steps")
        val WEEKLY_STEP_GOAL = intPreferencesKey("weekly_step_goal")
        val COINS = intPreferencesKey("coins")
        val WATER_GLASSES = intPreferencesKey("water_glasses")
        val WATER_ML = intPreferencesKey("water_intake_ml")
        val WATER_COINS_TODAY = intPreferencesKey("water_coins_earned_today")
        val WATER_REWARD_CLAIMED = booleanPreferencesKey("water_reward_claimed")
        val WATER_REMINDER_ENABLED = booleanPreferencesKey("water_reminder_enabled")
        val WATER_LOGS = stringPreferencesKey("water_intake_logs_serialized")
        val SLEEP_HOURS = floatPreferencesKey("sleep_hours")
        val SLEEP_TIME_RANGE = stringPreferencesKey("sleep_time_range")
        val SLEEP_REWARD_CLAIMED = booleanPreferencesKey("sleep_reward_claimed")
        val EMERGENCY_CONTACTS = stringPreferencesKey("emergency_contacts_serialized")
        val FAMILY_GROUP_CODE = stringPreferencesKey("family_group_code")
        val FAMILY_GROUP_NAME = stringPreferencesKey("family_group_name")
        val FAMILY_MEMBERS = stringPreferencesKey("family_members_serialized")
        val FALL_DETECTION_ENABLED = booleanPreferencesKey("fall_detection_enabled")
        val LAST_MOVEMENT_MS = longPreferencesKey("last_movement_timestamp_ms")
        val USER_NAME = stringPreferencesKey("user_profile_name")
        val USER_MOBILE = stringPreferencesKey("user_profile_mobile")
        val MOBILE_OTP_LOGGED_IN = booleanPreferencesKey("mobile_otp_logged_in")
        val BIRTHDAY_MM_DD = stringPreferencesKey("birthday_mm_dd")
        val BIRTHDAY_CLAIMED_YEAR = intPreferencesKey("birthday_claimed_year")
        val LANGUAGE_CODE = stringPreferencesKey("app_language_code")
        val THEME_MODE_CODE = stringPreferencesKey("app_theme_mode_code")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PREMIUM_ZERO_ADS = booleanPreferencesKey("premium_zero_ads")
        val ACTIVE_PLAN_ID = stringPreferencesKey("active_upgrade_plan_id")
        val FREE_TRIAL_USED = booleanPreferencesKey("free_trial_used")
        val TRIAL_EXPIRES_AT_MS = longPreferencesKey("trial_expires_at_ms")
        val QUIZ_COMPLETED = booleanPreferencesKey("quiz_completed_today")
        val QUIZ_COMPLETED_DATE = stringPreferencesKey("quiz_completed_date")
        val QUIZ_COMPLETED_QUESTION_IDS = stringPreferencesKey("quiz_completed_question_ids")
        val REDEEMED_VOUCHERS = stringPreferencesKey("redeemed_vouchers_serialized")
        val VOUCHER_SHARE_REWARDED = stringPreferencesKey("voucher_share_rewarded_ids")
        val READ_HEALTH_TIP_IDS = stringPreferencesKey("read_health_tip_ids")
        val SHARED_HEALTH_TIP_IDS = stringPreferencesKey("shared_health_tip_ids")
        val BOOKMARKED_HEALTH_TIP_IDS = stringPreferencesKey("bookmarked_health_tip_ids")
        val WEEKLY_DAILY_STEPS = stringPreferencesKey("weekly_daily_steps_map")
        val MEDICATIONS = stringPreferencesKey("medications_serialized")
        val PARENTAL_POLICY = stringPreferencesKey("parental_policy_serialized")
    }

    val progressFlow: Flow<StoredProgress> = context.walkSurakshaDataStore.data.map { prefs ->
        val rawRedeemed = prefs[Keys.REDEEMED_VOUCHERS].orEmpty()
        val parsedRedeemed = rawRedeemed
            .split(";")
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2 && parts[0].isNotBlank()) parts[0] to parts[1] else null
            }
            .toMap()

        val parsedShareIds = prefs[Keys.VOUCHER_SHARE_REWARDED].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()

        val parsedContacts = parseContacts(prefs[Keys.EMERGENCY_CONTACTS])
        val parsedMembers = if (prefs.contains(Keys.FAMILY_MEMBERS)) {
            val loaded = parseFamilyMembers(prefs[Keys.FAMILY_MEMBERS])
            if (loaded.isEmpty() || loaded.all { it.id == "fam_priya" || it.id == "fam_nira" }) {
                defaultFamilyMembers()
            } else {
                loaded
            }
        } else {
            defaultFamilyMembers()
        }

        val parsedReadTips = prefs[Keys.READ_HEALTH_TIP_IDS].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()

        val parsedSharedTips = prefs[Keys.SHARED_HEALTH_TIP_IDS].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()

        val parsedBookmarkedTips = prefs[Keys.BOOKMARKED_HEALTH_TIP_IDS].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toSet()

        val parsedDailySteps = parseDailyStepsMap(prefs[Keys.WEEKLY_DAILY_STEPS])
        val parsedMeds = parseMedications(prefs[Keys.MEDICATIONS])
        val todayStepsVal = prefs[Keys.TODAY_STEPS] ?: 0
        val defaultPrior6 = listOf(1420, 1890, 1650, 2240, 1780, 1333) // Sums + 1686 = 11,999
        val last7Days = (6 downTo 0).map { daysAgo ->
            val isoDate = WalkSurakshaCatalog.istDateDaysAgo(daysAgo)
            val steps = if (daysAgo == 0) {
                todayStepsVal
            } else {
                parsedDailySteps[isoDate] ?: defaultPrior6[6 - daysAgo]
            }
            DailyFitnessMetric(
                isoDate = isoDate,
                dayShortLabel = WalkSurakshaCatalog.dayShortLabelForIstDaysAgo(daysAgo),
                steps = steps,
                distanceKm = steps * 0.00075f,
                caloriesKcal = (steps * 0.0436f).toInt()
            )
        }

        val savedPlanId = prefs[Keys.ACTIVE_PLAN_ID].orEmpty()
        val trialExpiresAt = prefs[Keys.TRIAL_EXPIRES_AT_MS] ?: 0L
        val rawPremium = prefs[Keys.PREMIUM_ZERO_ADS] ?: false
        val isTrialExpired = savedPlanId == UpgradePlanOption.FREE_TRIAL.id &&
            trialExpiresAt > 0L && System.currentTimeMillis() > trialExpiresAt

        val todayIsoForQuiz = WalkSurakshaCatalog.istDateDaysAgo(0)
        val savedQuizDate = prefs[Keys.QUIZ_COMPLETED_DATE].orEmpty()
        val isNewQuizDay = savedQuizDate.isNotBlank() && savedQuizDate != todayIsoForQuiz
        val parsedQuizIds = if (isNewQuizDay) {
            emptySet()
        } else {
            prefs[Keys.QUIZ_COMPLETED_QUESTION_IDS].orEmpty()
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toSet()
        }
        val quizDoneToday = if (isNewQuizDay) false else (prefs[Keys.QUIZ_COMPLETED] ?: false)

        val savedGlasses = prefs[Keys.WATER_GLASSES] ?: 6
        val savedWaterMl = prefs[Keys.WATER_ML] ?: (savedGlasses * 250)
        val computedGlasses = (savedWaterMl / 250).coerceIn(0, 16)
        val savedWaterCoins = prefs[Keys.WATER_COINS_TODAY] ?: if (savedWaterMl >= 1500) 10 else 0
        val parsedWaterLogs = if (prefs.contains(Keys.WATER_LOGS)) {
            parseWaterLogs(prefs[Keys.WATER_LOGS])
        } else {
            defaultWaterIntakeLogs()
        }
        val waterHistory = buildMonToSunWaterHistory(savedWaterMl)

        StoredProgress(
            todaySteps = todayStepsVal,
            weeklyStepGoal = prefs[Keys.WEEKLY_STEP_GOAL] ?: 50000,
            coins = prefs[Keys.COINS] ?: 250,
            waterGlasses = computedGlasses,
            waterIntakeMl = savedWaterMl,
            waterCoinsEarnedToday = savedWaterCoins,
            waterRewardClaimed = prefs[Keys.WATER_REWARD_CLAIMED] ?: false,
            waterReminderEnabled = prefs[Keys.WATER_REMINDER_ENABLED] ?: true,
            waterIntakeLogs = parsedWaterLogs,
            water7DayHistory = waterHistory,
            sleepHours = prefs[Keys.SLEEP_HOURS] ?: 7.5333f,
            sleepTimeRange = prefs[Keys.SLEEP_TIME_RANGE] ?: "10:30 PM - 6:02 AM",
            sleepRewardClaimed = prefs[Keys.SLEEP_REWARD_CLAIMED] ?: false,
            emergencyContacts = parsedContacts,
            familyGroupCode = prefs[Keys.FAMILY_GROUP_CODE] ?: "FAM1234",
            familyGroupName = prefs[Keys.FAMILY_GROUP_NAME] ?: "WalkSuraksha Circle",
            familyMembers = parsedMembers,
            fallDetectionEnabled = prefs[Keys.FALL_DETECTION_ENABLED] ?: true,
            lastMovementTimestampMs = prefs[Keys.LAST_MOVEMENT_MS] ?: System.currentTimeMillis(),
            userName = prefs[Keys.USER_NAME] ?: "Sai",
            userMobile = prefs[Keys.USER_MOBILE] ?: "",
            isMobileOtpLoggedIn = prefs[Keys.MOBILE_OTP_LOGGED_IN] ?: false,
            birthdayMmDd = prefs[Keys.BIRTHDAY_MM_DD] ?: "",
            birthdayClaimedYear = prefs[Keys.BIRTHDAY_CLAIMED_YEAR] ?: 0,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            themeMode = AppThemeMode.fromCode(prefs[Keys.THEME_MODE_CODE]),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            isPremiumZeroAds = rawPremium && !isTrialExpired,
            activePlanId = if (isTrialExpired) "" else savedPlanId,
            freeTrialUsed = prefs[Keys.FREE_TRIAL_USED] ?: false,
            trialExpiresAtMs = trialExpiresAt,
            quizCompletedToday = quizDoneToday,
            completedQuizQuestionIds = parsedQuizIds,
            redeemedVoucherCodes = parsedRedeemed,
            voucherShareRewardedIds = parsedShareIds,
            readHealthTipIds = parsedReadTips,
            sharedHealthTipIds = parsedSharedTips,
            bookmarkedHealthTipIds = parsedBookmarkedTips,
            last7DaysMetrics = last7Days,
            medications = parsedMeds,
            parentalPolicy = parseParentalPolicy(prefs[Keys.PARENTAL_POLICY])
        )
    }

    suspend fun incrementSteps(delta: Int): Int {
        if (delta <= 0) return 0
        var creditedCoins = 0
        context.walkSurakshaDataStore.edit { prefs ->
            val currentSteps = prefs[Keys.TODAY_STEPS] ?: 0
            val newSteps = currentSteps + delta
            val prevCoinBuckets = currentSteps / 100
            val newCoinBuckets = newSteps / 100
            val baseCoins = (newCoinBuckets - prevCoinBuckets).coerceAtLeast(0)
            val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
            val earnedCoins = baseCoins * multiplier

            prefs[Keys.TODAY_STEPS] = newSteps
            val todayIso = WalkSurakshaCatalog.istDateDaysAgo(0)
            val dailyMap = parseDailyStepsMap(prefs[Keys.WEEKLY_DAILY_STEPS]).toMutableMap()
            dailyMap[todayIso] = newSteps
            val recentKeys = (0..6).map { WalkSurakshaCatalog.istDateDaysAgo(it) }.toSet()
            prefs[Keys.WEEKLY_DAILY_STEPS] = dailyMap
                .filterKeys { it in recentKeys }
                .entries
                .joinToString(";") { "${it.key}=${it.value}" }
            prefs[Keys.LAST_MOVEMENT_MS] = System.currentTimeMillis()
            if (earnedCoins > 0) {
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + earnedCoins
                creditedCoins = earnedCoins
            }
        }
        return creditedCoins
    }

    private fun parseDailyStepsMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";")
            .mapNotNull { entry ->
                val parts = entry.split("=")
                val steps = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size == 2 && parts[0].isNotBlank() && steps != null) {
                    parts[0] to steps
                } else {
                    null
                }
            }
            .toMap()
    }

    suspend fun recordMovementTimestamp(timestampMs: Long = System.currentTimeMillis()) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.LAST_MOVEMENT_MS] = timestampMs
        }
    }

    suspend fun setWeeklyStepGoal(goal: Int) {
        val clamped = goal.coerceIn(10000, 150000)
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.WEEKLY_STEP_GOAL] = clamped
        }
    }

    suspend fun updateWaterGlasses(delta: Int): Int {
        val note = if (delta > 0) "1 Glass" else "Adjusted"
        return addWaterMl(deltaMl = delta * 250, noteLabel = note)
    }

    suspend fun addWaterMl(deltaMl: Int, noteLabel: String = "Quick Add"): Int {
        var awardedCoins = 0
        context.walkSurakshaDataStore.edit { prefs ->
            val currentGlasses = prefs[Keys.WATER_GLASSES] ?: 6
            val currentMl = prefs[Keys.WATER_ML] ?: (currentGlasses * 250)
            val nextMl = (currentMl + deltaMl).coerceIn(0, 4000)
            val nextGlasses = (nextMl / 250).coerceIn(0, 16)
            prefs[Keys.WATER_ML] = nextMl
            prefs[Keys.WATER_GLASSES] = nextGlasses

            val existingLogs = if (prefs.contains(Keys.WATER_LOGS)) {
                parseWaterLogs(prefs[Keys.WATER_LOGS]).toMutableList()
            } else {
                defaultWaterIntakeLogs().toMutableList()
            }
            if (deltaMl > 0) {
                val timeStr = formatCurrentIstTime()
                existingLogs.add(
                    0,
                    WaterIntakeEntry(
                        id = "w_${System.currentTimeMillis()}",
                        amountMl = deltaMl,
                        timeLabel = timeStr,
                        noteLabel = sanitize(noteLabel).ifBlank { "Hydration" }
                    )
                )
            } else if (deltaMl < 0 && existingLogs.isNotEmpty()) {
                existingLogs.removeAt(0)
            }
            prefs[Keys.WATER_LOGS] = serializeWaterLogs(existingLogs.take(12))

            val alreadyClaimed = prefs[Keys.WATER_REWARD_CLAIMED] ?: false
            if (nextMl >= 2000 && !alreadyClaimed) {
                prefs[Keys.WATER_REWARD_CLAIMED] = true
                val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
                val reward = 10 * multiplier
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + reward
                val prevToday = prefs[Keys.WATER_COINS_TODAY] ?: 10
                prefs[Keys.WATER_COINS_TODAY] = prevToday + reward
                awardedCoins = reward
            }
        }
        return awardedCoins
    }

    suspend fun removeWaterLog(entryId: String, amountMl: Int) {
        context.walkSurakshaDataStore.edit { prefs ->
            val currentGlasses = prefs[Keys.WATER_GLASSES] ?: 6
            val currentMl = prefs[Keys.WATER_ML] ?: (currentGlasses * 250)
            val nextMl = (currentMl - amountMl).coerceIn(0, 4000)
            prefs[Keys.WATER_ML] = nextMl
            prefs[Keys.WATER_GLASSES] = (nextMl / 250).coerceIn(0, 16)

            val existingLogs = if (prefs.contains(Keys.WATER_LOGS)) {
                parseWaterLogs(prefs[Keys.WATER_LOGS])
            } else {
                defaultWaterIntakeLogs()
            }.filterNot { it.id == entryId }
            prefs[Keys.WATER_LOGS] = serializeWaterLogs(existingLogs)
        }
    }

    suspend fun setWaterReminderEnabled(enabled: Boolean) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.WATER_REMINDER_ENABLED] = enabled
        }
    }

    private fun parseWaterLogs(raw: String?): List<WaterIntakeEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";;").mapNotNull { chunk ->
            val parts = chunk.split("|")
            val ml = parts.getOrNull(1)?.toIntOrNull()
            if (parts.size >= 4 && ml != null) {
                WaterIntakeEntry(
                    id = parts[0],
                    amountMl = ml,
                    timeLabel = parts[2],
                    noteLabel = parts[3]
                )
            } else null
        }
    }

    private fun serializeWaterLogs(items: List<WaterIntakeEntry>): String {
        return items.joinToString(";;") {
            "${it.id}|${it.amountMl}|${it.timeLabel}|${it.noteLabel.replace("|", " ").replace(";;", " ")}"
        }
    }

    private fun formatCurrentIstTime(): String {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Kolkata"))
        val fmt = java.text.SimpleDateFormat("h:mm a", java.util.Locale.US).apply {
            timeZone = cal.timeZone
        }
        return fmt.format(cal.time)
    }

    private fun buildMonToSunWaterHistory(todayMl: Int): List<WaterDayHistoryItem> {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Kolkata"))
        val todayLabel = when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
            java.util.Calendar.MONDAY -> "Mon"
            java.util.Calendar.TUESDAY -> "Tue"
            java.util.Calendar.WEDNESDAY -> "Wed"
            java.util.Calendar.THURSDAY -> "Thu"
            java.util.Calendar.FRIDAY -> "Fri"
            java.util.Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }
        val baselineByDay = listOf(
            "Mon" to 1250,
            "Tue" to 1750,
            "Wed" to 2000,
            "Thu" to 1500,
            "Fri" to 1750,
            "Sat" to 2000,
            "Sun" to 1500
        )
        return baselineByDay.map { (day, baseMl) ->
            val isToday = day == todayLabel
            WaterDayHistoryItem(
                dayLabel = day,
                intakeMl = if (isToday) todayMl else baseMl,
                goalMl = 2000,
                isToday = isToday
            )
        }
    }

    suspend fun logSleep(hours: Float, timeRange: String): Int {
        var awardedCoins = 0
        context.walkSurakshaDataStore.edit { prefs ->
            val clamped = hours.coerceIn(2.0f, 12.0f)
            prefs[Keys.SLEEP_HOURS] = clamped
            prefs[Keys.SLEEP_TIME_RANGE] = timeRange
            val alreadyClaimed = prefs[Keys.SLEEP_REWARD_CLAIMED] ?: false
            if (clamped in 7.0f..9.5f && !alreadyClaimed) {
                prefs[Keys.SLEEP_REWARD_CLAIMED] = true
                val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
                val reward = 10 * multiplier
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + reward
                awardedCoins = reward
            }
        }
        return awardedCoins
    }

    suspend fun addBonusCoins(amount: Int, applyDoubleMultiplier: Boolean = true): Int {
        if (amount <= 0) return 0
        var finalCredit = amount
        context.walkSurakshaDataStore.edit { prefs ->
            val multiplier = if (applyDoubleMultiplier && prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
            finalCredit = amount * multiplier
            val currentCoins = prefs[Keys.COINS] ?: 250
            prefs[Keys.COINS] = currentCoins + finalCredit
        }
        return finalCredit
    }

    suspend fun saveEmergencyContacts(contacts: List<EmergencyContact>) {
        val cleaned = contacts
            .filter { it.name.isNotBlank() || it.phone.isNotBlank() }
            .take(5)
            .mapIndexed { idx, found ->
                EmergencyContact(
                    slotIndex = idx + 1,
                    name = sanitize(found.name),
                    phone = found.phone.filter { it.isDigit() || it == '+' || it == ' ' }.trim().take(18),
                    relation = sanitize(found.relation),
                    isPrimary = found.isPrimary,
                    avatarKey = sanitize(found.avatarKey)
                )
            }
        val withPrimary = if (cleaned.isNotEmpty() && cleaned.none { it.isPrimary }) {
            cleaned.mapIndexed { idx, item -> if (idx == 0) item.copy(isPrimary = true) else item }
        } else {
            cleaned
        }
        val serialized = if (withPrimary.isEmpty()) {
            "EMPTY"
        } else {
            withPrimary.joinToString(";") {
                "${it.slotIndex}|${it.name}|${it.phone}|${it.relation}|${it.isPrimary}|${it.avatarKey}"
            }
        }
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.EMERGENCY_CONTACTS] = serialized
        }
    }

    suspend fun setFamilyGroup(code: String, groupName: String) {
        val cleanCode = code.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        val cleanName = sanitize(groupName).ifBlank { "Suraksha Family" }.take(60)
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.FAMILY_GROUP_CODE] = cleanCode.ifBlank { "FAM1234" }
            prefs[Keys.FAMILY_GROUP_NAME] = cleanName
        }
    }

    suspend fun saveFamilyMembers(members: List<FamilyMemberUi>) {
        val capped = members.take(6)
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.FAMILY_MEMBERS] = serializeFamilyMembers(capped)
        }
    }

    suspend fun setFallDetectionEnabled(enabled: Boolean) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.FALL_DETECTION_ENABLED] = enabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE_CODE] = themeMode.code
        }
    }

    suspend fun saveUserProfile(name: String, mobile: String, birthdayMmDd: String) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim().ifBlank { "Sai" }.take(60)
            prefs[Keys.USER_MOBILE] = mobile.filter { it.isDigit() }.take(10)
            prefs[Keys.BIRTHDAY_MM_DD] = birthdayMmDd.trim().take(10)
        }
    }

    suspend fun completeMobileOtpLogin(name: String, mobile: String) {
        val cleanPhone = mobile.filter { it.isDigit() }.take(10)
        val cleanName = name.trim().ifBlank { "User ${cleanPhone.takeLast(4)}" }.take(60)
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = cleanName
            prefs[Keys.USER_MOBILE] = cleanPhone
            prefs[Keys.MOBILE_OTP_LOGGED_IN] = true
        }
    }

    suspend fun logoutMobileOtpSession() {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.MOBILE_OTP_LOGGED_IN] = false
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setPremiumZeroAds(enabled: Boolean, planId: String = "") {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.PREMIUM_ZERO_ADS] = enabled
            if (enabled) {
                if (planId.isNotBlank()) {
                    prefs[Keys.ACTIVE_PLAN_ID] = planId
                }
            } else {
                prefs[Keys.ACTIVE_PLAN_ID] = ""
            }
        }
    }

    suspend fun activateThreeDayFreeTrial(): Long {
        val expiresAt = System.currentTimeMillis() + (3L * 24L * 60L * 60L * 1000L)
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.PREMIUM_ZERO_ADS] = true
            prefs[Keys.ACTIVE_PLAN_ID] = UpgradePlanOption.FREE_TRIAL.id
            prefs[Keys.FREE_TRIAL_USED] = true
            prefs[Keys.TRIAL_EXPIRES_AT_MS] = expiresAt
        }
        return expiresAt
    }

    suspend fun claimBirthdayGift(year: Int, bonusCoins: Int): Boolean {
        var granted = false
        context.walkSurakshaDataStore.edit { prefs ->
            val claimedYear = prefs[Keys.BIRTHDAY_CLAIMED_YEAR] ?: 0
            if (claimedYear != year) {
                prefs[Keys.BIRTHDAY_CLAIMED_YEAR] = year
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + bonusCoins
                granted = true
            }
        }
        return granted
    }

    suspend fun completeQuizWithCoins(bonusCoins: Int): Int {
        var credited = 0
        val todayIso = WalkSurakshaCatalog.istDateDaysAgo(0)
        context.walkSurakshaDataStore.edit { prefs ->
            val savedDate = prefs[Keys.QUIZ_COMPLETED_DATE].orEmpty()
            val alreadyDone = if (savedDate.isNotBlank() && savedDate != todayIso) {
                false
            } else {
                prefs[Keys.QUIZ_COMPLETED] ?: false
            }
            if (!alreadyDone) {
                val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
                credited = bonusCoins * multiplier
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + credited
                prefs[Keys.QUIZ_COMPLETED] = true
                prefs[Keys.QUIZ_COMPLETED_DATE] = todayIso
            }
        }
        return credited
    }

    suspend fun completeQuizQuestionWithCoins(
        questionId: Int,
        bonusCoins: Int,
        totalQuestions: Int
    ): Int {
        var credited = 0
        val todayIso = WalkSurakshaCatalog.istDateDaysAgo(0)
        context.walkSurakshaDataStore.edit { prefs ->
            val savedDate = prefs[Keys.QUIZ_COMPLETED_DATE].orEmpty()
            val existingIds = if (savedDate.isNotBlank() && savedDate != todayIso) {
                prefs[Keys.QUIZ_COMPLETED] = false
                mutableSetOf()
            } else {
                prefs[Keys.QUIZ_COMPLETED_QUESTION_IDS].orEmpty()
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toMutableSet()
            }

            if (!existingIds.contains(questionId)) {
                existingIds.add(questionId)
                val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
                credited = bonusCoins * multiplier
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + credited
            }
            prefs[Keys.QUIZ_COMPLETED_DATE] = todayIso
            prefs[Keys.QUIZ_COMPLETED_QUESTION_IDS] = existingIds.sorted().joinToString(",")
            if (existingIds.size >= totalQuestions.coerceAtLeast(1)) {
                prefs[Keys.QUIZ_COMPLETED] = true
            }
        }
        return credited
    }

    suspend fun redeemVoucher(voucher: VoucherItem): Boolean {
        var success = false
        context.walkSurakshaDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 250
            if (currentCoins >= voucher.costCoins) {
                prefs[Keys.COINS] = currentCoins - voucher.costCoins
                val existing = prefs[Keys.REDEEMED_VOUCHERS].orEmpty()
                    .split(";")
                    .filter { it.isNotBlank() }
                    .toMutableList()
                existing.removeAll { it.startsWith("${voucher.id}=") }
                existing.add("${voucher.id}=${voucher.code}")
                prefs[Keys.REDEEMED_VOUCHERS] = existing.joinToString(";")
                success = true
            }
        }
        return success
    }

    suspend fun claimVoucherShareBonus(voucherId: String, bonusCoins: Int = 5): Int {
        var rewardedCoins = 0
        context.walkSurakshaDataStore.edit { prefs ->
            val existing = prefs[Keys.VOUCHER_SHARE_REWARDED].orEmpty()
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableSet()
            if (!existing.contains(voucherId)) {
                existing.add(voucherId)
                prefs[Keys.VOUCHER_SHARE_REWARDED] = existing.joinToString(",")
                val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
                rewardedCoins = bonusCoins * multiplier
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + rewardedCoins
            }
        }
        return rewardedCoins
    }

    suspend fun claimHealthTipReadReward(tipKey: String, baseCoins: Int = 2): Int {
        var rewardedCoins = 0
        context.walkSurakshaDataStore.edit { prefs ->
            val existing = prefs[Keys.READ_HEALTH_TIP_IDS].orEmpty()
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableSet()
            if (!existing.contains(tipKey)) {
                existing.add(tipKey)
                prefs[Keys.READ_HEALTH_TIP_IDS] = existing.toList().takeLast(60).joinToString(",")
                val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
                rewardedCoins = baseCoins * multiplier
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + rewardedCoins
            }
        }
        return rewardedCoins
    }

    suspend fun claimHealthTipShareBonus(tipKey: String, baseCoins: Int = 2): Int {
        var rewardedCoins = 0
        context.walkSurakshaDataStore.edit { prefs ->
            val existing = prefs[Keys.SHARED_HEALTH_TIP_IDS].orEmpty()
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableSet()
            if (!existing.contains(tipKey)) {
                existing.add(tipKey)
                prefs[Keys.SHARED_HEALTH_TIP_IDS] = existing.toList().takeLast(60).joinToString(",")
                val multiplier = if (prefs[Keys.PREMIUM_ZERO_ADS] == true) 2 else 1
                rewardedCoins = baseCoins * multiplier
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + rewardedCoins
            }
        }
        return rewardedCoins
    }

    suspend fun toggleBookmarkedHealthTip(tipKey: String): Set<String> {
        var resultSet: Set<String> = emptySet()
        context.walkSurakshaDataStore.edit { prefs ->
            val existing = prefs[Keys.BOOKMARKED_HEALTH_TIP_IDS].orEmpty()
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableSet()
            if (existing.contains(tipKey)) {
                existing.remove(tipKey)
            } else {
                existing.add(tipKey)
            }
            val bounded = existing.toList().takeLast(80)
            prefs[Keys.BOOKMARKED_HEALTH_TIP_IDS] = bounded.joinToString(",")
            resultSet = bounded.toSet()
        }
        return resultSet
    }

    suspend fun saveBookmarkedHealthTips(tipKeys: Set<String>) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.BOOKMARKED_HEALTH_TIP_IDS] = tipKeys
                .filter { it.isNotBlank() }
                .take(80)
                .joinToString(",")
        }
    }

    private fun sanitize(value: String): String =
        value.replace("|", "").replace(";", "").trim()

    private fun parseContacts(raw: String?): List<EmergencyContact> {
        if (raw == "EMPTY") return emptyList()
        if (raw.isNullOrBlank()) return defaultEmergencyContactsRoster()
        val parsed = raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            when {
                parts.size >= 6 -> {
                    val idx = parts[0].toIntOrNull() ?: return@mapNotNull null
                    EmergencyContact(
                        slotIndex = idx,
                        name = parts[1],
                        phone = parts[2],
                        relation = parts[3],
                        isPrimary = parts[4].toBooleanStrictOrNull() ?: false,
                        avatarKey = parts[5]
                    )
                }
                parts.size == 3 -> {
                    val idx = parts[0].toIntOrNull() ?: return@mapNotNull null
                    if (parts[1].isBlank() && parts[2].isBlank()) return@mapNotNull null
                    EmergencyContact(slotIndex = idx, name = parts[1], phone = parts[2])
                }
                else -> null
            }
        }.take(5)
        return if (parsed.isEmpty()) defaultEmergencyContactsRoster() else parsed
    }

    private fun serializeFamilyMembers(members: List<FamilyMemberUi>): String {
        return members.joinToString(";") { m ->
            listOf(
                sanitize(m.id),
                sanitize(m.name),
                sanitize(m.phone),
                sanitize(m.relation),
                m.status.name,
                m.latitude.toString(),
                m.longitude.toString(),
                sanitize(m.lastUpdatedText)
            ).joinToString("|")
        }
    }

    private fun parseFamilyMembers(raw: String?): List<FamilyMemberUi> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 8) {
                val rawLat = parts[5].toDoubleOrNull()
                val rawLng = parts[6].toDoubleOrNull()
                val isValidIndia = rawLat != null && rawLng != null && rawLat in 6.0..38.0 && rawLng in 68.0..98.0
                FamilyMemberUi(
                    id = parts[0],
                    name = parts[1],
                    phone = parts[2],
                    relation = parts[3],
                    status = FamilySafetyStatus.fromRaw(parts[4]),
                    latitude = if (isValidIndia) rawLat!! else 17.5525,
                    longitude = if (isValidIndia) rawLng!! else 80.6235,
                    lastUpdatedText = parts[7]
                )
            } else {
                null
            }
        }.take(6)
    }

    suspend fun saveMedications(items: List<MedicationItem>) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.MEDICATIONS] = serializeMedications(items)
        }
    }

    suspend fun toggleMedication(id: String): Int {
        var rewardedCoins = 0
        context.walkSurakshaDataStore.edit { prefs ->
            val currentList = parseMedications(prefs[Keys.MEDICATIONS])
            val updated = currentList.map { med ->
                if (med.id == id) {
                    val isCurrentlyTaken = med.status == MedicationDoseStatus.TAKEN || med.isTakenToday
                    if (!isCurrentlyTaken) {
                        rewardedCoins = 10
                        med.copy(
                            isTakenToday = true,
                            status = MedicationDoseStatus.TAKEN
                        )
                    } else {
                        med.copy(
                            isTakenToday = false,
                            status = MedicationDoseStatus.UPCOMING
                        )
                    }
                } else med
            }
            prefs[Keys.MEDICATIONS] = serializeMedications(updated)
            if (rewardedCoins > 0) {
                val currentCoins = prefs[Keys.COINS] ?: 250
                prefs[Keys.COINS] = currentCoins + rewardedCoins
            }
        }
        return rewardedCoins
    }

    suspend fun toggleMedicationAlarm(id: String): List<MedicationItem> {
        var updatedList: List<MedicationItem> = emptyList()
        context.walkSurakshaDataStore.edit { prefs ->
            val currentList = parseMedications(prefs[Keys.MEDICATIONS])
            updatedList = currentList.map { med ->
                if (med.id == id) med.copy(alarmEnabled = !med.alarmEnabled) else med
            }
            prefs[Keys.MEDICATIONS] = serializeMedications(updatedList)
        }
        return updatedList
    }

    private fun parseMedications(serialized: String?): List<MedicationItem> {
        if (serialized.isNullOrBlank()) return defaultMedicationItems()
        return try {
            val parsed = serialized.split(";;").mapNotNull { chunk ->
                val parts = chunk.split("|")
                when {
                    parts.size >= 11 -> {
                        val parsedStatus = MedicationDoseStatus.entries.firstOrNull { it.name == parts[8] }
                            ?: if (parts[5].toBoolean()) MedicationDoseStatus.TAKEN else MedicationDoseStatus.UPCOMING
                        val parsedColor = MedicationColorTag.entries.firstOrNull { it.name == parts[10] }
                            ?: MedicationColorTag.GREEN
                        MedicationItem(
                            id = parts[0],
                            medicineName = parts[1],
                            dosage = parts[2],
                            quantity = parts[3].ifBlank { "1 Tablet" },
                            time = parts[4],
                            foodTiming = parts[6].ifBlank { "After Food" },
                            frequency = parts[7].ifBlank { "Daily" },
                            isTakenToday = parsedStatus == MedicationDoseStatus.TAKEN,
                            status = parsedStatus,
                            alarmEnabled = parts[9].toBoolean(),
                            colorTag = parsedColor,
                            notes = parts.getOrNull(11).orEmpty().ifBlank { parts[6] }
                        )
                    }
                    parts.size >= 7 -> {
                        val taken = parts[5].toBoolean()
                        MedicationItem(
                            id = parts[0],
                            medicineName = parts[1],
                            dosage = parts[2],
                            quantity = "1 Tablet",
                            time = parts[3],
                            foodTiming = parts[6].ifBlank { "After Food" },
                            frequency = parts[4].ifBlank { "Daily" },
                            isTakenToday = taken,
                            status = if (taken) MedicationDoseStatus.TAKEN else MedicationDoseStatus.UPCOMING,
                            alarmEnabled = !taken,
                            colorTag = MedicationColorTag.GREEN,
                            notes = parts[6]
                        )
                    }
                    else -> null
                }
            }
            if (parsed.isEmpty()) defaultMedicationItems() else parsed
        } catch (e: Exception) {
            defaultMedicationItems()
        }
    }

    private fun serializeMedications(items: List<MedicationItem>): String {
        return items.joinToString(";;") { med ->
            listOf(
                sanitize(med.id),
                sanitize(med.medicineName),
                sanitize(med.dosage),
                sanitize(med.quantity),
                sanitize(med.time),
                (med.status == MedicationDoseStatus.TAKEN || med.isTakenToday).toString(),
                sanitize(med.foodTiming),
                sanitize(med.frequency),
                med.status.name,
                med.alarmEnabled.toString(),
                med.colorTag.name,
                sanitize(med.notes)
            ).joinToString("|")
        }
    }

    suspend fun saveParentalPolicy(policy: ParentalPolicyState) {
        context.walkSurakshaDataStore.edit { prefs ->
            prefs[Keys.PARENTAL_POLICY] = serializeParentalPolicy(policy)
        }
    }

    private fun serializeParentalPolicy(p: ParentalPolicyState): String {
        val sitesCsv = p.blockedSites.joinToString(",") { sanitize(it).replace(",", "") }
        return listOf(
            p.guardEnabled.toString(),
            p.bedtimeLockEnabled.toString(),
            p.safeWebFilterEnabled.toString(),
            sanitize(p.parentPin).ifBlank { "1234" },
            p.youtubeMode.name,
            p.youtubeLimitMinutes.toString(),
            p.instagramMode.name,
            p.instagramLimitMinutes.toString(),
            p.whatsappMode.name,
            p.whatsappLimitMinutes.toString(),
            p.browsersMode.name,
            p.browsersLimitMinutes.toString(),
            p.gamesMode.name,
            p.gamesLimitMinutes.toString(),
            sitesCsv,
            p.playstoreMode.name,
            p.playstoreLimitMinutes.toString()
        ).joinToString("|")
    }

    private fun parseParentalPolicy(raw: String?): ParentalPolicyState {
        if (raw.isNullOrBlank()) return ParentalPolicyState()
        val parts = raw.split("|")
        if (parts.size < 15) return ParentalPolicyState()
        val sites = parts[14].split(",").map { it.trim() }.filter { it.isNotBlank() }
        return ParentalPolicyState(
            guardEnabled = parts[0].toBooleanStrictOrNull() ?: true,
            bedtimeLockEnabled = parts[1].toBooleanStrictOrNull() ?: false,
            safeWebFilterEnabled = parts[2].toBooleanStrictOrNull() ?: true,
            parentPin = parts[3].filter { it.isDigit() }.take(4).ifBlank { "1234" },
            youtubeMode = AppControlMode.fromRaw(parts[4]),
            youtubeLimitMinutes = parts[5].toIntOrNull() ?: 45,
            instagramMode = AppControlMode.fromRaw(parts[6]),
            instagramLimitMinutes = parts[7].toIntOrNull() ?: 30,
            whatsappMode = AppControlMode.fromRaw(parts[8]),
            whatsappLimitMinutes = parts[9].toIntOrNull() ?: 60,
            browsersMode = AppControlMode.fromRaw(parts[10]),
            browsersLimitMinutes = parts[11].toIntOrNull() ?: 30,
            gamesMode = AppControlMode.fromRaw(parts[12]),
            gamesLimitMinutes = parts[13].toIntOrNull() ?: 30,
            blockedSites = if (sites.isEmpty()) ParentalPolicyState().blockedSites else sites,
            playstoreMode = if (parts.size >= 16) AppControlMode.fromRaw(parts[15]) else AppControlMode.ALLOW,
            playstoreLimitMinutes = if (parts.size >= 17) (parts[16].toIntOrNull() ?: 20) else 20
        )
    }
}

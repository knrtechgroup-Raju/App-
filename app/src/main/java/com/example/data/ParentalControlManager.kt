package com.example.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import java.util.Calendar
import java.util.Locale

object ParentalControlManager {

    private val unsafeKeywords = listOf(
        "porn", "xxx", "betting", "casino", "rummy", "gambling", "adult", "18+"
    )

    fun hasUsageAccessPermission(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun inspectDeviceUsage(context: Context, policy: ParentalPolicyState): DeviceUsageInspection {
        val granted = hasUsageAccessPermission(context)
        val pm = context.packageManager
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

        val installedByCategory = MonitoredAppCategory.entries.associateWith { cat ->
            cat.packages.count { pkg -> isPackageInstalled(pm, pkg) }
        }

        if (!granted || usageStatsManager == null) {
            val fallbackList = MonitoredAppCategory.entries.map { cat ->
                val mode = policy.modeFor(cat)
                val limit = policy.limitFor(cat)
                AppCategoryUsageSnapshot(
                    category = cat,
                    todayMinutes = 0,
                    installedCount = installedByCategory[cat] ?: 0,
                    isViolation = false,
                    statusText = when (mode) {
                        AppControlMode.BLOCK -> "Blocked by Parent"
                        AppControlMode.LIMIT -> "Limit: ${limit}m/day"
                        AppControlMode.ALLOW -> "Allowed"
                    }
                )
            }
            return DeviceUsageInspection(
                hasUsagePermission = false,
                activeForegroundLabel = "Usage Access Needed",
                activeForegroundPackage = "",
                blockedAlertText = "",
                categoryUsage = fallbackList
            )
        }

        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = cal.timeInMillis

        val statsMap = usageStatsManager.queryAndAggregateUsageStats(startOfDay, now).orEmpty()

        // Detect most recent foreground activity in last 2 minutes
        var foregroundPkg = context.packageName
        var latestEventTime = 0L
        runCatching {
            val events = usageStatsManager.queryEvents(now - 120_000L, now)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val isResume = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
                } else {
                    @Suppress("DEPRECATION")
                    event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
                }
                if (isResume && event.timeStamp >= latestEventTime && !event.packageName.isNullOrBlank()) {
                    latestEventTime = event.timeStamp
                    foregroundPkg = event.packageName
                }
            }
        }

        val activeCategory = MonitoredAppCategory.categoryForPackage(foregroundPkg)
        val activeLabel = activeCategory?.displayName ?: resolveAppLabel(pm, foregroundPkg)

        val snapshots = MonitoredAppCategory.entries.map { cat ->
            val totalMs = cat.packages.sumOf { pkg -> statsMap[pkg]?.totalTimeInForeground ?: 0L }
            val mins = (totalMs / 60_000L).toInt().coerceAtLeast(0)
            val mode = policy.modeFor(cat)
            val limit = policy.limitFor(cat)
            val isViolation = policy.guardEnabled && (
                policy.bedtimeLockEnabled && mins > 0 ||
                    (mode == AppControlMode.BLOCK && activeCategory == cat) ||
                    (mode == AppControlMode.LIMIT && mins >= limit && limit > 0)
                )
            val status = when {
                policy.guardEnabled && policy.bedtimeLockEnabled -> "Bedtime Lock Active"
                policy.guardEnabled && mode == AppControlMode.BLOCK -> "Blocked (${mins}m today)"
                policy.guardEnabled && mode == AppControlMode.LIMIT && mins >= limit -> "Limit Reached ($mins/${limit}m)"
                mode == AppControlMode.LIMIT -> "$mins / ${limit}m used"
                else -> "${mins}m used today"
            }
            AppCategoryUsageSnapshot(
                category = cat,
                todayMinutes = mins,
                installedCount = installedByCategory[cat] ?: 0,
                isViolation = isViolation,
                statusText = status
            )
        }

        val activeViolationAlert = if (policy.guardEnabled && activeCategory != null) {
            val activeSnap = snapshots.firstOrNull { it.category == activeCategory }
            val mode = policy.modeFor(activeCategory)
            when {
                policy.bedtimeLockEnabled ->
                    "Bedtime Lock Alert: Child opened ${activeCategory.displayName}"
                mode == AppControlMode.BLOCK ->
                    "Blocked App Alert: Child opened ${activeCategory.displayName}"
                mode == AppControlMode.LIMIT && activeSnap != null && activeSnap.todayMinutes >= policy.limitFor(activeCategory) ->
                    "Time Limit Exceeded: ${activeCategory.displayName} (${activeSnap.todayMinutes}m)"
                else -> ""
            }
        } else {
            ""
        }

        return DeviceUsageInspection(
            hasUsagePermission = true,
            activeForegroundLabel = activeLabel,
            activeForegroundPackage = foregroundPkg,
            blockedAlertText = activeViolationAlert,
            categoryUsage = snapshots
        )
    }

    fun evaluateSiteSafety(rawUrl: String, policy: ParentalPolicyState): Pair<Boolean, String> {
        val cleaned = rawUrl.trim().lowercase(Locale.US)
        if (cleaned.isBlank()) {
            return true to "Website domain enter cheyandi (Ex: poki.com)"
        }
        val normalizedHost = cleaned
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
            .substringBefore("?")

        if (policy.guardEnabled) {
            val matchedRule = policy.blockedSites.firstOrNull { blocked ->
                val cleanBlocked = blocked.trim().lowercase(Locale.US)
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .removePrefix("www.")
                cleanBlocked.isNotBlank() && (normalizedHost == cleanBlocked || normalizedHost.endsWith(".$cleanBlocked") || cleaned.contains(cleanBlocked))
            }
            if (matchedRule != null) {
                return false to "Blocked by Parent Rule ($matchedRule)"
            }
            if (policy.safeWebFilterEnabled && unsafeKeywords.any { cleaned.contains(it) }) {
                return false to "Blocked by Safe Search Filter"
            }
            if (policy.browsersMode == AppControlMode.BLOCK || policy.bedtimeLockEnabled) {
                return false to "Blocked: Browser & Web Access Locked"
            }
        }
        return true to "Allowed Safe Site ($normalizedHost)"
    }

    private fun isPackageInstalled(pm: PackageManager, pkg: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun resolveAppLabel(pm: PackageManager, pkg: String): String {
        if (pkg.isBlank()) return "Home / Idle"
        return try {
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(pkg, 0)
            }
            pm.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            pkg.substringAfterLast(".").replaceFirstChar { it.uppercaseChar() }
        }
    }

    /**
     * Strictly On-Device AI / Heuristic Safety Classifier.
     * Evaluates signal metadata locally and NEVER retains, logs, or transmits chat/SMS text.
     */
    fun classifyLocalSignalOnly(
        source: SafetyAlertSource,
        isKnownContact: Boolean,
        hasSuspiciousUrlSignal: Boolean,
        hasOtpPattern: Boolean,
        hasLocationShareSignal: Boolean,
        hasHarassmentSignal: Boolean
    ): KidsGuardChatAlert {
        val nowTime = "Today, " + android.text.format.DateFormat.format("h:mm a", System.currentTimeMillis()).toString()
        val id = "local_${source.name.lowercase()}_${System.currentTimeMillis()}"
        return when {
            hasSuspiciousUrlSignal -> KidsGuardChatAlert(
                id = id,
                source = source,
                title = if (source == SafetyAlertSource.SMS) "Suspicious Link in SMS" else "Suspicious Link Detected",
                category = SafetyAlertCategory.SUSPICIOUS_LINK,
                riskLevel = SafetyRiskLevel.HIGH,
                senderType = if (isKnownContact) SafetySenderType.KNOWN else SafetySenderType.UNKNOWN,
                firstSeenLabel = nowTime,
                maskedPreviewLabel = "Message & link hidden for safety",
                riskSignalSummary = "On-device URL safety signal flagged",
                useBlockPrimaryAction = true,
                smsSubTags = setOf(SmsCheckFilter.SPAM, SmsCheckFilter.LINKS)
            )
            hasOtpPattern -> KidsGuardChatAlert(
                id = id,
                source = source,
                title = "OTP Sharing Attempt",
                category = SafetyAlertCategory.OTP_SHARING,
                riskLevel = SafetyRiskLevel.HIGH,
                senderType = if (isKnownContact) SafetySenderType.KNOWN else SafetySenderType.UNKNOWN,
                firstSeenLabel = nowTime,
                maskedPreviewLabel = "Sensitive content protected",
                riskSignalSummary = "On-device OTP lure signal detected",
                useBlockPrimaryAction = true,
                smsSubTags = setOf(SmsCheckFilter.SPAM, SmsCheckFilter.STRANGER)
            )
            hasLocationShareSignal -> KidsGuardChatAlert(
                id = id,
                source = source,
                title = "Location Sharing Attempt",
                category = SafetyAlertCategory.LOCATION_SHARING,
                riskLevel = SafetyRiskLevel.HIGH,
                senderType = if (isKnownContact) SafetySenderType.KNOWN else SafetySenderType.UNKNOWN,
                firstSeenLabel = nowTime,
                maskedPreviewLabel = "Shared location hidden for safety",
                riskSignalSummary = "Location request signal flagged locally",
                useBlockPrimaryAction = true
            )
            !isKnownContact -> KidsGuardChatAlert(
                id = id,
                source = source,
                title = if (source == SafetyAlertSource.SMS) "Unknown Number Message" else "Unknown Contact",
                category = if (source == SafetyAlertSource.SMS) SafetyAlertCategory.STRANGER_SMS else SafetyAlertCategory.UNKNOWN_CONTACT,
                riskLevel = if (source == SafetyAlertSource.WHATSAPP) SafetyRiskLevel.HIGH else SafetyRiskLevel.MEDIUM,
                senderType = SafetySenderType.UNKNOWN,
                firstSeenLabel = nowTime,
                maskedPreviewLabel = if (source == SafetyAlertSource.SMS) "Number masked • Preview hidden" else "Chat preview hidden for privacy",
                riskSignalSummary = "Unsaved stranger sender signal",
                useBlockPrimaryAction = source == SafetyAlertSource.WHATSAPP,
                smsSubTags = setOf(SmsCheckFilter.STRANGER)
            )
            hasHarassmentSignal -> KidsGuardChatAlert(
                id = id,
                source = source,
                title = if (source == SafetyAlertSource.SMS) "Bullying Language Detected" else "Inappropriate Words Detected",
                category = if (source == SafetyAlertSource.SMS) SafetyAlertCategory.BULLYING else SafetyAlertCategory.INAPPROPRIATE_WORDS,
                riskLevel = SafetyRiskLevel.MEDIUM,
                senderType = SafetySenderType.KNOWN,
                firstSeenLabel = nowTime,
                maskedPreviewLabel = "Content masked • Tap to review safely",
                riskSignalSummary = "On-device language safety signal",
                useBlockPrimaryAction = false,
                smsSubTags = setOf(SmsCheckFilter.SPAM)
            )
            else -> KidsGuardChatAlert(
                id = id,
                source = source,
                title = "New Group Added",
                category = SafetyAlertCategory.NEW_GROUP,
                riskLevel = SafetyRiskLevel.LOW,
                senderType = SafetySenderType.KNOWN,
                firstSeenLabel = nowTime,
                maskedPreviewLabel = "Group name hidden • Safe preview",
                riskSignalSummary = "Group membership notice",
                useBlockPrimaryAction = false
            )
        }
    }
}


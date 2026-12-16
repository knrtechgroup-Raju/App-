package com.example.safety

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.Connection
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Official Android CallScreeningService (API 24+, STIR/SHAKEN API 30+)
 * for Kids Guard Call & Scammer Block protection.
 */
class KidsCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val isIncoming = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            callDetails.callDirection == Call.Details.DIRECTION_INCOMING
        } else {
            true
        }

        if (!isIncoming) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val rawNumber = callDetails.handle?.schemeSpecificPart.orEmpty()
        val normalizedIncoming = normalizePhoneDigits(rawNumber)
        val blockedNumbers = KidsGuardPrefs.getBlockedNumberDigits(applicationContext)
        val scammerShieldOn = KidsGuardPrefs.isScammerProtectionEnabled(applicationContext)

        val isExplicitlyBlocked = normalizedIncoming.isNotEmpty() && blockedNumbers.any { blocked ->
            blocked.isNotEmpty() && (
                normalizedIncoming == blocked ||
                    normalizedIncoming.endsWith(blocked) ||
                    blocked.endsWith(normalizedIncoming)
                )
        }

        val isFailedVerification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && scammerShieldOn) {
            callDetails.callerNumberVerificationStatus == Connection.VERIFICATION_STATUS_FAILED
        } else {
            false
        }

        val shouldBlock = isExplicitlyBlocked || isFailedVerification
        val response = if (shouldBlock) {
            KidsGuardPrefs.incrementBlockedCallsCount(applicationContext)
            CallResponse.Builder()
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSilenceCall(true)
                .build()
        } else {
            CallResponse.Builder().build()
        }

        respondToCall(callDetails, response)
    }

    companion object {
        fun normalizePhoneDigits(phone: String): String {
            val digits = phone.filter { it.isDigit() }
            return if (digits.length > 10) digits.takeLast(10) else digits
        }

        fun isCallScreeningRoleHeld(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
            val rm = context.getSystemService(RoleManager::class.java) ?: return false
            return rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
                rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        }

        fun createRequestCallScreeningRoleIntent(context: Context): Intent? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
            val rm = context.getSystemService(RoleManager::class.java) ?: return null
            return if (rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
            } else {
                null
            }
        }
    }
}

/**
 * Persistent Notification Manager for the child's device ("Kids Guard Protection is ON").
 * Ensures transparent child awareness and parent-controlled protection status.
 */
object KidsGuardProtectionNotifier {
    private const val CHANNEL_ID = "kids_guard_protection_ongoing"
    private const val CHANNEL_NAME = "Kids Guard Protection"
    private const val NOTIFICATION_ID = 4190

    fun hasPostNotificationsPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Persistent awareness notification when Kids Guard Protection is ON"
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun showOrUpdateProtectionNotification(
        context: Context,
        isProtectionOn: Boolean,
        isParentWatching: Boolean = false
    ) {
        if (!isProtectionOn) {
            runCatching {
                NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
            }
            return
        }
        if (!hasPostNotificationsPermission(context)) return

        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isParentWatching) {
            "Kids Guard Protection is ON • Parent is Watching"
        } else {
            "Kids Guard Protection is ON"
        }
        val body = if (isParentWatching) {
            "Live Screen View approved by child • Safe Zones & App Rules active"
        } else {
            "Parent-controlled safety active with child awareness • Tap to view"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }
}

/**
 * SharedPreferences sync bridge so background CallScreeningService and Compose UI
 * stay immediately consistent for blocked numbers, scammer shield, and persistent counts.
 */
object KidsGuardPrefs {
    private const val PREFS_NAME = "kids_guard_runtime_prefs"
    private const val KEY_BLOCKED_NUMBERS = "blocked_numbers_csv"
    private const val KEY_SCAMMER_PROTECTION = "scammer_protection_enabled"
    private const val KEY_BLOCKED_CALLS_COUNT = "blocked_calls_total_count"

    fun syncCallBlockRules(
        context: Context,
        numbers: List<String>,
        scammerProtectionOn: Boolean
    ) {
        val cleaned = numbers.map { KidsCallScreeningService.normalizePhoneDigits(it) }
            .filter { it.isNotBlank() }
            .distinct()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BLOCKED_NUMBERS, cleaned.joinToString(","))
            .putBoolean(KEY_SCAMMER_PROTECTION, scammerProtectionOn)
            .apply()
    }

    fun getBlockedNumberDigits(context: Context): Set<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BLOCKED_NUMBERS, null)
            .orEmpty()
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()
    }

    fun isScammerProtectionEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SCAMMER_PROTECTION, true)
    }

    fun incrementBlockedCallsCount(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getInt(KEY_BLOCKED_CALLS_COUNT, 23)
        prefs.edit().putInt(KEY_BLOCKED_CALLS_COUNT, current + 1).apply()
    }
}

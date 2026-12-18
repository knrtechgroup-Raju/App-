package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.Calendar
import java.util.TimeZone

object ReminderConstants {
    const val CHANNEL_ID = "walk_suraksha_daily_reminders"
    const val CHANNEL_NAME = "Walk & Suraksha Daily Reminders"
    const val EXTRA_SLOT = "reminder_slot"
    const val SLOT_MORNING = "morning_tip_quiz"
    const val SLOT_AFTERNOON = "afternoon_walk"
    const val SLOT_EVENING = "evening_coins"
    const val SLOT_CHALLENGE_1HR = "challenge_event_1hr"
    const val SLOT_MEDICINE_ALARM = "medicine_alarm"
    const val SLOT_MEDICINE_MISSED_15M = "medicine_missed_15m"
    const val EXTRA_EVENT_TITLE = "challenge_event_title"
    const val EXTRA_EVENT_TIME = "challenge_event_time"
    const val EXTRA_MED_NAME = "med_name"
    const val EXTRA_MED_DOSE = "med_dose"
    const val EXTRA_MED_TIME = "med_time"
    const val PREFS_NAME = "walk_suraksha_notif_prefs"
    const val KEY_DAILY_TIP_TEXT = "cached_daily_tip_text"
    const val KEY_DAILY_TIP_DATE = "cached_daily_tip_date"
}

class WalkSurakshaMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        Log.d("WalkSurakshaFCM", "FCM Token refreshed: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val tipText = message.data["tipText"]?.trim().orEmpty()
        val tipDate = message.data["date"]?.trim().orEmpty()
        if (tipText.isNotBlank()) {
            ReminderScheduler.cacheDailyHealthTip(applicationContext, tipDate, tipText)
        }
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "6:00 AM • Good Morning Health Tip!"
        val body = when {
            tipText.isNotBlank() -> ReminderScheduler.build6AmNotificationBody(tipText)
            !message.notification?.body.isNullOrBlank() -> message.notification?.body.orEmpty()
            !message.data["body"].isNullOrBlank() -> message.data["body"].orEmpty()
            else -> ReminderScheduler.build6AmNotificationBody(
                ReminderScheduler.getCachedDailyHealthTip(applicationContext)
            )
        }
        ReminderScheduler.showNotification(
            context = applicationContext,
            notificationId = (System.currentTimeMillis() % 10000).toInt(),
            title = title,
            body = body
        )
    }
}

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val slot = intent?.getStringExtra(ReminderConstants.EXTRA_SLOT) ?: ReminderConstants.SLOT_MORNING
        when (slot) {
            ReminderConstants.SLOT_MORNING -> {
                val tipText = ReminderScheduler.getCachedDailyHealthTip(context)
                ReminderScheduler.showNotification(
                    context = context,
                    notificationId = 600,
                    title = "6:00 AM • Daily Health Tip & Quiz",
                    body = ReminderScheduler.build6AmNotificationBody(tipText)
                )
            }
            ReminderConstants.SLOT_AFTERNOON -> ReminderScheduler.showNotification(
                context = context,
                notificationId = 1400,
                title = "2:00 PM • Walk Reminder",
                body = "Afternoon 15-min brisk walk cheyandi — Health Score & Steps penchandi!"
            )
            ReminderConstants.SLOT_EVENING -> ReminderScheduler.showNotification(
                context = context,
                notificationId = 2000,
                title = "8:00 PM • Coins & Goal Reminder",
                body = "Mee daily Coins check cheyandi! Free Gift Vouchers claim cheyadaniki near ga unnaru!"
            )
            ReminderConstants.SLOT_CHALLENGE_1HR -> {
                val eventTitle = intent?.getStringExtra(ReminderConstants.EXTRA_EVENT_TITLE)
                    ?.takeIf { it.isNotBlank() }
                    ?: "WalkSuraksha Challenge"
                val eventTime = intent?.getStringExtra(ReminderConstants.EXTRA_EVENT_TIME)
                    ?.takeIf { it.isNotBlank() }
                    ?: "in 1 hour"
                ReminderScheduler.showNotification(
                    context = context,
                    notificationId = 3100 + (eventTitle.hashCode() and 0xFF),
                    title = "1 Hour to Go: $eventTitle",
                    body = "Your joined challenge starts $eventTime! Open Event Day Live Tracking map with friends."
                )
            }
            ReminderConstants.SLOT_MEDICINE_ALARM -> {
                val medName = intent?.getStringExtra(ReminderConstants.EXTRA_MED_NAME)
                    ?.takeIf { it.isNotBlank() } ?: "Prescribed Medicine"
                val medDose = intent?.getStringExtra(ReminderConstants.EXTRA_MED_DOSE)
                    ?.takeIf { it.isNotBlank() } ?: "1 Dose"
                val medTime = intent?.getStringExtra(ReminderConstants.EXTRA_MED_TIME)
                    ?.takeIf { it.isNotBlank() } ?: "Now"
                ReminderScheduler.showNotification(
                    context = context,
                    notificationId = 5100 + (medName.hashCode() and 0xFF),
                    title = "Medicine Reminder: $medName ($medTime)",
                    body = "Time for $medDose as prescribed by your doctor. Mark Taken to earn +10 Coins!"
                )
            }
            ReminderConstants.SLOT_MEDICINE_MISSED_15M -> {
                val medName = intent?.getStringExtra(ReminderConstants.EXTRA_MED_NAME)
                    ?.takeIf { it.isNotBlank() } ?: "Missed Medicine"
                val medDose = intent?.getStringExtra(ReminderConstants.EXTRA_MED_DOSE)
                    ?.takeIf { it.isNotBlank() } ?: "Prescribed Dose"
                ReminderScheduler.showNotification(
                    context = context,
                    notificationId = 5400 + (medName.hashCode() and 0xFF),
                    title = "Missed Dose Follow-up (15m): $medName",
                    body = "Gentle reminder for $medName ($medDose). Take medicines only as prescribed by your doctor."
                )
            }
        }
    }
}

object ReminderScheduler {

    private const val DEFAULT_MORNING_TIP =
        "Udayam 6 AM ki 20 nimishalu brisk walk cheyandi & roju 8 glasses neellu thagandi!"

    fun build6AmNotificationBody(tipText: String): String {
        val singleLineTip = tipText.replace('\n', ' ').replace(Regex("\\s+"), " ").trim()
            .ifBlank { DEFAULT_MORNING_TIP }
        return "Good Morning! Iroju Health Tip: $singleLineTip - Quiz Aadi 5 Coins Pondandi!"
    }

    fun cacheDailyHealthTip(context: Context, dateStr: String, tipText: String) {
        if (tipText.isBlank()) return
        context.getSharedPreferences(ReminderConstants.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(ReminderConstants.KEY_DAILY_TIP_DATE, dateStr)
            .putString(ReminderConstants.KEY_DAILY_TIP_TEXT, tipText.trim())
            .apply()
    }

    fun getCachedDailyHealthTip(context: Context): String {
        return context.getSharedPreferences(ReminderConstants.PREFS_NAME, Context.MODE_PRIVATE)
            .getString(ReminderConstants.KEY_DAILY_TIP_TEXT, null)
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_MORNING_TIP
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(ReminderConstants.CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    ReminderConstants.CHANNEL_ID,
                    ReminderConstants.CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Registered-user reminders: 6 AM Tip+Quiz, 2 PM Walk, 8 PM Coins"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun enableRegisteredUserReminders(context: Context, onTokenResult: (String?) -> Unit = {}) {
        ensureChannel(context)
        scheduleDailyAlarm(context, 6, 0, 101, ReminderConstants.SLOT_MORNING, useIst = true)
        scheduleDailyAlarm(context, 14, 0, 102, ReminderConstants.SLOT_AFTERNOON, useIst = true)
        scheduleDailyAlarm(context, 20, 0, 103, ReminderConstants.SLOT_EVENING, useIst = true)

        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            messaging.subscribeToTopic(ReminderConstants.SLOT_MORNING)
            messaging.subscribeToTopic(ReminderConstants.SLOT_AFTERNOON)
            messaging.subscribeToTopic(ReminderConstants.SLOT_EVENING)
            messaging.token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onTokenResult(task.result)
                } else {
                    onTokenResult(null)
                }
            }
        }.onFailure {
            onTokenResult(null)
        }
    }

    fun disableReminders(context: Context) {
        cancelAlarm(context, 101, ReminderConstants.SLOT_MORNING)
        cancelAlarm(context, 102, ReminderConstants.SLOT_AFTERNOON)
        cancelAlarm(context, 103, ReminderConstants.SLOT_EVENING)

        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            messaging.unsubscribeFromTopic(ReminderConstants.SLOT_MORNING)
            messaging.unsubscribeFromTopic(ReminderConstants.SLOT_AFTERNOON)
            messaging.unsubscribeFromTopic(ReminderConstants.SLOT_EVENING)
        }
    }

    fun sendDailyHealthTipNotification(context: Context, tipText: String) {
        showNotification(
            context = context,
            notificationId = 601,
            title = "6:00 AM • Good Morning Health Tip!",
            body = build6AmNotificationBody(tipText)
        )
    }

    fun sendImmediateSampleNotification(context: Context) {
        sendDailyHealthTipNotification(context, getCachedDailyHealthTip(context))
    }

    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderConstants.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun scheduleChallengeEventReminder(
        context: Context,
        eventId: String,
        eventTitle: String,
        eventTimeLabel: String,
        triggerOffsetMs: Long = 24L * 60L * 60L * 1000L
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(ReminderConstants.EXTRA_SLOT, ReminderConstants.SLOT_CHALLENGE_1HR)
            putExtra(ReminderConstants.EXTRA_EVENT_TITLE, eventTitle)
            putExtra(ReminderConstants.EXTRA_EVENT_TIME, eventTimeLabel)
        }
        val reqCode = 4000 + (eventId.hashCode() and 0x0FFF)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAtMs = System.currentTimeMillis() + triggerOffsetMs.coerceAtLeast(60_000L)
        if (alarmManager != null) {
            runCatching {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        }
        showNotification(
            context = context,
            notificationId = reqCode,
            title = "Joined: $eventTitle",
            body = "Reminder set 1 hour before start ($eventTimeLabel). Event Day live map unlocked!"
        )
    }

    fun scheduleMedicineAlarm(
        context: Context,
        medId: String,
        medName: String,
        medDoseLabel: String,
        medTimeLabel: String
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(ReminderConstants.EXTRA_SLOT, ReminderConstants.SLOT_MEDICINE_ALARM)
            putExtra(ReminderConstants.EXTRA_MED_NAME, medName)
            putExtra(ReminderConstants.EXTRA_MED_DOSE, medDoseLabel)
            putExtra(ReminderConstants.EXTRA_MED_TIME, medTimeLabel)
        }
        val reqCode = 5000 + (medId.hashCode() and 0x0FFF)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = parseNextDoseTriggerMs(medTimeLabel)
        runCatching {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }

    fun scheduleMissedMedicineReminder15Min(
        context: Context,
        medId: String,
        medName: String,
        medDoseLabel: String,
        delayMs: Long = 15L * 60L * 1000L,
        notifyImmediatelyForTest: Boolean = false
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(ReminderConstants.EXTRA_SLOT, ReminderConstants.SLOT_MEDICINE_MISSED_15M)
            putExtra(ReminderConstants.EXTRA_MED_NAME, medName)
            putExtra(ReminderConstants.EXTRA_MED_DOSE, medDoseLabel)
        }
        val reqCode = 5500 + (medId.hashCode() and 0x0FFF)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAtMs = System.currentTimeMillis() + delayMs.coerceAtLeast(5_000L)
        if (alarmManager != null) {
            runCatching {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        }
        if (notifyImmediatelyForTest) {
            showNotification(
                context = context,
                notificationId = reqCode,
                title = "Missed Dose Reminder (15 min): $medName",
                body = "15-minute follow-up reminder active for $medName ($medDoseLabel). Take medicines only as prescribed by your doctor."
            )
        }
    }

    fun cancelMedicineAlarm(context: Context, medId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val reqCode = 5000 + (medId.hashCode() and 0x0FFF)
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(ReminderConstants.EXTRA_SLOT, ReminderConstants.SLOT_MEDICINE_ALARM)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun parseNextDoseTriggerMs(timeLabel: String): Long {
        val clean = timeLabel.trim().uppercase(java.util.Locale.US)
        val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.US)
        val cal = Calendar.getInstance()
        runCatching {
            val parsed = sdf.parse(clean)
            if (parsed != null) {
                val parsedCal = Calendar.getInstance().apply { time = parsed }
                cal.set(Calendar.HOUR_OF_DAY, parsedCal.get(Calendar.HOUR_OF_DAY))
                cal.set(Calendar.MINUTE, parsedCal.get(Calendar.MINUTE))
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun scheduleDailyAlarm(
        context: Context,
        hourOfDay: Int,
        minute: Int,
        requestCode: Int,
        slot: String,
        useIst: Boolean = true
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(ReminderConstants.EXTRA_SLOT, slot)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val tz = if (useIst) TimeZone.getTimeZone("Asia/Kolkata") else TimeZone.getDefault()
        val triggerAt = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun cancelAlarm(context: Context, requestCode: Int, slot: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(ReminderConstants.EXTRA_SLOT, slot)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}

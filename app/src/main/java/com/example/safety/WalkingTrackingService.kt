package com.example.safety

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.Locale

enum class WalkNotificationAction {
    PAUSE,
    RESUME,
    STOP
}

/**
 * In-process bridge so notification action buttons (Pause / Resume / Stop)
 * immediately control the active walk session in WalkSurakshaViewModel.
 */
object WalkTrackingServiceBridge {
    private val _actions = MutableSharedFlow<WalkNotificationAction>(extraBufferCapacity = 4)
    val actions: SharedFlow<WalkNotificationAction> = _actions.asSharedFlow()

    internal fun emit(action: WalkNotificationAction) {
        _actions.tryEmit(action)
    }
}

/**
 * Android 14+ compliant location foreground service that keeps live walk/run
 * GPS tracking notification active even when the user backgrounds the app.
 */
class WalkingTrackingService : Service() {

    companion object {
        const val ACTION_START_OR_UPDATE = "com.example.safety.action.WALK_START_OR_UPDATE"
        const val ACTION_PAUSE = "com.example.safety.action.WALK_PAUSE"
        const val ACTION_RESUME = "com.example.safety.action.WALK_RESUME"
        const val ACTION_STOP = "com.example.safety.action.WALK_STOP"

        private const val EXTRA_MODE_LABEL = "extra_mode_label"
        private const val EXTRA_STEPS = "extra_steps"
        private const val EXTRA_DISTANCE_KM = "extra_distance_km"
        private const val EXTRA_ELAPSED_SEC = "extra_elapsed_sec"
        private const val EXTRA_PAUSED = "extra_paused"
        private const val EXTRA_CALORIES = "extra_calories"

        private const val CHANNEL_ID = "walk_suraksha_live_tracking"
        private const val NOTIFICATION_ID = 4201

        fun hasLocationPermission(context: Context): Boolean {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            return fine || coarse
        }

        fun startOrUpdate(
            context: Context,
            modeLabel: String,
            steps: Int,
            distanceKm: Float,
            elapsedSeconds: Int,
            caloriesKcal: Int,
            isPaused: Boolean
        ) {
            if (!hasLocationPermission(context)) return
            val intent = Intent(context, WalkingTrackingService::class.java).apply {
                action = ACTION_START_OR_UPDATE
                putExtra(EXTRA_MODE_LABEL, modeLabel)
                putExtra(EXTRA_STEPS, steps)
                putExtra(EXTRA_DISTANCE_KM, distanceKm)
                putExtra(EXTRA_ELAPSED_SEC, elapsedSeconds)
                putExtra(EXTRA_CALORIES, caloriesKcal)
                putExtra(EXTRA_PAUSED, isPaused)
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(context, intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, WalkingTrackingService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching {
                context.stopService(intent)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                WalkTrackingServiceBridge.emit(WalkNotificationAction.PAUSE)
                return START_NOT_STICKY
            }
            ACTION_RESUME -> {
                WalkTrackingServiceBridge.emit(WalkNotificationAction.RESUME)
                return START_NOT_STICKY
            }
            ACTION_STOP -> {
                WalkTrackingServiceBridge.emit(WalkNotificationAction.STOP)
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val modeLabel = intent?.getStringExtra(EXTRA_MODE_LABEL) ?: "Walk"
                val steps = intent?.getIntExtra(EXTRA_STEPS, 0) ?: 0
                val distanceKm = intent?.getFloatExtra(EXTRA_DISTANCE_KM, 0f) ?: 0f
                val elapsedSec = intent?.getIntExtra(EXTRA_ELAPSED_SEC, 0) ?: 0
                val calories = intent?.getIntExtra(EXTRA_CALORIES, 0) ?: 0
                val isPaused = intent?.getBooleanExtra(EXTRA_PAUSED, false) ?: false

                val notification = buildNotification(
                    modeLabel = modeLabel,
                    steps = steps,
                    distanceKm = distanceKm,
                    elapsedSeconds = elapsedSec,
                    caloriesKcal = calories,
                    isPaused = isPaused
                )

                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        startForeground(
                            NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                        )
                    } else {
                        startForeground(NOTIFICATION_ID, notification)
                    }
                }.onFailure {
                    stopSelf()
                }
                return START_STICKY
            }
        }
    }

    override fun onDestroy() {
        stopForegroundCompat()
        super.onDestroy()
    }

    private fun stopForegroundCompat() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Live Walk GPS Tracking",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows live steps, distance, and time during active walks."
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(
        modeLabel: String,
        steps: Int,
        distanceKm: Float,
        elapsedSeconds: Int,
        caloriesKcal: Int,
        isPaused: Boolean
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        val timeText = String.format(Locale.US, "%02d:%02d", mins, secs)
        val distText = String.format(Locale.US, "%.2f km", distanceKm)

        val title = if (isPaused) {
            "WalkSuraksha • $modeLabel Paused (పాజ్)"
        } else {
            "WalkSuraksha • Live $modeLabel GPS"
        }
        val body = "Steps: $steps • $distText • $timeText • $caloriesKcal kcal"

        val toggleIntent = Intent(this, WalkingTrackingService::class.java).apply {
            action = if (isPaused) ACTION_RESUME else ACTION_PAUSE
        }
        val togglePending = PendingIntent.getService(
            this,
            101,
            toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, WalkingTrackingService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            102,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\nBackground GPS tracking active • నడక ట్రాకింగ్ నడుస్తోంది"))
            .setContentIntent(contentPendingIntent)
            .setOngoing(!isPaused)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .addAction(
                0,
                if (isPaused) "Resume" else "Pause",
                togglePending
            )
            .addAction(
                0,
                "Stop",
                stopPending
            )
            .build()
    }
}

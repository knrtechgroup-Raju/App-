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
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.EmergencySirenPlayer
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class VoiceSosTriggerEvent(
    val matchedPhrase: String,
    val transcript: String,
    val timestampMs: Long = System.currentTimeMillis()
)

object VoiceSosServiceBridge {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _lastHeardStatus = MutableStateFlow("Tap to enable hands-free Voice SOS")
    val lastHeardStatus: StateFlow<String> = _lastHeardStatus.asStateFlow()

    private val _events = MutableSharedFlow<VoiceSosTriggerEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<VoiceSosTriggerEvent> = _events.asSharedFlow()

    internal fun setRunning(running: Boolean, status: String) {
        _isRunning.value = running
        _lastHeardStatus.value = status
    }

    internal fun setStatus(status: String) {
        _lastHeardStatus.value = status
    }

    internal fun emitTrigger(event: VoiceSosTriggerEvent) {
        _events.tryEmit(event)
    }

    @Volatile
    private var stopSirenCallback: (() -> Unit)? = null

    internal fun registerStopSiren(callback: (() -> Unit)?) {
        stopSirenCallback = callback
    }

    fun stopSiren() {
        stopSirenCallback?.invoke()
    }
}

/**
 * Android 14+ compliant microphone foreground service that listens continuously
 * for hands-free emergency phrases ("SOS", "Help", "Emergency", "Bachao",
 * "Rakshinchandi", "సహాయం", "కాపాడండి") even when the app is backgrounded or closed.
 *
 * When a phrase is detected, it immediately sounds the high-volume STREAM_ALARM
 * emergency siren, posts a full-screen high-priority emergency alert notification,
 * and bridges to WalkSurakshaViewModel to dispatch family SOS alerts.
 */
class VoiceSosGuardService : Service() {

    companion object {
        const val ACTION_START = "com.example.safety.action.VOICE_SOS_START"
        const val ACTION_STOP = "com.example.safety.action.VOICE_SOS_STOP"
        const val ACTION_TRIGGER_NOW = "com.example.safety.action.VOICE_SOS_TRIGGER_NOW"

        const val EXTRA_VOICE_SOS_TRIGGERED = "extra_voice_sos_triggered"
        const val EXTRA_VOICE_SOS_PHRASE = "extra_voice_sos_phrase"

        private const val CHANNEL_GUARD_ID = "walk_suraksha_voice_sos_guard"
        private const val CHANNEL_ALERT_ID = "walk_suraksha_voice_sos_emergency_alert"
        private const val NOTIFICATION_GUARD_ID = 4301
        private const val NOTIFICATION_ALERT_ID = 4302
        private const val TRIGGER_COOLDOWN_MS = 15_000L

        private val EMERGENCY_KEYWORDS = listOf(
            "sos",
            "s o s",
            "help me",
            "help",
            "emergency",
            "save me",
            "bachao",
            "danger",
            "police",
            "ambulance",
            "rakshinchandi",
            "rakshinchu",
            "kapadandi",
            "kapadu",
            "sahayam",
            "emargency",
            "సహాయం",
            "కాపాడండి",
            "రక్షించండి",
            "ఎమర్జెన్సీ",
            "పోలీస్",
            "ఎస్ ఓ ఎస్"
        )

        fun hasMicPermission(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun start(context: Context) {
            if (!hasMicPermission(context)) return
            val intent = Intent(context, VoiceSosGuardService::class.java).apply {
                action = ACTION_START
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
            val intent = Intent(context, VoiceSosGuardService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching {
                context.stopService(intent)
            }
            VoiceSosServiceBridge.setRunning(false, "Voice SOS Guard OFF")
        }

        fun detectEmergencyPhrase(transcript: String): String? {
            val normalized = transcript.lowercase(Locale.ROOT).trim()
            if (normalized.isEmpty()) return null
            return EMERGENCY_KEYWORDS.firstOrNull { keyword ->
                normalized.contains(keyword)
            }
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var sirenPlayer: EmergencySirenPlayer? = null
    private var isListeningLoopActive = false
    private var lastTriggerTimeMs = 0L

    private val restartListenRunnable = Runnable {
        if (isListeningLoopActive) {
            startSingleRecognitionPass()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannels()
        val player = EmergencySirenPlayer(applicationContext)
        sirenPlayer = player
        VoiceSosServiceBridge.registerStopSiren { player.stop() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                shutdownGuard()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TRIGGER_NOW -> {
                handleEmergencyDetected(
                    matchedPhrase = "Notification SOS",
                    transcript = "Emergency SOS triggered from Voice SOS Guard notification"
                )
                return START_STICKY
            }
            else -> {
                if (!hasMicPermission(this)) {
                    VoiceSosServiceBridge.setRunning(false, "Microphone permission required")
                    stopSelf()
                    return START_NOT_STICKY
                }
                val notification = buildGuardNotification("Listening for 'SOS / Help / సహాయం'...")
                val started = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        startForeground(
                            NOTIFICATION_GUARD_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                        )
                    } else {
                        startForeground(NOTIFICATION_GUARD_ID, notification)
                    }
                    true
                }.getOrDefault(false)

                if (!started) {
                    VoiceSosServiceBridge.setRunning(false, "Could not start Voice SOS Guard")
                    stopSelf()
                    return START_NOT_STICKY
                }

                isListeningLoopActive = true
                VoiceSosServiceBridge.setRunning(
                    true,
                    "Listening • Say 'SOS', 'Help' or 'సహాయం'"
                )
                mainHandler.post { startSingleRecognitionPass() }
                return START_STICKY
            }
        }
    }

    override fun onDestroy() {
        shutdownGuard()
        super.onDestroy()
    }

    private fun shutdownGuard() {
        isListeningLoopActive = false
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
        VoiceSosServiceBridge.setRunning(false, "Voice SOS Guard OFF")
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        }
    }

    private fun startSingleRecognitionPass() {
        if (!isListeningLoopActive) return
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            VoiceSosServiceBridge.setStatus("Speech recognizer unavailable — use SOS button")
            return
        }

        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null

        val recognizer = runCatching {
            SpeechRecognizer.createSpeechRecognizer(this)
        }.getOrNull() ?: run {
            scheduleRestart(3000L)
            return
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                VoiceSosServiceBridge.setStatus("Listening • 'SOS / Help / సహాయం'")
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit

            override fun onError(error: Int) {
                if (!isListeningLoopActive) return
                val delayMs = when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                        shutdownGuard()
                        stopSelf()
                        return
                    }
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> 1800L
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> 700L
                    else -> 2200L
                }
                scheduleRestart(delayMs)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                inspectMatches(matches)
                scheduleRestart(600L)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                inspectMatches(matches)
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        speechRecognizer = recognizer

        val listenIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
        }

        runCatching {
            recognizer.startListening(listenIntent)
        }.onFailure {
            scheduleRestart(2500L)
        }
    }

    private fun inspectMatches(matches: List<String>) {
        for (phrase in matches) {
            val hit = detectEmergencyPhrase(phrase)
            if (hit != null) {
                handleEmergencyDetected(matchedPhrase = hit, transcript = phrase)
                return
            }
        }
    }

    private fun handleEmergencyDetected(matchedPhrase: String, transcript: String) {
        val now = System.currentTimeMillis()
        if (now - lastTriggerTimeMs < TRIGGER_COOLDOWN_MS) return
        lastTriggerTimeMs = now

        VoiceSosServiceBridge.setStatus("SOS Triggered! ('$matchedPhrase') — Alerting family!")

        // 1. Immediately sound loud alarm siren (bypasses silent/vibrate mode)
        sirenPlayer?.startOneMinuteSiren()

        // 2. Post full-screen emergency notification & try bringing app to foreground
        showEmergencyAlertNotification(matchedPhrase, transcript)

        val openAlertIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_VOICE_SOS_TRIGGERED, true)
            putExtra(EXTRA_VOICE_SOS_PHRASE, matchedPhrase)
        }
        runCatching { startActivity(openAlertIntent) }

        // 3. Emit to WalkSurakshaViewModel for Firestore Family SOS + Full-Screen Red Alert
        VoiceSosServiceBridge.emitTrigger(
            VoiceSosTriggerEvent(
                matchedPhrase = matchedPhrase,
                transcript = transcript,
                timestampMs = now
            )
        )
    }

    private fun scheduleRestart(delayMs: Long) {
        mainHandler.removeCallbacks(restartListenRunnable)
        if (isListeningLoopActive) {
            mainHandler.postDelayed(restartListenRunnable, delayMs)
        }
    }

    private fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_GUARD_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_GUARD_ID,
                        "Voice SOS Guard (Hands-Free)",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Keeps hands-free emergency voice listening active."
                        setShowBadge(false)
                    }
                )
            }
            if (nm.getNotificationChannel(CHANNEL_ALERT_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ALERT_ID,
                        "Voice SOS Emergency Alerts",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Urgent full-screen emergency alerts triggered by Voice SOS."
                        enableVibration(true)
                        lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    }
                )
            }
        }
    }

    private fun buildGuardNotification(statusText: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            201,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerIntent = Intent(this, VoiceSosGuardService::class.java).apply {
            action = ACTION_TRIGGER_NOW
        }
        val triggerPending = PendingIntent.getService(
            this,
            202,
            triggerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, VoiceSosGuardService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            203,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_GUARD_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle("WalkSuraksha • Voice SOS Guard Active")
            .setContentText(statusText)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$statusText\nSay 'SOS', 'Help', 'Emergency', 'Bachao', or 'సహాయం' anytime."
                )
            )
            .setContentIntent(contentPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, "Trigger SOS", triggerPending)
            .addAction(0, "Stop", stopPending)
            .build()
    }

    private fun showEmergencyAlertNotification(matchedPhrase: String, transcript: String) {
        val alertIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_VOICE_SOS_TRIGGERED, true)
            putExtra(EXTRA_VOICE_SOS_PHRASE, matchedPhrase)
        }
        val fullScreenPending = PendingIntent.getActivity(
            this,
            210,
            alertIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ALERT_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle("EMERGENCY SOS ACTIVATED ($matchedPhrase)")
            .setContentText("Alerting family & sounding emergency siren! • కుటుంబ సభ్యులకు అలర్ట్ వెళ్తోంది")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Voice detected: \"$transcript\"\nEmergency siren is playing and Family SOS alert is active."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setOngoing(false)
            .setContentIntent(fullScreenPending)
            .setFullScreenIntent(fullScreenPending, true)
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching {
            nm?.notify(NOTIFICATION_ALERT_ID, notification)
        }
    }
}

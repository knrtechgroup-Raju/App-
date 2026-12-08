package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

/**
 * Detects 3 distinct phone shakes within a 3.5-second window using Sensor.TYPE_ACCELEROMETER
 * to trigger Auto SOS hands-free.
 */
class ShakeDetectorManager(
    context: Context,
    private val onTripleShakeDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var shakeCount = 0
    private var lastShakeTimeMs = 0L
    private var lastTriggerTimeMs = 0L
    private var isListening = false

    fun startListening() {
        val manager = sensorManager ?: return
        val sensor = accelerometer ?: return
        if (isListening) return
        isListening = manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    fun stopListening() {
        if (!isListening) return
        sensorManager?.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val values = event?.values ?: return
        if (values.size < 3) return

        val gX = values[0] / SensorManager.GRAVITY_EARTH
        val gY = values[1] / SensorManager.GRAVITY_EARTH
        val gZ = values[2] / SensorManager.GRAVITY_EARTH
        val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

        if (gForce > 2.35f) {
            val now = System.currentTimeMillis()
            if (now - lastTriggerTimeMs < 6000L) return
            if (now - lastShakeTimeMs < 350L) return

            if (now - lastShakeTimeMs > 3500L) {
                shakeCount = 0
            }

            lastShakeTimeMs = now
            shakeCount++

            if (shakeCount >= 3) {
                shakeCount = 0
                lastTriggerTimeMs = now
                onTripleShakeDetected()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

/**
 * Plays a loud emergency alarm siren on AudioManager.STREAM_ALARM (bypasses silent/vibrate mode)
 * for up to 1 minute (60 seconds), stopping immediately when the user taps "Nenu Chusanu".
 */
class EmergencySirenPlayer(context: Context) {

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null
    private var isPlaying = false

    private val autoStopRunnable = Runnable { stop() }

    fun startOneMinuteSiren(onAutoStopped: () -> Unit = {}) {
        stop()
        isPlaying = true

        val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        runCatching {
            val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_ALARM) ?: 0
            if (maxVol > 0) {
                audioManager?.setStreamVolume(AudioManager.STREAM_ALARM, maxVol, 0)
            }
        }

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val startedMedia = if (alarmUri != null) {
            runCatching {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(appContext, alarmUri)
                    isLooping = true
                    prepare()
                    start()
                }
                mediaPlayer = player
                true
            }.getOrDefault(false)
        } else {
            false
        }

        if (!startedMedia) {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                tg.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 60000)
                toneGenerator = tg
            }
        }

        handler.postDelayed({
            stop()
            onAutoStopped()
        }, 60_000L)
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        isPlaying = false
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null
        runCatching {
            toneGenerator?.stopTone()
            toneGenerator?.release()
        }
        toneGenerator = null
    }
}

object SafetyLocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun resolveCurrentCoordinates(context: Context): Pair<Double, Double> {
        if (!hasLocationPermission(context)) {
            return 17.3850 to 78.4867
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return 17.3850 to 78.4867

        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = try {
                locationManager.getLastKnownLocation(provider)
            } catch (_: Exception) {
                null
            }
            if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                bestLocation = loc
            }
        }
        return if (bestLocation != null) {
            bestLocation.latitude to bestLocation.longitude
        } else {
            17.3850 to 78.4867
        }
    }

    fun resolveCurrentMapLink(context: Context): String {
        val (lat, lng) = resolveCurrentCoordinates(context)
        return "https://maps.google.com/?q=$lat,$lng"
    }

    fun currentFormattedTime(): String {
        return SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault()).format(Date())
    }

    fun buildSosMessage(mapLink: String): String {
        return "SOS! Nenu Danger lo Unna! Location: $mapLink"
    }

    fun buildSafeLocationMessage(mapLink: String): String {
        return "Nenu Walk ki Vellanu, Nenu Safe ga Unna\nLocation: $mapLink"
    }

    fun launchDialIntent(context: Context, phone: String) {
        val clean = phone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openGoogleMaps(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String = "Walk & Suraksha Live Location"
    ) {
        val encodedLabel = Uri.encode(label)
        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        val mapsIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launchedMaps = runCatching {
            context.startActivity(mapsIntent)
            true
        }.getOrDefault(false)
        if (!launchedMaps) {
            val webUri = Uri.parse("https://maps.google.com/?q=$latitude,$longitude")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(webIntent) }
        }
    }

    fun launchSmsIntent(context: Context, contacts: List<EmergencyContact>, message: String) {
        val phones = contacts.map { it.phone.trim() }.filter { it.isNotBlank() }.joinToString(",")
        val smsUri = Uri.parse("smsto:$phones")
        val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            launchGenericShare(context, message, "Send SOS SMS")
        }
    }

    fun launchWhatsAppOrShare(context: Context, message: String, chooserTitle: String) {
        launchSocialShare(
            context = context,
            message = message,
            targetPackage = "com.whatsapp",
            chooserTitle = chooserTitle
        )
    }

    fun launchSocialShare(
        context: Context,
        message: String,
        targetPackage: String?,
        chooserTitle: String
    ) {
        if (!targetPackage.isNullOrBlank()) {
            val targeted = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(targetPackage)
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = runCatching {
                context.startActivity(targeted)
                true
            }.getOrDefault(false)
            if (started) return
        }
        launchGenericShare(context, message, chooserTitle)
    }

    private fun launchGenericShare(context: Context, message: String, title: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(shareIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }
}

class SafetyVoiceHelper(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("te", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.ENGLISH)
            }
            isInitialized = true
        }
    }

    fun speak(text: String) {
        if (isInitialized) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "safety_tts_id")
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }
}


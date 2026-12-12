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

    const val KOTHAGUDEM_LAT = 17.5525
    const val KOTHAGUDEM_LNG = 80.6235
    const val KOTHAGUDEM_ZOOM = 15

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
        val baseCoords = KOTHAGUDEM_LAT to KOTHAGUDEM_LNG
        if (!hasLocationPermission(context)) {
            return baseCoords
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return baseCoords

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
        if (bestLocation == null) {
            return baseCoords
        }
        val isUsEmulatorMock = bestLocation.latitude in 37.0..38.0 && bestLocation.longitude in -123.0..-121.0
        val isIndia = bestLocation.latitude in 8.0..37.5 && bestLocation.longitude in 68.0..97.5
        return if (isIndia && !isUsEmulatorMock) {
            bestLocation.latitude to bestLocation.longitude
        } else {
            KOTHAGUDEM_LAT to KOTHAGUDEM_LNG
        }
    }

    fun resolveCurrentCoordinatesWithLive(
        context: Context,
        livePoint: GpsPoint? = null
    ): Pair<Double, Double> {
        if (livePoint != null) {
            val isUsMock = livePoint.latitude in 37.3..37.5 && livePoint.longitude in -122.2..-121.9
            val isValidLat = livePoint.latitude in -90.0..90.0 && livePoint.longitude in -180.0..180.0
            if (isValidLat && !isUsMock) {
                return livePoint.latitude to livePoint.longitude
            }
        }
        return resolveCurrentCoordinates(context)
    }

    fun buildOsmLocationLink(
        latitude: Double = KOTHAGUDEM_LAT,
        longitude: Double = KOTHAGUDEM_LNG
    ): String {
        val latStr = String.format(Locale.US, "%.4f", latitude)
        val lngStr = String.format(Locale.US, "%.4f", longitude)
        return "https://www.openstreetmap.org/?mlat=$latStr&mlon=$lngStr#map=$KOTHAGUDEM_ZOOM/$latStr/$lngStr"
    }

    fun resolveCurrentMapLink(context: Context, livePoint: GpsPoint? = null): String {
        val (lat, lng) = resolveCurrentCoordinatesWithLive(context, livePoint)
        return buildOsmLocationLink(lat, lng)
    }

    fun currentFormattedTime(): String {
        return SimpleDateFormat("hh:mm a, dd MMM yyyy", Locale.getDefault()).format(Date())
    }

    fun isInBhadradriKothagudem(latitude: Double, longitude: Double): Boolean {
        return latitude in 17.0..18.2 && longitude in 80.0..81.5
    }

    fun buildEmergencyHelpMessage(mapLink: String, timeText: String): String {
        return "Emergency! I need help\nLocation (Bhadradri Kothagudem): $mapLink\nTime: $timeText"
    }

    fun buildWhatsAppVoiceAgentLocationMessage(
        personName: String,
        mapLink: String,
        timeText: String = currentFormattedTime()
    ): String {
        val cleanName = personName.ifBlank { "Sathish" }
        return "🚨 Walk Suraksh AI SOS Update!\n" +
            "$cleanName needs help near Bhadradri Kothagudem.\n" +
            "Status: Family is on the way! Stay on call.\n" +
            "📍 Live Location: $mapLink\n" +
            "🕒 Time: $timeText"
    }

    fun buildSosMessage(mapLink: String, timeText: String = currentFormattedTime()): String {
        return buildEmergencyHelpMessage(mapLink, timeText)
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

    fun openOpenStreetMap(
        context: Context,
        latitude: Double,
        longitude: Double
    ) {
        val osmUri = Uri.parse("https://www.openstreetmap.org/?mlat=$latitude&mlon=$longitude#map=$KOTHAGUDEM_ZOOM/$latitude/$longitude")
        val osmIntent = Intent(Intent.ACTION_VIEW, osmUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(osmIntent) }
    }

    fun openGoogleMaps(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String = "Walk & Suraksha Live Location"
    ) {
        openOpenStreetMap(context, latitude, longitude)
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

    fun normalizePhoneForWhatsApp(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        if (digits.isBlank()) return ""
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    fun launchDirectWhatsApp(
        context: Context,
        message: String,
        phoneNumber: String? = null,
        chooserTitle: String = "Share on WhatsApp"
    ) {
        val encodedText = Uri.encode(message)
        val cleanPhone = phoneNumber?.let(::normalizePhoneForWhatsApp).orEmpty()

        if (cleanPhone.isNotBlank()) {
            val directPhoneUri = Uri.parse("whatsapp://send?phone=$cleanPhone&text=$encodedText")
            for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b", null)) {
                val intent = Intent(Intent.ACTION_VIEW, directPhoneUri).apply {
                    if (pkg != null) setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val started = runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
                if (started) return
            }

            val apiUri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=$encodedText")
            val webIntent = Intent(Intent.ACTION_VIEW, apiUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(webIntent); true }.getOrDefault(false)) return
        }

        val textOnlyUri = Uri.parse("whatsapp://send?text=$encodedText")
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b", null)) {
            val intent = Intent(Intent.ACTION_VIEW, textOnlyUri).apply {
                if (pkg != null) setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) return
        }

        launchSocialShare(
            context = context,
            message = message,
            targetPackage = "com.whatsapp",
            chooserTitle = chooserTitle
        )
    }

    fun launchWhatsAppOrShare(
        context: Context,
        message: String,
        chooserTitle: String,
        phoneNumber: String? = null
    ) {
        launchDirectWhatsApp(
            context = context,
            message = message,
            phoneNumber = phoneNumber,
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
    private var pendingSpeech: Triple<String, Boolean, String?>? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("te", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.ENGLISH)
            }
            tts?.setSpeechRate(1.05f)
            tts?.setPitch(1.1f)
            isInitialized = true
            pendingSpeech?.let { (text, english, romanizedFallback) ->
                pendingSpeech = null
                when {
                    romanizedFallback != null -> speakTeluguSmart(text, romanizedFallback)
                    english -> speakEnglish(text)
                    else -> speak(text)
                }
            }
        }
    }

    fun speak(text: String) {
        if (isInitialized) {
            tts?.setLanguage(Locale("te", "IN")).also { res ->
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.ENGLISH)
                }
            }
            val params = android.os.Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_STREAM, android.media.AudioManager.STREAM_ALARM.toString())
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "safety_tts_id")
        } else {
            pendingSpeech = Triple(text, false, null)
        }
    }

    fun speakTeluguSmart(teluguScript: String, romanizedTelugu: String) {
        if (isInitialized) {
            val res = tts?.setLanguage(Locale("te", "IN"))
            val hasTelugu = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            val textToSpeak = if (hasTelugu) {
                teluguScript
            } else {
                val enIn = tts?.setLanguage(Locale("en", "IN"))
                if (enIn == TextToSpeech.LANG_MISSING_DATA || enIn == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.US)
                }
                romanizedTelugu
            }
            tts?.setSpeechRate(0.95f)
            tts?.setPitch(1.04f)
            val params = android.os.Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_STREAM, android.media.AudioManager.STREAM_MUSIC.toString())
            }
            tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, params, "sarvam_telugu_tts_id")
        } else {
            pendingSpeech = Triple(teluguScript, false, romanizedTelugu)
        }
    }

    fun speakEnglish(text: String) {
        if (isInitialized) {
            val res = tts?.setLanguage(Locale("en", "IN"))
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
            tts?.setSpeechRate(0.98f)
            tts?.setPitch(1.02f)
            val params = android.os.Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_STREAM, android.media.AudioManager.STREAM_MUSIC.toString())
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "voice_agent_tts_id")
        } else {
            pendingSpeech = Triple(text, true, null)
        }
    }

    fun stop() {
        pendingSpeech = null
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        pendingSpeech = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }
}


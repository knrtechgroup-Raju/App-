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
import android.util.Log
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

    @Volatile
    private var cachedLiveCoords: Pair<Double, Double>? = null

    fun isValidIndianCoordinate(lat: Double, lng: Double): Boolean {
        val isUsEmulatorMock = lat in 37.0..38.0 && lng in -123.0..-121.0
        val isIndia = lat in 6.5..37.5 && lng in 68.0..97.5
        return isIndia && !isUsEmulatorMock
    }

    fun updateFreshCoordinates(latitude: Double, longitude: Double) {
        if (isValidIndianCoordinate(latitude, longitude)) {
            cachedLiveCoords = latitude to longitude
        }
    }

    fun isDeviceLocationEnabled(context: Context): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return runCatching {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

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
        val baseCoords = cachedLiveCoords ?: (KOTHAGUDEM_LAT to KOTHAGUDEM_LNG)
        if (!hasLocationPermission(context)) {
            return baseCoords
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return baseCoords

        val providers = buildList {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = try {
                locationManager.getLastKnownLocation(provider)
            } catch (_: Exception) {
                null
            }
            if (loc != null && isValidIndianCoordinate(loc.latitude, loc.longitude)) {
                val currentBest = bestLocation
                if (currentBest == null) {
                    bestLocation = loc
                } else {
                    val timeDeltaMs = loc.time - currentBest.time
                    val isSignificantlyNewer = timeDeltaMs > 120_000L
                    val isSignificantlyOlder = timeDeltaMs < -120_000L
                    val isMoreAccurate = loc.accuracy < currentBest.accuracy
                    if (isSignificantlyNewer || (!isSignificantlyOlder && isMoreAccurate)) {
                        bestLocation = loc
                    }
                }
            }
        }
        if (bestLocation == null) {
            return baseCoords
        }
        val freshPair = bestLocation.latitude to bestLocation.longitude
        cachedLiveCoords = freshPair
        return freshPair
    }

    fun resolveCurrentCoordinatesWithLive(
        context: Context,
        livePoint: GpsPoint? = null
    ): Pair<Double, Double> {
        if (livePoint != null && isValidIndianCoordinate(livePoint.latitude, livePoint.longitude)) {
            cachedLiveCoords = livePoint.latitude to livePoint.longitude
            return livePoint.latitude to livePoint.longitude
        }
        return resolveCurrentCoordinates(context)
    }

    fun buildGoogleMapsLocationLink(
        latitude: Double = KOTHAGUDEM_LAT,
        longitude: Double = KOTHAGUDEM_LNG
    ): String {
        val latStr = String.format(Locale.US, "%.4f", latitude)
        val lngStr = String.format(Locale.US, "%.4f", longitude)
        return "https://maps.google.com/?q=$latStr,$lngStr"
    }

    fun resolveCurrentGoogleMapsLink(context: Context, livePoint: GpsPoint? = null): String {
        val (lat, lng) = resolveCurrentCoordinatesWithLive(context, livePoint)
        return buildGoogleMapsLocationLink(lat, lng)
    }

    fun buildEmergencySosWithGoogleMapsMessage(
        locationSharingOn: Boolean,
        googleMapsLink: String,
        timeText: String = currentFormattedTime()
    ): String {
        return if (locationSharingOn) {
            "🚨 WalkSuraksha Emergency SOS!\nI need urgent help!\n📍 Live Location (Google Maps): $googleMapsLink\n🕒 Time: $timeText"
        } else {
            "🚨 WalkSuraksha Emergency SOS!\nI need urgent help! Please call me back immediately.\n🕒 Time: $timeText"
        }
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

    @Suppress("DEPRECATION")
    fun vibrateEmergencySosPattern(context: Context) {
        runCatching {
            val pattern = longArrayOf(0L, 500L, 250L, 500L, 250L, 600L)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                val vibrator = vm?.defaultVibrator
                vibrator?.vibrate(android.os.VibrationEffect.createWaveform(pattern, 0))
            } else {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator?.vibrate(android.os.VibrationEffect.createWaveform(pattern, 0))
                } else {
                    vibrator?.vibrate(pattern, 0)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    fun cancelEmergencyVibration(context: Context) {
        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                vm?.defaultVibrator?.cancel()
            } else {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                vibrator?.cancel()
            }
        }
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

internal object SpeechTextSanitizer {
    private val TELUGU_CHAR_REGEX = Regex("[\\u0C00-\\u0C7F]")
    private val URL_REGEX = Regex("https?://\\S+")
    private val SECTION_TAG_REGEX = Regex("\\[/?(?:TELUGU|ENGLISH)]", RegexOption.IGNORE_CASE)
    private val ACTION_TAG_REGEX = Regex("\\[ACTION:[A-Z0-9_]+]")
    private val DECIMAL_REGEX = Regex("(\\d+)\\.(\\d+)")
    private val LIST_ITEM_DOT_REGEX = Regex("(^|\\s)(\\d+)\\.(?=\\s|$)")
    private val PERCENT_REGEX = Regex("(\\d)\\s*%")
    private val RUPEE_REGEX = Regex("₹\\s*(\\d+)")
    private val NON_SPEECH_CHARS_REGEX = Regex("[^\\p{L}\\p{M}\\p{N}\\s]")
    private val WHITESPACE_REGEX = Regex("\\s+")
    private val SENTENCE_SPLIT_REGEX = Regex("[.!?।\\n\\r:;—–|]+")
    private val HAS_WORD_CHAR_REGEX = Regex("[\\p{L}\\p{N}]")

    fun containsTelugu(text: String): Boolean = TELUGU_CHAR_REGEX.containsMatchIn(text)

    fun normalizeSpokenTokens(raw: String): String {
        val isTelugu = containsTelugu(raw)
        return raw
            .replace(URL_REGEX, " ")
            .replace(SECTION_TAG_REGEX, " ")
            .replace(ACTION_TAG_REGEX, " ")
            .replace(DECIMAL_REGEX) { match ->
                val pointWord = if (isTelugu) " పాయింట్ " else " point "
                "${match.groupValues[1]}$pointWord${match.groupValues[2]}"
            }
            .replace(LIST_ITEM_DOT_REGEX) { match ->
                "${match.groupValues[1]}${match.groupValues[2]} "
            }
            .replace(PERCENT_REGEX) { m ->
                "${m.groupValues[1]} ${if (isTelugu) "శాతం" else "percent"} "
            }
            .replace(RUPEE_REGEX) { m ->
                "${m.groupValues[1]} ${if (isTelugu) "రూపాయలు" else "rupees"} "
            }
            .replace("&", if (isTelugu) " మరియు " else " and ")
            .replace("’", "'")
            .replace(Regex("\\b([a-zA-Z]+)'m\\b", RegexOption.IGNORE_CASE), "$1 am")
            .replace(Regex("\\b([a-zA-Z]+)'re\\b", RegexOption.IGNORE_CASE), "$1 are")
            .replace(Regex("\\b([a-zA-Z]+)'ll\\b", RegexOption.IGNORE_CASE), "$1 will")
            .replace(Regex("\\b([a-zA-Z]+)'ve\\b", RegexOption.IGNORE_CASE), "$1 have")
            .replace(Regex("\\bcan't\\b", RegexOption.IGNORE_CASE), "cannot")
            .replace(Regex("\\bwon't\\b", RegexOption.IGNORE_CASE), "will not")
            .replace(Regex("\\bdon't\\b", RegexOption.IGNORE_CASE), "do not")
            .replace(Regex("\\bdoesn't\\b", RegexOption.IGNORE_CASE), "does not")
            .replace(Regex("\\bdidn't\\b", RegexOption.IGNORE_CASE), "did not")
            .replace(Regex("\\bisn't\\b", RegexOption.IGNORE_CASE), "is not")
            .replace(Regex("\\baren't\\b", RegexOption.IGNORE_CASE), "are not")
            .replace(Regex("\\bit's\\b", RegexOption.IGNORE_CASE), "it is")
            .replace(Regex("\\bthat's\\b", RegexOption.IGNORE_CASE), "that is")
    }

    fun stripAllSymbolsForTts(raw: String): String {
        return raw
            .replace(NON_SPEECH_CHARS_REGEX, " ")
            .replace(WHITESPACE_REGEX, " ")
            .trim()
    }

    fun sanitizeForSpeech(raw: String): String {
        return stripAllSymbolsForTts(normalizeSpokenTokens(raw))
    }

    fun splitIntoReadableSentences(rawText: String): List<String> {
        val normalized = normalizeSpokenTokens(rawText)
        if (normalized.isBlank()) return emptyList()
        val parts = normalized
            .split(SENTENCE_SPLIT_REGEX)
            .map { stripAllSymbolsForTts(it) }
            .filter { it.isNotBlank() && HAS_WORD_CHAR_REGEX.containsMatchIn(it) }
        if (parts.isEmpty()) {
            return listOfNotNull(
                stripAllSymbolsForTts(normalized)
                    .takeIf { it.isNotBlank() && HAS_WORD_CHAR_REGEX.containsMatchIn(it) }
                    ?.take(1500)
            )
        }

        val merged = mutableListOf<String>()
        var current = StringBuilder()
        for (part in parts) {
            val partIsTelugu = containsTelugu(part)
            val currentIsTelugu = containsTelugu(current.toString())
            if (current.isNotEmpty() && (current.length + part.length > 220 || partIsTelugu != currentIsTelugu)) {
                merged.add(current.toString().trim())
                current = StringBuilder(part)
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(part)
            }
        }
        if (current.isNotEmpty()) {
            merged.add(current.toString().trim())
        }
        return merged.take(24)
    }
}

class SafetyVoiceHelper(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = createTtsInstance()
    private var isInitialized = false
    private var pendingSpeech: Triple<String, Int, String?>? = null // text, mode (0=alarm, 1=english, 2=teluguSmart, 3=conversational), romanized
    private val speechQueue = ArrayDeque<String>()
    private var activeStreamType = AudioManager.STREAM_MUSIC
    private var playbackToken = 0L

    companion object {
        private const val TAG = "SafetyVoiceHelper"
        private const val MODE_ALARM = 0
        private const val MODE_ENGLISH = 1
        private const val MODE_TELUGU_SMART = 2
        private const val MODE_CONVERSATIONAL = 3
        private const val UTTERANCE_CONVERSATIONAL_PREFIX = "gemini_conv_"
    }

    private fun createTtsInstance(): TextToSpeech? {
        return runCatching { TextToSpeech(appContext, this) }
            .onFailure { Log.w(TAG, "Failed to construct TextToSpeech", it) }
            .getOrNull()
    }

    private fun ensureTtsEngine(): TextToSpeech? {
        if (tts == null) {
            isInitialized = false
            tts = createTtsInstance()
        }
        return tts
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    handleUtteranceFinished(utteranceId)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    handleUtteranceFinished(utteranceId)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    handleUtteranceFinished(utteranceId)
                }
            })

            applyBestLocaleVoice(preferTelugu = true)
            tts?.setSpeechRate(0.92f)
            tts?.setPitch(1.0f)
            isInitialized = true

            pendingSpeech?.let { (text, mode, romanizedFallback) ->
                pendingSpeech = null
                when (mode) {
                    MODE_TELUGU_SMART -> if (romanizedFallback != null) speakTeluguSmart(text, romanizedFallback)
                    MODE_ENGLISH -> speakEnglish(text)
                    MODE_CONVERSATIONAL -> speakConversational(text)
                    else -> speak(text)
                }
            }
        } else {
            Log.w(TAG, "TextToSpeech init failed with status=$status")
            isInitialized = false
        }
    }

    private fun handleUtteranceFinished(utteranceId: String?) {
        val prefix = "${UTTERANCE_CONVERSATIONAL_PREFIX}${playbackToken}_"
        if (utteranceId?.startsWith(prefix) == true) {
            val tokenSnapshot = playbackToken
            mainHandler.post {
                if (tokenSnapshot == playbackToken) {
                    speakNextQueuedSentence(tokenSnapshot)
                }
            }
        }
    }

    private fun applyBestLocaleVoice(preferTelugu: Boolean): Boolean {
        val engine = tts ?: return false
        val targetLocale = if (preferTelugu) Locale("te", "IN") else Locale("en", "IN")
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        val matchingVoice = voices
            .filter { voice ->
                val features = runCatching { voice.features }.getOrNull().orEmpty()
                val isNotInstalled = features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) ||
                    features.any { it.equals("notInstalled", ignoreCase = true) }
                if (isNotInstalled) return@filter false
                if (preferTelugu) {
                    voice.locale.language.equals("te", ignoreCase = true)
                } else {
                    voice.locale.language.equals("en", ignoreCase = true) &&
                        voice.locale.country.equals("IN", ignoreCase = true)
                }
            }
            .sortedWith(
                compareByDescending<android.speech.tts.Voice> { voice ->
                    val name = voice.name.lowercase()
                    val isFemale = name.contains("female") || name.contains("woman") || name.contains("wavenet-a") || name.contains("wavenet-c") || name.contains("chirp") || name.contains("natural")
                    if (isFemale) 2 else 1
                }
                    .thenByDescending { it.quality }
                    .thenBy { it.isNetworkConnectionRequired }
                    .thenBy { it.latency }
            )
            .firstOrNull()

        if (matchingVoice != null) {
            val res = runCatching { engine.setVoice(matchingVoice) }.getOrDefault(TextToSpeech.ERROR)
            if (res != TextToSpeech.ERROR) return true
        }

        val langRes = runCatching { engine.setLanguage(targetLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (langRes != TextToSpeech.LANG_MISSING_DATA && langRes != TextToSpeech.LANG_NOT_SUPPORTED) {
            return true
        }
        if (!preferTelugu) {
            runCatching { engine.setLanguage(Locale.US) }
            return true
        }
        val enInRes = runCatching { engine.setLanguage(Locale("en", "IN")) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (enInRes == TextToSpeech.LANG_MISSING_DATA || enInRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            runCatching { engine.setLanguage(Locale.US) }
        }
        return false
    }

    private fun speakWithFallback(
        engine: TextToSpeech,
        text: String,
        queueMode: Int,
        params: android.os.Bundle,
        utteranceId: String,
        preferTelugu: Boolean
    ) {
        val res = runCatching { engine.speak(text, queueMode, params, utteranceId) }
            .getOrDefault(TextToSpeech.ERROR)
        if (res == TextToSpeech.ERROR) {
            Log.w(TAG, "TTS speak returned ERROR; resetting locale and retrying")
            val fallbackLocale = if (preferTelugu) Locale("te", "IN") else Locale.US
            val langRes = runCatching { engine.setLanguage(fallbackLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                runCatching { engine.setLanguage(Locale.US) }
            }
            runCatching { engine.speak(text, queueMode, params, utteranceId) }
        }
    }

    private fun speakNextQueuedSentence(expectedToken: Long) {
        if (expectedToken != playbackToken) return
        val engine = tts ?: return
        val next = speechQueue.removeFirstOrNull() ?: return
        val pureSpokenText = SpeechTextSanitizer.stripAllSymbolsForTts(next)
        if (pureSpokenText.isBlank()) {
            speakNextQueuedSentence(expectedToken)
            return
        }
        val hasTelugu = SpeechTextSanitizer.containsTelugu(pureSpokenText)
        applyBestLocaleVoice(preferTelugu = hasTelugu)
        engine.setSpeechRate(if (hasTelugu) 0.90f else 0.93f)
        engine.setPitch(1.0f)
        val params = android.os.Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_STREAM, activeStreamType.toString())
        }
        val utteranceId = "${UTTERANCE_CONVERSATIONAL_PREFIX}${expectedToken}_${System.nanoTime()}"
        speakWithFallback(engine, pureSpokenText, TextToSpeech.QUEUE_FLUSH, params, utteranceId, hasTelugu)
    }

    fun speakConversational(text: String) {
        val sentences = SpeechTextSanitizer.splitIntoReadableSentences(text)
        if (sentences.isEmpty()) return
        val engine = ensureTtsEngine()
        if (!isInitialized || engine == null) {
            pendingSpeech = Triple(text, MODE_CONVERSATIONAL, null)
            return
        }
        playbackToken++
        val token = playbackToken
        speechQueue.clear()
        activeStreamType = AudioManager.STREAM_MUSIC
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        }
        val params = android.os.Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_STREAM, activeStreamType.toString())
        }

        val firstHasTelugu = SpeechTextSanitizer.containsTelugu(sentences.first())
        val isSingleLanguage = sentences.all { SpeechTextSanitizer.containsTelugu(it) == firstHasTelugu }
        if (isSingleLanguage) {
            // Queue all same-language sentences directly into TextToSpeech without callback round-trips
            applyBestLocaleVoice(preferTelugu = firstHasTelugu)
            engine.setSpeechRate(if (firstHasTelugu) 0.90f else 0.93f)
            engine.setPitch(1.0f)
            sentences.forEachIndexed { index, sentence ->
                val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val utteranceId = "gemini_direct_${token}_$index"
                speakWithFallback(engine, sentence, queueMode, params, utteranceId, firstHasTelugu)
            }
        } else {
            speechQueue.addAll(sentences)
            speakNextQueuedSentence(token)
        }
    }

    fun speak(text: String) {
        val clean = SpeechTextSanitizer.sanitizeForSpeech(text)
        if (clean.isBlank()) return
        val engine = ensureTtsEngine()
        if (isInitialized && engine != null) {
            playbackToken++
            speechQueue.clear()
            val hasTelugu = SpeechTextSanitizer.containsTelugu(clean)
            applyBestLocaleVoice(preferTelugu = hasTelugu)
            engine.setSpeechRate(0.92f)
            engine.setPitch(1.0f)
            val params = android.os.Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM.toString())
            }
            speakWithFallback(engine, clean, TextToSpeech.QUEUE_FLUSH, params, "safety_tts_id", hasTelugu)
        } else {
            pendingSpeech = Triple(clean, MODE_ALARM, null)
        }
    }

    fun speakTeluguSmart(teluguScript: String, romanizedTelugu: String) {
        val engine = ensureTtsEngine()
        if (isInitialized && engine != null) {
            playbackToken++
            speechQueue.clear()
            val hasTelugu = applyBestLocaleVoice(preferTelugu = true)
            val textToSpeak = if (hasTelugu) {
                SpeechTextSanitizer.sanitizeForSpeech(teluguScript)
            } else {
                applyBestLocaleVoice(preferTelugu = false)
                SpeechTextSanitizer.sanitizeForSpeech(romanizedTelugu)
            }
            if (textToSpeak.isBlank()) return
            engine.setSpeechRate(0.90f)
            engine.setPitch(1.0f)
            val params = android.os.Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC.toString())
            }
            speakWithFallback(engine, textToSpeak, TextToSpeech.QUEUE_FLUSH, params, "sarvam_telugu_tts_id", hasTelugu)
        } else {
            pendingSpeech = Triple(teluguScript, MODE_TELUGU_SMART, romanizedTelugu)
        }
    }

    fun speakEnglish(text: String) {
        val clean = SpeechTextSanitizer.sanitizeForSpeech(text)
        if (clean.isBlank()) return
        val engine = ensureTtsEngine()
        if (isInitialized && engine != null) {
            playbackToken++
            speechQueue.clear()
            applyBestLocaleVoice(preferTelugu = false)
            engine.setSpeechRate(0.94f)
            engine.setPitch(1.0f)
            val params = android.os.Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC.toString())
            }
            speakWithFallback(engine, clean, TextToSpeech.QUEUE_FLUSH, params, "voice_agent_tts_id", false)
        } else {
            pendingSpeech = Triple(clean, MODE_ENGLISH, null)
        }
    }

    fun isSpeaking(): Boolean {
        return runCatching { tts?.isSpeaking == true || speechQueue.isNotEmpty() }.getOrDefault(false)
    }

    fun stop() {
        playbackToken++
        pendingSpeech = null
        speechQueue.clear()
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        playbackToken++
        pendingSpeech = null
        speechQueue.clear()
        isInitialized = false
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}


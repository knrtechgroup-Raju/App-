package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class SosBackendAlertResult(
    val succeeded: Boolean,
    val statusDetail: String,
    val audioBase64: String? = null
)

/**
 * Client helper that sends POST /sos-alert to the Walk Suraksh backend (keeping SARVAM_API_KEY
 * strictly on the server) and automatically falls back to Demo Mode Telugu Voice if the backend fails.
 */
class SarvamVoiceProxyClient(
    private val context: Context,
    private val safetyVoiceHelper: SafetyVoiceHelper
) {
    private var mediaPlayer: MediaPlayer? = null

    companion object {
        // Public backend base URL (no API keys in client code). Local emulator host port 8080 by default.
        const val BACKEND_BASE_URL = "http://10.0.2.2:8080"

        const val TELUGU_SCRIPT_MESSAGE =
            "నమస్తే, వాక్ సురక్ష నుండి కాల్ చేస్తున్నాం. సతీష్ గారు కొత్తగూడెం లో ఎమర్జెన్సీ లో ఉన్నారు."

        const val TELUGU_ROMANIZED_MESSAGE =
            "Namaste, Walk Suraksh nunchi call chestunnam. Sathish garu Kothagudem lo emergency lo unnaru."

        const val TELUGU_KEY_TRANSCRIPT =
            "Sathish garu Kothagudem lo emergency lo unnaru"

        const val ENGLISH_TRANSLATION_MESSAGE =
            "Hello, I am Walk Suraksh AI. Sathish needs help near Kothagudem. Are you able to help?"
    }

    suspend fun sendSosAlertToBackend(
        name: String,
        lat: Double,
        lng: Double,
        recipient: String = "Indu"
    ): SosBackendAlertResult = withContext(Dispatchers.IO) {
        if (BACKEND_BASE_URL.isBlank()) {
            return@withContext SosBackendAlertResult(
                succeeded = false,
                statusDetail = "Backend URL not set • Demo Mode Voice"
            )
        }

        runCatching {
            val endpoint = "${BACKEND_BASE_URL.trimEnd('/')}/sos-alert"
            val url = URL(endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 2200
                readTimeout = 3500
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }

            val payload = JSONObject().apply {
                put("name", name.ifBlank { "Sathish" })
                put("lat", lat)
                put("lng", lng)
                put("recipient", recipient)
                put("location", "Bhadradri Kothagudem, Telangana")
            }.toString()

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload)
                writer.flush()
            }

            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext SosBackendAlertResult(
                    succeeded = false,
                    statusDetail = "Backend HTTP $code • Demo Mode Voice"
                )
            }

            val responseText = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            conn.disconnect()

            val json = JSONObject(responseText)
            val audio = json.optString("audioBase64", "").takeIf { it.isNotBlank() }
            SosBackendAlertResult(
                succeeded = true,
                statusDetail = "POST /sos-alert Connected ✓",
                audioBase64 = audio
            )
        }.getOrElse { err ->
            SosBackendAlertResult(
                succeeded = false,
                statusDetail = "Backend unreachable (${err.javaClass.simpleName}) • Demo Mode Voice"
            )
        }
    }

    suspend fun playSarvamAudioOrDemoFallback(
        audioBase64: String?,
        teluguScript: String = TELUGU_SCRIPT_MESSAGE,
        romanizedTelugu: String = TELUGU_ROMANIZED_MESSAGE,
        onSourceResolved: (String) -> Unit = {}
    ) {
        stop()

        if (!audioBase64.isNullOrBlank()) {
            val wavFile = withContext(Dispatchers.IO) {
                runCatching {
                    val wavBytes = Base64.decode(audioBase64, Base64.DEFAULT)
                    val outFile = File(context.cacheDir, "sarvam_sos_telugu.wav")
                    outFile.writeBytes(wavBytes)
                    outFile
                }.getOrNull()
            }
            if (wavFile != null && playAudioFile(wavFile)) {
                onSourceResolved("Sarvam AI Backend Audio (te-IN)")
                return
            }
        }

        onSourceResolved("Demo Mode Telugu Voice (te-IN)")
        safetyVoiceHelper.speakTeluguSmart(
            teluguScript = teluguScript,
            romanizedTelugu = romanizedTelugu
        )
    }

    suspend fun playTeluguSosVoice(
        teluguScript: String = TELUGU_SCRIPT_MESSAGE,
        romanizedTelugu: String = TELUGU_ROMANIZED_MESSAGE,
        onSourceResolved: (String) -> Unit = {}
    ) {
        playSarvamAudioOrDemoFallback(
            audioBase64 = null,
            teluguScript = teluguScript,
            romanizedTelugu = romanizedTelugu,
            onSourceResolved = onSourceResolved
        )
    }

    private fun playAudioFile(file: File): Boolean {
        return runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                prepare()
                start()
            }
            mediaPlayer = player
            true
        }.getOrDefault(false)
    }

    fun isPlayingAudio(): Boolean {
        val playerPlaying = runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)
        return playerPlaying || safetyVoiceHelper.isSpeaking()
    }

    fun stop() {
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null
        safetyVoiceHelper.stop()
    }
}

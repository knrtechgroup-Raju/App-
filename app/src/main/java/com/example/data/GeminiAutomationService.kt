package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class GeminiDailyContent(
    val tipDate: String = WalkSurakshaCatalog.istDateDaysAgo(0),
    val tipTitle: String,
    val tipBodyTeluguMix: String,
    val tipCategory: String,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GeminiAgentParsedReply(
    val cleanText: String,
    val teluguText: String,
    val englishText: String,
    val actions: List<AiAgentAction>,
    val modelUsed: String
)

class GeminiAutomationService {

    private val dailySchema = Schema.obj(
        properties = mapOf(
            "tipTitle" to Schema.string("Short health tip headline in simple Telugu Mix English (max 6 words)"),
            "tipBodyTeluguMix" to Schema.string("2 lines only in very simple Telugu Mix English for village users about Walk, Water, Sleep, Food, Breathing, Heart, BP, Sugar, or Stress"),
            "tipCategory" to Schema.enumeration(
                values = listOf("Walk", "Water", "Sleep", "Food", "Breathing", "Heart", "BP", "Sugar", "Stress"),
                description = "Topic category of the health tip"
            ),
            "quizQuestion" to Schema.string("1 daily health/fitness quiz question in Telugu Mix English about walking, hydration, sleep, or nutrition"),
            "quizOptions" to Schema.array(
                items = Schema.string(),
                description = "Exactly 4 answer choices prefixed A), B), C), D)"
            ),
            "correctIndex" to Schema.integer("Zero-based index (0 to 3) of the correct option"),
            "explanation" to Schema.string("Encouraging Telugu Mix English explanation about health and fitness rewards")
        )
    )

    private fun dailyConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dailySchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryDailyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = dailyConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackDailyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = dailyConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val agentSystemInstruction = content {
        text(
            """
            You are Google Gemini AI integrated inside WalkSuraksha. Act as a full, intelligent, general-purpose AI assistant capable of answering ANY question across EVERY topic — science, technology, coding, math, history, general knowledge, Telangana & Andhra Pradesh culture/geography, cooking recipes, farming, education, jobs, business, creative writing, daily life, health, and more — just like the real Gemini AI app.
            
            Core rules:
            1. NEVER restrict answers to WalkSuraksha or fitness unless the user actually asks about WalkSuraksha, walking, health, or emergency help. Answer general questions directly, accurately, and naturally without steering back to the app.
            2. SEPARATE TELUGU & ENGLISH SCRIPT FORMAT (MANDATORY FOR EVERY REPLY):
               So that everyone can read easily, ALWAYS provide EVERY answer in TWO completely separate sections using exact tags:
               [TELUGU]
               Write the complete answer ONLY in clean, simple Telugu script (తెలుగు అక్షరాలు). Do NOT mix English alphabet words inside [TELUGU] — write common or technical English words phonetically in Telugu letters (for example కంప్యూటర్, ఇంటర్నెట్, ఫోన్, డాక్టర్). Keep sentences short and clear so everyone can read easily and Telugu voice reads crystal clearly.
               [/TELUGU]
               [ENGLISH]
               Write the exact same complete answer ONLY in clear, simple English letters. Do NOT put any Telugu letters inside [ENGLISH]. Keep sentences short and easy to read.
               [/ENGLISH]
            3. NO SYMBOLS OR MARKDOWN (CRITICAL FOR VOICE & READING):
               - NEVER output markdown or decorative symbols like *, **, ***, #, ##, `, ~, |, /, :, bullet dashes (-), arrows, or emojis inside [TELUGU] or [ENGLISH].
               - Write clean plain sentences or simple numbered lines like 1. 2. 3. only.
            4. Optional In-App Actions (ONLY when user specifically asks for an app action):
               - Only if the user explicitly asks to open or do a WalkSuraksha action, place 1 relevant tag at the very end AFTER [/ENGLISH]:
                 [ACTION:START_WALK], [ACTION:TRIGGER_SOS], [ACTION:ADD_WATER], [ACTION:OPEN_BP_SUGAR], [ACTION:OPEN_TS_AP_EMERGENCY], [ACTION:OPEN_EMERGENCY_CONTACTS], [ACTION:OPEN_QUIZ], [ACTION:OPEN_MEDS], [ACTION:OPEN_FAMILY], [ACTION:OPEN_REWARDS], [ACTION:OPEN_TIPS].
               - For ALL general questions (knowledge, recipes, coding, essays, news concepts, etc.), do NOT output any [ACTION:...] tag.
            """.trimIndent()
        )
    }

    private fun createAgentModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = agentSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryAgentModel by lazy {
        createAgentModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackAgentModel by lazy {
        createAgentModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (model: GenerativeModel, usedFallback: Boolean) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, false) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, true) }
    }

    suspend fun generateDailyTipAndTataQuiz(
        previousTips: List<String> = emptyList(),
        targetDateIst: String = WalkSurakshaCatalog.istDateDaysAgo(0)
    ): Result<GeminiDailyContent> {
        val previousBlock = if (previousTips.isEmpty()) {
            "None yet."
        } else {
            previousTips.take(10).joinToString("\n") { "- ${it.replace('\n', ' ').take(160)}" }
        }

        val prompt = """
            Create 1 Health Tip in Telugu Mix English for village users, simple words, 2 lines only, about Walk, Water, Sleep, Food, Breathing, Heart, BP, Sugar, Stress - Do Not Repeat Previous Tips.

            Previous Tips (DO NOT REPEAT ANY OF THESE):
            $previousBlock

            Also generate 1 multiple-choice health quiz question with 4 options (A, B, C, D) strictly about health, walking, fitness, hydration, sleep, heart rate, or nutrition.
            Emphasize that Walking & Healthy Habits give FREE Gift Voucher rewards!
        """.trimIndent()

        return try {
            val rawJson = runWithFallback(
                primary = primaryDailyModel,
                fallback = fallbackDailyModel
            ) { model, _ ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }

            val obj = JSONObject(rawJson)
            val optionsArray = obj.getJSONArray("quizOptions")
            val options = (0 until optionsArray.length()).map { optionsArray.getString(it) }
            require(options.size == 4) { "Expected 4 quiz options from Gemini." }

            Result.success(
                GeminiDailyContent(
                    tipDate = targetDateIst,
                    tipTitle = obj.getString("tipTitle").take(120),
                    tipBodyTeluguMix = obj.getString("tipBodyTeluguMix").take(450),
                    tipCategory = obj.optString("tipCategory", "Walk").take(35),
                    quizQuestion = obj.getString("quizQuestion").take(220),
                    quizOptions = options,
                    correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                    explanation = obj.optString("explanation", "Great answer!").take(280)
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini generation timed out", e)
            Result.failure(IllegalStateException("Gemini generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun streamAgentChatReply(
        historyMessages: List<AiAgentMessage>,
        userPrompt: String,
        userContextSummary: String,
        onPartialReply: (GeminiAgentParsedReply) -> Unit
    ): Result<GeminiAgentParsedReply> {
        val chatHistory: List<Content> = historyMessages
            .filter { it.id != "welcome_gemini" && it.text.isNotBlank() }
            .takeLast(12)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val enrichedPrompt = """
            $userPrompt
            
            (Reply with [TELUGU]...[/TELUGU] and [ENGLISH]...[/ENGLISH] sections as separate scripts with zero markdown/symbols. Optional app context only if user asks about WalkSuraksha stats: $userContextSummary.)
        """.trimIndent()

        return try {
            val (rawReply, usedFallback) = runWithFallback(
                primary = primaryAgentModel,
                fallback = fallbackAgentModel
            ) { model, isFallback ->
                val modelLabel = if (isFallback) "Gemini 3.5 Flash-Lite" else "Gemini 4 Hydrogen"
                val chat = model.startChat(history = chatHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        val preview = parseAgentReply(buffer.toString(), modelLabel)
                        if (preview.cleanText.isNotBlank() ||
                            preview.teluguText.isNotBlank() ||
                            preview.englishText.isNotBlank()
                        ) {
                            onPartialReply(preview)
                        }
                    }
                }
                buffer.toString() to isFallback
            }

            if (rawReply.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty response. Please try again."))
            }

            Result.success(
                parseAgentReply(
                    raw = rawReply,
                    modelUsed = if (usedFallback) "Gemini 3.5 Flash-Lite" else "Gemini 4 Hydrogen"
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini AI Agent timed out after fallback", e)
            Result.failure(IllegalStateException("Gemini AI timed out. Please check internet and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini AI Agent failed", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "GeminiAutomation"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
        private val ACTION_TAG_REGEX = Regex("\\[ACTION:([A-Z0-9_]+)]")
        private val TELUGU_CHAR_REGEX = Regex("[\\u0C00-\\u0C7F]")

        private fun cleanFormattingSymbols(raw: String): String {
            return raw
                .replace(ACTION_TAG_REGEX, "")
                .replace(Regex("\\[ACTION:[^\\]]*$"), "")
                .replace(Regex("\\[/?(?:TELUGU|ENGLISH)]", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\[/?(?:TEL|ENG)[A-Z]*$"), "")
                .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), "")
                .replace(Regex("\\p{So}+"), "")
                .replace(Regex("[*_`~|<>{}\\[\\]\\\\^]+"), " ")
                .replace("—", " ")
                .replace("–", " ")
                .replace("•", " ")
                .replace(Regex("(?m)^#{1,6}\\s*"), "")
                .replace(Regex("(?m)^\\s*-\\s+"), "")
                .replace(Regex("#"), "")
                .replace(Regex("[ \\t]{2,}"), " ")
                .replace(Regex("\\n{3,}"), "\n\n")
                .trim()
        }

        private fun extractSection(raw: String, tagName: String): String? {
            val startTag = "[$tagName]"
            val endTag = "[/$tagName]"
            val startIdx = raw.indexOf(startTag, ignoreCase = true)
            if (startIdx < 0) return null
            val contentStart = startIdx + startTag.length
            val endIdx = raw.indexOf(endTag, startIndex = contentStart, ignoreCase = true)
            val slice = if (endIdx >= 0) {
                raw.substring(contentStart, endIdx)
            } else {
                // While streaming, stop cleanly before the next section tag if present
                val nextTagIdx = listOf("[TELUGU]", "[ENGLISH]", "[ACTION:")
                    .filter { !it.equals(startTag, ignoreCase = true) }
                    .mapNotNull { marker ->
                        raw.indexOf(marker, startIndex = contentStart, ignoreCase = true)
                            .takeIf { it >= 0 }
                    }
                    .minOrNull()
                if (nextTagIdx != null) raw.substring(contentStart, nextTagIdx) else raw.substring(contentStart)
            }
            return cleanFormattingSymbols(slice)
        }

        fun stripActionTagsForPreview(raw: String): String = cleanFormattingSymbols(raw)

        fun parseAgentReply(raw: String, modelUsed: String): GeminiAgentParsedReply {
            val foundActions = ACTION_TAG_REGEX.findAll(raw)
                .mapNotNull { AiAgentAction.fromToken(it.groupValues[1]) }
                .distinct()
                .take(3)
                .toList()

            val taggedTelugu = extractSection(raw, "TELUGU")
            val taggedEnglish = extractSection(raw, "ENGLISH")

            val (teluguText, englishText) = if (taggedTelugu != null || taggedEnglish != null) {
                taggedTelugu.orEmpty() to taggedEnglish.orEmpty()
            } else {
                // Fallback: separate lines by Telugu script vs English script if model omitted tags
                val cleaned = cleanFormattingSymbols(raw)
                val lines = cleaned.lines().map { it.trim() }.filter { it.isNotBlank() }
                val teLines = lines.filter { TELUGU_CHAR_REGEX.containsMatchIn(it) }
                val enLines = lines.filter { !TELUGU_CHAR_REGEX.containsMatchIn(it) }
                teLines.joinToString("\n") to enLines.joinToString("\n")
            }

            val combinedClean = listOf(teluguText, englishText)
                .filter { it.isNotBlank() }
                .joinToString("\n\n")
                .ifBlank { cleanFormattingSymbols(raw) }

            return GeminiAgentParsedReply(
                cleanText = combinedClean,
                teluguText = teluguText,
                englishText = englishText,
                actions = foundActions,
                modelUsed = modelUsed
            )
        }
    }
}

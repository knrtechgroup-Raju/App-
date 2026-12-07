package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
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

    private val dailyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dailySchema
            }
        )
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
            val response = withTimeout(60_000L) {
                dailyModel.generateContent(prompt)
            }
            val rawJson = response.text
                ?: throw IllegalStateException("Gemini returned an empty response.")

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
            Result.failure(IllegalStateException("Gemini generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini generation failed", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "GeminiAutomation"
    }
}

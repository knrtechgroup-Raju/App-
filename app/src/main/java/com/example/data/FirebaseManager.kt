package com.example.data

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class LeadRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val age: Int = 0,
    val mobileNumber: String = "",
    val city: String = "",
    val planId: String = "",
    val planName: String = "",
    val company: String = "TATA AIA Life",
    val source: String = "WalkSuraksha App",
    val date: String = "",
    val rewardCoins: Int = 145,
    val status: String = "New",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfileRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mobileNumber: String = "",
    val birthdayMmDd: String = "",
    val languageCode: String = "mix",
    val notificationsEnabled: Boolean = false,
    val premiumZeroAds: Boolean = false,
    val fcmToken: String = "",
    val bookmarkedHealthTipIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalkUserRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mobile: String = "",
    val steps: Int = 0,
    val coins: Int = 145,
    val heartRateBpm: Int = 0,
    val sleepHours: Double = 7.0,
    val premium: Boolean = false,
    val doubleCoinsEnabled: Boolean = false,
    val lastActiveDate: String = "",
    val fcmToken: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RedeemRequestRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val coins: Int = 0,
    val voucherType: String = "",
    val voucherCode: String = "",
    val status: String = "Pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SosAlertRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val locationMapLink: String = "",
    val timeLabel: String = "",
    val source: String = "",
    val status: String = "Pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyGroupRecord(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val groupCode: String = "",
    val groupName: String = "",
    val memberCount: Int = 0,
    val emergencyContactsSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyMemberRecord(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val groupCode: String = "",
    val name: String = "",
    val phone: String = "",
    val relation: String = "Family",
    val safetyStatus: String = "SAFE",
    val latitude: Double = 17.5525,
    val longitude: Double = 80.6235,
    val lastUpdatedText: String = "Just now",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HealthTipRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "",
    val tipText: String = "",
    val titleTenglish: String = "",
    val bodyTenglish: String = "",
    val category: String = "",
    val quizQuestion: String = "",
    val quizOptions: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalkRouteRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "",
    val mode: String = "WALK",
    val distanceKm: Double = 0.0,
    val durationMinutes: Int = 0,
    val caloriesKcal: Int = 0,
    val steps: Int = 0,
    val coins: Int = 0,
    val routePoints: List<Map<String, Double>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilySosSignalRecord(
    @DocumentId val id: String = "",
    val groupCode: String = "",
    val alertId: String = "",
    val triggeredByUid: String = "",
    val triggeredByName: String = "",
    val triggeredByPhone: String = "",
    val locationMapLink: String = "",
    val timeLabel: String = "",
    val source: String = "",
    val status: String = "EMERGENCY",
    val resolvedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BmiHistoryRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gender: String = "Male",
    val age: Int = 28,
    val heightCm: Double = 172.0,
    val weightKg: Double = 68.0,
    val bmiValue: Double = 23.0,
    val category: String = "Normal",
    val advice: String = "",
    val goalMin: Double = 22.0,
    val goalMax: Double = 24.9,
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilySafeZoneDoc(
    @DocumentId val id: String = "",
    val groupCode: String = "",
    val updatedByUid: String = "",
    val zones: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyZoneAlertRecord(
    @DocumentId val id: String = "",
    val groupCode: String = "",
    val triggeredByUid: String = "",
    val memberName: String = "",
    val zoneName: String = "",
    val eventType: String = "ENTERED",
    val timeLabel: String = "Just now",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmergencyContactsDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val locationSharingEnabled: Boolean = true,
    val contacts: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmartWatchSyncRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val watchId: String = "walkband_pro",
    val watchName: String = "WalkBand Pro",
    val bluetoothVersion: String = "Bluetooth 5.3",
    val connectionStatus: String = "CONNECTED",
    val bluetoothEnabled: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val sleepTrackingEnabled: Boolean = false,
    val steps: Int = 4500,
    val distanceKm: Double = 3.2,
    val heartRateBpm: Int = 78,
    val sleepHours: Double = 7.4,
    val caloriesKcal: Int = 185,
    val lastSyncedLabel: String = "Synced just now",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "Ramesh Kumar",
    val city: String = "Hyderabad",
    val period: String = "WEEKLY",
    val rank: Int = 7,
    val weeklySteps: Int = 35260,
    val coins: Int = 720,
    val rankDelta: Int = 2,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FoodDietRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "",
    val calorieGoal: Int = 2000,
    val totalKcal: Int = 1240,
    val proteinG: Int = 78,
    val carbsG: Int = 145,
    val fatG: Int = 38,
    val fiberG: Int = 18,
    val waterGlasses: Int = 4,
    val dietHealthScore: Int = 82,
    val loggedMealIds: List<String> = emptyList(),
    val customFoods: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KidsGuardSafetyRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val autoProtectionOn: Boolean = true,
    val privacyProtected: Boolean = true,
    val onDeviceAiOnly: Boolean = true,
    val blockedAlertIds: List<String> = emptyList(),
    val reportedAlertIds: List<String> = emptyList(),
    val allowedAlertIds: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FallCrashEventFirestoreDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventType: String = "Fall",
    val outcome: String = "Auto SOS Sent",
    val sensitivity: String = "Medium",
    val latitude: Double = 17.4156,
    val longitude: Double = 78.4347,
    val locationLabel: String = "Banjara Hills, Hyderabad",
    val googleMapsLink: String = "",
    val timeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FallCrashSettingsRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val protectionActive: Boolean = true,
    val fallDetectionEnabled: Boolean = true,
    val crashDetectionEnabled: Boolean = true,
    val sensitivity: String = "Medium",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeEventJoinRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventId: String = "",
    val title: String = "",
    val category: String = "FEATURED",
    val eventDateLabel: String = "",
    val location: String = "",
    val prizeCoins: Int = 0,
    val reminder1HrBefore: Boolean = true,
    val liveTrackReady: Boolean = true,
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MedicationFirestoreRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val medId: String = "",
    val medicineName: String = "",
    val dosage: String = "",
    val quantity: String = "1 Tablet",
    val time: String = "8:00 AM",
    val foodTiming: String = "After Food",
    val frequency: String = "Daily",
    val status: String = "UPCOMING",
    val alarmEnabled: Boolean = true,
    val colorTag: String = "GREEN",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiChatMessageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val messageId: String = "",
    val role: String = "user",
    val messageText: String = "",
    val teluguText: String = "",
    val englishText: String = "",
    val modelLabel: String = "Gemini AI",
    val showStepsCard: Boolean = false,
    val dietSuggestion: String = "",
    val showInsuranceCard: Boolean = false,
    val feedback: Int = 0,
    val timeLabel: String = "Just now",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppRemoteControlConfig(
    val maintenanceMode: Boolean = false,
    val adsEnabled: Boolean = true,
    val sosEnabled: Boolean = true,
    val voiceSosEnabled: Boolean = true,
    val coinMultiplier: Int = 1,
    val showAnnouncementBanner: Boolean = false,
    val announcementTitle: String = "",
    val announcementBody: String = "",
    val minAppVersion: String = "1.0.0",
    val forceUpdate: Boolean = false,
    val updatedByUid: String = "",
    val updatedByEmail: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class FirebaseManager(context: Context) {

    private val appContext = context.applicationContext

    // Always pass R.string.firestore_database_id — NEVER parameterless FirebaseFirestore.getInstance()
    val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        appContext.getString(R.string.firestore_database_id)
    )

    private val auth: FirebaseAuth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to sync data to cloud.")
    }

    fun currentUserUid(): String? = auth.currentUser?.uid
    fun currentUserDisplayName(): String? = auth.currentUser?.displayName
    fun currentUserEmail(): String? = auth.currentUser?.email
    fun isRevInsureCrmAdmin(): Boolean =
        auth.currentUser?.email?.equals("knrtechgroup@gmail.com", ignoreCase = true) == true

    suspend fun submitLead(
        name: String,
        age: Int,
        mobileNumber: String,
        city: String,
        planId: String,
        planName: String,
        rewardCoins: Int
    ): Result<String> {
        val cleanName = name.trim()
        val cleanCity = city.trim()
        val cleanPhone = mobileNumber.trim()
        var docPath = "leads"
        return try {
            val uid = requireUserId()
            require(cleanName.length >= 3) { "Full Name min 3 characters undali" }
            require(age in 18..65) { "Age 18-65 Madhyalo Undali" }
            require(cleanPhone.matches(Regex("^[6-9][0-9]{9}$"))) { "Correct Mobile Number Pettali" }
            require(cleanCity.isNotEmpty()) { "City enter cheyandi" }
            require(planId.length in 2..50) { "Invalid plan ID" }

            val docRef = db.collection("leads").document()
            docPath = docRef.path

            val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.US)
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
            val now = Date()

            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "age" to age,
                "mobileNumber" to cleanPhone,
                "city" to cleanCity,
                "planId" to planId,
                "planName" to planName.take(100),
                "company" to "TATA AIA Life",
                "source" to "WalkSuraksha App",
                "date" to dateFormat.format(now),
                "time" to timeFormat.format(now),
                "rewardCoins" to rewardCoins.coerceIn(0, 1000000),
                "status" to "New",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            // Mirror to CRM collection walk_leads with matching ID
            db.collection("walk_leads").document(docRef.id).set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLeadStatus(leadId: String, newStatus: String): Result<Unit> {
        return try {
            requireUserId()
            val cleanStatus = if (newStatus == "Call Done") "Call Done" else "New"
            db.collection("walk_leads").document(leadId).update("status", cleanStatus).await()
            try {
                db.collection("leads").document(leadId).update("status", cleanStatus).await()
            } catch (_: Exception) {
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "walk_leads/$leadId")
            Result.failure(e)
        }
    }

    suspend fun syncWalkUserActivity(
        name: String,
        mobile: String,
        steps: Int,
        coins: Int,
        heartRateBpm: Int,
        sleepHours: Float,
        premium: Boolean = false,
        fcmToken: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().ifBlank { "Walk Hero" }.take(60)
        val cleanMobile = mobile.filter { it.isDigit() }.take(10)
        val validMobile = if (cleanMobile.length == 10) cleanMobile else ""
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val docRef = db.collection("walk_users").document(uid)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "name" to cleanName,
                    "mobile" to validMobile,
                    "steps" to steps.coerceIn(0, 500000),
                    "coins" to coins.coerceIn(0, 1000000),
                    "heartRateBpm" to heartRateBpm.coerceIn(0, 250),
                    "sleepHours" to sleepHours.toDouble().coerceIn(0.0, 24.0),
                    "premium" to premium,
                    "doubleCoinsEnabled" to premium,
                    "lastActiveDate" to todayStr,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!fcmToken.isNullOrBlank()) {
                    createMap["fcmToken"] = fcmToken.take(512)
                }
                docRef.set(createMap.filterValues { it != null }).await()
            } else {
                val updateMap = mutableMapOf<String, Any?>(
                    "name" to cleanName,
                    "mobile" to validMobile,
                    "steps" to steps.coerceIn(0, 500000),
                    "coins" to coins.coerceIn(0, 1000000),
                    "heartRateBpm" to heartRateBpm.coerceIn(0, 250),
                    "sleepHours" to sleepHours.toDouble().coerceIn(0.0, 24.0),
                    "premium" to premium,
                    "doubleCoinsEnabled" to premium,
                    "lastActiveDate" to todayStr,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!fcmToken.isNullOrBlank()) {
                    updateMap["fcmToken"] = fcmToken.take(512)
                }
                docRef.update(updateMap.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordRedeemRequest(
        userName: String,
        coins: Int,
        voucherType: String,
        voucherCode: String = "",
        status: String = "Pending"
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("redeem_requests").document()
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "userName" to userName.trim().ifBlank { "Walk Hero" }.take(60),
                "coins" to coins.coerceIn(1, 100000),
                "voucherType" to voucherType.trim().take(60),
                "status" to status,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (voucherCode.isNotBlank()) {
                payload["voucherCode"] = voucherCode.take(40)
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "redeem_requests")
            Result.failure(e)
        }
    }

    suspend fun updateRedeemRequestStatus(
        requestId: String,
        approve: Boolean,
        generatedCode: String?
    ): Result<Unit> {
        return try {
            requireUserId()
            val updateMap = mutableMapOf<String, Any>(
                "status" to if (approve) "Done" else "Rejected",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!generatedCode.isNullOrBlank()) {
                updateMap["voucherCode"] = generatedCode.take(40)
            }
            db.collection("redeem_requests").document(requestId).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "redeem_requests/$requestId")
            Result.failure(e)
        }
    }

    suspend fun recordSosAlert(
        userName: String,
        locationMapLink: String,
        timeLabel: String,
        source: String
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("sos_alerts").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.trim().ifBlank { "Walk Hero" }.take(60),
                    "locationMapLink" to locationMapLink.take(240),
                    "timeLabel" to timeLabel.take(60),
                    "source" to source.take(80),
                    "status" to "Pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "sos_alerts")
            Result.failure(e)
        }
    }

    suspend fun updateSosAlertStatus(alertId: String, resolved: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("sos_alerts").document(alertId).update(
                mapOf(
                    "status" to if (resolved) "Resolved" else "Pending",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "sos_alerts/$alertId")
            Result.failure(e)
        }
    }

    suspend fun recordQuizResult(
        questionTitle: String,
        selectedOption: String,
        correct: Boolean,
        coinsAwarded: Int
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("quiz_results").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "questionTitle" to questionTitle.take(200),
                    "selectedOption" to selectedOption.take(120),
                    "correct" to correct,
                    "coinsAwarded" to coinsAwarded.coerceIn(0, 500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "quiz_results")
            Result.failure(e)
        }
    }

    suspend fun saveGeminiTipAndQuiz(content: GeminiDailyContent): Result<String> {
        return try {
            val uid = requireUserId()
            val cleanTip = content.tipBodyTeluguMix.take(500)
            val cleanDate = content.tipDate.ifBlank { WalkSurakshaCatalog.istDateDaysAgo(0) }
            val docRef = db.collection("health_tips").document("tip_${cleanDate}_${System.currentTimeMillis()}")
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "date" to cleanDate,
                    "tipText" to cleanTip,
                    "titleTenglish" to content.tipTitle.take(140),
                    "bodyTenglish" to cleanTip,
                    "category" to content.tipCategory.ifBlank { "Walk" }.take(40),
                    "quizQuestion" to content.quizQuestion.take(240),
                    "quizOptions" to content.quizOptions.take(4),
                    "correctIndex" to content.correctIndex.coerceIn(0, 3),
                    "explanation" to content.explanation.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "health_tips")
            Result.failure(e)
        }
    }

    suspend fun fetchCrmDashboardSnapshot(
        localFallbackUser: WalkUserRecord,
        localEmergencySummary: String
    ): Result<CrmDashboardState> {
        return try {
            val uid = auth.currentUser?.uid
            if (uid.isNullOrBlank()) {
                return Result.success(
                    buildCrmStateFromLists(
                        users = listOf(localFallbackUser),
                        redeems = emptyList(),
                        leads = emptyList(),
                        sosAlerts = emptyList(),
                        familyGroups = emptyList(),
                        tips = emptyList(),
                        quizCount = 0
                    )
                )
            }

            val isAdmin = isRevInsureCrmAdmin()
            val usersSnap = if (isAdmin) {
                db.collection("walk_users").get().await()
            } else {
                db.collection("walk_users").whereEqualTo("userId", uid).get().await()
            }
            val users = usersSnap.toObjects(
                WalkUserRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).ifEmpty { listOf(localFallbackUser) }

            val redeemsSnap = if (isAdmin) {
                db.collection("redeem_requests").get().await()
            } else {
                db.collection("redeem_requests").whereEqualTo("userId", uid).get().await()
            }
            val redeems = redeemsSnap.toObjects(
                RedeemRequestRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val leadsSnap = if (isAdmin) {
                db.collection("walk_leads").get().await()
            } else {
                db.collection("walk_leads").whereEqualTo("userId", uid).get().await()
            }
            val leads = leadsSnap.toObjects(
                LeadRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val sosSnap = if (isAdmin) {
                db.collection("sos_alerts").get().await()
            } else {
                db.collection("sos_alerts").whereEqualTo("userId", uid).get().await()
            }
            val sosAlerts = sosSnap.toObjects(
                SosAlertRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val groupsSnap = if (isAdmin) {
                db.collection("family_groups").get().await()
            } else {
                db.collection("family_groups").whereEqualTo("ownerId", uid).get().await()
            }
            val groups = groupsSnap.toObjects(
                FamilyGroupRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).map { grp ->
                if (grp.emergencyContactsSummary.isBlank() && localEmergencySummary.isNotBlank()) {
                    grp.copy(emergencyContactsSummary = localEmergencySummary)
                } else {
                    grp
                }
            }

            val tips = try {
                db.collection("health_tips").get().await().toObjects(
                    HealthTipRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } catch (_: Exception) {
                emptyList()
            }

            val quizCount = try {
                val qSnap = if (isAdmin) {
                    db.collection("quiz_results").get().await()
                } else {
                    db.collection("quiz_results").whereEqualTo("userId", uid).get().await()
                }
                qSnap.size()
            } catch (_: Exception) {
                0
            }

            Result.success(
                buildCrmStateFromLists(
                    users = users,
                    redeems = redeems,
                    leads = leads,
                    sosAlerts = sosAlerts,
                    familyGroups = groups,
                    tips = tips,
                    quizCount = quizCount
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "walk_crm")
            Result.failure(e)
        }
    }

    private fun buildCrmStateFromLists(
        users: List<WalkUserRecord>,
        redeems: List<RedeemRequestRecord>,
        leads: List<LeadRecord>,
        sosAlerts: List<SosAlertRecord>,
        familyGroups: List<FamilyGroupRecord>,
        tips: List<HealthTipRecord>,
        quizCount: Int
    ): CrmDashboardState {
        val activeToday = users.count { it.steps > 0 }
        val series30Days = (0 until 30).map { dayIndex ->
            if (dayIndex == 29) activeToday
            else ((activeToday * (0.65f + ((dayIndex % 5) * 0.08f))).toInt()).coerceAtLeast(if (users.isNotEmpty()) 1 else 0)
        }
        val refreshed = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        return CrmDashboardState(
            isLoading = false,
            users = users,
            redeemRequests = redeems,
            leads = leads,
            sosAlerts = sosAlerts,
            familyGroups = familyGroups,
            healthTips = tips,
            quizResultsCount = quizCount,
            dailyActive30Days = series30Days,
            lastRefreshedLabel = "Synced $refreshed"
        )
    }

    suspend fun savePremiumMembership(
        name: String,
        mobileNumber: String,
        languageCode: String,
        notificationsEnabled: Boolean,
        steps: Int,
        coins: Int,
        heartRateBpm: Int,
        sleepHours: Float,
        paymentMethod: String,
        paymentMode: String,
        razorpayPaymentId: String,
        planId: String = "monthly",
        amountInr: Int = 199
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().ifBlank { "Walk Hero" }.take(60)
        val cleanPhone = mobileNumber.filter { it.isDigit() }.take(10)
        val validPhone = if (cleanPhone.length == 10) cleanPhone else ""
        val docRef = db.collection("users").document(uid)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "mobileNumber" to validPhone,
                        "languageCode" to languageCode,
                        "notificationsEnabled" to notificationsEnabled,
                        "premiumZeroAds" to true,
                        "premium" to true,
                        "doubleCoinsEnabled" to true,
                        "upgradePlanId" to planId.take(24),
                        "upgradeAmountInr" to amountInr,
                        "lastPaymentMethod" to paymentMethod.take(30),
                        "lastPaymentMode" to paymentMode.take(16),
                        "razorpayPaymentId" to razorpayPaymentId.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "premiumZeroAds" to true,
                        "premium" to true,
                        "doubleCoinsEnabled" to true,
                        "upgradePlanId" to planId.take(24),
                        "upgradeAmountInr" to amountInr,
                        "lastPaymentMethod" to paymentMethod.take(30),
                        "lastPaymentMode" to paymentMode.take(16),
                        "razorpayPaymentId" to razorpayPaymentId.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            syncWalkUserActivity(
                name = cleanName,
                mobile = validPhone,
                steps = steps,
                coins = coins,
                heartRateBpm = heartRateBpm,
                sleepHours = sleepHours,
                premium = true
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncUserProfile(
        name: String,
        mobileNumber: String,
        birthdayMmDd: String,
        languageCode: String,
        notificationsEnabled: Boolean,
        premiumZeroAds: Boolean,
        fcmToken: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = name.trim().take(60)
        val cleanPhone = mobileNumber.filter { it.isDigit() }.take(10)
        if (cleanName.length !in 2..60 || (cleanPhone.isNotEmpty() && !cleanPhone.matches(Regex("^[0-9]{10}$")))) {
            return Result.failure(IllegalArgumentException("Valid name & 10-digit mobile required"))
        }
        val docRef = db.collection("users").document(uid)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "name" to cleanName,
                    "mobileNumber" to cleanPhone,
                    "birthdayMmDd" to birthdayMmDd.take(10),
                    "languageCode" to languageCode,
                    "notificationsEnabled" to notificationsEnabled,
                    "premiumZeroAds" to premiumZeroAds,
                    "premium" to premiumZeroAds,
                    "doubleCoinsEnabled" to premiumZeroAds,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!fcmToken.isNullOrBlank()) {
                    createMap["fcmToken"] = fcmToken.take(512)
                }
                docRef.set(createMap.filterValues { it != null }).await()
            } else {
                val updateMap = mutableMapOf<String, Any?>(
                    "name" to cleanName,
                    "mobileNumber" to cleanPhone,
                    "birthdayMmDd" to birthdayMmDd.take(10),
                    "languageCode" to languageCode,
                    "notificationsEnabled" to notificationsEnabled,
                    "premiumZeroAds" to premiumZeroAds,
                    "premium" to premiumZeroAds,
                    "doubleCoinsEnabled" to premiumZeroAds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!fcmToken.isNullOrBlank()) {
                    updateMap["fcmToken"] = fcmToken.take(512)
                }
                docRef.update(updateMap.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveHealthTipBookmarks(bookmarkedIds: Set<String>): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid)
        val cleanIds = bookmarkedIds
            .map { it.trim().take(80) }
            .filter { it.isNotBlank() }
            .distinct()
            .take(80)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "bookmarkedHealthTipIds" to cleanIds,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(): Flow<UserProfileRecord?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    snapshot.toObject(
                        UserProfileRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    fun observeWalkUser(): Flow<WalkUserRecord?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "walk_users/$uid"
        emitAll(
            db.collection("walk_users")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    snapshot.toObject(
                        WalkUserRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun syncFamilyGroupAndMembers(
        groupCode: String,
        groupName: String,
        members: List<FamilyMemberUi>,
        emergencyContactsSummary: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length !in 4..16) {
            return Result.failure(IllegalArgumentException("Group code must be 4-16 chars"))
        }
        val groupRef = db.collection("familyGroups").document(cleanCode)
        val crmGroupRef = db.collection("family_groups").document(cleanCode)
        return try {
            val capped = members.take(6)
            val contactsNote = emergencyContactsSummary.ifBlank {
                capped.joinToString(", ") { "${it.name} (${it.phone})" }
            }.take(200)

            listOf(groupRef, crmGroupRef).forEach { targetRef ->
                val existingGroup = targetRef.get().await()
                if (!existingGroup.exists()) {
                    targetRef.set(
                        mapOf(
                            "ownerId" to uid,
                            "groupCode" to cleanCode,
                            "groupName" to groupName.trim().ifBlank { "Suraksha Family" }.take(60),
                            "memberCount" to capped.size,
                            "emergencyContactsSummary" to contactsNote,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    targetRef.update(
                        mapOf(
                            "groupName" to groupName.trim().ifBlank { "Suraksha Family" }.take(60),
                            "memberCount" to capped.size,
                            "emergencyContactsSummary" to contactsNote,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            capped.forEach { m ->
                val cleanMemberId = m.id.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "mem_1" }
                val cleanPhone = m.phone.filter { it.isDigit() }.take(10)
                if (m.name.trim().length in 2..60 && cleanPhone.matches(Regex("^[0-9]{10}$"))) {
                    val memberRef = groupRef.collection("members").document(cleanMemberId)
                    val existingMem = memberRef.get().await()
                    if (!existingMem.exists()) {
                        memberRef.set(
                            mapOf(
                                "ownerId" to uid,
                                "groupCode" to cleanCode,
                                "name" to m.name.trim().take(60),
                                "phone" to cleanPhone,
                                "relation" to m.relation.trim().ifBlank { "Family" }.take(30),
                                "safetyStatus" to m.status.name,
                                "latitude" to m.latitude,
                                "longitude" to m.longitude,
                                "lastUpdatedText" to m.lastUpdatedText.ifBlank { "Just now" }.take(60),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        memberRef.update(
                            mapOf(
                                "name" to m.name.trim().take(60),
                                "phone" to cleanPhone,
                                "relation" to m.relation.trim().ifBlank { "Family" }.take(30),
                                "safetyStatus" to m.status.name,
                                "latitude" to m.latitude,
                                "longitude" to m.longitude,
                                "lastUpdatedText" to m.lastUpdatedText.ifBlank { "Just now" }.take(60),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, groupRef.path)
            Result.failure(e)
        }
    }

    fun observeMyLeads(): Flow<List<LeadRecord>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "leads"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeadRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHealthTips(): Flow<List<HealthTipRecord>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "health_tips"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HealthTipRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveBmiHistory(
        gender: String,
        age: Int,
        heightCm: Float,
        weightKg: Float,
        bmiValue: Float,
        category: String,
        advice: String,
        goalMin: Float,
        goalMax: Float,
        dateLabel: String
    ): Result<String> {
        val docRef = db.collection("bmi_history").document()
        val docPath = docRef.path
        return try {
            val uid = requireUserId()
            val cleanGender = if (gender.equals("Female", ignoreCase = true)) "Female" else "Male"
            val cleanAge = age.coerceIn(5, 120)
            val cleanHeight = heightCm.toDouble().coerceIn(50.0, 260.0)
            val cleanWeight = weightKg.toDouble().coerceIn(10.0, 350.0)
            val cleanBmi = bmiValue.toDouble().coerceIn(5.0, 100.0)
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "gender" to cleanGender,
                    "age" to cleanAge,
                    "heightCm" to cleanHeight,
                    "weightKg" to cleanWeight,
                    "bmiValue" to cleanBmi,
                    "category" to category.trim().ifBlank { "Normal" }.take(60),
                    "advice" to advice.trim().take(240),
                    "goalMin" to goalMin.toDouble().coerceIn(12.0, 45.0),
                    "goalMax" to goalMax.toDouble().coerceIn(12.0, 45.0),
                    "dateLabel" to dateLabel.trim().take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeBmiHistory(): Flow<List<BmiHistoryRecord>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "bmi_history"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BmiHistoryRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveFamilySafeZones(
        groupCode: String,
        zones: List<FamilySafeZone>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to sync Safe Zones."))
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length !in 4..16) {
            return Result.failure(IllegalArgumentException("Group code must be 4-16 chars"))
        }
        val docRef = db.collection("family_safe_zones").document(cleanCode)
        return try {
            val serialized = zones.take(10).map { z ->
                mapOf(
                    "id" to z.id.take(40),
                    "name" to z.name.trim().take(40),
                    "radiusMeters" to z.radiusMeters.coerceIn(100, 5000),
                    "active" to z.active,
                    "zoneType" to z.zoneType.take(20),
                    "latitude" to z.latitude,
                    "longitude" to z.longitude
                )
            }
            docRef.set(
                mapOf(
                    "groupCode" to cleanCode,
                    "updatedByUid" to uid,
                    "zones" to serialized,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeFamilySafeZones(groupCode: String): Flow<List<FamilySafeZone>> = flow {
        val uid = auth.currentUser?.uid
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (uid.isNullOrBlank() || cleanCode.length !in 4..16) {
            emit(emptyList())
            return@flow
        }
        val path = "family_safe_zones/$cleanCode"
        emitAll(
            db.collection("family_safe_zones")
                .document(cleanCode)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map emptyList()
                    val doc = snapshot.toObject(
                        FamilySafeZoneDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: return@map emptyList()
                    doc.zones.mapIndexed { idx, map ->
                        FamilySafeZone(
                            id = (map["id"] as? String).orEmpty().ifBlank { "zone_$idx" },
                            name = (map["name"] as? String).orEmpty().ifBlank { "Safe Zone" },
                            radiusMeters = ((map["radiusMeters"] as? Number)?.toInt() ?: 400).coerceIn(100, 5000),
                            active = (map["active"] as? Boolean) ?: true,
                            zoneType = (map["zoneType"] as? String).orEmpty().ifBlank { "HOME" },
                            latitude = (map["latitude"] as? Number)?.toDouble() ?: 17.4401,
                            longitude = (map["longitude"] as? Number)?.toDouble() ?: 78.3489
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveEmergencyContacts(
        contacts: List<EmergencyContact>,
        locationSharingEnabled: Boolean = true
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to sync contacts."))
        val docRef = db.collection("emergency_contacts").document(uid)
        return try {
            val serialized = contacts.take(5).mapIndexed { idx, c ->
                mapOf(
                    "slotIndex" to (idx + 1),
                    "name" to c.name.trim().take(60),
                    "phone" to c.phone.trim().take(20),
                    "relation" to c.relation.trim().take(40),
                    "isPrimary" to c.isPrimary,
                    "avatarKey" to c.avatarKey.trim().take(24)
                )
            }
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "locationSharingEnabled" to locationSharingEnabled,
                    "contacts" to serialized,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeEmergencyContacts(): Flow<Pair<List<EmergencyContact>, Boolean>?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "emergency_contacts/$uid"
        emitAll(
            db.collection("emergency_contacts")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    val doc = snapshot.toObject(
                        EmergencyContactsDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: return@map null
                    val mappedContacts = doc.contacts.mapIndexed { idx, m ->
                        EmergencyContact(
                            slotIndex = ((m["slotIndex"] as? Number)?.toInt() ?: (idx + 1)),
                            name = (m["name"] as? String).orEmpty(),
                            phone = (m["phone"] as? String).orEmpty(),
                            relation = (m["relation"] as? String).orEmpty(),
                            isPrimary = (m["isPrimary"] as? Boolean) ?: false,
                            avatarKey = (m["avatarKey"] as? String).orEmpty()
                        )
                    }
                    mappedContacts to doc.locationSharingEnabled
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveSmartWatchSync(watchState: SmartWatchConnectUiState): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to sync smart watch data."))
        val docRef = db.collection("smart_watch_sync").document(uid)
        return try {
            val cleanWatchId = watchState.selectedWatchId.trim().ifBlank { "walkband_pro" }.take(40)
            val cleanWatchName = watchState.selectedWatchName.trim().ifBlank { "WalkBand Pro" }.take(60)
            val statusStr = when (watchState.connectionStatus) {
                WatchConnectionStatus.CONNECTED -> "CONNECTED"
                WatchConnectionStatus.PAIRING -> "PAIRING"
                WatchConnectionStatus.DISCONNECTED -> "DISCONNECTED"
            }
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "watchId" to cleanWatchId,
                    "watchName" to cleanWatchName,
                    "bluetoothVersion" to watchState.bluetoothVersion.trim().ifBlank { "Bluetooth 5.3" }.take(30),
                    "connectionStatus" to statusStr,
                    "bluetoothEnabled" to watchState.bluetoothEnabled,
                    "autoSyncEnabled" to watchState.autoSyncEnabled,
                    "sleepTrackingEnabled" to watchState.sleepTrackingEnabled,
                    "steps" to watchState.stepsSynced.coerceIn(0, 250000),
                    "distanceKm" to watchState.distanceKmSynced.toDouble().coerceIn(0.0, 500.0),
                    "heartRateBpm" to watchState.heartRateBpm.coerceIn(0, 250),
                    "sleepHours" to watchState.sleepHoursSynced.toDouble().coerceIn(0.0, 24.0),
                    "caloriesKcal" to watchState.caloriesSynced.coerceIn(0, 25000),
                    "lastSyncedLabel" to watchState.lastSyncedLabel.trim().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeSmartWatchSync(): Flow<SmartWatchSyncRecord?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "smart_watch_sync/$uid"
        emitAll(
            db.collection("smart_watch_sync")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    snapshot.toObject(
                        SmartWatchSyncRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveLeaderboardEntry(
        userName: String,
        city: String,
        period: LeaderboardPeriod,
        rank: Int,
        weeklySteps: Int,
        coins: Int,
        rankDelta: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to save leaderboard progress."))
        val docRef = db.collection("leaderboard_entries").document(uid)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.trim().ifBlank { "Ramesh Kumar" }.take(60),
                    "city" to city.trim().ifBlank { "Hyderabad" }.take(60),
                    "period" to period.name,
                    "rank" to rank.coerceIn(1, 100),
                    "weeklySteps" to weeklySteps.coerceIn(0, 5000000),
                    "coins" to coins.coerceIn(0, 200000),
                    "rankDelta" to rankDelta.coerceIn(-99, 99),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeLeaderboardEntry(): Flow<LeaderboardEntryRecord?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "leaderboard_entries/$uid"
        emitAll(
            db.collection("leaderboard_entries")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    snapshot.toObject(
                        LeaderboardEntryRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveFoodDietIntake(
        foodDiet: FoodDietUiState,
        waterGlasses: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to save diet intake."))
        val dateStr = foodDiet.date.takeIf { it.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")) }
            ?: WalkSurakshaCatalog.istDateDaysAgo(0)
        val loggedMealIds = foodDiet.meals.filter { it.isLogged }.map { it.id }.take(10)
        val customFoodsList = foodDiet.customLoggedFoods.take(40).map { item ->
            mapOf(
                "id" to item.id.take(48),
                "foodId" to item.foodId.take(48),
                "name" to item.name.take(80),
                "servingLabel" to item.servingLabel.take(48),
                "slotName" to item.slotName.take(30),
                "kcal" to item.kcal.coerceIn(0, 5000),
                "proteinG" to item.proteinG.coerceIn(0, 500),
                "carbsG" to item.carbsG.coerceIn(0, 1000),
                "fatG" to item.fatG.coerceIn(0, 300),
                "fiberG" to item.fiberG.coerceIn(0, 200),
                "loggedTimeLabel" to item.loggedTimeLabel.take(30)
            )
        }
        val docRef = db.collection("food_diet_logs").document(uid)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "date" to dateStr,
                    "calorieGoal" to foodDiet.calorieGoal.coerceIn(1000, 6000),
                    "totalKcal" to foodDiet.totalKcal.coerceIn(0, 15000),
                    "proteinG" to foodDiet.proteinG.coerceIn(0, 1000),
                    "carbsG" to foodDiet.carbsG.coerceIn(0, 2000),
                    "fatG" to foodDiet.fatG.coerceIn(0, 500),
                    "fiberG" to foodDiet.fiberG.coerceIn(0, 300),
                    "waterGlasses" to waterGlasses.coerceIn(0, 30),
                    "dietHealthScore" to foodDiet.dietHealthScore.coerceIn(0, 100),
                    "loggedMealIds" to loggedMealIds,
                    "customFoods" to customFoodsList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeFoodDietIntake(): Flow<FoodDietRecord?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "food_diet_logs/$uid"
        emitAll(
            db.collection("food_diet_logs")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    snapshot.toObject(
                        FoodDietRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveKidsGuardSafetySignals(
        state: KidsGuardChatCheckUiState
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to save safety signals."))
        val blockedIds = state.alerts.filter { it.actionStatus == SafetyActionStatus.BLOCKED }.map { it.id.take(64) }.take(50)
        val reportedIds = state.alerts.filter { it.actionStatus == SafetyActionStatus.REPORTED }.map { it.id.take(64) }.take(50)
        val allowedIds = state.alerts.filter { it.actionStatus == SafetyActionStatus.ALLOWED }.map { it.id.take(64) }.take(50)
        val docRef = db.collection("kids_guard_alerts").document(uid)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "autoProtectionOn" to state.autoProtectionOn,
                    "privacyProtected" to true,
                    "onDeviceAiOnly" to true,
                    "blockedAlertIds" to blockedIds,
                    "reportedAlertIds" to reportedIds,
                    "allowedAlertIds" to allowedIds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeKidsGuardSafetySignals(): Flow<KidsGuardSafetyRecord?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "kids_guard_alerts/$uid"
        emitAll(
            db.collection("kids_guard_alerts")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    snapshot.toObject(
                        KidsGuardSafetyRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveFallCrashEvent(
        eventType: FallCrashEventType,
        outcome: FallCrashOutcome,
        sensitivity: FallCrashSensitivity,
        latitude: Double,
        longitude: Double,
        locationLabel: String,
        googleMapsLink: String,
        timeLabel: String
    ): Result<String> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to sync fall/crash events."))
        val docRef = db.collection("fall_crash_events").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "eventType" to eventType.firebaseValue,
                    "outcome" to outcome.label,
                    "sensitivity" to sensitivity.label,
                    "latitude" to latitude.coerceIn(-90.0, 90.0),
                    "longitude" to longitude.coerceIn(-180.0, 180.0),
                    "locationLabel" to locationLabel.trim().ifBlank { "Banjara Hills, Hyderabad" }.take(160),
                    "googleMapsLink" to googleMapsLink.trim().ifBlank { "https://maps.google.com/?q=17.4156,78.4347" }.take(240),
                    "timeLabel" to timeLabel.trim().ifBlank { "Just now" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "fall_crash_events")
            Result.failure(e)
        }
    }

    fun observeFallCrashEvents(): Flow<List<FallCrashEventFirestoreDoc>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("fall_crash_events")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        FallCrashEventFirestoreDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }.take(20)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, "fall_crash_events")
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveFallCrashSettings(state: FallCrashDetectionUiState): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to save sensor settings."))
        val docRef = db.collection("fall_crash_settings").document(uid)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "protectionActive" to state.protectionActive,
                    "fallDetectionEnabled" to state.fallDetectionEnabled,
                    "crashDetectionEnabled" to state.crashDetectionEnabled,
                    "sensitivity" to state.sensitivity.label,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeFallCrashSettings(): Flow<FallCrashSettingsRecord?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "fall_crash_settings/$uid"
        emitAll(
            db.collection("fall_crash_settings")
                .document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    snapshot.toObject(
                        FallCrashSettingsRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveChallengeEventJoin(event: ChallengeEventItem): Result<String> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Please sign in with Google to sync joined challenges."))
        val safeEventId = event.id.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(80)
        if (safeEventId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid event ID"))
        }
        val docId = "${uid}_$safeEventId"
        val docRef = db.collection("challenge_event_joins").document(docId)
        val dateSummary = listOf(event.dateMonth, event.dateDay, event.dateWeekday)
            .filter { it.isNotBlank() }
            .joinToString(" ") + " • ${event.timeLabel}"
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "eventId" to safeEventId,
                    "title" to event.title.trim().take(140),
                    "category" to event.category.badgeLabel.take(40),
                    "eventDateLabel" to dateSummary.trim().take(60),
                    "location" to event.location.trim().take(120),
                    "prizeCoins" to event.prizeCoins.coerceIn(0, 50000),
                    "reminder1HrBefore" to true,
                    "liveTrackReady" to true,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeChallengeEventJoins(): Flow<List<ChallengeEventJoinRecord>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("challenge_event_joins")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChallengeEventJoinRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, "challenge_event_joins")
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveMedicationReminder(item: MedicationItem): Result<String> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Saved locally. Sign in with Google to sync medicines across devices."))
        val safeMedId = item.id.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "med_${System.currentTimeMillis()}" }.take(80)
        val docId = "${uid}_$safeMedId"
        val docRef = db.collection("medications").document(docId)
        val cleanFreq = if (item.frequency.equals("Weekly", ignoreCase = true)) "Weekly" else "Daily"
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "medId" to safeMedId,
                    "medicineName" to item.medicineName.trim().ifBlank { "Prescribed Medicine" }.take(100),
                    "dosage" to item.dosage.trim().ifBlank { "As prescribed" }.take(40),
                    "quantity" to item.quantity.trim().ifBlank { "1 Tablet" }.take(40),
                    "time" to item.time.trim().ifBlank { "8:00 AM" }.take(30),
                    "foodTiming" to item.foodTiming.trim().ifBlank { "After Food" }.take(40),
                    "frequency" to cleanFreq,
                    "status" to item.status.name,
                    "alarmEnabled" to item.alarmEnabled,
                    "colorTag" to item.colorTag.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteMedicationReminder(medId: String): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.success(Unit)
        val safeMedId = medId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(80)
        if (safeMedId.isBlank()) return Result.success(Unit)
        val docId = "${uid}_$safeMedId"
        val docRef = db.collection("medications").document(docId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeMedications(): Flow<List<MedicationFirestoreRecord>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("medications")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        MedicationFirestoreRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, "medications")
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveAiChatMessage(message: AiAgentMessage): Result<String> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.success("")
        val safeMsgId = message.id
            .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
            .ifBlank { "msg_${System.currentTimeMillis()}" }
            .take(80)
        val docId = "${uid}_$safeMsgId"
        val docRef = db.collection("ai_chats").document(docId)
        val role = if (message.isUser) "user" else "assistant"
        val cleanText = message.text.trim().ifBlank { "Message" }.take(4000)
        val payload = hashMapOf<String, Any>(
            "userId" to uid,
            "messageId" to safeMsgId,
            "role" to role,
            "messageText" to cleanText,
            "teluguText" to message.teluguText.take(4000),
            "englishText" to message.englishText.take(4000),
            "modelLabel" to message.modelLabel.trim().ifBlank { "Gemini AI" }.take(80),
            "showStepsCard" to message.showStepsProgressCard,
            "dietSuggestion" to message.dietTipText.take(600),
            "showInsuranceCard" to message.showWalkSurakshaCareCard,
            "feedback" to message.feedbackVote.coerceIn(-1, 1),
            "timeLabel" to message.timestampLabel.trim().ifBlank { "Just now" }.take(40),
            "createdAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateAiChatFeedback(messageId: String, feedback: Int): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.success(Unit)
        val safeMsgId = messageId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(80)
        if (safeMsgId.isBlank()) return Result.success(Unit)
        val docId = "${uid}_$safeMsgId"
        val docRef = db.collection("ai_chats").document(docId)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) return Result.success(Unit)
            docRef.update("feedback", feedback.coerceIn(-1, 1)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun clearAiChats(): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.success(Unit)
        return try {
            val snap = db.collection("ai_chats")
                .whereEqualTo("userId", uid)
                .get()
                .await()
            if (!snap.isEmpty) {
                val batch = db.batch()
                snap.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "ai_chats")
            Result.failure(e)
        }
    }

    fun observeAiChats(): Flow<List<AiChatMessageRecord>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("ai_chats")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AiChatMessageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, "ai_chats")
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun sendSafeZoneAlert(
        groupCode: String,
        memberName: String,
        zoneName: String,
        eventType: String,
        timeLabel: String
    ): Result<String> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length !in 4..16) {
            return Result.failure(IllegalArgumentException("Group code must be 4-16 chars"))
        }
        val cleanEvent = if (eventType.equals("LEFT", ignoreCase = true)) "LEFT" else "ENTERED"
        val docRef = db.collection("family_zone_alerts").document()
        return try {
            docRef.set(
                mapOf(
                    "groupCode" to cleanCode,
                    "triggeredByUid" to uid,
                    "memberName" to memberName.trim().take(60),
                    "zoneName" to zoneName.trim().take(60),
                    "eventType" to cleanEvent,
                    "timeLabel" to timeLabel.trim().take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeSafeZoneAlerts(groupCode: String): Flow<List<FamilyZoneAlertRecord>> = flow {
        val uid = auth.currentUser?.uid
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (uid.isNullOrBlank() || cleanCode.length !in 4..16) {
            emit(emptyList())
            return@flow
        }
        val path = "family_zone_alerts"
        emitAll(
            db.collection(path)
                .whereEqualTo("groupCode", cleanCode)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FamilyZoneAlertRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }.take(15)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveWalkRoute(
        summary: GpsWalkSummary,
        creditedCoins: Int
    ): Result<String> {
        val dateStr = summary.date.takeIf { it.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")) }
            ?: WalkSurakshaCatalog.istDateDaysAgo(0)
        val docId = "route_${dateStr}_${System.currentTimeMillis()}"
        var docPath = "walk_routes/$docId"
        return try {
            val uid = requireUserId()
            val rawPoints = if (summary.routePoints.isNotEmpty()) {
                summary.routePoints
            } else {
                val fallback = SafetyLocationHelper.resolveCurrentCoordinates(appContext)
                listOf(GpsPoint(fallback.first, fallback.second))
            }
            val sampledPoints = if (rawPoints.size <= 250) {
                rawPoints
            } else {
                val stride = (rawPoints.size / 250.0).coerceAtLeast(1.0)
                (0 until 249).map { idx -> rawPoints[(idx * stride).toInt().coerceAtMost(rawPoints.lastIndex)] } + rawPoints.last()
            }
            val serializedPoints = sampledPoints.map { pt ->
                mapOf("lat" to pt.latitude, "lng" to pt.longitude)
            }
            val docRef = db.collection("walk_routes").document(docId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "date" to dateStr,
                    "mode" to summary.mode.name,
                    "distanceKm" to summary.distanceKm.toDouble().coerceIn(0.0, 500.0),
                    "durationMinutes" to summary.durationMinutes.coerceIn(0, 1440),
                    "caloriesKcal" to summary.caloriesKcal.coerceIn(0, 20000),
                    "steps" to summary.steps.coerceIn(0, 500000),
                    "coins" to creditedCoins.coerceIn(0, 500),
                    "routePoints" to serializedPoints,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Save summary to walk_history collection as well
            val historyRef = db.collection("walk_history").document("hist_${dateStr}_${System.currentTimeMillis()}")
            runCatching {
                historyRef.set(
                    mapOf(
                        "userId" to uid,
                        "date" to dateStr,
                        "mode" to summary.mode.name,
                        "distanceKm" to summary.distanceKm.toDouble().coerceIn(0.0, 500.0),
                        "durationMinutes" to summary.durationMinutes.coerceIn(0, 1440),
                        "caloriesKcal" to summary.caloriesKcal.coerceIn(0, 25000),
                        "steps" to summary.steps.coerceIn(0, 500000),
                        "coinsEarned" to creditedCoins.coerceIn(0, 1000),
                        "routeId" to docRef.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Increment user's coins in users collection safely
            runCatching {
                val userRef = db.collection("users").document(uid)
                val existingUser = userRef.get().await()
                val safeCoins = creditedCoins.coerceIn(0, 1000).toLong()
                if (existingUser.exists()) {
                    userRef.update(
                        mapOf(
                            "userId" to uid,
                            "coins" to FieldValue.increment(safeCoins),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    userRef.set(
                        mapOf(
                            "userId" to uid,
                            "coins" to safeCoins,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun broadcastFamilySosSignal(
        groupCode: String,
        alertId: String,
        userName: String,
        userPhone: String,
        locationMapLink: String,
        timeLabel: String,
        source: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length !in 4..16) {
            return Result.failure(IllegalArgumentException("Group code must be 4-16 chars"))
        }
        val docRef = db.collection("family_sos_signals").document(cleanCode)
        return try {
            val existing = docRef.get().await()
            val createdAtValue: Any = existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
            val payload = mapOf(
                "groupCode" to cleanCode,
                "alertId" to alertId.take(80),
                "triggeredByUid" to uid,
                "triggeredByName" to userName.trim().ifBlank { "Walk Hero" }.take(60),
                "triggeredByPhone" to userPhone.filter { it.isDigit() }.take(15),
                "locationMapLink" to locationMapLink.take(240),
                "timeLabel" to timeLabel.take(60),
                "source" to source.take(80),
                "status" to "EMERGENCY",
                "resolvedByUid" to "",
                "createdAt" to createdAtValue,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resolveFamilySosSignal(groupCode: String): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length !in 4..16) {
            return Result.failure(IllegalArgumentException("Group code must be 4-16 chars"))
        }
        val docRef = db.collection("family_sos_signals").document(cleanCode)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) return Result.success(Unit)
            docRef.update(
                mapOf(
                    "status" to "SAFE",
                    "resolvedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeFamilySosSignal(groupCode: String): Flow<FamilySosSignalRecord?> = flow {
        val uid = auth.currentUser?.uid
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (uid.isNullOrBlank() || cleanCode.length !in 4..16) {
            emit(null)
            return@flow
        }
        val path = "family_sos_signals/$cleanCode"
        emitAll(
            db.collection("family_sos_signals")
                .document(cleanCode)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            FamilySosSignalRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveParentalControlPolicy(
        groupCode: String,
        parentName: String,
        policy: ParentalPolicyState
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length !in 4..16) {
            return Result.failure(IllegalArgumentException("Group code must be 4-16 chars"))
        }
        val docRef = db.collection("family_parental_controls").document(cleanCode)
        return try {
            val payload = mapOf(
                "groupCode" to cleanCode,
                "updatedByUid" to uid,
                "parentName" to parentName.trim().ifBlank { "Parent" }.take(60),
                "guardEnabled" to policy.guardEnabled,
                "bedtimeLockEnabled" to policy.bedtimeLockEnabled,
                "safeWebFilterEnabled" to policy.safeWebFilterEnabled,
                "youtubeMode" to policy.youtubeMode.name,
                "youtubeLimitMinutes" to policy.youtubeLimitMinutes.coerceIn(0, 600),
                "instagramMode" to policy.instagramMode.name,
                "instagramLimitMinutes" to policy.instagramLimitMinutes.coerceIn(0, 600),
                "whatsappMode" to policy.whatsappMode.name,
                "whatsappLimitMinutes" to policy.whatsappLimitMinutes.coerceIn(0, 600),
                "playstoreMode" to policy.playstoreMode.name,
                "playstoreLimitMinutes" to policy.playstoreLimitMinutes.coerceIn(0, 600),
                "browsersMode" to policy.browsersMode.name,
                "browsersLimitMinutes" to policy.browsersLimitMinutes.coerceIn(0, 600),
                "gamesMode" to policy.gamesMode.name,
                "gamesLimitMinutes" to policy.gamesLimitMinutes.coerceIn(0, 600),
                "blockedSites" to policy.blockedSites.take(30).map { it.take(80) },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeParentalControlPolicy(groupCode: String): Flow<ParentalPolicyRecord?> = flow {
        val uid = auth.currentUser?.uid
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (uid.isNullOrBlank() || cleanCode.length !in 4..16) {
            emit(null)
            return@flow
        }
        val path = "family_parental_controls/$cleanCode"
        emitAll(
            db.collection("family_parental_controls")
                .document(cleanCode)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            ParentalPolicyRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun publishChildScreenMirrorFrame(
        groupCode: String,
        childName: String,
        activeAppLabel: String,
        activePackage: String,
        blockedAlertText: String,
        isMirroring: Boolean,
        frameBase64: String,
        frameWidth: Int,
        frameHeight: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (cleanCode.length !in 4..16) {
            return Result.failure(IllegalArgumentException("Group code must be 4-16 chars"))
        }
        if (frameBase64.length > 350000) {
            return Result.failure(IllegalArgumentException("Frame too large"))
        }
        val docRef = db.collection("family_screen_mirrors").document(cleanCode)
        return try {
            val payload = mapOf(
                "groupCode" to cleanCode,
                "updatedByUid" to uid,
                "childName" to childName.trim().ifBlank { "Child" }.take(60),
                "activeAppLabel" to activeAppLabel.trim().ifBlank { "Standby" }.take(80),
                "activePackage" to activePackage.take(120),
                "blockedAlertText" to blockedAlertText.take(140),
                "isMirroring" to isMirroring,
                "frameBase64" to frameBase64,
                "frameWidth" to frameWidth.coerceIn(0, 1080),
                "frameHeight" to frameHeight.coerceIn(0, 1920),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeChildScreenMirror(groupCode: String): Flow<ChildScreenMirrorRecord?> = flow {
        val uid = auth.currentUser?.uid
        val cleanCode = groupCode.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(16)
        if (uid.isNullOrBlank() || cleanCode.length !in 4..16) {
            emit(null)
            return@flow
        }
        val path = "family_screen_mirrors/$cleanCode"
        emitAll(
            db.collection("family_screen_mirrors")
                .document(cleanCode)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            ChildScreenMirrorRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun saveRemoteControlConfig(config: AppRemoteControlConfig): Result<Unit> {
        val uid = auth.currentUser?.uid
        val email = auth.currentUser?.email.orEmpty()
        if (uid.isNullOrBlank()) {
            return Result.failure(IllegalStateException("Sign in as admin to update Web Control Panel."))
        }
        if (!isRevInsureCrmAdmin()) {
            return Result.failure(SecurityException("Admin access required (knrtechgroup@gmail.com)."))
        }
        val docRef = db.collection("app_remote_control").document("global")
        return try {
            val payload = hashMapOf<String, Any>(
                "maintenanceMode" to config.maintenanceMode,
                "adsEnabled" to config.adsEnabled,
                "sosEnabled" to config.sosEnabled,
                "voiceSosEnabled" to config.voiceSosEnabled,
                "coinMultiplier" to config.coinMultiplier.coerceIn(1, 5),
                "showAnnouncementBanner" to config.showAnnouncementBanner,
                "announcementTitle" to config.announcementTitle.trim().take(120),
                "announcementBody" to config.announcementBody.trim().take(500),
                "minAppVersion" to config.minAppVersion.trim().ifBlank { "1.0.0" }.take(20),
                "forceUpdate" to config.forceUpdate,
                "updatedByUid" to uid,
                "updatedByEmail" to email.take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeRemoteControlConfig(): Flow<AppRemoteControlConfig?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "app_remote_control/global"
        emitAll(
            db.collection("app_remote_control")
                .document("global")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            AppRemoteControlConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    companion object {
        fun attemptAutoSignIn(
            context: Context,
            credentialManager: CredentialManager,
            onAuthSuccess: () -> Unit,
            onUnauthenticated: () -> Unit,
            scope: CoroutineScope
        ) {
            if (Firebase.auth.currentUser != null) {
                onAuthSuccess()
                return
            }
            val clientId = try {
                context.getString(R.string.default_web_client_id)
            } catch (_: Exception) {
                onUnauthenticated()
                return
            }
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            scope.launch {
                try {
                    val cred = credentialManager.getCredential(context, request).credential
                    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                        Firebase.auth.signInWithCredential(
                            GoogleAuthProvider.getCredential(token, null)
                        ).await()
                        onAuthSuccess()
                    } else {
                        onUnauthenticated()
                    }
                } catch (_: Exception) {
                    onUnauthenticated()
                }
            }
        }

        fun onGoogleSignInClicked(
            context: Context,
            credentialManager: CredentialManager,
            onAuthSuccess: () -> Unit,
            onAuthError: (String) -> Unit,
            scope: CoroutineScope,
            onAuthCancelled: () -> Unit = {}
        ) {
            val clientId = try {
                context.getString(R.string.default_web_client_id)
            } catch (_: Exception) {
                onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
                return
            }
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            scope.launch {
                try {
                    val activity = context as? Activity
                        ?: throw IllegalStateException("Activity context required for Google Sign-In")
                    val cred = credentialManager.getCredential(activity, request).credential
                    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                        Firebase.auth.signInWithCredential(
                            GoogleAuthProvider.getCredential(token, null)
                        ).await()
                        onAuthSuccess()
                    } else {
                        onAuthError("Unexpected credential type")
                    }
                } catch (e: GetCredentialCancellationException) {
                    Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
                    onAuthCancelled()
                } catch (e: Exception) {
                    Log.e("Auth", "Google Sign-In failed", e)
                    onAuthError(e.localizedMessage ?: "Sign in failed")
                }
            }
        }

        fun signOut(
            credentialManager: CredentialManager,
            scope: CoroutineScope,
            onSignOutComplete: () -> Unit = {}
        ) {
            scope.launch {
                withContext(NonCancellable) {
                    try {
                        credentialManager.clearCredentialState(ClearCredentialStateRequest())
                    } catch (e: Exception) {
                        Log.w("Auth", "Failed to clear credential state: ${e.message}")
                    } finally {
                        Firebase.auth.signOut()
                        onSignOutComplete()
                    }
                }
            }
        }
    }
}

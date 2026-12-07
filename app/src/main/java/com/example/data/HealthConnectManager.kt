package com.example.data

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

data class SmartWatchSnapshot(
    val sdkStatus: Int = 0,
    val isAvailable: Boolean = false,
    val hasPermissions: Boolean = false,
    val syncedStepsToday: Int = 0,
    val latestHeartRateBpm: Int = 0,
    val lastNightSleepHours: Float = 0f,
    val lastSyncedLabel: String = "Not synced yet",
    val statusDescription: String = "Connect Smart Watch via Health Connect"
)

class HealthConnectManager(private val context: Context) {

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )

    fun checkSdkAvailability(): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return HealthConnectClient.SDK_UNAVAILABLE
        }
        return try {
            HealthConnectClient.getSdkStatus(context)
        } catch (e: Exception) {
            Log.w(TAG, "Health Connect SDK status check failed: ${e.message}")
            HealthConnectClient.SDK_UNAVAILABLE
        }
    }

    suspend fun readSmartWatchSnapshot(): SmartWatchSnapshot {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return SmartWatchSnapshot(
                sdkStatus = HealthConnectClient.SDK_UNAVAILABLE,
                isAvailable = false,
                statusDescription = "Health Connect requires Android 9+ (using phone pedometer)."
            )
        }
        return readSmartWatchSnapshotApi28()
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private suspend fun readSmartWatchSnapshotApi28(): SmartWatchSnapshot {
        val status = checkSdkAvailability()
        if (status != HealthConnectClient.SDK_AVAILABLE) {
            val desc = if (status == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED) {
                "Install/Update Health Connect from Play Store to sync Google Fit & Smart Watch."
            } else {
                "Health Connect not installed on this device yet."
            }
            return SmartWatchSnapshot(
                sdkStatus = status,
                isAvailable = false,
                statusDescription = desc
            )
        }

        return try {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            val hasAll = granted.containsAll(requiredPermissions)
            if (!hasAll) {
                return SmartWatchSnapshot(
                    sdkStatus = status,
                    isAvailable = true,
                    hasPermissions = false,
                    statusDescription = "Tap 'Connect Smart Watch' to allow Steps, Heart Rate & Sleep sync."
                )
            }

            val zone = ZoneId.systemDefault()
            val startOfToday = LocalDate.now(zone).atStartOfDay(zone).toInstant()
            val now = Instant.now()
            val sleepWindowStart = startOfToday.minus(Duration.ofHours(16))

            val stepsAgg = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(startOfToday, now)
                )
            )
            val stepsToday = (stepsAgg[StepsRecord.COUNT_TOTAL] ?: 0L).toInt()

            val hrResponse = client.readRecords(
                ReadRecordsRequest(
                    HeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(sleepWindowStart, now)
                )
            )
            val latestBpm = hrResponse.records
                .flatMap { it.samples }
                .maxByOrNull { it.time }
                ?.beatsPerMinute
                ?.toInt() ?: 0

            val sleepResponse = client.readRecords(
                ReadRecordsRequest(
                    SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(sleepWindowStart, now)
                )
            )
            val sleepMinutes = sleepResponse.records.sumOf {
                Duration.between(it.startTime, it.endTime).toMinutes().coerceAtLeast(0L)
            }
            val sleepHours = (sleepMinutes / 60f)

            val syncedAt = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
            SmartWatchSnapshot(
                sdkStatus = status,
                isAvailable = true,
                hasPermissions = true,
                syncedStepsToday = stepsToday,
                latestHeartRateBpm = latestBpm,
                lastNightSleepHours = sleepHours,
                lastSyncedLabel = "Synced $syncedAt via Health Connect",
                statusDescription = "Google Fit / Smart Watch live sync active!"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error reading Health Connect data", e)
            SmartWatchSnapshot(
                sdkStatus = status,
                isAvailable = true,
                hasPermissions = false,
                statusDescription = e.localizedMessage ?: "Failed to read Health Connect data."
            )
        }
    }

    companion object {
        private const val TAG = "HealthConnectMgr"
    }
}

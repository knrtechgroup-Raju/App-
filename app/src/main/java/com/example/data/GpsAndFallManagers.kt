package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Monitors accelerometer for sudden fall signature (free-fall dip < 0.45g followed by
 * high-impact spike > 2.65g within 900ms) and notifies movement heartbeats for Missing Detection.
 */
class FallDetectorManager(
    context: Context,
    private val onFallDetected: () -> Unit,
    private val onMovementHeartbeat: (Long) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isListening = false
    private var isEnabled = true
    private var freeFallDetectedAtMs = 0L
    private var lastFallTriggerMs = 0L
    private var lastHeartbeatReportMs = 0L

    fun setFallDetectionEnabled(enabled: Boolean) {
        isEnabled = enabled
    }

    fun startListening() {
        val manager = sensorManager ?: return
        val sensor = accelerometer ?: return
        if (isListening) return
        isListening = manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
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
        val now = System.currentTimeMillis()

        // Report periodic movement heartbeat when phone moves meaningfully (Missing Detection guard)
        if (abs(gForce - 1.0f) > 0.16f && now - lastHeartbeatReportMs > 30_000L) {
            lastHeartbeatReportMs = now
            onMovementHeartbeat(now)
        }

        if (!isEnabled) return

        if (gForce < 0.45f) {
            freeFallDetectedAtMs = now
        } else if (gForce > 2.65f && freeFallDetectedAtMs > 0L) {
            val delta = now - freeFallDetectedAtMs
            if (delta in 80L..1000L && now - lastFallTriggerMs > 15_000L) {
                freeFallDetectedAtMs = 0L
                lastFallTriggerMs = now
                onFallDetected()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

/**
 * Tracks real-time foreground GPS coordinates using FusedLocationProviderClient, recording the
 * green polyline route, cumulative distance (KM), speed (KM/hr), calories, and estimated steps.
 */
class LiveGpsTrackerManager(context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)

    private val _session = MutableStateFlow(LiveGpsSessionState())
    val session: StateFlow<LiveGpsSessionState> = _session.asStateFlow()

    private var lastLocation: Location? = null
    private var locationCallback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun startTracking(mode: GpsWalkMode) {
        stopUpdatesOnly()
        val initialCoords = SafetyLocationHelper.resolveCurrentCoordinates(appContext)
        val initialPoint = GpsPoint(initialCoords.first, initialCoords.second)

        lastLocation = null
        _session.value = LiveGpsSessionState(
            isTracking = true,
            isPaused = false,
            mode = mode,
            routePoints = listOf(initialPoint),
            distanceKm = 0f,
            elapsedSeconds = 0,
            speedKmHr = 0f,
            caloriesKcal = 0,
            stepsCount = 0,
            hasGpsFix = SafetyLocationHelper.hasLocationPermission(appContext),
            gpsStatusText = if (SafetyLocationHelper.hasLocationPermission(appContext)) {
                "GPS Live • Blue Dot Tracking Active"
            } else {
                "Location permission needed for live GPS"
            },
            summary = null
        )

        if (!SafetyLocationHelper.hasLocationPermission(appContext)) return

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1000L)
            .setMinUpdateDistanceMeters(2.0f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (loc in result.locations) {
                    handleNewLocation(loc)
                }
            }
        }
        locationCallback = callback
        runCatching {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        }
    }

    fun pauseTracking() {
        _session.update { current ->
            if (!current.isTracking || current.isPaused) return@update current
            current.copy(
                isPaused = true,
                speedKmHr = 0f,
                gpsStatusText = "Paused • Route Line Stopped"
            )
        }
    }

    fun resumeTracking() {
        _session.update { current ->
            if (!current.isTracking || !current.isPaused) return@update current
            current.copy(
                isPaused = false,
                gpsStatusText = "GPS Live • Route Resumed"
            )
        }
    }

    private fun handleNewLocation(loc: Location) {
        val snapshot = _session.value
        if (!snapshot.isTracking || snapshot.isPaused) return
        val prev = lastLocation
        val deltaMeters = if (prev != null) prev.distanceTo(loc) else 0f
        // Ignore noisy tiny drift < 1.5m or unrealistic GPS jumps > 120m per tick
        val acceptedDelta = if (prev == null || deltaMeters in 1.5f..120f) deltaMeters else 0f
        if (prev == null || acceptedDelta > 0f) {
            lastLocation = loc
        }

        _session.update { current ->
            if (!current.isTracking || current.isPaused) return@update current
            val newDistKm = current.distanceKm + (acceptedDelta / 1000f)
            val newPoints = current.routePoints + GpsPoint(loc.latitude, loc.longitude, loc.time)
            val computedSpeed = if (loc.hasSpeed() && loc.speed > 0f) {
                loc.speed * 3.6f
            } else if (current.elapsedSeconds > 0) {
                newDistKm / (current.elapsedSeconds / 3600f)
            } else {
                0f
            }
            val caloriesPerKm = if (current.mode == GpsWalkMode.RUN) 85f else 62f
            val stepsPerKm = if (current.mode == GpsWalkMode.RUN) 1250f else 1380f
            current.copy(
                routePoints = newPoints,
                distanceKm = newDistKm,
                speedKmHr = computedSpeed.coerceIn(0f, 35f),
                caloriesKcal = (newDistKm * caloriesPerKm).roundToInt(),
                stepsCount = (newDistKm * stepsPerKm).roundToInt(),
                hasGpsFix = true,
                gpsStatusText = "GPS Locked (±${loc.accuracy.roundToInt()}m)"
            )
        }
    }

    fun onTimerTickSecond() {
        _session.update { current ->
            if (!current.isTracking || current.isPaused) return@update current
            val nextSec = current.elapsedSeconds + 1
            val derivedSpeed = if (nextSec > 0 && current.distanceKm > 0f) {
                (current.distanceKm / (nextSec / 3600f)).coerceIn(0f, 35f)
            } else {
                current.speedKmHr
            }
            current.copy(elapsedSeconds = nextSec, speedKmHr = derivedSpeed)
        }
    }

    /**
     * Records an outdoor step advance when testing indoors or on an emulator with static GPS
     * so route polyline, distance, speed, calories, and steps respond visibly.
     */
    fun recordSimulatedMovementStep() {
        _session.update { current ->
            if (!current.isTracking || current.isPaused) return@update current
            val last = current.routePoints.lastOrNull() ?: GpsPoint(17.3850, 78.4867)
            val angle = current.routePoints.size * 0.45
            val nextLat = last.latitude + 0.00045 * kotlin.math.cos(angle * 0.3)
            val nextLng = last.longitude + 0.00052 * kotlin.math.sin(angle * 0.45 + 0.8)
            val distResults = FloatArray(1)
            Location.distanceBetween(last.latitude, last.longitude, nextLat, nextLng, distResults)
            val addedKm = distResults[0] / 1000f
            val totalKm = current.distanceKm + addedKm
            val calsPerKm = if (current.mode == GpsWalkMode.RUN) 85f else 62f
            val stepsPerKm = if (current.mode == GpsWalkMode.RUN) 1250f else 1380f
            val speed = if (current.mode == GpsWalkMode.RUN) 8.4f else 5.2f

            current.copy(
                routePoints = current.routePoints + GpsPoint(nextLat, nextLng),
                distanceKm = totalKm,
                speedKmHr = speed,
                caloriesKcal = (totalKm * calsPerKm).roundToInt(),
                stepsCount = (totalKm * stepsPerKm).roundToInt(),
                gpsStatusText = "GPS Live Route Active"
            )
        }
    }

    fun stopAndBuildSummary(): GpsWalkSummary {
        stopUpdatesOnly()
        val current = _session.value
        val mins = (current.elapsedSeconds / 60).coerceAtLeast(1)
        val summary = GpsWalkSummary(
            mode = current.mode,
            distanceKm = current.distanceKm,
            durationMinutes = mins,
            caloriesKcal = current.caloriesKcal,
            steps = current.stepsCount,
            earnedCoins = 10,
            shareBonusClaimed = false,
            routePoints = current.routePoints,
            date = WalkSurakshaCatalog.istDateDaysAgo(0),
            savedToFirebase = false
        )
        _session.update {
            it.copy(
                isTracking = false,
                isPaused = false,
                gpsStatusText = "Session Completed",
                summary = summary
            )
        }
        return summary
    }

    fun markSummarySavedToFirebase(earnedCoins: Int) {
        _session.update { current ->
            val sum = current.summary ?: return@update current
            current.copy(
                summary = sum.copy(
                    earnedCoins = earnedCoins,
                    savedToFirebase = true
                )
            )
        }
    }

    fun markSummaryShared() {
        _session.update { current ->
            val sum = current.summary ?: return@update current
            current.copy(summary = sum.copy(shareBonusClaimed = true))
        }
    }

    fun clearSummary() {
        _session.update { it.copy(summary = null) }
    }

    fun stopUpdatesOnly() {
        locationCallback?.let { cb ->
            runCatching { fusedClient.removeLocationUpdates(cb) }
        }
        locationCallback = null
    }
}

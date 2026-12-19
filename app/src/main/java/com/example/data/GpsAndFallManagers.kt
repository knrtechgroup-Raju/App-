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
import java.util.Locale

/**
 * Monitors Accelerometer + Gyroscope for sudden Fall signatures (free-fall dip + hard impact + tumble)
 * and Crash signatures (extreme vehicle-grade impact spike + rapid rotational spin), adjustable by sensitivity.
 */
class FallDetectorManager(
    context: Context,
    private val onFallDetected: () -> Unit,
    private val onMovementHeartbeat: (Long) -> Unit,
    private val onImpactDetected: (FallCrashEventType) -> Unit = { onFallDetected() }
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var isListening = false
    private var isEnabled = true
    private var isCrashEnabled = true
    private var sensitivity: FallCrashSensitivity = FallCrashSensitivity.MEDIUM

    private var freeFallDetectedAtMs = 0L
    private var lastGyroSpinAtMs = 0L
    private var lastAngularSpeedRad = 0f
    private var lastFallTriggerMs = 0L
    private var lastHeartbeatReportMs = 0L

    fun hasAccelerometerSensor(): Boolean = accelerometer != null
    fun hasGyroscopeSensor(): Boolean = gyroscope != null

    fun setFallDetectionEnabled(enabled: Boolean) {
        isEnabled = enabled
    }

    fun setCrashDetectionEnabled(enabled: Boolean) {
        isCrashEnabled = enabled
    }

    fun setSensitivity(level: FallCrashSensitivity) {
        sensitivity = level
    }

    fun startListening() {
        val manager = sensorManager ?: return
        if (isListening) return
        var registeredAny = false
        accelerometer?.let {
            if (manager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)) {
                registeredAny = true
            }
        }
        gyroscope?.let {
            manager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        isListening = registeredAny
    }

    fun stopListening() {
        if (!isListening) return
        sensorManager?.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val sensorEvent = event ?: return
        val values = sensorEvent.values ?: return
        if (values.size < 3) return
        val now = System.currentTimeMillis()

        when (sensorEvent.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                val wx = values[0]
                val wy = values[1]
                val wz = values[2]
                val angularSpeed = sqrt((wx * wx + wy * wy + wz * wz).toDouble()).toFloat()
                lastAngularSpeedRad = angularSpeed
                if (angularSpeed >= sensitivity.gyroRotationThresholdRad) {
                    lastGyroSpinAtMs = now
                }
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val gX = values[0] / SensorManager.GRAVITY_EARTH
                val gY = values[1] / SensorManager.GRAVITY_EARTH
                val gZ = values[2] / SensorManager.GRAVITY_EARTH
                val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

                // Report periodic movement heartbeat when phone moves meaningfully (Missing Detection guard)
                if (abs(gForce - 1.0f) > 0.16f && now - lastHeartbeatReportMs > 30_000L) {
                    lastHeartbeatReportMs = now
                    onMovementHeartbeat(now)
                }

                if (now - lastFallTriggerMs < 15_000L) return

                // Crash Detection: extreme impact G-force + rotational jolt (or pure severe G-spike)
                val hasRecentGyroJolt = gyroscope == null || (now - lastGyroSpinAtMs) <= 1200L
                if (isCrashEnabled && gForce >= sensitivity.crashImpactThresholdG && hasRecentGyroJolt) {
                    freeFallDetectedAtMs = 0L
                    lastFallTriggerMs = now
                    onImpactDetected(FallCrashEventType.CRASH)
                    return
                }

                // Fall Detection: free-fall dip followed by hard impact spike (+ tumble confirmation if gyro present)
                if (!isEnabled) return
                if (gForce < sensitivity.freeFallThresholdG) {
                    freeFallDetectedAtMs = now
                } else if (gForce > sensitivity.fallImpactThresholdG && freeFallDetectedAtMs > 0L) {
                    val delta = now - freeFallDetectedAtMs
                    val gyroConfirmed = gyroscope == null || (now - lastGyroSpinAtMs) <= 1500L || lastAngularSpeedRad >= 2.2f
                    if (delta in 80L..1200L && gyroConfirmed) {
                        freeFallDetectedAtMs = 0L
                        lastFallTriggerMs = now
                        onImpactDetected(FallCrashEventType.FALL)
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

/**
 * Tracks real-time foreground GPS coordinates using FusedLocationProviderClient + LocationManager backup,
 * recording the route polyline, cumulative distance (KM), speed (KM/hr), calories, and steps.
 */
class LiveGpsTrackerManager(context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val systemLocationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager

    private val _session = MutableStateFlow(LiveGpsSessionState())
    val session: StateFlow<LiveGpsSessionState> = _session.asStateFlow()

    private var lastLocation: Location? = null
    private var locationCallback: LocationCallback? = null
    private var systemLocationListener: android.location.LocationListener? = null
    private var simulatedDistanceKm: Float = 0f
    private var pedometerStepsCreditedInSession: Int = 0

    private val safetyVoiceHelper = SafetyVoiceHelper(appContext)

    @SuppressLint("MissingPermission")
    fun startTracking(mode: GpsWalkMode) {
        stopUpdatesOnly()
        val hasPerm = SafetyLocationHelper.hasLocationPermission(appContext)
        val current = _session.value
        val startFresh = current.routeReachedFinish || current.completedKm >= current.targetDistanceKm
        val startCompletedKm = if (startFresh) 0f else current.completedKm
        val targetKm = current.targetDistanceKm.coerceAtLeast(2.10f)
        val startProgress = (startCompletedKm / targetKm).coerceIn(0f, 1f)
        val initialRoutePoints = HyderabadWalkingRoute.pointsForProgress(startProgress)

        safetyVoiceHelper.speak("Live ${mode.label.lowercase()} started! GPS tracking active.")

        lastLocation = null
        simulatedDistanceKm = 0f
        pedometerStepsCreditedInSession = 0
        val baseSpeed = if (mode == GpsWalkMode.RUN) 9.0f else 5.2f
        val basePace = if (mode == GpsWalkMode.RUN) "5:15" else "7:30"
        _session.value = current.copy(
            isTracking = true,
            isPaused = false,
            mode = mode,
            routePoints = initialRoutePoints,
            distanceKm = targetKm,
            completedKm = startCompletedKm,
            remainingKm = (targetKm - startCompletedKm).coerceAtLeast(0f),
            elapsedSeconds = if (startFresh) 0 else current.elapsedSeconds,
            speedKmHr = baseSpeed,
            caloriesKcal = if (startFresh) 0 else current.caloriesKcal,
            stepsCount = if (startFresh) 0 else current.stepsCount,
            heartRateBpm = if (mode == GpsWalkMode.RUN) 118 else 84,
            accuracyMeters = 3,
            paceLabel = basePace,
            priyaAheadMeters = if (startFresh) 240 else current.priyaAheadMeters.coerceAtLeast(10),
            routeReachedFinish = false,
            isCompletionRewardSaved = false,
            hasGpsFix = hasPerm || true,
            gpsStatusText = if (hasPerm) "GPS Active • Accuracy ±3 m" else "GPS Simulation • Hyderabad",
            summary = null
        )

        if (!hasPerm) return

        // Snap immediately to freshest available GPS fix
        runCatching {
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        handleNewLocation(loc)
                    }
                }
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1500L)
            .setMinUpdateDistanceMeters(1.5f)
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

        // Backup LocationManager listener for devices/emulators without FusedLocation updates
        val sysListener = android.location.LocationListener { loc ->
            handleNewLocation(loc)
        }
        systemLocationListener = sysListener
        runCatching {
            if (systemLocationManager?.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) == true) {
                systemLocationManager.requestLocationUpdates(
                    android.location.LocationManager.GPS_PROVIDER,
                    2000L,
                    1.5f,
                    sysListener,
                    Looper.getMainLooper()
                )
            }
        }
    }

    fun selectMode(mode: GpsWalkMode) {
        _session.update { current ->
            val speed = if (mode == GpsWalkMode.RUN) 9.0f else 5.2f
            val pace = if (mode == GpsWalkMode.RUN) "5:15" else "7:30"
            val bpm = if (mode == GpsWalkMode.RUN) 114 else 82
            val kcalPerKm = if (mode == GpsWalkMode.RUN) 84f else 58f
            val recalcCalories = (current.completedKm * kcalPerKm).roundToInt().coerceAtLeast(0)
            current.copy(
                mode = mode,
                speedKmHr = speed,
                paceLabel = pace,
                heartRateBpm = bpm,
                caloriesKcal = recalcCalories
            )
        }
    }

    fun resetRoutePreview() {
        stopUpdatesOnly()
        _session.value = LiveGpsSessionState(
            isTracking = false,
            isPaused = false,
            mode = _session.value.mode,
            completedKm = 0f,
            remainingKm = 2.10f,
            distanceKm = 2.10f,
            elapsedSeconds = 0,
            speedKmHr = if (_session.value.mode == GpsWalkMode.RUN) 9.0f else 5.2f,
            caloriesKcal = 0,
            stepsCount = 0,
            heartRateBpm = 78,
            priyaAheadMeters = 240,
            routePoints = HyderabadWalkingRoute.pointsForProgress(0f),
            routeReachedFinish = false,
            isCompletionRewardSaved = false,
            summary = null
        )
    }

    fun pauseTracking() {
        _session.update { current ->
            if (!current.isTracking || current.isPaused) return@update current
            current.copy(
                isPaused = true,
                speedKmHr = 0f,
                gpsStatusText = "Paused • GPS Standby"
            )
        }
    }

    fun resumeTracking() {
        _session.update { current ->
            if (!current.isTracking || !current.isPaused) return@update current
            val resumeSpeed = if (current.mode == GpsWalkMode.RUN) 9.0f else 5.2f
            current.copy(
                isPaused = false,
                speedKmHr = resumeSpeed,
                gpsStatusText = "GPS Active • Accuracy ±${current.accuracyMeters} m"
            )
        }
    }

    fun onExternalGeoPosition(latitude: Double, longitude: Double, accuracyMeters: Float = 3f) {
        val isUsMock = latitude in 37.0..38.0 && longitude in -123.0..-121.0
        val latToUse = if (isUsMock) 17.4065 else latitude
        val lngToUse = if (isUsMock) 78.3860 else longitude
        val loc = Location("leaflet_watchPosition").apply {
            this.latitude = latToUse
            this.longitude = lngToUse
            this.accuracy = accuracyMeters
            this.time = System.currentTimeMillis()
        }
        handleNewLocation(loc)
    }

    private fun handleNewLocation(loc: Location) {
        val snapshot = _session.value
        if (!snapshot.isTracking || snapshot.isPaused || snapshot.routeReachedFinish) return
        val prev = lastLocation
        val deltaMeters = if (prev != null) prev.distanceTo(loc) else 0f
        val acceptedDelta = if (prev == null || deltaMeters in 1.5f..150f) deltaMeters else 0f
        if (prev == null || acceptedDelta > 0f) {
            lastLocation = loc
        }

        _session.update { current ->
            if (!current.isTracking || current.isPaused || current.routeReachedFinish) return@update current
            val deltaKm = acceptedDelta / 1000f
            val newCompletedKm = (current.completedKm + deltaKm).coerceAtMost(current.targetDistanceKm)
            val newRemainingKm = (current.targetDistanceKm - newCompletedKm).coerceAtLeast(0f)
            val computedSpeed = if (loc.hasSpeed() && loc.speed > 0f) {
                (loc.speed * 3.6f).coerceIn(1f, 30f)
            } else {
                current.speedKmHr
            }
            val accMeters = loc.accuracy.roundToInt().coerceIn(2, 18)
            val progress = (newCompletedKm / current.targetDistanceKm.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
            current.copy(
                completedKm = newCompletedKm,
                remainingKm = newRemainingKm,
                distanceKm = current.targetDistanceKm,
                routePoints = HyderabadWalkingRoute.pointsForProgress(progress),
                speedKmHr = computedSpeed,
                accuracyMeters = accMeters,
                hasGpsFix = true,
                gpsStatusText = "GPS Active • Accuracy ±${accMeters} m"
            )
        }
    }

    /**
     * Advances the Hyderabad two-color GPS route every 2 seconds while active:
     * Blue completed line moves forward, Red remaining dashed line shrinks.
     * Returns true at the exact tick when the Finish Flag (targetDistanceKm) is reached.
     */
    fun onTwoSecondGpsRouteTick(): Boolean {
        var reachedFinishNow = false
        _session.update { current ->
            if (!current.isTracking || current.isPaused || current.routeReachedFinish) return@update current

            val stepKm = if (current.mode == GpsWalkMode.RUN) 0.095f else 0.055f
            val nextCompleted = (current.completedKm + stepKm).coerceAtMost(current.targetDistanceKm)
            val nextRemaining = (current.targetDistanceKm - nextCompleted).coerceAtLeast(0f)
            val deltaKm = (nextCompleted - current.completedKm).coerceAtLeast(0f)
            val addedSteps = (deltaKm * if (current.mode == GpsWalkMode.RUN) 1240f else 1360f).roundToInt()
            val addedKcal = (deltaKm * if (current.mode == GpsWalkMode.RUN) 84f else 58f).roundToInt().coerceAtLeast(1)
            val progress = (nextCompleted / current.targetDistanceKm.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
            val targetReached = nextCompleted >= current.targetDistanceKm - 0.001f

            val baseSpeed = if (current.mode == GpsWalkMode.RUN) 9.0f else 5.2f
            val wave = kotlin.math.sin(current.elapsedSeconds * 0.35).toFloat()
            val liveSpeed = (baseSpeed + wave * 0.25f).coerceIn(3.5f, 12.5f)
            val paceMinsFloat = (60f / liveSpeed).coerceIn(4.5f, 12.0f)
            val paceM = paceMinsFloat.toInt()
            val paceS = (((paceMinsFloat - paceM) * 60f).roundToInt()).coerceIn(0, 59)
            val formattedPace = String.format(Locale.US, "%d:%02d", paceM, paceS)
            val nextSamples = (current.paceSamples.drop(1) + paceMinsFloat)
            val nextBpm = if (current.mode == GpsWalkMode.RUN) {
                (116 + (wave * 4).roundToInt()).coerceIn(104, 138)
            } else {
                (82 + (wave * 3).roundToInt()).coerceIn(76, 94)
            }
            val nextPriyaMeters = if (targetReached) 0 else ((nextRemaining * 1000f) * 0.135f).roundToInt().coerceIn(15, 240)

            if (targetReached) {
                reachedFinishNow = true
                stopUpdatesOnly()
                val totalMins = (current.elapsedSeconds / 60).coerceAtLeast(1)
                val finalSummary = GpsWalkSummary(
                    mode = current.mode,
                    distanceKm = current.targetDistanceKm,
                    durationMinutes = totalMins,
                    caloriesKcal = current.caloriesKcal + addedKcal,
                    steps = current.stepsCount + addedSteps,
                    earnedCoins = 120,
                    shareBonusClaimed = false,
                    routePoints = HyderabadWalkingRoute.pointsForProgress(1.0f),
                    date = WalkSurakshaCatalog.istDateDaysAgo(0),
                    savedToFirebase = false
                )
                current.copy(
                    isTracking = false,
                    isPaused = false,
                    completedKm = current.targetDistanceKm,
                    remainingKm = 0f,
                    distanceKm = current.targetDistanceKm,
                    routePoints = HyderabadWalkingRoute.pointsForProgress(1.0f),
                    speedKmHr = liveSpeed,
                    stepsCount = current.stepsCount + addedSteps,
                    caloriesKcal = current.caloriesKcal + addedKcal,
                    heartRateBpm = nextBpm,
                    paceLabel = formattedPace,
                    paceSamples = nextSamples,
                    priyaAheadMeters = 0,
                    routeReachedFinish = true,
                    gpsStatusText = "Walk Completed! +120 Coins",
                    summary = finalSummary
                )
            } else {
                current.copy(
                    completedKm = nextCompleted,
                    remainingKm = nextRemaining,
                    distanceKm = current.targetDistanceKm,
                    routePoints = HyderabadWalkingRoute.pointsForProgress(progress),
                    speedKmHr = liveSpeed,
                    stepsCount = current.stepsCount + addedSteps,
                    caloriesKcal = current.caloriesKcal + addedKcal,
                    heartRateBpm = nextBpm,
                    paceLabel = formattedPace,
                    paceSamples = nextSamples,
                    priyaAheadMeters = nextPriyaMeters,
                    gpsStatusText = "GPS Active • Accuracy ±${current.accuracyMeters} m"
                )
            }
        }
        if (reachedFinishNow) {
            safetyVoiceHelper.speak("Walk completed! You reached Necklace Sagar Lake and earned 120 coins.")
        }
        return reachedFinishNow
    }

    /**
     * When hardware pedometer detects real footsteps during an active walk/run session,
     * keep session steps/distance/calories accurate even indoors.
     */
    fun onPedometerStepsDuringSession(deltaSteps: Int) {
        if (deltaSteps <= 0) return
        pedometerStepsCreditedInSession += deltaSteps
        _session.update { current ->
            if (!current.isTracking || current.isPaused || current.routeReachedFinish) return@update current
            val newSteps = current.stepsCount + deltaSteps
            val stepLengthKm = if (current.mode == GpsWalkMode.RUN) 0.00080f else 0.00072f
            val addedDist = deltaSteps * stepLengthKm
            val nextCompleted = (current.completedKm + addedDist).coerceAtMost(current.targetDistanceKm)
            val nextRemaining = (current.targetDistanceKm - nextCompleted).coerceAtLeast(0f)
            val calsPerKm = if (current.mode == GpsWalkMode.RUN) 85f else 62f
            current.copy(
                stepsCount = newSteps,
                completedKm = nextCompleted,
                remainingKm = nextRemaining,
                caloriesKcal = maxOf(current.caloriesKcal, (nextCompleted * calsPerKm).roundToInt())
            )
        }
    }

    fun getPedometerCreditedStepsInSession(): Int = pedometerStepsCreditedInSession

    fun onTimerTickSecond() {
        _session.update { current ->
            if (!current.isTracking || current.isPaused || current.routeReachedFinish) return@update current
            val nextSec = current.elapsedSeconds + 1
            current.copy(
                elapsedSeconds = nextSec
            )
        }
    }

    fun recordSimulatedMovementStep() {
        onTwoSecondGpsRouteTick()
    }

    fun stopAndBuildSummary(): GpsWalkSummary {
        stopUpdatesOnly()
        val current = _session.value
        val mins = (current.elapsedSeconds / 60).coerceAtLeast(1)
        val finished = current.routeReachedFinish || current.completedKm >= current.targetDistanceKm - 0.01f
        val coinsEarned = if (finished) 120 else ((current.completedKm / current.targetDistanceKm) * 120f).roundToInt().coerceIn(15, 120)
        val summary = GpsWalkSummary(
            mode = current.mode,
            distanceKm = current.completedKm,
            durationMinutes = mins,
            caloriesKcal = current.caloriesKcal,
            steps = current.stepsCount,
            earnedCoins = coinsEarned,
            shareBonusClaimed = false,
            routePoints = current.routePoints,
            date = WalkSurakshaCatalog.istDateDaysAgo(0),
            savedToFirebase = false
        )
        simulatedDistanceKm = 0f
        pedometerStepsCreditedInSession = 0
        _session.update {
            it.copy(
                isTracking = false,
                isPaused = false,
                gpsStatusText = if (finished) "Walk Completed! +120 Coins" else "Session Stopped",
                summary = summary
            )
        }
        return summary
    }

    fun markSummarySavedToFirebase(earnedCoins: Int) {
        _session.update { current ->
            val sum = current.summary ?: return@update current
            current.copy(
                isCompletionRewardSaved = true,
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
        systemLocationListener?.let { listener ->
            runCatching { systemLocationManager?.removeUpdates(listener) }
        }
        systemLocationListener = null
    }
}

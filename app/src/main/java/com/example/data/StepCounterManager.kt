package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

import kotlin.math.sqrt

/**
 * Real-time Android Pedometer integration using SensorManager:
 * Supports hardware Step Counter, Step Detector, and Accelerometer Motion Step fallback.
 * Only counts steps when the user is actively tracking a live Walk or Run session via Live GPS Tracker,
 * preventing passive phone movements from incrementing steps.
 */
class StepCounterManager(
    private val context: Context,
    private val isLiveWalkingActive: () -> Boolean,
    private val onStepsDetected: (Int) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepCounterSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val stepDetectorSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    private val accelerometerSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var initialCounterBaseline: Int? = null
    private var lastReportedCumulativeDelta: Int = 0

    // Accelerometer fallback step detection state (filtered walking cadence)
    private var gravityEma: Float = SensorManager.GRAVITY_EARTH
    private var inStepPeak: Boolean = false
    private var lastAccelPeakTimeMs: Long = 0L
    private var lastCountedAccelStepMs: Long = 0L

    private val _pedometerState = MutableStateFlow(
        PedometerState(
            isHardwareAvailable = hasAnyStepCapableSensor(),
            isPermissionGranted = isActivityRecognitionGranted(),
            isLiveListening = false,
            sensorLabel = resolveSensorLabel()
        )
    )
    val pedometerState: StateFlow<PedometerState> = _pedometerState.asStateFlow()

    private fun hasAnyStepCapableSensor(): Boolean =
        stepCounterSensor != null || stepDetectorSensor != null || accelerometerSensor != null

    fun isUsingAccelerometerFallback(): Boolean =
        stepCounterSensor == null && stepDetectorSensor == null && accelerometerSensor != null

    fun isActivityRecognitionGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun refreshAndStartIfPermitted() {
        val granted = isActivityRecognitionGranted()
        val available = hasAnyStepCapableSensor()
        _pedometerState.update {
            it.copy(
                isHardwareAvailable = available,
                isPermissionGranted = granted,
                sensorLabel = resolveSensorLabel()
            )
        }
        if (granted && available) {
            startListening()
        }
    }

    fun startListening() {
        val manager = sensorManager ?: return
        if (!isActivityRecognitionGranted()) return
        if (_pedometerState.value.isLiveListening) return

        val activeSensor = stepCounterSensor ?: stepDetectorSensor ?: accelerometerSensor ?: return
        val samplingDelay = if (activeSensor.type == Sensor.TYPE_ACCELEROMETER) {
            SensorManager.SENSOR_DELAY_GAME
        } else {
            SensorManager.SENSOR_DELAY_UI
        }
        val registered = manager.registerListener(
            this,
            activeSensor,
            samplingDelay
        )
        _pedometerState.update {
            it.copy(
                isLiveListening = registered,
                sensorLabel = if (registered) {
                    when (activeSensor.type) {
                        Sensor.TYPE_STEP_COUNTER -> "Live Pedometer (Active Walk Only)"
                        Sensor.TYPE_STEP_DETECTOR -> "Live Step Detector (Active Walk Only)"
                        else -> "Motion Step Sensor (Active Walk Only)"
                    }
                } else {
                    "GPS Walk & Smartwatch Sync Ready"
                }
            )
        }
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
        initialCounterBaseline = null
        lastReportedCumulativeDelta = 0
        inStepPeak = false
        lastAccelPeakTimeMs = 0L
        _pedometerState.update { it.copy(isLiveListening = false) }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val sensorEvent = event ?: return
        // STRICT REQUIREMENT: Only count steps if the user has started a Live Walk / Run session!
        if (!isLiveWalkingActive()) return

        when (sensorEvent.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val totalSinceBoot = sensorEvent.values.firstOrNull()?.toInt() ?: return
                val baseline = initialCounterBaseline
                if (baseline == null) {
                    initialCounterBaseline = totalSinceBoot
                    lastReportedCumulativeDelta = 0
                    return
                }
                val sessionDelta = (totalSinceBoot - baseline).coerceAtLeast(0)
                val incrementalSteps = sessionDelta - lastReportedCumulativeDelta
                if (incrementalSteps > 0) {
                    lastReportedCumulativeDelta = sessionDelta
                    _pedometerState.update {
                        it.copy(liveStepsDetected = it.liveStepsDetected + incrementalSteps)
                    }
                    onStepsDetected(incrementalSteps)
                }
            }

            Sensor.TYPE_STEP_DETECTOR -> {
                val detected = sensorEvent.values.firstOrNull()?.toInt()?.coerceAtLeast(1) ?: 1
                _pedometerState.update {
                    it.copy(liveStepsDetected = it.liveStepsDetected + detected)
                }
                onStepsDetected(detected)
            }

            Sensor.TYPE_ACCELEROMETER -> {
                if (stepCounterSensor != null || stepDetectorSensor != null) return
                val x = sensorEvent.values.getOrNull(0) ?: return
                val y = sensorEvent.values.getOrNull(1) ?: return
                val z = sensorEvent.values.getOrNull(2) ?: return
                val mag = sqrt(x * x + y * y + z * z)
                gravityEma = 0.9f * gravityEma + 0.1f * mag
                val linearMag = mag - gravityEma
                val now = System.currentTimeMillis()

                if (!inStepPeak && linearMag in 2.2f..16.5f) {
                    inStepPeak = true
                    if (now - lastAccelPeakTimeMs in 300L..1400L && now - lastCountedAccelStepMs >= 320L) {
                        lastCountedAccelStepMs = now
                        _pedometerState.update {
                            it.copy(liveStepsDetected = it.liveStepsDetected + 1)
                        }
                        onStepsDetected(1)
                    }
                    lastAccelPeakTimeMs = now
                } else if (inStepPeak && linearMag < 0.8f) {
                    inStepPeak = false
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun resolveSensorLabel(): String = when {
        stepCounterSensor != null -> "Hardware Step Counter (Active Walk Only)"
        stepDetectorSensor != null -> "Hardware Step Detector (Active Walk Only)"
        accelerometerSensor != null -> "Motion Step Sensor (Active Walk Only)"
        else -> "GPS Walk & Watch Sync Ready"
    }
}

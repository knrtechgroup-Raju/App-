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

/**
 * Real-time Android Pedometer integration using SensorManager:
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

    private var initialCounterBaseline: Int? = null
    private var lastReportedCumulativeDelta: Int = 0

    private val _pedometerState = MutableStateFlow(
        PedometerState(
            isHardwareAvailable = stepCounterSensor != null || stepDetectorSensor != null,
            isPermissionGranted = isActivityRecognitionGranted(),
            isLiveListening = false,
            sensorLabel = resolveSensorLabel()
        )
    )
    val pedometerState: StateFlow<PedometerState> = _pedometerState.asStateFlow()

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
        val available = stepCounterSensor != null || stepDetectorSensor != null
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

        val activeSensor = stepCounterSensor ?: stepDetectorSensor ?: return
        val registered = manager.registerListener(
            this,
            activeSensor,
            SensorManager.SENSOR_DELAY_UI
        )
        _pedometerState.update {
            it.copy(
                isLiveListening = registered,
                sensorLabel = if (registered) {
                    if (activeSensor.type == Sensor.TYPE_STEP_COUNTER) {
                        "Live Pedometer (Active Walk Only)"
                    } else {
                        "Live Step Detector (Active Walk Only)"
                    }
                } else {
                    "Sensor unavailable on this device"
                }
            )
        }
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
        initialCounterBaseline = null
        lastReportedCumulativeDelta = 0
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
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun resolveSensorLabel(): String = when {
        stepCounterSensor != null -> "Hardware Step Counter (Active Walk Only)"
        stepDetectorSensor != null -> "Hardware Step Detector (Active Walk Only)"
        else -> "No step hardware • Use +500 Walk"
    }
}

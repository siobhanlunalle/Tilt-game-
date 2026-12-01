package com.example.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.data.Vec2
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

class TiltSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val hasAccelerometer: Boolean = accelerometer != null

    private val _rawFilteredAccel = MutableStateFlow(Vec2(0f, 0f))
    val rawFilteredAccel: StateFlow<Vec2> = _rawFilteredAccel.asStateFlow()

    private val _shakeEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val shakeEvents: SharedFlow<Unit> = _shakeEvents.asSharedFlow()

    private var filteredX = 0f
    private var filteredY = 0f
    private var hasInitialSample = false
    private var lastShakeTimestampMs = 0L
    private var isListening = false

    fun start() {
        if (isListening || accelerometer == null) return
        sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        isListening = true
    }

    fun stop() {
        if (!isListening) return
        sensorManager?.unregisterListener(this)
        isListening = false
        hasInitialSample = false
    }

    fun computeTiltInput(offsetX: Float, offsetY: Float): Vec2 {
        val raw = _rawFilteredAccel.value
        val dx = -(raw.x - offsetX) / MAX_TILT_MPS2
        val dy = (raw.y - offsetY) / MAX_TILT_MPS2
        return Vec2(
            x = applyDeadzone(dx).coerceIn(-1f, 1f),
            y = applyDeadzone(dy).coerceIn(-1f, 1f),
        )
    }

    private fun applyDeadzone(value: Float): Float {
        return if (kotlin.math.abs(value) < DEADZONE) 0f else value
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val ax = event.values[0]
        val ay = event.values[1]
        val az = event.values[2]

        if (!hasInitialSample) {
            filteredX = ax
            filteredY = ay
            hasInitialSample = true
        } else {
            filteredX += LOW_PASS_ALPHA * (ax - filteredX)
            filteredY += LOW_PASS_ALPHA * (ay - filteredY)
        }
        _rawFilteredAccel.value = Vec2(filteredX, filteredY)

        // Monitor raw acceleration magnitude spike for shake-to-restart
        val magnitude = sqrt(ax * ax + ay * ay + az * az)
        if (magnitude > SHAKE_THRESHOLD_MPS2) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTimestampMs > SHAKE_COOLDOWN_MS) {
                lastShakeTimestampMs = now
                _shakeEvents.tryEmit(Unit)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val LOW_PASS_ALPHA = 0.24f
        private const val MAX_TILT_MPS2 = 5.2f
        private const val DEADZONE = 0.035f
        private const val SHAKE_THRESHOLD_MPS2 = 22.5f
        private const val SHAKE_COOLDOWN_MS = 1600L
    }
}

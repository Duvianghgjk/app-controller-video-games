package com.example.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface

/**
 * Optional low-latency gyroscope aim helper mapped cleanly with DisplayManager rotation.
 */
class GyroAimSensor(
    private val context: Context,
    private val onDelta: (dx: Float, dy: Float) -> Unit
) : SensorEventListener {
    private val sensorManager: SensorManager? =
        context.getSystemService(SensorManager::class.java)
    private val displayManager: DisplayManager? =
        context.getSystemService(DisplayManager::class.java)
    private val gyroSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private var active = false

    val isAvailable: Boolean
        get() = gyroSensor != null

    fun setEnabled(enabled: Boolean) {
        val manager = sensorManager ?: return
        val sensor = gyroSensor ?: return
        if (enabled && !active) {
            active = true
            manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        } else if (!enabled && active) {
            active = false
            manager.unregisterListener(this)
            onDelta(0f, 0f)
        }
    }

    fun release() {
        if (active) {
            active = false
            sensorManager?.unregisterListener(this)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !active) return
        val gx = event.values[0]
        val gy = event.values[1]
        val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        val (yaw, pitch) = when (rotation) {
            Surface.ROTATION_90 -> Pair(-gx, gy)
            Surface.ROTATION_270 -> Pair(gx, -gy)
            Surface.ROTATION_180 -> Pair(gy, gx)
            else -> Pair(-gy, -gx)
        }
        // Normalize rad/s into subtle aim assist offset
        val normX = (yaw / 2.5f).coerceIn(-0.85f, 0.85f)
        val normY = (pitch / 2.5f).coerceIn(-0.85f, 0.85f)
        onDelta(normX, normY)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

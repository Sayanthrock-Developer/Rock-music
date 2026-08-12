package com.rockmusic.app.player

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log

/**
 * SAYANTH ROCK - Premium 2026 Head-Tracking Sensor Simulator.
 * Tracks device rotation/yaw dynamics and maps orientation changes smoothly
 * to simulated spatial audio stereo panning parameters.
 */
class HeadTrackingSensorSimulator(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    var isTrackingActive = false
        private set

    // Current horizontal azimuth (yaw angle in degrees)
    var currentAzimuth: Float = 0f
        private set

    fun startTracking(): Boolean {
        if (rotationSensor == null || sensorManager == null) {
            Log.w("HeadTracking", "Rotation Vector hardware sensor not available on this device.")
            return false
        }
        val registered = sensorManager.registerListener(
            this,
            rotationSensor,
            SensorManager.SENSOR_DELAY_GAME
        )
        isTrackingActive = registered
        return registered
    }

    fun stopTracking() {
        if (isTrackingActive) {
            sensorManager?.unregisterListener(this)
            isTrackingActive = false
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ROTATION_VECTOR) return

        val rotationMatrix = FloatArray(9)
        val orientationValues = FloatArray(3)

        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        SensorManager.getOrientation(rotationMatrix, orientationValues)

        // Map Azimuth/Yaw (radians) to degrees
        val azimuthDegrees = Math.toDegrees(orientationValues[0].toDouble()).toFloat()

        // Smoothly interpolate to prevent jitter during head movement
        currentAzimuth = currentAzimuth + 0.15f * (azimuthDegrees - currentAzimuth)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

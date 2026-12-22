package com.example.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassReading(
    val trueNorthAzimuthDeg: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_UNRELIABLE,
    val isSensorAvailable: Boolean = true
)

class QiblaCompassSensorManager(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    fun hasCompassHardware(): Boolean =
        rotationSensor != null || (accelerometer != null && magnetometer != null)

    fun observeAzimuth(latitude: Double, longitude: Double): Flow<CompassReading> = callbackFlow {
        if (!hasCompassHardware()) {
            trySend(CompassReading(trueNorthAzimuthDeg = 0f, accuracy = 0, isSensorAvailable = false))
            awaitClose { }
            return@callbackFlow
        }

        val geomagneticDeclination = try {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } catch (_: Exception) {
            0f
        }

        var smoothSin = 0.0
        var smoothCos = 1.0
        var initialized = false
        val alpha = 0.18 // Smooth exponential filter for jitter-free compass needle

        val accelData = FloatArray(3)
        val magnetData = FloatArray(3)
        var hasAccel = false
        var hasMagnet = false
        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

        fun emitSmoothed(rawMagneticDeg: Float, accuracy: Int) {
            val trueDeg = (rawMagneticDeg + geomagneticDeclination + 360f) % 360f
            val rad = Math.toRadians(trueDeg.toDouble())
            if (!initialized) {
                smoothSin = sin(rad)
                smoothCos = cos(rad)
                initialized = true
            } else {
                smoothSin = smoothSin * (1.0 - alpha) + sin(rad) * alpha
                smoothCos = smoothCos * (1.0 - alpha) + cos(rad) * alpha
            }
            val filteredDeg = ((Math.toDegrees(atan2(smoothSin, smoothCos)) + 360.0) % 360.0).toFloat()
            trySend(
                CompassReading(
                    trueNorthAzimuthDeg = filteredDeg,
                    accuracy = accuracy,
                    isSensorAvailable = true
                )
            )
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)
                        val azimuthDeg = ((Math.toDegrees(orientationAngles[0].toDouble()) + 360.0) % 360.0).toFloat()
                        emitSmoothed(azimuthDeg, currentAccuracy)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, accelData, 0, 3)
                        hasAccel = true
                        if (hasMagnet && SensorManager.getRotationMatrix(rotationMatrix, null, accelData, magnetData)) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val azimuthDeg = ((Math.toDegrees(orientationAngles[0].toDouble()) + 360.0) % 360.0).toFloat()
                            emitSmoothed(azimuthDeg, currentAccuracy)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, magnetData, 0, 3)
                        hasMagnet = true
                        if (hasAccel && SensorManager.getRotationMatrix(rotationMatrix, null, accelData, magnetData)) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val azimuthDeg = ((Math.toDegrees(orientationAngles[0].toDouble()) + 360.0) % 360.0).toFloat()
                            emitSmoothed(azimuthDeg, currentAccuracy)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    currentAccuracy = accuracy
                }
            }
        }

        if (rotationSensor != null) {
            sensorManager?.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelerometer?.let { sensorManager?.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magnetometer?.let { sensorManager?.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        awaitClose {
            sensorManager?.unregisterListener(listener)
        }
    }
}

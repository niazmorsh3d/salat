package com.example.domain.astronomy

import com.example.domain.model.QiblaInfo
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Computes true great-circle bearing and Haversine distance from any coordinate to the Kaaba in Makkah.
 */
object QiblaCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0088

    fun calculate(latitude: Double, longitude: Double): QiblaInfo {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - longitude)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val bearingRad = atan2(y, x)
        val bearingDeg = ((Math.toDegrees(bearingRad) % 360.0) + 360.0) % 360.0

        val dLat = phi2 - phi1
        val a = sin(dLat / 2.0).pow(2) + cos(phi1) * cos(phi2) * sin(deltaLambda / 2.0).pow(2)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        val distanceKm = EARTH_RADIUS_KM * c

        return QiblaInfo(
            bearingDegrees = bearingDeg,
            distanceKm = distanceKm
        )
    }

    /**
     * Shortest signed angular delta in [-180, 180] from currentHeading to targetBearing.
     */
    fun shortestAngleDelta(currentHeadingDeg: Double, targetBearingDeg: Double): Double {
        var delta = (targetBearingDeg - currentHeadingDeg) % 360.0
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        return delta
    }
}

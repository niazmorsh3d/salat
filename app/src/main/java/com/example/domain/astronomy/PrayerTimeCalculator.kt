package com.example.domain.astronomy

import com.example.domain.model.CalculationMethod
import com.example.domain.model.DailyPrayerSchedule
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.JuristicMethod
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure offline astronomical prayer time calculator based on Jean Meeus solar algorithms
 * and standard Islamic jurisprudence parameters (Karachi, MWL, ISNA, Umm Al-Qura, Egypt).
 */
object PrayerTimeCalculator {

    private data class SolarPosition(
        val declinationDeg: Double,
        val equationOfTimeHours: Double
    )

    fun calculateForDate(
        year: Int,
        month: Int, // 1-12
        day: Int,   // 1-31
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone,
        method: CalculationMethod,
        juristicMethod: JuristicMethod,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED
    ): DailyPrayerSchedule {
        val midnightCal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStartMillis = midnightCal.timeInMillis
        val tzOffsetHours = timeZone.getOffset(dayStartMillis) / 3_600_000.0
        val baseJd = julianDay(year, month, day) - longitude / 360.0

        // Initial pass (fractional day estimates)
        var fajrHour = 5.0
        var sunriseHour = 6.0
        var dhuhrHour = 12.0
        var asrHour = 15.5
        var sunsetHour = 18.0
        var ishaHour = 19.5

        // Two-pass iterative refinement for sub-minute solar precision
        repeat(2) {
            fajrHour = computeSunAngleTime(
                baseJd + fajrHour / 24.0,
                latitude,
                longitude,
                tzOffsetHours,
                -method.fajrAngle,
                isMorning = true
            ) ?: Double.NaN

            sunriseHour = computeSunAngleTime(
                baseJd + sunriseHour / 24.0,
                latitude,
                longitude,
                tzOffsetHours,
                -0.8333,
                isMorning = true
            ) ?: 6.0

            dhuhrHour = computeMidday(
                baseJd + dhuhrHour / 24.0,
                longitude,
                tzOffsetHours
            )

            asrHour = computeAsrTime(
                baseJd + asrHour / 24.0,
                latitude,
                longitude,
                tzOffsetHours,
                juristicMethod.shadowFactor
            )

            sunsetHour = computeSunAngleTime(
                baseJd + sunsetHour / 24.0,
                latitude,
                longitude,
                tzOffsetHours,
                -0.8333,
                isMorning = false
            ) ?: 18.0

            ishaHour = if (method.ishaMinutesAfterMaghrib != null) {
                sunsetHour + method.ishaMinutesAfterMaghrib / 60.0
            } else {
                computeSunAngleTime(
                    baseJd + ishaHour / 24.0,
                    latitude,
                    longitude,
                    tzOffsetHours,
                    -method.ishaAngle,
                    isMorning = false
                ) ?: Double.NaN
            }
        }

        val maghribHour = sunsetHour + method.maghribMinutesAfterSunset / 60.0

        // High-latitude fallback adjustment when sun doesn't reach Fajr/Isha depression angles
        val nightDuration = fixHour(sunriseHour + 24.0 - sunsetHour)
        if (fajrHour.isNaN() || hourDiff(fajrHour, sunriseHour) > nightPortion(method.fajrAngle, nightDuration, highLatitudeRule)) {
            val portion = nightPortion(method.fajrAngle, nightDuration, highLatitudeRule)
            if (fajrHour.isNaN() || hourDiff(fajrHour, sunriseHour) > portion) {
                fajrHour = sunriseHour - portion
            }
        }
        if (method.ishaMinutesAfterMaghrib == null) {
            val portion = nightPortion(method.ishaAngle, nightDuration, highLatitudeRule)
            if (ishaHour.isNaN() || hourDiff(sunsetHour, ishaHour) > portion) {
                ishaHour = sunsetHour + portion
            }
        }

        // Round to nearest minute for clean display & scheduling consistency
        val fajrMillis = dayStartMillis + hoursToRoundedMillis(fajrHour)
        val sunriseMillis = dayStartMillis + hoursToRoundedMillis(sunriseHour)
        val dhuhrMillis = dayStartMillis + hoursToRoundedMillis(dhuhrHour)
        val asrMillis = dayStartMillis + hoursToRoundedMillis(asrHour)
        val sunsetMillis = dayStartMillis + hoursToRoundedMillis(sunsetHour)
        val maghribMillis = dayStartMillis + hoursToRoundedMillis(maghribHour)
        val ishaMillis = dayStartMillis + hoursToRoundedMillis(ishaHour)

        // Islamic night runs from Maghrib to next Fajr (approx. same-day Fajr + 24h)
        val nightMillis = (fajrMillis + 86_400_000L) - maghribMillis
        val midnightMillis = maghribMillis + nightMillis / 2L
        val lastThirdMillis = (fajrMillis + 86_400_000L) - nightMillis / 3L

        return DailyPrayerSchedule(
            dateMillis = dayStartMillis,
            fajrMillis = fajrMillis,
            sunriseMillis = sunriseMillis,
            dhuhrMillis = dhuhrMillis,
            asrMillis = asrMillis,
            maghribMillis = maghribMillis,
            ishaMillis = ishaMillis,
            midnightMillis = midnightMillis,
            lastThirdMillis = lastThirdMillis,
            sunsetMillis = sunsetMillis
        )
    }

    fun calculateForTimestamp(
        timestampMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone,
        method: CalculationMethod,
        juristicMethod: JuristicMethod,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED
    ): DailyPrayerSchedule {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = timestampMillis }
        return calculateForDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            timeZone = timeZone,
            method = method,
            juristicMethod = juristicMethod,
            highLatitudeRule = highLatitudeRule
        )
    }

    private fun computeMidday(jd: Double, longitude: Double, tzOffsetHours: Double): Double {
        val solar = solarPosition(jd)
        return fixHour(12.0 + tzOffsetHours - longitude / 15.0 - solar.equationOfTimeHours)
    }

    private fun computeSunAngleTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double,
        altitudeDeg: Double,
        isMorning: Boolean
    ): Double? {
        val solar = solarPosition(jd)
        val latRad = degToRad(latitude)
        val decRad = degToRad(solar.declinationDeg)
        val altRad = degToRad(altitudeDeg)

        val cosHa = (sin(altRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        if (cosHa < -1.0 || cosHa > 1.0) return null

        val haHours = radToDeg(acos(cosHa)) / 15.0
        val midday = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - solar.equationOfTimeHours)
        return if (isMorning) midday - haHours else midday + haHours
    }

    private fun computeAsrTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double,
        shadowFactor: Int
    ): Double {
        val solar = solarPosition(jd)
        val angleDiffRad = degToRad(abs(latitude - solar.declinationDeg))
        val asrAltDeg = radToDeg(atan(1.0 / (shadowFactor + tan(angleDiffRad))))
        return computeSunAngleTime(
            jd = jd,
            latitude = latitude,
            longitude = longitude,
            tzOffsetHours = tzOffsetHours,
            altitudeDeg = asrAltDeg,
            isMorning = false
        ) ?: 15.5
    }

    private fun solarPosition(jd: Double): SolarPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2.0 * g)))

        val e = 23.439 - 0.00000036 * d
        val raHours = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val declination = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        val eqTime = q / 15.0 - fixHour(raHours)
        return SolarPosition(declination, eqTime)
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun nightPortion(
        angle: Double,
        nightHours: Double,
        rule: HighLatitudeRule
    ): Double = when (rule) {
        HighLatitudeRule.MIDDLE_OF_NIGHT -> nightHours / 2.0
        HighLatitudeRule.ONE_SEVENTH -> nightHours / 7.0
        HighLatitudeRule.ANGLE_BASED -> nightHours * (angle / 60.0)
    }

    private fun hourDiff(t1: Double, t2: Double): Double = fixHour(t2 - t1)

    private fun hoursToRoundedMillis(hours: Double): Long {
        val minutes = (hours * 60.0).roundToLong()
        return minutes * 60_000L
    }

    private fun degToRad(deg: Double): Double = deg * PI / 180.0
    private fun radToDeg(rad: Double): Double = rad * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}

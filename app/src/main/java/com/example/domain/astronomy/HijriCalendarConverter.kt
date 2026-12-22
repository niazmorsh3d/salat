package com.example.domain.astronomy

import com.example.domain.model.HijriDate
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

/**
 * Kuwaiti tabular Islamic Hijri calendar conversion with user-adjustable day offset (-2..+2).
 */
object HijriCalendarConverter {

    fun fromTimestamp(
        timestampMillis: Long,
        timeZone: TimeZone,
        dayOffset: Int = 0
    ): HijriDate {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = timestampMillis
            add(Calendar.DAY_OF_MONTH, dayOffset)
        }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        return gregorianToHijri(year, month, day)
    }

    fun gregorianToHijri(year: Int, month: Int, day: Int): HijriDate {
        var m = month
        var y = year
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        var b = 2.0 - a + floor(a / 4.0)
        if (y < 1583) b = 0.0
        if (y == 1582) {
            if (m > 10) b = -10.0
            if (m == 10) {
                b = 0.0
                if (day > 4) b = -10.0
            }
        }
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.0

        val b2 = if (jd > 2299160.0) {
            val aa = floor((jd - 1867216.25) / 36524.25)
            jd + 1 + aa - floor(aa / 4.0)
        } else {
            jd
        }
        val c = b2 + 1524.0
        val d = floor((c - 122.1) / 365.25)
        val e = floor(365.25 * d)
        floor((c - e) / 30.6001)

        val iYear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0

        var z = jd - epochAstro
        val cyc = floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iYear)
        val hijriYear = (30.0 * cyc + j).toInt()
        z -= floor(j * iYear + shift1)
        var hijriMonth = floor((z + 28.5001) / 29.5).toInt()
        if (hijriMonth == 13) hijriMonth = 12
        val hijriDay = (z - floor(29.5001 * hijriMonth - 29.0)).toInt().coerceIn(1, 30)

        return HijriDate(day = hijriDay, month = hijriMonth, year = hijriYear)
    }
}

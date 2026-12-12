package com.example

import com.example.data.UserSettings
import com.example.domain.astronomy.HijriCalendarConverter
import com.example.domain.astronomy.PrayerTimeCalculator
import com.example.domain.astronomy.QiblaCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.CalculationMethod
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.JuristicMethod
import com.example.domain.model.ThemePreference
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BlackAwqatColors
import com.example.ui.theme.LightAwqatColors
import com.example.ui.theme.resolveAwqatThemeColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class PrayerAndQiblaCalculatorTest {

    @Test
    fun dhakaPrayerTimes_areChronologicalAndHanafiAsrIsLater() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val hanafi = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            month = 12,
            day = 10,
            latitude = 23.8103,
            longitude = 90.4125,
            timeZone = tz,
            method = CalculationMethod.KARACHI,
            juristicMethod = JuristicMethod.HANAFI
        )
        val shafi = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            month = 12,
            day = 10,
            latitude = 23.8103,
            longitude = 90.4125,
            timeZone = tz,
            method = CalculationMethod.KARACHI,
            juristicMethod = JuristicMethod.SHAFI
        )

        val maliki = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            month = 12,
            day = 10,
            latitude = 23.8103,
            longitude = 90.4125,
            timeZone = tz,
            method = CalculationMethod.KARACHI,
            juristicMethod = JuristicMethod.MALIKI
        )
        val hanbali = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            month = 12,
            day = 10,
            latitude = 23.8103,
            longitude = 90.4125,
            timeZone = tz,
            method = CalculationMethod.KARACHI,
            juristicMethod = JuristicMethod.HANBALI
        )

        assertTrue(hanafi.fajrMillis < hanafi.sunriseMillis)
        assertTrue(hanafi.sunriseMillis < hanafi.dhuhrMillis)
        assertTrue(hanafi.dhuhrMillis < hanafi.asrMillis)
        assertTrue(hanafi.asrMillis < hanafi.maghribMillis)
        assertTrue(hanafi.maghribMillis < hanafi.ishaMillis)
        assertTrue("Hanafi Asr must be later than Shafi Asr", hanafi.asrMillis > shafi.asrMillis)
        assertEquals(shafi.asrMillis, maliki.asrMillis)
        assertEquals(shafi.asrMillis, hanbali.asrMillis)
    }

    @Test
    fun highLatitudeSummer_remainsValidAndOrdered() {
        val tz = TimeZone.getTimeZone("Atlantic/Reykjavik")
        val schedule = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            month = 6,
            day = 21,
            latitude = 64.1466,
            longitude = -21.9426,
            timeZone = tz,
            method = CalculationMethod.MWL,
            juristicMethod = JuristicMethod.SHAFI,
            highLatitudeRule = HighLatitudeRule.ANGLE_BASED
        )

        assertTrue(schedule.fajrMillis < schedule.sunriseMillis)
        assertTrue(schedule.sunriseMillis < schedule.dhuhrMillis)
        assertTrue(schedule.dhuhrMillis < schedule.asrMillis)
        assertTrue(schedule.asrMillis < schedule.maghribMillis)
        assertTrue(schedule.maghribMillis < schedule.ishaMillis)
    }

    @Test
    fun dhakaQiblaBearing_isAround277Degrees() {
        val qibla = QiblaCalculator.calculate(latitude = 23.8103, longitude = 90.4125)
        assertTrue("Expected bearing near 277.6°, got ${qibla.bearingDegrees}", qibla.bearingDegrees in 275.0..280.0)
        assertTrue("Expected distance ~5175 km, got ${qibla.distanceKm}", qibla.distanceKm in 5100.0..5250.0)
    }

    @Test
    fun hijriConverter_returnsValidDate() {
        val hijri = HijriCalendarConverter.gregorianToHijri(2026, 12, 10)
        assertTrue(hijri.year >= 1447)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)
    }

    @Test
    fun shortestAngleDelta_handlesZeroWrapProperly() {
        assertEquals(20.0, QiblaCalculator.shortestAngleDelta(350.0, 10.0), 0.001)
        assertEquals(-20.0, QiblaCalculator.shortestAngleDelta(10.0, 350.0), 0.001)
    }

    @Test
    fun systemThemeDefault_followsDarkWithBlackAndLightWithWhite() {
        assertEquals(ThemePreference.SYSTEM, UserSettings().themePreference)
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromId(null))
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromId("nonexistent"))

        val (_, darkPalette) = resolveAwqatThemeColors(ThemePreference.SYSTEM, systemDark = true)
        val (_, lightPalette) = resolveAwqatThemeColors(ThemePreference.SYSTEM, systemDark = false)

        assertEquals(BlackAwqatColors, darkPalette)
        assertEquals(LightAwqatColors, lightPalette)
        assertEquals("Salat", AppStrings.appTitle(AppLanguage.BENGALI))
        assertEquals("Salat", AppStrings.appTitle(AppLanguage.ENGLISH))
    }
}

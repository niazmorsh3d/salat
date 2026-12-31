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
import com.example.update.AppUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test
    fun multiLanguageSupport_defaultsToEnglishAndSupportsArabicUrduIndonesian() {
        assertEquals(AppLanguage.ENGLISH, UserSettings().language)
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown"))

        assertEquals(AppLanguage.BENGALI, AppLanguage.fromCode("bn"))
        assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode("ar"))
        assertEquals(AppLanguage.URDU, AppLanguage.fromCode("ur"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromCode("id"))

        assertEquals(false, AppLanguage.ENGLISH.isRtl)
        assertEquals(false, AppLanguage.BENGALI.isRtl)
        assertEquals(true, AppLanguage.ARABIC.isRtl)
        assertEquals(true, AppLanguage.URDU.isRtl)
        assertEquals(false, AppLanguage.INDONESIAN.isRtl)

        val tz = TimeZone.getTimeZone("UTC")
        val sampleMillis = 1_765_368_000_000L
        AppLanguage.entries.forEach { lang ->
            assertTrue(AppStrings.navPrayerTimes(lang).isNotBlank())
            assertTrue(AppStrings.todaysWaqtsHeader(lang).isNotBlank())
            assertTrue(AppStrings.qiblaTitle(lang).isNotBlank())
            assertTrue(AppStrings.aboutSectionTitle(lang).isNotBlank())
            assertTrue(AppStrings.keepScreenOnTitle(lang).isNotBlank())
            assertTrue(AppStrings.keepScreenOnDesc(lang).isNotBlank())
            assertTrue(AppStrings.formatGregorianDate(sampleMillis, tz, lang).isNotBlank())
        }
        assertTrue(UserSettings().keepScreenOn)
    }

    @Test
    fun appUpdateManager_comparesVersionsAndValidatesGitHubUrls() {
        assertTrue(AppUpdateManager.compareVersions("2027.01.01", "2026.12.31") > 0)
        assertTrue(AppUpdateManager.compareVersions("v2027.1.2", "2026.12.31") > 0)
        assertEquals(0, AppUpdateManager.compareVersions("v2026.12.31", "2026.12.31"))
        assertTrue(AppUpdateManager.compareVersions("2026.12.22", "2026.12.31") < 0)
        assertTrue(AppUpdateManager.compareVersions("2026.12.31.1", "2026.12.31") > 0)

        assertTrue(AppUpdateManager.isAllowedGitHubUrl("https://api.github.com/repos/niazmorsh3d/salat/releases/latest"))
        assertTrue(AppUpdateManager.isAllowedGitHubUrl("https://github.com/niazmorsh3d/salat/releases/download/v2027.01.01/salat-release.apk"))
        assertTrue(AppUpdateManager.isAllowedGitHubUrl("https://objects.githubusercontent.com/some/asset.apk"))
        assertTrue(AppUpdateManager.isAllowedGitHubUrl("https://release-assets.githubusercontent.com/some/asset.apk"))

        assertFalse(AppUpdateManager.isAllowedGitHubUrl("http://github.com/niazmorsh3d/salat/releases"))
        assertFalse(AppUpdateManager.isAllowedGitHubUrl("https://evil.example.com/salat-release.apk"))
        assertFalse(AppUpdateManager.isAllowedGitHubUrl("https://github.com.evil.example/salat.apk"))
        assertFalse(AppUpdateManager.isAllowedGitHubUrl("not-a-url"))

        AppLanguage.entries.forEach { lang ->
            assertTrue(AppStrings.checkForUpdatesLabel(lang).isNotBlank())
            assertTrue(AppStrings.checkingForUpdates(lang).isNotBlank())
            assertTrue(AppStrings.upToDateStatus(lang).isNotBlank())
            assertTrue(AppStrings.updateAvailableTitle(lang).isNotBlank())
            assertTrue(AppStrings.updateAvailableStatus("2027.01.01", lang).isNotBlank())
            assertTrue(AppStrings.updateNowButton(lang).isNotBlank())
            assertTrue(AppStrings.laterButton(lang).isNotBlank())
            assertTrue(AppStrings.downloadingUpdate(42, lang).isNotBlank())
            assertTrue(AppStrings.installPermissionPrompt(lang).isNotBlank())
            assertTrue(AppStrings.openSettingsButton(lang).isNotBlank())
            assertTrue(AppStrings.openInBrowserButton(lang).isNotBlank())
        }
    }
}

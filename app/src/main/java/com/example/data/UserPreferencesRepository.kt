package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.astronomy.PresetCities
import com.example.domain.model.AppLanguage
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityLocation
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.JuristicMethod
import com.example.domain.model.PrayerType
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_salah_prefs")

data class UserSettings(
    val location: CityLocation = PresetCities.defaultCity,
    val calculationMethod: CalculationMethod = CalculationMethod.KARACHI,
    val juristicMethod: JuristicMethod = JuristicMethod.HANAFI,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    val hijriDayOffset: Int = 0,
    val language: AppLanguage = AppLanguage.BENGALI,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val adhanSoundEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 10,
    val enabledNotifications: Set<PrayerType> = setOf(
        PrayerType.FAJR,
        PrayerType.DHUHR,
        PrayerType.ASR,
        PrayerType.MAGHRIB,
        PrayerType.ISHA
    )
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val CITY_EN = stringPreferencesKey("city_en")
        val CITY_BN = stringPreferencesKey("city_bn")
        val COUNTRY_EN = stringPreferencesKey("country_en")
        val COUNTRY_BN = stringPreferencesKey("country_bn")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val IS_GPS = booleanPreferencesKey("is_gps")

        val CALC_METHOD = stringPreferencesKey("calc_method")
        val JURISTIC_METHOD = stringPreferencesKey("juristic_method")
        val HIGH_LAT_RULE = stringPreferencesKey("high_lat_rule")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val ADHAN_SOUND = booleanPreferencesKey("adhan_sound")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")

        val NOTIF_FAJR = booleanPreferencesKey("notif_fajr")
        val NOTIF_SUNRISE = booleanPreferencesKey("notif_sunrise")
        val NOTIF_DHUHR = booleanPreferencesKey("notif_dhuhr")
        val NOTIF_ASR = booleanPreferencesKey("notif_asr")
        val NOTIF_MAGHRIB = booleanPreferencesKey("notif_maghrib")
        val NOTIF_ISHA = booleanPreferencesKey("notif_isha")
    }

    private val quickPrefs by lazy {
        context.applicationContext.getSharedPreferences("salat_quick_prefs", Context.MODE_PRIVATE)
    }

    private fun syncQuickPrefs(theme: ThemePreference, language: AppLanguage) {
        val editor = quickPrefs.edit()
        var changed = false
        if (quickPrefs.getString(QUICK_THEME, null) != theme.id) {
            editor.putString(QUICK_THEME, theme.id)
            changed = true
        }
        if (quickPrefs.getString(QUICK_LANG, null) != language.code) {
            editor.putString(QUICK_LANG, language.code)
            changed = true
        }
        if (changed) {
            editor.apply()
        }
    }

    fun readCachedThemeSync(): ThemePreference {
        val cachedId = quickPrefs.getString(QUICK_THEME, null)
        if (cachedId != null) {
            return ThemePreference.fromId(cachedId)
        }
        val loaded = runCatching {
            runBlocking { context.dataStore.data.first()[Keys.THEME] }
        }.getOrNull()
        val resolved = ThemePreference.fromId(loaded ?: ThemePreference.SYSTEM.id)
        quickPrefs.edit().putString(QUICK_THEME, resolved.id).apply()
        return resolved
    }

    fun readInitialSettingsSync(): UserSettings {
        val cachedTheme = quickPrefs.getString(QUICK_THEME, null)
        val cachedLang = quickPrefs.getString(QUICK_LANG, null)
        if (cachedTheme != null && cachedLang != null) {
            return UserSettings(
                language = AppLanguage.fromCode(cachedLang),
                themePreference = ThemePreference.fromId(cachedTheme)
            )
        }
        val firstSettings = runCatching {
            runBlocking { settingsFlow.first() }
        }.getOrNull()
        if (firstSettings != null) {
            syncQuickPrefs(firstSettings.themePreference, firstSettings.language)
            return firstSettings
        }
        return UserSettings()
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
        val default = PresetCities.defaultCity
        val location = CityLocation(
            nameEn = prefs[Keys.CITY_EN] ?: default.nameEn,
            nameBn = prefs[Keys.CITY_BN] ?: default.nameBn,
            countryEn = prefs[Keys.COUNTRY_EN] ?: default.countryEn,
            countryBn = prefs[Keys.COUNTRY_BN] ?: default.countryBn,
            latitude = prefs[Keys.LATITUDE] ?: default.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: default.longitude,
            timeZoneId = prefs[Keys.TIMEZONE_ID] ?: default.timeZoneId,
            isGpsDetected = prefs[Keys.IS_GPS] ?: false
        )

        val enabledSet = buildSet {
            if (prefs[Keys.NOTIF_FAJR] != false) add(PrayerType.FAJR)
            if (prefs[Keys.NOTIF_SUNRISE] == true) add(PrayerType.SUNRISE)
            if (prefs[Keys.NOTIF_DHUHR] != false) add(PrayerType.DHUHR)
            if (prefs[Keys.NOTIF_ASR] != false) add(PrayerType.ASR)
            if (prefs[Keys.NOTIF_MAGHRIB] != false) add(PrayerType.MAGHRIB)
            if (prefs[Keys.NOTIF_ISHA] != false) add(PrayerType.ISHA)
        }

        val resolvedLang = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        val resolvedTheme = ThemePreference.fromId(prefs[Keys.THEME] ?: ThemePreference.SYSTEM.id)
        syncQuickPrefs(resolvedTheme, resolvedLang)

        UserSettings(
            location = location,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD]),
            juristicMethod = JuristicMethod.fromId(prefs[Keys.JURISTIC_METHOD]),
            highLatitudeRule = HighLatitudeRule.fromId(prefs[Keys.HIGH_LAT_RULE]),
            hijriDayOffset = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            language = resolvedLang,
            themePreference = resolvedTheme,
            adhanSoundEnabled = prefs[Keys.ADHAN_SOUND] ?: true,
            reminderMinutesBefore = prefs[Keys.REMINDER_MINUTES] ?: 10,
            enabledNotifications = enabledSet
        )
    }

    private companion object {
        const val QUICK_THEME = "quick_theme"
        const val QUICK_LANG = "quick_lang"
    }

    suspend fun updateLocation(location: CityLocation) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_EN] = location.nameEn
            prefs[Keys.CITY_BN] = location.nameBn
            prefs[Keys.COUNTRY_EN] = location.countryEn
            prefs[Keys.COUNTRY_BN] = location.countryBn
            prefs[Keys.LATITUDE] = location.latitude
            prefs[Keys.LONGITUDE] = location.longitude
            prefs[Keys.TIMEZONE_ID] = location.timeZoneId
            prefs[Keys.IS_GPS] = location.isGpsDetected
        }
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun updateJuristicMethod(method: JuristicMethod) {
        context.dataStore.edit { it[Keys.JURISTIC_METHOD] = method.id }
    }

    suspend fun updateHighLatitudeRule(rule: HighLatitudeRule) {
        context.dataStore.edit { it[Keys.HIGH_LAT_RULE] = rule.id }
    }

    suspend fun updateHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        quickPrefs.edit().putString(QUICK_LANG, language.code).apply()
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun updateTheme(themePreference: ThemePreference) {
        quickPrefs.edit().putString(QUICK_THEME, themePreference.id).apply()
        context.dataStore.edit { it[Keys.THEME] = themePreference.id }
    }

    suspend fun updateAdhanSound(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADHAN_SOUND] = enabled }
    }

    suspend fun updateReminderMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.REMINDER_MINUTES] = minutes }
    }

    suspend fun togglePrayerNotification(prayer: PrayerType, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (prayer) {
                PrayerType.FAJR -> prefs[Keys.NOTIF_FAJR] = enabled
                PrayerType.SUNRISE -> prefs[Keys.NOTIF_SUNRISE] = enabled
                PrayerType.DHUHR -> prefs[Keys.NOTIF_DHUHR] = enabled
                PrayerType.ASR -> prefs[Keys.NOTIF_ASR] = enabled
                PrayerType.MAGHRIB -> prefs[Keys.NOTIF_MAGHRIB] = enabled
                PrayerType.ISHA -> prefs[Keys.NOTIF_ISHA] = enabled
            }
        }
    }
}

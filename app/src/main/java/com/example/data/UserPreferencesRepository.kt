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
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val keepScreenOn: Boolean = true,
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
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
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

    private fun syncQuickPrefs(settings: UserSettings) {
        val loc = settings.location
        val editor = quickPrefs.edit()
        editor.putBoolean(QUICK_SYNCED, true)
        editor.putString(QUICK_CITY_EN, loc.nameEn)
        editor.putString(QUICK_CITY_BN, loc.nameBn)
        editor.putString(QUICK_COUNTRY_EN, loc.countryEn)
        editor.putString(QUICK_COUNTRY_BN, loc.countryBn)
        editor.putLong(QUICK_LAT_BITS, java.lang.Double.doubleToRawLongBits(loc.latitude))
        editor.putLong(QUICK_LON_BITS, java.lang.Double.doubleToRawLongBits(loc.longitude))
        editor.putString(QUICK_TZ, loc.timeZoneId)
        editor.putBoolean(QUICK_IS_GPS, loc.isGpsDetected)
        editor.putString(QUICK_CALC_METHOD, settings.calculationMethod.id)
        editor.putString(QUICK_JURISTIC, settings.juristicMethod.id)
        editor.putString(QUICK_HIGH_LAT, settings.highLatitudeRule.id)
        editor.putInt(QUICK_HIJRI_OFFSET, settings.hijriDayOffset)
        editor.putString(QUICK_LANG, settings.language.code)
        editor.putString(QUICK_THEME, settings.themePreference.id)
        editor.putBoolean(QUICK_KEEP_SCREEN_ON, settings.keepScreenOn)
        editor.putBoolean(QUICK_ADHAN_SOUND, settings.adhanSoundEnabled)
        editor.putInt(QUICK_REMINDER_MINS, settings.reminderMinutesBefore)
        editor.putBoolean(QUICK_NOTIF_FAJR, PrayerType.FAJR in settings.enabledNotifications)
        editor.putBoolean(QUICK_NOTIF_SUNRISE, PrayerType.SUNRISE in settings.enabledNotifications)
        editor.putBoolean(QUICK_NOTIF_DHUHR, PrayerType.DHUHR in settings.enabledNotifications)
        editor.putBoolean(QUICK_NOTIF_ASR, PrayerType.ASR in settings.enabledNotifications)
        editor.putBoolean(QUICK_NOTIF_MAGHRIB, PrayerType.MAGHRIB in settings.enabledNotifications)
        editor.putBoolean(QUICK_NOTIF_ISHA, PrayerType.ISHA in settings.enabledNotifications)
        editor.apply()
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

    fun readCachedKeepScreenOnSync(): Boolean {
        if (quickPrefs.contains(QUICK_KEEP_SCREEN_ON)) {
            return quickPrefs.getBoolean(QUICK_KEEP_SCREEN_ON, true)
        }
        val loaded = runCatching {
            runBlocking { context.dataStore.data.first()[Keys.KEEP_SCREEN_ON] }
        }.getOrNull() ?: true
        quickPrefs.edit().putBoolean(QUICK_KEEP_SCREEN_ON, loaded).apply()
        return loaded
    }

    fun readInitialSettingsSync(): UserSettings {
        if (quickPrefs.getBoolean(QUICK_SYNCED, false)) {
            val default = PresetCities.defaultCity
            val latBits = quickPrefs.getLong(
                QUICK_LAT_BITS,
                java.lang.Double.doubleToRawLongBits(default.latitude)
            )
            val lonBits = quickPrefs.getLong(
                QUICK_LON_BITS,
                java.lang.Double.doubleToRawLongBits(default.longitude)
            )
            val location = CityLocation(
                nameEn = quickPrefs.getString(QUICK_CITY_EN, null) ?: default.nameEn,
                nameBn = quickPrefs.getString(QUICK_CITY_BN, null) ?: default.nameBn,
                countryEn = quickPrefs.getString(QUICK_COUNTRY_EN, null) ?: default.countryEn,
                countryBn = quickPrefs.getString(QUICK_COUNTRY_BN, null) ?: default.countryBn,
                latitude = java.lang.Double.longBitsToDouble(latBits),
                longitude = java.lang.Double.longBitsToDouble(lonBits),
                timeZoneId = quickPrefs.getString(QUICK_TZ, null) ?: default.timeZoneId,
                isGpsDetected = quickPrefs.getBoolean(QUICK_IS_GPS, false)
            )
            val enabledSet = buildSet {
                if (quickPrefs.getBoolean(QUICK_NOTIF_FAJR, true)) add(PrayerType.FAJR)
                if (quickPrefs.getBoolean(QUICK_NOTIF_SUNRISE, false)) add(PrayerType.SUNRISE)
                if (quickPrefs.getBoolean(QUICK_NOTIF_DHUHR, true)) add(PrayerType.DHUHR)
                if (quickPrefs.getBoolean(QUICK_NOTIF_ASR, true)) add(PrayerType.ASR)
                if (quickPrefs.getBoolean(QUICK_NOTIF_MAGHRIB, true)) add(PrayerType.MAGHRIB)
                if (quickPrefs.getBoolean(QUICK_NOTIF_ISHA, true)) add(PrayerType.ISHA)
            }
            return UserSettings(
                location = location,
                calculationMethod = CalculationMethod.fromId(quickPrefs.getString(QUICK_CALC_METHOD, null)),
                juristicMethod = JuristicMethod.fromId(quickPrefs.getString(QUICK_JURISTIC, null)),
                highLatitudeRule = HighLatitudeRule.fromId(quickPrefs.getString(QUICK_HIGH_LAT, null)),
                hijriDayOffset = quickPrefs.getInt(QUICK_HIJRI_OFFSET, 0).coerceIn(-2, 2),
                language = AppLanguage.fromCode(quickPrefs.getString(QUICK_LANG, null)),
                themePreference = ThemePreference.fromId(
                    quickPrefs.getString(QUICK_THEME, null) ?: ThemePreference.SYSTEM.id
                ),
                keepScreenOn = quickPrefs.getBoolean(QUICK_KEEP_SCREEN_ON, true),
                adhanSoundEnabled = quickPrefs.getBoolean(QUICK_ADHAN_SOUND, true),
                reminderMinutesBefore = quickPrefs.getInt(QUICK_REMINDER_MINS, 10),
                enabledNotifications = enabledSet
            )
        }
        val firstSettings = runCatching {
            runBlocking { settingsFlow.first() }
        }.getOrNull()
        if (firstSettings != null) {
            syncQuickPrefs(firstSettings)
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

        UserSettings(
            location = location,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD]),
            juristicMethod = JuristicMethod.fromId(prefs[Keys.JURISTIC_METHOD]),
            highLatitudeRule = HighLatitudeRule.fromId(prefs[Keys.HIGH_LAT_RULE]),
            hijriDayOffset = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            language = resolvedLang,
            themePreference = resolvedTheme,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            adhanSoundEnabled = prefs[Keys.ADHAN_SOUND] ?: true,
            reminderMinutesBefore = prefs[Keys.REMINDER_MINUTES] ?: 10,
            enabledNotifications = enabledSet
        ).also { syncQuickPrefs(it) }
    }

    private companion object {
        const val QUICK_SYNCED = "quick_full_synced"
        const val QUICK_CITY_EN = "quick_city_en"
        const val QUICK_CITY_BN = "quick_city_bn"
        const val QUICK_COUNTRY_EN = "quick_country_en"
        const val QUICK_COUNTRY_BN = "quick_country_bn"
        const val QUICK_LAT_BITS = "quick_lat_bits"
        const val QUICK_LON_BITS = "quick_lon_bits"
        const val QUICK_TZ = "quick_tz"
        const val QUICK_IS_GPS = "quick_is_gps"
        const val QUICK_CALC_METHOD = "quick_calc_method"
        const val QUICK_JURISTIC = "quick_juristic"
        const val QUICK_HIGH_LAT = "quick_high_lat"
        const val QUICK_HIJRI_OFFSET = "quick_hijri_offset"
        const val QUICK_THEME = "quick_theme"
        const val QUICK_LANG = "quick_lang"
        const val QUICK_KEEP_SCREEN_ON = "quick_keep_screen_on"
        const val QUICK_ADHAN_SOUND = "quick_adhan_sound"
        const val QUICK_REMINDER_MINS = "quick_reminder_mins"
        const val QUICK_NOTIF_FAJR = "quick_notif_fajr"
        const val QUICK_NOTIF_SUNRISE = "quick_notif_sunrise"
        const val QUICK_NOTIF_DHUHR = "quick_notif_dhuhr"
        const val QUICK_NOTIF_ASR = "quick_notif_asr"
        const val QUICK_NOTIF_MAGHRIB = "quick_notif_maghrib"
        const val QUICK_NOTIF_ISHA = "quick_notif_isha"
    }

    suspend fun updateLocation(location: CityLocation) {
        quickPrefs.edit()
            .putString(QUICK_CITY_EN, location.nameEn)
            .putString(QUICK_CITY_BN, location.nameBn)
            .putString(QUICK_COUNTRY_EN, location.countryEn)
            .putString(QUICK_COUNTRY_BN, location.countryBn)
            .putLong(QUICK_LAT_BITS, java.lang.Double.doubleToRawLongBits(location.latitude))
            .putLong(QUICK_LON_BITS, java.lang.Double.doubleToRawLongBits(location.longitude))
            .putString(QUICK_TZ, location.timeZoneId)
            .putBoolean(QUICK_IS_GPS, location.isGpsDetected)
            .apply()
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
        quickPrefs.edit().putString(QUICK_CALC_METHOD, method.id).apply()
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun updateJuristicMethod(method: JuristicMethod) {
        quickPrefs.edit().putString(QUICK_JURISTIC, method.id).apply()
        context.dataStore.edit { it[Keys.JURISTIC_METHOD] = method.id }
    }

    suspend fun updateHighLatitudeRule(rule: HighLatitudeRule) {
        quickPrefs.edit().putString(QUICK_HIGH_LAT, rule.id).apply()
        context.dataStore.edit { it[Keys.HIGH_LAT_RULE] = rule.id }
    }

    suspend fun updateHijriOffset(offset: Int) {
        val clamped = offset.coerceIn(-2, 2)
        quickPrefs.edit().putInt(QUICK_HIJRI_OFFSET, clamped).apply()
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = clamped }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        quickPrefs.edit().putString(QUICK_LANG, language.code).apply()
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun updateTheme(themePreference: ThemePreference) {
        quickPrefs.edit().putString(QUICK_THEME, themePreference.id).apply()
        context.dataStore.edit { it[Keys.THEME] = themePreference.id }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        quickPrefs.edit().putBoolean(QUICK_KEEP_SCREEN_ON, enabled).apply()
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun updateAdhanSound(enabled: Boolean) {
        quickPrefs.edit().putBoolean(QUICK_ADHAN_SOUND, enabled).apply()
        context.dataStore.edit { it[Keys.ADHAN_SOUND] = enabled }
    }

    suspend fun updateReminderMinutes(minutes: Int) {
        quickPrefs.edit().putInt(QUICK_REMINDER_MINS, minutes).apply()
        context.dataStore.edit { it[Keys.REMINDER_MINUTES] = minutes }
    }

    suspend fun togglePrayerNotification(prayer: PrayerType, enabled: Boolean) {
        val quickKey = when (prayer) {
            PrayerType.FAJR -> QUICK_NOTIF_FAJR
            PrayerType.SUNRISE -> QUICK_NOTIF_SUNRISE
            PrayerType.DHUHR -> QUICK_NOTIF_DHUHR
            PrayerType.ASR -> QUICK_NOTIF_ASR
            PrayerType.MAGHRIB -> QUICK_NOTIF_MAGHRIB
            PrayerType.ISHA -> QUICK_NOTIF_ISHA
        }
        quickPrefs.edit().putBoolean(quickKey, enabled).apply()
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

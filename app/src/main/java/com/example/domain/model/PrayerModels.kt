package com.example.domain.model

enum class PrayerType(
    val id: String,
    val isMandatoryPrayer: Boolean = true
) {
    FAJR("fajr", true),
    SUNRISE("sunrise", false),
    DHUHR("dhuhr", true),
    ASR("asr", true),
    MAGHRIB("maghrib", true),
    ISHA("isha", true)
}

enum class CalculationMethod(
    val id: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null,
    val maghribMinutesAfterSunset: Int = 0
) {
    KARACHI("karachi", 18.0, 18.0),
    MWL("mwl", 18.0, 17.0),
    ISNA("isna", 15.0, 15.0),
    UMM_AL_QURA("umm_al_qura", 18.5, 0.0, ishaMinutesAfterMaghrib = 90),
    EGYPT("egypt", 19.5, 17.5);

    companion object {
        fun fromId(id: String?): CalculationMethod =
            entries.find { it.id == id } ?: KARACHI
    }
}

enum class JuristicMethod(val id: String, val shadowFactor: Int) {
    HANAFI("hanafi", 2),
    SHAFI("shafi", 1),
    MALIKI("maliki", 1),
    HANBALI("hanbali", 1);

    companion object {
        fun fromId(id: String?): JuristicMethod =
            entries.find { it.id == id } ?: HANAFI
    }
}

enum class HighLatitudeRule(val id: String) {
    MIDDLE_OF_NIGHT("middle_of_night"),
    ONE_SEVENTH("one_seventh"),
    ANGLE_BASED("angle_based");

    companion object {
        fun fromId(id: String?): HighLatitudeRule =
            entries.find { it.id == id } ?: ANGLE_BASED
    }
}

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean = false
) {
    ENGLISH("en", "English"),
    BENGALI("bn", "বাংলা"),
    ARABIC("ar", "العربية", isRtl = true),
    URDU("ur", "اردو", isRtl = true),
    INDONESIAN("id", "Indonesia");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.find { it.code == code } ?: ENGLISH
    }
}

enum class ThemePreference(val id: String) {
    SYSTEM("system"),
    DARK("dark"),
    BLACK("black"),
    DARK_TEAL("dark_teal"),
    DARK_PURPLE("dark_purple"),
    LIGHT("light");

    companion object {
        fun fromId(id: String?): ThemePreference =
            entries.find { it.id == id } ?: SYSTEM
    }
}

data class CityLocation(
    val nameEn: String,
    val nameBn: String,
    val countryEn: String,
    val countryBn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isGpsDetected: Boolean = false
)

data class PrayerTimeItem(
    val type: PrayerType,
    val timeMillis: Long,
    val endTimeMillis: Long = timeMillis,
    val isCurrent: Boolean = false,
    val isNext: Boolean = false,
    val notificationEnabled: Boolean = true
)

data class DailyPrayerSchedule(
    val dateMillis: Long,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val midnightMillis: Long,
    val lastThirdMillis: Long,
    val sunsetMillis: Long = maghribMillis
) {
    fun timeFor(type: PrayerType): Long = when (type) {
        PrayerType.FAJR -> fajrMillis
        PrayerType.SUNRISE -> sunriseMillis
        PrayerType.DHUHR -> dhuhrMillis
        PrayerType.ASR -> asrMillis
        PrayerType.MAGHRIB -> maghribMillis
        PrayerType.ISHA -> ishaMillis
    }
}

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int
)

data class QiblaInfo(
    val bearingDegrees: Double,
    val distanceKm: Double
)

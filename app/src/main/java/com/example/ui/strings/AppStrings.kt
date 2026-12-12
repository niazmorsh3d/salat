package com.example.ui.strings

import com.example.domain.model.AppLanguage
import com.example.domain.model.CalculationMethod
import com.example.domain.model.JuristicMethod
import com.example.domain.model.PrayerType
import com.example.domain.model.ThemePreference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object AppStrings {

    fun appTitle(lang: AppLanguage): String = "Salat"

    fun navPrayerTimes(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ওয়াক্ত"
        AppLanguage.ENGLISH -> "Waqts"
    }

    fun navQibla(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "কিবলা"
        AppLanguage.ENGLISH -> "Qibla"
    }

    fun navSettings(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "সেটিংস"
        AppLanguage.ENGLISH -> "Settings"
    }


    fun prayerShortName(type: PrayerType, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> when (type) {
            PrayerType.FAJR -> "ফজর"
            PrayerType.SUNRISE -> "সূর্যোদয়"
            PrayerType.DHUHR -> "যোহর"
            PrayerType.ASR -> "আসর"
            PrayerType.MAGHRIB -> "মাগরিব"
            PrayerType.ISHA -> "এশা"
        }
        AppLanguage.ENGLISH -> when (type) {
            PrayerType.FAJR -> "Fajr"
            PrayerType.SUNRISE -> "Sunrise"
            PrayerType.DHUHR -> "Dhuhr"
            PrayerType.ASR -> "Asr"
            PrayerType.MAGHRIB -> "Maghrib"
            PrayerType.ISHA -> "Isha"
        }
    }

    fun prayerArabicLabel(type: PrayerType): String = when (type) {
        PrayerType.FAJR -> "صلاة الفجر"
        PrayerType.SUNRISE -> "الشروق"
        PrayerType.DHUHR -> "صلاة الظهر"
        PrayerType.ASR -> "صلاة العصر"
        PrayerType.MAGHRIB -> "صلاة المغرب"
        PrayerType.ISHA -> "صلاة العشاء"
    }

    fun waqtEndsInLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "শেষ হতে বাকি"
        AppLanguage.ENGLISH -> "Ends in"
    }

    fun todaysWaqtsHeader(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "নামাজের ওয়াক্ত সমূহ"
        AppLanguage.ENGLISH -> "Prayer Times"
    }

    fun sunriseLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "সূর্যোদয়"
        AppLanguage.ENGLISH -> "Sunrise"
    }

    fun sunsetLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "সূর্যাস্ত"
        AppLanguage.ENGLISH -> "Sunset"
    }


    fun previewModeTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ওয়াক্ত প্রিভিউ (ডেমো টেস্ট):"
        AppLanguage.ENGLISH -> "Waqt Preview (Demo):"
    }

    fun previewLiveStatus(isPreview: Boolean, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> if (isPreview) "ডেমো প্রিভিউ মোড" else "লাইভ সময় সক্রিয়"
        AppLanguage.ENGLISH -> if (isPreview) "Preview Mode" else "Live Time Active"
    }

    fun liveChipLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "লাইভ"
        AppLanguage.ENGLISH -> "Live"
    }

    fun duhaWindowName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ইশরাক ও চাশত"
        AppLanguage.ENGLISH -> "Ishraq & Duha"
    }

    fun duhaWindowRingName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ইশরাক\nও চাশত"
        AppLanguage.ENGLISH -> "Ishraq\n& Duha"
    }

    fun duhaWindowArabic(): String = "وقت الضحى"

    fun offlineGpsBadge(cityName: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "অফলাইন জিপিএস • $cityName"
        AppLanguage.ENGLISH -> "Offline GPS • $cityName"
    }


    fun qiblaTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "কিবলা কম্পাস"
        AppLanguage.ENGLISH -> "Qibla Compass"
    }

    fun qiblaSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ফোনটি সমতলে রেখে তীরটি কাবার দিকে মেলান"
        AppLanguage.ENGLISH -> "Hold device flat and align the cyan Kaaba needle"
    }

    fun qiblaAlignedBanner(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "আপনি সঠিক কিবলামুখী আছেন"
        AppLanguage.ENGLISH -> "Aligned toward the Qibla"
    }

    fun qiblaAngleLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "কিবলা কোণ"
        AppLanguage.ENGLISH -> "Qibla Bearing"
    }

    fun deviceHeadingLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ডিভাইস দিক"
        AppLanguage.ENGLISH -> "Heading"
    }

    fun distanceToMakkahLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "মক্কার দূরত্ব"
        AppLanguage.ENGLISH -> "Distance to Makkah"
    }

    fun kmUnit(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "কি.মি."
        AppLanguage.ENGLISH -> "km"
    }

    fun sensorAccuracyLabel(accuracy: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> when (accuracy) {
            3 -> "সেন্সর: উচ্চ নির্ভুলতা"
            2 -> "সেন্সর: মাঝারি"
            else -> "সেন্সর ক্যালিব্রেশন প্রয়োজন (৮ আকৃতিতে ঘোরান)"
        }
        AppLanguage.ENGLISH -> when (accuracy) {
            3 -> "Sensor: High accuracy"
            2 -> "Sensor: Medium"
            else -> "Calibration needed (move in figure-8)"
        }
    }

    fun noMagnetometerNotice(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "এই ডিভাইসে ম্যাগনেটিক কম্পাস সেন্সর নেই। নিচে সঠিক কিবলা কোণ দেখানো হচ্ছে।"
        AppLanguage.ENGLISH -> "No magnetic compass sensor detected on this device. True Qibla bearing is shown below."
    }

    fun cardinalN(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) "উ" else "N"
    fun cardinalE(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) "পূ" else "E"
    fun cardinalS(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) "দ" else "S"
    fun cardinalW(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) "প" else "W"

    fun locationSectionTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "অবস্থান (অফলাইন জিপিএস)"
        AppLanguage.ENGLISH -> "Location (Offline GPS)"
    }

    fun detectGpsLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "জিপিএস দিয়ে অবস্থান নিন"
        AppLanguage.ENGLISH -> "Detect via GPS"
    }

    fun chooseCityLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "শহর নির্বাচন করুন"
        AppLanguage.ENGLISH -> "Select City"
    }

    fun searchCityHint(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "শহর বা দেশ খুঁজুন..."
        AppLanguage.ENGLISH -> "Search city or country..."
    }

    fun calculationSectionTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "হিসাবের পদ্ধতি"
        AppLanguage.ENGLISH -> "Calculation Settings"
    }

    fun methodLabel(method: CalculationMethod, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> when (method) {
            CalculationMethod.KARACHI -> "করাচি বিশ্ববিদ্যালয় (বাংলাদেশ ও উপমহাদেশ)"
            CalculationMethod.MWL -> "মুসলিম ওয়ার্ল্ড লিগ (MWL)"
            CalculationMethod.ISNA -> "উত্তর আমেরিকা (ISNA)"
            CalculationMethod.UMM_AL_QURA -> "উম্মুল কুরা, মক্কা"
            CalculationMethod.EGYPT -> "মিশরীয় সাধারণ কর্তৃপক্ষ"
        }
        AppLanguage.ENGLISH -> when (method) {
            CalculationMethod.KARACHI -> "Univ. of Islamic Sciences, Karachi"
            CalculationMethod.MWL -> "Muslim World League (MWL)"
            CalculationMethod.ISNA -> "ISNA (North America)"
            CalculationMethod.UMM_AL_QURA -> "Umm Al-Qura, Makkah"
            CalculationMethod.EGYPT -> "Egyptian General Authority"
        }
    }

    fun juristicLabel(method: JuristicMethod, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> when (method) {
            JuristicMethod.HANAFI -> "হানাফি (২x ছায়া)"
            JuristicMethod.SHAFI -> "শাফেয়ী (১x ছায়া)"
            JuristicMethod.MALIKI -> "মালিকী (১x ছায়া)"
            JuristicMethod.HANBALI -> "হাম্বলী (১x ছায়া)"
        }
        AppLanguage.ENGLISH -> when (method) {
            JuristicMethod.HANAFI -> "Hanafi (2x shadow)"
            JuristicMethod.SHAFI -> "Shafi'i (1x shadow)"
            JuristicMethod.MALIKI -> "Maliki (1x shadow)"
            JuristicMethod.HANBALI -> "Hanbali (1x shadow)"
        }
    }


    fun notificationsSectionTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "আজান ও নোটিফিকেশন"
        AppLanguage.ENGLISH -> "Adhan & Notifications"
    }

    fun adhanSoundTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "আজানের ধ্বনি"
        AppLanguage.ENGLISH -> "Adhan Chime Sound"
    }

    fun adhanSoundDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ওয়াক্ত শুরু হলে প্রশান্তিদায়ক আজান ধ্বনি বাজবে"
        AppLanguage.ENGLISH -> "Play gentle Adhan chime when prayer begins"
    }

    fun reminderOffsetTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "পূর্ব-সতর্কতা রিমাইন্ডার"
        AppLanguage.ENGLISH -> "Pre-Prayer Reminder"
    }

    fun reminderOptionLabel(minutes: Int, lang: AppLanguage): String = when {
        minutes == 0 && lang == AppLanguage.BENGALI -> "বন্ধ"
        minutes == 0 -> "Off"
        lang == AppLanguage.BENGALI -> "${toLocalizedDigits(minutes.toString(), lang)} মিনিট আগে"
        else -> "$minutes min before"
    }

    fun testAdhanButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "আজান নোটিফিকেশন পরীক্ষা করুন"
        AppLanguage.ENGLISH -> "Test Adhan Notification"
    }

    fun notificationPermissionPrompt(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "আজানের অ্যালার্ট পেতে নোটিফিকেশন অনুমতি দিন"
        AppLanguage.ENGLISH -> "Allow notifications to receive Adhan alerts"
    }

    fun allowButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "অনুমতি দিন"
        AppLanguage.ENGLISH -> "Allow"
    }

    fun languageTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ভাষা / Language"
        AppLanguage.ENGLISH -> "Language / ভাষা"
    }

    fun appearanceTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "থিম"
        AppLanguage.ENGLISH -> "Appearance"
    }

    fun themeLabel(pref: ThemePreference, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> when (pref) {
            ThemePreference.DARK -> "ডিপ নেভি"
            ThemePreference.BLACK -> "ব্ল্যাক"
            ThemePreference.DARK_TEAL -> "ডার্ক টিল"
            ThemePreference.DARK_PURPLE -> "ডার্ক পার্পল"
            ThemePreference.LIGHT -> "আলো"
            ThemePreference.SYSTEM -> "সিস্টেম"
        }
        AppLanguage.ENGLISH -> when (pref) {
            ThemePreference.DARK -> "Deep Navy"
            ThemePreference.BLACK -> "Black"
            ThemePreference.DARK_TEAL -> "Dark Teal"
            ThemePreference.DARK_PURPLE -> "Dark Purple"
            ThemePreference.LIGHT -> "Light"
            ThemePreference.SYSTEM -> "System"
        }
    }

    fun hijriAdjustmentTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "হিজরি তারিখ সমন্বয়"
        AppLanguage.ENGLISH -> "Hijri Date Adjustment"
    }

    fun openSourceTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "ওপেনসোর্স ও লাইসেন্স (GNU GPL v3)"
        AppLanguage.ENGLISH -> "Open Source & GNU GPL v3"
    }


    fun appVersionLabel(versionName: String, versionCode: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "সংস্করণ $versionName (বিল্ড $versionCode)"
        AppLanguage.ENGLISH -> "Version $versionName (Build $versionCode)"
    }

    fun adhanPrayersTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "আজানের ওয়াক্ত নির্বাচন"
        AppLanguage.ENGLISH -> "Adhan Alert Waqts"
    }

    fun closeLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "বন্ধ করুন"
        AppLanguage.ENGLISH -> "Close"
    }

    fun adhanNotifTitle(prayer: PrayerType, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "${prayerShortName(prayer, lang)}-এর ওয়াক্ত শুরু হয়েছে"
        AppLanguage.ENGLISH -> "Time for ${prayerShortName(prayer, lang)} Prayer"
    }

    fun adhanNotifBody(prayer: PrayerType, city: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "হাইয়া আলাস সালাহ — $city-এ ${prayerShortName(prayer, lang)} নামাজের সময় হয়েছে।"
        AppLanguage.ENGLISH -> "Hayya 'alas-Salah — ${prayerShortName(prayer, lang)} has begun in $city."
    }

    fun reminderNotifTitle(prayer: PrayerType, minutes: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "${toLocalizedDigits(minutes.toString(), lang)} মিনিট পর ${prayerShortName(prayer, lang)}"
        AppLanguage.ENGLISH -> "${prayerShortName(prayer, lang)} in $minutes minutes"
    }

    fun reminderNotifBody(city: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "নামাজের প্রস্তুতি নিন ($city)।"
        AppLanguage.ENGLISH -> "Prepare for prayer ($city)."
    }

    fun toLocalizedDigits(input: String, lang: AppLanguage): String {
        if (lang != AppLanguage.BENGALI) return input
        val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatCompactTime(millis: Long, timeZone: TimeZone, lang: AppLanguage): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val hrs24 = cal.get(Calendar.HOUR_OF_DAY)
        val mins = cal.get(Calendar.MINUTE)
        val hrs12 = if (hrs24 % 12 == 0) 12 else hrs24 % 12
        val raw = String.format(Locale.US, "%02d:%02d", hrs12, mins)
        return toLocalizedDigits(raw, lang)
    }

    fun formatTimeWithPeriod(millis: Long, timeZone: TimeZone, lang: AppLanguage): String {
        if (lang == AppLanguage.ENGLISH) {
            val sdf = SimpleDateFormat("hh:mm a", Locale.ENGLISH).apply { this.timeZone = timeZone }
            return sdf.format(Date(millis))
        }
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val hrs24 = cal.get(Calendar.HOUR_OF_DAY)
        val period = when {
            hrs24 in 4..5 -> "ভোর"
            hrs24 in 6..11 -> "সকাল"
            hrs24 in 12..14 -> "দুপুর"
            hrs24 in 15..17 -> "বিকাল"
            hrs24 in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        return "${formatCompactTime(millis, timeZone, lang)} $period"
    }


    fun formatGregorianDate(millis: Long, timeZone: TimeZone, lang: AppLanguage): String {
        val locale = if (lang == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", locale).apply {
            this.timeZone = timeZone
        }
        return toLocalizedDigits(sdf.format(Date(millis)), lang)
    }

    fun formatCountdown(diffMillis: Long, lang: AppLanguage): String {
        val totalSeconds = (diffMillis.coerceAtLeast(0L)) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val raw = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        return toLocalizedDigits(raw, lang)
    }
}

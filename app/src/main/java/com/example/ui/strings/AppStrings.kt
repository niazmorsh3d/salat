package com.example.ui.strings

import com.example.domain.model.AppLanguage
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityLocation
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
        AppLanguage.ENGLISH -> "Waqts"
        AppLanguage.BENGALI -> "ওয়াক্ত"
        AppLanguage.ARABIC -> "المواقيت"
        AppLanguage.URDU -> "اوقات"
        AppLanguage.INDONESIAN -> "Jadwal"
    }

    fun navQibla(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Qibla"
        AppLanguage.BENGALI -> "কিবলা"
        AppLanguage.ARABIC -> "القبلة"
        AppLanguage.URDU -> "قبلہ"
        AppLanguage.INDONESIAN -> "Kiblat"
    }

    fun navSettings(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Settings"
        AppLanguage.BENGALI -> "সেটিংস"
        AppLanguage.ARABIC -> "الإعدادات"
        AppLanguage.URDU -> "ترتیبات"
        AppLanguage.INDONESIAN -> "Pengaturan"
    }

    fun cityName(location: CityLocation, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> location.nameBn
        AppLanguage.ENGLISH,
        AppLanguage.ARABIC,
        AppLanguage.URDU,
        AppLanguage.INDONESIAN -> location.nameEn
    }

    fun countryName(location: CityLocation, lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> location.countryBn
        AppLanguage.ENGLISH,
        AppLanguage.ARABIC,
        AppLanguage.URDU,
        AppLanguage.INDONESIAN -> location.countryEn
    }

    fun prayerShortName(type: PrayerType, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> when (type) {
            PrayerType.FAJR -> "Fajr"
            PrayerType.SUNRISE -> "Sunrise"
            PrayerType.DHUHR -> "Dhuhr"
            PrayerType.ASR -> "Asr"
            PrayerType.MAGHRIB -> "Maghrib"
            PrayerType.ISHA -> "Isha"
        }
        AppLanguage.BENGALI -> when (type) {
            PrayerType.FAJR -> "ফজর"
            PrayerType.SUNRISE -> "সূর্যোদয়"
            PrayerType.DHUHR -> "যোহর"
            PrayerType.ASR -> "আসর"
            PrayerType.MAGHRIB -> "মাগরিব"
            PrayerType.ISHA -> "এশা"
        }
        AppLanguage.ARABIC -> when (type) {
            PrayerType.FAJR -> "الفجر"
            PrayerType.SUNRISE -> "الشروق"
            PrayerType.DHUHR -> "الظهر"
            PrayerType.ASR -> "العصر"
            PrayerType.MAGHRIB -> "المغرب"
            PrayerType.ISHA -> "العشاء"
        }
        AppLanguage.URDU -> when (type) {
            PrayerType.FAJR -> "فجر"
            PrayerType.SUNRISE -> "طلوع"
            PrayerType.DHUHR -> "ظہر"
            PrayerType.ASR -> "عصر"
            PrayerType.MAGHRIB -> "مغرب"
            PrayerType.ISHA -> "عشاء"
        }
        AppLanguage.INDONESIAN -> when (type) {
            PrayerType.FAJR -> "Subuh"
            PrayerType.SUNRISE -> "Terbit"
            PrayerType.DHUHR -> "Dzuhur"
            PrayerType.ASR -> "Ashar"
            PrayerType.MAGHRIB -> "Maghrib"
            PrayerType.ISHA -> "Isya"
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
        AppLanguage.ENGLISH -> "Ends in"
        AppLanguage.BENGALI -> "শেষ হতে বাকি"
        AppLanguage.ARABIC -> "ينتهي خلال"
        AppLanguage.URDU -> "ختم ہونے میں"
        AppLanguage.INDONESIAN -> "Berakhir dalam"
    }

    fun todaysWaqtsHeader(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Prayer Times"
        AppLanguage.BENGALI -> "নামাজের ওয়াক্ত সমূহ"
        AppLanguage.ARABIC -> "مواقيت الصلاة"
        AppLanguage.URDU -> "اوقاتِ نماز"
        AppLanguage.INDONESIAN -> "Jadwal Sholat"
    }

    fun sunriseLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Sunrise"
        AppLanguage.BENGALI -> "সূর্যোদয়"
        AppLanguage.ARABIC -> "الشروق"
        AppLanguage.URDU -> "طلوعِ آفتاب"
        AppLanguage.INDONESIAN -> "Terbit"
    }

    fun sunsetLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Sunset"
        AppLanguage.BENGALI -> "সূর্যাস্ত"
        AppLanguage.ARABIC -> "الغروب"
        AppLanguage.URDU -> "غروبِ آفتاب"
        AppLanguage.INDONESIAN -> "Terbenam"
    }

    fun previewModeTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Waqt Preview (Demo):"
        AppLanguage.BENGALI -> "ওয়াক্ত প্রিভিউ (ডেমো টেস্ট):"
        AppLanguage.ARABIC -> "معاينة الوقت (تجربة):"
        AppLanguage.URDU -> "وقت کا جائزہ (ڈیمو):"
        AppLanguage.INDONESIAN -> "Pratinjau Waktu (Demo):"
    }

    fun previewLiveStatus(isPreview: Boolean, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> if (isPreview) "Preview Mode" else "Live Time Active"
        AppLanguage.BENGALI -> if (isPreview) "ডেমো প্রিভিউ মোড" else "লাইভ সময় সক্রিয়"
        AppLanguage.ARABIC -> if (isPreview) "وضع المعاينة" else "الوقت المباشر نشط"
        AppLanguage.URDU -> if (isPreview) "پیش نظارہ موڈ" else "لائیو وقت فعال"
        AppLanguage.INDONESIAN -> if (isPreview) "Mode Pratinjau" else "Waktu Langsung Aktif"
    }

    fun liveChipLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Live"
        AppLanguage.BENGALI -> "লাইভ"
        AppLanguage.ARABIC -> "مباشر"
        AppLanguage.URDU -> "لائیو"
        AppLanguage.INDONESIAN -> "Langsung"
    }

    fun duhaWindowName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Ishraq & Duha"
        AppLanguage.BENGALI -> "ইশরাক ও চাশত"
        AppLanguage.ARABIC -> "الإشراق والضحى"
        AppLanguage.URDU -> "اشراق و چاشت"
        AppLanguage.INDONESIAN -> "Syuruq & Dhuha"
    }

    fun duhaWindowRingName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Ishraq\n& Duha"
        AppLanguage.BENGALI -> "ইশরাক\nও চাশত"
        AppLanguage.ARABIC -> "الإشراق\nوالضحى"
        AppLanguage.URDU -> "اشراق\nو چاشت"
        AppLanguage.INDONESIAN -> "Syuruq\n& Dhuha"
    }

    fun duhaWindowArabic(): String = "وقت الضحى"

    fun offlineGpsBadge(cityName: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Offline GPS • $cityName"
        AppLanguage.BENGALI -> "অফলাইন জিপিএস • $cityName"
        AppLanguage.ARABIC -> "GPS محلي • $cityName"
        AppLanguage.URDU -> "آف لائن GPS • $cityName"
        AppLanguage.INDONESIAN -> "GPS Offline • $cityName"
    }

    fun qiblaTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Qibla Compass"
        AppLanguage.BENGALI -> "কিবলা কম্পাস"
        AppLanguage.ARABIC -> "بوصلة القبلة"
        AppLanguage.URDU -> "قبلہ کمپاس"
        AppLanguage.INDONESIAN -> "Kompas Kiblat"
    }

    fun qiblaSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Hold device flat and align the cyan Kaaba needle"
        AppLanguage.BENGALI -> "ফোনটি সমতলে রেখে তীরটি কাবার দিকে মেলান"
        AppLanguage.ARABIC -> "أمسك الجهاز بشكل مستوٍ وحاذِ مؤشر الكعبة"
        AppLanguage.URDU -> "فون کو ہموار رکھیں اور کعبہ کی سوئی سیدھ میں لائیں"
        AppLanguage.INDONESIAN -> "Pegang ponsel datar dan sejajarkan penunjuk Ka'bah"
    }

    fun qiblaAlignedBanner(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Aligned toward the Qibla"
        AppLanguage.BENGALI -> "আপনি সঠিক কিবলামুখী আছেন"
        AppLanguage.ARABIC -> "أنت متجه نحو القبلة بدقة"
        AppLanguage.URDU -> "آپ بالکل قبلہ رخ ہیں"
        AppLanguage.INDONESIAN -> "Sudah menghadap arah Kiblat"
    }

    fun qiblaAngleLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Qibla Bearing"
        AppLanguage.BENGALI -> "কিবলা কোণ"
        AppLanguage.ARABIC -> "زاوية القبلة"
        AppLanguage.URDU -> "سمتِ قبلہ"
        AppLanguage.INDONESIAN -> "Arah Kiblat"
    }

    fun deviceHeadingLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Heading"
        AppLanguage.BENGALI -> "ডিভাইস দিক"
        AppLanguage.ARABIC -> "اتجاه الجهاز"
        AppLanguage.URDU -> "جهاز کا رخ"
        AppLanguage.INDONESIAN -> "Arah Ponsel"
    }

    fun distanceToMakkahLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Distance to Makkah"
        AppLanguage.BENGALI -> "মক্কার দূরত্ব"
        AppLanguage.ARABIC -> "المسافة إلى مكة"
        AppLanguage.URDU -> "مکہ کا فاصلہ"
        AppLanguage.INDONESIAN -> "Jarak ke Makkah"
    }

    fun kmUnit(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH,
        AppLanguage.INDONESIAN -> "km"
        AppLanguage.BENGALI -> "কি.মি."
        AppLanguage.ARABIC -> "كم"
        AppLanguage.URDU -> "کلومیٹر"
    }

    fun sensorAccuracyLabel(accuracy: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> when (accuracy) {
            3 -> "Sensor: High accuracy"
            2 -> "Sensor: Medium"
            else -> "Calibration needed (move in figure-8)"
        }
        AppLanguage.BENGALI -> when (accuracy) {
            3 -> "সেন্সর: উচ্চ নির্ভুলতা"
            2 -> "সেন্সর: মাঝারি"
            else -> "সেন্সর ক্যালিব্রেশন প্রয়োজন (৮ আকৃতিতে ঘোরান)"
        }
        AppLanguage.ARABIC -> when (accuracy) {
            3 -> "المستشعر: دقة عالية"
            2 -> "المستشعر: دقة متوسطة"
            else -> "تحتاج البوصلة إلى معايرة (حرّك الهاتف على شكل 8)"
        }
        AppLanguage.URDU -> when (accuracy) {
            3 -> "سینسر: اعلیٰ درستگی"
            2 -> "سینسر: درمیانی"
            else -> "کیلیبریشن درکار ہے (فون کو 8 کی شکل میں گھمائیں)"
        }
        AppLanguage.INDONESIAN -> when (accuracy) {
            3 -> "Sensor: Akurasi tinggi"
            2 -> "Sensor: Sedang"
            else -> "Perlu kalibrasi (gerakkan membentuk angka 8)"
        }
    }

    fun noMagnetometerNotice(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "No magnetic compass sensor detected on this device. True Qibla bearing is shown below."
        AppLanguage.BENGALI -> "এই ডিভাইসে ম্যাগনেটিক কম্পাস সেন্সর নেই। নিচে সঠিক কিবলা কোণ দেখানো হচ্ছে।"
        AppLanguage.ARABIC -> "لا يوجد مستشعر بوصلة مغناطيسية في هذا الجهاز. زاوية القبلة الحقيقية معروضة أدناه."
        AppLanguage.URDU -> "اس ڈیوائس میں مقناطیسی کمپاس سینسر موجود نہیں ہے۔ نیچے درست سمتِ قبلہ دکھائی گئی ہے۔"
        AppLanguage.INDONESIAN -> "Sensor kompas magnetik tidak terdeteksi di perangkat ini. Arah Kiblat ditampilkan di bawah."
    }

    fun cardinalN(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "উ"
        AppLanguage.ARABIC,
        AppLanguage.URDU -> "ش"
        AppLanguage.INDONESIAN -> "U"
        AppLanguage.ENGLISH -> "N"
    }

    fun cardinalE(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "পূ"
        AppLanguage.ARABIC -> "شر"
        AppLanguage.URDU -> "م"
        AppLanguage.INDONESIAN -> "T"
        AppLanguage.ENGLISH -> "E"
    }

    fun cardinalS(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "দ"
        AppLanguage.ARABIC,
        AppLanguage.URDU -> "ج"
        AppLanguage.ENGLISH,
        AppLanguage.INDONESIAN -> "S"
    }

    fun cardinalW(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "প"
        AppLanguage.ARABIC -> "غ"
        AppLanguage.URDU -> "مغ"
        AppLanguage.INDONESIAN -> "B"
        AppLanguage.ENGLISH -> "W"
    }

    fun locationSectionTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Location (Offline GPS)"
        AppLanguage.BENGALI -> "অবস্থান (অফলাইন জিপিএস)"
        AppLanguage.ARABIC -> "الموقع (GPS دون إنترنت)"
        AppLanguage.URDU -> "مقام (آف لائن GPS)"
        AppLanguage.INDONESIAN -> "Lokasi (GPS Offline)"
    }

    fun detectGpsLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Detect via GPS"
        AppLanguage.BENGALI -> "জিপিএস দিয়ে অবস্থান নিন"
        AppLanguage.ARABIC -> "تحديد عبر GPS"
        AppLanguage.URDU -> "GPS سے مقام معلوم کریں"
        AppLanguage.INDONESIAN -> "Deteksi GPS"
    }

    fun chooseCityLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Select City"
        AppLanguage.BENGALI -> "শহর নির্বাচন করুন"
        AppLanguage.ARABIC -> "اختر المدينة"
        AppLanguage.URDU -> "شہر منتخب کریں"
        AppLanguage.INDONESIAN -> "Pilih Kota"
    }

    fun searchCityHint(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search city or country..."
        AppLanguage.BENGALI -> "শহর বা দেশ খুঁজুন..."
        AppLanguage.ARABIC -> "ابحث عن مدينة أو دولة..."
        AppLanguage.URDU -> "شہر یا ملک تلاش کریں..."
        AppLanguage.INDONESIAN -> "Cari kota atau negara..."
    }

    fun gpsUpdatedStatus(cityName: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Offline GPS updated: $cityName"
        AppLanguage.BENGALI -> "অফলাইন জিপিএস অবস্থান আপডেট হয়েছে: $cityName"
        AppLanguage.ARABIC -> "تم تحديث موقع GPS المحلي: $cityName"
        AppLanguage.URDU -> "آف لائن GPS مقام اپڈیٹ ہو گیا: $cityName"
        AppLanguage.INDONESIAN -> "GPS Offline diperbarui: $cityName"
    }

    fun gpsUnavailableStatus(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "GPS signal unavailable; please enable GPS or select a city."
        AppLanguage.BENGALI -> "জিপিএস সিগন্যাল পাওয়া যায়নি; অনুগ্রহ করে জিপিএস চালু করুন বা শহর নির্বাচন করুন।"
        AppLanguage.ARABIC -> "إشارة GPS غير متوفرة؛ يرجى تفعيل الموقع أو اختيار مدينة."
        AppLanguage.URDU -> "GPS سگنل دستیاب نہیں؛ براہِ کرم GPS آن کریں یا شہر منتخب کریں۔"
        AppLanguage.INDONESIAN -> "Sinyal GPS tidak tersedia; aktifkan GPS atau pilih kota."
    }

    fun calculationSectionTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Calculation Settings"
        AppLanguage.BENGALI -> "হিসাবের পদ্ধতি"
        AppLanguage.ARABIC -> "إعدادات الحساب"
        AppLanguage.URDU -> "حساب کا طریقہ"
        AppLanguage.INDONESIAN -> "Metode Perhitungan"
    }

    fun methodLabel(method: CalculationMethod, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> when (method) {
            CalculationMethod.KARACHI -> "Univ. of Islamic Sciences, Karachi"
            CalculationMethod.MWL -> "Muslim World League (MWL)"
            CalculationMethod.ISNA -> "ISNA (North America)"
            CalculationMethod.UMM_AL_QURA -> "Umm Al-Qura, Makkah"
            CalculationMethod.EGYPT -> "Egyptian General Authority"
        }
        AppLanguage.BENGALI -> when (method) {
            CalculationMethod.KARACHI -> "করাচি বিশ্ববিদ্যালয় (বাংলাদেশ ও উপমহাদেশ)"
            CalculationMethod.MWL -> "মুসলিম ওয়ার্ল্ড লিগ (MWL)"
            CalculationMethod.ISNA -> "উত্তর আমেরিকা (ISNA)"
            CalculationMethod.UMM_AL_QURA -> "উম্মুল কুরা, মক্কা"
            CalculationMethod.EGYPT -> "মিশরীয় সাধারণ কর্তৃপক্ষ"
        }
        AppLanguage.ARABIC -> when (method) {
            CalculationMethod.KARACHI -> "جامعة العلوم الإسلامية، كراتشي"
            CalculationMethod.MWL -> "رابطة العالم الإسلامي (MWL)"
            CalculationMethod.ISNA -> "الجمعية الإسلامية لأمريكا الشمالية (ISNA)"
            CalculationMethod.UMM_AL_QURA -> "أم القرى، مكة المكرمة"
            CalculationMethod.EGYPT -> "الهيئة المصرية العامة للمساحة"
        }
        AppLanguage.URDU -> when (method) {
            CalculationMethod.KARACHI -> "جامعۃ العلوم الاسلامیہ، کراچی"
            CalculationMethod.MWL -> "رابطہ عالمِ اسلامی (MWL)"
            CalculationMethod.ISNA -> "شمالی امریکہ (ISNA)"
            CalculationMethod.UMM_AL_QURA -> "ام القریٰ، مکہ مکرمہ"
            CalculationMethod.EGYPT -> "مصری جنرل اتھارٹی"
        }
        AppLanguage.INDONESIAN -> when (method) {
            CalculationMethod.KARACHI -> "Univ. Ilmu Islam, Karachi"
            CalculationMethod.MWL -> "Liga Dunia Muslim (MWL)"
            CalculationMethod.ISNA -> "ISNA (Amerika Utara)"
            CalculationMethod.UMM_AL_QURA -> "Umm Al-Qura, Makkah"
            CalculationMethod.EGYPT -> "Otoritas Umum Mesir"
        }
    }

    fun juristicLabel(method: JuristicMethod, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> when (method) {
            JuristicMethod.HANAFI -> "Hanafi (2x shadow)"
            JuristicMethod.SHAFI -> "Shafi'i (1x shadow)"
            JuristicMethod.MALIKI -> "Maliki (1x shadow)"
            JuristicMethod.HANBALI -> "Hanbali (1x shadow)"
        }
        AppLanguage.BENGALI -> when (method) {
            JuristicMethod.HANAFI -> "হানাফি (২x ছায়া)"
            JuristicMethod.SHAFI -> "শাফেয়ী (১x ছায়া)"
            JuristicMethod.MALIKI -> "মালিকী (১x ছায়া)"
            JuristicMethod.HANBALI -> "হাম্বলী (১x ছায়া)"
        }
        AppLanguage.ARABIC -> when (method) {
            JuristicMethod.HANAFI -> "الحنفي (مثلا الظل)"
            JuristicMethod.SHAFI -> "الشافعي (مثل الظل)"
            JuristicMethod.MALIKI -> "المالكي (مثل الظل)"
            JuristicMethod.HANBALI -> "الحنبلي (مثل الظل)"
        }
        AppLanguage.URDU -> when (method) {
            JuristicMethod.HANAFI -> "حنفی (دوگنا سایہ)"
            JuristicMethod.SHAFI -> "شافعی (یکساں سایہ)"
            JuristicMethod.MALIKI -> "مالکی (یکساں سایہ)"
            JuristicMethod.HANBALI -> "حنبلی (یکساں سایہ)"
        }
        AppLanguage.INDONESIAN -> when (method) {
            JuristicMethod.HANAFI -> "Hanafi (2x bayangan)"
            JuristicMethod.SHAFI -> "Syafi'i (1x bayangan)"
            JuristicMethod.MALIKI -> "Maliki (1x bayangan)"
            JuristicMethod.HANBALI -> "Hanbali (1x bayangan)"
        }
    }

    fun notificationsSectionTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Adhan & Notifications"
        AppLanguage.BENGALI -> "আজান ও নোটিফিকেশন"
        AppLanguage.ARABIC -> "الأذان والإشعارات"
        AppLanguage.URDU -> "اذان اور اطلاعات"
        AppLanguage.INDONESIAN -> "Adzan & Notifikasi"
    }

    fun adhanSoundTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Adhan Chime Sound"
        AppLanguage.BENGALI -> "আজানের ধ্বনি"
        AppLanguage.ARABIC -> "صوت تنبيه الأذان"
        AppLanguage.URDU -> "اذان کی آواز"
        AppLanguage.INDONESIAN -> "Suara Panggilan Adzan"
    }

    fun adhanSoundDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Play gentle Adhan chime when prayer begins"
        AppLanguage.BENGALI -> "ওয়াক্ত শুরু হলে প্রশান্তিদায়ক আজান ধ্বনি বাজবে"
        AppLanguage.ARABIC -> "تشغيل تنبيه هادئ عند دخول وقت الصلاة"
        AppLanguage.URDU -> "نماز کا وقت شروع ہونے پر پرسکون اذان کی آواز بجائیں"
        AppLanguage.INDONESIAN -> "Putar suara lembut saat waktu sholat tiba"
    }

    fun reminderOffsetTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Pre-Prayer Reminder"
        AppLanguage.BENGALI -> "পূর্ব-সতর্কতা রিমাইন্ডার"
        AppLanguage.ARABIC -> "تذكير قبل الصلاة"
        AppLanguage.URDU -> "نماز سے قبل یاددہانی"
        AppLanguage.INDONESIAN -> "Pengingat Sebelum Sholat"
    }

    fun reminderOptionLabel(minutes: Int, lang: AppLanguage): String = when {
        minutes == 0 -> when (lang) {
            AppLanguage.ENGLISH -> "Off"
            AppLanguage.BENGALI -> "বন্ধ"
            AppLanguage.ARABIC -> "إيقاف"
            AppLanguage.URDU -> "بند"
            AppLanguage.INDONESIAN -> "Mati"
        }
        else -> when (lang) {
            AppLanguage.ENGLISH -> "$minutes min before"
            AppLanguage.BENGALI -> "${toLocalizedDigits(minutes.toString(), lang)} মিনিট আগে"
            AppLanguage.ARABIC -> "قبل $minutes د"
            AppLanguage.URDU -> "$minutes منٹ پہلے"
            AppLanguage.INDONESIAN -> "$minutes mnt sebelumnya"
        }
    }

    fun testAdhanButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Test Adhan Notification"
        AppLanguage.BENGALI -> "আজান নোটিফিকেশন পরীক্ষা করুন"
        AppLanguage.ARABIC -> "اختبار إشعار الأذان"
        AppLanguage.URDU -> "اذان نوٹیفکیشن ٹیسٹ کریں"
        AppLanguage.INDONESIAN -> "Uji Notifikasi Adzan"
    }

    fun notificationPermissionPrompt(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow notifications to receive Adhan alerts"
        AppLanguage.BENGALI -> "আজানের অ্যালার্ট পেতে নোটিফিকেশন অনুমতি দিন"
        AppLanguage.ARABIC -> "اسمح بالإشعارات لتلقي تنبيهات الأذان"
        AppLanguage.URDU -> "اذان کی اطلاعات کے لیے نوٹیفکیشن کی اجازت دیں"
        AppLanguage.INDONESIAN -> "Izinkan notifikasi untuk menerima pengingat Adzan"
    }

    fun allowButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow"
        AppLanguage.BENGALI -> "অনুমতি দিন"
        AppLanguage.ARABIC -> "سماح"
        AppLanguage.URDU -> "اجازت دیں"
        AppLanguage.INDONESIAN -> "Izinkan"
    }

    fun languageTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Language"
        AppLanguage.BENGALI -> "ভাষা (Language)"
        AppLanguage.ARABIC -> "اللغة (Language)"
        AppLanguage.URDU -> "زبان (Language)"
        AppLanguage.INDONESIAN -> "Bahasa (Language)"
    }

    fun appearanceTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Appearance"
        AppLanguage.BENGALI -> "থিম"
        AppLanguage.ARABIC -> "المظهر"
        AppLanguage.URDU -> "تھیم"
        AppLanguage.INDONESIAN -> "Tampilan"
    }

    fun themeLabel(pref: ThemePreference, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> when (pref) {
            ThemePreference.SYSTEM -> "System"
            ThemePreference.DARK -> "Deep Navy"
            ThemePreference.BLACK -> "Black"
            ThemePreference.DARK_TEAL -> "Dark Teal"
            ThemePreference.DARK_PURPLE -> "Dark Purple"
            ThemePreference.LIGHT -> "Light"
        }
        AppLanguage.BENGALI -> when (pref) {
            ThemePreference.SYSTEM -> "সিস্টেম"
            ThemePreference.DARK -> "ডিপ নেভি"
            ThemePreference.BLACK -> "ব্ল্যাক"
            ThemePreference.DARK_TEAL -> "ডার্ক টিল"
            ThemePreference.DARK_PURPLE -> "ডার্ক পার্পল"
            ThemePreference.LIGHT -> "আলো"
        }
        AppLanguage.ARABIC -> when (pref) {
            ThemePreference.SYSTEM -> "النظام"
            ThemePreference.DARK -> "كحلي داكن"
            ThemePreference.BLACK -> "أسود"
            ThemePreference.DARK_TEAL -> "تركوازي داكن"
            ThemePreference.DARK_PURPLE -> "بنفسجي داكن"
            ThemePreference.LIGHT -> "فاتح"
        }
        AppLanguage.URDU -> when (pref) {
            ThemePreference.SYSTEM -> "سسٹم"
            ThemePreference.DARK -> "گہرا نیوی"
            ThemePreference.BLACK -> "بلیک"
            ThemePreference.DARK_TEAL -> "ڈارک ٹیل"
            ThemePreference.DARK_PURPLE -> "ڈارک پرپل"
            ThemePreference.LIGHT -> "روشن"
        }
        AppLanguage.INDONESIAN -> when (pref) {
            ThemePreference.SYSTEM -> "Sistem"
            ThemePreference.DARK -> "Biru Tua"
            ThemePreference.BLACK -> "Hitam"
            ThemePreference.DARK_TEAL -> "Teal Gelap"
            ThemePreference.DARK_PURPLE -> "Ungu Gelap"
            ThemePreference.LIGHT -> "Terang"
        }
    }

    fun keepScreenOnTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Always Keep Screen On"
        AppLanguage.BENGALI -> "স্ক্রিন সবসময় চালু রাখুন"
        AppLanguage.ARABIC -> "إبقاء الشاشة قيد التشغيل"
        AppLanguage.URDU -> "اسکرین ہمیشہ آن رکھیں"
        AppLanguage.INDONESIAN -> "Layar Selalu Menyala"
    }

    fun keepScreenOnDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Prevent the screen from turning off while the app is open"
        AppLanguage.BENGALI -> "অ্যাপ চালু থাকা অবস্থায় স্ক্রিন স্বয়ংক্রিয়ভাবে বন্ধ হবে না"
        AppLanguage.ARABIC -> "منع إطفاء الشاشة تلقائيًا أثناء فتح التطبيق"
        AppLanguage.URDU -> "ایپ کھلی ہونے کے دوران اسکرین خودکار بند نہیں ہوگی"
        AppLanguage.INDONESIAN -> "Mencegah layar mati otomatis saat aplikasi dibuka"
    }

    fun hijriAdjustmentTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Hijri Date Adjustment"
        AppLanguage.BENGALI -> "হিজরি তারিখ সমন্বয়"
        AppLanguage.ARABIC -> "تعديل التاريخ الهجري"
        AppLanguage.URDU -> "ہجری تاریخ کی ترتیب"
        AppLanguage.INDONESIAN -> "Penyesuaian Tanggal Hijriah"
    }

    fun openSourceTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open Source & GNU GPL v3"
        AppLanguage.BENGALI -> "ওপেনসোর্স ও লাইসেন্স (GNU GPL v3)"
        AppLanguage.ARABIC -> "مفتوح المصدر • GNU GPL v3"
        AppLanguage.URDU -> "اوپن سورس اور GNU GPL v3"
        AppLanguage.INDONESIAN -> "Sumber Terbuka & GNU GPL v3"
    }

    fun aboutSectionTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "About"
        AppLanguage.BENGALI -> "সম্পর্কে (About)"
        AppLanguage.ARABIC -> "حول التطبيق"
        AppLanguage.URDU -> "ایپ کے بارے میں"
        AppLanguage.INDONESIAN -> "Tentang"
    }

    fun aboutTagline(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Built for the sake of Allah"
        AppLanguage.BENGALI -> "আল্লাহর সন্তুষ্টির উদ্দেশ্যে নির্মিত"
        AppLanguage.ARABIC -> "صُمِّمَ ابتغاءَ وجه الله"
        AppLanguage.URDU -> "اللہ کی رضا کے لیے بنایا گیا"
        AppLanguage.INDONESIAN -> "Dibuat karena Allah semata"
    }

    fun aboutDescription(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Salat is a 100% offline, privacy-focused, and completely ad-free prayer times application. It is free and open-source software licensed under the GNU General Public License v3.0 (GPLv3)—designed to remain open, secure, and free."
        AppLanguage.BENGALI -> "Salat একটি ১০০% অফলাইন, গোপনীয়তা-বান্ধব এবং সম্পূর্ণ বিজ্ঞাপনমুক্ত নামাজের সময় অ্যাপ। এটি GNU General Public License v3.0 (GPLv3)-এর অধীনে প্রকাশিত একটি মুক্ত ও ওপেনসোর্স সফটওয়্যার।"
        AppLanguage.ARABIC -> "تطبيق Salat لمواقيت الصلاة والقبلة يعمل دون إنترنت بنسبة 100% مع الحفاظ التام على الخصوصية ودون أي إعلانات. برنامج مجاني ومفتوح المصدر بموجب رخصة GNU GPL v3.0."
        AppLanguage.URDU -> "Salat ایک 100% آف لائن، رازداری کا محافظ اور مکمل طور پر اشتہارات سے پاک اوقاتِ نماز اور قبلہ ایپ ہے۔ یہ GNU GPL v3.0 کے تحت آزاد اور اوپن سورس سافٹ ویئر ہے۔"
        AppLanguage.INDONESIAN -> "Salat adalah aplikasi jadwal sholat dan kiblat 100% offline, menjaga privasi, dan sepenuhnya bebas iklan. Perangkat lunak gratis dan sumber terbuka di bawah lisensi GNU GPL v3.0."
    }

    fun appVersionLabel(versionName: String, versionCode: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Version $versionName (Build $versionCode)"
        AppLanguage.BENGALI -> "সংস্করণ $versionName (বিল্ড $versionCode)"
        AppLanguage.ARABIC -> "الإصدار $versionName (البناء $versionCode)"
        AppLanguage.URDU -> "ورژن $versionName (بلڈ $versionCode)"
        AppLanguage.INDONESIAN -> "Versi $versionName (Build $versionCode)"
    }

    fun checkForUpdatesLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Check for Updates"
        AppLanguage.BENGALI -> "আপডেট চেক করুন"
        AppLanguage.ARABIC -> "التحقق من التحديثات"
        AppLanguage.URDU -> "اپڈیٹس چیک کریں"
        AppLanguage.INDONESIAN -> "Periksa Pembaruan"
    }

    fun checkingForUpdates(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Checking for updates..."
        AppLanguage.BENGALI -> "আপডেট খোঁজা হচ্ছে..."
        AppLanguage.ARABIC -> "جارٍ التحقق من التحديثات..."
        AppLanguage.URDU -> "اپڈیٹس چیک کی جا رہی ہیں..."
        AppLanguage.INDONESIAN -> "Memeriksa pembaruan..."
    }

    fun upToDateStatus(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "You're using the latest version"
        AppLanguage.BENGALI -> "আপনি সর্বশেষ সংস্করণ ব্যবহার করছেন"
        AppLanguage.ARABIC -> "أنت تستخدم أحدث إصدار"
        AppLanguage.URDU -> "آپ تازہ ترین ورژن استعمال کر رہے ہیں"
        AppLanguage.INDONESIAN -> "Anda menggunakan versi terbaru"
    }

    fun updateAvailableTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Update Available"
        AppLanguage.BENGALI -> "নতুন আপডেট পাওয়া গেছে"
        AppLanguage.ARABIC -> "يتوفر تحديث جديد"
        AppLanguage.URDU -> "نیا اپڈیٹ دستیاب ہے"
        AppLanguage.INDONESIAN -> "Pembaruan Tersedia"
    }

    fun updateAvailableStatus(version: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "New version $version is available"
        AppLanguage.BENGALI -> "নতুন সংস্করণ $version পাওয়া গেছে"
        AppLanguage.ARABIC -> "الإصدار الجديد $version متاح الآن"
        AppLanguage.URDU -> "نیا ورژن $version دستیاب ہے"
        AppLanguage.INDONESIAN -> "Versi baru $version tersedia"
    }

    fun noReleaseYetStatus(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "No published releases found yet"
        AppLanguage.BENGALI -> "এখনো কোনো রিলিজ পাওয়া যায়নি"
        AppLanguage.ARABIC -> "لم يتم العثور على إصدارات منشورة بعد"
        AppLanguage.URDU -> "ابھی کوئی ریلیز شائع نہیں ہوئی"
        AppLanguage.INDONESIAN -> "Belum ada rilis yang dipublikasikan"
    }

    fun updateOfflineStatus(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Connect to the internet to check for updates"
        AppLanguage.BENGALI -> "আপডেট চেক করতে ইন্টারনেটে যুক্ত হোন"
        AppLanguage.ARABIC -> "اتصل بالإنترنت للتحقق من التحديثات"
        AppLanguage.URDU -> "اپڈیٹ چیک کرنے کے لیے انٹرنیٹ سے منسلک ہوں"
        AppLanguage.INDONESIAN -> "Hubungkan ke internet untuk memeriksa pembaruan"
    }

    fun updateErrorStatus(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Couldn't check for updates. Try again later."
        AppLanguage.BENGALI -> "আপডেট চেক করা যায়নি। পরে আবার চেষ্টা করুন।"
        AppLanguage.ARABIC -> "تعذر التحقق من التحديثات. حاول لاحقًا."
        AppLanguage.URDU -> "اپڈیٹ چیک نہ ہو سکا۔ بعد میں دوبارہ کوشش کریں۔"
        AppLanguage.INDONESIAN -> "Gagal memeriksa pembaruan. Coba lagi nanti."
    }

    fun updateDownloadErrorStatus(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Download failed. Please retry or open in browser."
        AppLanguage.BENGALI -> "ডাউনলোড ব্যর্থ হয়েছে। আবার চেষ্টা করুন অথবা ব্রাউজারে খুলুন।"
        AppLanguage.ARABIC -> "فشل التنزيل. أعد المحاولة أو افتح الصفحة في المتصفح."
        AppLanguage.URDU -> "ڈاؤن لوڈ ناکام ہو گیا۔ دوبارہ کوشش کریں یا براؤزر میں کھولیں۔"
        AppLanguage.INDONESIAN -> "Unduhan gagal. Coba lagi atau buka di browser."
    }

    fun updateNowButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Update Now"
        AppLanguage.BENGALI -> "আপডেট করুন"
        AppLanguage.ARABIC -> "تحديث الآن"
        AppLanguage.URDU -> "ابھی اپڈیٹ کریں"
        AppLanguage.INDONESIAN -> "Perbarui Sekarang"
    }

    fun installUpdateButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Install"
        AppLanguage.BENGALI -> "ইন্সটল করুন"
        AppLanguage.ARABIC -> "تثبيت"
        AppLanguage.URDU -> "انسٹال کریں"
        AppLanguage.INDONESIAN -> "Pasang"
    }

    fun laterButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Later"
        AppLanguage.BENGALI -> "পরে"
        AppLanguage.ARABIC -> "لاحقًا"
        AppLanguage.URDU -> "بعد میں"
        AppLanguage.INDONESIAN -> "Nanti"
    }

    fun downloadingUpdate(percent: Int, lang: AppLanguage): String = if (percent in 0..100) {
        when (lang) {
            AppLanguage.ENGLISH -> "Downloading update... $percent%"
            AppLanguage.BENGALI -> "আপডেট ডাউনলোড হচ্ছে... ${toLocalizedDigits(percent.toString(), lang)}%"
            AppLanguage.ARABIC -> "جارٍ تنزيل التحديث... $percent%"
            AppLanguage.URDU -> "اپڈیٹ ڈاؤن لوڈ ہو رہا ہے... $percent%"
            AppLanguage.INDONESIAN -> "Mengunduh pembaruan... $percent%"
        }
    } else {
        when (lang) {
            AppLanguage.ENGLISH -> "Downloading update..."
            AppLanguage.BENGALI -> "আপডেট ডাউনলোড হচ্ছে..."
            AppLanguage.ARABIC -> "جارٍ تنزيل التحديث..."
            AppLanguage.URDU -> "اپڈیٹ ڈاؤن لوڈ ہو رہا ہے..."
            AppLanguage.INDONESIAN -> "Mengunduh pembaruan..."
        }
    }

    fun openInBrowserButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open in Browser"
        AppLanguage.BENGALI -> "ব্রাউজারে খুলুন"
        AppLanguage.ARABIC -> "فتح في المتصفح"
        AppLanguage.URDU -> "براؤزر میں کھولیں"
        AppLanguage.INDONESIAN -> "Buka di Browser"
    }

    fun installPermissionPrompt(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Please allow \"Install unknown apps\" for Salat to finish installing the update."
        AppLanguage.BENGALI -> "আপডেটটি ইন্সটল করতে সেটিংস থেকে Salat-কে \"অজানা উৎস থেকে অ্যাপ ইন্সটল\"-এর অনুমতি দিন।"
        AppLanguage.ARABIC -> "يرجى السماح لتطبيق Salat بتثبيت التطبيقات غير المعروفة لإكمال التحديث."
        AppLanguage.URDU -> "اپڈیٹ انسٹال کرنے کے لیے Salat کو \"نامعلوم ذرائع سے انسٹال\" کی اجازت دیں۔"
        AppLanguage.INDONESIAN -> "Izinkan \"Pasang aplikasi tidak dikenal\" untuk Salat agar dapat menyelesaikan pembaruan."
    }

    fun openSettingsButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open Settings"
        AppLanguage.BENGALI -> "সেটিংস খুলুন"
        AppLanguage.ARABIC -> "فتح الإعدادات"
        AppLanguage.URDU -> "ترتیبات کھولیں"
        AppLanguage.INDONESIAN -> "Buka Pengaturan"
    }

    fun releaseNotesTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "What's New"
        AppLanguage.BENGALI -> "নতুন যা যুক্ত হয়েছে"
        AppLanguage.ARABIC -> "ما الجديد"
        AppLanguage.URDU -> "نئی تبدیلیاں"
        AppLanguage.INDONESIAN -> "Yang Baru"
    }

    fun versionChangeLabel(current: String, target: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "$current  →  $target"
        AppLanguage.BENGALI -> "$current  →  $target"
        AppLanguage.ARABIC -> "$current  ←  $target"
        AppLanguage.URDU -> "$current  ←  $target"
        AppLanguage.INDONESIAN -> "$current  →  $target"
    }

    fun noApkAssetNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open the GitHub release page to download the latest APK."
        AppLanguage.BENGALI -> "নতুন APK ডাউনলোড করতে গিটহাব রিলিজ পেজ খুলুন।"
        AppLanguage.ARABIC -> "افتح صفحة الإصدار على GitHub لتنزيل أحدث ملف APK."
        AppLanguage.URDU -> "تازہ ترین APK ڈاؤن لوڈ کرنے کے لیے GitHub ریلیز صفحہ کھولیں۔"
        AppLanguage.INDONESIAN -> "Buka halaman rilis GitHub untuk mengunduh APK terbaru."
    }

    fun readyToInstallLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Update downloaded and ready to install."
        AppLanguage.BENGALI -> "আপডেট ডাউনলোড সম্পন্ন, ইন্সটল করতে প্রস্তুত।"
        AppLanguage.ARABIC -> "اكتمل تنزيل التحديث وهو جاهز للتثبيت."
        AppLanguage.URDU -> "اپڈیٹ ڈاؤن لوڈ ہو گیا ہے اور انسٹال کے لیے تیار ہے۔"
        AppLanguage.INDONESIAN -> "Pembaruan selesai diunduh dan siap dipasang."
    }

    fun adhanPrayersTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Adhan Alert Waqts"
        AppLanguage.BENGALI -> "আজানের ওয়াক্ত নির্বাচন"
        AppLanguage.ARABIC -> "صلوات تنبيه الأذان"
        AppLanguage.URDU -> "اذان الرٹ کے اوقات"
        AppLanguage.INDONESIAN -> "Notifikasi Waktu Adzan"
    }

    fun closeLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Close"
        AppLanguage.BENGALI -> "বন্ধ করুন"
        AppLanguage.ARABIC -> "إغلاق"
        AppLanguage.URDU -> "بند کریں"
        AppLanguage.INDONESIAN -> "Tutup"
    }

    fun adhanNotifTitle(prayer: PrayerType, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Time for ${prayerShortName(prayer, lang)} Prayer"
        AppLanguage.BENGALI -> "${prayerShortName(prayer, lang)}-এর ওয়াক্ত শুরু হয়েছে"
        AppLanguage.ARABIC -> "حان الآن وقت صلاة ${prayerShortName(prayer, lang)}"
        AppLanguage.URDU -> "${prayerShortName(prayer, lang)} کی نماز کا وقت ہو گیا ہے"
        AppLanguage.INDONESIAN -> "Waktunya Sholat ${prayerShortName(prayer, lang)}"
    }

    fun adhanNotifBody(prayer: PrayerType, city: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Hayya 'alas-Salah — ${prayerShortName(prayer, lang)} has begun in $city."
        AppLanguage.BENGALI -> "হাইয়া আলাস সালাহ — $city-এ ${prayerShortName(prayer, lang)} নামাজের সময় হয়েছে।"
        AppLanguage.ARABIC -> "حي على الصلاة — دخل وقت ${prayerShortName(prayer, lang)} في $city."
        AppLanguage.URDU -> "حی علی الصلاۃ — $city میں ${prayerShortName(prayer, lang)} کا وقت شروع ہو گیا ہے۔"
        AppLanguage.INDONESIAN -> "Hayya 'alas-Salah — Waktu ${prayerShortName(prayer, lang)} telah tiba di $city."
    }

    fun reminderNotifTitle(prayer: PrayerType, minutes: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "${prayerShortName(prayer, lang)} in $minutes minutes"
        AppLanguage.BENGALI -> "${toLocalizedDigits(minutes.toString(), lang)} মিনিট পর ${prayerShortName(prayer, lang)}"
        AppLanguage.ARABIC -> "تبقى $minutes دقيقة على ${prayerShortName(prayer, lang)}"
        AppLanguage.URDU -> "${prayerShortName(prayer, lang)} میں $minutes منٹ باقی ہیں"
        AppLanguage.INDONESIAN -> "$minutes menit lagi menuju ${prayerShortName(prayer, lang)}"
    }

    fun reminderNotifBody(city: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Prepare for prayer ($city)."
        AppLanguage.BENGALI -> "নামাজের প্রস্তুতি নিন ($city)।"
        AppLanguage.ARABIC -> "استعد للصلاة ($city)."
        AppLanguage.URDU -> "نماز کی تیاری کریں ($city)۔"
        AppLanguage.INDONESIAN -> "Bersiap untuk sholat ($city)."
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
        val compact = formatCompactTime(millis, timeZone, lang)
        val period = when (lang) {
            AppLanguage.BENGALI -> when {
                hrs24 in 4..5 -> "ভোর"
                hrs24 in 6..11 -> "সকাল"
                hrs24 in 12..14 -> "দুপুর"
                hrs24 in 15..17 -> "বিকাল"
                hrs24 in 18..19 -> "সন্ধ্যা"
                else -> "রাত"
            }
            AppLanguage.ARABIC -> if (hrs24 < 12) "ص" else "م"
            AppLanguage.URDU -> when {
                hrs24 in 4..11 -> "صبح"
                hrs24 in 12..15 -> "دوپہر"
                hrs24 in 16..18 -> "شام"
                else -> "رات"
            }
            AppLanguage.INDONESIAN -> when {
                hrs24 in 4..10 -> "Pagi"
                hrs24 in 11..14 -> "Siang"
                hrs24 in 15..18 -> "Sore"
                else -> "Malam"
            }
            AppLanguage.ENGLISH -> if (hrs24 < 12) "AM" else "PM"
        }
        return "$compact $period"
    }

    fun formatGregorianDate(millis: Long, timeZone: TimeZone, lang: AppLanguage): String {
        val locale = when (lang) {
            AppLanguage.ENGLISH -> Locale.ENGLISH
            AppLanguage.BENGALI -> Locale.Builder().setLanguage("bn").setRegion("BD").build()
            AppLanguage.ARABIC -> Locale.Builder().setLanguage("ar").build()
            AppLanguage.URDU -> Locale.Builder().setLanguage("ur").build()
            AppLanguage.INDONESIAN -> Locale.Builder().setLanguage("id").setRegion("ID").build()
        }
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

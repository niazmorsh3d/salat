package com.example.domain.astronomy

import com.example.domain.model.CityLocation

object PresetCities {
    val defaultCity = CityLocation(
        nameEn = "Dhaka",
        nameBn = "ঢাকা",
        countryEn = "Bangladesh",
        countryBn = "বাংলাদেশ",
        latitude = 23.8103,
        longitude = 90.4125,
        timeZoneId = "Asia/Dhaka"
    )

    val all: List<CityLocation> = listOf(
        defaultCity,
        CityLocation("Chattogram", "চট্টগ্রাম", "Bangladesh", "বাংলাদেশ", 22.3569, 91.7832, "Asia/Dhaka"),
        CityLocation("Sylhet", "সিলেট", "Bangladesh", "বাংলাদেশ", 24.8949, 91.8687, "Asia/Dhaka"),
        CityLocation("Rajshahi", "রাজশাহী", "Bangladesh", "বাংলাদেশ", 24.3745, 88.6042, "Asia/Dhaka"),
        CityLocation("Khulna", "খুলনা", "Bangladesh", "বাংলাদেশ", 22.8456, 89.5403, "Asia/Dhaka"),
        CityLocation("Barishal", "বরিশাল", "Bangladesh", "বাংলাদেশ", 22.7010, 90.3535, "Asia/Dhaka"),
        CityLocation("Rangpur", "রংপুর", "Bangladesh", "বাংলাদেশ", 25.7439, 89.2752, "Asia/Dhaka"),
        CityLocation("Mymensingh", "ময়মনসিংহ", "Bangladesh", "বাংলাদেশ", 24.7471, 90.4203, "Asia/Dhaka"),
        CityLocation("Cumilla", "কুমিল্লা", "Bangladesh", "বাংলাদেশ", 23.4607, 91.1809, "Asia/Dhaka"),
        CityLocation("Bogura", "বগুড়া", "Bangladesh", "বাংলাদেশ", 24.8465, 89.3776, "Asia/Dhaka"),
        CityLocation("Gazipur", "গাজীপুর", "Bangladesh", "বাংলাদেশ", 23.9999, 90.4203, "Asia/Dhaka"),
        CityLocation("Narayanganj", "নারায়ণগঞ্জ", "Bangladesh", "বাংলাদেশ", 23.6238, 90.5000, "Asia/Dhaka"),
        CityLocation("Tangail", "টাঙ্গাইল", "Bangladesh", "বাংলাদেশ", 24.2513, 89.9167, "Asia/Dhaka"),
        CityLocation("Jashore", "যশোর", "Bangladesh", "বাংলাদেশ", 23.1664, 89.2081, "Asia/Dhaka"),
        CityLocation("Dinajpur", "দিনাজপুর", "Bangladesh", "বাংলাদেশ", 25.6217, 88.6355, "Asia/Dhaka"),
        CityLocation("Kushtia", "কুষ্টিয়া", "Bangladesh", "বাংলাদেশ", 23.9013, 89.1205, "Asia/Dhaka"),
        CityLocation("Cox's Bazar", "কক্সবাজার", "Bangladesh", "বাংলাদেশ", 21.4272, 92.0058, "Asia/Dhaka"),
        CityLocation("Kolkata", "কলকাতা", "India", "ভারত", 22.5726, 88.3639, "Asia/Kolkata"),
        CityLocation("Makkah", "মক্কা", "Saudi Arabia", "সৌদি আরব", 21.4225, 39.8262, "Asia/Riyadh"),
        CityLocation("Madinah", "মদিনা", "Saudi Arabia", "সৌদি আরব", 24.4672, 39.6111, "Asia/Riyadh"),
        CityLocation("Istanbul", "ইস্তাম্বুল", "Turkey", "তুরস্ক", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("Cairo", "কায়রো", "Egypt", "মিশর", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("Kuala Lumpur", "কুয়ালালামপুর", "Malaysia", "মালয়েশিয়া", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("Jakarta", "জাকার্তা", "Indonesia", "ইন্দোনেশিয়া", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("Dubai", "দুবাই", "UAE", "সংযুক্ত আরব আমিরাত", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("London", "লন্ডন", "United Kingdom", "যুক্তরাজ্য", 51.5072, -0.1276, "Europe/London"),
        CityLocation("New York", "নিউ ইয়র্ক", "United States", "যুক্তরাষ্ট্র", 40.7128, -74.0060, "America/New_York"),
        CityLocation("Toronto", "টরন্টো", "Canada", "কানাডা", 43.6532, -79.3832, "America/Toronto"),
        CityLocation("Sydney", "সিডনি", "Australia", "অস্ট্রেলিয়া", -33.8688, 151.2093, "Australia/Sydney")
    )
}

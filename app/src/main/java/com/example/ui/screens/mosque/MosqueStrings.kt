package com.example.ui.screens.mosque

import com.example.data.model.AppLanguage

/**
 * Localized strings for the Mosque-Only Finder across
 * English, Urdu (RTL), Arabic (RTL), and Hindi.
 */
internal object MosqueStrings {

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Mosque Finder"
        AppLanguage.URDU -> "مسجد تلاش کریں"
        AppLanguage.ARABIC -> "البحث عن المساجد"
        AppLanguage.HINDI -> "मस्जिद खोजें"
    }

    fun subtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Verified Mosques Only"
        AppLanguage.URDU -> "صرف مستند قریبی مساجد"
        AppLanguage.ARABIC -> "مساجد موثّقة فقط"
        AppLanguage.HINDI -> "केवल सत्यापित मस्जिदें"
    }

    fun searchPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search mosque, area, or city…"
        AppLanguage.URDU -> "مسجد، علاقہ یا شہر تلاش کریں…"
        AppLanguage.ARABIC -> "ابحث عن مسجد أو منطقة أو مدينة…"
        AppLanguage.HINDI -> "मस्जिद, क्षेत्र या शहर खोजें…"
    }

    fun searchButtonCd(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search mosques on map"
        AppLanguage.URDU -> "نقشے پر مساجد تلاش کریں"
        AppLanguage.ARABIC -> "ابحث عن المساجد على الخريطة"
        AppLanguage.HINDI -> "नक्शे पर मस्जिदें खोजें"
    }

    fun clearSearchCd(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Clear search"
        AppLanguage.URDU -> "تلاش صاف کریں"
        AppLanguage.ARABIC -> "مسح البحث"
        AppLanguage.HINDI -> "खोज साफ़ करें"
    }

    fun chipNearbyMosques(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Nearby Mosques"
        AppLanguage.URDU -> "قریبی مساجد"
        AppLanguage.ARABIC -> "المساجد القريبة"
        AppLanguage.HINDI -> "नज़दीकी मस्जिदें"
    }

    fun chipJamiMasjid(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Jami Masjid"
        AppLanguage.URDU -> "جامع مسجد"
        AppLanguage.ARABIC -> "المسجد الجامع"
        AppLanguage.HINDI -> "जामा मस्जिद"
    }

    fun chipMyLocation(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "My GPS"
        AppLanguage.URDU -> "میرا جی پی ایس"
        AppLanguage.ARABIC -> "موقعي GPS"
        AppLanguage.HINDI -> "मेरा GPS"
    }

    fun chipReload(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Reload"
        AppLanguage.URDU -> "ریفریش"
        AppLanguage.ARABIC -> "إعادة التحميل"
        AppLanguage.HINDI -> "रीलोड"
    }

    fun locatingGps(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Finding your current GPS location…"
        AppLanguage.URDU -> "آپ کا موجودہ جی پی ایس مقام حاصل کیا جا رہا ہے…"
        AppLanguage.ARABIC -> "جارٍ تحديد موقعك الحالي عبر GPS…"
        AppLanguage.HINDI -> "आपका वर्तमान GPS स्थान प्राप्त किया जा रहा है…"
    }

    fun searchingMosques(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Finding verified nearby mosques…"
        AppLanguage.URDU -> "قریبی مساجد تلاش کی جا رہی ہیں…"
        AppLanguage.ARABIC -> "جارٍ البحث عن المساجد القريبة…"
        AppLanguage.HINDI -> "नज़दीकी मस्जिदें खोजी जा रही हैं…"
    }

    fun mosquesFoundCount(lang: AppLanguage, count: Int): String = when (lang) {
        AppLanguage.ENGLISH -> if (count == 1) "1 Mosque Found" else "$count Mosques Found"
        AppLanguage.URDU -> "$count قریبی مساجد ملیں"
        AppLanguage.ARABIC -> "تم العثور على $count مسجد"
        AppLanguage.HINDI -> "$count मस्जिदें मिलीं"
    }

    fun noMosquesFoundTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "No nearby mosques found yet"
        AppLanguage.URDU -> "ابھی کوئی قریبی مسجد نہیں ملی"
        AppLanguage.ARABIC -> "لم يتم العثور على مساجد قريبة بعد"
        AppLanguage.HINDI -> "अभी कोई नज़दीकी मस्जिद नहीं मिली"
    }

    fun noMosquesFoundBody(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Tap Nearby Mosques with GPS enabled, or enter your city/area in the search bar above."
        AppLanguage.URDU -> "جی پی ایس آن کر کے قریبی مساجد دبائیں یا اوپر سرچ بار میں اپنا شہر یا علاقہ لکھیں۔"
        AppLanguage.ARABIC -> "اضغط على المساجد القريبة مع تفعيل GPS أو اكتب اسم مدينتك أو منطقتك في شريط البحث أعلاه."
        AppLanguage.HINDI -> "GPS चालू करके नज़दीकी मस्जिदें दबाएँ या ऊपर सर्च बार में अपना शहर या क्षेत्र लिखें।"
    }

    fun routeAction(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Route"
        AppLanguage.URDU -> "راستہ"
        AppLanguage.ARABIC -> "المسار"
        AppLanguage.HINDI -> "रास्ता"
    }

    fun walkMinutesLabel(lang: AppLanguage, minutes: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "~$minutes min walk"
        AppLanguage.URDU -> "تقریباً $minutes منٹ پیدل"
        AppLanguage.ARABIC -> "~$minutes دقيقة مشياً"
        AppLanguage.HINDI -> "~$minutes मिनट पैदल"
    }

    fun jamiBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Jami"
        AppLanguage.URDU -> "جامع"
        AppLanguage.ARABIC -> "جامع"
        AppLanguage.HINDI -> "जामा"
    }

    fun gpsReadyCoords(lang: AppLanguage, coords: String): String = when (lang) {
        AppLanguage.ENGLISH -> "Auto-GPS: $coords"
        AppLanguage.URDU -> "آٹو GPS: $coords"
        AppLanguage.ARABIC -> "GPS مباشر: $coords"
        AppLanguage.HINDI -> "ऑटो GPS: $coords"
    }

    fun liveAutoGpsBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Live Auto-GPS"
        AppLanguage.URDU -> "لائیو آٹو GPS"
        AppLanguage.ARABIC -> "GPS مباشر"
        AppLanguage.HINDI -> "लाइव ऑटो GPS"
    }

    fun permissionBannerText(lang: AppLanguage, wasDenied: Boolean): String = when (lang) {
        AppLanguage.ENGLISH -> if (wasDenied) {
            "Location permission denied. Enable in Settings for nearby mosques, or search any city above."
        } else {
            "Allow Location access to automatically show exact mosques near you."
        }
        AppLanguage.URDU -> if (wasDenied) {
            "لوکیشن کی اجازت بند ہے۔ قریبی مساجد کے لیے سیٹنگز سے آن کریں یا اوپر علاقہ تلاش کریں۔"
        } else {
            "اپنے قریب موجود مساجد دیکھنے کے لیے لوکیشن کی اجازت دیں۔"
        }
        AppLanguage.ARABIC -> if (wasDenied) {
            "تم رفض إذن الموقع. فعّله من الإعدادات للمساجد القريبة أو ابحث عن أي مدينة أعلاه."
        } else {
            "اسمح بالوصول إلى الموقع لعرض المساجد القريبة منك تلقائياً."
        }
        AppLanguage.HINDI -> if (wasDenied) {
            "लोकेशन अनुमति अस्वीकृत है। नज़दीकी मस्जिदों के लिए सेटिंग्स में चालू करें या ऊपर शहर खोजें।"
        } else {
            "अपने पास की मस्जिदें देखने के लिए लोकेशन अनुमति दें।"
        }
    }

    fun allowLocationAction(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow GPS"
        AppLanguage.URDU -> "اجازت دیں"
        AppLanguage.ARABIC -> "السماح"
        AppLanguage.HINDI -> "अनुमति दें"
    }

    fun openSettingsAction(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Settings"
        AppLanguage.URDU -> "سیٹنگز"
        AppLanguage.ARABIC -> "الإعدادات"
        AppLanguage.HINDI -> "सेटिंग्स"
    }

    fun gpsOffBannerText(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "GPS is turned off. Turn on Location for nearby mosques, or search above."
        AppLanguage.URDU -> "جی پی ایس بند ہے۔ قریبی مساجد کے لیے لوکیشن آن کریں یا اوپر تلاش کریں۔"
        AppLanguage.ARABIC -> "خدمة GPS متوقفة. شغّل الموقع لعرض المساجد القريبة أو ابحث أعلاه."
        AppLanguage.HINDI -> "GPS बंद है। नज़दीकी मस्जिदों के लिए लोकेशन चालू करें या ऊपर खोजें।"
    }

    fun locationTimeoutBannerText(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Could not get GPS fix. Tap Retry or search your area above."
        AppLanguage.URDU -> "جی پی ایس سگنل نہیں ملا۔ دوبارہ کوشش کریں یا اوپر علاقہ تلاش کریں۔"
        AppLanguage.ARABIC -> "تعذر الحصول على إشارة GPS. أعد المحاولة أو ابحث عن منطقتك أعلاه."
        AppLanguage.HINDI -> "GPS सिग्नल नहीं मिला। पुनः प्रयास करें या ऊपर अपना क्षेत्र खोजें।"
    }

    fun offlineTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "No Internet Connection"
        AppLanguage.URDU -> "انٹرنیٹ کنکشن دستیاب نہیں"
        AppLanguage.ARABIC -> "لا يوجد اتصال بالإنترنت"
        AppLanguage.HINDI -> "इंटरनेट कनेक्शन नहीं है"
    }

    fun offlineBody(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Mosque Finder needs an active internet connection to load nearby mosques and map tiles. Check Wi-Fi or mobile data and tap Retry."
        AppLanguage.URDU -> "قریبی مساجد اور نقشہ لوڈ کرنے کے لیے انٹرنیٹ کنکشن درکار ہے۔ اپنا وائی فائی یا موبائل ڈیٹا چیک کریں اور دوبارہ کوشش کریں۔"
        AppLanguage.ARABIC -> "يحتاج البحث عن المساجد إلى اتصال بالإنترنت لتحميل المساجد القريبة والخريطة. تحقق من اتصالك وأعد المحاولة."
        AppLanguage.HINDI -> "नज़दीकी मस्जिदें और नक्शा लोड करने के लिए इंटरनेट कनेक्शन आवश्यक है। अपना कनेक्शन जांचें और पुनः प्रयास करें।"
    }

    fun retryAction(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Retry"
        AppLanguage.URDU -> "دوبارہ کوشش"
        AppLanguage.ARABIC -> "إعادة المحاولة"
        AppLanguage.HINDI -> "पुनः प्रयास"
    }
}

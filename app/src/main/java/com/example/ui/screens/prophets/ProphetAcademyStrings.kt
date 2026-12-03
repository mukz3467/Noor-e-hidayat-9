package com.example.ui.screens.prophets

import com.example.data.model.AppLanguage

internal object ProphetAcademyStrings {
    fun t(lang: AppLanguage, en: String, ur: String, ar: String, hi: String): String = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.URDU -> ur
        AppLanguage.ARABIC -> ar
        AppLanguage.HINDI -> hi
    }

    fun academyTitle(lang: AppLanguage) = t(
        lang,
        "Qisas al-Anbiya Learning Academy",
        "قصص الانبیاء لرننگ اکیڈمی",
        "أكاديمية قصص الأنبياء التعليمية",
        "क़िसस अल-अंबिया लर्निंग अकादमी"
    )

    fun academySubtitle(lang: AppLanguage) = t(
        lang,
        "25 Prophets • Digital Study Books • 7 Reference Works • 4 Languages",
        "25 انبیاء • تحقیقی مطالعہ کتب • 7 بین الاقوامی مراجع • 4 زبانیں",
        "٢٥ نبياً • كتب دراسية موثقة • ٧ مراجع معتمدة • ٤ لغات",
        "25 नबी • अध्ययन पुस्तकें • 7 अंतर्राष्ट्रीय संदर्भ • 4 भाषाएँ"
    )

    fun openBookBtn(lang: AppLanguage) = t(
        lang,
        "Read Academy Book",
        "اکیڈمی کتاب پڑھیں",
        "اقرأ كتاب الأكاديمية",
        "अकादमी पुस्तक पढ़ें"
    )

    fun openSeerahBtn(lang: AppLanguage) = t(
        lang,
        "Open Complete Seerah Section (15 Chapters)",
        "مکمل سیرتِ نبی ﷺ سیکشن کھولیں (15 ابواب)",
        "افتح قسم السيرة النبوية الكامل (١٥ فصلاً)",
        "संपूर्ण सीरत-ए-नबी ﷺ अनुभाग खोलें (15 अध्याय)"
    )

    fun referencesBtn(lang: AppLanguage) = t(
        lang,
        "7 Reference Books & Sources",
        "7 بین الاقوامی مراجع و کتب",
        "المراجع والكتب السبعة",
        "7 अंतर्राष्ट्रीय संदर्भ पुस्तकें"
    )

    fun methodologyBtn(lang: AppLanguage) = t(
        lang,
        "Evidence & Isra'iliyyat (A–E)",
        "اسنادی درجات اور اسرائیلیات (A–E)",
        "تصنيف الأدلة والإسرائيليات (A–E)",
        "प्रमाण श्रेणियाँ व इस्राईलियात (A–E)"
    )

    fun pageIndicator(lang: AppLanguage, page: Int, total: Int) = t(
        lang,
        "Page $page of $total",
        "صفحہ $page از $total",
        "الصفحة $page من $total",
        "पृष्ठ $page / $total"
    )

    fun tocTitle(lang: AppLanguage) = t(
        lang,
        "Book Contents",
        "فہرستِ ابواب",
        "فهرس الفصول",
        "पुस्तक विषय-सूची"
    )

    fun searchHint(lang: AppLanguage) = t(
        lang,
        "Search within this book...",
        "اس کتاب میں تلاش کریں...",
        "ابحث داخل هذا الكتاب...",
        "इस पुस्तक में खोजें..."
    )

    fun notesTitle(lang: AppLanguage) = t(
        lang,
        "Personal Study Note",
        "ذاتی مطالعاتی نوٹ",
        "ملاحظة دراسية شخصية",
        "व्यक्तिगत अध्ययन नोट"
    )

    fun tafsirTitle(lang: AppLanguage) = t(
        lang,
        "Classical Tafseer Synthesis",
        "کلاسیکی تفاسیر کا خلاصہ (ابن کثیر، طبری، قرطبی)",
        "خلاصة التفاسير المعتمدة (ابن كثير والطبري والقرطبي)",
        "शास्त्रीय तफ़सीर तुलना (इब्न कसीर, तबरी, क़ुर्तुबी)"
    )

    fun quranTitle(lang: AppLanguage) = t(
        lang,
        "Quranic Verses & Tafseer Citations",
        "مستند قرآنی آیات اور تفسیری حوالے",
        "الآيات القرآنية وتوثيق التفسير",
        "क़ुरआनी आयतें एवं तफ़सीर संदर्भ"
    )

    fun hadithTitle(lang: AppLanguage) = t(
        lang,
        "Verified Prophetic Hadith",
        "مستند احادیثِ نبوی ﷺ مع درجہ صحت",
        "الأحاديث النبوية الموثقة ودرجتها",
        "प्रामाणिक हदीस एवं दर्जा"
    )

    fun historicalTitle(lang: AppLanguage) = t(
        lang,
        "Historical & Classical Source Verification",
        "تاریخی و علمی مراجع کی تصدیق",
        "توثيق المصادر التاريخية والعلمية",
        "ऐतिहासिक एवं शास्त्रीय स्रोत सत्यापन"
    )

    fun duaTitle(lang: AppLanguage) = t(
        lang,
        "Authentic Prophetic & Quranic Supplications",
        "قرآنی و مسنون دعائیں",
        "الأدعية القرآنية والنبوية الصحيحة",
        "प्रामाणिक क़ुरआनी व नबवी दुआएँ"
    )

    fun qaTitle(lang: AppLanguage) = t(
        lang,
        "Scholarly Questions & Answers",
        "علمی سوالات و جوابات",
        "أسئلة وأجوبة تعليمية",
        "शैक्षणिक प्रश्न और उत्तर"
    )

    fun assessmentTitle(lang: AppLanguage) = t(
        lang,
        "Academy Mastery Assessment",
        "اکیڈمی کا جامع جائزہ (کوئز)",
        "اختبار إتقان الأكاديمية",
        "अकादमी दक्षता मूल्यांकन"
    )

    fun keyTakeawaysTitle(lang: AppLanguage) = t(
        lang,
        "Key Educational Takeaways",
        "اہم علمی و عملی نکات",
        "أبرز الفوائد والدروس",
        "मुख्य शैक्षणिक निष्कर्ष"
    )

    fun reflectionTitle(lang: AppLanguage) = t(
        lang,
        "Practical Reflection",
        "عملی غور و فکر",
        "تطبيق وتأمل عملي",
        "व्यावहारिक चिंतन"
    )

    fun prevPage(lang: AppLanguage) = t(lang, "Previous", "پچھلا صفحہ", "السابق", "पिछला")
    fun nextPage(lang: AppLanguage) = t(lang, "Next Page", "اگلا صفحہ", "التالي", "अगला पृष्ठ")
}

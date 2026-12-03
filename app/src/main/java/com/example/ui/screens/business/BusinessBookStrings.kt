package com.example.ui.screens.business

import com.example.data.model.AppLanguage

internal object BusinessBookStrings {

    fun bookModeTab(lang: AppLanguage, totalPages: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Book Reader ($totalPages Pages)"
        AppLanguage.URDU -> "کتاب مطالعہ ($totalPages صفحات)"
        AppLanguage.ARABIC -> "قارئ الكتاب ($totalPages صفحة)"
        AppLanguage.HINDI -> "पुस्तक पाठक ($totalPages पृष्ठ)"
    }

    fun overviewQuizTab(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Overview, Quiz & Tools"
        AppLanguage.URDU -> "خلاصہ، کوئز اور مشق"
        AppLanguage.ARABIC -> "الملخص والاختبار والتمارين"
        AppLanguage.HINDI -> "सारांश, क्विज़ और अभ्यास"
    }

    fun pageOf(lang: AppLanguage, page: Int, total: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Page $page of $total"
        AppLanguage.URDU -> "صفحہ $page از $total"
        AppLanguage.ARABIC -> "صفحة $page من $total"
        AppLanguage.HINDI -> "पृष्ठ $page / $total"
    }

    fun progressPercent(lang: AppLanguage, percent: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "$percent% read"
        AppLanguage.URDU -> "$percent% مکمل"
        AppLanguage.ARABIC -> "$percent٪ مقروء"
        AppLanguage.HINDI -> "$percent% पढ़ा गया"
    }

    fun previousPage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Previous"
        AppLanguage.URDU -> "پچھلا صفحہ"
        AppLanguage.ARABIC -> "السابق"
        AppLanguage.HINDI -> "पिछला"
    }

    fun nextPage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Next Page"
        AppLanguage.URDU -> "اگلا صفحہ"
        AppLanguage.ARABIC -> "التالي"
        AppLanguage.HINDI -> "अगला पृष्ठ"
    }

    fun tableOfContents(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Contents"
        AppLanguage.URDU -> "فہرستِ صفحات"
        AppLanguage.ARABIC -> "فهرس الصفحات"
        AppLanguage.HINDI -> "विषय-सूची"
    }

    fun searchInBook(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search in Book"
        AppLanguage.URDU -> "کتاب میں تلاش"
        AppLanguage.ARABIC -> "بحث في الكتاب"
        AppLanguage.HINDI -> "पुस्तक में खोजें"
    }

    fun searchInBookPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search terms across this book…"
        AppLanguage.URDU -> "اس کتاب کے تمام ابواب میں تلاش کریں…"
        AppLanguage.ARABIC -> "ابحث في جميع فصول هذا الكتاب…"
        AppLanguage.HINDI -> "इस पुस्तक के सभी अध्यायों में खोजें…"
    }

    fun noBookSearchResults(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "No matching passages found in this book."
        AppLanguage.URDU -> "اس کتاب میں کوئی متعلقہ عبارت نہیں ملی۔"
        AppLanguage.ARABIC -> "لم يتم العثور على فقرات مطابقة في هذا الكتاب."
        AppLanguage.HINDI -> "इस पुस्तक में कोई मिलान नहीं मिला।"
    }

    fun bookmarkPage(lang: AppLanguage, isBookmarked: Boolean): String = when (lang) {
        AppLanguage.ENGLISH -> if (isBookmarked) "Saved" else "Bookmark"
        AppLanguage.URDU -> if (isBookmarked) "محفوظ" else "بک مارک"
        AppLanguage.ARABIC -> if (isBookmarked) "محفوظة" else "إشارة"
        AppLanguage.HINDI -> if (isBookmarked) "सहेजा" else "बुकमार्क"
    }

    fun keyConceptsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Highlighted Key Concepts"
        AppLanguage.URDU -> "نمایاں کلیدی تصورات"
        AppLanguage.ARABIC -> "المفاهيم الأساسية المميزة"
        AppLanguage.HINDI -> "प्रमुख अवधारणाएं"
    }

    fun practicalExampleTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Global Practical Application"
        AppLanguage.URDU -> "عالمی عملی مثال"
        AppLanguage.ARABIC -> "تطبيق عملي دولي"
        AppLanguage.HINDI -> "वैश्विक व्यावहारिक उदाहरण"
    }

    fun referencesTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Academic & Shariah References"
        AppLanguage.URDU -> "علمی و شرعی مآخذ اور حوالہ جات"
        AppLanguage.ARABIC -> "المراجع الأكاديمية والشرعية"
        AppLanguage.HINDI -> "शैक्षणिक एवं शरीअत संदर्भ"
    }

    fun externalLinkOfflineNotice(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Full book text is stored offline. Opening external publisher or institutional URLs requires an internet connection."
        AppLanguage.URDU -> "مکمل کتاب آف لائن دستیاب ہے۔ بیرونی پبلشر یا ادارہ جاتی لنکس کھولنے کے لیے انٹرنیٹ درکار ہوگا۔"
        AppLanguage.ARABIC -> "نص الكتاب الكامل متاح دون إنترنت. يتطلب فتح الروابط الخارجية اتصالاً بالإنترنت."
        AppLanguage.HINDI -> "पूरी पुस्तक ऑफ़लाइन उपलब्ध है। बाहरी प्रकाशक या संस्थागत लिंक खोलने के लिए इंटरनेट आवश्यक है।"
    }

    fun relatedTopicsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Related Lessons & Topics"
        AppLanguage.URDU -> "متعلقہ اسباق اور موضوعات"
        AppLanguage.ARABIC -> "دروس وموضوعات ذات صلة"
        AppLanguage.HINDI -> "संबंधित पाठ एवं विषय"
    }

    fun pageNotesTitle(lang: AppLanguage, pageNumber: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Personal Notes — Page $pageNumber"
        AppLanguage.URDU -> "ذاتی نوٹس — صفحہ $pageNumber"
        AppLanguage.ARABIC -> "ملاحظات شخصية — صفحة $pageNumber"
        AppLanguage.HINDI -> "व्यक्तिगत नोट्स — पृष्ठ $pageNumber"
    }

    fun pageNotePlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Write your reflections or key takeaways for this page…"
        AppLanguage.URDU -> "اس صفحے کے متعلق اپنے ذاتی نوٹس لکھیں…"
        AppLanguage.ARABIC -> "اكتب ملاحظاتك واستنتاجاتك لهذه الصفحة…"
        AppLanguage.HINDI -> "इस पृष्ठ के लिए अपने व्यक्तिगत नोट्स लिखें…"
    }

    fun saveNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Save Page Note"
        AppLanguage.URDU -> "نوٹ محفوظ کریں"
        AppLanguage.ARABIC -> "حفظ الملاحظة"
        AppLanguage.HINDI -> "नोट सहेजें"
    }

    fun savedOffline(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Saved offline"
        AppLanguage.URDU -> "آف لائن محفوظ ہو گیا"
        AppLanguage.ARABIC -> "تم الحفظ دون إنترنت"
        AppLanguage.HINDI -> "ऑफ़लाइन सहेजा गया"
    }

    fun verifiedBookBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Digital Study Book"
        AppLanguage.URDU -> "مستند تحقیقی کتاب"
        AppLanguage.ARABIC -> "كتاب دراسي موثق"
        AppLanguage.HINDI -> "सत्यापित अध्ययन पुस्तक"
    }

    fun stagedExpansionBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Study Guide"
        AppLanguage.URDU -> "مطالعہ گائیڈ"
        AppLanguage.ARABIC -> "دليل دراسي"
        AppLanguage.HINDI -> "अध्ययन मार्गदर्शिका"
    }

    fun stagedExpansionNotice(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Complete offline study guide available below."
        AppLanguage.URDU -> "مکمل آف لائن مطالعہ گائیڈ نیچے دستیاب ہے۔"
        AppLanguage.ARABIC -> "الدليل الدراسي الكامل متاح أدناه دون إنترنت."
        AppLanguage.HINDI -> "पूर्ण ऑफ़लाइन अध्ययन मार्गदर्शिका नीचे उपलब्ध है।"
    }

    fun libraryProgressSummary(lang: AppLanguage, completedBooks: Int, totalItems: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Global Library: $completedBooks / $totalItems Digital Books"
        AppLanguage.URDU -> "عالمی لائبریری: $completedBooks / $totalItems تحقیقی کتب"
        AppLanguage.ARABIC -> "المكتبة العالمية: $completedBooks / $totalItems كتاباً موثقاً"
        AppLanguage.HINDI -> "वैश्विक पुस्तकालय: $completedBooks / $totalItems अध्ययन पुस्तकें"
    }

    fun closeAction(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Close"
        AppLanguage.URDU -> "بند کریں"
        AppLanguage.ARABIC -> "إغلاق"
        AppLanguage.HINDI -> "बंद करें"
    }
}

package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Central, stable ID-based 3D illustration registry for every educational feature in Noor-e-Hidayat.
 *
 * Every lesson, topic, contract, sector, Prophet biography, Seerah article/book, Hajj lesson/step,
 * Sins Encyclopedia entry, and Shifa & Ruqyah entry is mapped explicitly by its stable ID to an
 * offline bundled 3D drawable resource in `res/drawable/`.
 *
 * Respectful Islamic visual policy:
 * - Zero depictions of Allah.
 * - Zero portraits or identifiable faces of Prophets or Sahabah.
 * - Only dignified landscapes, architecture, sacred spaces, study objects, and symbolic compositions.
 */
object LessonArtworkRegistry {

    // ---- 1. Quran Learning Academy ----
    @DrawableRes
    fun forQuranLearningLesson(lessonId: String): Int =
        LessonArtworkCatalogPart1.quranLearningLessons[lessonId]
            ?: R.drawable.img_learn_tajweed_qaida_3d

    fun hasQuranLearningMapping(lessonId: String): Boolean =
        LessonArtworkCatalogPart1.quranLearningLessons.containsKey(lessonId)

    @DrawableRes
    fun forQuranLearningStage(stageNumber: Int): Int = when (stageNumber) {
        1 -> R.drawable.img_edu_aqeedah_tawheed_3d
        2 -> R.drawable.img_quran_theme_nur_light_3d
        3 -> R.drawable.img_learn_wudu_taharah_3d
        4 -> R.drawable.img_edu_salah_prayer_hall_3d
        5 -> R.drawable.img_btn_ramadan_3d
        6 -> R.drawable.img_edu_huqooq_neighbors_3d
        7 -> R.drawable.img_edu_arabic_alphabet_3d
        8 -> R.drawable.img_quran_btn_translation_3d
        9 -> R.drawable.img_edu_makharij_articulation_3d
        10 -> R.drawable.img_btn_duas_3d
        11 -> R.drawable.img_learn_tajweed_qaida_3d
        else -> R.drawable.img_learn_tajweed_qaida_3d
    }

    // ---- 2. Business Academy ----
    @DrawableRes
    fun forBusinessItem(itemId: String): Int =
        LessonArtworkCatalogPart1.businessItems[itemId]
            ?: R.drawable.img_business_academy_hero

    fun hasBusinessMapping(itemId: String): Boolean =
        LessonArtworkCatalogPart1.businessItems.containsKey(itemId)

    // ---- 3. Huqooq-ul-Ibad Academy ----
    @DrawableRes
    fun forHuqooqTopic(topicId: String): Int =
        LessonArtworkCatalogPart2.huqooqTopics[topicId]
            ?: R.drawable.img_huqooq_academy_hero

    fun hasHuqooqMapping(topicId: String): Boolean =
        LessonArtworkCatalogPart2.huqooqTopics.containsKey(topicId)

    // ---- 4. Hajj & Umrah Academy ----
    @DrawableRes
    fun forHajjLesson(lessonId: String): Int =
        LessonArtworkCatalogPart2.hajjLessons[lessonId]
            ?: R.drawable.img_hdr_makkah_kaaba_golden

    fun hasHajjLessonMapping(lessonId: String): Boolean =
        LessonArtworkCatalogPart2.hajjLessons.containsKey(lessonId)

    @DrawableRes
    fun forHajjFiqhIssue(issueId: String): Int =
        LessonArtworkCatalogPart2.hajjFiqhIssues[issueId]
            ?: R.drawable.img_quran_theme_hereafter_scales_3d

    fun hasHajjFiqhMapping(issueId: String): Boolean =
        LessonArtworkCatalogPart2.hajjFiqhIssues.containsKey(issueId)

    @DrawableRes
    fun forHajjRitualStep(stepId: String): Int =
        LessonArtworkCatalogPart2.hajjRitualSteps[stepId]
            ?: R.drawable.img_hdr_makkah_kaaba_golden

    fun hasHajjRitualStepMapping(stepId: String): Boolean =
        LessonArtworkCatalogPart2.hajjRitualSteps.containsKey(stepId)

    @DrawableRes
    fun forHajjStage(stageNumber: Int): Int = when (stageNumber) {
        1 -> R.drawable.img_hdr_makkah_kaaba_golden
        2 -> R.drawable.img_edu_hajj_ihram_prep_3d
        3 -> R.drawable.img_edu_hajj_safa_marwah_3d
        4 -> R.drawable.img_edu_hajj_arafat_mina_3d
        5 -> R.drawable.img_quran_theme_hereafter_scales_3d
        6 -> R.drawable.img_btn_duas_3d
        7 -> R.drawable.img_hdr_makkah_clock_dusk
        8 -> R.drawable.img_edu_tawbah_repentance_3d
        else -> R.drawable.img_hdr_makkah_kaaba_golden
    }

    // ---- 5. Qisas-ul-Anbiya (Stories of Prophets) ----
    @DrawableRes
    fun forProphet(prophetId: String): Int =
        LessonArtworkCatalogPart1.prophets[prophetId.lowercase()]
            ?: R.drawable.img_ott_stories_prophets

    fun hasProphetMapping(prophetId: String): Boolean =
        LessonArtworkCatalogPart1.prophets.containsKey(prophetId.lowercase())

    // ---- 6. Seerah Academy ----
    @DrawableRes
    fun forSeerahArticle(articleId: String): Int =
        LessonArtworkCatalogPart1.seerahArticles[articleId]
            ?: R.drawable.img_ott_seerah_madinah

    fun hasSeerahArticleMapping(articleId: String): Boolean =
        LessonArtworkCatalogPart1.seerahArticles.containsKey(articleId)

    @DrawableRes
    fun forSeerahBook(bookId: String): Int =
        LessonArtworkCatalogPart1.seerahBooks[bookId]
            ?: R.drawable.img_ott_seerah_madinah

    fun hasSeerahBookMapping(bookId: String): Boolean =
        LessonArtworkCatalogPart1.seerahBooks.containsKey(bookId)

    // ---- 7. Sins Encyclopedia ----
    @DrawableRes
    fun forSinEntry(sinId: String): Int =
        LessonArtworkCatalogPart3.sinsEntries[sinId]
            ?: R.drawable.img_edu_tawbah_repentance_3d

    fun hasSinMapping(sinId: String): Boolean =
        LessonArtworkCatalogPart3.sinsEntries.containsKey(sinId)

    @DrawableRes
    fun forSinCategory(categoryId: String): Int = when (categoryId) {
        "major_sins" -> R.drawable.img_quran_theme_hereafter_scales_3d
        "minor_sins" -> R.drawable.img_quran_theme_dawn_mercy_3d
        "tongue_sins" -> R.drawable.img_huqooq_society_akhlaq_3d
        "heart_sins" -> R.drawable.img_edu_tawbah_repentance_3d
        "senses_body_sins" -> R.drawable.img_quran_theme_nur_light_3d
        "sexual_moral_sins" -> R.drawable.img_edu_huqooq_marriage_home_3d
        "financial_business_sins" -> R.drawable.img_biz_finance_banking_3d
        "family_social_rights" -> R.drawable.img_huqooq_family_parents_3d
        "worship_sins" -> R.drawable.img_edu_salah_prayer_hall_3d
        "creed_religion_sins" -> R.drawable.img_edu_aqeedah_tawheed_3d
        "oppression_crimes" -> R.drawable.img_edu_huqooq_workers_3d
        "other_verified_sins" -> R.drawable.img_edu_tawbah_repentance_3d
        else -> R.drawable.img_edu_tawbah_repentance_3d
    }

    @DrawableRes
    fun forRepentanceTopic(topicId: String, order: Int = 1): Int {
        val key = topicId.lowercase()
        return when {
            key.contains("mercy") || key.contains("hope") -> R.drawable.img_quran_theme_dawn_mercy_3d
            key.contains("condition") || key.contains("sincer") -> R.drawable.img_edu_tawbah_repentance_3d
            key.contains("right") || key.contains("huqooq") || key.contains("restit") -> R.drawable.img_huqooq_society_akhlaq_3d
            key.contains("istighfar") || key.contains("dua") -> R.drawable.img_btn_duas_3d
            key.contains("good") || key.contains("deed") || key.contains("charity") -> R.drawable.img_edu_huqooq_orphans_charity_3d
            key.contains("relaps") || key.contains("habit") || key.contains("steadfast") -> R.drawable.img_edu_salah_prayer_hall_3d
            key.contains("quran") || key.contains("dhikr") -> R.drawable.img_quran_btn_tafseer_3d
            key.contains("compan") || key.contains("envir") -> R.drawable.img_edu_huqooq_neighbors_3d
            else -> {
                val pool = listOf(
                    R.drawable.img_edu_tawbah_repentance_3d,
                    R.drawable.img_quran_theme_dawn_mercy_3d,
                    R.drawable.img_btn_duas_3d,
                    R.drawable.img_edu_salah_prayer_hall_3d,
                    R.drawable.img_quran_btn_tafseer_3d,
                    R.drawable.img_edu_huqooq_orphans_charity_3d,
                    R.drawable.img_huqooq_society_akhlaq_3d,
                    R.drawable.img_edu_huqooq_neighbors_3d,
                    R.drawable.img_quran_theme_nur_light_3d,
                    R.drawable.img_edu_aqeedah_tawheed_3d
                )
                pool[((order - 1).coerceAtLeast(0)) % pool.size]
            }
        }
    }

    @DrawableRes
    fun forHajjDua(duaId: String, categoryId: String): Int {
        val key = "${duaId.lowercase()} ${categoryId.lowercase()}"
        return when {
            key.contains("talbiyah") || key.contains("ihram") -> R.drawable.img_edu_hajj_ihram_prep_3d
            key.contains("tawaf") || key.contains("kaaba") || key.contains("rukn") || key.contains("hajar") -> R.drawable.img_hdr_makkah_kaaba_golden
            key.contains("safa") || key.contains("marwah") || key.contains("sai") -> R.drawable.img_edu_hajj_safa_marwah_3d
            key.contains("muzdalifah") -> R.drawable.img_edu_hajj_muzdalifah_night_3d
            key.contains("araf") || key.contains("mina") || key.contains("jamarat") -> R.drawable.img_edu_hajj_arafat_mina_3d
            key.contains("zamzam") || key.contains("maqam") -> R.drawable.img_hdr_makkah_clock_dusk
            key.contains("madinah") || key.contains("masjid") || key.contains("nabawi") -> R.drawable.img_ott_seerah_madinah
            key.contains("clarif") || key.contains("unestablished") -> R.drawable.img_quran_theme_hereafter_scales_3d
            else -> R.drawable.img_btn_duas_3d
        }
    }

    @DrawableRes
    fun forHajjTerm(termId: String): Int {
        val key = termId.lowercase()
        return when {
            key.contains("ihram") || key.contains("miqat") || key.contains("meeqat") || key.contains("talbiyah") -> R.drawable.img_edu_hajj_ihram_prep_3d
            key.contains("tawaf") || key.contains("kaaba") || key.contains("hajar") || key.contains("maqam") -> R.drawable.img_hdr_makkah_kaaba_golden
            key.contains("sai") || key.contains("safa") || key.contains("marwah") -> R.drawable.img_edu_hajj_safa_marwah_3d
            key.contains("muzdalifah") -> R.drawable.img_edu_hajj_muzdalifah_night_3d
            key.contains("araf") || key.contains("mina") || key.contains("rami") || key.contains("jamar") -> R.drawable.img_edu_hajj_arafat_mina_3d
            key.contains("hady") || key.contains("qurbani") || key.contains("dam") -> R.drawable.img_btn_zakat_3d
            else -> R.drawable.img_hdr_makkah_clock_dusk
        }
    }

    @DrawableRes
    fun forHajjProhibition(ruleId: String): Int {
        val key = ruleId.lowercase()
        return when {
            key.contains("perfume") || key.contains("cloth") || key.contains("head") || key.contains("hair") || key.contains("nail") -> R.drawable.img_edu_hajj_ihram_prep_3d
            key.contains("hunt") || key.contains("tree") || key.contains("plant") -> R.drawable.img_edu_hajj_arafat_mina_3d
            key.contains("dispute") || key.contains("speech") || key.contains("marri") -> R.drawable.img_quran_theme_hereafter_scales_3d
            else -> R.drawable.img_edu_hajj_ihram_prep_3d
        }
    }

    /**
     * Resolves a chapter-specific 3D illustration for multi-page digital books so each chapter/page
     * inside a book visually corresponds to its sub-topic instead of repeating a single static image.
     * Chapter 1 always preserves the topic's primary [baseArtworkRes].
     */
    @DrawableRes
    fun forBookChapter(
        @DrawableRes baseArtworkRes: Int,
        chapterTitle: String,
        chapterNumber: Int
    ): Int {
        if (chapterNumber <= 1) return baseArtworkRes
        val t = chapterTitle.lowercase()
        val matched: Int? = when {
            t.contains("quran") || t.contains("tafseer") || t.contains("tafsir") || t.contains("ayah") || t.contains("revelation") || t.contains("قرآن") || t.contains("تفسیر") ->
                R.drawable.img_quran_btn_tafseer_3d
            t.contains("hadith") || t.contains("sunnah") || t.contains("isnad") || t.contains("حدیث") || t.contains("سنت") ->
                R.drawable.img_btn_hadith_3d
            t.contains("tajweed") || t.contains("makharij") || t.contains("pronounc") || t.contains("recit") || t.contains("تجوید") || t.contains("مخارج") ->
                R.drawable.img_edu_makharij_articulation_3d
            t.contains("alphabet") || t.contains("letter") || t.contains("harakat") || t.contains("حروف") ->
                R.drawable.img_edu_arabic_alphabet_3d
            t.contains("wudu") || t.contains("purif") || t.contains("taharah") || t.contains("وضو") || t.contains("طہارت") ->
                R.drawable.img_learn_wudu_taharah_3d
            t.contains("salah") || t.contains("prayer") || t.contains("worship") || t.contains("نماز") || t.contains("صلاۃ") ->
                R.drawable.img_edu_salah_prayer_hall_3d
            t.contains("zakat") || t.contains("charity") || t.contains("sadaqah") || t.contains("waqf") || t.contains("زکوٰۃ") || t.contains("صدقہ") ->
                R.drawable.img_btn_zakat_3d
            t.contains("fast") || t.contains("ramadan") || t.contains("روزہ") || t.contains("رمضان") ->
                R.drawable.img_btn_ramadan_3d
            t.contains("makkah") || t.contains("kaaba") || t.contains("haram") || t.contains("مکہ") || t.contains("کعبہ") ->
                R.drawable.img_hdr_makkah_kaaba_golden
            t.contains("madinah") || t.contains("hijrah") || t.contains("nabawi") || t.contains("مدینہ") || t.contains("ہجرت") ->
                R.drawable.img_ott_seerah_madinah
            t.contains("badr") || t.contains("uhud") || t.contains("trench") || t.contains("khandaq") || t.contains("battle") || t.contains("treaty") || t.contains("غزوہ") || t.contains("صلح") ->
                R.drawable.img_ott_islamic_history
            t.contains("hira") || t.contains("cave") || t.contains("غار") ->
                R.drawable.img_edu_seerah_cave_hira_3d
            t.contains("marriage") || t.contains("spouse") || t.contains("nikah") || t.contains("نکاح") ->
                R.drawable.img_edu_huqooq_marriage_home_3d
            t.contains("family") || t.contains("parent") || t.contains("child") || t.contains("والدین") || t.contains("خاندان") ->
                R.drawable.img_huqooq_family_parents_3d
            t.contains("neighbor") || t.contains("community") || t.contains("society") || t.contains("brother") || t.contains("پڑوسی") || t.contains("معاشرہ") ->
                R.drawable.img_edu_huqooq_neighbors_3d
            t.contains("orphan") || t.contains("poor") || t.contains("یتیم") ->
                R.drawable.img_edu_huqooq_orphans_charity_3d
            t.contains("worker") || t.contains("employee") || t.contains("wage") || t.contains("مزدور") ->
                R.drawable.img_edu_huqooq_workers_3d
            t.contains("inherit") || t.contains("faraid") || t.contains("estate") || t.contains("wasiyyah") || t.contains("وراثت") || t.contains("میراث") ->
                R.drawable.img_huqooq_inheritance_faraid_3d
            t.contains("justice") || t.contains("court") || t.contains("law") || t.contains("fiqh") || t.contains("ruling") || t.contains("عدل") || t.contains("انصاف") || t.contains("فقہ") ->
                R.drawable.img_huqooq_society_akhlaq_3d
            t.contains("market") || t.contains("trade") || t.contains("customer") || t.contains("بازار") || t.contains("تجارت") ->
                R.drawable.img_edu_biz_market_research_3d
            t.contains("retail") || t.contains("shop") || t.contains("store") || t.contains("دکان") ->
                R.drawable.img_edu_biz_retail_shop_3d
            t.contains("finance") || t.contains("riba") || t.contains("capital") || t.contains("profit") || t.contains("bank") || t.contains("مالیات") || t.contains("سود") ->
                R.drawable.img_biz_finance_banking_3d
            t.contains("contract") || t.contains("murabahah") || t.contains("mudarabah") || t.contains("ijarah") || t.contains("معاہدہ") ->
                R.drawable.img_biz_contracts_3d
            t.contains("digital") || t.contains("marketing") || t.contains("online") || t.contains("ecommerce") || t.contains("tech") ->
                R.drawable.img_biz_tech_digital_3d
            t.contains("plan") || t.contains("strategy") || t.contains("leader") || t.contains("manage") || t.contains("govern") || t.contains("قیادت") ->
                R.drawable.img_edu_biz_planning_desk_3d
            t.contains("warehouse") || t.contains("inventory") || t.contains("supply") || t.contains("logistics") ->
                R.drawable.img_edu_biz_warehouse_inventory_3d
            t.contains("repent") || t.contains("tawbah") || t.contains("forgiv") || t.contains("mercy") || t.contains("توبہ") || t.contains("مغفرت") ->
                R.drawable.img_edu_tawbah_repentance_3d
            t.contains("heart") || t.contains("patience") || t.contains("sabr") || t.contains("gratitude") || t.contains("character") || t.contains("اخلاق") || t.contains("صبر") ->
                R.drawable.img_quran_theme_dawn_mercy_3d
            t.contains("dua") || t.contains("supplic") || t.contains("dhikr") || t.contains("دعا") || t.contains("ذکر") ->
                R.drawable.img_btn_duas_3d
            t.contains("miracle") || t.contains("lesson") || t.contains("wisdom") || t.contains("معجزہ") || t.contains("حکمت") ->
                R.drawable.img_quran_theme_nur_light_3d
            t.contains("ark") || t.contains("flood") || t.contains("sea") || t.contains("ship") || t.contains("کشتی") ->
                R.drawable.img_edu_prophet_ark_flood_3d
            t.contains("egypt") || t.contains("pharaoh") || t.contains("nile") || t.contains("مصر") ->
                R.drawable.img_edu_prophet_ancient_egypt_3d
            t.contains("sinai") || t.contains("desert") || t.contains("journey") || t.contains("exodus") || t.contains("صحرا") ->
                R.drawable.img_edu_prophet_sinai_valley_3d
            t.contains("kingdom") || t.contains("palace") || t.contains("throne") || t.contains("بادشاہت") ->
                R.drawable.img_quran_theme_prophetic_valley_3d
            t.contains("heal") || t.contains("shifa") || t.contains("remed") || t.contains("شفا") ->
                R.drawable.img_edu_shifa_prophetic_remedies_3d
            t.contains("aqeedah") || t.contains("tawheed") || t.contains("faith") || t.contains("عقیدہ") || t.contains("توحید") ->
                R.drawable.img_edu_aqeedah_tawheed_3d
            else -> null
        }
        if (matched != null && matched != baseArtworkRes) return matched
        val chapterPool = listOf(
            R.drawable.img_quran_btn_tafseer_3d,
            R.drawable.img_quran_theme_nur_light_3d,
            R.drawable.img_edu_aqeedah_tawheed_3d,
            R.drawable.img_edu_salah_prayer_hall_3d,
            R.drawable.img_huqooq_society_akhlaq_3d,
            R.drawable.img_quran_theme_dawn_mercy_3d,
            R.drawable.img_edu_tawbah_repentance_3d,
            R.drawable.img_edu_huqooq_neighbors_3d,
            R.drawable.img_btn_hadith_3d,
            R.drawable.img_btn_duas_3d,
            R.drawable.img_learn_tajweed_qaida_3d,
            R.drawable.img_quran_theme_hereafter_scales_3d
        ).filter { it != baseArtworkRes }
        val index = ((baseArtworkRes.toLong() and 0x7FFFFFFFL) + chapterNumber * 7L).toInt().mod(chapterPool.size)
        return chapterPool[index]
    }

    // ---- 8. Shifa & Ruqyah ----
    @DrawableRes
    fun forShifaEntry(shifaId: String): Int =
        LessonArtworkCatalogPart3.shifaEntries[shifaId]
            ?: R.drawable.img_edu_shifa_prophetic_remedies_3d

    fun hasShifaMapping(shifaId: String): Boolean =
        LessonArtworkCatalogPart3.shifaEntries.containsKey(shifaId)

    // ---- Inventory & Verification Helpers ----
    data class InventorySnapshot(
        val quranLearningCount: Int,
        val businessCount: Int,
        val huqooqCount: Int,
        val hajjLessonsCount: Int,
        val hajjFiqhCount: Int,
        val hajjStepsCount: Int,
        val prophetsCount: Int,
        val seerahArticlesCount: Int,
        val seerahBooksCount: Int,
        val sinsCount: Int,
        val shifaCount: Int,
        val distinctDrawableCount: Int
    ) {
        val totalMappedIds: Int
            get() = quranLearningCount + businessCount + huqooqCount +
                hajjLessonsCount + hajjFiqhCount + hajjStepsCount +
                prophetsCount + seerahArticlesCount + seerahBooksCount +
                sinsCount + shifaCount
    }

    fun snapshot(): InventorySnapshot {
        val allRes = buildSet {
            addAll(LessonArtworkCatalogPart1.quranLearningLessons.values)
            addAll(LessonArtworkCatalogPart1.businessItems.values)
            addAll(LessonArtworkCatalogPart1.prophets.values)
            addAll(LessonArtworkCatalogPart1.seerahArticles.values)
            addAll(LessonArtworkCatalogPart1.seerahBooks.values)
            addAll(LessonArtworkCatalogPart2.huqooqTopics.values)
            addAll(LessonArtworkCatalogPart2.hajjLessons.values)
            addAll(LessonArtworkCatalogPart2.hajjFiqhIssues.values)
            addAll(LessonArtworkCatalogPart2.hajjRitualSteps.values)
            addAll(LessonArtworkCatalogPart3.sinsEntries.values)
            addAll(LessonArtworkCatalogPart3.shifaEntries.values)
        }
        return InventorySnapshot(
            quranLearningCount = LessonArtworkCatalogPart1.quranLearningLessons.size,
            businessCount = LessonArtworkCatalogPart1.businessItems.size,
            huqooqCount = LessonArtworkCatalogPart2.huqooqTopics.size,
            hajjLessonsCount = LessonArtworkCatalogPart2.hajjLessons.size,
            hajjFiqhCount = LessonArtworkCatalogPart2.hajjFiqhIssues.size,
            hajjStepsCount = LessonArtworkCatalogPart2.hajjRitualSteps.size,
            prophetsCount = LessonArtworkCatalogPart1.prophets.size,
            seerahArticlesCount = LessonArtworkCatalogPart1.seerahArticles.size,
            seerahBooksCount = LessonArtworkCatalogPart1.seerahBooks.size,
            sinsCount = LessonArtworkCatalogPart3.sinsEntries.size,
            shifaCount = LessonArtworkCatalogPart3.shifaEntries.size,
            distinctDrawableCount = allRes.size
        )
    }

    fun allMappedDrawableResIds(): Set<Int> = buildSet {
        addAll(LessonArtworkCatalogPart1.quranLearningLessons.values)
        addAll(LessonArtworkCatalogPart1.businessItems.values)
        addAll(LessonArtworkCatalogPart1.prophets.values)
        addAll(LessonArtworkCatalogPart1.seerahArticles.values)
        addAll(LessonArtworkCatalogPart1.seerahBooks.values)
        addAll(LessonArtworkCatalogPart2.huqooqTopics.values)
        addAll(LessonArtworkCatalogPart2.hajjLessons.values)
        addAll(LessonArtworkCatalogPart2.hajjFiqhIssues.values)
        addAll(LessonArtworkCatalogPart2.hajjRitualSteps.values)
        addAll(LessonArtworkCatalogPart3.sinsEntries.values)
        addAll(LessonArtworkCatalogPart3.shifaEntries.values)
    }
}

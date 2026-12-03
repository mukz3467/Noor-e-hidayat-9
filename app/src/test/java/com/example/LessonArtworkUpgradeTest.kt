package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.business.BusinessContentLoader
import com.example.data.hajj.HajjAcademyDataLoader
import com.example.data.hajj.HajjGuideRepository
import com.example.data.hajj.PilgrimageMode
import com.example.data.huqooq.HuqooqContentLoader
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.prophets.ProphetRepository
import com.example.data.repository.QuranLearningRepository
import com.example.data.seerah.SeerahRepository
import com.example.data.shifa.ShifaRuqyahRepository
import com.example.data.sins.SinsContentLoader
import com.example.ui.components.LessonArtworkHero
import com.example.ui.components.LessonArtworkRegistry
import com.example.ui.theme.NooreHidayatTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LessonArtworkUpgradeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        HajjAcademyDataLoader.clearCacheForTest()
    }

    @Test
    fun allEightEducationalFeatures_have100PercentExplicitOfflineArtworkCoverage() {
        val missingIds = mutableListOf<String>()
        val allResolvedResIds = mutableSetOf<Int>()

        // 1. Quran Learning Academy (47 lessons)
        val qlLessons = QuranLearningRepository.allStages.flatMap { it.lessons }
        assertEquals(47, qlLessons.size)
        qlLessons.forEach { lesson ->
            if (!LessonArtworkRegistry.hasQuranLearningMapping(lesson.id)) {
                missingIds.add("QL:${lesson.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forQuranLearningLesson(lesson.id))
        }

        // 2. Business Academy (91 items: 24 lessons + 14 contracts + 30 sectors + 23 specialized)
        val bizState = BusinessContentLoader.loadAll(appContext)
        val bizIds = bizState.lessons.map { it.id } +
            bizState.contracts.map { it.id } +
            bizState.sectors.map { it.id } +
            bizState.specializedTopics.map { it.id }
        assertEquals(91, bizIds.size)
        bizIds.forEach { id ->
            if (!LessonArtworkRegistry.hasBusinessMapping(id)) {
                missingIds.add("BIZ:$id")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forBusinessItem(id))
        }

        // 3. Huqooq-ul-Ibad Academy (146 topics)
        val hqLessons = HuqooqContentLoader.loadAll(appContext).lessons
        assertEquals(146, hqLessons.size)
        hqLessons.forEach { topic ->
            if (!LessonArtworkRegistry.hasHuqooqMapping(topic.id)) {
                missingIds.add("HQ:${topic.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forHuqooqTopic(topic.id))
        }

        // 4. Hajj & Umrah Academy (104 lessons + 25 fiqh issues + 12 ritual steps)
        val hajjLessons = HajjAcademyDataLoader.loadAllStages(appContext).flatMap { it.lessons }
        assertEquals(104, hajjLessons.size)
        hajjLessons.forEach { lesson ->
            if (!LessonArtworkRegistry.hasHajjLessonMapping(lesson.id)) {
                missingIds.add("HAJJ_L:${lesson.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forHajjLesson(lesson.id))
        }

        val hajjFiqh = HajjAcademyDataLoader.loadComparativeFiqhIssues(appContext)
        assertEquals(25, hajjFiqh.size)
        hajjFiqh.forEach { issue ->
            if (!LessonArtworkRegistry.hasHajjFiqhMapping(issue.id)) {
                missingIds.add("HAJJ_F:${issue.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forHajjFiqhIssue(issue.id))
        }

        val hajjSteps = (HajjGuideRepository.allStepsForMode(PilgrimageMode.UMRAH) +
            HajjGuideRepository.allStepsForMode(PilgrimageMode.HAJJ)).distinctBy { it.id }
        assertEquals(12, hajjSteps.size)
        hajjSteps.forEach { step ->
            if (!LessonArtworkRegistry.hasHajjRitualStepMapping(step.id)) {
                missingIds.add("HAJJ_S:${step.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forHajjRitualStep(step.id))
        }

        // 5. Qisas-ul-Anbiya / Stories of Prophets (25 Prophets)
        val prophets = ProphetRepository.allStories
        assertEquals(25, prophets.size)
        prophets.forEach { p ->
            if (!LessonArtworkRegistry.hasProphetMapping(p.id)) {
                missingIds.add("PROPHET:${p.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forProphet(p.id))
        }

        // 6. Seerah Academy (33 articles + 10 reference books)
        val seerahArticles = SeerahRepository.allArticles
        assertEquals(33, seerahArticles.size)
        seerahArticles.forEach { a ->
            if (!LessonArtworkRegistry.hasSeerahArticleMapping(a.id)) {
                missingIds.add("SEERAH_A:${a.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forSeerahArticle(a.id))
        }

        val seerahBooks = SeerahRepository.allReferenceBooks
        assertEquals(10, seerahBooks.size)
        seerahBooks.forEach { b ->
            if (!LessonArtworkRegistry.hasSeerahBookMapping(b.id)) {
                missingIds.add("SEERAH_B:${b.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forSeerahBook(b.id))
        }

        // 7. Sins Encyclopedia (144 entries)
        val sins = SinsContentLoader.loadSummaries(appContext)
        assertEquals(144, sins.size)
        sins.forEach { sin ->
            if (!LessonArtworkRegistry.hasSinMapping(sin.id)) {
                missingIds.add("SIN:${sin.id}")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forSinEntry(sin.id))
        }

        // 8. Shifa & Ruqyah (48 main items + 10 condition topics = 58 entries)
        val shifaIds = ShifaRuqyahRepository.allItems.map { it.id } +
            ShifaRuqyahRepository.conditionTopics.map { it.id }
        assertEquals(58, shifaIds.size)
        shifaIds.forEach { id ->
            if (!LessonArtworkRegistry.hasShifaMapping(id)) {
                missingIds.add("SHIFA:$id")
            }
            allResolvedResIds.add(LessonArtworkRegistry.forShifaEntry(id))
        }

        assertTrue("Missing explicit artwork mappings: $missingIds", missingIds.isEmpty())

        // Verify snapshot totals (695 mapped items)
        val snapshot = LessonArtworkRegistry.snapshot()
        assertEquals(695, snapshot.totalMappedIds)
        assertTrue("Expected >= 55 distinct 3D drawables wired, got ${snapshot.distinctDrawableCount}", snapshot.distinctDrawableCount >= 55)

        // Verify EVERY mapped drawable actually exists offline in res/drawable and loads cleanly
        allResolvedResIds.forEach { resId ->
            val drawable = ContextCompat.getDrawable(appContext, resId)
            assertNotNull("Drawable resource $resId failed to load offline", drawable)
        }
    }

    @Test
    fun all25NewWebP3DIllustrations_areBundledOfflineAndActivelyMapped() {
        val newAssets = listOf(
            R.drawable.img_edu_arabic_alphabet_3d,
            R.drawable.img_edu_makharij_articulation_3d,
            R.drawable.img_edu_salah_prayer_hall_3d,
            R.drawable.img_edu_aqeedah_tawheed_3d,
            R.drawable.img_edu_tawbah_repentance_3d,
            R.drawable.img_edu_biz_market_research_3d,
            R.drawable.img_edu_biz_retail_shop_3d,
            R.drawable.img_edu_biz_marketing_customers_3d,
            R.drawable.img_edu_biz_planning_desk_3d,
            R.drawable.img_edu_biz_warehouse_inventory_3d,
            R.drawable.img_edu_biz_startup_office_3d,
            R.drawable.img_edu_biz_restaurant_food_3d,
            R.drawable.img_edu_huqooq_neighbors_3d,
            R.drawable.img_edu_huqooq_workers_3d,
            R.drawable.img_edu_huqooq_orphans_charity_3d,
            R.drawable.img_edu_huqooq_marriage_home_3d,
            R.drawable.img_edu_hajj_ihram_prep_3d,
            R.drawable.img_edu_hajj_safa_marwah_3d,
            R.drawable.img_edu_hajj_arafat_mina_3d,
            R.drawable.img_edu_hajj_muzdalifah_night_3d,
            R.drawable.img_edu_prophet_ark_flood_3d,
            R.drawable.img_edu_prophet_sinai_valley_3d,
            R.drawable.img_edu_prophet_ancient_egypt_3d,
            R.drawable.img_edu_seerah_cave_hira_3d,
            R.drawable.img_edu_shifa_prophetic_remedies_3d
        )

        val mappedSet = LessonArtworkRegistry.allMappedDrawableResIds()
        newAssets.forEach { resId ->
            assertNotNull("New WebP drawable $resId failed to load", ContextCompat.getDrawable(appContext, resId))
            assertTrue("New WebP drawable $resId is not wired in LessonArtworkRegistry", mappedSet.contains(resId))
        }

        // Verify subject-specific diversity inside individual academies
        assertNotEquals(
            LessonArtworkRegistry.forQuranLearningLesson("s7_l1"),
            LessonArtworkRegistry.forQuranLearningLesson("s9_l1")
        )
        assertNotEquals(
            LessonArtworkRegistry.forHajjLesson("s2_l01_meaning_purpose_ihram"),
            LessonArtworkRegistry.forHajjLesson("s4_a01")
        )
        assertNotEquals(
            LessonArtworkRegistry.forProphet("nuh"),
            LessonArtworkRegistry.forProphet("yusuf")
        )
        assertNotEquals(
            LessonArtworkRegistry.forSeerahArticle("seerah_03_cave_hira_first_revelation"),
            LessonArtworkRegistry.forSeerahArticle("seerah_07_hijrah_to_madinah")
        )
    }

    @Test
    fun lessonArtworkHero_rendersOnCompactMobile_andUpdatesWhenSwitchingLessons() {
        var activeLessonId by mutableStateOf("s7_l1")
        var activeTitle by mutableStateOf("Arabic Letters & Recognition")

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                LessonArtworkHero(
                    artworkRes = LessonArtworkRegistry.forQuranLearningLesson(activeLessonId),
                    title = activeTitle,
                    language = AppLanguage.ENGLISH,
                    badgeText = "Stage 7",
                    subtitle = "Foundational Noorani Qaida recognition"
                )
            }
        }

        composeRule.onNodeWithTag("lesson_artwork_hero").assertIsDisplayed()
        composeRule.onNodeWithText("Arabic Letters & Recognition").assertIsDisplayed()

        // Switch lesson dynamically and verify UI updates cleanly
        composeRule.runOnIdle {
            activeLessonId = "s9_l1"
            activeTitle = "Makharij al-Huruf (Articulation Points)"
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Makharij al-Huruf (Articulation Points)").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w840dp-h600dp")
    fun lessonArtworkHero_rendersCleanSideBySideLayout_onTabletWidth_andUrduRtl() {
        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                LessonArtworkHero(
                    artworkRes = LessonArtworkRegistry.forProphet("nuh"),
                    title = "حضرت نوح علیہ السلام",
                    language = AppLanguage.URDU,
                    badgeText = "3 / 25",
                    arabicTitle = "نُوحٌ عَلَيْهِ السَّلَامُ",
                    subtitle = "صبر، دعوت اور طوفان کی آزمائش"
                )
            }
        }

        composeRule.onNodeWithTag("lesson_artwork_hero").assertIsDisplayed()
        composeRule.onNodeWithText("حضرت نوح علیہ السلام").assertIsDisplayed()
    }

    @Test
    fun innerBookChapters_sinCategories_repentanceAndHajjSubsections_resolveValidDiverse3DArtwork() {
        val baseArt = LessonArtworkRegistry.forProphet("musa")
        val chapterArtworks = (1..10).map { page ->
            val title = when (page) {
                1 -> "Introduction & Lineage"
                2 -> "Life in Egypt and Pharaoh"
                3 -> "Journey to Sinai Valley"
                4 -> "Quranic Tafseer and Miracles"
                5 -> "Lessons in Patience and Worship"
                6 -> "Justice and Community Leadership"
                else -> "Chapter $page Study"
            }
            LessonArtworkRegistry.forBookChapter(baseArt, title, page)
        }
        assertEquals(baseArt, chapterArtworks.first())
        assertTrue("Expected >= 5 distinct 3D chapter illustrations across 10 pages, got ${chapterArtworks.toSet().size}", chapterArtworks.toSet().size >= 5)
        chapterArtworks.forEach { resId ->
            assertNotNull("Chapter artwork $resId failed to load offline", ContextCompat.getDrawable(appContext, resId))
        }

        // All 12 Sin categories load valid 3D drawables
        val sinCategories = com.example.data.sins.SinCategory.entries
        assertEquals(12, sinCategories.size)
        val sinCatArts = sinCategories.map { LessonArtworkRegistry.forSinCategory(it.id) }
        assertTrue("Expected >= 8 distinct 3D category artworks", sinCatArts.toSet().size >= 8)
        sinCatArts.forEach { resId ->
            assertNotNull("SinCategory artwork $resId failed to load", ContextCompat.getDrawable(appContext, resId))
        }

        // Repentance topics & Hajj duas/terms/prohibitions all resolve valid offline 3D drawables
        (1..10).forEach { order ->
            val resId = LessonArtworkRegistry.forRepentanceTopic("repent_$order", order)
            assertNotNull("Repentance artwork $resId failed to load", ContextCompat.getDrawable(appContext, resId))
        }
        listOf("talbiyah", "tawaf", "safa", "arafat", "muzdalifah", "zamzam", "madinah").forEach { key ->
            assertNotNull(ContextCompat.getDrawable(appContext, LessonArtworkRegistry.forHajjDua(key, key)))
            assertNotNull(ContextCompat.getDrawable(appContext, LessonArtworkRegistry.forHajjTerm(key)))
        }
    }

    @Test
    fun lessonReaderBackdrop_andInlineChapterIllustration_renderCleanly() {
        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                com.example.ui.components.LessonReaderBackdrop(
                    artworkRes = R.drawable.img_edu_seerah_cave_hira_3d
                ) {
                    com.example.ui.components.LessonInlineChapterIllustration(
                        artworkRes = R.drawable.img_edu_hajj_arafat_mina_3d,
                        contentDescription = "Day of Arafah",
                        badgeText = "Chapter 2"
                    )
                }
            }
        }
        composeRule.onNodeWithText("Chapter 2").assertIsDisplayed()
    }
}


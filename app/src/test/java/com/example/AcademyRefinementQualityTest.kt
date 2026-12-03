package com.example

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.business.BusinessBookContentLoader
import com.example.data.hajj.HajjAcademyDataLoader
import com.example.data.huqooq.HuqooqBookContentLoader
import com.example.data.learning.QuranLearningBookLoader
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.prophets.ProphetAcademyLoader
import com.example.data.prophets.ProphetRepository
import com.example.ui.components.BookHadithBlock
import com.example.ui.components.BookReferenceDisplayItem
import com.example.ui.components.BookScriptureBlock
import com.example.ui.components.ExpandableReferencesSection
import com.example.ui.components.MethodologyReferences
import com.example.ui.components.SourcesAndMethodologyCard
import com.example.ui.theme.NooreHidayatTheme
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AcademyRefinementQualityTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        HuqooqBookContentLoader.clearCacheForTest()
        QuranLearningBookLoader.clearCacheForTest()
        BusinessBookContentLoader.clearCacheForTest()
        HajjAcademyDataLoader.clearCacheForTest()
        ProphetAcademyLoader.clearCacheForTest()
    }

    private fun normalizePara(s: String): String =
        s.trim().lowercase().replace(Regex("\\s+"), " ")

    @Test
    fun huqooqAcademy_all146BooksRefined_zeroDuplicates_andUnverifiedMirrorsCleaned() {
        val manifest = HuqooqBookContentLoader.loadManifest(appContext)
        assertEquals(146, manifest.size)

        var totalChapters = 0
        var verificationRequiredCount = 0

        manifest.forEach { entry ->
            val book = HuqooqBookContentLoader.loadBook(appContext, entry.topicId)
            assertNotNull("Missing book for ${entry.topicId}", book)
            book!!

            val expectedChapters = if (entry.topicId == "rights_01_parents") 10 else 7
            assertEquals("Unexpected chapter count for ${entry.topicId}", expectedChapters, book.pages.size)
            totalChapters += book.pages.size

            val seenEnParas = mutableSetOf<String>()
            book.pages.forEach { page ->
                page.contentEn.split("\n\n").map { normalizePara(it) }.filter { it.length > 80 }.forEach { para ->
                    assertTrue("Duplicate EN paragraph in ${entry.topicId} p.${page.pageNumber}", seenEnParas.add(para))
                }
                assertTrue("Per-page academicReferences should be cleared in ${entry.topicId} p.${page.pageNumber}", page.academicReferences.isEmpty())
                assertTrue("Per-page sourceLinks should be cleared in ${entry.topicId} p.${page.pageNumber}", page.sourceLinks.isEmpty())
            }

            book.coreBooksUsed.forEach { ref ->
                if (ref.verificationStatus.equals("verification_required", ignoreCase = true)) {
                    verificationRequiredCount++
                    assertTrue(
                        "verification_required ref must have empty URL in ${entry.topicId}: ${ref.url}",
                        ref.url.isBlank()
                    )
                }
                assertFalse("Unverified islamland.com link still present in ${entry.topicId}", ref.url.contains("islamland.com", ignoreCase = true))
                assertFalse("Unverified islamhouse.com link still present in ${entry.topicId}", ref.url.contains("islamhouse.com", ignoreCase = true))
            }
        }

        assertEquals(1025, totalChapters)
        assertTrue("Expected cleaned mirror references marked verification_required", verificationRequiredCount >= 200)
    }

    @Test
    fun quranLearningAcademy_s1L1RefinedTo8FocusedChapters_noIrrelevantTajweedRefs() {
        val book = QuranLearningBookLoader.loadBook(appContext, "s1_l1")
        assertNotNull(book)
        book!!

        assertEquals(8, book.pages.size)
        val seenEnParas = mutableSetOf<String>()
        book.pages.forEach { page ->
            page.contentEn.split("\n\n").map { normalizePara(it) }.filter { it.length > 80 }.forEach { para ->
                assertTrue("Duplicate EN paragraph in s1_l1 p.${page.pageNumber}", seenEnParas.add(para))
            }
            assertTrue("Per-page academicReferences should be cleared on p.${page.pageNumber}", page.academicReferences.isEmpty())
            assertTrue("Per-page sourceLinks should be cleared on p.${page.pageNumber}", page.sourceLinks.isEmpty())
        }

        val allCoreUrlsAndIds = book.coreBooksUsed.joinToString(" ") { "${it.bookId} ${it.title} ${it.url}" }
        assertFalse(allCoreUrlsAndIds.contains("tuhfat_al_atfal_jamzuri", ignoreCase = true))
        assertFalse(allCoreUrlsAndIds.contains("wilayatrust.org", ignoreCase = true))
        assertFalse(allCoreUrlsAndIds.contains("australianislamiclibrary.org", ignoreCase = true))
    }

    @Test
    fun businessAcademy_all4BooksRefinedTo10Chapters_andLesson1FocusesOnEntrepreneurship() {
        val ids = listOf("lesson_l1_m1", "contract_murabaha", "sector_1_retail", "spec_15_cryptocurrency")
        ids.forEach { id ->
            val book = BusinessBookContentLoader.loadBook(appContext, id)
            assertNotNull("Expected book $id", book)
            book!!
            assertEquals("Expected 10 refined chapters in $id", 10, book.pages.size)

            val seenEnParas = mutableSetOf<String>()
            book.pages.forEach { page ->
                page.contentEn.split("\n\n").map { normalizePara(it) }.filter { it.length > 80 }.forEach { para ->
                    assertTrue("Duplicate EN paragraph in $id p.${page.pageNumber}", seenEnParas.add(para))
                }
                assertTrue("Per-page references should be cleared in $id p.${page.pageNumber}", page.references.isEmpty())
                assertTrue("Per-page academicSources should be cleared in $id p.${page.pageNumber}", page.academicSources.isEmpty())
            }
        }

        val lesson1 = BusinessBookContentLoader.loadBook(appContext, "lesson_l1_m1")!!
        val combinedEn = lesson1.pages.joinToString("\n") { "${it.title.en}\n${it.contentEn}" }
        assertTrue("Lesson 1 should teach practical entrepreneurship/pricing/cash flow", combinedEn.contains("pricing", ignoreCase = true))
        assertTrue("Lesson 1 should teach practical trust/cash flow", combinedEn.contains("cash flow", ignoreCase = true) || combinedEn.contains("customer", ignoreCase = true))
        assertFalse("Lesson 1 should not be dominated by AAOIFI institutional history", combinedEn.contains("AAOIFI (1991)"))
    }

    @Test
    fun hajjAcademy_104LessonsZeroBoilerplate_6VerificationRequired_6Verified_6OfficialNotices() {
        val allLessons = HajjAcademyDataLoader.getAllLessons(appContext)
        assertEquals(104, allLessons.size)
        allLessons.forEach { lesson ->
            assertFalse(
                "Boilerplate still in ${lesson.id} EN",
                lesson.detailedExplanation.en.contains("Prophetic Context & Spiritual Reflection:")
            )
            assertFalse(
                "Boilerplate still in ${lesson.id} UR",
                lesson.detailedExplanation.ur.contains("نبوی پس منظر اور روحانی تدبر:")
            )
        }

        val books = HajjAcademyDataLoader.loadReferenceBooks(appContext)
        assertEquals(12, books.size)
        val unverified = books.filter { it.verificationStatus.equals("verification_required", ignoreCase = true) }
        val verified = books.filterNot { it.verificationStatus.equals("verification_required", ignoreCase = true) }
        assertEquals(6, unverified.size)
        assertEquals(6, verified.size)
        unverified.forEach { b ->
            assertTrue("Unverified Hajj reference ${b.id} must have empty URL", b.url.isBlank())
        }
        verified.forEach { b ->
            assertTrue("Verified Hajj reference ${b.id} must have HTTPS URL", b.url.startsWith("https://"))
        }

        val notices = HajjAcademyDataLoader.loadOfficialNotices(appContext)
        assertEquals(6, notices.size)
    }

    @Test
    fun qisasAcademy_naturalChapterCountsTotal208_zeroDuplicates_andCleanUrls() {
        val stories = ProphetRepository.allStories
        assertEquals(25, stories.size)

        var totalChapters = 0
        stories.forEach { story ->
            val book = ProphetAcademyLoader.loadBook(appContext, story.id)
            assertNotNull("Missing book for ${story.id}", book)
            book!!
            totalChapters += book.pages.size

            val seenEnParas = mutableSetOf<String>()
            book.pages.forEach { page ->
                page.contentEn.split("\n\n").map { normalizePara(it) }.filter { it.length > 80 }.forEach { para ->
                    assertTrue("Duplicate EN paragraph in ${story.id} p.${page.pageNumber}", seenEnParas.add(para))
                }
                page.historicalSources.forEach { src ->
                    assertFalse("islam.museum URL should be removed in ${story.id}", src.url.contains("islam.museum", ignoreCase = true))
                }
            }
        }
        assertEquals(208, totalChapters)

        // Concise prophets have 6 chapters; major prophets have 10 chapters
        listOf("idris", "dhulkifl", "alyasa").forEach { id ->
            assertEquals("Concise prophet $id should have 6 chapters", 6, ProphetAcademyLoader.loadBook(appContext, id)!!.pages.size)
        }
        listOf("musa", "ibrahim", "muhammad").forEach { id ->
            assertEquals("Major prophet $id should have 10 chapters", 10, ProphetAcademyLoader.loadBook(appContext, id)!!.pages.size)
        }

        val meta = ProphetAcademyLoader.loadMeta(appContext)!!
        meta.referenceBooks.forEach { ref ->
            ref.urls.forEach { url ->
                assertFalse("islam.museum URL should not appear in meta", url.contains("islam.museum", ignoreCase = true))
            }
        }
    }

    @Test
    fun globalMethodologyReferences_excludeAndroidDeveloperDocs() {
        assertEquals(6, MethodologyReferences.ALL_REFS.size)
        MethodologyReferences.ALL_REFS.forEach { ref ->
            assertFalse(
                "Android developer docs must not appear in Islamic methodology references",
                ref.url.contains("developer.android.com", ignoreCase = true)
            )
        }
    }

    @Test
    fun digitalBookComponents_neverRenderRawUrls_andGateOpenSourceOnVerificationStatus() {
        val sampleRefs = listOf(
            BookReferenceDisplayItem(
                title = "Sahih al-Bukhari — Book of Sales",
                authorOrInstitution = "Imam al-Bukhari",
                sectionOrNote = "Kitab al-Buyu'",
                url = "https://sunnah.com/bukhari/34",
                verificationStatus = "VERIFIED"
            ),
            BookReferenceDisplayItem(
                title = "Unverified Mirror Reference",
                authorOrInstitution = "Print Edition",
                sectionOrNote = "Chapter 2",
                url = "https://unverified-mirror.example.org/book",
                verificationStatus = "verification_required"
            )
        )

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                Column {
                    BookScriptureBlock(
                        referenceLabel = "Surah Al-Baqarah 2:275",
                        arabicText = "وَأَحَلَّ اللَّهُ الْبَيْعَ وَحَرَّمَ الرِّبَا",
                        translationText = "Allah has permitted trade and forbidden usury.",
                        language = AppLanguage.ENGLISH,
                        sourceUrl = "https://quran.com/2/275"
                    )
                    BookHadithBlock(
                        citationHeader = "Sahih al-Bukhari 2079",
                        bodyText = "The buyer and the seller have the option to cancel as long as they have not separated.",
                        language = AppLanguage.ENGLISH,
                        grade = "Sahih",
                        sourceUrl = "https://sunnah.com/bukhari:2079"
                    )
                    ExpandableReferencesSection(
                        references = sampleRefs,
                        language = AppLanguage.ENGLISH,
                        initiallyExpanded = false,
                        testTagPrefix = "test_refs"
                    )
                    SourcesAndMethodologyCard(language = AppLanguage.ENGLISH)
                }
            }
        }
        composeRule.waitForIdle()

        // Collapsed by default: reference items not yet visible
        composeRule.onNodeWithTag("test_refs_item_0").assertDoesNotExist()

        // Expand references section
        composeRule.onNodeWithTag("test_refs_toggle").performClick()
        composeRule.waitForIdle()

        // Verified item shows Open Source button; verification_required item does NOT
        composeRule.onNodeWithTag("test_refs_item_0").assertExists()
        composeRule.onNodeWithTag("test_refs_open_0").assertExists()
        composeRule.onNodeWithTag("test_refs_item_1").assertExists()
        composeRule.onNodeWithTag("test_refs_open_1").assertDoesNotExist()

        // Verify ZERO raw https:// or http:// or developer.android.com strings rendered anywhere in semantic tree
        val allNodes = composeRule.onAllNodes(SemanticsMatcher("all") { true }, useUnmergedTree = true)
            .fetchSemanticsNodes()
        val renderedTexts = allNodes.flatMap { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.map { it.text } ?: emptyList()
        }
        assertTrue("Expected rendered UI texts", renderedTexts.isNotEmpty())
        renderedTexts.forEach { text ->
            assertFalse("Raw https:// URL leaked into UI: $text", text.contains("https://", ignoreCase = true))
            assertFalse("Raw http:// URL leaked into UI: $text", text.contains("http://", ignoreCase = true))
            assertFalse("developer.android.com leaked into UI: $text", text.contains("developer.android.com", ignoreCase = true))
        }
    }
}

package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettingsState
import com.example.data.model.AppTheme
import com.example.data.repository.UserPreferencesRepository
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.MutedHeaderVideoConfig
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.theme.LocalAppSettings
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
class HomeScreenRedesignTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        appContext.getSharedPreferences(UserPreferencesRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun homeScreen_preservesHeaderWithoutSettingsButton_preservesPrayerCard_andRendersExact8BoxesInOrder() {
        val clicked = mutableListOf<String>()

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                AppDirectionProvider(language = AppLanguage.ENGLISH) {
                    HomeScreen(
                        language = AppLanguage.ENGLISH,
                        onNavigateToQuran = { clicked.add("quran") },
                        onNavigateToLive = { clicked.add("live") },
                        onNavigateToLectures = { clicked.add("lectures") },
                        onNavigateToLearning = { clicked.add("learning") },
                        onNavigateToMoreHub = { clicked.add("more") },
                        onNavigateToPrayerTimes = { clicked.add("prayer_times") },
                        onNavigateToSettings = { clicked.add("settings") },
                        onNavigateToHuqooqAcademy = { clicked.add("huqooq_academy") },
                        onNavigateToBusinessAcademy = { clicked.add("business_course") },
                        onNavigateToAsmaUlHusna = { clicked.add("asma_ul_husna") }
                    )
                }
            }
        }

        // 1. Header displays edited looping Harameyn video with Kaaba fallback poster & Settings shortcut removed
        composeRule.onNodeWithTag("home_header").assertIsDisplayed()
        composeRule.onNodeWithTag("home_header_image").assertIsDisplayed()
        composeRule.onNodeWithTag("home_header_video").assertIsDisplayed()
        composeRule.onAllNodesWithTag("home_settings_button").assertCountEquals(0)

        // 2. Prayer Times card positioned between Header and 8-box Grid, and circular Names of Allah button at top-right of Header
        composeRule.onNodeWithTag("home_prayer_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_asma_ul_husna_button").assertIsDisplayed()
        val headerBounds = composeRule.onNodeWithTag("home_header").getUnclippedBoundsInRoot()
        val prayerBounds = composeRule.onNodeWithTag("home_prayer_card").getUnclippedBoundsInRoot()
        val asmaBounds = composeRule.onNodeWithTag("home_asma_ul_husna_button").getUnclippedBoundsInRoot()
        val firstGridBounds = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        assertTrue(prayerBounds.top >= headerBounds.bottom)
        assertTrue(firstGridBounds.top > prayerBounds.bottom)
        assertTrue(asmaBounds.top >= headerBounds.top)
        assertTrue(asmaBounds.bottom <= headerBounds.bottom)
        assertTrue(asmaBounds.right <= headerBounds.right)
        assertTrue(asmaBounds.left > headerBounds.left)

        composeRule.onNodeWithTag("home_prayer_card").performClick()
        assertEquals(listOf("prayer_times"), clicked)
        composeRule.onNodeWithTag("home_asma_ul_husna_button").performClick()
        assertEquals("asma_ul_husna", clicked.last())

        // Zero duplicates with Bottom Navigation Bar (no duplicate Quran, More, Settings, or Quran preview card on Home)
        composeRule.onAllNodesWithTag("main_option_quran").assertCountEquals(0)
        composeRule.onAllNodesWithTag("more_options_card").assertCountEquals(0)
        composeRule.onAllNodesWithTag("main_option_settings").assertCountEquals(0)
        composeRule.onAllNodesWithTag("home_quran_kareem_card").assertCountEquals(0)

        // 3. Exact 8 unique Home options in 2-column x 4-row grid
        val expectedOrder = listOf(
            "main_option_live" to "live",
            "main_option_learning" to "learning",
            "main_option_lectures" to "lectures",
            "main_option_huqooq_academy" to "huqooq_academy",
            "main_option_business_course" to "business_course",
            "main_option_hajj_umrah" to "hajj_umrah",
            "main_option_calendar" to "calendar",
            "main_option_mosque_finder" to "mosque_finder"
        )

        expectedOrder.forEach { (tag, dest) ->
            composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
            if (dest in setOf("live", "learning", "lectures", "huqooq_academy", "business_course")) {
                assertEquals(dest, clicked.last())
            }
        }

        // Verify 2-column row geometry in LTR
        val r1Left = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        val r1Right = composeRule.onNodeWithTag("main_option_learning").getUnclippedBoundsInRoot()
        val r2Left = composeRule.onNodeWithTag("main_option_lectures").getUnclippedBoundsInRoot()
        val r2Right = composeRule.onNodeWithTag("main_option_huqooq_academy").getUnclippedBoundsInRoot()
        val r3Left = composeRule.onNodeWithTag("main_option_business_course").getUnclippedBoundsInRoot()
        val r3Right = composeRule.onNodeWithTag("main_option_hajj_umrah").getUnclippedBoundsInRoot()
        val r4Left = composeRule.onNodeWithTag("main_option_calendar").getUnclippedBoundsInRoot()
        val r4Right = composeRule.onNodeWithTag("main_option_mosque_finder").getUnclippedBoundsInRoot()

        assertTrue(r1Left.left < r1Right.left)
        assertTrue(r2Left.left < r2Right.left)
        assertTrue(r3Left.left < r3Right.left)
        assertTrue(r4Left.left < r4Right.left)
        assertTrue(r1Left.bottom <= r2Left.top)
        assertTrue(r2Left.bottom <= r3Left.top)
        assertTrue(r3Left.bottom <= r4Left.top)
    }

    @Test
    fun homeScreen_respectsShowHomePrayerCardToggle() {
        var showPrayer by mutableStateOf(true)

        composeRule.setContent {
            NooreHidayatTheme(settings = AppSettingsState(showHomePrayerCard = showPrayer)) {
                HomeScreen(
                    language = AppLanguage.ENGLISH,
                    onNavigateToQuran = {},
                    onNavigateToLive = {},
                    onNavigateToLectures = {},
                    onNavigateToLearning = {},
                    onNavigateToMoreHub = {},
                    onNavigateToPrayerTimes = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeRule.onAllNodesWithTag("home_prayer_card").assertCountEquals(1)
        showPrayer = false
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("home_prayer_card").assertCountEquals(0)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h560dp")
    fun homeScreen_supportsUrduArabicHindiEnglishAndRtlLayoutOnSmallScreens() {
        var activeLanguage by mutableStateOf(AppLanguage.URDU)

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                AppDirectionProvider(language = activeLanguage) {
                    HomeScreen(
                        language = activeLanguage,
                        onNavigateToQuran = {},
                        onNavigateToLive = {},
                        onNavigateToLectures = {},
                        onNavigateToLearning = {},
                        onNavigateToMoreHub = {},
                        onNavigateToPrayerTimes = {},
                        onNavigateToSettings = {}
                    )
                }
            }
        }

        // Urdu (RTL): first column box is placed to the RIGHT of second column box
        composeRule.onNodeWithTag("main_option_live").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("اسلامی کاروبار").performScrollTo().assertIsDisplayed()

        val urFirst = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        val urSecond = composeRule.onNodeWithTag("main_option_learning").getUnclippedBoundsInRoot()
        assertTrue("Expected RTL ordering in Urdu", urFirst.left > urSecond.left)

        // Arabic (RTL)
        activeLanguage = AppLanguage.ARABIC
        composeRule.waitForIdle()
        composeRule.onNodeWithText("التجارة الإسلامية").performScrollTo().assertIsDisplayed()
        val arFirst = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        val arSecond = composeRule.onNodeWithTag("main_option_learning").getUnclippedBoundsInRoot()
        assertTrue("Expected RTL ordering in Arabic", arFirst.left > arSecond.left)

        // Hindi (LTR)
        activeLanguage = AppLanguage.HINDI
        composeRule.waitForIdle()
        composeRule.onNodeWithText("इस्लामी व्यापार").performScrollTo().assertIsDisplayed()
        val hiFirst = composeRule.onNodeWithTag("main_option_live").getUnclippedBoundsInRoot()
        val hiSecond = composeRule.onNodeWithTag("main_option_learning").getUnclippedBoundsInRoot()
        assertTrue("Expected LTR ordering in Hindi", hiFirst.left < hiSecond.left)

        // English (LTR)
        activeLanguage = AppLanguage.ENGLISH
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Islami Business Course").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun moreHub_preservesAllExistingFeatures() {
        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MoreHubScreen(
                    language = AppLanguage.ENGLISH,
                    onBack = {},
                    onNavigate = {}
                )
            }
        }

        val expectedTags = listOf(
            "hub_item_hadith",
            "hub_item_tasbeeh",
            "hub_item_zakat",
            "hub_item_ramadan",
            "hub_item_seerah",
            "hub_item_missed_salah",
            "hub_item_stories_prophets",
            "hub_item_shifa_ruqyah",
            "hub_item_sins_encyclopedia"
        )
        expectedTags.forEach { tag ->
            composeRule.onNodeWithTag("more_hub_grid").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed()
        }
        // Strictly zero duplicates with HomeScreen or Bottom Nav Bar
        composeRule.onAllNodesWithTag("hub_item_prayer").assertCountEquals(0)
        composeRule.onAllNodesWithTag("hub_item_duas").assertCountEquals(0)
        composeRule.onAllNodesWithTag("hub_item_hajj_umrah").assertCountEquals(0)
        composeRule.onAllNodesWithTag("hub_item_calendar").assertCountEquals(0)
        composeRule.onAllNodesWithTag("hub_item_mosque_finder").assertCountEquals(0)
        composeRule.onAllNodesWithTag("hub_item_bookmarks").assertCountEquals(0)
        composeRule.onAllNodesWithTag("hub_item_asma").assertCountEquals(0)
        composeRule.onAllNodesWithTag("hub_item_business_academy").assertCountEquals(0)
    }

    @Test
    fun homeHeaderOfflineVideoResourceAndPlaybackConfigAreValid() {
        assertEquals(R.raw.harameyn_header_loop, MutedHeaderVideoConfig.HEADER_VIDEO_RAW_RES)
        assertEquals(60, MutedHeaderVideoConfig.TARGET_DURATION_SECONDS)
        assertEquals(60_000L, MutedHeaderVideoConfig.TARGET_DURATION_MS)
        assertEquals(24, MutedHeaderVideoConfig.TARGET_FPS)
        assertEquals(0f, MutedHeaderVideoConfig.MUTED_VOLUME, 0.0001f)

        // Verify strictly offline android.resource URI (zero external streaming URL)
        val offlineUri = MutedHeaderVideoConfig.buildOfflineVideoUri(appContext)
        assertEquals("android.resource", offlineUri.scheme)
        assertEquals(appContext.packageName, offlineUri.authority)
        assertEquals(
            MutedHeaderVideoConfig.HEADER_VIDEO_RAW_RES.toString(),
            offlineUri.lastPathSegment
        )

        // Verify bundled res/raw MP4 exists, is non-empty, and starts with valid ISO BMFF ftyp box
        appContext.resources.openRawResource(MutedHeaderVideoConfig.HEADER_VIDEO_RAW_RES).use { stream ->
            val header = ByteArray(12)
            val bytesRead = stream.read(header)
            assertEquals("MP4 header must be readable from res/raw", 12, bytesRead)
            val boxType = String(header, 4, 4, Charsets.US_ASCII)
            assertEquals("Bundled raw asset must be a valid MP4 container", "ftyp", boxType)
        }

        // Verify BT.601 TV-range YUV_420_888 -> ARGB conversion produces accurate bright white
        val yWhite = ByteArray(4) { 235.toByte() }
        val uNeutral = ByteArray(1) { 128.toByte() }
        val vNeutral = ByteArray(1) { 128.toByte() }
        val outWhite = IntArray(4)
        MutedHeaderVideoConfig.convertYuv420PlanesToArgb(
            yBytes = yWhite,
            uBytes = uNeutral,
            vBytes = vNeutral,
            yRowStride = 2,
            yPixelStride = 1,
            uRowStride = 1,
            uPixelStride = 1,
            vRowStride = 1,
            vPixelStride = 1,
            cropLeft = 0,
            cropTop = 0,
            width = 2,
            height = 2,
            outArgb = outWhite
        )
        assertEquals(0xFFFFFFFF.toInt(), outWhite[0])
        assertTrue("Bright frame must pass non-black guard", MutedHeaderVideoConfig.isFrameNonBlack(outWhite, 2, 2))
        assertFalse(
            "Pure black frame must be rejected by non-black guard",
            MutedHeaderVideoConfig.isFrameNonBlack(IntArray(25) { 0xFF000000.toInt() }, 5, 5)
        )

        // Verify center-crop math preserves aspect ratio cleanly for phone and wide tablet headers
        val phoneCrop = MutedHeaderVideoConfig.computeCenterCropRect(768, 432, 400f, 240f)
        assertEquals(432, phoneCrop.height)
        assertTrue(phoneCrop.width in 715..725)
        assertTrue(phoneCrop.offsetX > 0)

        val tabletCrop = MutedHeaderVideoConfig.computeCenterCropRect(768, 432, 960f, 240f)
        assertEquals(768, tabletCrop.width)
        assertEquals(192, tabletCrop.height)
        assertEquals(120, tabletCrop.offsetY)

        // Verify playback gating across lifecycle, foreground video players, and errors
        assertTrue(
            MutedHeaderVideoConfig.shouldPlay(
                isTestOrPreview = false,
                isLifecycleActive = true,
                activeForegroundVideoCount = 0,
                hasUnrecoverableError = false
            )
        )
        assertFalse(
            MutedHeaderVideoConfig.shouldPlay(
                isTestOrPreview = false,
                isLifecycleActive = false,
                activeForegroundVideoCount = 0,
                hasUnrecoverableError = false
            )
        )
        assertFalse(
            MutedHeaderVideoConfig.shouldPlay(
                isTestOrPreview = false,
                isLifecycleActive = true,
                activeForegroundVideoCount = 1,
                hasUnrecoverableError = false
            )
        )
        assertFalse(
            MutedHeaderVideoConfig.shouldPlay(
                isTestOrPreview = false,
                isLifecycleActive = true,
                activeForegroundVideoCount = 0,
                hasUnrecoverableError = true
            )
        )
    }

    @Test
    fun visualCardShareEngineRendersFullCardPngAndBuildsImageOnlyShareIntent() {
        val spec = com.example.ui.components.ShareCardSpec(
            artworkRes = R.drawable.img_quran_theme_nur_light_3d,
            badgeText = "Surah 1:1",
            title = "Divine Light & Guidance",
            arabicText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ۝1",
            sections = listOf(
                com.example.ui.components.ShareCardSection(
                    label = "Translation",
                    body = "In the name of Allah, the Entirely Merciful, the Especially Merciful."
                )
            ),
            referenceText = "Surah Al-Fatihah 1:1",
            footerAppName = "Noor-e-Hidayat",
            language = AppLanguage.ENGLISH
        )

        val pngFile = com.example.ui.components.VisualCardShareEngine.renderCardToPngFile(appContext, spec)
        assertTrue("Rendered card PNG must exist", pngFile.exists())
        assertTrue("Rendered card PNG must be non-empty", pngFile.length() > 1024L)

        val shareIntent = com.example.ui.components.VisualCardShareEngine.createShareImageIntent(
            context = appContext,
            spec = spec,
            chooserTitle = "Share"
        )
        assertEquals(android.content.Intent.ACTION_SEND, shareIntent.action)
        assertEquals("image/png", shareIntent.type)
        assertNotNull("Share intent must attach rendered card URI in EXTRA_STREAM", shareIntent.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM))
        assertNull("Share intent must share full card image, not plain text", shareIntent.getStringExtra(android.content.Intent.EXTRA_TEXT))
        assertTrue(
            "Share intent must grant read URI permission",
            (shareIntent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0
        )
    }
}

package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.location.QiblaLocationProvider
import com.example.data.location.QiblaLocationState
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.mosque.MosqueGoogleMapsHelper
import com.example.data.mosque.MosqueLocationErrorReason
import com.example.data.mosque.MosqueLocationFix
import com.example.data.mosque.MosqueLocationPrecision
import com.example.data.mosque.MosqueLocationProvider
import com.example.data.mosque.MosqueLocationStatus
import com.example.data.mosque.MosqueSearchResult
import com.example.data.mosque.NearbyMosque
import com.example.data.mosque.NearbyMosqueRepository
import com.example.data.seerah.SeerahEra
import com.example.data.seerah.SeerahRepository
import com.example.data.seerah.SourceCredibilityTier
import com.example.ui.screens.seerah.SeerahScreen
import com.example.ui.screens.mosque.MosqueFinderScreen
import com.example.ui.theme.NooreHidayatTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MosqueFinderAndSeerahTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        MosqueGoogleMapsHelper.testInternetOverride = true
        MosqueLocationProvider.testFetcherOverride = null
        MosqueLocationProvider.testLiveFlowOverride = null
        QiblaLocationProvider.testFetcherOverride = null
        QiblaLocationProvider.testLiveFlowOverride = null
        NearbyMosqueRepository.testSearchOverride = { lat, lon, label ->
            MosqueSearchResult(
                centerLatitude = lat,
                centerLongitude = lon,
                areaLabel = label,
                mosques = listOf(
                    NearbyMosque(
                        id = "node_1001",
                        nameDefault = "Jamia Masjid Al-Noor",
                        nameEn = "Jamia Masjid Al-Noor",
                        nameUr = "جامع مسجد النور",
                        nameAr = "جامع النور",
                        nameHi = null,
                        latitude = lat + 0.001,
                        longitude = lon + 0.001,
                        distanceMeters = 140.0,
                        bearingDegrees = 45.0,
                        address = "Main Boulevard",
                        isJamiMasjid = true
                    ),
                    NearbyMosque(
                        id = "node_1002",
                        nameDefault = "Masjid Bilal",
                        nameEn = "Masjid Bilal",
                        nameUr = "مسجد بلال",
                        nameAr = "مسجد بلال",
                        nameHi = null,
                        latitude = lat + 0.003,
                        longitude = lon - 0.001,
                        distanceMeters = 350.0,
                        bearingDegrees = 340.0,
                        address = "Sector B",
                        isJamiMasjid = false
                    )
                ),
                searchRadiusMeters = 5_000,
                errorMessage = null
            )
        }
        SeerahRepository.resetForTest(appContext)
    }

    @After
    fun tearDown() {
        MosqueGoogleMapsHelper.testInternetOverride = null
        MosqueLocationProvider.testFetcherOverride = null
        MosqueLocationProvider.testLiveFlowOverride = null
        QiblaLocationProvider.testFetcherOverride = null
        QiblaLocationProvider.testLiveFlowOverride = null
        NearbyMosqueRepository.testSearchOverride = null
    }

    private fun setGpsProviderEnabled(enabled: Boolean) {
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val shadowLm = shadowOf(lm)
        shadowLm.setProviderEnabled(LocationManager.GPS_PROVIDER, enabled)
        shadowLm.setProviderEnabled(LocationManager.NETWORK_PROVIDER, enabled)
    }

    // -------------------------------------------------------------------------
    // Mosque Finder — In-App Google Maps URL & Security Allowlist Tests
    // -------------------------------------------------------------------------

    @Test
    fun mosqueGoogleMapsUrl_buildsEncodedNearbyAndSearchUrls_andRejectsInvalidCoords() {
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=mosques%20near%20-33.868820,151.209296",
            MosqueGoogleMapsHelper.buildNearbyMosquesUrl(-33.868820, 151.209296)
        )

        // Specific mosque search keeps exact mosque query
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=Faisal%20Mosque%20Islamabad",
            MosqueGoogleMapsHelper.buildSearchMosquesUrl("Faisal Mosque Islamabad", 31.45, 73.13)
        )

        // Area/city search automatically scopes to mosques near that area
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=mosques%20near%20Model%20Town%20Lahore",
            MosqueGoogleMapsHelper.buildSearchMosquesUrl("Model Town Lahore", null, null)
        )

        // Generic single keyword "mosque" with GPS uses real user coordinates
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=mosques%20near%2041.008238,28.978359",
            MosqueGoogleMapsHelper.buildSearchMosquesUrl("mosque", 41.008238, 28.978359)
        )

        // Blank search without GPS falls back to general mosques query (no hardcoded city)
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=mosques",
            MosqueGoogleMapsHelper.buildSearchMosquesUrl("   ", null, null)
        )

        // Invalid coordinates must return null
        assertNull(MosqueGoogleMapsHelper.buildNearbyMosquesUrl(Double.NaN, 73.0))
        assertNull(MosqueGoogleMapsHelper.buildNearbyMosquesUrl(95.0, 73.0))
        assertNull(MosqueGoogleMapsHelper.buildNearbyMosquesUrl(31.0, -181.0))

        // Uninitialized (0.0, 0.0) Location stub must be rejected
        val emptyStub = Location("stub").apply {
            latitude = 0.0
            longitude = 0.0
            time = 0L
        }
        assertFalse(MosqueLocationProvider.isUsableLocation(emptyStub))
    }

    @Test
    fun mosqueWebViewAllowlist_keepsNavigationInsideGoogleMapsAndBlocksUnsafeSchemes() {
        assertTrue(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("https://www.google.com/maps/search/?api=1&query=mosques"))
        assertTrue(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("https://maps.google.com/maps?q=mosque"))
        assertTrue(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("https://www.google.com.pk/maps/place/Test"))
        assertTrue(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("https://maps.app.goo.gl/abc123"))

        // Reject HTTP, unsafe schemes, and non-Google domains
        assertFalse(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("http://www.google.com/maps"))
        assertFalse(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("javascript:alert(1)"))
        assertFalse(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("file:///etc/passwd"))
        assertFalse(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("intent://maps.google.com/#Intent;end"))
        assertFalse(MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl("https://evil.example.com/maps"))

        // Extract safe HTTPS Google Maps fallback URL from intent:// redirect (never opens external app)
        val safeIntent = "intent://maps.google.com/?q=mosque#Intent;scheme=https;package=com.google.android.apps.maps;" +
            "S.browser_fallback_url=https%3A%2F%2Fwww.google.com%2Fmaps%2Fsearch%2F%3Fapi%3D1%26query%3Dmosques;end"
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=mosques",
            MosqueGoogleMapsHelper.extractSafeFallbackUrlFromIntentUri(safeIntent)
        )

        // Reject non-Google fallback inside intent://
        val maliciousIntent = "intent://evil/#Intent;S.browser_fallback_url=https%3A%2F%2Fevil.example.com%2Fphish;end"
        assertNull(MosqueGoogleMapsHelper.extractSafeFallbackUrlFromIntentUri(maliciousIntent))

        // Verify EEA consent wall redirect converts cleanly to embed Google Maps URL
        val consentWallUrl = "https://consent.google.com/m?continue=https%3A%2F%2Fwww.google.com%2Fmaps%2Fsearch%2F%3Fapi%3D1%26query%3Dmosques%2520near%252031.52,74.35&gl=DE&hl=de"
        val bypassed = MosqueGoogleMapsHelper.convertConsentRedirectToEmbedUrl(consentWallUrl, "en")
        assertTrue(bypassed != null && bypassed.startsWith("https://maps.google.com/maps?") && bypassed.contains("output=embed"))

        // Verify interactive nearby mosques URL uses consent-free embed Google Maps
        val interactiveUrl = MosqueGoogleMapsHelper.buildInteractiveNearbyMosquesUrl(31.5204, 74.3587, "mosques", 15, "ur")
        assertTrue(interactiveUrl != null && interactiveUrl.contains("output=embed") && interactiveUrl.contains("hl=ur"))
    }

    @Test
    fun nearbyMosqueParser_returnsOnlyVerifiedMosques_deduplicatesAndRejectsNonMosques() {
        val sampleOverpassJson = """
            {
              "elements": [
                {
                  "type": "node",
                  "id": 101,
                  "lat": 31.5208,
                  "lon": 74.3589,
                  "tags": {
                    "amenity": "place_of_worship",
                    "religion": "muslim",
                    "name": "Jamia Masjid Al-Huda",
                    "addr:street": "Garden Road"
                  }
                },
                {
                  "type": "way",
                  "id": 102,
                  "center": { "lat": 31.52085, "lon": 74.35895 },
                  "tags": {
                    "building": "mosque",
                    "religion": "muslim"
                  }
                },
                {
                  "type": "node",
                  "id": 201,
                  "lat": 31.5250,
                  "lon": 74.3600,
                  "tags": {
                    "building": "mosque",
                    "name": "Masjid Quba"
                  }
                },
                {
                  "type": "node",
                  "id": 301,
                  "lat": 31.5210,
                  "lon": 74.3590,
                  "tags": {
                    "amenity": "place_of_worship",
                    "religion": "christian",
                    "name": "St. Mary Church"
                  }
                },
                {
                  "type": "node",
                  "id": 302,
                  "lat": 31.5215,
                  "lon": 74.3592,
                  "tags": {
                    "shop": "supermarket",
                    "name": "Madina Mart"
                  }
                }
              ]
            }
        """.trimIndent()

        val mosques = NearbyMosqueRepository.parseOverpassMosquesJson(sampleOverpassJson, 31.5204, 74.3587)
        // Must contain ONLY the 2 unique verified mosques (node 101 + way 102 deduplicated; church & shop rejected)
        assertEquals(2, mosques.size)
        assertEquals("Jamia Masjid Al-Huda", mosques[0].nameDefault)
        assertTrue(mosques[0].isJamiMasjid)
        assertEquals("Garden Road", mosques[0].address)
        assertEquals("Masjid Quba", mosques[1].nameDefault)
        assertFalse(mosques[1].isJamiMasjid)
        assertTrue(mosques[0].distanceMeters < mosques[1].distanceMeters)
    }

    @Test
    fun photonMosqueParser_acceptsOnlyVerifiedMosques_andRejectsShopsChurchesRoads() {
        val samplePhotonJson = """
            {
              "features": [
                {
                  "geometry": { "coordinates": [74.3591, 31.5212] },
                  "properties": {
                    "osm_type": "N",
                    "osm_id": 5001,
                    "osm_key": "amenity",
                    "osm_value": "place_of_worship",
                    "name": "Masjid Al-Falah",
                    "city": "Lahore"
                  }
                },
                {
                  "geometry": { "coordinates": [74.3595, 31.5218] },
                  "properties": {
                    "osm_type": "W",
                    "osm_id": 5002,
                    "osm_key": "shop",
                    "osm_value": "convenience",
                    "name": "Masjid Corner Store"
                  }
                },
                {
                  "geometry": { "coordinates": [74.3599, 31.5220] },
                  "properties": {
                    "osm_type": "N",
                    "osm_id": 5003,
                    "osm_key": "amenity",
                    "osm_value": "place_of_worship",
                    "name": "Grace Baptist Church"
                  }
                },
                {
                  "geometry": { "coordinates": [74.3602, 31.5222] },
                  "properties": {
                    "osm_type": "W",
                    "osm_id": 5004,
                    "osm_key": "highway",
                    "osm_value": "residential",
                    "name": "Mosque Road"
                  }
                }
              ]
            }
        """.trimIndent()

        val mosques = NearbyMosqueRepository.parsePhotonMosquesJson(samplePhotonJson, 31.5204, 74.3587)
        assertEquals(1, mosques.size)
        assertEquals("Masjid Al-Falah", mosques[0].nameDefault)
        assertEquals("Lahore", mosques[0].address)
    }

    // -------------------------------------------------------------------------
    // Mosque Finder — Embedded In-App Google Maps & Search Bar UI Tests
    // -------------------------------------------------------------------------

    @Test
    fun mosqueFinderScreen_embedsGoogleMapsInsideAppWithSearchBar_andNeverLeavesApp() {
        shadowOf(appContext).grantPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        setGpsProviderEnabled(true)

        MosqueLocationProvider.testFetcherOverride = {
            MosqueLocationStatus.FixAvailable(
                MosqueLocationFix(
                    latitude = 41.008238,
                    longitude = 28.978359,
                    accuracyMeters = 12f,
                    precision = MosqueLocationPrecision.PRECISE
                )
            )
        }

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MosqueFinderScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        // Verify header, search bar, quick chips, and embedded Google Maps WebView are rendered
        composeRule.onNodeWithTag("mosque_header_title").assertTextEquals("Mosque Finder")
        composeRule.onNodeWithTag("mosque_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_search_submit_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_chip_nearby").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_chip_jami").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_embedded_google_map").assertIsDisplayed()

        // Verify verified nearby mosques list renders with exact nearest mosque
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithTag("mosque_verified_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("mosque_list_item_0").assertIsDisplayed()

        // Search inside the in-app search bar
        composeRule.onNodeWithTag("mosque_search_input").performTextInput("Faisal Mosque")
        composeRule.onNodeWithTag("mosque_search_submit_btn").performClick()
        composeRule.waitForIdle()

        // Tap Jami Masjid & Nearby quick chips
        composeRule.onNodeWithTag("mosque_chip_jami").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mosque_chip_nearby").performClick()
        composeRule.waitForIdle()

        // CRITICAL: Must NEVER launch any external app or browser — stays 100% inside the app!
        assertNull("Mosque Finder must stay inside the app", shadowOf(appContext).nextStartedActivity)
    }

    @Test
    fun mosqueFinderScreen_permissionMissing_keepsMapAndSearchUsableWithBanner() {
        shadowOf(appContext).denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        setGpsProviderEnabled(true)

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MosqueFinderScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mosque_permission_card").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_grant_permission_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_embedded_google_map").assertIsDisplayed()
        assertNull(shadowOf(appContext).nextStartedActivity)
    }

    @Test
    fun mosqueFinderScreen_gpsDisabled_showsBannerAndKeepsMapSearchUsable() {
        shadowOf(appContext).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        setGpsProviderEnabled(false)

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MosqueFinderScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mosque_gps_disabled_card").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_open_location_settings_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_embedded_google_map").assertIsDisplayed()
        assertNull(shadowOf(appContext).nextStartedActivity)
    }

    @Test
    fun mosqueFinderScreen_offline_showsOfflineCardAndRetry() {
        shadowOf(appContext).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        setGpsProviderEnabled(true)
        MosqueGoogleMapsHelper.testInternetOverride = false

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MosqueFinderScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mosque_offline_card").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_retry_btn").assertIsDisplayed()
    }

    @Test
    fun mosqueFinderScreen_locationTimeout_showsCompactErrorWithRetry() {
        shadowOf(appContext).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        setGpsProviderEnabled(true)
        MosqueLocationProvider.testFetcherOverride = {
            MosqueLocationStatus.Error(MosqueLocationErrorReason.TIMEOUT)
        }

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MosqueFinderScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mosque_error_card").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_retry_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("mosque_embedded_google_map").assertIsDisplayed()
    }

    @Test
    fun mosqueFinderScreen_urduHeaderAndQiblaTabPreserved() {
        shadowOf(appContext).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        setGpsProviderEnabled(true)
        MosqueLocationProvider.testFetcherOverride = { MosqueLocationStatus.IdleReady }
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.GpsDisabled }

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MosqueFinderScreen(language = AppLanguage.URDU, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mosque_header_title").assertTextEquals("مسجد تلاش کریں")
        composeRule.onNodeWithTag("mosque_embedded_google_map").assertIsDisplayed()

        // Switch to Qibla Finder tab and confirm embedded QiblaScreen still mounts cleanly
        composeRule.onNodeWithTag("mosque_tab_qibla").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mosque_embedded_qibla_pane").assertIsDisplayed()
    }

    @Test
    fun mosqueFinderScreen_liveLocationMovement_autoRefreshesNearbyMosques() {
        shadowOf(appContext).grantPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        setGpsProviderEnabled(true)

        val fetchedCoords = mutableListOf<Pair<Double, Double>>()
        NearbyMosqueRepository.testSearchOverride = { lat, lon, label ->
            fetchedCoords.add(lat to lon)
            MosqueSearchResult(
                centerLatitude = lat,
                centerLongitude = lon,
                areaLabel = label,
                mosques = listOf(
                    NearbyMosque(
                        id = "mosque_${lat.toInt()}_${lon.toInt()}",
                        nameDefault = if (lat > 32.0) "Faisal Mosque" else "Badshahi Mosque",
                        nameEn = if (lat > 32.0) "Faisal Mosque" else "Badshahi Mosque",
                        nameUr = null,
                        nameAr = null,
                        nameHi = null,
                        latitude = lat + 0.001,
                        longitude = lon + 0.001,
                        distanceMeters = 120.0,
                        bearingDegrees = 30.0,
                        address = "Auto-GPS Area",
                        isJamiMasjid = true
                    )
                ),
                searchRadiusMeters = 5_000,
                errorMessage = null
            )
        }

        val liveFlow = kotlinx.coroutines.flow.MutableStateFlow<MosqueLocationStatus>(
            MosqueLocationStatus.FixAvailable(
                MosqueLocationFix(31.5204, 74.3587, 12f, MosqueLocationPrecision.PRECISE)
            )
        )
        MosqueLocationProvider.testLiveFlowOverride = { liveFlow }

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                MosqueFinderScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitUntil(3_000L) { fetchedCoords.size >= 1 }
        assertEquals(31.5204, fetchedCoords.first().first, 0.001)

        // Simulate travelling to Islamabad (>75m away) -> should automatically re-fetch mosques without tapping Refresh
        liveFlow.value = MosqueLocationStatus.FixAvailable(
            MosqueLocationFix(33.7294, 73.0372, 10f, MosqueLocationPrecision.PRECISE)
        )
        composeRule.waitUntil(3_000L) { fetchedCoords.any { it.first > 33.0 } }
        assertEquals(33.7294, fetchedCoords.last().first, 0.001)
    }

    // -------------------------------------------------------------------------
    // Preserved Seerah Nabi ﷺ Tests
    // -------------------------------------------------------------------------

    @Test
    fun seerahCatalog_coversAll9Eras_all8Battles_all13Traits_and3TierIntegrity() {
        val articles = SeerahRepository.allArticles
        assertEquals(33, articles.size)
        assertEquals((1..33).toList(), articles.map { it.orderIndex })

        assertEquals(SeerahEra.entries.toSet(), articles.map { it.era }.toSet())

        val battleIds = articles.filter { it.era == SeerahEra.BATTLES_EXPEDITIONS }.map { it.id }
        assertEquals(8, battleIds.size)
        listOf("badr", "uhud", "khandaq", "hudaybiyyah", "khaybar", "conquest_makkah", "hunayn", "tabuk").forEach { key ->
            assertTrue("Missing battle $key", battleIds.any { it.contains(key) })
        }

        val charCount = articles.count { it.era == SeerahEra.CHARACTER_PERSONAL_LIFE }
        assertEquals(13, charCount)

        articles.forEach { article ->
            assertTrue("Missing citations for ${article.id}", article.citations.isNotEmpty())
            assertTrue("Missing external reference links for ${article.id}", article.referenceLinks.isNotEmpty())
            AppLanguage.entries.forEach { lang ->
                assertTrue(article.textFor(article.title, lang).isNotBlank())
                assertTrue(article.textFor(article.overview, lang).isNotBlank())
                assertTrue(article.textFor(article.lessonsToday, lang).isNotBlank())
            }
            article.citations.filter { it.tier == SourceCredibilityTier.TIER_2_CLASSICAL_SEERAH }.forEach { cit ->
                val badge = cit.tier.shortBadge(AppLanguage.ENGLISH)
                assertTrue(badge.contains("Not Sahih Hadith"))
            }
        }
    }

    @Test
    fun seerahScreen_searchBookmarksProgressResumeAndAll10ReaderSections() {
        val iqraResults = SeerahRepository.searchArticles("96:1")
        assertTrue(iqraResults.any { it.id == "seerah_03_cave_hira_first_revelation" })
        val hadithResults = SeerahRepository.searchArticles("Bukhari 349")
        assertTrue(hadithResults.any { it.id == "seerah_06_isra_miraj_aqabah" })

        composeRule.setContent {
            NooreHidayatTheme(selectedTheme = AppTheme.EMERALD_GOLD) {
                SeerahScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("seerah_progress_count").assertTextEquals("0 / 33")

        composeRule.onNodeWithTag("seerah_era_beginning_of_revelation")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seerah_list_container")
            .performScrollToNode(hasTestTag("seerah_article_seerah_03_cave_hira_first_revelation"))
        composeRule.onNodeWithTag("seerah_article_seerah_03_cave_hira_first_revelation").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("seerah_reader_toolbar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("seerah_detail_title").assertExists()
        composeRule.onNodeWithTag("seerah_reader_toolbar").assertExists()
        composeRule.onNodeWithTag("seerah_detail_chronology").assertExists()
        composeRule.onNodeWithTag("seerah_detail_lazy_reader")
            .performScrollToNode(hasTestTag("seerah_deep_section_historical_background"))
        composeRule.onNodeWithTag("seerah_deep_section_historical_background").assertExists()
        composeRule.onNodeWithTag("seerah_detail_lazy_reader")
            .performScrollToNode(hasTestTag("seerah_detail_tier1_citations"))
        composeRule.onNodeWithTag("seerah_detail_tier1_citations").assertExists()
        composeRule.onNodeWithTag("seerah_detail_lazy_reader")
            .performScrollToNode(hasTestTag("seerah_detail_secondary_citations"))
        composeRule.onNodeWithTag("seerah_detail_secondary_citations").assertExists()
        composeRule.onNodeWithTag("seerah_detail_lazy_reader")
            .performScrollToNode(hasTestTag("seerah_detail_next_milestone"))
        composeRule.onNodeWithTag("seerah_detail_next_milestone").assertExists()
        composeRule.onNodeWithTag("seerah_detail_lazy_reader")
            .performScrollToNode(hasTestTag("seerah_detail_links"))
        composeRule.onNodeWithTag("seerah_detail_links").assertExists()

        composeRule.onNodeWithTag("seerah_detail_bookmark_btn").performClick()
        composeRule.onNodeWithTag("seerah_next_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("top_bar_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seerah_progress_count").assertTextEquals("2 / 33")
        composeRule.onNodeWithTag("seerah_resume_card").assertExists()
    }
}

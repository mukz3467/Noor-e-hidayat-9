package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.location.QiblaCalculator
import com.example.data.location.QiblaGoogleMapsHelper
import com.example.data.location.QiblaLocationErrorReason
import com.example.data.location.QiblaLocationFix
import com.example.data.location.QiblaLocationPrecision
import com.example.data.location.QiblaLocationProvider
import com.example.data.location.QiblaLocationState
import com.example.data.model.AppLanguage
import com.example.ui.screens.QiblaScreen
import com.example.ui.theme.NooreHidayatTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QiblaFinderRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        QiblaLocationProvider.testFetcherOverride = null
        QiblaLocationProvider.testLiveFlowOverride = null
        setNetworkConnected(true)
    }

    @After
    fun tearDown() {
        QiblaLocationProvider.testFetcherOverride = null
        QiblaLocationProvider.testLiveFlowOverride = null
    }

    private fun setNetworkConnected(connected: Boolean) {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val shadowCm = Shadows.shadowOf(cm)
        if (connected) {
            val activeNetwork = cm.activeNetwork
            if (activeNetwork != null) {
                val caps = ShadowNetworkCapabilities.newInstance()
                Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                shadowCm.setNetworkCapabilities(activeNetwork, caps)
            }
        } else {
            shadowCm.setDefaultNetworkActive(false)
            cm.activeNetwork?.let { net ->
                val emptyCaps = ShadowNetworkCapabilities.newInstance()
                shadowCm.setNetworkCapabilities(net, emptyCaps)
            }
        }
    }

    private fun registerActivityForIntent(packageName: String, className: String, filter: IntentFilter) {
        val shadowPm = Shadows.shadowOf(appContext.packageManager)
        val resolveInfo = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                this.packageName = packageName
                this.name = className
            }
        }
        val component = android.content.ComponentName(packageName, className)
        shadowPm.addActivityIfNotPresent(component)
        shadowPm.addIntentFilterForActivity(component, filter)
        shadowPm.addResolveInfoForIntent(
            Intent(Intent.ACTION_VIEW, android.net.Uri.parse(QiblaGoogleMapsHelper.buildKaabaLocationUrl())).apply {
                if (packageName == QiblaGoogleMapsHelper.GOOGLE_MAPS_PACKAGE) {
                    setPackage(packageName)
                }
            },
            resolveInfo
        )
    }

    @Test
    fun permissionDenied_showsPermissionCardAndNeverShowsFakeBearing() {
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Shadows.shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_permission_card").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_allow_permission_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("qibla_result_card").assertCountEquals(0)
        composeRule.onAllNodesWithTag("qibla_bearing_value").assertCountEquals(0)
    }

    @Test
    fun gpsDisabled_showsGpsErrorStateAndNeverShowsHardcodedCity() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Shadows.shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, false)
        Shadows.shadowOf(lm).setProviderEnabled(LocationManager.NETWORK_PROVIDER, false)

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_gps_off_card").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_enable_gps_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("qibla_result_card").assertCountEquals(0)
    }

    @Test
    fun preciseLocationGranted_displaysSingleFullscreen3DQiblaMapWithNoDuplicateCards() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(
            latitude = 51.5074,
            longitude = -0.1278,
            accuracyMeters = 12f,
            precision = QiblaLocationPrecision.PRECISE,
            placeLabel = "London, United Kingdom"
        )
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        // Single fullscreen 3D map with compact bearing pill — no duplicate compass panel or extra cards
        composeRule.onNodeWithTag("qibla_live_map_view").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("118.99°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("SE")
        composeRule.onNodeWithTag("qibla_distance_value").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_cardinal_n").assertExists()

        // Confirm duplicate compass card & extra text boxes are completely removed
        composeRule.onAllNodesWithTag("qibla_live_compass_panel").assertCountEquals(0)
        composeRule.onAllNodesWithTag("qibla_location_status_card").assertCountEquals(0)
        composeRule.onAllNodesWithTag("qibla_explanation_text").assertCountEquals(0)
        composeRule.onAllNodesWithTag("qibla_open_google_maps_btn").assertCountEquals(0)
    }

    @Test
    fun locationTimeout_showsErrorCardWithRetryAndNoFakeResult() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        QiblaLocationProvider.testFetcherOverride = {
            QiblaLocationState.Error(QiblaLocationErrorReason.TIMEOUT)
        }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_error_card").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_retry_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("qibla_result_card").assertCountEquals(0)
    }

    @Test
    fun offlineMode_showsOfflinePillWhileLocalGpsBearingStillWorks() {
        setNetworkConnected(false)
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(
            latitude = -33.8688,
            longitude = 151.2093,
            accuracyMeters = 20f,
            precision = QiblaLocationPrecision.PRECISE,
            placeLabel = null
        )
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_offline_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("277.50°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("W")
    }

    @Test
    fun refreshLocation_updatesBearingAcrossMultipleGeographicLocations() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val locations = listOf(
            QiblaLocationFix(40.7128, -74.0060, 15f, QiblaLocationPrecision.PRECISE, "New York"),
            QiblaLocationFix(35.6762, 139.6503, 18f, QiblaLocationPrecision.PRECISE, "Tokyo")
        )
        val callIndex = AtomicInteger(0)
        QiblaLocationProvider.testFetcherOverride = {
            val fix = locations[callIndex.getAndIncrement().coerceAtMost(locations.lastIndex)]
            QiblaLocationState.Ready(fix, QiblaCalculator.calculate(fix.latitude, fix.longitude)!!)
        }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("58.48°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("NE")

        // Tap floating Refresh button -> switches to Tokyo -> bearing updates cleanly
        composeRule.onNodeWithTag("qibla_refresh_location_btn").performClick()
        composeRule.waitForIdle()
        val expectedTokyoBearing = QiblaCalculator.calculate(35.6762, 139.6503)!!.formattedBearing()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains(expectedTokyoBearing)
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("NW")
    }

    @Test
    fun googleMapsLaunch_prefersGoogleMapsAppWhenInstalled_andFallsBackToBrowserWhenMissing() {
        val httpsFilter = IntentFilter(Intent.ACTION_VIEW).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            addCategory(Intent.CATEGORY_BROWSABLE)
            addDataScheme("https")
        }

        registerActivityForIntent("com.android.chrome", "com.google.android.apps.chrome.Main", httpsFilter)

        val browserResult = QiblaGoogleMapsHelper.openKaabaInGoogleMaps(appContext)
        assertEquals(QiblaGoogleMapsHelper.MapsLaunchResult.OPENED_IN_BROWSER, browserResult)
        val launchedBrowserIntent = Shadows.shadowOf(appContext).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, launchedBrowserIntent.action)
        assertEquals(QiblaGoogleMapsHelper.buildKaabaLocationUrl(), launchedBrowserIntent.dataString)
        assertNull("Fallback browser intent should not pin Google Maps package", launchedBrowserIntent.`package`)

        registerActivityForIntent(
            QiblaGoogleMapsHelper.GOOGLE_MAPS_PACKAGE,
            "com.google.android.maps.MapsActivity",
            httpsFilter
        )

        val mapsResult = QiblaGoogleMapsHelper.openKaabaInGoogleMaps(appContext)
        assertEquals(QiblaGoogleMapsHelper.MapsLaunchResult.OPENED_IN_GOOGLE_MAPS, mapsResult)
        val launchedMapsIntent = Shadows.shadowOf(appContext).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, launchedMapsIntent.action)
        assertEquals(QiblaGoogleMapsHelper.GOOGLE_MAPS_PACKAGE, launchedMapsIntent.`package`)
        assertEquals(QiblaGoogleMapsHelper.buildKaabaLocationUrl(), launchedMapsIntent.dataString)
    }

    @Test
    fun qiblaLocationProvider_rejectsUninitializedZeroLocationStub() {
        val zeroStub = Location("gps").apply {
            latitude = 0.0
            longitude = 0.0
            time = 0L
        }
        assertEquals(false, QiblaLocationProvider.isUsableLocation(zeroStub))

        val validRealFix = Location("gps").apply {
            latitude = 31.5204
            longitude = 74.3587
            accuracy = 14f
            time = System.currentTimeMillis()
        }
        assertTrue(QiblaLocationProvider.isUsableLocation(validRealFix))
    }

    @Test
    fun urduLocalization_rendersEmbeddedFullscreenQiblaMapCleanly() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(24.8607, 67.0011, 16f, QiblaLocationPrecision.PRECISE)
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.URDU, onBack = {}, embeddedMode = true)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_live_map_view").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains(calc.formattedBearing())
        composeRule.onNodeWithTag("qibla_map_layer_satellite").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_map_layer_street").assertIsDisplayed()
    }

    @Test
    fun interactiveFullscreenMap_switchesLayersAndControlsCleanly() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val fix = QiblaLocationFix(
            latitude = 31.5204,
            longitude = 74.3587,
            accuracyMeters = 12f,
            precision = QiblaLocationPrecision.PRECISE,
            placeLabel = "Lahore, Pakistan"
        )
        val calc = QiblaCalculator.calculate(fix.latitude, fix.longitude)!!
        QiblaLocationProvider.testFetcherOverride = { QiblaLocationState.Ready(fix, calc) }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_map_layer_satellite").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_map_layer_street").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("qibla_map_layer_satellite").performClick()

        composeRule.onNodeWithTag("qibla_live_map_view").assertIsDisplayed()
        composeRule.onNodeWithTag("qibla_map_zoom_in").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("qibla_map_zoom_out").assertIsDisplayed().performClick()

        composeRule.onNodeWithTag("qibla_map_full_path_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("qibla_map_recenter_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun liveLocationStream_autoUpdatesQiblaBearingWhenDeviceMoves() {
        val shadowApp = Shadows.shadowOf(appContext)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        val liveFlow = kotlinx.coroutines.flow.MutableStateFlow<QiblaLocationState>(
            QiblaLocationState.Ready(
                fix = QiblaLocationFix(31.5204, 74.3587, 10f, QiblaLocationPrecision.PRECISE, "Lahore, Pakistan"),
                calculation = QiblaCalculator.calculate(31.5204, 74.3587)!!
            )
        )
        QiblaLocationProvider.testLiveFlowOverride = { liveFlow }

        composeRule.setContent {
            NooreHidayatTheme {
                QiblaScreen(language = AppLanguage.ENGLISH, onBack = {})
            }
        }
        composeRule.waitForIdle()

        val lahoreBearing = QiblaCalculator.calculate(31.5204, 74.3587)!!.formattedBearing()
        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains(lahoreBearing)
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("W")

        // Simulate user travelling to London without tapping Refresh
        val londonFix = QiblaLocationFix(51.5074, -0.1278, 12f, QiblaLocationPrecision.PRECISE, "London, United Kingdom")
        liveFlow.value = QiblaLocationState.Ready(
            fix = londonFix,
            calculation = QiblaCalculator.calculate(londonFix.latitude, londonFix.longitude)!!
        )
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("qibla_bearing_value").assertTextContains("118.99°")
        composeRule.onNodeWithTag("qibla_cardinal_sector").assertTextContains("SE")
    }
}

package com.example

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.os.Looper
import android.util.Log
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.data.location.AppLocationManager
import com.example.data.media.MediaImageLoaderConfig
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.notification.DailyReminderScheduler
import com.example.data.notification.PrayerNotificationManager
import com.example.data.podcast.PodcastRefreshWorker
import com.example.data.ramadan.RamadanDailyRefreshWorker
import com.example.data.ramadan.RamadanRepository
import com.example.data.repository.IslamicCalendarRepository
import com.example.data.repository.PrayerCalculator
import com.example.data.repository.QuranAudioManager
import com.example.data.repository.QuranData
import com.example.data.repository.QuranOfflineSyncManager
import com.example.data.repository.QuranTafseerRepository
import com.example.data.repository.UserPreferencesRepository
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.AppLogoTransitionMode
import com.example.ui.components.AppLogoTransitionOverlay
import com.example.ui.components.FullscreenVideoController
import com.example.ui.components.LocalFullscreenVideoController
import com.example.ui.components.NoorBottomTab
import com.example.ui.components.NoorLuxuryBottomNavBar
import com.example.ui.screens.*
import com.example.ui.screens.asma.AsmaUlHusnaScreen
import com.example.ui.screens.hajj.HajjUmrahScreen
import com.example.ui.screens.mosque.MosqueFinderScreen
import com.example.ui.screens.ramadan.RamadanCompanionScreen
import com.example.data.prophets.ProphetRepository
import com.example.data.salah.MissedSalahRepository
import com.example.ui.screens.prophets.StoriesOfProphetsScreen
import com.example.ui.screens.salah.MissedSalahScreen
import com.example.ui.screens.seerah.SeerahScreen
import com.example.ui.screens.business.BusinessAcademyScreen
import com.example.ui.screens.huqooq.HuqooqAcademyScreen
import com.example.ui.screens.shifa.ShifaRuqyahScreen
import com.example.ui.screens.sins.SinsEncyclopediaScreen
import com.example.ui.theme.NooreHidayatTheme

sealed class Screen {
    object Home : Screen()
    object QuranList : Screen()
    data class QuranReader(val surahNumber: Int) : Screen()
    object LiveStream : Screen()
    data class Lectures(val initialQuery: String? = null) : Screen()
    object Learning : Screen()
    object MoreHub : Screen()
    data class Hadith(val initialHadithId: String? = null) : Screen()
    data class PrayerTimes(val openAzanSettings: Boolean = false) : Screen()
    object Qibla : Screen()
    object Zakat : Screen()
    data class Duas(val initialDuaId: String? = null) : Screen()
    object Tasbeeh : Screen()
    object Calendar : Screen()
    object Podcasts : Screen()
    object Bookmarks : Screen()
    object RamadanCompanion : Screen()
    object AsmaUlHusna : Screen()
    object HajjUmrah : Screen()
    object MosqueFinder : Screen()
    object Seerah : Screen()
    object MissedSalahTracker : Screen()
    object StoriesOfProphets : Screen()
    data class BusinessAcademy(val returnToMoreHub: Boolean = false) : Screen()
    object HuqooqAcademy : Screen()
    object ShifaRuqyah : Screen()
    object SinsEncyclopedia : Screen()
    object Settings : Screen()
}

class MainActivity : ComponentActivity() {

    private lateinit var preferencesRepo: UserPreferencesRepository
    private val fullscreenController = FullscreenVideoController()

    override fun onDestroy() {
        fullscreenController.detachHost()
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var safetyNetInstalled = false

        private fun installBackgroundSafetyNet() {
            if (safetyNetInstalled) return
            safetyNetInstalled = true
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                val isMainThread = thread === Looper.getMainLooper().thread
                if (!isMainThread && throwable is Exception) {
                    Log.e("AppSafetyNet", "Caught background thread exception on ${thread.name}", throwable)
                } else {
                    previous?.uncaughtException(thread, throwable)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installBackgroundSafetyNet()
        val appCtx = applicationContext
        // Ultra-fast (<5ms) essential required for Frame 1 only
        preferencesRepo = UserPreferencesRepository(appCtx)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        applyImmersiveFullscreen()

        // Run all heavy disk, WorkManager, AlarmManager, font, localization & repository initializers
        // off the UI thread in staged waves so Frame 1 renders instantaneously (<1 second) at 60fps.
        val bgExceptionHandler = CoroutineExceptionHandler { _, throwable ->
            Log.e("MainActivity", "Background startup task failed safely", throwable)
        }
        lifecycleScope.launch(Dispatchers.IO + bgExceptionHandler) {
            runCatching { AppLocationManager.initializeAndRefreshIfPermitted(appCtx) }
            runCatching { PrayerCalculator.init(appCtx) }
            runCatching { IslamicCalendarRepository.init(appCtx) }
            runCatching { com.example.ui.theme.preloadUrduFonts(appCtx) }

            // Wave 2: Warm full localization & Quran metadata off the UI thread after Frame 1
            delay(350L)
            runCatching { com.example.localization.AppLocalization.warmUp() }
            runCatching { QuranData.init(appCtx) }
            runCatching { QuranTafseerRepository.init(appCtx) }

            // Wave 3: Defer WorkManager, AlarmManager & secondary repositories past startup animation
            delay(1_850L)
            runCatching { NoorWorkManagerBootstrap.ensureInitialized(appCtx) }
            runCatching { QuranAudioManager.init(appCtx) }
            runCatching { PrayerNotificationManager.init(appCtx) }
            runCatching { PrayerNotificationManager.scheduleNextRollingWindow(appCtx, reason = "app_cold_start") }
            runCatching { DailyReminderScheduler.rescheduleAll(appCtx) }
            runCatching { RamadanRepository.init(appCtx) }
            runCatching { RamadanDailyRefreshWorker.schedulePeriodicRefresh(appCtx) }
            runCatching { PodcastRefreshWorker.schedulePeriodicRefresh(appCtx) }
            runCatching { QuranOfflineSyncManager.startAutoSync(appCtx, initialDelayMs = 4_000L) }
            runCatching { MissedSalahRepository.init(appCtx) }
            runCatching { ProphetRepository.init(appCtx) }
        }

        setContent {
            val appSettings by preferencesRepo.appSettings.collectAsStateWithLifecycle()
            val language = appSettings.language
            val theme = appSettings.theme

            var isPinUnlocked by remember { mutableStateOf(!appSettings.isPinLockEnabled) }
            LaunchedEffect(appSettings.isPinLockEnabled) {
                if (!appSettings.isPinLockEnabled) {
                    isPinUnlocked = true
                }
            }

            var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
            var showOpeningAnimation by rememberSaveable { mutableStateOf(true) }
            var showEndingAnimation by remember { mutableStateOf(false) }

            // Exit fullscreen video BEFORE popping app navigation when Back is pressed;
            // on Home screen, play the graceful logo ending animation before closing.
            if (showEndingAnimation) {
                BackHandler {
                    finishGracefully()
                }
            } else if (fullscreenController.isFullscreen) {
                BackHandler {
                    fullscreenController.exitFullscreen()
                }
            } else if (currentScreen !is Screen.Home) {
                BackHandler {
                    currentScreen = when (val s = currentScreen) {
                        is Screen.QuranReader -> Screen.QuranList
                        is Screen.Bookmarks -> Screen.Settings
                        is Screen.BusinessAcademy -> if (s.returnToMoreHub) Screen.MoreHub else Screen.Home
                        is Screen.RamadanCompanion,
                        is Screen.Hadith,
                        is Screen.Tasbeeh,
                        is Screen.Zakat,
                        is Screen.Seerah,
                        is Screen.MissedSalahTracker,
                        is Screen.StoriesOfProphets,
                        is Screen.ShifaRuqyah,
                        is Screen.SinsEncyclopedia -> Screen.MoreHub
                        else -> Screen.Home
                    }
                }
            } else {
                BackHandler {
                    showOpeningAnimation = false
                    showEndingAnimation = true
                }
            }

            CompositionLocalProvider(LocalFullscreenVideoController provides fullscreenController) {
                NooreHidayatTheme(selectedTheme = theme, settings = appSettings) {
                    AppDirectionProvider(language = language) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                if (appSettings.isPinLockEnabled && !isPinUnlocked) {
                                    PinUnlockOverlay(
                                        language = language,
                                        onVerifyPin = { pin -> preferencesRepo.verifyAppPin(pin) },
                                        onUnlocked = { isPinUnlocked = true }
                                    )
                                } else {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    val showBottomNav = !fullscreenController.isFullscreen && (
                                        currentScreen is Screen.Home ||
                                            currentScreen is Screen.QuranList ||
                                            currentScreen is Screen.MoreHub ||
                                            (currentScreen is Screen.Duas && (currentScreen as Screen.Duas).initialDuaId == null) ||
                                            currentScreen is Screen.Settings
                                        )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .then(
                                                if (showBottomNav) {
                                                    Modifier.consumeWindowInsets(WindowInsets.navigationBars)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                when (val screen = currentScreen) {
                            is Screen.Home -> {
                                HomeScreen(
                                    language = language,
                                    onNavigateToQuran = { currentScreen = Screen.QuranList },
                                    onNavigateToLive = { currentScreen = Screen.LiveStream },
                                    onNavigateToLectures = { query -> currentScreen = Screen.Lectures(query) },
                                    onNavigateToLearning = { currentScreen = Screen.Learning },
                                    onNavigateToMoreHub = { currentScreen = Screen.MoreHub },
                                    onNavigateToPrayerTimes = { currentScreen = Screen.PrayerTimes() },
                                    onNavigateToSettings = { currentScreen = Screen.Settings },
                                    onNavigateToHuqooqAcademy = { currentScreen = Screen.HuqooqAcademy },
                                    onNavigateToBusinessAcademy = { currentScreen = Screen.BusinessAcademy(returnToMoreHub = false) },
                                    onNavigateToAsmaUlHusna = { currentScreen = Screen.AsmaUlHusna },
                                    onNavigateToHajjUmrah = { currentScreen = Screen.HajjUmrah },
                                    onNavigateToCalendar = { currentScreen = Screen.Calendar },
                                    onNavigateToMosqueFinder = { currentScreen = Screen.MosqueFinder },
                                    onLanguageChanged = { newLang -> preferencesRepo.setLanguage(newLang) }
                                )
                            }
                            is Screen.QuranList -> {
                                QuranListScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home },
                                    onSelectSurah = { surahNumber ->
                                        currentScreen = Screen.QuranReader(surahNumber)
                                    }
                                )
                            }
                            is Screen.QuranReader -> {
                                QuranReaderScreen(
                                    surahNumber = screen.surahNumber,
                                    language = language,
                                    onBack = { currentScreen = Screen.QuranList },
                                    onNavigateToSurah = { newSurah ->
                                        currentScreen = Screen.QuranReader(newSurah)
                                    }
                                )
                            }
                            is Screen.LiveStream -> {
                                LiveStreamScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.Lectures -> {
                                LecturesScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home },
                                    initialQuery = screen.initialQuery
                                )
                            }
                            is Screen.Learning -> {
                                LearningScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.MoreHub -> {
                                MoreHubScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home },
                                    onNavigate = { destinationId ->
                                        currentScreen = when (destinationId) {
                                            "hadith" -> Screen.Hadith()
                                            "duas" -> Screen.Duas()
                                            "tasbeeh" -> Screen.Tasbeeh
                                            "prayer_times" -> Screen.PrayerTimes(openAzanSettings = false)
                                            "qibla" -> Screen.MosqueFinder
                                            "zakat" -> Screen.Zakat
                                            "calendar" -> Screen.Calendar
                                            "podcasts" -> Screen.Lectures()
                                            "ramadan_companion" -> Screen.RamadanCompanion
                                            "hajj_umrah" -> Screen.HajjUmrah
                                            "mosque_finder" -> Screen.MosqueFinder
                                            "seerah" -> Screen.Seerah
                                            "missed_salah" -> Screen.MissedSalahTracker
                                            "stories_prophets" -> Screen.StoriesOfProphets
                                            "business_academy" -> Screen.BusinessAcademy(returnToMoreHub = true)
                                            "shifa_ruqyah" -> Screen.ShifaRuqyah
                                            "sins_encyclopedia" -> Screen.SinsEncyclopedia
                                            "settings" -> Screen.Settings
                                            else -> Screen.Home
                                        }
                                    }
                                )
                            }
                            is Screen.Hadith -> {
                                HadithScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub },
                                    initialHadithId = screen.initialHadithId
                                )
                            }
                            is Screen.PrayerTimes -> {
                                PrayerTimesScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home },
                                    openSettingsInitially = screen.openAzanSettings
                                )
                            }
                            is Screen.Qibla -> {
                                QiblaScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.Zakat -> {
                                ZakatScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub }
                                )
                            }
                            is Screen.Duas -> {
                                DuasScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home },
                                    initialDuaId = screen.initialDuaId
                                )
                            }
                            is Screen.Tasbeeh -> {
                                TasbeehScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub }
                                )
                            }
                            is Screen.Calendar -> {
                                HijriCalendarScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.Podcasts -> {
                                PodcastsScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.Bookmarks -> {
                                BookmarksScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Settings },
                                    onNavigateToSurah = { surahNumber ->
                                        currentScreen = Screen.QuranReader(surahNumber)
                                    },
                                    onNavigateToHadith = { hadithId ->
                                        currentScreen = Screen.Hadith(initialHadithId = hadithId)
                                    },
                                    onNavigateToDuas = { duaId ->
                                        currentScreen = Screen.Duas(initialDuaId = duaId)
                                    }
                                )
                            }
                            is Screen.RamadanCompanion -> {
                                RamadanCompanionScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub },
                                    onOpenQuranReader = { surahNum ->
                                        currentScreen = Screen.QuranReader(surahNum)
                                    },
                                    onOpenPrayerTimes = {
                                        currentScreen = Screen.PrayerTimes(openAzanSettings = false)
                                    }
                                )
                            }
                            is Screen.AsmaUlHusna -> {
                                AsmaUlHusnaScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.HajjUmrah -> {
                                HajjUmrahScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.MosqueFinder -> {
                                MosqueFinderScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.Seerah -> {
                                SeerahScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub }
                                )
                            }
                            is Screen.MissedSalahTracker -> {
                                MissedSalahScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub }
                                )
                            }
                            is Screen.StoriesOfProphets -> {
                                StoriesOfProphetsScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub },
                                    onOpenSeerah = { currentScreen = Screen.Seerah }
                                )
                            }
                            is Screen.BusinessAcademy -> {
                                BusinessAcademyScreen(
                                    language = language,
                                    onBack = {
                                        currentScreen = if (screen.returnToMoreHub) Screen.MoreHub else Screen.Home
                                    }
                                )
                            }
                            is Screen.HuqooqAcademy -> {
                                HuqooqAcademyScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                            is Screen.ShifaRuqyah -> {
                                ShifaRuqyahScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub }
                                )
                            }
                            is Screen.SinsEncyclopedia -> {
                                SinsEncyclopediaScreen(
                                    language = language,
                                    onBack = { currentScreen = Screen.MoreHub }
                                )
                            }
                            is Screen.Settings -> {
                                SettingsScreen(
                                    currentLanguage = language,
                                    currentTheme = theme,
                                    onLanguageSelected = { newLang ->
                                        preferencesRepo.setLanguage(newLang)
                                    },
                                    onThemeSelected = { newTheme ->
                                        preferencesRepo.setTheme(newTheme)
                                    },
                                    onNavigateToBookmarks = { currentScreen = Screen.Bookmarks },
                                    onNavigateToPrayerTimes = { currentScreen = Screen.PrayerTimes(openAzanSettings = true) },
                                    onNavigateToQibla = { currentScreen = Screen.Qibla },
                                    onBack = { currentScreen = Screen.Home }
                                )
                            }
                        }
                                    }

                                    // Exact Reference 5-Tab Champagne Gold Bottom Navigation Bar
                                    // Shown cleanly across screens (hidden during QuranReader audio bar and fullscreen video)
                                    if (showBottomNav) {
                                        val activeBottomTab = when (currentScreen) {
                                            is Screen.Home,
                                            is Screen.AsmaUlHusna,
                                            is Screen.PrayerTimes,
                                            is Screen.LiveStream,
                                            is Screen.Lectures,
                                            is Screen.Learning,
                                            is Screen.HuqooqAcademy,
                                            is Screen.BusinessAcademy,
                                            is Screen.HajjUmrah,
                                            is Screen.Calendar,
                                            is Screen.MosqueFinder,
                                            is Screen.Qibla -> NoorBottomTab.HOME
                                            is Screen.QuranList,
                                            is Screen.QuranReader -> NoorBottomTab.QURAN
                                            is Screen.Duas -> NoorBottomTab.DUAS
                                            is Screen.Settings,
                                            is Screen.Bookmarks -> NoorBottomTab.SETTINGS
                                            else -> NoorBottomTab.ISLAMIC
                                        }
                                        NoorLuxuryBottomNavBar(
                                            activeTab = activeBottomTab,
                                            language = language,
                                            onSelectTab = { selectedTab ->
                                                currentScreen = when (selectedTab) {
                                                    NoorBottomTab.HOME -> Screen.Home
                                                    NoorBottomTab.QURAN -> Screen.QuranList
                                                    NoorBottomTab.ISLAMIC -> Screen.MoreHub
                                                    NoorBottomTab.DUAS -> Screen.Duas()
                                                    NoorBottomTab.SETTINGS -> Screen.Settings
                                                }
                                            }
                                        )
                                    }
                                }
                                }
                    }

                            // Fullscreen Video Overlay Container driven by WebChromeClient.onShowCustomView
                            if (fullscreenController.isFullscreen) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black)
                                )
                            }
                            AndroidView(
                                factory = { ctx ->
                                    FrameLayout(ctx).apply {
                                        visibility = View.GONE
                                        setBackgroundColor(android.graphics.Color.BLACK)
                                        fullscreenController.attachHost(this@MainActivity, this)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            if (showOpeningAnimation) {
                                AppLogoTransitionOverlay(
                                    mode = AppLogoTransitionMode.OPENING,
                                    language = language,
                                    onFinished = { showOpeningAnimation = false }
                                )
                            } else if (showEndingAnimation) {
                                AppLogoTransitionOverlay(
                                    mode = AppLogoTransitionMode.ENDING,
                                    language = language,
                                    onFinished = { finishGracefully() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun finishGracefully() {
        runCatching {
            finish()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
            } else {
                @Suppress("DEPRECATION")
                overridePendingTransition(0, 0)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveFullscreen()
        }
    }

    private fun applyImmersiveFullscreen() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } catch (_: Exception) {
        }
    }
}

@Composable
private fun PinUnlockOverlay(
    language: AppLanguage,
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .testTag("app_pin_lock_overlay")
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = when (language) {
                        AppLanguage.URDU -> "ایپ لاک"
                        AppLanguage.ARABIC -> "قفل التطبيق"
                        AppLanguage.HINDI -> "ऐप लॉक"
                        AppLanguage.ENGLISH -> "App Lock"
                    },
                    tint = com.example.ui.theme.NoorChampagneGold,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = when (language) {
                        AppLanguage.URDU -> "ایپ لاک — پن کوڈ درج کریں"
                        AppLanguage.ARABIC -> "قفل التطبيق — أدخل الرمز السري"
                        AppLanguage.HINDI -> "ऐप लॉक — पिन कोड दर्ज करें"
                        AppLanguage.ENGLISH -> "App Locked — Enter PIN"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                            pinInput = it
                            isError = false
                        }
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = isError,
                    label = {
                        Text(
                            when (language) {
                                AppLanguage.URDU -> "4 ہندسوں کا پن"
                                AppLanguage.ARABIC -> "رمز من 4 أرقام"
                                AppLanguage.HINDI -> "4 अंकों का पिन"
                                AppLanguage.ENGLISH -> "4-Digit PIN"
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("app_pin_unlock_input")
                )
                if (isError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "غلط پن کوڈ، دوبارہ کوشش کریں"
                            AppLanguage.ARABIC -> "الرمز غير صحيح، حاول مرة أخرى"
                            AppLanguage.HINDI -> "गलत पिन, पुनः प्रयास करें"
                            AppLanguage.ENGLISH -> "Incorrect PIN. Try again."
                        },
                        color = Color.Black,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (onVerifyPin(pinInput)) {
                            onUnlocked()
                        } else {
                            isError = true
                            pinInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = com.example.ui.theme.NoorChampagneGold,
                        contentColor = Color.Black
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NoorIslamicGreen.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("app_pin_unlock_btn")
                ) {
                    Text(
                        when (language) {
                            AppLanguage.URDU -> "ان لاک کریں"
                            AppLanguage.ARABIC -> "فتح التطبيق"
                            AppLanguage.HINDI -> "अनलॉक करें"
                            AppLanguage.ENGLISH -> "Unlock"
                        },
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}


package com.example.ui.screens.mosque

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.mosque.MosqueGoogleMapsHelper
import com.example.data.mosque.MosqueLocationFix
import com.example.data.mosque.MosqueLocationProvider
import com.example.data.mosque.MosqueLocationStatus
import com.example.data.mosque.MosqueRouteResult
import com.example.data.mosque.NearbyMosque
import com.example.data.mosque.NearbyMosqueRepository
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DThumbnail
import com.example.ui.screens.QiblaScreen
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorPureBlack
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlCanvas
import com.example.ui.theme.NoorWarmPearlElevated
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale

private val SearchSurfacePearl = NoorWarmPearl.copy(alpha = 0.96f)

/**
 * Mosque & Qibla Finder screen.
 *
 * - Tab 0: Dedicated **Mosque-Only Finder** powered by OpenStreetMap Overpass API
 *   (`amenity=place_of_worship` + `religion=muslim` / `building=mosque`), interactive
 *   Mosque-Only Leaflet map, sorted nearby mosque list with exact distances & in-app walking routes.
 * - Tab 1: Embedded sensor-free Qibla Finder ([QiblaScreen]).
 */
@Composable
fun MosqueFinderScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var activeSectionTab by remember { mutableIntStateOf(0) } // 0 = Mosque Finder, 1 = Qibla Finder
    var searchQuery by remember { mutableStateOf("") }
    var jamiOnlyFilter by remember { mutableStateOf(false) }
    var permissionDeniedByUser by remember { mutableStateOf(false) }
    var lastFix by remember { mutableStateOf<MosqueLocationFix?>(null) }
    var isOffline by remember { mutableStateOf(!MosqueGoogleMapsHelper.isInternetAvailable(context)) }
    var locationStatus by remember {
        mutableStateOf(
            MosqueLocationProvider.inspectCurrentStatus(
                context = context,
                wasDeniedByUser = false,
                lastFix = null
            )
        )
    }

    var mapCenterLat by remember { mutableStateOf<Double?>(null) }
    var mapCenterLon by remember { mutableStateOf<Double?>(null) }
    var activeAreaLabel by remember { mutableStateOf<String?>(null) }
    var allMosques by remember { mutableStateOf<List<NearbyMosque>>(emptyList()) }
    var selectedMosqueId by remember { mutableStateOf<String?>(null) }
    var activeRoute by remember { mutableStateOf<MosqueRouteResult?>(null) }
    var isLoadingMosques by remember { mutableStateOf(false) }
    var isLoadingRoute by remember { mutableStateOf(false) }
    var mosqueErrorMsg by remember { mutableStateOf<String?>(null) }
    var mapLoadError by remember { mutableStateOf(false) }
    val mapsController = remember { EmbeddedGoogleMapsController() }
    val mapLangCode = remember(language) {
        when (language) {
            AppLanguage.URDU -> "ur"
            AppLanguage.ARABIC -> "ar"
            AppLanguage.HINDI -> "hi"
            AppLanguage.ENGLISH -> "en"
        }
    }
    val initialGoogleMapsUrl = remember(mapLangCode) {
        MosqueGoogleMapsHelper.buildGeneralEmbedMosquesUrl(mapLangCode)
    }

    // Live foreground auto-GPS tracking state
    var isScreenResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var liveTrackingTrigger by remember { mutableIntStateOf(0) }
    var isFollowingLiveGps by remember { mutableStateOf(true) }
    var lastSyncedMapLat by remember { mutableStateOf<Double?>(null) }
    var lastSyncedMapLon by remember { mutableStateOf<Double?>(null) }
    var lastSyncedJamiMode by remember { mutableStateOf<Boolean?>(null) }

    var activeLocateJob by remember { mutableStateOf<Job?>(null) }
    var activeSearchJob by remember { mutableStateOf<Job?>(null) }
    var activeRouteJob by remember { mutableStateOf<Job?>(null) }

    val displayedMosques = remember(allMosques, jamiOnlyFilter) {
        if (!jamiOnlyFilter) {
            allMosques
        } else {
            val jamiList = allMosques.filter { it.isJamiMasjid }
            jamiList.ifEmpty { allMosques }
        }
    }

    val loadNearbyMosquesForCoords: (Double, Double, String?, Int) -> Unit = { lat, lon, label, radius ->
        activeSearchJob?.cancel()
        activeRouteJob?.cancel()
        activeRoute = null
        selectedMosqueId = null
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) {
            locationStatus = MosqueLocationStatus.Offline
        } else {
            mapCenterLat = lat
            mapCenterLon = lon
            activeAreaLabel = label
            activeSearchJob = scope.launch {
                isLoadingMosques = true
                mosqueErrorMsg = null
                try {
                    val result = kotlinx.coroutines.withTimeoutOrNull(10_500L) {
                        NearbyMosqueRepository.fetchNearbyMosques(
                            latitude = lat,
                            longitude = lon,
                            initialRadiusMeters = radius,
                            areaLabel = label
                        )
                    }
                    if (result != null) {
                        allMosques = result.mosques
                        mosqueErrorMsg = result.errorMessage
                        if (result.mosques.isNotEmpty()) {
                            selectedMosqueId = result.mosques.first().id
                        }
                    } else {
                        allMosques = emptyList()
                        mosqueErrorMsg = MosqueStrings.noMosquesFoundBody(language)
                    }
                } finally {
                    isLoadingMosques = false
                }
            }
        }
    }

    val applyLiveFixToMapAndList: (MosqueLocationFix, Boolean, Boolean) -> Unit = { fix, onlyJami, forceRefresh ->
        lastFix = fix
        locationStatus = MosqueLocationStatus.FixAvailable(fix)
        val prevLat = lastSyncedMapLat
        val prevLon = lastSyncedMapLon
        val movedEnough = prevLat == null || prevLon == null ||
            MosqueLocationProvider.distanceMetersBetween(
                prevLat,
                prevLon,
                fix.latitude,
                fix.longitude
            ) >= MosqueLocationProvider.AUTO_MAP_REFRESH_DISTANCE_METERS
        val jamiChanged = lastSyncedJamiMode != onlyJami

        if (forceRefresh || (isFollowingLiveGps && (movedEnough || jamiChanged))) {
            lastSyncedMapLat = fix.latitude
            lastSyncedMapLon = fix.longitude
            lastSyncedJamiMode = onlyJami
            jamiOnlyFilter = onlyJami
            mapLoadError = false
            val gmapsUrl = MosqueGoogleMapsHelper.buildInteractiveNearbyMosquesUrl(
                latitude = fix.latitude,
                longitude = fix.longitude,
                term = if (onlyJami) "Jami Masjid" else "mosques",
                zoom = 15,
                languageCode = mapLangCode
            ) ?: MosqueGoogleMapsHelper.buildGeneralEmbedMosquesUrl(mapLangCode)
            mapsController.loadUrl(gmapsUrl, forceReloadIfSame = forceRefresh)
            loadNearbyMosquesForCoords(
                fix.latitude,
                fix.longitude,
                null,
                if (onlyJami) 10_000 else 5_000
            )
        }
    }

    val fetchGpsAndLoadMosques: (Boolean) -> Unit = { onlyJami ->
        activeLocateJob?.cancel()
        isFollowingLiveGps = true
        jamiOnlyFilter = onlyJami
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) {
            locationStatus = MosqueLocationStatus.Offline
        } else if (!MosqueLocationProvider.hasAnyLocationPermission(context)) {
            locationStatus = MosqueLocationStatus.PermissionRequired(wasDenied = permissionDeniedByUser)
        } else if (!MosqueLocationProvider.isLocationServiceEnabled(context)) {
            locationStatus = MosqueLocationStatus.GpsDisabled
        } else {
            activeLocateJob = scope.launch {
                locationStatus = MosqueLocationStatus.Locating
                val result = MosqueLocationProvider.fetchSingleMosqueLocation(
                    context = context,
                    wasDeniedByUser = permissionDeniedByUser
                )
                locationStatus = result
                if (result is MosqueLocationStatus.FixAvailable) {
                    applyLiveFixToMapAndList(result.fix, onlyJami, true)
                }
            }
            liveTrackingTrigger += 1
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            MosqueLocationProvider.hasAnyLocationPermission(context)
        if (granted) {
            permissionDeniedByUser = false
            fetchGpsAndLoadMosques(jamiOnlyFilter)
        } else {
            permissionDeniedByUser = true
            locationStatus = MosqueLocationStatus.PermissionRequired(wasDenied = true)
        }
    }

    val requestNearbyGpsWithPermission: (Boolean) -> Unit = { onlyJami ->
        keyboardController?.hide()
        focusManager.clearFocus()
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) {
            locationStatus = MosqueLocationStatus.Offline
        } else if (!MosqueLocationProvider.hasAnyLocationPermission(context)) {
            if (!permissionDeniedByUser) {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            } else {
                locationStatus = MosqueLocationStatus.PermissionRequired(wasDenied = true)
            }
        } else if (!MosqueLocationProvider.isLocationServiceEnabled(context)) {
            locationStatus = MosqueLocationStatus.GpsDisabled
        } else {
            fetchGpsAndLoadMosques(onlyJami)
        }
    }

    val submitSearchQuery: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) {
            locationStatus = MosqueLocationStatus.Offline
        } else {
            val cleaned = searchQuery.trim()
            if (cleaned.isBlank()) {
                jamiOnlyFilter = false
                requestNearbyGpsWithPermission(false)
            } else {
                // Pause auto-GPS map recentering while exploring a manually typed city/mosque
                isFollowingLiveGps = false
                activeSearchJob?.cancel()
                activeRouteJob?.cancel()
                activeRoute = null
                selectedMosqueId = null
                jamiOnlyFilter = false
                mapLoadError = false
                val searchMapUrl = MosqueGoogleMapsHelper.buildInteractiveSearchMosquesUrl(
                    rawQuery = cleaned,
                    latitude = lastFix?.latitude,
                    longitude = lastFix?.longitude,
                    languageCode = mapLangCode
                )
                mapsController.loadUrl(searchMapUrl, forceReloadIfSame = true)
                activeSearchJob = scope.launch {
                    isLoadingMosques = true
                    mosqueErrorMsg = null
                    try {
                        val result = kotlinx.coroutines.withTimeoutOrNull(11_500L) {
                            NearbyMosqueRepository.searchMosquesByText(
                                rawQuery = cleaned,
                                referenceLat = lastFix?.latitude,
                                referenceLon = lastFix?.longitude
                            )
                        }
                        if (result != null) {
                            if (MosqueGoogleMapsHelper.isValidCoordinates(result.centerLatitude, result.centerLongitude) &&
                                !(result.centerLatitude == 0.0 && result.centerLongitude == 0.0)
                            ) {
                                mapCenterLat = result.centerLatitude
                                mapCenterLon = result.centerLongitude
                            }
                            activeAreaLabel = result.areaLabel
                            allMosques = result.mosques
                            mosqueErrorMsg = result.errorMessage
                            if (result.mosques.isNotEmpty()) {
                                selectedMosqueId = result.mosques.first().id
                            }
                        } else {
                            allMosques = emptyList()
                            mosqueErrorMsg = MosqueStrings.noMosquesFoundBody(language)
                        }
                    } finally {
                        isLoadingMosques = false
                    }
                }
            }
        }
    }

    val requestRouteToMosque: (NearbyMosque) -> Unit = { mosque ->
        isFollowingLiveGps = false
        selectedMosqueId = mosque.id
        val originLat = lastFix?.latitude ?: mapCenterLat
        val originLon = lastFix?.longitude ?: mapCenterLon
        // Load live walking directions directly inside the embedded real Google Maps WebView
        MosqueGoogleMapsHelper.buildMosqueDirectionsUrl(
            originLat = originLat,
            originLon = originLon,
            destLat = mosque.latitude,
            destLon = mosque.longitude,
            languageCode = mapLangCode
        )?.let { dirUrl ->
            mapLoadError = false
            mapsController.loadUrl(dirUrl, forceReloadIfSame = true)
        }
        if (originLat != null && originLon != null) {
            activeRouteJob?.cancel()
            activeRouteJob = scope.launch {
                isLoadingRoute = true
                activeRoute = NearbyMosqueRepository.fetchWalkingRoute(
                    fromLat = originLat,
                    fromLon = originLon,
                    toLat = mosque.latitude,
                    toLon = mosque.longitude
                )
                isLoadingRoute = false
            }
        }
    }

    // Live foreground GPS stream while Mosque Finder tab is active & resumed.
    // Automatically updates nearby mosques and Google Maps whenever the user moves anywhere,
    // and cleanly unregisters GPS callbacks on ON_PAUSE or when switching to Qibla tab.
    LaunchedEffect(isScreenResumed, activeSectionTab, liveTrackingTrigger) {
        if (!isScreenResumed || activeSectionTab != 0) return@LaunchedEffect
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) {
            locationStatus = MosqueLocationStatus.Offline
            return@LaunchedEffect
        }
        if (!MosqueLocationProvider.hasAnyLocationPermission(context)) {
            locationStatus = MosqueLocationStatus.PermissionRequired(wasDenied = permissionDeniedByUser)
            return@LaunchedEffect
        }
        if (!MosqueLocationProvider.isLocationServiceEnabled(context)) {
            locationStatus = MosqueLocationStatus.GpsDisabled
            return@LaunchedEffect
        }

        MosqueLocationProvider.observeLiveMosqueLocation(
            context = context,
            wasDeniedByUser = permissionDeniedByUser
        ).collect { incoming ->
            when (incoming) {
                is MosqueLocationStatus.Locating -> {
                    if (lastFix == null) {
                        locationStatus = incoming
                    }
                }
                is MosqueLocationStatus.FixAvailable -> {
                    applyLiveFixToMapAndList(incoming.fix, jamiOnlyFilter, false)
                }
                else -> {
                    locationStatus = incoming
                }
            }
        }
    }

    // Cleanly handle Back: Qibla tab -> Mosque tab, or WebView history -> Screen exit
    BackHandler(enabled = activeSectionTab == 1 || mapsController.canGoBack) {
        if (activeSectionTab == 1) {
            activeSectionTab = 0
        } else if (!mapsController.goBack()) {
            onBack()
        }
    }

    // Lifecycle-aware GPS tracking: resume live updates on ON_RESUME, pause on ON_PAUSE
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
                    isOffline = !online
                    if (MosqueLocationProvider.hasAnyLocationPermission(context)) {
                        permissionDeniedByUser = false
                    }
                    isScreenResumed = true
                    liveTrackingTrigger += 1
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isScreenResumed = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            activeLocateJob?.cancel()
            activeSearchJob?.cancel()
            activeRouteJob?.cancel()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        containerColor = NoorWarmPearlCanvas,
        topBar = {
            MosqueHeaderWithSearchBar(
                language = language,
                activeSectionTab = activeSectionTab,
                searchQuery = searchQuery,
                jamiOnlyFilter = jamiOnlyFilter,
                isLocating = locationStatus is MosqueLocationStatus.Locating || isLoadingMosques,
                lastFix = lastFix,
                mosqueCount = displayedMosques.size,
                onBack = {
                    if (activeSectionTab == 1) {
                        activeSectionTab = 0
                    } else {
                        onBack()
                    }
                },
                onSelectTab = { activeSectionTab = it },
                onSearchQueryChange = { searchQuery = it },
                onSubmitSearch = submitSearchQuery,
                onClearSearch = { searchQuery = "" },
                onNearbyMosquesClick = {
                    searchQuery = ""
                    jamiOnlyFilter = false
                    requestNearbyGpsWithPermission(false)
                },
                onJamiMasjidClick = {
                    val nextJami = !jamiOnlyFilter
                    jamiOnlyFilter = nextJami
                    val fix = lastFix
                    mapLoadError = false
                    val jamiMapUrl = if (fix != null) {
                        MosqueGoogleMapsHelper.buildInteractiveNearbyMosquesUrl(
                            latitude = fix.latitude,
                            longitude = fix.longitude,
                            term = if (nextJami) "Jami Masjid" else "mosques",
                            zoom = 15,
                            languageCode = mapLangCode
                        )
                    } else {
                        MosqueGoogleMapsHelper.buildInteractiveSearchMosquesUrl(
                            rawQuery = if (nextJami) "Jami Masjid" else "mosques",
                            latitude = null,
                            longitude = null,
                            languageCode = mapLangCode
                        )
                    }
                    jamiMapUrl?.let { mapsController.loadUrl(it, forceReloadIfSame = true) }
                    if (nextJami && fix != null && allMosques.none { it.isJamiMasjid }) {
                        loadNearbyMosquesForCoords(fix.latitude, fix.longitude, null, 15_000)
                    } else if (fix == null && MosqueLocationProvider.hasAnyLocationPermission(context) &&
                        MosqueLocationProvider.isLocationServiceEnabled(context)
                    ) {
                        fetchGpsAndLoadMosques(nextJami)
                    }
                },
                onMyGpsClick = { requestNearbyGpsWithPermission(jamiOnlyFilter) },
                onReloadClick = {
                    val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
                    isOffline = !online
                    if (online) {
                        mapLoadError = false
                        mapsController.reload()
                        val cLat = mapCenterLat ?: lastFix?.latitude
                        val cLon = mapCenterLon ?: lastFix?.longitude
                        if (cLat != null && cLon != null) {
                            loadNearbyMosquesForCoords(cLat, cLon, activeAreaLabel, if (jamiOnlyFilter) 10_000 else 5_000)
                        } else {
                            requestNearbyGpsWithPermission(jamiOnlyFilter)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (activeSectionTab == 1) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("mosque_embedded_qibla_pane")
            ) {
                QiblaScreen(
                    language = language,
                    onBack = { activeSectionTab = 0 },
                    embeddedMode = true
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(NoorWarmPearlCanvas)
            ) {
                // Compact contextual GPS / Permission status bar
                CompactLocationStatusBanner(
                    language = language,
                    status = locationStatus,
                    onAllowPermission = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onOpenAppSettings = { MosqueGoogleMapsHelper.openAppSettings(context) },
                    onOpenLocationSettings = { MosqueGoogleMapsHelper.openLocationSettings(context) },
                    onRetryGps = { requestNearbyGpsWithPermission(jamiOnlyFilter) }
                )

                if (isOffline) {
                    OfflineMapState(
                        language = language,
                        onRetry = {
                            val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
                            isOffline = !online
                            if (online) {
                                mapLoadError = false
                                mapsController.reload()
                                if (MosqueLocationProvider.hasAnyLocationPermission(context) &&
                                    MosqueLocationProvider.isLocationServiceEnabled(context)
                                ) {
                                    fetchGpsAndLoadMosques(jamiOnlyFilter)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Top Section: Real Google Maps Website embedded directly inside the app
                    Box(
                        modifier = Modifier
                            .weight(0.60f)
                            .fillMaxWidth()
                    ) {
                        EmbeddedGoogleMapsWebView(
                            initialUrl = initialGoogleMapsUrl,
                            controller = mapsController,
                            onMapError = { mapLoadError = true },
                            onMapLoaded = { mapLoadError = false },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (mapLoadError) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = NoorWarmPearl.copy(alpha = 0.96f),
                                border = BorderStroke(1.2.dp, NoorChampagneGold),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WifiOff,
                                        contentDescription = null,
                                        tint = NoorIslamicGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = MosqueStrings.chipReload(language),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = NoorPureBlack
                                    )
                                    Button(
                                        onClick = {
                                            mapLoadError = false
                                            mapsController.reload()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NoorChampagneGold,
                                            contentColor = NoorPureBlack
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = MosqueStrings.chipReload(language),
                                            fontWeight = FontWeight.Bold,
                                            color = NoorPureBlack
                                        )
                                    }
                                }
                            }
                        }

                        // Floating Mosque-Only Count Pill
                        if (displayedMosques.isNotEmpty() || isLoadingMosques) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = NoorWarmPearl.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, NoorChampagneGold),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .testTag("mosque_count_badge")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mosque,
                                        contentDescription = null,
                                        tint = NoorIslamicGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isLoadingMosques) {
                                            MosqueStrings.searchingMosques(language)
                                        } else {
                                            MosqueStrings.mosquesFoundCount(language, displayedMosques.size)
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = NoorPureBlack
                                    )
                                }
                            }
                        }

                        // Active Walking Route Summary Pill
                        activeRoute?.let { route ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = NoorChampagneGoldBright.copy(alpha = 0.96f),
                                border = BorderStroke(1.2.dp, NoorIslamicGreen),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .testTag("mosque_active_route_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsWalk,
                                        contentDescription = null,
                                        tint = NoorPureBlack,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    val distLabel = if (route.distanceMeters < 1000.0) {
                                        "${route.distanceMeters.toInt()} m"
                                    } else {
                                        String.format(Locale.US, "%.1f km", route.distanceMeters / 1000.0)
                                    }
                                    Text(
                                        text = "$distLabel • ${MosqueStrings.walkMinutesLabel(language, route.durationMinutes)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NoorPureBlack
                                    )
                                    IconButton(
                                        onClick = { activeRoute = null },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = MosqueStrings.clearSearchCd(language),
                                            tint = NoorPureBlack,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.4.dp, color = NoorChampagneGold)

                    // Bottom Section: Exact Verified Nearby Mosques List (Sorted Nearest-First)
                    Box(
                        modifier = Modifier
                            .weight(0.40f)
                            .fillMaxWidth()
                            .background(NoorWarmPearlCanvas)
                    ) {
                        when {
                            isLoadingMosques && displayedMosques.isEmpty() -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                        .testTag("mosque_list_loading")
                                ) {
                                    CircularProgressIndicator(
                                        color = NoorIslamicGreen,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = MosqueStrings.searchingMosques(language),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NoorPureBlack,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            displayedMosques.isEmpty() -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("mosque_list_empty")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mosque,
                                        contentDescription = null,
                                        tint = NoorIslamicGreen,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = MosqueStrings.noMosquesFoundTitle(language),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NoorPureBlack,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mosqueErrorMsg ?: MosqueStrings.noMosquesFoundBody(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NoorPureBlack,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { requestNearbyGpsWithPermission(jamiOnlyFilter) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NoorChampagneGold,
                                            contentColor = NoorPureBlack
                                        ),
                                        border = BorderStroke(1.dp, NoorIslamicGreen),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NearMe,
                                            contentDescription = null,
                                            tint = NoorPureBlack,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = MosqueStrings.chipNearbyMosques(language),
                                            fontWeight = FontWeight.Bold,
                                            color = NoorPureBlack
                                        )
                                    }
                                }
                            }

                            else -> {
                                LazyColumn(
                                    state = listState,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("mosque_verified_list")
                                ) {
                                    itemsIndexed(
                                        items = displayedMosques,
                                        key = { _, item -> item.id }
                                    ) { index, mosque ->
                                        VerifiedMosqueCard(
                                            rank = index + 1,
                                            mosque = mosque,
                                            language = language,
                                            isSelected = mosque.id == selectedMosqueId,
                                            isLoadingRoute = isLoadingRoute && mosque.id == selectedMosqueId,
                                            onSelect = {
                                                isFollowingLiveGps = false
                                                selectedMosqueId = mosque.id
                                                activeRoute = null
                                                MosqueGoogleMapsHelper.buildMosquePlaceUrl(
                                                    mosqueName = mosque.displayName(language),
                                                    latitude = mosque.latitude,
                                                    longitude = mosque.longitude,
                                                    languageCode = mapLangCode
                                                )?.let { placeUrl ->
                                                    mapLoadError = false
                                                    mapsController.loadUrl(placeUrl, forceReloadIfSame = true)
                                                }
                                            },
                                            onRouteClick = { requestRouteToMosque(mosque) },
                                            modifier = Modifier.testTag("mosque_list_item_$index")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifiedMosqueCard(
    rank: Int,
    mosque: NearbyMosque,
    language: AppLanguage,
    isSelected: Boolean,
    isLoadingRoute: Boolean,
    onSelect: () -> Unit,
    onRouteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onSelect,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) NoorChampagneGoldBright.copy(alpha = 0.55f) else NoorWarmPearl,
            contentColor = NoorPureBlack
        ),
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) NoorIslamicGreen else NoorChampagneGold
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            // Rank medallion matching the exact numbered pin on the map
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) NoorChampagneGold else NoorWarmPearlElevated)
                    .padding(1.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) NoorChampagneGold else NoorWarmPearlElevated,
                    border = BorderStroke(1.2.dp, if (isSelected) NoorIslamicGreen else NoorIslamicGreen),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = rank.toString(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = NoorPureBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = mosque.displayName(language),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = NoorPureBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (mosque.isJamiMasjid) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NoorChampagneGold,
                            border = BorderStroke(0.7.dp, NoorIslamicGreen)
                        ) {
                            Text(
                                text = MosqueStrings.jamiBadge(language),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = NoorPureBlack,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${mosque.formattedDistance(language)} • ${mosque.compassCardinal()} • ${MosqueStrings.walkMinutesLabel(language, mosque.walkingMinutes())}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = NoorPureBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (mosque.address.isNotBlank()) {
                    Text(
                        text = mosque.address,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = NoorPureBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // In-App Walking Route Button (never leaves app)
            Surface(
                onClick = onRouteClick,
                shape = RoundedCornerShape(12.dp),
                color = NoorChampagneGold,
                border = BorderStroke(1.dp, NoorIslamicGreen),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    if (isLoadingRoute) {
                        CircularProgressIndicator(
                            color = NoorPureBlack,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.DirectionsWalk,
                            contentDescription = MosqueStrings.routeAction(language),
                            tint = NoorPureBlack,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = MosqueStrings.routeAction(language),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        ),
                        color = NoorPureBlack
                    )
                }
            }
        }
    }
}

@Composable
private fun MosqueHeaderWithSearchBar(
    language: AppLanguage,
    activeSectionTab: Int,
    searchQuery: String,
    jamiOnlyFilter: Boolean,
    isLocating: Boolean,
    lastFix: MosqueLocationFix?,
    mosqueCount: Int,
    onBack: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onNearbyMosquesClick: () -> Unit,
    onJamiMasjidClick: () -> Unit,
    onMyGpsClick: () -> Unit,
    onReloadClick: () -> Unit
) {
    Surface(
        color = NoorWarmPearl,
        contentColor = Color.Black,
        shadowElevation = 6.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_btn_mosque_finder_3d),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NoorWarmPearlCanvas.copy(alpha = 0.92f),
                                NoorWarmPearl.copy(alpha = 0.88f),
                                NoorWarmPearlCanvas.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Row 1: Back + Thumbnail + Title + GPS Shortcut
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_bar_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = AppLocalization.get("back_cd", language),
                            tint = Color.Black
                        )
                    }

                    Feature3DThumbnail(
                        artworkRes = if (activeSectionTab == 1) {
                            R.drawable.img_btn_qibla_3d
                        } else {
                            R.drawable.img_btn_mosque_finder_3d
                        },
                        contentDescription = null,
                        size = 32.dp,
                        cornerRadius = 9.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeSectionTab == 1) {
                                AppLocalization.get("qibla", language)
                            } else {
                                MosqueStrings.title(language)
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("mosque_header_title")
                        )
                        val sub = when {
                            activeSectionTab == 1 -> AppLocalization.get("app_name", language)
                            mosqueCount > 0 -> MosqueStrings.mosquesFoundCount(language, mosqueCount)
                            lastFix != null -> {
                                val coords = String.format(Locale.US, "%.4f, %.4f", lastFix.latitude, lastFix.longitude)
                                MosqueStrings.gpsReadyCoords(language, coords)
                            }
                            else -> MosqueStrings.subtitle(language)
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (activeSectionTab == 0) {
                        IconButton(
                            onClick = onMyGpsClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mosque_use_gps_btn")
                        ) {
                            if (isLocating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.Black
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = MosqueStrings.chipMyLocation(language),
                                    tint = Color.Black
                                )
                            }
                        }
                    }
                }

                // Row 2: Warm Pearl & Champagne Gold 2-Tab Switcher (Mosque Finder | Qibla Finder)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NoorWarmPearlElevated.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                        .testTag("mosque_qibla_switcher")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp)
                    ) {
                        HeaderTabChip(
                            label = MosqueStrings.title(language),
                            icon = Icons.Default.Mosque,
                            isSelected = activeSectionTab == 0,
                            onClick = { onSelectTab(0) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_tab_finder")
                        )
                        HeaderTabChip(
                            label = AppLocalization.get("qibla", language),
                            icon = Icons.Default.Explore,
                            isSelected = activeSectionTab == 1,
                            onClick = { onSelectTab(1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_tab_qibla")
                        )
                    }
                }

                // Row 3 & 4 (Mosque Finder Tab only): In-App Search Bar + Quick Action Chips
                if (activeSectionTab == 0) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SearchSurfacePearl,
                        border = BorderStroke(1.2.dp, Feature3DGoldBorder.copy(alpha = 0.7f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = MosqueStrings.searchPlaceholder(language),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = Color.Black,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    cursorBrush = SolidColor(Color.Black),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mosque_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearSearch,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("mosque_search_clear_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = MosqueStrings.clearSearchCd(language),
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = onSubmitSearch,
                                shape = RoundedCornerShape(20.dp),
                                color = Feature3DGoldBorder,
                                modifier = Modifier
                                    .padding(vertical = 4.dp, horizontal = 2.dp)
                                    .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
                                    .testTag("mosque_search_submit_btn")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = MosqueStrings.searchButtonCd(language),
                                        tint = Color.Black,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick Action Strip (Nearby Mosques, Jami Masjid, My GPS, Reload)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        QuickMapActionChip(
                            label = MosqueStrings.chipNearbyMosques(language),
                            icon = Icons.Default.NearMe,
                            highlighted = !jamiOnlyFilter,
                            onClick = onNearbyMosquesClick,
                            modifier = Modifier.testTag("mosque_chip_nearby")
                        )
                        QuickMapActionChip(
                            label = MosqueStrings.chipJamiMasjid(language),
                            icon = Icons.Default.Mosque,
                            highlighted = jamiOnlyFilter,
                            onClick = onJamiMasjidClick,
                            modifier = Modifier.testTag("mosque_chip_jami")
                        )
                        QuickMapActionChip(
                            label = MosqueStrings.chipMyLocation(language),
                            icon = Icons.Default.MyLocation,
                            highlighted = false,
                            onClick = onMyGpsClick,
                            modifier = Modifier.testTag("mosque_chip_my_location")
                        )
                        QuickMapActionChip(
                            label = MosqueStrings.chipReload(language),
                            icon = Icons.Default.Refresh,
                            highlighted = false,
                            onClick = onReloadClick,
                            modifier = Modifier.testTag("mosque_chip_reload")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderTabChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) Feature3DGoldBorder else Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .semantics { selected = isSelected }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickMapActionChip(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (highlighted) Feature3DGoldBorder else NoorWarmPearl.copy(alpha = 0.96f),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) NoorIslamicGreen else Feature3DGoldBorder.copy(alpha = 0.55f)
        ),
        modifier = modifier.defaultMinSize(minHeight = 36.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = Color.Black,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CompactLocationStatusBanner(
    language: AppLanguage,
    status: MosqueLocationStatus,
    onAllowPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onRetryGps: () -> Unit
) {
    when (status) {
        is MosqueLocationStatus.Locating -> {
            Surface(
                color = NoorWarmPearlElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_locating_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = NoorIslamicGreen
                    )
                    Text(
                        text = MosqueStrings.locatingGps(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = NoorPureBlack
                    )
                }
            }
        }

        is MosqueLocationStatus.PermissionRequired -> {
            Surface(
                color = NoorChampagneGoldBright.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_permission_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOff,
                        contentDescription = null,
                        tint = NoorPureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = MosqueStrings.permissionBannerText(language, status.wasDenied),
                        style = MaterialTheme.typography.bodySmall,
                        color = NoorPureBlack,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = if (status.wasDenied) onOpenAppSettings else onAllowPermission,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag(
                            if (status.wasDenied) "mosque_open_app_settings_btn" else "mosque_grant_permission_btn"
                        )
                    ) {
                        Text(
                            text = if (status.wasDenied) {
                                MosqueStrings.openSettingsAction(language)
                            } else {
                                MosqueStrings.allowLocationAction(language)
                            },
                            fontWeight = FontWeight.Bold,
                            color = NoorPureBlack
                        )
                    }
                }
            }
        }

        is MosqueLocationStatus.GpsDisabled -> {
            Surface(
                color = NoorWarmPearlElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_gps_disabled_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationDisabled,
                        contentDescription = null,
                        tint = NoorPureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = MosqueStrings.gpsOffBannerText(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = NoorPureBlack,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onOpenLocationSettings,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("mosque_open_location_settings_btn")
                    ) {
                        Text(
                            text = MosqueStrings.openSettingsAction(language),
                            fontWeight = FontWeight.Bold,
                            color = NoorPureBlack
                        )
                    }
                }
            }
        }

        is MosqueLocationStatus.Error -> {
            Surface(
                color = NoorWarmPearlElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_error_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = NoorPureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = MosqueStrings.locationTimeoutBannerText(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = NoorPureBlack,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRetryGps,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("mosque_retry_btn")
                    ) {
                        Text(
                            text = MosqueStrings.retryAction(language),
                            fontWeight = FontWeight.Bold,
                            color = NoorPureBlack
                        )
                    }
                }
            }
        }

        else -> Unit
    }
}

@Composable
private fun OfflineMapState(
    language: AppLanguage,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NoorWarmPearl, contentColor = NoorPureBlack),
            border = BorderStroke(1.2.dp, NoorChampagneGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mosque_offline_card")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = NoorPureBlack,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = MosqueStrings.offlineTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NoorPureBlack,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = MosqueStrings.offlineBody(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = NoorPureBlack,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NoorChampagneGold,
                        contentColor = NoorPureBlack
                    ),
                    border = BorderStroke(1.dp, NoorIslamicGreen),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("mosque_retry_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = NoorPureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = MosqueStrings.retryAction(language), fontWeight = FontWeight.Bold, color = NoorPureBlack)
                }
            }
        }
    }
}

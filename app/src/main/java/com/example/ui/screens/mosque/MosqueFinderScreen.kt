package com.example.ui.screens.mosque

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
import com.example.data.mosque.MosqueLocationProvider
import com.example.data.mosque.MosqueLocationStatus
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DThumbnail
import com.example.ui.screens.QiblaScreen
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorPureBlack
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlCanvas
import com.example.ui.theme.NoorWarmPearlElevated

/**
 * Mosque & Qibla Finder screen.
 *
 * - Tab 0: Full-screen, 100% pure real Google Maps website embedded directly inside the app
 *   with Google Maps' own native search bar, nearby mosques, pins, directions, and live GPS
 *   (zero custom search bars, zero custom cards, zero third-party mosque lists).
 * - Tab 1: Full-screen 3D Qibla Finder ([QiblaScreen]).
 */
@Composable
fun MosqueFinderScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var activeSectionTab by remember { mutableIntStateOf(0) } // 0 = Mosque Finder, 1 = Qibla Finder
    var isOffline by remember { mutableStateOf(!MosqueGoogleMapsHelper.isInternetAvailable(context)) }
    var mapLoadError by remember { mutableStateOf(false) }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var hasAppliedInitialGpsCenter by remember { mutableStateOf(false) }
    var lastCenteredLat by remember { mutableStateOf<Double?>(null) }
    var lastCenteredLon by remember { mutableStateOf<Double?>(null) }
    var isScreenResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var gpsRestartToken by remember { mutableIntStateOf(0) }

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
        MosqueGoogleMapsHelper.buildFullGoogleMapsUrl(
            latitude = null,
            longitude = null,
            languageCode = mapLangCode
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            MosqueLocationProvider.hasAnyLocationPermission(context)
        if (granted) {
            gpsRestartToken += 1
        }
    }

    // Request Android location permission silently on first open so Google Maps' live GPS dot
    // and nearby mosques work automatically anywhere the user travels.
    LaunchedEffect(activeSectionTab) {
        if (activeSectionTab == 0 && !permissionRequestedOnce && !MosqueLocationProvider.hasAnyLocationPermission(context)) {
            permissionRequestedOnce = true
            runCatching {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    // Silently obtain live GPS fix and center the full Google Maps website on the user's real location
    // (updates on initial lock or when user actually travels significantly to a new area).
    LaunchedEffect(isScreenResumed, activeSectionTab, gpsRestartToken) {
        if (!isScreenResumed || activeSectionTab != 0) return@LaunchedEffect
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) return@LaunchedEffect
        if (!MosqueLocationProvider.hasAnyLocationPermission(context)) return@LaunchedEffect
        if (!MosqueLocationProvider.isLocationServiceEnabled(context)) return@LaunchedEffect

        MosqueLocationProvider.observeLiveMosqueLocation(
            context = context,
            wasDeniedByUser = false
        ).collect { incoming ->
            if (incoming is MosqueLocationStatus.FixAvailable) {
                val fix = incoming.fix
                val prevLat = lastCenteredLat
                val prevLon = lastCenteredLon
                val traveledFar = prevLat != null && prevLon != null &&
                    MosqueLocationProvider.distanceMetersBetween(
                        prevLat,
                        prevLon,
                        fix.latitude,
                        fix.longitude
                    ) >= 500.0
                if (!hasAppliedInitialGpsCenter || traveledFar) {
                    hasAppliedInitialGpsCenter = true
                    lastCenteredLat = fix.latitude
                    lastCenteredLon = fix.longitude
                    mapLoadError = false
                    val liveMapsUrl = MosqueGoogleMapsHelper.buildFullGoogleMapsUrl(
                        latitude = fix.latitude,
                        longitude = fix.longitude,
                        languageCode = mapLangCode
                    )
                    mapsController.loadUrl(liveMapsUrl, forceReloadIfSame = false)
                }
            }
        }
    }

    BackHandler(enabled = activeSectionTab == 1 || mapsController.canGoBack) {
        if (activeSectionTab == 1) {
            activeSectionTab = 0
        } else if (!mapsController.goBack()) {
            onBack()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isOffline = !MosqueGoogleMapsHelper.isInternetAvailable(context)
                    isScreenResumed = true
                    gpsRestartToken += 1
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isScreenResumed = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        containerColor = NoorWarmPearlCanvas,
        topBar = {
            MosqueMinimalHeader(
                language = language,
                activeSectionTab = activeSectionTab,
                onBack = {
                    if (activeSectionTab == 1) {
                        activeSectionTab = 0
                    } else if (!mapsController.goBack()) {
                        onBack()
                    }
                },
                onSelectTab = { activeSectionTab = it }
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(NoorWarmPearlCanvas)
            ) {
                if (isOffline) {
                    OfflineMapState(
                        language = language,
                        onRetry = {
                            val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
                            isOffline = !online
                            if (online) {
                                mapLoadError = false
                                mapsController.reload()
                                gpsRestartToken += 1
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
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
                                Button(
                                    onClick = {
                                        mapLoadError = false
                                        mapsController.reload()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NoorChampagneGold,
                                        contentColor = NoorPureBlack
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("mosque_retry_btn")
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
                }
            }
        }
    }
}

@Composable
private fun MosqueMinimalHeader(
    language: AppLanguage,
    activeSectionTab: Int,
    onBack: () -> Unit,
    onSelectTab: (Int) -> Unit
) {
    Surface(
        color = NoorWarmPearl,
        contentColor = Color.Black,
        shadowElevation = 4.dp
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
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                        size = 30.dp,
                        cornerRadius = 8.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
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
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mosque_header_title")
                    )
                }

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

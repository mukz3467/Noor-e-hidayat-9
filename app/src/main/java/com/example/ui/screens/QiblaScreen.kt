package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.location.AppLocationManager
import com.example.data.location.QiblaGoogleMapsHelper
import com.example.data.location.QiblaLocationErrorReason
import com.example.data.location.QiblaLocationProvider
import com.example.data.location.QiblaLocationState
import com.example.data.model.AppLanguage
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorPureBlack
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlCanvas
import com.example.ui.theme.NoorWarmPearlElevated

/**
 * Fullscreen Live 3D Satellite & Street Qibla Finder.
 *
 * - Single uncluttered fullscreen Qibla map (no duplicate compass cards, no extra text boxes).
 * - Continuously tracks live foreground GPS movement and live phone heading/rotation.
 * - Automatically pauses GPS and compass sensors when paused or closed.
 */
@Composable
fun QiblaScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    embeddedMode: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var locationState by remember { mutableStateOf<QiblaLocationState>(QiblaLocationState.Loading) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var permissionDeniedByUser by remember { mutableStateOf(false) }
    var isOnline by remember { mutableStateOf(QiblaGoogleMapsHelper.isInternetAvailable(context)) }
    var isScreenResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            QiblaLocationProvider.hasAnyLocationPermission(context)
        permissionDeniedByUser = !granted
        isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
        refreshTrigger += 1
    }

    val requestLocationPermission: () -> Unit = {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val triggerManualRefresh: () -> Unit = {
        if (QiblaLocationProvider.hasAnyLocationPermission(context)) {
            refreshTrigger += 1
        } else {
            requestLocationPermission()
        }
    }

    // Lifecycle-aware foreground GPS tracking
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
                    if (QiblaLocationProvider.hasAnyLocationPermission(context)) {
                        permissionDeniedByUser = false
                    }
                    isScreenResumed = true
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isScreenResumed = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Live foreground GPS stream: auto-updates Qibla map & beam anywhere the user goes
    LaunchedEffect(isScreenResumed, refreshTrigger) {
        if (!isScreenResumed) return@LaunchedEffect
        isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
        val isManualRefresh = refreshTrigger > 0
        QiblaLocationProvider.observeLiveQiblaLocation(
            context = context,
            wasDeniedByUser = permissionDeniedByUser
        ).collect { incoming ->
            if (incoming is QiblaLocationState.Loading &&
                locationState is QiblaLocationState.Ready &&
                !isManualRefresh
            ) {
                return@collect
            }
            locationState = incoming
        }
    }

    Scaffold(
        contentWindowInsets = if (embeddedMode) WindowInsets(0, 0, 0, 0) else ScaffoldDefaults.contentWindowInsets,
        topBar = {
            if (!embeddedMode) {
                NoorTopBar(
                    title = QiblaStrings.headerTitle(language),
                    language = language,
                    onBackClick = onBack,
                    actions = {
                        IconButton(
                            onClick = triggerManualRefresh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("qibla_topbar_refresh_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = QiblaStrings.refreshLocation(language),
                                tint = NoorIslamicGreen
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NoorWarmPearlCanvas)
                .testTag("qibla_screen_container")
        ) {
            when (val state = locationState) {
                is QiblaLocationState.Loading -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        QiblaLoadingCard(language = language)
                    }
                }

                is QiblaLocationState.PermissionRequired -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        QiblaPermissionCard(
                            language = language,
                            wasDenied = state.wasDenied,
                            onAllowClick = requestLocationPermission
                        )
                    }
                }

                is QiblaLocationState.GpsDisabled -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        QiblaGpsDisabledCard(
                            language = language,
                            onOpenSettings = { AppLocationManager.openLocationSettings(context) },
                            onRetry = { refreshTrigger += 1 }
                        )
                    }
                }

                is QiblaLocationState.Error -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        QiblaErrorCard(
                            language = language,
                            reason = state.reason,
                            onRetry = { refreshTrigger += 1 }
                        )
                    }
                }

                is QiblaLocationState.Ready -> {
                    // Single Fullscreen 3D Satellite & Street Live Qibla Map — zero clutter boxes!
                    QiblaInteractiveMapView(
                        userLat = state.fix.latitude,
                        userLon = state.fix.longitude,
                        accuracyMeters = state.fix.accuracyMeters,
                        bearingDegrees = state.calculation.bearingDegrees,
                        cardinalSector = state.calculation.cardinalSector,
                        distanceKm = state.calculation.distanceKm,
                        isOnline = isOnline,
                        language = language,
                        accessibilityDescription = QiblaStrings.diagramContentDescription(
                            lang = language,
                            bearingFormatted = state.calculation.formattedBearing(),
                            sector = state.calculation.cardinalSector
                        ),
                        onRefreshGps = triggerManualRefresh,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("qibla_result_card")
                    )
                }
            }
        }
    }
}

@Composable
private fun QiblaLoadingCard(language: AppLanguage) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NoorWarmPearl),
        border = BorderStroke(1.dp, NoorChampagneGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_loading_card")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 16.dp)
        ) {
            CircularProgressIndicator(color = NoorIslamicGreen)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = QiblaStrings.locatingStatus(language),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
                color = NoorPureBlack
            )
        }
    }
}

@Composable
private fun QiblaPermissionCard(
    language: AppLanguage,
    wasDenied: Boolean,
    onAllowClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NoorWarmPearl),
        border = BorderStroke(1.2.dp, NoorChampagneGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_permission_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOff,
                    contentDescription = null,
                    tint = NoorIslamicGreen,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = QiblaStrings.permissionTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NoorPureBlack
                )
            }
            Text(
                text = QiblaStrings.permissionBody(language, wasDenied),
                style = MaterialTheme.typography.bodyMedium,
                color = NoorPureBlack
            )
            Button(
                onClick = onAllowClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NoorChampagneGold,
                    contentColor = NoorPureBlack
                ),
                border = BorderStroke(1.dp, NoorIslamicGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("qibla_allow_permission_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = NoorPureBlack,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = QiblaStrings.allowLocationButton(language),
                    fontWeight = FontWeight.Bold,
                    color = NoorPureBlack
                )
            }
        }
    }
}

@Composable
private fun QiblaGpsDisabledCard(
    language: AppLanguage,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NoorWarmPearl),
        border = BorderStroke(1.2.dp, NoorChampagneGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_gps_off_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationDisabled,
                    contentDescription = null,
                    tint = NoorIslamicGreen,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = QiblaStrings.gpsOffTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NoorPureBlack
                )
            }
            Text(
                text = QiblaStrings.gpsOffBody(language),
                style = MaterialTheme.typography.bodyMedium,
                color = NoorPureBlack
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NoorChampagneGold,
                        contentColor = NoorPureBlack
                    ),
                    border = BorderStroke(1.dp, NoorIslamicGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("qibla_enable_gps_btn")
                ) {
                    Text(
                        text = QiblaStrings.turnOnGpsButton(language),
                        fontWeight = FontWeight.Bold,
                        color = NoorPureBlack
                    )
                }
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NoorChampagneGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NoorWarmPearlElevated,
                        contentColor = NoorPureBlack
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("qibla_gps_retry_btn")
                ) {
                    Text(text = QiblaStrings.tryAgainButton(language), color = NoorPureBlack)
                }
            }
        }
    }
}

@Composable
private fun QiblaErrorCard(
    language: AppLanguage,
    reason: QiblaLocationErrorReason,
    onRetry: () -> Unit
) {
    val isTimeout = reason == QiblaLocationErrorReason.TIMEOUT
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NoorWarmPearl),
        border = BorderStroke(1.2.dp, NoorChampagneGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_error_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = NoorIslamicGreen,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isTimeout) {
                        QiblaStrings.errorTimeoutTitle(language)
                    } else {
                        QiblaStrings.errorUnavailableTitle(language)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NoorPureBlack
                )
            }
            Text(
                text = if (isTimeout) {
                    QiblaStrings.errorTimeoutBody(language)
                } else {
                    QiblaStrings.errorUnavailableBody(language)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = NoorPureBlack
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NoorChampagneGold,
                    contentColor = NoorPureBlack
                ),
                border = BorderStroke(1.dp, NoorIslamicGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("qibla_retry_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = NoorPureBlack,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = QiblaStrings.tryAgainButton(language),
                    fontWeight = FontWeight.Bold,
                    color = NoorPureBlack
                )
            }
        }
    }
}

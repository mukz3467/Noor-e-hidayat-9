package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

enum class QiblaLocationPrecision {
    PRECISE,
    APPROXIMATE
}

enum class QiblaLocationErrorReason {
    TIMEOUT,
    UNAVAILABLE,
    INVALID_COORDINATES
}

data class QiblaLocationFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val precision: QiblaLocationPrecision,
    val placeLabel: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
) {
    val isPoorAccuracy: Boolean
        get() = QiblaCalculator.isPoorAccuracy(accuracyMeters)
}

sealed interface QiblaLocationState {
    data object Loading : QiblaLocationState
    data class PermissionRequired(val wasDenied: Boolean = false) : QiblaLocationState
    data object GpsDisabled : QiblaLocationState
    data class Ready(
        val fix: QiblaLocationFix,
        val calculation: QiblaCalculator.QiblaCalculation
    ) : QiblaLocationState
    data class Error(val reason: QiblaLocationErrorReason) : QiblaLocationState
}

/**
 * Resource-safe foreground GPS/Android location provider for the sensor-free Qibla Finder.
 *
 * Guarantees:
 * - Strictly foreground-only (zero background location access).
 * - Supports live foreground location updates via [observeLiveQiblaLocation] so Qibla bearing,
 *   distance, city label, and map automatically update whenever the user moves anywhere.
 * - Immediately unregisters FusedLocationProviderClient callbacks and LocationManager listeners
 *   when the screen pauses, closes, or the coroutine is cancelled.
 * - Never substitutes a hardcoded city, IP address, or invalid (0.0, 0.0) coordinate on failure.
 */
object QiblaLocationProvider {

    const val LOCATION_TIMEOUT_MS = 10_000L
    const val LIVE_UPDATE_INTERVAL_MS = 2_000L
    const val LIVE_MIN_UPDATE_INTERVAL_MS = 1_000L
    const val LIVE_MIN_DISTANCE_METERS = 3f
    private const val GEOCODE_REFRESH_DISTANCE_METERS = 150f

    /**
     * Optional test hook allowing deterministic unit/Robolectric tests without live GPS hardware.
     * Must always remain null in production.
     */
    @Volatile
    internal var testFetcherOverride: (suspend (Context) -> QiblaLocationState)? = null

    /**
     * Optional live stream test hook allowing deterministic multi-location movement tests.
     * Must always remain null in production.
     */
    @Volatile
    internal var testLiveFlowOverride: ((Context) -> Flow<QiblaLocationState>)? = null

    fun hasFinePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    fun hasCoarsePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    fun hasAnyLocationPermission(context: Context): Boolean =
        hasFinePermission(context) || hasCoarsePermission(context)

    fun isLocationServiceEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return runCatching {
            val gpsOn = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
            val netOn = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
            val fusedOn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching { lm.isProviderEnabled(LocationManager.FUSED_PROVIDER) }.getOrDefault(false)
            } else {
                false
            }
            gpsOn || netOn || fusedOn
        }.getOrDefault(false)
    }

    /**
     * Continuously observes foreground GPS/network location updates while Qibla Finder is visible.
     * Automatically recomputes Qibla bearing, distance, and city label whenever the device moves,
     * and releases all location callbacks immediately when collection stops (e.g., ON_PAUSE / exit).
     */
    @SuppressLint("MissingPermission")
    fun observeLiveQiblaLocation(
        context: Context,
        wasDeniedByUser: Boolean = false,
        minIntervalMs: Long = LIVE_UPDATE_INTERVAL_MS,
        minDistanceMeters: Float = LIVE_MIN_DISTANCE_METERS
    ): Flow<QiblaLocationState> {
        testLiveFlowOverride?.let { flowOverride ->
            return flowOverride(context)
        }
        testFetcherOverride?.let { singleOverride ->
            return callbackFlow {
                trySend(QiblaLocationState.Loading)
                trySend(singleOverride(context))
                close()
                awaitClose { }
            }
        }

        val appCtx = context.applicationContext
        return callbackFlow {
            val fineGranted = hasFinePermission(appCtx)
            val coarseGranted = hasCoarsePermission(appCtx)
            if (!fineGranted && !coarseGranted) {
                trySend(QiblaLocationState.PermissionRequired(wasDenied = wasDeniedByUser))
                close()
                return@callbackFlow
            }

            if (!isLocationServiceEnabled(appCtx)) {
                trySend(QiblaLocationState.GpsDisabled)
                close()
                return@callbackFlow
            }

            trySend(QiblaLocationState.Loading)

            var hasEmittedReady = false
            var lastEmittedLocation: Location? = null
            var lastAcceptedTimeMs = 0L
            var lastGeocodedLocation: Location? = null
            var cachedPlaceLabel: String? = null

            fun handleIncomingLocation(location: Location) {
                if (!isUsableLocation(location)) return

                val incomingTime = if (location.time > 0L) location.time else System.currentTimeMillis()
                // Reject stale cached fixes that are older than the latest live fix we already accepted
                if (lastAcceptedTimeMs > 0L && incomingTime < lastAcceptedTimeMs - 2_000L) {
                    return
                }

                val prev = lastEmittedLocation
                if (prev != null) {
                    val movedMeters = prev.distanceTo(location)
                    val accuracyImproved = location.hasAccuracy() &&
                        (!prev.hasAccuracy() || location.accuracy + 5f < prev.accuracy)
                    if (movedMeters < minDistanceMeters && !accuracyImproved) {
                        return
                    }
                }

                lastEmittedLocation = Location(location)
                lastAcceptedTimeMs = maxOf(lastAcceptedTimeMs, incomingTime)
                hasEmittedReady = true

                // Sync live location with AppLocationManager so prayer times & home stay current too
                runCatching { AppLocationManager.updateFromLiveLocation(appCtx, location) }

                val shouldRefreshPlace = cachedPlaceLabel == null ||
                    lastGeocodedLocation == null ||
                    (lastGeocodedLocation?.distanceTo(location) ?: Float.MAX_VALUE) >= GEOCODE_REFRESH_DISTANCE_METERS

                // Emit immediate bearing/coordinate update without waiting for network geocoding
                val immediateState = buildReadyOrInvalidStateImmediate(
                    location = location,
                    fineGranted = fineGranted,
                    placeLabel = if (shouldRefreshPlace && lastGeocodedLocation != null &&
                        (lastGeocodedLocation?.distanceTo(location) ?: 0f) >= 2_500f
                    ) {
                        null
                    } else {
                        cachedPlaceLabel
                    }
                )
                trySend(immediateState)

                if (shouldRefreshPlace && immediateState is QiblaLocationState.Ready) {
                    val geoAnchor = Location(location)
                    lastGeocodedLocation = geoAnchor
                    launch(Dispatchers.IO) {
                        val freshLabel = reverseGeocodeBestEffort(appCtx, location.latitude, location.longitude)
                        if (!freshLabel.isNullOrBlank()) {
                            cachedPlaceLabel = freshLabel
                            val latest = lastEmittedLocation
                            if (latest != null && latest.distanceTo(geoAnchor) < 500f) {
                                trySend(
                                    buildReadyOrInvalidStateImmediate(
                                        location = latest,
                                        fineGranted = fineGranted,
                                        placeLabel = freshLabel
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 1. Register FusedLocationProviderClient continuous foreground updates (zero stale cache)
            val fusedClient = runCatching {
                LocationServices.getFusedLocationProviderClient(appCtx)
            }.getOrNull()

            val fusedCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val latest = result.lastLocation ?: result.locations.lastOrNull() ?: return
                    handleIncomingLocation(latest)
                }
            }

            val priority = if (fineGranted) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            val fusedRegistered = if (fusedClient != null) {
                runCatching {
                    val request = LocationRequest.Builder(priority, minIntervalMs)
                        .setMinUpdateIntervalMillis(LIVE_MIN_UPDATE_INTERVAL_MS.coerceAtMost(minIntervalMs))
                        .setMinUpdateDistanceMeters(minDistanceMeters)
                        .setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
                        .setWaitForAccurateLocation(false)
                        .build()
                    fusedClient.requestLocationUpdates(request, fusedCallback, Looper.getMainLooper())
                    true
                }.getOrDefault(false)
            } else {
                false
            }

            // 2. ALSO register Android LocationManager (GPS + Network) in parallel so devices
            //    where Play Services Fused caches/lags still stream real-time movement immediately!
            val lm = appCtx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val lmListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    handleIncomingLocation(location)
                }

                override fun onProviderDisabled(provider: String) {
                    if (!isLocationServiceEnabled(appCtx)) {
                        trySend(QiblaLocationState.GpsDisabled)
                    }
                }
            }
            var lmRegistered = false
            if (lm != null) {
                val providers = buildList {
                    if (fineGranted && runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                        add(LocationManager.GPS_PROVIDER)
                    }
                    if (runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                        add(LocationManager.NETWORK_PROVIDER)
                    }
                }
                providers.forEach { provider ->
                    val ok = runCatching {
                        lm.requestLocationUpdates(
                            provider,
                            minIntervalMs,
                            minDistanceMeters,
                            lmListener,
                            Looper.getMainLooper()
                        )
                        true
                    }.getOrDefault(false)
                    if (ok) lmRegistered = true
                }
            }

            // 3. Kick off an immediate fresh one-shot fix (maxUpdateAgeMillis = 0) so initial render is instant
            val initialJob = launch {
                val freshFix = withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
                    acquireSingleLocationFix(appCtx, fineGranted)
                }
                val resolved = freshFix ?: getBestLastKnownLocation(appCtx, fineGranted)
                if (resolved != null) {
                    handleIncomingLocation(resolved)
                } else if (!hasEmittedReady) {
                    trySend(QiblaLocationState.Error(QiblaLocationErrorReason.TIMEOUT))
                }
            }

            awaitClose {
                initialJob.cancel()
                if (fusedRegistered && fusedClient != null) {
                    runCatching { fusedClient.removeLocationUpdates(fusedCallback) }
                }
                if (lmRegistered && lm != null) {
                    runCatching { lm.removeUpdates(lmListener) }
                }
            }
        }
    }

    /**
     * Fetches a single valid location fix and computes the Qibla bearing locally.
     * Immediately releases all location listeners/tokens once finished or cancelled.
     */
    suspend fun fetchSingleQiblaLocation(
        context: Context,
        wasDeniedByUser: Boolean = false
    ): QiblaLocationState {
        testFetcherOverride?.let { override ->
            return override(context)
        }

        val appCtx = context.applicationContext
        val fineGranted = hasFinePermission(appCtx)
        val coarseGranted = hasCoarsePermission(appCtx)
        if (!fineGranted && !coarseGranted) {
            return QiblaLocationState.PermissionRequired(wasDenied = wasDeniedByUser)
        }

        if (!isLocationServiceEnabled(appCtx)) {
            return QiblaLocationState.GpsDisabled
        }

        val rawFix = withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            acquireSingleLocationFix(appCtx, fineGranted)
        }

        if (rawFix == null) {
            // One final check for a valid recent system lastKnownLocation if fresh fix timed out
            val fallbackLastKnown = getBestLastKnownLocation(appCtx, fineGranted)
            if (fallbackLastKnown != null) {
                return buildReadyOrInvalidState(appCtx, fallbackLastKnown, fineGranted)
            }
            return QiblaLocationState.Error(QiblaLocationErrorReason.TIMEOUT)
        }

        return buildReadyOrInvalidState(appCtx, rawFix, fineGranted)
    }

    private fun buildReadyOrInvalidStateImmediate(
        location: Location,
        fineGranted: Boolean,
        placeLabel: String?
    ): QiblaLocationState {
        val lat = location.latitude
        val lon = location.longitude
        if (!isUsableLocation(location)) {
            return QiblaLocationState.Error(QiblaLocationErrorReason.INVALID_COORDINATES)
        }

        val calc = QiblaCalculator.calculate(lat, lon)
            ?: return QiblaLocationState.Error(QiblaLocationErrorReason.INVALID_COORDINATES)

        val accuracy = if (location.hasAccuracy() && location.accuracy.isFinite() && location.accuracy > 0f) {
            location.accuracy
        } else {
            null
        }
        val precision = if (fineGranted && (accuracy == null || accuracy <= 150f)) {
            QiblaLocationPrecision.PRECISE
        } else {
            QiblaLocationPrecision.APPROXIMATE
        }

        val fix = QiblaLocationFix(
            latitude = lat,
            longitude = lon,
            accuracyMeters = accuracy,
            precision = precision,
            placeLabel = placeLabel,
            timestampMs = if (location.time > 0L) location.time else System.currentTimeMillis()
        )
        return QiblaLocationState.Ready(fix = fix, calculation = calc)
    }

    private suspend fun buildReadyOrInvalidState(
        context: Context,
        location: Location,
        fineGranted: Boolean
    ): QiblaLocationState {
        val lat = location.latitude
        val lon = location.longitude
        if (!isUsableLocation(location)) {
            return QiblaLocationState.Error(QiblaLocationErrorReason.INVALID_COORDINATES)
        }

        val calc = QiblaCalculator.calculate(lat, lon)
            ?: return QiblaLocationState.Error(QiblaLocationErrorReason.INVALID_COORDINATES)

        val accuracy = if (location.hasAccuracy() && location.accuracy.isFinite() && location.accuracy > 0f) {
            location.accuracy
        } else {
            null
        }
        val precision = if (fineGranted && (accuracy == null || accuracy <= 150f)) {
            QiblaLocationPrecision.PRECISE
        } else {
            QiblaLocationPrecision.APPROXIMATE
        }

        val placeLabel = withContext(Dispatchers.IO) {
            reverseGeocodeBestEffort(context, lat, lon)
        }

        val fix = QiblaLocationFix(
            latitude = lat,
            longitude = lon,
            accuracyMeters = accuracy,
            precision = precision,
            placeLabel = placeLabel,
            timestampMs = if (location.time > 0L) location.time else System.currentTimeMillis()
        )
        return QiblaLocationState.Ready(fix = fix, calculation = calc)
    }

    internal fun isUsableLocation(location: Location): Boolean {
        val lat = location.latitude
        val lon = location.longitude
        if (!QiblaCalculator.isValidCoordinates(lat, lon)) return false
        // Reject uninitialized default Location(0.0, 0.0) stubs
        if (lat == 0.0 && lon == 0.0 && !location.hasAccuracy() && location.time == 0L) {
            return false
        }
        return true
    }

    @SuppressLint("MissingPermission")
    private suspend fun acquireSingleLocationFix(
        context: Context,
        fineGranted: Boolean
    ): Location? {
        // 1. Prefer FusedLocationProviderClient one-shot getCurrentLocation (cancels cleanly)
        val fusedResult = fetchViaFusedOneShot(context, fineGranted)
        if (fusedResult != null && isUsableLocation(fusedResult)) {
            return fusedResult
        }

        // 2. Fall back to Android LocationManager one-shot single update (works on devices without Play Services)
        val lmResult = fetchViaLocationManagerOneShot(context, fineGranted)
        if (lmResult != null && isUsableLocation(lmResult)) {
            return lmResult
        }

        // 3. Last resort: valid last known location from device providers (never a hardcoded city)
        return getBestLastKnownLocation(context, fineGranted)
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchViaFusedOneShot(
        context: Context,
        fineGranted: Boolean
    ): Location? = suspendCancellableCoroutine { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { runCatching { cts.cancel() } }

        val priority = if (fineGranted) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val started = runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val req = CurrentLocationRequest.Builder()
                .setPriority(priority)
                .setMaxUpdateAgeMillis(0L)
                .setDurationMillis(7_000L)
                .setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
                .build()
            client.getCurrentLocation(req, cts.token)
                .addOnSuccessListener { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
                .addOnCanceledListener {
                    if (cont.isActive) cont.resume(null)
                }
            true
        }.getOrDefault(false)

        if (!started && cont.isActive) {
            cont.resume(null)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchViaLocationManagerOneShot(
        context: Context,
        fineGranted: Boolean
    ): Location? = suspendCancellableCoroutine { cont ->
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (lm == null) {
            if (cont.isActive) cont.resume(null)
            return@suspendCancellableCoroutine
        }

        val providers = buildList {
            if (fineGranted && runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }
        if (providers.isEmpty()) {
            if (cont.isActive) cont.resume(null)
            return@suspendCancellableCoroutine
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                runCatching { lm.removeUpdates(this) }
                if (cont.isActive) cont.resume(location)
            }
        }

        cont.invokeOnCancellation {
            runCatching { lm.removeUpdates(listener) }
        }

        var registeredAny = false
        providers.forEach { provider ->
            val ok = runCatching {
                lm.requestLocationUpdates(
                    provider,
                    0L,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
                true
            }.getOrDefault(false)
            if (ok) registeredAny = true
        }

        if (!registeredAny && cont.isActive) {
            cont.resume(null)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(
        context: Context,
        fineGranted: Boolean
    ): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val candidates = mutableListOf<Location>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { lm.getLastKnownLocation(LocationManager.FUSED_PROVIDER) }
                .getOrNull()?.takeIf { isUsableLocation(it) }?.let { candidates.add(it) }
        }
        if (fineGranted) {
            runCatching { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) }
                .getOrNull()?.takeIf { isUsableLocation(it) }?.let { candidates.add(it) }
        }
        runCatching { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }
            .getOrNull()?.takeIf { isUsableLocation(it) }?.let { candidates.add(it) }

        if (candidates.isEmpty()) return null
        val nowMs = System.currentTimeMillis()
        return candidates.minByOrNull { loc ->
            val ageSec = ((nowMs - loc.time).coerceAtLeast(0L) / 1000.0).coerceAtMost(3600.0)
            val acc = if (loc.hasAccuracy() && loc.accuracy > 0f) loc.accuracy.toDouble() else 250.0
            acc + ageSec * 0.4
        }
    }

    private fun reverseGeocodeBestEffort(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String? {
        if (!QiblaGoogleMapsHelper.isInternetAvailable(context)) return null
        if (!Geocoder.isPresent()) return null
        return runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val results = geocoder.getFromLocation(latitude, longitude, 1)
            val addr = results?.firstOrNull() ?: return@runCatching null
            val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
            val country = addr.countryName
            listOfNotNull(
                locality?.takeIf { it.isNotBlank() },
                country?.takeIf { it.isNotBlank() }
            ).joinToString(", ").takeIf { it.isNotBlank() }
        }.getOrNull()
    }
}

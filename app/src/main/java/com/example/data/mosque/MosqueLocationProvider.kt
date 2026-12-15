package com.example.data.mosque

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.data.location.AppLocationManager
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

enum class MosqueLocationPrecision {
    PRECISE,
    APPROXIMATE
}

enum class MosqueLocationErrorReason {
    TIMEOUT,
    UNAVAILABLE,
    INVALID_COORDINATES
}

data class MosqueLocationFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val precision: MosqueLocationPrecision,
    val timestampMs: Long = System.currentTimeMillis()
)

sealed interface MosqueLocationStatus {
    data object IdleReady : MosqueLocationStatus
    data object Locating : MosqueLocationStatus
    data class PermissionRequired(val wasDenied: Boolean = false) : MosqueLocationStatus
    data object GpsDisabled : MosqueLocationStatus
    data object Offline : MosqueLocationStatus
    data class FixAvailable(val fix: MosqueLocationFix) : MosqueLocationStatus
    data class Error(val reason: MosqueLocationErrorReason) : MosqueLocationStatus
}

/**
 * Resource-safe foreground GPS/Android location provider for Mosque Finder.
 *
 * Guarantees:
 * - Strictly foreground-only (zero background location access).
 * - Supports live foreground location tracking via [observeLiveMosqueLocation] so nearby mosques
 *   and the embedded Google Maps view automatically follow the user wherever they travel.
 * - Immediately cancels FusedLocationProviderClient tokens and unregisters LocationManager
 *   listeners when the screen pauses, closes, or the coroutine cancels.
 * - Never returns hardcoded city coordinates or uninitialized (0.0, 0.0) locations.
 */
object MosqueLocationProvider {

    const val LOCATION_TIMEOUT_MS = 10_000L
    const val LIVE_UPDATE_INTERVAL_MS = 2_500L
    const val LIVE_MIN_UPDATE_INTERVAL_MS = 1_500L
    const val LIVE_MIN_DISTANCE_METERS = 5f
    const val AUTO_MAP_REFRESH_DISTANCE_METERS = 40f

    /**
     * Optional test hook for deterministic unit/Robolectric testing without live GPS hardware.
     * Must always remain null in production.
     */
    @Volatile
    internal var testFetcherOverride: (suspend (Context) -> MosqueLocationStatus)? = null

    /**
     * Optional live stream test hook allowing deterministic multi-location movement tests.
     * Must always remain null in production.
     */
    @Volatile
    internal var testLiveFlowOverride: ((Context) -> Flow<MosqueLocationStatus>)? = null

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
     * Evaluates lightweight device status WITHOUT activating GPS hardware or registering any listener.
     */
    fun inspectCurrentStatus(
        context: Context,
        wasDeniedByUser: Boolean = false,
        lastFix: MosqueLocationFix? = null
    ): MosqueLocationStatus {
        val appCtx = context.applicationContext
        if (!MosqueGoogleMapsHelper.isInternetAvailable(appCtx)) {
            return MosqueLocationStatus.Offline
        }
        if (!hasAnyLocationPermission(appCtx)) {
            return MosqueLocationStatus.PermissionRequired(wasDenied = wasDeniedByUser)
        }
        if (!isLocationServiceEnabled(appCtx)) {
            return MosqueLocationStatus.GpsDisabled
        }
        return if (lastFix != null) {
            MosqueLocationStatus.FixAvailable(lastFix)
        } else {
            MosqueLocationStatus.IdleReady
        }
    }

    /**
     * Computes great-circle distance in meters between two valid coordinates using Android [Location.distanceBetween].
     */
    fun distanceMetersBetween(
        startLat: Double,
        startLon: Double,
        endLat: Double,
        endLon: Double
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(startLat, startLon, endLat, endLon, results)
        return results[0]
    }

    /**
     * Continuously observes foreground GPS/network location updates while Mosque Finder is active.
     * Automatically emits fresh fixes as the user moves anywhere, syncs with [AppLocationManager],
     * and cleanly releases all location listeners as soon as collection stops.
     */
    @SuppressLint("MissingPermission")
    fun observeLiveMosqueLocation(
        context: Context,
        wasDeniedByUser: Boolean = false,
        minIntervalMs: Long = LIVE_UPDATE_INTERVAL_MS,
        minDistanceMeters: Float = LIVE_MIN_DISTANCE_METERS
    ): Flow<MosqueLocationStatus> {
        testLiveFlowOverride?.let { flowOverride ->
            return flowOverride(context)
        }
        testFetcherOverride?.let { singleOverride ->
            return callbackFlow {
                val appCtx = context.applicationContext
                if (!MosqueGoogleMapsHelper.isInternetAvailable(appCtx)) {
                    trySend(MosqueLocationStatus.Offline)
                } else if (!hasAnyLocationPermission(appCtx)) {
                    trySend(MosqueLocationStatus.PermissionRequired(wasDenied = wasDeniedByUser))
                } else if (!isLocationServiceEnabled(appCtx)) {
                    trySend(MosqueLocationStatus.GpsDisabled)
                } else {
                    trySend(MosqueLocationStatus.Locating)
                    trySend(singleOverride(context))
                }
                close()
                awaitClose { }
            }
        }

        val appCtx = context.applicationContext
        return callbackFlow {
            if (!MosqueGoogleMapsHelper.isInternetAvailable(appCtx)) {
                trySend(MosqueLocationStatus.Offline)
                close()
                return@callbackFlow
            }

            val fineGranted = hasFinePermission(appCtx)
            val coarseGranted = hasCoarsePermission(appCtx)
            if (!fineGranted && !coarseGranted) {
                trySend(MosqueLocationStatus.PermissionRequired(wasDenied = wasDeniedByUser))
                close()
                return@callbackFlow
            }

            if (!isLocationServiceEnabled(appCtx)) {
                trySend(MosqueLocationStatus.GpsDisabled)
                close()
                return@callbackFlow
            }

            trySend(MosqueLocationStatus.Locating)

            var hasEmittedFix = false
            var lastEmittedLocation: Location? = null
            var lastAcceptedTimeMs = 0L

            fun handleIncomingLocation(location: Location) {
                if (!isUsableLocation(location)) return

                val incomingTime = if (location.time > 0L) location.time else System.currentTimeMillis()
                if (lastAcceptedTimeMs > 0L && incomingTime < lastAcceptedTimeMs - 2_000L) {
                    return
                }

                val prev = lastEmittedLocation
                if (prev != null) {
                    val movedMeters = prev.distanceTo(location)
                    val accuracyImproved = location.hasAccuracy() &&
                        (!prev.hasAccuracy() || location.accuracy + 6f < prev.accuracy)
                    if (movedMeters < minDistanceMeters && !accuracyImproved) {
                        return
                    }
                }

                lastEmittedLocation = Location(location)
                lastAcceptedTimeMs = maxOf(lastAcceptedTimeMs, incomingTime)
                hasEmittedFix = true
                runCatching { AppLocationManager.updateFromLiveLocation(appCtx, location) }
                trySend(buildFixStatus(location, fineGranted))
            }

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

            // ALSO register LocationManager (GPS + Network) in parallel for instant live updates on all phones
            val lm = appCtx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val lmListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    handleIncomingLocation(location)
                }

                override fun onProviderDisabled(provider: String) {
                    if (!isLocationServiceEnabled(appCtx)) {
                        trySend(MosqueLocationStatus.GpsDisabled)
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

            val initialJob = launch {
                val freshFix = withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
                    acquireSingleLocationFix(appCtx, fineGranted)
                }
                val resolved = freshFix ?: getBestLastKnownLocation(appCtx, fineGranted)
                if (resolved != null) {
                    handleIncomingLocation(resolved)
                } else if (!hasEmittedFix) {
                    trySend(MosqueLocationStatus.Error(MosqueLocationErrorReason.TIMEOUT))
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
     * Acquires a single real device location fix on demand and immediately releases resources.
     */
    suspend fun fetchSingleMosqueLocation(
        context: Context,
        wasDeniedByUser: Boolean = false
    ): MosqueLocationStatus {
        testFetcherOverride?.let { override ->
            return override(context)
        }

        val appCtx = context.applicationContext
        if (!MosqueGoogleMapsHelper.isInternetAvailable(appCtx)) {
            return MosqueLocationStatus.Offline
        }

        val fineGranted = hasFinePermission(appCtx)
        val coarseGranted = hasCoarsePermission(appCtx)
        if (!fineGranted && !coarseGranted) {
            return MosqueLocationStatus.PermissionRequired(wasDenied = wasDeniedByUser)
        }

        if (!isLocationServiceEnabled(appCtx)) {
            return MosqueLocationStatus.GpsDisabled
        }

        val freshFix = withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            acquireSingleLocationFix(appCtx, fineGranted)
        }

        val resolved = freshFix ?: getBestLastKnownLocation(appCtx, fineGranted)
            ?: return MosqueLocationStatus.Error(MosqueLocationErrorReason.TIMEOUT)

        runCatching { AppLocationManager.updateFromLiveLocation(appCtx, resolved) }
        return buildFixStatus(resolved, fineGranted)
    }

    internal fun isUsableLocation(location: Location): Boolean {
        val lat = location.latitude
        val lon = location.longitude
        if (!MosqueGoogleMapsHelper.isValidCoordinates(lat, lon)) return false
        // Reject uninitialized (0.0, 0.0) Location stubs
        if (lat == 0.0 && lon == 0.0 && !location.hasAccuracy() && location.time == 0L) {
            return false
        }
        return true
    }

    private fun buildFixStatus(
        location: Location,
        fineGranted: Boolean
    ): MosqueLocationStatus {
        if (!isUsableLocation(location)) {
            return MosqueLocationStatus.Error(MosqueLocationErrorReason.INVALID_COORDINATES)
        }
        val accuracy = if (location.hasAccuracy() && location.accuracy.isFinite() && location.accuracy > 0f) {
            location.accuracy
        } else {
            null
        }
        val precision = if (fineGranted && (accuracy == null || accuracy <= 150f)) {
            MosqueLocationPrecision.PRECISE
        } else {
            MosqueLocationPrecision.APPROXIMATE
        }
        return MosqueLocationStatus.FixAvailable(
            MosqueLocationFix(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracyMeters = accuracy,
                precision = precision,
                timestampMs = if (location.time > 0L) location.time else System.currentTimeMillis()
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun acquireSingleLocationFix(
        context: Context,
        fineGranted: Boolean
    ): Location? {
        val fused = fetchViaFusedOneShot(context, fineGranted)
        if (fused != null && isUsableLocation(fused)) return fused

        val lmFix = fetchViaLocationManagerOneShot(context, fineGranted)
        if (lmFix != null && isUsableLocation(lmFix)) return lmFix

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
}

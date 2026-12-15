package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.location.QiblaCalculator
import com.example.data.model.AppLanguage
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorMidnightBlue
import com.example.ui.theme.NoorPureBlack
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlElevated
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan

enum class QiblaMapLayer(val id: String) {
    SATELLITE("satellite"),
    STREET("street")
}

private data class GeoPoint(val lat: Double, val lon: Double)

private object QiblaMapTileLoader {
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    // Memory LRU cache keeping up to 128 map tiles for smooth fullscreen panning & rotation
    private val memoryCache = object : LruCache<String, ImageBitmap>(128) {}

    fun getCached(layer: QiblaMapLayer, z: Int, x: Int, y: Int): ImageBitmap? {
        return memoryCache.get("${layer.id}/$z/$x/$y")
    }

    suspend fun loadTile(layer: QiblaMapLayer, z: Int, x: Int, y: Int): ImageBitmap? {
        val key = "${layer.id}/$z/$x/$y"
        memoryCache.get(key)?.let { return it }

        val url = when (layer) {
            QiblaMapLayer.SATELLITE ->
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x"
            QiblaMapLayer.STREET ->
                "https://tile.openstreetmap.org/$z/$x/$y.png"
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "NoorEHidayat-Android/1.0 (QiblaMapFinder)")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@runCatching null
                    val bytes = resp.body?.bytes() ?: return@runCatching null
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
                    val img = bmp.asImageBitmap()
                    memoryCache.put(key, img)
                    img
                }
            }.getOrNull()
        }
    }
}

private object QiblaMapGeoMath {
    private const val MAX_MERCATOR_LAT = 85.05112878

    fun latLonToTileXY(lat: Double, lon: Double, zoom: Double): Pair<Double, Double> {
        val clampedLat = lat.coerceIn(-MAX_MERCATOR_LAT, MAX_MERCATOR_LAT)
        val n = 2.0.pow(zoom)
        val x = ((lon + 180.0) / 360.0) * n
        val latRad = Math.toRadians(clampedLat)
        val y = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n
        return x to y
    }

    fun tileXYToLatLon(x: Double, y: Double, zoom: Double): GeoPoint {
        val n = 2.0.pow(zoom)
        val lon = ((x / n) * 360.0 - 180.0).let { raw ->
            var wrapped = raw
            while (wrapped < -180.0) wrapped += 360.0
            while (wrapped > 180.0) wrapped -= 360.0
            wrapped
        }
        val clampedY = y.coerceIn(0.0, n)
        val latRad = atan(sinh(PI * (1.0 - 2.0 * clampedY / n)))
        val lat = Math.toDegrees(latRad).coerceIn(-MAX_MERCATOR_LAT, MAX_MERCATOR_LAT)
        return GeoPoint(lat, lon)
    }

    /**
     * Generates exact spherical great-circle geodesic waypoints from (startLat, startLon) to Kaaba.
     */
    fun geodesicWaypointsToKaaba(startLat: Double, startLon: Double): List<GeoPoint> {
        val endLat = QiblaCalculator.KAABA_LATITUDE
        val endLon = QiblaCalculator.KAABA_LONGITUDE

        val lat1 = Math.toRadians(startLat)
        val lon1 = Math.toRadians(startLon)
        val lat2 = Math.toRadians(endLat)
        val lon2 = Math.toRadians(endLon)

        val x1 = cos(lat1) * cos(lon1)
        val y1 = cos(lat1) * sin(lon1)
        val z1 = sin(lat1)

        val x2 = cos(lat2) * cos(lon2)
        val y2 = cos(lat2) * sin(lon2)
        val z2 = sin(lat2)

        val dot = (x1 * x2 + y1 * y2 + z1 * z2).coerceIn(-1.0, 1.0)
        val omega = acos(dot)
        if (omega < 1e-7) {
            return listOf(GeoPoint(startLat, startLon), GeoPoint(endLat, endLon))
        }
        val sinOmega = sin(omega)

        val tValues = buildList {
            add(0.0)
            add(0.00005)
            add(0.0002)
            add(0.0008)
            add(0.0025)
            add(0.007)
            add(0.015)
            for (i in 1..48) {
                add(i / 48.0)
            }
        }.distinct().sorted()

        return tValues.map { t ->
            val a = sin((1.0 - t) * omega) / sinOmega
            val b = sin(t * omega) / sinOmega
            val x = a * x1 + b * x2
            val y = a * y1 + b * y2
            val z = a * z1 + b * z2
            val lat = Math.toDegrees(asin(z.coerceIn(-1.0, 1.0)))
            val lon = Math.toDegrees(atan2(y, x))
            GeoPoint(lat, lon)
        }
    }

    fun computeOverviewViewport(
        waypoints: List<GeoPoint>,
        canvasWidthPx: Float,
        canvasHeightPx: Float,
        tilePx: Float
    ): Triple<Double, Double, Double> {
        if (waypoints.isEmpty()) {
            return Triple(QiblaCalculator.KAABA_LATITUDE, QiblaCalculator.KAABA_LONGITUDE, 4.0)
        }
        val start = waypoints.first()
        val mid = waypoints[waypoints.size / 2]
        val (midX0, _) = latLonToTileXY(mid.lat, mid.lon, 0.0)

        var minX = Double.POSITIVE_INFINITY
        var maxX = Double.NEGATIVE_INFINITY
        var minY = Double.POSITIVE_INFINITY
        var maxY = Double.NEGATIVE_INFINITY

        for (pt in waypoints) {
            val (rawX, y) = latLonToTileXY(pt.lat, pt.lon, 0.0)
            var adjX = rawX
            if (adjX - midX0 > 0.5) adjX -= 1.0
            if (adjX - midX0 < -0.5) adjX += 1.0
            minX = min(minX, adjX)
            maxX = max(maxX, adjX)
            minY = min(minY, y)
            maxY = max(maxY, y)
        }

        val spanX = max(maxX - minX, 1e-5)
        val spanY = max(maxY - minY, 1e-5)
        val usableW = max(canvasWidthPx * 0.72f, 120f)
        val usableH = max(canvasHeightPx * 0.68f, 120f)

        val zoomX = log2(usableW / (spanX * tilePx))
        val zoomY = log2(usableH / (spanY * tilePx))
        val fitZoom = min(zoomX, zoomY).coerceIn(2.0, 16.5)

        val centerTileX = ((minX + maxX) / 2.0).let { cx ->
            when {
                cx < 0.0 -> cx + 1.0
                cx > 1.0 -> cx - 1.0
                else -> cx
            }
        }
        val centerTileY = ((minY + maxY) / 2.0).coerceIn(0.05, 0.95)
        val centerGeo = tileXYToLatLon(centerTileX, centerTileY, 0.0)

        return if (!centerGeo.lat.isFinite() || !centerGeo.lon.isFinite()) {
            Triple(start.lat, start.lon, 5.0)
        } else {
            Triple(centerGeo.lat, centerGeo.lon, fitZoom)
        }
    }
}

private val UserPinBlue = Color(0xFF4285F4)

/**
 * Fullscreen Interactive 3D-Style Satellite & Street Live Qibla Map.
 *
 * Combines:
 * - Real-time Auto-GPS tracking (user pin, accuracy halo, geodesic gold Qibla beam to Kaaba)
 * - Live device compass heading beam + optional live map rotation so turning the phone points straight to Kaaba
 * - Satellite & Street layers, pinch/button zoom, My Location recenter, Path to Kaaba overview, and Refresh
 * - Graceful offline & sensor-free operation
 */
@Composable
fun QiblaInteractiveMapView(
    userLat: Double,
    userLon: Double,
    accuracyMeters: Float?,
    bearingDegrees: Double,
    cardinalSector: String,
    distanceKm: Double,
    isOnline: Boolean,
    language: AppLanguage,
    accessibilityDescription: String,
    onRefreshGps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val compassReading = rememberLiveCompassHeading(userLat, userLon)
    val haptic = LocalHapticFeedback.current

    var selectedLayer by remember { mutableStateOf(QiblaMapLayer.SATELLITE) }
    var centerLat by remember { mutableDoubleStateOf(userLat) }
    var centerLon by remember { mutableDoubleStateOf(userLon) }
    var zoomLevel by remember { mutableDoubleStateOf(17.5) }
    var followUserLocation by remember { mutableStateOf(true) }
    var rotateMapWithCompass by remember { mutableStateOf(true) }
    var viewportSize by remember { mutableStateOf(IntSize(800, 1200)) }
    var tileRevision by remember { mutableIntStateOf(0) }
    var anyTileLoaded by remember { mutableStateOf(false) }

    // Smoothly track user's live GPS movement without resetting zoom
    LaunchedEffect(userLat, userLon, followUserLocation) {
        if (followUserLocation) {
            centerLat = userLat
            centerLon = userLon
        }
    }

    val signedDelta = remember(bearingDegrees, compassReading.trueHeadingDegrees) {
        var diff = ((bearingDegrees - compassReading.trueHeadingDegrees) % 360.0 + 540.0) % 360.0 - 180.0
        if (diff == -180.0) diff = 180.0
        diff
    }
    val isAlignedWithQibla = compassReading.hasLiveReading && abs(signedDelta) <= 6.0

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAlignedWithQibla) {
        if (isAlignedWithQibla && !wasAligned) {
            runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        }
        wasAligned = isAlignedWithQibla
    }

    val activeMapRotationDeg = if (rotateMapWithCompass && compassReading.hasLiveReading && followUserLocation) {
        -compassReading.trueHeadingDegrees
    } else {
        0f
    }

    val waypoints = remember(userLat, userLon) {
        QiblaMapGeoMath.geodesicWaypointsToKaaba(userLat, userLon)
    }

    val tileZoom = zoomLevel.roundToInt().coerceIn(2, 18)
    val tileScaleFactor = 2.0.pow(zoomLevel - tileZoom).toFloat()
    val density = LocalDensity.current
    val baseTilePx = remember(density) { with(density) { 200.dp.toPx() }.coerceAtLeast(256f) }
    val renderedTilePx = baseTilePx * tileScaleFactor
    val latestMapRotationDeg by rememberUpdatedState(activeMapRotationDeg)
    val latestBaseTilePx by rememberUpdatedState(baseTilePx)

    val distanceFormatted = remember(distanceKm) {
        NumberFormat.getIntegerInstance(Locale.US).format(distanceKm.roundToInt())
    }
    val bearingFormatted = remember(bearingDegrees) {
        QiblaCalculator.formatBearingDegrees(bearingDegrees)
    }

    val badgeBorderColor by animateColorAsState(
        targetValue = if (isAlignedWithQibla) NoorIslamicGreen else NoorChampagneGold,
        label = "qibla_map_badge_border"
    )

    // Fetch tiles center-first with diagonal margin so rotating the fullscreen map never exposes blank edges
    LaunchedEffect(selectedLayer, tileZoom, centerLat, centerLon, viewportSize, baseTilePx, isOnline) {
        if (!isOnline || viewportSize.width <= 0 || viewportSize.height <= 0) return@LaunchedEffect

        val n = 1 shl tileZoom
        val (cx, cy) = QiblaMapGeoMath.latLonToTileXY(centerLat, centerLon, tileZoom.toDouble())
        val diagRadius = sqrt(
            (viewportSize.width / 2f).pow(2) + (viewportSize.height / 2f).pow(2)
        )
        val halfTiles = ceil(diagRadius / renderedTilePx).toInt() + 1

        val minTx = floor(cx).toInt() - halfTiles
        val maxTx = floor(cx).toInt() + halfTiles
        val minTy = (floor(cy).toInt() - halfTiles).coerceIn(0, n - 1)
        val maxTy = (floor(cy).toInt() + halfTiles).coerceIn(0, n - 1)

        val coordsToFetch = buildList {
            for (tx in minTx..maxTx) {
                val wrappedX = ((tx % n) + n) % n
                for (ty in minTy..maxTy) {
                    if (QiblaMapTileLoader.getCached(selectedLayer, tileZoom, wrappedX, ty) == null) {
                        val distSq = (tx + 0.5 - cx).pow(2) + (ty + 0.5 - cy).pow(2)
                        add(Triple(wrappedX, ty, distSq))
                    } else {
                        anyTileLoaded = true
                    }
                }
            }
        }.sortedBy { it.third }

        if (coordsToFetch.isNotEmpty()) {
            coroutineScope {
                val jobs = coordsToFetch.take(64).map { (wx, ty, _) ->
                    async {
                        val loaded = QiblaMapTileLoader.loadTile(selectedLayer, tileZoom, wx, ty)
                        if (loaded != null) {
                            anyTileLoaded = true
                            tileRevision += 1
                        }
                    }
                }
                jobs.awaitAll()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NoorMidnightBlue)
            .onSizeChanged { viewportSize = it }
            .semantics { contentDescription = accessibilityDescription }
            .testTag("qibla_static_direction_diagram")
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoomChange, _ ->
                    if (abs(pan.x) > 1.5f || abs(pan.y) > 1.5f) {
                        followUserLocation = false
                    }
                    // Transform screen pan vector back into North-up tile space when map is rotated
                    val rotRad = Math.toRadians(-latestMapRotationDeg.toDouble())
                    val worldPanX = (pan.x * cos(rotRad) - pan.y * sin(rotRad)).toFloat()
                    val worldPanY = (pan.x * sin(rotRad) + pan.y * cos(rotRad)).toFloat()

                    val newZoom = (zoomLevel + log2(zoomChange.toDouble())).coerceIn(2.0, 18.5)
                    val effectiveTilePx = latestBaseTilePx * 2.0.pow(newZoom - newZoom.roundToInt()).toFloat()
                    val (curX, curY) = QiblaMapGeoMath.latLonToTileXY(centerLat, centerLon, newZoom)
                    val nextGeo = QiblaMapGeoMath.tileXYToLatLon(
                        x = curX - worldPanX / effectiveTilePx,
                        y = curY - worldPanY / effectiveTilePx,
                        zoom = newZoom
                    )
                    zoomLevel = newZoom
                    centerLat = nextGeo.lat
                    centerLon = nextGeo.lon
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("qibla_live_map_view")
        ) {
            val unusedRev = tileRevision
            if (unusedRev < 0) return@Canvas

            val w = size.width
            val h = size.height
            val halfW = w / 2f
            val halfH = h / 2f
            val diagHalf = sqrt(halfW * halfW + halfH * halfH)

            drawRect(color = NoorMidnightBlue)

            rotate(degrees = activeMapRotationDeg, pivot = Offset(halfW, halfH)) {
                // 1. Subtle background grid (offline / while tiles load)
                val gridStep = 44.dp.toPx()
                val gridColor = NoorChampagneGold.copy(alpha = 0.08f)
                var gx = halfW - diagHalf
                while (gx < halfW + diagHalf) {
                    drawLine(gridColor, Offset(gx, halfH - diagHalf), Offset(gx, halfH + diagHalf), strokeWidth = 1f)
                    gx += gridStep
                }
                var gy = halfH - diagHalf
                while (gy < halfH + diagHalf) {
                    drawLine(gridColor, Offset(halfW - diagHalf, gy), Offset(halfW + diagHalf, gy), strokeWidth = 1f)
                    gy += gridStep
                }

                // 2. Real Satellite / Street tiles covering full rotated viewport
                val n = 1 shl tileZoom
                val (cxTile, cyTile) = QiblaMapGeoMath.latLonToTileXY(centerLat, centerLon, tileZoom.toDouble())
                val halfTiles = ceil(diagHalf / renderedTilePx).toInt() + 1
                val minTx = floor(cxTile).toInt() - halfTiles
                val maxTx = floor(cxTile).toInt() + halfTiles
                val minTy = (floor(cyTile).toInt() - halfTiles).coerceIn(0, n - 1)
                val maxTy = (floor(cyTile).toInt() + halfTiles).coerceIn(0, n - 1)

                val drawTileSize = ceil(renderedTilePx).toInt() + 1
                for (tx in minTx..maxTx) {
                    val wrappedX = ((tx % n) + n) % n
                    val left = floor(halfW + (tx - cxTile) * renderedTilePx).toInt()
                    for (ty in minTy..maxTy) {
                        val img = QiblaMapTileLoader.getCached(selectedLayer, tileZoom, wrappedX, ty) ?: continue
                        val top = floor(halfH + (ty - cyTile) * renderedTilePx).toInt()
                        drawImage(
                            image = img,
                            dstOffset = IntOffset(left, top),
                            dstSize = IntSize(drawTileSize, drawTileSize)
                        )
                    }
                }

                // Coordinate projection helper
                val (cxExact, cyExact) = QiblaMapGeoMath.latLonToTileXY(centerLat, centerLon, zoomLevel)
                val worldTilesExact = 2.0.pow(zoomLevel)
                fun geoToScreen(lat: Double, lon: Double): Offset {
                    val (tx, ty) = QiblaMapGeoMath.latLonToTileXY(lat, lon, zoomLevel)
                    var dx = tx - cxExact
                    if (dx > worldTilesExact / 2.0) dx -= worldTilesExact
                    if (dx < -worldTilesExact / 2.0) dx += worldTilesExact
                    val dy = ty - cyExact
                    return Offset(
                        x = halfW + (dx * baseTilePx).toFloat(),
                        y = halfH + (dy * baseTilePx).toFloat()
                    )
                }

                val userPos = geoToScreen(userLat, userLon)
                val kaabaPos = geoToScreen(QiblaCalculator.KAABA_LATITUDE, QiblaCalculator.KAABA_LONGITUDE)

                // 3. GPS accuracy radius halo
                if (accuracyMeters != null && accuracyMeters.isFinite() && accuracyMeters > 0f && zoomLevel >= 13.0) {
                    val metersPerPx = (156543.03392 * cos(Math.toRadians(userLat))) / 2.0.pow(zoomLevel)
                    val radiusPx = (accuracyMeters / metersPerPx).toFloat().coerceIn(18.dp.toPx(), min(w, h) * 0.35f)
                    drawCircle(
                        color = UserPinBlue.copy(alpha = 0.16f),
                        radius = radiusPx,
                        center = userPos
                    )
                    drawCircle(
                        color = UserPinBlue.copy(alpha = 0.45f),
                        radius = radiusPx,
                        center = userPos,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }

                // 4. Live 3D-style Device Heading Beam Cone (rotates live as you turn your mobile!)
                if (compassReading.hasLiveReading) {
                    val coneRadius = 86.dp.toPx()
                    val headingColor = if (isAlignedWithQibla) NoorIslamicGreen else UserPinBlue
                    rotate(degrees = compassReading.trueHeadingDegrees, pivot = userPos) {
                        val conePath = Path().apply {
                            moveTo(userPos.x, userPos.y)
                            lineTo(userPos.x - coneRadius * 0.44f, userPos.y - coneRadius)
                            lineTo(userPos.x + coneRadius * 0.44f, userPos.y - coneRadius)
                            close()
                        }
                        drawPath(
                            path = conePath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    headingColor.copy(alpha = 0.03f),
                                    headingColor.copy(alpha = 0.42f)
                                ),
                                startY = userPos.y - coneRadius,
                                endY = userPos.y
                            )
                        )
                    }
                }

                // 5. Exact Great-Circle 3D Glowing Qibla Beam from User -> Holy Kaaba
                val screenPoints = waypoints.map { geoToScreen(it.lat, it.lon) }
                if (screenPoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(screenPoints.first().x, screenPoints.first().y)
                        for (i in 1 until screenPoints.size) {
                            val prev = screenPoints[i - 1]
                            val cur = screenPoints[i]
                            if (abs(cur.x - prev.x) < worldTilesExact * baseTilePx * 0.45) {
                                lineTo(cur.x, cur.y)
                            } else {
                                moveTo(cur.x, cur.y)
                            }
                        }
                    }

                    val beamColor = if (isAlignedWithQibla) Color(0xFF2ECC71) else NoorChampagneGoldBright

                    // Soft 3D outer glow
                    drawPath(
                        path = path,
                        color = beamColor.copy(alpha = 0.30f),
                        style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    // Deep dark shadow border for high contrast on Satellite & Street maps
                    drawPath(
                        path = path,
                        color = NoorMidnightBlue.copy(alpha = 0.90f),
                        style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    // Crisp glowing golden/emerald Qibla beam core
                    drawPath(
                        path = path,
                        color = beamColor,
                        style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Directional 3D arrowheads along the Qibla beam
                    val bearingRad = Math.toRadians(bearingDegrees - 90.0)
                    val dirX = cos(bearingRad).toFloat()
                    val dirY = sin(bearingRad).toFloat()
                    val perpX = -dirY
                    val perpY = dirX

                    val arrowDistances = listOf(56.dp.toPx(), 120.dp.toPx(), 184.dp.toPx(), 248.dp.toPx())
                    val distToKaabaPx = sqrt(
                        (kaabaPos.x - userPos.x).pow(2) + (kaabaPos.y - userPos.y).pow(2)
                    )

                    arrowDistances.forEach { dPx ->
                        if (dPx < distToKaabaPx - 20.dp.toPx()) {
                            val tipX = userPos.x + dirX * dPx
                            val tipY = userPos.y + dirY * dPx
                            if (tipX in (halfW - diagHalf)..(halfW + diagHalf) &&
                                tipY in (halfH - diagHalf)..(halfH + diagHalf)
                            ) {
                                val headLen = 13.dp.toPx()
                                val headW = 8.dp.toPx()
                                val arrowPath = Path().apply {
                                    moveTo(tipX, tipY)
                                    lineTo(tipX - dirX * headLen + perpX * headW, tipY - dirY * headLen + perpY * headW)
                                    lineTo(tipX - dirX * (headLen * 0.62f), tipY - dirY * (headLen * 0.62f))
                                    lineTo(tipX - dirX * headLen - perpX * headW, tipY - dirY * headLen - perpY * headW)
                                    close()
                                }
                                drawPath(arrowPath, color = NoorMidnightBlue)
                                drawPath(arrowPath, color = beamColor)
                            }
                        }
                    }
                }

                // 6. Holy Kaaba 3D Pin (visible when zoomed out or near Makkah)
                if (kaabaPos.x in (halfW - diagHalf)..(halfW + diagHalf) &&
                    kaabaPos.y in (halfH - diagHalf)..(halfH + diagHalf)
                ) {
                    val kaabaSize = 22.dp.toPx()
                    drawCircle(
                        color = NoorChampagneGoldBright.copy(alpha = 0.42f),
                        radius = 22.dp.toPx(),
                        center = kaabaPos
                    )
                    val topLeft = Offset(kaabaPos.x - kaabaSize / 2f, kaabaPos.y - kaabaSize / 2f)
                    drawRect(color = Color(0xFF121212), topLeft = topLeft, size = Size(kaabaSize, kaabaSize))
                    drawRect(
                        color = NoorChampagneGoldBright,
                        topLeft = Offset(topLeft.x, topLeft.y + 5.dp.toPx()),
                        size = Size(kaabaSize, 3.5.dp.toPx())
                    )
                    drawRect(
                        color = NoorChampagneGoldBright,
                        topLeft = topLeft,
                        size = Size(kaabaSize, kaabaSize),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }

                // 7. Sleek 3D Compass Dial Ring + User Live GPS Pin
                if (userPos.x in (halfW - diagHalf)..(halfW + diagHalf) &&
                    userPos.y in (halfH - diagHalf)..(halfH + diagHalf)
                ) {
                    val ringRadius = 46.dp.toPx()
                    val ringAccent = if (isAlignedWithQibla) Color(0xFF2ECC71) else NoorChampagneGoldBright
                    drawCircle(
                        color = NoorMidnightBlue.copy(alpha = 0.28f),
                        radius = ringRadius,
                        center = userPos
                    )
                    drawCircle(
                        color = ringAccent.copy(alpha = 0.85f),
                        radius = ringRadius,
                        center = userPos,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // 12 crisp 3D dial ticks around user's pin
                    for (deg in 0 until 360 step 30) {
                        val isCardinal = deg % 90 == 0
                        val rad = Math.toRadians(deg.toDouble() - 90.0)
                        val inner = ringRadius - (if (isCardinal) 8.dp.toPx() else 4.dp.toPx())
                        val start = Offset(
                            userPos.x + (cos(rad) * inner).toFloat(),
                            userPos.y + (sin(rad) * inner).toFloat()
                        )
                        val end = Offset(
                            userPos.x + (cos(rad) * ringRadius).toFloat(),
                            userPos.y + (sin(rad) * ringRadius).toFloat()
                        )
                        drawLine(
                            color = if (deg == 0) Color(0xFFFF5252) else ringAccent.copy(alpha = if (isCardinal) 0.95f else 0.6f),
                            start = start,
                            end = end,
                            strokeWidth = if (isCardinal) 2.2.dp.toPx() else 1.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    // Center 3D user GPS pin
                    drawCircle(color = NoorMidnightBlue.copy(alpha = 0.7f), radius = 12.5.dp.toPx(), center = userPos)
                    drawCircle(color = Color.White, radius = 9.5.dp.toPx(), center = userPos)
                    drawCircle(
                        color = if (isAlignedWithQibla) NoorIslamicGreen else UserPinBlue,
                        radius = 6.5.dp.toPx(),
                        center = userPos
                    )
                }
            }
        }

        // Top Floating Compact Strip: Live Qibla Degree + Aligned Status + Satellite/Street Toggle
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Compact live Qibla degree + distance pill (fits narrow 360dp screens cleanly)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isAlignedWithQibla) {
                        Color(0xFFE6F6EC).copy(alpha = 0.96f)
                    } else {
                        NoorWarmPearl.copy(alpha = 0.94f)
                    },
                    border = BorderStroke(1.3.dp, badgeBorderColor),
                    shadowElevation = 4.dp,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        if (isAlignedWithQibla) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = NoorIslamicGreen,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NoorIslamicGreen)
                            )
                        }
                        Text(
                            text = bearingFormatted,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = NoorPureBlack,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("qibla_bearing_value")
                        )
                        Text(
                            text = cardinalSector,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = NoorPureBlack,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("qibla_cardinal_sector")
                        )
                        Text(
                            text = "• $distanceFormatted km",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = NoorPureBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("qibla_distance_value")
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Compact Satellite / Street layer switcher pill
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NoorWarmPearl.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, NoorChampagneGold),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        CompactLayerChip(
                            icon = Icons.Default.SatelliteAlt,
                            label = if (language == AppLanguage.ENGLISH) "3D" else QiblaStrings.mapLayerSatellite(language),
                            selected = selectedLayer == QiblaMapLayer.SATELLITE,
                            onClick = { selectedLayer = QiblaMapLayer.SATELLITE },
                            testTag = "qibla_map_layer_satellite"
                        )
                        CompactLayerChip(
                            icon = Icons.Default.Layers,
                            label = if (language == AppLanguage.ENGLISH) "Map" else QiblaStrings.mapLayerStreet(language),
                            selected = selectedLayer == QiblaMapLayer.STREET,
                            onClick = { selectedLayer = QiblaMapLayer.STREET },
                            testTag = "qibla_map_layer_street"
                        )
                    }
                }
            }

            // Minimal offline notice pill ONLY when device has no internet
            if (!isOnline) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NoorWarmPearl.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, NoorChampagneGold),
                    modifier = Modifier.testTag("qibla_offline_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = NoorIslamicGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = QiblaStrings.mapOfflineGridBadge(language),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NoorPureBlack
                        )
                    }
                }
            }
        }

        // Right-Edge Floating Map Controls (Zoom +, Zoom -, Compass Auto-Rotate, My GPS, Path to Kaaba, Refresh)
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
        ) {
            FloatingMapActionCircle(
                icon = Icons.Default.Add,
                contentDescription = "Zoom In",
                highlighted = false,
                onClick = { zoomLevel = (zoomLevel + 1.0).coerceAtMost(18.5) },
                testTag = "qibla_map_zoom_in"
            )
            FloatingMapActionCircle(
                icon = Icons.Default.Remove,
                contentDescription = "Zoom Out",
                highlighted = false,
                onClick = { zoomLevel = (zoomLevel - 1.0).coerceAtLeast(2.0) },
                testTag = "qibla_map_zoom_out"
            )
            if (compassReading.hasHardwareSensor) {
                FloatingMapActionCircle(
                    icon = Icons.Default.Explore,
                    contentDescription = "Toggle Live Compass Rotation",
                    highlighted = rotateMapWithCompass && followUserLocation,
                    onClick = {
                        rotateMapWithCompass = !rotateMapWithCompass
                        if (rotateMapWithCompass) {
                            followUserLocation = true
                            centerLat = userLat
                            centerLon = userLon
                        }
                    },
                    testTag = "qibla_map_compass_rotate_btn"
                )
            }
            FloatingMapActionCircle(
                icon = Icons.Default.MyLocation,
                contentDescription = QiblaStrings.mapFocusMyLocation(language),
                highlighted = followUserLocation,
                onClick = {
                    followUserLocation = true
                    centerLat = userLat
                    centerLon = userLon
                    zoomLevel = 17.5
                },
                testTag = "qibla_map_recenter_btn"
            )
            FloatingMapActionCircle(
                icon = Icons.Default.Public,
                contentDescription = QiblaStrings.mapViewFullPathToKaaba(language),
                highlighted = !followUserLocation,
                onClick = {
                    followUserLocation = false
                    val (lat, lon, fitZ) = QiblaMapGeoMath.computeOverviewViewport(
                        waypoints = waypoints,
                        canvasWidthPx = viewportSize.width.toFloat(),
                        canvasHeightPx = viewportSize.height.toFloat(),
                        tilePx = baseTilePx
                    )
                    centerLat = lat
                    centerLon = lon
                    zoomLevel = fitZ
                },
                testTag = "qibla_map_full_path_btn"
            )
            FloatingMapActionCircle(
                icon = Icons.Default.Refresh,
                contentDescription = QiblaStrings.refreshLocation(language),
                highlighted = false,
                onClick = {
                    followUserLocation = true
                    onRefreshGps()
                },
                testTag = "qibla_refresh_location_btn"
            )
        }

        // Bottom-Center Live Alignment / Direction Hint Pill (only when live compass sensor is active)
        if (compassReading.hasLiveReading) {
            val statusLabel = when {
                isAlignedWithQibla -> QiblaStrings.compassAlignedLabel(language)
                signedDelta > 0 -> QiblaStrings.compassTurnRightLabel(language, abs(signedDelta).roundToInt())
                else -> QiblaStrings.compassTurnLeftLabel(language, abs(signedDelta).roundToInt())
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isAlignedWithQibla) {
                    Color(0xFFE6F6EC).copy(alpha = 0.96f)
                } else {
                    NoorWarmPearl.copy(alpha = 0.94f)
                },
                border = BorderStroke(1.2.dp, badgeBorderColor),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .testTag("qibla_live_alignment_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    if (isAlignedWithQibla) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NoorIslamicGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NoorPureBlack
                    )
                }
            }
        }

        // Live-rotating North Compass Badge bottom-left (tap to snap North-Up / Compass-Rotate)
        MapEdgeCardinalPill(
            label = "N",
            tag = "qibla_cardinal_n",
            highlighted = true,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 36.dp)
                .graphicsLayer { rotationZ = activeMapRotationDeg }
        )
        // Subtle compact attribution pill bottom-left
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = NoorWarmPearl.copy(alpha = 0.90f),
            border = BorderStroke(0.8.dp, NoorChampagneGold),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 10.dp)
        ) {
            Text(
                text = if (!isOnline && !anyTileLoaded) {
                    QiblaStrings.mapOfflineGridBadge(language)
                } else if (selectedLayer == QiblaMapLayer.SATELLITE) {
                    "3D Satellite"
                } else {
                    "© OpenStreetMap"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = NoorPureBlack,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun CompactLayerChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) NoorChampagneGold else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, NoorIslamicGreen) else null,
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = NoorPureBlack,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = NoorPureBlack,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FloatingMapActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilledTonalIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (highlighted) NoorChampagneGold else NoorWarmPearl.copy(alpha = 0.95f),
            contentColor = NoorPureBlack
        ),
        modifier = Modifier
            .size(48.dp)
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                color = if (highlighted) NoorIslamicGreen else NoorChampagneGold,
                shape = CircleShape
            )
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = NoorPureBlack,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun MapEdgeCardinalPill(
    label: String,
    tag: String,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (highlighted) NoorChampagneGold.copy(alpha = 0.95f) else NoorWarmPearl.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, if (highlighted) NoorIslamicGreen else NoorChampagneGold),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = NoorPureBlack,
            modifier = Modifier
                .padding(horizontal = 7.dp, vertical = 2.dp)
                .testTag(tag)
        )
    }
}

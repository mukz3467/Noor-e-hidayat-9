package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.LruCache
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SatelliteAlt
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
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

    // Memory LRU cache keeping up to ~96 map tiles (lightweight for 4GB devices)
    private val memoryCache = object : LruCache<String, ImageBitmap>(96) {}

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
     * Includes dense near-origin points so at Street/Roof Zoom 17-19 the line angle is exact to 0.01°.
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

        // Extra dense steps near origin (for street/building-level accuracy) + smooth global arc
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

    /**
     * Computes center and zoom level so both the user's location and the Holy Kaaba fit cleanly on screen.
     */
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
private val NorthBadgeCrimson = Color(0xFFEA4335)

/**
 * Interactive In-App Live Map Qibla Finder (100% Sensor-Free, Zero API Keys).
 *
 * Displays real Satellite or Street map tiles centered on the user's GPS location
 * with an exact great-circle Champagne Gold Qibla line pointing straight toward the Holy Kaaba.
 * Works on every Android phone regardless of magnetometer availability, with graceful offline fallback.
 */
@Composable
fun QiblaInteractiveMapView(
    userLat: Double,
    userLon: Double,
    accuracyMeters: Float?,
    bearingDegrees: Double,
    cardinalSector: String,
    isOnline: Boolean,
    language: AppLanguage,
    accessibilityDescription: String,
    modifier: Modifier = Modifier
) {
    var selectedLayer by remember { mutableStateOf(QiblaMapLayer.SATELLITE) }
    var centerLat by remember { mutableDoubleStateOf(userLat) }
    var centerLon by remember { mutableDoubleStateOf(userLon) }
    var zoomLevel by remember { mutableDoubleStateOf(17.5) }
    var followUserLocation by remember { mutableStateOf(true) }
    var viewportSize by remember { mutableStateOf(IntSize(800, 800)) }
    var tileRevision by remember { mutableIntStateOf(0) }
    var anyTileLoaded by remember { mutableStateOf(false) }

    // Smoothly track user's live GPS movement without resetting their chosen zoom level
    LaunchedEffect(userLat, userLon, followUserLocation) {
        if (followUserLocation) {
            centerLat = userLat
            centerLon = userLon
        }
    }

    val waypoints = remember(userLat, userLon) {
        QiblaMapGeoMath.geodesicWaypointsToKaaba(userLat, userLon)
    }

    val tileZoom = zoomLevel.roundToInt().coerceIn(2, 18)
    val tileScaleFactor = 2.0.pow(zoomLevel - tileZoom).toFloat()
    val baseTilePx = 256f
    val renderedTilePx = baseTilePx * tileScaleFactor

    // Fetch visible map tiles asynchronously when viewport/zoom/layer changes
    LaunchedEffect(selectedLayer, tileZoom, centerLat, centerLon, viewportSize, isOnline) {
        if (!isOnline || viewportSize.width <= 0 || viewportSize.height <= 0) return@LaunchedEffect

        val n = 1 shl tileZoom
        val (cx, cy) = QiblaMapGeoMath.latLonToTileXY(centerLat, centerLon, tileZoom.toDouble())
        val halfTilesX = ceil((viewportSize.width / 2f) / renderedTilePx).toInt() + 1
        val halfTilesY = ceil((viewportSize.height / 2f) / renderedTilePx).toInt() + 1

        val minTx = floor(cx).toInt() - halfTilesX
        val maxTx = floor(cx).toInt() + halfTilesX
        val minTy = (floor(cy).toInt() - halfTilesY).coerceIn(0, n - 1)
        val maxTy = (floor(cy).toInt() + halfTilesY).coerceIn(0, n - 1)

        val coordsToFetch = buildList {
            for (tx in minTx..maxTx) {
                val wrappedX = ((tx % n) + n) % n
                for (ty in minTy..maxTy) {
                    if (QiblaMapTileLoader.getCached(selectedLayer, tileZoom, wrappedX, ty) == null) {
                        add(wrappedX to ty)
                    } else {
                        anyTileLoaded = true
                    }
                }
            }
        }

        if (coordsToFetch.isNotEmpty()) {
            coroutineScope {
                val jobs = coordsToFetch.take(28).map { (wx, ty) ->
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

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Top Map Controls: Satellite / Street switcher + My Location / Full Path buttons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            QiblaMapModePill(
                label = QiblaStrings.mapLayerSatellite(language),
                icon = Icons.Default.SatelliteAlt,
                selected = selectedLayer == QiblaMapLayer.SATELLITE,
                onClick = { selectedLayer = QiblaMapLayer.SATELLITE },
                testTag = "qibla_map_layer_satellite",
                modifier = Modifier.weight(1f)
            )
            QiblaMapModePill(
                label = QiblaStrings.mapLayerStreet(language),
                icon = Icons.Default.Layers,
                selected = selectedLayer == QiblaMapLayer.STREET,
                onClick = { selectedLayer = QiblaMapLayer.STREET },
                testTag = "qibla_map_layer_street",
                modifier = Modifier.weight(1f)
            )
        }

        // Interactive Map Viewport with Geodesic Gold Qibla Line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(355.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(NoorMidnightBlue)
                .border(1.5.dp, NoorChampagneGold.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                .onSizeChanged { viewportSize = it }
                .semantics { contentDescription = accessibilityDescription }
                .testTag("qibla_static_direction_diagram")
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        if (abs(pan.x) > 1.5f || abs(pan.y) > 1.5f) {
                            followUserLocation = false
                        }
                        val newZoom = (zoomLevel + log2(zoomChange.toDouble())).coerceIn(2.0, 18.5)
                        val effectiveTilePx = baseTilePx * 2.0.pow(newZoom - newZoom.roundToInt()).toFloat()
                        val (curX, curY) = QiblaMapGeoMath.latLonToTileXY(centerLat, centerLon, newZoom)
                        val nextGeo = QiblaMapGeoMath.tileXYToLatLon(
                            x = curX - pan.x / effectiveTilePx,
                            y = curY - pan.y / effectiveTilePx,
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
                // Force recomposition draw read when tiles arrive
                val unusedRev = tileRevision
                if (unusedRev < 0) return@Canvas

                val w = size.width
                val h = size.height
                val halfW = w / 2f
                val halfH = h / 2f

                // 1. Subtle map background grid (visible while loading tiles or when offline)
                drawRect(color = NoorMidnightBlue)
                val gridStep = 44.dp.toPx()
                val gridColor = NoorChampagneGold.copy(alpha = 0.08f)
                var gx = 0f
                while (gx < w) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                    gx += gridStep
                }
                var gy = 0f
                while (gy < h) {
                    drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                    gy += gridStep
                }

                // 2. Draw real map tiles (Satellite or OpenStreetMap Street)
                val n = 1 shl tileZoom
                val (cxTile, cyTile) = QiblaMapGeoMath.latLonToTileXY(centerLat, centerLon, tileZoom.toDouble())
                val halfTilesX = ceil(halfW / renderedTilePx).toInt() + 1
                val halfTilesY = ceil(halfH / renderedTilePx).toInt() + 1
                val minTx = floor(cxTile).toInt() - halfTilesX
                val maxTx = floor(cxTile).toInt() + halfTilesX
                val minTy = (floor(cyTile).toInt() - halfTilesY).coerceIn(0, n - 1)
                val maxTy = (floor(cyTile).toInt() + halfTilesY).coerceIn(0, n - 1)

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

                // Helper to convert any GeoPoint to canvas screen coordinates (wrapping seamlessly)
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

                // 3. Draw GPS accuracy radius halo around user's pin (if available & visible at street zoom)
                if (accuracyMeters != null && accuracyMeters.isFinite() && accuracyMeters > 0f && zoomLevel >= 13.0) {
                    val metersPerPx = (156543.03392 * cos(Math.toRadians(userLat))) / 2.0.pow(zoomLevel)
                    val radiusPx = (accuracyMeters / metersPerPx).toFloat().coerceIn(14.dp.toPx(), min(w, h) * 0.35f)
                    drawCircle(
                        color = UserPinBlue.copy(alpha = 0.16f),
                        radius = radiusPx,
                        center = userPos
                    )
                    drawCircle(
                        color = UserPinBlue.copy(alpha = 0.45f),
                        radius = radiusPx,
                        center = userPos,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                // 4. Draw exact Great-Circle Geodesic Gold Qibla Line from user -> Holy Kaaba
                val screenPoints = waypoints.map { geoToScreen(it.lat, it.lon) }
                if (screenPoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(screenPoints.first().x, screenPoints.first().y)
                        for (i in 1 until screenPoints.size) {
                            val prev = screenPoints[i - 1]
                            val cur = screenPoints[i]
                            // Avoid huge wrap-around artifact line across full world
                            if (abs(cur.x - prev.x) < worldTilesExact * baseTilePx * 0.45) {
                                lineTo(cur.x, cur.y)
                            } else {
                                moveTo(cur.x, cur.y)
                            }
                        }
                    }

                    // High-contrast dark outline so the Qibla line pops on both Satellite & Street maps
                    drawPath(
                        path = path,
                        color = NoorMidnightBlue.copy(alpha = 0.85f),
                        style = Stroke(
                            width = 8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    // Bright Champagne Gold glowing Qibla beam
                    drawPath(
                        path = path,
                        color = NoorChampagneGoldBright,
                        style = Stroke(
                            width = 4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Draw crisp directional arrowheads along the Qibla beam leaving the user's location
                    val bearingRad = Math.toRadians(bearingDegrees - 90.0)
                    val dirX = cos(bearingRad).toFloat()
                    val dirY = sin(bearingRad).toFloat()
                    val perpX = -dirY
                    val perpY = dirX

                    val arrowDistances = listOf(46.dp.toPx(), 102.dp.toPx(), 158.dp.toPx())
                    val distToKaabaPx = sqrt(
                        (kaabaPos.x - userPos.x).pow(2) + (kaabaPos.y - userPos.y).pow(2)
                    )

                    arrowDistances.forEach { dPx ->
                        if (dPx < distToKaabaPx - 18.dp.toPx()) {
                            val tipX = userPos.x + dirX * dPx
                            val tipY = userPos.y + dirY * dPx
                            if (tipX in -20f..(w + 20f) && tipY in -20f..(h + 20f)) {
                                val headLen = 11.dp.toPx()
                                val headW = 7.dp.toPx()
                                val arrowPath = Path().apply {
                                    moveTo(tipX, tipY)
                                    lineTo(tipX - dirX * headLen + perpX * headW, tipY - dirY * headLen + perpY * headW)
                                    lineTo(tipX - dirX * (headLen * 0.65f), tipY - dirY * (headLen * 0.65f))
                                    lineTo(tipX - dirX * headLen - perpX * headW, tipY - dirY * headLen - perpY * headW)
                                    close()
                                }
                                drawPath(arrowPath, color = NoorMidnightBlue)
                                drawPath(arrowPath, color = NoorChampagneGoldBright)
                            }
                        }
                    }
                }

                // 5. Draw Kaaba Pin at Makkah (visible when zoomed out or near Makkah)
                if (kaabaPos.x in -30f..(w + 30f) && kaabaPos.y in -30f..(h + 30f)) {
                    val kaabaSize = 18.dp.toPx()
                    drawCircle(
                        color = NoorChampagneGoldBright.copy(alpha = 0.35f),
                        radius = 18.dp.toPx(),
                        center = kaabaPos
                    )
                    val topLeft = Offset(kaabaPos.x - kaabaSize / 2f, kaabaPos.y - kaabaSize / 2f)
                    drawRect(color = Color(0xFF121212), topLeft = topLeft, size = Size(kaabaSize, kaabaSize))
                    drawRect(
                        color = NoorChampagneGoldBright,
                        topLeft = Offset(topLeft.x, topLeft.y + 4.dp.toPx()),
                        size = Size(kaabaSize, 3.dp.toPx())
                    )
                    drawRect(
                        color = NoorChampagneGoldBright,
                        topLeft = topLeft,
                        size = Size(kaabaSize, kaabaSize),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                // 6. Draw User's GPS Position Pin (blue dot with crisp white & gold ring)
                if (userPos.x in -30f..(w + 30f) && userPos.y in -30f..(h + 30f)) {
                    drawCircle(color = NoorMidnightBlue.copy(alpha = 0.65f), radius = 11.5.dp.toPx(), center = userPos)
                    drawCircle(color = Color.White, radius = 9.dp.toPx(), center = userPos)
                    drawCircle(color = UserPinBlue, radius = 6.2.dp.toPx(), center = userPos)
                }
            }

            // Fixed True-North & Cardinal Orientation Markers on map edges
            Surface(
                shape = CircleShape,
                color = NoorChampagneGold.copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, NoorIslamicGreen),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = "N",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = NoorPureBlack,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .testTag("qibla_cardinal_n")
                )
            }
            MapEdgeCardinalPill(
                label = "S",
                tag = "qibla_cardinal_s",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
            MapEdgeCardinalPill(
                label = "E",
                tag = "qibla_cardinal_e",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
            MapEdgeCardinalPill(
                label = "W",
                tag = "qibla_cardinal_w",
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
            )

            // Top-Left Bearing Badge Pill overlay
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NoorWarmPearl.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, NoorChampagneGold),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(NoorIslamicGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${QiblaCalculator.formatBearingDegrees(bearingDegrees)} $cardinalSector",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NoorPureBlack
                    )
                }
            }

            // Right-Side Floating Zoom Controls (+ / -)
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { zoomLevel = (zoomLevel + 1.0).coerceAtMost(18.5) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = NoorWarmPearl.copy(alpha = 0.95f),
                        contentColor = NoorPureBlack
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, NoorChampagneGold, CircleShape)
                        .testTag("qibla_map_zoom_in")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Zoom In",
                        modifier = Modifier.size(22.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = { zoomLevel = (zoomLevel - 1.0).coerceAtLeast(2.0) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = NoorWarmPearl.copy(alpha = 0.95f),
                        contentColor = NoorPureBlack
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, NoorChampagneGold, CircleShape)
                        .testTag("qibla_map_zoom_out")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Zoom Out",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Bottom-Left Attribution / Offline Hint
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NoorWarmPearl.copy(alpha = 0.92f),
                border = BorderStroke(0.8.dp, NoorChampagneGold),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (!isOnline && !anyTileLoaded) {
                        QiblaStrings.mapOfflineGridBadge(language)
                    } else if (selectedLayer == QiblaMapLayer.SATELLITE) {
                        "Esri Satellite"
                    } else {
                        "© OpenStreetMap"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = NoorPureBlack,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        // Bottom Map Quick Camera Actions: Focus My House (Zoom 18) & Full Path to Kaaba
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                onClick = {
                    followUserLocation = true
                    centerLat = userLat
                    centerLon = userLon
                    zoomLevel = 17.5
                },
                shape = RoundedCornerShape(12.dp),
                color = NoorChampagneGold,
                border = BorderStroke(1.dp, NoorIslamicGreen),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("qibla_map_recenter_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = NoorPureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = QiblaStrings.mapFocusMyLocation(language),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NoorPureBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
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
                shape = RoundedCornerShape(12.dp),
                color = NoorWarmPearlElevated,
                border = BorderStroke(1.dp, NoorChampagneGold),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("qibla_map_full_path_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = NoorIslamicGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = QiblaStrings.mapViewFullPathToKaaba(language),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NoorPureBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QiblaMapModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) NoorChampagneGold else NoorWarmPearlElevated,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) NoorIslamicGreen else NoorChampagneGold
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) NoorPureBlack else NoorIslamicGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = NoorPureBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MapEdgeCardinalPill(
    label: String,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = NoorWarmPearl.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, NoorChampagneGold),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = NoorPureBlack,
            modifier = Modifier
                .padding(horizontal = 7.dp, vertical = 2.dp)
                .testTag(tag)
        )
    }
}

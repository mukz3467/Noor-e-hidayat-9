package com.example.ui.screens.mosque

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AppLanguage
import com.example.data.mosque.MosqueGoogleMapsHelper
import com.example.data.mosque.NearbyMosque
import org.json.JSONArray
import org.json.JSONObject

/**
 * Interactive, zero-clutter, Mosque-Only map view powered by Leaflet + OpenStreetMap tiles.
 *
 * Plots ONLY verified Islamic mosques returned by [com.example.data.mosque.NearbyMosqueRepository],
 * plus the user's live GPS location and optional walking route polyline to the selected mosque.
 * Never opens external apps or displays unrelated commercial POIs.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MosqueOnlyMapWebView(
    centerLatitude: Double?,
    centerLongitude: Double?,
    userLatitude: Double?,
    userLongitude: Double?,
    mosques: List<NearbyMosque>,
    selectedMosqueId: String?,
    routePoints: List<Pair<Double, Double>>,
    language: AppLanguage,
    isLoadingMosques: Boolean,
    reloadToken: Int,
    onSelectMosque: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var mapReady by remember { mutableStateOf(false) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    val latestOnSelect by rememberUpdatedState(onSelectMosque)
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val payloadJson = remember(
        centerLatitude,
        centerLongitude,
        userLatitude,
        userLongitude,
        mosques,
        selectedMosqueId,
        routePoints,
        language
    ) {
        buildMapStateJson(
            centerLat = centerLatitude,
            centerLon = centerLongitude,
            userLat = userLatitude,
            userLon = userLongitude,
            mosques = mosques,
            selectedMosqueId = selectedMosqueId,
            routePoints = routePoints,
            language = language
        )
    }

    LaunchedEffect(mapReady, payloadJson, webViewInstance) {
        val wv = webViewInstance ?: return@LaunchedEffect
        if (mapReady) {
            val escaped = JSONObject.quote(payloadJson)
            runCatching {
                wv.evaluateJavascript("window.updateMosqueMap && window.updateMosqueMap(JSON.parse($escaped));", null)
            }
        }
    }

    LaunchedEffect(reloadToken) {
        if (reloadToken > 0) {
            webViewInstance?.let { wv ->
                mapReady = false
                runCatching {
                    wv.loadDataWithBaseURL(
                        "https://noor-mosque-map.local/",
                        MOSQUE_MAP_HTML,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewInstance?.let { wv ->
                runCatching {
                    wv.removeJavascriptInterface("MosqueMapBridge")
                    wv.stopLoading()
                    wv.webViewClient = SAFE_MOSQUE_MAP_TEARDOWN_CLIENT
                    wv.destroy()
                }
            }
            webViewInstance = null
        }
    }

    Box(modifier = modifier.testTag("mosque_embedded_google_map")) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                runCatching {
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        isFocusable = true
                        isFocusableInTouchMode = true

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            builtInZoomControls = false
                            displayZoomControls = false
                            setSupportZoom(true)
                            // Strict security hardening
                            allowFileAccess = false
                            allowContentAccess = false
                            setSupportMultipleWindows(false)
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        }

                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onMosqueClicked(id: String) {
                                    if (id.isNotBlank()) {
                                        mainHandler.post { latestOnSelect(id) }
                                    }
                                }
                            },
                            "MosqueMapBridge"
                        )

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                // Never allow leaving the local mosque map HTML
                                return true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                mapReady = true
                                val escaped = JSONObject.quote(payloadJson)
                                runCatching {
                                    view?.evaluateJavascript(
                                        "window.updateMosqueMap && window.updateMosqueMap(JSON.parse($escaped));",
                                        null
                                    )
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: android.webkit.RenderProcessGoneDetail?
                            ): Boolean {
                                if (webViewInstance === view) {
                                    webViewInstance = null
                                }
                                mapReady = false
                                runCatching {
                                    (view?.parent as? ViewGroup)?.removeView(view)
                                    view?.webViewClient = SAFE_MOSQUE_MAP_TEARDOWN_CLIENT
                                    view?.destroy()
                                }
                                return true
                            }
                        }

                        webViewInstance = this
                        loadDataWithBaseURL(
                            "https://noor-mosque-map.local/",
                            MOSQUE_MAP_HTML,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                }.getOrElse {
                    android.view.View(ctx)
                }
            }
        )

        if (!mapReady || isLoadingMosques) {
            LinearProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopCenter)
                    .testTag("mosque_map_loading_bar")
            )
        }
    }
}

private val SAFE_MOSQUE_MAP_TEARDOWN_CLIENT = object : WebViewClient() {
    override fun onRenderProcessGone(
        view: WebView?,
        detail: android.webkit.RenderProcessGoneDetail?
    ): Boolean = true
}

private fun buildMapStateJson(
    centerLat: Double?,
    centerLon: Double?,
    userLat: Double?,
    userLon: Double?,
    mosques: List<NearbyMosque>,
    selectedMosqueId: String?,
    routePoints: List<Pair<Double, Double>>,
    language: AppLanguage
): String {
    val root = JSONObject()
    if (centerLat != null && centerLon != null && MosqueGoogleMapsHelper.isValidCoordinates(centerLat, centerLon)) {
        root.put("centerLat", centerLat)
        root.put("centerLon", centerLon)
    }
    if (userLat != null && userLon != null && MosqueGoogleMapsHelper.isValidCoordinates(userLat, userLon)) {
        root.put("userLat", userLat)
        root.put("userLon", userLon)
    }
    root.put("selectedId", selectedMosqueId ?: "")
    root.put(
        "youLabel",
        when (language) {
            AppLanguage.URDU -> "آپ کا مقام"
            AppLanguage.ARABIC -> "موقعك الحالي"
            AppLanguage.HINDI -> "आपका स्थान"
            AppLanguage.ENGLISH -> "Your Location"
        }
    )

    val mosquesArr = JSONArray()
    mosques.forEachIndexed { index, m ->
        val obj = JSONObject()
        obj.put("id", m.id)
        obj.put("rank", index + 1)
        obj.put("name", m.displayName(language))
        obj.put("distance", m.formattedDistance(language))
        obj.put("walkMin", m.walkingMinutes())
        obj.put("address", m.address)
        obj.put("lat", m.latitude)
        obj.put("lon", m.longitude)
        obj.put("isJami", m.isJamiMasjid)
        mosquesArr.put(obj)
    }
    root.put("mosques", mosquesArr)

    val routeArr = JSONArray()
    routePoints.forEach { (lat, lon) ->
        val pt = JSONArray()
        pt.put(lat)
        pt.put(lon)
        routeArr.put(pt)
    }
    root.put("route", routeArr)

    return root.toString()
}

private val MOSQUE_MAP_HTML = """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css" onerror="this.href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'" />
<style>
  html, body, #map {
    margin: 0;
    padding: 0;
    width: 100%;
    height: 100%;
    background: #F3ECE0;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  }
  .user-dot {
    width: 18px;
    height: 18px;
    background: #1A73E8;
    border: 3px solid #FFFFFF;
    border-radius: 50%;
    box-shadow: 0 0 0 6px rgba(26, 115, 232, 0.25), 0 2px 6px rgba(0,0,0,0.35);
  }
  .mosque-pin {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 30px;
    height: 30px;
    border-radius: 50% 50% 50% 4px;
    transform: rotate(-45deg);
    background: #F3ECE0;
    border: 2.2px solid #0F5D4E;
    box-shadow: 0 3px 8px rgba(0,0,0,0.35);
  }
  .mosque-pin.selected {
    width: 38px;
    height: 38px;
    background: #D6B66E;
    border: 2.5px solid #0F5D4E;
    box-shadow: 0 4px 12px rgba(15, 93, 78, 0.55);
  }
  .mosque-pin-num {
    transform: rotate(45deg);
    font-size: 12px;
    font-weight: 800;
    color: #000000;
    line-height: 1;
  }
  .mosque-pin.selected .mosque-pin-num {
    font-size: 14px;
    color: #000000;
  }
  .leaflet-popup-content-wrapper {
    background: #F3ECE0;
    color: #000000;
    border: 1.5px solid #D6B66E;
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.22);
  }
  .leaflet-popup-tip {
    background: #F3ECE0;
  }
  .popup-title {
    font-weight: 700;
    font-size: 13.5px;
    color: #000000;
    margin-bottom: 3px;
  }
  .popup-meta {
    font-size: 12px;
    font-weight: 600;
    color: #000000;
  }
  .popup-addr {
    font-size: 11px;
    color: #000000;
    margin-top: 2px;
  }
  .leaflet-control-attribution {
    font-size: 9px !important;
    background: rgba(243, 236, 224, 0.78) !important;
    color: #000000 !important;
  }
</style>
</head>
<body>
<div id="map"></div>
<script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js"></script>
<script>
  (function() {
    var map = null;
    var mosqueLayer = null;
    var userLayer = null;
    var routeLayer = null;
    var markerById = {};
    var lastCenterKey = '';
    var pendingData = null;

    function initMap() {
      if (typeof L === 'undefined') {
        var fallback = document.createElement('script');
        fallback.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js';
        fallback.onload = initMap;
        document.head.appendChild(fallback);
        return;
      }
      if (map) return;

      map = L.map('map', {
        zoomControl: true,
        attributionControl: true
      }).setView([21.4225, 39.8262], 4);

      // 100% Free, Zero-API-Key Esri World Street Map (no watermark, global fast CDN)
      var esriStreet = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}', {
        maxZoom: 19,
        attribution: 'Map &copy; Esri &amp; OpenStreetMap'
      });
      var osmFallback = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap'
      });
      var tileErrors = 0;
      esriStreet.on('tileerror', function() {
        tileErrors++;
        if (tileErrors === 4 && map && map.hasLayer(esriStreet)) {
          map.removeLayer(esriStreet);
          osmFallback.addTo(map);
        }
      });
      esriStreet.addTo(map);

      routeLayer = L.layerGroup().addTo(map);
      mosqueLayer = L.layerGroup().addTo(map);
      userLayer = L.layerGroup().addTo(map);

      if (pendingData) {
        window.updateMosqueMap(pendingData);
      }
    }

    function escapeHtml(str) {
      if (!str) return '';
      return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
    }

    window.updateMosqueMap = function(data) {
      pendingData = data;
      if (!map) {
        initMap();
        return;
      }

      mosqueLayer.clearLayers();
      userLayer.clearLayers();
      routeLayer.clearLayers();
      markerById = {};

      var boundsPoints = [];
      var hasUser = typeof data.userLat === 'number' && typeof data.userLon === 'number';
      var hasCenter = typeof data.centerLat === 'number' && typeof data.centerLon === 'number';

      if (hasUser) {
        var userIcon = L.divIcon({
          className: '',
          html: '<div class="user-dot"></div>',
          iconSize: [24, 24],
          iconAnchor: [12, 12]
        });
        L.marker([data.userLat, data.userLon], { icon: userIcon, zIndexOffset: 900 })
          .bindPopup('<div class="popup-title">' + escapeHtml(data.youLabel || 'Your Location') + '</div>')
          .addTo(userLayer);
        boundsPoints.push([data.userLat, data.userLon]);
      }

      var selectedId = data.selectedId || '';
      var mosques = Array.isArray(data.mosques) ? data.mosques : [];
      var selectedMarker = null;

      mosques.forEach(function(m) {
        var isSel = m.id === selectedId;
        var pinHtml = '<div class="mosque-pin' + (isSel ? ' selected' : '') + '"><span class="mosque-pin-num">' + m.rank + '</span></div>';
        var icon = L.divIcon({
          className: '',
          html: pinHtml,
          iconSize: isSel ? [38, 38] : [30, 30],
          iconAnchor: isSel ? [19, 36] : [15, 28],
          popupAnchor: [0, -28]
        });
        var popup = '<div class="popup-title">' + escapeHtml(m.name) + '</div>' +
          '<div class="popup-meta">' + escapeHtml(m.distance) + ' &bull; ~' + m.walkMin + ' min</div>' +
          (m.address ? '<div class="popup-addr">' + escapeHtml(m.address) + '</div>' : '');

        var marker = L.marker([m.lat, m.lon], {
          icon: icon,
          zIndexOffset: isSel ? 1200 : 500
        }).bindPopup(popup);

        marker.on('click', function() {
          if (window.MosqueMapBridge && window.MosqueMapBridge.onMosqueClicked) {
            window.MosqueMapBridge.onMosqueClicked(m.id);
          }
        });

        marker.addTo(mosqueLayer);
        markerById[m.id] = marker;
        if (isSel) selectedMarker = marker;
        if (boundsPoints.length < 10) {
          boundsPoints.push([m.lat, m.lon]);
        }
      });

      var route = Array.isArray(data.route) ? data.route : [];
      if (route.length >= 2) {
        L.polyline(route, {
          color: '#0F5D4E',
          weight: 5,
          opacity: 0.92
        }).addTo(routeLayer);
        L.polyline(route, {
          color: '#D6B66E',
          weight: 2,
          dashArray: '6, 8',
          opacity: 0.95
        }).addTo(routeLayer);
      }

      var centerKey = (hasCenter ? (data.centerLat.toFixed(4) + ',' + data.centerLon.toFixed(4)) : '') + '|' + mosques.length;

      if (route.length >= 2) {
        var rBounds = L.latLngBounds(route);
        map.fitBounds(rBounds, { padding: [36, 36], maxZoom: 17 });
        if (selectedMarker) selectedMarker.openPopup();
      } else if (selectedMarker) {
        map.setView(selectedMarker.getLatLng(), Math.max(map.getZoom(), 16), { animate: true });
        selectedMarker.openPopup();
      } else if (centerKey !== lastCenterKey) {
        lastCenterKey = centerKey;
        if (boundsPoints.length >= 2) {
          map.fitBounds(L.latLngBounds(boundsPoints), { padding: [32, 32], maxZoom: 16 });
        } else if (hasCenter) {
          map.setView([data.centerLat, data.centerLon], 15);
        }
      }
    };

    initMap();
  })();
</script>
</body>
</html>
""".trimIndent()

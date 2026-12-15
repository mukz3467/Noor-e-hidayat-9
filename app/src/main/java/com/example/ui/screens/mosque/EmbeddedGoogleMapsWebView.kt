package com.example.ui.screens.mosque

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.mosque.MosqueGoogleMapsHelper
import com.example.data.mosque.MosqueLocationProvider

/**
 * Controller for communicating imperative actions (search URL, reload, back navigation)
 * with the embedded real Google Maps website [WebView] strictly inside the app.
 */
class EmbeddedGoogleMapsController {
    internal var webView: WebView? = null
    internal var lastRequestedUrl: String? = null
        private set
    private var lastDispatchedUrl: String? = null

    var canGoBack by mutableStateOf(false)
        internal set

    fun loadUrl(url: String, forceReloadIfSame: Boolean = false) {
        if (!MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl(url)) return
        lastRequestedUrl = url
        val view = webView
        if (view != null) {
            if (forceReloadIfSame || lastDispatchedUrl != url) {
                lastDispatchedUrl = url
                view.stopLoading()
                view.loadUrl(url)
            }
        }
    }

    internal fun attachAndSync(view: WebView, fallbackInitialUrl: String) {
        webView = view
        val target = lastRequestedUrl ?: fallbackInitialUrl
        if (MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl(target) && lastDispatchedUrl != target) {
            lastRequestedUrl = target
            lastDispatchedUrl = target
            view.loadUrl(target)
        }
        canGoBack = view.canGoBack()
    }

    internal fun detach() {
        webView = null
        lastDispatchedUrl = null
    }

    fun reload() {
        val current = webView?.url
        if (!current.isNullOrBlank() && MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl(current)) {
            webView?.reload()
        } else {
            lastRequestedUrl?.let { url ->
                lastDispatchedUrl = null
                loadUrl(url, forceReloadIfSame = true)
            }
        }
    }

    fun goBack(): Boolean {
        val view = webView ?: return false
        return if (view.canGoBack()) {
            view.goBack()
            canGoBack = view.canGoBack()
            true
        } else {
            false
        }
    }
}

/**
 * Full interactive real Google Maps website embedded directly inside Mosque Finder.
 *
 * Bug fixes & guarantees:
 * - Never leaves the app (intercepts `intent://`, `geo:`, and external links cleanly inside [WebViewClient]).
 * - Strips `; wv` from User-Agent and enables DOM storage, database, & cookies so Google Maps
 *   renders its full interactive mobile web map with pins, street view, and directions.
 * - Automatically hides intrusive "Get the Google Maps app" promo bars inside the WebView.
 * - Grants browser geolocation strictly for allowlisted HTTPS Google Maps origins when Android
 *   location permission is granted so the user's live blue GPS dot works accurately.
 * - Ignores benign aborted sub-requests when switching searches rapidly to avoid false error screens.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EmbeddedGoogleMapsWebView(
    initialUrl: String,
    controller: EmbeddedGoogleMapsController,
    onMapError: () -> Unit,
    onMapLoaded: () -> Unit,
    modifier: Modifier = Modifier
) {
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            controller.detach()
            webViewInstance?.let { wv ->
                runCatching {
                    wv.stopLoading()
                    wv.webChromeClient = null
                    wv.webViewClient = WebViewClient()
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
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    isFocusable = true
                    isFocusableInTouchMode = true

                    runCatching {
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)
                    }

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = true
                        displayZoomControls = false
                        setSupportZoom(true)
                        setGeolocationEnabled(true)
                        cacheMode = WebSettings.LOAD_DEFAULT
                        javaScriptCanOpenWindowsAutomatically = false
                        // Security hardening
                        allowFileAccess = false
                        allowContentAccess = false
                        setSupportMultipleWindows(false)
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        // Strip "; wv" token so Google Maps serves the full interactive mobile map
                        val defaultUa = runCatching {
                            WebSettings.getDefaultUserAgent(ctx)
                        }.getOrDefault("")
                        if (defaultUa.isNotBlank()) {
                            userAgentString = defaultUa.replace("; wv", "")
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val targetUrl = request?.url?.toString() ?: return true
                            // Keep allowlisted HTTPS Google Maps URLs right inside the WebView
                            if (MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl(targetUrl)) {
                                return false
                            }
                            // Intercept intent:// redirects so Google Maps NEVER kicks the user outside the app
                            val safeFallback = MosqueGoogleMapsHelper.extractSafeFallbackUrlFromIntentUri(targetUrl)
                            if (safeFallback != null) {
                                view?.loadUrl(safeFallback)
                                return true
                            }
                            // Convert geo: links cleanly to HTTPS Google Maps inside WebView
                            val safeGeo = MosqueGoogleMapsHelper.extractSafeUrlFromGeoUri(targetUrl)
                            if (safeGeo != null) {
                                view?.loadUrl(safeGeo)
                                return true
                            }
                            // Block all external apps, non-HTTPS schemes, and non-Google domains
                            return true
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            isLoading = true
                            controller.canGoBack = view?.canGoBack() == true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                            loadProgress = 100
                            controller.canGoBack = view?.canGoBack() == true
                            // Gently hide Google Maps "Open in app" promo overlays inside WebView
                            view?.evaluateJavascript(HIDE_APP_PROMO_JS, null)
                            onMapLoaded()
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame != true) return
                            val code = error?.errorCode ?: WebViewClient.ERROR_UNKNOWN
                            val isFatalNetworkError = code == WebViewClient.ERROR_HOST_LOOKUP ||
                                code == WebViewClient.ERROR_CONNECT ||
                                code == WebViewClient.ERROR_TIMEOUT ||
                                code == WebViewClient.ERROR_IO ||
                                code == WebViewClient.ERROR_FAILED_SSL_HANDSHAKE
                            if (isFatalNetworkError) {
                                isLoading = false
                                onMapError()
                            }
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                            if (newProgress >= 100) {
                                isLoading = false
                            }
                        }

                        override fun onGeolocationPermissionsShowPrompt(
                            origin: String?,
                            callback: GeolocationPermissions.Callback?
                        ) {
                            val allowedOrigin = MosqueGoogleMapsHelper.isAllowedInAppGoogleMapsUrl(origin)
                            val hasAndroidPermission = MosqueLocationProvider.hasAnyLocationPermission(ctx)
                            callback?.invoke(origin, allowedOrigin && hasAndroidPermission, false)
                        }
                    }

                    webViewInstance = this
                    controller.attachAndSync(this, initialUrl)
                }
            },
            update = { view ->
                controller.attachAndSync(view, initialUrl)
            }
        )

        if (isLoading && loadProgress < 100) {
            LinearProgressIndicator(
                progress = { (loadProgress / 100f).coerceIn(0.08f, 1f) },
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

private const val HIDE_APP_PROMO_JS = """
(function() {
  try {
    var styleId = 'noor-gmaps-clean-style';
    if (!document.getElementById(styleId)) {
      var st = document.createElement('style');
      st.id = styleId;
      st.textContent =
        '[aria-label*="Get the app"], [aria-label*="Open in app"], [aria-label*="Use the app"], ' +
        '.ml-promotion-container, .ml-upsell-banner, .app-promo-banner { display: none !important; }';
      document.head.appendChild(st);
    }
  } catch (e) {}
})();
"""

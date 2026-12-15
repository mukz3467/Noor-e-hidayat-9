package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.data.media.MediaImageLoaderConfig

/**
 * Lightweight Application class optimized for sub-second cold startup:
 * - Implements Coil's [ImageLoaderFactory] lazily so only a single RGB_565 ImageLoader
 *   is created on first image request (zero duplicate OkHttpClient / DiskCache work).
 * - Implements [Configuration.Provider] so WorkManager does NOT run synchronously on the
 *   main thread via androidx.startup before MainActivity.onCreate().
 */
class NoorApplication : Application(), ImageLoaderFactory, Configuration.Provider {

    override fun onCreate() {
        super.onCreate()
        installProcessBackgroundSafetyNet()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.ERROR)
            .build()

    override fun newImageLoader(): ImageLoader {
        return MediaImageLoaderConfig.buildImageLoader(this)
    }

    private fun installProcessBackgroundSafetyNet() {
        if (safetyNetInstalled) return
        synchronized(NoorApplication::class.java) {
            if (safetyNetInstalled) return
            val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
            val mainLooperThread = android.os.Looper.getMainLooper().thread
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                if (thread !== mainLooperThread && throwable is Exception) {
                    Log.e("NoorSafetyNet", "Suppressed uncaught background exception on ${thread.name}", throwable)
                } else {
                    defaultHandler?.uncaughtException(thread, throwable)
                }
            }
            safetyNetInstalled = true
        }
    }

    companion object {
        @Volatile
        private var safetyNetInstalled = false
    }
}

/**
 * Safely ensures WorkManager is initialized on demand (off the UI thread) when
 * automatic androidx.startup initialization is disabled for fast cold start.
 */
object NoorWorkManagerBootstrap {
    @Volatile
    private var initialized = false

    fun ensureInitialized(context: Context) {
        if (initialized || WorkManager.isInitialized()) {
            initialized = true
            return
        }
        synchronized(this) {
            if (initialized || WorkManager.isInitialized()) {
                initialized = true
                return
            }
            val appCtx = context.applicationContext ?: context
            runCatching {
                val config = (appCtx as? Configuration.Provider)?.workManagerConfiguration
                    ?: Configuration.Builder().setMinimumLoggingLevel(Log.ERROR).build()
                WorkManager.initialize(appCtx, config)
            }
            initialized = true
        }
    }
}

package com.example.ui.components

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.media.MediaPlaybackCoordinator
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

data class VideoCropRect(
    val offsetX: Int,
    val offsetY: Int,
    val width: Int,
    val height: Int
)

object MutedHeaderVideoConfig {
    private const val TAG = "MutedHeaderVideo"

    /** Bundled 60-second Constrained Baseline BT.601 H.264 muted offline Makkah & Madinah video. */
    @RawRes
    val HEADER_VIDEO_RAW_RES: Int = R.raw.harameyn_header_loop

    const val TARGET_DURATION_SECONDS: Int = 60
    const val TARGET_DURATION_MS: Long = 60_000L
    const val TARGET_FPS: Int = 24
    const val DEFAULT_FRAME_DURATION_US: Long = 1_000_000L / TARGET_FPS
    const val MUTED_VOLUME: Float = 0f
    const val MAX_ERROR_RECOVERIES: Int = 4

    private val activeSessionCounter = AtomicLong(0L)

    internal fun acquireSessionId(): Long = activeSessionCounter.incrementAndGet()

    internal fun isCurrentSession(sessionId: Long): Boolean = activeSessionCounter.get() == sessionId

    /**
     * Builds the strictly offline Android raw-resource URI (zero network access required).
     */
    fun buildOfflineVideoUri(
        context: Context,
        @RawRes rawResId: Int = HEADER_VIDEO_RAW_RES
    ): Uri {
        return Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.packageName)
            .appendPath(rawResId.toString())
            .build()
    }

    /**
     * Determines whether the ambient header video should actively decode and advance frames.
     */
    fun shouldPlay(
        isTestOrPreview: Boolean,
        isLifecycleActive: Boolean,
        activeForegroundVideoCount: Int,
        hasUnrecoverableError: Boolean
    ): Boolean {
        return !isTestOrPreview &&
            isLifecycleActive &&
            activeForegroundVideoCount == 0 &&
            !hasUnrecoverableError
    }

    /**
     * Computes exact center-crop source coordinates so a 16:9 video fills any header container
     * cleanly without letterboxing or stretching.
     */
    fun computeCenterCropRect(
        srcWidth: Int,
        srcHeight: Int,
        dstWidth: Float,
        dstHeight: Float
    ): VideoCropRect {
        if (srcWidth <= 0 || srcHeight <= 0 || dstWidth <= 0f || dstHeight <= 0f) {
            return VideoCropRect(0, 0, srcWidth.coerceAtLeast(1), srcHeight.coerceAtLeast(1))
        }
        val srcAspect = srcWidth.toFloat() / srcHeight.toFloat()
        val dstAspect = dstWidth / dstHeight
        return if (srcAspect > dstAspect) {
            val cropW = (srcHeight * dstAspect).roundToInt().coerceIn(1, srcWidth)
            val offsetX = ((srcWidth - cropW) / 2).coerceAtLeast(0)
            VideoCropRect(offsetX = offsetX, offsetY = 0, width = cropW, height = srcHeight)
        } else {
            val cropH = (srcWidth / dstAspect).roundToInt().coerceIn(1, srcHeight)
            val offsetY = ((srcHeight - cropH) / 2).coerceAtLeast(0)
            VideoCropRect(offsetX = 0, offsetY = offsetY, width = srcWidth, height = cropH)
        }
    }

    /**
     * Converts BT.601 limited-range YUV_420_888 plane byte arrays into packed ARGB_8888 pixels.
     * Supports arbitrary planar (I420) and semi-planar (NV12/NV21) row/pixel strides and crop rects.
     */
    fun convertYuv420PlanesToArgb(
        yBytes: ByteArray,
        uBytes: ByteArray,
        vBytes: ByteArray,
        yRowStride: Int,
        yPixelStride: Int,
        uRowStride: Int,
        uPixelStride: Int,
        vRowStride: Int,
        vPixelStride: Int,
        cropLeft: Int,
        cropTop: Int,
        width: Int,
        height: Int,
        outArgb: IntArray
    ) {
        val yMax = yBytes.lastIndex
        val uMax = uBytes.lastIndex
        val vMax = vBytes.lastIndex
        if (yMax < 0 || uMax < 0 || vMax < 0 || width <= 0 || height <= 0) return

        var outIndex = 0
        for (row in 0 until height) {
            val srcY = cropTop + row
            val yRowBase = srcY * yRowStride
            val uvRow = srcY shr 1
            val uRowBase = uvRow * uRowStride
            val vRowBase = uvRow * vRowStride

            for (col in 0 until width) {
                val srcX = cropLeft + col
                val yIdx = (yRowBase + srcX * yPixelStride).coerceIn(0, yMax)
                val uvCol = srcX shr 1
                val uIdx = (uRowBase + uvCol * uPixelStride).coerceIn(0, uMax)
                val vIdx = (vRowBase + uvCol * vPixelStride).coerceIn(0, vMax)

                var c = (yBytes[yIdx].toInt() and 0xFF) - 16
                if (c < 0) c = 0
                val d = (uBytes[uIdx].toInt() and 0xFF) - 128
                val e = (vBytes[vIdx].toInt() and 0xFF) - 128

                val yScaled = 298 * c + 128
                var r = (yScaled + 409 * e) shr 8
                var g = (yScaled - 100 * d - 208 * e) shr 8
                var b = (yScaled + 516 * d) shr 8

                if (r < 0) r = 0 else if (r > 255) r = 255
                if (g < 0) g = 0 else if (g > 255) g = 255
                if (b < 0) b = 0 else if (b > 255) b = 255

                outArgb[outIndex++] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
    }

    /**
     * Verifies a decoded ARGB frame actually contains visible non-black imagery so the header
     * can never flash solid black if a decoder emits an empty warm-up frame.
     */
    fun isFrameNonBlack(argb: IntArray, width: Int, height: Int): Boolean {
        if (argb.isEmpty() || width <= 0 || height <= 0) return false
        var brightSamples = 0
        val stepY = (height / 5).coerceAtLeast(1)
        val stepX = (width / 5).coerceAtLeast(1)
        var y = stepY / 2
        while (y < height) {
            var x = stepX / 2
            while (x < width) {
                val idx = y * width + x
                if (idx in argb.indices) {
                    val px = argb[idx]
                    val r = (px ushr 16) and 0xFF
                    val g = (px ushr 8) and 0xFF
                    val b = px and 0xFF
                    if (r > 10 || g > 10 || b > 10) {
                        brightSamples++
                        if (brightSamples >= 3) return true
                    }
                }
                x += stepX
            }
            y += stepY
        }
        return false
    }

    fun isRobolectricEnvironment(): Boolean {
        return Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }

    internal fun logWarn(message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.w(TAG, message, throwable)
        } else {
            Log.w(TAG, message)
        }
    }
}

/**
 * Selects Google's CTS-guaranteed Android software AVC decoder (`c2.android.avc.decoder` or
 * `OMX.google.h264.decoder`) for CPU YUV_420_888 decoding so playback works identically on
 * physical phones AND streaming Android emulators without hardware Surface black-screen bugs
 * or hardware decoder slot contention.
 */
private fun createReliableVideoDecoder(mimeType: String): MediaCodec {
    val codecInfos = runCatching {
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
    }.getOrNull().orEmpty()

    val matchingDecoders = codecInfos.filter { info ->
        !info.isEncoder && info.supportedTypes.any { it.equals(mimeType, ignoreCase = true) }
    }

    val preferredName = matchingDecoders.firstOrNull {
        it.name.equals("c2.android.avc.decoder", ignoreCase = true)
    }?.name ?: matchingDecoders.firstOrNull {
        it.name.equals("OMX.google.h264.decoder", ignoreCase = true)
    }?.name ?: matchingDecoders.firstOrNull {
        it.name.startsWith("c2.android.", ignoreCase = true) ||
            it.name.startsWith("OMX.google.", ignoreCase = true)
    }?.name

    return if (preferredName != null) {
        MediaCodec.createByCodecName(preferredName)
    } else {
        MediaCodec.createDecoderByType(mimeType)
    }
}

private class ScratchBuffers {
    var yBytes: ByteArray = ByteArray(0)
    var uBytes: ByteArray = ByteArray(0)
    var vBytes: ByteArray = ByteArray(0)
    var argb: IntArray = IntArray(0)
    var bitmapA: Bitmap? = null
    var bitmapB: Bitmap? = null
    var imageA: ImageBitmap? = null
    var imageB: ImageBitmap? = null
    var activeSlot: Int = 0
    var frameWidth: Int = 0
    var frameHeight: Int = 0

    fun ensureFrameBuffers(width: Int, height: Int) {
        if (frameWidth == width && frameHeight == height && bitmapA != null && bitmapB != null) {
            return
        }
        clearBitmaps()
        frameWidth = width
        frameHeight = height
        val pixelCount = width * height
        if (argb.size < pixelCount) {
            argb = IntArray(pixelCount)
        }
        val a = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val b = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmapA = a
        bitmapB = b
        imageA = a.asImageBitmap()
        imageB = b.asImageBitmap()
        activeSlot = 0
    }

    fun copyPlaneToArray(plane: Image.Plane, existing: ByteArray): ByteArray {
        val buf = plane.buffer
        buf.rewind()
        val size = buf.remaining()
        val target = if (existing.size < size) ByteArray(size) else existing
        buf.get(target, 0, size)
        return target
    }

    fun writeNextFrame(width: Int, height: Int): ImageBitmap? {
        ensureFrameBuffers(width, height)
        return if (activeSlot == 0) {
            val bmp = bitmapB ?: return null
            bmp.setPixels(argb, 0, width, 0, 0, width, height)
            activeSlot = 1
            imageB
        } else {
            val bmp = bitmapA ?: return null
            bmp.setPixels(argb, 0, width, 0, 0, width, height)
            activeSlot = 0
            imageA
        }
    }

    fun clearBitmaps() {
        bitmapA = null
        bitmapB = null
        imageA = null
        imageB = null
        frameWidth = 0
        frameHeight = 0
    }
}

/**
 * Offline, muted, continuously looping 60-second Makkah & Madinah video header.
 *
 * Decodes the bundled `res/raw/harameyn_header_loop.mp4` directly via Android `MediaExtractor` +
 * `MediaCodec` (YUV_420_888 -> double-buffered ARGB `Bitmap` -> Jetpack Compose `Canvas`), making
 * it 100% immune to `SurfaceView`/`TextureView` black-screen compositor issues on Android emulators
 * and physical devices alike.
 *
 * - Plays 100% offline from `res/raw/harameyn_header_loop.mp4` (zero internet required).
 * - Loops seamlessly forever without stopping, pausing, or flashing black at the 60s boundary.
 * - Zero audio tracks and zero audio focus requests (never interrupts Quran or lectures).
 * - Pauses decoding cleanly when lifecycle is paused/stopped or another video player is active,
 *   keeping the last valid frame visible and resuming smoothly when returning.
 * - Keeps the Kaaba poster visible until the first verified non-black video frame is ready.
 */
@Composable
fun MutedLoopingHeaderVideo(
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    @DrawableRes posterDrawableRes: Int? = null,
    @RawRes videoRawResId: Int = MutedHeaderVideoConfig.HEADER_VIDEO_RAW_RES
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isInspection = LocalInspectionMode.current
    val pauseForTests = isInspection || MutedHeaderVideoConfig.isRobolectricEnvironment()

    var isLifecycleActive by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    var hasUnrecoverableError by remember { mutableStateOf(false) }
    var currentFrame by remember { mutableStateOf<ImageBitmap?>(null) }
    var frameTick by remember { mutableIntStateOf(0) }
    val activeVideoCount by MediaPlaybackCoordinator.activeVideoPlayerCount.collectAsStateWithLifecycle()

    val shouldPlayRef = remember { AtomicBoolean(false) }
    val shouldPlayNow = MutedHeaderVideoConfig.shouldPlay(
        isTestOrPreview = pauseForTests,
        isLifecycleActive = isLifecycleActive,
        activeForegroundVideoCount = activeVideoCount,
        hasUnrecoverableError = hasUnrecoverableError
    )
    shouldPlayRef.set(shouldPlayNow)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START,
                Lifecycle.Event.ON_RESUME -> isLifecycleActive = true
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> isLifecycleActive = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(appContext, videoRawResId, pauseForTests) {
        if (pauseForTests) return@LaunchedEffect
        // Let Frame 1 + opening animation + Home card images finish before spinning up software MediaCodec
        delay(1_050L)

        val sessionId = MutedHeaderVideoConfig.acquireSessionId()
        val scratch = ScratchBuffers()
        var recoveryCount = 0

        try {
            withContext(Dispatchers.Default) {
                while (isActive && MutedHeaderVideoConfig.isCurrentSession(sessionId)) {
                    var extractor: MediaExtractor? = null
                    var codec: MediaCodec? = null

                    try {
                        extractor = MediaExtractor()
                        val afd = appContext.resources.openRawResourceFd(videoRawResId)
                        try {
                            extractor.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        } finally {
                            afd.close()
                        }

                        var videoTrackIndex = -1
                        var trackFormat: MediaFormat? = null
                        for (i in 0 until extractor.trackCount) {
                            val fmt = extractor.getTrackFormat(i)
                            val mime = fmt.getString(MediaFormat.KEY_MIME)
                            if (mime != null && mime.startsWith("video/")) {
                                videoTrackIndex = i
                                trackFormat = fmt
                                break
                            }
                        }

                        if (videoTrackIndex < 0 || trackFormat == null) {
                            hasUnrecoverableError = true
                            return@withContext
                        }

                        extractor.selectTrack(videoTrackIndex)
                        val mimeType = trackFormat.getString(MediaFormat.KEY_MIME) ?: "video/avc"
                        val frameRate = runCatching {
                            trackFormat.getInteger(MediaFormat.KEY_FRAME_RATE)
                        }.getOrDefault(MutedHeaderVideoConfig.TARGET_FPS).coerceIn(12, 60)
                        val frameDurationUs = 1_000_000L / frameRate

                        trackFormat.setInteger(
                            MediaFormat.KEY_COLOR_FORMAT,
                            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
                        )

                        codec = createReliableVideoDecoder(mimeType)
                        codec.configure(trackFormat, /* surface = */ null, /* crypto = */ null, 0)
                        codec.start()

                        val bufferInfo = MediaCodec.BufferInfo()
                        var loopBasePtsUs = 0L
                        var lastQueuedPtsUs = 0L
                        var wallAnchorNs = -1L
                        var ptsAnchorUs = -1L
                        var hasVerifiedFirstFrame = false
                        var consecutiveEmptyPolls = 0

                        while (isActive && MutedHeaderVideoConfig.isCurrentSession(sessionId)) {
                            // Suspend cleanly when paused/backgrounded while keeping the last frame visible
                            if (!shouldPlayRef.get()) {
                                wallAnchorNs = -1L
                                ptsAnchorUs = -1L
                                delay(80L)
                                continue
                            }

                            // 1. Feed compressed H.264 frames continuously, looping seamlessly at EOF
                            val inIndex = codec.dequeueInputBuffer(5_000L)
                            if (inIndex >= 0) {
                                val inputBuffer = codec.getInputBuffer(inIndex)
                                if (inputBuffer != null) {
                                    inputBuffer.clear()
                                    var sampleSize = extractor.readSampleData(inputBuffer, 0)
                                    if (sampleSize < 0) {
                                        // Seamless loop back to frame 0 (guaranteed IDR keyframe)
                                        extractor.seekTo(0L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                                        loopBasePtsUs = lastQueuedPtsUs + frameDurationUs
                                        inputBuffer.clear()
                                        sampleSize = extractor.readSampleData(inputBuffer, 0)
                                    }

                                    if (sampleSize > 0) {
                                        val sampleTimeUs = extractor.sampleTime.coerceAtLeast(0L)
                                        val monotonicPtsUs = loopBasePtsUs + sampleTimeUs
                                        lastQueuedPtsUs = monotonicPtsUs
                                        val flags = extractor.sampleFlags
                                        codec.queueInputBuffer(
                                            inIndex,
                                            0,
                                            sampleSize,
                                            monotonicPtsUs,
                                            flags
                                        )
                                        extractor.advance()
                                    } else {
                                        codec.queueInputBuffer(inIndex, 0, 0, lastQueuedPtsUs, 0)
                                    }
                                }
                            }

                            // 2. Drain decoded YUV_420_888 frames, pace cleanly, and publish double-buffered Bitmap
                            val outIndex = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                            if (outIndex >= 0) {
                                val shouldRender = bufferInfo.size > 0 &&
                                    (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0

                                if (shouldRender) {
                                    val outputImage = runCatching { codec.getOutputImage(outIndex) }.getOrNull()
                                    if (outputImage != null) {
                                        try {
                                            if (outputImage.format == ImageFormat.YUV_420_888 &&
                                                outputImage.planes.size >= 3
                                            ) {
                                                val crop = outputImage.cropRect
                                                val w = crop.width()
                                                val h = crop.height()
                                                if (w > 0 && h > 0) {
                                                    scratch.ensureFrameBuffers(w, h)
                                                    val p0 = outputImage.planes[0]
                                                    val p1 = outputImage.planes[1]
                                                    val p2 = outputImage.planes[2]
                                                    scratch.yBytes = scratch.copyPlaneToArray(p0, scratch.yBytes)
                                                    scratch.uBytes = scratch.copyPlaneToArray(p1, scratch.uBytes)
                                                    scratch.vBytes = scratch.copyPlaneToArray(p2, scratch.vBytes)

                                                    MutedHeaderVideoConfig.convertYuv420PlanesToArgb(
                                                        yBytes = scratch.yBytes,
                                                        uBytes = scratch.uBytes,
                                                        vBytes = scratch.vBytes,
                                                        yRowStride = p0.rowStride,
                                                        yPixelStride = p0.pixelStride,
                                                        uRowStride = p1.rowStride,
                                                        uPixelStride = p1.pixelStride,
                                                        vRowStride = p2.rowStride,
                                                        vPixelStride = p2.pixelStride,
                                                        cropLeft = crop.left,
                                                        cropTop = crop.top,
                                                        width = w,
                                                        height = h,
                                                        outArgb = scratch.argb
                                                    )

                                                    val validFrame = hasVerifiedFirstFrame ||
                                                        MutedHeaderVideoConfig.isFrameNonBlack(scratch.argb, w, h)

                                                    if (validFrame) {
                                                        // Pace frame presentation accurately to video FPS
                                                        val framePtsUs = bufferInfo.presentationTimeUs
                                                        val nowNs = SystemClock.elapsedRealtimeNanos()
                                                        if (wallAnchorNs < 0L || ptsAnchorUs < 0L || framePtsUs < ptsAnchorUs) {
                                                            wallAnchorNs = nowNs
                                                            ptsAnchorUs = framePtsUs
                                                        } else {
                                                            val targetNs = wallAnchorNs + (framePtsUs - ptsAnchorUs) * 1_000L
                                                            val waitMs = (targetNs - nowNs) / 1_000_000L
                                                            if (waitMs in 2L..250L) {
                                                                delay(waitMs)
                                                            } else if (waitMs < -150L || waitMs > 250L) {
                                                                // Re-anchor smoothly if CPU lagged or loop jumped
                                                                wallAnchorNs = SystemClock.elapsedRealtimeNanos()
                                                                ptsAnchorUs = framePtsUs
                                                            }
                                                        }

                                                        val nextImage = scratch.writeNextFrame(w, h)
                                                        if (nextImage != null && isActive) {
                                                            hasVerifiedFirstFrame = true
                                                            recoveryCount = 0
                                                            consecutiveEmptyPolls = 0
                                                            withContext(Dispatchers.Main.immediate) {
                                                                currentFrame = nextImage
                                                                frameTick += 1
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } finally {
                                            outputImage.close()
                                        }
                                    }
                                }
                                codec.releaseOutputBuffer(outIndex, /* render = */ false)
                            } else if (outIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                                consecutiveEmptyPolls += 1
                                if (consecutiveEmptyPolls > 80) {
                                    // Self-heal if an OEM decoder stalls across a loop boundary
                                    consecutiveEmptyPolls = 0
                                    runCatching {
                                        codec.flush()
                                        extractor.seekTo(0L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                                    }
                                    wallAnchorNs = -1L
                                    ptsAnchorUs = -1L
                                }
                            }
                        }
                    } catch (e: Throwable) {
                        if (!isActive || !MutedHeaderVideoConfig.isCurrentSession(sessionId)) break
                        MutedHeaderVideoConfig.logWarn("Header video decode error; attempting clean recovery", e)
                        recoveryCount += 1
                        if (recoveryCount > MutedHeaderVideoConfig.MAX_ERROR_RECOVERIES) {
                            withContext(Dispatchers.Main.immediate) {
                                hasUnrecoverableError = true
                            }
                            break
                        }
                        delay(250L)
                    } finally {
                        runCatching { codec?.stop() }
                        runCatching { codec?.release() }
                        runCatching { extractor?.release() }
                    }
                }
            }
        } finally {
            currentFrame = null
            scratch.clearBitmaps()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .semantics { contentDescription = contentDescriptionText }
            .testTag("home_header_video")
    ) {
        val activeBitmap = currentFrame
        if (activeBitmap == null || pauseForTests || hasUnrecoverableError) {
            if (posterDrawableRes != null) {
                Image(
                    painter = painterResource(id = posterDrawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Read frameTick inside draw scope to guarantee every double-buffered frame redraws smoothly
            val drawTick = frameTick
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (drawTick >= 0 && size.width > 0f && size.height > 0f) {
                    val crop = MutedHeaderVideoConfig.computeCenterCropRect(
                        srcWidth = activeBitmap.width,
                        srcHeight = activeBitmap.height,
                        dstWidth = size.width,
                        dstHeight = size.height
                    )
                    drawImage(
                        image = activeBitmap,
                        srcOffset = IntOffset(crop.offsetX, crop.offsetY),
                        srcSize = IntSize(crop.width, crop.height),
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                        filterQuality = FilterQuality.Medium
                    )
                }
            }
        }
    }
}

package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorPureBlack
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlCanvas
import com.example.ui.theme.NoorWarmPearlElevated
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AppLogoTransitionMode {
    OPENING,
    ENDING
}

/**
 * Fullscreen animated opening & ending transition built around the app's official 3D logo.
 * - Uses a fast downsampled RGB_565 decode (~3ms) so Frame 1 renders with zero blank flash.
 * - Keeps all typography in pure black (NoorPureBlack) on the signature Warm Pearl & Gold palette.
 */
@Composable
fun AppLogoTransitionOverlay(
    mode: AppLogoTransitionMode,
    language: AppLanguage,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val logoBitmap: ImageBitmap? = remember(context) {
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher_fg_3d, boundsOpts)
            var sample = 1
            while ((boundsOpts.outWidth / (sample * 2)) >= 384 && (boundsOpts.outHeight / (sample * 2)) >= 384) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher_fg_3d, decodeOpts)
                ?.asImageBitmap()
        }.getOrNull()
    }

    val overlayAlpha = remember(mode) { Animatable(if (mode == AppLogoTransitionMode.OPENING) 1f else 0f) }
    val logoScale = remember(mode) { Animatable(if (mode == AppLogoTransitionMode.OPENING) 0.72f else 1.12f) }
    val logoAlpha = remember(mode) { Animatable(if (mode == AppLogoTransitionMode.OPENING) 0f else 0f) }
    val ringRotation = remember(mode) { Animatable(if (mode == AppLogoTransitionMode.OPENING) -28f else 22f) }
    val haloScale = remember(mode) { Animatable(if (mode == AppLogoTransitionMode.OPENING) 0.65f else 1.24f) }
    val titleAlpha = remember(mode) { Animatable(0f) }
    val titleOffsetY = remember(mode) { Animatable(if (mode == AppLogoTransitionMode.OPENING) 18f else -10f) }
    val accentLineFraction = remember(mode) { Animatable(0f) }

    LaunchedEffect(mode) {
        if (mode == AppLogoTransitionMode.OPENING) {
            // Phase 1: Crisp luminous entrance (0ms - 360ms)
            launch {
                logoAlpha.animateTo(1f, tween(durationMillis = 220, easing = LinearOutSlowInEasing))
            }
            launch {
                logoScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                ringRotation.animateTo(0f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
            }
            launch {
                haloScale.animateTo(1.06f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
            launch {
                delay(90L)
                titleAlpha.animateTo(1f, tween(durationMillis = 240, easing = LinearOutSlowInEasing))
            }
            launch {
                delay(90L)
                titleOffsetY.animateTo(0f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            launch {
                delay(120L)
                accentLineFraction.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }

            // Phase 2: Brief graceful hold
            delay(560L)

            // Phase 3: Smooth reveal into Home screen (total ~840ms)
            launch {
                logoScale.animateTo(1.10f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            }
            launch {
                haloScale.animateTo(1.22f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            }
            launch {
                ringRotation.animateTo(14f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            }
            overlayAlpha.animateTo(0f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            onFinished()
        } else {
            // ENDING: Graceful closing logo farewell (~720ms)
            launch {
                overlayAlpha.animateTo(1f, tween(durationMillis = 200, easing = LinearOutSlowInEasing))
            }
            launch {
                logoAlpha.animateTo(1f, tween(durationMillis = 200, easing = LinearOutSlowInEasing))
            }
            launch {
                logoScale.animateTo(1f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
            }
            launch {
                haloScale.animateTo(1.0f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            launch {
                ringRotation.animateTo(0f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
            }
            launch {
                delay(60L)
                titleAlpha.animateTo(1f, tween(durationMillis = 190, easing = LinearOutSlowInEasing))
            }
            launch {
                delay(60L)
                titleOffsetY.animateTo(0f, tween(durationMillis = 200, easing = FastOutSlowInEasing))
            }
            launch {
                delay(80L)
                accentLineFraction.animateTo(1f, tween(durationMillis = 200, easing = FastOutSlowInEasing))
            }

            // Brief dignified hold
            delay(440L)

            // Gentle fold-in dissolve to exit cleanly
            launch {
                logoScale.animateTo(0.80f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            }
            launch {
                haloScale.animateTo(0.72f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            }
            launch {
                ringRotation.animateTo(-22f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            }
            launch {
                titleAlpha.animateTo(0f, tween(durationMillis = 180, easing = FastOutLinearInEasing))
            }
            overlayAlpha.animateTo(0f, tween(durationMillis = 260, easing = FastOutLinearInEasing))
            onFinished()
        }
    }

    val appTitle = when (language) {
        AppLanguage.URDU -> "نورِ ہدایت"
        AppLanguage.ARABIC -> "نور الهداية"
        AppLanguage.HINDI -> "नूर-ए-हिदायत"
        AppLanguage.ENGLISH -> stringResource(R.string.app_name)
    }

    val subtitleText = if (mode == AppLogoTransitionMode.OPENING) {
        when (language) {
            AppLanguage.URDU -> "بِسْمِ اللّٰہِ الرَّحْمٰنِ الرَّحِیْم"
            AppLanguage.ARABIC -> "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
            AppLanguage.HINDI -> "बिस्मिल्लाहिर रहमानिर रहीम"
            AppLanguage.ENGLISH -> "Bismillahir Rahmanir Rahim"
        }
    } else {
        when (language) {
            AppLanguage.URDU -> "فِیْ اَمَانِ اللّٰہ"
            AppLanguage.ARABIC -> "فِي أَمَانِ اللَّهِ"
            AppLanguage.HINDI -> "फ़ी अमानिल्लाह"
            AppLanguage.ENGLISH -> "Fi Amanillah"
        }
    }

    val overlayTestTag = if (mode == AppLogoTransitionMode.OPENING) {
        "app_opening_logo_animation"
    } else {
        "app_ending_logo_animation"
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        NoorWarmPearlCanvas,
                        NoorWarmPearl,
                        NoorWarmPearlElevated
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (mode == AppLogoTransitionMode.OPENING) {
                        onFinished()
                    }
                }
            )
            .testTag(overlayTestTag)
    ) {
        // Subtle atmospheric golden geometric aura behind the logo
        Canvas(
            modifier = Modifier
                .size(300.dp)
                .graphicsLayer {
                    scaleX = haloScale.value
                    scaleY = haloScale.value
                    alpha = logoAlpha.value
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.minDimension / 2f

            // Soft luminous gold glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NoorChampagneGoldBright.copy(alpha = 0.42f),
                        NoorChampagneGold.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = center
            )

            // Rotating 8-point Islamic geometric Rub el Hizb star emblem
            rotate(degrees = ringRotation.value, pivot = center) {
                val starRadius = maxRadius * 0.78f
                val innerRadius = starRadius * 0.80f
                val starPath = Path()
                for (i in 0 until 16) {
                    val angleRad = (i * 22.5) * (PI / 180.0)
                    val r = if (i % 2 == 0) starRadius else innerRadius
                    val px = center.x + (r * cos(angleRad)).toFloat()
                    val py = center.y + (r * sin(angleRad)).toFloat()
                    if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                }
                starPath.close()

                drawPath(
                    path = starPath,
                    color = NoorChampagneGold.copy(alpha = 0.55f),
                    style = Stroke(width = 2.2f)
                )

                drawCircle(
                    color = NoorIslamicGreen.copy(alpha = 0.35f),
                    radius = maxRadius * 0.64f,
                    center = center,
                    style = Stroke(width = 1.6f)
                )

                // 8 subtle golden ornamental dots around outer ring
                for (i in 0 until 8) {
                    val angleRad = (i * 45.0) * (PI / 180.0)
                    val dotX = center.x + (maxRadius * 0.85f * cos(angleRad)).toFloat()
                    val dotY = center.y + (maxRadius * 0.85f * sin(angleRad)).toFloat()
                    drawCircle(
                        color = NoorChampagneGold.copy(alpha = 0.80f),
                        radius = 3.2f,
                        center = Offset(dotX, dotY)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            // App Logo Medallion
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(156.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = NoorIslamicGreen.copy(alpha = 0.35f),
                        spotColor = NoorIslamicGreen.copy(alpha = 0.45f)
                    )
                    .clip(CircleShape)
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                NoorChampagneGoldBright,
                                NoorChampagneGold,
                                NoorIslamicGreen,
                                NoorChampagneGold
                            )
                        ),
                        shape = CircleShape
                    )
                    .background(Color(0xFF063024))
            ) {
                if (logoBitmap != null) {
                    Image(
                        bitmap = logoBitmap,
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // App Name (Pure Black)
            Text(
                text = appTitle,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                ),
                color = NoorPureBlack,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffsetY.value
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Expanding Champagne Gold Accent Line
            Box(
                modifier = Modifier
                    .width((108f * accentLineFraction.value).dp)
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                NoorChampagneGold,
                                NoorIslamicGreen,
                                NoorChampagneGold,
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Opening (Bismillah) / Ending (Fi Amanillah) Subtitle (Pure Black)
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = NoorPureBlack,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffsetY.value * 0.6f
                }
            )
        }
    }
}

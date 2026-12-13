package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import android.graphics.Bitmap
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorMidnightBlue
import com.example.ui.theme.NoorRoyalTeal
import com.example.ui.theme.NoorSilverGray
import com.example.ui.theme.NoorTextOnDark
import com.example.ui.theme.NoorWarmPearl

val Feature3DEmeraldBase = NoorWarmPearl
val Feature3DCardSurface = NoorWarmPearl
val Feature3DGoldBorder = NoorChampagneGold
val Feature3DGoldAccent = Color.Black

/**
 * Full-bleed Warm Pearl & Champagne Gold 3D artwork card with RTL-aware Warm Pearl scrim
 * for razor-sharp pure Black typography across all feature screens.
 */
@Composable
fun Feature3DScrimCard(
    @DrawableRes artworkRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    borderAlpha: Float = 0.75f,
    elevation: Dp = 3.dp,
    scrimStartAlpha: Float = 0.94f,
    scrimMidAlpha: Float = 0.84f,
    scrimEndAlpha: Float = 0.35f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scrimColors = if (isRtl) {
        listOf(
            NoorWarmPearl.copy(alpha = scrimEndAlpha),
            NoorWarmPearl.copy(alpha = scrimMidAlpha),
            NoorWarmPearl.copy(alpha = scrimStartAlpha)
        )
    } else {
        listOf(
            NoorWarmPearl.copy(alpha = scrimStartAlpha),
            NoorWarmPearl.copy(alpha = scrimMidAlpha),
            NoorWarmPearl.copy(alpha = scrimEndAlpha)
        )
    }

    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = NoorWarmPearl,
            contentColor = Color.Black
        ),
        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = borderAlpha)),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        modifier = cardModifier
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            val ctx = LocalContext.current
            val cardImgRequest = remember(artworkRes, ctx) {
                ImageRequest.Builder(ctx)
                    .data(artworkRes)
                    .size(640, 320)
                    .precision(Precision.INEXACT)
                    .bitmapConfig(Bitmap.Config.RGB_565)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = cardImgRequest,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { scaleX = if (isRtl) -1f else 1f }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.horizontalGradient(colors = scrimColors))
            )
            content()
        }
    }
}

/**
 * Compact 3D visual header banner strip in Warm Pearl & Champagne Gold with pure Black text.
 */
@Composable
fun Feature3DBannerStrip(
    @DrawableRes artworkRes: Int,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    contentDescription: String? = null,
    height: Dp = 64.dp,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scrimColors = if (isRtl) {
        listOf(
            NoorWarmPearl.copy(alpha = 0.35f),
            NoorWarmPearl.copy(alpha = 0.86f),
            NoorWarmPearl.copy(alpha = 0.96f)
        )
    } else {
        listOf(
            NoorWarmPearl.copy(alpha = 0.96f),
            NoorWarmPearl.copy(alpha = 0.86f),
            NoorWarmPearl.copy(alpha = 0.35f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(NoorWarmPearl)
    ) {
        val ctx = LocalContext.current
        val bannerImgRequest = remember(artworkRes, ctx) {
            ImageRequest.Builder(ctx)
                .data(artworkRes)
                .size(640, 220)
                .precision(Precision.INEXACT)
                .bitmapConfig(Bitmap.Config.RGB_565)
                .crossfade(false)
                .build()
        }
        AsyncImage(
            model = bannerImgRequest,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { scaleX = if (isRtl) -1f else 1f }
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.horizontalGradient(colors = scrimColors))
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = NoorChampagneGoldBright,
                        border = BorderStroke(0.8.dp, Feature3DGoldBorder)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

/**
 * Compact rounded-square 3D thumbnail with Champagne Gold hairline border.
 */
@Composable
fun Feature3DThumbnail(
    @DrawableRes artworkRes: Int,
    contentDescription: String?,
    size: Dp = 46.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Feature3DEmeraldBase)
            .border(1.dp, Feature3DGoldBorder.copy(alpha = 0.60f), shape)
    ) {
        val ctx = LocalContext.current
        val thumbRequest = remember(artworkRes, ctx) {
            ImageRequest.Builder(ctx)
                .data(artworkRes)
                .size(160, 160)
                .precision(Precision.INEXACT)
                .bitmapConfig(Bitmap.Config.RGB_565)
                .crossfade(false)
                .build()
        }
        AsyncImage(
            model = thumbRequest,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

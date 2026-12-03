package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.theme.QuranNaskhFontFamily

private val HeroEmeraldDeep = Color(0xFF051C14)
private val HeroEmeraldMid = Color(0xFF0A2E22)
private val HeroGoldAccent = Color(0xFFE5C158)
private val HeroGoldBorder = Color(0xFFD4AF37)

/**
 * Responsive digital-library 3D hero header used at the top of every lesson & chapter reading screen.
 *
 * - Compact screens (< 600.dp): Displays the 3D illustration bright, crisp, and unobstructed in the
 *   upper frame (no heavy scrim hiding the picture), followed immediately by a clean emerald-and-gold
 *   editorial title band below.
 * - Larger screens (>= 600.dp): Balanced side-by-side editorial layout with the unobstructed 3D
 *   illustration on one side and the title + introduction on the other.
 */
@Composable
fun LessonArtworkHero(
    @DrawableRes artworkRes: Int,
    title: String,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    secondaryBadgeText: String? = null,
    subtitle: String? = null,
    arabicTitle: String? = null,
    textScale: Float = 1.0f,
    testTag: String = "lesson_artwork_hero",
    footerContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val isUrdu = language == AppLanguage.URDU
    val safeScale = textScale.coerceIn(0.85f, 1.35f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        val isExpanded = maxWidth >= 600.dp

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = HeroEmeraldDeep),
            border = BorderStroke(1.dp, HeroGoldBorder.copy(alpha = 0.58f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 216.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.12f)
                            .height(228.dp)
                    ) {
                        Image(
                            painter = painterResource(id = artworkRes),
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        HeroFloatingBadges(
                            badgeText = badgeText,
                            secondaryBadgeText = secondaryBadgeText,
                            isUrdu = isUrdu,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(HeroEmeraldMid, HeroEmeraldDeep)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        HeroHeaderTextContent(
                            badgeText = null,
                            secondaryBadgeText = null,
                            arabicTitle = arabicTitle,
                            title = title,
                            subtitle = subtitle,
                            isUrdu = isUrdu,
                            textScale = safeScale,
                            maxSubtitleLines = 3
                        )
                        if (footerContent != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            footerContent()
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Upper frame: Crisp, bright, unobstructed 3D illustration
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                    ) {
                        Image(
                            painter = painterResource(id = artworkRes),
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle bottom seam fade (only bottom 20% so artwork stays 100% clear)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            HeroEmeraldMid.copy(alpha = 0.68f)
                                        )
                                    )
                                )
                        )
                        HeroFloatingBadges(
                            badgeText = badgeText,
                            secondaryBadgeText = secondaryBadgeText,
                            isUrdu = isUrdu,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        )
                    }

                    // Lower band: Clean editorial title + subtitle + footer strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(HeroEmeraldMid, HeroEmeraldDeep)
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        HeroHeaderTextContent(
                            badgeText = null,
                            secondaryBadgeText = null,
                            arabicTitle = arabicTitle,
                            title = title,
                            subtitle = subtitle,
                            isUrdu = isUrdu,
                            textScale = safeScale,
                            maxSubtitleLines = 3
                        )
                        if (footerContent != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            footerContent()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroFloatingBadges(
    badgeText: String?,
    secondaryBadgeText: String?,
    isUrdu: Boolean,
    modifier: Modifier = Modifier
) {
    if (badgeText.isNullOrBlank() && secondaryBadgeText.isNullOrBlank()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = HeroEmeraldDeep.copy(alpha = 0.82f),
                border = BorderStroke(0.8.dp, HeroGoldBorder.copy(alpha = 0.82f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (isUrdu) 0.sp else 0.35.sp
                    ),
                    color = HeroGoldAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
        if (!secondaryBadgeText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = HeroEmeraldDeep.copy(alpha = 0.72f),
                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.35f))
            ) {
                Text(
                    text = secondaryBadgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.95f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroHeaderTextContent(
    badgeText: String?,
    secondaryBadgeText: String?,
    arabicTitle: String?,
    title: String,
    subtitle: String?,
    isUrdu: Boolean,
    textScale: Float,
    maxSubtitleLines: Int
) {
    if (!badgeText.isNullOrBlank() || !secondaryBadgeText.isNullOrBlank()) {
        HeroFloatingBadges(badgeText = badgeText, secondaryBadgeText = secondaryBadgeText, isUrdu = isUrdu)
        Spacer(modifier = Modifier.height(8.dp))
    }

    if (!arabicTitle.isNullOrBlank()) {
        Text(
            text = arabicTitle,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = QuranNaskhFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = (18f * textScale).sp,
                lineHeight = (28f * textScale).sp,
                textDirection = TextDirection.Rtl
            ),
            color = HeroGoldAccent,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
    }

    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = (if (isUrdu) 20f else 19f * textScale).sp,
            lineHeight = (if (isUrdu) 34f else 26f * textScale).sp
        ),
        color = Color.White,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )

    if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = (13f * textScale.coerceAtMost(1.15f)).sp,
                lineHeight = (if (isUrdu) 24f else 19f).sp
            ),
            color = Color.White.copy(alpha = 0.88f),
            maxLines = maxSubtitleLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Full-screen subtle 3D visual atmosphere behind inner lesson and book reading screens.
 * Keeps the lesson's 3D illustration gently visible while scrolling through chapters
 * without reducing body text legibility.
 */
@Composable
fun LessonReaderBackdrop(
    @DrawableRes artworkRes: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val isDark = bgColor.luminance() < 0.5f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (isDark) 0.16f else 0.12f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            bgColor.copy(alpha = if (isDark) 0.68f else 0.72f),
                            bgColor.copy(alpha = if (isDark) 0.82f else 0.86f),
                            bgColor.copy(alpha = if (isDark) 0.74f else 0.78f)
                        )
                    )
                )
        )
        content()
    }
}

/**
 * Unobstructed inline 3D chapter illustration banner for inner chapters & expandable topics.
 */
@Composable
fun LessonInlineChapterIllustration(
    @DrawableRes artworkRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    height: Dp = 148.dp,
    cornerRadius: Dp = 14.dp
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = HeroEmeraldDeep,
        border = BorderStroke(1.dp, HeroGoldBorder.copy(alpha = 0.52f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = artworkRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = HeroEmeraldDeep.copy(alpha = 0.80f),
                    border = BorderStroke(0.7.dp, HeroGoldBorder.copy(alpha = 0.78f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = HeroGoldAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

/**
 * Clean compact 3D thumbnail for lesson and topic list rows (lightweight, scannable, non-bulky).
 */
@Composable
fun LessonArtworkThumbnail(
    @DrawableRes artworkRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    width: Dp = 68.dp,
    height: Dp = 52.dp,
    cornerRadius: Dp = 12.dp
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = HeroEmeraldDeep,
        border = BorderStroke(0.9.dp, HeroGoldBorder.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = modifier.size(width = width, height = height)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius))
        )
    }
}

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
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorMidnightBlue
import com.example.ui.theme.NoorMidnightBlueDeep
import com.example.ui.theme.NoorRoyalTeal
import com.example.ui.theme.NoorSilverGray
import com.example.ui.theme.NoorSlateBlue
import com.example.ui.theme.NoorTextOnDark
import com.example.ui.theme.QuranNaskhFontFamily

/**
 * Luxury Royal Teal & Champagne Gold 3D artwork hero card used at the top of every
 * lesson, module, and chapter reading screen.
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
            colors = CardDefaults.cardColors(
                containerColor = NoorRoyalTeal,
                contentColor = NoorTextOnDark
            ),
            border = BorderStroke(1.dp, NoorChampagneGold.copy(alpha = 0.55f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 216.dp)
                        .padding(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.12f)
                            .height(216.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NoorMidnightBlueDeep)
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
                                .padding(10.dp)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .background(NoorRoyalTeal)
                            .padding(horizontal = 18.dp, vertical = 12.dp)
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
                    // Upper 3D gallery frame: crisp, unobstructed artwork in Midnight Blue bezel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(162.dp)
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NoorMidnightBlueDeep)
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
                                .padding(8.dp)
                        )
                    }

                    // Lower Royal Teal editorial strip with Warm Ivory & Champagne Gold typography
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NoorRoyalTeal)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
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
                color = NoorIslamicGreen.copy(alpha = 0.94f),
                border = BorderStroke(0.9.dp, NoorChampagneGold.copy(alpha = 0.78f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (isUrdu) 0.sp else 0.35.sp
                    ),
                    color = NoorTextOnDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
        if (!secondaryBadgeText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NoorSlateBlue.copy(alpha = 0.94f),
                border = BorderStroke(0.8.dp, NoorChampagneGold.copy(alpha = 0.55f))
            ) {
                Text(
                    text = secondaryBadgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NoorChampagneGoldBright,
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
                fontWeight = FontWeight.Bold,
                fontSize = (18f * textScale).sp,
                lineHeight = (28f * textScale).sp,
                textDirection = TextDirection.Rtl
            ),
            color = NoorChampagneGoldBright,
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
        color = NoorTextOnDark,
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
            color = NoorSilverGray,
            maxLines = maxSubtitleLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Serene Midnight Blue atmospheric reading backdrop for inner lesson and book screens.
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
            alpha = if (isDark) 0.12f else 0.05f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            bgColor.copy(alpha = if (isDark) 0.78f else 0.90f),
                            bgColor.copy(alpha = if (isDark) 0.90f else 0.95f),
                            bgColor.copy(alpha = if (isDark) 0.86f else 0.92f)
                        )
                    )
                )
        )
        content()
    }
}

/**
 * Framed Royal Teal & Champagne Gold inline 3D chapter illustration banner.
 */
@Composable
fun LessonInlineChapterIllustration(
    @DrawableRes artworkRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    height: Dp = 154.dp,
    cornerRadius: Dp = 16.dp
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = NoorRoyalTeal,
        border = BorderStroke(1.dp, NoorChampagneGold.copy(alpha = 0.52f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .clip(RoundedCornerShape((cornerRadius - 4.dp).coerceAtLeast(8.dp)))
                .background(NoorMidnightBlueDeep)
        ) {
            Image(
                painter = painterResource(id = artworkRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NoorIslamicGreen.copy(alpha = 0.94f),
                    border = BorderStroke(0.8.dp, NoorChampagneGold.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NoorTextOnDark,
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
 * Clean framed 3D thumbnail with Royal Teal mat and Champagne Gold border for topic list rows.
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
        color = NoorRoyalTeal,
        border = BorderStroke(1.dp, NoorChampagneGold.copy(alpha = 0.58f)),
        shadowElevation = 2.dp,
        modifier = modifier.size(width = width, height = height)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .clip(RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(6.dp)))
        )
    }
}

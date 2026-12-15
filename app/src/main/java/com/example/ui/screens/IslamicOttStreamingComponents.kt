package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.lectures.LectureLanguageGroup
import com.example.data.podcast.PodcastLanguage
import com.example.data.repository.LectureCategory
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorMidnightBlue
import com.example.ui.theme.NoorMidnightBlueDeep
import com.example.ui.theme.NoorRoyalTeal
import com.example.ui.theme.NoorSilverGray
import com.example.ui.theme.NoorSlateBlue
import com.example.ui.theme.NoorTextOnDark
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlCanvas
import com.example.ui.theme.NoorWarmPearlElevated
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.absoluteValue

/**
 * Shared OTT Streaming Design System for Noor-e-Hidayat's
 * Islamic Lectures and Islamic Podcasts sections with pure Black typography on Warm Pearl surfaces.
 */
internal object OttPalette {
    val CanvasBg = NoorWarmPearlCanvas
    val AmbientGlowTop = NoorWarmPearl
    val AmbientWarmGlow = NoorWarmPearlElevated
    val SheetBg = NoorWarmPearlCanvas
    val CardSurface = NoorWarmPearl
    val CardSurfaceElevated = NoorWarmPearlElevated
    val CardBorder = NoorChampagneGold.copy(alpha = 0.65f)
    val CardBorderAccent = NoorChampagneGold
    val PillActiveBg = NoorChampagneGold
    val PillActiveFg = Color.Black
    val PillInactiveBg = NoorWarmPearlElevated
    val PillInactiveFg = Color.Black
    val AccentEmerald = Color.Black
    val AccentEmeraldDark = NoorChampagneGold
    val AccentGold = Color.Black
    val AccentAmber = Color.Black
    val TextPrimary = Color.Black
    val TextSecondary = Color.Black
    val TextMuted = Color.Black
    val ScrimDark = NoorWarmPearl.copy(alpha = 0.92f)
    val ScrimMid = NoorWarmPearl.copy(alpha = 0.78f)
}

/**
 * Caches real YouTube video thumbnails (`https://i.ytimg.com/vi/{id}/hqdefault.jpg`)
 * discovered from verified RSS fetches, keyed by channel ID or scholar key,
 * so scholar and RSS channel poster cards automatically display authentic imagery.
 */
internal object OttThumbnailMemoryCache {
    private val channelThumbnails = ConcurrentHashMap<String, String>()

    fun record(key: String?, thumbnailUrl: String?) {
        if (key.isNullOrBlank() || thumbnailUrl.isNullOrBlank()) return
        if (!thumbnailUrl.startsWith("https://")) return
        channelThumbnails.putIfAbsent(key.lowercase(), thumbnailUrl)
    }

    fun get(vararg keys: String?): String? {
        for (k in keys) {
            if (!k.isNullOrBlank()) {
                channelThumbnails[k.lowercase()]?.let { return it }
            }
        }
        return null
    }
}

/**
 * Resolves rich pre-bundled 3:4 Islamic cinema poster backdrops for series, scholars, and channels
 * so no card ever appears as a blank black box even before network feeds load.
 */
internal object OttPosterArt {
    private val ALL_POSTERS = listOf(
        R.drawable.img_ott_stories_prophets,
        R.drawable.img_ott_seerah_madinah,
        R.drawable.img_ott_islamic_history,
        R.drawable.img_ott_ulma_minbar,
        R.drawable.img_ott_podcast_studio,
        R.drawable.img_makkah_madinah_hero,
        R.drawable.img_kaaba_header
    )

    @DrawableRes
    fun forCategory(category: LectureCategory): Int = when (category) {
        LectureCategory.STORIES_OF_PROPHETS -> R.drawable.img_ott_stories_prophets
        LectureCategory.SAHABA_STORIES -> R.drawable.img_ott_seerah_madinah
        LectureCategory.ISLAMIC_BATTLES -> R.drawable.img_ott_islamic_history
        LectureCategory.ISLAMIC_CALIPHATES -> R.drawable.img_ott_islamic_history
        LectureCategory.ISLAMIC_HISTORY -> R.drawable.img_ott_islamic_history
        LectureCategory.SEERAH -> R.drawable.img_ott_seerah_madinah
        LectureCategory.QURAN_TAFSEER -> R.drawable.img_ott_ulma_minbar
        LectureCategory.QURAN_EXPLANATION -> R.drawable.img_kaaba_header
        LectureCategory.HADITH -> R.drawable.img_ott_ulma_minbar
        LectureCategory.POPULAR_SCHOLARS -> R.drawable.img_ott_ulma_minbar
        LectureCategory.LATEST_LECTURES -> R.drawable.img_ott_podcast_studio
        LectureCategory.SALAH_WORSHIP -> R.drawable.img_kaaba_header
        LectureCategory.ISLAMIC_MANNERS -> R.drawable.img_makkah_madinah_hero
        LectureCategory.FAMILY_SOCIETY -> R.drawable.img_ott_podcast_studio
        LectureCategory.NEW_MUSLIM_EDUCATION -> R.drawable.img_ott_stories_prophets
        LectureCategory.ISLAMIC_QA -> R.drawable.img_ott_podcast_studio
    }

    @DrawableRes
    fun forPodcastLanguage(language: PodcastLanguage): Int = when (language) {
        PodcastLanguage.URDU -> R.drawable.img_ott_ulma_minbar
        PodcastLanguage.ENGLISH -> R.drawable.img_ott_podcast_studio
        PodcastLanguage.ARABIC -> R.drawable.img_ott_seerah_madinah
    }

    @DrawableRes
    fun forKey(seedKey: String): Int {
        val lower = seedKey.lowercase()
        return when {
            lower.contains("history") || lower.contains("tareekh") || lower.contains("caliph") ||
                lower.contains("andalus") || lower.contains("turbani") || lower.contains("muqaddimah") ->
                R.drawable.img_ott_islamic_history
            lower.contains("seerah") || lower.contains("madinah") || lower.contains("sahaba") ||
                lower.contains("sunnah") ->
                R.drawable.img_ott_seerah_madinah
            lower.contains("prophet") || lower.contains("qasas") || lower.contains("story") ||
                lower.contains("waqia") ->
                R.drawable.img_ott_stories_prophets
            lower.contains("podcast") || lower.contains("youth") || lower.contains("club") ||
                lower.contains("lantern") || lower.contains("onepath") ->
                R.drawable.img_ott_podcast_studio
            else -> {
                val idx = (seedKey.hashCode().absoluteValue) % ALL_POSTERS.size
                ALL_POSTERS[idx]
            }
        }
    }

    fun initialsForName(name: String): String {
        val clean = name
            .replace(Regex("^(Dr\\.?|Shaykh|Sheikh|Mufti|Maulana|Molana|Pir|Peer|Qari|Ustadh|Imam|Allama|Engineer)\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
        val parts = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "NH"
        }
    }

    fun accentForSeed(seed: String): Color {
        val accents = listOf(
            Color(0xFF1ED082),
            Color(0xFFE9C46A),
            Color(0xFF56CFE1),
            Color(0xFFF4A261),
            Color(0xFF80ED99),
            Color(0xFFD4AF37)
        )
        return accents[seed.hashCode().absoluteValue % accents.size]
    }
}

internal data class OttHeroItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeTopLeft: String,
    val badgeTopRight: String,
    val imageUrl: String? = null,
    @DrawableRes val fallbackDrawable: Int = R.drawable.img_ott_stories_prophets,
    val isBookmarked: Boolean = false,
    val watchButtonLabel: String = "Watch Now"
)

internal data class OttChannelSuggestion(
    val id: String,
    val titleNative: String,
    val titleEn: String,
    val handle: String,
    val languageLabel: String,
    val badgeLabel: String,
    val thumbnailUrl: String? = null,
    @DrawableRes val fallbackDrawable: Int,
    val testTag: String? = null,
    val isVerified: Boolean = true
)

internal data class OttKeywordChip(
    val id: String,
    val label: String,
    val subtitle: String = "",
    val isSelected: Boolean = false,
    val testTag: String? = null
)

/**
 * Top bar matching the ARY-Plus OTT reference:
 * - Top-Left: Back button + prominent "Keywords" pill button (hides keywords until tapped)
 * - Top-Right: Search, Directory/Info, and Refresh actions
 */
@Composable
internal fun OttTopBar(
    keywordsButtonLabel: String,
    keywordsButtonTag: String,
    activeKeywordCount: Int,
    onBack: () -> Unit,
    onOpenKeywords: () -> Unit,
    onToggleSearch: (() -> Unit)? = null,
    searchActive: Boolean = false,
    onOpenDirectory: (() -> Unit)? = null,
    directoryBadgeTag: String? = null,
    onRefresh: (() -> Unit)? = null,
    isRefreshing: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Back button (48dp touch target)
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("ott_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = OttPalette.TextPrimary
            )
        }

        // Top-Left Keywords Button (crisp Champagne Gold / Warm Pearl pill with pure Black text)
        Surface(
            onClick = onOpenKeywords,
            shape = RoundedCornerShape(50),
            color = if (activeKeywordCount > 0) NoorChampagneGold else NoorWarmPearlElevated,
            border = BorderStroke(
                1.2.dp,
                if (activeKeywordCount > 0) Color.Black else NoorChampagneGold
            ),
            shadowElevation = if (activeKeywordCount > 0) 2.dp else 0.dp,
            modifier = Modifier
                .sizeIn(minHeight = 42.dp)
                .testTag(keywordsButtonTag)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = keywordsButtonLabel,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = keywordsButtonLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black,
                    maxLines = 1
                )
                if (activeKeywordCount > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(NoorWarmPearl)
                            .border(1.dp, Color.Black, CircleShape)
                    ) {
                        Text(
                            text = activeKeywordCount.toString(),
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (onToggleSearch != null) {
            IconButton(
                onClick = onToggleSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ott_search_toggle_btn")
            ) {
                Icon(
                    imageVector = if (searchActive) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = "Search",
                    tint = if (searchActive) OttPalette.AccentGold else OttPalette.TextPrimary
                )
            }
        }

        if (onOpenDirectory != null) {
            IconButton(
                onClick = onOpenDirectory,
                modifier = Modifier
                    .size(48.dp)
                    .then(if (directoryBadgeTag != null) Modifier.testTag(directoryBadgeTag) else Modifier)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Verified Channel Directory",
                    tint = OttPalette.TextPrimary
                )
            }
        }

        if (onRefresh != null) {
            IconButton(
                onClick = onRefresh,
                enabled = !isRefreshing,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ott_refresh_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    tint = if (isRefreshing) OttPalette.AccentGold else OttPalette.TextPrimary
                )
            }
        }
    }
}

/**
 * Sleek dark glass OTT search bar (rounded pill).
 */
@Composable
internal fun OttSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = NoorWarmPearl,
        border = BorderStroke(1.2.dp, NoorChampagneGold),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = OttPalette.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OttPalette.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = OttPalette.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(OttPalette.AccentGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = OttPalette.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Single crisp OTT pill tab matching ARY Plus ("All | Drama | Telefilms | Shows").
 */
@Composable
internal fun OttPillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) NoorChampagneGold else NoorWarmPearlElevated,
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            color = if (selected) Color.Black else NoorChampagneGold
        ),
        modifier = modifier
            .sizeIn(minHeight = 40.dp)
            .testTag(testTag)
    ) {
        val activeLang = com.example.ui.theme.LocalAppSettings.current.language
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = label,
                    base = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    activeLanguage = activeLang,
                    urduLineHeightMultiplier = 1.92f
                ),
                color = if (selected) OttPalette.PillActiveFg else OttPalette.PillInactiveFg,
                maxLines = 1
            )
        }
    }
}

/**
 * Centered Hero Poster Carousel with peeking neighbor cards, cinematic title overlay,
 * crisp white "▶ Watch Now" pill button, and circular "+" save button directly below —
 * modeled closely after the user's ARY Plus reference screenshots.
 */
@Composable
internal fun OttHeroPosterCarousel(
    items: List<OttHeroItem>,
    onWatchNow: (OttHeroItem) -> Unit,
    onToggleSave: ((OttHeroItem) -> Unit)? = null,
    carouselTag: String = "ott_hero_carousel"
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })
    val activeItem = items[pagerState.currentPage.coerceIn(items.indices)]

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(carouselTag)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 54.dp),
            pageSpacing = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(332.dp)
        ) { page ->
            val item = items[page]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = lerp(0.89f, 1.0f, 1f - pageOffset.coerceIn(0f, 1f))
            val alpha = lerp(0.62f, 1.0f, 1f - pageOffset.coerceIn(0f, 1f))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(OttPalette.CardSurface)
                    .border(
                        width = 1.dp,
                        color = if (pageOffset < 0.25f) OttPalette.CardBorderAccent else OttPalette.CardBorder,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable { onWatchNow(item) }
                    .testTag("ott_hero_card_${item.id}")
            ) {
                // Full-bleed cinema fallback artwork (instant, never blank!)
                Image(
                    painter = painterResource(id = item.fallbackDrawable),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Upgrade with real verified YouTube HD thumbnail when available
                if (!item.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Keep top/center hero artwork 100% crystal-clear; Warm Pearl band ONLY behind bottom title
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.58f to Color.Transparent,
                                0.78f to NoorWarmPearl.copy(alpha = 0.88f),
                                1.0f to NoorWarmPearlCanvas.copy(alpha = 0.98f)
                            )
                        )
                )

                // Top badges
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NoorWarmPearl.copy(alpha = 0.94f),
                        border = BorderStroke(0.8.dp, OttPalette.CardBorderAccent)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = OttPalette.AccentGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.badgeTopLeft,
                                color = OttPalette.TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (item.badgeTopRight.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NoorChampagneGold.copy(alpha = 0.96f)
                        ) {
                            Text(
                                text = item.badgeTopRight,
                                color = Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Bottom Cinema Title Overlay (ARY Plus style)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    val activeLang = com.example.ui.theme.LocalAppSettings.current.language
                    val isUrduHeroTitle = activeLang == com.example.data.model.AppLanguage.URDU ||
                        com.example.ui.theme.containsUrduScript(item.title)
                    Text(
                        text = item.title,
                        style = com.example.ui.theme.adaptiveUrduTextStyle(
                            text = item.title,
                            base = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = if (isUrduHeroTitle) 0.sp else 0.3.sp
                            ),
                            activeLanguage = activeLang
                        ),
                        color = OttPalette.TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.subtitle,
                            style = com.example.ui.theme.adaptiveUrduTextStyle(
                                text = item.subtitle,
                                base = MaterialTheme.typography.labelMedium,
                                activeLanguage = activeLang
                            ),
                            color = OttPalette.AccentGold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Row directly beneath Hero Poster: [ ▶ Watch Now ]  [ + ]
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                onClick = { onWatchNow(activeItem) },
                shape = RoundedCornerShape(50),
                color = NoorChampagneGold,
                border = BorderStroke(1.2.dp, Color.Black),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("ott_hero_watch_now_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 11.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = OttPalette.PillActiveFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activeItem.watchButtonLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OttPalette.PillActiveFg
                    )
                }
            }

            if (onToggleSave != null) {
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    onClick = { onToggleSave(activeItem) },
                    shape = CircleShape,
                    color = OttPalette.CardSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (activeItem.isBookmarked) NoorChampagneGold else OttPalette.CardBorder
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ott_hero_save_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (activeItem.isBookmarked) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = if (activeItem.isBookmarked) "Saved" else "Add to Saved",
                            tint = OttPalette.TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Subtle pager dot indicators
        if (items.size > 1) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size.coerceAtMost(8)) { idx ->
                    val isCurr = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(4.dp)
                            .width(if (isCurr) 18.dp else 6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (isCurr) NoorChampagneGold else NoorWarmPearlElevated)
                    )
                }
            }
        }
    }
}

/**
 * Bold uppercase OTT section header with right ">" chevron (like "LATEST ON ARY PLUS >").
 */
@Composable
internal fun OttSectionHeader(
    title: String,
    countBadge: String? = null,
    onSeeAll: (() -> Unit)? = null,
    seeAllTag: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .then(
                if (onSeeAll != null) {
                    Modifier.clickable(onClick = onSeeAll)
                } else {
                    Modifier
                }
            )
            .then(if (seeAllTag != null) Modifier.testTag(seeAllTag) else Modifier)
    ) {
        val activeLang = com.example.ui.theme.LocalAppSettings.current.language
        val isUrduHeader = activeLang == com.example.data.model.AppLanguage.URDU ||
            com.example.ui.theme.containsUrduScript(title)
        Text(
            text = if (isUrduHeader) title else title.uppercase(),
            style = com.example.ui.theme.adaptiveUrduTextStyle(
                text = title,
                base = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = if (isUrduHeader) 0.sp else 0.8.sp
                ),
                activeLanguage = activeLang
            ),
            color = OttPalette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!countBadge.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = OttPalette.CardSurfaceElevated,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Text(
                    text = countBadge,
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        if (onSeeAll != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "See all $title",
                    tint = OttPalette.TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Tall 3:4 cinema poster card for Verified Long-Form Videos in horizontal OTT rails.
 */
@Composable
internal fun OttVideoPosterCard(
    title: String,
    scholarName: String,
    thumbnailUrl: String?,
    @DrawableRes fallbackDrawable: Int,
    durationBadge: String,
    isActive: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(146.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OttPalette.CardSurface)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) OttPalette.AccentGold else OttPalette.CardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = fallbackDrawable),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (!thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Keep video thumbnail crystal-clear (zero top/mid fog); Warm Pearl strip ONLY behind bottom caption
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.56f to Color.Transparent,
                        0.76f to NoorWarmPearl.copy(alpha = 0.90f),
                        1.0f to NoorWarmPearlCanvas.copy(alpha = 0.98f)
                    )
                )
        )

        // Duration badge top-left
        if (durationBadge.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = NoorWarmPearl.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = durationBadge,
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        // Bookmark button top-right
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(30.dp)
                .clip(CircleShape)
                .background(NoorWarmPearl.copy(alpha = 0.90f))
                .clickable(onClick = onToggleFavorite)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = "Save video",
                tint = Color.Black,
                modifier = Modifier.size(16.dp)
            )
        }

        // Center subtle play emblem
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .size(38.dp)
                .clip(CircleShape)
                .background(NoorChampagneGold.copy(alpha = 0.92f))
                .border(1.dp, NoorChampagneGold, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(22.dp)
            )
        }

        // Bottom title & scholar
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            val activeLang = com.example.ui.theme.LocalAppSettings.current.language
            Text(
                text = title,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = title,
                    base = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    activeLanguage = activeLang,
                    fontSizeSp = 12f,
                    nonUrduLineHeightSp = 15f,
                    urduLineHeightMultiplier = 1.95f
                ),
                color = OttPalette.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = scholarName,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = scholarName,
                    base = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    activeLanguage = activeLang,
                    fontSizeSp = 10f,
                    urduLineHeightMultiplier = 1.9f
                ),
                color = OttPalette.AccentGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Tall 3:4 cinema poster card for Islamic Stories Series & Lecture Topics (Urdu, English, Arabic).
 */
@Composable
internal fun OttSeriesPosterCard(
    title: String,
    subtitle: String,
    badgeLabel: String,
    @DrawableRes posterDrawable: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(138.dp)
            .height(194.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OttPalette.CardSurface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) OttPalette.AccentGold else OttPalette.CardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = posterDrawable),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.56f to Color.Transparent,
                        0.76f to NoorWarmPearl.copy(alpha = 0.90f),
                        1.0f to NoorWarmPearlCanvas.copy(alpha = 0.98f)
                    )
                )
        )

        val activeLang = com.example.ui.theme.LocalAppSettings.current.language
        val isUrduBadge = activeLang == com.example.data.model.AppLanguage.URDU ||
            com.example.ui.theme.containsUrduScript(badgeLabel)
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isSelected) NoorChampagneGold else NoorWarmPearl.copy(alpha = 0.94f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Text(
                text = badgeLabel,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = badgeLabel,
                    base = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = if (isUrduBadge) 0.sp else 0.5.sp
                    ),
                    activeLanguage = activeLang,
                    fontSizeSp = 9f,
                    urduLineHeightMultiplier = 1.85f
                ),
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(
                text = title,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = title,
                    base = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    activeLanguage = activeLang,
                    fontSizeSp = 13f,
                    nonUrduLineHeightSp = 16f,
                    urduLineHeightMultiplier = 1.95f
                ),
                color = OttPalette.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = com.example.ui.theme.adaptiveUrduTextStyle(
                        text = subtitle,
                        base = MaterialTheme.typography.labelSmall,
                        activeLanguage = activeLang,
                        fontSizeSp = 10f,
                        urduLineHeightMultiplier = 1.9f
                    ),
                    color = OttPalette.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Tall 3:4 portrait poster card for Ulma / Scholars & Verified RSS Channels.
 * Features full-bleed photographic/thumbnail backdrop, circular gold-framed portrait medallion
 * (upgrading automatically to real channel video thumbnail when loaded), verified badge, and bold name.
 */
@Composable
internal fun OttScholarPosterCard(
    channel: OttChannelSuggestion,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(channel.id) { OttPosterArt.accentForSeed(channel.id) }
    val initials = remember(channel.titleEn, channel.titleNative) {
        OttPosterArt.initialsForName(channel.titleEn.ifBlank { channel.titleNative })
    }
    val resolvedThumb = channel.thumbnailUrl ?: OttThumbnailMemoryCache.get(channel.id)

    Box(
        modifier = modifier
            .width(136.dp)
            .height(194.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OttPalette.CardSurface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) OttPalette.AccentGold else OttPalette.CardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .then(if (channel.testTag != null) Modifier.testTag(channel.testTag) else Modifier)
    ) {
        // Atmospheric photographic cinema backdrop
        Image(
            painter = painterResource(id = channel.fallbackDrawable),
            contentDescription = channel.titleEn,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (!resolvedThumb.isNullOrBlank()) {
            AsyncImage(
                model = resolvedThumb,
                contentDescription = channel.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Keep portrait artwork crisp; Warm Pearl band ONLY behind bottom scholar name
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.58f to Color.Transparent,
                        0.78f to NoorWarmPearl.copy(alpha = 0.90f),
                        1.0f to NoorWarmPearlCanvas.copy(alpha = 0.98f)
                    )
                )
        )

        // Language tag top-left
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = NoorWarmPearl.copy(alpha = 0.94f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Text(
                text = channel.languageLabel,
                color = Color.Black,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Verified icon top-right
        if (channel.isVerified) {
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verified channel",
                tint = Color.Black,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(16.dp)
            )
        }

        // Circular Scholar Portrait Medallion centered in upper half
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 34.dp)
                .size(68.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(NoorWarmPearl, NoorChampagneGold.copy(alpha = 0.65f))
                    )
                )
                .border(2.dp, accent.copy(alpha = 0.85f), CircleShape)
        ) {
            if (!resolvedThumb.isNullOrBlank()) {
                AsyncImage(
                    model = resolvedThumb,
                    contentDescription = channel.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = initials,
                    color = Color.Black,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
        }

        // Bottom Name & Handle
        val activeLang = com.example.ui.theme.LocalAppSettings.current.language
        val channelTitleDisplay = channel.titleNative.ifBlank { channel.titleEn }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Text(
                text = channelTitleDisplay,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = channelTitleDisplay,
                    base = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    activeLanguage = activeLang,
                    fontSizeSp = 12f,
                    nonUrduLineHeightSp = 15f,
                    urduLineHeightMultiplier = 1.95f
                ),
                color = OttPalette.TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            val channelBadgeDisplay = channel.badgeLabel.ifBlank { channel.handle }
            Text(
                text = channelBadgeDisplay,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = channelBadgeDisplay,
                    base = MaterialTheme.typography.labelSmall,
                    activeLanguage = activeLang,
                    fontSizeSp = 10f,
                    urduLineHeightMultiplier = 1.9f
                ),
                color = OttPalette.TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Top-Left "Keywords" Modal Bottom Sheet — keeps all keyword/topic chips,
 * curated Islamic search terms, and long-form duration controls tucked cleanly
 * behind the Top-Left Keywords button until the user taps it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OttKeywordsBottomSheet(
    title: String,
    subtitle: String,
    topicKeywords: List<OttKeywordChip>,
    quickSearchKeywords: List<String>,
    durationOptionsMinutes: List<Int> = emptyList(),
    selectedMinMinutes: Int = 8,
    onSelectTopicKeyword: (OttKeywordChip) -> Unit,
    onSelectQuickKeyword: (String) -> Unit,
    onSelectDurationMinutes: ((Int) -> Unit)? = null,
    onClearAll: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OttPalette.SheetBg,
        contentColor = OttPalette.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(NoorChampagneGold)
            )
        }
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .testTag("ott_keywords_sheet")
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OttPalette.TextPrimary
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = OttPalette.TextSecondary
                        )
                    }
                    if (onClearAll != null) {
                        Surface(
                            onClick = {
                                onClearAll()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(50),
                            color = NoorChampagneGold,
                            border = BorderStroke(1.dp, Color.Black)
                        ) {
                            Text(
                                text = "Reset",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (durationOptionsMinutes.isNotEmpty() && onSelectDurationMinutes != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "LONG-FORM VIDEO FILTER (NO SHORTS)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            letterSpacing = 0.7.sp
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(durationOptionsMinutes) { mins ->
                                val selected = mins == selectedMinMinutes
                                Surface(
                                    onClick = { onSelectDurationMinutes(mins) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) OttPalette.PillActiveBg else OttPalette.CardSurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) NoorChampagneGold else OttPalette.CardBorder
                                    ),
                                    modifier = Modifier.sizeIn(minHeight = 40.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "${mins}+ min",
                                            color = Color.Black,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (topicKeywords.isNotEmpty()) {
                item {
                    Text(
                        text = "TOPICS & SERIES KEYWORDS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OttPalette.AccentGold,
                        letterSpacing = 0.7.sp
                    )
                }
                val rows = topicKeywords.chunked(2)
                items(rows) { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEach { kw ->
                            Surface(
                                onClick = {
                                    onSelectTopicKeyword(kw)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (kw.isSelected) OttPalette.PillActiveBg else OttPalette.CardSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (kw.isSelected) OttPalette.PillActiveBg else OttPalette.CardBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 48.dp)
                                    .then(if (kw.testTag != null) Modifier.testTag(kw.testTag) else Modifier)
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    val kwActiveLang = com.example.ui.theme.LocalAppSettings.current.language
                                    Text(
                                        text = kw.label,
                                        style = com.example.ui.theme.adaptiveUrduTextStyle(
                                            text = kw.label,
                                            base = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            activeLanguage = kwActiveLang,
                                            fontSizeSp = 13f,
                                            urduLineHeightMultiplier = 1.92f
                                        ),
                                        color = if (kw.isSelected) OttPalette.PillActiveFg else OttPalette.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (kw.subtitle.isNotBlank()) {
                                        Text(
                                            text = kw.subtitle,
                                            style = com.example.ui.theme.adaptiveUrduTextStyle(
                                                text = kw.subtitle,
                                                base = MaterialTheme.typography.labelSmall,
                                                activeLanguage = kwActiveLang,
                                                fontSizeSp = 10f,
                                                urduLineHeightMultiplier = 1.9f
                                            ),
                                            color = if (kw.isSelected) OttPalette.AccentGold else OttPalette.TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (quickSearchKeywords.isNotEmpty()) {
                item {
                    Text(
                        text = "QUICK ISLAMIC KEYWORDS (URDU • EN • AR)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OttPalette.TextSecondary,
                        letterSpacing = 0.7.sp
                    )
                }
                val kwRows = quickSearchKeywords.chunked(3)
                items(kwRows) { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowItems.forEach { term ->
                            Surface(
                                onClick = {
                                    onSelectQuickKeyword(term)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(50),
                                color = OttPalette.CardSurfaceElevated,
                                border = BorderStroke(1.dp, OttPalette.CardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 40.dp)
                            ) {
                                val kwQuickLang = com.example.ui.theme.LocalAppSettings.current.language
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = term,
                                        style = com.example.ui.theme.adaptiveUrduTextStyle(
                                            text = term,
                                            base = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            activeLanguage = kwQuickLang,
                                            fontSizeSp = 11f,
                                            urduLineHeightMultiplier = 1.92f
                                        ),
                                        color = OttPalette.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full "See All" Modal Sheet for browsing all 325+ / 349+ Verified RSS Channels & Ulma
 * as clean cinema poster cards with instant filter search.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OttSeeAllChannelsSheet(
    title: String,
    channels: List<OttChannelSuggestion>,
    onSelectChannel: (OttChannelSuggestion) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filter by remember { mutableStateOf("") }
    val filtered = remember(channels, filter) {
        if (filter.isBlank()) channels
        else channels.filter {
            it.titleNative.contains(filter, ignoreCase = true) ||
                it.titleEn.contains(filter, ignoreCase = true) ||
                it.handle.contains(filter, ignoreCase = true) ||
                it.languageLabel.contains(filter, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OttPalette.SheetBg,
        contentColor = OttPalette.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(horizontal = 16.dp)
                .testTag("ott_see_all_channels_sheet")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "$title (${filtered.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = OttPalette.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = OttPalette.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OttSearchBar(
                query = filter,
                placeholder = "Search scholars & channels...",
                onQueryChange = { filter = it },
                testTag = "ott_see_all_search_input"
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 132.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { ch ->
                    OttScholarPosterCard(
                        channel = ch,
                        onClick = {
                            onSelectChannel(ch)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

internal fun LectureLanguageGroup.shortBadge(): String = when (this) {
    LectureLanguageGroup.ALL -> "ALL"
    LectureLanguageGroup.URDU_HINDI -> "UR / HI"
    LectureLanguageGroup.ENGLISH -> "EN"
    LectureLanguageGroup.ARABIC -> "AR"
    LectureLanguageGroup.UNKNOWN -> "ALL"
}

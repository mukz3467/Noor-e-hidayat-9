package com.example.ui.screens.asma

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.asma.AsmaData
import com.example.data.asma.AsmaFilterOption
import com.example.data.asma.AsmaName
import com.example.data.asma.AsmaPronunciationController
import com.example.data.asma.AsmaRepository
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.components.NoorTopBar
import com.example.ui.components.noorSelectableChipColors
import com.example.ui.screens.MoreFeaturesVisualThemeResolver
import com.example.ui.theme.QuranNaskhFontFamily
import com.example.ui.theme.containsUrduScript
import com.example.ui.theme.urduTextStyle

@Composable
fun AsmaUlHusnaScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AsmaRepository.init(context)
    }
    DisposableEffect(Unit) {
        onDispose { AsmaPronunciationController.stop() }
    }

    val state by AsmaRepository.state.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(AsmaFilterOption.ALL) }
    var selectedName by remember { mutableStateOf<AsmaName?>(null) }
    var showScholarlyNoteExpanded by remember { mutableStateOf(false) }

    val dailyName = remember { AsmaRepository.dailyName() }
    val filteredNames = remember(searchQuery, selectedFilter, state.favoriteNumbers) {
        AsmaData.filterAndSearch(searchQuery, selectedFilter, state.favoriteNumbers)
    }

    BackHandler(enabled = selectedName != null) {
        AsmaPronunciationController.stop()
        selectedName = null
    }

    Scaffold(
        topBar = {
            NoorTopBar(
                title = AppLocalization.get("asma_ul_husna", language),
                language = language,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .testTag("asma_names_list")
            ) {
                item(key = "daily_hero") {
                    DailyAsmaCard(
                        dailyName = dailyName,
                        language = language,
                        exploredCount = state.exploredNumbers.size,
                        favoriteCount = state.favoriteNumbers.size,
                        onOpenDaily = {
                            AsmaRepository.markExplored(context, dailyName.number)
                            selectedName = dailyName
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                item(key = "scholarly_note") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showScholarlyNoteExpanded = !showScholarlyNoteExpanded }
                            .testTag("asma_scholarly_note_toggle")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = AppLocalization.get("asma_scholarly_note_title", language),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = AppLocalization.get("asma_scholarly_note_title", language),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (showScholarlyNoteExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            val scholarlyNote = AsmaData.scholarlyDiversitySummary(language)
                            Text(
                                text = scholarlyNote,
                                style = when (language) {
                                    AppLanguage.URDU -> urduTextStyle(
                                        base = MaterialTheme.typography.bodySmall,
                                        fontSizeSp = 12.5f,
                                        lineHeightMultiplier = 1.90f,
                                        forceRtl = true
                                    )
                                    AppLanguage.ARABIC -> MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = QuranNaskhFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp
                                    )
                                    else -> MaterialTheme.typography.bodySmall
                                },
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = if (showScholarlyNoteExpanded) Int.MAX_VALUE else 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("asma_scholarly_note_text")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                item(key = "search_bar") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("asma_search_clear")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        placeholder = { Text(AppLocalization.get("asma_search_hint", language)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("asma_search_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                item(key = "filters_row") {
                    val filters = listOf(
                        AsmaFilterOption.ALL to AppLocalization.get("asma_filter_all", language),
                        AsmaFilterOption.QURANIC to AppLocalization.get("asma_filter_quranic", language),
                        AsmaFilterOption.HADITH to AppLocalization.get("asma_filter_hadith", language),
                        AsmaFilterOption.COMPILATION to AppLocalization.get("asma_filter_compilation", language),
                        AsmaFilterOption.FAVORITES to "${AppLocalization.get("asma_filter_favorites", language)} (${state.favoriteNumbers.size})"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filters) { (opt, label) ->
                            FilterChip(
                                selected = selectedFilter == opt,
                                onClick = { selectedFilter = opt },
                                label = { Text(label) },
                                colors = noorSelectableChipColors(),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("asma_filter_${opt.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }

                if (filteredNames.isEmpty()) {
                    item(key = "empty_state") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 20.dp)
                                .testTag("asma_empty_state")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = AppLocalization.get("asma_empty_results", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    itemsIndexed(filteredNames, key = { _, it -> it.number }) { index, item ->
                        val isFav = state.favoriteNumbers.contains(item.number)
                        val isExplored = state.exploredNumbers.contains(item.number)
                        AsmaBookEntryRow(
                            name = item,
                            language = language,
                            isFavorite = isFav,
                            isExplored = isExplored,
                            showDivider = index < filteredNames.lastIndex,
                            onClick = {
                                AsmaRepository.markExplored(context, item.number)
                                selectedName = item
                            },
                            onToggleFavorite = {
                                AsmaRepository.toggleFavorite(context, item.number)
                            }
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    selectedName?.let { current ->
        AsmaDetailSheet(
            name = current,
            language = language,
            isFavorite = state.favoriteNumbers.contains(current.number),
            onToggleFavorite = { AsmaRepository.toggleFavorite(context, current.number) },
            onDismiss = { selectedName = null }
        )
    }
}

@Composable
private fun DailyAsmaCard(
    dailyName: AsmaName,
    language: AppLanguage,
    exploredCount: Int,
    favoriteCount: Int,
    onOpenDaily: () -> Unit
) {
    val dailyArtwork = remember(dailyName.number) {
        MoreFeaturesVisualThemeResolver.resolveAsmaArtwork(
            dailyName.number,
            "${dailyName.transliteration} ${dailyName.meaningEn}"
        )
    }
    Feature3DScrimCard(
        artworkRes = dailyArtwork,
        contentDescription = dailyName.transliteration,
        shape = RoundedCornerShape(16.dp),
        onClick = onOpenDaily,
        scrimStartAlpha = 0.90f,
        scrimMidAlpha = 0.74f,
        scrimEndAlpha = 0.28f,
        elevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("asma_daily_name_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = AppLocalization.get("asma_daily_title", language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Feature3DGoldAccent
                )
                Text(
                    text = "${AppLocalization.get("asma_explored_label", language)}: $exploredCount / 99",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier.testTag("asma_explored_count")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (exploredCount / 99f).coerceIn(0f, 1f) },
                color = Feature3DGoldBorder,
                trackColor = Color.White.copy(alpha = 0.24f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .testTag("asma_progress_bar")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dailyName.transliteration,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 22.sp
                        ),
                        color = Color.White
                    )
                    val dailyMeaning = dailyName.localizedMeaning(language)
                    Text(
                        text = dailyMeaning,
                        style = when {
                            language == AppLanguage.URDU || containsUrduScript(dailyMeaning) -> urduTextStyle(
                                base = MaterialTheme.typography.bodyMedium,
                                fontSizeSp = 14f,
                                lineHeightMultiplier = 1.85f,
                                forceRtl = true
                            )
                            language == AppLanguage.ARABIC -> MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = 16.sp,
                                lineHeight = 25.sp
                            )
                            else -> MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        },
                        color = Color.White.copy(alpha = 0.90f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${AppLocalization.get("asma_favorites_count", language)}: $favoriteCount",
                        style = if (language == AppLanguage.URDU) {
                            urduTextStyle(
                                base = MaterialTheme.typography.labelSmall,
                                fontSizeSp = 11.5f,
                                lineHeightMultiplier = 1.75f,
                                forceRtl = true
                            )
                        } else {
                            MaterialTheme.typography.labelSmall
                        },
                        color = Feature3DGoldAccent.copy(alpha = 0.9f)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = dailyName.arabic,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = QuranNaskhFontFamily,
                        fontSize = 30.sp,
                        lineHeight = 46.sp
                    ),
                    color = Feature3DGoldAccent
                )
            }
        }
    }
}

/**
 * Editorial Islamic-book entry displaying a Name of Allah cleanly with clear numbering (1..99),
 * prominent Arabic typography with diacritics, transliteration, localized meaning, and short explanation.
 */
@Composable
private fun AsmaBookEntryRow(
    name: AsmaName,
    language: AppLanguage,
    isFavorite: Boolean,
    isExplored: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val meaningText = name.localizedMeaning(language)
    val explanationText = name.localizedExplanation(language)
    val showSeparateExplanation = explanationText.isNotBlank() &&
        !explanationText.equals(meaningText, ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("asma_card_${name.number}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 14.dp)
        ) {
            // Header row: Number emblem + Transliteration + Prominent Arabic Calligraphy + Favorite
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isExplored) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        )
                        .border(
                            width = if (isExplored) 1.dp else 0.8.dp,
                            color = if (isExplored) Feature3DGoldBorder.copy(alpha = 0.8f)
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                ) {
                    Text(
                        text = name.number.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            lineHeight = 14.sp
                        ),
                        color = if (isExplored) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name.transliteration,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 21.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val evText = evidenceLabel(name.evidenceCategory, language) +
                        (name.quranReference?.let { " · $it" } ?: "")
                    Text(
                        text = evText,
                        style = when (language) {
                            AppLanguage.URDU -> urduTextStyle(
                                base = MaterialTheme.typography.labelSmall,
                                fontSizeSp = 11.5f,
                                lineHeightMultiplier = 1.85f,
                                forceRtl = true
                            )
                            AppLanguage.ARABIC -> MaterialTheme.typography.labelSmall.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                            else -> MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.SansSerif
                            )
                        },
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Original Arabic name preserved with diacritics in every language mode
                Text(
                    text = name.arabic,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = QuranNaskhFontFamily,
                        fontSize = 27.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("asma_arabic_${name.number}")
                )

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("asma_fav_btn_${name.number}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite ${name.transliteration}",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Book-style meaning & concise explanation indented neatly under the transliteration
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 46.dp, end = 8.dp, top = 4.dp)
            ) {
                val isUrduMeaning = language == AppLanguage.URDU || containsUrduScript(meaningText)
                Text(
                    text = meaningText,
                    style = when {
                        language == AppLanguage.ARABIC -> MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = 17.sp,
                            lineHeight = 28.sp
                        )
                        isUrduMeaning -> urduTextStyle(
                            base = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            fontSizeSp = 15f,
                            lineHeightMultiplier = 1.95f,
                            forceRtl = true
                        )
                        else -> MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp
                        )
                    },
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (showSeparateExplanation) {
                    val isUrduExp = language == AppLanguage.URDU || containsUrduScript(explanationText)
                    Text(
                        text = explanationText,
                        style = if (isUrduExp) {
                            urduTextStyle(
                                base = MaterialTheme.typography.bodySmall,
                                fontSizeSp = 13.5f,
                                lineHeightMultiplier = 1.95f,
                                forceRtl = true
                            )
                        } else {
                            MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.5.sp,
                                lineHeight = 20.5.sp
                            )
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
        }
    }
}

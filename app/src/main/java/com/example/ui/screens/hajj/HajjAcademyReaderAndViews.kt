package com.example.ui.screens.hajj

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.hajj.*
import com.example.data.model.AppLanguage
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.noorSelectableChipColors
import com.example.ui.theme.QuranNaskhFontFamily

@Composable
fun HajjAcademyLessonReaderView(
    language: AppLanguage,
    lesson: HajjAcademyLesson,
    selectedSchool: FiqhSchool,
    progress: HajjAcademyProgressState,
    hasPrev: Boolean,
    hasNext: Boolean,
    onSelectSchool: (FiqhSchool) -> Unit,
    onToggleStudied: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAdjustFont: (Float) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val resolvedQuran = remember(lesson.id) {
        HajjAcademyDataLoader.resolveQuranCitations(context, lesson.quranRefs)
    }
    val isStudied = progress.studiedLessonIds.contains(lesson.id)
    val isBookmarked = progress.bookmarkedLessonIds.contains(lesson.id)
    val bodyFontSize = (15f * progress.textScale).sp
    val bodyLineHeight = (23f * progress.textScale).sp

    val bookRefItems = remember(lesson.id, lesson.bookReferences) {
        lesson.bookReferences.map { ref ->
            com.example.ui.components.BookReferenceDisplayItem(title = ref)
        }
    }

    val lessonArtRes = remember(lesson.id) {
        com.example.ui.components.LessonArtworkRegistry.forHajjLesson(lesson.id)
    }

    com.example.ui.components.LessonReaderBackdrop(artworkRes = lessonArtRes) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_lesson_reader_${lesson.id}")
    ) {
        item(key = "reader_controls") {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 12.dp) {
                com.example.ui.components.LessonArtworkHero(
                    artworkRes = lessonArtRes,
                    title = lesson.title.get(language),
                    language = language,
                    badgeText = lesson.moduleTitle.get(language),
                    secondaryBadgeText = "#${lesson.lessonNumber}",
                    textScale = progress.textScale
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onToggleStudied,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hajj_lesson_studied_btn")
                    ) {
                        Icon(
                            imageVector = if (isStudied) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isStudied) HajjAcademyStrings.studiedDone(language)
                            else HajjAcademyStrings.markStudied(language),
                            maxLines = 1
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hajj_lesson_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = HajjAcademyStrings.bookmarkLabel(language)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { onAdjustFont(-0.1f) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.TextDecrease, contentDescription = "Decrease Font")
                    }
                    FilledTonalIconButton(
                        onClick = { onAdjustFont(0.1f) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.TextIncrease, contentDescription = "Increase Font")
                    }
                }
            }
        }

        item(key = "reader_summary") {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
                com.example.ui.components.BookSectionHeading(
                    title = HajjAcademyStrings.sectionSummary(language),
                    language = language,
                    textScale = progress.textScale
                )
                com.example.ui.components.BookProseBody(
                    text = lesson.summary.get(language),
                    language = language,
                    textScale = progress.textScale
                )
            }
        }

        item(key = "reader_explanation") {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
                com.example.ui.components.BookSectionHeading(
                    title = HajjAcademyStrings.sectionExplanation(language),
                    language = language,
                    textScale = progress.textScale
                )
                com.example.ui.components.BookProseBody(
                    text = lesson.detailedExplanation.get(language),
                    language = language,
                    textScale = progress.textScale
                )
            }
        }

        if (resolvedQuran.isNotEmpty()) {
            item(key = "reader_quran_hdr") {
                com.example.ui.components.DigitalBookColumn {
                    com.example.ui.components.BookSectionHeading(
                        title = HajjAcademyStrings.sectionQuran(language),
                        language = language,
                        textScale = progress.textScale
                    )
                }
            }
            items(resolvedQuran, key = { "q_${it.surahNumber}_${it.startAyah}_${it.endAyah}" }) { cite ->
                com.example.ui.components.DigitalBookColumn {
                    val quranUrl = com.example.ui.components.resolveQuranComUrl(
                        cite.surahNumber,
                        cite.startAyah,
                        cite.endAyah
                    )
                    com.example.ui.components.BookScriptureBlock(
                        referenceLabel = cite.referenceLabel,
                        arabicText = cite.arabicText,
                        translationText = cite.translationFor(language),
                        language = language,
                        textScale = progress.textScale,
                        contextNote = cite.relevanceNote.get(language),
                        sourceUrl = quranUrl,
                        modifier = Modifier.testTag("hajj_quran_cite_${cite.surahNumber}_${cite.startAyah}")
                    )
                }
            }
        }

        if (lesson.hadithRefs.isNotEmpty()) {
            item(key = "reader_hadith_hdr") {
                com.example.ui.components.DigitalBookColumn {
                    com.example.ui.components.BookSectionHeading(
                        title = HajjAcademyStrings.sectionHadith(language),
                        language = language,
                        textScale = progress.textScale
                    )
                }
            }
            items(lesson.hadithRefs.size) { idx ->
                val h = lesson.hadithRefs[idx]
                com.example.ui.components.DigitalBookColumn {
                    com.example.ui.components.BookHadithBlock(
                        citationHeader = "${h.collection} #${h.number}",
                        bodyText = h.translation.get(language),
                        language = language,
                        textScale = progress.textScale,
                        grade = h.grade,
                        arabicText = h.arabicText,
                        relevanceNote = h.relevance.get(language),
                        sourceUrl = h.sourceUrl
                    )
                }
            }
        }

        if (lesson.madhhabNotes.isNotEmpty()) {
            item(key = "reader_madhhab_filter") {
                com.example.ui.components.DigitalBookColumn {
                    FiqhSchoolSelectorCard(
                        language = language,
                        selectedSchool = selectedSchool,
                        onSelectSchool = onSelectSchool
                    )
                }
            }
            items(lesson.madhhabNotes.size) { idx ->
                val m = lesson.madhhabNotes[idx]
                com.example.ui.components.DigitalBookColumn(verticalSpacing = 6.dp) {
                    val noteBody = buildString {
                        append(m.viewFor(selectedSchool, language))
                        val cause = m.evidenceAndCause.get(language)
                        if (cause.isNotBlank()) {
                            append("\n\n")
                            append(cause)
                        }
                        if (m.reference.isNotBlank()) {
                            append("\n")
                            append(m.reference)
                        }
                    }
                    com.example.ui.components.BookEditorialCallout(
                        title = m.topic.get(language),
                        body = noteBody,
                        language = language,
                        textScale = progress.textScale,
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        if (lesson.practicalGuidance.get(language).isNotBlank()) {
            item(key = "reader_practical") {
                com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
                    com.example.ui.components.BookSectionHeading(
                        title = HajjAcademyStrings.sectionPractical(language),
                        language = language,
                        textScale = progress.textScale
                    )
                    com.example.ui.components.BookProseBody(
                        text = lesson.practicalGuidance.get(language),
                        language = language,
                        textScale = progress.textScale
                    )
                }
            }
        }

        if (lesson.commonMistakes.get(language).isNotBlank()) {
            item(key = "reader_mistakes") {
                com.example.ui.components.DigitalBookColumn {
                    com.example.ui.components.BookEditorialCallout(
                        title = HajjAcademyStrings.sectionMistakes(language),
                        body = lesson.commonMistakes.get(language),
                        language = language,
                        textScale = progress.textScale,
                        accentColor = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (lesson.specialCircumstances.get(language).isNotBlank()) {
            item(key = "reader_special") {
                com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
                    com.example.ui.components.BookSectionHeading(
                        title = HajjAcademyStrings.sectionSpecial(language),
                        language = language,
                        textScale = progress.textScale
                    )
                    com.example.ui.components.BookProseBody(
                        text = lesson.specialCircumstances.get(language),
                        language = language,
                        textScale = progress.textScale
                    )
                }
            }
        }

        if (bookRefItems.isNotEmpty()) {
            item(key = "reader_books") {
                com.example.ui.components.DigitalBookColumn {
                    com.example.ui.components.ExpandableReferencesSection(
                        references = bookRefItems,
                        language = language,
                        titleOverride = HajjAcademyStrings.sectionRefs(language),
                        initiallyExpanded = false,
                        testTagPrefix = "hajj_lesson_refs"
                    )
                }
            }
        }

        item(key = "reader_nav") {
            com.example.ui.components.DigitalBookColumn {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onPrev,
                        enabled = hasPrev,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hajj_lesson_prev_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(HajjAcademyStrings.t(language, "Previous", "پچھلا", "السابق", "पिछला"))
                    }
                    Button(
                        onClick = onNext,
                        enabled = hasNext,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hajj_lesson_next_btn")
                    ) {
                        Text(HajjAcademyStrings.t(language, "Next", "اگلا", "التالي", "अगला"))
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }
    }
}

@Composable
fun HajjComparativeFiqhView(
    language: AppLanguage,
    issues: List<HajjComparativeFiqhIssue>,
    selectedSchool: FiqhSchool,
    bookmarkedIds: Set<String>,
    onSelectSchool: (FiqhSchool) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_stage5_fiqh_list")
    ) {
        item(key = "fiqh_school_filter") {
            FiqhSchoolSelectorCard(
                language = language,
                selectedSchool = selectedSchool,
                onSelectSchool = onSelectSchool
            )
        }
        items(issues, key = { it.id }) { item ->
            val isSaved = bookmarkedIds.contains(item.id)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_fiqh_issue_${item.id}")
            ) {
                val fiqhArtRes = remember(item.id) {
                    com.example.ui.components.LessonArtworkRegistry.forHajjFiqhIssue(item.id)
                }
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        com.example.ui.components.LessonArtworkThumbnail(
                            artworkRes = fiqhArtRes,
                            contentDescription = item.issue.get(language),
                            width = 58.dp,
                            height = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            AssistChip(
                                onClick = {},
                                label = { Text(item.category.get(language), style = MaterialTheme.typography.labelSmall) }
                            )
                            Text(
                                text = item.issue.get(language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(item.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hajj_fiqh_save_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = HajjAcademyStrings.bookmarkLabel(language),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.HANAFI) {
                        FiqhRowLine("Hanafi", item.hanafi.get(language))
                    }
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.MALIKI) {
                        FiqhRowLine("Maliki", item.maliki.get(language))
                    }
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.SHAFII) {
                        FiqhRowLine("Shafi'i", item.shafii.get(language))
                    }
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.HANBALI) {
                        FiqhRowLine("Hanbali", item.hanbali.get(language))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.evidenceSummary.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.causeOfDisagreement.get(language).isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.causeOfDisagreement.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (item.practicalConsequence.get(language).isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = item.practicalConsequence.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun FiqhRowLine(label: String, body: String) {
    Text(
        text = "• $label: $body",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

@Composable
fun HajjAcademyDuaListView(
    language: AppLanguage,
    duas: List<HajjAcademyDuaEntry>
) {
    var selectedCategory by remember { mutableStateOf<HajjDuaCategory?>(null) }
    val filtered = remember(duas, selectedCategory) {
        if (selectedCategory == null) duas else duas.filter { it.category == selectedCategory }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_stage6_duas_list")
    ) {
        item(key = "dua_cat_chips") {
            HajjDuaCategoryFilterRow(
                language = language,
                selected = selectedCategory,
                onSelect = { selectedCategory = it }
            )
        }
        items(filtered, key = { it.id }) { dua ->
            HajjAcademyDuaCard(language = language, dua = dua)
        }
    }
}

@Composable
fun HajjDuaCategoryFilterRow(
    language: AppLanguage,
    selected: HajjDuaCategory?,
    onSelect: (HajjDuaCategory?) -> Unit
) {
    val options: List<HajjDuaCategory?> = listOf(null) + HajjDuaCategory.entries
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_dua_cat_filter_row")
    ) {
        items(options) { cat ->
            val tagSuffix = cat?.id?.lowercase() ?: "all"
            FilterChip(
                selected = selected == cat,
                onClick = { onSelect(cat) },
                label = { Text(HajjAcademyStrings.duaCategoryLabel(cat, language)) },
                colors = noorSelectableChipColors(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("hajj_dua_filter_$tagSuffix")
            )
        }
    }
}

@Composable
fun HajjAcademyDuaCard(
    language: AppLanguage,
    dua: HajjAcademyDuaEntry
) {
    val uriHandler = LocalUriHandler.current
    val isClarification = dua.category == HajjDuaCategory.UNESTABLISHED_POPULAR_CLARIFICATION
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isClarification) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.22f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_academy_dua_${dua.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            val duaArtRes = remember(dua.id, dua.category.id) {
                com.example.ui.components.LessonArtworkRegistry.forHajjDua(dua.id, dua.category.id)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                com.example.ui.components.LessonArtworkThumbnail(
                    artworkRes = duaArtRes,
                    contentDescription = dua.occasion.get(language),
                    width = 62.dp,
                    height = 48.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    text = HajjAcademyStrings.duaCategoryLabel(dua.category, language),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        )
                        if (dua.grading.isNotBlank()) {
                            Text(
                                text = dua.grading,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${dua.orderIndex}. ${dua.occasion.get(language)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (dua.arabic.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = dua.arabic,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 35.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            if (dua.transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dua.transliteration,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dua.meaningFor(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            val clarity = dua.scholarlyClarityNote.get(language)
            if (clarity.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = clarity,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dua.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (dua.sourceUrl.startsWith("https://")) {
                    TextButton(
                        onClick = { runCatching { uriHandler.openUri(dua.sourceUrl) } },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HajjReferencesAndOfficialView(
    language: AppLanguage,
    books: List<HajjReferenceBook>,
    notices: List<OfficialGovernmentNotice>
) {
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_refs_official_list")
    ) {
        item(key = "official_hdr_block") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = HajjAcademyStrings.officialSeparationHeader(language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = HajjAcademyStrings.officialSeparationSub(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        items(notices, key = { it.id }) { notice ->
            OfficialGovernmentNoticeCard(language = language, notice = notice)
        }

        item(key = "books_hdr") {
            Text(
                text = HajjAcademyStrings.referenceBooksHeader(language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(books, key = { it.id }) { book ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.7.dp, Feature3DGoldBorder.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_ref_book_${book.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${book.author} • ${book.publisherOrInstitution}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = book.scholarlyRole.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = book.editionAndAccessNote.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val canOpen = !book.verificationStatus.equals("verification_required", ignoreCase = true) &&
                        book.url.startsWith("https://")
                    if (canOpen) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { runCatching { uriHandler.openUri(book.url) } },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(com.example.ui.components.bookOpenSourceLabel(language), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OfficialGovernmentNoticeCard(
    language: AppLanguage,
    notice: OfficialGovernmentNotice
) {
    val uriHandler = LocalUriHandler.current
    OutlinedCard(
        onClick = { runCatching { uriHandler.openUri(notice.sourceUrl) } },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_official_notice_${notice.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = notice.authority.get(language),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.title.get(language),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.summary.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${notice.applicableSeason} • ${notice.lastVerifiedDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (notice.sourceUrl.startsWith("https://")) {
                    Text(
                        text = com.example.ui.components.bookOpenSourceLabel(language),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.scopeOrEligibilityNote.get(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.confirmationNotice.get(language),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

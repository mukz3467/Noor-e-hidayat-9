package com.example.ui.screens.learning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.learning.*
import com.example.data.model.AppLanguage
import com.example.ui.theme.QuranNaskhFontFamily

private val AcademyGold = com.example.ui.theme.NoorChampagneGold
private val AcademyEmerald = com.example.ui.theme.NoorIslamicGreen

/**
 * Honest completion status card displayed on the Academy Roadmap hub showing how many of the
 * 47 curriculum lessons currently have verified 20-page 4-language educational books.
 */
@Composable
fun LearningBookLibraryStatusBanner(
    manifestEntries: List<LearningBookManifestEntry>,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    if (manifestEntries.isEmpty()) return
    val total = manifestEntries.size
    val verified = manifestEntries.count { it.isCompleteVerified }
    val staged = (total - verified).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ql_book_library_banner")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = QuranLearningBookStrings.libraryProgressTitle(language),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = QuranLearningBookStrings.libraryProgressTitle(language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = QuranLearningBookStrings.libraryProgressSummary(language, verified, total),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("ql_book_library_summary_text")
            )
            Text(
                text = QuranLearningBookStrings.libraryProgressNote(language, staged),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Two-segment mode toggle shown inside LessonDetailContent whenever a verified 20-page book exists.
 */
@Composable
fun LearningDetailModeToggle(
    isBookMode: Boolean,
    totalPages: Int,
    language: AppLanguage,
    onSelectBookMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ql_detail_mode_toggle")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(4.dp)
        ) {
            LearningModeSegmentPill(
                label = QuranLearningBookStrings.bookModeTab(language, totalPages),
                selected = isBookMode,
                onClick = { onSelectBookMode(true) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ql_mode_tab_book_reader")
            )
            LearningModeSegmentPill(
                label = QuranLearningBookStrings.overviewToolsTab(language),
                selected = !isBookMode,
                onClick = { onSelectBookMode(false) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ql_mode_tab_overview")
            )
        }
    }
}

@Composable
private fun LearningModeSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AcademyEmerald else Color.Transparent,
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Honest notice card shown on lessons whose 20-page 4-language expansion is staged in book_manifest.json.
 */
@Composable
fun LearningStagedBookNoticeCard(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ql_staged_book_notice_card")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = QuranLearningBookStrings.stagedExpansionBadge(language),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = QuranLearningBookStrings.stagedExpansionBadge(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = QuranLearningBookStrings.stagedExpansionNotice(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * LazyListScope items rendering the full 20-page educational book reader seamlessly inside
 * LessonDetailContent's LazyColumn (zero nested scrolling conflicts, preserves mark_lesson_complete_btn).
 */
fun LazyListScope.learningBookReaderItems(
    book: LearningBookDocument,
    activePage: LearningBookPage,
    currentPageNum: Int,
    totalPages: Int,
    progressPct: Int,
    textScale: Float,
    language: AppLanguage,
    isPageBookmarked: Boolean,
    showInBookSearch: Boolean,
    inBookQuery: String,
    searchHits: List<LearningBookSearchHit>,
    pageQuranCitations: List<LearningResolvedQuranCitation>,
    noteDraft: String,
    noteSaved: Boolean,
    resolveRelatedTitle: (String) -> String?,
    onOpenToc: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectPage: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onAdjustTextScale: (Float) -> Unit,
    onNoteDraftChange: (String) -> Unit,
    onSaveNote: () -> Unit,
    onOpenRelatedLesson: (String) -> Unit
) {
    // 1. Compact Digital-Book Reader Controls (Progress, Font Scale, TOC, Search, Bookmark)
    item(key = "ql_reader_controls_${book.lessonId}") {
        com.example.ui.components.DigitalBookColumn(verticalSpacing = 10.dp) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = QuranLearningBookStrings.pageOf(language, activePage.pageNumber, totalPages),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("ql_book_page_indicator")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = QuranLearningBookStrings.progressPercent(language, progressPct),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("ql_book_progress_percent")
                    )
                    FilledTonalIconButton(
                        onClick = { onAdjustTextScale(-0.1f) },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("ql_book_font_dec_btn")
                    ) {
                        Text("A-", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    FilledTonalIconButton(
                        onClick = { onAdjustTextScale(0.1f) },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("ql_book_font_inc_btn")
                    ) {
                        Text("A+", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (progressPct / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onOpenToc,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ql_book_toc_btn")
                ) {
                    Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = QuranLearningBookStrings.tableOfContents(language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                OutlinedButton(
                    onClick = onToggleSearch,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ql_book_search_toggle_btn")
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = QuranLearningBookStrings.searchInBook(language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                FilledTonalButton(
                    onClick = onToggleBookmark,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ql_book_page_bookmark_btn")
                ) {
                    Icon(
                        imageVector = if (isPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = QuranLearningBookStrings.bookmarkPage(language, isPageBookmarked),
                        tint = if (isPageBookmarked) AcademyGold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // 2. Expandable In-Book Search
    if (showInBookSearch) {
        item(key = "ql_reader_search_${book.lessonId}") {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
                OutlinedTextField(
                    value = inBookQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    placeholder = { Text(QuranLearningBookStrings.searchInBookPlaceholder(language)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (inBookQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ql_book_search_input")
                )
                if (inBookQuery.isNotBlank()) {
                    if (searchHits.isEmpty()) {
                        Text(
                            text = QuranLearningBookStrings.noBookSearchResults(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        searchHits.take(8).forEach { hit ->
                            Surface(
                                onClick = { onSelectPage(hit.pageNumber) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ql_book_search_hit_${hit.pageNumber}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "${QuranLearningBookStrings.pageOf(language, hit.pageNumber, totalPages)} — ${hit.pageTitle}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = hit.snippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Responsive 3D Hero Illustration & Clean Digital-Book Reading Prose
    item(key = "ql_reader_content_${book.lessonId}_${activePage.pageNumber}") {
        val lessonArtRes = remember(book.lessonId, activePage.pageNumber, activePage.title.en) {
            com.example.ui.components.LessonArtworkRegistry.forBookChapter(
                baseArtworkRes = com.example.ui.components.LessonArtworkRegistry.forQuranLearningLesson(book.lessonId),
                chapterTitle = activePage.title.en,
                chapterNumber = activePage.pageNumber
            )
        }
        com.example.ui.components.DigitalBookColumn(
            verticalSpacing = 14.dp,
            modifier = Modifier.testTag("ql_book_page_content")
        ) {
            com.example.ui.components.LessonArtworkHero(
                artworkRes = lessonArtRes,
                badgeText = QuranLearningBookStrings.pageOf(language, activePage.pageNumber, totalPages),
                title = activePage.title.get(language),
                language = language,
                textScale = textScale,
                testTag = "lesson_artwork_hero",
                modifier = Modifier.testTag("ql_book_page_title")
            )
            com.example.ui.components.BookProseBody(
                text = activePage.contentFor(language),
                language = language,
                textScale = textScale,
                modifier = Modifier.testTag("ql_book_page_body")
            )
        }
    }

    // 4. Key Takeaways (Clean Typographic List)
    val keyLessons = activePage.keyLessons.get(language)
    if (keyLessons.isNotEmpty()) {
        item(key = "ql_reader_takeaways_${book.lessonId}_${activePage.pageNumber}") {
            com.example.ui.components.DigitalBookColumn(
                verticalSpacing = 8.dp,
                modifier = Modifier.testTag("ql_book_key_lessons_card")
            ) {
                com.example.ui.components.BookSectionHeading(
                    title = QuranLearningBookStrings.keyLessonsTitle(language),
                    language = language,
                    textScale = textScale
                )
                com.example.ui.components.BookBulletList(
                    items = keyLessons,
                    language = language,
                    textScale = textScale
                )
            }
        }
    }

    // 5. Practical Exercise (Editorial Callout)
    val exerciseText = activePage.practicalExercise.get(language)
    if (exerciseText.isNotBlank()) {
        item(key = "ql_reader_exercise_${book.lessonId}_${activePage.pageNumber}") {
            com.example.ui.components.DigitalBookColumn(
                modifier = Modifier.testTag("ql_book_exercise_card")
            ) {
                com.example.ui.components.BookEditorialCallout(
                    title = QuranLearningBookStrings.practicalExerciseTitle(language),
                    body = exerciseText,
                    language = language,
                    textScale = textScale,
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }

    // 6. Reflection Prompt (Editorial Callout)
    val reflectionText = activePage.reflectionPrompt.get(language)
    if (reflectionText.isNotBlank()) {
        item(key = "ql_reader_reflection_${book.lessonId}_${activePage.pageNumber}") {
            com.example.ui.components.DigitalBookColumn(
                modifier = Modifier.testTag("ql_book_reflection_card")
            ) {
                com.example.ui.components.BookEditorialCallout(
                    title = QuranLearningBookStrings.reflectionPromptTitle(language),
                    body = reflectionText,
                    language = language,
                    textScale = textScale,
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }

    // 7. Verbatim Quran Citations (Resolved from QuranData)
    if (pageQuranCitations.isNotEmpty()) {
        item(key = "ql_reader_quran_${book.lessonId}_${activePage.pageNumber}") {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 12.dp) {
                pageQuranCitations.forEach { citation ->
                    LearningQuranCitationCard(citation = citation, language = language, textScale = textScale)
                }
            }
        }
    }

    // 8. Verified Prophetic Hadith Citations
    if (activePage.hadithReferences.isNotEmpty()) {
        item(key = "ql_reader_hadith_${book.lessonId}_${activePage.pageNumber}") {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 12.dp) {
                activePage.hadithReferences.forEach { hadith ->
                    LearningHadithCitationCard(hadith = hadith, language = language, textScale = textScale)
                }
            }
        }
    }

    // 9. Single Compact Expandable References & Sources Section at End of Book
    if (activePage.pageNumber == totalPages && book.coreBooksUsed.isNotEmpty()) {
        item(key = "ql_reader_bib_${book.lessonId}") {
            val refItems = remember(book.lessonId, book.coreBooksUsed) {
                book.coreBooksUsed.map { ref ->
                    com.example.ui.components.BookReferenceDisplayItem(
                        title = ref.title,
                        authorOrInstitution = listOf(ref.author, ref.publisherOrInstitution)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        sectionOrNote = ref.chapterOrSection,
                        url = ref.url,
                        verificationStatus = ref.verificationStatus
                    )
                }
            }
            com.example.ui.components.DigitalBookColumn(
                modifier = Modifier.testTag("ql_book_bibliography_card")
            ) {
                com.example.ui.components.ExpandableReferencesSection(
                    references = refItems,
                    language = language,
                    testTagPrefix = "ql_book_refs"
                )
            }
        }
    }

    // 10. Related Lessons Navigation
    val relatedIds = (activePage.relatedLessonIds + book.relatedLessonIds).distinct()
    if (relatedIds.isNotEmpty()) {
        item(key = "ql_reader_related_${book.lessonId}_${activePage.pageNumber}") {
            com.example.ui.components.DigitalBookColumn(
                verticalSpacing = 8.dp,
                modifier = Modifier.testTag("ql_book_related_card")
            ) {
                com.example.ui.components.BookSectionHeading(
                    title = QuranLearningBookStrings.relatedLessonsTitle(language),
                    language = language,
                    textScale = textScale * 0.92f
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    relatedIds.forEach { relId ->
                        val title = resolveRelatedTitle(relId) ?: relId
                        AssistChip(
                            onClick = { onOpenRelatedLesson(relId) },
                            label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = {
                                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("ql_book_related_$relId")
                        )
                    }
                }
            }
        }
    }

    // 11. Personal Study Notes (Offline)
    item(key = "ql_reader_notes_${book.lessonId}_${activePage.pageNumber}") {
        com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
            com.example.ui.components.BookSectionHeading(
                title = QuranLearningBookStrings.pageNotesTitle(language, activePage.pageNumber),
                language = language,
                textScale = textScale * 0.92f
            )
            OutlinedTextField(
                value = noteDraft,
                onValueChange = onNoteDraftChange,
                placeholder = { Text(QuranLearningBookStrings.pageNotePlaceholder(language)) },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ql_book_page_note_input")
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (noteSaved) {
                    Text(
                        text = QuranLearningBookStrings.savedOffline(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Button(
                    onClick = onSaveNote,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ql_book_page_note_save_btn")
                ) {
                    Text(QuranLearningBookStrings.saveNote(language))
                }
            }
        }
    }

    // 12. Previous / Next Chapter Navigation Bar
    item(key = "ql_reader_pager_${book.lessonId}") {
        com.example.ui.components.DigitalBookColumn {
            com.example.ui.components.DigitalBookPagerBar(
                currentPage = currentPageNum,
                totalPages = totalPages,
                language = language,
                onPrevious = { if (currentPageNum > 1) onSelectPage(currentPageNum - 1) },
                onNext = { if (currentPageNum < totalPages) onSelectPage(currentPageNum + 1) },
                prevTestTag = "ql_book_prev_page_btn",
                nextTestTag = "ql_book_next_page_btn"
            )
        }
    }
}

@Composable
fun LearningBookTocDialog(
    book: LearningBookDocument,
    currentPageNum: Int,
    pagesReadSet: Set<Int>,
    pageBookmarksMap: Map<String, LearningPageBookmarkRecord>,
    language: AppLanguage,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val totalPages = book.pages.size.coerceAtLeast(1)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${QuranLearningBookStrings.tableOfContents(language)} ($totalPages)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .testTag("ql_book_toc_sheet")
            ) {
                items(book.pages, key = { it.pageNumber }) { pg ->
                    val isCurrent = pg.pageNumber == currentPageNum
                    val isRead = pagesReadSet.contains(pg.pageNumber)
                    val isSaved = pageBookmarksMap.containsKey("${book.lessonId}:${pg.pageNumber}")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectPage(pg.pageNumber)
                                onDismiss()
                            }
                            .testTag("ql_book_toc_page_${pg.pageNumber}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${pg.pageNumber}.",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pg.title.get(language),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isSaved) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = AcademyGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (isRead) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(QuranLearningBookStrings.closeAction(language))
            }
        }
    )
}

@Composable
private fun LearningBookSectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}

@Composable
private fun LearningQuranCitationCard(
    citation: LearningResolvedQuranCitation,
    language: AppLanguage,
    textScale: Float
) {
    com.example.ui.components.BookScriptureBlock(
        referenceLabel = citation.referenceLabel,
        arabicText = citation.arabicText,
        translationText = citation.translationFor(language),
        language = language,
        textScale = textScale,
        contextNote = citation.contextExplanation.get(language),
        sourceUrl = com.example.ui.components.resolveQuranComUrl(
            citation.surahNumber,
            citation.startAyah,
            citation.endAyah
        ),
        modifier = Modifier.testTag("ql_book_quran_${citation.surahNumber}_${citation.startAyah}")
    )
}

@Composable
private fun LearningHadithCitationCard(
    hadith: LearningHadithCitation,
    language: AppLanguage,
    textScale: Float
) {
    com.example.ui.components.BookHadithBlock(
        citationHeader = "${hadith.collection} (${hadith.reference})",
        bodyText = hadith.text.get(language),
        language = language,
        textScale = textScale,
        grade = "${hadith.narrator} • ${hadith.grade}",
        sourceUrl = com.example.ui.components.resolveSunnahComUrl(hadith.collection, hadith.reference)
    )
}

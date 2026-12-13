package com.example.ui.screens.huqooq

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.huqooq.*
import com.example.data.model.AppLanguage

private val HuqooqGold = com.example.ui.theme.NoorChampagneGold
private val HuqooqEmerald = com.example.ui.theme.NoorIslamicGreen

/**
 * Mode selector shown inside HuqooqLessonDetailScreen whenever a verified 20-page book exists.
 */
@Composable
fun HuqooqDetailModeToggle(
    isBookMode: Boolean,
    totalPages: Int,
    language: AppLanguage,
    onSelectBookMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, HuqooqGold.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hq_detail_mode_toggle")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(4.dp)
        ) {
            HuqooqModeSegmentPill(
                label = HuqooqBookStrings.bookModeTab(language, totalPages),
                selected = isBookMode,
                onClick = { onSelectBookMode(true) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hq_mode_tab_book_reader")
            )
            HuqooqModeSegmentPill(
                label = HuqooqBookStrings.overviewQuizTab(language),
                selected = !isBookMode,
                onClick = { onSelectBookMode(false) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hq_mode_tab_overview_quiz")
            )
        }
    }
}

@Composable
private fun HuqooqModeSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) HuqooqEmerald else Color.Transparent,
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
 * Honest notice card shown on topics whose 20-page four-language expansion is staged in book_manifest.json.
 */
@Composable
fun HuqooqStagedBookNoticeCard(
    language: AppLanguage,
    textScale: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, HuqooqGold.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hq_staged_book_notice_card")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = HuqooqBookStrings.stagedExpansionBadge(language),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = HuqooqBookStrings.stagedExpansionBadge(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = HuqooqBookStrings.stagedExpansionNotice(language),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (13f * textScale).sp,
                        lineHeight = (19f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Complete 20-page Huqooq-ul-Ibad educational book reader with page navigation,
 * progress %, Table of Contents & Jump-to-Page, in-book search, individual page bookmarks,
 * individual page notes, textScale support, highlighted key lessons & boundaries,
 * verbatim Quran/Hadith citations, verified references with access scope, and resume persistence.
 */
@Composable
fun HuqooqBookReaderContent(
    book: HuqooqBookDocument,
    pageProgress: HuqooqPageProgressEntity?,
    pageBookmarksMap: Map<String, HuqooqPageBookmarkEntity>,
    pageNotesMap: Map<String, HuqooqPageNoteEntity>,
    hadithCatalog: Map<String, HuqooqHadithCitation>,
    textScale: Float,
    language: AppLanguage,
    resolveQuranCitations: (List<HuqooqQuranRefSpec>) -> List<HuqooqQuranCitation>,
    resolveRelatedTitle: (String) -> String?,
    onRecordPageRead: (Int, Int) -> Unit,
    onTogglePageBookmark: (Int, String) -> Unit,
    onSavePageNote: (Int, String) -> Unit,
    onOpenRelatedTopic: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPages = book.pages.size.coerceAtLeast(1)
    var currentPageNum by remember(book.topicId) {
        mutableIntStateOf((pageProgress?.lastReadPage ?: 1).coerceIn(1, totalPages))
    }
    var initializedFromResume by remember(book.topicId) { mutableStateOf(pageProgress != null) }
    LaunchedEffect(pageProgress?.lastReadPage, book.topicId) {
        if (!initializedFromResume && pageProgress != null) {
            currentPageNum = pageProgress.lastReadPage.coerceIn(1, totalPages)
            initializedFromResume = true
        }
    }

    LaunchedEffect(book.topicId, currentPageNum) {
        onRecordPageRead(currentPageNum, totalPages)
    }

    var showTocDialog by remember { mutableStateOf(false) }
    var showInBookSearch by remember { mutableStateOf(false) }
    var inBookQuery by remember(book.topicId) { mutableStateOf("") }

    val activePage = remember(book.topicId, currentPageNum) {
        book.pages.firstOrNull { it.pageNumber == currentPageNum } ?: book.pages.first()
    }
    val bookmarkKey = "${book.topicId}:${activePage.pageNumber}"
    val isPageBookmarked = pageBookmarksMap.containsKey(bookmarkKey)
    val existingPageNote = pageNotesMap[bookmarkKey]?.noteText.orEmpty()
    val pagesReadSet = pageProgress?.pagesReadSet() ?: setOf(currentPageNum)
    val progressPct = ((pagesReadSet.size.coerceIn(1, totalPages) * 100f) / totalPages).toInt()

    var noteDraft by remember(bookmarkKey, existingPageNote) { mutableStateOf(existingPageNote) }
    var noteSaved by remember(bookmarkKey) { mutableStateOf(false) }

    val pageQuranCitations = remember(activePage.topicId, activePage.pageNumber) {
        resolveQuranCitations(activePage.quranReferences)
    }
    val pageHadiths = remember(activePage.topicId, activePage.pageNumber, hadithCatalog) {
        activePage.hadithReferences.mapNotNull { hadithCatalog[it] }
    }

    val chapterArtRes = remember(book.topicId, activePage.pageNumber, activePage.title.en) {
        com.example.ui.components.LessonArtworkRegistry.forBookChapter(
            baseArtworkRes = com.example.ui.components.LessonArtworkRegistry.forHuqooqTopic(book.topicId),
            chapterTitle = activePage.title.en,
            chapterNumber = activePage.pageNumber
        )
    }

    com.example.ui.components.LessonReaderBackdrop(
        artworkRes = chapterArtRes,
        modifier = modifier
    ) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hq_book_reader_list_${book.topicId}")
    ) {
        // 1. Compact Digital-Book Reader Bar (Progress, TOC, Search, Page Bookmark)
        item {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 10.dp) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = HuqooqBookStrings.pageOf(language, activePage.pageNumber, totalPages),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("hq_book_page_indicator")
                    )
                    Text(
                        text = HuqooqBookStrings.progressPercent(language, progressPct),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("hq_book_progress_percent")
                    )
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
                        onClick = { showTocDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hq_book_toc_btn")
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = HuqooqBookStrings.tableOfContents(language),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = { showInBookSearch = !showInBookSearch },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hq_book_search_toggle_btn")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = HuqooqBookStrings.searchInBook(language),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            onTogglePageBookmark(activePage.pageNumber, activePage.title.get(language))
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hq_book_page_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = HuqooqBookStrings.bookmarkPage(language, isPageBookmarked),
                            tint = if (isPageBookmarked) HuqooqGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 2. Expandable In-Book Search
        if (showInBookSearch) {
            item {
                val hits = remember(inBookQuery, language, book.topicId) {
                    HuqooqBookContentLoader.searchInBook(book, inBookQuery, language)
                }
                com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
                    OutlinedTextField(
                        value = inBookQuery,
                        onValueChange = { inBookQuery = it },
                        singleLine = true,
                        placeholder = { Text(HuqooqBookStrings.searchInBookPlaceholder(language)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (inBookQuery.isNotEmpty()) {
                                IconButton(onClick = { inBookQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hq_book_search_input")
                    )
                    if (inBookQuery.isNotBlank()) {
                        if (hits.isEmpty()) {
                            Text(
                                text = HuqooqBookStrings.noBookSearchResults(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            hits.take(8).forEach { hit ->
                                Surface(
                                    onClick = {
                                        currentPageNum = hit.pageNumber
                                        showInBookSearch = false
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hq_book_search_hit_${hit.pageNumber}")
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "${HuqooqBookStrings.pageOf(language, hit.pageNumber, totalPages)} — ${hit.pageTitle}",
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

        // 3. Responsive 3D Chapter Hero & Continuous Reading Prose
        item {
            com.example.ui.components.DigitalBookColumn(
                verticalSpacing = 14.dp,
                modifier = Modifier.testTag("hq_book_page_content")
            ) {
                com.example.ui.components.LessonArtworkHero(
                    artworkRes = chapterArtRes,
                    title = activePage.title.get(language),
                    language = language,
                    badgeText = HuqooqBookStrings.pageOf(language, activePage.pageNumber, totalPages),
                    textScale = textScale,
                    testTag = "hq_book_page_title"
                )
                com.example.ui.components.BookProseBody(
                    text = activePage.contentFor(language),
                    language = language,
                    textScale = textScale,
                    modifier = Modifier.testTag("hq_book_page_body")
                )
            }
        }

        // 4. Key Takeaways (Clean Typographic List)
        val lessonsList = activePage.keyLessons.get(language)
        if (lessonsList.isNotEmpty()) {
            item {
                com.example.ui.components.DigitalBookColumn(
                    verticalSpacing = 8.dp,
                    modifier = Modifier.testTag("hq_book_key_lessons_card")
                ) {
                    com.example.ui.components.BookSectionHeading(
                        title = HuqooqBookStrings.keyLessonsTitle(language),
                        language = language,
                        textScale = textScale
                    )
                    com.example.ui.components.BookBulletList(
                        items = lessonsList,
                        language = language,
                        textScale = textScale
                    )
                }
            }
        }

        // 5. Duties & Ethical Boundaries (Subtle Left-Border Callout)
        val boundariesText = activePage.dutiesAndBoundaries.get(language)
        if (boundariesText.isNotBlank()) {
            item {
                com.example.ui.components.DigitalBookColumn(
                    modifier = Modifier.testTag("hq_book_boundaries_card")
                ) {
                    com.example.ui.components.BookEditorialCallout(
                        title = HuqooqBookStrings.dutiesBoundariesTitle(language),
                        body = boundariesText,
                        language = language,
                        textScale = textScale,
                        accentColor = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        // 6. Real-Life Practical Application (Subtle Left-Border Callout)
        val exampleText = activePage.practicalExample.get(language)
        if (exampleText.isNotBlank()) {
            item {
                com.example.ui.components.DigitalBookColumn(
                    modifier = Modifier.testTag("hq_book_practical_example_card")
                ) {
                    com.example.ui.components.BookEditorialCallout(
                        title = HuqooqBookStrings.practicalExampleTitle(language),
                        body = exampleText,
                        language = language,
                        textScale = textScale,
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // 7. Page-Specific Verbatim Quran & Authentic Hadith Citations (Clean Inline Blocks)
        if (pageQuranCitations.isNotEmpty()) {
            item {
                com.example.ui.components.DigitalBookColumn(verticalSpacing = 12.dp) {
                    pageQuranCitations.forEach { HuqooqQuranCitationCard(it, language, textScale) }
                }
            }
        }
        if (pageHadiths.isNotEmpty()) {
            item {
                com.example.ui.components.DigitalBookColumn(verticalSpacing = 12.dp) {
                    pageHadiths.forEach { HuqooqHadithCitationCard(it, language, textScale) }
                }
            }
        }

        // 8. Single Compact Expandable References & Sources Section at End of Book
        if (activePage.pageNumber == totalPages && book.coreBooksUsed.isNotEmpty()) {
            item {
                val refItems = remember(book.topicId, book.coreBooksUsed) {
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
                    modifier = Modifier.testTag("hq_book_bibliography_card")
                ) {
                    com.example.ui.components.ExpandableReferencesSection(
                        references = refItems,
                        language = language,
                        testTagPrefix = "hq_book_refs"
                    )
                }
            }
        }

        // 9. Related Topics
        val relatedIds = (activePage.relatedTopicIds + book.relatedTopicIds).distinct()
        if (relatedIds.isNotEmpty()) {
            item {
                com.example.ui.components.DigitalBookColumn(
                    verticalSpacing = 8.dp,
                    modifier = Modifier.testTag("hq_book_related_topics_card")
                ) {
                    com.example.ui.components.BookSectionHeading(
                        title = HuqooqBookStrings.relatedTopicsTitle(language),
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
                                onClick = { onOpenRelatedTopic(relId) },
                                label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = {
                                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("hq_book_related_topic_$relId")
                            )
                        }
                    }
                }
            }
        }

        // 10. Personal Reflection Notes (Offline Room Persistence)
        item {
            com.example.ui.components.DigitalBookColumn(verticalSpacing = 8.dp) {
                com.example.ui.components.BookSectionHeading(
                    title = HuqooqBookStrings.pageNotesTitle(language, activePage.pageNumber),
                    language = language,
                    textScale = textScale * 0.92f
                )
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = {
                        noteDraft = it
                        noteSaved = false
                    },
                    placeholder = { Text(HuqooqBookStrings.pageNotePlaceholder(language)) },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hq_book_page_note_input")
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (noteSaved) {
                        Text(
                            text = HuqooqBookStrings.savedOffline(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Button(
                        onClick = {
                            onSavePageNote(activePage.pageNumber, noteDraft)
                            noteSaved = true
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hq_book_page_note_save_btn")
                    ) {
                        Text(HuqooqBookStrings.saveNote(language))
                    }
                }
            }
        }

        // 11. Previous / Next Chapter Navigation Bar
        item {
            com.example.ui.components.DigitalBookColumn {
                com.example.ui.components.DigitalBookPagerBar(
                    currentPage = currentPageNum,
                    totalPages = totalPages,
                    language = language,
                    onPrevious = { if (currentPageNum > 1) currentPageNum -= 1 },
                    onNext = { if (currentPageNum < totalPages) currentPageNum += 1 },
                    prevTestTag = "hq_book_prev_page_btn",
                    nextTestTag = "hq_book_next_page_btn"
                )
            }
        }
    }
    }

    // Table of Contents & Jump-to-Page Dialog
    if (showTocDialog) {
        AlertDialog(
            onDismissRequest = { showTocDialog = false },
            title = {
                Text(
                    text = "${HuqooqBookStrings.tableOfContents(language)} ($totalPages)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .testTag("hq_book_toc_sheet")
                ) {
                    items(book.pages, key = { it.pageNumber }) { pg ->
                        val isCurrent = pg.pageNumber == currentPageNum
                        val isRead = pagesReadSet.contains(pg.pageNumber)
                        val isSaved = pageBookmarksMap.containsKey("${book.topicId}:${pg.pageNumber}")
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
                                    currentPageNum = pg.pageNumber
                                    showTocDialog = false
                                }
                                .testTag("hq_book_toc_page_${pg.pageNumber}")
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
                                        tint = HuqooqGold,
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
                TextButton(onClick = { showTocDialog = false }) {
                    Text(HuqooqBookStrings.closeAction(language))
                }
            }
        )
    }
}

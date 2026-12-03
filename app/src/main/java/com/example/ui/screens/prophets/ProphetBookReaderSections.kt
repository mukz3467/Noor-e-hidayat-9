package com.example.ui.screens.prophets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.prophets.*
import com.example.ui.components.BookEditorialCallout
import com.example.ui.components.BookHadithBlock
import com.example.ui.components.BookProseBody
import com.example.ui.components.BookReferenceDisplayItem
import com.example.ui.components.BookScriptureBlock
import com.example.ui.components.BookSectionHeading
import com.example.ui.components.ExpandableReferencesSection
import com.example.ui.components.resolveQuranComUrl

@Composable
internal fun EvidenceCategoryBadgeCard(
    category: EvidenceCategory,
    note: String,
    language: AppLanguage,
    textScale: Float
) {
    val accent = when (category) {
        EvidenceCategory.CATEGORY_A_QURAN -> MaterialTheme.colorScheme.primary
        EvidenceCategory.CATEGORY_B_SAHIH_HADITH -> MaterialTheme.colorScheme.secondary
        EvidenceCategory.CATEGORY_C_SCHOLAR_REPORT -> MaterialTheme.colorScheme.tertiary
        EvidenceCategory.CATEGORY_D_ISRAILIYYAT -> Color(0xFFB45309)
        EvidenceCategory.CATEGORY_E_UNVERIFIED -> MaterialTheme.colorScheme.error
    }
    BookEditorialCallout(
        title = category.badgeLabel(language),
        body = note.ifBlank { category.badgeLabel(language) },
        language = language,
        textScale = textScale * 0.92f,
        accentColor = accent,
        modifier = Modifier.testTag("prophets_book_evidence_badge")
    )
}

@Composable
internal fun QuranPassagesSectionCard(
    prophetId: String,
    passages: List<ProphetBookQuranPassage>,
    language: AppLanguage,
    textScale: Float
) {
    if (passages.isEmpty()) return
    val context = LocalContext.current

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().testTag("prophets_book_quran_section")
    ) {
        BookSectionHeading(
            title = ProphetAcademyStrings.quranTitle(language),
            language = language,
            textScale = textScale
        )
        passages.forEach { passage ->
            val resolved = remember(prophetId, passage.surah, passage.startAyah, passage.endAyah, language) {
                ProphetRepository.resolveQuranVerses(
                    context = context,
                    surah = passage.surah,
                    startAyah = passage.startAyah,
                    endAyah = passage.endAyah,
                    language = language
                )
            }
            val arabicJoined = resolved.take(4).joinToString(" ") { "${it.arabicText} ﴿${it.ayah}﴾" }
            val translationJoined = resolved.take(4)
                .filter { it.translationText.isNotBlank() }
                .joinToString("\n") { "[${it.surah}:${it.ayah}] ${it.translationText}" }
            val noteLines = listOfNotNull(
                "${passage.tafsirAuthor} — ${passage.tafsirSection}".takeIf { passage.tafsirAuthor.isNotBlank() },
                passage.relevance.get(language).takeIf { it.isNotBlank() }
            ).joinToString("\n")

            BookScriptureBlock(
                referenceLabel = "Quran ${passage.referenceLabel} • ${passage.tafsirBook}",
                arabicText = arabicJoined,
                translationText = translationJoined,
                language = language,
                textScale = textScale,
                contextNote = noteLines,
                sourceUrl = resolveQuranComUrl(passage.surah, passage.startAyah, passage.endAyah)
            )
        }
    }
}

@Composable
internal fun HadithEntriesSectionCard(
    entries: List<ProphetBookHadithEntry>,
    language: AppLanguage,
    textScale: Float
) {
    if (entries.isEmpty()) return

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().testTag("prophets_book_hadith_section")
    ) {
        BookSectionHeading(
            title = ProphetAcademyStrings.hadithTitle(language),
            language = language,
            textScale = textScale
        )
        entries.forEach { h ->
            val gradeInfo = listOf(h.bookOrChapter, h.grading).filter { it.isNotBlank() }.joinToString(" • ")
            BookHadithBlock(
                citationHeader = "${h.collection} #${h.number}",
                bodyText = h.translation.get(language),
                language = language,
                textScale = textScale,
                grade = gradeInfo,
                arabicText = h.arabicText,
                relevanceNote = h.relevance.get(language),
                sourceUrl = h.url
            )
        }
    }
}

@Composable
internal fun DuasSectionCard(
    duas: List<ProphetBookDuaEntry>,
    language: AppLanguage,
    textScale: Float
) {
    if (duas.isEmpty()) return
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().testTag("prophets_book_duas_section")
    ) {
        BookSectionHeading(
            title = ProphetAcademyStrings.duaTitle(language),
            language = language,
            textScale = textScale
        )
        duas.forEach { d ->
            val noteLines = listOfNotNull(
                d.transliteration.takeIf { it.isNotBlank() },
                d.explanation.get(language).takeIf { it.isNotBlank() }
            ).joinToString("\n")
            BookScriptureBlock(
                referenceLabel = "${d.title.get(language)} (${d.reference})",
                arabicText = d.arabic,
                translationText = d.translation.get(language),
                language = language,
                textScale = textScale,
                contextNote = noteLines
            )
        }
    }
}

@Composable
internal fun HistoricalSourcesSectionCard(
    sources: List<ProphetHistoricalSourceRef>,
    language: AppLanguage,
    extraCoreReferences: List<BookReferenceDisplayItem> = emptyList()
) {
    val displayItems = remember(sources, extraCoreReferences, language) {
        val list = mutableListOf<BookReferenceDisplayItem>()
        sources.forEach { s ->
            val statusNote = if (s.independentlyEstablished) {
                ProphetAcademyStrings.t(
                    language,
                    "Cat. ${s.evidenceCategory.code} • Supported by primary revelation / authenticated report",
                    "درجہ ${s.evidenceCategory.code} • مستند شرعی یا تحقیقی ماخذ سے مؤید",
                    "الفئة ${s.evidenceCategory.code} • مؤيد بنص شرعي أو سند معتبر",
                    "श्रेणी ${s.evidenceCategory.code} • प्रामाणिक स्रोत से समर्थित"
                )
            } else {
                ProphetAcademyStrings.t(
                    language,
                    "Cat. ${s.evidenceCategory.code} • Historical context only (not independently established)",
                    "درجہ ${s.evidenceCategory.code} • صرف تاریخی سیاق (قطعی دلیل سے ثابت نہیں)",
                    "الفئة ${s.evidenceCategory.code} • سياق تاريخي فقط",
                    "श्रेणी ${s.evidenceCategory.code} • केवल ऐतिहासिक संदर्भ"
                )
            }
            list.add(
                BookReferenceDisplayItem(
                    title = s.book,
                    authorOrInstitution = s.author,
                    sectionOrNote = listOf(s.section, statusNote).filter { it.isNotBlank() }.joinToString(" • "),
                    url = s.url,
                    verificationStatus = if (s.url.isBlank()) "verification_required" else "VERIFIED"
                )
            )
        }
        list.addAll(extraCoreReferences)
        list
    }
    if (displayItems.isEmpty()) return

    ExpandableReferencesSection(
        references = displayItems,
        language = language,
        titleOverride = ProphetAcademyStrings.historicalTitle(language),
        initiallyExpanded = false,
        testTagPrefix = "prophets_book_refs",
        modifier = Modifier.testTag("prophets_book_sources_section")
    )
}

@Composable
internal fun QaSectionCard(
    items: List<ProphetQaItem>,
    language: AppLanguage,
    textScale: Float
) {
    if (items.isEmpty()) return
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("prophets_book_qa_section")
    ) {
        BookSectionHeading(
            title = ProphetAcademyStrings.qaTitle(language),
            language = language,
            textScale = textScale
        )
        items.forEachIndexed { idx, qa ->
            BookEditorialCallout(
                title = "Q${idx + 1}: ${qa.question.get(language)}",
                body = qa.answer.get(language),
                language = language,
                textScale = textScale,
                accentColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
internal fun AcademyAssessmentQuizCard(
    prophetId: String,
    quizItems: List<ProphetBookQuizItem>,
    language: AppLanguage,
    alreadyPassed: Boolean,
    onQuizPassed: () -> Unit
) {
    if (quizItems.isEmpty()) return
    val selections = remember(prophetId) { mutableStateMapOf<Int, Int>() }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().testTag("prophets_book_quiz_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = ProphetAcademyStrings.assessmentTitle(language) + if (alreadyPassed) " ✓" else "",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            quizItems.forEachIndexed { qIdx, item ->
                val chosen = selections[qIdx]
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${qIdx + 1}. ${item.question.get(language)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    item.options.get(language).forEachIndexed { oIdx, opt ->
                        val isSel = chosen == oIdx
                        val isRight = oIdx == item.correctIndex
                        OutlinedButton(
                            onClick = {
                                selections[qIdx] = oIdx
                                val correctCount = quizItems.indices.count { i ->
                                    selections[i] == quizItems[i].correctIndex
                                }
                                if (correctCount >= (quizItems.size + 1) / 2) {
                                    onQuizPassed()
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = when {
                                    isSel && isRight -> MaterialTheme.colorScheme.primaryContainer
                                    isSel && !isRight -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("prophets_book_quiz_${qIdx}_opt_$oIdx")
                        ) {
                            Text(text = opt, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    if (chosen != null) {
                        Text(
                            text = item.explanation.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReaderSectionBox(
    title: String,
    language: AppLanguage = AppLanguage.ENGLISH,
    textScale: Float = 1f,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = if (testTag != null) Modifier.fillMaxWidth().testTag(testTag) else Modifier.fillMaxWidth()
    ) {
        BookSectionHeading(
            title = title,
            language = language,
            textScale = textScale
        )
        content()
    }
}

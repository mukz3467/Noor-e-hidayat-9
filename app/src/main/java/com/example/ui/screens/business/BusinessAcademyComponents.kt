package com.example.ui.screens.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.business.*
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.theme.QuranNaskhFontFamily

@Composable
fun EvidenceCategoryBadge(
    category: EvidenceCategory,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (category) {
        EvidenceCategory.DIRECT_QURAN -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        EvidenceCategory.AUTHENTIC_HADITH -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        EvidenceCategory.CLASSICAL_FIQH -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        EvidenceCategory.CONTEMPORARY_RESOLUTION -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) to MaterialTheme.colorScheme.primary
        EvidenceCategory.REGULATORY_LEGAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        EvidenceCategory.EDUCATIONAL_BUSINESS -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f) to MaterialTheme.colorScheme.secondary
        EvidenceCategory.SCHOLARLY_REVIEW_REQUIRED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        modifier = modifier.testTag("evidence_badge_${category.id}")
    ) {
        Text(
            text = category.label(language),
            color = fg,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun BusinessSectionCard(
    title: String,
    icon: ImageVector? = null,
    containerColor: Color = com.example.ui.theme.NoorWarmPearl,
    contentColor: Color = com.example.ui.theme.NoorTextOnLight,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    com.example.ui.components.NoorWarmPearlReadingFrame(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = com.example.ui.theme.NoorIslamicGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = com.example.ui.theme.NoorIslamicGreen
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        com.example.ui.components.NoorGoldOrnamentalDivider()
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
fun QuranCitationCard(
    citation: BusinessQuranCitation,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val activeTranslation = when (language) {
        AppLanguage.URDU -> citation.urduTranslation
        AppLanguage.ENGLISH -> citation.englishTranslation
        AppLanguage.HINDI -> citation.hindiTranslation
        AppLanguage.ARABIC -> ""
    }
    val refLabel = if (citation.endAyah > citation.startAyah) {
        "Quran ${citation.surahNumber}:${citation.startAyah}-${citation.endAyah}"
    } else {
        "Quran ${citation.surahNumber}:${citation.startAyah}"
    }
    val contextNotes = listOfNotNull(
        citation.contextNote.get(language).takeIf { it.isNotBlank() }?.let {
            "${AppLocalization.get("ba_context_note", language)}: $it"
        },
        citation.businessRelevance.get(language).takeIf { it.isNotBlank() }?.let {
            "${AppLocalization.get("ba_business_relevance", language)}: $it"
        }
    ).joinToString("\n")
    val quranUrl = com.example.ui.components.resolveQuranComUrl(
        citation.surahNumber,
        citation.startAyah,
        citation.endAyah
    )

    com.example.ui.components.BookScriptureBlock(
        referenceLabel = refLabel,
        arabicText = citation.arabicText,
        translationText = activeTranslation,
        language = language,
        contextNote = contextNotes,
        sourceUrl = quranUrl,
        modifier = modifier.testTag("quran_citation_${citation.surahNumber}_${citation.startAyah}")
    )
}

@Composable
fun HadithCitationCard(
    hadith: BusinessHadithCitation,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val translation = when (language) {
        AppLanguage.URDU -> hadith.urduTranslation
        AppLanguage.ENGLISH -> hadith.englishTranslation
        AppLanguage.HINDI -> hadith.hindiTranslation
        AppLanguage.ARABIC -> ""
    }
    val header = "${hadith.collection} #${hadith.hadithNumber}"
    val gradeLine = listOf(
        hadith.chapter,
        "${AppLocalization.get("ba_narrator", language)}: ${hadith.narrator}",
        hadith.grading
    ).filter { it.isNotBlank() }.joinToString(" • ")
    val hadithUrl = com.example.ui.components.resolveSunnahComUrl(hadith.collection, hadith.hadithNumber)

    com.example.ui.components.BookHadithBlock(
        citationHeader = header,
        bodyText = translation,
        language = language,
        grade = gradeLine,
        arabicText = hadith.arabicText,
        relevanceNote = hadith.gradingSourceAndNotes.get(language),
        sourceUrl = hadithUrl,
        modifier = modifier.testTag("hadith_citation_${hadith.id}")
    )
}

@Composable
fun InteractiveMcqSection(
    itemId: String,
    mcqs: List<BusinessMcq>,
    existingResult: BusinessQuizResultEntity?,
    language: AppLanguage,
    onSaveQuizScore: (Int, Int) -> Unit
) {
    if (mcqs.isEmpty()) return
    val selections = remember(itemId) { mutableStateMapOf<String, Int>() }
    var submitted by remember(itemId) { mutableStateOf(false) }

    BusinessSectionCard(
        title = AppLocalization.get("ba_quiz_section", language),
        icon = Icons.Default.Quiz
    ) {
        if (existingResult != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${AppLocalization.get("ba_best_score", language)}: ${existingResult.bestScore}/${existingResult.totalQuestions}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        mcqs.forEachIndexed { qIdx, mcq ->
            val options = mcq.options.get(language)
            val chosen = selections[mcq.id]
            Text(
                text = "${qIdx + 1}. ${mcq.question.get(language)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = com.example.ui.theme.NoorTextOnLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            options.forEachIndexed { optIdx, optText ->
                val isSelected = chosen == optIdx
                val borderColor = when {
                    submitted && optIdx == mcq.correctIndex -> com.example.ui.theme.NoorIslamicGreen
                    submitted && isSelected && optIdx != mcq.correctIndex -> MaterialTheme.colorScheme.error
                    isSelected -> com.example.ui.theme.NoorIslamicGreen
                    else -> com.example.ui.theme.NoorWarmPearlBorder
                }
                OutlinedCard(
                    onClick = { if (!submitted) selections[mcq.id] = optIdx },
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = Color(0xFFDFD6C3),
                        contentColor = com.example.ui.theme.NoorTextOnLight
                    ),
                    border = BorderStroke(if (isSelected || (submitted && optIdx == mcq.correctIndex)) 2.dp else 1.dp, borderColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("mcq_${mcq.id}_opt_$optIdx")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = com.example.ui.theme.NoorIslamicGreen,
                                unselectedColor = com.example.ui.theme.NoorTextSecondaryOnLight
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.NoorTextOnLight
                        )
                    }
                }
            }
            if (submitted) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mcq.explanation.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = com.example.ui.theme.NoorIslamicGreen
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    val score = mcqs.count { selections[it.id] == it.correctIndex }
                    submitted = true
                    onSaveQuizScore(score, mcqs.size)
                },
                enabled = selections.size == mcqs.size && !submitted,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("quiz_submit_$itemId")
            ) {
                Text(
                    text = AppLocalization.get("ba_check_answers", language),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (submitted) {
                OutlinedButton(
                    onClick = {
                        selections.clear()
                        submitted = false
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.widthIn(max = 135.dp).height(48.dp).testTag("quiz_retry_$itemId")
                ) {
                    Text(
                        text = AppLocalization.get("ba_retry", language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun DetailActionAndNotesBar(
    itemId: String,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    existingNote: String,
    language: AppLanguage,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit,
    onSaveNote: (String) -> Unit
) {
    var noteDraft by remember(itemId, existingNote) { mutableStateOf(existingNote) }
    var noteSavedBanner by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onToggleBookmark,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_bookmark_$itemId")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = AppLocalization.get("ba_bookmark", language)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (isBookmarked) AppLocalization.get("ba_bookmarked", language)
                    else AppLocalization.get("ba_bookmark", language)
                )
            }
            Button(
                onClick = onToggleCompleted,
                colors = if (isCompleted) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_complete_$itemId")
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = AppLocalization.get("ba_mark_complete", language)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (isCompleted) AppLocalization.get("ba_completed", language)
                    else AppLocalization.get("ba_mark_complete", language)
                )
            }
        }

        BusinessSectionCard(
            title = AppLocalization.get("ba_personal_notes", language),
            icon = Icons.Default.EditNote
        ) {
            OutlinedTextField(
                value = noteDraft,
                onValueChange = {
                    noteDraft = it
                    noteSavedBanner = false
                },
                placeholder = { Text(AppLocalization.get("ba_note_placeholder", language)) },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("note_input_$itemId")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (noteSavedBanner) {
                    Text(
                        text = AppLocalization.get("ba_saved_offline", language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Button(
                    onClick = {
                        onSaveNote(noteDraft)
                        noteSavedBanner = true
                    },
                    modifier = Modifier.height(48.dp).testTag("note_save_$itemId")
                ) {
                    Text(AppLocalization.get("ba_save_note", language))
                }
            }
        }
    }
}

@Composable
fun BulletListSection(items: List<String>, bulletPrefix: String = "•") {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { line ->
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = bulletPrefix,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun SourceRefsSection(sources: List<BusinessSourceRef>, language: AppLanguage) {
    if (sources.isEmpty()) return
    val displayItems = remember(sources, language) {
        sources.map { src ->
            com.example.ui.components.BookReferenceDisplayItem(
                title = src.title,
                authorOrInstitution = src.attribution,
                url = src.url,
                categoryBadge = src.category.label(language)
            )
        }
    }
    com.example.ui.components.ExpandableReferencesSection(
        references = displayItems,
        language = language,
        titleOverride = AppLocalization.get("ba_sources_attribution", language),
        initiallyExpanded = false,
        testTagPrefix = "ba_src_refs"
    )
}

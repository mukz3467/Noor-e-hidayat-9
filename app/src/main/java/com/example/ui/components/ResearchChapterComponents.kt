package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicReference
import com.example.data.research.ResearchChapter
import com.example.data.research.ResearchChapterLoader
import com.example.data.research.ResearchSourceLink
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorTextOnLight
import com.example.ui.theme.NoorTextSecondaryOnLight
import com.example.ui.theme.NoorWarmPearlBorder
import com.example.ui.theme.containsUrduScript
import com.example.ui.theme.urduTextStyle

/**
 * Safely opens an external HTTPS URL using Compose UriHandler with an Intent.ACTION_VIEW fallback.
 */
fun openSafeExternalUrl(context: Context, uriHandler: UriHandler, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) return
    val opened = runCatching {
        uriHandler.openUri(trimmed)
        true
    }.getOrDefault(false)
    if (!opened) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

fun resolveQuranComUrl(surahNumber: Int, startAyah: Int, endAyah: Int = startAyah): String {
    if (surahNumber !in 1..114 || startAyah < 1) return "https://quran.com/"
    return if (endAyah > startAyah) {
        "https://quran.com/$surahNumber/$startAyah-$endAyah"
    } else {
        "https://quran.com/$surahNumber/$startAyah"
    }
}

fun resolveSunnahComUrl(collection: String, hadithNumber: String): String {
    val lower = collection.lowercase()
    val num = Regex("\\d+").find(hadithNumber)?.value.orEmpty()
    val slug = when {
        "bukhari" in lower -> "bukhari"
        "muslim" in lower -> "muslim"
        "dawud" in lower || "dawood" in lower -> "abudawud"
        "tirmidhi" in lower || "tirmizi" in lower -> "tirmidhi"
        "nasai" in lower || "nasa'i" in lower -> "nasai"
        "majah" in lower -> "ibnmajah"
        "malik" in lower || "muwatta" in lower -> "malik"
        "riyad" in lower -> "riyadussalihin"
        else -> ""
    }
    return when {
        slug.isNotBlank() && num.isNotBlank() -> "https://sunnah.com/$slug:$num"
        slug.isNotBlank() -> "https://sunnah.com/$slug"
        else -> "https://sunnah.com/"
    }
}

fun resolveIslamicReferenceUrl(ref: IslamicReference): String {
    if (ref.url.startsWith("https://") || ref.url.startsWith("http://")) return ref.url
    val combined = "${ref.sourceName} ${ref.citation}"
    val lower = combined.lowercase()

    // Check Quran surah:ayah pattern e.g. 2:255 or 1:1-7
    if ("quran" in lower || "surah" in lower || "قرآن" in combined || "سورۃ" in combined) {
        val match = Regex("(\\d{1,3})\\s*:\\s*(\\d{1,3})(?:\\s*[-–]\\s*(\\d{1,3}))?").find(combined)
        if (match != null) {
            val surah = match.groupValues[1].toIntOrNull() ?: 1
            val start = match.groupValues[2].toIntOrNull() ?: 1
            val end = match.groupValues[3].toIntOrNull() ?: start
            return resolveQuranComUrl(surah, start, end)
        }
        return "https://quran.com/"
    }

    // Check Sunnah / Hadith collections
    if ("bukhari" in lower || "muslim" in lower || "tirmidhi" in lower || "dawud" in lower ||
        "dawood" in lower || "nasai" in lower || "nasa'i" in lower || "majah" in lower ||
        "muwatta" in lower || "riyad" in lower
    ) {
        return resolveSunnahComUrl(ref.sourceName, ref.citation)
    }

    if ("tanzil" in lower) return "https://tanzil.net/"
    if ("ibn kathir" in lower || "tafsir" in lower) return "https://quran.com/"
    if ("jazari" in lower || "tajweed" in lower) return "https://quran.com/"
    return "https://quran.com/"
}

@Composable
fun ClickableSourceLinkCard(
    title: String,
    subtitle: String,
    url: String,
    language: AppLanguage,
    badgeText: String = "",
    testTagId: String = "clickable_source_link",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val hasValidUrl = url.trim().startsWith("https://") || url.trim().startsWith("http://")
    val openLabel = bookOpenSourceLabel(language)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (hasValidUrl) {
                    Modifier.clickable { openSafeExternalUrl(context, uriHandler, url) }
                } else {
                    Modifier
                }
            )
            .padding(vertical = 6.dp)
            .testTag(testTagId)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (badgeText.isNotBlank()) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (hasValidUrl) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = openLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = openLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ResearchChapterSection(
    lessonId: String,
    language: AppLanguage,
    textScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chapter by produceState<ResearchChapter?>(initialValue = null, key1 = lessonId) {
        value = ResearchChapterLoader.getChapterForLesson(context, lessonId)
    }

    val loaded = chapter ?: return

    val headerBadge = when (language) {
        AppLanguage.URDU -> "تفصیلی مطالعہ"
        AppLanguage.ARABIC -> "دراسة معمقة"
        AppLanguage.HINDI -> "विस्तृत अध्ययन"
        AppLanguage.ENGLISH -> "Detailed Study"
    }
    val readMeta = when (language) {
        AppLanguage.URDU -> "مطالعہ: ~${loaded.readingTimeMinutes} منٹ • ${loaded.sections.size} ابواب"
        AppLanguage.ARABIC -> "القراءة: ~${loaded.readingTimeMinutes} دقيقة • ${loaded.sections.size} أقسام"
        AppLanguage.HINDI -> "अध्ययन: ~${loaded.readingTimeMinutes} मिनट • ${loaded.sections.size} खंड"
        AppLanguage.ENGLISH -> "~${loaded.readingTimeMinutes} min read • ${loaded.sections.size} sections"
    }
    val toggleExpandLabel = when (language) {
        AppLanguage.URDU -> "تفصیلی سبق"
        AppLanguage.ARABIC -> "عرض/إخفاء الفصل"
        AppLanguage.HINDI -> "विस्तृत अध्याय"
        AppLanguage.ENGLISH -> "Detailed Lesson"
    }
    val selfCheckTitle = when (language) {
        AppLanguage.URDU -> "خود احتسابی و تفہیم کے سوالات"
        AppLanguage.ARABIC -> "أسئلة الفهم والتقييم الذاتي"
        AppLanguage.HINDI -> "स्व-मूल्यांकन प्रश्न"
        AppLanguage.ENGLISH -> "Review Questions"
    }
    val showAnswerLabel = when (language) {
        AppLanguage.URDU -> "جواب دیکھیں / چھپائیں"
        AppLanguage.ARABIC -> "عرض / إخفاء الإجابة"
        AppLanguage.HINDI -> "उत्तर देखें / छिपाएँ"
        AppLanguage.ENGLISH -> "Tap to view / hide answer"
    }

    var chapterExpanded by remember(lessonId) { mutableStateOf(true) }
    val alreadyOnPearl = LocalNoorWarmPearlReading.current

    val chapterBody: @Composable ColumnScope.() -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$headerBadge • $readMeta",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = NoorIslamicGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = loaded.title.get(language),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = NoorTextOnLight
                )
            }
            IconButton(
                onClick = { chapterExpanded = !chapterExpanded },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("research_toggle_$lessonId")
            ) {
                Icon(
                    imageVector = if (chapterExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = toggleExpandLabel,
                    tint = NoorIslamicGreen
                )
            }
        }

        val sub = loaded.subtitle.get(language)
        if (sub.isNotBlank()) {
            BookProseBody(
                text = sub,
                language = language,
                textScale = textScale * 0.94f,
                color = NoorTextSecondaryOnLight
            )
        }

        NoorGoldOrnamentalDivider()

        AnimatedVisibility(visible = chapterExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                loaded.sections.forEach { block ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BookSectionHeading(
                            title = "${block.number}. ${block.heading.get(language)}",
                            language = language,
                            textScale = textScale
                        )

                        val bodyText = block.body.get(language)
                        if (bodyText.isNotBlank()) {
                            BookProseBody(
                                text = bodyText,
                                language = language,
                                textScale = textScale,
                                color = NoorTextOnLight
                            )
                        }

                        val bullets = block.bullets.get(language)
                        if (bullets.isNotEmpty()) {
                            BookBulletList(items = bullets, language = language, textScale = textScale)
                        }

                        val boxText = block.highlightBox.get(language)
                        if (boxText.isNotBlank()) {
                            BookEditorialCallout(
                                title = "",
                                body = boxText,
                                language = language,
                                textScale = textScale,
                                accentColor = NoorIslamicGreen
                            )
                        }
                    }
                }

                if (loaded.assessmentQuestions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = NoorWarmPearlBorder)
                        BookSectionHeading(
                            title = selfCheckTitle,
                            language = language,
                            textScale = textScale
                        )

                        loaded.assessmentQuestions.forEachIndexed { idx, qa ->
                            var revealed by remember(lessonId, idx) { mutableStateOf(false) }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable { revealed = !revealed }
                                    .padding(vertical = 6.dp)
                                    .testTag("research_qa_${lessonId}_$idx")
                            ) {
                                BookProseBody(
                                    text = "${idx + 1}. ${qa.question.get(language)}",
                                    language = language,
                                    textScale = textScale,
                                    color = NoorTextOnLight,
                                    bold = true
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = showAnswerLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NoorIslamicGreen
                                )
                                AnimatedVisibility(visible = revealed) {
                                    Box(modifier = Modifier.padding(top = 8.dp)) {
                                        BookEditorialCallout(
                                            title = "",
                                            body = qa.modelAnswer.get(language),
                                            language = language,
                                            textScale = textScale * 0.96f,
                                            accentColor = NoorIslamicGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (loaded.sources.isNotEmpty()) {
                    val refItems = remember(loaded.sources) {
                        loaded.sources.map { src: ResearchSourceLink ->
                            BookReferenceDisplayItem(
                                title = src.title,
                                authorOrInstitution = src.publisher,
                                sectionOrNote = src.note,
                                url = src.url,
                                categoryBadge = src.sourceType.uppercase()
                            )
                        }
                    }
                    ExpandableReferencesSection(
                        references = refItems,
                        language = language,
                        initiallyExpanded = false,
                        testTagPrefix = "research_sources_$lessonId"
                    )
                }
            }
        }
    }

    if (alreadyOnPearl) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier
                .fillMaxWidth()
                .testTag("research_chapter_$lessonId"),
            content = chapterBody
        )
    } else {
        NoorWarmPearlReadingFrame(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier.testTag("research_chapter_$lessonId"),
            content = chapterBody
        )
    }
}

@Composable
private fun ResearchBodyText(
    text: String,
    language: AppLanguage,
    textScale: Float = 1f,
    bold: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isUrdu = language == AppLanguage.URDU || containsUrduScript(text)
    val style = if (isUrdu) {
        urduTextStyle(
            base = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
            ),
            fontSizeSp = 14.5f * textScale,
            lineHeightMultiplier = 2.12f,
            forceRtl = true
        )
    } else {
        MaterialTheme.typography.bodyMedium.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = (14.5f * textScale).sp,
            lineHeight = (22f * textScale).sp
        )
    }
    Text(
        text = text,
        style = style,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth()
    )
}

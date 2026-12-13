package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import com.example.data.model.AppLanguage
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorRoyalTeal
import com.example.ui.theme.NoorSilverGray
import com.example.ui.theme.NoorSlateBlue
import com.example.ui.theme.NoorTextOnDark
import com.example.ui.theme.NoorTextOnLight
import com.example.ui.theme.NoorTextSecondaryOnLight
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlBorder
import com.example.ui.theme.QuranNaskhFontFamily
import com.example.ui.theme.containsUrduScript
import com.example.ui.theme.urduTextStyle

/**
 * Unified bibliographic display item used across all 5 academies.
 * Never renders raw URLs in the reading UI; only exposes an "Open Source" action
 * when [verificationStatus] is not "verification_required" and [url] is valid HTTPS/HTTP.
 */
data class BookReferenceDisplayItem(
    val title: String,
    val authorOrInstitution: String = "",
    val sectionOrNote: String = "",
    val url: String = "",
    val verificationStatus: String = "VERIFIED",
    val categoryBadge: String = ""
) {
    val isVerificationRequired: Boolean
        get() = verificationStatus.equals("verification_required", ignoreCase = true)

    val hasVerifiedUrl: Boolean
        get() = !isVerificationRequired &&
            (url.trim().startsWith("https://") || url.trim().startsWith("http://"))
}

fun bookOpenSourceLabel(language: AppLanguage): String = when (language) {
    AppLanguage.URDU -> "ماخذ کھولیں"
    AppLanguage.ARABIC -> "فتح المصدر"
    AppLanguage.HINDI -> "स्रोत खोलें"
    AppLanguage.ENGLISH -> "Open Source"
}

fun bookReferencesHeading(language: AppLanguage): String = when (language) {
    AppLanguage.URDU -> "حوالہ جات و مصادر"
    AppLanguage.ARABIC -> "المراجع والمصادر"
    AppLanguage.HINDI -> "संदर्भ एवं स्रोत"
    AppLanguage.ENGLISH -> "References & Sources"
}

/**
 * Centered editorial reading column framed in the signature Royal Teal + Champagne Gold +
 * Warm Pearl (#E8E1D2) parchment reading sheet for restful long-form study.
 */
@Composable
fun DigitalBookColumn(
    modifier: Modifier = Modifier,
    verticalSpacing: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxWidth()
    ) {
        NoorWarmPearlReadingFrame(
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            content = content
        )
    }
}

/**
 * Clean editorial chapter opener without boxed borders or clutter banners.
 */
@Composable
fun BookChapterHeader(
    chapterLabel: String,
    title: String,
    language: AppLanguage,
    textScale: Float = 1f,
    subtitle: String = "",
    badgeText: String = "",
    badgeColor: Color = NoorIslamicGreen,
    modifier: Modifier = Modifier
) {
    val onPearl = LocalNoorWarmPearlReading.current
    val resolvedAccent = if (onPearl) NoorIslamicGreen else MaterialTheme.colorScheme.primary
    val resolvedTitleColor = if (onPearl) NoorTextOnLight else MaterialTheme.colorScheme.onSurface
    val resolvedSubColor = if (onPearl) NoorTextSecondaryOnLight else MaterialTheme.colorScheme.onSurfaceVariant
    val resolvedBadgeColor = if (onPearl && badgeColor == NoorChampagneGold) NoorIslamicGreen else badgeColor

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (chapterLabel.isNotBlank()) {
                Text(
                    text = chapterLabel.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = resolvedAccent
                )
            }
            if (badgeText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = resolvedBadgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, NoorChampagneGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = resolvedBadgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val isUrdu = language == AppLanguage.URDU || containsUrduScript(title)
        Text(
            text = title,
            style = if (isUrdu) {
                urduTextStyle(
                    base = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    fontSizeSp = 21f * textScale,
                    lineHeightMultiplier = 1.95f,
                    forceRtl = true
                )
            } else {
                MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (21f * textScale).sp,
                    lineHeight = (29f * textScale).sp
                )
            },
            color = resolvedTitleColor
        )

        if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            BookProseBody(
                text = subtitle,
                language = language,
                textScale = textScale * 0.94f,
                color = resolvedSubColor
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        NoorGoldOrnamentalDivider()
    }
}

/**
 * Clean subsection heading inside a digital book chapter.
 */
@Composable
fun BookSectionHeading(
    title: String,
    language: AppLanguage,
    textScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val onPearl = LocalNoorWarmPearlReading.current
    val isUrdu = language == AppLanguage.URDU || containsUrduScript(title)
    Text(
        text = title,
        style = if (isUrdu) {
            urduTextStyle(
                base = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                fontSizeSp = 17f * textScale,
                lineHeightMultiplier = 1.95f,
                forceRtl = true
            )
        } else {
            MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = (16.5f * textScale).sp,
                lineHeight = (24f * textScale).sp
            )
        },
        color = if (onPearl) NoorIslamicGreen else MaterialTheme.colorScheme.primary,
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Continuous digital-book body prose with comfortable typography for EN, UR, AR, and HI.
 */
@Composable
fun BookProseBody(
    text: String,
    language: AppLanguage,
    textScale: Float = 1f,
    color: Color = if (LocalNoorWarmPearlReading.current) NoorTextOnLight else MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false,
    modifier: Modifier = Modifier
) {
    val paragraphs = remember(text) {
        text.split("\n\n").map { it.trim() }.filter { it.isNotBlank() }
    }
    if (paragraphs.isEmpty()) return

    val isUrdu = language == AppLanguage.URDU || containsUrduScript(text)
    val style = when {
        isUrdu -> urduTextStyle(
            base = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
            ),
            fontSizeSp = 15.5f * textScale,
            lineHeightMultiplier = 2.15f,
            forceRtl = true
        )
        language == AppLanguage.ARABIC -> MaterialTheme.typography.bodyLarge.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = (16.5f * textScale).sp,
            lineHeight = (30f * textScale).sp
        )
        language == AppLanguage.HINDI -> MaterialTheme.typography.bodyLarge.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = (15.5f * textScale).sp,
            lineHeight = (26.5f * textScale).sp
        )
        else -> MaterialTheme.typography.bodyLarge.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = (15.5f * textScale).sp,
            lineHeight = (26f * textScale).sp
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        paragraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = style,
                color = color,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Clean indented bullet list for key takeaways, duties, or action steps.
 */
@Composable
fun BookBulletList(
    items: List<String>,
    language: AppLanguage,
    textScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val onPearl = LocalNoorWarmPearlReading.current
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items.forEach { item ->
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (onPearl) NoorIslamicGreen else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 10.dp, top = 1.dp)
                )
                BookProseBody(
                    text = item,
                    language = language,
                    textScale = textScale * 0.97f,
                    color = if (onPearl) NoorTextOnLight else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Minimal editorial callout with a subtle left accent bar harmonized for Warm Pearl parchment.
 */
@Composable
fun BookEditorialCallout(
    title: String,
    body: String,
    language: AppLanguage,
    textScale: Float = 1f,
    accentColor: Color = NoorIslamicGreen,
    modifier: Modifier = Modifier
) {
    if (body.isBlank()) return
    val resolvedAccent = if (accentColor == NoorChampagneGold || accentColor == MaterialTheme.colorScheme.primary) {
        NoorIslamicGreen
    } else {
        accentColor
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFDFD6C3))
            .border(1.dp, NoorChampagneGold.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(resolvedAccent)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = resolvedAccent
                )
            }
            BookProseBody(
                text = body,
                language = language,
                textScale = textScale * 0.96f,
                color = NoorTextOnLight
            )
        }
    }
}

/**
 * Serene inline Quranic quotation block — no heavy card chrome, no raw URL text.
 */
@Composable
fun BookScriptureBlock(
    referenceLabel: String,
    arabicText: String,
    translationText: String,
    language: AppLanguage,
    textScale: Float = 1f,
    contextNote: String = "",
    sourceUrl: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val validUrl = sourceUrl.trim().takeIf { it.startsWith("https://") || it.startsWith("http://") }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NoorWarmPearl,
        border = BorderStroke(1.dp, NoorChampagneGold.copy(alpha = 0.72f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = referenceLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = NoorIslamicGreen,
                    modifier = Modifier.weight(1f)
                )
                if (validUrl != null) {
                    TextButton(
                        onClick = { openSafeExternalUrl(context, uriHandler, validUrl) },
                        colors = ButtonDefaults.textButtonColors(contentColor = NoorIslamicGreen),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = bookOpenSourceLabel(language),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = bookOpenSourceLabel(language),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            if (arabicText.isNotBlank()) {
                Text(
                    text = arabicText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = QuranNaskhFontFamily,
                        fontSize = (22f * textScale).sp,
                        lineHeight = (38f * textScale).sp
                    ),
                    color = NoorTextOnLight,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                NoorGoldOrnamentalDivider(modifier = Modifier.padding(vertical = 4.dp))
            }

            if (translationText.isNotBlank()) {
                BookProseBody(
                    text = translationText,
                    language = language,
                    textScale = textScale * 0.96f,
                    color = NoorTextOnLight
                )
            }

            if (contextNote.isNotBlank()) {
                Text(
                    text = contextNote,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontSize = (13f * textScale).sp,
                        lineHeight = (20f * textScale).sp
                    ),
                    color = NoorTextSecondaryOnLight
                )
            }
        }
    }
}

/**
 * Clean inline Hadith quotation block — Warm Pearl surface with Islamic Green accent for restful reading.
 */
@Composable
fun BookHadithBlock(
    citationHeader: String,
    bodyText: String,
    language: AppLanguage,
    textScale: Float = 1f,
    grade: String = "",
    arabicText: String = "",
    relevanceNote: String = "",
    sourceUrl: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val validUrl = sourceUrl.trim().takeIf { it.startsWith("https://") || it.startsWith("http://") }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NoorWarmPearl,
        border = BorderStroke(1.dp, NoorChampagneGold.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(NoorIslamicGreen)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = citationHeader,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = NoorIslamicGreen
                        )
                        if (grade.isNotBlank()) {
                            Text(
                                text = grade,
                                style = MaterialTheme.typography.labelSmall,
                                color = NoorTextSecondaryOnLight
                            )
                        }
                    }
                    if (validUrl != null) {
                        TextButton(
                            onClick = { openSafeExternalUrl(context, uriHandler, validUrl) },
                            colors = ButtonDefaults.textButtonColors(contentColor = NoorIslamicGreen),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = bookOpenSourceLabel(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = bookOpenSourceLabel(language),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                if (arabicText.isNotBlank()) {
                    Text(
                        text = arabicText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = (19f * textScale).sp,
                            lineHeight = (33f * textScale).sp
                        ),
                        color = NoorTextOnLight,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (bodyText.isNotBlank()) {
                    BookProseBody(
                        text = bodyText,
                        language = language,
                        textScale = textScale * 0.96f,
                        color = NoorTextOnLight
                    )
                }

                if (relevanceNote.isNotBlank()) {
                    Text(
                        text = relevanceNote,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = (13f * textScale).sp,
                            lineHeight = (20f * textScale).sp
                        ),
                        color = NoorTextSecondaryOnLight
                    )
                }
            }
        }
    }
}

/**
 * Single compact expandable "References & Sources" section placed once at the end of a
 * lesson or book. Never prints raw URLs. Exposes a clean "Open Source" action only for
 * verified links (never for items marked "verification_required").
 */
@Composable
fun ExpandableReferencesSection(
    references: List<BookReferenceDisplayItem>,
    language: AppLanguage,
    titleOverride: String? = null,
    initiallyExpanded: Boolean = false,
    testTagPrefix: String = "book_references",
    modifier: Modifier = Modifier
) {
    val deduped = remember(references) {
        val seen = LinkedHashSet<String>()
        references.filter { item ->
            val key = "${item.title.trim().lowercase()}|${item.authorOrInstitution.trim().lowercase()}"
            item.title.isNotBlank() && seen.add(key)
        }
    }
    if (deduped.isEmpty()) return

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var expanded by remember(testTagPrefix) { mutableStateOf(initiallyExpanded) }
    val heading = titleOverride ?: bookReferencesHeading(language)
    val openLabel = bookOpenSourceLabel(language)

    val onPearl = LocalNoorWarmPearlReading.current
    val refTitleColor = if (onPearl) NoorTextOnLight else MaterialTheme.colorScheme.onSurface
    val refSubColor = if (onPearl) NoorTextSecondaryOnLight else MaterialTheme.colorScheme.onSurfaceVariant
    val refAccentColor = if (onPearl) NoorIslamicGreen else MaterialTheme.colorScheme.primary
    val refDividerColor = if (onPearl) NoorWarmPearlBorder else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_section")
    ) {
        HorizontalDivider(color = refDividerColor)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable { expanded = !expanded }
                .padding(vertical = 10.dp)
                .testTag("${testTagPrefix}_toggle")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = heading,
                    tint = refAccentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$heading (${deduped.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = refTitleColor
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = heading,
                tint = refSubColor
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                deduped.forEachIndexed { idx, ref ->
                    if (idx > 0) {
                        HorizontalDivider(color = refDividerColor.copy(alpha = 0.55f))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("${testTagPrefix}_item_$idx")
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ref.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = refTitleColor
                            )
                            val meta = listOf(ref.authorOrInstitution, ref.sectionOrNote)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                            if (meta.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = refSubColor
                                )
                            }
                        }
                        if (ref.hasVerifiedUrl) {
                            OutlinedButton(
                                onClick = { openSafeExternalUrl(context, uriHandler, ref.url) },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, refAccentColor.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = refAccentColor),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("${testTagPrefix}_open_$idx")
                            ) {
                                Text(
                                    text = openLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = openLabel,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = refDividerColor.copy(alpha = 0.7f))
    }
}

/**
 * Clean minimal book chapter/section pager bar with 48dp accessible touch targets.
 */
@Composable
fun DigitalBookPagerBar(
    currentPage: Int,
    totalPages: Int,
    language: AppLanguage,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    prevTestTag: String,
    nextTestTag: String,
    modifier: Modifier = Modifier
) {
    val prevLabel = when (language) {
        AppLanguage.URDU -> "پچھلا"
        AppLanguage.ARABIC -> "السابق"
        AppLanguage.HINDI -> "पिछला"
        AppLanguage.ENGLISH -> "Previous"
    }
    val nextLabel = when (language) {
        AppLanguage.URDU -> "اگلا"
        AppLanguage.ARABIC -> "التالي"
        AppLanguage.HINDI -> "अगला"
        AppLanguage.ENGLISH -> "Next"
    }

    val onPearl = LocalNoorWarmPearlReading.current
    val prevTint = if (onPearl) NoorIslamicGreen else NoorChampagneGold
    val pageTint = if (onPearl) NoorTextSecondaryOnLight else NoorSilverGray

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        OutlinedButton(
            onClick = onPrevious,
            enabled = currentPage > 1,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, prevTint.copy(alpha = if (currentPage > 1) 0.72f else 0.25f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = prevTint),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag(prevTestTag)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = prevLabel,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(prevLabel)
        }

        Text(
            text = "$currentPage / $totalPages",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = pageTint
        )

        Button(
            onClick = onNext,
            enabled = currentPage < totalPages,
            shape = RoundedCornerShape(10.dp),
            colors = noorIslamicGreenButtonColors(),
            border = BorderStroke(1.dp, NoorChampagneGold.copy(alpha = if (currentPage < totalPages) 0.75f else 0.25f)),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag(nextTestTag)
        ) {
            Text(nextLabel)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = nextLabel,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

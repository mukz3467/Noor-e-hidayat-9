package com.example.ui.screens.shifa

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.shifa.ResolvedShifaEntry
import com.example.data.shifa.ShifaItemType
import com.example.data.shifa.ShifaReferenceSource
import com.example.data.shifa.ShifaTibHadithData
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DBannerStrip
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.screens.MoreFeaturesVisualThemeResolver
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.resolveArabicFontFamily

@Composable
fun ShifaScopeNoticeBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Feature3DScrimCard(
        artworkRes = R.drawable.img_btn_shifa_3d,
        contentDescription = AppLocalization.get("shifa_scope_title", language),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("shifa_scope_notice_banner")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = AppLocalization.get("shifa_scope_title", language),
                tint = Feature3DGoldAccent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppLocalization.get("shifa_scope_title", language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = AppLocalization.get("shifa_scope_body", language),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun ShifaUnmappedConditionBanner(
    language: AppLanguage,
    onOpenQuranicShifa: () -> Unit,
    onOpenRuqyah: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("shifa_unmapped_condition_banner")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = AppLocalization.get("shifa_unmapped_title", language),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppLocalization.get("shifa_unmapped_title", language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Exact required guidance notice preserved faithfully
            Text(
                text = ShifaTibHadithData.EXACT_UNMAPPED_CONDITION_NOTICE,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (language != AppLanguage.ENGLISH) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = AppLocalization.get("shifa_unmapped_localized_note", language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = onOpenQuranicShifa,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("shifa_fallback_quranic_btn")
                ) {
                    Text(
                        text = AppLocalization.get("shifa_cat_quranic", language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = onOpenRuqyah,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("shifa_fallback_ruqyah_btn")
                ) {
                    Text(
                        text = AppLocalization.get("shifa_cat_ruqyah", language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShifaEntryCard(
    context: Context,
    entry: ResolvedShifaEntry,
    language: AppLanguage,
    isFavorite: Boolean,
    isBookmarked: Boolean,
    isPlayingAudio: Boolean,
    isBufferingAudio: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleAudio: () -> Unit,
    onLoadOnlineTafseer: () -> Unit,
    modifier: Modifier = Modifier,
    isRead: Boolean = false,
    textScale: Float = 1.0f,
    onToggleRead: () -> Unit = {}
) {
    val item = entry.item
    val uriHandler = LocalUriHandler.current
    val appSettings = LocalAppSettings.current
    val arabicFont = resolveArabicFontFamily(appSettings.arabicFontOption)

    val shifaArtworkRes = remember(item.id) {
        com.example.ui.components.LessonArtworkRegistry.forShifaEntry(item.id)
    }
    val metaLine = buildString {
        entry.surahLabel?.let { append(it) }
        if (item.narrator.isNotBlank()) {
            if (isNotEmpty()) append(" • ")
            append(item.narrator)
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.NoorWarmPearl),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, com.example.ui.theme.NoorChampagneGold.copy(alpha = 0.85f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("shifa_card_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            com.example.ui.components.LessonArtworkHero(
                artworkRes = shifaArtworkRes,
                title = item.title.get(language),
                language = language,
                badgeText = item.topicTag.get(language),
                subtitle = metaLine.takeIf { it.isNotBlank() },
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp)
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = com.example.ui.theme.NoorWarmPearl,
                contentColor = com.example.ui.theme.NoorTextOnLight,
                border = BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold.copy(alpha = 0.78f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    // 1. Mark Read / Bookmark / Favorite / Share action row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val readActionDesc = when (language) {
                            AppLanguage.URDU -> "پڑھا ہوا نشان زد کریں"
                            AppLanguage.ARABIC -> "تحديد كمقروء"
                            AppLanguage.HINDI -> "पढ़ा हुआ चिह्नित करें"
                            AppLanguage.ENGLISH -> "Mark as read"
                        }
                        IconButton(
                            onClick = onToggleRead,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("shifa_read_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isRead) Icons.Filled.CheckCircle else Icons.Default.CheckCircleOutline,
                                contentDescription = readActionDesc,
                                tint = if (isRead) com.example.ui.theme.NoorIslamicGreen else com.example.ui.theme.NoorTextSecondaryOnLight
                            )
                        }
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("shifa_fav_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = AppLocalization.get("shifa_action_favorite", language),
                                tint = if (isFavorite) Color(0xFFC62828) else com.example.ui.theme.NoorTextSecondaryOnLight
                            )
                        }
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("shifa_bm_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = AppLocalization.get("shifa_action_bookmark", language),
                                tint = if (isBookmarked) com.example.ui.theme.NoorIslamicGreen else com.example.ui.theme.NoorTextSecondaryOnLight
                            )
                        }
                        IconButton(
                            onClick = { shareShifaEntry(context, entry, language) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("shifa_share_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = AppLocalization.get("shifa_action_share", language),
                                tint = com.example.ui.theme.NoorTextSecondaryOnLight
                            )
                        }
                    }

                    // 2. Original Arabic Script Block (always preserved in authentic RTL script)
                    if (entry.arabicText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFDFD6C3),
                            border = BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shifa_arabic_${item.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = AppLocalization.get("shifa_section_arabic", language),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    val scaledArabicSp = (appSettings.arabicFontSize.coerceIn(20f, 30f) * textScale).coerceIn(18f, 38f)
                                    Text(
                                        text = entry.arabicText,
                                        fontFamily = arabicFont,
                                        fontSize = scaledArabicSp.sp,
                                        lineHeight = (scaledArabicSp * 1.65f).sp,
                                        color = com.example.ui.theme.NoorTextOnLight,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        com.example.ui.components.NoorGoldOrnamentalDivider(
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    // Audio Playback Bar for verified Quranic verses
                    if (item.supportsQuranAudio) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onToggleAudio,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("shifa_audio_${item.id}")
                        ) {
                            if (isBufferingAudio) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = com.example.ui.theme.NoorIslamicGreen
                                )
                            } else {
                                Icon(
                                    imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.Default.VolumeUp,
                                    contentDescription = AppLocalization.get("shifa_action_audio", language),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isBufferingAudio -> AppLocalization.get("shifa_audio_loading", language)
                                    isPlayingAudio -> AppLocalization.get("shifa_audio_stop", language)
                                    else -> AppLocalization.get("shifa_audio_play", language)
                                }
                            )
                        }
                    }

                    // 3. Translation Block (distinct from original Arabic and Tafseer)
                    if (entry.translationText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFDFD6C3),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shifa_translation_${item.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = AppLocalization.get("shifa_section_translation", language),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(if (language == AppLanguage.URDU) 8.dp else 4.dp))
                                val transDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                                val bodyMedBase = MaterialTheme.typography.bodyMedium
                                val scaledBodyMed = bodyMedBase.copy(
                                    fontSize = bodyMedBase.fontSize * textScale,
                                    lineHeight = bodyMedBase.lineHeight * textScale
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides transDir) {
                                    Text(
                                        text = entry.translationText,
                                        style = scaledBodyMed,
                                        color = com.example.ui.theme.NoorTextOnLight,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (entry.translationAttribution.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.translationAttribution,
                                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                        color = com.example.ui.theme.NoorTextSecondaryOnLight
                                    )
                                }
                            }
                        }
                    }

                    // 4. Authentic Tafseer Section (for Quran passages — never mixes Quran translation)
                    if (item.type == ShifaItemType.QURAN_AYAH) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFDFD6C3),
                            border = BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shifa_tafseer_${item.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = AppLocalization.get("shifa_section_tafseer", language),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(if (language == AppLanguage.URDU) 8.dp else 4.dp))
                                val activeTafseerText = entry.onlineTafseerText ?: entry.offlineTafseerText
                                val activeTafseerAttr = entry.onlineTafseerAttribution ?: entry.offlineTafseerAttribution

                                if (!activeTafseerText.isNullOrBlank()) {
                                    val tafseerBase = MaterialTheme.typography.bodyMedium
                                    Text(
                                        text = activeTafseerText,
                                        style = tafseerBase.copy(
                                            fontSize = tafseerBase.fontSize * textScale,
                                            lineHeight = tafseerBase.lineHeight * textScale
                                        ),
                                        color = com.example.ui.theme.NoorTextOnLight
                                    )
                                    if (!activeTafseerAttr.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = activeTafseerAttr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Black
                                        )
                                    }
                                } else {
                                    Text(
                                        text = AppLocalization.get("shifa_tafseer_offline_note", language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.example.ui.theme.NoorTextSecondaryOnLight
                                    )
                                }

                                if (entry.onlineTafseerText == null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = onLoadOnlineTafseer,
                                        enabled = !entry.isLoadingOnlineTafseer,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color.Black
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("shifa_load_tafseer_${item.id}")
                                    ) {
                                        if (entry.isLoadingOnlineTafseer) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = com.example.ui.theme.NoorIslamicGreen
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text(text = AppLocalization.get("shifa_load_online_tafseer", language))
                                    }
                                }
                                if (!entry.onlineTafseerError.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.onlineTafseerError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }

                    // 5. Islamic Context
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFDFD6C3))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = AppLocalization.get("shifa_section_context", language),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(if (language == AppLanguage.URDU) 8.dp else 4.dp))
                        val contextBase = MaterialTheme.typography.bodySmall
                        Text(
                            text = item.islamicContext.get(language),
                            style = contextBase.copy(
                                fontSize = contextBase.fontSize * textScale,
                                lineHeight = contextBase.lineHeight * textScale
                            ),
                            color = com.example.ui.theme.NoorTextOnLight
                        )
                    }

                    // 6. Tib-e-Nabawi Strict Separation: Prophet's ﷺ Established Action vs Scholarly Explanation
                    if (item.propheticAction != null || item.scholarlyExplanation != null) {
                        item.propheticAction?.let { actionText ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFDFD6C3),
                                border = BorderStroke(1.dp, com.example.ui.theme.NoorIslamicGreen.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shifa_prophetic_action_${item.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = AppLocalization.get("shifa_prophetic_action_heading", language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.Black
                                    )
                                    Spacer(modifier = Modifier.height(if (language == AppLanguage.URDU) 8.dp else 3.dp))
                                    Text(
                                        text = actionText.get(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.example.ui.theme.NoorTextOnLight
                                    )
                                }
                            }
                        }
                        item.scholarlyExplanation?.let { scholarText ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFDFD6C3),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shifa_scholar_explanation_${item.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = AppLocalization.get("shifa_scholar_explanation_heading", language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.Black
                                    )
                                    Spacer(modifier = Modifier.height(if (language == AppLanguage.URDU) 8.dp else 3.dp))
                                    Text(
                                        text = scholarText.get(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.example.ui.theme.NoorTextOnLight
                                    )
                                }
                            }
                        }
                    }

                    // 7. Sunnah Recitation Method & Verified Count (only when explicitly proven in Hadith)
                    if (item.recitationMethod != null || item.establishedCountNote != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFDFD6C3),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                item.recitationMethod?.let { method ->
                                    Text(
                                        text = AppLocalization.get("shifa_recitation_method_heading", language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.Black
                                    )
                                    Spacer(modifier = Modifier.height(if (language == AppLanguage.URDU) 8.dp else 2.dp))
                                    Text(
                                        text = method.get(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.example.ui.theme.NoorTextOnLight
                                    )
                                }
                                item.establishedCountNote?.let { count ->
                                    if (item.recitationMethod != null) Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = count.get(language),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }

                    // 8. Verified Source Links (Clickable)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = AppLocalization.get("shifa_verified_references", language),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = com.example.ui.theme.NoorTextSecondaryOnLight
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val refs = listOf(item.primaryReference) + item.additionalReferences
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        refs.forEach { ref ->
                            ShifaReferenceChip(
                                ref = ref,
                                onOpen = {
                                    runCatching { uriHandler.openUri(ref.url) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShifaReferenceChip(
    ref: ShifaReferenceSource,
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFDFD6C3),
        border = BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold.copy(alpha = 0.65f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onOpen)
            .testTag("shifa_ref_${ref.bookAndNumber}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = ref.authenticityGrade,
                tint = com.example.ui.theme.NoorIslamicGreen,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = ref.bookAndNumber,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.Black
                )
                Text(
                    text = ref.authenticityGrade,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = com.example.ui.theme.NoorTextSecondaryOnLight
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = ref.url,
                tint = com.example.ui.theme.NoorIslamicGreen,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

private fun shareShifaEntry(
    context: Context,
    entry: ResolvedShifaEntry,
    language: AppLanguage
) {
    val item = entry.item
    val shifaArtworkRes = MoreFeaturesVisualThemeResolver.resolveShifaArtwork(
        "${item.category.name} ${item.topicTag.en} ${item.title.en}"
    )
    val cardSections = buildList {
        if (entry.translationText.isNotBlank()) {
            add(
                com.example.ui.components.ShareCardSection(
                    label = AppLocalization.get("translation_btn", language),
                    body = entry.translationText,
                    isRtl = language == AppLanguage.URDU || language == AppLanguage.ARABIC
                )
            )
        }
        val ctxText = item.islamicContext.get(language)
        if (ctxText.isNotBlank()) {
            add(
                com.example.ui.components.ShareCardSection(
                    label = item.topicTag.get(language),
                    body = ctxText,
                    isRtl = language == AppLanguage.URDU || language == AppLanguage.ARABIC
                )
            )
        }
    }
    com.example.ui.components.VisualCardShareEngine.shareVisualCard(
        context = context,
        spec = com.example.ui.components.ShareCardSpec(
            artworkRes = shifaArtworkRes,
            badgeText = item.topicTag.get(language),
            title = item.title.get(language),
            subtitle = entry.surahLabel ?: item.narrator.ifBlank { null },
            arabicText = entry.arabicText.ifBlank { null },
            sections = cardSections,
            referenceText = item.primaryReference.bookAndNumber,
            footerAppName = AppLocalization.get("app_name", language),
            language = language
        ),
        chooserTitle = item.title.get(language)
    )
}

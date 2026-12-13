package com.example.ui.screens.sins

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.sins.RepentanceTopic
import com.example.data.sins.SinsEncyclopediaRepository
import com.example.localization.AppLocalization
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.resolveArabicFontFamily

@Composable
fun SinsRepentanceView(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val settings = LocalAppSettings.current
    val arabicFamily = resolveArabicFontFamily(settings.arabicFontOption)

    val topics = remember {
        SinsEncyclopediaRepository.getRepentanceTopics(context)
    }
    var expandedTopicId by remember { mutableStateOf(topics.firstOrNull()?.id) }

    val openUrlSafe: (String) -> Unit = { url ->
        runCatching { uriHandler.openUri(url) }
    }

    com.example.ui.components.LessonReaderBackdrop(
        artworkRes = com.example.R.drawable.img_edu_tawbah_repentance_3d,
        modifier = modifier
    ) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("sins_repentance_list")
    ) {
        // Mercy & Hope Hero Banner (Surah Az-Zumar 39:53)
        item(key = "mercy_hero") {
            com.example.ui.components.LessonArtworkHero(
                artworkRes = com.example.R.drawable.img_edu_tawbah_repentance_3d,
                title = AppLocalization.get("sins_repentance_banner_title", language),
                subtitle = AppLocalization.get("sins_repentance_banner_sub", language),
                language = language,
                testTag = "sins_repentance_hero",
                footerContent = {
                    Text(
                        text = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = arabicFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 19.sp,
                            lineHeight = 34.sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = TextAlign.Right
                        ),
                        color = androidx.compose.ui.graphics.Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )
        }

        items(items = topics, key = { it.id }) { topic ->
            val isExpanded = expandedTopicId == topic.id
            RepentanceTopicCard(
                topic = topic,
                language = language,
                expanded = isExpanded,
                onToggle = {
                    expandedTopicId = if (isExpanded) null else topic.id
                },
                onOpenUrl = openUrlSafe
            )
        }

        item(key = "repentance_bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepentanceTopicCard(
    topic: RepentanceTopic,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.NoorWarmPearl),
        border = BorderStroke(
            1.2.dp,
            com.example.ui.theme.NoorChampagneGold.copy(alpha = if (expanded) 0.92f else 0.78f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("repentance_topic_card_${topic.id}")
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = com.example.ui.theme.NoorWarmPearl,
            contentColor = com.example.ui.theme.NoorTextOnLight,
            border = BorderStroke(1.dp, com.example.ui.theme.NoorChampagneGold.copy(alpha = 0.78f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clickable(onClick = onToggle)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    val topicArtRes = remember(topic.id, topic.order) {
                        com.example.ui.components.LessonArtworkRegistry.forRepentanceTopic(topic.id, topic.order)
                    }
                    Box(contentAlignment = Alignment.BottomEnd) {
                        com.example.ui.components.LessonArtworkThumbnail(
                            artworkRes = topicArtRes,
                            contentDescription = topic.title.get(language),
                            width = 58.dp,
                            height = 46.dp
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = com.example.ui.theme.NoorChampagneGold,
                            modifier = Modifier.padding(2.dp)
                        ) {
                            Text(
                                text = "${topic.order}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = androidx.compose.ui.graphics.Color.Black,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = topic.title.get(language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = androidx.compose.ui.graphics.Color.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = topic.summary.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.NoorTextSecondaryOnLight,
                            maxLines = if (expanded) 4 else 2
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = com.example.ui.theme.NoorTextSecondaryOnLight
                    )
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    // Lazy evidence resolution only when expanded (4GB RAM friendly)
                    val quranCitations = remember(topic.id) {
                        SinsEncyclopediaRepository.getQuranCitations(context, topic.quranRefSpecs)
                    }
                    val hadithCitations = remember(topic.id) {
                        SinsEncyclopediaRepository.getHadithCitations(context, topic.hadithIds)
                    }
                    val steps = topic.actionSteps.get(language)
                    val expandedArtRes = remember(topic.id, topic.order) {
                        com.example.ui.components.LessonArtworkRegistry.forRepentanceTopic(topic.id, topic.order)
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                    ) {
                        com.example.ui.components.NoorGoldOrnamentalDivider()

                        com.example.ui.components.LessonInlineChapterIllustration(
                            artworkRes = expandedArtRes,
                            contentDescription = topic.title.get(language),
                            badgeText = "#${topic.order}",
                            height = 144.dp
                        )

                        Text(
                            text = topic.detailedGuidance.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = com.example.ui.theme.NoorTextOnLight
                        )

                        if (steps.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = androidx.compose.ui.graphics.Color(0xFFDFD6C3),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    steps.forEachIndexed { idx, step ->
                                        Row(verticalAlignment = Alignment.Top) {
                                            Text(
                                                text = "${idx + 1}. ",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = androidx.compose.ui.graphics.Color.Black
                                            )
                                            Text(
                                                text = step,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = com.example.ui.theme.NoorTextOnLight,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        quranCitations.forEach { citation ->
                            SinQuranCitationCard(
                                citation = citation,
                                language = language,
                                onOpenUrl = onOpenUrl
                            )
                        }

                        hadithCitations.forEach { hadith ->
                            SinHadithCitationCard(
                                citation = hadith,
                                language = language,
                                onOpenUrl = onOpenUrl
                            )
                        }

                        if (topic.sourceLinks.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                topic.sourceLinks.forEachIndexed { idx, link ->
                                    AssistChip(
                                        onClick = { onOpenUrl(link.url) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = androidx.compose.ui.graphics.Color(0xFFDFD6C3),
                                            labelColor = androidx.compose.ui.graphics.Color.Black,
                                            trailingIconContentColor = androidx.compose.ui.graphics.Color.Black
                                        ),
                                        label = { Text(link.title, style = MaterialTheme.typography.labelMedium) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = link.title,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        },
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("repentance_source_${topic.id}_$idx")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

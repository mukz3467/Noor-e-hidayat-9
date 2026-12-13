package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.components.NoorLuxuryHorizontalButtonCard
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.NoorWarmPearlCanvas

data class MoreHubItem(
    val id: String,
    val titleKey: String,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int,
    val category: String,
    val testTag: String
)

@Composable
fun MoreHubScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    // Strictly unique Islamic Hub options (zero overlap with HomeScreen or Bottom Nav tabs)
    val pairedRows = listOf(
        MoreHubItem("hadith", "hadith", Icons.Default.CollectionsBookmark, R.drawable.img_btn_hadith_3d, "Authentic Collections", "hub_item_hadith") to
            MoreHubItem("tasbeeh", "tasbeeh", Icons.Default.Fingerprint, R.drawable.img_btn_tasbeeh_3d, "Daily Dhikr", "hub_item_tasbeeh"),
        MoreHubItem("zakat", "zakat", Icons.Default.Calculate, R.drawable.img_btn_zakat_3d, "Wealth & Nisab", "hub_item_zakat") to
            MoreHubItem("ramadan_companion", "ramadan_companion", Icons.Default.NightsStay, R.drawable.img_btn_ramadan_3d, "Fasting & Worship", "hub_item_ramadan"),
        MoreHubItem("seerah", "seerah", Icons.Default.HistoryEdu, R.drawable.img_ott_seerah_madinah, "Prophetic Biography", "hub_item_seerah") to
            MoreHubItem("missed_salah", "missed_salah_tracker", Icons.Default.EventAvailable, R.drawable.img_btn_missed_salah_3d, "Private Qada Tracker", "hub_item_missed_salah"),
        MoreHubItem("stories_prophets", "stories_of_prophets", Icons.Default.AutoStories, R.drawable.img_ott_stories_prophets, "25 Quranic Prophets", "hub_item_stories_prophets") to
            MoreHubItem("shifa_ruqyah", "shifa_ruqyah", Icons.Default.Healing, R.drawable.img_btn_shifa_3d, "Quranic Healing & Sunnah", "hub_item_shifa_ruqyah")
    )
    val featuredBottomItem = MoreHubItem(
        id = "sins_encyclopedia",
        titleKey = "sins_encyclopedia",
        icon = Icons.Default.Gavel,
        imageRes = R.drawable.img_btn_sins_3d,
        category = "Major & Minor Sins, Repentance",
        testTag = "hub_item_sins_encyclopedia"
    )

    val hubTitle = when (language) {
        AppLanguage.URDU -> "اسلامی خصوصیات"
        AppLanguage.ARABIC -> "المكتبة الإسلامية"
        AppLanguage.HINDI -> "इस्लामी सुविधाएं"
        AppLanguage.ENGLISH -> "Islamic Hub"
    }

    Scaffold(
        containerColor = NoorWarmPearlCanvas,
        topBar = {
            NoorTopBar(
                title = hubTitle,
                language = language,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NoorWarmPearlCanvas)
        ) {
            val verticalPad = 6.dp
            val rowGap = 7.dp
            val totalRows = pairedRows.size + 1
            val rowHeight = ((maxHeight - (verticalPad * 2) - (rowGap * (totalRows - 1))) / totalRows.toFloat())
                .coerceAtLeast(86.dp)

            Column(
                verticalArrangement = Arrangement.spacedBy(rowGap),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = verticalPad)
                    .testTag("more_hub_grid")
            ) {
                pairedRows.forEach { (leftItem, rightItem) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight)
                    ) {
                        NoorLuxuryHorizontalButtonCard(
                            title = AppLocalization.get(leftItem.titleKey, language),
                            icon = leftItem.icon,
                            imageRes = leftItem.imageRes,
                            onClick = { onNavigate(leftItem.id) },
                            testTag = leftItem.testTag,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        NoorLuxuryHorizontalButtonCard(
                            title = AppLocalization.get(rightItem.titleKey, language),
                            icon = rightItem.icon,
                            imageRes = rightItem.imageRes,
                            onClick = { onNavigate(rightItem.id) },
                            testTag = rightItem.testTag,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }

                // Full-width 5th row spanning both columns so there is zero empty corner or bottom gap
                NoorLuxuryHorizontalButtonCard(
                    title = AppLocalization.get(featuredBottomItem.titleKey, language),
                    icon = featuredBottomItem.icon,
                    imageRes = featuredBottomItem.imageRes,
                    onClick = { onNavigate(featuredBottomItem.id) },
                    isHighlighted = true,
                    testTag = featuredBottomItem.testTag,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                )
            }
        }
    }
}

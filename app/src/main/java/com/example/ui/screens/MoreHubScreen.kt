package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.ui.theme.NoorMidnightBlue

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
    val items = listOf(
        MoreHubItem("hadith", "hadith", Icons.Default.CollectionsBookmark, R.drawable.img_btn_hadith_3d, "Authentic Collections", "hub_item_hadith"),
        MoreHubItem("tasbeeh", "tasbeeh", Icons.Default.Fingerprint, R.drawable.img_btn_tasbeeh_3d, "Daily Dhikr", "hub_item_tasbeeh"),
        MoreHubItem("zakat", "zakat", Icons.Default.Calculate, R.drawable.img_btn_zakat_3d, "Wealth & Nisab", "hub_item_zakat"),
        MoreHubItem("ramadan_companion", "ramadan_companion", Icons.Default.NightsStay, R.drawable.img_btn_ramadan_3d, "Fasting & Worship", "hub_item_ramadan"),
        MoreHubItem("seerah", "seerah", Icons.Default.HistoryEdu, R.drawable.img_ott_seerah_madinah, "Prophetic Biography", "hub_item_seerah"),
        MoreHubItem("missed_salah", "missed_salah_tracker", Icons.Default.EventAvailable, R.drawable.img_btn_missed_salah_3d, "Private Qada Tracker", "hub_item_missed_salah"),
        MoreHubItem("stories_prophets", "stories_of_prophets", Icons.Default.AutoStories, R.drawable.img_ott_stories_prophets, "25 Quranic Prophets", "hub_item_stories_prophets"),
        MoreHubItem("shifa_ruqyah", "shifa_ruqyah", Icons.Default.Healing, R.drawable.img_btn_shifa_3d, "Quranic Healing & Sunnah", "hub_item_shifa_ruqyah"),
        MoreHubItem("sins_encyclopedia", "sins_encyclopedia", Icons.Default.Gavel, R.drawable.img_btn_sins_3d, "Major & Minor Sins, Repentance", "hub_item_sins_encyclopedia")
    )

    val hubTitle = when (language) {
        AppLanguage.URDU -> "اسلامی خصوصیات"
        AppLanguage.ARABIC -> "المكتبة الإسلامية"
        AppLanguage.HINDI -> "इस्लामी सुविधाएं"
        AppLanguage.ENGLISH -> "Islamic Hub"
    }

    Scaffold(
        containerColor = NoorMidnightBlue,
        topBar = {
            NoorTopBar(
                title = hubTitle,
                language = language,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NoorMidnightBlue)
                .testTag("more_hub_grid")
        ) {
            items(items) { item ->
                val titleText = AppLocalization.get(item.titleKey, language)
                NoorLuxuryHorizontalButtonCard(
                    title = titleText,
                    icon = item.icon,
                    imageRes = item.imageRes,
                    onClick = { onNavigate(item.id) },
                    testTag = item.testTag,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

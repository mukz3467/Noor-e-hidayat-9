package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.location.AppLocationManager
import com.example.data.model.AppLanguage
import com.example.data.repository.IslamicCalendarRepository
import com.example.data.repository.PrayerCalculator
import com.example.localization.AppLocalization
import com.example.ui.components.MutedLoopingHeaderVideo
import com.example.ui.components.NoorBrandHeaderBanner
import com.example.ui.components.NoorGoldOrnamentalDivider
import com.example.ui.components.NoorLuxuryHorizontalButtonCard
import com.example.ui.components.NoorLuxuryPillButton
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorIslamicGreenDeep
import com.example.ui.theme.NoorMidnightBlue
import com.example.ui.theme.NoorMidnightBlueDeep
import com.example.ui.theme.NoorRoyalTeal
import com.example.ui.theme.NoorRoyalTealDeep
import com.example.ui.theme.NoorSilverGray
import com.example.ui.theme.NoorTextOnDark
import com.example.ui.theme.NoorTextOnLight
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.QuranNaskhFontFamily
import java.util.Calendar
import java.util.TimeZone

private data class HomeFeatureBoxItem(
    val title: String,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int,
    val testTag: String,
    val isPrimaryAccent: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    language: AppLanguage,
    onNavigateToQuran: () -> Unit,
    onNavigateToLive: () -> Unit,
    onNavigateToLectures: (String?) -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToMoreHub: () -> Unit,
    onNavigateToPrayerTimes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHuqooqAcademy: () -> Unit = {},
    onNavigateToBusinessAcademy: () -> Unit = {},
    onNavigateToAsmaUlHusna: () -> Unit = {},
    onLanguageChanged: (AppLanguage) -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AppLocationManager.initializeAndRefreshIfPermitted(context)
        PrayerCalculator.init(context)
        IslamicCalendarRepository.init(context)
    }

    val userLocation by AppLocationManager.currentLocation.collectAsState()
    val calcConfig by PrayerCalculator.calcConfig.collectAsState()
    val convention by IslamicCalendarRepository.calendarConvention.collectAsState()
    val manualOffset by IslamicCalendarRepository.manualAdjustmentDays.collectAsState()
    val appSettings = com.example.ui.theme.LocalAppSettings.current

    val schedule = remember(userLocation, calcConfig) {
        PrayerCalculator.calculatePrayerTimes(
            latitude = userLocation.latitude,
            longitude = userLocation.longitude,
            method = calcConfig.method,
            asrJuristic = calcConfig.asrJuristic,
            adjustments = calcConfig.adjustments,
            highLatitudeRule = calcConfig.highLatitudeRule,
            cityName = userLocation.cityName,
            timeZoneId = userLocation.timeZoneId,
            customParams = calcConfig.customParams
        )
    }

    val hijriDate = remember(userLocation.timeZoneId, convention, manualOffset) {
        val localCal = Calendar.getInstance(TimeZone.getTimeZone(userLocation.timeZoneId))
        IslamicCalendarRepository.getHijriDate(localCal, manualOffset, convention)
    }

    // Exact 8 feature boxes arranged in 4 rows x 2 columns (sleek gold-bordered horizontal Royal Teal cards)
    val featureRows = listOf(
        // Row 1: Al-Quran | Live Makkah & Madinah
        HomeFeatureBoxItem(
            title = AppLocalization.get("quran", language),
            icon = Icons.Default.MenuBook,
            imageRes = R.drawable.img_btn_quran_3d,
            testTag = "main_option_quran",
            isPrimaryAccent = true,
            onClick = onNavigateToQuran
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("live_stream", language),
            icon = Icons.Default.LiveTv,
            imageRes = R.drawable.img_btn_live_harameyn_3d,
            testTag = "main_option_live",
            onClick = onNavigateToLive
        ),
        // Row 2: Islamic Lectures | Quran Learning
        HomeFeatureBoxItem(
            title = AppLocalization.get("lectures", language),
            icon = Icons.Default.PlayCircleOutline,
            imageRes = R.drawable.img_ott_ulma_minbar,
            testTag = "main_option_lectures",
            onClick = { onNavigateToLectures(null) }
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("learning", language),
            icon = Icons.Default.School,
            imageRes = R.drawable.img_btn_quran_learning_3d,
            testTag = "main_option_learning",
            onClick = onNavigateToLearning
        ),
        // Row 3: Islami Business Course | Huqooq-ul-Ibad Academy
        HomeFeatureBoxItem(
            title = AppLocalization.get("home_box_business_course", language),
            icon = Icons.Default.Storefront,
            imageRes = R.drawable.img_business_academy_hero,
            testTag = "main_option_business_course",
            onClick = onNavigateToBusinessAcademy
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("huqooq_academy", language),
            icon = Icons.Default.Handshake,
            imageRes = R.drawable.img_huqooq_academy_hero,
            testTag = "main_option_huqooq_academy",
            onClick = onNavigateToHuqooqAcademy
        ),
        // Row 4: More | Settings
        HomeFeatureBoxItem(
            title = AppLocalization.get("home_box_more", language),
            icon = Icons.Default.Widgets,
            imageRes = R.drawable.img_btn_more_3d,
            testTag = "more_options_card",
            onClick = onNavigateToMoreHub
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("home_box_settings", language),
            icon = Icons.Default.Settings,
            imageRes = R.drawable.img_btn_settings_3d,
            testTag = "main_option_settings",
            onClick = onNavigateToSettings
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NoorMidnightBlue)
            .statusBarsPadding()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(top = 10.dp, bottom = 22.dp)
    ) {
        // 1. Exact Reference Top Brand Header Bar (Royal Teal + Champagne Gold Border + Mosque Dome Emblem)
        item {
            NoorBrandHeaderBanner(
                language = language,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // 2. Framed Champagne Gold Kaaba & Madinah Video Banner (Offline Looping Video + 99 Names of Allah Medallion)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NoorMidnightBlueDeep),
                border = BorderStroke(1.4.dp, NoorChampagneGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(192.dp)
                    .testTag("home_header")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_kaaba_header),
                        contentDescription = "Holy Kaaba, Makkah",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("home_header_image")
                    )
                    MutedLoopingHeaderVideo(
                        contentDescriptionText = "Makkah and Madinah ambient header video",
                        posterDrawableRes = R.drawable.img_kaaba_header,
                        videoRawResId = R.raw.harameyn_header_loop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle lower edge scrim ONLY so Kaaba & Madinah stay bright and crystal clear
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.42f)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        NoorMidnightBlue.copy(alpha = 0.78f),
                                        NoorMidnightBlueDeep.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    val cityDisplay = remember(userLocation, language) {
                        AppLocationManager.localizedCityDisplay(userLocation, language)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NoorMidnightBlue.copy(alpha = 0.80f),
                        border = BorderStroke(0.9.dp, NoorChampagneGold.copy(alpha = 0.72f)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${hijriDate.formatted(language)} • $cityDisplay",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = NoorChampagneGoldBright,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    // Sculpted 3D circular "Names of Allah" medallion anchored at top-right of Header
                    HomeAsmaCircleButton(
                        language = language,
                        onClick = onNavigateToAsmaUlHusna,
                        modifier = Modifier
                            .align(AbsoluteAlignment.TopRight)
                            .padding(10.dp)
                    )
                }
            }
        }

        // 3. Prayer Times Luxury Bar — Exact Royal Teal surface + Champagne Gold border + Islamic Green icon badge
        if (appSettings.showHomePrayerCard) {
            item {
                Card(
                    onClick = onNavigateToPrayerTimes,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = NoorRoyalTeal,
                        contentColor = NoorTextOnDark
                    ),
                    border = BorderStroke(1.3.dp, NoorChampagneGold),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("home_prayer_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(NoorRoyalTeal, NoorRoyalTealDeep, NoorMidnightBlue)
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NoorIslamicGreen)
                                    .border(
                                        width = 1.dp,
                                        color = NoorChampagneGold,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = AppLocalization.get("prayer_times", language),
                                    tint = NoorChampagneGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${AppLocalization.get("dhuhr", language)}: ${schedule.dhuhr}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = NoorTextOnDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${AppLocalization.get("fajr", language)} ${schedule.fajr} • ${AppLocalization.get("asr", language)} ${schedule.asr} • ${AppLocalization.get("maghrib", language)} ${schedule.maghrib}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = NoorSilverGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = AppLocalization.get("prayer_times", language),
                            tint = NoorChampagneGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 4. Two-Column × Four-Row Exact Reference Horizontal Gold-Bordered Luxury Buttons (8 Boxes)
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("home_feature_grid")
            ) {
                featureRows.forEach { (leftBox, rightBox) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max)
                    ) {
                        NoorLuxuryHorizontalButtonCard(
                            title = leftBox.title,
                            icon = leftBox.icon,
                            imageRes = leftBox.imageRes,
                            onClick = leftBox.onClick,
                            isHighlighted = leftBox.isPrimaryAccent,
                            testTag = leftBox.testTag,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        NoorLuxuryHorizontalButtonCard(
                            title = rightBox.title,
                            icon = rightBox.icon,
                            imageRes = rightBox.imageRes,
                            onClick = rightBox.onClick,
                            isHighlighted = rightBox.isPrimaryAccent,
                            testTag = rightBox.testTag,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        // 5. Signature Warm Pearl "Quran Kareem" Card (1-to-1 Reference Match: Bismillah + Gold Divider + Translation & Tafseer Pill Buttons)
        item {
            Spacer(modifier = Modifier.height(12.dp))
            HomeQuranKareemReferenceCard(
                language = language,
                onOpenQuran = onNavigateToQuran,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        }
    }
}

@Composable
private fun HomeQuranKareemReferenceCard(
    language: AppLanguage,
    onOpenQuran: () -> Unit,
    modifier: Modifier = Modifier
) {
    val headerTitle = when (language) {
        AppLanguage.URDU -> "قرآن کریم"
        AppLanguage.ARABIC -> "القرآن الكريم"
        AppLanguage.HINDI -> "क़ुरआन करीम"
        AppLanguage.ENGLISH -> "Quran Kareem"
    }
    val bismillahTranslation = when (language) {
        AppLanguage.URDU -> "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔"
        AppLanguage.ARABIC -> "سورة الفاتحة — آية ١"
        AppLanguage.HINDI -> "अल्लाह के नाम से जो अत्यन्त कृपाशील, परम दयावान है।"
        AppLanguage.ENGLISH -> "“In the name of Allah,\nthe Most Gracious, the Most Merciful.”"
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NoorRoyalTeal),
        border = BorderStroke(1.4.dp, NoorChampagneGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_quran_kareem_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Royal Teal Header Bar with 3D Quran Icon + Champagne Gold Title + Chevron
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(NoorMidnightBlue, NoorRoyalTeal, NoorMidnightBlue)
                        )
                    )
                    .clickable(onClick = onOpenQuran)
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NoorMidnightBlueDeep)
                        .border(1.dp, NoorChampagneGold, RoundedCornerShape(10.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_btn_quran_3d),
                        contentDescription = headerTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = if (language == AppLanguage.ENGLISH) FontFamily.Serif else MaterialTheme.typography.titleMedium.fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = NoorChampagneGold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = headerTitle,
                    tint = NoorChampagneGold,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Inner Warm Pearl (#E8E1D2) Reading Surface framed in Champagne Gold
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NoorWarmPearl,
                border = BorderStroke(1.2.dp, NoorChampagneGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = 26.sp,
                            lineHeight = 44.sp,
                            fontWeight = FontWeight.Normal,
                            textDirection = TextDirection.Rtl
                        ),
                        color = NoorTextOnLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    NoorGoldOrnamentalDivider(
                        modifier = Modifier.padding(vertical = 10.dp)
                    )

                    val isUrduTrans = language == AppLanguage.URDU
                    Text(
                        text = bismillahTranslation,
                        style = if (isUrduTrans) {
                            com.example.ui.theme.urduTextStyle(
                                base = MaterialTheme.typography.bodyLarge,
                                fontSizeSp = 15f,
                                lineHeightMultiplier = 2.0f,
                                forceRtl = true
                            )
                        } else {
                            MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            )
                        },
                        color = NoorTextOnLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        NoorLuxuryPillButton(
                            label = AppLocalization.get("translation_btn", language),
                            icon = Icons.Default.Translate,
                            onClick = onOpenQuran,
                            testTag = "home_quran_translation_btn",
                            modifier = Modifier.weight(1f)
                        )
                        NoorLuxuryPillButton(
                            label = AppLocalization.get("tafseer_btn", language),
                            icon = Icons.Default.AutoStories,
                            onClick = onOpenQuran,
                            testTag = "home_quran_tafseer_btn",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeAsmaCircleButton(
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val countBadge = when (language) {
        AppLanguage.ARABIC -> "٩٩"
        else -> "99"
    }
    val buttonLabel = when (language) {
        AppLanguage.ENGLISH -> "Names\nof Allah"
        AppLanguage.URDU -> "اللہ کے\nنام"
        AppLanguage.ARABIC -> "أسماء\nالله"
        AppLanguage.HINDI -> "अल्लाह\nके नाम"
    }
    val labelShadow = Shadow(
        color = NoorMidnightBlueDeep.copy(alpha = 0.92f),
        offset = Offset(0f, 1.5f),
        blurRadius = 4f
    )
    val countStyle = when (language) {
        AppLanguage.ARABIC -> MaterialTheme.typography.labelSmall.copy(
            fontFamily = QuranNaskhFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 12.sp,
            shadow = labelShadow
        )
        else -> MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.5.sp,
            lineHeight = 11.5.sp,
            shadow = labelShadow
        )
    }
    val labelStyle = when (language) {
        AppLanguage.URDU -> com.example.ui.theme.urduTextStyle(
            base = MaterialTheme.typography.labelSmall.copy(shadow = labelShadow),
            fontSizeSp = 10.5f,
            lineHeightMultiplier = 1.55f,
            forceRtl = true
        )
        AppLanguage.ARABIC -> MaterialTheme.typography.labelSmall.copy(
            fontFamily = QuranNaskhFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            shadow = labelShadow
        )
        AppLanguage.HINDI -> MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            lineHeight = 12.sp,
            shadow = labelShadow
        )
        AppLanguage.ENGLISH -> MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            shadow = labelShadow
        )
    }

    // Sculpted 3D Champagne Gold & Islamic Green medallion anchored at top-right of Header
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(NoorChampagneGoldBright, NoorChampagneGold, NoorIslamicGreenDeep),
                    start = Offset(0f, 0f),
                    end = Offset(180f, 180f)
                )
            )
            .padding(2.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = NoorIslamicGreen,
            contentColor = NoorTextOnDark,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_asma_ul_husna_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NoorIslamicGreen, NoorRoyalTeal, NoorMidnightBlue)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.45f)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NoorChampagneGoldBright.copy(alpha = 0.28f),
                                    NoorChampagneGold.copy(alpha = 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(1.5.dp)
                        .border(
                            width = 0.9.dp,
                            color = NoorChampagneGold.copy(alpha = 0.72f),
                            shape = CircleShape
                        )
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 5.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = countBadge,
                        style = countStyle,
                        color = NoorChampagneGoldBright,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.height(if (language == AppLanguage.URDU) 0.dp else 1.dp))
                    Text(
                        text = buttonLabel,
                        style = labelStyle,
                        color = NoorTextOnDark,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}

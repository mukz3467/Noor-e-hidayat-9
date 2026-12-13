package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.ui.components.NoorLuxuryHorizontalButtonCard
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
    onNavigateToQuran: () -> Unit = {},
    onNavigateToLive: () -> Unit,
    onNavigateToLectures: (String?) -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToMoreHub: () -> Unit = {},
    onNavigateToPrayerTimes: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToHuqooqAcademy: () -> Unit = {},
    onNavigateToBusinessAcademy: () -> Unit = {},
    onNavigateToAsmaUlHusna: () -> Unit = {},
    onNavigateToHajjUmrah: () -> Unit = {},
    onNavigateToCalendar: () -> Unit = {},
    onNavigateToMosqueFinder: () -> Unit = {},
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

    // 8 strictly unique Home options (zero overlap with Bottom Nav: Home, Quran, Islamic, Duas, Settings)
    val featureRows = listOf(
        // Row 1: Live Makkah & Madinah | Quran Learning
        HomeFeatureBoxItem(
            title = AppLocalization.get("live_stream", language),
            icon = Icons.Default.LiveTv,
            imageRes = R.drawable.img_btn_live_harameyn_3d,
            testTag = "main_option_live",
            isPrimaryAccent = true,
            onClick = onNavigateToLive
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("learning", language),
            icon = Icons.Default.School,
            imageRes = R.drawable.img_btn_quran_learning_3d,
            testTag = "main_option_learning",
            onClick = onNavigateToLearning
        ),
        // Row 2: Islamic Lectures | Huqooq-ul-Ibad Academy
        HomeFeatureBoxItem(
            title = AppLocalization.get("lectures", language),
            icon = Icons.Default.PlayCircleOutline,
            imageRes = R.drawable.img_ott_ulma_minbar,
            testTag = "main_option_lectures",
            onClick = { onNavigateToLectures(null) }
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("huqooq_academy", language),
            icon = Icons.Default.Handshake,
            imageRes = R.drawable.img_huqooq_academy_hero,
            testTag = "main_option_huqooq_academy",
            onClick = onNavigateToHuqooqAcademy
        ),
        // Row 3: Islami Business Course | Hajj & Umrah
        HomeFeatureBoxItem(
            title = AppLocalization.get("home_box_business_course", language),
            icon = Icons.Default.Storefront,
            imageRes = R.drawable.img_business_academy_hero,
            testTag = "main_option_business_course",
            onClick = onNavigateToBusinessAcademy
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("hajj_umrah_guide", language),
            icon = Icons.Default.Mosque,
            imageRes = R.drawable.img_btn_hajj_umrah_3d,
            testTag = "main_option_hajj_umrah",
            onClick = onNavigateToHajjUmrah
        ),
        // Row 4: Hijri Calendar | Masjid & Qibla Finder
        HomeFeatureBoxItem(
            title = AppLocalization.get("calendar", language),
            icon = Icons.Default.CalendarMonth,
            imageRes = R.drawable.img_btn_calendar_3d,
            testTag = "main_option_calendar",
            onClick = onNavigateToCalendar
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("mosque_and_qibla_finder", language),
            icon = Icons.Default.LocationSearching,
            imageRes = R.drawable.img_btn_mosque_finder_3d,
            testTag = "main_option_mosque_finder",
            onClick = onNavigateToMosqueFinder
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NoorMidnightBlue)
    ) {
        val videoHeight = (maxHeight * 0.36f).coerceIn(252.dp, 340.dp)
        val prayerReserve = if (appSettings.showHomePrayerCard) 88.dp else 0.dp
        val rowHeight = ((maxHeight - videoHeight - prayerReserve - 42.dp) / 4f).coerceIn(92.dp, 134.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(NoorMidnightBlue)
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            // 1. Large Edge-to-Edge Makkah & Madinah Looping Video Header (Offline MP4 + 99 Names of Allah Medallion)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_header")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(videoHeight)
                            .background(NoorMidnightBlueDeep)
                    ) {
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
                        // Subtle lower-edge vignette so Kaaba & Madinah stay bright and vivid while title/date stay crisp
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.44f)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            NoorMidnightBlue.copy(alpha = 0.68f),
                                            NoorMidnightBlue.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )

                        val cityDisplay = remember(userLocation, language) {
                            AppLocationManager.localizedCityDisplay(userLocation, language)
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = AppLocalization.get("app_name", language),
                                style = if (language == AppLanguage.URDU) {
                                    MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = NoorChampagneGold
                                    )
                                } else {
                                    MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = NoorChampagneGold,
                                        fontSize = 26.sp,
                                        shadow = Shadow(
                                            color = NoorMidnightBlueDeep.copy(alpha = 0.9f),
                                            offset = Offset(0f, 1.5f),
                                            blurRadius = 6f
                                        )
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${hijriDate.formatted(language)} • $cityDisplay",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = NoorTextOnDark,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Sculpted 3D circular "Names of Allah" medallion (appears ONLY here)
                        HomeAsmaCircleButton(
                            language = language,
                            onClick = onNavigateToAsmaUlHusna,
                            modifier = Modifier
                                .align(AbsoluteAlignment.TopRight)
                                .statusBarsPadding()
                                .padding(12.dp)
                        )
                    }
                    // Luminous Champagne Gold hairline anchoring the large video header
                    HorizontalDivider(
                        thickness = 1.4.dp,
                        color = NoorChampagneGold
                    )
                }
            }

            // 2. Prayer Times Live Card (appears ONLY here — tight spacing to eliminate empty gaps)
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
                            .padding(horizontal = 12.dp, vertical = 9.dp)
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

            // 3. Two-Column × Four-Row Strictly Unique Home Feature Buttons (Dynamically Filling Full Viewport)
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                        .testTag("home_feature_grid")
                ) {
                    featureRows.forEach { (leftBox, rightBox) ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeight)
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

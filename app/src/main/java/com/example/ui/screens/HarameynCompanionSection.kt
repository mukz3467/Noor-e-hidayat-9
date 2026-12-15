package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.repository.HarameynLocation
import com.example.data.repository.PrayerCalculator
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorPureBlack
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlBorder
import com.example.ui.theme.NoorWarmPearlElevated
import com.example.ui.theme.QuranNaskhFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private const val MAKKAH_LAT = 21.4225
private const val MAKKAH_LON = 39.8262
private const val MADINAH_LAT = 24.4672
private const val MADINAH_LON = 39.6111
private const val HARAMEYN_TIMEZONE_ID = "Asia/Riyadh"

/**
 * Companion section displayed beneath the Live Makkah & Madinah player so the screen
 * stays balanced and purposeful with real Umm al-Qura Haram prayer timings, local Saudi time,
 * and authentic Masnoon Dhikr & Sahih Hadith virtues for the active Haram.
 */
@Composable
fun HarameynCompanionSection(
    location: HarameynLocation,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var clockTickMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            clockTickMs = System.currentTimeMillis()
        }
    }

    val isMakkah = location == HarameynLocation.MAKKAH
    val riyadhTz = remember { TimeZone.getTimeZone(HARAMEYN_TIMEZONE_ID) }
    val riyadhCalendar = remember(clockTickMs) {
        Calendar.getInstance(riyadhTz).apply { timeInMillis = clockTickMs }
    }

    val localTimeFormatted = remember(clockTickMs) {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US).apply { timeZone = riyadhTz }
        sdf.format(riyadhCalendar.time)
    }

    val schedule = remember(location, clockTickMs / 60_000L) {
        PrayerCalculator.calculatePrayerTimes(
            latitude = if (isMakkah) MAKKAH_LAT else MADINAH_LAT,
            longitude = if (isMakkah) MAKKAH_LON else MADINAH_LON,
            calendar = riyadhCalendar,
            method = PrayerCalculator.CalculationMethod.UMM_AL_QURA,
            asrJuristic = PrayerCalculator.AsrJuristic.STANDARD,
            cityName = if (isMakkah) "Makkah" else "Madinah",
            timeZoneId = HARAMEYN_TIMEZONE_ID
        )
    }

    val nowMinutesOfDay = riyadhCalendar.get(Calendar.HOUR_OF_DAY) * 60 + riyadhCalendar.get(Calendar.MINUTE)
    val prayerSlots = remember(schedule, language) {
        listOf(
            HaramPrayerSlot(localizedPrayerName("fajr", language), schedule.fajr),
            HaramPrayerSlot(localizedPrayerName("dhuhr", language), schedule.dhuhr),
            HaramPrayerSlot(localizedPrayerName("asr", language), schedule.asr),
            HaramPrayerSlot(localizedPrayerName("maghrib", language), schedule.maghrib),
            HaramPrayerSlot(localizedPrayerName("isha", language), schedule.isha)
        )
    }
    val nextPrayerIndex = remember(prayerSlots, nowMinutesOfDay) {
        val idx = prayerSlots.indexOfFirst { slot ->
            parseTimeToMinutes(slot.time)?.let { it > nowMinutesOfDay } == true
        }
        if (idx >= 0) idx else 0
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("harameyn_companion_section")
    ) {
        // 1. Live Makkah / Madinah Local Clock + Umm al-Qura Prayer Timings Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NoorWarmPearl),
            border = BorderStroke(1.2.dp, NoorChampagneGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("harameyn_live_prayer_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NoorChampagneGold,
                            border = BorderStroke(1.dp, NoorIslamicGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mosque,
                                contentDescription = null,
                                tint = NoorPureBlack,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = haramMosqueTitle(isMakkah, language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = NoorPureBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = schedule.hijriDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = NoorPureBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Live Saudi Local Time Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NoorWarmPearlElevated,
                        border = BorderStroke(1.dp, NoorChampagneGold)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = NoorIslamicGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = localTimeFormatted,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = NoorPureBlack,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = NoorWarmPearlBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = haramPrayerHeading(isMakkah, language),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = NoorPureBlack
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    prayerSlots.forEachIndexed { index, slot ->
                        val isNext = index == nextPrayerIndex
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isNext) NoorChampagneGoldBright else NoorWarmPearlElevated,
                            border = BorderStroke(
                                width = if (isNext) 1.3.dp else 0.8.dp,
                                color = if (isNext) NoorIslamicGreen else NoorChampagneGold.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = slot.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.Bold,
                                        fontSize = if (language == AppLanguage.URDU) 10.sp else 11.sp
                                    ),
                                    color = NoorPureBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = slot.time.substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = NoorPureBlack,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Authentic Masnoon Dhikr & Sahih Virtue Card for Active Haram
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NoorWarmPearl),
            border = BorderStroke(1.2.dp, NoorChampagneGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("harameyn_sacred_dua_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = NoorIslamicGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = haramDuaHeading(isMakkah, language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = NoorPureBlack
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NoorWarmPearlElevated,
                    border = BorderStroke(1.dp, NoorChampagneGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = if (isMakkah) {
                                    "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ"
                                } else {
                                    "اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ وَّعَلٰى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلٰى إِبْرَاهِيمَ وَعَلٰى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ"
                                },
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 36.sp,
                                textAlign = TextAlign.Center,
                                color = NoorPureBlack,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = NoorWarmPearlBorder)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = haramDuaTranslation(isMakkah, language),
                            style = MaterialTheme.typography.bodySmall,
                            color = NoorPureBlack,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Authentic Hadith Virtue of Masjid al-Haram / Al-Masjid an-Nabawi
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NoorChampagneGold.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = haramVirtueHadith(isMakkah, language),
                        style = MaterialTheme.typography.bodySmall,
                        color = NoorPureBlack,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private data class HaramPrayerSlot(
    val label: String,
    val time: String
)

private fun parseTimeToMinutes(timeStr: String): Int? {
    val clean = timeStr.trim().uppercase(Locale.US)
    val isPm = clean.endsWith("PM")
    val isAm = clean.endsWith("AM")
    val digits = clean.replace("AM", "").replace("PM", "").trim()
    val parts = digits.split(":")
    if (parts.size < 2) return null
    var hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (isPm && hour < 12) hour += 12
    if (isAm && hour == 12) hour = 0
    return hour * 60 + minute
}

private fun haramMosqueTitle(isMakkah: Boolean, language: AppLanguage): String = when (language) {
    AppLanguage.URDU -> if (isMakkah) "مسجد الحرام، مکہ مکرمہ" else "مسجدِ نبوی ﷺ، مدینہ منورہ"
    AppLanguage.ARABIC -> if (isMakkah) "المسجد الحرام — مكة المكرمة" else "المسجد النبوي ﷺ — المدينة المنورة"
    AppLanguage.HINDI -> if (isMakkah) "मस्जिदुल हराम, मक्का मुकर्रमा" else "मस्जिदे नबवी ﷺ, मदीना मुनव्वरा"
    AppLanguage.ENGLISH -> if (isMakkah) "Masjid al-Haram, Makkah" else "Al-Masjid an-Nabawi, Madinah"
}

private fun haramPrayerHeading(isMakkah: Boolean, language: AppLanguage): String = when (language) {
    AppLanguage.URDU -> if (isMakkah) "آج کے اوقاتِ نماز (مکہ مکرمہ)" else "آج کے اوقاتِ نماز (مدینہ منورہ)"
    AppLanguage.ARABIC -> if (isMakkah) "مواقيت الصلاة اليوم في مكة" else "مواقيت الصلاة اليوم في المدينة"
    AppLanguage.HINDI -> if (isMakkah) "आज की नमाज़ का वक़्त (मक्का)" else "आज की नमाज़ का वक़्त (मदीना)"
    AppLanguage.ENGLISH -> if (isMakkah) "Today's Prayer Timings (Makkah)" else "Today's Prayer Timings (Madinah)"
}

private fun localizedPrayerName(key: String, language: AppLanguage): String = when (key) {
    "fajr" -> when (language) {
        AppLanguage.URDU -> "فجر"
        AppLanguage.ARABIC -> "الفجر"
        AppLanguage.HINDI -> "फ़ज्र"
        AppLanguage.ENGLISH -> "Fajr"
    }
    "dhuhr" -> when (language) {
        AppLanguage.URDU -> "ظہر"
        AppLanguage.ARABIC -> "الظهر"
        AppLanguage.HINDI -> "ज़ुहर"
        AppLanguage.ENGLISH -> "Dhuhr"
    }
    "asr" -> when (language) {
        AppLanguage.URDU -> "عصر"
        AppLanguage.ARABIC -> "العصر"
        AppLanguage.HINDI -> "अस्र"
        AppLanguage.ENGLISH -> "Asr"
    }
    "maghrib" -> when (language) {
        AppLanguage.URDU -> "مغرب"
        AppLanguage.ARABIC -> "المغرب"
        AppLanguage.HINDI -> "मग़रिब"
        AppLanguage.ENGLISH -> "Maghrib"
    }
    else -> when (language) {
        AppLanguage.URDU -> "عشاء"
        AppLanguage.ARABIC -> "العشاء"
        AppLanguage.HINDI -> "इशा"
        AppLanguage.ENGLISH -> "Isha"
    }
}

private fun haramDuaHeading(isMakkah: Boolean, language: AppLanguage): String = when (language) {
    AppLanguage.URDU -> if (isMakkah) "تلبیہ اور فضیلتِ مسجد الحرام" else "درودِ ابراہیمی اور فضیلتِ مسجدِ نبوی ﷺ"
    AppLanguage.ARABIC -> if (isMakkah) "التلبية وفضل المسجد الحرام" else "الصلاة الإبراهيمية وفضل المسجد النبوي"
    AppLanguage.HINDI -> if (isMakkah) "तलबिया और मस्जिदुल हराम की फ़ज़ीलत" else "दरूदे इब्राहीमी और मस्जिदे नबवी की फ़ज़ीलत"
    AppLanguage.ENGLISH -> if (isMakkah) "Talbiyah & Virtue of Masjid al-Haram" else "Durood & Virtue of Al-Masjid an-Nabawi"
}

private fun haramDuaTranslation(isMakkah: Boolean, language: AppLanguage): String = when (language) {
    AppLanguage.URDU -> if (isMakkah) {
        "میں حاضر ہوں اے اللہ! میں حاضر ہوں، میں حاضر ہوں تیرا کوئی شریک نہیں، میں حاضر ہوں۔ بے شک تمام تعریفیں، تمام نعمتیں اور بادشاہی تیرے ہی لیے ہے، تیرا کوئی شریک نہیں۔"
    } else {
        "اے اللہ! رحمت نازل فرما محمد ﷺ پر اور آلِ محمد ﷺ پر، جس طرح تو نے رحمت نازل فرمائی ابراہیم علیہ السلام پر اور آلِ ابراہیم پر، بے شک تو قابلِ تعریف اور بزرگی والا ہے۔"
    }
    AppLanguage.ARABIC -> if (isMakkah) {
        "تلبية الحج والعمرة المأثورة عن النبي ﷺ (صحيح البخاري 1549)."
    } else {
        "الصلاة الإبراهيمية المأثورة عن النبي ﷺ (صحيح البخاري 3370)."
    }
    AppLanguage.HINDI -> if (isMakkah) {
        "मैं हाज़िर हूँ ऐ अल्लाह! मैं हाज़िर हूँ, तेरा कोई शरीक नहीं। बेशक तमाम तारीफ़ें, नेमतें और बादशाही तेरे ही लिए है।"
    } else {
        "ऐ अल्लाह! मुहम्मद ﷺ और उनकी आल पर रहमत नाज़िल फ़रमा, जैसे तूने इब्राहीम अलैहिस्सलाम और उनकी आल पर रहमत नाज़िल फ़रमाई।"
    }
    AppLanguage.ENGLISH -> if (isMakkah) {
        "Here I am, O Allah, here I am. Here I am, You have no partner, here I am. Verily all praise, grace, and sovereignty belong to You; You have no partner. (Sahih al-Bukhari 1549)"
    } else {
        "O Allah, send blessings upon Muhammad ﷺ and upon the family of Muhammad, as You sent blessings upon Ibrahim and upon the family of Ibrahim; indeed, You are Praiseworthy and Glorious. (Sahih al-Bukhari 3370)"
    }
}

private fun haramVirtueHadith(isMakkah: Boolean, language: AppLanguage): String = when (language) {
    AppLanguage.URDU -> if (isMakkah) {
        "فضیلت: رسول اللہ ﷺ نے فرمایا: \"مسجد الحرام میں ایک نماز پڑھنا دوسری مساجد میں ایک لاکھ نمازوں سے افضل ہے۔\" (سنن ابن ماجہ 1406، مسند احمد)"
    } else {
        "فضیلت: رسول اللہ ﷺ نے فرمایا: \"میری اس مسجد (مسجدِ نبوی) میں ایک نماز پڑھنا مسجد الحرام کے سوا دیگر تمام مساجد کی ایک ہزار نمازوں سے بہتر ہے۔\" (صحیح بخاری 1190)"
    }
    AppLanguage.ARABIC -> if (isMakkah) {
        "قال رسول الله ﷺ: «صَلَاةٌ فِي الْمَسْجِدِ الْحَرَامِ أَفْضَلُ مِنْ مِائَةِ أَلْفِ صَلَاةٍ فِيمَا سِوَاهُ» (سنن ابن ماجه 1406)."
    } else {
        "قال رسول الله ﷺ: «صَلَاةٌ فِي مَسْجِدِي هَذَا خَيْرٌ مِنْ أَلْفِ صَلَاةٍ فِيمَا سِوَاهُ إِلَّا الْمَسْجِدَ الْحَرَامَ» (صحيح البخاري 1190)."
    }
    AppLanguage.HINDI -> if (isMakkah) {
        "फ़ज़ीलत: रसूलुल्लाह ﷺ ने फ़रमाया: \"मस्जिदुल हराम में एक नमाज़ दूसरी मस्जिदों की एक लाख नमाज़ों से अफ़ज़ल है।\" (सुनन इब्न माजा 1406)"
    } else {
        "फ़ज़ीलत: रसूलुल्लाह ﷺ ने फ़रमाया: \"मेरी इस मस्जिद (मस्जिदे नबवी) में एक नमाज़ मस्जिदुल हराम के अलावा दूसरी मस्जिदों की एक हज़ार नमाज़ों से बेहतर है।\" (सहीह बुख़ारी 1190)"
    }
    AppLanguage.ENGLISH -> if (isMakkah) {
        "Virtue: The Prophet ﷺ said: \"One prayer in Masjid al-Haram is better than one hundred thousand prayers elsewhere.\" (Sunan Ibn Majah 1406)"
    } else {
        "Virtue: The Prophet ﷺ said: \"One prayer in this mosque of mine is better than one thousand prayers in any other mosque, except Masjid al-Haram.\" (Sahih al-Bukhari 1190)"
    }
}

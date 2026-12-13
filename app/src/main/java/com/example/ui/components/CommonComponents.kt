package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import android.graphics.Bitmap
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorIslamicGreenDeep
import com.example.ui.theme.NoorMidnightBlue
import com.example.ui.theme.NoorMidnightBlueDeep
import com.example.ui.theme.NoorRoyalTeal
import com.example.ui.theme.NoorRoyalTealDeep
import com.example.ui.theme.NoorSilverGray
import com.example.ui.theme.NoorSlateBlue
import com.example.ui.theme.NoorTextOnDark
import com.example.ui.theme.NoorTextOnLight
import com.example.ui.theme.NoorWarmPearl

enum class NoorBottomTab(
    val id: String,
    val testTag: String,
    val icon: ImageVector
) {
    HOME("home", "bottom_nav_home", Icons.Default.Home),
    QURAN("quran", "bottom_nav_quran", Icons.Default.MenuBook),
    ISLAMIC("islamic", "bottom_nav_islamic", Icons.Default.Mosque),
    DUAS("duas", "bottom_nav_duas", Icons.Default.Star),
    SETTINGS("settings", "bottom_nav_settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoorTopBar(
    title: String,
    language: AppLanguage,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(NoorWarmPearl, NoorChampagneGoldBright.copy(alpha = 0.55f), NoorWarmPearl)
                )
            )
    ) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = if (language == AppLanguage.URDU) {
                        MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_bar_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                }
            },
            actions = actions,
            windowInsets = WindowInsets.statusBars
                .union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                titleContentColor = Color.Black,
                navigationIconContentColor = Color.Black,
                actionIconContentColor = Color.Black
            )
        )
        HorizontalDivider(
            thickness = 1.4.dp,
            color = NoorChampagneGold
        )
    }
}

/**
 * Signature reference brand header bar:
 * Royal Teal (#123E50) -> Midnight Blue (#101B35) rounded banner framed in Champagne Gold (#D6B66E)
 * with golden Mosque dome emblem, "Noor-e-Hidayat", and "— The Light of Guidance —".
 */
@Composable
fun NoorBrandHeaderBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val brandTitle = AppLocalization.get("app_name", language)
    val brandSubtitle = when (language) {
        AppLanguage.URDU -> "— ہدایت کا نور —"
        AppLanguage.ARABIC -> "— نور الهداية —"
        AppLanguage.HINDI -> "— मार्गदर्शन का प्रकाश —"
        AppLanguage.ENGLISH -> "— The Light of Guidance —"
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NoorWarmPearl,
        border = BorderStroke(1.3.dp, NoorChampagneGold),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("noor_brand_header_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(NoorWarmPearl, NoorChampagneGoldBright.copy(alpha = 0.55f), NoorWarmPearl)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Left: Golden Mosque Dome Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NoorIslamicGreen, NoorRoyalTealDeep)
                        )
                    )
                    .border(1.1.dp, NoorChampagneGold, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Mosque,
                    contentDescription = brandTitle,
                    tint = NoorChampagneGold,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Center: Pure Black Title + Subtitle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                Text(
                    text = brandTitle,
                    style = if (language == AppLanguage.URDU) {
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    } else {
                        MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            letterSpacing = 0.4.sp
                        )
                    },
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = brandSubtitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = if (language == AppLanguage.ENGLISH) FontFamily.Serif else FontFamily.Default,
                        fontStyle = if (language == AppLanguage.ENGLISH) FontStyle.Italic else FontStyle.Normal,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp
                    ),
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right: Subtle Golden Crescent Ornament balancing the emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NoorChampagneGoldBright.copy(alpha = 0.65f))
                    .border(1.dp, NoorChampagneGold, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.NightsStay,
                    contentDescription = null,
                    tint = NoorIslamicGreen,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

/**
 * Exact reference horizontal luxury feature button:
 * Royal Teal (#123E50) -> Midnight Blue (#101B35) gradient card framed in Champagne Gold (#D6B66E),
 * crisp 3D artwork/gold badge on the left, bold Warm Ivory title, and Champagne Gold chevron (>).
 */
@Composable
fun NoorLuxuryHorizontalButtonCard(
    title: String,
    icon: ImageVector,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    testTag: String = "luxury_feature_tile"
) {
    val activeLang = com.example.ui.theme.LocalAppSettings.current.language
    val isUrduTitle = activeLang == AppLanguage.URDU ||
        com.example.ui.theme.containsUrduScript(title)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = NoorWarmPearl,
            contentColor = Color.Black
        ),
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.2.dp,
            color = NoorChampagneGold.copy(alpha = if (isHighlighted) 0.98f else 0.85f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .heightIn(min = 82.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NoorWarmPearl,
                            if (isHighlighted) NoorChampagneGoldBright.copy(alpha = 0.65f) else Color(0xFFEEE7D8),
                            NoorWarmPearl
                        )
                    )
                )
        ) {
            // Subtle Champagne Gold top specular hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                NoorChampagneGold,
                                Color.Transparent
                            )
                        )
                    )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                // Left: Crisp 3D Artwork Medallion framed in Champagne Gold
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NoorMidnightBlueDeep)
                        .border(1.dp, NoorChampagneGold, RoundedCornerShape(12.dp))
                ) {
                    val ctx = LocalContext.current
                    val thumbRequest = remember(imageRes, ctx) {
                        ImageRequest.Builder(ctx)
                            .data(imageRes)
                            .size(192, 192)
                            .precision(Precision.INEXACT)
                            .bitmapConfig(Bitmap.Config.RGB_565)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = thumbRequest,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle golden icon badge at bottom-end of artwork
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(NoorIslamicGreen.copy(alpha = 0.92f))
                            .border(0.6.dp, NoorChampagneGold, RoundedCornerShape(5.dp))
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = NoorChampagneGoldBright,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Center: Pure Black Bold Title
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = if (isUrduTitle || activeLang == AppLanguage.ARABIC) {
                            MaterialTheme.typography.titleSmall.fontFamily
                        } else {
                            FontFamily.Serif
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isUrduTitle) 12.sp else 12.5.sp,
                        lineHeight = if (isUrduTitle) 19.sp else 15.5.sp
                    ),
                    color = Color.Black,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Right: Deep Islamic Green Chevron (>)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = NoorIslamicGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Exact Champagne Gold ornamental Islamic divider drawn between Arabic calligraphy and translation
 * inside Warm Pearl (#E8E1D2) Quran cards.
 */
@Composable
fun NoorGoldOrnamentalDivider(
    modifier: Modifier = Modifier,
    lineColor: Color = NoorChampagneGold
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = lineColor.copy(alpha = 0.78f),
            modifier = Modifier.weight(1f)
        )
        Canvas(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(width = 28.dp, height = 14.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val diamond = Path().apply {
                moveTo(cx, 1.dp.toPx())
                lineTo(cx + 6.dp.toPx(), cy)
                lineTo(cx, size.height - 1.dp.toPx())
                lineTo(cx - 6.dp.toPx(), cy)
                close()
            }
            drawPath(path = diamond, color = lineColor)
            drawPath(path = diamond, color = NoorIslamicGreen.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))
            drawCircle(color = lineColor, radius = 2.dp.toPx(), center = Offset(cx - 10.dp.toPx(), cy))
            drawCircle(color = lineColor, radius = 2.dp.toPx(), center = Offset(cx + 10.dp.toPx(), cy))
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = lineColor.copy(alpha = 0.78f),
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Exact glossy pill-shaped Islamic Green (#0F5D4E) button with Champagne Gold (#D6B66E) rim & icon,
 * matching the Translation & Tafseer buttons in the reference design.
 */
@Composable
fun NoorLuxuryPillButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "luxury_pill_btn"
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        colors = CardDefaults.cardColors(
            containerColor = NoorChampagneGold,
            contentColor = Color.Black
        ),
        border = BorderStroke(1.3.dp, NoorIslamicGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NoorChampagneGoldBright,
                            NoorChampagneGold
                        )
                    )
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NoorIslamicGreen,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 5-tab Warm Pearl & Champagne Gold bottom navigation bar with pure Black labels:
 * Home | Quran | Islamic | Duas | Settings
 */
@Composable
fun NoorLuxuryBottomNavBar(
    activeTab: NoorBottomTab,
    language: AppLanguage,
    onSelectTab: (NoorBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NoorWarmPearl,
        shadowElevation = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("noor_luxury_bottom_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(NoorWarmPearl, Color(0xFFDFD6C3))
                    )
                )
                .navigationBarsPadding()
        ) {
            // Continuous luminous Champagne Gold top rim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NoorChampagneGold.copy(alpha = 0.55f),
                                NoorChampagneGold,
                                NoorIslamicGreen.copy(alpha = 0.7f),
                                NoorChampagneGold,
                                NoorChampagneGold.copy(alpha = 0.55f)
                            )
                        )
                    )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                NoorBottomTab.entries.forEach { tab ->
                    val isSelected = tab == activeTab
                    val label = when (tab) {
                        NoorBottomTab.HOME -> when (language) {
                            AppLanguage.URDU -> "ہوم"
                            AppLanguage.ARABIC -> "الرئيسية"
                            AppLanguage.HINDI -> "होम"
                            AppLanguage.ENGLISH -> "Home"
                        }
                        NoorBottomTab.QURAN -> when (language) {
                            AppLanguage.URDU -> "قرآن"
                            AppLanguage.ARABIC -> "القرآن"
                            AppLanguage.HINDI -> "क़ुरआन"
                            AppLanguage.ENGLISH -> "Quran"
                        }
                        NoorBottomTab.ISLAMIC -> when (language) {
                            AppLanguage.URDU -> "اسلامی"
                            AppLanguage.ARABIC -> "إسلامي"
                            AppLanguage.HINDI -> "इस्लामी"
                            AppLanguage.ENGLISH -> "Islamic"
                        }
                        NoorBottomTab.DUAS -> when (language) {
                            AppLanguage.URDU -> "دعائیں"
                            AppLanguage.ARABIC -> "الأدعية"
                            AppLanguage.HINDI -> "दुआएं"
                            AppLanguage.ENGLISH -> "Duas"
                        }
                        NoorBottomTab.SETTINGS -> when (language) {
                            AppLanguage.URDU -> "ترتیبات"
                            AppLanguage.ARABIC -> "الإعدادات"
                            AppLanguage.HINDI -> "सेटिंग्स"
                            AppLanguage.ENGLISH -> "Settings"
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(NoorChampagneGoldBright, NoorChampagneGold)
                                            )
                                        )
                                        .border(
                                            width = 1.3.dp,
                                            color = NoorIslamicGreen,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 5.dp, horizontal = 4.dp)
                            .testTag(tab.testTag)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = label,
                                tint = if (isSelected) NoorIslamicGreen else Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = if (language == AppLanguage.URDU) 10.sp else 11.sp,
                                    lineHeight = if (language == AppLanguage.URDU) 15.sp else 13.sp
                                ),
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppDirectionProvider(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val direction = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        content()
    }
}

@Composable
fun FeatureCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTint: Color = NoorChampagneGold,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "feature_card"
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = NoorWarmPearl,
            contentColor = Color.Black
        ),
        border = BorderStroke(1.2.dp, NoorChampagneGold.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(NoorWarmPearl, Color(0xFFEEE7D8), NoorWarmPearl)
                    )
                )
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NoorIslamicGreen)
                    .border(
                        width = 1.dp,
                        color = NoorChampagneGold,
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = NoorIslamicGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Shared Champagne Gold primary action button colors ensuring crisp pure Black text.
 */
@Composable
fun noorIslamicGreenButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = NoorChampagneGold,
    contentColor = Color.Black,
    disabledContainerColor = Color(0xFFDFD6C3),
    disabledContentColor = Color.Black.copy(alpha = 0.55f)
)

/**
 * Shared Champagne Gold decorative border for cards, pills, and action buttons.
 */
fun noorGoldBorder(width: Dp = 1.2.dp, alpha: Float = 0.72f): BorderStroke =
    BorderStroke(width, NoorChampagneGold.copy(alpha = alpha))

/**
 * Shared selectable chip colors with pure Black labels on Warm Pearl / Champagne Gold containers.
 */
@Composable
fun noorSelectableChipColors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
    containerColor = NoorWarmPearl,
    labelColor = Color.Black,
    iconColor = NoorIslamicGreen,
    selectedContainerColor = NoorChampagneGold,
    selectedLabelColor = Color.Black,
    selectedLeadingIconColor = Color.Black,
    selectedTrailingIconColor = Color.Black
)

/**
 * Signals descendant reading components (e.g. DigitalBookComponents) that they are hosted
 * inside a light Warm Pearl (#E8E1D2) parchment surface so typography uses crisp dark ink.
 */
val LocalNoorWarmPearlReading = compositionLocalOf { false }

/**
 * Signature Noor-e-Hidayat Warm Pearl (#E8E1D2) parchment reading frame:
 * Outer Royal Teal (#123E50) bezel rimmed with Champagne Gold (#D6B66E),
 * framing an inner rounded Warm Pearl (#E8E1D2) reading sheet with crisp dark ink (#202923).
 * Used across all theoretical, study, Hadith, Dua, Academy, Seerah, Prophets, Hajj, Shifa,
 * Sins, Ramadan, and Fiqh reading views.
 */
@Composable
fun NoorWarmPearlReadingFrame(
    modifier: Modifier = Modifier,
    innerPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NoorRoyalTeal,
        border = BorderStroke(1.1.dp, NoorChampagneGold.copy(alpha = 0.85f)),
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NoorWarmPearl,
            contentColor = NoorTextOnLight,
            border = BorderStroke(0.9.dp, NoorChampagneGold.copy(alpha = 0.78f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.5.dp)
        ) {
            CompositionLocalProvider(
                LocalContentColor provides NoorTextOnLight,
                LocalNoorWarmPearlReading provides true
            ) {
                Column(
                    verticalArrangement = verticalArrangement,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                    content = content
                )
            }
        }
    }
}


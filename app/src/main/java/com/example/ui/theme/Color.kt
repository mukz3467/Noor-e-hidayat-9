package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.AppAccentPreset

// ============================================================================
// Permanent Noor-e-Hidayat Premium Islamic Design System Palette
// ============================================================================
val NoorMidnightBlue = Color(0xFF101B35)          // Primary Background
val NoorMidnightBlueDeep = Color(0xFF0A1226)      // Deep Gradient / Header Edge
val NoorRoyalTeal = Color(0xFF123E50)             // Secondary Cards & Primary Surfaces
val NoorRoyalTealDeep = Color(0xFF0D2E3D)         // Subtle Card Press / Depth
val NoorIslamicGreen = Color(0xFF0F5D4E)          // Buttons & Interactive Elements
val NoorIslamicGreenDeep = Color(0xFF0A4338)      // Deep Interactive Accent
val NoorChampagneGold = Color(0xFFD6B66E)         // Highlights, Borders, Icons & Decorative Details
val NoorChampagneGoldBright = Color(0xFFE8CE8E)   // Luminous Gold Highlight on Dark Surfaces
val NoorWarmPearl = Color(0xFFE8E1D2)             // Quran Reading & Long-Text Content Background
val NoorWarmPearlBorder = Color(0xFFCBBBA0)       // Subtle Border on Warm Pearl
val NoorSlateBlue = Color(0xFF263653)             // Secondary Panels, Chips, Search Fields
val NoorSilverGray = Color(0xFFC5CCDA)            // Secondary Text on Dark Backgrounds
val NoorTextOnDark = Color(0xFFF7F2E8)            // Main Text on Dark Backgrounds
val NoorTextOnLight = Color(0xFF202923)           // Main Text on Light / Warm Pearl Backgrounds
val NoorTextSecondaryOnLight = Color(0xFF425049)  // Secondary Metadata Text on Warm Pearl

// 1. Default Noor-e-Hidayat Signature Palette (Midnight Blue, Royal Teal, Islamic Green & Champagne Gold)
val EmeraldPrimary = NoorChampagneGold
val EmeraldOnPrimary = NoorMidnightBlue
val EmeraldPrimaryContainer = NoorIslamicGreen
val EmeraldOnPrimaryContainer = NoorTextOnDark
val EmeraldSecondary = NoorIslamicGreen
val GoldAccent = NoorChampagneGold
val GoldAccentDark = NoorChampagneGoldBright
val EmeraldSurface = NoorRoyalTeal
val EmeraldBackground = NoorMidnightBlue
val EmeraldOnSurface = NoorTextOnDark

// 2. Warm Cream (Classical Paper - Parchment, Bronze Accent, Walnut Text)
val WarmCreamPrimary = Color(0xFF6E5034)
val WarmCreamOnPrimary = Color(0xFFFFFFFF)
val WarmCreamPrimaryContainer = Color(0xFFEDE0CE)
val WarmCreamOnPrimaryContainer = Color(0xFF3E2B18)
val WarmCreamSecondary = Color(0xFF9B7952)
val WarmCreamAccent = Color(0xFF9B7952)
val WarmCreamSurface = NoorWarmPearl
val WarmCreamBackground = Color(0xFFF7F1E5)
val WarmCreamOnSurface = NoorTextOnLight

// 3. Midnight Blue (Permanent Signature Dark Identity)
val MidnightPrimary = NoorChampagneGold
val MidnightOnPrimary = NoorMidnightBlue
val MidnightPrimaryContainer = NoorIslamicGreen
val MidnightOnPrimaryContainer = NoorTextOnDark
val MidnightSecondary = NoorIslamicGreen
val MidnightAccent = NoorChampagneGold
val MidnightBackground = NoorMidnightBlue
val MidnightSurface = NoorRoyalTeal
val MidnightOnSurface = NoorTextOnDark

// 4. Sage Green (Calm Organic Forest, Pale Sage Mist, Muted Sage Tint)
val SagePrimary = Color(0xFF344E41)
val SageOnPrimary = Color(0xFFFFFFFF)
val SagePrimaryContainer = Color(0xFFC9D8C5)
val SageOnPrimaryContainer = Color(0xFF1A2A22)
val SageSecondary = Color(0xFF6B8F71)
val SageAccent = Color(0xFF52796F)
val SageBackground = Color(0xFFF3F5EE)
val SageSurface = Color(0xFFFFFFFF)
val SageOnSurface = Color(0xFF213129)

// 5. Obsidian Dark (AMOLED True Dark, Warm Slate Cards, Soft Champagne Accent)
val ObsidianPrimary = NoorChampagneGold
val ObsidianOnPrimary = Color(0xFF121212)
val ObsidianPrimaryContainer = Color(0xFF342C1D)
val ObsidianOnPrimaryContainer = Color(0xFFF6E7C1)
val ObsidianSecondary = Color(0xFF93A89C)
val ObsidianAccent = NoorChampagneGold
val ObsidianBackground = Color(0xFF121212)
val ObsidianSurface = Color(0xFF242424)
val ObsidianOnSurface = NoorTextOnDark

// 6. Rose Sand (Soft Dusty Mauve, Clay Surface, Sand Mist, Espresso Text)
val RoseSandPrimary = Color(0xFF8B6570)
val RoseSandOnPrimary = Color(0xFFFFFFFF)
val RoseSandPrimaryContainer = Color(0xFFEBD6D5)
val RoseSandOnPrimaryContainer = Color(0xFF492933)
val RoseSandSecondary = Color(0xFFC9A6A5)
val RoseSandAccent = Color(0xFFA0737E)
val RoseSandBackground = Color(0xFFF1E5E1)
val RoseSandSurface = Color(0xFFFAF4F2)
val RoseSandOnSurface = Color(0xFF493B3D)

// 7. Royal Teal (Cerulean Ocean Depth, Champagne Gold Accent)
val RoyalTealPrimary = NoorChampagneGold
val RoyalTealOnPrimary = NoorMidnightBlue
val RoyalTealPrimaryContainer = NoorIslamicGreen
val RoyalTealOnPrimaryContainer = NoorTextOnDark
val RoyalTealSecondary = NoorIslamicGreen
val RoyalTealAccent = NoorChampagneGold
val RoyalTealBackground = NoorMidnightBlue
val RoyalTealSurface = NoorRoyalTeal
val RoyalTealOnSurface = NoorTextOnDark

// Curated Custom Accent Presets (validated at runtime for WCAG contrast)
val AppAccentPresets = listOf(
    AppAccentPreset("theme_default", 0x00000000L, "Theme Default", "تھیم کا اصل رنگ", "لون المظهر الافتراضي", "थीम डिफ़ॉल्ट"),
    AppAccentPreset("champagne_gold", 0xFFD6B66EL, "Champagne Gold", "شیمپین گولڈ", "ذهبي فاخر", "शैम्पेन गोल्ड"),
    AppAccentPreset("islamic_green", 0xFF0F5D4EL, "Islamic Green", "اسلامی سبز", "أخضر إسلامي", "इस्लामी हरा"),
    AppAccentPreset("royal_teal", 0xFF123E50L, "Royal Teal", "شاہی فیروزی", "فيروزي ملكي", "रॉयल टील"),
    AppAccentPreset("sapphire_night", 0xFF1E40AFL, "Sapphire Blue", "نیلم نیلا", "أزرق ياقوتي", "नीलम नीला"),
    AppAccentPreset("crimson_rose", 0xFF9F1239L, "Damask Rose", "دمشقی گلاب", "وردي دمشقي", "गुलाबी आभा"),
    AppAccentPreset("saffron_amber", 0xFFB45309L, "Warm Amber", "زعفرانی عنبر", "كهرماني دافئ", "गर्म अंबर"),
    AppAccentPreset("cypress_sage", 0xFF344E41L, "Cypress Sage", "سرو سبز", "أخضر السرو", "सरू हरा")
)

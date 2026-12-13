package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.AppAccentPreset

// ============================================================================
// Permanent Noor-e-Hidayat Premium Islamic Design System Palette
// ============================================================================
val NoorPureBlack = Color(0xFF000000)             // Universal Pure Black for all text, numbers & alphabets
val NoorMidnightBlue = Color(0xFF101B35)          // Decorative Deep Frame & Structural Accent
val NoorMidnightBlueDeep = Color(0xFF0A1226)      // Deep Decorative Edge
val NoorRoyalTeal = Color(0xFF123E50)             // Ornamental Frame & Icon Accent
val NoorRoyalTealDeep = Color(0xFF0D2E3D)         // Deep Ornamental Accent
val NoorIslamicGreen = Color(0xFF0F5D4E)          // Islamic Ornamental Icon & Border Accent
val NoorIslamicGreenDeep = Color(0xFF0A4338)      // Deep Ornamental Accent
val NoorChampagneGold = Color(0xFFD6B66E)         // Highlights, Borders, Buttons & Decorative Details
val NoorChampagneGoldBright = Color(0xFFE8CE8E)   // Luminous Gold Button / Active Pill Surface
val NoorWarmPearl = Color(0xFFE8E1D2)             // Primary Card & Reading Surface (16.2:1 contrast with Black)
val NoorWarmPearlCanvas = Color(0xFFF3ECE0)       // Soft Warm Pearl Screen Backdrop (17.5:1 contrast with Black)
val NoorWarmPearlElevated = Color(0xFFDFD6C3)     // Secondary Panels, Chips & Search Fields (14.5:1 contrast with Black)
val NoorWarmPearlBorder = Color(0xFFCBBBA0)       // Subtle Border on Warm Pearl
val NoorSlateBlue = Color(0xFF263653)             // Decorative Slate Accent
val NoorSilverGray = NoorPureBlack                // Unified Pure Black Secondary Text
val NoorTextOnDark = NoorPureBlack                // Unified Pure Black Text
val NoorTextOnLight = NoorPureBlack               // Unified Pure Black Text
val NoorTextSecondaryOnLight = NoorPureBlack      // Unified Pure Black Metadata Text

// 1. Default Noor-e-Hidayat Signature Palette (Warm Pearl, Champagne Gold & Pure Black Typography)
val EmeraldPrimary = NoorChampagneGold
val EmeraldOnPrimary = NoorPureBlack
val EmeraldPrimaryContainer = NoorChampagneGoldBright
val EmeraldOnPrimaryContainer = NoorPureBlack
val EmeraldSecondary = NoorWarmPearlElevated
val GoldAccent = NoorChampagneGold
val GoldAccentDark = NoorChampagneGoldBright
val EmeraldSurface = NoorWarmPearl
val EmeraldBackground = NoorWarmPearlCanvas
val EmeraldOnSurface = NoorPureBlack

// 2. Warm Cream (Classical Paper - Parchment, Bronze Accent, Pure Black Text)
val WarmCreamPrimary = NoorChampagneGold
val WarmCreamOnPrimary = NoorPureBlack
val WarmCreamPrimaryContainer = Color(0xFFEDE0CE)
val WarmCreamOnPrimaryContainer = NoorPureBlack
val WarmCreamSecondary = NoorWarmPearlElevated
val WarmCreamAccent = NoorChampagneGold
val WarmCreamSurface = NoorWarmPearl
val WarmCreamBackground = NoorWarmPearlCanvas
val WarmCreamOnSurface = NoorPureBlack

// 3. Midnight Blue (Unified Warm Pearl Surfaces & Pure Black Text)
val MidnightPrimary = NoorChampagneGold
val MidnightOnPrimary = NoorPureBlack
val MidnightPrimaryContainer = NoorChampagneGoldBright
val MidnightOnPrimaryContainer = NoorPureBlack
val MidnightSecondary = NoorWarmPearlElevated
val MidnightAccent = NoorChampagneGold
val MidnightBackground = NoorWarmPearlCanvas
val MidnightSurface = NoorWarmPearl
val MidnightOnSurface = NoorPureBlack

// 4. Sage Green (Unified Warm Pearl Surfaces & Pure Black Text)
val SagePrimary = NoorChampagneGold
val SageOnPrimary = NoorPureBlack
val SagePrimaryContainer = Color(0xFFC9D8C5)
val SageOnPrimaryContainer = NoorPureBlack
val SageSecondary = NoorWarmPearlElevated
val SageAccent = NoorChampagneGold
val SageBackground = NoorWarmPearlCanvas
val SageSurface = NoorWarmPearl
val SageOnSurface = NoorPureBlack

// 5. Obsidian Dark (Unified Warm Pearl Surfaces & Pure Black Text)
val ObsidianPrimary = NoorChampagneGold
val ObsidianOnPrimary = NoorPureBlack
val ObsidianPrimaryContainer = NoorChampagneGoldBright
val ObsidianOnPrimaryContainer = NoorPureBlack
val ObsidianSecondary = NoorWarmPearlElevated
val ObsidianAccent = NoorChampagneGold
val ObsidianBackground = NoorWarmPearlCanvas
val ObsidianSurface = NoorWarmPearl
val ObsidianOnSurface = NoorPureBlack

// 6. Rose Sand (Unified Warm Pearl Surfaces & Pure Black Text)
val RoseSandPrimary = NoorChampagneGold
val RoseSandOnPrimary = NoorPureBlack
val RoseSandPrimaryContainer = Color(0xFFEBD6D5)
val RoseSandOnPrimaryContainer = NoorPureBlack
val RoseSandSecondary = NoorWarmPearlElevated
val RoseSandAccent = NoorChampagneGold
val RoseSandBackground = NoorWarmPearlCanvas
val RoseSandSurface = NoorWarmPearl
val RoseSandOnSurface = NoorPureBlack

// 7. Royal Teal (Unified Warm Pearl Surfaces & Pure Black Text)
val RoyalTealPrimary = NoorChampagneGold
val RoyalTealOnPrimary = NoorPureBlack
val RoyalTealPrimaryContainer = NoorChampagneGoldBright
val RoyalTealOnPrimaryContainer = NoorPureBlack
val RoyalTealSecondary = NoorWarmPearlElevated
val RoyalTealAccent = NoorChampagneGold
val RoyalTealBackground = NoorWarmPearlCanvas
val RoyalTealSurface = NoorWarmPearl
val RoyalTealOnSurface = NoorPureBlack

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

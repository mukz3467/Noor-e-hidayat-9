package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.model.AppSettingsState
import com.example.data.model.AppTheme
import com.example.data.model.AppearanceMode
import kotlin.math.max
import kotlin.math.min

val LocalAppSettings = staticCompositionLocalOf { AppSettingsState() }

/**
 * Permanent Noor-e-Hidayat Luxury Islamic ColorScheme:
 * - Primary Background: Midnight Blue (#101B35)
 * - Cards / Surface: Royal Teal (#123E50)
 * - Secondary Panels: Slate Blue (#263653)
 * - Interactive Containers / Buttons: Islamic Green (#0F5D4E)
 * - Highlights, Borders, Icons: Champagne Gold (#D6B66E)
 * - Main Text on Dark: #F7F2E8
 * - Secondary Text: Silver Gray (#C5CCDA)
 */
val NoorLuxuryColorScheme: ColorScheme = darkColorScheme(
    primary = NoorChampagneGold,
    onPrimary = NoorMidnightBlue,
    primaryContainer = NoorIslamicGreen,
    onPrimaryContainer = NoorTextOnDark,
    secondary = NoorIslamicGreen,
    onSecondary = NoorTextOnDark,
    secondaryContainer = NoorSlateBlue,
    onSecondaryContainer = NoorTextOnDark,
    tertiary = NoorChampagneGoldBright,
    onTertiary = NoorMidnightBlue,
    tertiaryContainer = NoorRoyalTeal,
    onTertiaryContainer = NoorChampagneGold,
    background = NoorMidnightBlue,
    onBackground = NoorTextOnDark,
    surface = NoorRoyalTeal,
    onSurface = NoorTextOnDark,
    surfaceVariant = NoorSlateBlue,
    onSurfaceVariant = NoorSilverGray,
    surfaceContainerLowest = NoorMidnightBlueDeep,
    surfaceContainerLow = NoorMidnightBlue,
    surfaceContainer = NoorRoyalTeal,
    surfaceContainerHigh = NoorSlateBlue,
    surfaceContainerHighest = Color(0xFF2F4264),
    outline = NoorChampagneGold,
    outlineVariant = Color(0xFF3B516E),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF2D0A0A),
    errorContainer = Color(0xFF5C1D24),
    onErrorContainer = Color(0xFFFFDAD6)
)

object ThemeContrastUtils {

    fun contrastRatio(foreground: Color, background: Color): Float {
        val l1 = foreground.luminance()
        val l2 = background.luminance()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    fun bestOnColor(background: Color): Color {
        val lightInk = NoorTextOnDark
        val darkInk = NoorTextOnLight
        val lightRatio = contrastRatio(lightInk, background)
        val darkRatio = contrastRatio(darkInk, background)
        return if (lightRatio >= darkRatio) lightInk else darkInk
    }

    fun ensureReadableAccent(
        rawAccent: Color,
        surfaceBackground: Color,
        isDarkSurface: Boolean,
        minRatio: Float = 3.8f
    ): Color {
        if (contrastRatio(rawAccent, surfaceBackground) >= minRatio) {
            return rawAccent
        }
        val target = if (isDarkSurface) NoorTextOnDark else NoorTextOnLight
        for (step in 1..10) {
            val candidate = lerp(rawAccent, target, step * 0.1f)
            if (contrastRatio(candidate, surfaceBackground) >= minRatio) {
                return candidate
            }
        }
        return target
    }
}

private fun lightSchemeForTheme(theme: AppTheme): ColorScheme {
    // Permanent Noor-e-Hidayat reference design system (#101B35, #123E50, #0F5D4E, #D6B66E, #E8E1D2, #263653, #C5CCDA)
    return NoorLuxuryColorScheme
}

private fun darkSchemeForTheme(theme: AppTheme): ColorScheme {
    // Permanent Noor-e-Hidayat reference design system across all themes without any color deviation
    return NoorLuxuryColorScheme
}

fun resolveColorScheme(
    settings: AppSettingsState,
    systemDark: Boolean
): Pair<ColorScheme, Boolean> {
    val useDark = when (settings.appearanceMode) {
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
        AppearanceMode.SYSTEM -> if (settings.theme.isDarkDefault) true else systemDark
    }

    var scheme = if (useDark) darkSchemeForTheme(settings.theme) else lightSchemeForTheme(settings.theme)
    val isEffectiveDarkSurface = scheme.surface.luminance() < 0.5f

    val accentLong = settings.customAccentHex
    if (accentLong != null && accentLong != 0L) {
        val rawAccent = Color(accentLong)
        val minContrast = if (settings.highContrastEnabled) 4.5f else 3.8f
        val safePrimary = ThemeContrastUtils.ensureReadableAccent(
            rawAccent = rawAccent,
            surfaceBackground = scheme.surface,
            isDarkSurface = isEffectiveDarkSurface,
            minRatio = minContrast
        )
        val safeOnPrimary = ThemeContrastUtils.bestOnColor(safePrimary)
        val containerMix = if (isEffectiveDarkSurface) 0.28f else 0.16f
        val safeContainer = lerp(scheme.surface, safePrimary, containerMix)
        val safeOnContainer = ThemeContrastUtils.bestOnColor(safeContainer)
        scheme = scheme.copy(
            primary = safePrimary,
            onPrimary = safeOnPrimary,
            primaryContainer = safeContainer,
            onPrimaryContainer = safeOnContainer
        )
    }

    if (settings.highContrastEnabled) {
        val pureOnBg = if (isEffectiveDarkSurface) Color.White else Color.Black
        val pureOnSurface = if (isEffectiveDarkSurface) Color.White else Color.Black
        val crispSecondaryText = if (isEffectiveDarkSurface) Color(0xFFE8EDF5) else Color(0xFF1F2937)
        val boostedPrimary = ThemeContrastUtils.ensureReadableAccent(
            rawAccent = scheme.primary,
            surfaceBackground = scheme.surface,
            isDarkSurface = isEffectiveDarkSurface,
            minRatio = 5.0f
        )
        scheme = scheme.copy(
            primary = boostedPrimary,
            onPrimary = ThemeContrastUtils.bestOnColor(boostedPrimary),
            onBackground = pureOnBg,
            onSurface = pureOnSurface,
            onSurfaceVariant = crispSecondaryText,
            outline = if (isEffectiveDarkSurface) NoorChampagneGoldBright else Color(0xFF374151)
        )
    }

    return scheme to useDark
}

@Composable
fun NooreHidayatTheme(
    selectedTheme: AppTheme = AppTheme.EMERALD_GOLD,
    settings: AppSettingsState? = null,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveSettings = (settings ?: AppSettingsState(theme = selectedTheme))
    val (colorScheme, _) = resolveColorScheme(effectiveSettings, systemDark)
    val typography = buildAppTypography(
        scale = effectiveSettings.uiTextScale,
        fontStyle = effectiveSettings.uiFontStyle,
        language = effectiveSettings.language
    )

    CompositionLocalProvider(LocalAppSettings provides effectiveSettings) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

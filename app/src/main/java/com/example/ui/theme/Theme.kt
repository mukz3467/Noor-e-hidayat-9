package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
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
 * Noor-e-Hidayat Unified Pure-Black Typography ColorScheme:
 * - Screen Backdrop: Warm Pearl Canvas (#F3ECE0)
 * - Cards / Primary Surfaces: Warm Pearl (#E8E1D2)
 * - Secondary Panels / Chips / Inputs: Warm Pearl Elevated (#DFD6C3)
 * - Interactive Buttons / Highlights: Champagne Gold (#D6B66E / #E8CE8E)
 * - ALL text, numbers & alphabets across every surface: Pure Black (#000000)
 */
val NoorLuxuryColorScheme: ColorScheme = lightColorScheme(
    primary = NoorChampagneGold,
    onPrimary = NoorPureBlack,
    primaryContainer = NoorChampagneGoldBright,
    onPrimaryContainer = NoorPureBlack,
    secondary = NoorWarmPearlElevated,
    onSecondary = NoorPureBlack,
    secondaryContainer = NoorWarmPearlElevated,
    onSecondaryContainer = NoorPureBlack,
    tertiary = NoorChampagneGoldBright,
    onTertiary = NoorPureBlack,
    tertiaryContainer = NoorWarmPearl,
    onTertiaryContainer = NoorPureBlack,
    background = NoorWarmPearlCanvas,
    onBackground = NoorPureBlack,
    surface = NoorWarmPearl,
    onSurface = NoorPureBlack,
    surfaceVariant = NoorWarmPearlElevated,
    onSurfaceVariant = NoorPureBlack,
    surfaceContainerLowest = Color(0xFFF8F3EA),
    surfaceContainerLow = NoorWarmPearlCanvas,
    surfaceContainer = NoorWarmPearl,
    surfaceContainerHigh = NoorWarmPearlElevated,
    surfaceContainerHighest = Color(0xFFD5C9B2),
    outline = NoorChampagneGold,
    outlineVariant = NoorWarmPearlBorder,
    error = Color(0xFFE7B6B0),
    onError = NoorPureBlack,
    errorContainer = Color(0xFFF3DAD6),
    onErrorContainer = NoorPureBlack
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
        return NoorPureBlack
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
        val target = NoorPureBlack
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
    return NoorLuxuryColorScheme
}

private fun darkSchemeForTheme(theme: AppTheme): ColorScheme {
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
        val safeContainer = lerp(scheme.surface, safePrimary, 0.22f)
        scheme = scheme.copy(
            primary = safePrimary,
            onPrimary = NoorPureBlack,
            primaryContainer = safeContainer,
            onPrimaryContainer = NoorPureBlack
        )
    }

    if (settings.highContrastEnabled) {
        val boostedPrimary = ThemeContrastUtils.ensureReadableAccent(
            rawAccent = scheme.primary,
            surfaceBackground = scheme.surface,
            isDarkSurface = isEffectiveDarkSurface,
            minRatio = 5.0f
        )
        scheme = scheme.copy(
            primary = boostedPrimary,
            onPrimary = NoorPureBlack,
            onBackground = NoorPureBlack,
            onSurface = NoorPureBlack,
            onSurfaceVariant = NoorPureBlack,
            outline = NoorPureBlack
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
    val colorScheme = androidx.compose.runtime.remember(
        effectiveSettings.theme,
        effectiveSettings.appearanceMode,
        effectiveSettings.customAccentHex,
        effectiveSettings.highContrastEnabled,
        systemDark
    ) {
        resolveColorScheme(effectiveSettings, systemDark).first
    }
    val typography = androidx.compose.runtime.remember(
        effectiveSettings.uiTextScale,
        effectiveSettings.uiFontStyle,
        effectiveSettings.language
    ) {
        buildAppTypography(
            scale = effectiveSettings.uiTextScale,
            fontStyle = effectiveSettings.uiFontStyle,
            language = effectiveSettings.language
        )
    }

    CompositionLocalProvider(
        LocalAppSettings provides effectiveSettings,
        LocalContentColor provides NoorPureBlack
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

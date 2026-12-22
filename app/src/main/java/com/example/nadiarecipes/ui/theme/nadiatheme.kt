package com.example.nadiarecipes.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppThemeMode(val key: String) {
    SUNSET("sunset"),
    PEARL("pearl"),
    OBSIDIAN("obsidian");

    val isDark: Boolean get() = this == OBSIDIAN

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: SUNSET
    }
}

@Immutable
data class NadiaColors(
    val mode: AppThemeMode,
    val isDark: Boolean,
    val background: Color,
    val backgroundOrbPrimary: Color,
    val backgroundOrbSecondary: Color,
    val auroraColorA: Color,
    val auroraColorB: Color,
    val auroraColorC: Color,
    val surface: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassCapsuleActive: Color,
    val glassBorder: Color,
    val glassBorderHighlight: Color,
    val glassShadowTint: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val heartRed: Color,
    val recordingRed: Color,
    val recordingRedSoft: Color,
    val orbCoreLight: Color,
    val orbCoreDeep: Color,
    val orbRingA: Color,
    val orbRingB: Color
)

/**
 * 1. Sunset Opal (Warm Light) — Peach, soft champagne & pale lavender aurora
 */
val SunsetOpalColors = NadiaColors(
    mode = AppThemeMode.SUNSET,
    isDark = false,
    background = Color(0xFFFAF4EF),
    backgroundOrbPrimary = Color(0xFFFAD8C6),
    backgroundOrbSecondary = Color(0xFFE9DCF5),
    auroraColorA = Color(0xFFF6B99E),
    auroraColorB = Color(0xFFDFC7F2),
    auroraColorC = Color(0xFFF7DFC2),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xA6FFFFFF),
    glassSurfaceStrong = Color(0xD9FFFFFF),
    glassCapsuleActive = Color(0xCCFFFFFF),
    glassBorder = Color(0xCCFFFFFF),
    glassBorderHighlight = Color(0xFFFFFFFF),
    glassShadowTint = Color(0x1438231A),
    accent = Color(0xFFEF9B82),
    accentDeep = Color(0xFFDC785B),
    accentSoft = Color(0xFFF9EAE4),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF261E1A),
    textSecondary = Color(0xFF5D4C44),
    textMuted = Color(0xFF8C7970),
    divider = Color(0xFFE9DBD4),
    heartRed = Color(0xFFDF5C5C),
    recordingRed = Color(0xFFE76F58),
    recordingRedSoft = Color(0x24E76F58),
    orbCoreLight = Color(0xFFFFCBB6),
    orbCoreDeep = Color(0xFFE67D62),
    orbRingA = Color(0xFFF4B199),
    orbRingB = Color(0xFFDDC8F2)
)

/**
 * 2. Pure Pearl Opal (Luminous Pearl White) — Silver-aqua, pale lavender & mother-of-pearl
 */
val PurePearlOpalColors = NadiaColors(
    mode = AppThemeMode.PEARL,
    isDark = false,
    background = Color(0xFFF7F9FC),
    backgroundOrbPrimary = Color(0xFFD6EAF5),
    backgroundOrbSecondary = Color(0xFFE9E2F8),
    auroraColorA = Color(0xFFB3DFEE),
    auroraColorB = Color(0xFFD3C7F5),
    auroraColorC = Color(0xFFF6D9E8),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xA6FFFFFF),
    glassSurfaceStrong = Color(0xDBFFFFFF),
    glassCapsuleActive = Color(0xCCFFFFFF),
    glassBorder = Color(0xD9FFFFFF),
    glassBorderHighlight = Color(0xFFFFFFFF),
    glassShadowTint = Color(0x141C2836),
    accent = Color(0xFF93B3CC),
    accentDeep = Color(0xFF5F89A8),
    accentSoft = Color(0xFFE8F0F6),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1C232B),
    textSecondary = Color(0xFF4A5866),
    textMuted = Color(0xFF7B8B99),
    divider = Color(0xFFDDE5EE),
    heartRed = Color(0xFFE05A66),
    recordingRed = Color(0xFFE2797D),
    recordingRedSoft = Color(0x22E2797D),
    orbCoreLight = Color(0xFFFCE2EE),
    orbCoreDeep = Color(0xFFA7C6DF),
    orbRingA = Color(0xFFBCE3F2),
    orbRingB = Color(0xFFE2CCF7)
)

/**
 * 3. Obsidian Sunset (Dark Smoked Glass) — Espresso-obsidian with warm coral/amber/lavender aurora
 */
val ObsidianSunsetColors = NadiaColors(
    mode = AppThemeMode.OBSIDIAN,
    isDark = true,
    background = Color(0xFF0C0A0B),
    backgroundOrbPrimary = Color(0xFF45241E),
    backgroundOrbSecondary = Color(0xFF2B2038),
    auroraColorA = Color(0xFFDC7E62),
    auroraColorB = Color(0xFF7A5A9E),
    auroraColorC = Color(0xFFD69F66),
    surface = Color(0xFF1A1516),
    glassSurface = Color(0x73231D1E),
    glassSurfaceStrong = Color(0xA6292123),
    glassCapsuleActive = Color(0x4DF0917A),
    glassBorder = Color(0x40FFFFFF),
    glassBorderHighlight = Color(0x78FFFFFF),
    glassShadowTint = Color(0x55000000),
    accent = Color(0xFFF0917A),
    accentDeep = Color(0xFFE87E64),
    accentSoft = Color(0xFF2E2220),
    onAccent = Color(0xFF140D0B),
    textPrimary = Color(0xFFF7F1EE),
    textSecondary = Color(0xFFCBBDB7),
    textMuted = Color(0xFF94847E),
    divider = Color(0xFF33292A),
    heartRed = Color(0xFFEF6C70),
    recordingRed = Color(0xFFF0806A),
    recordingRedSoft = Color(0x2EF0806A),
    orbCoreLight = Color(0xFFFFC9B4),
    orbCoreDeep = Color(0xFFDF6C52),
    orbRingA = Color(0xFFF2A086),
    orbRingB = Color(0xFF8E6BB8)
)

// Keep aliases for backward compatibility
val LightNadiaColors = SunsetOpalColors
val DarkNadiaColors = ObsidianSunsetColors

val LocalNadiaColors = staticCompositionLocalOf { SunsetOpalColors }

object NadiaTheme {
    val colors: NadiaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNadiaColors.current
}

@Composable
fun NadiaRecipesTheme(
    themeMode: AppThemeMode = if (isSystemInDarkTheme()) AppThemeMode.OBSIDIAN else AppThemeMode.SUNSET,
    content: @Composable () -> Unit
) {
    val nadiaColors = when (themeMode) {
        AppThemeMode.SUNSET -> SunsetOpalColors
        AppThemeMode.PEARL -> PurePearlOpalColors
        AppThemeMode.OBSIDIAN -> ObsidianSunsetColors
    }

    val materialColors = if (nadiaColors.isDark) {
        darkColorScheme(
            primary = nadiaColors.accent,
            onPrimary = nadiaColors.onAccent,
            secondary = nadiaColors.accentDeep,
            onSecondary = nadiaColors.onAccent,
            background = nadiaColors.background,
            onBackground = nadiaColors.textPrimary,
            surface = nadiaColors.surface,
            onSurface = nadiaColors.textPrimary,
            surfaceVariant = nadiaColors.accentSoft,
            onSurfaceVariant = nadiaColors.textSecondary,
            outline = nadiaColors.divider,
            error = nadiaColors.recordingRed
        )
    } else {
        lightColorScheme(
            primary = nadiaColors.accentDeep,
            onPrimary = Color.White,
            secondary = nadiaColors.accent,
            onSecondary = nadiaColors.textPrimary,
            background = nadiaColors.background,
            onBackground = nadiaColors.textPrimary,
            surface = nadiaColors.surface,
            onSurface = nadiaColors.textPrimary,
            surfaceVariant = nadiaColors.accentSoft,
            onSurfaceVariant = nadiaColors.textSecondary,
            outline = nadiaColors.divider,
            error = nadiaColors.recordingRed
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insets = WindowCompat.getInsetsController(window, view)
            insets.isAppearanceLightStatusBars = !nadiaColors.isDark
            insets.isAppearanceLightNavigationBars = !nadiaColors.isDark
        }
    }

    CompositionLocalProvider(LocalNadiaColors provides nadiaColors) {
        MaterialTheme(
            colorScheme = materialColors,
            content = content
        )
    }
}
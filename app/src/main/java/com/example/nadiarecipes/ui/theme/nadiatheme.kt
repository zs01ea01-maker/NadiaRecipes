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
    val auroraColorD: Color,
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
 * 1. Sunset Opal (Rich Warm Light) — Deep glowing peach, warm orchid & amber aurora behind true frosted glass
 */
val SunsetOpalColors = NadiaColors(
    mode = AppThemeMode.SUNSET,
    isDark = false,
    background = Color(0xFFF3E2D6),
    backgroundOrbPrimary = Color(0xFFEDA07F),
    backgroundOrbSecondary = Color(0xFFC4A1E6),
    auroraColorA = Color(0xFFEB8965),
    auroraColorB = Color(0xFFB58CE0),
    auroraColorC = Color(0xFFF2BE78),
    auroraColorD = Color(0xFFEB9CB2),
    surface = Color(0xFFFFF8F4),
    glassSurface = Color(0x6BFFFFFF),
    glassSurfaceStrong = Color(0x99FFFFFF),
    glassCapsuleActive = Color(0xB8FFFFFF),
    glassBorder = Color(0x9EFFFFFF),
    glassBorderHighlight = Color(0xF5FFFFFF),
    glassShadowTint = Color(0x245C2E1A),
    accent = Color(0xFFE8785A),
    accentDeep = Color(0xFFCC5335),
    accentSoft = Color(0x30E8785A),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF231612),
    textSecondary = Color(0xFF563F36),
    textMuted = Color(0xFF7D655B),
    divider = Color(0x26563F36),
    heartRed = Color(0xFFE0484F),
    recordingRed = Color(0xFFD9533E),
    recordingRedSoft = Color(0x2AD9533E),
    orbCoreLight = Color(0xFFFFC7B0),
    orbCoreDeep = Color(0xFFD96446),
    orbRingA = Color(0xFFEF9E80),
    orbRingB = Color(0xFFBC96E3)
)

/**
 * 2. Pure Pearl Opal (Luminous Crystal Light) — Aqua, periwinkle & rose pearl aurora visible right through glass
 */
val PurePearlOpalColors = NadiaColors(
    mode = AppThemeMode.PEARL,
    isDark = false,
    background = Color(0xFFE3ECF6),
    backgroundOrbPrimary = Color(0xFF6BC0E0),
    backgroundOrbSecondary = Color(0xFF9B98E8),
    auroraColorA = Color(0xFF5BB8DB),
    auroraColorB = Color(0xFF8B8CE8),
    auroraColorC = Color(0xFFE894BF),
    auroraColorD = Color(0xFF7AD6C9),
    surface = Color(0xFFF6F9FE),
    glassSurface = Color(0x61FFFFFF),
    glassSurfaceStrong = Color(0x94FFFFFF),
    glassCapsuleActive = Color(0xBDFFFFFF),
    glassBorder = Color(0xA8FFFFFF),
    glassBorderHighlight = Color(0xF5FFFFFF),
    glassShadowTint = Color(0x24162A42),
    accent = Color(0xFF4A8CC2),
    accentDeep = Color(0xFF2C679B),
    accentSoft = Color(0x2B4A8CC2),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF141E2B),
    textSecondary = Color(0xFF3E5066),
    textMuted = Color(0xFF65788F),
    divider = Color(0x241C314A),
    heartRed = Color(0xFFE0485C),
    recordingRed = Color(0xFFDA5A68),
    recordingRedSoft = Color(0x28DA5A68),
    orbCoreLight = Color(0xFFBFE6FA),
    orbCoreDeep = Color(0xFF3C7EB5),
    orbRingA = Color(0xFF70C4E6),
    orbRingB = Color(0xFF9E9BE8)
)

/**
 * 3. Obsidian Sunset (Dark Smoked Glass) — Deep espresso-obsidian with warm coral/amber/lavender aurora
 */
val ObsidianSunsetColors = NadiaColors(
    mode = AppThemeMode.OBSIDIAN,
    isDark = true,
    background = Color(0xFF0A0809),
    backgroundOrbPrimary = Color(0xFF4A251E),
    backgroundOrbSecondary = Color(0xFF2F2042),
    auroraColorA = Color(0xFFE47B5E),
    auroraColorB = Color(0xFF835AB3),
    auroraColorC = Color(0xFFDBA163),
    auroraColorD = Color(0xFF4A8BA8),
    surface = Color(0xFF1E191B),
    glassSurface = Color(0x70261F21),
    glassSurfaceStrong = Color(0xA32C2326),
    glassCapsuleActive = Color(0x52F0917A),
    glassBorder = Color(0x47FFFFFF),
    glassBorderHighlight = Color(0x88FFFFFF),
    glassShadowTint = Color(0x66000000),
    accent = Color(0xFFF2957E),
    accentDeep = Color(0xFFED8266),
    accentSoft = Color(0x36F2957E),
    onAccent = Color(0xFF160D0B),
    textPrimary = Color(0xFFF9F3F0),
    textSecondary = Color(0xFFD1C3BD),
    textMuted = Color(0xFF9A8A84),
    divider = Color(0x33FFFFFF),
    heartRed = Color(0xFFF0676E),
    recordingRed = Color(0xFFF27D66),
    recordingRedSoft = Color(0x30F27D66),
    orbCoreLight = Color(0xFFFFC9B4),
    orbCoreDeep = Color(0xFFDF6C52),
    orbRingA = Color(0xFFF2A086),
    orbRingB = Color(0xFF946EC2)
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
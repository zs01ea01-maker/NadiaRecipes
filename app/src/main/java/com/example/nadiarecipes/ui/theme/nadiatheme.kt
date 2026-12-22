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
    /** Internal enum name kept as SUNSET for AndroidManifest activity-alias compatibility; represents the new Ocean-Teal ("بحري") theme. */
    SUNSET("ocean"),
    /** Clean Light ("فاتح"). */
    PEARL("light"),
    /** Rich Dark ("غامق"). */
    OBSIDIAN("dark");

    val isDark: Boolean get() = this == OBSIDIAN

    companion object {
        fun fromKey(key: String?): AppThemeMode = when (key?.lowercase()) {
            "ocean", "sunset" -> SUNSET
            "light", "pearl" -> PEARL
            "dark", "obsidian" -> OBSIDIAN
            else -> SUNSET
        }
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
 * 1. Ocean Teal ("بحري") — Calm sea-glass mist with smooth animated aqua/teal/gold aurora and rich solid frosted cards.
 */
val OceanTealColors = NadiaColors(
    mode = AppThemeMode.SUNSET,
    isDark = false,
    background = Color(0xFFE7F0F0),
    backgroundOrbPrimary = Color(0xFF9AD0CE),
    backgroundOrbSecondary = Color(0xFFB5CCE0),
    auroraColorA = Color(0xFF56A8A6),
    auroraColorB = Color(0xFF6DA1C9),
    auroraColorC = Color(0xFFE5CFA3),
    auroraColorD = Color(0xFF8FD0C0),
    surface = Color(0xFFF6FAFA),
    glassSurface = Color(0xD6FFFFFF),        // 84% solid frosted white — NO hollow boxes!
    glassSurfaceStrong = Color(0xEBFFFFFF),  // 92% solid frosted white
    glassCapsuleActive = Color(0xFFFFFFFF),
    glassBorder = Color(0x2218494D),         // ultra-subtle hairline (13%) — NO harsh white wireframes!
    glassBorderHighlight = Color(0x80FFFFFF),
    glassShadowTint = Color(0x140E3B43),
    accent = Color(0xFF288285),
    accentDeep = Color(0xFF1C6B6E),
    accentSoft = Color(0x1E1C6B6E),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF132629),
    textSecondary = Color(0xFF3E5A5E),
    textMuted = Color(0xFF6B8488),
    divider = Color(0x1A18494D),
    heartRed = Color(0xFFD94A56),
    recordingRed = Color(0xFFD14B43),
    recordingRedSoft = Color(0x20D14B43),
    orbCoreLight = Color(0xFFB0E2DF),
    orbCoreDeep = Color(0xFF1C6B6E),
    orbRingA = Color(0xFF5EB5B2),
    orbRingB = Color(0xFF7CAFD4)
)

/**
 * 2. Clean Light ("فاتح") — Cool alabaster-mist with smooth animated sapphire/pearl aurora and milky-white solid cards.
 */
val CleanLightColors = NadiaColors(
    mode = AppThemeMode.PEARL,
    isDark = false,
    background = Color(0xFFEDF2F7),
    backgroundOrbPrimary = Color(0xFF9AC5E8),
    backgroundOrbSecondary = Color(0xFFBFC6EE),
    auroraColorA = Color(0xFF6CA8DB),
    auroraColorB = Color(0xFF8EA1E3),
    auroraColorC = Color(0xFFA8D8E6),
    auroraColorD = Color(0xFFD7CEE8),
    surface = Color(0xFFF8FAFD),
    glassSurface = Color(0xDBFFFFFF),        // 86% solid milky glass
    glassSurfaceStrong = Color(0xF0FFFFFF),  // 94% solid milky glass
    glassCapsuleActive = Color(0xFFFFFFFF),
    glassBorder = Color(0x1F1E3A54),         // ultra-subtle slate hairline (12%)
    glassBorderHighlight = Color(0x88FFFFFF),
    glassShadowTint = Color(0x14172B40),
    accent = Color(0xFF3D73A3),
    accentDeep = Color(0xFF2C5E8A),
    accentSoft = Color(0x1C2C5E8A),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF16212C),
    textSecondary = Color(0xFF425466),
    textMuted = Color(0xFF6D7E91),
    divider = Color(0x1A1E3A54),
    heartRed = Color(0xFFD94A5E),
    recordingRed = Color(0xFFD24D5C),
    recordingRedSoft = Color(0x20D24D5C),
    orbCoreLight = Color(0xFFC7E0F7),
    orbCoreDeep = Color(0xFF2C5E8A),
    orbRingA = Color(0xFF75B0DE),
    orbRingB = Color(0xFF9DA7E3)
)

/**
 * 3. Rich Dark ("غامق") — Deep obsidian with smooth animated champagne-gold/cyan aurora and SOLID smoked-graphite cards.
 */
val RichDarkColors = NadiaColors(
    mode = AppThemeMode.OBSIDIAN,
    isDark = true,
    background = Color(0xFF0A0D12),
    backgroundOrbPrimary = Color(0xFF1D293B),
    backgroundOrbSecondary = Color(0xFF2E261E),
    auroraColorA = Color(0xFFD9B277),
    auroraColorB = Color(0xFF4E7CA8),
    auroraColorC = Color(0xFF6E5C8A),
    auroraColorD = Color(0xFF2F5E68),
    surface = Color(0xFF171C26),
    glassSurface = Color(0xDE161B24),        // 87% SOLID smoked graphite — NO hollow wireframe look!
    glassSurfaceStrong = Color(0xEE1D2330),  // 93% SOLID elevated graphite
    glassCapsuleActive = Color(0x36E0BC83),
    glassBorder = Color(0x1CFFFFFF),         // ultra-faint hairline (11%) — NO bright white lines!
    glassBorderHighlight = Color(0x33FFFFFF),
    glassShadowTint = Color(0x66000000),
    accent = Color(0xFFE0BC83),
    accentDeep = Color(0xFFD6AE6E),
    accentSoft = Color(0x28E0BC83),
    onAccent = Color(0xFF14110C),
    textPrimary = Color(0xFFF3F5F8),
    textSecondary = Color(0xFFB5BECC),
    textMuted = Color(0xFF7E8899),
    divider = Color(0x1CFFFFFF),
    heartRed = Color(0xFFEF6B73),
    recordingRed = Color(0xFFE86A5E),
    recordingRedSoft = Color(0x28E86A5E),
    orbCoreLight = Color(0xFFF2DCB4),
    orbCoreDeep = Color(0xFFC99B58),
    orbRingA = Color(0xFFE0BC83),
    orbRingB = Color(0xFF5D8BB8)
)

// Backward-compatible aliases
val SunsetOpalColors = OceanTealColors
val PurePearlOpalColors = CleanLightColors
val ObsidianSunsetColors = RichDarkColors
val LightNadiaColors = CleanLightColors
val DarkNadiaColors = RichDarkColors

val LocalNadiaColors = staticCompositionLocalOf { OceanTealColors }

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
        AppThemeMode.SUNSET -> OceanTealColors
        AppThemeMode.PEARL -> CleanLightColors
        AppThemeMode.OBSIDIAN -> RichDarkColors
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
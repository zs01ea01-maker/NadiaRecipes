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
    /** Internal enum name kept as SUNSET for backward compatibility; now renders "فخار وكتان" (Terracotta & Linen). */
    SUNSET("terracotta"),
    /** Internal enum name kept as PEARL for backward compatibility; now renders "زيتون ومريمية" (Olive & Sage). */
    PEARL("sage"),
    /** Internal enum name kept as OBSIDIAN for backward compatibility; now renders "قهوة ونحاس" (Espresso & Copper). */
    OBSIDIAN("espresso"),
    /** "لافندر وبورسلين" (Lavender & Porcelain). */
    LAVENDER("lavender"),
    /** "زمرد ليلي" (Midnight Emerald). */
    EMERALD("emerald");

    val isDark: Boolean get() = this == OBSIDIAN || this == EMERALD

    companion object {
        fun fromKey(key: String?): AppThemeMode = when (key?.lowercase()) {
            "terracotta", "ocean", "sunset" -> SUNSET
            "sage", "light", "pearl" -> PEARL
            "espresso", "dark", "obsidian" -> OBSIDIAN
            "lavender", "lilac" -> LAVENDER
            "emerald", "midnight" -> EMERALD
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
    val barBg: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentSoft: Color,
    val accentSecondary: Color,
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
    val orbRingB: Color,
    val ribbonColors: List<Color>
)

/**
 * 1. فخار وكتان (Terracotta & Linen) — Default warm clay & linen parchment theme.
 */
val TerracottaLinenColors = NadiaColors(
    mode = AppThemeMode.SUNSET,
    isDark = false,
    background = Color(0xFFF6EFE6),
    backgroundOrbPrimary = Color(0xFFD6865C),
    backgroundOrbSecondary = Color(0xFFE8C688),
    auroraColorA = Color(0xFFD6865C),
    auroraColorB = Color(0xFFE8C688),
    auroraColorC = Color(0xFFE6B08E),
    auroraColorD = Color(0xFFF2DFC4),
    surface = Color(0xFFFFFBF6),
    glassSurface = Color(0xE6FFFBF6),        // 90% warm linen frosted card
    glassSurfaceStrong = Color(0xF5FFFCF8),  // 96% elevated warm linen card
    glassCapsuleActive = Color(0x21B85D3B),
    glassBorder = Color(0x24784A2E),         // 14% subtle warm cocoa hairline
    glassBorderHighlight = Color(0xB3FFFFFF),
    glassShadowTint = Color(0x16522C18),
    barBg = Color(0xF2FFFBF6),
    accent = Color(0xFFB85D3B),
    accentDeep = Color(0xFF96472A),
    accentSoft = Color(0x21B85D3B),
    accentSecondary = Color(0xFFC88B3E),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF2A1E17),
    textSecondary = Color(0xFF6B5548),
    textMuted = Color(0xFF947D6E),
    divider = Color(0x24784A2E),
    heartRed = Color(0xFFC94B43),
    recordingRed = Color(0xFFC94B43),
    recordingRedSoft = Color(0x20C94B43),
    orbCoreLight = Color(0xFFF0C6A6),
    orbCoreDeep = Color(0xFF96472A),
    orbRingA = Color(0xFFD6865C),
    orbRingB = Color(0xFFC88B3E),
    ribbonColors = listOf(
        Color(0xFFB85D3B),
        Color(0xFFC88B3E),
        Color(0xFFE3B878),
        Color(0xFF8F5B42),
        Color(0xFFD88D68)
    )
)

/**
 * 2. زيتون ومريمية (Olive & Sage) — Fresh herbs & natural olive wood with brushed brass.
 */
val OliveSageColors = NadiaColors(
    mode = AppThemeMode.PEARL,
    isDark = false,
    background = Color(0xFFEDF2E8),
    backgroundOrbPrimary = Color(0xFF7EA076),
    backgroundOrbSecondary = Color(0xFFDAC898),
    auroraColorA = Color(0xFF7EA076),
    auroraColorB = Color(0xFFDAC898),
    auroraColorC = Color(0xFF9EC2A8),
    auroraColorD = Color(0xFFE5DFC9),
    surface = Color(0xFFFAFCF8),
    glassSurface = Color(0xE6FAFCF8),        // 90% alabaster-sage frosted card
    glassSurfaceStrong = Color(0xF5FCFDFA),  // 96% elevated sage card
    glassCapsuleActive = Color(0x21445E43),
    glassBorder = Color(0x21384E36),         // 13% subtle olive hairline
    glassBorderHighlight = Color(0xB3FFFFFF),
    glassShadowTint = Color(0x14263825),
    barBg = Color(0xF2FBFDF9),
    accent = Color(0xFF445E43),
    accentDeep = Color(0xFF334832),
    accentSoft = Color(0x21445E43),
    accentSecondary = Color(0xFFB4975C),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1E271E),
    textSecondary = Color(0xFF50604F),
    textMuted = Color(0xFF788877),
    divider = Color(0x21384E36),
    heartRed = Color(0xFFC95452),
    recordingRed = Color(0xFFC95452),
    recordingRedSoft = Color(0x20C95452),
    orbCoreLight = Color(0xFFBFD4BC),
    orbCoreDeep = Color(0xFF334832),
    orbRingA = Color(0xFF7BA076),
    orbRingB = Color(0xFFB4975C),
    ribbonColors = listOf(
        Color(0xFF445E43),
        Color(0xFF7BA076),
        Color(0xFFB4975C),
        Color(0xFF9EC2A8),
        Color(0xFF5E7C5C)
    )
)

/**
 * 3. قهوة ونحاس (Espresso & Copper) — Cozy dark roasted coffee & brushed copper.
 */
val EspressoCopperColors = NadiaColors(
    mode = AppThemeMode.OBSIDIAN,
    isDark = true,
    background = Color(0xFF110D0B),
    backgroundOrbPrimary = Color(0xFFD98B5A),
    backgroundOrbSecondary = Color(0xFF824E34),
    auroraColorA = Color(0xFFD98B5A),
    auroraColorB = Color(0xFF824E34),
    auroraColorC = Color(0xFF593828),
    auroraColorD = Color(0xFF3F4E59),
    surface = Color(0xFF1D1714),
    glassSurface = Color(0xEB1D1714),        // 92% smoked walnut card
    glassSurfaceStrong = Color(0xF5241D19),  // 96% elevated smoked walnut
    glassCapsuleActive = Color(0x2BD98B5A),
    glassBorder = Color(0x1CFFE0C4),         // 11% soft warm bronze hairline
    glassBorderHighlight = Color(0x30FFE0C4),
    glassShadowTint = Color(0x6B000000),
    barBg = Color(0xF217120F),
    accent = Color(0xFFD98B5A),
    accentDeep = Color(0xFFBC7143),
    accentSoft = Color(0x2BD98B5A),
    accentSecondary = Color(0xFFF0C9A4),
    onAccent = Color(0xFF180E08),
    textPrimary = Color(0xFFF6EDE4),
    textSecondary = Color(0xFFC2B0A1),
    textMuted = Color(0xFF8B796B),
    divider = Color(0x1CFFE0C4),
    heartRed = Color(0xFFE86A60),
    recordingRed = Color(0xFFE86A60),
    recordingRedSoft = Color(0x28E86A60),
    orbCoreLight = Color(0xFFF5D3B3),
    orbCoreDeep = Color(0xFFBC7143),
    orbRingA = Color(0xFFD98B5A),
    orbRingB = Color(0xFFF0C9A4),
    ribbonColors = listOf(
        Color(0xFFD98B5A),
        Color(0xFFF0C9A4),
        Color(0xFF7E96A8),
        Color(0xFFBC7143),
        Color(0xFFFFE2C7)
    )
)

/**
 * 4. لافندر وبورسلين (Lavender & Porcelain) — Airy editorial pastel with rose-gold shimmer.
 */
val LavenderPorcelainColors = NadiaColors(
    mode = AppThemeMode.LAVENDER,
    isDark = false,
    background = Color(0xFFF3F0F8),
    backgroundOrbPrimary = Color(0xFF9A84CE),
    backgroundOrbSecondary = Color(0xFFD89EAE),
    auroraColorA = Color(0xFF9A84CE),
    auroraColorB = Color(0xFFD89EAE),
    auroraColorC = Color(0xFFB7CAE0),
    auroraColorD = Color(0xFFE4D8F2),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xE6FFFFFF),        // 90% porcelain frosted card
    glassSurfaceStrong = Color(0xF5FFFFFF),  // 96% elevated porcelain card
    glassCapsuleActive = Color(0x1F5C477D),
    glassBorder = Color(0x1F543E76),         // 12% whisper plum hairline
    glassBorderHighlight = Color(0xB3FFFFFF),
    glassShadowTint = Color(0x1433224A),
    barBg = Color(0xF2FDFCFF),
    accent = Color(0xFF5C477D),
    accentDeep = Color(0xFF483666),
    accentSoft = Color(0x1F5C477D),
    accentSecondary = Color(0xFFC88F9B),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1E1828),
    textSecondary = Color(0xFF5B4E6E),
    textMuted = Color(0xFF847896),
    divider = Color(0x1F543E76),
    heartRed = Color(0xFFC95E7C),
    recordingRed = Color(0xFFC95E7C),
    recordingRedSoft = Color(0x20C95E7C),
    orbCoreLight = Color(0xFFD8CBEB),
    orbCoreDeep = Color(0xFF483666),
    orbRingA = Color(0xFF9B82C4),
    orbRingB = Color(0xFFC88F9B),
    ribbonColors = listOf(
        Color(0xFF5C477D),
        Color(0xFF9B82C4),
        Color(0xFFC88F9B),
        Color(0xFF7EB5D1),
        Color(0xFFB79ED8)
    )
)

/**
 * 5. زمرد ليلي (Midnight Emerald) — Regal dark emerald-obsidian with antique gold.
 */
val MidnightEmeraldColors = NadiaColors(
    mode = AppThemeMode.EMERALD,
    isDark = true,
    background = Color(0xFF0A1411),
    backgroundOrbPrimary = Color(0xFF2A7B67),
    backgroundOrbSecondary = Color(0xFFDFB86C),
    auroraColorA = Color(0xFF2A7B67),
    auroraColorB = Color(0xFFDFB86C),
    auroraColorC = Color(0xFF1D4D42),
    auroraColorD = Color(0xFF4FB096),
    surface = Color(0xFF121E1A),
    glassSurface = Color(0xEB121E1A),        // 92% smoked emerald card
    glassSurfaceStrong = Color(0xF5162520),  // 96% elevated emerald card
    glassCapsuleActive = Color(0x29DFB86C),
    glassBorder = Color(0x1FC6E8DA),         // 12% whisper mint hairline
    glassBorderHighlight = Color(0x30C6E8DA),
    glassShadowTint = Color(0x6B000000),
    barBg = Color(0xF20E1814),
    accent = Color(0xFFDFB86C),
    accentDeep = Color(0xFFC79F52),
    accentSoft = Color(0x29DFB86C),
    accentSecondary = Color(0xFF4FB096),
    onAccent = Color(0xFF111610),
    textPrimary = Color(0xFFF1F6F3),
    textSecondary = Color(0xFFA9BFB6),
    textMuted = Color(0xFF738C82),
    divider = Color(0x1FC6E8DA),
    heartRed = Color(0xFFEC6D72),
    recordingRed = Color(0xFFEC6D72),
    recordingRedSoft = Color(0x28EC6D72),
    orbCoreLight = Color(0xFFF4DFB0),
    orbCoreDeep = Color(0xFFC79F52),
    orbRingA = Color(0xFF4FB096),
    orbRingB = Color(0xFFDFB86C),
    ribbonColors = listOf(
        Color(0xFF4FB096),
        Color(0xFFDFB86C),
        Color(0xFF8EE0C8),
        Color(0xFF2A7B67),
        Color(0xFFF4DFB0)
    )
)

// Backward-compatible aliases
val OceanTealColors = TerracottaLinenColors
val CleanLightColors = OliveSageColors
val RichDarkColors = EspressoCopperColors
val SunsetOpalColors = TerracottaLinenColors
val PurePearlOpalColors = OliveSageColors
val ObsidianSunsetColors = EspressoCopperColors
val LightNadiaColors = OliveSageColors
val DarkNadiaColors = EspressoCopperColors

val LocalNadiaColors = staticCompositionLocalOf { TerracottaLinenColors }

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
        AppThemeMode.SUNSET -> TerracottaLinenColors
        AppThemeMode.PEARL -> OliveSageColors
        AppThemeMode.OBSIDIAN -> EspressoCopperColors
        AppThemeMode.LAVENDER -> LavenderPorcelainColors
        AppThemeMode.EMERALD -> MidnightEmeraldColors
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
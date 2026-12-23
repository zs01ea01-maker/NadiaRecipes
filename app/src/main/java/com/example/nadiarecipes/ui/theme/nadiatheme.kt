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
    /** غروب العيلة (Family Sunset) — v13 default dark theme, pink/orange on deep plum. */
    FAMILY_SUNSET("sunset"),
    /** فانوس السطوح (Rooftop Lantern) — dark plum & gold. */
    OBSIDIAN("lantern"),
    /** شرفة إسكندرية (Alexandria Balcony) — light sea blue. Internal name kept for manifest aliases. */
    SUNSET("alex"),
    /** سوق التوابل (Spice Market) — light warm cream. */
    PEARL("spice");

    val isDark: Boolean get() = this == FAMILY_SUNSET || this == OBSIDIAN

    companion object {
        fun fromKey(key: String?): AppThemeMode = when (key?.lowercase()) {
            "sunset" -> FAMILY_SUNSET
            "alex", "ocean" -> SUNSET
            "spice", "light", "pearl" -> PEARL
            "lantern", "dark", "obsidian" -> OBSIDIAN
            else -> FAMILY_SUNSET
        }
    }
}

@Immutable
data class NadiaColors(
    val mode: AppThemeMode,
    val isDark: Boolean,
    val background: Color,
    val backgroundTop: Color,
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
) {
    val accentSecondary: Color get() = accentDeep
}

val FamilySunsetColors = NadiaColors(
    mode = AppThemeMode.FAMILY_SUNSET, isDark = true,
    background = Color(0xFF17101F), backgroundTop = Color(0xFF2B1247),
    backgroundOrbPrimary = Color(0xFFFF9E5E), backgroundOrbSecondary = Color(0xFF7B2FF7),
    auroraColorA = Color(0xFFFF9E5E), auroraColorB = Color(0xFF7B2FF7), auroraColorC = Color(0xFFFF2E7E), auroraColorD = Color(0xFF2B1247),
    surface = Color(0xFF241635), glassSurface = Color(0x14FFFFFF), glassSurfaceStrong = Color(0x1FFFFFFF),
    glassCapsuleActive = Color(0x2EFFFFFF), glassBorder = Color(0x29FFFFFF),
    glassBorderHighlight = Color(0x4DFFFFFF), glassShadowTint = Color(0x40000000),
    accent = Color(0xFFFF2E7E), accentDeep = Color(0xFFFF7A5E), accentSoft = Color(0x26FF2E7E),
    onAccent = Color.White, textPrimary = Color(0xFFFFFFFF), textSecondary = Color(0xD9FFFFFF),
    textMuted = Color(0xB8FFFFFF), divider = Color(0x24FFFFFF), heartRed = Color(0xFFFF2E7E),
    recordingRed = Color(0xFFFF2E7E), recordingRedSoft = Color(0x26FF2E7E),
    orbCoreLight = Color(0xFFFF7A5E), orbCoreDeep = Color(0xFFFF2E7E),
    orbRingA = Color(0xFFFF7A5E), orbRingB = Color(0xFFFF2E7E)
)

val LanternColors = NadiaColors(
    mode = AppThemeMode.OBSIDIAN, isDark = true,
    background = Color(0xFF17111D), backgroundTop = Color(0xFF2A1A33),
    backgroundOrbPrimary = Color(0xFFD4A24E), backgroundOrbSecondary = Color(0xFF5B1B8F),
    auroraColorA = Color(0xFFD4A24E), auroraColorB = Color(0xFF5B1B8F), auroraColorC = Color(0xFFB57E2E), auroraColorD = Color(0xFF2A1A33),
    surface = Color(0xFF241A2E), glassSurface = Color(0x14FFFFFF), glassSurfaceStrong = Color(0x1FFFFFFF),
    glassCapsuleActive = Color(0x2ED4A24E), glassBorder = Color(0x29FFFFFF),
    glassBorderHighlight = Color(0x4DFFFFFF), glassShadowTint = Color(0x40000000),
    accent = Color(0xFFD4A24E), accentDeep = Color(0xFFB57E2E), accentSoft = Color(0x26D4A24E),
    onAccent = Color.White, textPrimary = Color(0xFFFFFFFF), textSecondary = Color(0xD9FFFFFF),
    textMuted = Color(0xB8FFFFFF), divider = Color(0x24FFFFFF), heartRed = Color(0xFFD4A24E),
    recordingRed = Color(0xFFD4A24E), recordingRedSoft = Color(0x26D4A24E),
    orbCoreLight = Color(0xFFB57E2E), orbCoreDeep = Color(0xFFD4A24E),
    orbRingA = Color(0xFFB57E2E), orbRingB = Color(0xFFD4A24E)
)

val AlexandriaColors = NadiaColors(
    mode = AppThemeMode.SUNSET, isDark = false,
    background = Color(0xFFF2F8FC), backgroundTop = Color(0xFFDCEEF8),
    backgroundOrbPrimary = Color(0xFF2EC8E6), backgroundOrbSecondary = Color(0xFF1466B8),
    auroraColorA = Color(0xFF2EC8E6), auroraColorB = Color(0xFF1466B8), auroraColorC = Color(0xFF0E7FB8), auroraColorD = Color(0xFFDCEEF8),
    surface = Color(0xFFFFFFFF), glassSurface = Color(0x73FFFFFF), glassSurfaceStrong = Color(0x8CFFFFFF),
    glassCapsuleActive = Color(0x330E7FB8), glassBorder = Color(0xA6FFFFFF),
    glassBorderHighlight = Color(0xB3FFFFFF), glassShadowTint = Color(0x140E7FB8),
    accent = Color(0xFF0E7FB8), accentDeep = Color(0xFF2EC8E6), accentSoft = Color(0x1F0E7FB8),
    onAccent = Color.White, textPrimary = Color(0xFF12314A), textSecondary = Color(0xA612314A),
    textMuted = Color(0x9E12314A), divider = Color(0x2412314A), heartRed = Color(0xFF0E7FB8),
    recordingRed = Color(0xFF0E7FB8), recordingRedSoft = Color(0x1F0E7FB8),
    orbCoreLight = Color(0xFF2EC8E6), orbCoreDeep = Color(0xFF0E7FB8),
    orbRingA = Color(0xFF2EC8E6), orbRingB = Color(0xFF0E7FB8)
)

val SpiceMarketColors = NadiaColors(
    mode = AppThemeMode.PEARL, isDark = false,
    background = Color(0xFFFDF6EC), backgroundTop = Color(0xFFFBE9D2),
    backgroundOrbPrimary = Color(0xFFE89B3C), backgroundOrbSecondary = Color(0xFFC2451E),
    auroraColorA = Color(0xFFE89B3C), auroraColorB = Color(0xFFC2451E), auroraColorC = Color(0xFFC2451E), auroraColorD = Color(0xFFFBE9D2),
    surface = Color(0xFFFFFFFF), glassSurface = Color(0x6BFFFFFF), glassSurfaceStrong = Color(0x85FFFFFF),
    glassCapsuleActive = Color(0x33C2451E), glassBorder = Color(0x99FFFFFF),
    glassBorderHighlight = Color(0xB3FFFFFF), glassShadowTint = Color(0x14C2451E),
    accent = Color(0xFFC2451E), accentDeep = Color(0xFFE89B3C), accentSoft = Color(0x1FC2451E),
    onAccent = Color.White, textPrimary = Color(0xFF4A2410), textSecondary = Color(0xA64A2410),
    textMuted = Color(0x9E4A2410), divider = Color(0x264A2410), heartRed = Color(0xFFC2451E),
    recordingRed = Color(0xFFC2451E), recordingRedSoft = Color(0x1FC2451E),
    orbCoreLight = Color(0xFFE89B3C), orbCoreDeep = Color(0xFFC2451E),
    orbRingA = Color(0xFFE89B3C), orbRingB = Color(0xFFC2451E)
)

// Backward-compatible aliases (so no existing screen breaks)
val OceanTealColors = AlexandriaColors
val CleanLightColors = SpiceMarketColors
val RichDarkColors = LanternColors
val SunsetOpalColors = AlexandriaColors
val PurePearlOpalColors = SpiceMarketColors
val ObsidianSunsetColors = LanternColors
val LightNadiaColors = SpiceMarketColors
val DarkNadiaColors = LanternColors

val LocalNadiaColors = staticCompositionLocalOf { FamilySunsetColors }

object NadiaTheme {
    val colors: NadiaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNadiaColors.current
}

@Composable
fun NadiaRecipesTheme(
    themeMode: AppThemeMode = AppThemeMode.FAMILY_SUNSET,
    content: @Composable () -> Unit
) {
    val nadiaColors = when (themeMode) {
        AppThemeMode.FAMILY_SUNSET -> FamilySunsetColors
        AppThemeMode.OBSIDIAN -> LanternColors
        AppThemeMode.SUNSET -> AlexandriaColors
        AppThemeMode.PEARL -> SpiceMarketColors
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
            primary = nadiaColors.accent,
            onPrimary = Color.White,
            secondary = nadiaColors.accentDeep,
            onSecondary = Color.White,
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
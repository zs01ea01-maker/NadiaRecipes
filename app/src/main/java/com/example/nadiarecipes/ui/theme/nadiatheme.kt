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
 * 1. Ocean Teal ("بحري") — Calm sea-glass mist with smooth animated aqua/teal/sand-gold aurora and milky frosted cards.
 */
val OceanTealColors = NadiaColors(
    mode = AppThemeMode.SUNSET,
    isDark = false,
    background = Color(0xFFE4EEED),
    backgroundOrbPrimary = Color(0xFF9AD0CE),
    backgroundOrbSecondary = Color(0xFFB6D2DC),
    auroraColorA = Color(0xFF59AAA7),
    auroraColorB = Color(0xFF70A4C4),
    auroraColorC = Color(0xFFE3CEA0),
    auroraColorD = Color(0xFF8ED0C2),
    surface = Color(0xFFF5FAFA),
    glassSurface = Color(0xE3FFFFFF),        // 89% milky sea-glass frosted fill
    glassSurfaceStrong = Color(0xF2FFFFFF),  // 95% milky elevated card
    glassCapsuleActive = Color(0x1E1F7376),
    glassBorder = Color(0x1A18494D),         // whisper-thin 10% hairline rim
    glassBorderHighlight = Color(0x99FFFFFF),
    glassShadowTint = Color(0x140E3B43),
    accent = Color(0xFF1F7376),
    accentDeep = Color(0xFF175B5E),
    accentSoft = Color(0x1C1F7376),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF112528),
    textSecondary = Color(0xFF3E5A5E),
    textMuted = Color(0xFF6B8488),
    divider = Color(0x1818494D),
    heartRed = Color(0xFFDC4C58),
    recordingRed = Color(0xFFD14B43),
    recordingRedSoft = Color(0x20D14B43),
    orbCoreLight = Color(0xFFB0E2DF),
    orbCoreDeep = Color(0xFF175B5E),
    orbRingA = Color(0xFF5EB5B2),
    orbRingB = Color(0xFF7CAFD4)
)

/**
 * 2. Clean Light ("فاتح") — Crisp alabaster-mist with subtle sky-blue/lilac aurora and clean frosted white cards.
 */
val CleanLightColors = NadiaColors(
    mode = AppThemeMode.PEARL,
    isDark = false,
    background = Color(0xFFECF1F6),
    backgroundOrbPrimary = Color(0xFF9AC5E8),
    backgroundOrbSecondary = Color(0xFFC1C9EE),
    auroraColorA = Color(0xFF69A5D8),
    auroraColorB = Color(0xFF8C9FE3),
    auroraColorC = Color(0xFFA8D7E8),
    auroraColorD = Color(0xFFD6CEE9),
    surface = Color(0xFFF8FAFD),
    glassSurface = Color(0xE8FFFFFF),        // 91% crisp milky frosted card
    glassSurfaceStrong = Color(0xF5FFFFFF),  // 96% crisp elevated card
    glassCapsuleActive = Color(0x1A2E6291),
    glassBorder = Color(0x181E3A54),         // whisper-thin 9% slate hairline rim
    glassBorderHighlight = Color(0x99FFFFFF),
    glassShadowTint = Color(0x14172B40),
    accent = Color(0xFF346894),
    accentDeep = Color(0xFF26537A),
    accentSoft = Color(0x1A2E6291),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF14202B),
    textSecondary = Color(0xFF425466),
    textMuted = Color(0xFF6D7E91),
    divider = Color(0x181E3A54),
    heartRed = Color(0xFFD94A5E),
    recordingRed = Color(0xFFD24D5C),
    recordingRedSoft = Color(0x20D24D5C),
    orbCoreLight = Color(0xFFC7E0F7),
    orbCoreDeep = Color(0xFF26537A),
    orbRingA = Color(0xFF75B0DE),
    orbRingB = Color(0xFF9DA7E3)
)

/**
 * 3. Rich Dark ("غامق") — Deep obsidian-charcoal with warm champagne-gold/slate aurora and smoked-graphite cards.
 */
val RichDarkColors = NadiaColors(
    mode = AppThemeMode.OBSIDIAN,
    isDark = true,
    background = Color(0xFF0B0E13),
    backgroundOrbPrimary = Color(0xFF1B2433),
    backgroundOrbSecondary = Color(0xFF2C2318),
    auroraColorA = Color(0xFFDFB87A),
    auroraColorB = Color(0xFF486F96),
    auroraColorC = Color(0xFF5D4D6E),
    auroraColorD = Color(0xFF2A4F5A),
    surface = Color(0xFF141820),
    glassSurface = Color(0xEC161B23),        // 92% rich smoked graphite card
    glassSurfaceStrong = Color(0xF51B212B),  // 96% elevated smoked graphite
    glassCapsuleActive = Color(0x26E2BE84),
    glassBorder = Color(0x18FFFFFF),         // whisper-thin 9% hairline rim
    glassBorderHighlight = Color(0x2BFFFFFF),
    glassShadowTint = Color(0x66000000),
    accent = Color(0xFFE2BE84),
    accentDeep = Color(0xFFD4AC6D),
    accentSoft = Color(0x24E2BE84),
    onAccent = Color(0xFF14110C),
    textPrimary = Color(0xFFF3F5F8),
    textSecondary = Color(0xFFB3BCCB),
    textMuted = Color(0xFF7E8899),
    divider = Color(0x16FFFFFF),
    heartRed = Color(0xFFE55359),
    recordingRed = Color(0xFFE55E58),
    recordingRedSoft = Color(0x28E55E58),
    orbCoreLight = Color(0xFFF3DEB8),
    orbCoreDeep = Color(0xFFC99B58),
    orbRingA = Color(0xFFE2BE84),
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
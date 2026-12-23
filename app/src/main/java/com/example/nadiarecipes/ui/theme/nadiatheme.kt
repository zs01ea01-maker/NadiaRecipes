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
    /** "سوق التوابل" (Spice Market) — saffron, paprika and turmeric on warm cream. */
    SPICE("spice"),
    /** "شرفة إسكندرية" (Alexandria Balcony) — sea breeze teal with coral and sand. */
    ALEXANDRIA("alexandria"),
    /** "فانوس السطوح" (Rooftop Lantern) — deep violet night lit by lantern gold. */
    LANTERN("lantern"),
    /** "ياسمين الصبح" (Morning Jasmine) — soft rose, leaf green and butter cream. */
    JASMINE("jasmine"),
    /** "خزف الفيوم الأزرق" (Fayoum Blue Pottery) — cobalt and turquoise glaze on sandy clay. */
    FAYOUM("fayoum");

    val isDark: Boolean get() = this == LANTERN

    companion object {
        fun fromKey(key: String?): AppThemeMode = when (key?.lowercase()) {
            "spice", "terracotta", "ocean", "sunset" -> SPICE
            "alexandria", "sage", "pearl" -> ALEXANDRIA
            "lantern", "espresso", "dark", "obsidian", "emerald", "midnight" -> LANTERN
            "jasmine", "lavender", "lilac", "light" -> JASMINE
            "fayoum" -> FAYOUM
            else -> SPICE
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
 * 1. سوق التوابل (Spice Market) — saffron, paprika and turmeric on warm cream.
 */
val SpiceMarketColors = NadiaColors(
    mode = AppThemeMode.SPICE,
    isDark = false,
    background = Color(0xFFFFF3DF),
    backgroundOrbPrimary = Color(0xFFF6B73C),
    backgroundOrbSecondary = Color(0xFFF08A5D),
    auroraColorA = Color(0xFFF6B73C),
    auroraColorB = Color(0xFFF08A5D),
    auroraColorC = Color(0xFFE79A00),
    auroraColorD = Color(0xFFFBE3C2),
    surface = Color(0xFFFFFCF6),
    glassSurface = Color(0xE6FFFCF6),
    glassSurfaceStrong = Color(0xF5FFFEFA),
    glassCapsuleActive = Color(0x21C2410C),
    glassBorder = Color(0x249A3412),
    glassBorderHighlight = Color(0xB3FFFFFF),
    glassShadowTint = Color(0x16522C18),
    barBg = Color(0xF2FFF8EC),
    accent = Color(0xFFC2410C),
    accentDeep = Color(0xFF9A3412),
    accentSoft = Color(0x21C2410C),
    accentSecondary = Color(0xFFE79A00),
    onAccent = Color(0xFFFFF8EC),
    textPrimary = Color(0xFF3A1D10),
    textSecondary = Color(0xFF7A4A2E),
    textMuted = Color(0xFFA07A5A),
    divider = Color(0x249A3412),
    heartRed = Color(0xFFD63A2F),
    recordingRed = Color(0xFFD63A2F),
    recordingRedSoft = Color(0x20D63A2F),
    orbCoreLight = Color(0xFFFBD9A7),
    orbCoreDeep = Color(0xFF9A3412),
    orbRingA = Color(0xFFC2410C),
    orbRingB = Color(0xFFE79A00),
    ribbonColors = listOf(
        Color(0xFFC2410C),
        Color(0xFFE79A00),
        Color(0xFFF6B73C),
        Color(0xFFD63A2F),
        Color(0xFFF08A5D)
    )
)

/**
 * 2. شرفة إسكندرية (Alexandria Balcony) — sea-breeze teal with coral and sand.
 */
val AlexandriaBalconyColors = NadiaColors(
    mode = AppThemeMode.ALEXANDRIA,
    isDark = false,
    background = Color(0xFFEAF6F7),
    backgroundOrbPrimary = Color(0xFF7DD3E0),
    backgroundOrbSecondary = Color(0xFFF6C39A),
    auroraColorA = Color(0xFF7DD3E0),
    auroraColorB = Color(0xFFF6C39A),
    auroraColorC = Color(0xFFF27059),
    auroraColorD = Color(0xFFD7EEF0),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xE6FFFFFF),
    glassSurfaceStrong = Color(0xF5FFFFFF),
    glassCapsuleActive = Color(0x210E7490),
    glassBorder = Color(0x210E7490),
    glassBorderHighlight = Color(0xB3FFFFFF),
    glassShadowTint = Color(0x14104050),
    barBg = Color(0xF2F7FDFD),
    accent = Color(0xFF0E7490),
    accentDeep = Color(0xFF155E75),
    accentSoft = Color(0x210E7490),
    accentSecondary = Color(0xFFF27059),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF10303C),
    textSecondary = Color(0xFF3F5F6B),
    textMuted = Color(0xFF6E8A94),
    divider = Color(0x210E7490),
    heartRed = Color(0xFFE05260),
    recordingRed = Color(0xFFE05260),
    recordingRedSoft = Color(0x20E05260),
    orbCoreLight = Color(0xFFBDEEF5),
    orbCoreDeep = Color(0xFF155E75),
    orbRingA = Color(0xFF0E7490),
    orbRingB = Color(0xFFF27059),
    ribbonColors = listOf(
        Color(0xFF0E7490),
        Color(0xFF7DD3E0),
        Color(0xFFF27059),
        Color(0xFFF6C39A),
        Color(0xFF155E75)
    )
)

/**
 * 3. فانوس السطوح (Rooftop Lantern) — deep violet night lit by lantern gold and rose.
 */
val RooftopLanternColors = NadiaColors(
    mode = AppThemeMode.LANTERN,
    isDark = true,
    background = Color(0xFF17112B),
    backgroundOrbPrimary = Color(0xFF5B3FA8),
    backgroundOrbSecondary = Color(0xFF8A2D5B),
    auroraColorA = Color(0xFFF5B841),
    auroraColorB = Color(0xFFD94F7A),
    auroraColorC = Color(0xFF5B3FA8),
    auroraColorD = Color(0xFF2A1B4D),
    surface = Color(0xFF241A3E),
    glassSurface = Color(0xEB241A3E),
    glassSurfaceStrong = Color(0xF52B204A),
    glassCapsuleActive = Color(0x29F5B841),
    glassBorder = Color(0x1CFFE0B0),
    glassBorderHighlight = Color(0x30FFE0B0),
    glassShadowTint = Color(0x6B000000),
    barBg = Color(0xF21A1330),
    accent = Color(0xFFF5B841),
    accentDeep = Color(0xFFD99A26),
    accentSoft = Color(0x29F5B841),
    accentSecondary = Color(0xFFD94F7A),
    onAccent = Color(0xFF2A1602),
    textPrimary = Color(0xFFF7EFFF),
    textSecondary = Color(0xFFCBBCE4),
    textMuted = Color(0xFF9787B5),
    divider = Color(0x1CFFE0B0),
    heartRed = Color(0xFFFB7185),
    recordingRed = Color(0xFFFB7185),
    recordingRedSoft = Color(0x20FB7185),
    orbCoreLight = Color(0xFFFDE3A7),
    orbCoreDeep = Color(0xFFB97E16),
    orbRingA = Color(0xFFF5B841),
    orbRingB = Color(0xFFD94F7A),
    ribbonColors = listOf(
        Color(0xFFF5B841),
        Color(0xFFD94F7A),
        Color(0xFF8B6FD8),
        Color(0xFFFDE3A7),
        Color(0xFF5B3FA8)
    )
)

/**
 * 4. ياسمين الصبح (Morning Jasmine) — soft rose, leaf green and butter cream.
 */
val MorningJasmineColors = NadiaColors(
    mode = AppThemeMode.JASMINE,
    isDark = false,
    background = Color(0xFFFFF6F1),
    backgroundOrbPrimary = Color(0xFFF9C6D3),
    backgroundOrbSecondary = Color(0xFFCDE7B8),
    auroraColorA = Color(0xFFF9C6D3),
    auroraColorB = Color(0xFFCDE7B8),
    auroraColorC = Color(0xFFF3D9A4),
    auroraColorD = Color(0xFFFBE7EC),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xE6FFFFFF),
    glassSurfaceStrong = Color(0xF5FFFFFF),
    glassCapsuleActive = Color(0x1FC94F7C),
    glassBorder = Color(0x1F8A4058),
    glassBorderHighlight = Color(0xB3FFFFFF),
    glassShadowTint = Color(0x144A2432),
    barBg = Color(0xF2FFFAF7),
    accent = Color(0xFFC94F7C),
    accentDeep = Color(0xFFA83A63),
    accentSoft = Color(0x1FC94F7C),
    accentSecondary = Color(0xFF7FB069),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF3D2430),
    textSecondary = Color(0xFF6E4A58),
    textMuted = Color(0xFF9A7682),
    divider = Color(0x1F8A4058),
    heartRed = Color(0xFFE14B6D),
    recordingRed = Color(0xFFE14B6D),
    recordingRedSoft = Color(0x20E14B6D),
    orbCoreLight = Color(0xFFFBDCE6),
    orbCoreDeep = Color(0xFFA83A63),
    orbRingA = Color(0xFFC94F7C),
    orbRingB = Color(0xFF7FB069),
    ribbonColors = listOf(
        Color(0xFFC94F7C),
        Color(0xFFF2A7BC),
        Color(0xFF7FB069),
        Color(0xFFF3D9A4),
        Color(0xFFA83A63)
    )
)

/**
 * 5. خزف الفيوم الأزرق (Fayoum Blue Pottery) — cobalt and turquoise glaze on sandy clay.
 */
val FayoumPotteryColors = NadiaColors(
    mode = AppThemeMode.FAYOUM,
    isDark = false,
    background = Color(0xFFF4EFE3),
    backgroundOrbPrimary = Color(0xFF8FB6F2),
    backgroundOrbSecondary = Color(0xFFE4C98F),
    auroraColorA = Color(0xFF8FB6F2),
    auroraColorB = Color(0xFFE4C98F),
    auroraColorC = Color(0xFF0FA3A3),
    auroraColorD = Color(0xFFDFE9FB),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xE6FFFFFF),
    glassSurfaceStrong = Color(0xF5FFFFFF),
    glassCapsuleActive = Color(0x1F1D4FB8),
    glassBorder = Color(0x1F1D4FB8),
    glassBorderHighlight = Color(0xB3FFFFFF),
    glassShadowTint = Color(0x14142A52),
    barBg = Color(0xF2FAF8F2),
    accent = Color(0xFF1D4FB8),
    accentDeep = Color(0xFF173E8F),
    accentSoft = Color(0x1F1D4FB8),
    accentSecondary = Color(0xFF0FA3A3),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF14264A),
    textSecondary = Color(0xFF43557A),
    textMuted = Color(0xFF7585A3),
    divider = Color(0x1F1D4FB8),
    heartRed = Color(0xFFD64550),
    recordingRed = Color(0xFFD64550),
    recordingRedSoft = Color(0x20D64550),
    orbCoreLight = Color(0xFFCFE0FB),
    orbCoreDeep = Color(0xFF173E8F),
    orbRingA = Color(0xFF1D4FB8),
    orbRingB = Color(0xFF0FA3A3),
    ribbonColors = listOf(
        Color(0xFF1D4FB8),
        Color(0xFF0FA3A3),
        Color(0xFF8FB6F2),
        Color(0xFFE4C98F),
        Color(0xFF173E8F)
    )
)

// Backward-compatible aliases (old theme names now point at the closest new theme)
val TerracottaLinenColors = SpiceMarketColors
val OliveSageColors = AlexandriaBalconyColors
val EspressoCopperColors = RooftopLanternColors
val LavenderPorcelainColors = MorningJasmineColors
val MidnightEmeraldColors = FayoumPotteryColors
val OceanTealColors = AlexandriaBalconyColors
val CleanLightColors = MorningJasmineColors
val RichDarkColors = RooftopLanternColors
val SunsetOpalColors = SpiceMarketColors
val PurePearlOpalColors = MorningJasmineColors
val ObsidianSunsetColors = RooftopLanternColors
val LightNadiaColors = MorningJasmineColors
val DarkNadiaColors = RooftopLanternColors

val LocalNadiaColors = staticCompositionLocalOf { SpiceMarketColors }

object NadiaTheme {
    val colors: NadiaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNadiaColors.current
}

@Composable
fun NadiaRecipesTheme(
    themeMode: AppThemeMode = if (isSystemInDarkTheme()) AppThemeMode.LANTERN else AppThemeMode.SPICE,
    content: @Composable () -> Unit
) {
    val nadiaColors = when (themeMode) {
        AppThemeMode.SPICE -> SpiceMarketColors
        AppThemeMode.ALEXANDRIA -> AlexandriaBalconyColors
        AppThemeMode.LANTERN -> RooftopLanternColors
        AppThemeMode.JASMINE -> MorningJasmineColors
        AppThemeMode.FAYOUM -> FayoumPotteryColors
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
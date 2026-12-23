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
    /** شرفة إسكندرية (Alexandria Balcony) — internal enum kept as SUNSET for AndroidManifest activity-alias compatibility. */
    SUNSET("alex"),
    /** سوق التوابل (Spice Market) — warm cream & terracotta. */
    PEARL("spice"),
    /** فانوس السطوح (Rooftop Lantern) — royal plum midnight, gold & rose. */
    OBSIDIAN("lantern");

    val isDark: Boolean get() = this == OBSIDIAN

    companion object {
        fun fromKey(key: String?): AppThemeMode = when (key?.lowercase()) {
            "alex", "ocean", "sunset" -> SUNSET
            "spice", "light", "pearl" -> PEARL
            "lantern", "dark", "obsidian" -> OBSIDIAN
            else -> OBSIDIAN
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
) {
    val accentSecondary: Color get() = accentDeep
}

/**
 * 1. شرفة إسكندرية (Alexandria Balcony) — Sea-glass mist with teal (#0E7490) → coral (#F27059).
 */
val AlexandriaColors = NadiaColors(
    mode = AppThemeMode.SUNSET,
    isDark = false,
    background = Color(0xFFEAF6F7),
    backgroundOrbPrimary = Color(0xFF7DD3E0),
    backgroundOrbSecondary = Color(0xFFF27059),
    auroraColorA = Color(0xFF7DD3E0),
    auroraColorB = Color(0xFF0E7490),
    auroraColorC = Color(0xFFF27059),
    auroraColorD = Color(0xFFB5E6EE),
    surface = Color(0xFFF5FBFB),
    glassSurface = Color(0x99FFFFFF),        // rgba(255,255,255,0.60)
    glassSurfaceStrong = Color(0xD9FFFFFF),  // rich frosted white
    glassCapsuleActive = Color(0xFFFFFFFF),
    glassBorder = Color(0x1A10303C),         // ultra-subtle hairline
    glassBorderHighlight = Color(0x73FFFFFF),
    glassShadowTint = Color(0x140E7490),
    accent = Color(0xFF0E7490),
    accentDeep = Color(0xFFF27059),          // gradient end (accent2)
    accentSoft = Color(0x1F0E7490),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF10303C),
    textSecondary = Color(0xFF325966),
    textMuted = Color(0xFF60838F),
    divider = Color(0x1A10303C),
    heartRed = Color(0xFFF27059),
    recordingRed = Color(0xFFD94A56),
    recordingRedSoft = Color(0x20D94A56),
    orbCoreLight = Color(0xFF7DD3E0),
    orbCoreDeep = Color(0xFF0E7490),
    orbRingA = Color(0xFF0E7490),
    orbRingB = Color(0xFFF27059)
)

/**
 * 2. سوق التوابل (Spice Market) — Warm cream with terracotta (#C2410C) → saffron (#E79A00).
 */
val SpiceMarketColors = NadiaColors(
    mode = AppThemeMode.PEARL,
    isDark = false,
    background = Color(0xFFFFF3DF),
    backgroundOrbPrimary = Color(0xFFF08A5D),
    backgroundOrbSecondary = Color(0xFFE79A00),
    auroraColorA = Color(0xFFF08A5D),
    auroraColorB = Color(0xFFE79A00),
    auroraColorC = Color(0xFFC2410C),
    auroraColorD = Color(0xFFF8D096),
    surface = Color(0xFFFFF9EE),
    glassSurface = Color(0x8CFFFFFF),        // rgba(255,255,255,0.55)
    glassSurfaceStrong = Color(0xD4FFFFFF),
    glassCapsuleActive = Color(0xFFFFFFFF),
    glassBorder = Color(0x1A3A1D10),         // ultra-subtle warm hairline
    glassBorderHighlight = Color(0x73FFFFFF),
    glassShadowTint = Color(0x18C2410C),
    accent = Color(0xFFC2410C),
    accentDeep = Color(0xFFE79A00),          // gradient end (accent2)
    accentSoft = Color(0x1EC2410C),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF3A1D10),
    textSecondary = Color(0xFF6B412D),
    textMuted = Color(0xFF966B56),
    divider = Color(0x1A3A1D10),
    heartRed = Color(0xFFC2410C),
    recordingRed = Color(0xFFB8321A),
    recordingRedSoft = Color(0x20B8321A),
    orbCoreLight = Color(0xFFF8C27A),
    orbCoreDeep = Color(0xFFC2410C),
    orbRingA = Color(0xFFC2410C),
    orbRingB = Color(0xFFE79A00)
)

/**
 * 3. فانوس السطوح (Rooftop Lantern) — Royal midnight plum (#17112B) with gold (#F5B841) → rose (#D94F7A).
 */
val LanternColors = NadiaColors(
    mode = AppThemeMode.OBSIDIAN,
    isDark = true,
    background = Color(0xFF17112B),
    backgroundOrbPrimary = Color(0xFF5B3FA8),
    backgroundOrbSecondary = Color(0xFFD94F7A),
    auroraColorA = Color(0xFF5B3FA8),
    auroraColorB = Color(0xFFD94F7A),
    auroraColorC = Color(0xFFF5B841),
    auroraColorD = Color(0xFF3E2A75),
    surface = Color(0xFF21183D),
    glassSurface = Color(0x14FFFFFF),        // rgba(255,255,255,0.08)
    glassSurfaceStrong = Color(0x26FFFFFF),  // softly elevated plum glass
    glassCapsuleActive = Color(0x2EF5B841),
    glassBorder = Color(0x14FFFFFF),         // ultra-faint hairline (8%)
    glassBorderHighlight = Color(0x2EFFFFFF),
    glassShadowTint = Color(0x66000000),
    accent = Color(0xFFF5B841),
    accentDeep = Color(0xFFD94F7A),          // gradient end (accent2)
    accentSoft = Color(0x26F5B841),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFF7EFFF),
    textSecondary = Color(0xFFCFC3E0),
    textMuted = Color(0xFF998AAF),
    divider = Color(0x18FFFFFF),
    heartRed = Color(0xFFD94F7A),
    recordingRed = Color(0xFFD94F7A),
    recordingRedSoft = Color(0x28D94F7A),
    orbCoreLight = Color(0xFFF5B841),
    orbCoreDeep = Color(0xFFD94F7A),
    orbRingA = Color(0xFFF5B841),
    orbRingB = Color(0xFFD94F7A)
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

val LocalNadiaColors = staticCompositionLocalOf { LanternColors }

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
        AppThemeMode.SUNSET -> AlexandriaColors
        AppThemeMode.PEARL -> SpiceMarketColors
        AppThemeMode.OBSIDIAN -> LanternColors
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
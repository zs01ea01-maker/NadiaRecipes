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

@Immutable
data class NadiaColors(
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
    val recordingRedSoft: Color
)

val LightNadiaColors = NadiaColors(
    isDark = false,
    background = Color(0xFFF3F8F6),           // Luminous Pearl & Soft Sage
    backgroundOrbPrimary = Color(0xFFBFE2D6),
    backgroundOrbSecondary = Color(0xFFD6E4F7),
    auroraColorA = Color(0xFF8FD3C1),         // Soft iridescent mint-sage
    auroraColorB = Color(0xFFB5CCFA),         // Opal periwinkle shimmer
    auroraColorC = Color(0xFFF7D6E6),         // Subtle pearl rose light
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0x9EFFFFFF),         // 62% frosted white — lets aurora shine through!
    glassSurfaceStrong = Color(0xCCFFFFFF),   // 80% frosted white
    glassCapsuleActive = Color(0xBFFFFFFF),
    glassBorder = Color(0xCCFFFFFF),          // Crisp luminous glass rim
    glassBorderHighlight = Color(0xFFFFFFFF),
    glassShadowTint = Color(0x141D3B32),
    accent = Color(0xFF8DB9AA),               // Soft Sage
    accentDeep = Color(0xFF4C8070),
    accentSoft = Color(0xFFE0EDE8),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF173129),
    textSecondary = Color(0xFF45635A),
    textMuted = Color(0xFF6F877F),
    divider = Color(0xFFCDE0D9),
    heartRed = Color(0xFFE05258),
    recordingRed = Color(0xFFD95B5B),
    recordingRedSoft = Color(0x22D95B5B)
)

val DarkNadiaColors = NadiaColors(
    isDark = true,
    background = Color(0xFF0A0F0E),           // Deep Obsidian
    backgroundOrbPrimary = Color(0xFF1C473C),
    backgroundOrbSecondary = Color(0xFF1D3252),
    auroraColorA = Color(0xFF2FA38A),         // Iridescent emerald aurora
    auroraColorB = Color(0xFF4A6FD6),         // Luminous opal blue
    auroraColorC = Color(0xFF8E5BA8),         // Subtle prism violet glow
    surface = Color(0xFF151E1C),
    glassSurface = Color(0x6E1B2623),         // 43% frosted dark glass — glowing aurora shows right through!
    glassSurfaceStrong = Color(0x991F2C28),   // 60% frosted dark glass
    glassCapsuleActive = Color(0x4D8AB7A8),
    glassBorder = Color(0x52FFFFFF),          // Bright specular glass rim
    glassBorderHighlight = Color(0x88FFFFFF),
    glassShadowTint = Color(0x40000000),
    accent = Color(0xFF8AB7A8),
    accentDeep = Color(0xFF9AC9B9),
    accentSoft = Color(0xFF1F302B),
    onAccent = Color(0xFF0A0F0E),
    textPrimary = Color(0xFFF0F5F3),
    textSecondary = Color(0xFFB5C7C1),
    textMuted = Color(0xFF829790),
    divider = Color(0xFF2B3A35),
    heartRed = Color(0xFFE86B70),
    recordingRed = Color(0xFFE06666),
    recordingRedSoft = Color(0x2CE06666)
)

val LocalNadiaColors = staticCompositionLocalOf { LightNadiaColors }

object NadiaTheme {
    val colors: NadiaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNadiaColors.current
}

private val LightMaterialColors = lightColorScheme(
    primary = LightNadiaColors.accentDeep,
    onPrimary = Color.White,
    secondary = LightNadiaColors.accent,
    onSecondary = LightNadiaColors.textPrimary,
    background = LightNadiaColors.background,
    onBackground = LightNadiaColors.textPrimary,
    surface = LightNadiaColors.surface,
    onSurface = LightNadiaColors.textPrimary,
    surfaceVariant = LightNadiaColors.accentSoft,
    onSurfaceVariant = LightNadiaColors.textSecondary,
    outline = LightNadiaColors.divider,
    error = LightNadiaColors.recordingRed
)

private val DarkMaterialColors = darkColorScheme(
    primary = DarkNadiaColors.accent,
    onPrimary = DarkNadiaColors.onAccent,
    secondary = DarkNadiaColors.accentDeep,
    onSecondary = DarkNadiaColors.onAccent,
    background = DarkNadiaColors.background,
    onBackground = DarkNadiaColors.textPrimary,
    surface = DarkNadiaColors.surface,
    onSurface = DarkNadiaColors.textPrimary,
    surfaceVariant = DarkNadiaColors.accentSoft,
    onSurfaceVariant = DarkNadiaColors.textSecondary,
    outline = DarkNadiaColors.divider,
    error = DarkNadiaColors.recordingRed
)

@Composable
fun NadiaRecipesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val nadiaColors = if (darkTheme) DarkNadiaColors else LightNadiaColors
    val materialColors = if (darkTheme) DarkMaterialColors else LightMaterialColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insets = WindowCompat.getInsetsController(window, view)
            insets.isAppearanceLightStatusBars = !darkTheme
            insets.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalNadiaColors provides nadiaColors) {
        MaterialTheme(
            colorScheme = materialColors,
            content = content
        )
    }
}
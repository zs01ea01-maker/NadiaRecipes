package com.example.nadiarecipes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nadiarecipes.ui.theme.NadiaTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen luminous iridescent aurora mesh (inspired by Gemini's fluid rainbow shimmer).
 * Adapts automatically to Light (Pearl & Opal) and Dark (Obsidian Emerald & Aurora Prism) themes.
 * Pass `animated = true` on Splash Screen for silky 60fps drifting motion.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    intensity: Float = 1f
) {
    val c = NadiaTheme.colors
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(c.backgroundTop, c.background, c.background)
                )
            )
    ) {
        val w = size.width
        val h = size.height
        // Calm v13 glows: warm top-end, violet top-start. No rainbow, no drifting orbs.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c.auroraColorA.copy(alpha = 0.30f * intensity), Color.Transparent),
                center = Offset(w * 0.85f, -h * 0.05f),
                radius = w * 0.95f
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.85f, -h * 0.05f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c.auroraColorB.copy(alpha = 0.32f * intensity), Color.Transparent),
                center = Offset(w * 0.08f, -h * 0.04f),
                radius = w * 0.95f
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.08f, -h * 0.04f)
        )
    }
}

/**
 * True Liquid Glass panel: translucent frosted fill that visibly refracts the moving
 * aurora behind it, framed with a bright top-left specular rim and subtle depth edge.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    strong: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val c = NadiaTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = Brush.linearGradient(
        colors = if (strong) {
            listOf(c.glassSurfaceStrong, c.glassSurface)
        } else {
            listOf(c.glassSurface, c.glassSurface.copy(alpha = c.glassSurface.alpha * 0.35f))
        }
    )
    val rimBrush = Brush.linearGradient(
        colors = if (c.isDark) {
            listOf(
                c.glassBorderHighlight.copy(alpha = 0.55f),
                c.glassBorder,
                c.glassBorder.copy(alpha = 0.08f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.65f),
                c.glassBorder,
                c.glassBorder.copy(alpha = 0.08f)
            )
        }
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush, shape)
            .border(width = 0.6.dp, brush = rimBrush, shape = shape),
        content = content
    )
}

/**
 * Pure transparent vector NadiaRecipes logo (cooking pot + tilted lid + gently rising steam).
 * Zero background box, zero white borders, blends 100% seamlessly into every theme!
 */
@Composable
fun NadiaPotLogo(
    modifier: Modifier = Modifier,
    tint: Color = NadiaTheme.colors.textPrimary,
    accentTint: Color = NadiaTheme.colors.accentDeep,
    animated: Boolean = true
) {
    val steamProgress = if (animated) {
        val inf = rememberInfiniteTransition(label = "potSteam")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "steamPhase"
        )
        p
    } else {
        0.35f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)

        // Helper coordinates normalized to square s x s
        val cx = w * 0.5f
        val potLeft = cx - s * 0.27f
        val potRight = cx + s * 0.27f
        val potTop = h * 0.51f
        val potBottom = h * 0.80f
        val potW = potRight - potLeft
        val potH = potBottom - potTop

        // Pot body (smooth rounded cauldron)
        drawRoundRect(
            color = tint,
            topLeft = Offset(potLeft, potTop),
            size = androidx.compose.ui.geometry.Size(potW, potH),
            cornerRadius = CornerRadius(s * 0.09f, s * 0.09f)
        )

        // Left & right handles
        val handleStroke = s * 0.055f
        drawLine(
            color = tint,
            start = Offset(potLeft - s * 0.085f, potTop + potH * 0.24f),
            end = Offset(potLeft + s * 0.01f, potTop + potH * 0.24f),
            strokeWidth = handleStroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(potRight - s * 0.01f, potTop + potH * 0.24f),
            end = Offset(potRight + s * 0.085f, potTop + potH * 0.24f),
            strokeWidth = handleStroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Subtle rim highlight line near top of pot
        drawLine(
            color = Color.White.copy(alpha = 0.28f),
            start = Offset(potLeft + s * 0.06f, potTop + potH * 0.14f),
            end = Offset(potRight - s * 0.06f, potTop + potH * 0.14f),
            strokeWidth = s * 0.02f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Tilted lid (floating slightly above left side)
        val lidPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx - s * 0.30f, h * 0.45f)
            quadraticTo(cx - s * 0.08f, h * 0.29f, cx + s * 0.24f, h * 0.36f)
            lineTo(cx + s * 0.22f, h * 0.405f)
            lineTo(cx - s * 0.28f, h * 0.485f)
            close()
        }
        drawPath(path = lidPath, color = tint)

        // Lid knob
        drawCircle(
            color = accentTint,
            radius = s * 0.036f,
            center = Offset(cx - s * 0.055f, h * 0.32f)
        )

        // Two graceful steam wisps rising on the right side
        val drift1 = sin(steamProgress * 2f * PI.toFloat()) * s * 0.025f
        val drift2 = cos(steamProgress * 2f * PI.toFloat()) * s * 0.025f
        val rise = if (animated) sin(steamProgress * PI.toFloat()) * s * 0.04f else 0f

        val steam1 = androidx.compose.ui.graphics.Path().apply {
            val bx = cx + s * 0.11f
            val by = h * 0.43f - rise * 0.4f
            moveTo(bx, by)
            cubicTo(
                bx + s * 0.06f + drift1, by - s * 0.08f,
                bx - s * 0.05f - drift1, by - s * 0.16f,
                bx + s * 0.03f + drift2, by - s * 0.25f - rise * 0.5f
            )
        }
        drawPath(
            path = steam1,
            color = accentTint.copy(alpha = 0.90f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = s * 0.04f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )

        val steam2 = androidx.compose.ui.graphics.Path().apply {
            val bx = cx + s * 0.21f
            val by = h * 0.40f - rise * 0.5f
            moveTo(bx, by)
            cubicTo(
                bx + s * 0.05f + drift2, by - s * 0.07f,
                bx - s * 0.04f - drift2, by - s * 0.14f,
                bx + s * 0.02f + drift1, by - s * 0.21f - rise * 0.4f
            )
        }
        drawPath(
            path = steam2,
            color = tint.copy(alpha = 0.72f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = s * 0.032f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )
    }
}

/**
 * Sleek circular Liquid Glass settings gear button for the top bar.
 */
@Composable
fun GlassSettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Settings"
) {
    val c = NadiaTheme.colors
    val haptics = LocalHapticFeedback.current
    LiquidGlassSurface(
        modifier = modifier
            .size(46.dp)
            .clip(CircleShape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        cornerRadius = 999.dp,
        strong = true
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = contentDescription,
                tint = c.textPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

data class LiquidNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val emoji: String = ""
)

/**
 * Spacious 3-slot iOS Liquid Glass Floating Bottom Bar:
 * [Home] — ( + ) — [Recipes]
 * Massive room so every word in Arabic, English, German, and Russian fits effortlessly
 * inside the sliding translucent glass lens capsule with ZERO clipping!
 */
@Composable
fun LiquidGlassBottomBar(
    items: List<LiquidNavItem>, // 2 items: [Home, Recipes]
    selectedId: String,
    isAddSelected: Boolean,
    onItemSelected: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NadiaTheme.colors
    val haptics = LocalHapticFeedback.current
    val barShape = RoundedCornerShape(999.dp)
    val selectedIndex = items.indexOfFirst { it.id == selectedId }

    val rimBrush = Brush.linearGradient(
        colors = if (c.isDark) {
            listOf(
                Color.White.copy(alpha = 0.14f),
                c.accent.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.65f),
                c.accent.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.45f)
            )
        }
    )

    val barFill = Brush.linearGradient(
        colors = listOf(
            c.glassSurfaceStrong.copy(alpha = if (c.isDark) 0.30f else 0.72f),
            c.glassSurface.copy(alpha = if (c.isDark) 0.16f else 0.55f)
        )
    )

    val addButtonScale by animateFloatAsState(
        targetValue = if (isAddSelected) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "addScale"
    )
    val addGradientBrush = Brush.linearGradient(
        colors = listOf(c.accentDeep, c.accent)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Frosted 3-slot capsule bar (matches nadia_redesign_v2.html)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(barShape)
                .background(barFill, barShape)
                .border(width = 0.6.dp, brush = rimBrush, shape = barShape)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            val totalWidth = maxWidth
            val centerGap = 80.dp
            val sideSlotWidth = (totalWidth - centerGap) / 2f

            val lensOffsetTarget: Dp = when (selectedIndex) {
                0 -> 0.dp
                1 -> sideSlotWidth + centerGap
                else -> 0.dp
            }

            val animatedOffset by animateDpAsState(
                targetValue = lensOffsetTarget,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
                label = "glassLensOffset"
            )

            val lensAlpha by animateFloatAsState(
                targetValue = if (isAddSelected || selectedIndex < 0) 0f else 1f,
                animationSpec = tween(durationMillis = 180),
                label = "glassLensAlpha"
            )

            if (lensAlpha > 0.01f) {
                val lensShape = RoundedCornerShape(22.dp)
                val lensBrush = Brush.verticalGradient(
                    colors = if (c.isDark) {
                        listOf(
                            Color.White.copy(alpha = 0.12f * lensAlpha),
                            c.accent.copy(alpha = 0.12f * lensAlpha)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.90f * lensAlpha),
                            c.accent.copy(alpha = 0.09f * lensAlpha)
                        )
                    }
                )
                Box(
                    modifier = Modifier
                        .offset(x = animatedOffset)
                        .width(sideSlotWidth)
                        .fillMaxHeight()
                        .clip(lensShape)
                        .background(lensBrush, lensShape)
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.getOrNull(0)?.let { item ->
                    NavTabSlot(
                        item = item,
                        selected = !isAddSelected && selectedId == item.id,
                        modifier = Modifier.width(sideSlotWidth),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onItemSelected(item.id)
                        }
                    )
                }

                Spacer(modifier = Modifier.width(centerGap))

                items.getOrNull(1)?.let { item ->
                    NavTabSlot(
                        item = item,
                        selected = !isAddSelected && selectedId == item.id,
                        modifier = Modifier.width(sideSlotWidth),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onItemSelected(item.id)
                        }
                    )
                }
            }
        }

        // Elevated circular gradient `+` button (floats outside capsule without clipping)
        Box(
            modifier = Modifier
                .offset(y = (-13).dp)
                .size(58.dp)
                .scale(addButtonScale)
                .clip(CircleShape)
                .background(addGradientBrush, CircleShape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddClick()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "إضافة",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun NavTabSlot(
    item: LiquidNavItem,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = NadiaTheme.colors
    val tint by animateColorAsState(
        targetValue = if (selected) c.textPrimary else c.textMuted,
        animationSpec = tween(durationMillis = 180),
        label = "navTint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "navIconScale"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(34.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (item.emoji.isNotBlank()) {
            Text(
                text = item.emoji,
                fontSize = 23.sp,
                modifier = Modifier.scale(iconScale)
            )
        } else {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = tint,
                modifier = Modifier
                    .size(24.dp)
                    .scale(iconScale)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.label,
            color = tint,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Live audio waveform driven by real microphone amplitudes (0f..1f).
 */
@Composable
fun VoiceWaveform(
    amplitudes: List<Float>,
    color: Color = NadiaTheme.colors.recordingRed,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.height(44.dp)) {
        val bars = amplitudes.ifEmpty { List(28) { 0.12f } }
        val count = bars.size
        val barWidth = (size.width / (count * 1.85f)).coerceIn(3f, 8f)
        val gap = if (count > 1) (size.width - count * barWidth) / (count - 1) else 0f
        val centerY = size.height / 2f

        bars.forEachIndexed { idx, raw ->
            val level = raw.coerceIn(0.08f, 1f)
            val barH = (level * size.height).coerceAtLeast(6f)
            val x = idx * (barWidth + gap)
            drawRoundRect(
                color = color.copy(alpha = 0.45f + 0.55f * level),
                topLeft = Offset(x, centerY - barH / 2f),
                size = androidx.compose.ui.geometry.Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

/**
 * Subtle hairline divider (0.5.dp).
 */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    val c = NadiaTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .drawBehind { drawRect(c.divider) }
    )
}


/**
 * High-impact sweeping iridescent shimmer mesh inspired directly by Gemini's Nano Banana 3 animation.
 * Sweeps bright prismatic opal/cyan/violet/pearl light bands smoothly across the ENTIRE screen at 60fps.
 * Adapts automatically to Light and Dark modes.
 */
@Composable
fun IridescentShimmerBackdrop(
    modifier: Modifier = Modifier
) {
    val c = NadiaTheme.colors
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val sweep by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerSweep"
    )
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerDrift"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        val w = size.width
        val h = size.height

        // Deep glowing base corner blobs
        val b1 = Offset(w * (0.2f + 0.2f * cos(drift)), h * (0.2f + 0.15f * sin(drift)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (c.isDark) Color(0xFF4AD9C1) else Color(0xFF8BE2CF)).copy(alpha = if (c.isDark) 0.45f else 0.52f),
                    Color.Transparent
                ),
                center = b1,
                radius = w * 1.15f
            ),
            radius = w * 1.15f,
            center = b1
        )

        val b2 = Offset(w * (0.8f - 0.22f * cos(drift + 1.5f)), h * (0.78f - 0.18f * sin(drift + 1.2f)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (c.isDark) Color(0xFF6B8AFF) else Color(0xFFAEC7FF)).copy(alpha = if (c.isDark) 0.40f else 0.48f),
                    Color.Transparent
                ),
                center = b2,
                radius = w * 1.1f
            ),
            radius = w * 1.1f,
            center = b2
        )

        // Sweeping diagonal prismatic light band (Nano Banana 3 effect!)
        val startX = w * (sweep - 0.45f)
        val endX = w * (sweep + 0.45f)
        drawRect(
            brush = Brush.linearGradient(
                colors = if (c.isDark) {
                    listOf(
                        Color.Transparent,
                        Color(0x5575E6DA),
                        Color(0x88FFFFFF),
                        Color(0x66B79CFF),
                        Color(0x44FF9AC6),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color.Transparent,
                        Color(0x668AE6D4),
                        Color(0xCCFFFFFF),
                        Color(0x55B9A7FF),
                        Color(0x44FFB8D2),
                        Color.Transparent
                    )
                },
                start = Offset(startX, 0f),
                end = Offset(endX, h)
            )
        )
    }
}


/**
 * Sculptural 3D Glowing Glass Voice Recording Orb with concentric animated harmonic wave rings.
 * Directly inspired by the Sunset Opal, Pure Pearl Opal, and Obsidian Sunset approved mockups.
 */
@Composable
fun VoiceRecordingOrb(
    isRecording: Boolean,
    amplitude: Float, // 0f..1f
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector
) {
    val c = NadiaTheme.colors
    val haptics = LocalHapticFeedback.current
    val infinite = rememberInfiniteTransition(label = "orbWaves")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isRecording) 2600 else 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbPhase"
    )
    val smoothAmp by animateFloatAsState(
        targetValue = if (isRecording) amplitude.coerceIn(0.08f, 1f) else 0f,
        animationSpec = tween(durationMillis = 90),
        label = "orbAmp"
    )
    val orbScale by animateFloatAsState(
        targetValue = if (isRecording) 1f + smoothAmp * 0.14f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
        label = "orbScale"
    )

    Box(
        modifier = modifier
            .size(210.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Concentric harmonic luminous rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.25f

            // Ambient radial halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        c.orbCoreDeep.copy(alpha = if (isRecording) 0.40f + smoothAmp * 0.22f else 0.18f),
                        c.orbRingB.copy(alpha = if (isRecording) 0.18f else 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.50f
                ),
                radius = size.minDimension * 0.50f,
                center = center
            )

            val ringCount = if (isRecording) 4 else 2
            for (rIdx in 0 until ringCount) {
                val expand = rIdx * 0.18f + (if (isRecording) smoothAmp * 0.16f else 0f)
                val radius = baseR * (1.28f + expand)
                val path = androidx.compose.ui.graphics.Path()
                val steps = 72
                val wobble = if (isRecording) 5f + smoothAmp * 14f else 2.5f
                val freq = 5 + rIdx
                val alpha = (if (isRecording) 0.58f else 0.28f) - rIdx * 0.12f
                val strokeColor = if (rIdx % 2 == 0) c.orbRingA else c.orbRingB

                for (s in 0..steps) {
                    val theta = (s.toFloat() / steps) * (2f * PI).toFloat()
                    val wave = sin(theta * freq + phase + rIdx * 1.4f) * wobble
                    val rr = radius + wave
                    val px = center.x + rr * cos(theta)
                    val py = center.y + rr * sin(theta)
                    if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(
                    path = path,
                    color = strokeColor.copy(alpha = alpha.coerceAtLeast(0.08f)),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (rIdx == 0) 3.5f else 2f)
                )
            }
        }

        // Sculptural 3D glowing glass orb core
        Box(
            modifier = Modifier
                .size(106.dp)
                .scale(orbScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (isRecording) {
                            listOf(
                                Color.White.copy(alpha = 0.92f),
                                c.orbCoreLight,
                                c.orbCoreDeep,
                                c.orbCoreDeep.copy(alpha = 0.92f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.85f),
                                c.orbCoreLight.copy(alpha = 0.85f),
                                c.accentDeep
                            )
                        },
                        center = Offset(34f, 30f),
                        radius = 160f
                    ),
                    CircleShape
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.95f),
                            c.orbRingA.copy(alpha = 0.45f),
                            c.orbRingB.copy(alpha = 0.35f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }
    }
}


/**
 * Circular Liquid Glass Notification bell button (exact twin of GlassSettingsButton).
 */
@Composable
fun GlassNotificationButton(
    onClick: () -> Unit,
    hasUnread: Boolean = false,
    modifier: Modifier = Modifier,
    contentDescription: String = "Notifications"
) {
    val c = NadiaTheme.colors
    val haptics = LocalHapticFeedback.current
    Box(modifier = modifier.size(46.dp)) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
            cornerRadius = 999.dp,
            strong = true
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = contentDescription,
                    tint = c.textPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        if (hasUnread) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(9.dp)
                    .border(width = 1.5.dp, color = c.background, shape = CircleShape)
                    .clip(CircleShape)
                    .background(c.accentDeep)
            )
        }
    }
}

/**
 * Flowing live iridescent aurora soundwave ribbon (Gemini Live style).
 * Reacts smoothly in real time to microphone `amplitude` (0f..1f) while recording.
 */
@Composable
fun AuroraSoundRibbon(
    isRecording: Boolean,
    isPaused: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val c = NadiaTheme.colors
    val smoothAmp by animateFloatAsState(
        targetValue = if (isRecording && !isPaused) amplitude.coerceIn(0.08f, 1f) else 0.14f,
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
        label = "ribbonAmp"
    )
    val inf = rememberInfiniteTransition(label = "ribbonFlow")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isRecording && !isPaused) 2400 else 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ribbonPhase"
    )

    val waveColors = listOf(
        c.auroraColorA,
        c.accent,
        c.auroraColorC,
        c.auroraColorB
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val maxHeight = h * (0.14f + 0.34f * smoothAmp)

        // Draw glowing soft horizontal aura behind the ribbon
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    c.accent.copy(alpha = if (isRecording && !isPaused) 0.32f else 0.14f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, cy),
                radius = w * 0.42f * (0.85f + 0.25f * smoothAmp)
            ),
            radius = w * 0.42f * (0.85f + 0.25f * smoothAmp),
            center = Offset(w * 0.5f, cy)
        )

        // Draw 5 delicate mirrored harmonic silk strands with tapered edges
        val layers = listOf(
            Triple(1.00f, 1.00f, 0.95f),
            Triple(1.38f, 0.76f, 0.68f),
            Triple(0.82f, 0.58f, 0.52f),
            Triple(1.72f, 0.42f, 0.36f),
            Triple(0.60f, 0.32f, 0.28f)
        )
        val steps = 96
        layers.forEachIndexed { layerIdx, (freq, ampScale, alpha) ->
            val path = androidx.compose.ui.graphics.Path()
            val phaseShift = phase + layerIdx * 1.15f
            val sign = if (layerIdx % 2 == 0) 1f else -1f
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = t * w
                val envelope = sin(t * PI).toFloat().let { it * it * it.coerceAtLeast(0.02f) }
                val wave = sin((t * 4.2f * freq * PI + phaseShift).toDouble()).toFloat()
                val y = cy + sign * wave * maxHeight * ampScale * envelope
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            val strokeW = when (layerIdx) {
                0 -> 4.dp
                1 -> 2.8.dp
                2 -> 2.dp
                else -> 1.4.dp
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = waveColors.map { it.copy(alpha = alpha) }
                ),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeW.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }
    }
}

@Composable
fun FrostedCircularIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = NadiaTheme.colors.textPrimary,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp
) {
    val c = NadiaTheme.colors
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(c.glassSurfaceStrong, CircleShape)
            .border(width = 0.6.dp, color = c.glassBorder, shape = CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
/**
 * Dish artwork: the AI-generated pencil-sketch image when it is ready,
 * otherwise the code-drawn sketch (while generating or if generation failed).
 */
@Composable
fun RecipeArtwork(
    recipe: com.example.nadiarecipes.data.model.Recipe,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp
) {
    val bitmap = remember(recipe.imageFilePath, recipe.imageUpdatedAt, recipe.imageStatus) {
        val path = recipe.imageFilePath
        if (recipe.imageStatus == "ready" && !path.isNullOrBlank()) {
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        } else null
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = recipe.title,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(cornerRadius))
        )
    } else {
        DishSketch(title = recipe.title, modifier = modifier)
    }
}

/**
 * Pencil-sketch drawing for a dish, drawn in code from the dish name only
 * (v13: no food emojis). Hand-drawn feel: double offset stroke + light hatching.
 *
 * Matching is by [title] after Arabic/Latin normalisation, most specific dish
 * first (pizza before dough, bechamel bake before plain pasta, spaghetti
 * before pasta, shawarma before chicken, ...). The serving cloche is only
 * the last-resort fallback. Every sketch uses bold, distinctive shapes so it
 * stays recognisable at 52dp and still reads well at 158dp.
 */
@Composable
fun DishSketch(
    title: String,
    modifier: Modifier = Modifier,
    tint: Color = NadiaTheme.colors.textPrimary
) {
    val kind = remember(title) {
        // Normalise: lowercase, strip Arabic diacritics/tatweel, unify
        // إأآ->ا, ة->ه, ى->ي, ؤ->و, ئ->ي, and fold Latin accents (ä->a ...).
        // All keywords below are written in this normalised form.
        val t = title.lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace('إ', 'ا').replace('أ', 'ا').replace('آ', 'ا')
            .replace('ة', 'ه').replace('ى', 'ي')
            .replace('ؤ', 'و').replace('ئ', 'ي')
            .replace("ä", "a").replace("ö", "o").replace("ü", "u")
            .replace("ß", "ss").replace("é", "e").replace("è", "e")
        // Ordered most-specific -> most-general; first hit wins.
        val rules: List<Pair<String, List<String>>> = listOf(
            "pizza" to listOf("بيتزا", "pizza", "пицц"),
            "kunafa" to listOf("كنافه", "kunafa", "knafeh", "кунафа", "кнафе"),
            "basbousa" to listOf("بسبوسه", "basbousa", "басбус"),
            "ummali" to listOf("ام علي", "بقلاوه", "رز بلبن", "مهلبيه", "baklava", "umm ali", "пахлав"),
            "koshari" to listOf("كشري", "koshari", "kushari", "кошари"),
            "rolls" to listOf(
                "محشي", "ورق عنب", "ممبار", "دولمه", "dolma", "vine leaves",
                "weinblatter", "gefullt", "виноград", "голубц"
            ),
            "lasagna" to listOf("لازانيا", "لازانيه", "lasagna", "lasagne", "лазань"),
            "bake" to listOf(
                "بشاميل", "نجرسكو", "مكرونه فرن", "مكرونه بالفرن", "صينيه مكرونه",
                "صينيه", "غراتان", "جراتان", "bechamel", "gratin", "auflauf", "запеканк"
            ),
            "spaghetti" to listOf(
                "اسباجتي", "سباجتي", "اسباغيتي", "سباغيتي", "spaghetti", "spagetti", "спагетти"
            ),
            "noodles" to listOf(
                "نودلز", "رامن", "اندومي", "ramen", "noodle", "лапш", "рамен"
            ),
            "rice" to listOf(
                "كبسه", "برياني", "مندي", "مقلوبه", "اوزي", "biryani", "kabsa", "mandi",
                "pilaf", "plov", "плов", "бирьяни"
            ),
            "breakfast" to listOf(
                "فطار", "فطور", "افطار", "برانش", "breakfast", "brunch", "fruhstuck", "завтрак"
            ),
            "burger" to listOf("برجر", "burger", "бургер"),
            "sandwich" to listOf(
                "ساندويتش", "سندويتش", "شاورما", "راب", "تورتيلا", "كريب", "sandwich",
                "shawarma", "wrap", "crepe", "шаурм", "сэндвич"
            ),
            "fatayer" to listOf(
                "فطاير", "فطير", "معجنات", "سمبوسه", "سمبوسك", "جلاش", "رقاق", "مناقيش",
                "حواوشي", "كرواسون", "fatayer", "samosa", "croissant", "borek", "пирог", "самс"
            ),
            "shrimp" to listOf(
                "جمبري", "روبيان", "كابوريا", "استاكوزا", "سي فود", "shrimp", "prawn",
                "garnele", "krebs", "кревет", "краб"
            ),
            "fish" to listOf(
                "سمك", "بلطي", "بوري", "ماكريل", "سردين", "تونه", "سلمون", "قاروص", "دنيس",
                "fish", "fisch", "forelle", "lachs", "рыб", "лосос", "тунец"
            ),
            "grill" to listOf(
                "مشوي", "مشويات", "كباب", "كفته", "ريش", "ستيك", "شيش", "اوصال", "باربكيو",
                "grill", "kebab", "kofta", "steak", "bbq", "шашлык", "кебаб"
            ),
            "eggs" to listOf(
                "بيض", "اومليت", "عجه", "شكشوكه", "egg", "omelette", "omlett", "shakshuka",
                "ruhrei", "eier", "яйц", "омлет", "шакшук"
            ),
            "foul" to listOf(
                "فول", "فلافل", "طعميه", "falafel", "foul", "фалафель"
            ),
            "salad" to listOf(
                "سلطه", "تبوله", "فتوش", "كول سلو", "salad", "salat", "салат"
            ),
            "soup" to listOf(
                "شوربه", "عدس", "بصاره", "حساء", "مرقه", "soup", "suppe", "суп", "бульон"
            ),
            "molokhia" to listOf(
                "ملوخيه", "سبانخ", "خضار", "باميه", "بسله", "molokhia", "spinat", "овощ"
            ),
            "penne" to listOf(
                "مكرونه", "بيني", "penne", "pasta", "nudel", "паст", "макарон"
            ),
            "tagine" to listOf(
                "طاجن", "فته", "كوارع", "tagine", "tajine", "тажин"
            ),
            "chicken" to listOf(
                "فراخ", "دجاج", "صدور", "بانيه", "ناجتس", "chicken", "hahnchen", "huhn",
                "куриц", "цыпленок"
            ),
            "meat" to listOf(
                "لحمه", "لحم", "موزه", "عكاوي", "كبده", "سجق", "meat", "fleisch", "мяс"
            ),
            "rice" to listOf("رز", "ارز", "rice", "reis", "рис"),
            "fries" to listOf(
                "بطاطس", "فرايز", "شيبس", "ودجز", "fries", "pommes", "kartoffel",
                "картофель", "фри"
            ),
            "bread" to listOf(
                "عيش", "خبز", "توست", "فينو", "صمون", "bread", "brot", "toast", "хлеб"
            ),
            "cake" to listOf(
                "كيك", "تورته", "براوني", "كوكيز", "بسكويت", "حلويات", "حلوي", "مهلبيه",
                "رز بلبن", "ايس كريم", "ايسكريم", "دونات", "تشيز", "cake", "kuchen", "torte",
                "brownie", "cookie", "торт", "мороженое"
            ),
            "juice" to listOf(
                "عصير", "سموزي", "سموثي", "موهيتو", "كركديه", "ليموناده", "تمر هندي",
                "juice", "saft", "smoothie", "сок", "смузи"
            ),
            "tea" to listOf("شاي", "كرك", "tea", "tee", "чай"),
            "coffee" to listOf(
                "قهوه", "كابتشينو", "لاتيه", "اسبريسو", "موكا", "coffee", "kaffee",
                "кофе", "капучино"
            )
        )
        rules.firstOrNull { (_, words) -> words.any { t.contains(it) } }?.first ?: "cloche"
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val ox = (w - s) / 2f
        val oy = (h - s) / 2f
        fun x(v: Float) = ox + s * v
        fun y(v: Float) = oy + s * v
        // Bold pencil line: ~1.7dp at 52dp, still fine at 158dp.
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = s * 0.033f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round
        )
        val thin = androidx.compose.ui.graphics.drawscope.Stroke(
            width = s * 0.022f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round
        )
        fun path(block: androidx.compose.ui.graphics.Path.() -> Unit) =
            androidx.compose.ui.graphics.Path().apply(block)
        fun sketchPath(p: androidx.compose.ui.graphics.Path, style: androidx.compose.ui.graphics.drawscope.Stroke = stroke) {
            // pencil double-line: faint offset copy under the main stroke
            drawContext.canvas.save()
            drawContext.canvas.translate(s * 0.010f, s * 0.008f)
            drawPath(p, tint.copy(alpha = 0.28f), style = style)
            drawContext.canvas.restore()
            drawPath(p, tint.copy(alpha = 0.94f), style = style)
        }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, alpha: Float = 0.94f, width: Float = stroke.width) {
            drawLine(tint.copy(alpha = alpha), Offset(x(x1), y(y1)), Offset(x(x2), y(y2)), width, androidx.compose.ui.graphics.StrokeCap.Round)
        }
        fun circle(cx: Float, cy: Float, r: Float, style: androidx.compose.ui.graphics.drawscope.Stroke = stroke) {
            drawCircle(tint.copy(alpha = 0.94f), s * r, Offset(x(cx), y(cy)), style = style)
        }
        fun dot(cx: Float, cy: Float, r: Float = 0.022f, alpha: Float = 0.94f) {
            drawCircle(tint.copy(alpha = alpha), s * r, Offset(x(cx), y(cy)))
        }
        fun oval(cx: Float, cy: Float, rx: Float, ry: Float, style: androidx.compose.ui.graphics.drawscope.Stroke = stroke) {
            drawOval(
                color = tint.copy(alpha = 0.94f),
                topLeft = Offset(x(cx - rx), y(cy - ry)),
                size = androidx.compose.ui.geometry.Size(s * rx * 2f, s * ry * 2f),
                style = style
            )
        }
        fun steam(cx: Float, top: Float) {
            sketchPath(path {
                moveTo(x(cx), y(top + 0.15f))
                cubicTo(x(cx + 0.05f), y(top + 0.09f), x(cx - 0.05f), y(top + 0.05f), x(cx + 0.01f), y(top))
            }, thin)
        }
        fun plate(py: Float = 0.86f) {
            line(0.10f, py, 0.90f, py)
            sketchPath(path { moveTo(x(0.18f), y(py)); quadraticTo(x(0.50f), y(py + 0.09f), x(0.82f), y(py)) }, thin)
        }
        // Open bowl: rim curve + rounded body + foot line.
        fun bowl(top: Float = 0.50f, left: Float = 0.14f, right: Float = 0.86f, bottom: Float = 0.82f) {
            sketchPath(path {
                moveTo(x(left), y(top))
                quadraticTo(x(0.50f), y(top + 0.09f), x(right), y(top))
                quadraticTo(x(right - 0.05f), y(bottom - 0.02f), x(0.50f), y(bottom))
                quadraticTo(x(left + 0.05f), y(bottom - 0.02f), x(left), y(top))
            })
            line(0.38f, bottom + 0.07f, 0.62f, bottom + 0.07f)
        }
        // Wavy horizontal line (lettuce, layers, noodle surface...).
        fun wave(x1: Float, x2: Float, wy: Float, amp: Float = 0.025f, bumps: Int = 4) {
            sketchPath(path {
                moveTo(x(x1), y(wy))
                val step = (x2 - x1) / bumps
                for (i in 0 until bumps) {
                    val dir = if (i % 2 == 0) -amp else amp
                    quadraticTo(x(x1 + step * (i + 0.5f)), y(wy + dir), x(x1 + step * (i + 1)), y(wy))
                }
            }, thin)
        }
        fun leaf(cx: Float, cy: Float, len: Float = 0.16f, tilt: Float = 0f) {
            sketchPath(path {
                moveTo(x(cx), y(cy))
                quadraticTo(x(cx - 0.07f + tilt), y(cy - len * 0.6f), x(cx + tilt), y(cy - len))
                quadraticTo(x(cx + 0.07f + tilt), y(cy - len * 0.6f), x(cx), y(cy))
            })
            line(cx, cy - 0.02f, cx + tilt, cy - len + 0.03f, 0.5f, thin.width)
        }
        when (kind) {
            "pizza" -> {
                circle(0.50f, 0.50f, 0.37f)
                circle(0.50f, 0.50f, 0.305f, thin)
                // slice cuts
                line(0.50f, 0.50f, 0.50f, 0.16f, 0.55f, thin.width)
                line(0.50f, 0.50f, 0.80f, 0.68f, 0.55f, thin.width)
                line(0.50f, 0.50f, 0.20f, 0.68f, 0.55f, thin.width)
                // pepperoni
                listOf(0.38f to 0.34f, 0.64f to 0.38f, 0.50f to 0.62f, 0.30f to 0.58f, 0.70f to 0.62f)
                    .forEach { (cx, cy) -> circle(cx, cy, 0.055f); dot(cx, cy, 0.016f, 0.6f) }
                // melted cheese drip
                sketchPath(path {
                    moveTo(x(0.42f), y(0.84f)); quadraticTo(x(0.46f), y(0.94f), x(0.52f), y(0.94f))
                    quadraticTo(x(0.56f), y(0.94f), x(0.57f), y(0.85f))
                }, thin)
            }
            "bake" -> {
                // oven tray of bechamel pasta: rounded tray, cheesy bubbly top, layers
                steam(0.40f, 0.05f); steam(0.60f, 0.03f)
                line(0.06f, 0.44f, 0.15f, 0.44f); line(0.85f, 0.44f, 0.94f, 0.44f)
                sketchPath(path {
                    moveTo(x(0.15f), y(0.34f))
                    quadraticTo(x(0.50f), y(0.27f), x(0.85f), y(0.34f))
                    quadraticTo(x(0.87f), y(0.66f), x(0.78f), y(0.76f))
                    quadraticTo(x(0.50f), y(0.83f), x(0.22f), y(0.76f))
                    quadraticTo(x(0.13f), y(0.66f), x(0.15f), y(0.34f))
                })
                wave(0.20f, 0.80f, 0.40f, 0.02f, 5)
                wave(0.21f, 0.79f, 0.56f, 0.018f, 5)
                wave(0.24f, 0.76f, 0.69f, 0.015f, 4)
                listOf(0.34f to 0.47f, 0.52f to 0.45f, 0.68f to 0.48f).forEach { (cx, cy) -> circle(cx, cy, 0.032f, thin) }
            }
            "lasagna" -> {
                // side view of stacked wavy sheets with filling dots
                plate(0.84f)
                sketchPath(path {
                    moveTo(x(0.20f), y(0.80f)); lineTo(x(0.22f), y(0.38f))
                    quadraticTo(x(0.50f), y(0.30f), x(0.78f), y(0.38f)); lineTo(x(0.80f), y(0.80f))
                })
                wave(0.22f, 0.78f, 0.44f, 0.028f, 4)
                wave(0.22f, 0.78f, 0.58f, 0.028f, 4)
                wave(0.21f, 0.79f, 0.71f, 0.025f, 4)
                listOf(0.34f, 0.50f, 0.66f).forEach { cx -> dot(cx, 0.51f, 0.02f, 0.65f); dot(cx, 0.65f, 0.02f, 0.65f) }
                steam(0.42f, 0.06f); steam(0.60f, 0.04f)
            }
            "spaghetti" -> {
                plate(0.84f)
                // noodle mound
                sketchPath(path {
                    moveTo(x(0.16f), y(0.82f))
                    quadraticTo(x(0.22f), y(0.52f), x(0.48f), y(0.50f))
                    quadraticTo(x(0.72f), y(0.52f), x(0.76f), y(0.82f))
                })
                wave(0.24f, 0.68f, 0.62f, 0.03f, 4)
                wave(0.28f, 0.64f, 0.72f, 0.025f, 3)
                // fork twirling noodles up
                line(0.78f, 0.10f, 0.66f, 0.34f)
                line(0.70f, 0.34f, 0.70f, 0.42f, 0.94f, thin.width)
                line(0.64f, 0.35f, 0.63f, 0.43f, 0.94f, thin.width)
                sketchPath(path {
                    moveTo(x(0.63f), y(0.42f)); cubicTo(x(0.58f), y(0.50f), x(0.68f), y(0.52f), x(0.62f), y(0.60f))
                }, thin)
                sketchPath(path {
                    moveTo(x(0.70f), y(0.42f)); cubicTo(x(0.66f), y(0.50f), x(0.74f), y(0.54f), x(0.70f), y(0.62f))
                }, thin)
                dot(0.40f, 0.56f, 0.028f); dot(0.54f, 0.66f, 0.028f)
            }
            "penne" -> {
                bowl(0.54f)
                // penne tubes: rotated rounded capsules piled above the rim
                val tubes = listOf(
                    Triple(0.34f, 0.42f, -28f), Triple(0.50f, 0.36f, 18f),
                    Triple(0.66f, 0.42f, -14f), Triple(0.42f, 0.50f, 32f),
                    Triple(0.60f, 0.50f, -36f)
                )
                tubes.forEach { (cx, cy, deg) ->
                    drawContext.canvas.save()
                    drawContext.canvas.translate(x(cx), y(cy))
                    drawContext.canvas.rotate(deg)
                    drawRoundRect(
                        color = tint.copy(alpha = 0.94f),
                        topLeft = Offset(-s * 0.095f, -s * 0.038f),
                        size = androidx.compose.ui.geometry.Size(s * 0.19f, s * 0.076f),
                        cornerRadius = CornerRadius(s * 0.038f, s * 0.038f),
                        style = stroke
                    )
                    drawLine(
                        tint.copy(alpha = 0.55f),
                        Offset(s * 0.055f, -s * 0.038f), Offset(s * 0.055f, s * 0.038f),
                        thin.width, androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawContext.canvas.restore()
                }
                steam(0.36f, 0.04f); steam(0.64f, 0.02f)
            }
            "noodles" -> {
                bowl(0.52f)
                wave(0.22f, 0.78f, 0.50f, 0.028f, 5)
                wave(0.28f, 0.72f, 0.58f, 0.02f, 4)
                // chopsticks lifting a bundle
                line(0.62f, 0.36f, 0.90f, 0.10f)
                line(0.70f, 0.40f, 0.94f, 0.20f)
                listOf(0.60f, 0.65f, 0.70f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx), y(0.38f))
                        cubicTo(x(cx - 0.03f), y(0.46f), x(cx + 0.03f), y(0.48f), x(cx - 0.01f), y(0.54f))
                    }, thin)
                }
                // halved egg with yolk
                oval(0.34f, 0.44f, 0.075f, 0.055f)
                dot(0.34f, 0.44f, 0.028f)
            }
            "breakfast" -> {
                // big plate: fried egg, toast slice, sausage
                circle(0.50f, 0.52f, 0.38f)
                circle(0.50f, 0.52f, 0.31f, thin)
                sketchPath(path {
                    moveTo(x(0.30f), y(0.60f))
                    quadraticTo(x(0.24f), y(0.44f), x(0.40f), y(0.40f))
                    quadraticTo(x(0.56f), y(0.36f), x(0.58f), y(0.50f))
                    quadraticTo(x(0.60f), y(0.64f), x(0.44f), y(0.66f))
                    quadraticTo(x(0.34f), y(0.67f), x(0.30f), y(0.60f))
                })
                circle(0.44f, 0.52f, 0.07f); dot(0.44f, 0.52f, 0.03f, 0.75f)
                // toast
                sketchPath(path {
                    moveTo(x(0.62f), y(0.72f)); lineTo(x(0.62f), y(0.56f))
                    quadraticTo(x(0.62f), y(0.44f), x(0.72f), y(0.44f))
                    quadraticTo(x(0.82f), y(0.44f), x(0.82f), y(0.56f)); lineTo(x(0.82f), y(0.72f))
                    quadraticTo(x(0.72f), y(0.76f), x(0.62f), y(0.72f))
                })
                // sausage curve
                sketchPath(path {
                    moveTo(x(0.30f), y(0.76f)); quadraticTo(x(0.46f), y(0.84f), x(0.60f), y(0.78f))
                })
            }
            "eggs" -> {
                // frying pan with a sunny egg
                circle(0.42f, 0.54f, 0.32f)
                circle(0.42f, 0.54f, 0.26f, thin)
                line(0.70f, 0.68f, 0.92f, 0.84f)
                sketchPath(path {
                    moveTo(x(0.26f), y(0.62f))
                    quadraticTo(x(0.22f), y(0.46f), x(0.38f), y(0.42f))
                    quadraticTo(x(0.54f), y(0.38f), x(0.56f), y(0.52f))
                    quadraticTo(x(0.58f), y(0.66f), x(0.42f), y(0.68f))
                    quadraticTo(x(0.30f), y(0.69f), x(0.26f), y(0.62f))
                })
                circle(0.42f, 0.54f, 0.075f); dot(0.42f, 0.54f, 0.032f, 0.8f)
                steam(0.34f, 0.04f); steam(0.52f, 0.02f)
            }
            "foul" -> {
                bowl(0.52f)
                // fava beans in the bowl
                listOf(0.32f to 0.46f, 0.46f to 0.42f, 0.60f to 0.46f).forEach { (cx, cy) ->
                    oval(cx, cy, 0.06f, 0.045f); dot(cx, cy, 0.014f, 0.6f)
                }
                // falafel balls piled on top
                listOf(0.38f to 0.32f, 0.54f to 0.28f, 0.68f to 0.34f).forEach { (cx, cy) ->
                    circle(cx, cy, 0.065f); dot(cx - 0.02f, cy - 0.015f, 0.013f, 0.6f); dot(cx + 0.025f, cy + 0.02f, 0.013f, 0.6f)
                }
                steam(0.30f, 0.02f)
            }
            "burger" -> {
                // top bun with sesame
                sketchPath(path {
                    moveTo(x(0.18f), y(0.44f))
                    quadraticTo(x(0.22f), y(0.18f), x(0.50f), y(0.16f))
                    quadraticTo(x(0.78f), y(0.18f), x(0.82f), y(0.44f))
                    quadraticTo(x(0.50f), y(0.50f), x(0.18f), y(0.44f))
                })
                listOf(0.38f to 0.30f, 0.52f to 0.26f, 0.64f to 0.33f).forEach { (cx, cy) ->
                    line(cx - 0.02f, cy, cx + 0.02f, cy - 0.015f, 0.7f, thin.width)
                }
                wave(0.16f, 0.84f, 0.53f, 0.03f, 5)
                // cheese drip
                sketchPath(path {
                    moveTo(x(0.24f), y(0.60f)); lineTo(x(0.76f), y(0.60f))
                    lineTo(x(0.62f), y(0.60f)); quadraticTo(x(0.58f), y(0.70f), x(0.52f), y(0.60f))
                }, thin)
                // patty + bottom bun
                line(0.20f, 0.68f, 0.80f, 0.68f)
                sketchPath(path {
                    moveTo(x(0.20f), y(0.74f)); quadraticTo(x(0.50f), y(0.80f), x(0.80f), y(0.74f))
                    quadraticTo(x(0.78f), y(0.86f), x(0.50f), y(0.87f))
                    quadraticTo(x(0.22f), y(0.86f), x(0.20f), y(0.74f))
                })
            }
            "sandwich" -> {
                // shawarma wrap, diagonal, spiral cut end, filling spilling out
                drawContext.canvas.save()
                drawContext.canvas.translate(x(0.50f), y(0.54f))
                drawContext.canvas.rotate(-32f)
                drawRoundRect(
                    color = tint.copy(alpha = 0.94f),
                    topLeft = Offset(-s * 0.34f, -s * 0.13f),
                    size = androidx.compose.ui.geometry.Size(s * 0.68f, s * 0.26f),
                    cornerRadius = CornerRadius(s * 0.13f, s * 0.13f),
                    style = stroke
                )
                drawLine(tint.copy(alpha = 0.55f), Offset(-s * 0.10f, -s * 0.13f), Offset(-s * 0.02f, s * 0.13f), thin.width, androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(tint.copy(alpha = 0.55f), Offset(s * 0.14f, -s * 0.13f), Offset(s * 0.22f, s * 0.13f), thin.width, androidx.compose.ui.graphics.StrokeCap.Round)
                drawContext.canvas.restore()
                // spiral end (top right)
                circle(0.76f, 0.30f, 0.085f)
                sketchPath(path {
                    moveTo(x(0.76f), y(0.30f))
                    quadraticTo(x(0.81f), y(0.26f), x(0.80f), y(0.31f))
                    quadraticTo(x(0.79f), y(0.36f), x(0.74f), y(0.34f))
                }, thin)
                // filling bumps at the open end
                dot(0.70f, 0.20f, 0.026f); dot(0.82f, 0.18f, 0.026f); dot(0.88f, 0.27f, 0.024f)
                line(0.16f, 0.90f, 0.66f, 0.90f, 0.5f)
            }
            "shrimp" -> {
                // curled shrimp: segmented arc body, tail fan, antennae
                sketchPath(path {
                    moveTo(x(0.30f), y(0.78f))
                    cubicTo(x(0.14f), y(0.52f), x(0.30f), y(0.20f), x(0.58f), y(0.18f))
                    cubicTo(x(0.82f), y(0.17f), x(0.90f), y(0.38f), x(0.80f), y(0.54f))
                    cubicTo(x(0.72f), y(0.66f), x(0.56f), y(0.66f), x(0.50f), y(0.56f))
                })
                sketchPath(path {
                    moveTo(x(0.42f), y(0.74f))
                    cubicTo(x(0.30f), y(0.52f), x(0.40f), y(0.30f), x(0.60f), y(0.30f))
                }, thin)
                // segment lines
                line(0.30f, 0.44f, 0.42f, 0.50f, 0.7f, thin.width)
                line(0.42f, 0.28f, 0.50f, 0.40f, 0.7f, thin.width)
                line(0.62f, 0.22f, 0.64f, 0.36f, 0.7f, thin.width)
                line(0.78f, 0.34f, 0.72f, 0.46f, 0.7f, thin.width)
                // tail fan
                sketchPath(path {
                    moveTo(x(0.32f), y(0.76f)); lineTo(x(0.16f), y(0.88f))
                    quadraticTo(x(0.30f), y(0.88f), x(0.36f), y(0.92f))
                    quadraticTo(x(0.40f), y(0.84f), x(0.42f), y(0.78f))
                })
                // eye + antennae + legs
                dot(0.58f, 0.50f, 0.028f)
                sketchPath(path { moveTo(x(0.62f), y(0.52f)); quadraticTo(x(0.80f), y(0.66f), x(0.92f), y(0.62f)) }, thin)
                sketchPath(path { moveTo(x(0.60f), y(0.56f)); quadraticTo(x(0.74f), y(0.76f), x(0.88f), y(0.78f)) }, thin)
                line(0.46f, 0.72f, 0.42f, 0.84f, 0.7f, thin.width)
                line(0.56f, 0.68f, 0.54f, 0.80f, 0.7f, thin.width)
            }
            "fish" -> {
                sketchPath(path {
                    moveTo(x(0.12f), y(0.52f))
                    quadraticTo(x(0.40f), y(0.24f), x(0.68f), y(0.42f))
                    lineTo(x(0.88f), y(0.28f)); quadraticTo(x(0.83f), y(0.52f), x(0.88f), y(0.76f))
                    lineTo(x(0.68f), y(0.62f))
                    quadraticTo(x(0.40f), y(0.80f), x(0.12f), y(0.52f))
                })
                dot(0.27f, 0.47f, 0.03f)
                sketchPath(path { moveTo(x(0.38f), y(0.36f)); quadraticTo(x(0.31f), y(0.52f), x(0.38f), y(0.68f)) })
                // scales
                listOf(0.50f to 0.44f, 0.60f to 0.50f, 0.50f to 0.58f).forEach { (cx, cy) ->
                    sketchPath(path {
                        moveTo(x(cx - 0.045f), y(cy)); quadraticTo(x(cx), y(cy + 0.05f), x(cx + 0.045f), y(cy))
                    }, thin)
                }
                sketchPath(path { moveTo(x(0.44f), y(0.30f)); quadraticTo(x(0.54f), y(0.20f), x(0.64f), y(0.32f)) }, thin)
                line(0.16f, 0.90f, 0.84f, 0.90f, 0.5f)
            }
            "chicken" -> {
                // roast drumstick on a plate
                plate(0.86f)
                sketchPath(path {
                    moveTo(x(0.30f), y(0.72f))
                    cubicTo(x(0.14f), y(0.52f), x(0.26f), y(0.24f), x(0.50f), y(0.20f))
                    cubicTo(x(0.72f), y(0.17f), x(0.82f), y(0.36f), x(0.74f), y(0.54f))
                    cubicTo(x(0.68f), y(0.66f), x(0.52f), y(0.70f), x(0.44f), y(0.66f))
                    quadraticTo(x(0.36f), y(0.76f), x(0.30f), y(0.72f))
                })
                sketchPath(path {
                    moveTo(x(0.36f), y(0.44f)); quadraticTo(x(0.48f), y(0.32f), x(0.62f), y(0.40f))
                }, thin)
                line(0.42f, 0.68f, 0.62f, 0.82f)
                circle(0.66f, 0.80f, 0.045f); circle(0.70f, 0.87f, 0.04f)
                steam(0.34f, 0.02f)
            }
            "grill" -> {
                // two skewers with meat chunks over flames
                listOf(0.30f, 0.58f).forEachIndexed { idx, baseY ->
                    val dy = if (idx == 0) 0f else 0.02f
                    line(0.08f, baseY + 0.14f + dy, 0.94f, baseY - 0.16f + dy)
                    listOf(0.30f, 0.50f, 0.70f).forEach { cx ->
                        val cy = baseY + 0.14f - (cx - 0.08f) * 0.35f + dy
                        drawContext.canvas.save()
                        drawContext.canvas.translate(x(cx), y(cy))
                        drawContext.canvas.rotate(-18f)
                        drawRoundRect(
                            color = tint.copy(alpha = 0.94f),
                            topLeft = Offset(-s * 0.075f, -s * 0.075f),
                            size = androidx.compose.ui.geometry.Size(s * 0.15f, s * 0.15f),
                            cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
                            style = stroke
                        )
                        drawContext.canvas.restore()
                    }
                    circle(0.40f, baseY + 0.03f + dy, 0.045f, thin)
                    circle(0.60f, baseY - 0.04f + dy, 0.045f, thin)
                }
                // flames
                listOf(0.30f, 0.50f, 0.70f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx - 0.05f), y(0.92f))
                        quadraticTo(x(cx - 0.06f), y(0.80f), x(cx), y(0.74f))
                        quadraticTo(x(cx + 0.06f), y(0.80f), x(cx + 0.05f), y(0.92f))
                    }, thin)
                }
            }
            "tagine", "meat" -> {
                // tagine: cone lid with knob over a wide shallow dish
                steam(0.30f, 0.02f); steam(0.70f, 0.02f)
                circle(0.50f, 0.16f, 0.045f)
                sketchPath(path {
                    moveTo(x(0.50f), y(0.20f))
                    quadraticTo(x(0.62f), y(0.44f), x(0.82f), y(0.62f))
                    quadraticTo(x(0.50f), y(0.70f), x(0.18f), y(0.62f))
                    quadraticTo(x(0.38f), y(0.44f), x(0.50f), y(0.20f))
                })
                sketchPath(path {
                    moveTo(x(0.40f), y(0.42f)); quadraticTo(x(0.50f), y(0.47f), x(0.60f), y(0.42f))
                }, thin)
                sketchPath(path {
                    moveTo(x(0.12f), y(0.68f)); quadraticTo(x(0.50f), y(0.76f), x(0.88f), y(0.68f))
                    quadraticTo(x(0.84f), y(0.84f), x(0.50f), y(0.85f))
                    quadraticTo(x(0.16f), y(0.84f), x(0.12f), y(0.68f))
                })
                line(0.34f, 0.92f, 0.66f, 0.92f, 0.6f)
            }
            "rice" -> {
                // dome of rice on a plate, grain dashes, peas
                plate(0.84f)
                sketchPath(path {
                    moveTo(x(0.18f), y(0.82f))
                    quadraticTo(x(0.24f), y(0.40f), x(0.50f), y(0.36f))
                    quadraticTo(x(0.76f), y(0.40f), x(0.82f), y(0.82f))
                })
                listOf(
                    0.36f to 0.56f, 0.50f to 0.50f, 0.64f to 0.56f,
                    0.30f to 0.70f, 0.46f to 0.66f, 0.62f to 0.70f, 0.72f to 0.72f
                ).forEach { (cx, cy) -> line(cx - 0.03f, cy, cx + 0.03f, cy - 0.02f, 0.6f, thin.width) }
                dot(0.42f, 0.60f, 0.02f, 0.8f); dot(0.58f, 0.60f, 0.02f, 0.8f); dot(0.50f, 0.74f, 0.02f, 0.8f)
                steam(0.40f, 0.06f); steam(0.60f, 0.04f)
            }
            "rolls" -> {
                // stacked stuffed rolls (mahshi / vine leaves) on a plate
                plate(0.84f)
                listOf(0.30f, 0.50f, 0.70f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx - 0.115f), y(0.68f)); quadraticTo(x(cx), y(0.57f), x(cx + 0.115f), y(0.68f))
                        quadraticTo(x(cx), y(0.77f), x(cx - 0.115f), y(0.68f))
                    })
                    line(cx - 0.06f, 0.66f, cx + 0.06f, 0.66f, 0.5f, thin.width)
                }
                listOf(0.40f, 0.60f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx - 0.115f), y(0.50f)); quadraticTo(x(cx), y(0.39f), x(cx + 0.115f), y(0.50f))
                        quadraticTo(x(cx), y(0.59f), x(cx - 0.115f), y(0.50f))
                    })
                    line(cx - 0.06f, 0.48f, cx + 0.06f, 0.48f, 0.5f, thin.width)
                }
                leaf(0.50f, 0.40f, 0.18f, 0.03f)
                steam(0.30f, 0.08f); steam(0.70f, 0.08f)
            }
            "koshari" -> {
                bowl(0.54f)
                // crispy onion squiggles + chickpeas + lentils on top
                wave(0.24f, 0.76f, 0.44f, 0.035f, 5)
                wave(0.30f, 0.70f, 0.36f, 0.03f, 4)
                listOf(0.34f to 0.50f, 0.50f to 0.47f, 0.66f to 0.50f).forEach { (cx, cy) -> circle(cx, cy, 0.038f, thin) }
                listOf(0.40f, 0.58f, 0.72f).forEach { cx -> dot(cx, 0.40f, 0.016f, 0.7f) }
                // sauce drip over the rim
                sketchPath(path {
                    moveTo(x(0.60f), y(0.54f)); quadraticTo(x(0.63f), y(0.66f), x(0.66f), y(0.54f))
                }, thin)
                steam(0.36f, 0.04f); steam(0.62f, 0.02f)
            }
            "soup" -> {
                steam(0.38f, 0.06f); steam(0.56f, 0.04f)
                bowl(0.48f)
                // surface swirl + spoon resting in the bowl
                sketchPath(path {
                    moveTo(x(0.30f), y(0.50f)); quadraticTo(x(0.46f), y(0.42f), x(0.58f), y(0.50f))
                    quadraticTo(x(0.46f), y(0.56f), x(0.38f), y(0.50f))
                }, thin)
                line(0.66f, 0.42f, 0.86f, 0.16f)
                oval(0.89f, 0.12f, 0.045f, 0.06f)
            }
            "molokhia" -> {
                bowl(0.52f)
                wave(0.24f, 0.76f, 0.52f, 0.025f, 4)
                leaf(0.36f, 0.50f, 0.24f, -0.04f)
                leaf(0.52f, 0.50f, 0.28f, 0.01f)
                leaf(0.68f, 0.50f, 0.24f, 0.05f)
                dot(0.44f, 0.56f, 0.016f, 0.7f); dot(0.60f, 0.56f, 0.016f, 0.7f)
                steam(0.28f, 0.04f); steam(0.74f, 0.04f)
            }
            "salad" -> {
                bowl(0.54f)
                leaf(0.34f, 0.54f, 0.26f, -0.05f)
                leaf(0.52f, 0.54f, 0.30f, 0.01f)
                leaf(0.70f, 0.54f, 0.26f, 0.06f)
                circle(0.42f, 0.46f, 0.05f); dot(0.42f, 0.46f, 0.018f, 0.7f)
                circle(0.63f, 0.44f, 0.045f); dot(0.63f, 0.44f, 0.016f, 0.7f)
            }
            "fries" -> {
                // fries carton with sticks of different heights
                val sticks = listOf(
                    0.30f to 0.16f, 0.42f to 0.08f, 0.54f to 0.13f, 0.66f to 0.07f, 0.76f to 0.18f
                )
                sticks.forEach { (cx, top) ->
                    drawRoundRect(
                        color = tint.copy(alpha = 0.94f),
                        topLeft = Offset(x(cx - 0.04f), y(top)),
                        size = androidx.compose.ui.geometry.Size(s * 0.08f, s * (0.52f - top)),
                        cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
                        style = stroke
                    )
                }
                sketchPath(path {
                    moveTo(x(0.20f), y(0.44f))
                    quadraticTo(x(0.50f), y(0.56f), x(0.80f), y(0.44f))
                    lineTo(x(0.72f), y(0.86f))
                    quadraticTo(x(0.50f), y(0.92f), x(0.28f), y(0.86f))
                    close()
                })
                circle(0.50f, 0.70f, 0.07f, thin); dot(0.50f, 0.70f, 0.025f, 0.7f)
            }
            "fatayer" -> {
                // triangular pastry with crimped edge
                plate(0.86f)
                sketchPath(path {
                    moveTo(x(0.18f), y(0.80f))
                    quadraticTo(x(0.34f), y(0.42f), x(0.52f), y(0.22f))
                    quadraticTo(x(0.70f), y(0.42f), x(0.84f), y(0.80f))
                    quadraticTo(x(0.50f), y(0.86f), x(0.18f), y(0.80f))
                })
                sketchPath(path {
                    moveTo(x(0.30f), y(0.74f))
                    quadraticTo(x(0.42f), y(0.46f), x(0.52f), y(0.34f))
                    quadraticTo(x(0.62f), y(0.46f), x(0.72f), y(0.74f))
                }, thin)
                listOf(0.38f to 0.78f, 0.50f to 0.80f, 0.62f to 0.78f).forEach { (cx, cy) -> dot(cx, cy, 0.018f, 0.7f) }
                steam(0.40f, 0.02f); steam(0.62f, 0.02f)
            }
            "bread" -> {
                sketchPath(path {
                    moveTo(x(0.16f), y(0.78f)); lineTo(x(0.16f), y(0.54f))
                    quadraticTo(x(0.16f), y(0.28f), x(0.50f), y(0.28f))
                    quadraticTo(x(0.84f), y(0.28f), x(0.84f), y(0.54f)); lineTo(x(0.84f), y(0.78f))
                    quadraticTo(x(0.50f), y(0.84f), x(0.16f), y(0.78f))
                })
                listOf(0.34f, 0.50f, 0.66f).forEach { cx ->
                    sketchPath(path { moveTo(x(cx - 0.055f), y(0.50f)); quadraticTo(x(cx), y(0.42f), x(cx + 0.055f), y(0.50f)) })
                }
                line(0.12f, 0.90f, 0.88f, 0.90f, 0.5f)
            }
            "kunafa" -> {
                // round tray of shredded kunafa, pistachio centre
                oval(0.50f, 0.56f, 0.38f, 0.30f)
                oval(0.50f, 0.56f, 0.31f, 0.23f, thin)
                wave(0.28f, 0.72f, 0.46f, 0.03f, 6)
                wave(0.26f, 0.74f, 0.58f, 0.03f, 6)
                wave(0.32f, 0.68f, 0.69f, 0.025f, 5)
                listOf(0.44f to 0.52f, 0.54f to 0.50f, 0.49f to 0.60f, 0.58f to 0.60f)
                    .forEach { (cx, cy) -> dot(cx, cy, 0.018f, 0.85f) }
                steam(0.38f, 0.04f); steam(0.62f, 0.04f)
            }
            "basbousa" -> {
                // diamond-cut pieces on a plate, almond on each
                plate(0.86f)
                listOf(0.34f to 0.44f, 0.62f to 0.44f, 0.34f to 0.70f, 0.62f to 0.70f).forEach { (cx, cy) ->
                    sketchPath(path {
                        moveTo(x(cx), y(cy - 0.13f)); lineTo(x(cx + 0.13f), y(cy))
                        lineTo(x(cx), y(cy + 0.13f)); lineTo(x(cx - 0.13f), y(cy)); close()
                    })
                    oval(cx, cy, 0.028f, 0.045f, thin)
                }
            }
            "cake" -> {
                // cake slice with layers, frosting drip and a cherry
                plate(0.86f)
                sketchPath(path {
                    moveTo(x(0.20f), y(0.80f)); lineTo(x(0.20f), y(0.42f))
                    quadraticTo(x(0.52f), y(0.30f), x(0.84f), y(0.62f))
                    lineTo(x(0.84f), y(0.80f)); quadraticTo(x(0.52f), y(0.85f), x(0.20f), y(0.80f))
                })
                sketchPath(path {
                    moveTo(x(0.20f), y(0.58f)); quadraticTo(x(0.52f), y(0.50f), x(0.84f), y(0.70f))
                }, thin)
                sketchPath(path {
                    moveTo(x(0.20f), y(0.70f)); quadraticTo(x(0.52f), y(0.64f), x(0.84f), y(0.77f))
                }, thin)
                circle(0.30f, 0.32f, 0.055f)
                sketchPath(path { moveTo(x(0.30f), y(0.27f)); quadraticTo(x(0.38f), y(0.18f), x(0.46f), y(0.18f)) }, thin)
                dot(0.44f, 0.66f, 0.018f, 0.7f); dot(0.62f, 0.72f, 0.018f, 0.7f)
            }
            "ummali" -> {
                // bubbling bowl of umm ali / baklava-style puff, nuts on top
                bowl(0.50f)
                listOf(0.30f, 0.44f, 0.58f, 0.70f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx - 0.08f), y(0.50f))
                        quadraticTo(x(cx), y(0.34f), x(cx + 0.08f), y(0.50f))
                    })
                }
                listOf(0.37f to 0.44f, 0.51f to 0.42f, 0.64f to 0.45f).forEach { (cx, cy) -> dot(cx, cy, 0.02f, 0.85f) }
                steam(0.38f, 0.04f); steam(0.62f, 0.02f)
            }
            "juice" -> {
                // juice glass with straw and an orange slice on the rim
                line(0.58f, 0.36f, 0.76f, 0.08f)
                line(0.76f, 0.08f, 0.86f, 0.12f)
                sketchPath(path {
                    moveTo(x(0.26f), y(0.30f)); lineTo(x(0.74f), y(0.30f))
                    quadraticTo(x(0.72f), y(0.78f), x(0.64f), y(0.86f))
                    quadraticTo(x(0.50f), y(0.90f), x(0.36f), y(0.86f))
                    quadraticTo(x(0.28f), y(0.78f), x(0.26f), y(0.30f))
                })
                wave(0.30f, 0.70f, 0.44f, 0.022f, 3)
                circle(0.26f, 0.28f, 0.085f)
                circle(0.26f, 0.28f, 0.05f, thin)
                dot(0.42f, 0.62f, 0.018f, 0.65f); dot(0.56f, 0.72f, 0.018f, 0.65f); dot(0.48f, 0.54f, 0.014f, 0.65f)
            }
            "tea" -> {
                // tea cup on a saucer, steam, tea-bag tag
                steam(0.40f, 0.08f); steam(0.56f, 0.06f)
                sketchPath(path {
                    moveTo(x(0.20f), y(0.42f)); lineTo(x(0.72f), y(0.42f))
                    quadraticTo(x(0.70f), y(0.70f), x(0.46f), y(0.72f))
                    quadraticTo(x(0.22f), y(0.70f), x(0.20f), y(0.42f))
                })
                sketchPath(path {
                    moveTo(x(0.72f), y(0.48f)); quadraticTo(x(0.88f), y(0.50f), x(0.86f), y(0.60f))
                    quadraticTo(x(0.84f), y(0.68f), x(0.71f), y(0.66f))
                })
                wave(0.26f, 0.66f, 0.50f, 0.015f, 3)
                line(0.62f, 0.42f, 0.78f, 0.66f, 0.7f, thin.width)
                sketchPath(path {
                    moveTo(x(0.74f), y(0.66f)); lineTo(x(0.84f), y(0.70f)); lineTo(x(0.80f), y(0.80f)); lineTo(x(0.71f), y(0.76f)); close()
                }, thin)
                oval(0.46f, 0.84f, 0.34f, 0.06f)
            }
            "coffee" -> {
                // coffee mug with foam swirl, saucer and a bean
                steam(0.38f, 0.06f); steam(0.54f, 0.04f)
                sketchPath(path {
                    moveTo(x(0.22f), y(0.38f)); lineTo(x(0.68f), y(0.38f))
                    quadraticTo(x(0.68f), y(0.74f), x(0.58f), y(0.78f))
                    quadraticTo(x(0.45f), y(0.81f), x(0.32f), y(0.78f))
                    quadraticTo(x(0.22f), y(0.74f), x(0.22f), y(0.38f))
                })
                sketchPath(path {
                    moveTo(x(0.68f), y(0.46f)); quadraticTo(x(0.86f), y(0.48f), x(0.84f), y(0.60f))
                    quadraticTo(x(0.82f), y(0.70f), x(0.68f), y(0.68f))
                })
                oval(0.45f, 0.42f, 0.17f, 0.045f, thin)
                sketchPath(path {
                    moveTo(x(0.36f), y(0.42f)); quadraticTo(x(0.45f), y(0.36f), x(0.54f), y(0.42f))
                }, thin)
                oval(0.45f, 0.88f, 0.34f, 0.055f)
                oval(0.82f, 0.86f, 0.05f, 0.07f, thin)
                sketchPath(path { moveTo(x(0.82f), y(0.80f)); quadraticTo(x(0.87f), y(0.86f), x(0.82f), y(0.92f)) }, thin)
            }
            else -> {
                // serving cloche — last resort only
                sketchPath(path {
                    moveTo(x(0.16f), y(0.68f))
                    quadraticTo(x(0.20f), y(0.34f), x(0.50f), y(0.32f))
                    quadraticTo(x(0.80f), y(0.34f), x(0.84f), y(0.68f))
                })
                circle(0.50f, 0.26f, 0.04f)
                line(0.10f, 0.76f, 0.90f, 0.76f)
                line(0.30f, 0.86f, 0.70f, 0.86f, 0.55f)
                sketchPath(path { moveTo(x(0.34f), y(0.52f)); quadraticTo(x(0.38f), y(0.42f), x(0.46f), y(0.40f)) }, thin)
            }
        }
    }
}

/**
 * Calm liquid-glass recording blob (v13): morphing glass orb + soft halo,
 * scaling gently with the live voice level. One calm gradient only.
 */
@Composable
fun RecordingBlob(
    level: Float,
    isRecording: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val c = NadiaTheme.colors
    val infinite = rememberInfiniteTransition(label = "blob")
    val morph by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blobMorph"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blobHalo"
    )
    val voiceScale by animateFloatAsState(
        targetValue = if (isRecording) 1f + level.coerceIn(0f, 1f) * 0.16f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "blobVoice"
    )
    Box(
        modifier = modifier.size(230.dp),
        contentAlignment = Alignment.Center
    ) {
        // soft halo
        Box(
            modifier = Modifier
                .size(190.dp)
                .scale(breathe * voiceScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            c.accent.copy(alpha = if (isRecording) 0.42f else 0.28f),
                            Color.Transparent
                        )
                    )
                )
        )
        Canvas(
            modifier = Modifier
                .size(158.dp)
                .scale(voiceScale)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension / 2f
            val blob = androidx.compose.ui.graphics.Path()
            val steps = 72
            for (i in 0..steps) {
                val a = (i.toFloat() / steps) * 2f * PI.toFloat()
                val wobble = 1f +
                    0.055f * sin(3f * a + morph) +
                    0.040f * sin(2f * a - morph * 1.3f)
                val px = cx + r * wobble * cos(a)
                val py = cy + r * wobble * sin(a)
                if (i == 0) blob.moveTo(px, py) else blob.lineTo(px, py)
            }
            blob.close()
            drawPath(
                path = blob,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.10f),
                        c.accentDeep,
                        c.accent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
            drawPath(
                path = blob,
                color = Color.White.copy(alpha = 0.55f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f)
            )
            // glass shine, upper start
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(cx - r * 0.38f, cy - r * 0.45f),
                    radius = r * 0.55f
                ),
                radius = r * 0.55f,
                center = Offset(cx - r * 0.38f, cy - r * 0.45f)
            )
        }
        Text(text = "🎙️", fontSize = 52.sp)
    }
}

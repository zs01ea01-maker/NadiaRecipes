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
import androidx.compose.foundation.Canvas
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
    Box(modifier = modifier.size(44.dp)) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
            cornerRadius = 22.dp,
            strong = true
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = contentDescription,
                    tint = c.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (hasUnread) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 7.dp, end = 7.dp)
                    .size(8.dp)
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
 * Pencil-sketch drawing for a dish, drawn in code from the dish name/character
 * (v13: no food emojis). Hand-drawn feel: double offset stroke + light hatching.
 */
@Composable
fun DishSketch(
    title: String,
    modifier: Modifier = Modifier,
    tint: Color = NadiaTheme.colors.textPrimary
) {
    val kind = remember(title) {
        val t = title.lowercase()
        when {
            listOf("ورق عنب", "محشي", "vine", "weinbl", "виноград").any { t.contains(it) } -> "rolls"
            listOf("بسبوسة", "كنافة", "حلاوة", "حلو", "كيك", "بقلاوة", "أم علي", "cake", "kuchen", "торт").any { t.contains(it) } -> "cake"
            listOf("سمك", "fish", "fisch", "рыб").any { t.contains(it) } -> "fish"
            listOf("ملوخية", "شوربة", "عدس", "بصارة", "soup", "suppe", "суп").any { t.contains(it) } -> "bowl"
            listOf("فراخ", "دجاج", "chicken", "hähnchen", "куриц").any { t.contains(it) } -> "chicken"
            listOf("سلطة", "salad", "salat", "салат").any { t.contains(it) } -> "salad"
            listOf("عيش", "خبز", "bread", "brot", "хлеб").any { t.contains(it) } -> "bread"
            listOf("مكرونة", "كشري", "pasta", "nudel", "паст").any { t.contains(it) } -> "pasta"
            listOf("طاجن", "فتة", "لحمة", "كفتة", "meat", "fleisch", "мяс").any { t.contains(it) } -> "pot"
            else -> "cloche"
        }
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val ox = (w - s) / 2f
        val oy = (h - s) / 2f
        fun x(v: Float) = ox + s * v
        fun y(v: Float) = oy + s * v
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = s * 0.026f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round
        )
        fun path(block: androidx.compose.ui.graphics.Path.() -> Unit) =
            androidx.compose.ui.graphics.Path().apply(block)
        fun sketchPath(p: androidx.compose.ui.graphics.Path) {
            // pencil double-line: faint offset copy under the main stroke
            drawContext.canvas.save()
            drawContext.canvas.translate(s * 0.012f, s * 0.010f)
            drawPath(p, tint.copy(alpha = 0.30f), style = stroke)
            drawContext.canvas.restore()
            drawPath(p, tint.copy(alpha = 0.92f), style = stroke)
        }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, alpha: Float = 0.92f) {
            drawLine(tint.copy(alpha = alpha), Offset(x(x1), y(y1)), Offset(x(x2), y(y2)), stroke.width, androidx.compose.ui.graphics.StrokeCap.Round)
        }
        fun steam(cx: Float, top: Float) {
            sketchPath(path {
                moveTo(x(cx), y(top + 0.16f))
                cubicTo(x(cx + 0.05f), y(top + 0.10f), x(cx - 0.05f), y(top + 0.06f), x(cx + 0.01f), y(top))
            })
        }
        when (kind) {
            "rolls" -> {
                // stacked stuffed rolls on a plate
                line(0.10f, 0.84f, 0.90f, 0.84f)
                sketchPath(path { moveTo(x(0.16f), y(0.84f)); quadraticTo(x(0.50f), y(0.94f), x(0.84f), y(0.84f)) })
                listOf(0.30f, 0.50f, 0.70f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx - 0.11f), y(0.66f)); quadraticTo(x(cx), y(0.56f), x(cx + 0.11f), y(0.66f))
                        quadraticTo(x(cx), y(0.74f), x(cx - 0.11f), y(0.66f))
                    })
                }
                listOf(0.40f, 0.60f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx - 0.11f), y(0.50f)); quadraticTo(x(cx), y(0.40f), x(cx + 0.11f), y(0.50f))
                        quadraticTo(x(cx), y(0.58f), x(cx - 0.11f), y(0.50f))
                    })
                }
                steam(0.42f, 0.10f); steam(0.60f, 0.08f)
            }
            "cake" -> {
                line(0.12f, 0.86f, 0.88f, 0.86f)
                sketchPath(path {
                    moveTo(x(0.22f), y(0.82f)); lineTo(x(0.22f), y(0.52f))
                    quadraticTo(x(0.50f), y(0.42f), x(0.78f), y(0.52f)); lineTo(x(0.78f), y(0.82f))
                })
                sketchPath(path {
                    moveTo(x(0.22f), y(0.64f))
                    quadraticTo(x(0.36f), y(0.74f), x(0.50f), y(0.64f))
                    quadraticTo(x(0.64f), y(0.74f), x(0.78f), y(0.64f))
                })
                drawCircle(tint.copy(alpha = 0.92f), s * 0.045f, Offset(x(0.50f), y(0.40f)), style = stroke)
                sketchPath(path { moveTo(x(0.50f), y(0.36f)); quadraticTo(x(0.56f), y(0.28f), x(0.64f), y(0.27f)) })
                line(0.34f, 0.76f, 0.40f, 0.70f, 0.45f); line(0.58f, 0.76f, 0.64f, 0.70f, 0.45f)
            }
            "fish" -> {
                sketchPath(path {
                    moveTo(x(0.14f), y(0.52f))
                    quadraticTo(x(0.42f), y(0.26f), x(0.70f), y(0.44f))
                    lineTo(x(0.88f), y(0.30f)); quadraticTo(x(0.84f), y(0.52f), x(0.88f), y(0.74f))
                    lineTo(x(0.70f), y(0.60f))
                    quadraticTo(x(0.42f), y(0.78f), x(0.14f), y(0.52f))
                })
                drawCircle(tint.copy(alpha = 0.92f), s * 0.028f, Offset(x(0.28f), y(0.48f)))
                sketchPath(path { moveTo(x(0.38f), y(0.38f)); quadraticTo(x(0.32f), y(0.52f), x(0.38f), y(0.66f)) })
                line(0.52f, 0.42f, 0.58f, 0.52f, 0.45f); line(0.58f, 0.42f, 0.64f, 0.52f, 0.45f)
                line(0.16f, 0.88f, 0.84f, 0.88f, 0.55f)
            }
            "bowl" -> {
                steam(0.40f, 0.08f); steam(0.58f, 0.06f)
                sketchPath(path {
                    moveTo(x(0.14f), y(0.46f)); quadraticTo(x(0.50f), y(0.56f), x(0.86f), y(0.46f))
                    quadraticTo(x(0.82f), y(0.78f), x(0.50f), y(0.80f))
                    quadraticTo(x(0.18f), y(0.78f), x(0.14f), y(0.46f))
                })
                line(0.36f, 0.88f, 0.64f, 0.88f)
                sketchPath(path { moveTo(x(0.66f), y(0.30f)); lineTo(x(0.86f), y(0.14f)) })
                drawCircle(tint.copy(alpha = 0.92f), s * 0.05f, Offset(x(0.88f), y(0.12f)), style = stroke)
            }
            "chicken" -> {
                sketchPath(path {
                    moveTo(x(0.24f), y(0.70f))
                    quadraticTo(x(0.16f), y(0.40f), x(0.46f), y(0.34f))
                    quadraticTo(x(0.78f), y(0.30f), x(0.80f), y(0.56f))
                    quadraticTo(x(0.80f), y(0.76f), x(0.52f), y(0.78f))
                    quadraticTo(x(0.32f), y(0.80f), x(0.24f), y(0.70f))
                })
                sketchPath(path {
                    moveTo(x(0.38f), y(0.52f)); quadraticTo(x(0.52f), y(0.42f), x(0.64f), y(0.52f))
                    quadraticTo(x(0.52f), y(0.64f), x(0.38f), y(0.52f))
                })
                line(0.72f, 0.72f, 0.86f, 0.86f)
                drawCircle(tint.copy(alpha = 0.92f), s * 0.04f, Offset(x(0.89f), y(0.89f)), style = stroke)
                line(0.14f, 0.90f, 0.70f, 0.90f, 0.55f)
            }
            "salad" -> {
                sketchPath(path {
                    moveTo(x(0.14f), y(0.54f)); quadraticTo(x(0.50f), y(0.62f), x(0.86f), y(0.54f))
                    quadraticTo(x(0.80f), y(0.82f), x(0.50f), y(0.84f))
                    quadraticTo(x(0.20f), y(0.82f), x(0.14f), y(0.54f))
                })
                listOf(0.32f, 0.50f, 0.68f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx), y(0.52f))
                        quadraticTo(x(cx - 0.10f), y(0.34f), x(cx), y(0.24f))
                        quadraticTo(x(cx + 0.10f), y(0.34f), x(cx), y(0.52f))
                    })
                }
                line(0.38f, 0.90f, 0.62f, 0.90f)
            }
            "bread" -> {
                sketchPath(path {
                    moveTo(x(0.16f), y(0.76f)); lineTo(x(0.16f), y(0.52f))
                    quadraticTo(x(0.16f), y(0.30f), x(0.50f), y(0.30f))
                    quadraticTo(x(0.84f), y(0.30f), x(0.84f), y(0.52f)); lineTo(x(0.84f), y(0.76f))
                    close()
                })
                listOf(0.34f, 0.50f, 0.66f).forEach { cx ->
                    sketchPath(path { moveTo(x(cx - 0.05f), y(0.48f)); quadraticTo(x(cx), y(0.42f), x(cx + 0.05f), y(0.48f)) })
                }
                line(0.12f, 0.86f, 0.88f, 0.86f, 0.55f)
            }
            "pasta" -> {
                sketchPath(path {
                    moveTo(x(0.14f), y(0.52f)); quadraticTo(x(0.50f), y(0.60f), x(0.86f), y(0.52f))
                    quadraticTo(x(0.80f), y(0.82f), x(0.50f), y(0.84f))
                    quadraticTo(x(0.20f), y(0.82f), x(0.14f), y(0.52f))
                })
                listOf(0.34f, 0.48f, 0.62f).forEach { cx ->
                    sketchPath(path {
                        moveTo(x(cx), y(0.50f))
                        cubicTo(x(cx - 0.08f), y(0.38f), x(cx + 0.08f), y(0.34f), x(cx), y(0.24f))
                    })
                }
                line(0.70f, 0.34f, 0.88f, 0.16f); line(0.76f, 0.38f, 0.92f, 0.22f)
                line(0.38f, 0.90f, 0.62f, 0.90f)
            }
            "pot" -> {
                steam(0.42f, 0.06f); steam(0.58f, 0.04f)
                sketchPath(path {
                    moveTo(x(0.22f), y(0.40f)); lineTo(x(0.78f), y(0.40f))
                    quadraticTo(x(0.80f), y(0.78f), x(0.62f), y(0.82f))
                    lineTo(x(0.38f), y(0.82f))
                    quadraticTo(x(0.20f), y(0.78f), x(0.22f), y(0.40f))
                })
                line(0.14f, 0.48f, 0.22f, 0.48f); line(0.78f, 0.48f, 0.86f, 0.48f)
                sketchPath(path { moveTo(x(0.30f), y(0.56f)); quadraticTo(x(0.50f), y(0.62f), x(0.70f), y(0.56f)) })
                line(0.30f, 0.90f, 0.70f, 0.90f, 0.55f)
            }
            else -> {
                // serving cloche
                sketchPath(path {
                    moveTo(x(0.16f), y(0.68f))
                    quadraticTo(x(0.20f), y(0.34f), x(0.50f), y(0.32f))
                    quadraticTo(x(0.80f), y(0.34f), x(0.84f), y(0.68f))
                })
                drawCircle(tint.copy(alpha = 0.92f), s * 0.04f, Offset(x(0.50f), y(0.26f)), style = stroke)
                line(0.10f, 0.76f, 0.90f, 0.76f)
                line(0.30f, 0.86f, 0.70f, 0.86f, 0.55f)
                sketchPath(path { moveTo(x(0.34f), y(0.52f)); quadraticTo(x(0.38f), y(0.42f), x(0.46f), y(0.40f)) })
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

package com.example.nadiarecipes.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.nadiarecipes.data.model.Ingredient
import com.example.nadiarecipes.data.model.Step
import com.example.nadiarecipes.data.repository.RecipeTranslator
import com.example.nadiarecipes.data.sync.FamilySyncManager
import com.example.nadiarecipes.ui.theme.AppLanguage
import com.example.nadiarecipes.ui.theme.LocalAppLanguage
import com.example.nadiarecipes.ui.theme.LocalAppStrings
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nadiarecipes.data.model.Recipe
import com.example.nadiarecipes.ui.components.DishSketch
import com.example.nadiarecipes.ui.components.RecipeArtwork
import com.example.nadiarecipes.ui.components.FrostedCircularIconButton
import com.example.nadiarecipes.ui.components.LiquidGlassBackdrop
import com.example.nadiarecipes.ui.components.LiquidGlassSurface
import com.example.nadiarecipes.ui.theme.NadiaTheme
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

private val EmeraldDark: Color @Composable get() = NadiaTheme.colors.textPrimary
private val EmeraldSecondary: Color @Composable get() = NadiaTheme.colors.textSecondary
private val EmeraldMuted: Color @Composable get() = NadiaTheme.colors.textMuted
private val EmeraldButton: Color @Composable get() = NadiaTheme.colors.accent
private val HeartRed: Color @Composable get() = NadiaTheme.colors.heartRed

private val ARABIC_DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670]")
private val WHITESPACE_REGEX = Regex("\\s+")

private fun normalizeArabic(text: String): String {
    val cleaned = text
        .trim()
        .replace(ARABIC_DIACRITICS_REGEX, "")
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace(WHITESPACE_REGEX, " ")
    return if (cleaned.startsWith("ال") && cleaned.length > 2) {
        cleaned.removePrefix("ال")
    } else {
        cleaned
    }
}

private fun isWordBoundaryChar(ch: Char): Boolean {
    return ch.isWhitespace() || (!ch.isLetterOrDigit() && ch != '\u0640')
}

private fun buildLinkedStepText(
    stepText: String,
    ingredientToRecipe: Map<String, Recipe>,
    accentColor: Color,
    mutedColor: Color,
    isChecked: Boolean,
    onOpenRecipe: (Recipe) -> Unit
): AnnotatedString {
    if (ingredientToRecipe.isEmpty() || stepText.isBlank()) {
        return AnnotatedString(stepText)
    }

    val sortedEntries = ingredientToRecipe.entries
        .filter { it.key.isNotBlank() }
        .sortedByDescending { it.key.length }

    // Find all whole-word matches (checking both with and without leading "ال")
    data class MatchSpan(val start: Int, val end: Int, val recipe: Recipe)
    val candidates = mutableListOf<MatchSpan>()

    val wordsPattern = Regex("\\S+")
    val tokens = wordsPattern.findAll(stepText).toList()

    for (entry in sortedEntries) {
        val targetNorm = entry.key
        val targetWordCount = targetNorm.split(" ").size
        for (i in 0..(tokens.size - targetWordCount)) {
            val startIdx = tokens[i].range.first
            val endIdx = tokens[i + targetWordCount - 1].range.last + 1
            val rawSlice = stepText.substring(startIdx, endIdx)
            val trimmedSlice = rawSlice.trim { isWordBoundaryChar(it) }
            if (trimmedSlice.isEmpty()) continue
            val trimStartOffset = rawSlice.indexOf(trimmedSlice)
            val actualStart = startIdx + trimStartOffset
            val actualEnd = actualStart + trimmedSlice.length

            if (normalizeArabic(trimmedSlice) == targetNorm) {
                val leftOk = actualStart == 0 || isWordBoundaryChar(stepText[actualStart - 1])
                val rightOk = actualEnd >= stepText.length || isWordBoundaryChar(stepText[actualEnd])
                if (leftOk && rightOk) {
                    candidates.add(MatchSpan(actualStart, actualEnd, entry.value))
                }
            }
        }
    }

    if (candidates.isEmpty()) {
        return AnnotatedString(stepText)
    }

    // Deduplicate overlapping spans (prefer earlier, then longer)
    val sortedSpans = candidates.sortedWith(compareBy<MatchSpan> { it.start }.thenByDescending { it.end - it.start })
    val accepted = mutableListOf<MatchSpan>()
    var lastEnd = -1
    for (span in sortedSpans) {
        if (span.start >= lastEnd) {
            accepted.add(span)
            lastEnd = span.end
        }
    }

    val linkColor = if (isChecked) mutedColor else accentColor
    return buildAnnotatedString {
        append(stepText)
        for (span in accepted) {
            addLink(
                LinkAnnotation.Clickable(
                    tag = span.recipe.id,
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = linkColor,
                            textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                        )
                    ),
                    linkInteractionListener = { onOpenRecipe(span.recipe) }
                ),
                start = span.start,
                end = span.end
            )
        }
    }
}

@Composable
private fun DetailGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 26.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 19.dp, vertical = 19.dp), content = content)
    }
}

/** Large clean rounded glass field used by the edit-recipe sheet (v13 / add-page language). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditGlassField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    fontSize: androidx.compose.ui.unit.TextUnit = 17.sp
) {
    val c = NadiaTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) } },
        placeholder = placeholder?.let { { Text(it, fontSize = fontSize, color = c.textMuted) } },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(18.dp),
        textStyle = androidx.compose.ui.text.TextStyle(
            fontSize = fontSize,
            lineHeight = (fontSize.value * 1.45f).sp,
            fontWeight = FontWeight.Medium
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.textPrimary,
            unfocusedTextColor = c.textPrimary,
            focusedContainerColor = c.glassSurfaceStrong,
            unfocusedContainerColor = c.glassSurface,
            focusedBorderColor = c.accent,
            unfocusedBorderColor = c.glassBorder,
            focusedLabelColor = c.accent,
            unfocusedLabelColor = c.textSecondary,
            cursorColor = c.accent
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Section title + calm glass "add" pill for the edit sheet. */
@Composable
private fun EditSectionHeader(title: String, addLabel: String, onAdd: () -> Unit) {
    val c = NadiaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = c.textPrimary)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(c.accentSoft)
                .border(0.75.dp, c.glassBorder, RoundedCornerShape(999.dp))
                .clickable(onClick = onAdd)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = c.accent, modifier = Modifier.size(18.dp))
            Text(addLabel, color = c.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

/** Small round glass icon button (delete / move up / move down) for the edit sheet. */
@Composable
private fun EditRoundIconButton(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val c = NadiaTheme.colors
    Box(
        modifier = Modifier
            .size(38.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .background(c.glassSurface)
            .border(0.75.dp, c.glassBorder, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun WaveformSeekBar(
    progress: Float,
    seed: Int,
    activeColor: Color,
    inactiveColor: Color,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val barCount = 44
    val barHeights = remember(seed) {
        List(barCount) { idx ->
            val t = idx.toFloat() / (barCount - 1)
            val env = sin(t * Math.PI).toFloat().coerceIn(0.28f, 1f)
            val wave = abs(
                sin(idx * 0.75 + seed * 0.13) * 0.52 +
                    sin(idx * 1.65 + seed * 0.29) * 0.30 +
                    sin(idx * 2.9 + seed * 0.07) * 0.18
            ).toFloat()
            (0.20f + 0.80f * wave * env).coerceIn(0.18f, 1f)
        }
    }
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val currentOnSeek by rememberUpdatedState(onSeek)
    val clampedProgress = progress.coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(30.dp)
            .pointerInput(isRtl) {
                detectTapGestures { offset ->
                    val raw = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    currentOnSeek(if (isRtl) 1f - raw else raw)
                }
            }
            .pointerInput(isRtl) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val raw = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    currentOnSeek(if (isRtl) 1f - raw else raw)
                }
            }
    ) {
        val count = barHeights.size
        val barWidth = 2.5.dp.toPx()
        val gap = if (count > 1) (size.width - count * barWidth) / (count - 1) else 0f
        val centerY = size.height / 2f

        barHeights.forEachIndexed { idx, level ->
            val fraction = if (count > 1) idx.toFloat() / (count - 1) else 0f
            val visualIdx = if (isRtl) (count - 1 - idx) else idx
            val x = visualIdx * (barWidth + gap)
            val barH = (level * size.height * 0.88f).coerceAtLeast(4.dp.toPx())
            val isActive = fraction <= clampedProgress
            drawRoundRect(
                color = if (isActive) activeColor else inactiveColor,
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    onEdit: (Recipe) -> Unit,
    onDelete: (Recipe) -> Unit,
    onFavoriteToggle: (Recipe) -> Unit,
    onBack: () -> Unit,
    allRecipes: List<Recipe> = emptyList(),
    onOpenRecipe: (Recipe) -> Unit = {},
    onRetryDishImage: (Recipe) -> Unit = {}
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var transcriptExpanded by remember { mutableStateOf(false) }
    val checkedSteps = remember(recipe.id) { mutableStateMapOf<Int, Boolean>() }

    // Map normalized ingredient names of THIS recipe to matching saved recipes (excluding current)
    val ingredientToRecipe = remember(recipe.id, recipe.ingredients, allRecipes) {
        val recipesByNormTitle = allRecipes
            .filter { it.id != recipe.id }
            .associateBy { normalizeArabic(it.title) }
        val result = mutableMapOf<String, Recipe>()
        for (ing in recipe.ingredients) {
            val normIng = normalizeArabic(ing.name)
            if (normIng.isNotBlank()) {
                val matched = recipesByNormTitle[normIng]
                if (matched != null) {
                    result[normIng] = matched
                }
            }
        }
        result
    }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(0) }
    var isPrepared by remember { mutableStateOf(false) }

    val audioFileExists = recipe.audioFilePath?.let { File(it).exists() } ?: false

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Exception) {}
            mediaPlayer = null
        }
    }

    LaunchedEffect(recipe.audioFilePath) {
        if (audioFileExists) {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Exception) {}
            isPrepared = false
            isPlaying = false
            currentPosition = 0
            mediaPlayer = MediaPlayer().apply {
                try {
                    setDataSource(context, Uri.fromFile(File(recipe.audioFilePath!!)))
                    setOnPreparedListener {
                        duration = it.duration
                        isPrepared = true
                    }
                    setOnCompletionListener {
                        isPlaying = false
                        currentPosition = 0
                    }
                    prepareAsync()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer, isPrepared) {
        while (isPlaying && isPrepared) {
            val mp = mediaPlayer ?: break
            try {
                if (mp.isPlaying) {
                    currentPosition = mp.currentPosition
                }
            } catch (_: Exception) {
                break
            }
            delay(120)
        }
    }

    fun formatTime(millis: Int): String {
        val totalSeconds = millis / 1000
        return String.format(Locale.getDefault(), "%d:%02d", totalSeconds / 60, totalSeconds % 60)
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        if (isPlaying) {
            mp.pause()
            isPlaying = false
        } else {
            mp.start()
            isPlaying = true
        }
    }

    fun seekTo(fraction: Float) {
        val mp = mediaPlayer ?: return
        if (!isPrepared || duration <= 0) return
        val target = (fraction * duration).toInt()
        mp.seekTo(target)
        currentPosition = target
    }

    val appLanguage = LocalAppLanguage.current
    var displayRecipe by remember(recipe.id, appLanguage) {
        mutableStateOf(
            if (appLanguage == AppLanguage.AR) recipe
            else RecipeTranslator.getCached(context, recipe.id, appLanguage)?.let { cached ->
                recipe.copy(
                    title = cached.title.ifBlank { recipe.title },
                    ingredients = cached.ingredients.ifEmpty { recipe.ingredients },
                    steps = cached.steps.ifEmpty { recipe.steps },
                    notes = cached.notes ?: recipe.notes,
                    transcript = cached.transcript.ifBlank { recipe.transcript }
                )
            } ?: recipe
        )
    }
    var isTranslating by remember(recipe.id, appLanguage) { mutableStateOf(false) }

    LaunchedEffect(recipe.id, recipe.title, recipe.ingredients, recipe.steps, appLanguage) {
        if (appLanguage == AppLanguage.AR) {
            displayRecipe = recipe
            isTranslating = false
        } else {
            val cached = RecipeTranslator.getCached(context, recipe.id, appLanguage)
            if (cached == null) isTranslating = true
            displayRecipe = RecipeTranslator.translateIfNeeded(context, recipe, appLanguage)
            isTranslating = false
        }
    }
    val recipeAuthor = remember(recipe.id) { FamilySyncManager.getRecipeAuthor(context, recipe.id) }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop(animated = true, intensity = 0.9f)

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = displayRecipe.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        FrostedCircularIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = EmeraldDark,
                            onClick = onBack,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    },
                    actions = {
                        Row(
                            modifier = Modifier.padding(end = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FrostedCircularIconButton(
                                icon = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "المفضلة",
                                tint = if (recipe.isFavorite) HeartRed else EmeraldDark,
                                onClick = { onFavoriteToggle(recipe) }
                            )
                            FrostedCircularIconButton(
                                icon = Icons.Filled.Edit,
                                contentDescription = "تعديل",
                                tint = EmeraldDark,
                                onClick = { showEditDialog = true }
                            )
                            FrostedCircularIconButton(
                                icon = Icons.Filled.Delete,
                                contentDescription = "حذف",
                                tint = EmeraldDark,
                                onClick = { showDeleteConfirm = true }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(22.dp, 12.dp, 22.dp, 124.dp)
            ) {
                // Hero (v13): big pencil sketch, centered title, author, meta line
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when {
                            recipe.imageStatus == "ready" && !recipe.imageFilePath.isNullOrBlank() -> {
                                RecipeArtwork(
                                    recipe = recipe,
                                    modifier = Modifier.size(220.dp),
                                    cornerRadius = 30.dp
                                )
                            }
                            recipe.imageStatus == "failed" -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    DishSketch(title = displayRecipe.title, modifier = Modifier.size(158.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = s.dishImageFailed,
                                        fontSize = 14.sp,
                                        color = EmeraldSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    TextButton(onClick = { onRetryDishImage(recipe) }) {
                                        Text(text = s.retryDishImage, fontSize = 15.sp, color = EmeraldButton)
                                    }
                                }
                            }
                            else -> {
                                // AI image is being drawn in the background.
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier
                                        .size(220.dp)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(NadiaTheme.colors.surface.copy(alpha = 0.45f))
                                        .border(
                                            1.dp,
                                            NadiaTheme.colors.glassBorder,
                                            RoundedCornerShape(30.dp)
                                        )
                                        .padding(24.dp)
                                ) {
                                    Spacer(modifier = Modifier.weight(1f))
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(44.dp),
                                        strokeWidth = 3.dp,
                                        color = EmeraldButton
                                    )
                                    Text(
                                        text = s.drawingDishImage,
                                        fontSize = 16.sp,
                                        color = EmeraldSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        Text(
                            text = displayRecipe.title,
                            fontSize = 34.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldDark,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        if (recipeAuthor.isNotBlank()) {
                            Text(
                                text = "${s.addedByPrefix} $recipeAuthor",
                                fontSize = 16.sp,
                                color = EmeraldSecondary
                            )
                        }
                        if (isTranslating) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    strokeWidth = 2.dp,
                                    color = EmeraldButton
                                )
                                Text(text = "جارٍ الترجمة...", fontSize = 12.sp, color = EmeraldSecondary)
                            }
                        }
                        Text(
                            text = "${displayRecipe.ingredients.size} ${s.ingredientsWord} · ${displayRecipe.steps.size} ${s.stepsTitle}",
                            fontSize = 15.sp,
                            color = EmeraldSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                        )
                    }
                }
                // Clean inline waveform audio player (matches all 3 approved mockups)
                if (audioFileExists) {
                    item {
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 26.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    NadiaTheme.colors.accentDeep,
                                                    NadiaTheme.colors.accent
                                                )
                                            )
                                        )
                                        .clickable(onClick = ::togglePlayPause),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "إيقاف" else "تشغيل",
                                        tint = NadiaTheme.colors.onAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                if (isPrepared && duration > 0) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        WaveformSeekBar(
                                            progress = (currentPosition.toFloat() / duration).coerceIn(0f, 1f),
                                            seed = recipe.id.hashCode(),
                                            activeColor = NadiaTheme.colors.accent,
                                            inactiveColor = NadiaTheme.colors.textMuted.copy(alpha = 0.28f),
                                            onSeek = ::seekTo
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(formatTime(currentPosition), fontSize = 11.sp, color = EmeraldSecondary)
                                            Text(formatTime(duration), fontSize = 11.sp, color = EmeraldSecondary)
                                        }
                                    }
                                } else {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            s.audioTitle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = EmeraldDark
                                        )
                                        Text(
                                            s.audioSubtitle,
                                            fontSize = 12.sp,
                                            color = EmeraldSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Ingredients — READ-ONLY (no checkbox, no tap, no strike-through)
                item {
                    DetailGlassCard {
Text(
                            s.ingredientsTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = EmeraldDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (displayRecipe.ingredients.isEmpty()) {
                            Text("لا توجد مكونات مسجلة بعد.", color = EmeraldSecondary, fontSize = 14.sp)
                        } else {
                            displayRecipe.ingredients.forEach { ingredient ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        ingredient.name,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = EmeraldDark
                                    )
                                    val qtyParts = listOf(ingredient.amount, ingredient.unit)
                                        .map { it.trim() }
                                        .filter { it.isNotBlank() && it != "غير محدد" && it != "حسب الرغبة" && it != "none" }
                                    val qtyText = if (qtyParts.isNotEmpty()) qtyParts.joinToString(" ") else s.toTasteLabel
                                    Text(
                                        qtyText,
                                        fontSize = 16.5.sp,
                                        color = EmeraldSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontStyle = if (qtyText == s.toTasteLabel) FontStyle.Italic else FontStyle.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // Steps — interactive checkbox + strike-through + tappable ingredient links
                item {
                    DetailGlassCard {
Text(
                            s.stepsTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = EmeraldDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (displayRecipe.steps.isEmpty()) {
                            Text("لا توجد خطوات مسجلة بعد.", color = EmeraldSecondary, fontSize = 14.sp)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                displayRecipe.steps.forEachIndexed { index, step ->
                                    val isChecked = checkedSteps[index] == true
                                    val linkAccentColor = EmeraldButton
                                    val linkMutedColor = EmeraldMuted
                                    val linkedText = remember(step.description, ingredientToRecipe, isChecked, linkAccentColor, linkMutedColor) {
                                        buildLinkedStepText(
                                            stepText = step.description,
                                            ingredientToRecipe = ingredientToRecipe,
                                            accentColor = linkAccentColor,
                                            mutedColor = linkMutedColor,
                                            isChecked = isChecked,
                                            onOpenRecipe = onOpenRecipe
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                checkedSteps[index] = !isChecked
                                            }
                                            .padding(vertical = 6.dp, horizontal = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(29.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(
                                                    if (isChecked) NadiaTheme.colors.accent
                                                    else Color.Transparent
                                                )
                                                .border(
                                                    2.5.dp,
                                                    if (isChecked) NadiaTheme.colors.accent
                                                    else NadiaTheme.colors.textMuted,
                                                    RoundedCornerShape(9.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isChecked) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = NadiaTheme.colors.onAccent,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = linkedText,
                                            fontSize = 17.5.sp,
                                            color = if (isChecked) EmeraldMuted else EmeraldDark,
                                            lineHeight = 28.sp,
                                            modifier = Modifier.weight(1f),
                                            textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (recipe.notes.isNotBlank()) {
                    item {
                        DetailGlassCard {
                            Text(s.secretTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = EmeraldDark)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(displayRecipe.notes ?: "", fontSize = 17.5.sp, color = EmeraldDark, lineHeight = 30.sp)
                        }
                    }
                }

                if (recipe.transcript.isNotBlank()) {
                    item {
                        DetailGlassCard {
                            Text(
                                text = "● ${s.wordsOf} ${recipeAuthor.ifBlank { s.roleMom.removePrefix("أنا ") }}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = EmeraldDark
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                recipe.transcript,
                                fontSize = 18.5.sp,
                                color = EmeraldDark,
                                lineHeight = 36.sp,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        ModalBottomSheet(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = NadiaTheme.colors.surface,
            contentColor = NadiaTheme.colors.textPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(NadiaTheme.colors.divider)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "تمسح «${displayRecipe.title}» بجد؟",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = NadiaTheme.colors.textPrimary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = "هتتمسح من عند كل العيلة ومش هتقدر ترجعها.",
                    fontSize = 14.sp,
                    color = NadiaTheme.colors.textSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        border = BorderStroke(0.75.dp, NadiaTheme.colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NadiaTheme.colors.glassSurface
                        )
                    ) {
                        Text(s.keepItButton, color = NadiaTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            recipe.audioFilePath?.let { path ->
                                val f = File(path)
                                if (f.exists()) f.delete()
                            }
                            onDelete(recipe)
                            onBack()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HeartRed,
                            contentColor = Color.White
                        )
                    ) {
                        Text(s.yesDeleteButton, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showEditDialog) {
        var editedTitle by remember(recipe.id, showEditDialog) { mutableStateOf(recipe.title) }
        var editedNotes by remember(recipe.id, showEditDialog) { mutableStateOf(recipe.notes) }
        // Amount/unit placeholders ("حسب الرغبة" / "غير محدد") become a truly empty
        // field so the user can clear and type freely; blank is mapped back on save.
        val editedIngredients = remember(recipe.id, showEditDialog) {
            mutableStateListOf<Ingredient>().apply {
                addAll(
                    recipe.ingredients.map { ing ->
                        ing.copy(
                            amount = ing.amount.trim()
                                .takeUnless { it == "حسب الرغبة" || it == "غير محدد" || it == "none" } ?: "",
                            unit = ing.unit.trim()
                                .takeUnless { it == "غير محدد" || it == "none" } ?: ""
                        )
                    }
                )
            }
        }
        val editedSteps = remember(recipe.id, showEditDialog) {
            mutableStateListOf<Step>().apply { addAll(recipe.steps.sortedBy { it.order }) }
        }

        val canSave = editedTitle.isNotBlank() &&
            (editedIngredients.any { it.name.isNotBlank() } ||
                editedSteps.any { it.description.isNotBlank() })

        Dialog(
            onDismissRequest = { showEditDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                LiquidGlassBackdrop(animated = false, intensity = 0.9f)
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    cornerRadius = 26.dp,
                    strong = true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                s.editRecipeTitle,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp,
                                color = EmeraldDark
                            )
                            FrostedCircularIconButton(
                                icon = Icons.Filled.Close,
                                contentDescription = s.cancelButton,
                                tint = EmeraldDark,
                                size = 40.dp,
                                iconSize = 18.dp,
                                onClick = { showEditDialog = false }
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            EditGlassField(
                                value = editedTitle,
                                onValueChange = { editedTitle = it },
                                label = s.recipeNameLabel,
                                singleLine = true,
                                fontSize = 19.sp
                            )
                            EditGlassField(
                                value = editedNotes,
                                onValueChange = { editedNotes = it },
                                label = s.notesLabel,
                                minLines = 3,
                                maxLines = 6
                            )

                            EditSectionHeader(
                                title = s.ingredientsTitle,
                                addLabel = s.addIngredient,
                                onAdd = {
                                    editedIngredients.add(Ingredient(name = "", amount = "", unit = ""))
                                }
                            )
                            editedIngredients.forEachIndexed { idx, ing ->
                                LiquidGlassSurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 20.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        EditGlassField(
                                            value = ing.name,
                                            onValueChange = {
                                                editedIngredients[idx] = ing.copy(name = it)
                                            },
                                            label = s.ingredientsTitle,
                                            singleLine = true
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            EditGlassField(
                                                value = ing.amount,
                                                // Keep exactly what is typed (empty stays
                                                // empty); "حسب الرغبة" is applied on save.
                                                onValueChange = {
                                                    editedIngredients[idx] = ing.copy(amount = it)
                                                },
                                                label = s.quantityLabel,
                                                placeholder = s.toTasteLabel,
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            EditGlassField(
                                                value = ing.unit,
                                                onValueChange = {
                                                    editedIngredients[idx] = ing.copy(unit = it)
                                                },
                                                label = s.unitLabel,
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            EditRoundIconButton(
                                                icon = Icons.Filled.Delete,
                                                contentDescription = s.yesDeleteButton,
                                                tint = HeartRed,
                                                onClick = { editedIngredients.removeAt(idx) }
                                            )
                                        }
                                    }
                                }
                            }

                            EditSectionHeader(
                                title = s.stepsTitle,
                                addLabel = s.addStep,
                                onAdd = {
                                    editedSteps.add(Step(order = editedSteps.size + 1, description = ""))
                                }
                            )
                            editedSteps.forEachIndexed { idx, step ->
                                LiquidGlassSurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 20.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 10.dp)
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(NadiaTheme.colors.accentSoft)
                                                    .border(
                                                        0.75.dp,
                                                        NadiaTheme.colors.glassBorder,
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "${idx + 1}",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = NadiaTheme.colors.accent
                                                )
                                            }
                                            EditGlassField(
                                                value = step.description,
                                                onValueChange = {
                                                    editedSteps[idx] = step.copy(description = it)
                                                },
                                                minLines = 2,
                                                maxLines = 6,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            EditRoundIconButton(
                                                icon = Icons.Filled.ExpandLess,
                                                contentDescription = null,
                                                tint = EmeraldSecondary,
                                                enabled = idx > 0,
                                                onClick = {
                                                    val moved = editedSteps.removeAt(idx)
                                                    editedSteps.add(idx - 1, moved)
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            EditRoundIconButton(
                                                icon = Icons.Filled.ExpandMore,
                                                contentDescription = null,
                                                tint = EmeraldSecondary,
                                                enabled = idx < editedSteps.lastIndex,
                                                onClick = {
                                                    val moved = editedSteps.removeAt(idx)
                                                    editedSteps.add(idx + 1, moved)
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            EditRoundIconButton(
                                                icon = Icons.Filled.Delete,
                                                contentDescription = s.yesDeleteButton,
                                                tint = HeartRed,
                                                onClick = { editedSteps.removeAt(idx) }
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(NadiaTheme.colors.glassSurface)
                                    .border(
                                        0.75.dp,
                                        NadiaTheme.colors.glassBorder,
                                        RoundedCornerShape(999.dp)
                                    )
                                    .clickable { showEditDialog = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    s.cancelButton,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(2f)
                                    .height(58.dp)
                                    .alpha(if (canSave) 1f else 0.45f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                NadiaTheme.colors.accentDeep,
                                                NadiaTheme.colors.accent
                                            )
                                        )
                                    )
                                    .clickable(enabled = canSave) {
                                        val cleanIngredients = editedIngredients
                                            .filter { it.name.isNotBlank() }
                                            .map {
                                                it.copy(
                                                    name = it.name.trim(),
                                                    amount = it.amount.trim()
                                                        .ifBlank { "حسب الرغبة" },
                                                    unit = it.unit.trim()
                                                )
                                            }
                                        // Number only after filtering, so gaps left by
                                        // removed/blank steps never reach the recipe.
                                        val cleanSteps = editedSteps
                                            .map { it.description.trim() }
                                            .filter { it.isNotBlank() }
                                            .mapIndexed { i, desc ->
                                                Step(order = i + 1, description = desc)
                                            }
                                        onEdit(
                                            recipe.copy(
                                                title = editedTitle.trim(),
                                                notes = editedNotes.trim(),
                                                ingredients = cleanIngredients,
                                                steps = cleanSteps
                                            )
                                        )
                                        showEditDialog = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    s.saveChanges,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = NadiaTheme.colors.onAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.nadiarecipes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nadiarecipes.data.model.Recipe
import com.example.nadiarecipes.data.sync.FamilySyncManager
import com.example.nadiarecipes.ui.components.GlassSettingsButton
import com.example.nadiarecipes.ui.components.LiquidGlassBackdrop
import com.example.nadiarecipes.ui.components.LiquidGlassSurface
import com.example.nadiarecipes.ui.theme.LocalAppStrings
import com.example.nadiarecipes.ui.theme.NadiaTheme

@Composable
fun LiquidGlassOrbs() {
    LiquidGlassBackdrop(animated = true)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier,
        cornerRadius = cornerRadius,
        content = content
    )
}

/**
 * Home screen — redesign v2 (nadia_redesign_v2.html):
 * gear top-end, big title + greeting, dedication card for mom only,
 * pill search, three glass stats, gradient voice card,
 * horizontal favorites shelf, then latest recipes as large glass cards.
 */
@Composable
fun MainScreenContent(
    filteredRecipes: List<Recipe>,
    searchQuery: String,
    onSearchChanged: (String) -> Unit,
    onNavigateToAdd: () -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    navigateBackToHome: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    userName: String = "",
    familyMemberCount: Int = 0,
    totalRecipeCount: Int = filteredRecipes.size,
    favoriteCount: Int = filteredRecipes.count { it.isFavorite },
    hasUnreadNotifications: Boolean = false,
    onViewAll: () -> Unit = {},
    onFavoriteToggle: (Recipe) -> Unit = {},
    isMom: Boolean = false
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    val favoriteRecipes = if (searchQuery.isBlank()) {
        filteredRecipes.filter { it.isFavorite }
    } else {
        emptyList()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop(animated = true)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = 26.dp,
                bottom = 128.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title + gear (More lives behind the gear in redesign v2)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.appName,
                            color = c.textPrimary,
                            fontSize = 34.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when {
                                isMom -> s.momGreeting
                                userName.isNotBlank() -> "${s.greetingPrefix} $userName"
                                else -> s.homeGreeting
                            },
                            color = c.textSecondary,
                            fontSize = 21.sp,
                            lineHeight = 32.sp
                        )
                    }
                    GlassSettingsButton(
                        onClick = onOpenSettings,
                        contentDescription = s.moreTitle
                    )
                }
            }

            // Dedication — mom only
            if (isMom) {
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Text(
                            text = s.dedicationText,
                            color = c.textPrimary,
                            fontSize = 19.sp,
                            lineHeight = 32.sp,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                        )
                    }
                }
            }

            // Pill search
            item {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    cornerRadius = 999.dp,
                    strong = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = c.textMuted,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = s.searchPlaceholder,
                                    color = c.textMuted,
                                    fontSize = 19.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchChanged,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = c.textPrimary,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(c.accentDeep),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChanged("") },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = c.textMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Three glass stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        value = "$totalRecipeCount",
                        label = s.recipesCountSuffix,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = "$favoriteCount",
                        label = s.favoritesStatLabel,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = "${maxOf(1, familyMemberCount)}",
                        label = s.familyStatLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Gradient voice card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(c.accent, c.accentDeep)))
                        .clickable(onClick = onNavigateToAdd)
                        .padding(22.dp)
                ) {
                    Column {
                        Text(
                            text = s.voiceCardTitle,
                            color = c.onAccent,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = s.voiceCardSubtitle,
                            color = c.onAccent.copy(alpha = 0.92f),
                            fontSize = 17.sp,
                            lineHeight = 26.sp
                        )
                    }
                }
            }

            // Favorites shelf (horizontal)
            if (favoriteRecipes.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "❤️ ${s.favoritesTitle}",
                        color = c.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)
                    ) {
                        items(favoriteRecipes, key = { "fav-${it.id}" }) { recipe ->
                            FavoriteShelfCard(
                                recipe = recipe,
                                onClick = { onRecipeClick(recipe) }
                            )
                        }
                    }
                }
            }

            // Latest recipes header
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) s.recentRecipesTitle else s.allRecipesTitle,
                        color = c.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = s.viewAll,
                        color = if (c.isDark) c.accent else c.accentDeep,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onViewAll)
                    )
                }
            }

            if (filteredRecipes.isEmpty()) {
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 26.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 44.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🍲", fontSize = 52.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (searchQuery.isBlank()) s.emptyRecipes else s.emptySearch,
                                color = c.textSecondary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (searchQuery.isBlank()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Brush.linearGradient(listOf(c.accent, c.accentDeep)))
                                        .clickable(onClick = onNavigateToAdd)
                                        .padding(horizontal = 30.dp, vertical = 14.dp)
                                ) {
                                    Text(
                                        text = s.tabAdd,
                                        color = c.onAccent,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredRecipes, key = { it.id }) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe) },
                        onFavoriteToggle = onFavoriteToggle
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val c = NadiaTheme.colors
    LiquidGlassSurface(
        modifier = modifier,
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = c.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                color = c.textSecondary,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FavoriteShelfCard(
    recipe: Recipe,
    onClick: () -> Unit
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val author = FamilySyncManager.getRecipeAuthor(context, recipe.id)

    LiquidGlassSurface(
        modifier = Modifier
            .width(225.dp)
            .clickable(onClick = onClick),
        cornerRadius = 26.dp,
        strong = true
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(c.accent, c.accentDeep))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = recipeEmoji(recipe.title), fontSize = 34.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = recipe.title,
                color = c.textPrimary,
                fontSize = 21.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recipeMeta(author, recipe.ingredients.size, s.addedByPrefix, s.ingredientsWord),
                color = c.textMuted,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun recipeMeta(author: String, ingredientCount: Int, byPrefix: String, ingredientsWord: String): String {
    val ingredients = "$ingredientCount $ingredientsWord"
    return if (author.isNotBlank()) "$byPrefix $author • $ingredients" else ingredients
}

/** Emoji thumb for a recipe, chosen from its title like the preview cards. */
fun recipeEmoji(title: String): String = when {
    title.contains("ورق عنب") || title.contains("محشي") -> "🍇"
    title.contains("كشري") || title.contains("مكرونة") -> "🍝"
    title.contains("أم علي") || title.contains("حلو") || title.contains("كنافة") || title.contains("بسبوسة") -> "🍮"
    title.contains("بصارة") || title.contains("فول") || title.contains("عدس") -> "🫘"
    title.contains("فتة") || title.contains("طاجن") -> "🥘"
    title.contains("سمك") -> "🐟"
    title.contains("فراخ") || title.contains("دجاج") -> "🍗"
    title.contains("شوربة") -> "🍜"
    title.contains("سلطة") -> "🥗"
    title.contains("عيش") || title.contains("خبز") -> "🍞"
    else -> "🍲"
}

@Composable
fun RecipeRowItem(
    recipe: Recipe,
    onClick: () -> Unit,
    onFavoriteToggle: (Recipe) -> Unit = {}
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val author = FamilySyncManager.getRecipeAuthor(context, recipe.id)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(c.accent, c.accentDeep))),
            contentAlignment = Alignment.Center
        ) {
            Text(text = recipeEmoji(recipe.title), fontSize = 40.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recipe.title,
                color = c.textPrimary,
                fontSize = 22.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recipeMeta(author, recipe.ingredients.size, s.addedByPrefix, s.ingredientsWord),
                color = c.textMuted,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = { onFavoriteToggle(recipe) },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = s.favoritesTitle,
                tint = if (recipe.isFavorite) c.heartRed else c.textMuted,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onFavoriteToggle: (Recipe) -> Unit = {}
) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        strong = true
    ) {
        RecipeRowItem(
            recipe = recipe,
            onClick = onClick,
            onFavoriteToggle = onFavoriteToggle
        )
    }
}

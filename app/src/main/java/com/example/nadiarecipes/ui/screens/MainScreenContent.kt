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
import com.example.nadiarecipes.ui.components.DishSketch
import com.example.nadiarecipes.ui.components.RecipeArtwork
import com.example.nadiarecipes.ui.components.GlassNotificationButton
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
                            fontSize = 23.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassNotificationButton(
                            onClick = onOpenNotifications,
                            hasUnread = hasUnreadNotifications
                        )
                        GlassSettingsButton(
                            onClick = onOpenSettings,
                            contentDescription = s.moreTitle
                        )
                    }
                }
            }

            if (isMom) {
                item {
                    Text(
                        text = s.momGreeting,
                        color = c.textPrimary,
                        fontSize = 18.sp,
                        lineHeight = 32.sp
                    )
                }
            }

            // Pill search
            item {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    cornerRadius = 999.dp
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
                                    fontSize = 17.sp,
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
                                    fontSize = 17.sp,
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

            // Favorites shelf (horizontal, v13)
            if (searchQuery.isBlank()) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "❤️ ${s.favoritesTitle}",
                            color = c.textPrimary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = s.viewAll,
                            color = c.textMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(onClick = onViewAll)
                        )
                    }
                }
                if (favoriteRecipes.isEmpty()) {
                    item {
                        Text(
                            text = s.emptyFavorites,
                            color = c.textMuted,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(vertical = 18.dp)
                        )
                    }
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 10.dp)
                    ) {
                        items(favoriteRecipes, key = { "fav-${it.id}" }) { recipe ->
                            FavoriteShelfCard(
                                recipe = recipe,
                                onClick = { onRecipeClick(recipe) },
                                onFavoriteToggle = onFavoriteToggle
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
                        text = if (searchQuery.isBlank()) "🍲 ${s.recentRecipesTitle}" else s.allRecipesTitle,
                        color = c.textPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = s.viewAll,
                        color = c.textMuted,
                        fontSize = 14.sp,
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
                            DishSketch(title = s.appName, modifier = Modifier.size(84.dp))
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
                                        .background(Brush.linearGradient(listOf(c.accentDeep, c.accent)))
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
                items(if (searchQuery.isBlank()) filteredRecipes.take(3) else filteredRecipes, key = { it.id }) { recipe ->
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
    onClick: () -> Unit,
    onFavoriteToggle: (Recipe) -> Unit = {}
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val author = FamilySyncManager.getRecipeAuthor(context, recipe.id)

    LiquidGlassSurface(
        modifier = Modifier
            .width(132.dp)
            .clickable(onClick = onClick),
        cornerRadius = 26.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RecipeArtwork(recipe = recipe, modifier = Modifier.size(72.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = recipe.title,
                    color = c.textPrimary,
                    fontSize = 16.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                if (author.isNotBlank()) {
                    Text(
                        text = "${s.addedByPrefix} $author",
                        color = c.textMuted,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = if (recipe.isFavorite) "❤️" else "🤍",
                fontSize = 17.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clickable { onFavoriteToggle(recipe) }
                    .padding(8.dp)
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
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RecipeArtwork(recipe = recipe, modifier = Modifier.size(52.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recipe.title,
                color = c.textPrimary,
                fontSize = 18.5.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recipeMeta(author, recipe.ingredients.size, s.addedByPrefix, s.ingredientsWord),
                color = c.textMuted,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = if (recipe.isFavorite) "❤️" else "🤍",
            fontSize = 19.sp,
            modifier = Modifier
                .clickable { onFavoriteToggle(recipe) }
                .padding(10.dp)
        )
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
        cornerRadius = 26.dp
    ) {
        RecipeRowItem(
            recipe = recipe,
            onClick = onClick,
            onFavoriteToggle = onFavoriteToggle
        )
    }
}

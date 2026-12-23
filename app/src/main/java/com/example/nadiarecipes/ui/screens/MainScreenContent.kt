package com.example.nadiarecipes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.nadiarecipes.ui.components.GlassNotificationButton
import com.example.nadiarecipes.ui.components.GlassSettingsButton
import com.example.nadiarecipes.ui.components.LiquidGlassBackdrop
import com.example.nadiarecipes.ui.components.LiquidGlassSurface
import com.example.nadiarecipes.ui.theme.AppLanguage
import com.example.nadiarecipes.ui.theme.LocalAppLanguage
import com.example.nadiarecipes.ui.theme.LocalAppStrings
import com.example.nadiarecipes.ui.theme.NadiaTheme

@Composable
fun LiquidGlassOrbs() {
    LiquidGlassBackdrop(animated = true)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier,
        cornerRadius = cornerRadius,
        content = content
    )
}

/**
 * Clean, photo-free Home screen (Concept 2 + 3 mix):
 * - Unified header with Settings gear + Notification bell at fixed coordinates
 * - Warm Egyptian greeting ("أهلاً يا {userName}")
 * - Compact frosted stats strip (recipes • favorites • family members)
 * - Horizontal Favorites shelf (when favorited recipes exist)
 * - Spaced vertical glass cards showing "بواسطة {author}" (NO crowded merged rows, NO photos)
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
    onFavoriteToggle: (Recipe) -> Unit = {}
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    val context = LocalContext.current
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
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 128.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Unified Header (identical height & icon positions across Home and Recipes)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = s.appName,
                            color = c.textPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.4).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (userName.isNotBlank()) "${s.greetingPrefix} $userName" else "${filteredRecipes.size} ${s.recipesCountSuffix}",
                            color = c.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassNotificationButton(
                            onClick = onOpenNotifications,
                            hasUnread = hasUnreadNotifications,
                            contentDescription = s.notificationsTitle
                        )
                        GlassSettingsButton(
                            onClick = onOpenSettings,
                            contentDescription = s.moreTitle
                        )
                    }
                }
            }

            // Compact frosted pill stats strip
            item {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    strong = false
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatChip(value = "$totalRecipeCount", label = s.recipesCountSuffix
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(c.divider)
                        )
                        StatChip(value = "$favoriteCount", label = s.favoritesStatLabel
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(c.divider)
                        )
                        StatChip(value = "${maxOf(1, familyMemberCount)}", label = s.familyStatLabel
                        )
                    }
                }
            }

            // Frosted Search Bar
            item {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    cornerRadius = 24.dp,
                    strong = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = c.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = s.searchPlaceholder,
                                    color = c.textMuted,
                                    fontSize = 15.sp
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchChanged,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = c.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(c.accentDeep),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChanged("") },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = c.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Gradient voice card (preview home)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(c.accent, c.accentSecondary)))
                        .clickable(onClick = onNavigateToAdd)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = null,
                                tint = c.onAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(13.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.addRecipeTitle,
                                color = c.onAccent,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = s.recordingPromptIdle,
                                color = c.onAccent.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Section header
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) s.recentRecipesTitle else s.allRecipesTitle,
                        color = c.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.viewAll,
                        color = if (c.isDark) c.accent else c.accentDeep,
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
                            Text(text = "🔍", fontSize = 44.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (searchQuery.isBlank()) s.emptyRecipes else s.emptySearch,
                                color = c.textSecondary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (searchQuery.isBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(c.accent)
                                        .clickable(onClick = onNavigateToAdd)
                                        .padding(horizontal = 24.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = s.tabAdd,
                                        color = c.onAccent,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Clean spaced vertical glass cards (NO photos, NO square grid)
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
private fun StatChip(
    value: String,
    label: String
) {
    val c = NadiaTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = c.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = c.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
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
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Brush.linearGradient(listOf(c.accentSoft, c.backgroundOrbSecondary))),
            contentAlignment = Alignment.Center
        ) {
            Text(text = recipeEmoji(recipe.title), fontSize = 26.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = recipe.title,
                color = c.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (author.isNotBlank()) {
                Text(
                    text = "${s.addedByPrefix} $author",
                    color = c.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(c.accentSoft)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${recipe.ingredients.size} ${s.ingredientsWord}",
                        color = if (c.isDark) c.accent else c.accentDeep,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (!recipe.audioFilePath.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(c.accentSoft)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = s.voiceModeTab,
                            color = if (c.isDark) c.accent else c.accentDeep,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        IconButton(
            onClick = { onFavoriteToggle(recipe) },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = s.favoritesTitle,
                tint = if (recipe.isFavorite) c.heartRed else c.textMuted,
                modifier = Modifier.size(20.dp)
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
        cornerRadius = 22.dp,
        strong = true
    ) {
        RecipeRowItem(
            recipe = recipe,
            onClick = onClick,
            onFavoriteToggle = onFavoriteToggle
        )
    }
}

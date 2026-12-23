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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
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
    hasUnreadNotifications: Boolean = false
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
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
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
                        StatChip(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            value = "$totalRecipeCount",
                            label = s.recipesCountSuffix
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(c.divider)
                        )
                        StatChip(
                            icon = Icons.Filled.Star,
                            value = "$favoriteCount",
                            label = s.favoritesStatLabel
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(c.divider)
                        )
                        StatChip(
                            icon = Icons.Filled.Groups,
                            value = "${maxOf(1, familyMemberCount)}",
                            label = s.familyStatLabel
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

            // Horizontal Favorites shelf (shows only when favorites exist)
            if (favoriteRecipes.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = c.heartRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = s.favoritesTitle,
                            color = c.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(favoriteRecipes, key = { "fav_${it.id}" }) { fav ->
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .width(108.dp)
                                    .height(124.dp)
                                    .clickable { onRecipeClick(fav) },
                                cornerRadius = 20.dp,
                                strong = false
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = null,
                                        tint = c.heartRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = fav.title,
                                            color = c.textPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 17.sp
                                        )
                                        Text(
                                            text = "${fav.ingredients.size} ${s.ingredientsWord}",
                                            color = c.textMuted,
                                            fontSize = 10.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section header
            item {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (searchQuery.isBlank()) s.recentRecipesTitle else s.allRecipesTitle,
                    color = c.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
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
                        onClick = { onRecipeClick(recipe) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    val c = NadiaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (c.isDark) c.accent else c.accentDeep,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = value,
            color = c.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = c.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun RecipeRowItem(
    recipe: Recipe,
    onClick: () -> Unit
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val author = FamilySyncManager.getRecipeAuthor(context, recipe.id)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = recipe.title,
                color = c.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val appLanguage = LocalAppLanguage.current
            val subtitle = buildString {
                if (author.isNotBlank()) {
                    append(if (appLanguage == AppLanguage.AR) "بواسطة $author" else author)
                }
                if (recipe.ingredients.isNotEmpty()) {
                    if (isNotEmpty()) append(" • ")
                    append("${recipe.ingredients.size} ${s.ingredientsWord}")
                }
            }
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = c.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (recipe.isFavorite) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = c.heartRed.copy(alpha = 0.90f),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = c.textMuted.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        strong = false
    ) {
        RecipeRowItem(
            recipe = recipe,
            onClick = onClick
        )
    }
}
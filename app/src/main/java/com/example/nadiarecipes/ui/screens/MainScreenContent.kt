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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            text = if (userName.isNotBlank()) "أهلاً يا $userName" else "${filteredRecipes.size} ${s.recipesCountSuffix}",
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
                            contentDescription = "الإشعارات"
                        )
                        GlassSettingsButton(
                            onClick = onOpenSettings,
                            contentDescription = s.moreTitle
                        )
                    }
                }
            }

            // Compact frosted stats strip
            item {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    strong = false
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatChip(value = "$totalRecipeCount", label = "وصفة")
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(c.divider)
                        )
                        StatChip(value = "$favoriteCount", label = "مفضلة")
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(c.divider)
                        )
                        StatChip(value = "${maxOf(1, familyMemberCount)}", label = "في العيلة")
                    }
                }
            }

            // Frosted Search Bar
            item {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    cornerRadius = 26.dp,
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
                            text = "المفضلة",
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
                            val author = FamilySyncManager.getRecipeAuthor(context, fav.id)
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .widthIn(min = 160.dp, max = 215.dp)
                                    .clickable { onRecipeClick(fav) },
                                cornerRadius = 22.dp,
                                strong = true
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = c.heartRed,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${fav.ingredients.size} ${s.ingredientsWord}",
                                            color = c.textMuted,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = fav.title,
                                        color = c.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (author.isNotBlank()) {
                                        Text(
                                            text = "بواسطة $author",
                                            color = c.accentDeep,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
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
                                        .background(c.accentSoft)
                                        .border(0.75.dp, c.glassBorder, RoundedCornerShape(22.dp))
                                        .clickable(onClick = onNavigateToAdd)
                                        .padding(horizontal = 22.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = s.tabAdd,
                                        color = c.textPrimary,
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
private fun StatChip(value: String, label: String) {
    val c = NadiaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = value,
            color = c.textPrimary,
            fontSize = 15.sp,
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
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = recipe.title,
                color = c.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = buildString {
                if (recipe.ingredients.isNotEmpty()) {
                    append("${recipe.ingredients.size} ${s.ingredientsWord}")
                }
                if (!recipe.notes.isNullOrBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(recipe.notes.trim())
                }
            }
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = c.textMuted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (author.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.accentSoft)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = c.accentDeep,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "تمت الإضافة بواسطة $author",
                        color = c.accentDeep,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        if (recipe.isFavorite) {
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = c.heartRed.copy(alpha = 0.90f),
                modifier = Modifier.size(18.dp)
            )
        }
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
        cornerRadius = 24.dp,
        strong = false
    ) {
        RecipeRowItem(
            recipe = recipe,
            onClick = onClick
        )
    }
}
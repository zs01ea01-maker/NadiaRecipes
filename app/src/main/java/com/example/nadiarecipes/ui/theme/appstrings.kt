package com.example.nadiarecipes.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val layoutDirection: LayoutDirection
) {
    AR("ar", "العربية", LayoutDirection.Rtl),
    EN("en", "English", LayoutDirection.Ltr),
    DE("de", "Deutsch", LayoutDirection.Ltr),
    RU("ru", "Русский", LayoutDirection.Ltr);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AR
    }
}

@Immutable
data class AppStrings(
    val appName: String,
    val tabHome: String,
    val tabRecipes: String,
    val tabAdd: String,
    val tabFavorites: String,
    val tabMore: String,
    val searchPlaceholder: String,
    val recentRecipesTitle: String,
    val allRecipesTitle: String,
    val favoritesTitle: String,
    val emptyRecipes: String,
    val emptyFavorites: String,
    val emptySearch: String,
    val addedToFavorites: String,
    val removedFromFavorites: String,
    val moreTitle: String,
    val appearanceLabel: String,
    val lightMode: String,
    val darkMode: String,
    val languageLabel: String,
    val chooseLanguageTitle: String,
    val appIconLabel: String,
    val appIconAutoHint: String,
    val familyCodeLabel: String,
    val versionPrefix: String,
    val unsavedDraftTitle: String,
    val resumeAction: String,
    val recipesCountSuffix: String,
    val viewAll: String,
    val ingredientsWord: String
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.AR -> AppStrings(
        appName = "وصفات نادية",
        tabHome = "الرئيسية",
        tabRecipes = "الوصفات",
        tabAdd = "إضافة",
        tabFavorites = "المفضلة",
        tabMore = "المزيد",
        searchPlaceholder = "ابحث عن وصفة...",
        recentRecipesTitle = "أحدث الوصفات",
        allRecipesTitle = "جميع الوصفات",
        favoritesTitle = "المفضلة",
        emptyRecipes = "مفيش وصفات لسه — ابدأ من زر +",
        emptyFavorites = "مفيش وصفات في المفضلة لسه",
        emptySearch = "مفيش وصفة بالاسم ده",
        addedToFavorites = "تمت الإضافة للمفضلة",
        removedFromFavorites = "تمت الإزالة من المفضلة",
        moreTitle = "المزيد",
        appearanceLabel = "المظهر",
        lightMode = "فاتح",
        darkMode = "داكن",
        languageLabel = "اللغة",
        chooseLanguageTitle = "اختر اللغة",
        appIconLabel = "أيقونة التطبيق",
        appIconAutoHint = "تتغيّر تلقائياً مع المظهر",
        familyCodeLabel = "رمز العائلة",
        versionPrefix = "وصفات نادية • الإصدار",
        unsavedDraftTitle = "عندك تسجيل غير محفوظ",
        resumeAction = "متابعة",
        recipesCountSuffix = "وصفة",
        viewAll = "الكل",
        ingredientsWord = "مكوّن"
    )

    AppLanguage.EN -> AppStrings(
        appName = "Nadia Recipes",
        tabHome = "Home",
        tabRecipes = "Recipes",
        tabAdd = "Add",
        tabFavorites = "Favorites",
        tabMore = "More",
        searchPlaceholder = "Search recipes...",
        recentRecipesTitle = "Recent Recipes",
        allRecipesTitle = "All Recipes",
        favoritesTitle = "Favorites",
        emptyRecipes = "No recipes yet — tap + to add one",
        emptyFavorites = "No favorite recipes yet",
        emptySearch = "No matching recipes found",
        addedToFavorites = "Added to favorites",
        removedFromFavorites = "Removed from favorites",
        moreTitle = "More",
        appearanceLabel = "Appearance",
        lightMode = "Light",
        darkMode = "Dark",
        languageLabel = "Language",
        chooseLanguageTitle = "Choose Language",
        appIconLabel = "App Icon",
        appIconAutoHint = "Switches automatically with theme",
        familyCodeLabel = "Family Code",
        versionPrefix = "Nadia Recipes • Version",
        unsavedDraftTitle = "You have an unsaved recording",
        resumeAction = "Resume",
        recipesCountSuffix = "recipes",
        viewAll = "All",
        ingredientsWord = "ingredients"
    )

    AppLanguage.DE -> AppStrings(
        appName = "Nadia Rezepte",
        tabHome = "Start",
        tabRecipes = "Rezepte",
        tabAdd = "Neu",
        tabFavorites = "Favoriten",
        tabMore = "Mehr",
        searchPlaceholder = "Rezept suchen...",
        recentRecipesTitle = "Neueste Rezepte",
        allRecipesTitle = "Alle Rezepte",
        favoritesTitle = "Favoriten",
        emptyRecipes = "Noch keine Rezepte — tippe auf +",
        emptyFavorites = "Noch keine Favoriten",
        emptySearch = "Kein passendes Rezept gefunden",
        addedToFavorites = "Zu Favoriten hinzugefügt",
        removedFromFavorites = "Aus Favoriten entfernt",
        moreTitle = "Mehr",
        appearanceLabel = "Erscheinungsbild",
        lightMode = "Hell",
        darkMode = "Dunkel",
        languageLabel = "Sprache",
        chooseLanguageTitle = "Sprache wählen",
        appIconLabel = "App-Symbol",
        appIconAutoHint = "Wechselt automatisch mit dem Design",
        familyCodeLabel = "Familiencode",
        versionPrefix = "Nadia Rezepte • Version",
        unsavedDraftTitle = "Ungespeicherte Aufnahme",
        resumeAction = "Weiter",
        recipesCountSuffix = "Rezepte",
        viewAll = "Alle",
        ingredientsWord = "Zutaten"
    )

    AppLanguage.RU -> AppStrings(
        appName = "Рецепты Надии",
        tabHome = "Главная",
        tabRecipes = "Рецепты",
        tabAdd = "Добавить",
        tabFavorites = "Избранное",
        tabMore = "Ещё",
        searchPlaceholder = "Поиск рецепта...",
        recentRecipesTitle = "Недавние рецепты",
        allRecipesTitle = "Все рецепты",
        favoritesTitle = "Избранное",
        emptyRecipes = "Пока нет рецептов — нажмите +",
        emptyFavorites = "Пока нет избранных рецептов",
        emptySearch = "Рецепт не найден",
        addedToFavorites = "Добавлено в избранное",
        removedFromFavorites = "Удалено из избранного",
        moreTitle = "Ещё",
        appearanceLabel = "Оформление",
        lightMode = "Светлая",
        darkMode = "Тёмная",
        languageLabel = "Язык",
        chooseLanguageTitle = "Выберите язык",
        appIconLabel = "Значок приложения",
        appIconAutoHint = "Меняется автоматически с темой",
        familyCodeLabel = "Семейный код",
        versionPrefix = "Рецепты Надии • Версия",
        unsavedDraftTitle = "Есть несохранённая запись",
        resumeAction = "Продолжить",
        recipesCountSuffix = "рецептов",
        viewAll = "Все",
        ingredientsWord = "ингр."
    )
}

val LocalAppStrings = staticCompositionLocalOf { stringsFor(AppLanguage.AR) }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.AR }
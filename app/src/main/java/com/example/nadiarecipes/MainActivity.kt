package com.example.nadiarecipes
import androidx.compose.ui.layout.ContentScale

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import com.example.nadiarecipes.ui.components.HairlineDivider
import com.example.nadiarecipes.ui.components.LiquidGlassBackdrop
import com.example.nadiarecipes.ui.components.LiquidGlassBottomBar
import com.example.nadiarecipes.ui.components.LiquidGlassSurface
import com.example.nadiarecipes.ui.components.LiquidNavItem
import com.example.nadiarecipes.ui.components.VoiceWaveform
import com.example.nadiarecipes.ui.theme.AppLanguage
import com.example.nadiarecipes.ui.theme.LocalAppLanguage
import com.example.nadiarecipes.ui.theme.LocalAppStrings
import com.example.nadiarecipes.ui.components.VoiceRecordingOrb
import com.example.nadiarecipes.ui.theme.AppThemeMode
import com.example.nadiarecipes.ui.theme.NadiaTheme
import com.example.nadiarecipes.ui.theme.stringsFor
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.nadiarecipes.ui.components.AuroraSoundRibbon
import com.example.nadiarecipes.ui.components.FrostedCircularIconButton
import com.example.nadiarecipes.ui.components.GlassNotificationButton
import com.example.nadiarecipes.ui.components.GlassSettingsButton
import com.example.nadiarecipes.ui.components.IridescentShimmerBackdrop
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nadiarecipes.data.db.RecipeDatabase
import com.example.nadiarecipes.data.model.Ingredient
import com.example.nadiarecipes.data.model.Recipe
import com.example.nadiarecipes.data.model.Step
import com.example.nadiarecipes.data.repository.GeminiRepository
import com.example.nadiarecipes.data.repository.RecipeRepository
import com.example.nadiarecipes.ui.screens.GlassCard
import com.example.nadiarecipes.ui.screens.LiquidGlassOrbs
import com.example.nadiarecipes.ui.screens.MainScreenContent
import com.example.nadiarecipes.ui.screens.RecipeCard
import com.example.nadiarecipes.ui.screens.RecipeDetailScreen
import com.example.nadiarecipes.ui.theme.NadiaRecipesTheme
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.nadiarecipes.data.DraftRecordingStore
import com.example.nadiarecipes.data.sync.FamilyNotificationHelper
import com.example.nadiarecipes.data.sync.FamilySyncManager
import com.example.nadiarecipes.ui.screens.FamilyOnboardingScreen
import com.example.nadiarecipes.ui.screens.RoleSelectionScreen
import com.example.nadiarecipes.ui.screens.shareFamilyInvite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.Logout
import com.example.nadiarecipes.util.AudioRecorderHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

// removed legacy hardcoded EmeraldDark
// removed legacy hardcoded EmeraldSecondary
// removed legacy hardcoded EmeraldButton
private val HeartRed = Color(0xFFE5484D)
private val NeutralGray = Color(0xFF787878)
private const val LEGACY_FAMILY_CODE = "NADIA-123"
private const val APP_TAG = "NadiaRecipesApp"

private val WARM_LOADING_MESSAGES = listOf(
    "بنرتّبلك المقادير والخطوات يا ست الكل...",
    "لحظة واحدة بنجهّزلك الوصفة على أصولها...",
    "بنكتبلك كل حاجة بالترتيب عشان متتعبيش...",
    "استني ثانية، بننظم وصفاتك الحلوة...",
    "بنفرزلك المقادير خطوة بخطوة...",
    "ثواني ووصفتك تكون جاهزة ومرتبة زي الفل...",
    "بنحفظلك سر الأكلة الحلوة بالترتيب...",
    "خليكي معايا ثواني، بنرتّبلك كل التفاصيل...",
    "بنكتبلك الوصفة بخط واضح ومرتب...",
    "بنرتبلك المقادير والخطوات..."
)

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Filled.Home),
    RECIPES("الوصفات", Icons.AutoMirrored.Filled.List),
    ADD("إضافة", Icons.Filled.Add),
    FAVORITES("المفضلة", Icons.Filled.Favorite),
    MORE("المزيد", Icons.Filled.Menu)
}

class MainActivity : ComponentActivity() {
    private var pendingIconMode: AppThemeMode? = null

    override fun onStop() {
        super.onStop()
        pendingIconMode?.let { mode ->
            switchLauncherIcon(applicationContext, mode)
            pendingIconMode = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = RecipeDatabase.getDatabase(applicationContext)
        val repository = RecipeRepository.getInstance(db)
        val geminiRepository = GeminiRepository.getInstance()
        val recorder = AudioRecorderHelper(applicationContext)

        val prefs = getSharedPreferences("nadia_prefs", Context.MODE_PRIVATE)
        setContent {
            var themeMode by remember {
                mutableStateOf(AppThemeMode.fromKey(prefs.getString("theme_mode", "lantern")))
            }
            var appLanguage by remember {
                mutableStateOf(AppLanguage.fromCode(prefs.getString("language_code", "ar")))
            }
            val appStrings = remember(appLanguage) { stringsFor(appLanguage) }

            NadiaRecipesTheme(themeMode = themeMode) {
                CompositionLocalProvider(
                    LocalAppLanguage provides appLanguage,
                    LocalAppStrings provides appStrings,
                    LocalLayoutDirection provides appLanguage.layoutDirection
                ) {
                    NadiaRecipesApp(
                        repository = repository,
                        geminiRepository = geminiRepository,
                        recorder = recorder,
                        themeMode = themeMode,
                        onSelectThemeMode = { mode ->
                            val wasDark = themeMode.isDark
                            themeMode = mode
                            prefs.edit().putString("theme_mode", mode.key).apply()
                            pendingIconMode = mode
                            // Instant seamless theme swap — no noisy toast
                        },
                        currentLanguage = appLanguage,
                        onSelectLanguage = { lang ->
                            appLanguage = lang
                            prefs.edit().putString("language_code", lang.code).apply()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NadiaRecipesApp(
    repository: RecipeRepository,
    geminiRepository: GeminiRepository,
    recorder: AudioRecorderHelper,
    themeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val s = LocalAppStrings.current
    val c = NadiaTheme.colors
    val scope = rememberCoroutineScope()
    var showSplash by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }

    // Recording state held at app root so switching tabs never loses or freezes it
    var isRecording by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }

    DisposableEffect(recorder) {
        val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
        recorder.onAutoPaused = {
            mainHandler.post { isPaused = true }
        }
        onDispose {
            recorder.onAutoPaused = null
        }
    }
    val rootContext = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var elapsedSeconds by remember { mutableStateOf(0) }
    var lastAudioPath by remember { mutableStateOf<String?>(null) }
    var pendingDraftDecision by remember { mutableStateOf(false) }
    var showReturnDraftDialog by remember { mutableStateOf(false) }
    var draftRefreshTick by remember { mutableStateOf(0) }
    var autoStartNewPartTrigger by remember { mutableStateOf(0) }

    // Finalize recording ONLY when the whole app leaves the foreground (ON_STOP)
    DisposableEffect(lifecycleOwner, recorder) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (recorder.isCurrentlyRecording() || recorder.getIsPaused()) {
                        recorder.stopRecording(object : AudioRecorderHelper.OnRecordingListener {
                            override fun onRecordingStarted(audioFile: File) {}
                            override fun onRecordingStopped(audioFile: File) {
                                isRecording = false
                                isPaused = false
                                pendingDraftDecision = true
                                draftRefreshTick += 1
                            }
                            override fun onError(message: String) {
                                isRecording = false
                                isPaused = false
                                if (DraftRecordingStore.hasDraft(rootContext)) {
                                    pendingDraftDecision = true
                                    draftRefreshTick += 1
                                }
                            }
                        })
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (pendingDraftDecision && DraftRecordingStore.hasDraft(rootContext)) {
                        showReturnDraftDialog = true
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Single stable warm message state (changes ONLY on explicit events — never flickers)
    var currentLoadingMessage by remember { mutableStateOf(WARM_LOADING_MESSAGES.first()) }
    fun pickNextLoadingMessage() {
        val candidates = WARM_LOADING_MESSAGES.filter { it != currentLoadingMessage }
        currentLoadingMessage = candidates.random()
    }

    LaunchedEffect(Unit) {
        // Returning users go straight in; first-time users tap "ابدأ" (redesign v2 splash)
        if (FamilySyncManager.isOnboarded(rootContext) &&
            FamilySyncManager.getUserRole(rootContext).isNotBlank()
        ) {
            delay(900L)
            showSplash = false
        }
    }

    // Single reliable timer coroutine
    LaunchedEffect(isRecording, isPaused) {
        while (isRecording && !isPaused) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    var isOnboarded by remember { mutableStateOf(FamilySyncManager.isOnboarded(rootContext)) }
    var userName by remember { mutableStateOf(FamilySyncManager.getUserName(rootContext)) }
    var familyCode by remember { mutableStateOf(FamilySyncManager.getFamilyCode(rootContext)) }
    val activeFamilyCode = remember(familyCode) { FamilySyncManager.sanitizeFamilyCode(familyCode) }
    var familyMembers by remember { mutableStateOf<List<String>>(emptyList()) }
    var userRole by remember { mutableStateOf(FamilySyncManager.getUserRole(rootContext)) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    // Query Room strictly by the normalized active familyCode (NEVER a hardcoded constant)
    val allRecipes by repository.getAllRecipes(activeFamilyCode)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    // Always-on real-time TWO-WAY Firestore sync (auth -> full server pull -> real-time listener)
    suspend fun upsertCloudRecipes(cloudTriples: List<Triple<Recipe, Int, String>>) {
        for ((cloudRecipe, chunkCount, addedBy) in cloudTriples) {
            val existing = repository.getRecipeById(cloudRecipe.id)
            val localAudio = existing?.audioFilePath
                ?.takeIf { java.io.File(it).exists() }
                ?: if (chunkCount > 0) {
                    FamilySyncManager.ensureLocalAudio(
                        rootContext,
                        cloudRecipe.id,
                        chunkCount
                    )
                } else null

            val merged = cloudRecipe.copy(
                familyCode = activeFamilyCode,
                audioFilePath = localAudio,
                isFavorite = existing?.isFavorite ?: false,
                createdAt = existing?.createdAt?.takeIf { it > 0L } ?: cloudRecipe.createdAt
            )
            if (existing == null) {
                repository.insertRecipe(merged)
                if (addedBy.isNotBlank() && !addedBy.equals(userName, ignoreCase = true)) {
                    FamilyNotificationHelper.showNewRecipeNotification(rootContext, merged.id, merged.title, addedBy)
                }
            } else if (
                existing.familyCode != merged.familyCode ||
                existing.title != merged.title ||
                existing.ingredients != merged.ingredients ||
                existing.steps != merged.steps ||
                existing.notes != merged.notes ||
                existing.transcript != merged.transcript ||
                (existing.audioFilePath == null && merged.audioFilePath != null)
            ) {
                repository.updateRecipe(merged)
            }
        }
    }

    LaunchedEffect(isOnboarded, activeFamilyCode) {
        if (!isOnboarded || activeFamilyCode.isBlank()) {
            FamilySyncManager.stopListening()
            return@LaunchedEffect
        }
        // Migrate any legacy pre-v1.9.2 local rows stored under "NADIA-123" once for upgraders
        if (activeFamilyCode != LEGACY_FAMILY_CODE) {
            runCatching { repository.migrateFamilyCode(LEGACY_FAMILY_CODE, activeFamilyCode) }
        }
        if (!FamilySyncManager.isFirebaseAvailable(rootContext)) {
            Log.w(APP_TAG, "Firebase is not available; running local-only")
            return@LaunchedEffect
        }

        // 1. Guarantee Anonymous Auth completes BEFORE any Firestore read/write or listener
        val signedIn = FamilySyncManager.ensureSignedIn(rootContext)
        if (!signedIn) {
            Log.e(APP_TAG, "Anonymous sign-in failed for family $activeFamilyCode")
            Toast.makeText(
                rootContext,
                "تعذّر الاتصال بالسحابة للمزامنة — تحقق من الإنترنت",
                Toast.LENGTH_SHORT
            ).show()
            return@LaunchedEffect
        }

        // 2. Pull ALL non-deleted recipes from server immediately (ignoring addedBy/uid/cursor)
        FamilySyncManager.fetchAllRecipesOnce(rootContext, activeFamilyCode)
            .onSuccess { initialRecipes ->
                upsertCloudRecipes(initialRecipes)
            }
            .onFailure { err ->
                Log.e(APP_TAG, "Initial recipe fetch failed for $activeFamilyCode", err)
                Toast.makeText(
                    rootContext,
                    "خطأ في تحميل وصفات العيلة: ${err.localizedMessage ?: "تحقق من الإنترنت"}",
                    Toast.LENGTH_SHORT
                ).show()
            }

        // 3. Attach real-time snapshot listener for live add/edit/delete & family members
        FamilySyncManager.startListening(
            context = rootContext,
            explicitFamilyCode = activeFamilyCode,
            onRecipesUpdated = { cloudTriples ->
                scope.launch {
                    upsertCloudRecipes(cloudTriples)
                }
            },
            onMembersUpdated = { members -> familyMembers = members },
            onRecipeRemoved = { removedId ->
                scope.launch {
                    val target = repository.getRecipeById(removedId)
                    if (target != null) {
                        repository.deleteRecipe(target)
                        if (selectedRecipe?.id == removedId) selectedRecipe = null
                    }
                }
            },
            onError = { err ->
                Log.e(APP_TAG, "Realtime sync error for $activeFamilyCode", err)
                Toast.makeText(
                    rootContext,
                    "خطأ في المزامنة: ${err.localizedMessage ?: "تحقق من الإنترنت"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    DisposableEffect(isOnboarded, activeFamilyCode) {
        onDispose { FamilySyncManager.stopListening() }
    }

    val filteredRecipes = remember(allRecipes, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allRecipes
        else allRecipes.filter { r ->
            r.title.contains(q, ignoreCase = true) ||
                r.ingredients.any { it.name.contains(q, ignoreCase = true) } ||
                (r.notes?.contains(q, ignoreCase = true) == true)
        }
    }

    BackHandler {
        if (selectedRecipe != null) {
            selectedRecipe = null
        } else if (currentTab != AppTab.HOME) {
            currentTab = AppTab.HOME
        }
    }

    Crossfade(targetState = showSplash, label = "splash") { splash ->
        if (splash) {
            SplashScreen(
                showStartButton = !isOnboarded || userRole.isBlank(),
                onStart = { showSplash = false }
            )
        } else if (!isOnboarded) {
            FamilyOnboardingScreen(
                onComplete = { enteredName, enteredCode ->
                    val normalizedCode = FamilySyncManager.sanitizeFamilyCode(enteredCode)
                    userName = enteredName
                    familyCode = normalizedCode
                    isOnboarded = true
                    Toast.makeText(rootContext, "أهلاً يا $enteredName!", Toast.LENGTH_SHORT).show()
                }
            )
        } else if (userRole.isBlank()) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    FamilySyncManager.setUserRole(rootContext, role)
                    userRole = role
                }
            )
        } else if (selectedRecipe != null) {
            RecipeDetailScreen(
                recipe = selectedRecipe!!,
                onEdit = { updated ->
                    val normalized = updated.copy(familyCode = activeFamilyCode)
                    selectedRecipe = normalized
                    scope.launch {
                        repository.updateRecipe(normalized)
                        FamilySyncManager.pushRecipe(rootContext, normalized)
                            .onFailure { err ->
                                Log.e(APP_TAG, "Failed to sync edited recipe ${normalized.id}", err)
                                Toast.makeText(
                                    rootContext,
                                    "تم الحفظ محلياً، لكن تعذّرت المزامنة: ${err.localizedMessage ?: "تحقق من الإنترنت"}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                    Toast.makeText(rootContext, "تم حفظ التعديلات", Toast.LENGTH_SHORT).show()
                },
                onDelete = { toDelete ->
                    scope.launch {
                        repository.deleteRecipe(toDelete)
                        FamilySyncManager.deleteRecipe(rootContext, toDelete.id)
                            .onFailure { err ->
                                Log.e(APP_TAG, "Failed to delete cloud recipe ${toDelete.id}", err)
                                Toast.makeText(
                                    rootContext,
                                    "تم المسح محلياً، لكن تعذّر مسحها من السحابة: ${err.localizedMessage ?: ""}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                    selectedRecipe = null
                },
                onFavoriteToggle = { fav ->
                    val toggled = fav.copy(isFavorite = !fav.isFavorite)
                    selectedRecipe = toggled
                    scope.launch { repository.updateRecipe(toggled) }
                    val msg = if (toggled.isFavorite) "تمت الإضافة للمفضلة ❤️" else "تمت الإزالة من المفضلة"
                    Toast.makeText(rootContext, msg, Toast.LENGTH_SHORT).show()
                },
                onBack = { selectedRecipe = null },
                allRecipes = allRecipes,
                onOpenRecipe = { linked -> selectedRecipe = linked }
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                when (currentTab) {
                    AppTab.HOME -> MainScreenContent(
                        filteredRecipes = filteredRecipes,
                        searchQuery = searchQuery,
                        onSearchChanged = { searchQuery = it },
                        onNavigateToAdd = { currentTab = AppTab.ADD },
                        onRecipeClick = { selectedRecipe = it },
                        navigateBackToHome = { currentTab = AppTab.HOME },
                        onOpenSettings = { currentTab = AppTab.MORE },
                        onOpenNotifications = { showNotificationsSheet = true },
                        userName = userName,
                        familyMemberCount = familyMembers.size,
                        totalRecipeCount = allRecipes.size,
                        favoriteCount = allRecipes.count { it.isFavorite },
                        hasUnreadNotifications = false,
                        onViewAll = { currentTab = AppTab.RECIPES },
                        onFavoriteToggle = { fav ->
                            scope.launch { repository.updateRecipe(fav.copy(isFavorite = !fav.isFavorite)) }
                        },
                        isMom = userRole == "mom"
                    )

                    AppTab.RECIPES -> RecipesListTab(
                        title = s.allRecipesTitle,
                        recipes = allRecipes,
                        emptyText = s.emptyRecipes,
                        onRecipeClick = { selectedRecipe = it },
                        onOpenSettings = { currentTab = AppTab.MORE },
                        onOpenNotifications = { showNotificationsSheet = true },
                        userName = userName,
                        onFavoriteToggle = { fav ->
                            scope.launch { repository.updateRecipe(fav.copy(isFavorite = !fav.isFavorite)) }
                        }
                    )

                    AppTab.ADD -> AddRecipeTab(
                        familyCode = activeFamilyCode,
                        geminiRepository = geminiRepository,
                        recorder = recorder,
                        isRecording = isRecording,
                        isPaused = isPaused,
                        elapsedSeconds = elapsedSeconds,
                        lastAudioPath = lastAudioPath,
                        currentLoadingMessage = currentLoadingMessage,
                        draftRefreshTick = draftRefreshTick,
                        autoStartNewPartTrigger = autoStartNewPartTrigger,
                        onAutoStartConsumed = { autoStartNewPartTrigger = 0 },
                        onDraftChanged = { draftRefreshTick += 1 },
                        onPickNextMessage = { pickNextLoadingMessage() },
                        onRecordingChange = { isRecording = it },
                        onPausedChange = { isPaused = it },
                        onResetTimer = { elapsedSeconds = 0 },
                        onAudioPathChange = { lastAudioPath = it },
                        onSaveRecipe = { recipe ->
                            val normalized = recipe.copy(familyCode = activeFamilyCode)
                            scope.launch {
                                if (userName.isNotBlank()) FamilySyncManager.setRecipeAuthor(rootContext, normalized.id, userName)
                                repository.insertRecipe(normalized)
                                selectedRecipe = normalized
                                FamilySyncManager.pushRecipe(rootContext, normalized)
                                    .onFailure { err ->
                                        Log.e(APP_TAG, "Failed to sync new recipe ${normalized.id}", err)
                                        Toast.makeText(
                                            rootContext,
                                            "اتحفظت محلياً، لكن تعذّر رفعها للعيلة: ${err.localizedMessage ?: "تحقق من الإنترنت"}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            }
                        }
                    )

                    AppTab.FAVORITES -> RecipesListTab(
                        title = s.favoritesTitle,
                        recipes = allRecipes.filter { it.isFavorite },
                        emptyText = s.emptyFavorites,
                        onRecipeClick = { selectedRecipe = it },
                        onOpenSettings = { currentTab = AppTab.MORE },
                        onOpenNotifications = { showNotificationsSheet = true },
                        userName = userName,
                        simpleList = true,
                        onFavoriteToggle = { fav ->
                            scope.launch { repository.updateRecipe(fav.copy(isFavorite = !fav.isFavorite)) }
                        }
                    )

                    AppTab.MORE -> MoreTab(
                        totalCount = allRecipes.size,
                        themeMode = themeMode,
                        onSelectThemeMode = onSelectThemeMode,
                        currentLanguage = currentLanguage,
                        onSelectLanguage = onSelectLanguage,
                        userName = userName,
                        familyCode = familyCode,
                        familyMembers = familyMembers,
                        onSignOut = {
                            val leavingName = userName
                            scope.launch {
                                if (leavingName.isNotBlank()) {
                                    FamilySyncManager.removeMember(rootContext, leavingName)
                                }
                                // Wipe local cached recipes & audio so a new family code starts 100% clean
                                // (Does NOT delete recipes from the old family on Firestore)
                                runCatching { repository.deleteAllRecipes() }
                                runCatching {
                                    java.io.File(rootContext.filesDir, "saved_recipes_audio").deleteRecursively()
                                }
                                selectedRecipe = null
                                familyMembers = emptyList()
                                familyCode = ""
                                userName = ""
                                userRole = ""
                                FamilySyncManager.signOut(rootContext)
                                isOnboarded = false
                            }
                        },
                        onRemoveMember = { memberName ->
                            scope.launch {
                                FamilySyncManager.removeMember(rootContext, memberName)
                                Toast.makeText(rootContext, "تمت إزالة $memberName من العيلة", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onBack = { currentTab = AppTab.HOME },
                        isMom = userRole == "mom",
                        onOpenNotifications = { showNotificationsSheet = true }
                    )
                }

                if ((isRecording || isPaused) && currentTab != AppTab.ADD) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { currentTab = AppTab.ADD },
                        color = c.glassSurfaceStrong,
                        shape = RoundedCornerShape(50),
                        shadowElevation = 4.dp,
                        border = BorderStroke(0.5.dp, c.recordingRed.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (isPaused) NadiaTheme.colors.textMuted else NadiaTheme.colors.recordingRed)
                            )
                            Text(
                                String.format(Locale.getDefault(), "%d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NadiaTheme.colors.textPrimary
                            )
                        }
                    }
                }

                run {
                    val navItems = remember(s) {
                        // Redesign v2: 3 slots only — Home, center +, Recipes.
                        // Favorites live on Home; More lives behind the gear.
                        listOf(
                            LiquidNavItem(AppTab.HOME.name, s.tabHome, AppTab.HOME.icon),
                            LiquidNavItem(AppTab.RECIPES.name, s.tabRecipes, AppTab.RECIPES.icon)
                        )
                    }
                    LiquidGlassBottomBar(
                        items = navItems,
                        selectedId = currentTab.name,
                        isAddSelected = currentTab == AppTab.ADD,
                        onItemSelected = { id ->
                            currentTab = AppTab.entries.firstOrNull { it.name == id } ?: AppTab.HOME
                        },
                        onAddClick = { currentTab = AppTab.ADD },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = NadiaTheme.colors.surface,
            contentColor = NadiaTheme.colors.textPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "إشعارات العيلة",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = NadiaTheme.colors.textPrimary
                )
                if (allRecipes.isEmpty()) {
                    Text(
                        text = "لسه مفيش وصفات جديدة في العيلة.",
                        fontSize = 14.sp,
                        color = NadiaTheme.colors.textSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    allRecipes.take(6).forEach { r ->
                        val author = FamilySyncManager.getRecipeAuthor(rootContext, r.id)
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showNotificationsSheet = false
                                    selectedRecipe = r
                                },
                            cornerRadius = 18.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(17.dp))
                                        .background(Brush.linearGradient(listOf(NadiaTheme.colors.accentSoft, NadiaTheme.colors.backgroundOrbSecondary))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = com.example.nadiarecipes.ui.screens.recipeEmoji(r.title), fontSize = 26.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = r.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NadiaTheme.colors.textPrimary
                                )
                                Text(
                                    text = if (author.isNotBlank()) "تمت الإضافة بواسطة $author" else s.recipesInBookFormat,
                                    fontSize = 12.sp,
                                    color = NadiaTheme.colors.textMuted
                                )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showReturnDraftDialog) {
        val totalSec = remember(draftRefreshTick) { DraftRecordingStore.totalSeconds(rootContext) }
        val formattedTime = String.format(Locale.getDefault(), "%d:%02d", totalSec / 60, totalSec % 60)
        val dc = NadiaTheme.colors
        AlertDialog(
            onDismissRequest = {
                pendingDraftDecision = false
                showReturnDraftDialog = false
                currentTab = AppTab.ADD
            },
            containerColor = dc.surface,
            titleContentColor = dc.textPrimary,
            textContentColor = dc.textSecondary,
            title = { Text("كمّل ولا نحفظ كده؟", fontWeight = FontWeight.Bold, color = dc.textPrimary) },
            text = { Text("سجّلت $formattedTime قبل ما تقفل البرنامج.", color = dc.textSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDraftDecision = false
                        showReturnDraftDialog = false
                        currentTab = AppTab.ADD
                        autoStartNewPartTrigger += 1
                    }
                ) {
                    Text("كمّل تسجيل", color = dc.accentDeep, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDraftDecision = false
                        showReturnDraftDialog = false
                        currentTab = AppTab.ADD
                        draftRefreshTick += 1
                    }
                ) {
                    Text("احفظ كده", color = dc.textSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun SplashScreen(
    showStartButton: Boolean = false,
    onStart: () -> Unit = {}
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            alpha.animateTo(1f, animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing))
        }
        scale.animateTo(1f, animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Smooth animated liquid-glass aurora backdrop on EVERY theme (Ocean / Light / Dark)
        LiquidGlassBackdrop(animated = true)

        Column(
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Gradient pot tile (redesign v2 splash)
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(44.dp))
                    .background(Brush.linearGradient(listOf(c.accent, c.accentDeep))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🍲", fontSize = 84.sp)
            }
            Text(
                text = s.appName,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = c.textPrimary
            )
            Text(
                text = s.splashSubtitle,
                fontSize = 21.sp,
                lineHeight = 32.sp,
                color = c.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            if (showStartButton) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(c.accent, c.accentDeep)))
                        .clickable(onClick = onStart)
                        .padding(horizontal = 44.dp, vertical = 17.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.startButton,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = c.onAccent
                    )
                }
            }
        }

        if (!showStartButton) CircularProgressIndicator(
            color = c.accent,
            trackColor = c.accent.copy(alpha = 0.16f),
            strokeWidth = 2.2.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 56.dp)
                .size(26.dp)
        )
    }
}

@Composable
private fun FloatingGlassBottomBar(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color.White.copy(alpha = 0.72f),
        shadowElevation = 0.dp,
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(listOf(Color.White.copy(0.95f), Color.White.copy(0.35f)))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val isAdd = tab == AppTab.ADD
                if (isAdd) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(NadiaTheme.colors.accentDeep)
                            .clickable { onTabSelected(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = tab.label,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) NadiaTheme.colors.accentDeep.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) NadiaTheme.colors.accentDeep else NadiaTheme.colors.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) NadiaTheme.colors.accentDeep else NadiaTheme.colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private enum class RecipeFilter { ALL, FAVORITES, VOICE }

@Composable
private fun RecipesListTab(
    title: String,
    recipes: List<Recipe>,
    emptyText: String,
    onRecipeClick: (Recipe) -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    userName: String = "",
    simpleList: Boolean = false,
    onFavoriteToggle: (Recipe) -> Unit = {}
) {
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(RecipeFilter.ALL) }

    val displayedRecipes = remember(recipes, query, filter) {
        val base = when (filter) {
            RecipeFilter.ALL -> recipes
            RecipeFilter.FAVORITES -> recipes.filter { it.isFavorite }
            RecipeFilter.VOICE -> recipes.filter { !it.audioFilePath.isNullOrBlank() }
        }
        val q = query.trim()
        if (q.isEmpty()) base
        else base.filter { r ->
            r.title.contains(q, ignoreCase = true) ||
                r.ingredients.any { it.name.contains(q, ignoreCase = true) } ||
                r.notes.contains(q, ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop(animated = true)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                            text = title,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${recipes.size} ${s.recipesInBookFormat}",
                            fontSize = 17.sp,
                            color = c.textSecondary
                        )
                    }
                    GlassSettingsButton(onClick = onOpenSettings)
                }
            }

            // Frosted Search Bar
            if (!simpleList) item {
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
                            .padding(horizontal = 16.dp),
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
                            if (query.isEmpty()) {
                                Text(
                                    text = s.searchPlaceholder,
                                    color = c.textMuted,
                                    fontSize = 19.sp
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = c.textPrimary,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(c.accent),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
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

            // Pill filter chips (الكل / المفضلة / بالصوت)
            if (!simpleList) item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        RecipeFilter.ALL to s.viewAll,
                        RecipeFilter.FAVORITES to s.favoritesTitle,
                        RecipeFilter.VOICE to s.voiceModeTab
                    ).forEach { (chipFilter, chipLabel) ->
                        val active = filter == chipFilter
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) c.accent else c.glassSurface)
                                .clickable { filter = chipFilter }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chipLabel,
                                color = if (active) c.onAccent else c.textSecondary,
                                fontSize = 16.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (displayedRecipes.isEmpty()) {
                item {
                    LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = if (simpleList) "⭐" else "🔍", fontSize = 44.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                            text = if (query.isNotBlank()) s.emptySearch
                            else if (filter == RecipeFilter.FAVORITES) s.emptyFavorites
                            else emptyText,
                            fontSize = 18.sp,
                            color = c.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(displayedRecipes, key = { it.id }) { recipe ->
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
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NadiaTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (selected) Brush.linearGradient(listOf(c.accent, c.accentDeep))
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) c.onAccent else c.textSecondary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreTab(
    totalCount: Int,
    themeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    userName: String = "",
    familyCode: String = "",
    familyMembers: List<String> = emptyList(),
    onSignOut: () -> Unit = {},
    onRemoveMember: (String) -> Unit = {},
    onBack: () -> Unit = {},
    isMom: Boolean = false,
    onOpenNotifications: () -> Unit = {}
) {
    val context = LocalContext.current
    val c = NadiaTheme.colors
    val s = LocalAppStrings.current
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    // Redesign v2: 3 themes only
    val themeOptions = listOf(
        Triple(AppThemeMode.OBSIDIAN, s.themeLantern, Color(0xFFF5B841)),
        Triple(AppThemeMode.PEARL, s.themeSpice, Color(0xFFC2410C)),
        Triple(AppThemeMode.SUNSET, s.themeAlexandria, Color(0xFF0E7490))
    )
    val currentThemeLabel = themeOptions.firstOrNull { it.first == themeMode }?.second ?: s.themeLantern

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FrostedCircularIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = c.textPrimary,
                    onClick = onBack
                )
                Text(
                    text = s.moreTitle,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = c.textPrimary
                )
            }

            // Settings grouped glass panel (Appearance + Language)
            LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Appearance row — themes live in a bottom sheet, not inline
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showThemeSheet = true }
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (themeMode.isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = null,
                            tint = c.accentDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.appearanceLabel, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                            Text(currentThemeLabel, fontSize = 16.sp, color = c.textMuted)
                        }
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(c.accent)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = s.chooseThemeTitle,
                            tint = c.textMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }


                    HairlineDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLanguageSheet = true }
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = c.accentDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.languageLabel, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                            Text(currentLanguage.nativeName, fontSize = 16.sp, color = c.textMuted)
                        }
                    }

                    HairlineDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenNotifications() }
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = c.accentDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            s.notificationsTitle,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = s.notificationsTitle,
                            tint = c.textMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Dedication — mom only (redesign v2)
            if (isMom) {
                LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Text(
                        text = s.dedicationShort,
                        fontSize = 19.sp,
                        lineHeight = 30.sp,
                        color = c.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                    )
                }
            }

            var showLogoutConfirm by remember { mutableStateOf(false) }
            var memberPendingRemoval by remember { mutableStateOf<String?>(null) }
            // Account, Family Invite & Live Members card (NO QR, 1-tap direct APK download link)
            LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (userName.isNotBlank()) "${s.greetingPrefix} $userName" else "حساب العيلة",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary
                            )
                            Text(
                                text = s.syncActiveSubtitle,
                                fontSize = 14.sp,
                                color = c.textMuted
                            )
                        }
                        IconButton(onClick = { showLogoutConfirm = true }) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "تسجيل الخروج", tint = c.textSecondary)
                        }
                    }

                    HairlineDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.familyCodeLabel, fontSize = 16.sp, color = c.textMuted)
                            Text(
                                text = familyCode.ifBlank { "-" },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary,
                                letterSpacing = 0.8.sp
                            )
                        }
                        IconButton(onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Family Code", familyCode))
                            Toast.makeText(context, "تم نسخ كود العيلة", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = c.accentDeep)
                        }
                    }

                    Button(
                        onClick = { shareFamilyInvite(context, familyCode, userName) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.accent,
                            contentColor = c.onAccent
                        )
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.sendInviteButton, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    if (familyMembers.isNotEmpty()) {
                        HairlineDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${s.familyMembersTitle} (${familyMembers.size})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textSecondary
                            )
                            familyMembers.forEach { member ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(c.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = member.trim().firstOrNull()?.toString() ?: "؟",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (c.isDark) c.accent else c.accentDeep
                                        )
                                    }
                                    Text(
                                        text = if (member == userName) "$member ${s.youSuffix}" else member,
                                        fontSize = 14.sp,
                                        color = c.textPrimary,
                                        fontWeight = if (member == userName) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (member != userName) {
                                        IconButton(
                                            onClick = { memberPendingRemoval = member },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "إزالة العضو",
                                                tint = c.recordingRed.copy(alpha = 0.85f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showLogoutConfirm) {
                AlertDialog(
                    onDismissRequest = { showLogoutConfirm = false },
                    containerColor = c.surface,
                    titleContentColor = c.textPrimary,
                    textContentColor = c.textSecondary,
                    title = { Text("هل تريد فعلاً تسجيل الخروج؟", fontWeight = FontWeight.Bold, color = c.textPrimary) },
                    text = { Text("اسمك هيتشال من قائمة أعضاء العيلة، وتقدر تدخل تاني في أي وقت بنفس الكود.", color = c.textSecondary) },
                    confirmButton = {
                        TextButton(onClick = {
                            showLogoutConfirm = false
                            onSignOut()
                        }) {
                            Text("أيوة، اخرج", color = HeartRed, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutConfirm = false }) {
                            Text("إلغاء", color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }

            if (memberPendingRemoval != null) {
                val target = memberPendingRemoval!!
                AlertDialog(
                    onDismissRequest = { memberPendingRemoval = null },
                    containerColor = c.surface,
                    titleContentColor = c.textPrimary,
                    textContentColor = c.textSecondary,
                    title = { Text("إزالة «$target»؟", fontWeight = FontWeight.Bold, color = c.textPrimary) },
                    text = { Text("الاسم هيتشال من قائمة أعضاء العيلة فوراً.", color = c.textSecondary) },
                    confirmButton = {
                        TextButton(onClick = {
                            memberPendingRemoval = null
                            onRemoveMember(target)
                        }) {
                            Text("إزالة", color = HeartRed, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { memberPendingRemoval = null }) {
                            Text("إلغاء", color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${s.versionPrefix} ${com.example.nadiarecipes.BuildConfig.VERSION_NAME}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = c.textMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showThemeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            containerColor = c.surface,
            contentColor = c.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = s.chooseThemeTitle,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary
                )
                Text(
                    text = s.appIconAutoHint,
                    fontSize = 12.sp,
                    color = c.textMuted,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )
                themeOptions.forEachIndexed { idx, (mode, label, swatchColor) ->
                    val active = themeMode == mode
                    val secondaryColor = when (mode) {
                        AppThemeMode.PEARL -> Color(0xFFE79A00)
                        AppThemeMode.SUNSET -> Color(0xFFF27059)
                        AppThemeMode.OBSIDIAN -> Color(0xFFD94F7A)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) c.accentSoft else Color.Transparent)
                            .clickable {
                                onSelectThemeMode(mode)
                                showThemeSheet = false
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(swatchColor, secondaryColor)))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = label,
                            fontSize = 19.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = c.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (active) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = c.accentDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (idx < themeOptions.lastIndex) {
                        HairlineDivider(modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            containerColor = c.surface,
            contentColor = c.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = s.chooseLanguageTitle,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                AppLanguage.entries.forEachIndexed { idx, lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectLanguage(lang)
                                showLanguageSheet = false
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.nativeName,
                            fontSize = 19.sp,
                            fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Medium,
                            color = c.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (lang == currentLanguage) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = c.accentDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (idx < AppLanguage.entries.lastIndex) {
                        HairlineDivider(modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private fun switchLauncherIcon(context: Context, mode: AppThemeMode) {
    val pm = context.packageManager
    val pkg = context.packageName
    val aliases = mapOf(
        AppThemeMode.SUNSET to ComponentName(pkg, "$pkg.MainActivitySunset"),
        AppThemeMode.PEARL to ComponentName(pkg, "$pkg.MainActivityLight"),
        AppThemeMode.OBSIDIAN to ComponentName(pkg, "$pkg.MainActivityDark")
    )
    val legacyAliases = emptyList<ComponentName>()
    runCatching {
        aliases.forEach { (m, comp) ->
            val state = if (m == mode) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(comp, state, PackageManager.DONT_KILL_APP)
        }
        legacyAliases.forEach { comp ->
            pm.setComponentEnabledSetting(
                comp,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}

@Composable
private fun AddRecipeTab(
    familyCode: String,
    geminiRepository: GeminiRepository,
    recorder: AudioRecorderHelper,
    isRecording: Boolean,
    isPaused: Boolean,
    elapsedSeconds: Int,
    lastAudioPath: String?,
    currentLoadingMessage: String,
    draftRefreshTick: Int,
    autoStartNewPartTrigger: Int,
    onAutoStartConsumed: () -> Unit,
    onDraftChanged: () -> Unit,
    onPickNextMessage: () -> Unit,
    onRecordingChange: (Boolean) -> Unit,
    onPausedChange: (Boolean) -> Unit,
    onResetTimer: () -> Unit,
    onAudioPathChange: (String?) -> Unit,
    onSaveRecipe: (Recipe) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isVoiceMode by remember { mutableStateOf(true) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var previewRecipe by remember { mutableStateOf<Recipe?>(null) }
    var freeText by remember { mutableStateOf("") }
    var showOverwriteDraftDialog by remember { mutableStateOf(false) }

    val draftParts = remember(draftRefreshTick, isRecording, isPaused) {
        DraftRecordingStore.parts(context).filter { it.exists() && it.length() > 0L }
    }
    val hasDraft = draftParts.isNotEmpty()
    val draftTotalSeconds = remember(draftParts) {
        DraftRecordingStore.totalSeconds(context)
    }

    // Sequential multi-part MediaPlayer for WhatsApp-style draft bar
    var draftPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isDraftPlaying by remember { mutableStateOf(false) }
    var draftPlayPartIndex by remember { mutableStateOf(0) }
    var draftPlayPosMs by remember { mutableStateOf(0L) }
    val draftPartDurations = remember(draftParts) {
        draftParts.map { DraftRecordingStore.fileDurationMs(it) }
    }

    fun stopDraftPlayback() {
        try {
            draftPlayer?.stop()
            draftPlayer?.release()
        } catch (_: Exception) {}
        draftPlayer = null
        isDraftPlaying = false
        draftPlayPartIndex = 0
        draftPlayPosMs = 0L
    }

    fun playDraftPart(index: Int) {
        if (index !in draftParts.indices) {
            stopDraftPlayback()
            return
        }
        try {
            draftPlayer?.stop()
            draftPlayer?.release()
        } catch (_: Exception) {}
        draftPlayPartIndex = index
        draftPlayer = MediaPlayer().apply {
            try {
                setDataSource(context, Uri.fromFile(draftParts[index]))
                setOnPreparedListener {
                    it.start()
                    isDraftPlaying = true
                }
                setOnCompletionListener {
                    if (index + 1 < draftParts.size) {
                        playDraftPart(index + 1)
                    } else {
                        stopDraftPlayback()
                    }
                }
                prepareAsync()
            } catch (_: Exception) {
                stopDraftPlayback()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopDraftPlayback() }
    }

    LaunchedEffect(isDraftPlaying, draftPlayPartIndex) {
        while (isDraftPlaying) {
            val priorMs = draftPartDurations.take(draftPlayPartIndex).sum()
            val curMs = try { draftPlayer?.currentPosition?.toLong() ?: 0L } catch (_: Exception) { 0L }
            draftPlayPosMs = priorMs + curMs
            delay(250L)
        }
    }

    val listener = remember {
        object : AudioRecorderHelper.OnRecordingListener {
            override fun onRecordingStarted(audioFile: File) {
                onAudioPathChange(audioFile.absolutePath)
                onRecordingChange(true)
                onPausedChange(false)
                onResetTimer()
                errorMessage = null
            }

            override fun onRecordingStopped(audioFile: File) {
                onRecordingChange(false)
                onPausedChange(false)
                val allValidParts = DraftRecordingStore.parts(context)
                    .filter { it.exists() && it.length() > 1024L }
                val filesToAnalyze = if (allValidParts.isNotEmpty()) {
                    allValidParts
                } else if (audioFile.exists() && audioFile.length() > 1024L) {
                    listOf(audioFile)
                } else {
                    emptyList()
                }

                if (filesToAnalyze.isNotEmpty()) {
                    onPickNextMessage()
                    isAnalyzing = true
                    errorMessage = null
                    scope.launch {
                        when (val res = geminiRepository.processAudioPartsToRecipe(filesToAnalyze)) {
                            is GeminiRepository.Result.Success -> {
                                val permanentAudioPath = persistRecipeAudio(context, filesToAnalyze.last())
                                val recipe = mapToRecipe(res.recipe, permanentAudioPath, familyCode)
                                val isValidRecipe = recipe.ingredients.isNotEmpty() || recipe.steps.isNotEmpty()
                                if (!isValidRecipe) {
                                    errorMessage = "لا توجد مقادير أو خطوات في التسجيل — جربي تسجيل تاني وتحكي المقادير أو الخطوات."
                                    previewRecipe = null
                                } else {
                                    DraftRecordingStore.clearDraft(context)
                                    onDraftChanged()
                                    previewRecipe = recipe
                                }
                            }
                            is GeminiRepository.Result.Error -> {
                                // Keep draft safely so user can retry without losing their voice note
                                onDraftChanged()
                                errorMessage = res.message
                            }
                        }
                        isAnalyzing = false
                    }
                } else {
                    audioFile.delete()
                    errorMessage = "التسجيل قصير جداً أو فشل الحفظ — حاول تاني."
                }
            }

            override fun onError(message: String) {
                onRecordingChange(false)
                onPausedChange(false)
                errorMessage = message
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            stopDraftPlayback()
            recorder.startRecordingToFile(DraftRecordingStore.newPartFile(context), listener)
        } else {
            errorMessage = "محتاجين إذن الميكروفون عشان نسجل صوت ماما"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
.background(NadiaTheme.colors.background)
    ) {
        LiquidGlassBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    s.addRecipeTitle,
                    fontSize = 34.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NadiaTheme.colors.textPrimary
                )
                Text(
                    text = s.addSubtitle,
                    fontSize = 21.sp,
                    lineHeight = 30.sp,
                    color = NadiaTheme.colors.textSecondary
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(999.dp),
                color = NadiaTheme.colors.glassSurface,
                border = BorderStroke(0.6.dp, NadiaTheme.colors.glassBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ModePill(
                        label = "🎙️ " + s.voiceModeTab,
                        selected = isVoiceMode,
                        onClick = { isVoiceMode = true },
                        modifier = Modifier.weight(1f)
                    )
                    ModePill(
                        label = "✍️ " + s.writeModeTab,
                        selected = !isVoiceMode,
                        onClick = {
                            if (isVoiceMode) onPickNextMessage()
                            isVoiceMode = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            LaunchedEffect(autoStartNewPartTrigger) {
                if (autoStartNewPartTrigger > 0) {
                    onAutoStartConsumed()
                    if (!isRecording) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            stopDraftPlayback()
                            recorder.startRecordingToFile(DraftRecordingStore.newPartFile(context), listener)
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                }
            }

            if (isVoiceMode) {
                if (hasDraft && !isRecording && !isPaused && !isAnalyzing) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = NadiaTheme.colors.glassSurfaceStrong,
                        border = BorderStroke(0.75.dp, NadiaTheme.colors.accent.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        "مسودة تسجيل",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NadiaTheme.colors.textPrimary
                                    )
                                    val displaySec = if (isDraftPlaying) (draftPlayPosMs / 1000L).toInt() else draftTotalSeconds
                                    val timeStr = String.format(Locale.getDefault(), "%d:%02d", displaySec / 60, displaySec % 60)
                                    val safeDraftSec = maxOf(draftTotalSeconds, elapsedSeconds)
                                    val totalStr = String.format(Locale.getDefault(), "%d:%02d", safeDraftSec / 60, safeDraftSec % 60)
                                    Text(
                                        if (isDraftPlaying) "$timeStr / $totalStr" else totalStr,
                                        fontSize = 13.sp,
                                        color = NadiaTheme.colors.textSecondary
                                    )
                                    if (draftParts.size > 1) {
                                        Text(
                                            "${draftParts.size} مقاطع",
                                            fontSize = 11.sp,
                                            color = NadiaTheme.colors.textSecondary
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (isDraftPlaying) stopDraftPlayback()
                                            else playDraftPart(0)
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(NadiaTheme.colors.accentSoft)
                                    ) {
                                        Icon(
                                            if (isDraftPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = "تشغيل",
                                            tint = NadiaTheme.colors.accentDeep
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            stopDraftPlayback()
                                            DraftRecordingStore.clearDraft(context)
                                            onDraftChanged()
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(HeartRed.copy(alpha = 0.12f))
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "حذف المسودة",
                                            tint = HeartRed
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            stopDraftPlayback()
                                            recorder.startRecordingToFile(DraftRecordingStore.newPartFile(context), listener)
                                        } else {
                                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("كمّل تسجيل", color = NadiaTheme.colors.textPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Button(
                                    enabled = !isAnalyzing,
                                    onClick = {
                                        stopDraftPlayback()
                                        val filesToSend = DraftRecordingStore.parts(context).filter { it.exists() && it.length() > 0L }
                                        if (filesToSend.isEmpty()) {
                                            errorMessage = "مفيش تسجيل محفوظ للتحليل."
                                            return@Button
                                        }
                                        onPickNextMessage()
                                        isAnalyzing = true
                                        errorMessage = null
                                        scope.launch {
                                            when (val res = geminiRepository.processAudioPartsToRecipe(filesToSend)) {
                                                is GeminiRepository.Result.Success -> {
                                                    val permanentAudioPath = persistRecipeAudio(context, filesToSend.last())
                                                    val recipe = mapToRecipe(res.recipe, permanentAudioPath, familyCode)
                                                    val isValidRecipe = recipe.ingredients.isNotEmpty() || recipe.steps.isNotEmpty()
                                                    if (!isValidRecipe) {
                                                        errorMessage = "لا توجد مقادير أو خطوات في التسجيل — جربي تسجيل تاني وتحكي المقادير أو الخطوات."
                                                        previewRecipe = null
                                                    } else {
                                                        DraftRecordingStore.clearDraft(context)
                                                        onDraftChanged()
                                                        previewRecipe = recipe
                                                    }
                                                }
                                                is GeminiRepository.Result.Error -> {
                                                    errorMessage = res.message
                                                }
                                            }
                                            isAnalyzing = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NadiaTheme.colors.accent,
                                        contentColor = NadiaTheme.colors.onAccent
                                    )
                                ) {
                                    Text("تحليل الوصفة", color = NadiaTheme.colors.onAccent, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                if (showOverwriteDraftDialog) {
                    AlertDialog(
                        onDismissRequest = { showOverwriteDraftDialog = false },
                        containerColor = NadiaTheme.colors.surface,
                        titleContentColor = NadiaTheme.colors.textPrimary,
                        textContentColor = NadiaTheme.colors.textSecondary,
                        title = { Text("عندك تسجيل محفوظ", fontWeight = FontWeight.Bold, color = NadiaTheme.colors.textPrimary) },
                        text = { Text("تسجّل جديد وتلغي القديم؟", color = NadiaTheme.colors.textSecondary) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showOverwriteDraftDialog = false
                                    stopDraftPlayback()
                                    DraftRecordingStore.clearDraft(context)
                                    onDraftChanged()
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        recorder.startRecordingToFile(DraftRecordingStore.newPartFile(context), listener)
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            ) {
                                Text("سجّل جديد", color = HeartRed, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showOverwriteDraftDialog = false }) {
                                Text("إلغاء", color = NadiaTheme.colors.textPrimary)
                            }
                        }
                    )
                }

                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    strong = true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val haptics = LocalHapticFeedback.current
                        var amplitudes by remember { mutableStateOf(List(28) { 0.14f }) }
                        LaunchedEffect(isRecording, isPaused) {
                            if (isRecording && !isPaused) {
                                while (true) {
                                    val norm = (recorder.getMaxAmplitude() / 18000f).coerceIn(0.10f, 1f)
                                    amplitudes = amplitudes.drop(1) + norm
                                    delay(65)
                                }
                            } else {
                                amplitudes = List(28) { index ->
                                    0.25f + 0.55f * kotlin.math.abs(kotlin.math.sin(index * 1.7f))
                                }
                            }
                        }
                        fun toggleRecording() {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (!isAnalyzing) {
                                if (isRecording && !isPaused) {
                                    recorder.stopRecording(listener)
                                } else if (!isRecording) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasDraft) {
                                        showOverwriteDraftDialog = true
                                    } else if (granted) {
                                        stopDraftPlayback()
                                        recorder.startRecordingToFile(DraftRecordingStore.newPartFile(context), listener)
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        if (isRecording && !isPaused) {
                                            listOf(Color(0xFFFDA4AF), Color(0xFFDC2626))
                                        } else {
                                            listOf(NadiaTheme.colors.accentSecondary, NadiaTheme.colors.accent)
                                        }
                                    )
                                )
                                .border(4.dp, NadiaTheme.colors.glassBorder, CircleShape)
                                .clickable(enabled = !isAnalyzing) { toggleRecording() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isRecording && !isPaused) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = if (isRecording) s.stopAndSaveButton else s.startRecordingButton,
                                tint = Color.White,
                                modifier = Modifier.size(58.dp)
                            )
                        }
                        Text(
                            String.format(Locale.getDefault(), "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isRecording && !isPaused) NadiaTheme.colors.recordingRed else NadiaTheme.colors.textPrimary
                        )
                        Text(
                            if (isRecording && !isPaused) s.recordingPromptActive
                            else if (isPaused) s.recordingPromptPaused
                            else s.recordingPromptIdle,
                            fontSize = 19.sp,
                            lineHeight = 28.sp,
                            color = NadiaTheme.colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                        VoiceWaveform(
                            amplitudes = amplitudes,
                            color = NadiaTheme.colors.accent,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isPaused) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val resumed = recorder.resumeRecording()
                                        if (resumed) {
                                            onPausedChange(false)
                                        } else {
                                            onRecordingChange(false)
                                            onPausedChange(false)
                                            onResetTimer()
                                            errorMessage = "تعذر تكملة التسجيل — ابدأ تسجيل جديد."
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NadiaTheme.colors.accent,
                                        contentColor = NadiaTheme.colors.onAccent
                                    )
                                ) {
                                    Text("تكملة", color = NadiaTheme.colors.onAccent, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        onPausedChange(false)
                                        recorder.stopRecording(listener)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = HeartRed)
                                ) {
                                    Text("إيقاف", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        recorder.cancelRecording()
                                        onRecordingChange(false)
                                        onPausedChange(false)
                                        onResetTimer()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeutralGray)
                                ) {
                                    Text("إلغاء", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(62.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.linearGradient(
                                            if (isRecording) {
                                                listOf(Color(0xFFFDA4AF), Color(0xFFDC2626))
                                            } else {
                                                listOf(NadiaTheme.colors.accent, NadiaTheme.colors.accentSecondary)
                                            }
                                        )
                                    )
                                    .clickable(enabled = !isAnalyzing) { toggleRecording() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isRecording) s.stopAndSaveButton else s.organizeAndSaveButton,
                                    color = if (isRecording) Color.White else NadiaTheme.colors.onAccent,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = NadiaTheme.colors.glassSurfaceStrong,
                    border = BorderStroke(0.6.dp, NadiaTheme.colors.glassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            currentLoadingMessage,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NadiaTheme.colors.textPrimary
                        )
                        OutlinedTextField(
                            value = freeText,
                            onValueChange = { freeText = it },
                            placeholder = {
                                Text(s.writeRecipeHint, color = NadiaTheme.colors.textMuted, fontSize = 19.sp)
                            },
                            textStyle = LocalTextStyle.current.copy(
                                color = NadiaTheme.colors.textPrimary,
                                fontSize = 19.sp,
                                lineHeight = 30.sp
                            ),
                            minLines = 8,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = NadiaTheme.colors.textPrimary,
                                unfocusedTextColor = NadiaTheme.colors.textPrimary,
                                cursorColor = NadiaTheme.colors.accent,
                                focusedContainerColor = NadiaTheme.colors.surface,
                                unfocusedContainerColor = NadiaTheme.colors.surface.copy(alpha = 0.85f),
                                focusedBorderColor = NadiaTheme.colors.accent,
                                unfocusedBorderColor = NadiaTheme.colors.divider
                            )
                        )
                        Button(
                            onClick = {
                                if (freeText.isBlank()) {
                                    errorMessage = "اكتب الوصفة الأول."
                                } else {
                                    onPickNextMessage()
                                    isAnalyzing = true
                                    errorMessage = null
                                    scope.launch {
                                        val result = parseFreeTextWithGemini(freeText.trim(), familyCode)
                                        result.onSuccess { r ->
                                            val isValidRecipe = r.ingredients.isNotEmpty() || r.steps.isNotEmpty()
                                            if (!isValidRecipe) {
                                                errorMessage = "لا توجد مقادير أو خطوات واضحة في الوصفة — جربي تاني."
                                                previewRecipe = null
                                            } else {
                                                previewRecipe = r
                                            }
                                        }.onFailure { err ->
                                            errorMessage = err.message ?: "فشل تحويل الوصفة."
                                        }
                                        isAnalyzing = false
                                    }
                                }
                            },
                            enabled = !isAnalyzing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NadiaTheme.colors.accent,
                                contentColor = NadiaTheme.colors.onAccent
                            )
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NadiaTheme.colors.onAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.organizeAndSaveButton, color = NadiaTheme.colors.onAccent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (isAnalyzing) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    strong = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = NadiaTheme.colors.accentDeep,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = currentLoadingMessage,
                            color = NadiaTheme.colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFEBEE).copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, HeartRed.copy(alpha = 0.4f))
                ) {
                    Text(
                        errorMessage!!,
                        color = Color(0xFFB71C1C),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            previewRecipe?.let { draft ->
                var editableTitle by remember(draft.id, draft.title) { mutableStateOf(draft.title) }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = NadiaTheme.colors.glassSurfaceStrong,
                    border = BorderStroke(0.6.dp, NadiaTheme.colors.glassBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "اسم الأكلة (مستخرج من كلامك — عدّليه لو تحبي)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NadiaTheme.colors.textPrimary
                        )
                        OutlinedTextField(
                            value = editableTitle,
                            onValueChange = { editableTitle = it },
                            textStyle = LocalTextStyle.current.copy(
                                color = NadiaTheme.colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = NadiaTheme.colors.textPrimary,
                                unfocusedTextColor = NadiaTheme.colors.textPrimary,
                                cursorColor = NadiaTheme.colors.accentDeep,
                                focusedContainerColor = NadiaTheme.colors.surface,
                                unfocusedContainerColor = NadiaTheme.colors.surface.copy(alpha = 0.85f),
                                focusedBorderColor = NadiaTheme.colors.accentDeep,
                                unfocusedBorderColor = NadiaTheme.colors.divider
                            )
                        )
                        Text(
                            "المكونات: ${draft.ingredients.size} صنف • الخطوات: ${draft.steps.size} خطوة",
                            fontSize = 13.sp,
                            color = NadiaTheme.colors.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        if (draft.ingredients.isNotEmpty()) {
                            Text(
                                draft.ingredients.joinToString(" • ") { it.name },
                                fontSize = 13.sp,
                                color = NadiaTheme.colors.textPrimary
                            )
                        }
                        Button(
                            onClick = {
                                val finalRecipe = draft.copy(
                                    title = editableTitle.trim().ifBlank { draft.title },
                                    audioFilePath = draft.audioFilePath ?: lastAudioPath
                                )
                                previewRecipe = null
                                freeText = ""
                                onPickNextMessage()
                                onSaveRecipe(finalRecipe)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NadiaTheme.colors.accent,
                                contentColor = NadiaTheme.colors.onAccent
                            )
                        ) {
                            Text("حفظ وفتح الوصفة", color = NadiaTheme.colors.onAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun mapToRecipe(map: Map<String, Any>, audioPath: String?, familyCode: String): Recipe {
    val title = (map["title"] as? String)?.takeIf { it.isNotBlank() } ?: "وصفة جديدة"
    val transcript = (map["transcript"] as? String) ?: ""
    val notes = (map["notes"] as? String) ?: ""
    val rawIngs = map["ingredients"] as? List<*> ?: emptyList<Any>()
    val ingredients = rawIngs.mapNotNull { item ->
        when (item) {
            is Ingredient -> item
            is Map<*, *> -> Ingredient(
                name = (item["name"] as? String)?.ifBlank { "مكون" } ?: return@mapNotNull null,
                amount = (item["amount"] ?: item["quantity"])?.toString()?.ifBlank { "غير محدد" } ?: "غير محدد",
                unit = item["unit"]?.toString()?.ifBlank { "غير محدد" } ?: "غير محدد",
                grams = (item["grams"] as? Number)?.toInt()
            )
            is String -> Ingredient(name = item, amount = "غير محدد", unit = "غير محدد")
            else -> null
        }
    }
    val rawSteps = map["steps"] as? List<*> ?: emptyList<Any>()
    val steps = rawSteps.mapIndexedNotNull { idx, item ->
        when (item) {
            is Step -> item
            is String -> Step(order = idx + 1, description = item)
            is Map<*, *> -> Step(
                order = (item["order"] as? Number)?.toInt() ?: (idx + 1),
                description = item["description"]?.toString() ?: return@mapIndexedNotNull null
            )
            else -> null
        }
    }
    return Recipe(
        id = UUID.randomUUID().toString(),
        title = title,
        ingredients = ingredients,
        steps = steps,
        transcript = transcript,
        notes = notes,
        audioFilePath = audioPath,
        familyCode = FamilySyncManager.sanitizeFamilyCode(familyCode)
    )
}


private fun persistRecipeAudio(context: Context, sourceFile: File): String? {
    if (!sourceFile.exists() || sourceFile.length() <= 0L) return null
    return try {
        val permDir = File(context.filesDir, "saved_recipes_audio").apply { mkdirs() }
        val destFile = File(permDir, "recipe_${System.currentTimeMillis()}.m4a")
        sourceFile.copyTo(destFile, overwrite = true)
        destFile.absolutePath
    } catch (_: Exception) {
        sourceFile.absolutePath
    }
}

private suspend fun parseFreeTextWithGemini(rawText: String, familyCode: String): kotlin.Result<Recipe> =
    withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                return@withContext kotlin.Result.failure(Exception("Missing Gemini API key"))
            }
            val prompt = "Extract Egyptian recipe as strict JSON only (no markdown, no code blocks, no extra text): {\"title\":\"\",\"ingredients\":[{\"name\":\"\",\"amount\":\"\",\"unit\":\"\",\"grams\":null}],\"steps\":[\"\"],\"transcript\":\"\",\"notes\":\"\"}. Extract EXACTLY: the dish title mentioned, split ALL mixed sentences into separate ingredients AND steps, break steps into small atomic actions, capture all cooking tips/timings/heat levels/serving notes in notes. Use 'غير محدد' ONLY when quantity truly not mentioned. Text:\n$rawText"
            val bodyJson = JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    )
                )
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("responseMimeType", "application/json")
                        .put("temperature", 0.2)
                )
            val client = OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build()

            val models = listOf("gemini-3.5-flash-lite", "gemini-3.5-flash")
            var lastError = "السيرفر عليه ضغط لحظي، جرّب تاني بعد ثواني."
            for (model in models) {
                val req = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                val resp = client.newCall(req).execute()
                val respStr = resp.body?.string() ?: ""
                if (resp.isSuccessful) {
                    var textOut = JSONObject(respStr)
                        .getJSONArray("candidates").getJSONObject(0)
                        .getJSONObject("content").getJSONArray("parts")
                        .getJSONObject(0).getString("text").trim()
                    textOut = textOut.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                    val parsed = JSONObject(textOut)
                    val ingsArr = parsed.optJSONArray("ingredients") ?: JSONArray()
                    val ingredients = (0 until ingsArr.length()).map { i ->
                        val obj = ingsArr.getJSONObject(i)
                        Ingredient(
                            name = obj.optString("name", "مكون"),
                            amount = obj.optString("amount", "غير محدد").ifBlank { "غير محدد" },
                            unit = obj.optString("unit", "غير محدد").ifBlank { "غير محدد" },
                            grams = if (obj.isNull("grams")) null else obj.optInt("grams")
                        )
                    }
                    val stepsArr = parsed.optJSONArray("steps") ?: JSONArray()
                    val steps = (0 until stepsArr.length()).map { i ->
                        Step(order = i + 1, description = stepsArr.optString(i, ""))
                    }.filter { it.description.isNotBlank() }
                    return@withContext kotlin.Result.success(
                        Recipe(
                            id = UUID.randomUUID().toString(),
                            title = parsed.optString("title", "وصفة جديدة").ifBlank { "وصفة جديدة" },
                            ingredients = ingredients,
                            steps = steps,
                            transcript = parsed.optString("transcript", rawText),
                            notes = parsed.optString("notes", ""),
                            audioFilePath = null,
                            familyCode = FamilySyncManager.sanitizeFamilyCode(familyCode)
                        )
                    )
                } else {
                    val lower = respStr.lowercase()
                    if (resp.code == 503 || lower.contains("high demand") || lower.contains("overloaded")) {
                        lastError = "السيرفر عليه ضغط لحظي، جرّب تاني بعد ثواني."
                        continue
                    } else {
                        return@withContext kotlin.Result.failure(Exception("فشل الترتيب (HTTP ${resp.code})"))
                    }
                }
            }
            kotlin.Result.failure(Exception(lastError))
        } catch (e: Exception) {
            kotlin.Result.failure(Exception("فشل الترتيب: ${e.message}"))
        }
    }
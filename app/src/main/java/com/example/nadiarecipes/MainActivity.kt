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
import com.example.nadiarecipes.ui.components.DishSketch
import com.example.nadiarecipes.ui.components.RecipeArtwork
import com.example.nadiarecipes.ui.components.RecordingBlob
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
import com.example.nadiarecipes.data.image.RecipeImageManager
import com.example.nadiarecipes.data.repository.RecipeRepository
import com.example.nadiarecipes.data.sync.CloudRecipe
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
        // Reconcile launcher icon with the saved theme on every start, so devices
        // that ended up with two enabled aliases (old bug) get cleaned up.
        switchLauncherIcon(
            applicationContext,
            AppThemeMode.fromKey(prefs.getString("theme_mode", "sunset"))
        )
        setContent {
            var themeMode by remember {
                mutableStateOf(AppThemeMode.fromKey(prefs.getString("theme_mode", "sunset")))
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
    suspend fun upsertCloudRecipes(cloudRecipes: List<CloudRecipe>) {
        for (cloud in cloudRecipes) {
            val cloudRecipe = cloud.recipe
            val chunkCount = cloud.audioChunkCount
            val addedBy = cloud.addedBy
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

            // Dish image: keep the local one, download the family's newer one,
            // and never let a cloud copy without an image wipe a local image.
            val localImage = existing?.imageFilePath
                ?.takeIf { java.io.File(it).exists() }
            val downloadedImage = if (
                cloud.imageChunkCount > 0 &&
                (localImage == null || cloud.imageUpdatedAt > (existing?.imageUpdatedAt ?: 0L))
            ) {
                FamilySyncManager.ensureLocalImage(rootContext, cloudRecipe.id, cloud.imageChunkCount)
            } else null
            val mergedImagePath = downloadedImage ?: localImage
            val merged = cloudRecipe.copy(
                familyCode = activeFamilyCode,
                audioFilePath = localAudio,
                isFavorite = existing?.isFavorite ?: false,
                createdAt = existing?.createdAt?.takeIf { it > 0L } ?: cloudRecipe.createdAt,
                imageFilePath = mergedImagePath,
                imageStatus = when {
                    mergedImagePath != null -> RecipeImageManager.STATUS_READY
                    cloud.imageChunkCount > 0 -> RecipeImageManager.STATUS_FAILED
                    else -> existing?.imageStatus ?: RecipeImageManager.STATUS_NONE
                },
                imageUpdatedAt = when {
                    downloadedImage != null -> cloud.imageUpdatedAt
                    mergedImagePath != null -> existing?.imageUpdatedAt ?: cloud.imageUpdatedAt
                    cloud.imageChunkCount > 0 -> System.currentTimeMillis()
                    else -> existing?.imageUpdatedAt ?: 0L
                }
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
                existing.imageFilePath != merged.imageFilePath ||
                existing.imageStatus != merged.imageStatus ||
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

    // Generate dish images in the background for any recipe still missing one
    // (freshly saved recipes and older recipes from before this feature).
    LaunchedEffect(allRecipes) {
        for (recipe in allRecipes) {
            if (!RecipeImageManager.hasReadyImage(recipe)) {
                RecipeImageManager.enqueue(rootContext, repository, recipe)
            }
        }
        // Keep an open recipe page in sync when its image (or anything) updates.
        selectedRecipe?.let { open ->
            allRecipes.firstOrNull { it.id == open.id }?.let { fresh ->
                if (fresh != open) selectedRecipe = fresh
            }
        }
    }

    // Opening a recipe retries a missing/failed image (throttled in the manager).
    LaunchedEffect(selectedRecipe?.id) {
        selectedRecipe?.let { recipe ->
            if (!RecipeImageManager.hasReadyImage(recipe)) {
                RecipeImageManager.enqueue(rootContext, repository, recipe)
            }
        }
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
                    val titleChanged = selectedRecipe?.title != updated.title
                    val normalized = updated.copy(
                        familyCode = activeFamilyCode,
                        imageFilePath = if (titleChanged) null else updated.imageFilePath,
                        imageStatus = if (titleChanged) RecipeImageManager.STATUS_NONE else updated.imageStatus,
                        imageUpdatedAt = if (titleChanged) 0L else updated.imageUpdatedAt
                    )
                    selectedRecipe = normalized
                    scope.launch {
                        repository.updateRecipe(normalized)
                        if (titleChanged) {
                            RecipeImageManager.enqueue(rootContext, repository, normalized, force = true)
                        }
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
                onOpenRecipe = { linked -> selectedRecipe = linked },
                onRetryDishImage = { r ->
                    RecipeImageManager.enqueue(rootContext, repository, r, force = true)
                }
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
                        onBack = { currentTab = AppTab.HOME },
                        userName = userName,
                        onFavoriteToggle = { fav ->
                            scope.launch { repository.updateRecipe(fav.copy(isFavorite = !fav.isFavorite)) }
                        }
                    )

                    AppTab.ADD -> AddRecipeTab(
                        familyCode = activeFamilyCode,
                        language = currentLanguage,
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
                        onBack = { currentTab = AppTab.HOME },
                        onSaveRecipe = { recipe ->
                            val normalized = recipe.copy(familyCode = activeFamilyCode)
                            scope.launch {
                                if (userName.isNotBlank()) FamilySyncManager.setRecipeAuthor(rootContext, normalized.id, userName)
                                repository.insertRecipe(normalized)
                                selectedRecipe = normalized
                                RecipeImageManager.enqueue(rootContext, repository, normalized, force = true)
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
                                runCatching {
                                    java.io.File(rootContext.filesDir, "recipe_images").deleteRecursively()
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
                            LiquidNavItem(AppTab.HOME.name, s.tabHome, AppTab.HOME.icon, "🏠"),
                            LiquidNavItem(AppTab.RECIPES.name, s.tabRecipes, AppTab.RECIPES.icon, "📖")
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
                    text = s.notificationsTitle,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = NadiaTheme.colors.textPrimary
                )
                if (allRecipes.isEmpty()) {
                    Text(
                        text = s.noNotificationsText,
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
                                    RecipeArtwork(recipe = r, modifier = Modifier.size(44.dp))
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
            Text(
                text = s.appName,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = c.textPrimary,
                textAlign = TextAlign.Center
            )
            if (showStartButton) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(c.accent, c.accentDeep)))
                        .clickable(onClick = onStart)
                        .padding(horizontal = 44.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.startButton,
                        fontSize = 19.sp,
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
    onBack: () -> Unit = {},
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FrostedCircularIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = s.tabHome,
                        tint = c.textPrimary,
                        onClick = onBack
                    )
                    Text(
                        text = s.tabRecipes,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    GlassSettingsButton(onClick = onOpenSettings)
                }
            }

            // Frosted Search Bar
            if (!simpleList) item {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    cornerRadius = 999.dp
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

            // Underline filters (v13): الكل / المفضلة
            if (!simpleList) item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    listOf(
                        RecipeFilter.ALL to s.viewAll,
                        RecipeFilter.FAVORITES to s.favoritesTitle
                    ).forEach { (chipFilter, chipLabel) ->
                        val active = filter == chipFilter
                        Column(
                            modifier = Modifier
                                .clickable { filter = chipFilter }
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = chipLabel,
                                color = if (active) c.textPrimary else c.textMuted,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) c.accent else Color.Transparent)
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
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) c.textPrimary else c.textMuted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) c.accent else Color.Transparent)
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
    var openSection by remember { mutableStateOf<String?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var memberPendingRemoval by remember { mutableStateOf<String?>(null) }

    // v13: 2 dark + 2 light themes, in design order
    val themeOptions = listOf(
        Triple(AppThemeMode.FAMILY_SUNSET, s.themeSunset, listOf(Color(0xFFFF7A5E), Color(0xFFFF2E7E))),
        Triple(AppThemeMode.OBSIDIAN, s.themeLantern, listOf(Color(0xFF3B1166), Color(0xFFD4A24E))),
        Triple(AppThemeMode.SUNSET, s.themeAlexandria, listOf(Color(0xFFBFE6F5), Color(0xFF2EC8E6))),
        Triple(AppThemeMode.PEARL, s.themeSpice, listOf(Color(0xFFFBE9D2), Color(0xFFE86A3C)))
    )
    val currentThemeLabel = themeOptions.firstOrNull { it.first == themeMode }?.second ?: s.themeSunset

    @Composable
    fun OptionCard(
        id: String,
        title: String,
        current: String,
        content: @Composable () -> Unit
    ) {
        val open = openSection == id
        LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
            Column(modifier = Modifier.padding(horizontal = 17.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openSection = if (open) null else id }
                        .padding(vertical = 19.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = c.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (current.isNotBlank()) {
                        Text(text = current, fontSize = 14.5.sp, color = c.textMuted, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (open) "⌃" else "⌄",
                        fontSize = 18.sp,
                        color = c.textMuted
                    )
                }
                if (open) {
                    content()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop(animated = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FrostedCircularIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = s.tabHome,
                    tint = c.textPrimary,
                    onClick = onBack
                )
                Text(
                    text = s.moreTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = c.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            OptionCard("theme", s.appearanceLabel, currentThemeLabel) {
                themeOptions.forEach { (mode, label, swatch) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectThemeMode(mode) }
                            .padding(vertical = 14.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(swatch))
                                .border(1.dp, c.divider, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(13.dp))
                        Text(
                            text = label,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (mode.isDark) s.darkMode else s.lightMode,
                            fontSize = 13.sp,
                            color = c.textMuted,
                            modifier = Modifier.weight(1f)
                        )
                        if (mode == themeMode) {
                            Text(text = "✓", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = c.accent)
                        }
                    }
                }
            }

            OptionCard("lang", s.languageLabel, currentLanguage.nativeName) {
                AppLanguage.entries.forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLanguage(lang) }
                            .padding(vertical = 14.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.nativeName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (lang == currentLanguage) {
                            Text(text = "✓", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = c.accent)
                        }
                    }
                }
            }

            OptionCard("code", s.familyCodeLabel, familyCode.ifBlank { "-" }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = s.codeLabel, fontSize = 16.5.sp, color = c.textPrimary, modifier = Modifier.weight(1f))
                    Text(
                        text = familyCode.ifBlank { "-" },
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = c.textPrimary
                    )
                }
                HairlineDivider()
                Text(
                    text = s.copyCode,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Family Code", familyCode))
                            Toast.makeText(context, s.copyCode + " ✓", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 14.dp, horizontal = 4.dp)
                )
                Text(
                    text = s.shareCodeLabel,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { shareFamilyInvite(context, familyCode, userName) }
                        .padding(vertical = 14.dp, horizontal = 4.dp)
                )
            }

            OptionCard(
                "members",
                s.familyMembersTitle,
                if (familyMembers.isNotEmpty()) "${familyMembers.size}" else ""
            ) {
                if (familyMembers.isEmpty()) {
                    Text(
                        text = userName,
                        fontSize = 16.5.sp,
                        color = c.textPrimary,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 2.dp)
                    )
                } else {
                    familyMembers.forEach { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = member,
                                fontSize = 16.5.sp,
                                color = c.textPrimary,
                                fontWeight = if (member == userName) FontWeight.ExtraBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (member == userName) {
                                Text(text = s.youSuffix, fontSize = 14.sp, color = c.textMuted)
                            } else {
                                IconButton(
                                    onClick = { memberPendingRemoval = member },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = member,
                                        tint = c.recordingRed.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        HairlineDivider()
                    }
                }
            }

            LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Text(
                    text = s.logoutTitle,
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFF5E7A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLogoutConfirm = true }
                        .padding(horizontal = 17.dp, vertical = 19.dp)
                )
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = c.surface,
            titleContentColor = c.textPrimary,
            textContentColor = c.textSecondary,
            title = { Text(s.logoutTitle, fontWeight = FontWeight.Bold, color = c.textPrimary) },
            text = { Text(s.logoutConfirmMessage, color = c.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    onSignOut()
                }) {
                    Text(s.logoutConfirmButton, color = HeartRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(s.cancelButton, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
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
            title = { Text(target, fontWeight = FontWeight.Bold, color = c.textPrimary) },
            text = { Text(s.familyMembersTitle, color = c.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    memberPendingRemoval = null
                    onRemoveMember(target)
                }) {
                    Text(s.yesDeleteButton, color = HeartRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { memberPendingRemoval = null }) {
                    Text(s.cancelButton, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

private fun switchLauncherIcon(context: Context, mode: AppThemeMode) {
    val pm = context.packageManager
    val pkg = context.packageName
    val targetName = when (mode) {
        AppThemeMode.FAMILY_SUNSET -> "MainActivitySunset"
        AppThemeMode.OBSIDIAN -> "MainActivityDark"
        AppThemeMode.SUNSET -> "MainActivityLight"
        AppThemeMode.PEARL -> "MainActivityTerracotta"
    }
    val allAliases = listOf(
        "MainActivityTerracotta",
        "MainActivitySage",
        "MainActivityEspresso",
        "MainActivityLavender",
        "MainActivityEmerald",
        "MainActivitySunset",
        "MainActivityLight",
        "MainActivityDark"
    )
    // Enable the target first so the launcher never has zero icons,
    // then disable every other alias. Each component is isolated in its
    // own runCatching so one failure cannot leave duplicates behind.
    runCatching {
        pm.setComponentEnabledSetting(
            ComponentName(pkg, "$pkg.$targetName"),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
    }
    allAliases.filter { it != targetName }.forEach { aliasName ->
        runCatching {
            pm.setComponentEnabledSetting(
                ComponentName(pkg, "$pkg.$aliasName"),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}

@Composable
private fun AddRecipeTab(
    familyCode: String,
    language: AppLanguage,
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
    onBack: () -> Unit = {},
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

    val listener = remember(language, familyCode) {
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
                        when (val res = geminiRepository.processAudioPartsToRecipe(filesToAnalyze, language)) {
                            is GeminiRepository.Result.Success -> {
                                if (isExplicitlyNotRecipe(res.recipe)) {
                                    errorMessage = s.notRecipeText
                                    previewRecipe = null
                                } else {
                                    val recipeDraft = mapToRecipe(res.recipe, null, familyCode, language)
                                    val isValidRecipe = recipeDraft.ingredients.isNotEmpty() || recipeDraft.steps.isNotEmpty()
                                    if (!isValidRecipe) {
                                        errorMessage = s.notRecipeText
                                        previewRecipe = null
                                    } else {
                                        val permanentAudioPath = persistRecipeAudio(context, filesToAnalyze.last())
                                        DraftRecordingStore.clearDraft(context)
                                        onDraftChanged()
                                        previewRecipe = recipeDraft.copy(audioFilePath = permanentAudioPath)
                                    }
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FrostedCircularIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = s.tabHome,
                    tint = NadiaTheme.colors.textPrimary,
                    onClick = onBack
                )
                Text(
                    s.addRecipeTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NadiaTheme.colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                ModePill(
                    label = s.voiceModeTab,
                    selected = isVoiceMode,
                    onClick = { isVoiceMode = true },
                    modifier = Modifier.width(110.dp)
                )
                Spacer(modifier = Modifier.width(26.dp))
                ModePill(
                    label = s.writeModeTab,
                    selected = !isVoiceMode,
                    onClick = {
                        if (isVoiceMode) onPickNextMessage()
                        isVoiceMode = false
                    },
                    modifier = Modifier.width(110.dp)
                )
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
                                            when (val res = geminiRepository.processAudioPartsToRecipe(filesToSend, language)) {
                                                is GeminiRepository.Result.Success -> {
                                                    if (isExplicitlyNotRecipe(res.recipe)) {
                                                        errorMessage = s.notRecipeText
                                                        previewRecipe = null
                                                    } else {
                                                        val recipeDraft = mapToRecipe(res.recipe, null, familyCode, language)
                                                        val isValidRecipe = recipeDraft.ingredients.isNotEmpty() || recipeDraft.steps.isNotEmpty()
                                                        if (!isValidRecipe) {
                                                            errorMessage = s.notRecipeText
                                                            previewRecipe = null
                                                        } else {
                                                            val permanentAudioPath = persistRecipeAudio(context, filesToSend.last())
                                                            DraftRecordingStore.clearDraft(context)
                                                            onDraftChanged()
                                                            previewRecipe = recipeDraft.copy(audioFilePath = permanentAudioPath)
                                                        }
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
                    cornerRadius = 26.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val haptics = LocalHapticFeedback.current
                        var amplitudes by remember { mutableStateOf(List(31) { 0.14f }) }
                        LaunchedEffect(isRecording, isPaused) {
                            if (isRecording && !isPaused) {
                                while (true) {
                                    val norm = (recorder.getMaxAmplitude() / 18000f).coerceIn(0.10f, 1f)
                                    amplitudes = amplitudes.drop(1) + norm
                                    delay(65)
                                }
                            } else {
                                amplitudes = List(31) { 0.14f }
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
                        RecordingBlob(
                            level = amplitudes.lastOrNull() ?: 0f,
                            isRecording = isRecording && !isPaused,
                            onClick = { if (!isAnalyzing) toggleRecording() }
                        )
                        VoiceWaveform(
                            amplitudes = amplitudes,
                            color = NadiaTheme.colors.accent,
                            modifier = Modifier.fillMaxWidth(0.82f)
                        )
                        Text(
                            text = if (isAnalyzing) currentLoadingMessage
                            else if (isRecording && !isPaused) s.recordingPromptActive
                            else if (isPaused) s.recordingPromptPaused
                            else s.readyListen,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NadiaTheme.colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            String.format(Locale.getDefault(), "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NadiaTheme.colors.textMuted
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
                                            listOf(NadiaTheme.colors.accentDeep, NadiaTheme.colors.accent)
                                        )
                                    )
                                    .clickable(enabled = !isAnalyzing) { toggleRecording() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isRecording) s.stopAndSaveButton else s.startRecordingButton,
                                    color = if (isRecording) Color.White else NadiaTheme.colors.onAccent,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            } else {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (freeText.isEmpty()) {
                                Text(
                                    text = s.writeRecipeHint,
                                    color = NadiaTheme.colors.textMuted,
                                    fontSize = 21.sp,
                                    lineHeight = 38.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                            BasicTextField(
                                value = freeText,
                                onValueChange = { freeText = it },
                                textStyle = TextStyle(
                                    color = NadiaTheme.colors.textPrimary,
                                    fontSize = 21.sp,
                                    lineHeight = 38.sp,
                                    textAlign = TextAlign.Center
                                ),
                                cursorBrush = SolidColor(NadiaTheme.colors.accent),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (isAnalyzing) {
                            Text(
                                text = currentLoadingMessage,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NadiaTheme.colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                        Button(
                            onClick = {
                                if (freeText.isBlank()) {
                                    errorMessage = "اكتب الوصفة الأول."
                                } else {
                                    onPickNextMessage()
                                    isAnalyzing = true
                                    errorMessage = null
                                    scope.launch {
                                        val result = parseFreeTextWithGemini(freeText.trim(), familyCode, language)
                                        result.onSuccess { r ->
                                            val isValidRecipe = r.ingredients.isNotEmpty() || r.steps.isNotEmpty()
                                            if (!isValidRecipe) {
                                                errorMessage = s.notRecipeText
                                                previewRecipe = null
                                            } else {
                                                previewRecipe = r
                                            }
                                        }.onFailure { err ->
                                            errorMessage = if (err is NotRecipeException) {
                                                s.notRecipeText
                                            } else {
                                                err.message ?: "فشل تحويل الوصفة."
                                            }
                                            if (err is NotRecipeException) previewRecipe = null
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
                            Text(s.organizeAndSaveButton, color = NadiaTheme.colors.onAccent, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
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

private class NotRecipeException : Exception("NOT_RECIPE")

private fun isExplicitlyNotRecipe(map: Map<String, Any>): Boolean {
    val value = map["isRecipe"] ?: return false
    return value == false || (value is String && value.equals("false", ignoreCase = true))
}

/** (defaultTitle, defaultIngredientName, unspecified) in the UI language. */
private fun recipeDefaults(language: AppLanguage): Triple<String, String, String> = when (language) {
    AppLanguage.AR -> Triple("وصفة جديدة", "مكون", "غير محدد")
    AppLanguage.EN -> Triple("New recipe", "Ingredient", "Not specified")
    AppLanguage.DE -> Triple("Neues Rezept", "Zutat", "Nicht angegeben")
    AppLanguage.RU -> Triple("Новый рецепт", "Ингредиент", "Не указано")
}

private fun mapToRecipe(
    map: Map<String, Any>,
    audioPath: String?,
    familyCode: String,
    language: AppLanguage
): Recipe {
    val (defaultTitle, defaultIngredient, unspecified) = recipeDefaults(language)
    val title = (map["title"] as? String)?.takeIf { it.isNotBlank() } ?: defaultTitle
    val transcript = (map["transcript"] as? String) ?: ""
    val notes = (map["notes"] as? String) ?: ""
    val rawIngs = map["ingredients"] as? List<*> ?: emptyList<Any>()
    val ingredients = rawIngs.mapNotNull { item ->
        when (item) {
            is Ingredient -> item
            is Map<*, *> -> Ingredient(
                name = (item["name"] as? String)?.ifBlank { defaultIngredient } ?: return@mapNotNull null,
                amount = (item["amount"] ?: item["quantity"])?.toString()?.ifBlank { unspecified } ?: unspecified,
                unit = item["unit"]?.toString()?.ifBlank { unspecified } ?: unspecified,
                grams = (item["grams"] as? Number)?.toInt()
            )
            is String -> Ingredient(name = item, amount = unspecified, unit = unspecified)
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

private suspend fun parseFreeTextWithGemini(
    rawText: String,
    familyCode: String,
    language: AppLanguage
): kotlin.Result<Recipe> =
    withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                return@withContext kotlin.Result.failure(Exception("Missing Gemini API key"))
            }
            val languageName = when (language) {
                AppLanguage.AR -> "Arabic"
                AppLanguage.EN -> "English"
                AppLanguage.DE -> "German (Deutsch)"
                AppLanguage.RU -> "Russian (Русский)"
            }
            val (defaultTitle, defaultIngredient, unspecified) = recipeDefaults(language)
            val prompt = "Extract a food recipe as strict JSON only (no markdown, no code blocks, no extra text): " +
                "{\"isRecipe\":true,\"rejectionReason\":\"\",\"title\":\"\"," +
                "\"ingredients\":[{\"name\":\"\",\"amount\":\"\",\"unit\":\"\",\"grams\":null}]," +
                "\"steps\":[\"\"],\"transcript\":\"\",\"notes\":\"\"}. " +
                "FIRST decide isRecipe: true ONLY if the text is actually about preparing a food or drink dish " +
                "(ingredients and/or cooking steps). If it is not a food recipe (general chat, news, a story, " +
                "anything unrelated to cooking), set isRecipe=false, put a short rejectionReason in $languageName, " +
                "set title=\"\", ingredients=[], steps=[], notes=\"\", and NEVER invent a dish, ingredients or steps. " +
                "If isRecipe=true: title, every ingredient name/amount/unit, every step and notes MUST all be written " +
                "in $languageName only (translate them if the source text is in another language). Extract EXACTLY: " +
                "the dish title mentioned, split ALL mixed sentences into separate ingredients AND steps, break steps " +
                "into small atomic actions, capture all cooking tips/timings/heat levels/serving notes in notes. " +
                "Use '$unspecified' ONLY when a quantity or unit is truly not mentioned. " +
                "transcript must be the user's original text copied verbatim in its original language, " +
                "never translated or rewritten. Text:\n$rawText"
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
                    if (parsed.has("isRecipe") && !parsed.optBoolean("isRecipe", true)) {
                        return@withContext kotlin.Result.failure(NotRecipeException())
                    }
                    val ingsArr = parsed.optJSONArray("ingredients") ?: JSONArray()
                    val ingredients = (0 until ingsArr.length()).map { i ->
                        val obj = ingsArr.getJSONObject(i)
                        Ingredient(
                            name = obj.optString("name", "").ifBlank { defaultIngredient },
                            amount = obj.optString("amount", "").ifBlank { unspecified },
                            unit = obj.optString("unit", "").ifBlank { unspecified },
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
                            title = parsed.optString("title", "").ifBlank { defaultTitle },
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
package com.example.nadiarecipes.data.sync

import android.content.Context
import android.util.Base64
import android.util.Log
import com.example.nadiarecipes.data.model.Ingredient
import com.example.nadiarecipes.data.model.Recipe
import com.example.nadiarecipes.data.model.Step
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Result of trying to join/enter a family with a username and family code.
 */
data class CloudRecipe(
    val recipe: Recipe,
    val audioChunkCount: Int,
    val addedBy: String,
    val imageChunkCount: Int = 0,
    val imageUpdatedAt: Long = 0L
)

sealed class JoinFamilyResult {
    data class Success(val userName: String, val familyCode: String) : JoinFamilyResult()
    data class UsernameTaken(val userName: String) : JoinFamilyResult()
    data class Error(val message: String) : JoinFamilyResult()
}

/**
 * Always-on, 100% FREE Spark-plan family sync using ONLY Cloud Firestore + Anonymous Auth.
 * - NO hardcoded default family code inside the app
 * - Unique usernames per family (like Instagram), tied to device Firebase Auth UID
 * - Real-time family members list (families/{familyCode}/members/{nameKey})
 * - Real-time two-way sync: add, edit, AND delete propagate automatically
 * - Voice recordings (.m4a) chunked in Base64 (~450 KB) under audioChunks/ and cached offline
 */
object FamilySyncManager {
    private const val TAG = "FamilySyncManager"
    private const val PREFS_NAME = "nadia_prefs"
    private const val KEY_FAMILY_CODE = "family_code"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_ONBOARDED = "family_onboarded"
    private const val KEY_USER_ROLE = "user_role"

    const val DIRECT_DOWNLOAD_URL =
        "https://github.com/zs01ea01-maker/NadiaRecipes/releases/latest/download/NadiaRecipes.apk"

    private const val CHUNK_SIZE_BYTES = 450 * 1024
    private const val MAX_AUDIO_BYTES = 12 * 1024 * 1024
    private const val MAX_IMAGE_BYTES = 4 * 1024 * 1024

    private var recipesListener: ListenerRegistration? = null
    private var membersListener: ListenerRegistration? = null

    fun isFirebaseAvailable(context: Context): Boolean {
        return try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    fun isOnboarded(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasName = !prefs.getString(KEY_USER_NAME, "").isNullOrBlank()
        val hasCode = !prefs.getString(KEY_FAMILY_CODE, "").isNullOrBlank()
        return prefs.getBoolean(KEY_ONBOARDED, false) && hasName && hasCode
    }

    fun getUserName(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_NAME, "")
            ?.trim()
            .orEmpty()
    }

    fun getFamilyCode(context: Context): String {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FAMILY_CODE, "")
            .orEmpty()
        return sanitizeFamilyCode(raw)
    }

    fun saveAccount(context: Context, userName: String, familyCode: String) {
        val cleanName = userName.trim()
        val cleanCode = sanitizeFamilyCode(familyCode)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_NAME, cleanName)
            .putString(KEY_FAMILY_CODE, cleanCode)
            .putBoolean(KEY_ONBOARDED, true)
            .apply()
    }

    /** Family role chosen in the redesign v2 role screen: "mom", "dad", "sib" or "other". */
    fun getUserRole(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_ROLE, "")
            ?.trim()
            .orEmpty()
    }

    fun setUserRole(context: Context, role: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_ROLE, role.trim())
            .apply()
    }

    private const val AUTHORS_PREFS = "recipe_authors_v1"

    fun setRecipeAuthor(context: Context, recipeId: String, author: String) {
        val clean = author.trim()
        if (recipeId.isBlank() || clean.isBlank()) return
        context.getSharedPreferences(AUTHORS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(recipeId, clean)
            .apply()
    }

    fun getRecipeAuthor(context: Context, recipeId: String): String {
        if (recipeId.isBlank()) return ""
        return context.getSharedPreferences(AUTHORS_PREFS, Context.MODE_PRIVATE)
            .getString(recipeId, "")
            ?.trim()
            .orEmpty()
    }

    /** Removes a member document from Firestore immediately (used on logout & cleanup). */
    suspend fun removeMember(context: Context, memberName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val familyCode = getFamilyCode(context)
            val key = usernameKey(memberName)
            if (familyCode.isBlank() || key.isBlank() || !isFirebaseAvailable(context)) {
                return@withContext Result.success(Unit)
            }
            if (!ensureSignedIn(context)) {
                return@withContext Result.failure(IllegalStateException("Auth unavailable"))
            }
            try {
                FirebaseFirestore.getInstance()
                    .collection("families")
                    .document(familyCode)
                    .collection("members")
                    .document(key)
                    .delete()
                    .await()
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "removeMember failed for $memberName", e)
                Result.failure(e)
            }
        }

    fun signOut(context: Context) {
        stopListening()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ONBOARDED, false)
            .remove(KEY_FAMILY_CODE)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_ROLE)
            .apply()
    }

    /**
     * Normalizes family codes identically on onboarding and every Firestore/Room read & write:
     * - Converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits to ASCII (0-9)
     * - Trims, uppercases (Locale.ROOT), and removes spaces, hyphens, and punctuation
     */
    fun sanitizeFamilyCode(raw: String): String {
        val asciiDigits = buildString(raw.length) {
            for (ch in raw) {
                when (ch) {
                    in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                    in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                    else -> append(ch)
                }
            }
        }
        return asciiDigits
            .trim()
            .uppercase(Locale.ROOT)
            .replace(Regex("[^A-Z0-9]"), "")
    }

    /** Normalized document key for checking unique usernames inside a family. */
    fun usernameKey(raw: String): String {
        return raw.trim().lowercase().replace(Regex("\\s+"), "_")
    }

    suspend fun ensureSignedIn(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable(context)) return@withContext false
        return@withContext try {
            val auth = FirebaseAuth.getInstance()
            if (auth.currentUser == null) {
                auth.signInAnonymously().await()
            }
            auth.currentUser != null
        } catch (e: Exception) {
            Log.e(TAG, "Anonymous sign-in failed", e)
            false
        }
    }

    private fun currentUid(): String? {
        return try {
            FirebaseAuth.getInstance().currentUser?.uid
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Checks whether the requested username is already taken by a DIFFERENT device
     * inside the same family code. If free (or owned by this same device), claims it.
     */
    suspend fun joinFamily(
        context: Context,
        rawName: String,
        rawCode: String
    ): JoinFamilyResult = withContext(Dispatchers.IO) {
        val cleanName = rawName.trim()
        val cleanCode = sanitizeFamilyCode(rawCode)

        if (cleanName.isEmpty()) {
            return@withContext JoinFamilyResult.Error("اكتب الاسم الأول")
        }
        if (cleanCode.length < 4) {
            return@withContext JoinFamilyResult.Error("كود العيلة لازم يكون 4 حروف أو أرقام على الأقل")
        }

        if (!isFirebaseAvailable(context)) {
            saveAccount(context, cleanName, cleanCode)
            return@withContext JoinFamilyResult.Success(cleanName, cleanCode)
        }

        if (!ensureSignedIn(context)) {
            return@withContext JoinFamilyResult.Error("تعذّر الاتصال بالسحابة، تأكد من الإنترنت")
        }

        val uid = currentUid()
            ?: return@withContext JoinFamilyResult.Error("تعذّر تسجيل الدخول، جرّب تاني")

        try {
            val memberKey = usernameKey(cleanName)
            val memberRef = FirebaseFirestore.getInstance()
                .collection("families")
                .document(cleanCode)
                .collection("members")
                .document(memberKey)

            val snap = memberRef.get().await()
            if (snap.exists()) {
                val existingUid = snap.getString("uid")
                if (!existingUid.isNullOrBlank() && existingUid != uid) {
                    return@withContext JoinFamilyResult.UsernameTaken(cleanName)
                }
            }

            memberRef.set(
                hashMapOf(
                    "name" to cleanName,
                    "nameKey" to memberKey,
                    "uid" to uid,
                    "joinedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            ).await()

            saveAccount(context, cleanName, cleanCode)
            JoinFamilyResult.Success(cleanName, cleanCode)
        } catch (e: Exception) {
            Log.e(TAG, "joinFamily failed", e)
            JoinFamilyResult.Error("تعذّر الدخول، تأكد من الإنترنت وحاول تاني")
        }
    }

    suspend fun pushRecipe(context: Context, recipe: Recipe): Result<Unit> =
        withContext(Dispatchers.IO) {
            val familyCode = getFamilyCode(context).ifBlank { sanitizeFamilyCode(recipe.familyCode) }
            if (!isFirebaseAvailable(context)) {
                return@withContext Result.success(Unit)
            }
            if (familyCode.isBlank()) {
                val err = IllegalStateException("Family code is empty; cannot push recipe ${recipe.id}")
                Log.e(TAG, err.message ?: "Family code is empty")
                return@withContext Result.failure(err)
            }
            if (!ensureSignedIn(context)) {
                val err = IllegalStateException("Firebase auth unavailable")
                Log.e(TAG, "pushRecipe auth failed for ${recipe.id}")
                return@withContext Result.failure(err)
            }

            try {
                val addedBy = getRecipeAuthor(context, recipe.id).ifBlank { getUserName(context) }
                if (addedBy.isNotBlank()) setRecipeAuthor(context, recipe.id, addedBy)
                val db = FirebaseFirestore.getInstance()
                val recipeRef = db.collection("families")
                    .document(familyCode)
                    .collection("recipes")
                    .document(recipe.id)

                var audioChunkCount = 0
                val localPath = recipe.audioFilePath
                if (!localPath.isNullOrBlank()) {
                    val file = File(localPath)
                    if (file.exists() && file.length() in 1L..MAX_AUDIO_BYTES.toLong()) {
                        val bytes = file.readBytes()
                        val chunks = bytes.toList().chunked(CHUNK_SIZE_BYTES)
                        val chunksCol = recipeRef.collection("audioChunks")

                        chunks.forEachIndexed { idx, chunk ->
                            val b64 = Base64.encodeToString(chunk.toByteArray(), Base64.NO_WRAP)
                            chunksCol.document(idx.toString())
                                .set(hashMapOf("index" to idx, "data" to b64))
                                .await()
                        }
                        audioChunkCount = chunks.size
                    }
                }

                var imageChunkCount = 0
                val imagePath = recipe.imageFilePath
                if (!imagePath.isNullOrBlank()) {
                    val imageFile = File(imagePath)
                    if (imageFile.exists() && imageFile.length() in 1L..MAX_IMAGE_BYTES.toLong()) {
                        val bytes = imageFile.readBytes()
                        val chunks = bytes.toList().chunked(CHUNK_SIZE_BYTES)
                        val chunksCol = recipeRef.collection("imageChunks")
                        chunks.forEachIndexed { idx, chunk ->
                            val b64 = Base64.encodeToString(chunk.toByteArray(), Base64.NO_WRAP)
                            chunksCol.document(idx.toString())
                                .set(hashMapOf("index" to idx, "data" to b64))
                                .await()
                        }
                        imageChunkCount = chunks.size
                    }
                }

                val data = hashMapOf<String, Any?>(
                    "id" to recipe.id,
                    "title" to recipe.title,
                    "ingredients" to recipe.ingredients.map {
                        hashMapOf("name" to it.name, "amount" to it.amount, "unit" to it.unit)
                    },
                    "steps" to recipe.steps.map {
                        hashMapOf("order" to it.order, "description" to it.description)
                    },
                    "transcript" to recipe.transcript,
                    "notes" to recipe.notes,
                    "familyCode" to familyCode,
                    "addedBy" to addedBy,
                    "audioChunkCount" to audioChunkCount,
                    // Only written when this device actually holds the image, so a
                    // family member editing without the image never wipes it.
                    "imageChunkCount" to imageChunkCount.takeIf { it > 0 },
                    "imageUpdatedAt" to recipe.imageUpdatedAt.takeIf { imageChunkCount > 0 },
                    "createdAt" to recipe.createdAt,
                    "deleted" to false,
                    "updatedAt" to System.currentTimeMillis()
                )

                data.entries.removeAll { it.value == null }
                recipeRef.set(data, SetOptions.merge()).await()
                Log.i(TAG, "Pushed recipe ${recipe.id} to families/$familyCode/recipes")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to push recipe ${recipe.id} to families/$familyCode/recipes", e)
                Result.failure(e)
            }
        }

    suspend fun deleteRecipe(context: Context, recipeId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val familyCode = getFamilyCode(context)
            if (!isFirebaseAvailable(context)) {
                return@withContext Result.success(Unit)
            }
            if (familyCode.isBlank()) {
                val err = IllegalStateException("Family code is empty; cannot delete recipe $recipeId")
                Log.e(TAG, err.message ?: "Family code is empty")
                return@withContext Result.failure(err)
            }
            if (!ensureSignedIn(context)) {
                val err = IllegalStateException("Firebase auth unavailable")
                Log.e(TAG, "deleteRecipe auth failed for $recipeId")
                return@withContext Result.failure(err)
            }

            try {
                val recipeRef = FirebaseFirestore.getInstance()
                    .collection("families")
                    .document(familyCode)
                    .collection("recipes")
                    .document(recipeId)

                for (collection in listOf("audioChunks", "imageChunks")) {
                    try {
                        val chunks = recipeRef.collection(collection).get().await()
                        for (doc in chunks.documents) {
                            doc.reference.delete().await()
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed clearing $collection for $recipeId", e)
                    }
                }

                recipeRef.delete().await()
                Log.i(TAG, "Deleted recipe $recipeId from families/$familyCode/recipes")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete recipe $recipeId from families/$familyCode/recipes", e)
                Result.failure(e)
            }
        }

    suspend fun pushAllLocalRecipes(context: Context, recipes: List<Recipe>): Int {
        var uploaded = 0
        for (recipe in recipes) {
            if (pushRecipe(context, recipe).isSuccess) {
                uploaded++
            }
        }
        return uploaded
    }

    suspend fun ensureLocalAudio(context: Context, recipeId: String, audioChunkCount: Int): String? =
        withContext(Dispatchers.IO) {
            val familyCode = getFamilyCode(context)
            if (familyCode.isBlank() || audioChunkCount <= 0 || !isFirebaseAvailable(context)) {
                return@withContext null
            }
            val dir = File(context.filesDir, "saved_recipes_audio").apply { mkdirs() }
            val localFile = File(dir, "cloud_$recipeId.m4a")
            if (localFile.exists() && localFile.length() > 0L) {
                return@withContext localFile.absolutePath
            }
            return@withContext try {
                if (!ensureSignedIn(context)) return@withContext null
                val snap = FirebaseFirestore.getInstance()
                    .collection("families")
                    .document(familyCode)
                    .collection("recipes")
                    .document(recipeId)
                    .collection("audioChunks")
                    .get()
                    .await()

                val ordered = snap.documents
                    .sortedBy { it.getLong("index")?.toInt() ?: it.id.toIntOrNull() ?: 0 }

                if (ordered.isEmpty()) return@withContext null

                localFile.outputStream().use { out ->
                    for (doc in ordered) {
                        val b64 = doc.getString("data") ?: continue
                        out.write(Base64.decode(b64, Base64.NO_WRAP))
                    }
                }
                localFile.absolutePath
            } catch (e: Exception) {
                Log.e(TAG, "Audio download failed for $recipeId", e)
                null
            }
        }

    suspend fun ensureLocalImage(context: Context, recipeId: String, imageChunkCount: Int): String? =
        withContext(Dispatchers.IO) {
            val familyCode = getFamilyCode(context)
            if (familyCode.isBlank() || imageChunkCount <= 0 || !isFirebaseAvailable(context)) {
                return@withContext null
            }
            val dir = File(context.filesDir, "recipe_images").apply { mkdirs() }
            val localFile = File(dir, "$recipeId.jpg")
            return@withContext try {
                if (!ensureSignedIn(context)) return@withContext null
                val snap = FirebaseFirestore.getInstance()
                    .collection("families")
                    .document(familyCode)
                    .collection("recipes")
                    .document(recipeId)
                    .collection("imageChunks")
                    .get()
                    .await()

                val ordered = snap.documents
                    .sortedBy { it.getLong("index")?.toInt() ?: it.id.toIntOrNull() ?: 0 }
                    .take(imageChunkCount)

                if (ordered.size < imageChunkCount) return@withContext null

                val tmp = File(dir, "$recipeId.jpg.tmp")
                tmp.outputStream().use { out ->
                    for (doc in ordered) {
                        val b64 = doc.getString("data") ?: return@withContext null
                        out.write(Base64.decode(b64, Base64.NO_WRAP))
                    }
                }
                if (localFile.exists()) localFile.delete()
                if (!tmp.renameTo(localFile)) {
                    tmp.copyTo(localFile, overwrite = true)
                    tmp.delete()
                }
                localFile.absolutePath
            } catch (e: Exception) {
                Log.e(TAG, "Image download failed for $recipeId", e)
                null
            }
        }

    private fun parseCloudRecipeDoc(
        context: Context,
        doc: DocumentSnapshot,
        familyCode: String
    ): CloudRecipe? {
        return try {
            if (doc.getBoolean("deleted") == true || doc.getBoolean("isDeleted") == true) {
                return null
            }
            val id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
            val title = doc.getString("title")?.takeIf { it.isNotBlank() } ?: "وصفة"
            val transcript = doc.getString("transcript") ?: ""
            val notes = doc.getString("notes") ?: ""
            val chunkCount = doc.getLong("audioChunkCount")?.toInt() ?: 0
            val imageChunkCount = doc.getLong("imageChunkCount")?.toInt() ?: 0
            val imageUpdatedAt = doc.getLong("imageUpdatedAt") ?: 0L
            val addedBy = doc.getString("addedBy").orEmpty()
            val createdAt = doc.getLong("createdAt")
                ?: doc.getLong("updatedAt")
                ?: System.currentTimeMillis()
            if (addedBy.isNotBlank()) setRecipeAuthor(context, id, addedBy)

            @Suppress("UNCHECKED_CAST")
            val rawIngs = doc.get("ingredients") as? List<Map<String, Any?>> ?: emptyList()
            val ingredients = rawIngs.mapNotNull { map ->
                val name = (map["name"] as? String)?.trim().orEmpty()
                if (name.isEmpty()) return@mapNotNull null
                Ingredient(
                    name = name,
                    amount = (map["amount"]?.toString() ?: "حسب الرغبة").ifBlank { "حسب الرغبة" },
                    unit = map["unit"]?.toString() ?: ""
                )
            }

            @Suppress("UNCHECKED_CAST")
            val rawSteps = doc.get("steps") as? List<Map<String, Any?>> ?: emptyList()
            val steps = rawSteps.mapIndexedNotNull { idx, map ->
                val desc = (map["description"] as? String)?.trim().orEmpty()
                if (desc.isEmpty()) return@mapIndexedNotNull null
                val order = (map["order"] as? Number)?.toInt() ?: (idx + 1)
                Step(order = order, description = desc)
            }.sortedBy { it.order }

            val recipe = Recipe(
                id = id,
                title = title,
                ingredients = ingredients,
                steps = steps,
                transcript = transcript,
                notes = notes,
                audioFilePath = null,
                createdAt = createdAt,
                familyCode = familyCode
            )
            CloudRecipe(recipe, chunkCount, addedBy, imageChunkCount, imageUpdatedAt)
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing cloud recipe ${doc.id}", e)
            null
        }
    }

    /**
     * Pulls ALL non-deleted recipes in families/{familyCode}/recipes straight from the server
     * (ignoring addedBy, device uid, and any local cursor/timestamp).
     */
    suspend fun fetchAllRecipesOnce(
        context: Context,
        rawFamilyCode: String = getFamilyCode(context)
    ): Result<List<CloudRecipe>> = withContext(Dispatchers.IO) {
        val familyCode = sanitizeFamilyCode(rawFamilyCode)
        if (!isFirebaseAvailable(context)) {
            return@withContext Result.success(emptyList())
        }
        if (familyCode.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Family code is empty"))
        }
        if (!ensureSignedIn(context)) {
            return@withContext Result.failure(IllegalStateException("Firebase auth unavailable"))
        }
        try {
            val colRef = FirebaseFirestore.getInstance()
                .collection("families")
                .document(familyCode)
                .collection("recipes")
            val snapshot = try {
                colRef.get(Source.SERVER).await()
            } catch (serverErr: Exception) {
                Log.w(TAG, "Server fetch failed for $familyCode, falling back to default get()", serverErr)
                colRef.get().await()
            }
            val parsed = snapshot.documents.mapNotNull { doc ->
                parseCloudRecipeDoc(context, doc, familyCode)
            }
            Log.i(TAG, "Initial sync pulled ${parsed.size} recipe(s) from families/$familyCode/recipes (fromCache=${snapshot.metadata.isFromCache})")
            Result.success(parsed)
        } catch (e: Exception) {
            Log.e(TAG, "fetchAllRecipesOnce failed for families/$familyCode/recipes", e)
            Result.failure(e)
        }
    }

    fun startListening(
        context: Context,
        onRecipesUpdated: (List<CloudRecipe>) -> Unit,
        onRecipeRemoved: (String) -> Unit = {},
        onMembersUpdated: (List<String>) -> Unit = {},
        onError: (Exception) -> Unit = {},
        explicitFamilyCode: String = getFamilyCode(context)
    ) {
        stopListening()
        val familyCode = sanitizeFamilyCode(explicitFamilyCode)
        if (familyCode.isBlank() || !isFirebaseAvailable(context)) return

        if (currentUid() == null) {
            Log.w(TAG, "startListening called without signed-in FirebaseAuth user for $familyCode")
        }

        val familyRef = FirebaseFirestore.getInstance()
            .collection("families")
            .document(familyCode)

        recipesListener = familyRef.collection("recipes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Recipes listener error for families/$familyCode/recipes", error)
                    onError(error)
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener

                Log.d(TAG, "Recipes snapshot for $familyCode: ${snapshot.size()} docs (fromCache=${snapshot.metadata.isFromCache})")

                for (change in snapshot.documentChanges) {
                    if (change.type == DocumentChange.Type.REMOVED) {
                        val removedId = change.document.getString("id")?.takeIf { it.isNotBlank() } ?: change.document.id
                        onRecipeRemoved(removedId)
                    } else if (change.document.getBoolean("deleted") == true || change.document.getBoolean("isDeleted") == true) {
                        val removedId = change.document.getString("id")?.takeIf { it.isNotBlank() } ?: change.document.id
                        onRecipeRemoved(removedId)
                    }
                }

                val parsed = snapshot.documents.mapNotNull { doc ->
                    parseCloudRecipeDoc(context, doc, familyCode)
                }
                onRecipesUpdated(parsed)
            }

        membersListener = familyRef.collection("members")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Members listener error for families/$familyCode/members", error)
                    onError(error)
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener
                val names = snapshot.documents
                    .mapNotNull { it.getString("name")?.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .sorted()
                onMembersUpdated(names)
            }
    }

    fun stopListening() {
        recipesListener?.remove()
        recipesListener = null
        membersListener?.remove()
        membersListener = null
    }
}
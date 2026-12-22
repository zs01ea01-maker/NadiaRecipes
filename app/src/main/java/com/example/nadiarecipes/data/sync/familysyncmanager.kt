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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Always-on, 100% FREE Spark-plan family sync using ONLY Cloud Firestore + Anonymous Auth.
 * - Tracks user display name ("user_name") and family code ("family_code")
 * - Real-time two-way sync: add, edit, AND delete propagate to every family phone automatically
 * - Voice recordings (.m4a) are stored as compact Base64 chunks (~450 KB) under audioChunks/
 *   and cached locally in saved_recipes_audio/ for offline playback
 */
object FamilySyncManager {
    private const val TAG = "FamilySyncManager"
    private const val PREFS_NAME = "nadia_prefs"
    private const val KEY_FAMILY_CODE = "family_code"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_ONBOARDED = "family_onboarded"
    const val DEFAULT_FAMILY_CODE = "NADIA-2026"
    const val QR_PREFIX = "NADIA-FAMILY:"

    private const val CHUNK_SIZE_BYTES = 450 * 1024
    private const val MAX_AUDIO_BYTES = 12 * 1024 * 1024

    private var listenerRegistration: ListenerRegistration? = null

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
        val flag = prefs.getBoolean(KEY_ONBOARDED, false)
        return flag && hasName
    }

    fun getUserName(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_NAME, "")
            ?.trim()
            .orEmpty()
    }

    fun saveAccount(context: Context, userName: String, familyCode: String) {
        val cleanName = userName.trim().ifBlank { "عضو العيلة" }
        val cleanCode = sanitizeFamilyCode(familyCode)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_NAME, cleanName)
            .putString(KEY_FAMILY_CODE, cleanCode)
            .putBoolean(KEY_ONBOARDED, true)
            .apply()
    }

    fun signOut(context: Context) {
        stopListening()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ONBOARDED, false)
            .apply()
    }

    fun getFamilyCode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_FAMILY_CODE, DEFAULT_FAMILY_CODE) ?: DEFAULT_FAMILY_CODE
        return sanitizeFamilyCode(raw)
    }

    fun setFamilyCode(context: Context, code: String) {
        val cleaned = sanitizeFamilyCode(code)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FAMILY_CODE, cleaned)
            .apply()
    }

    /** Parses raw typed text or scanned QR payload ("NADIA-FAMILY:NADIA-2026"). */
    fun extractCodeFromQrOrText(raw: String): String {
        val trimmed = raw.trim()
        val withoutPrefix = if (trimmed.startsWith(QR_PREFIX, ignoreCase = true)) {
            trimmed.substring(QR_PREFIX.length)
        } else {
            trimmed
        }
        return sanitizeFamilyCode(withoutPrefix)
    }

    fun buildQrPayload(familyCode: String): String = "$QR_PREFIX${sanitizeFamilyCode(familyCode)}"

    fun sanitizeFamilyCode(raw: String): String {
        val cleaned = raw.trim().uppercase().replace(Regex("[^A-Z0-9-]"), "")
        return if (cleaned.length >= 3) cleaned else DEFAULT_FAMILY_CODE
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

    /**
     * Automatically pushes a newly added or edited recipe (plus chunked audio) to Firestore.
     */
    suspend fun pushRecipe(context: Context, recipe: Recipe): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!isFirebaseAvailable(context)) {
                return@withContext Result.success(Unit)
            }
            if (!ensureSignedIn(context)) {
                return@withContext Result.failure(IllegalStateException("Firebase auth unavailable"))
            }

            try {
                val familyCode = getFamilyCode(context)
                val addedBy = getUserName(context).ifBlank { "العيلة" }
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
                                .set(
                                    hashMapOf(
                                        "index" to idx,
                                        "data" to b64
                                    )
                                )
                                .await()
                        }
                        audioChunkCount = chunks.size
                    }
                }

                val data = hashMapOf<String, Any?>(
                    "id" to recipe.id,
                    "title" to recipe.title,
                    "ingredients" to recipe.ingredients.map {
                        hashMapOf(
                            "name" to it.name,
                            "amount" to it.amount,
                            "unit" to it.unit
                        )
                    },
                    "steps" to recipe.steps.map {
                        hashMapOf(
                            "order" to it.order,
                            "description" to it.description
                        )
                    },
                    "transcript" to recipe.transcript,
                    "notes" to recipe.notes,
                    "familyCode" to familyCode,
                    "addedBy" to addedBy,
                    "audioChunkCount" to audioChunkCount,
                    "updatedAt" to System.currentTimeMillis()
                )

                recipeRef.set(data, SetOptions.merge()).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to push recipe ${recipe.id}", e)
                Result.failure(e)
            }
        }

    /**
     * Deletes a recipe document and its audioChunks from Firestore (propagates to all devices).
     */
    suspend fun deleteRecipe(context: Context, recipeId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!isFirebaseAvailable(context)) {
                return@withContext Result.success(Unit)
            }
            if (!ensureSignedIn(context)) {
                return@withContext Result.failure(IllegalStateException("Firebase auth unavailable"))
            }

            try {
                val familyCode = getFamilyCode(context)
                val recipeRef = FirebaseFirestore.getInstance()
                    .collection("families")
                    .document(familyCode)
                    .collection("recipes")
                    .document(recipeId)

                try {
                    val chunks = recipeRef.collection("audioChunks").get().await()
                    for (doc in chunks.documents) {
                        doc.reference.delete().await()
                    }
                } catch (_: Exception) {
                    // Text-only recipes have no chunks
                }

                recipeRef.delete().await()
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete recipe $recipeId", e)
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
            if (audioChunkCount <= 0 || !isFirebaseAvailable(context)) return@withContext null
            val dir = File(context.filesDir, "saved_recipes_audio").apply { mkdirs() }
            val localFile = File(dir, "cloud_$recipeId.m4a")
            if (localFile.exists() && localFile.length() > 0L) {
                return@withContext localFile.absolutePath
            }
            return@withContext try {
                if (!ensureSignedIn(context)) return@withContext null
                val familyCode = getFamilyCode(context)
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
                        val bytes = Base64.decode(b64, Base64.NO_WRAP)
                        out.write(bytes)
                    }
                }
                localFile.absolutePath
            } catch (e: Exception) {
                Log.e(TAG, "Audio download failed for $recipeId", e)
                null
            }
        }

    /**
     * Always-on real-time listener.
     * Receives:
     *   - onRecipesUpdated: list of Triple(recipe, audioChunkCount, addedBy)
     *   - onRecipeRemoved: recipeId deleted by another family member (two-way delete!)
     */
    fun startListening(
        context: Context,
        onRecipesUpdated: (List<Triple<Recipe, Int, String>>) -> Unit,
        onRecipeRemoved: (String) -> Unit = {},
        onError: (Exception) -> Unit = {}
    ) {
        stopListening()
        if (!isFirebaseAvailable(context)) return

        val familyCode = getFamilyCode(context)
        val db = FirebaseFirestore.getInstance()

        listenerRegistration = db.collection("families")
            .document(familyCode)
            .collection("recipes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Snapshot listener error", error)
                    onError(error)
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener

                // Handle live deletions immediately
                for (change in snapshot.documentChanges) {
                    if (change.type == DocumentChange.Type.REMOVED) {
                        val removedId = change.document.getString("id") ?: change.document.id
                        onRecipeRemoved(removedId)
                    }
                }

                val parsed = snapshot.documents.mapNotNull { doc ->
                    try {
                        val id = doc.getString("id") ?: doc.id
                        val title = doc.getString("title") ?: "وصفة"
                        val transcript = doc.getString("transcript") ?: ""
                        val notes = doc.getString("notes") ?: ""
                        val chunkCount = doc.getLong("audioChunkCount")?.toInt() ?: 0
                        val addedBy = doc.getString("addedBy").orEmpty()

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
                            familyCode = familyCode
                        )
                        Triple(recipe, chunkCount, addedBy)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed parsing cloud recipe ${doc.id}", e)
                        null
                    }
                }
                onRecipesUpdated(parsed)
            }
    }

    fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}
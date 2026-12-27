package com.example.nadiarecipes.data.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.example.nadiarecipes.data.model.Recipe
import com.example.nadiarecipes.data.repository.GeminiRepository
import com.example.nadiarecipes.data.repository.RecipeRepository
import com.example.nadiarecipes.data.sync.FamilySyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.io.File
import java.io.FileOutputStream

/**
 * Background AI dish-image generation.
 *
 * The recipe is always saved first; this manager then generates a pencil-sketch
 * image from the dish NAME only, attaches it to the recipe when ready, and
 * syncs it to the family. On failure the recipe keeps the code-drawn sketch
 * and generation is retried later (next app start / recipe open, throttled).
 */
object RecipeImageManager {

    private const val TAG = "RecipeImageManager"
    private const val MAX_DIMENSION = 1024
    private const val RETRY_AFTER_MS = 10 * 60 * 1000L

    /**
     * Images generated before this moment used the old photo style (v2.3.1)
     * and are regenerated once in the pencil-sketch style (v2.3.2).
     */
    private const val SKETCH_STYLE_SINCE_MS = 1798413537086L

    const val STATUS_NONE = "none"
    const val STATUS_PENDING = "pending"
    const val STATUS_READY = "ready"
    const val STATUS_FAILED = "failed"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gate = Semaphore(1)
    private val inFlight = mutableSetOf<String>()

    fun imageDir(context: Context): File =
        File(context.applicationContext.filesDir, "recipe_images").apply { mkdirs() }

    fun hasReadyImage(recipe: Recipe): Boolean =
        recipe.imageStatus == STATUS_READY &&
            !recipe.imageFilePath.isNullOrBlank() &&
            File(recipe.imageFilePath).exists()

    /** True when the recipe has no image yet, or only an old photo-style one. */
    fun needsImage(recipe: Recipe): Boolean =
        !hasReadyImage(recipe) || recipe.imageUpdatedAt < SKETCH_STYLE_SINCE_MS

    /**
     * Queues image generation for [recipe] unless it already has a ready image,
     * is already queued, or failed very recently (unless [force]).
     */
    fun enqueue(
        context: Context,
        repository: RecipeRepository,
        recipe: Recipe,
        force: Boolean = false
    ) {
        if (!needsImage(recipe)) return
        if (!force && recipe.imageStatus == STATUS_FAILED &&
            System.currentTimeMillis() - recipe.imageUpdatedAt < RETRY_AFTER_MS
        ) return
        synchronized(inFlight) {
            if (!inFlight.add(recipe.id)) return
        }
        val appContext = context.applicationContext
        scope.launch {
            try {
                gate.withPermit { generate(appContext, repository, recipe.id) }
            } catch (e: Exception) {
                Log.e(TAG, "Image generation crashed for ${recipe.id}", e)
            } finally {
                synchronized(inFlight) { inFlight.remove(recipe.id) }
            }
        }
    }

    private suspend fun generate(
        context: Context,
        repository: RecipeRepository,
        recipeId: String
    ) {
        val recipe = repository.getRecipeById(recipeId) ?: return
        if (!needsImage(recipe)) return

        // Keep showing the old image while its sketch replacement generates.
        if (!hasReadyImage(recipe)) {
            repository.updateRecipe(
                recipe.copy(
                    imageStatus = STATUS_PENDING,
                    imageUpdatedAt = System.currentTimeMillis()
                )
            )
        }

        val bytes = GeminiRepository.getInstance().generateDishImage(recipe.title)
        if (bytes == null) {
            Log.w(TAG, "Dish image generation failed for ${recipe.id} (${recipe.title})")
            repository.getRecipeById(recipeId)?.let { current ->
                if (!hasReadyImage(current)) {
                    repository.updateRecipe(
                        current.copy(
                            imageStatus = STATUS_FAILED,
                            imageUpdatedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
            return
        }

        // The dish may have been renamed while generating; the image must
        // always match the current name, so discard and re-queue if so.
        val current = repository.getRecipeById(recipeId) ?: return
        if (current.title != recipe.title) {
            enqueue(context, repository, current.copy(imageStatus = STATUS_NONE), force = true)
            return
        }

        val savedPath = saveImage(context, recipeId, bytes)
        if (savedPath == null) {
            repository.updateRecipe(
                current.copy(
                    imageStatus = STATUS_FAILED,
                    imageUpdatedAt = System.currentTimeMillis()
                )
            )
            return
        }

        val updated = current.copy(
            imageFilePath = savedPath,
            imageStatus = STATUS_READY,
            imageUpdatedAt = System.currentTimeMillis()
        )
        repository.updateRecipe(updated)
        FamilySyncManager.pushRecipe(context, updated)
            .onFailure { Log.e(TAG, "Failed to sync dish image for $recipeId", it) }
    }

    /** Decodes, downscales and stores the image as a compact JPEG. */
    private fun saveImage(context: Context, recipeId: String, bytes: ByteArray): String? {
        return try {
            val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            // Crop the bottom strip (free-service watermark) before storing.
            val cropH = (raw.height * 0.92f).toInt().coerceAtLeast(1)
            val decoded = if (cropH < raw.height) {
                Bitmap.createBitmap(raw, 0, 0, raw.width, cropH).also { raw.recycle() }
            } else raw
            val scaled = if (maxOf(decoded.width, decoded.height) > MAX_DIMENSION) {
                val ratio = MAX_DIMENSION.toFloat() / maxOf(decoded.width, decoded.height)
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * ratio).toInt().coerceAtLeast(1),
                    (decoded.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else decoded

            val sketch = toPencilSketch(scaled)
            val file = File(imageDir(context), "$recipeId.jpg")
            FileOutputStream(file).use { out ->
                sketch.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            if (sketch !== scaled) sketch.recycle()
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()
            file.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Failed saving dish image for $recipeId", e)
            null
        }
    }

    /**
     * Converts any generated image into a pencil-sketch look on-device:
     * grayscale, inverted and blurred, then colour-dodged over the original
     * grayscale. This guarantees a hand-drawn result even when the image
     * service returns a photograph.
     */
    private fun toPencilSketch(source: Bitmap): Bitmap {
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        val gray = IntArray(pixels.size)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            gray[i] = (r * 299 + g * 587 + b * 114) / 1000
        }
        // Blur the inverted grayscale by downscaling then upscaling smoothly.
        val grayBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val grayPixels = IntArray(pixels.size) { i ->
            val v = 255 - gray[i]
            (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
        grayBitmap.setPixels(grayPixels, 0, width, 0, 0, width, height)
        val smallW = maxOf(1, width / 24)
        val smallH = maxOf(1, height / 24)
        val small = Bitmap.createScaledBitmap(grayBitmap, smallW, smallH, true)
        val blurred = Bitmap.createScaledBitmap(small, width, height, true)
        val blurredPixels = IntArray(pixels.size)
        blurred.getPixels(blurredPixels, 0, width, 0, 0, width, height)
        val out = IntArray(pixels.size)
        for (i in pixels.indices) {
            val invBlur = blurredPixels[i] and 0xFF
            val denom = maxOf(255 - invBlur, 1)
            var v = gray[i] * 255 / denom
            if (v > 255) v = 255
            out[i] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        result.setPixels(out, 0, width, 0, 0, width, height)
        grayBitmap.recycle()
        small.recycle()
        blurred.recycle()
        return result
    }
}

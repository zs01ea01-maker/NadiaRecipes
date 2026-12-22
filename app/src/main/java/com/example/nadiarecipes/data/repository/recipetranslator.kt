package com.example.nadiarecipes.data.repository

import android.content.Context
import com.example.nadiarecipes.BuildConfig
import com.example.nadiarecipes.data.model.Ingredient
import com.example.nadiarecipes.data.model.Recipe
import com.example.nadiarecipes.data.model.Step
import com.example.nadiarecipes.ui.theme.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Translates a recipe (title, ingredients, steps, notes, transcript) via Gemini
 * whenever the app language is EN, DE (casual everyday German), or RU.
 * Arabic (AR) returns the exact original recipe untouched with zero API calls.
 * Results are cached locally in SharedPreferences keyed by recipeId + langCode.
 */
object RecipeTranslator {
    private const val PREFS = "recipe_translations_v1"
    private const val PRIMARY_MODEL = "gemini-3.5-flash-lite"
    private const val FALLBACK_MODEL = "gemini-3.5-flash"

    private val client = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    fun getCached(context: Context, recipeId: String, language: AppLanguage): Recipe? {
        if (language == AppLanguage.AR) return null
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("${recipeId}_${language.code}", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val ings = mutableListOf<Ingredient>()
            val ingsArr = obj.optJSONArray("ingredients") ?: JSONArray()
            for (i in 0 until ingsArr.length()) {
                val it = ingsArr.getJSONObject(i)
                ings.add(
                    Ingredient(
                        name = it.optString("name", ""),
                        amount = it.optString("amount", ""),
                        unit = it.optString("unit", "")
                    )
                )
            }
            val steps = mutableListOf<Step>()
            val stepsArr = obj.optJSONArray("steps") ?: JSONArray()
            for (i in 0 until stepsArr.length()) {
                val it = stepsArr.getJSONObject(i)
                steps.add(
                    Step(
                        order = it.optInt("order", i + 1),
                        description = it.optString("description", "")
                    )
                )
            }
            Recipe(
                id = recipeId,
                title = obj.optString("title", ""),
                ingredients = ings,
                steps = steps,
                notes = obj.optString("notes", ""),
                transcript = obj.optString("transcript", ""),
                audioFilePath = null,
                familyCode = ""
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun translateIfNeeded(
        context: Context,
        recipe: Recipe,
        language: AppLanguage
    ): Recipe = withContext(Dispatchers.IO) {
        if (language == AppLanguage.AR) return@withContext recipe

        getCached(context, recipe.id, language)?.let { cached ->
            return@withContext recipe.copy(
                title = cached.title.ifBlank { recipe.title },
                ingredients = cached.ingredients.ifEmpty { recipe.ingredients },
                steps = cached.steps.ifEmpty { recipe.steps },
                notes = cached.notes ?: recipe.notes,
                transcript = cached.transcript.ifBlank { recipe.transcript }
            )
        }

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) return@withContext recipe

        val langInstruction = when (language) {
            AppLanguage.EN -> "natural, warm everyday English"
            AppLanguage.DE -> "casual, friendly everyday spoken German (Umgangssprache, NOT stiff formal textbook German)"
            AppLanguage.RU -> "natural, warm everyday Russian"
            AppLanguage.AR -> return@withContext recipe
        }

        val inputJson = JSONObject().apply {
            put("title", recipe.title)
            put("ingredients", JSONArray().apply {
                recipe.ingredients.forEach {
                    put(JSONObject().apply {
                        put("name", it.name)
                        put("amount", it.amount)
                        put("unit", it.unit)
                    })
                }
            })
            put("steps", JSONArray().apply {
                recipe.steps.forEach {
                    put(JSONObject().apply {
                        put("order", it.order)
                        put("description", it.description)
                    })
                }
            })
            put("notes", recipe.notes ?: "")
            put("transcript", recipe.transcript)
        }

        val prompt = """
            Translate this Egyptian Arabic family recipe JSON into $langInstruction.
            Keep the exact same JSON structure and keys (title, ingredients[name,amount,unit], steps[order,description], notes, transcript).
            Preserve all quantities and cooking order accurately. Return ONLY valid JSON with no markdown fences.

            $inputJson
        """.trimIndent()

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            ))
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
            })
        }

        for (model in listOf(PRIMARY_MODEL, FALLBACK_MODEL)) {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
                val req = Request.Builder()
                    .url(url)
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                val resp = client.newCall(req).execute()
                val respStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) continue

                val root = JSONObject(respStr)
                val text = root.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val parsed = JSONObject(text)
                // Cache raw translated JSON
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString("${recipe.id}_${language.code}", parsed.toString())
                    .apply()

                val ings = mutableListOf<Ingredient>()
                val ingsArr = parsed.optJSONArray("ingredients") ?: JSONArray()
                for (i in 0 until ingsArr.length()) {
                    val it = ingsArr.getJSONObject(i)
                    ings.add(
                        Ingredient(
                            name = it.optString("name", ""),
                            amount = it.optString("amount", ""),
                            unit = it.optString("unit", "")
                        )
                    )
                }
                val steps = mutableListOf<Step>()
                val stepsArr = parsed.optJSONArray("steps") ?: JSONArray()
                for (i in 0 until stepsArr.length()) {
                    val it = stepsArr.getJSONObject(i)
                    steps.add(
                        Step(
                            order = it.optInt("order", i + 1),
                            description = it.optString("description", "")
                        )
                    )
                }

                return@withContext recipe.copy(
                    title = parsed.optString("title", recipe.title).ifBlank { recipe.title },
                    ingredients = ings.ifEmpty { recipe.ingredients },
                    steps = steps.ifEmpty { recipe.steps },
                    notes = parsed.optString("notes", recipe.notes ?: ""),
                    transcript = parsed.optString("transcript", recipe.transcript).ifBlank { recipe.transcript }
                )
            } catch (_: Exception) {
                // try fallback model
            }
        }
        recipe
    }
}
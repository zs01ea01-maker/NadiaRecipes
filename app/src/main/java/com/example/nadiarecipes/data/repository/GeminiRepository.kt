package com.example.nadiarecipes.data.repository

import com.example.nadiarecipes.BuildConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Base64
import java.util.concurrent.TimeUnit

class GeminiRepository private constructor(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    companion object {
        @Volatile
        private var INSTANCE: GeminiRepository? = null

        private const val PRIMARY_MODEL = "gemini-3.5-flash-lite"
        private const val FALLBACK_MODEL = "gemini-3.5-flash"

        private val SYSTEM_INSTRUCTION = """
            إنت بتسمع ست بيت مصرية بتحكي وصفتها بصوتها. طلّع الوصفة زي ما هي بالظبط: نفس المقادير ونفس الكلام اللي قالته، من غير ما تخترع أي حاجة.
            رتّب الخطوات بالترتيب اللي تتطبخ بيه فعلًا، مش بترتيب الكلام. لو قالت تصحيح أو تفصيلة لخطوة قديمة في آخر الكلام — زي «بس المية لازم تكون على النار قبلها بربع ساعة» — حطها في مكانها الصح وسط الخطوات، مش في الآخر.
            لو المقادير مش محددة اكتب «حسب الرغبة». سيب كلامها زي ما هو (مفرومة، مبشورة، على الفحم) من غير ترجمة لفصحى. خطوة واحدة لكل حركة، ولو الجملة فيها أكتر من حركة قسمها. لو حاجة مش واضحة استخدم 0 للدقايق و«حسب الرغبة» للكمية بدل ما تخمّن.
            لو فيه أكتر من تسجيل، اسمعهم بالترتيب كأنهم كلام واحد متصل. أي حاجة قالتها ومش مقادير ولا خطوات (نصيحة، تحذير، كلام عيلة) حطها في notes.
            وفي حقل transcript اكتب النص الحرفي الكامل لكل كلمة اتقالت في التسجيل باللهجة المصرية بالظبط من غير اختصار ولا تعديل.
        """.trimIndent()

        private val USER_PROMPT = "استخرج الوصفة المنظمة من التسجيل الصوتي بالترتيب الفعلي للطبخ."

        fun getInstance(): GeminiRepository {
            return INSTANCE ?: synchronized(this) {
                val logging = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.NONE
                }
                val client = OkHttpClient.Builder()
                    .connectTimeout(90, TimeUnit.SECONDS)
                    .readTimeout(90, TimeUnit.SECONDS)
                    .writeTimeout(90, TimeUnit.SECONDS)
                    .addInterceptor(logging)
                    .build()
                val instance = GeminiRepository(client)
                INSTANCE = instance
                instance
            }
        }
    }

    sealed class Result {
        data class Success(val recipe: Map<String, Any>) : Result()
        data class Error(val message: String) : Result()
    }

    private fun buildResponseSchema(): JSONObject {
        val ingredientSchema = JSONObject().apply {
            put("type", "OBJECT")
            put("properties", JSONObject().apply {
                put("name", JSONObject().put("type", "STRING"))
                put("quantity", JSONObject().put("type", "STRING"))
                put("unit", JSONObject().put("type", "STRING"))
                put("note", JSONObject().put("type", "STRING"))
            })
            put("required", JSONArray().put("name").put("quantity").put("unit").put("note"))
        }

        val stepSchema = JSONObject().apply {
            put("type", "OBJECT")
            put("properties", JSONObject().apply {
                put("order", JSONObject().put("type", "INTEGER"))
                put("text", JSONObject().put("type", "STRING"))
                put("minutes", JSONObject().put("type", "INTEGER"))
            })
            put("required", JSONArray().put("order").put("text").put("minutes"))
        }

        return JSONObject().apply {
            put("type", "OBJECT")
            put("properties", JSONObject().apply {
                put("title", JSONObject().put("type", "STRING"))
                put("servings", JSONObject().put("type", "INTEGER"))
                put("prepMinutes", JSONObject().put("type", "INTEGER"))
                put("cookMinutes", JSONObject().put("type", "INTEGER"))
                put("ingredients", JSONObject().apply {
                    put("type", "ARRAY")
                    put("items", ingredientSchema)
                })
                put("steps", JSONObject().apply {
                    put("type", "ARRAY")
                    put("items", stepSchema)
                })
                put("transcript", JSONObject().put("type", "STRING"))
                put("notes", JSONObject().put("type", "STRING"))
            })
            put(
                "required",
                JSONArray()
                    .put("title")
                    .put("servings")
                    .put("prepMinutes")
                    .put("cookMinutes")
                    .put("ingredients")
                    .put("steps")
                    .put("transcript")
                    .put("notes")
            )
        }
    }

    suspend fun processAudioToRecipe(audioFile: File): Result =
        processAudioPartsToRecipe(listOf(audioFile))

    suspend fun processAudioPartsToRecipe(audioFiles: List<File>): Result = withContext(ioDispatcher) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "YOUR_GEMINI_API_KEY") {
                return@withContext Result.Error("مفتاح Gemini API غير مضبط. أضف gemini.api.key في local.properties")
            }

            val validFiles = audioFiles.filter { it.exists() && it.length() > 0L }
            if (validFiles.isEmpty()) {
                return@withContext Result.Error("ملف التسجيل فارغ أو قصير جداً — حاول تاني.")
            }

            val encodedParts = validFiles.map { file ->
                val mimeType = when (file.extension.lowercase()) {
                    "m4a" -> "audio/mp4"
                    "3gp" -> "audio/3gpp"
                    "wav" -> "audio/wav"
                    else -> "audio/mpeg"
                }
                val base64Audio = Base64.getEncoder().encodeToString(file.readBytes())
                mimeType to base64Audio
            }

            val models = listOf(PRIMARY_MODEL, FALLBACK_MODEL)
            var lastError = "السيرفر عليه ضغط لحظي، جرّب تاني بعد ثواني."

            for ((index, model) in models.withIndex()) {
                val res = requestWithModel(model, apiKey, encodedParts)
                if (res is Result.Success) {
                    return@withContext res
                }
                val errMsg = (res as Result.Error).message
                val lower = errMsg.lowercase()
                val shouldRetryOnFallback =
                    index == 0 && (
                        lower.contains("503") ||
                        lower.contains("high demand") ||
                        lower.contains("overloaded") ||
                        lower.contains("unavailable") ||
                        lower.contains("parse_retry")
                    )
                if (shouldRetryOnFallback) {
                    lastError = if (lower.contains("parse_retry")) {
                        "مسمعتش وصفة واضحة في التسجيل — جربي تسجلي تاني."
                    } else {
                        "السيرفر عليه ضغط لحظي، جرّب تاني بعد ثواني."
                    }
                    continue
                }
                return@withContext res
            }

            Result.Error(lastError)
        } catch (e: Exception) {
            Result.Error("فشل تحليل الصوت: ${e.message}")
        }
    }

    private fun requestWithModel(
        model: String,
        apiKey: String,
        encodedAudioParts: List<Pair<String, String>>
    ): Result {
        return try {
            val requestJson = JSONObject().apply {
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", SYSTEM_INSTRUCTION))
                    )
                )

                val partsArray = JSONArray().apply {
                    put(JSONObject().put("text", USER_PROMPT))
                    for ((mimeType, base64Audio) in encodedAudioParts) {
                        put(
                            JSONObject().put(
                                "inlineData",
                                JSONObject().apply {
                                    put("mimeType", mimeType)
                                    put("data", base64Audio)
                                }
                            )
                        )
                    }
                }
                put("contents", JSONArray().put(JSONObject().put("parts", partsArray)))

                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.2)
                        put("maxOutputTokens", 4096)
                        put("responseMimeType", "application/json")
                        put("responseSchema", buildResponseSchema())
                    }
                )
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
                .post(requestJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val lower = body.lowercase()
                    return if (response.code == 503 || lower.contains("high demand") || lower.contains("overloaded")) {
                        Result.Error("503 high demand")
                    } else {
                        Result.Error("خطأ في السيرفر (HTTP ${response.code})")
                    }
                }

                val responseJson = JSONObject(body)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    return Result.Error("parse_retry")
                }

                val parts = candidates.getJSONObject(0)
                    .optJSONObject("content")
                    ?.optJSONArray("parts")
                if (parts == null || parts.length() == 0) {
                    return Result.Error("parse_retry")
                }

                var text = parts.getJSONObject(0).optString("text", "").trim()
                if (text.isBlank()) {
                    return Result.Error("parse_retry")
                }

                text = text.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()

                return try {
                    val recipeJson = JSONObject(text)

                    val ingredientsJson = recipeJson.optJSONArray("ingredients") ?: JSONArray()
                    val ingredientsList = mutableListOf<Map<String, Any>>()
                    for (i in 0 until ingredientsJson.length()) {
                        val ing = ingredientsJson.getJSONObject(i)
                        val qty = ing.optString("quantity", "حسب الرغبة").ifBlank { "حسب الرغبة" }
                        val unit = ing.optString("unit", "").trim()
                        val note = ing.optString("note", "").trim()
                        ingredientsList.add(
                            mapOf(
                                "name" to ing.optString("name", "مكون"),
                                "amount" to qty,
                                "unit" to unit,
                                "note" to note
                            )
                        )
                    }

                    val stepsJson = recipeJson.optJSONArray("steps") ?: JSONArray()
                    val stepsList = mutableListOf<Map<String, Any>>()
                    for (i in 0 until stepsJson.length()) {
                        val item = stepsJson.opt(i)
                        when (item) {
                            is JSONObject -> {
                                val stepText = item.optString("text", item.optString("description", "")).trim()
                                if (stepText.isNotBlank()) {
                                    stepsList.add(
                                        mapOf(
                                            "order" to item.optInt("order", i + 1),
                                            "description" to stepText,
                                            "minutes" to item.optInt("minutes", 0)
                                        )
                                    )
                                }
                            }
                            is String -> if (item.isNotBlank()) {
                                stepsList.add(mapOf("order" to i + 1, "description" to item, "minutes" to 0))
                            }
                        }
                    }

                    if (ingredientsList.isEmpty() && stepsList.isEmpty()) {
                        return Result.Error("مسمعتش وصفة واضحة في التسجيل — جربي تسجلي تاني.")
                    }

                    val resultMap = mapOf<String, Any>(
                        "title" to recipeJson.optString("title", "وصفة من التسجيل").ifBlank { "وصفة من التسجيل" },
                        "servings" to recipeJson.optInt("servings", 0),
                        "prepMinutes" to recipeJson.optInt("prepMinutes", 0),
                        "cookMinutes" to recipeJson.optInt("cookMinutes", 0),
                        "ingredients" to ingredientsList,
                        "steps" to stepsList,
                        "transcript" to recipeJson.optString("transcript", ""),
                        "notes" to recipeJson.optString("notes", ""),
                        "isRecipe" to true
                    )
                    Result.Success(resultMap)
                } catch (_: Exception) {
                    Result.Error("parse_retry")
                }
            }
        } catch (e: Exception) {
            Result.Error("فشل الاتصال: ${e.message}")
        }
    }
}
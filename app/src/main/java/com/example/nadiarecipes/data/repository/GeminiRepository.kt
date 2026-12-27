package com.example.nadiarecipes.data.repository

import com.example.nadiarecipes.BuildConfig
import com.example.nadiarecipes.ui.theme.AppLanguage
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
import java.net.URLEncoder
import kotlinx.coroutines.delay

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

        // Image-generation models, cheapest first; each is tried in turn.
        private val IMAGE_MODELS = listOf(
            "gemini-3.1-flash-lite-image",
            "gemini-3.1-flash-image",
            "gemini-2.5-flash-image"
        )

        private fun languageName(language: AppLanguage): String = when (language) {
            AppLanguage.AR -> "Arabic"
            AppLanguage.EN -> "English"
            AppLanguage.DE -> "German"
            AppLanguage.RU -> "Russian"
        }

        private fun toTasteLabel(language: AppLanguage): String = when (language) {
            AppLanguage.AR -> "حسب الرغبة"
            AppLanguage.EN -> "To taste"
            AppLanguage.DE -> "Nach Gefühl"
            AppLanguage.RU -> "По вкусу"
        }

        private fun ingredientFallback(language: AppLanguage): String = when (language) {
            AppLanguage.AR -> "مكون"
            AppLanguage.EN -> "Ingredient"
            AppLanguage.DE -> "Zutat"
            AppLanguage.RU -> "Ингредиент"
        }

        private fun titleFallback(language: AppLanguage): String = when (language) {
            AppLanguage.AR -> "وصفة من التسجيل"
            AppLanguage.EN -> "Recipe from recording"
            AppLanguage.DE -> "Rezept aus der Aufnahme"
            AppLanguage.RU -> "Рецепт из записи"
        }

        private fun systemInstruction(language: AppLanguage): String {
            val uiLanguage = languageName(language)
            val toTaste = toTasteLabel(language)
            val arabicDialectNote = if (language == AppLanguage.AR) {
                "بما إن لغة الواجهة هي العربية، سيب كلامها باللهجة المصرية زي ما هو (مفرومة، مبشورة، على الفحم) من غير ترجمة لفصحى."
            } else {
                "ترجم محتوى الوصفة بأمانة إلى $uiLanguage من غير ما تغيّر المقادير أو المعنى، وسيب أي مصطلح أكل مالوش مقابل واضح زي ما هو."
            }
            return """
            إنت بتسمع ست بيت مصرية بتحكي وصفتها بصوتها. طلّع الوصفة زي ما هي بالظبط: نفس المقادير ونفس الكلام اللي قالته، من غير ما تخترع أي حاجة.
            لغة الواجهة هي $uiLanguage: اكتب كل حقول title وingredients (name وquantity وunit وnote) وsteps وnotes وrejectionReason بلغة الواجهة ($uiLanguage) فقط. $arabicDialectNote
            أما حقل transcript فاكتب فيه النص الحرفي الكامل لكل كلمة اتقالت في التسجيل بلغة الكلام الأصلية ولهجتها بالظبط، من غير ترجمة ولا اختصار ولا تعديل، مهما كانت لغة الواجهة.
            أول حاجة حدّد isRecipe: حطها true بس لو التسجيل فعلًا وصفة أكل أو طريقة طبخ فيها مكونات أو خطوات تحضير أكل. لو التسجيل مش وصفة أكل/طريقة طبخ — كلام عادي، أخبار، مكالمة، دردشة، أو ضوضاء/صمت — حط isRecipe=false، واكتب في rejectionReason سبب الرفض باختصار بلغة الواجهة، وسيب title وnotes فاضيين، وservings وprepMinutes وcookMinutes بصفر، وingredients وsteps فاضيين تمامًا. ممنوع منعًا باتًا في الحالة دي تخترع أي مقادير أو مكونات أو خطوات أو تحوّل الكلام العادي لوصفة. الـ transcript بس هو اللي يفضل حرفيًا بلغة الكلام الأصلية (وفاضي لو مفيش كلام أصلًا).
            لو isRecipe=true سيب rejectionReason فاضي، ورتّب الخطوات بالترتيب اللي تتطبخ بيه فعلًا، مش بترتيب الكلام. لو قالت تصحيح أو تفصيلة لخطوة قديمة في آخر الكلام — زي «بس المية لازم تكون على النار قبلها بربع ساعة» — حطها في مكانها الصح وسط الخطوات، مش في الآخر.
            لو المقادير مش محددة اكتب «$toTaste». خطوة واحدة لكل حركة، ولو الجملة فيها أكتر من حركة قسمها. لو حاجة مش واضحة استخدم 0 للدقايق و«$toTaste» للكمية بدل ما تخمّن.
            لو فيه أكتر من تسجيل، اسمعهم بالترتيب كأنهم كلام واحد متصل. أي حاجة قالتها ومش مقادير ولا خطوات (نصيحة، تحذير، كلام عيلة) حطها في notes بلغة الواجهة.
        """.trimIndent()
        }

        private fun userPrompt(language: AppLanguage): String =
            "استخرج الوصفة المنظمة من التسجيل الصوتي بالترتيب الفعلي للطبخ. " +
                "Write title, ingredients, steps, notes and rejectionReason in ${languageName(language)} " +
                "(the interface language), but keep transcript verbatim in the original spoken language " +
                "without any translation. If the recording is not a food recipe / cooking method, " +
                "set isRecipe=false with empty ingredients and steps and do not invent anything."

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
                put("isRecipe", JSONObject().put("type", "BOOLEAN"))
                put("rejectionReason", JSONObject().put("type", "STRING"))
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
                    .put("isRecipe")
                    .put("rejectionReason")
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

    suspend fun processAudioToRecipe(audioFile: File, language: AppLanguage): Result =
        processAudioPartsToRecipe(listOf(audioFile), language)

    suspend fun processAudioPartsToRecipe(
        audioFiles: List<File>,
        language: AppLanguage
    ): Result = withContext(ioDispatcher) {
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
                val res = requestWithModel(model, apiKey, encodedParts, language)
                if (res is Result.Success) {
                    return@withContext res
                }
                val errMsg = (res as Result.Error).message
                // NOT_RECIPE is a definitive verdict, never a parse_retry / fallback case.
                if (errMsg.startsWith("NOT_RECIPE:")) {
                    return@withContext res
                }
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
        encodedAudioParts: List<Pair<String, String>>,
        language: AppLanguage
    ): Result {
        return try {
            val requestJson = JSONObject().apply {
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemInstruction(language)))
                    )
                )

                val partsArray = JSONArray().apply {
                    put(JSONObject().put("text", userPrompt(language)))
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

                    if (!recipeJson.has("isRecipe")) {
                        return Result.Error("parse_retry")
                    }
                    if (!recipeJson.optBoolean("isRecipe", false)) {
                        val reason = recipeJson.optString("rejectionReason", "").trim()
                            .ifBlank { "The recording is not a food recipe." }
                        return Result.Error("NOT_RECIPE: $reason")
                    }

                    val ingredientsJson = recipeJson.optJSONArray("ingredients") ?: JSONArray()
                    val ingredientsList = mutableListOf<Map<String, Any>>()
                    for (i in 0 until ingredientsJson.length()) {
                        val ing = ingredientsJson.getJSONObject(i)
                        val qty = ing.optString("quantity", toTasteLabel(language))
                            .ifBlank { toTasteLabel(language) }
                        val unit = ing.optString("unit", "").trim()
                        val note = ing.optString("note", "").trim()
                        ingredientsList.add(
                            mapOf(
                                "name" to ing.optString("name", ingredientFallback(language))
                                    .ifBlank { ingredientFallback(language) },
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
                        "title" to recipeJson.optString("title", titleFallback(language))
                            .ifBlank { titleFallback(language) },
                        "servings" to recipeJson.optInt("servings", 0),
                        "prepMinutes" to recipeJson.optInt("prepMinutes", 0),
                        "cookMinutes" to recipeJson.optInt("cookMinutes", 0),
                        "ingredients" to ingredientsList,
                        "steps" to stepsList,
                        "transcript" to recipeJson.optString("transcript", ""),
                        "notes" to recipeJson.optString("notes", ""),
                        "isRecipe" to true,
                        "rejectionReason" to recipeJson.optString("rejectionReason", "")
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

    /**
     * Generates a calm pencil-sketch illustration of a dish from its NAME only.
     * Returns raw image bytes, or null if every image model fails (offline,
     * quota, or the API key has no image-generation access).
     */
    suspend fun generateDishImage(dishName: String): ByteArray? = withContext(ioDispatcher) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val hasKey = apiKey.isNotBlank() && apiKey != "YOUR_GEMINI_API_KEY"
        val cleanName = dishName.trim().ifBlank { return@withContext null }
        // The free image service does not understand Arabic dish names, so
        // ask the (free-tier) Gemini text model for a short English visual
        // description based on the dish NAME only.
        val englishDish = knownDishDescription(cleanName)
            ?: if (hasKey) describeDishInEnglish(apiKey, cleanName) ?: cleanName else cleanName

        // A drawn sketch ONLY: never a food photograph. The result is also
        // converted to a pencil sketch on-device before saving, so even if
        // the service returns a photo it ends up looking hand-drawn.
        val prompt = "Hand-drawn pencil sketch illustration of $englishDish. " +
            "Simple graphite line art with cross-hatching shading on a plain white " +
            "background, monochrome black-and-white drawing, vintage cookbook " +
            "illustration, the dish itself centered and clearly recognizable, " +
            "square composition. A drawing only: not a photograph, not realistic, " +
            "no color, no photographic plate, no table, no scenery. " +
            "No text, no words, no letters, no people, no hands, no watermark."

        for (model in if (hasKey) IMAGE_MODELS else emptyList()) {
            try {
                val requestJson = JSONObject().apply {
                    put(
                        "contents",
                        JSONArray().put(
                            JSONObject().put(
                                "parts",
                                JSONArray().put(JSONObject().put("text", prompt))
                            )
                        )
                    )
                    put(
                        "generationConfig",
                        JSONObject().apply {
                            put("responseModalities", JSONArray().put("TEXT").put("IMAGE"))
                        }
                    )
                }
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
                    .post(requestJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val bytes = client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val body = response.body?.string().orEmpty()
                    val parts = JSONObject(body)
                        .optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?: return@use null
                    var found: ByteArray? = null
                    for (i in 0 until parts.length()) {
                        val part = parts.optJSONObject(i) ?: continue
                        val inline = part.optJSONObject("inlineData")
                            ?: part.optJSONObject("inline_data")
                            ?: continue
                        val data = inline.optString("data", "")
                        if (data.isNotBlank()) {
                            found = Base64.getDecoder().decode(data)
                            break
                        }
                    }
                    found
                }
                if (bytes != null && bytes.isNotEmpty()) return@withContext bytes
            } catch (_: Exception) {
                // Try the next image model.
            }
        }
        // Gemini image output has no free tier, so a free-tier key always
        // fails above. Fall back to the free Pollinations image service
        // (no key; roughly one image per 45s per IP, so pace retries).
        generateDishImageFree(cleanName, prompt)
    }


    /**
     * Precise English visual descriptions for well-known dishes, matched from
     * the dish NAME only. The free image service does not know Egyptian dish
     * names, and a vague description produces the wrong dish.
     */
    private fun knownDishDescription(dishName: String): String? {
        val n = dishName.lowercase()
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ة', 'ه').replace('ى', 'ي')
        fun has(vararg words: String) = words.any { it in n }
        return when {
            has("ورق عنب", "ورق العنب") ->
                "neat rows of small stuffed grape leaf rolls (dolma) with lemon slices"
            has("بيتزا", "pizza") ->
                "a whole round pizza with melted mozzarella cheese, tomato sauce and basil, seen from above"
            has("محشي") ->
                "Egyptian stuffed vegetables: zucchini, eggplant and peppers filled with rice"
            has("بشاميل") ->
                "a baked pasta dish with creamy bechamel sauce, golden top, in a baking dish"
            has("كشري", "كشرى") ->
                "Egyptian koshari: rice, lentils, pasta and chickpeas topped with crispy fried onions"
            has("ملوخيه", "ملوخية") ->
                "a bowl of green molokhia soup with rice and chicken beside it"
            has("طعميه", "طعمية", "فلافل") ->
                "crispy round falafel patties (taameya) with sesame seeds"
            has("فول") ->
                "a bowl of Egyptian ful medames fava beans with olive oil and lemon"
            has("رز وفراخ", "ارز وفراخ", "رز بالفراخ", "فراخ ورز") ->
                "a serving plate of fluffy rice topped with golden roasted chicken pieces"
            has("فراخ مشويه", "فراخ مشوية", "دجاج مشوي") ->
                "grilled chicken pieces with grill marks"
            has("مكرونه", "مكرونة", "باستا", "اسباجتي") ->
                "a plate of pasta with tomato sauce"
            has("كبسه", "كبسة") ->
                "kabsa spiced rice with chicken pieces and raisins"
            has("فته", "فتة") ->
                "Egyptian fattah: rice and crispy bread with tomato garlic sauce and meat"
            has("مسقعه", "مسقعة") ->
                "Egyptian moussaka: baked eggplant layers with minced meat and tomato sauce"
            has("كنافه", "كنافة") ->
                "kunafa dessert with shredded pastry and nuts"
            has("بسبوسه", "بسبوسة") ->
                "basbousa semolina cake squares with almonds"
            has("ام علي", "أم علي") ->
                "Om Ali Egyptian bread pudding with nuts and raisins in a clay bowl"
            has("شكشوكه", "شكشوكة") ->
                "shakshuka: eggs poached in tomato and pepper sauce in a pan"
            has("جمبري", "روبيان") ->
                "cooked shrimp with lemon wedges"
            has("سمك") ->
                "a whole grilled fish with lemon slices"
            has("كفته", "كفتة") ->
                "grilled kofta minced meat skewers"
            has("شاورما") ->
                "chicken shawarma wrap sandwich cut in half"
            has("برجر") ->
                "a beef burger sandwich with lettuce and tomato"
            has("سلطه", "سلطة") ->
                "a fresh chopped vegetable salad bowl"
            has("شوربه", "شوربة") ->
                "a bowl of hot soup with steam rising"
            else -> null
        }
    }

    /** Short English visual description of a dish, from its name only. */
    private fun describeDishInEnglish(apiKey: String, dishName: String): String? {
        return try {
            val ask = "The Egyptian home dish is called \"$dishName\". " +
                "Reply with ONLY a short English phrase naming the dish and its main " +
                "visible ingredients as served on a plate, for example: " +
                "\"rice topped with roasted chicken pieces\". No explanations."
            val requestJson = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", ask))
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.2)
                        put("maxOutputTokens", 80)
                    }
                )
            }
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/$PRIMARY_MODEL:generateContent?key=$apiKey")
                .post(requestJson.toString().toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val parts = JSONObject(response.body?.string().orEmpty())
                    .optJSONArray("candidates")?.optJSONObject(0)
                    ?.optJSONObject("content")?.optJSONArray("parts")
                    ?: return@use null
                val text = parts.optJSONObject(0)?.optString("text", "")?.trim()
                    ?.trim('"', '\'', '.', ' ')
                if (text.isNullOrBlank() || text.length > 160) null else text
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun generateDishImageFree(dishName: String, prompt: String): ByteArray? {
        val encoded = URLEncoder.encode(prompt, "UTF-8").replace("+", "%20")
        val seed = (dishName.hashCode() and 0x7fffffff) % 100000
        val url = "https://image.pollinations.ai/prompt/$encoded" +
            "?width=768&height=768&nologo=true&seed=$seed"
        repeat(4) { attempt ->
            try {
                val request = Request.Builder().url(url).get().build()
                val result = client.newCall(request).execute().use { response ->
                    val type = response.header("Content-Type").orEmpty()
                    if (response.isSuccessful && type.startsWith("image/")) {
                        response.body?.bytes()
                    } else null
                }
                if (result != null && result.isNotEmpty()) return result
            } catch (_: Exception) {
                // Retry after pacing delay below.
            }
            if (attempt < 3) delay(50_000)
        }
        return null
    }
}

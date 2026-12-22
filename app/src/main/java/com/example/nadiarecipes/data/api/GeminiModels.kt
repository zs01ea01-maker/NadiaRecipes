package com.example.nadiarecipes.data.api

import kotlinx.serialization.Serializable

@Serializable
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig
)

@Serializable
data class Content(
    val role: String = "user",
    val parts: List<Part>
)

@Serializable
sealed class Part {
    @Serializable
    data class Text(val text: String) : Part()
    @Serializable
    data class InlineData(val inlineData: InlineDataObject) : Part()
}

@Serializable
data class InlineDataObject(
    val mimeType: String,
    val data: String
)

@Serializable
data class GenerationConfig(
    val temperature: Float = 0.3f,
    val maxOutputTokens: Int = 4096,
    val responseMimeType: String = "application/json"
)

@Serializable
data class GeminiResponse(
    val candidates: List<Candidate>? = null,
    val promptFeedback: PromptFeedback? = null
)

@Serializable
data class Candidate(
    val content: CandidateContent? = null,
    val finishReason: String? = null
)

@Serializable
data class CandidateContent(
    val parts: List<CandidatePart>? = null
)

@Serializable
data class CandidatePart(
    val text: String? = null
)

@Serializable
data class PromptFeedback(
    val blockReason: String? = null
)

// Parsed recipe response from Gemini
@Serializable
data class GeminiRecipeResponse(
    val title: String,
    val ingredients: List<GeminiIngredient>,
    val steps: List<GeminiStep>,
    val transcript: String,
    val notes: String = ""
)

@Serializable
data class GeminiIngredient(
    val name: String,
    val amount: String = "غير محدد",
    val unit: String = "غير محدد"
)

@Serializable
data class GeminiStep(
    val order: Int,
    val description: String
)
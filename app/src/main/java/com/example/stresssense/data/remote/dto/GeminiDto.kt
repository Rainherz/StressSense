package com.example.stresssense.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Request body for Gemini API
 */
data class GeminiRequest(
    @SerializedName("contents")
    val contents: List<GeminiContent>,
    
    @SerializedName("generationConfig")
    val generationConfig: GenerationConfig? = null,
    
    @SerializedName("safetySettings")
    val safetySettings: List<SafetySetting>? = null
)

data class GeminiContent(
    @SerializedName("role")
    val role: String, // "user" or "model"
    
    @SerializedName("parts")
    val parts: List<GeminiPart>
)

data class GeminiPart(
    @SerializedName("text")
    val text: String
)

data class GenerationConfig(
    @SerializedName("temperature")
    val temperature: Float = 0.7f,
    
    @SerializedName("topK")
    val topK: Int = 40,
    
    @SerializedName("topP")
    val topP: Float = 0.95f,
    
    @SerializedName("maxOutputTokens")
    val maxOutputTokens: Int = 8192,
    
    @SerializedName("stopSequences")
    val stopSequences: List<String>? = null
)

data class SafetySetting(
    @SerializedName("category")
    val category: String,
    
    @SerializedName("threshold")
    val threshold: String
)

/**
 * Response from Gemini API
 */
data class GeminiResponse(
    @SerializedName("candidates")
    val candidates: List<GeminiCandidate>?,
    
    @SerializedName("promptFeedback")
    val promptFeedback: PromptFeedback?
)

data class GeminiCandidate(
    @SerializedName("content")
    val content: GeminiContent?,
    
    @SerializedName("finishReason")
    val finishReason: String?,
    
    @SerializedName("safetyRatings")
    val safetyRatings: List<SafetyRating>?
)

data class PromptFeedback(
    @SerializedName("safetyRatings")
    val safetyRatings: List<SafetyRating>?
)

data class SafetyRating(
    @SerializedName("category")
    val category: String,
    
    @SerializedName("probability")
    val probability: String
)

/**
 * Extension functions to simplify Gemini API usage
 */
object GeminiRequestBuilder {

    /**
     * Create a simple chat request
     */
    fun createChatRequest(
        messages: List<Pair<String, String>>, // role to content
        systemPrompt: String? = null
    ): GeminiRequest {
        val contents = mutableListOf<GeminiContent>()

        // Add system prompt as first user message if provided
        if (systemPrompt != null) {
            contents.add(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(systemPrompt))
                )
            )
            contents.add(
                GeminiContent(
                    role = "model",
                    parts = listOf(GeminiPart("Entendido. Estoy aquí para ayudarte."))
                )
            )
        }

        // Add conversation messages
        messages.forEach { (role, content) ->
            contents.add(
                GeminiContent(
                    role = role,
                    parts = listOf(GeminiPart(content))
                )
            )
        }

        return GeminiRequest(
            contents = contents,
            generationConfig = GenerationConfig(
                temperature = 0.7f,
                maxOutputTokens = 1024
            )
        )
    }

    /**
     * Create a simple single-message request
     */
    fun createSimpleRequest(prompt: String): GeminiRequest {
        return GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(prompt))
                )
            ),
            generationConfig = GenerationConfig(
                temperature = 0.7f,
                maxOutputTokens = 1024
            )
        )
    }

    /**
     * Extract text from Gemini response
     */
    fun extractText(response: GeminiResponse): String? {
        return response.candidates?.firstOrNull()
            ?.content?.parts?.firstOrNull()
            ?.text
    }
}

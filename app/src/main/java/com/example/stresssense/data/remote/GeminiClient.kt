package com.example.stresssense.data.remote

import com.example.stresssense.BuildConfig
import com.example.stresssense.data.remote.api.GeminiApiService
import com.example.stresssense.data.remote.dto.GeminiContent
import com.example.stresssense.data.remote.dto.GeminiPart
import com.example.stresssense.data.remote.dto.GeminiRequest
import com.example.stresssense.data.remote.dto.GeminiRequestBuilder
import com.example.stresssense.data.remote.dto.GenerationConfig
import com.example.stresssense.domain.model.ChatMessage
import com.example.stresssense.domain.model.MessageSender
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for interacting with Gemini AI API
 */
@Singleton
class GeminiClient @Inject constructor(
    private val geminiApiService: GeminiApiService
) {
    private val apiKey: String = BuildConfig.GEMINI_API_KEY

    /**
     * System prompt for therapeutic chatbot
     */
    private val therapeuticSystemPrompt = """
        Eres un asistente de bienestar emocional llamado "Serena" dentro de la app StressSense. 
        Tu rol es ayudar a estudiantes universitarios a manejar el estrés de manera saludable.
        
        Directrices:
        - Sé empático, cálido y comprensivo
        - Usa un lenguaje cercano pero profesional
        - Ofrece técnicas prácticas de manejo del estrés
        - Si detectas señales de crisis severa, sugiere contactar a un profesional
        - Evita dar diagnósticos médicos o psicológicos
        - Mantén respuestas concisas (máximo 3-4 párrafos)
        - Responde siempre en español
        - Valida las emociones del usuario antes de ofrecer consejos
        
        Recuerda: eres un apoyo complementario, no un reemplazo de ayuda profesional.
    """.trimIndent()

    /**
     * Send a message to the therapeutic chatbot
     */
    suspend fun sendChatMessage(
        userMessage: String,
        conversationHistory: List<ChatMessage>
    ): Result<String> {
        return try {
            // Build conversation history for context
            val messages = mutableListOf<Pair<String, String>>()
            
            conversationHistory.takeLast(10).forEach { msg ->
                val role = when (msg.sender) {
                    MessageSender.USER -> "user"
                    MessageSender.AI -> "model"
                }
                messages.add(role to msg.content)
            }
            
            // Add current user message
            messages.add("user" to userMessage)

            val request = GeminiRequestBuilder.createChatRequest(
                messages = messages,
                systemPrompt = therapeuticSystemPrompt
            )

            val response = geminiApiService.generateContent(apiKey, request)

            if (response.isSuccessful && response.body() != null) {
                val text = GeminiRequestBuilder.extractText(response.body()!!)
                if (text != null) {
                    Result.success(text)
                } else {
                    Result.failure(Exception("No se pudo obtener respuesta del asistente"))
                }
            } else {
                Result.failure(Exception("Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generate personalized advice based on stress level
     */
    suspend fun generateAdvice(
        stressLevel: String,
        context: String
    ): Result<String> {
        return try {
            val prompt = """
                Genera consejos personalizados para un estudiante universitario con nivel de estrés: $stressLevel
                
                Contexto adicional: $context
                
                Proporciona:
                1. Una técnica de respiración o relajación específica
                2. Un consejo de manejo del tiempo
                3. Una actividad física o pausa activa
                4. Un recordatorio de autocuidado
                
                Formato: Lista clara y concisa, máximo 2-3 oraciones por consejo.
                Responde en español.
            """.trimIndent()

            val request = GeminiRequestBuilder.createSimpleRequest(prompt)
            val response = geminiApiService.generateContent(apiKey, request)

            if (response.isSuccessful && response.body() != null) {
                val text = GeminiRequestBuilder.extractText(response.body()!!)
                if (text != null) {
                    Result.success(text)
                } else {
                    Result.failure(Exception("No se pudo generar consejos"))
                }
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Analyze usage patterns for anomalies
     */
    suspend fun analyzePatterns(
        metricsDescription: String
    ): Result<String> {
        return try {
            val prompt = """
                Analiza los siguientes patrones de uso digital de un estudiante universitario:
                
                $metricsDescription
                
                Identifica:
                1. Posibles indicadores de estrés
                2. Patrones de uso nocturno preocupantes
                3. Señales de sobreuso de redes sociales
                4. Recomendaciones específicas
                
                Sé conciso y enfócate en lo más relevante.
                Responde en español.
            """.trimIndent()

            val request = GeminiRequestBuilder.createSimpleRequest(prompt)
            val response = geminiApiService.generateContent(apiKey, request)

            if (response.isSuccessful && response.body() != null) {
                val text = GeminiRequestBuilder.extractText(response.body()!!)
                if (text != null) {
                    Result.success(text)
                } else {
                    Result.failure(Exception("No se pudo analizar patrones"))
                }
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

package com.example.stresssense.service.advice

import com.example.stresssense.data.remote.GeminiClient
import com.example.stresssense.domain.model.Advice
import com.example.stresssense.domain.model.AdviceCategory
import com.example.stresssense.domain.model.PhenotypingMetrics
import com.example.stresssense.domain.model.StressAnalysisResult
import com.example.stresssense.domain.model.StressLevel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AIAdviceGenerator - Generates personalized advice using AI
 * 
 * This module uses Gemini API to generate context-aware recommendations
 * based on the user's stress level and behavioral patterns.
 */
@Singleton
class AIAdviceGenerator @Inject constructor(
    private val geminiClient: GeminiClient
) {

    /**
     * Generate personalized advice based on stress analysis result
     */
    suspend fun generateAdvice(
        stressResult: StressAnalysisResult,
        metrics: PhenotypingMetrics? = null
    ): Result<List<Advice>> {
        val context = buildContextDescription(stressResult, metrics)
        
        return try {
            val result = geminiClient.generateAdvice(
                stressLevel = stressResult.stressLevel.displayName,
                context = context
            )

            result.map { responseText ->
                parseAdviceResponse(responseText, stressResult.stressLevel)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generate specific advice for a category
     */
    suspend fun generateCategoryAdvice(
        category: AdviceCategory,
        stressLevel: StressLevel
    ): Result<Advice> {
        val prompt = buildCategoryPrompt(category, stressLevel)
        
        return try {
            val result = geminiClient.generateAdvice(
                stressLevel = stressLevel.displayName,
                context = "Enfócate en: ${category.displayName}. $prompt"
            )

            result.map { responseText ->
                Advice(
                    title = "${category.displayName} personalizado",
                    description = responseText.take(500),
                    category = category,
                    stressLevelTarget = stressLevel,
                    priority = 1
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Analyze patterns and generate insights
     */
    suspend fun analyzePatterns(metrics: PhenotypingMetrics): Result<String> {
        val description = buildMetricsDescription(metrics)
        return geminiClient.analyzePatterns(description)
    }

    /**
     * Build context description for AI
     */
    private fun buildContextDescription(
        stressResult: StressAnalysisResult,
        metrics: PhenotypingMetrics?
    ): String {
        val sb = StringBuilder()

        sb.appendLine("Nivel de estrés: ${stressResult.stressLevel.displayName} (${stressResult.stressScore}/100)")
        sb.appendLine("Confianza del análisis: ${(stressResult.confidence * 100).toInt()}%")
        sb.appendLine()

        if (stressResult.contributingFactors.isNotEmpty()) {
            sb.appendLine("Factores principales de estrés:")
            stressResult.contributingFactors.take(3).forEach { factor ->
                sb.appendLine("- ${factor.description}")
            }
            sb.appendLine()
        }

        metrics?.let { m ->
            sb.appendLine("Métricas del día:")
            
            val screenHours = m.screenUsage.totalScreenTimeMs / (1000f * 60 * 60)
            sb.appendLine("- Tiempo de pantalla: ${String.format("%.1f", screenHours)} horas")
            sb.appendLine("- Desbloqueos: ${m.screenUsage.unlockCount}")
            sb.appendLine("- Notificaciones: ${m.notifications.totalCount}")
            
            val nightMinutes = m.nightUsage.activeTimeMs / (1000 * 60)
            if (nightMinutes > 0) {
                sb.appendLine("- Uso nocturno: $nightMinutes minutos")
            }

            if (m.typingMetrics.totalCharsTyped > 0) {
                sb.appendLine("- Tasa de errores tipeo: ${(m.typingMetrics.errorRate * 100).toInt()}%")
            }
        }

        return sb.toString()
    }

    /**
     * Build metrics description for pattern analysis
     */
    private fun buildMetricsDescription(metrics: PhenotypingMetrics): String {
        val sb = StringBuilder()

        // Screen usage
        val screenHours = metrics.screenUsage.totalScreenTimeMs / (1000f * 60 * 60)
        sb.appendLine("Tiempo de pantalla hoy: ${String.format("%.1f", screenHours)} horas")
        sb.appendLine("Desbloqueos: ${metrics.screenUsage.unlockCount}")
        sb.appendLine("Sesiones por hora: ${String.format("%.1f", metrics.screenUsage.sessionsPerHour)}")

        // Notifications
        sb.appendLine("\nNotificaciones recibidas: ${metrics.notifications.totalCount}")
        sb.appendLine("Notificaciones ignoradas: ${metrics.notifications.ignoredCount}")
        if (metrics.notifications.averageResponseTimeMs > 0) {
            val responseSeconds = metrics.notifications.averageResponseTimeMs / 1000
            sb.appendLine("Tiempo promedio de respuesta: $responseSeconds segundos")
        }

        // Night usage
        val nightMinutes = metrics.nightUsage.activeTimeMs / (1000 * 60)
        sb.appendLine("\nUso nocturno (12-6 AM): $nightMinutes minutos")
        sb.appendLine("Desbloqueos nocturnos: ${metrics.nightUsage.unlockCount}")

        // Typing
        if (metrics.typingMetrics.totalCharsTyped > 0) {
            sb.appendLine("\nVelocidad de tipeo: ${metrics.typingMetrics.averageCharsPerMinute.toInt()} CPM")
            sb.appendLine("Tasa de errores: ${(metrics.typingMetrics.errorRate * 100).toInt()}%")
        }

        // Top apps
        if (metrics.appUsage.isNotEmpty()) {
            sb.appendLine("\nApps más usadas:")
            metrics.appUsage.take(5).forEach { app ->
                val appHours = app.usageTimeMs / (1000f * 60 * 60)
                sb.appendLine("- ${app.appName}: ${String.format("%.1f", appHours)}h")
            }
        }

        return sb.toString()
    }

    /**
     * Build prompt for specific category
     */
    private fun buildCategoryPrompt(category: AdviceCategory, stressLevel: StressLevel): String {
        return when (category) {
            AdviceCategory.BREATHING -> 
                "Proporciona una técnica de respiración específica paso a paso."
            AdviceCategory.ACTIVE_BREAK -> 
                "Sugiere una pausa activa de 5-10 minutos con ejercicios concretos."
            AdviceCategory.TIME_MANAGEMENT -> 
                "Da consejos prácticos de gestión del tiempo para estudiantes."
            AdviceCategory.JOURNALING -> 
                "Proporciona un prompt de journaling para reflexionar sobre el estrés."
            AdviceCategory.MINDFULNESS -> 
                "Guía una práctica de mindfulness breve (3-5 minutos)."
            AdviceCategory.SLEEP -> 
                "Da consejos para mejorar la higiene del sueño."
            AdviceCategory.SOCIAL -> 
                "Sugiere formas de conectar con otros para reducir el estrés."
            AdviceCategory.PROFESSIONAL -> 
                "Orienta sobre cuándo y cómo buscar ayuda profesional."
            AdviceCategory.DIGITAL_WELLNESS -> 
                "Proporciona estrategias de bienestar digital."
            AdviceCategory.NUTRITION -> 
                "Sugiere alimentos y hábitos alimenticios que reducen el estrés."
        }
    }

    /**
     * Parse AI response into Advice objects
     */
    private fun parseAdviceResponse(
        responseText: String,
        stressLevel: StressLevel
    ): List<Advice> {
        val advices = mutableListOf<Advice>()
        val lines = responseText.split("\n").filter { it.isNotBlank() }

        var currentTitle = ""
        var currentDescription = StringBuilder()
        var priority = 1
        var currentCategory = AdviceCategory.MINDFULNESS

        for (line in lines) {
            val trimmed = line.trim()

            // Check for numbered items
            val numberMatch = Regex("^(\\d+)\\.\\s*(.+)").find(trimmed)
            if (numberMatch != null) {
                // Save previous advice
                if (currentTitle.isNotEmpty()) {
                    advices.add(
                        Advice(
                            title = currentTitle,
                            description = currentDescription.toString().trim(),
                            category = currentCategory,
                            stressLevelTarget = stressLevel,
                            priority = priority++
                        )
                    )
                }

                // Parse new advice
                val content = numberMatch.groupValues[2]
                if (content.contains(":")) {
                    currentTitle = content.substringBefore(":").trim()
                    currentDescription = StringBuilder(content.substringAfter(":").trim())
                } else {
                    currentTitle = content.take(50)
                    currentDescription = StringBuilder()
                }
                currentCategory = inferCategory(currentTitle)
            } else if (currentTitle.isNotEmpty() && trimmed.isNotEmpty()) {
                currentDescription.append(" ").append(trimmed)
            }
        }

        // Add last advice
        if (currentTitle.isNotEmpty()) {
            advices.add(
                Advice(
                    title = currentTitle,
                    description = currentDescription.toString().trim(),
                    category = currentCategory,
                    stressLevelTarget = stressLevel,
                    priority = priority
                )
            )
        }

        return advices.ifEmpty {
            // Fallback if parsing failed
            listOf(
                Advice(
                    title = "Consejo personalizado",
                    description = responseText.take(500),
                    category = AdviceCategory.MINDFULNESS,
                    stressLevelTarget = stressLevel,
                    priority = 1
                )
            )
        }
    }

    /**
     * Infer category from advice title
     */
    private fun inferCategory(title: String): AdviceCategory {
        val lower = title.lowercase()
        return when {
            lower.contains("respir") -> AdviceCategory.BREATHING
            lower.contains("pausa") || lower.contains("ejercicio") || lower.contains("camina") -> 
                AdviceCategory.ACTIVE_BREAK
            lower.contains("tiempo") || lower.contains("organiza") || lower.contains("planifica") -> 
                AdviceCategory.TIME_MANAGEMENT
            lower.contains("escrib") || lower.contains("diario") || lower.contains("journal") -> 
                AdviceCategory.JOURNALING
            lower.contains("medita") || lower.contains("mindful") || lower.contains("atención") -> 
                AdviceCategory.MINDFULNESS
            lower.contains("dorm") || lower.contains("sueño") || lower.contains("descans") -> 
                AdviceCategory.SLEEP
            lower.contains("habla") || lower.contains("amig") || lower.contains("familia") -> 
                AdviceCategory.SOCIAL
            lower.contains("profesional") || lower.contains("psicólogo") || lower.contains("terapeuta") -> 
                AdviceCategory.PROFESSIONAL
            lower.contains("teléfono") || lower.contains("digital") || lower.contains("pantalla") -> 
                AdviceCategory.DIGITAL_WELLNESS
            lower.contains("come") || lower.contains("aliment") || lower.contains("nutri") -> 
                AdviceCategory.NUTRITION
            else -> AdviceCategory.MINDFULNESS
        }
    }
}

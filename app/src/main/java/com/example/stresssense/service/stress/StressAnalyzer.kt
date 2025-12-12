package com.example.stresssense.service.stress

import com.example.stresssense.domain.model.AppCategory
import com.example.stresssense.domain.model.PhenotypingMetrics
import com.example.stresssense.domain.model.StressAnalysisResult
import com.example.stresssense.domain.model.StressFactor
import com.example.stresssense.domain.model.StressFactorType
import com.example.stresssense.domain.model.StressLevel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * StressAnalyzer - Main module for stress level detection
 * 
 * This module receives phenotyping metrics, normalizes them,
 * applies heuristic rules and a basic AI model to determine stress level.
 * 
 * OUTPUT: StressLevel (LOW, MEDIUM, HIGH, CRITICAL) with score 0-100
 */
@Singleton
class StressAnalyzer @Inject constructor() {

    /**
     * Analyze stress from phenotyping metrics
     * 
     * ALGORITHM:
     * 1. Normalize all metrics to 0-1 scale
     * 2. Apply heuristic rules based on research thresholds
     * 3. Calculate weighted score
     * 4. Apply ML-inspired adjustments
     * 5. Return stress level with contributing factors
     */
    fun analyze(metrics: PhenotypingMetrics): StressAnalysisResult {
        val normalizer = MetricsNormalizer()
        val heuristicsEngine = HeuristicRulesEngine()

        // Step 1: Normalize metrics
        val normalizedMetrics = normalizer.normalize(metrics)

        // Step 2: Apply heuristic rules
        val factors = heuristicsEngine.evaluate(metrics, normalizedMetrics)

        // Step 3: Calculate weighted score
        val baseScore = calculateWeightedScore(factors)

        // Step 4: Apply ML-inspired adjustments
        val adjustedScore = applyMLAdjustments(baseScore, normalizedMetrics, metrics)

        // Step 5: Determine level and generate result
        val stressLevel = StressLevel.fromScore(adjustedScore)
        val confidence = calculateConfidence(factors, metrics)

        return StressAnalysisResult(
            stressLevel = stressLevel,
            stressScore = adjustedScore,
            confidence = confidence,
            contributingFactors = factors.sortedByDescending { it.contribution },
            recommendations = generateRecommendations(stressLevel, factors)
        )
    }

    private fun calculateWeightedScore(factors: List<StressFactor>): Int {
        if (factors.isEmpty()) return 0

        var totalWeightedScore = 0f
        var totalWeight = 0f

        factors.forEach { factor ->
            totalWeightedScore += factor.normalizedValue * factor.type.weight * 100
            totalWeight += factor.type.weight
        }

        return if (totalWeight > 0) {
            (totalWeightedScore / totalWeight).toInt().coerceIn(0, 100)
        } else 0
    }

    /**
     * Apply ML-inspired adjustments based on pattern detection
     * 
     * This simulates what a trained model would do:
     * - Detect anomaly patterns
     * - Consider time-of-day effects
     * - Account for usage spikes
     */
    private fun applyMLAdjustments(
        baseScore: Int,
        normalized: NormalizedMetrics,
        raw: PhenotypingMetrics
    ): Int {
        var adjustedScore = baseScore.toFloat()

        // Anomaly detection: sudden spikes in usage
        if (normalized.screenTimeNorm > 0.8f && normalized.unlockFrequencyNorm > 0.7f) {
            adjustedScore *= 1.15f // 15% increase for compulsive patterns
        }

        // Night usage penalty (sleep disruption is significant)
        if (normalized.nightActivityNorm > 0.5f) {
            adjustedScore *= 1.2f // 20% increase
        }

        // Social media overuse pattern
        val socialMediaTime = raw.appUsage
            .filter { it.category == AppCategory.SOCIAL_MEDIA }
            .sumOf { it.usageTimeMs }
        val totalAppTime = raw.appUsage.sumOf { it.usageTimeMs }
        
        if (totalAppTime > 0) {
            val socialRatio = socialMediaTime.toFloat() / totalAppTime
            if (socialRatio > 0.4f) { // >40% time on social media
                adjustedScore *= 1.1f
            }
        }

        // Typing stress pattern (high error rate with fast typing = frustration)
        if (normalized.typingErrorNorm > 0.5f && raw.typingMetrics.averageCharsPerMinute > 200) {
            adjustedScore *= 1.1f
        }

        // Positive adjustment: low notification interaction might indicate healthy boundaries
        val interactionRate = if (raw.notifications.totalCount > 0) {
            raw.notifications.interactedCount.toFloat() / raw.notifications.totalCount
        } else 1f
        
        if (interactionRate < 0.3f && raw.notifications.totalCount > 20) {
            // Ignoring many notifications could be positive (boundaries) or negative (overwhelm)
            // Check if screen time is also low
            if (normalized.screenTimeNorm < 0.3f) {
                adjustedScore *= 0.9f // Healthy boundaries
            } else {
                adjustedScore *= 1.05f // Overwhelm signal
            }
        }

        return adjustedScore.toInt().coerceIn(0, 100)
    }

    private fun calculateConfidence(
        factors: List<StressFactor>,
        metrics: PhenotypingMetrics
    ): Float {
        // Confidence based on data availability
        var dataPoints = 0
        var maxDataPoints = 6

        if (metrics.screenUsage.totalScreenTimeMs > 0) dataPoints++
        if (metrics.screenUsage.unlockCount > 0) dataPoints++
        if (metrics.notifications.totalCount > 0) dataPoints++
        if (metrics.typingMetrics.totalCharsTyped > 0) dataPoints++
        if (metrics.appUsage.isNotEmpty()) dataPoints++
        if (metrics.nightUsage.activeTimeMs > 0 || metrics.nightUsage.unlockCount > 0) dataPoints++

        val dataConfidence = dataPoints.toFloat() / maxDataPoints

        // Factor diversity confidence
        val factorConfidence = (factors.size.toFloat() / 4f).coerceIn(0f, 1f)

        return ((dataConfidence + factorConfidence) / 2).coerceIn(0.1f, 1f)
    }

    private fun generateRecommendations(
        level: StressLevel,
        factors: List<StressFactor>
    ): List<String> {
        val recommendations = mutableListOf<String>()

        when (level) {
            StressLevel.LOW -> {
                recommendations.add("¡Excelente! Mantén tus hábitos actuales.")
            }
            StressLevel.MEDIUM -> {
                recommendations.add("Considera tomar pequeñas pausas durante el día.")
                recommendations.add("Practica ejercicios de respiración por 5 minutos.")
            }
            StressLevel.HIGH -> {
                recommendations.add("Es momento de desconectarte un rato del dispositivo.")
                recommendations.add("Intenta una caminata corta o estiramiento.")
                recommendations.add("Habla con alguien de confianza sobre cómo te sientes.")
            }
            StressLevel.CRITICAL -> {
                recommendations.add("Tu bienestar es prioridad. Considera hablar con un profesional.")
                recommendations.add("Activa el modo 'No molestar' por un tiempo.")
                recommendations.add("Realiza actividades que disfrutes y te relajen.")
            }
        }

        // Factor-specific recommendations
        factors.take(2).forEach { factor ->
            when (factor.type) {
                StressFactorType.NIGHT_USAGE ->
                    recommendations.add("Evita usar el teléfono 1 hora antes de dormir.")
                StressFactorType.SOCIAL_MEDIA_OVERUSE ->
                    recommendations.add("Establece límites de tiempo para redes sociales.")
                StressFactorType.NOTIFICATION_OVERLOAD ->
                    recommendations.add("Silencia notificaciones no esenciales.")
                StressFactorType.EXCESSIVE_SCREEN_TIME ->
                    recommendations.add("Programa descansos visuales cada 20 minutos.")
                else -> {}
            }
        }

        return recommendations.distinct().take(5)
    }
}

/**
 * Normalizes raw metrics to 0-1 scale for analysis
 */
class MetricsNormalizer {

    // Thresholds based on research on healthy digital habits
    companion object {
        const val MAX_HEALTHY_SCREEN_TIME_MS = 6 * 60 * 60 * 1000L // 6 hours
        const val MAX_HEALTHY_UNLOCKS = 80
        const val MAX_HEALTHY_NOTIFICATIONS = 100
        const val MAX_HEALTHY_NIGHT_ACTIVITY_MS = 60 * 60 * 1000L // 1 hour
        const val MAX_TYPING_ERROR_RATE = 0.3f
        const val MAX_SOCIAL_MEDIA_HOURS = 3f
    }

    fun normalize(metrics: PhenotypingMetrics): NormalizedMetrics {
        return NormalizedMetrics(
            screenTimeNorm = (metrics.screenUsage.totalScreenTimeMs.toFloat() / MAX_HEALTHY_SCREEN_TIME_MS)
                .coerceIn(0f, 1f),
            unlockFrequencyNorm = (metrics.screenUsage.unlockCount.toFloat() / MAX_HEALTHY_UNLOCKS)
                .coerceIn(0f, 1f),
            notificationLoadNorm = (metrics.notifications.totalCount.toFloat() / MAX_HEALTHY_NOTIFICATIONS)
                .coerceIn(0f, 1f),
            nightActivityNorm = (metrics.nightUsage.activeTimeMs.toFloat() / MAX_HEALTHY_NIGHT_ACTIVITY_MS)
                .coerceIn(0f, 1f),
            typingErrorNorm = (metrics.typingMetrics.errorRate / MAX_TYPING_ERROR_RATE)
                .coerceIn(0f, 1f),
            socialMediaNorm = calculateSocialMediaNorm(metrics)
        )
    }

    private fun calculateSocialMediaNorm(metrics: PhenotypingMetrics): Float {
        val socialMediaTime = metrics.appUsage
            .filter { it.category == AppCategory.SOCIAL_MEDIA }
            .sumOf { it.usageTimeMs }
        val socialHours = socialMediaTime / (1000f * 60 * 60)
        return (socialHours / MAX_SOCIAL_MEDIA_HOURS).coerceIn(0f, 1f)
    }
}

/**
 * Normalized metrics data class
 */
data class NormalizedMetrics(
    val screenTimeNorm: Float = 0f,
    val unlockFrequencyNorm: Float = 0f,
    val notificationLoadNorm: Float = 0f,
    val nightActivityNorm: Float = 0f,
    val typingErrorNorm: Float = 0f,
    val socialMediaNorm: Float = 0f
)

/**
 * Heuristic rules engine for stress factor detection
 */
class HeuristicRulesEngine {

    /**
     * Evaluate metrics and return stress contributing factors
     */
    fun evaluate(
        raw: PhenotypingMetrics,
        normalized: NormalizedMetrics
    ): List<StressFactor> {
        val factors = mutableListOf<StressFactor>()

        // Rule 1: Excessive Screen Time (>4 hours)
        if (raw.screenUsage.totalScreenTimeMs > 4 * 60 * 60 * 1000) {
            val hours = raw.screenUsage.totalScreenTimeMs / (1000f * 60 * 60)
            factors.add(
                StressFactor(
                    type = StressFactorType.EXCESSIVE_SCREEN_TIME,
                    contribution = normalized.screenTimeNorm * StressFactorType.EXCESSIVE_SCREEN_TIME.weight,
                    value = hours,
                    normalizedValue = normalized.screenTimeNorm,
                    description = "Tiempo de pantalla: ${String.format("%.1f", hours)} horas"
                )
            )
        }

        // Rule 2: High Unlock Frequency (>50/day)
        if (raw.screenUsage.unlockCount > 50) {
            factors.add(
                StressFactor(
                    type = StressFactorType.HIGH_UNLOCK_FREQUENCY,
                    contribution = normalized.unlockFrequencyNorm * StressFactorType.HIGH_UNLOCK_FREQUENCY.weight,
                    value = raw.screenUsage.unlockCount.toFloat(),
                    normalizedValue = normalized.unlockFrequencyNorm,
                    description = "${raw.screenUsage.unlockCount} desbloqueos del dispositivo"
                )
            )
        }

        // Rule 3: Notification Overload (>50/day)
        if (raw.notifications.totalCount > 50) {
            factors.add(
                StressFactor(
                    type = StressFactorType.NOTIFICATION_OVERLOAD,
                    contribution = normalized.notificationLoadNorm * StressFactorType.NOTIFICATION_OVERLOAD.weight,
                    value = raw.notifications.totalCount.toFloat(),
                    normalizedValue = normalized.notificationLoadNorm,
                    description = "${raw.notifications.totalCount} notificaciones recibidas"
                )
            )
        }

        // Rule 4: Night Usage (>15 min between 12-6 AM)
        if (raw.nightUsage.activeTimeMs > 15 * 60 * 1000) {
            val minutes = raw.nightUsage.activeTimeMs / (1000f * 60)
            factors.add(
                StressFactor(
                    type = StressFactorType.NIGHT_USAGE,
                    contribution = normalized.nightActivityNorm * StressFactorType.NIGHT_USAGE.weight,
                    value = minutes,
                    normalizedValue = normalized.nightActivityNorm,
                    description = "${minutes.toInt()} minutos de uso nocturno (12-6 AM)"
                )
            )
        }

        // Rule 5: Erratic Typing (error rate >10%)
        if (raw.typingMetrics.errorRate > 0.1f) {
            factors.add(
                StressFactor(
                    type = StressFactorType.ERRATIC_TYPING,
                    contribution = normalized.typingErrorNorm * StressFactorType.ERRATIC_TYPING.weight,
                    value = raw.typingMetrics.errorRate * 100,
                    normalizedValue = normalized.typingErrorNorm,
                    description = "${(raw.typingMetrics.errorRate * 100).toInt()}% tasa de errores de tipeo"
                )
            )
        }

        // Rule 6: Social Media Overuse (>1.5 hours)
        val socialMediaMs = raw.appUsage
            .filter { it.category == AppCategory.SOCIAL_MEDIA }
            .sumOf { it.usageTimeMs }
        if (socialMediaMs > 90 * 60 * 1000) {
            val hours = socialMediaMs / (1000f * 60 * 60)
            factors.add(
                StressFactor(
                    type = StressFactorType.SOCIAL_MEDIA_OVERUSE,
                    contribution = normalized.socialMediaNorm * StressFactorType.SOCIAL_MEDIA_OVERUSE.weight,
                    value = hours,
                    normalizedValue = normalized.socialMediaNorm,
                    description = "${String.format("%.1f", hours)} horas en redes sociales"
                )
            )
        }

        return factors
    }
}

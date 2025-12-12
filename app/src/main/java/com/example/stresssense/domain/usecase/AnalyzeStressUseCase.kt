package com.example.stresssense.domain.usecase

import com.example.stresssense.domain.model.PhenotypingMetrics
import com.example.stresssense.domain.model.StressAnalysisResult
import com.example.stresssense.domain.model.StressFactor
import com.example.stresssense.domain.model.StressFactorType
import com.example.stresssense.domain.model.StressLevel
import com.example.stresssense.domain.repository.PhenotypingRepository
import com.example.stresssense.domain.repository.StressRepository
import javax.inject.Inject

/**
 * Use case for analyzing stress based on phenotyping metrics
 */
class AnalyzeStressUseCase @Inject constructor(
    private val phenotypingRepository: PhenotypingRepository,
    private val stressRepository: StressRepository
) {

    /**
     * Analyze current stress level based on latest metrics
     */
    suspend operator fun invoke(): StressAnalysisResult {
        val metrics = phenotypingRepository.getLatestMetrics()
        val result = analyzeMetrics(metrics)
        stressRepository.saveStressResult(result)
        return result
    }

    /**
     * Analyze stress from specific metrics
     */
    fun analyzeMetrics(metrics: PhenotypingMetrics): StressAnalysisResult {
        val factors = mutableListOf<StressFactor>()
        var totalWeightedScore = 0f
        var totalWeight = 0f

        // 1. Screen Time Analysis
        val screenTimeFactor = analyzeScreenTime(metrics)
        if (screenTimeFactor != null) {
            factors.add(screenTimeFactor)
            totalWeightedScore += screenTimeFactor.normalizedValue * screenTimeFactor.type.weight
            totalWeight += screenTimeFactor.type.weight
        }

        // 2. Unlock Frequency Analysis
        val unlockFactor = analyzeUnlockFrequency(metrics)
        if (unlockFactor != null) {
            factors.add(unlockFactor)
            totalWeightedScore += unlockFactor.normalizedValue * unlockFactor.type.weight
            totalWeight += unlockFactor.type.weight
        }

        // 3. Notification Analysis
        val notificationFactor = analyzeNotifications(metrics)
        if (notificationFactor != null) {
            factors.add(notificationFactor)
            totalWeightedScore += notificationFactor.normalizedValue * notificationFactor.type.weight
            totalWeight += notificationFactor.type.weight
        }

        // 4. Night Usage Analysis
        val nightFactor = analyzeNightUsage(metrics)
        if (nightFactor != null) {
            factors.add(nightFactor)
            totalWeightedScore += nightFactor.normalizedValue * nightFactor.type.weight
            totalWeight += nightFactor.type.weight
        }

        // 5. Typing Behavior Analysis
        val typingFactor = analyzeTypingBehavior(metrics)
        if (typingFactor != null) {
            factors.add(typingFactor)
            totalWeightedScore += typingFactor.normalizedValue * typingFactor.type.weight
            totalWeight += typingFactor.type.weight
        }

        // 6. Social Media Usage Analysis
        val socialMediaFactor = analyzeSocialMediaUsage(metrics)
        if (socialMediaFactor != null) {
            factors.add(socialMediaFactor)
            totalWeightedScore += socialMediaFactor.normalizedValue * socialMediaFactor.type.weight
            totalWeight += socialMediaFactor.type.weight
        }

        // Calculate final score
        val stressScore = if (totalWeight > 0) {
            ((totalWeightedScore / totalWeight) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }

        val stressLevel = StressLevel.fromScore(stressScore)
        val confidence = if (factors.size >= 3) 0.8f else factors.size * 0.25f

        return StressAnalysisResult(
            stressLevel = stressLevel,
            stressScore = stressScore,
            confidence = confidence.coerceIn(0f, 1f),
            contributingFactors = factors.sortedByDescending { it.contribution },
            recommendations = generateRecommendations(stressLevel, factors)
        )
    }

    private fun analyzeScreenTime(metrics: PhenotypingMetrics): StressFactor? {
        val screenTimeHours = metrics.screenUsage.totalScreenTimeMs / (1000 * 60 * 60f)

        // Threshold: > 6 hours = high stress indicator
        val normalized = (screenTimeHours / 8f).coerceIn(0f, 1f)

        return if (screenTimeHours > 2) {
            StressFactor(
                type = StressFactorType.EXCESSIVE_SCREEN_TIME,
                contribution = normalized * StressFactorType.EXCESSIVE_SCREEN_TIME.weight,
                value = screenTimeHours,
                normalizedValue = normalized,
                description = "Tiempo de pantalla: ${String.format("%.1f", screenTimeHours)} horas"
            )
        } else null
    }

    private fun analyzeUnlockFrequency(metrics: PhenotypingMetrics): StressFactor? {
        val unlockCount = metrics.screenUsage.unlockCount

        // Threshold: > 50 unlocks/day = anxiety indicator
        val normalized = (unlockCount / 80f).coerceIn(0f, 1f)

        return if (unlockCount > 20) {
            StressFactor(
                type = StressFactorType.HIGH_UNLOCK_FREQUENCY,
                contribution = normalized * StressFactorType.HIGH_UNLOCK_FREQUENCY.weight,
                value = unlockCount.toFloat(),
                normalizedValue = normalized,
                description = "$unlockCount desbloqueos del dispositivo"
            )
        } else null
    }

    private fun analyzeNotifications(metrics: PhenotypingMetrics): StressFactor? {
        val notifCount = metrics.notifications.totalCount
        val ignoredRatio = if (notifCount > 0) {
            metrics.notifications.ignoredCount.toFloat() / notifCount
        } else 0f

        // High notification count with many ignored = overwhelm
        val normalized = ((notifCount / 100f) * (1 + ignoredRatio)).coerceIn(0f, 1f)

        return if (notifCount > 30) {
            StressFactor(
                type = StressFactorType.NOTIFICATION_OVERLOAD,
                contribution = normalized * StressFactorType.NOTIFICATION_OVERLOAD.weight,
                value = notifCount.toFloat(),
                normalizedValue = normalized,
                description = "$notifCount notificaciones recibidas"
            )
        } else null
    }

    private fun analyzeNightUsage(metrics: PhenotypingMetrics): StressFactor? {
        val nightActiveMinutes = metrics.nightUsage.activeTimeMs / (1000 * 60f)

        // Threshold: > 30 minutes between 12-6 AM = sleep disruption
        val normalized = (nightActiveMinutes / 60f).coerceIn(0f, 1f)

        return if (nightActiveMinutes > 15) {
            StressFactor(
                type = StressFactorType.NIGHT_USAGE,
                contribution = normalized * StressFactorType.NIGHT_USAGE.weight,
                value = nightActiveMinutes,
                normalizedValue = normalized,
                description = "${nightActiveMinutes.toInt()} minutos de uso nocturno (12-6 AM)"
            )
        } else null
    }

    private fun analyzeTypingBehavior(metrics: PhenotypingMetrics): StressFactor? {
        val errorRate = metrics.typingMetrics.errorRate

        // High error rate = stress/frustration indicator
        val normalized = (errorRate / 0.3f).coerceIn(0f, 1f)

        return if (errorRate > 0.1f) {
            StressFactor(
                type = StressFactorType.ERRATIC_TYPING,
                contribution = normalized * StressFactorType.ERRATIC_TYPING.weight,
                value = errorRate * 100,
                normalizedValue = normalized,
                description = "${(errorRate * 100).toInt()}% tasa de errores de tipeo"
            )
        } else null
    }

    private fun analyzeSocialMediaUsage(metrics: PhenotypingMetrics): StressFactor? {
        val socialMediaApps = metrics.appUsage.filter {
            it.category == com.example.stresssense.domain.model.AppCategory.SOCIAL_MEDIA
        }
        val totalSocialTimeMs = socialMediaApps.sumOf { it.usageTimeMs }
        val totalSocialHours = totalSocialTimeMs / (1000 * 60 * 60f)

        // Threshold: > 2 hours of social media = overuse
        val normalized = (totalSocialHours / 4f).coerceIn(0f, 1f)

        return if (totalSocialHours > 1) {
            StressFactor(
                type = StressFactorType.SOCIAL_MEDIA_OVERUSE,
                contribution = normalized * StressFactorType.SOCIAL_MEDIA_OVERUSE.weight,
                value = totalSocialHours,
                normalizedValue = normalized,
                description = "${String.format("%.1f", totalSocialHours)} horas en redes sociales"
            )
        } else null
    }

    private fun generateRecommendations(
        level: StressLevel,
        factors: List<StressFactor>
    ): List<String> {
        val recommendations = mutableListOf<String>()

        // Based on stress level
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

        // Based on specific factors
        factors.take(2).forEach { factor ->
            when (factor.type) {
                StressFactorType.NIGHT_USAGE ->
                    recommendations.add("Evita usar el teléfono 1 hora antes de dormir.")
                StressFactorType.SOCIAL_MEDIA_OVERUSE ->
                    recommendations.add("Establece límites de tiempo para redes sociales.")
                StressFactorType.NOTIFICATION_OVERLOAD ->
                    recommendations.add("Silencia notificaciones no esenciales.")
                else -> {}
            }
        }

        return recommendations.distinct().take(5)
    }
}

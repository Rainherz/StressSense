package com.example.stresssense.domain.model

/**
 * Result of stress analysis containing level, score, and contributing factors
 */
data class StressAnalysisResult(
    val timestamp: Long = System.currentTimeMillis(),
    val stressLevel: StressLevel,
    val stressScore: Int, // 0-100
    val confidence: Float, // 0.0-1.0
    val contributingFactors: List<StressFactor>,
    val recommendations: List<String> = emptyList()
)

/**
 * Individual factors contributing to stress level
 */
data class StressFactor(
    val type: StressFactorType,
    val contribution: Float, // 0.0-1.0 how much this factor contributes
    val value: Float, // Actual measured value
    val normalizedValue: Float, // Normalized 0-1
    val description: String
)

/**
 * Types of stress contributing factors
 */
enum class StressFactorType(val displayName: String, val weight: Float) {
    EXCESSIVE_SCREEN_TIME("Tiempo de pantalla excesivo", 0.15f),
    HIGH_UNLOCK_FREQUENCY("Alta frecuencia de desbloqueos", 0.10f),
    NOTIFICATION_OVERLOAD("Sobrecarga de notificaciones", 0.12f),
    POOR_NOTIFICATION_RESPONSE("Respuesta lenta a notificaciones", 0.08f),
    NIGHT_USAGE("Uso nocturno del dispositivo", 0.20f),
    ERRATIC_TYPING("Tipeo errático", 0.10f),
    SOCIAL_MEDIA_OVERUSE("Uso excesivo de redes sociales", 0.15f),
    IRREGULAR_PATTERNS("Patrones de uso irregulares", 0.10f)
}

/**
 * Historical stress data point for graphs
 */
data class StressDataPoint(
    val timestamp: Long,
    val stressScore: Int,
    val stressLevel: StressLevel
)

/**
 * Summary of stress over a period
 */
data class StressSummary(
    val period: String, // "daily", "weekly", "monthly"
    val averageScore: Float,
    val highestScore: Int,
    val lowestScore: Int,
    val dominantLevel: StressLevel,
    val dataPoints: List<StressDataPoint>,
    val trendDirection: TrendDirection
)

/**
 * Trend direction for stress evolution
 */
enum class TrendDirection(val displayName: String) {
    IMPROVING("Mejorando"),
    STABLE("Estable"),
    WORSENING("Empeorando")
}

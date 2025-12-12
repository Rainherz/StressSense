package com.example.stresssense.domain.model

/**
 * Comprehensive metrics collected from digital phenotyping
 */
data class PhenotypingMetrics(
    val timestamp: Long = System.currentTimeMillis(),
    val screenUsage: ScreenUsageMetrics = ScreenUsageMetrics(),
    val notifications: NotificationMetrics = NotificationMetrics(),
    val typingMetrics: TypingMetrics = TypingMetrics(),
    val nightUsage: NightUsageMetrics = NightUsageMetrics(),
    val appUsage: List<AppUsageInfo> = emptyList()
)

/**
 * Screen usage related metrics
 */
data class ScreenUsageMetrics(
    val totalScreenTimeMs: Long = 0L,
    val unlockCount: Int = 0,
    val sessionsPerHour: Float = 0f,
    val averageSessionDurationMs: Long = 0L,
    val lastUnlockTime: Long = 0L
)

/**
 * Notification related metrics
 */
data class NotificationMetrics(
    val totalCount: Int = 0,
    val countByApp: Map<String, Int> = emptyMap(),
    val countByCategory: Map<String, Int> = emptyMap(),
    val averageResponseTimeMs: Long = 0L,
    val ignoredCount: Int = 0,
    val interactedCount: Int = 0
)

/**
 * Typing behavior metrics
 */
data class TypingMetrics(
    val averageCharsPerMinute: Float = 0f,
    val errorRate: Float = 0f, // Percentage of backspaces
    val averageKeyPressIntervalMs: Long = 0L,
    val typingSessions: Int = 0,
    val totalCharsTyped: Int = 0,
    val totalBackspaces: Int = 0
)

/**
 * Night usage metrics (12 AM - 6 AM)
 */
data class NightUsageMetrics(
    val activeTimeMs: Long = 0L,
    val unlockCount: Int = 0,
    val activityLevel: Float = 0f, // 0.0 - 1.0
    val lastNightActivity: Long = 0L
)

/**
 * Individual app usage information
 */
data class AppUsageInfo(
    val packageName: String,
    val appName: String,
    val usageTimeMs: Long,
    val launchCount: Int,
    val lastUsed: Long,
    val category: AppCategory = AppCategory.OTHER
)

/**
 * App categories for analysis
 */
enum class AppCategory(val displayName: String) {
    SOCIAL_MEDIA("Redes Sociales"),
    PRODUCTIVITY("Productividad"),
    ENTERTAINMENT("Entretenimiento"),
    COMMUNICATION("Comunicación"),
    EDUCATION("Educación"),
    GAMES("Juegos"),
    HEALTH("Salud"),
    NEWS("Noticias"),
    OTHER("Otras")
}

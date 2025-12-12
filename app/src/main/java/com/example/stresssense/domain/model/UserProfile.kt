package com.example.stresssense.domain.model

/**
 * User profile and preferences
 */
data class UserProfile(
    val id: String = "default",
    val name: String = "",
    val isOnboardingCompleted: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * User configurable settings
 */
data class UserSettings(
    val dataCollectionEnabled: Boolean = true,
    val screenUsageTrackingEnabled: Boolean = true,
    val notificationTrackingEnabled: Boolean = true,
    val typingAnalysisEnabled: Boolean = true,
    val nightModeMonitoringEnabled: Boolean = true,
    val dailyNotificationsEnabled: Boolean = true,
    val stressAlertThreshold: StressLevel = StressLevel.HIGH,
    val preferredNotificationTime: Int = 20 // Hour of day (0-23)
)

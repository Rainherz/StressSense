package com.example.stresssense.core.constants

/**
 * Application-wide constants
 */
object AppConstants {
    // Night hours definition (12 AM - 6 AM)
    const val NIGHT_START_HOUR = 0
    const val NIGHT_END_HOUR = 6

    // Stress thresholds
    const val STRESS_LOW_THRESHOLD = 25
    const val STRESS_MEDIUM_THRESHOLD = 50
    const val STRESS_HIGH_THRESHOLD = 75

    // Data collection intervals (in milliseconds)
    const val SCREEN_USAGE_CHECK_INTERVAL = 60_000L // 1 minute
    const val TYPING_ANALYSIS_INTERVAL = 30_000L // 30 seconds
    const val STRESS_CALCULATION_INTERVAL = 300_000L // 5 minutes

    // Database
    const val DATABASE_NAME = "stresssense_db"
    const val DATABASE_VERSION = 1

    // Preferences
    const val PREFS_NAME = "stresssense_prefs"
    const val PREF_ONBOARDING_COMPLETED = "onboarding_completed"
    const val PREF_PERMISSIONS_GRANTED = "permissions_granted"
    const val PREF_DATA_COLLECTION_ENABLED = "data_collection_enabled"

    // API
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"
    const val GEMINI_MODEL = "gemini-pro"

    // Notification Channels
    const val NOTIFICATION_CHANNEL_SERVICE = "stresssense_service"
    const val NOTIFICATION_CHANNEL_ALERTS = "stresssense_alerts"
}

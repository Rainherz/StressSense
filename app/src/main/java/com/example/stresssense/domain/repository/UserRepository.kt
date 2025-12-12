package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.UserProfile
import com.example.stresssense.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user data operations
 */
interface UserRepository {

    /**
     * Get current user profile
     */
    suspend fun getUserProfile(): UserProfile

    /**
     * Observe user profile changes
     */
    fun observeUserProfile(): Flow<UserProfile>

    /**
     * Update user profile
     */
    suspend fun updateUserProfile(profile: UserProfile)

    /**
     * Update user settings
     */
    suspend fun updateSettings(settings: UserSettings)

    /**
     * Get user settings
     */
    suspend fun getSettings(): UserSettings

    /**
     * Observe settings changes
     */
    fun observeSettings(): Flow<UserSettings>

    /**
     * Check if onboarding is completed
     */
    suspend fun isOnboardingCompleted(): Boolean

    /**
     * Set onboarding as completed
     */
    suspend fun setOnboardingCompleted()

    /**
     * Check all required permissions status
     */
    suspend fun checkPermissionsStatus(): PermissionsStatus

    /**
     * Clear all user data
     */
    suspend fun clearAllData()
}

/**
 * Status of all required permissions
 */
data class PermissionsStatus(
    val usageStatsGranted: Boolean = false,
    val notificationListenerGranted: Boolean = false,
    val accessibilityGranted: Boolean = false,
    val notificationPermissionGranted: Boolean = false,
    val allGranted: Boolean = false
)

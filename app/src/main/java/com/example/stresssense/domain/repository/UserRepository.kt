package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.UserProfile
import com.example.stresssense.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    suspend fun getUserProfile(): UserProfile

    fun observeUserProfile(): Flow<UserProfile>

    suspend fun updateUserProfile(profile: UserProfile)

    suspend fun updateSettings(settings: UserSettings)

    suspend fun getSettings(): UserSettings

    fun observeSettings(): Flow<UserSettings>

    suspend fun isOnboardingCompleted(): Boolean

    suspend fun setOnboardingCompleted()

    suspend fun checkPermissionsStatus(): PermissionsStatus

    suspend fun clearAllData()
}

data class PermissionsStatus(
    val usageStatsGranted: Boolean = false,
    val notificationListenerGranted: Boolean = false,
    val accessibilityGranted: Boolean = false,
    val notificationPermissionGranted: Boolean = false,
    val allGranted: Boolean = false
)

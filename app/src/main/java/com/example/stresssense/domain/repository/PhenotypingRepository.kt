package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.AppUsageInfo
import com.example.stresssense.domain.model.NightUsageMetrics
import com.example.stresssense.domain.model.NotificationMetrics
import com.example.stresssense.domain.model.PhenotypingMetrics
import com.example.stresssense.domain.model.ScreenUsageMetrics
import com.example.stresssense.domain.model.TypingMetrics
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for phenotyping data operations
 */
interface PhenotypingRepository {

    /**
     * Get latest phenotyping metrics
     */
    suspend fun getLatestMetrics(): PhenotypingMetrics

    /**
     * Get metrics for a specific time range
     */
    suspend fun getMetrics(startTime: Long, endTime: Long): List<PhenotypingMetrics>

    /**
     * Observe metrics in real-time
     */
    fun observeMetrics(): Flow<PhenotypingMetrics>

    /**
     * Save new metrics snapshot
     */
    suspend fun saveMetrics(metrics: PhenotypingMetrics)

    // Screen Usage
    suspend fun getScreenUsageMetrics(startTime: Long, endTime: Long): ScreenUsageMetrics
    suspend fun saveScreenUsageEvent(eventType: String, timestamp: Long)

    // Notifications
    suspend fun getNotificationMetrics(startTime: Long, endTime: Long): NotificationMetrics
    suspend fun saveNotificationEvent(packageName: String, category: String, timestamp: Long)
    suspend fun saveNotificationInteraction(notificationId: String, responseTimeMs: Long, wasIgnored: Boolean)

    // Typing
    suspend fun getTypingMetrics(startTime: Long, endTime: Long): TypingMetrics
    suspend fun saveTypingSession(charsTyped: Int, backspaces: Int, durationMs: Long)

    // Night Usage
    suspend fun getNightUsageMetrics(date: Long): NightUsageMetrics

    // App Usage
    suspend fun getAppUsage(startTime: Long, endTime: Long): List<AppUsageInfo>
    suspend fun getTopApps(limit: Int, startTime: Long, endTime: Long): List<AppUsageInfo>
}

package com.example.stresssense.service.phenotyping

import android.content.Context
import com.example.stresssense.core.utils.DateTimeUtils
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.domain.model.NotificationMetrics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for aggregating and analyzing notification metrics
 */
@Singleton
class NotificationMetricsManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val phenotypingDao: PhenotypingDao
) {

    /**
     * Get notification metrics for a time range
     */
    suspend fun getNotificationMetrics(
        startTime: Long = DateTimeUtils.getStartOfDay(),
        endTime: Long = System.currentTimeMillis()
    ): NotificationMetrics = withContext(Dispatchers.IO) {
        val events = phenotypingDao.getNotificationEventsInRange(startTime, endTime)

        if (events.isEmpty()) {
            return@withContext NotificationMetrics()
        }

        // Count by app
        val countByApp = events
            .groupBy { it.packageName }
            .mapValues { it.value.size }

        // Count by category
        val countByCategory = events
            .groupBy { it.category }
            .mapValues { it.value.size }

        // Calculate average response time (only for opened notifications)
        val openedNotifications = events.filter { it.wasOpened && it.responseTimeMs > 0 }
        val averageResponseTime = if (openedNotifications.isNotEmpty()) {
            openedNotifications.map { it.responseTimeMs }.average().toLong()
        } else 0L

        // Count ignored and interacted
        val ignoredCount = events.count { it.wasIgnored }
        val interactedCount = events.count { it.wasOpened }

        NotificationMetrics(
            totalCount = events.size,
            countByApp = countByApp,
            countByCategory = countByCategory,
            averageResponseTimeMs = averageResponseTime,
            ignoredCount = ignoredCount,
            interactedCount = interactedCount
        )
    }

    /**
     * Record a new notification event
     */
    suspend fun recordNotificationEvent(
        packageName: String,
        category: String,
        timestamp: Long = System.currentTimeMillis()
    ) = withContext(Dispatchers.IO) {
        phenotypingDao.insertNotificationEvent(
            com.example.stresssense.data.local.entity.NotificationEventEntity(
                timestamp = timestamp,
                packageName = packageName,
                category = category,
                notificationId = "${packageName}_$timestamp",
                wasOpened = false,
                responseTimeMs = 0,
                wasIgnored = false
            )
        )
    }

    /**
     * Record notification interaction (opened or ignored)
     */
    suspend fun recordNotificationInteraction(
        notificationId: String,
        responseTimeMs: Long,
        wasIgnored: Boolean
    ) = withContext(Dispatchers.IO) {
        if (wasIgnored) {
            phenotypingDao.markNotificationIgnored(notificationId)
        } else {
            phenotypingDao.markNotificationOpened(notificationId, responseTimeMs)
        }
    }

    /**
     * Get notification count per hour for today
     */
    suspend fun getNotificationFrequency(): Map<Int, Int> = withContext(Dispatchers.IO) {
        val startOfDay = DateTimeUtils.getStartOfDay()
        val events = phenotypingDao.getNotificationEventsInRange(
            startOfDay,
            System.currentTimeMillis()
        )

        // Group by hour
        events.groupBy { event ->
            java.time.Instant.ofEpochMilli(event.timestamp)
                .atZone(java.time.ZoneId.systemDefault())
                .hour
        }.mapValues { it.value.size }
    }

    /**
     * Get apps that send the most notifications
     */
    suspend fun getTopNotificationApps(limit: Int = 5): List<Pair<String, Int>> = 
        withContext(Dispatchers.IO) {
            val startOfDay = DateTimeUtils.getStartOfDay()
            phenotypingDao.getNotificationCountByApp(startOfDay, System.currentTimeMillis())
                .take(limit)
                .map { it.packageName to it.count }
        }

    /**
     * Check if notification access is enabled
     */
    fun isNotificationAccessEnabled(): Boolean {
        return NotificationTrackerService.isNotificationAccessEnabled(context)
    }
}

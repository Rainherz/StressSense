package com.example.stresssense.data.repository

import com.example.stresssense.core.utils.DateTimeUtils
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.data.local.entity.NotificationEventEntity
import com.example.stresssense.data.local.entity.ScreenUsageEventEntity
import com.example.stresssense.data.local.entity.TypingSessionEntity
import com.example.stresssense.domain.model.AppCategory
import com.example.stresssense.domain.model.AppUsageInfo
import com.example.stresssense.domain.model.NightUsageMetrics
import com.example.stresssense.domain.model.NotificationMetrics
import com.example.stresssense.domain.model.PhenotypingMetrics
import com.example.stresssense.domain.model.ScreenUsageMetrics
import com.example.stresssense.domain.model.TypingMetrics
import com.example.stresssense.domain.repository.PhenotypingRepository
import com.example.stresssense.service.phenotyping.NightUsageMonitor
import com.example.stresssense.service.phenotyping.NotificationMetricsManager
import com.example.stresssense.service.phenotyping.ScreenUsageManager
import com.example.stresssense.service.phenotyping.TypingMetricsManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhenotypingRepositoryImpl @Inject constructor(
    private val phenotypingDao: PhenotypingDao,
    private val screenUsageManager: ScreenUsageManager,
    private val notificationMetricsManager: NotificationMetricsManager,
    private val typingMetricsManager: TypingMetricsManager,
    private val nightUsageMonitor: NightUsageMonitor
) : PhenotypingRepository {

    override suspend fun getLatestMetrics(): PhenotypingMetrics {
        val now = System.currentTimeMillis()
        val startOfDay = DateTimeUtils.getStartOfDay()

        return PhenotypingMetrics(
            timestamp = now,
            screenUsage = getScreenUsageMetrics(startOfDay, now),
            notifications = getNotificationMetrics(startOfDay, now),
            typingMetrics = getTypingMetrics(startOfDay, now),
            nightUsage = getNightUsageMetrics(startOfDay),
            appUsage = getAppUsage(startOfDay, now)
        )
    }

    override suspend fun getMetrics(startTime: Long, endTime: Long): List<PhenotypingMetrics> {
        // For now, return a single aggregated metric for the range
        return listOf(
            PhenotypingMetrics(
                timestamp = endTime,
                screenUsage = getScreenUsageMetrics(startTime, endTime),
                notifications = getNotificationMetrics(startTime, endTime),
                typingMetrics = getTypingMetrics(startTime, endTime),
                nightUsage = getNightUsageMetrics(startTime),
                appUsage = getAppUsage(startTime, endTime)
            )
        )
    }

    override fun observeMetrics(): Flow<PhenotypingMetrics> = flow {
        // Emit current metrics
        emit(getLatestMetrics())
    }

    override suspend fun saveMetrics(metrics: PhenotypingMetrics) {
        // Metrics are saved by individual services
        // This could be used for periodic snapshots if needed
    }

    override suspend fun getScreenUsageMetrics(startTime: Long, endTime: Long): ScreenUsageMetrics {
        return screenUsageManager.getScreenUsageMetrics(startTime, endTime)
    }

    override suspend fun saveScreenUsageEvent(eventType: String, timestamp: Long) {
        screenUsageManager.recordScreenEvent(eventType, timestamp)
    }

    override suspend fun getNotificationMetrics(startTime: Long, endTime: Long): NotificationMetrics {
        return notificationMetricsManager.getNotificationMetrics(startTime, endTime)
    }

    override suspend fun saveNotificationEvent(
        packageName: String,
        category: String,
        timestamp: Long
    ) {
        notificationMetricsManager.recordNotificationEvent(packageName, category, timestamp)
    }

    override suspend fun saveNotificationInteraction(
        notificationId: String,
        responseTimeMs: Long,
        wasIgnored: Boolean
    ) {
        notificationMetricsManager.recordNotificationInteraction(
            notificationId,
            responseTimeMs,
            wasIgnored
        )
    }

    override suspend fun getTypingMetrics(startTime: Long, endTime: Long): TypingMetrics {
        return typingMetricsManager.getTypingMetrics(startTime, endTime)
    }

    override suspend fun saveTypingSession(charsTyped: Int, backspaces: Int, durationMs: Long) {
        phenotypingDao.insertTypingSession(
            TypingSessionEntity(
                timestamp = System.currentTimeMillis(),
                totalChars = charsTyped,
                backspaceCount = backspaces,
                durationMs = durationMs,
                averageIntervalMs = if (charsTyped > 0) durationMs / charsTyped else 0
            )
        )
    }

    override suspend fun getNightUsageMetrics(date: Long): NightUsageMetrics {
        return nightUsageMonitor.getNightUsageMetrics(date)
    }

    override suspend fun getAppUsage(startTime: Long, endTime: Long): List<AppUsageInfo> {
        return screenUsageManager.getAppUsage(startTime, endTime)
    }

    override suspend fun getTopApps(limit: Int, startTime: Long, endTime: Long): List<AppUsageInfo> {
        return screenUsageManager.getTopApps(limit, startTime, endTime)
    }
}

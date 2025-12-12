package com.example.stresssense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.stresssense.data.local.entity.AppUsageEntity
import com.example.stresssense.data.local.entity.NotificationEventEntity
import com.example.stresssense.data.local.entity.ScreenUsageEventEntity
import com.example.stresssense.data.local.entity.TypingSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhenotypingDao {

    // ===== Screen Usage =====
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScreenEvent(event: ScreenUsageEventEntity)

    @Query("SELECT * FROM screen_usage_events WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp ASC")
    suspend fun getScreenEventsInRange(startTime: Long, endTime: Long): List<ScreenUsageEventEntity>

    @Query("SELECT COUNT(*) FROM screen_usage_events WHERE eventType = 'UNLOCK' AND timestamp BETWEEN :startTime AND :endTime")
    suspend fun getUnlockCount(startTime: Long, endTime: Long): Int

    @Query("SELECT SUM(sessionDurationMs) FROM screen_usage_events WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getTotalScreenTime(startTime: Long, endTime: Long): Long?

    @Query("SELECT * FROM screen_usage_events WHERE eventType = 'UNLOCK' ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastUnlock(): ScreenUsageEventEntity?

    // ===== Notifications =====
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationEvent(event: NotificationEventEntity)

    @Query("SELECT * FROM notification_events WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getNotificationEventsInRange(startTime: Long, endTime: Long): List<NotificationEventEntity>

    @Query("SELECT COUNT(*) FROM notification_events WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getNotificationCount(startTime: Long, endTime: Long): Int

    @Query("SELECT COUNT(*) FROM notification_events WHERE wasIgnored = 1 AND timestamp BETWEEN :startTime AND :endTime")
    suspend fun getIgnoredNotificationCount(startTime: Long, endTime: Long): Int

    @Query("SELECT packageName, COUNT(*) as count FROM notification_events WHERE timestamp BETWEEN :startTime AND :endTime GROUP BY packageName ORDER BY count DESC")
    suspend fun getNotificationCountByApp(startTime: Long, endTime: Long): List<AppNotificationCount>

    @Query("UPDATE notification_events SET wasOpened = 1, responseTimeMs = :responseTime, wasIgnored = 0 WHERE notificationId = :notificationId")
    suspend fun markNotificationOpened(notificationId: String, responseTime: Long)

    @Query("UPDATE notification_events SET wasIgnored = 1 WHERE notificationId = :notificationId")
    suspend fun markNotificationIgnored(notificationId: String)

    // ===== Typing =====
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTypingSession(session: TypingSessionEntity)

    @Query("SELECT * FROM typing_sessions WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getTypingSessionsInRange(startTime: Long, endTime: Long): List<TypingSessionEntity>

    @Query("SELECT AVG(CAST(totalChars AS FLOAT) / (CAST(durationMs AS FLOAT) / 60000)) FROM typing_sessions WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getAverageCharsPerMinute(startTime: Long, endTime: Long): Float?

    @Query("SELECT AVG(CAST(backspaceCount AS FLOAT) / totalChars) FROM typing_sessions WHERE totalChars > 0 AND timestamp BETWEEN :startTime AND :endTime")
    suspend fun getAverageErrorRate(startTime: Long, endTime: Long): Float?

    // ===== App Usage =====
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppUsage(usage: AppUsageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppUsageList(usages: List<AppUsageEntity>)

    @Query("SELECT * FROM app_usage WHERE date BETWEEN :startTime AND :endTime ORDER BY usageTimeMs DESC")
    suspend fun getAppUsageInRange(startTime: Long, endTime: Long): List<AppUsageEntity>

    @Query("SELECT * FROM app_usage WHERE date BETWEEN :startTime AND :endTime ORDER BY usageTimeMs DESC LIMIT :limit")
    suspend fun getTopApps(startTime: Long, endTime: Long, limit: Int): List<AppUsageEntity>

    @Query("SELECT SUM(usageTimeMs) FROM app_usage WHERE category = :category AND date BETWEEN :startTime AND :endTime")
    suspend fun getTotalTimeByCategory(category: String, startTime: Long, endTime: Long): Long?

    @Query("SELECT * FROM app_usage WHERE date BETWEEN :startTime AND :endTime")
    fun observeAppUsage(startTime: Long, endTime: Long): Flow<List<AppUsageEntity>>

    // ===== Cleanup =====
    @Query("DELETE FROM screen_usage_events WHERE timestamp < :beforeTime")
    suspend fun deleteOldScreenEvents(beforeTime: Long)

    @Query("DELETE FROM notification_events WHERE timestamp < :beforeTime")
    suspend fun deleteOldNotificationEvents(beforeTime: Long)

    @Query("DELETE FROM typing_sessions WHERE timestamp < :beforeTime")
    suspend fun deleteOldTypingSessions(beforeTime: Long)

    @Query("DELETE FROM app_usage WHERE date < :beforeTime")
    suspend fun deleteOldAppUsage(beforeTime: Long)
}

/**
 * Data class for notification count by app
 */
data class AppNotificationCount(
    val packageName: String,
    val count: Int
)

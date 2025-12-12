package com.example.stresssense.service.phenotyping

import android.content.Context
import com.example.stresssense.core.constants.AppConstants
import com.example.stresssense.core.utils.DateTimeUtils
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.domain.model.NightUsageMetrics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Monitor for tracking night-time device usage (12 AM - 6 AM)
 * Night usage is a key indicator of sleep disruption and stress
 */
@Singleton
class NightUsageMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val phenotypingDao: PhenotypingDao,
    private val screenUsageManager: ScreenUsageManager
) {

    /**
     * Get night usage metrics for today (last night 12 AM - 6 AM)
     */
    suspend fun getNightUsageMetrics(): NightUsageMetrics = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        
        // Night period: today 00:00 to 06:00
        val nightStart = today.atTime(LocalTime.of(AppConstants.NIGHT_START_HOUR, 0))
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val nightEnd = today.atTime(LocalTime.of(AppConstants.NIGHT_END_HOUR, 0))
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val currentTime = System.currentTimeMillis()

        // Only analyze if we're past the night period
        if (currentTime < nightEnd) {
            // Still in night period - calculate partial metrics
            return@withContext calculateNightMetrics(nightStart, currentTime)
        }

        calculateNightMetrics(nightStart, nightEnd)
    }

    /**
     * Get night usage metrics for a specific date
     */
    suspend fun getNightUsageMetrics(date: Long): NightUsageMetrics = withContext(Dispatchers.IO) {
        val localDate = Instant.ofEpochMilli(date)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        val nightStart = localDate.atTime(LocalTime.of(AppConstants.NIGHT_START_HOUR, 0))
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val nightEnd = localDate.atTime(LocalTime.of(AppConstants.NIGHT_END_HOUR, 0))
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        calculateNightMetrics(nightStart, nightEnd)
    }

    private suspend fun calculateNightMetrics(startTime: Long, endTime: Long): NightUsageMetrics {
        // Get screen events during night hours
        val screenEvents = phenotypingDao.getScreenEventsInRange(startTime, endTime)
        
        var activeTimeMs = 0L
        var unlockCount = 0
        var lastActivityTime = 0L
        var lastScreenOnTime = 0L

        for (event in screenEvents) {
            when (event.eventType) {
                "UNLOCK" -> unlockCount++
                "SCREEN_ON" -> {
                    lastScreenOnTime = event.timestamp
                    lastActivityTime = maxOf(lastActivityTime, event.timestamp)
                }
                "SCREEN_OFF" -> {
                    if (lastScreenOnTime > 0) {
                        activeTimeMs += event.timestamp - lastScreenOnTime
                        lastScreenOnTime = 0
                    }
                    lastActivityTime = maxOf(lastActivityTime, event.timestamp)
                }
            }
        }

        // If screen is still on at the end of night period
        if (lastScreenOnTime > 0) {
            activeTimeMs += endTime - lastScreenOnTime
        }

        // Calculate activity level (0.0 - 1.0)
        // Max expected night activity: 1 hour
        val maxExpectedNightActivityMs = 60 * 60 * 1000L
        val activityLevel = (activeTimeMs.toFloat() / maxExpectedNightActivityMs).coerceIn(0f, 1f)

        return NightUsageMetrics(
            activeTimeMs = activeTimeMs,
            unlockCount = unlockCount,
            activityLevel = activityLevel,
            lastNightActivity = lastActivityTime
        )
    }

    /**
     * Check if user had significant night usage
     * Returns true if active time > 30 minutes during night hours
     */
    suspend fun hasSignificantNightUsage(): Boolean {
        val metrics = getNightUsageMetrics()
        return metrics.activeTimeMs > 30 * 60 * 1000 // 30 minutes
    }

    /**
     * Get night usage trend for the last N days
     */
    suspend fun getNightUsageTrend(days: Int = 7): List<NightUsageMetrics> = 
        withContext(Dispatchers.IO) {
            val result = mutableListOf<NightUsageMetrics>()
            val today = LocalDate.now()

            for (i in 0 until days) {
                val date = today.minusDays(i.toLong())
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                
                result.add(getNightUsageMetrics(date))
            }

            result.reversed() // Return oldest first
        }
}

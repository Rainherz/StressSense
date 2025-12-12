package com.example.stresssense.service.phenotyping

import android.content.Context
import com.example.stresssense.core.utils.DateTimeUtils
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.domain.model.TypingMetrics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for aggregating and analyzing typing metrics
 */
@Singleton
class TypingMetricsManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val phenotypingDao: PhenotypingDao
) {

    /**
     * Get typing metrics for a time range
     */
    suspend fun getTypingMetrics(
        startTime: Long = DateTimeUtils.getStartOfDay(),
        endTime: Long = System.currentTimeMillis()
    ): TypingMetrics = withContext(Dispatchers.IO) {
        val sessions = phenotypingDao.getTypingSessionsInRange(startTime, endTime)

        if (sessions.isEmpty()) {
            return@withContext TypingMetrics()
        }

        // Calculate totals
        val totalChars = sessions.sumOf { it.totalChars }
        val totalBackspaces = sessions.sumOf { it.backspaceCount }
        val totalDurationMs = sessions.sumOf { it.durationMs }

        // Calculate average chars per minute
        val avgCharsPerMinute = if (totalDurationMs > 0) {
            (totalChars.toFloat() / (totalDurationMs.toFloat() / 60000))
        } else 0f

        // Calculate error rate (backspaces / total keystrokes)
        val totalKeystrokes = totalChars + totalBackspaces
        val errorRate = if (totalKeystrokes > 0) {
            totalBackspaces.toFloat() / totalKeystrokes
        } else 0f

        // Calculate average key press interval
        val validSessions = sessions.filter { it.averageIntervalMs > 0 }
        val avgInterval = if (validSessions.isNotEmpty()) {
            validSessions.map { it.averageIntervalMs }.average().toLong()
        } else 0L

        TypingMetrics(
            averageCharsPerMinute = avgCharsPerMinute,
            errorRate = errorRate,
            averageKeyPressIntervalMs = avgInterval,
            typingSessions = sessions.size,
            totalCharsTyped = totalChars,
            totalBackspaces = totalBackspaces
        )
    }

    /**
     * Get typing speed trend for the last N days
     */
    suspend fun getTypingSpeedTrend(days: Int = 7): List<Float> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Float>()
        val now = System.currentTimeMillis()
        val dayMs = 24 * 60 * 60 * 1000L

        for (i in days - 1 downTo 0) {
            val startOfDay = now - (i + 1) * dayMs
            val endOfDay = now - i * dayMs

            val avgCpm = phenotypingDao.getAverageCharsPerMinute(startOfDay, endOfDay) ?: 0f
            result.add(avgCpm)
        }

        result
    }

    /**
     * Get error rate trend for the last N days
     */
    suspend fun getErrorRateTrend(days: Int = 7): List<Float> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Float>()
        val now = System.currentTimeMillis()
        val dayMs = 24 * 60 * 60 * 1000L

        for (i in days - 1 downTo 0) {
            val startOfDay = now - (i + 1) * dayMs
            val endOfDay = now - i * dayMs

            val errorRate = phenotypingDao.getAverageErrorRate(startOfDay, endOfDay) ?: 0f
            result.add(errorRate)
        }

        result
    }

    /**
     * Analyze typing behavior for stress indicators
     * Returns a stress contribution score (0.0 - 1.0)
     */
    suspend fun analyzeTypingForStress(): Float = withContext(Dispatchers.IO) {
        val metrics = getTypingMetrics()

        // High error rate is a stress indicator
        val errorContribution = (metrics.errorRate / 0.3f).coerceIn(0f, 1f) * 0.5f

        // Very fast or very slow typing can indicate stress
        val speedContribution = when {
            metrics.averageCharsPerMinute > 300 -> 0.3f // Very fast
            metrics.averageCharsPerMinute < 50 -> 0.2f // Very slow
            else -> 0f
        }

        // Irregular rhythm (high variance in intervals)
        // For now, we use a simple heuristic
        val rhythmContribution = if (metrics.averageKeyPressIntervalMs > 500) 0.2f else 0f

        (errorContribution + speedContribution + rhythmContribution).coerceIn(0f, 1f)
    }

    /**
     * Check if accessibility service is enabled for typing analysis
     */
    fun isTypingAnalysisEnabled(): Boolean {
        return TypingAnalyzerService.isAccessibilityEnabled(context)
    }
}

package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.StressAnalysisResult
import com.example.stresssense.domain.model.StressDataPoint
import com.example.stresssense.domain.model.StressSummary
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for stress data operations
 */
interface StressRepository {

    /**
     * Get latest stress analysis result
     */
    suspend fun getLatestStressResult(): StressAnalysisResult?

    /**
     * Observe stress level changes in real-time
     */
    fun observeStressLevel(): Flow<StressAnalysisResult>

    /**
     * Save a stress analysis result
     */
    suspend fun saveStressResult(result: StressAnalysisResult)

    /**
     * Get stress history for a time range
     */
    suspend fun getStressHistory(startTime: Long, endTime: Long): List<StressDataPoint>

    /**
     * Get stress summary for a period
     */
    suspend fun getStressSummary(period: String): StressSummary

    /**
     * Get daily stress data points for the last N days
     */
    suspend fun getDailyStressData(days: Int): List<StressDataPoint>

    /**
     * Get weekly stress data for the last N weeks
     */
    suspend fun getWeeklyStressData(weeks: Int): List<StressSummary>

    /**
     * Delete all stress data (for privacy)
     */
    suspend fun clearAllData()
}

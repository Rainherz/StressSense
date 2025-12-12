package com.example.stresssense.domain.usecase

import com.example.stresssense.domain.model.StressDataPoint
import com.example.stresssense.domain.model.StressSummary
import com.example.stresssense.domain.repository.StressRepository
import javax.inject.Inject

/**
 * Use case for retrieving stress history data
 */
class GetStressHistoryUseCase @Inject constructor(
    private val stressRepository: StressRepository
) {

    /**
     * Get daily stress data for the last N days
     */
    suspend fun getDailyHistory(days: Int = 7): List<StressDataPoint> {
        return stressRepository.getDailyStressData(days)
    }

    /**
     * Get weekly summaries for the last N weeks
     */
    suspend fun getWeeklySummaries(weeks: Int = 4): List<StressSummary> {
        return stressRepository.getWeeklyStressData(weeks)
    }

    /**
     * Get summary for a specific period
     */
    suspend fun getSummary(period: String): StressSummary {
        return stressRepository.getStressSummary(period)
    }

    /**
     * Get stress data for a custom range
     */
    suspend fun getHistoryForRange(startTime: Long, endTime: Long): List<StressDataPoint> {
        return stressRepository.getStressHistory(startTime, endTime)
    }
}

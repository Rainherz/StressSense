package com.example.stresssense.domain.usecase

import com.example.stresssense.domain.model.StressDataPoint
import com.example.stresssense.domain.model.StressSummary
import com.example.stresssense.domain.repository.StressRepository
import javax.inject.Inject

class GetStressHistoryUseCase @Inject constructor(
    private val stressRepository: StressRepository
) {

    suspend fun getDailyHistory(days: Int = 7): List<StressDataPoint> {
        return stressRepository.getDailyStressData(days)
    }

    suspend fun getWeeklySummaries(weeks: Int = 4): List<StressSummary> {
        return stressRepository.getWeeklyStressData(weeks)
    }

    suspend fun getSummary(period: String): StressSummary {
        return stressRepository.getStressSummary(period)
    }

    suspend fun getHistoryForRange(startTime: Long, endTime: Long): List<StressDataPoint> {
        return stressRepository.getStressHistory(startTime, endTime)
    }
}

package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.StressAnalysisResult
import com.example.stresssense.domain.model.StressDataPoint
import com.example.stresssense.domain.model.StressSummary
import kotlinx.coroutines.flow.Flow

interface StressRepository {

    suspend fun getLatestStressResult(): StressAnalysisResult?

    fun observeStressLevel(): Flow<StressAnalysisResult>

    suspend fun saveStressResult(result: StressAnalysisResult)

    suspend fun getStressHistory(startTime: Long, endTime: Long): List<StressDataPoint>

    suspend fun getStressSummary(period: String): StressSummary

    suspend fun getDailyStressData(days: Int): List<StressDataPoint>

    suspend fun getWeeklyStressData(weeks: Int): List<StressSummary>

    suspend fun clearAllData()
}

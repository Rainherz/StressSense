package com.example.stresssense.data.repository

import com.example.stresssense.core.utils.DateTimeUtils
import com.example.stresssense.data.local.dao.StressDao
import com.example.stresssense.data.local.entity.StressResultEntity
import com.example.stresssense.domain.model.StressAnalysisResult
import com.example.stresssense.domain.model.StressDataPoint
import com.example.stresssense.domain.model.StressFactor
import com.example.stresssense.domain.model.StressFactorType
import com.example.stresssense.domain.model.StressLevel
import com.example.stresssense.domain.model.StressSummary
import com.example.stresssense.domain.model.TrendDirection
import com.example.stresssense.domain.repository.StressRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StressRepositoryImpl @Inject constructor(
    private val stressDao: StressDao,
    private val gson: Gson
) : StressRepository {

    override suspend fun getLatestStressResult(): StressAnalysisResult? {
        return stressDao.getLatestResult()?.toModel()
    }

    override fun observeStressLevel(): Flow<StressAnalysisResult> {
        return stressDao.observeLatestResult().map { entity ->
            entity?.toModel() ?: createDefaultResult()
        }
    }

    override suspend fun saveStressResult(result: StressAnalysisResult) {
        val entity = result.toEntity()
        stressDao.insertStressResult(entity)
    }

    override suspend fun getStressHistory(startTime: Long, endTime: Long): List<StressDataPoint> {
        return stressDao.getResultsInRange(startTime, endTime).map { entity ->
            StressDataPoint(
                timestamp = entity.timestamp,
                stressScore = entity.stressScore,
                stressLevel = StressLevel.entries[entity.stressLevel]
            )
        }
    }

    override suspend fun getStressSummary(period: String): StressSummary {
        val (startTime, endTime) = when (period) {
            "daily" -> DateTimeUtils.getStartOfDay() to System.currentTimeMillis()
            "weekly" -> DateTimeUtils.getStartOfWeek() to System.currentTimeMillis()
            "monthly" -> DateTimeUtils.getStartOfMonth() to System.currentTimeMillis()
            else -> DateTimeUtils.getStartOfDay() to System.currentTimeMillis()
        }

        val results = stressDao.getResultsInRange(startTime, endTime)
        val dataPoints = results.map { entity ->
            StressDataPoint(
                timestamp = entity.timestamp,
                stressScore = entity.stressScore,
                stressLevel = StressLevel.entries[entity.stressLevel]
            )
        }

        val avgScore = stressDao.getAverageScore(startTime, endTime) ?: 0f
        val maxScore = stressDao.getMaxScore(startTime, endTime) ?: 0
        val minScore = stressDao.getMinScore(startTime, endTime) ?: 0

        // Determine dominant level
        val dominantLevel = if (results.isNotEmpty()) {
            val levelCounts = results.groupingBy { it.stressLevel }.eachCount()
            val dominantIndex = levelCounts.maxByOrNull { it.value }?.key ?: 0
            StressLevel.entries[dominantIndex]
        } else {
            StressLevel.LOW
        }

        // Calculate trend
        val trend = calculateTrend(dataPoints)

        return StressSummary(
            period = period,
            averageScore = avgScore,
            highestScore = maxScore,
            lowestScore = minScore,
            dominantLevel = dominantLevel,
            dataPoints = dataPoints,
            trendDirection = trend
        )
    }

    override suspend fun getDailyStressData(days: Int): List<StressDataPoint> {
        val endTime = System.currentTimeMillis()
        val startTime = DateTimeUtils.daysAgo(days)
        return getStressHistory(startTime, endTime)
    }

    override suspend fun getWeeklyStressData(weeks: Int): List<StressSummary> {
        val summaries = mutableListOf<StressSummary>()
        val now = System.currentTimeMillis()
        val weekMs = 7 * 24 * 60 * 60 * 1000L

        for (i in 0 until weeks) {
            val endTime = now - (i * weekMs)
            val startTime = endTime - weekMs

            val results = stressDao.getResultsInRange(startTime, endTime)
            val dataPoints = results.map { entity ->
                StressDataPoint(
                    timestamp = entity.timestamp,
                    stressScore = entity.stressScore,
                    stressLevel = StressLevel.entries[entity.stressLevel]
                )
            }

            val avgScore = stressDao.getAverageScore(startTime, endTime) ?: 0f
            val maxScore = stressDao.getMaxScore(startTime, endTime) ?: 0
            val minScore = stressDao.getMinScore(startTime, endTime) ?: 0

            val dominantLevel = if (results.isNotEmpty()) {
                val levelCounts = results.groupingBy { it.stressLevel }.eachCount()
                val dominantIndex = levelCounts.maxByOrNull { it.value }?.key ?: 0
                StressLevel.entries[dominantIndex]
            } else {
                StressLevel.LOW
            }

            summaries.add(
                StressSummary(
                    period = "week_$i",
                    averageScore = avgScore,
                    highestScore = maxScore,
                    lowestScore = minScore,
                    dominantLevel = dominantLevel,
                    dataPoints = dataPoints,
                    trendDirection = calculateTrend(dataPoints)
                )
            )
        }

        return summaries.reversed()
    }

    override suspend fun clearAllData() {
        stressDao.deleteAll()
    }

    private fun calculateTrend(dataPoints: List<StressDataPoint>): TrendDirection {
        if (dataPoints.size < 2) return TrendDirection.STABLE

        val sorted = dataPoints.sortedBy { it.timestamp }
        val firstHalf = sorted.take(sorted.size / 2)
        val secondHalf = sorted.drop(sorted.size / 2)

        val firstAvg = firstHalf.map { it.stressScore }.average()
        val secondAvg = secondHalf.map { it.stressScore }.average()

        val difference = secondAvg - firstAvg

        return when {
            difference > 5 -> TrendDirection.WORSENING
            difference < -5 -> TrendDirection.IMPROVING
            else -> TrendDirection.STABLE
        }
    }

    private fun StressResultEntity.toModel(): StressAnalysisResult {
        val factorsType = object : TypeToken<List<StressFactor>>() {}.type
        val recommendationsType = object : TypeToken<List<String>>() {}.type

        return StressAnalysisResult(
            timestamp = timestamp,
            stressLevel = StressLevel.entries[stressLevel],
            stressScore = stressScore,
            confidence = confidence,
            contributingFactors = gson.fromJson(factorsJson, factorsType) ?: emptyList(),
            recommendations = gson.fromJson(recommendationsJson, recommendationsType) ?: emptyList()
        )
    }

    private fun StressAnalysisResult.toEntity(): StressResultEntity {
        return StressResultEntity(
            timestamp = timestamp,
            stressLevel = stressLevel.ordinal,
            stressScore = stressScore,
            confidence = confidence,
            factorsJson = gson.toJson(contributingFactors),
            recommendationsJson = gson.toJson(recommendations)
        )
    }

    private fun createDefaultResult(): StressAnalysisResult {
        return StressAnalysisResult(
            stressLevel = StressLevel.LOW,
            stressScore = 0,
            confidence = 0f,
            contributingFactors = emptyList(),
            recommendations = emptyList()
        )
    }
}

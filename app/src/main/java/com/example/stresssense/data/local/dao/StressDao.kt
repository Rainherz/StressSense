package com.example.stresssense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.stresssense.data.local.entity.StressResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStressResult(result: StressResultEntity)

    @Query("SELECT * FROM stress_results ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestResult(): StressResultEntity?

    @Query("SELECT * FROM stress_results ORDER BY timestamp DESC LIMIT 1")
    fun observeLatestResult(): Flow<StressResultEntity?>

    @Query("SELECT * FROM stress_results WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp ASC")
    suspend fun getResultsInRange(startTime: Long, endTime: Long): List<StressResultEntity>

    @Query("SELECT * FROM stress_results ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentResults(limit: Int): List<StressResultEntity>

    @Query("SELECT AVG(stressScore) FROM stress_results WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getAverageScore(startTime: Long, endTime: Long): Float?

    @Query("SELECT MAX(stressScore) FROM stress_results WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getMaxScore(startTime: Long, endTime: Long): Int?

    @Query("SELECT MIN(stressScore) FROM stress_results WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getMinScore(startTime: Long, endTime: Long): Int?

    @Query("DELETE FROM stress_results")
    suspend fun deleteAll()
}

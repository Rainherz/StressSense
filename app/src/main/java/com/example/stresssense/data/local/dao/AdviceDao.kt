package com.example.stresssense.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.stresssense.data.local.entity.AdviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdviceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvice(advice: AdviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdviceList(advices: List<AdviceEntity>)

    @Update
    suspend fun updateAdvice(advice: AdviceEntity)

    @Query("SELECT * FROM advice WHERE stressLevel = :stressLevel ORDER BY priority DESC")
    suspend fun getAdviceForStressLevel(stressLevel: Int): List<AdviceEntity>

    @Query("SELECT * FROM advice WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<AdviceEntity>>

    @Query("SELECT * FROM advice WHERE isFavorite = 1")
    suspend fun getFavorites(): List<AdviceEntity>

    @Query("UPDATE advice SET isFavorite = :isFavorite WHERE id = :adviceId")
    suspend fun setFavorite(adviceId: String, isFavorite: Boolean)

    @Query("UPDATE advice SET usedCount = usedCount + 1 WHERE id = :adviceId")
    suspend fun incrementUsedCount(adviceId: String)

    @Query("SELECT category, SUM(usedCount) as totalUsed FROM advice GROUP BY category")
    suspend fun getUsageStatsByCategory(): List<CategoryUsageStats>

    @Query("SELECT * FROM advice ORDER BY usedCount DESC LIMIT :limit")
    suspend fun getMostUsedAdvice(limit: Int): List<AdviceEntity>

    @Query("DELETE FROM advice WHERE isFavorite = 0")
    suspend fun deleteNonFavorites()

    @Query("DELETE FROM advice")
    suspend fun deleteAll()
}

data class CategoryUsageStats(
    val category: String,
    val totalUsed: Int
)

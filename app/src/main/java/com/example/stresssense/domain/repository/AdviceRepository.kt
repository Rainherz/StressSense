package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.Advice
import com.example.stresssense.domain.model.AdviceCollection
import com.example.stresssense.domain.model.StressLevel
import kotlinx.coroutines.flow.Flow

interface AdviceRepository {

    suspend fun getAdviceForStressLevel(stressLevel: StressLevel): AdviceCollection

    suspend fun generateAIAdvice(
        stressLevel: StressLevel,
        context: String
    ): Result<List<Advice>>

    suspend fun getPredefinedAdvice(): List<Advice>

    suspend fun saveFavoriteAdvice(advice: Advice)

    fun observeFavoriteAdvice(): Flow<List<Advice>>

    suspend fun markAdviceAsUsed(adviceId: String)

    suspend fun getAdviceStats(): Map<String, Int>
}

package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.Advice
import com.example.stresssense.domain.model.AdviceCollection
import com.example.stresssense.domain.model.StressLevel
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for advice operations
 */
interface AdviceRepository {

    /**
     * Get personalized advice based on stress level
     */
    suspend fun getAdviceForStressLevel(stressLevel: StressLevel): AdviceCollection

    /**
     * Generate AI-powered advice based on context
     */
    suspend fun generateAIAdvice(
        stressLevel: StressLevel,
        context: String
    ): Result<List<Advice>>

    /**
     * Get predefined advice library
     */
    suspend fun getPredefinedAdvice(): List<Advice>

    /**
     * Save favorite advice
     */
    suspend fun saveFavoriteAdvice(advice: Advice)

    /**
     * Get user's favorite advice
     */
    fun observeFavoriteAdvice(): Flow<List<Advice>>

    /**
     * Mark advice as completed/used
     */
    suspend fun markAdviceAsUsed(adviceId: String)

    /**
     * Get advice usage statistics
     */
    suspend fun getAdviceStats(): Map<String, Int>
}

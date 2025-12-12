package com.example.stresssense.domain.usecase

import com.example.stresssense.domain.model.Advice
import com.example.stresssense.domain.model.AdviceCollection
import com.example.stresssense.domain.model.StressLevel
import com.example.stresssense.domain.repository.AdviceRepository
import com.example.stresssense.domain.repository.StressRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for getting personalized advice based on stress level
 */
class GetAdviceUseCase @Inject constructor(
    private val adviceRepository: AdviceRepository,
    private val stressRepository: StressRepository
) {

    /**
     * Get advice for current stress level
     */
    suspend operator fun invoke(): AdviceCollection {
        val currentStress = stressRepository.getLatestStressResult()
        val stressLevel = currentStress?.stressLevel ?: StressLevel.LOW
        return adviceRepository.getAdviceForStressLevel(stressLevel)
    }

    /**
     * Get advice for specific stress level
     */
    suspend fun getForLevel(level: StressLevel): AdviceCollection {
        return adviceRepository.getAdviceForStressLevel(level)
    }

    /**
     * Generate AI-powered personalized advice
     */
    suspend fun generateAIAdvice(context: String = ""): Result<List<Advice>> {
        val currentStress = stressRepository.getLatestStressResult()
        val stressLevel = currentStress?.stressLevel ?: StressLevel.LOW
        return adviceRepository.generateAIAdvice(stressLevel, context)
    }

    /**
     * Observe favorite advice
     */
    fun observeFavorites(): Flow<List<Advice>> {
        return adviceRepository.observeFavoriteAdvice()
    }

    /**
     * Save advice as favorite
     */
    suspend fun saveFavorite(advice: Advice) {
        adviceRepository.saveFavoriteAdvice(advice)
    }

    /**
     * Mark advice as used
     */
    suspend fun markAsUsed(adviceId: String) {
        adviceRepository.markAdviceAsUsed(adviceId)
    }
}

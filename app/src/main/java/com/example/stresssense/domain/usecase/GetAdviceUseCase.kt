package com.example.stresssense.domain.usecase

import com.example.stresssense.domain.model.Advice
import com.example.stresssense.domain.model.AdviceCollection
import com.example.stresssense.domain.model.StressLevel
import com.example.stresssense.domain.repository.AdviceRepository
import com.example.stresssense.domain.repository.StressRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAdviceUseCase @Inject constructor(
    private val adviceRepository: AdviceRepository,
    private val stressRepository: StressRepository
) {

    suspend operator fun invoke(): AdviceCollection {
        val currentStress = stressRepository.getLatestStressResult()
        val stressLevel = currentStress?.stressLevel ?: StressLevel.LOW
        return adviceRepository.getAdviceForStressLevel(stressLevel)
    }

    suspend fun getForLevel(level: StressLevel): AdviceCollection {
        return adviceRepository.getAdviceForStressLevel(level)
    }

    suspend fun generateAIAdvice(context: String = ""): Result<List<Advice>> {
        val currentStress = stressRepository.getLatestStressResult()
        val stressLevel = currentStress?.stressLevel ?: StressLevel.LOW
        return adviceRepository.generateAIAdvice(stressLevel, context)
    }

    fun observeFavorites(): Flow<List<Advice>> {
        return adviceRepository.observeFavoriteAdvice()
    }

    suspend fun saveFavorite(advice: Advice) {
        adviceRepository.saveFavoriteAdvice(advice)
    }

    suspend fun markAsUsed(adviceId: String) {
        adviceRepository.markAdviceAsUsed(adviceId)
    }
}

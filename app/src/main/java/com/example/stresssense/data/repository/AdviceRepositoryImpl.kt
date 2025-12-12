package com.example.stresssense.data.repository

import com.example.stresssense.data.local.dao.AdviceDao
import com.example.stresssense.data.local.entity.AdviceEntity
import com.example.stresssense.data.remote.GeminiClient
import com.example.stresssense.domain.model.Advice
import com.example.stresssense.domain.model.AdviceCategory
import com.example.stresssense.domain.model.AdviceCollection
import com.example.stresssense.domain.model.StressLevel
import com.example.stresssense.domain.repository.AdviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdviceRepositoryImpl @Inject constructor(
    private val adviceDao: AdviceDao,
    private val geminiClient: GeminiClient
) : AdviceRepository {

    override suspend fun getAdviceForStressLevel(stressLevel: StressLevel): AdviceCollection {
        // First try to get from database
        var advices = adviceDao.getAdviceForStressLevel(stressLevel.ordinal)
            .map { it.toModel() }

        // If empty, use predefined advice
        if (advices.isEmpty()) {
            advices = getPredefinedAdviceForLevel(stressLevel)
            // Save to database for future use
            advices.forEach { advice ->
                adviceDao.insertAdvice(advice.toEntity())
            }
        }

        val primary = advices.firstOrNull() ?: createDefaultAdvice(stressLevel)
        val additional = advices.drop(1)

        return AdviceCollection(
            stressLevel = stressLevel,
            primaryAdvice = primary,
            additionalAdvice = additional,
            generatedByAI = false
        )
    }

    override suspend fun generateAIAdvice(
        stressLevel: StressLevel,
        context: String
    ): Result<List<Advice>> {
        return try {
            val result = geminiClient.generateAdvice(
                stressLevel = stressLevel.displayName,
                context = context
            )

            result.fold(
                onSuccess = { responseText ->
                    val advices = parseAIAdvice(responseText, stressLevel)
                    Result.success(advices)
                },
                onFailure = { error ->
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPredefinedAdvice(): List<Advice> {
        return StressLevel.entries.flatMap { level ->
            getPredefinedAdviceForLevel(level)
        }
    }

    override suspend fun saveFavoriteAdvice(advice: Advice) {
        adviceDao.insertAdvice(advice.copy().toEntity().copy(isFavorite = true))
    }

    override fun observeFavoriteAdvice(): Flow<List<Advice>> {
        return adviceDao.observeFavorites().map { entities ->
            entities.map { it.toModel() }
        }
    }

    override suspend fun markAdviceAsUsed(adviceId: String) {
        adviceDao.incrementUsedCount(adviceId)
    }

    override suspend fun getAdviceStats(): Map<String, Int> {
        return adviceDao.getUsageStatsByCategory()
            .associate { it.category to it.totalUsed }
    }

    private fun getPredefinedAdviceForLevel(stressLevel: StressLevel): List<Advice> {
        return when (stressLevel) {
            StressLevel.LOW -> listOf(
                Advice(
                    title = "¡Mantén el buen ritmo!",
                    description = "Tu nivel de estrés está bajo control. Continúa con tus hábitos saludables y recuerda tomar pequeñas pausas durante el día.",
                    category = AdviceCategory.MINDFULNESS,
                    stressLevelTarget = stressLevel,
                    priority = 1
                ),
                Advice(
                    title = "Celebra tus logros",
                    description = "Tómate un momento para reconocer lo bien que estás manejando tu bienestar. Pequeñas victorias importan.",
                    category = AdviceCategory.JOURNALING,
                    stressLevelTarget = stressLevel,
                    priority = 2
                )
            )

            StressLevel.MEDIUM -> listOf(
                Advice(
                    title = "Respiración 4-7-8",
                    description = "Inhala por 4 segundos, mantén por 7, exhala por 8. Repite 4 veces. Esta técnica activa tu sistema nervioso parasimpático.",
                    category = AdviceCategory.BREATHING,
                    stressLevelTarget = stressLevel,
                    priority = 1,
                    estimatedTimeMinutes = 3
                ),
                Advice(
                    title = "Pausa activa de 5 minutos",
                    description = "Levántate, estira los brazos, gira el cuello suavemente. El movimiento libera tensión acumulada.",
                    category = AdviceCategory.ACTIVE_BREAK,
                    stressLevelTarget = stressLevel,
                    priority = 2,
                    estimatedTimeMinutes = 5
                ),
                Advice(
                    title = "Prioriza tus tareas",
                    description = "Haz una lista de 3 cosas importantes para hoy. Enfócate en completar una a la vez.",
                    category = AdviceCategory.TIME_MANAGEMENT,
                    stressLevelTarget = stressLevel,
                    priority = 3
                )
            )

            StressLevel.HIGH -> listOf(
                Advice(
                    title = "Desconexión digital",
                    description = "Activa el modo 'No molestar' por 30 minutos. Aléjate del teléfono y haz algo que disfrutes.",
                    category = AdviceCategory.DIGITAL_WELLNESS,
                    stressLevelTarget = stressLevel,
                    priority = 1,
                    estimatedTimeMinutes = 30
                ),
                Advice(
                    title = "Caminata consciente",
                    description = "Sal a caminar 10 minutos. Enfócate en tus pasos y respiración. El aire fresco y movimiento reducen cortisol.",
                    category = AdviceCategory.ACTIVE_BREAK,
                    stressLevelTarget = stressLevel,
                    priority = 2,
                    estimatedTimeMinutes = 10
                ),
                Advice(
                    title = "Habla con alguien",
                    description = "Contacta a un amigo o familiar de confianza. Compartir cómo te sientes puede aliviar la carga emocional.",
                    category = AdviceCategory.SOCIAL,
                    stressLevelTarget = stressLevel,
                    priority = 3
                ),
                Advice(
                    title = "Técnica de grounding 5-4-3-2-1",
                    description = "Nombra 5 cosas que ves, 4 que tocas, 3 que oyes, 2 que hueles, 1 que saboreas. Esto te ancla al presente.",
                    category = AdviceCategory.MINDFULNESS,
                    stressLevelTarget = stressLevel,
                    priority = 4,
                    estimatedTimeMinutes = 5
                )
            )

            StressLevel.CRITICAL -> listOf(
                Advice(
                    title = "Busca apoyo profesional",
                    description = "Tu bienestar es prioridad. Considera hablar con un psicólogo o el servicio de bienestar de tu universidad. No estás solo/a.",
                    category = AdviceCategory.PROFESSIONAL,
                    stressLevelTarget = stressLevel,
                    priority = 1
                ),
                Advice(
                    title = "Respira profundo",
                    description = "Ahora mismo, haz 10 respiraciones profundas. Inhala lentamente, exhala todo el aire. Esto ayuda a calmar la respuesta de estrés.",
                    category = AdviceCategory.BREATHING,
                    stressLevelTarget = stressLevel,
                    priority = 2,
                    estimatedTimeMinutes = 2
                ),
                Advice(
                    title = "Descansa",
                    description = "Si es posible, toma un descanso de tus responsabilidades. Tu salud mental es más importante que cualquier deadline.",
                    category = AdviceCategory.SLEEP,
                    stressLevelTarget = stressLevel,
                    priority = 3
                ),
                Advice(
                    title = "Líneas de ayuda",
                    description = "Si sientes que la situación te supera, hay líneas de ayuda disponibles 24/7. No dudes en contactarlas.",
                    category = AdviceCategory.PROFESSIONAL,
                    stressLevelTarget = stressLevel,
                    priority = 4
                )
            )
        }
    }

    private fun parseAIAdvice(responseText: String, stressLevel: StressLevel): List<Advice> {
        // Simple parsing of AI response into advice objects
        val lines = responseText.split("\n").filter { it.isNotBlank() }
        val advices = mutableListOf<Advice>()

        var currentTitle = ""
        var currentDescription = StringBuilder()
        var priority = 1

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("1.") || trimmed.startsWith("2.") ||
                trimmed.startsWith("3.") || trimmed.startsWith("4.")
            ) {
                // Save previous advice if exists
                if (currentTitle.isNotEmpty()) {
                    advices.add(
                        Advice(
                            title = currentTitle,
                            description = currentDescription.toString().trim(),
                            category = inferCategory(currentTitle),
                            stressLevelTarget = stressLevel,
                            priority = priority++
                        )
                    )
                }
                // Start new advice
                currentTitle = trimmed.substringAfter(". ").substringBefore(":")
                currentDescription = StringBuilder(trimmed.substringAfter(":").trim())
            } else if (currentTitle.isNotEmpty()) {
                currentDescription.append(" ").append(trimmed)
            }
        }

        // Add last advice
        if (currentTitle.isNotEmpty()) {
            advices.add(
                Advice(
                    title = currentTitle,
                    description = currentDescription.toString().trim(),
                    category = inferCategory(currentTitle),
                    stressLevelTarget = stressLevel,
                    priority = priority
                )
            )
        }

        return advices
    }

    private fun inferCategory(title: String): AdviceCategory {
        val lowerTitle = title.lowercase()
        return when {
            lowerTitle.contains("respir") -> AdviceCategory.BREATHING
            lowerTitle.contains("pausa") || lowerTitle.contains("camina") -> AdviceCategory.ACTIVE_BREAK
            lowerTitle.contains("tiempo") || lowerTitle.contains("tarea") -> AdviceCategory.TIME_MANAGEMENT
            lowerTitle.contains("escrib") || lowerTitle.contains("journal") -> AdviceCategory.JOURNALING
            lowerTitle.contains("mindful") || lowerTitle.contains("medita") -> AdviceCategory.MINDFULNESS
            lowerTitle.contains("dormir") || lowerTitle.contains("sueño") -> AdviceCategory.SLEEP
            lowerTitle.contains("habla") || lowerTitle.contains("social") -> AdviceCategory.SOCIAL
            lowerTitle.contains("profesional") || lowerTitle.contains("psicólogo") -> AdviceCategory.PROFESSIONAL
            lowerTitle.contains("digital") || lowerTitle.contains("teléfono") -> AdviceCategory.DIGITAL_WELLNESS
            else -> AdviceCategory.MINDFULNESS
        }
    }

    private fun createDefaultAdvice(stressLevel: StressLevel): Advice {
        return Advice(
            title = "Respira profundo",
            description = "Toma un momento para respirar profundamente y reconectar contigo mismo.",
            category = AdviceCategory.BREATHING,
            stressLevelTarget = stressLevel,
            priority = 1
        )
    }

    private fun AdviceEntity.toModel(): Advice {
        return Advice(
            id = id,
            title = title,
            description = description,
            category = AdviceCategory.valueOf(category),
            stressLevelTarget = StressLevel.entries[stressLevel],
            priority = priority,
            timestamp = createdAt
        )
    }

    private fun Advice.toEntity(): AdviceEntity {
        return AdviceEntity(
            id = id,
            title = title,
            description = description,
            category = category.name,
            stressLevel = stressLevelTarget.ordinal,
            priority = priority,
            isFavorite = false,
            usedCount = 0,
            createdAt = timestamp
        )
    }
}

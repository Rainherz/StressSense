package com.example.stresssense.domain.model

import java.util.UUID

/**
 * Personalized advice generated based on stress level
 */
data class Advice(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: AdviceCategory,
    val stressLevelTarget: StressLevel,
    val priority: Int = 0, // Higher = more important
    val actionable: Boolean = true,
    val estimatedTimeMinutes: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Categories of advice
 */
enum class AdviceCategory(val displayName: String, val icon: String) {
    BREATHING("Respiración", "air"),
    ACTIVE_BREAK("Pausa Activa", "fitness_center"),
    TIME_MANAGEMENT("Manejo del Tiempo", "schedule"),
    JOURNALING("Journaling", "edit_note"),
    MINDFULNESS("Mindfulness", "self_improvement"),
    SLEEP("Sueño", "bedtime"),
    SOCIAL("Conexión Social", "people"),
    PROFESSIONAL("Ayuda Profesional", "psychology"),
    DIGITAL_WELLNESS("Bienestar Digital", "phone_android"),
    NUTRITION("Nutrición", "restaurant")
}

/**
 * Collection of advice for a stress level
 */
data class AdviceCollection(
    val stressLevel: StressLevel,
    val primaryAdvice: Advice,
    val additionalAdvice: List<Advice>,
    val generatedByAI: Boolean = false
)

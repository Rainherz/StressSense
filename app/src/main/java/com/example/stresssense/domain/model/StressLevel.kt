package com.example.stresssense.domain.model

/**
 * Represents the stress level categories
 */
enum class StressLevel(val value: Int, val displayName: String, val description: String) {
    LOW(0, "Bajo", "Tu nivel de estrés está bajo control. ¡Sigue así!"),
    MEDIUM(1, "Medio", "Notas algo de estrés. Considera tomar un descanso."),
    HIGH(2, "Alto", "Tu nivel de estrés es elevado. Te recomendamos técnicas de relajación."),
    CRITICAL(3, "Crítico", "Nivel de estrés muy alto. Considera hablar con un profesional.");

    companion object {
        fun fromScore(score: Int): StressLevel {
            return when {
                score < 25 -> LOW
                score < 50 -> MEDIUM
                score < 75 -> HIGH
                else -> CRITICAL
            }
        }
    }
}

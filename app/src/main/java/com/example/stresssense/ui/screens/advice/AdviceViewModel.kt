package com.example.stresssense.ui.screens.advice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stresssense.domain.model.Advice
import com.example.stresssense.domain.model.AdviceCategory
import com.example.stresssense.domain.model.AdviceCollection
import com.example.stresssense.domain.model.StressLevel
import com.example.stresssense.domain.usecase.GetAdviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for Advice Screen
 */
data class AdviceUiState(
    val isLoading: Boolean = true,
    val adviceCollection: AdviceCollection? = null,
    val selectedCategory: AdviceCategory? = null,
    val isGeneratingAI: Boolean = false,
    val aiAdvice: List<Advice> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class AdviceViewModel @Inject constructor(
    private val getAdviceUseCase: GetAdviceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdviceUiState())
    val uiState: StateFlow<AdviceUiState> = _uiState.asStateFlow()

    init {
        loadAdvice()
    }

    fun loadAdvice() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val advice = getAdviceUseCase()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        adviceCollection = advice
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al cargar consejos"
                    )
                }
            }
        }
    }

    fun generateAIAdvice() {
        viewModelScope.launch {
            // Limpiar consejos anteriores antes de generar nuevos
            _uiState.update { it.copy(isGeneratingAI = true, aiAdvice = emptyList()) }

            try {
                val result = getAdviceUseCase.generateAIAdvice()
                result.fold(
                    onSuccess = { advice ->
                        _uiState.update {
                            it.copy(
                                isGeneratingAI = false,
                                aiAdvice = advice
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(
                                isGeneratingAI = false,
                                error = "No se pudo generar consejos con IA"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGeneratingAI = false,
                        error = e.message
                    )
                }
            }
        }
    }

    fun clearAIAdvice() {
        _uiState.update { it.copy(aiAdvice = emptyList()) }
    }

    fun selectCategory(category: AdviceCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun markAdviceAsUsed(adviceId: String) {
        viewModelScope.launch {
            try {
                getAdviceUseCase.markAsUsed(adviceId)
            } catch (e: Exception) {
                // Silent fail
            }
        }
    }

    fun saveFavorite(advice: Advice) {
        viewModelScope.launch {
            try {
                getAdviceUseCase.saveFavorite(advice)
            } catch (e: Exception) {
                // Silent fail
            }
        }
    }
}

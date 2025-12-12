package com.example.stresssense.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stresssense.domain.model.AppUsageInfo
import com.example.stresssense.domain.model.PhenotypingMetrics
import com.example.stresssense.domain.model.StressAnalysisResult
import com.example.stresssense.domain.model.StressLevel
import com.example.stresssense.domain.repository.PhenotypingRepository
import com.example.stresssense.domain.usecase.AnalyzeStressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for Home Screen
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val stressResult: StressAnalysisResult? = null,
    val metrics: PhenotypingMetrics? = null,
    val topApps: List<AppUsageInfo> = emptyList(),
    val greeting: String = "¡Hola!",
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val analyzeStressUseCase: AnalyzeStressUseCase,
    private val phenotypingRepository: PhenotypingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Get latest metrics
                val metrics = phenotypingRepository.getLatestMetrics()

                // Analyze stress
                val stressResult = analyzeStressUseCase.analyzeMetrics(metrics)

                // Get top apps
                val topApps = phenotypingRepository.getTopApps(5, 
                    com.example.stresssense.core.utils.DateTimeUtils.getStartOfDay(),
                    System.currentTimeMillis()
                )

                // Generate greeting based on time
                val greeting = generateGreeting()

                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        stressResult = stressResult,
                        metrics = metrics,
                        topApps = topApps,
                        greeting = greeting
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al cargar datos"
                    )
                }
            }
        }
    }

    fun refreshStress() {
        viewModelScope.launch {
            try {
                val result = analyzeStressUseCase()
                _uiState.update { it.copy(stressResult = result) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun generateGreeting(): String {
        val hour = java.time.LocalTime.now().hour
        return when {
            hour < 6 -> "Buenas noches"
            hour < 12 -> "Buenos días"
            hour < 18 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }
}

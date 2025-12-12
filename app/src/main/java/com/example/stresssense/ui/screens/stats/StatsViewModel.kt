package com.example.stresssense.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stresssense.core.utils.DateTimeUtils
import com.example.stresssense.domain.model.AppUsageInfo
import com.example.stresssense.domain.model.StressDataPoint
import com.example.stresssense.domain.model.StressSummary
import com.example.stresssense.domain.repository.PhenotypingRepository
import com.example.stresssense.domain.usecase.GetStressHistoryUseCase
import com.example.stresssense.service.phenotyping.NightUsageMonitor
import com.example.stresssense.service.phenotyping.TypingMetricsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for Stats Screen
 */
data class StatsUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: StatsPeriod = StatsPeriod.WEEKLY,
    val weeklyStressData: List<StressDataPoint> = emptyList(),
    val stressSummary: StressSummary? = null,
    val appUsageData: List<AppUsageInfo> = emptyList(),
    val screenTimeToday: Long = 0,
    val unlocksToday: Int = 0,
    val nightUsageMinutes: Int = 0,
    val typingSpeedTrend: List<Float> = emptyList(),
    val error: String? = null
)

enum class StatsPeriod(val displayName: String) {
    DAILY("Hoy"),
    WEEKLY("Semana"),
    MONTHLY("Mes")
}

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getStressHistoryUseCase: GetStressHistoryUseCase,
    private val phenotypingRepository: PhenotypingRepository,
    private val nightUsageMonitor: NightUsageMonitor,
    private val typingMetricsManager: TypingMetricsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Load stress history
                val stressData = getStressHistoryUseCase.getDailyHistory(7)
                val summary = getStressHistoryUseCase.getSummary("weekly")

                // Load app usage
                val startOfDay = DateTimeUtils.getStartOfDay()
                val now = System.currentTimeMillis()
                val appUsage = phenotypingRepository.getTopApps(10, startOfDay, now)

                // Load screen time metrics
                val screenMetrics = phenotypingRepository.getScreenUsageMetrics(startOfDay, now)

                // Load night usage
                val nightMetrics = nightUsageMonitor.getNightUsageMetrics()

                // Load typing speed trend
                val typingTrend = typingMetricsManager.getTypingSpeedTrend(7)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        weeklyStressData = stressData,
                        stressSummary = summary,
                        appUsageData = appUsage,
                        screenTimeToday = screenMetrics.totalScreenTimeMs,
                        unlocksToday = screenMetrics.unlockCount,
                        nightUsageMinutes = (nightMetrics.activeTimeMs / 60000).toInt(),
                        typingSpeedTrend = typingTrend
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al cargar estadísticas"
                    )
                }
            }
        }
    }

    fun selectPeriod(period: StatsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadStats() // Reload with new period
    }
}

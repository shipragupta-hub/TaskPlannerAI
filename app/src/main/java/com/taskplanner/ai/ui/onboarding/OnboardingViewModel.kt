package com.taskplanner.ai.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskplanner.ai.data.ai.GeminiRepository
import com.taskplanner.ai.data.calendar.CalendarRepository
import com.taskplanner.ai.data.local.TaskRepository
import com.taskplanner.ai.domain.model.DailyPlan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class OnboardingUiState(
    val energyLevel: Int = 3,
    val goal1: String = "",
    val goal2: String = "",
    val goal3: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val generatedPlan: DailyPlan? = null
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository,
    private val taskRepository: TaskRepository,
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun setEnergyLevel(level: Int) { _state.update { it.copy(energyLevel = level) } }
    fun setGoal1(g: String) { _state.update { it.copy(goal1 = g) } }
    fun setGoal2(g: String) { _state.update { it.copy(goal2 = g) } }
    fun setGoal3(g: String) { _state.update { it.copy(goal3 = g) } }

    fun generatePlan(apiKey: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val tasks = withContext(Dispatchers.IO) {
                    taskRepository.getActiveTasks().first()
                }
                val calendarEvents = withContext(Dispatchers.IO) {
                    calendarRepository.getTodayEvents()
                }
                val reflection = withContext(Dispatchers.IO) {
                    taskRepository.getLatestReflection()
                }
                val reflectionSummary = reflection?.let {
                    "Last session: Energy ${it.energyRating}/5, Focus ${it.focusRating}/5. ${it.accomplishments}"
                } ?: "No historical data yet"

                val goals = listOf(_state.value.goal1, _state.value.goal2, _state.value.goal3)
                    .filter { it.isNotBlank() }

                val result = withContext(Dispatchers.IO) {
                    geminiRepository.generateDailyPlan(
                        apiKey = apiKey,
                        energyLevel = _state.value.energyLevel,
                        todayGoals = goals,
                        tasks = tasks,
                        calendarEvents = calendarEvents,
                        recentReflectionSummary = reflectionSummary
                    )
                }


                result.fold(
                    onSuccess = { plan -> _state.update { it.copy(isLoading = false, generatedPlan = plan) } },
                    onFailure = { e -> _state.update { it.copy(isLoading = false, error = e.message ?: "Unknown error") } }
                )
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to generate plan") }
            }
        }
    }

    fun clearError() { _state.update { it.copy(error = null) } }
}

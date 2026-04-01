package com.taskplanner.ai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskplanner.ai.data.local.TaskRepository
import com.taskplanner.ai.domain.model.DailyPlan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val currentPlan: DailyPlan? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val motivationalQuote: String = motivationalQuotes.random()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun updatePlan(plan: DailyPlan) {
        _state.update { it.copy(currentPlan = plan) }
    }

    fun refreshStats() = viewModelScope.launch {
        val completed = repo.getTodayCompletedCount()
        val total = repo.getTodayTotalCount()
        _state.update { it.copy(completedCount = completed, totalCount = total) }
    }
}

private val motivationalQuotes = listOf(
    "Small steps daily lead to big changes yearly.",
    "Focus on progress, not perfection.",
    "Every productive hour compounds over time.",
    "Your attention is your most valuable asset.",
    "Done is better than perfect — start now.",
    "Energy flows where attention goes.",
    "Plan your work, then work your plan.",
    "Deep work creates extraordinary results."
)

package com.taskplanner.ai.ui.reflection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskplanner.ai.data.local.TaskRepository
import com.taskplanner.ai.domain.model.ReflectionEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReflectionUiState(
    val accomplishments: String = "",
    val blockers: String = "",
    val energyRating: Int = 3,
    val focusRating: Int = 3,
    val carriedTasks: String = "",
    val isSaved: Boolean = false,
    val reflectionPrompts: List<String> = emptyList()
)

@HiltViewModel
class ReflectionViewModel @Inject constructor(
    private val repo: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ReflectionUiState())
    val state: StateFlow<ReflectionUiState> = _state.asStateFlow()

    fun setAccomplishments(a: String) { _state.update { it.copy(accomplishments = a) } }
    fun setBlockers(b: String) { _state.update { it.copy(blockers = b) } }
    fun setEnergyRating(r: Int) { _state.update { it.copy(energyRating = r) } }
    fun setFocusRating(r: Int) { _state.update { it.copy(focusRating = r) } }
    fun setCarriedTasks(c: String) { _state.update { it.copy(carriedTasks = c) } }
    fun setPrompts(prompts: List<String>) { _state.update { it.copy(reflectionPrompts = prompts) } }

    fun saveReflection() = viewModelScope.launch {
        val s = _state.value
        repo.saveReflection(ReflectionEntry(
            accomplishments = s.accomplishments,
            blockers = s.blockers,
            energyRating = s.energyRating,
            focusRating = s.focusRating,
            carriedTasks = s.carriedTasks
        ))
        _state.update { it.copy(isSaved = true) }
    }
}

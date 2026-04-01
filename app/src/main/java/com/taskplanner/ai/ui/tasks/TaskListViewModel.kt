package com.taskplanner.ai.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskplanner.ai.data.local.TaskRepository
import com.taskplanner.ai.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val showAddDialog: Boolean = false,
    val newTaskTitle: String = "",
    val newTaskDesc: String = "",
    val newTaskUrgency: Urgency = Urgency.LOW,
    val newTaskImportance: Importance = Importance.HIGH,
    val newTaskMinutes: Int = 30,
    val newTaskEnergy: EnergyCost = EnergyCost.MEDIUM
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val repo: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TasksUiState())
    val state: StateFlow<TasksUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getActiveTasks().collect { tasks ->
                _state.update { it.copy(tasks = tasks) }
            }
        }
    }

    fun showAddDialog() { _state.update { it.copy(showAddDialog = true) } }
    fun dismissAddDialog() { _state.update { it.copy(showAddDialog = false, newTaskTitle = "", newTaskDesc = "") } }

    fun setTitle(t: String) { _state.update { it.copy(newTaskTitle = t) } }
    fun setDesc(d: String) { _state.update { it.copy(newTaskDesc = d) } }
    fun setUrgency(u: Urgency) { _state.update { it.copy(newTaskUrgency = u) } }
    fun setImportance(i: Importance) { _state.update { it.copy(newTaskImportance = i) } }
    fun setMinutes(m: Int) { _state.update { it.copy(newTaskMinutes = m) } }
    fun setEnergy(e: EnergyCost) { _state.update { it.copy(newTaskEnergy = e) } }

    fun addTask() {
        val s = _state.value
        if (s.newTaskTitle.isBlank()) return
        viewModelScope.launch {
            repo.addTask(Task(
                title = s.newTaskTitle,
                description = s.newTaskDesc,
                urgency = s.newTaskUrgency,
                importance = s.newTaskImportance,
                estimatedMinutes = s.newTaskMinutes,
                energyCost = s.newTaskEnergy
            ))
            dismissAddDialog()
        }
    }

    fun toggleComplete(task: Task) = viewModelScope.launch {
        repo.setCompleted(task.id, !task.isCompleted)
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        repo.deleteTask(task)
    }
}

package com.taskplanner.ai.data.local

import com.taskplanner.ai.data.local.entities.GoalEntity
import com.taskplanner.ai.data.local.entities.ReflectionEntity
import com.taskplanner.ai.data.local.entities.TaskEntity
import com.taskplanner.ai.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(private val db: AppDatabase) {

    // ---------- Tasks ----------
    fun getAllTasks(): Flow<List<Task>> = db.taskDao().getAllTasks().map { list ->
        list.map { it.toDomain() }
    }

    fun getActiveTasks(): Flow<List<Task>> = db.taskDao().getActiveTasks().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun addTask(task: Task): Long = db.taskDao().insertTask(task.toEntity())
    suspend fun updateTask(task: Task) = db.taskDao().updateTask(task.toEntity())
    suspend fun deleteTask(task: Task) = db.taskDao().deleteTask(task.toEntity())
    suspend fun setCompleted(id: Long, completed: Boolean) = db.taskDao().setCompleted(id, completed)
    suspend fun getTodayCompletedCount() = db.taskDao().getTodayCompletedCount()
    suspend fun getTodayTotalCount() = db.taskDao().getTodayTotalCount()

    // ---------- Goals ----------
    fun getActiveGoals(): Flow<List<Goal>> = db.goalDao().getActiveGoals().map { list ->
        list.map { Goal(it.id, it.title, it.category, it.targetDate, it.isActive) }
    }

    suspend fun addGoal(goal: Goal) = db.goalDao().insertGoal(
        GoalEntity(goal.id, goal.title, goal.category, goal.targetDate, goal.isActive)
    )

    suspend fun deleteGoal(goal: Goal) = db.goalDao().deleteGoal(
        GoalEntity(goal.id, goal.title, goal.category, goal.targetDate, goal.isActive)
    )

    // ---------- Reflections ----------
    fun getRecentReflections(): Flow<List<ReflectionEntry>> =
        db.reflectionDao().getRecentReflections().map { list ->
            list.map {
                ReflectionEntry(it.id, it.date, it.accomplishments, it.blockers,
                    it.energyRating, it.focusRating, it.carriedTasks)
            }
        }

    suspend fun getLatestReflection(): ReflectionEntry? =
        db.reflectionDao().getLatestReflection()?.let {
            ReflectionEntry(it.id, it.date, it.accomplishments, it.blockers,
                it.energyRating, it.focusRating, it.carriedTasks)
        }

    suspend fun saveReflection(entry: ReflectionEntry) = db.reflectionDao().insertReflection(
        ReflectionEntity(entry.id, entry.date, entry.accomplishments, entry.blockers,
            entry.energyRating, entry.focusRating, entry.carriedTasks)
    )
}

// -------- Mappers --------
private fun TaskEntity.toDomain() = Task(
    id, title, description,
    Urgency.valueOf(urgency),
    Importance.valueOf(importance),
    estimatedMinutes,
    EnergyCost.valueOf(energyCost),
    dueDate, isCompleted, createdAt
)

private fun Task.toEntity() = TaskEntity(
    id, title, description,
    urgency.name, importance.name,
    estimatedMinutes, energyCost.name,
    dueDate, isCompleted, createdAt
)

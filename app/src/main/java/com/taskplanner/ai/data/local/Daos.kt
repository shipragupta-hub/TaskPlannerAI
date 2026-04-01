package com.taskplanner.ai.data.local

import androidx.room.*
import com.taskplanner.ai.data.local.entities.TaskEntity
import com.taskplanner.ai.data.local.entities.GoalEntity
import com.taskplanner.ai.data.local.entities.ReflectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY createdAt DESC")
    fun getActiveTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1 AND date(createdAt/1000, 'unixepoch') = date('now')")
    suspend fun getTodayCompletedCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE date(createdAt/1000, 'unixepoch') = date('now')")
    suspend fun getTodayTotalCount(): Int
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE isActive = 1 ORDER BY id DESC")
    fun getActiveGoals(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)
}

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflections ORDER BY date DESC LIMIT 7")
    fun getRecentReflections(): Flow<List<ReflectionEntity>>

    @Query("SELECT * FROM reflections ORDER BY date DESC LIMIT 1")
    suspend fun getLatestReflection(): ReflectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflection(reflection: ReflectionEntity): Long
}

package com.taskplanner.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.taskplanner.ai.data.local.entities.GoalEntity
import com.taskplanner.ai.data.local.entities.ReflectionEntity
import com.taskplanner.ai.data.local.entities.TaskEntity

@Database(
    entities = [TaskEntity::class, GoalEntity::class, ReflectionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun goalDao(): GoalDao
    abstract fun reflectionDao(): ReflectionDao
}

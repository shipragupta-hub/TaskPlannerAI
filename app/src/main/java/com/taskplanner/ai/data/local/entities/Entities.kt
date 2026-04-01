package com.taskplanner.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val urgency: String = "LOW",       // Urgency enum name
    val importance: String = "HIGH",   // Importance enum name
    val estimatedMinutes: Int = 30,
    val energyCost: String = "MEDIUM", // EnergyCost enum name
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "General",
    val targetDate: Long? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val accomplishments: String = "",
    val blockers: String = "",
    val energyRating: Int = 3,
    val focusRating: Int = 3,
    val carriedTasks: String = ""
)

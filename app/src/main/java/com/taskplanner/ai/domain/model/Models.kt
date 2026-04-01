package com.taskplanner.ai.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

enum class Urgency { HIGH, LOW }
enum class Importance { HIGH, LOW }
enum class EnergyCost { LOW, MEDIUM, HIGH }
enum class EisenhowerQuadrant {
    DO_FIRST,    // Urgent + Important
    SCHEDULE,    // Not Urgent + Important
    DELEGATE,    // Urgent + Not Important
    ELIMINATE    // Not Urgent + Not Important
}

fun getQuadrant(urgency: Urgency, importance: Importance): EisenhowerQuadrant = when {
    urgency == Urgency.HIGH && importance == Importance.HIGH -> EisenhowerQuadrant.DO_FIRST
    urgency == Urgency.LOW && importance == Importance.HIGH -> EisenhowerQuadrant.SCHEDULE
    urgency == Urgency.HIGH && importance == Importance.LOW -> EisenhowerQuadrant.DELEGATE
    else -> EisenhowerQuadrant.ELIMINATE
}

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val urgency: Urgency = Urgency.LOW,
    val importance: Importance = Importance.HIGH,
    val estimatedMinutes: Int = 30,
    val energyCost: EnergyCost = EnergyCost.MEDIUM,
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val quadrant: EisenhowerQuadrant get() = getQuadrant(urgency, importance)
}

data class Goal(
    val id: Long = 0,
    val title: String,
    val category: String = "General",
    val targetDate: Long? = null,
    val isActive: Boolean = true
)

data class DailyPlanBlock(
    val time: String,
    val durationMinutes: Int,
    val type: String, // focus, break, meeting, buffer, personal
    val task: String,
    val tip: String = ""
)

data class DailyPlan(
    val date: String = "",
    val blocks: List<DailyPlanBlock> = emptyList(),
    val top3Priorities: List<String> = emptyList(),
    val additionalTasks: List<String> = emptyList(),
    val optimizationSuggestions: List<String> = emptyList(),
    val reflectionPrompts: List<String> = emptyList(),
    val voiceSummary: String = ""
)

data class ReflectionEntry(
    val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val accomplishments: String = "",
    val blockers: String = "",
    val energyRating: Int = 3,
    val focusRating: Int = 3,
    val carriedTasks: String = ""
)

data class CalendarEvent(
    val title: String,
    val startMillis: Long,
    val endMillis: Long,
    val description: String = ""
)

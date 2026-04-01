package com.taskplanner.ai.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taskplanner.ai.domain.model.*
import com.taskplanner.ai.ui.components.MiniChip
import com.taskplanner.ai.ui.theme.*

@Composable
fun EisenhowerScreen(viewModel: TaskListViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    val q1 = state.tasks.filter { it.quadrant == EisenhowerQuadrant.DO_FIRST }
    val q2 = state.tasks.filter { it.quadrant == EisenhowerQuadrant.SCHEDULE }
    val q3 = state.tasks.filter { it.quadrant == EisenhowerQuadrant.DELEGATE }
    val q4 = state.tasks.filter { it.quadrant == EisenhowerQuadrant.ELIMINATE }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundDark, SurfaceVariantDark)))
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "⚡ Eisenhower Matrix",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text("Prioritize tasks by urgency & importance", fontSize = 14.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
            }

            // Legend row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("← Low Urgency", fontSize = 11.sp, color = TextMuted)
                    Text("High Urgency →", fontSize = 11.sp, color = TextMuted)
                }
            }

            // 2×2 grid using two rows
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuadrantCard(
                            label = "DO FIRST",
                            emoji = "🔥",
                            color = UrgentImportant,
                            subtitle = "Urgent + Important",
                            tasks = q1,
                            modifier = Modifier.weight(1f)
                        )
                        QuadrantCard(
                            label = "SCHEDULE",
                            emoji = "📅",
                            color = NotUrgentImportant,
                            subtitle = "Not Urgent + Important",
                            tasks = q2,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuadrantCard(
                            label = "DELEGATE",
                            emoji = "🤝",
                            color = UrgentNotImportant,
                            subtitle = "Urgent + Not Important",
                            tasks = q3,
                            modifier = Modifier.weight(1f)
                        )
                        QuadrantCard(
                            label = "ELIMINATE",
                            emoji = "🗑",
                            color = NotUrgentNotImportant,
                            subtitle = "Not Urgent + Not Important",
                            tasks = q4,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun QuadrantCard(
    label: String,
    emoji: String,
    color: Color,
    subtitle: String,
    tasks: List<Task>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.5.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 18.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
        Text(subtitle, fontSize = 9.sp, color = color.copy(0.7f), lineHeight = 12.sp)

        Divider(color = color.copy(0.2f), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

        // Task list
        if (tasks.isEmpty()) {
            Text("No tasks", fontSize = 12.sp, color = TextMuted, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        } else {
            tasks.forEach { task ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        task.title,
                        fontSize = 12.sp,
                        color = TextPrimary,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("${task.estimatedMinutes}m · ${task.energyCost.name.lowercase()} energy",
                    fontSize = 10.sp, color = TextMuted, modifier = Modifier.padding(start = 12.dp, bottom = 2.dp))
            }
        }

        Spacer(Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = color.copy(0.15f)
        ) {
            Text(
                "${tasks.size} task${if (tasks.size != 1) "s" else ""}",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                fontSize = 10.sp,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

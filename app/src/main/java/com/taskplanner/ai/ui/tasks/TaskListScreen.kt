package com.taskplanner.ai.ui.tasks

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taskplanner.ai.domain.model.*
import com.taskplanner.ai.ui.components.*
import com.taskplanner.ai.ui.theme.*

@Composable
fun TaskListScreen(viewModel: TaskListViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundDark, SurfaceVariantDark)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(PrimaryPurpleDark, SurfaceVariantDark))
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Text("📋 Task Manager", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("${state.tasks.size} active tasks", fontSize = 14.sp, color = TextSecondary)
                }
            }

            if (state.tasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✅", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No tasks yet!", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Tap + to add your first task", color = TextSecondary, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.tasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onComplete = { viewModel.toggleComplete(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { viewModel.showAddDialog() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = PrimaryPurple,
            contentColor = androidx.compose.ui.graphics.Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Task")
        }

        // Add Task Dialog
        if (state.showAddDialog) {
            AddTaskDialog(state = state, viewModel = viewModel)
        }
    }
}

@Composable
private fun AddTaskDialog(state: TasksUiState, viewModel: TaskListViewModel) {
    AlertDialog(
        onDismissRequest = { viewModel.dismissAddDialog() },
        containerColor = SurfaceVariantDark,
        title = {
            Text("➕ New Task", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.newTaskTitle,
                    onValueChange = viewModel::setTitle,
                    label = { Text("Task title *", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = taskFieldColors(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = state.newTaskDesc,
                    onValueChange = viewModel::setDesc,
                    label = { Text("Description (optional)", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    colors = taskFieldColors(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Urgency
                Text("Urgency", fontSize = 13.sp, color = TextSecondary)
                ToggleRow(
                    options = listOf("High 🔴" to Urgency.HIGH, "Low 🟢" to Urgency.LOW),
                    selected = state.newTaskUrgency,
                    onSelect = viewModel::setUrgency
                )

                // Importance
                Text("Importance", fontSize = 13.sp, color = TextSecondary)
                ToggleRow(
                    options = listOf("High ⭐" to Importance.HIGH, "Low ⬇" to Importance.LOW),
                    selected = state.newTaskImportance,
                    onSelect = viewModel::setImportance
                )

                // Energy Cost
                Text("Energy Cost", fontSize = 13.sp, color = TextSecondary)
                ToggleRow(
                    options = listOf("Low 🌿" to EnergyCost.LOW, "Med ⚡" to EnergyCost.MEDIUM, "High 🔥" to EnergyCost.HIGH),
                    selected = state.newTaskEnergy,
                    onSelect = viewModel::setEnergy
                )

                // Estimate
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Duration: ${state.newTaskMinutes}m", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.width(110.dp))
                    Slider(
                        value = state.newTaskMinutes.toFloat(),
                        onValueChange = { viewModel.setMinutes(it.toInt()) },
                        valueRange = 15f..240f,
                        steps = 9,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = PrimaryPurple, activeTrackColor = PrimaryPurple)
                    )
                }
            }
        },
        confirmButton = {
            GradientButton(
                text = "Add",
                onClick = { viewModel.addTask() },
                enabled = state.newTaskTitle.isNotBlank()
            )
        },
        dismissButton = {
            TextButton(onClick = { viewModel.dismissAddDialog() }) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun <T> ToggleRow(options: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (label, value) ->
            val isSelected = selected == value
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) PrimaryPurple else SurfaceDark,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(value) }
                    .border(1.dp, if (isSelected) PrimaryPurple else CardBorder, RoundedCornerShape(8.dp))
            ) {
                Text(
                    label,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    color = if (isSelected) androidx.compose.ui.graphics.Color.White else TextSecondary
                )
            }
        }
    }
}

@Composable
private fun taskFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryPurple,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = PrimaryPurple,
    focusedLabelColor = PrimaryPurpleLight,
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark
)

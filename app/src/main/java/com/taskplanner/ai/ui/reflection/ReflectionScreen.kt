package com.taskplanner.ai.ui.reflection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taskplanner.ai.domain.model.DailyPlan
import com.taskplanner.ai.ui.components.GlassCard
import com.taskplanner.ai.ui.components.GradientButton
import com.taskplanner.ai.ui.components.SectionHeader
import com.taskplanner.ai.ui.theme.*

@Composable
fun ReflectionScreen(
    plan: DailyPlan?,
    viewModel: ReflectionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(plan) {
        plan?.reflectionPrompts?.let { viewModel.setPrompts(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundDark, SurfaceVariantDark)))
    ) {
        if (state.isSaved) {
            // Success state
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🌙", fontSize = 64.sp)
                Spacer(Modifier.height(12.dp))
                Text("Reflection Saved!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("Great work today. Rest up!", fontSize = 15.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your insights will shape tomorrow's plan.",
                    fontSize = 13.sp,
                    color = AccentCyan
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                Text("🌙 End-of-Day Reflection", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("How did your day go?", fontSize = 14.sp, color = TextSecondary)

                // AI Prompts from plan
                if (state.reflectionPrompts.isNotEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("💬 Reflection Prompts", fontWeight = FontWeight.Bold, color = AccentCyan, fontSize = 15.sp)
                        Spacer(Modifier.height(8.dp))
                        state.reflectionPrompts.forEach { prompt ->
                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text("✦ ", color = PrimaryPurpleLight, fontSize = 14.sp)
                                Text(prompt, fontSize = 14.sp, color = TextSecondary)
                            }
                        }
                    }
                }

                // Accomplishments
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("🏆 Accomplishments", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.accomplishments,
                        onValueChange = viewModel::setAccomplishments,
                        placeholder = { Text("What did you accomplish today?", color = TextMuted, fontSize = 14.sp) },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        colors = reflectionFieldColors(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Blockers
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("🚧 Blockers", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.blockers,
                        onValueChange = viewModel::setBlockers,
                        placeholder = { Text("What slowed you down?", color = TextMuted, fontSize = 14.sp) },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        colors = reflectionFieldColors(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Carry-forward tasks
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("➡️ Tasks to Carry Forward", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.carriedTasks,
                        onValueChange = viewModel::setCarriedTasks,
                        placeholder = { Text("Any unfinished tasks for tomorrow?", color = TextMuted, fontSize = 14.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = reflectionFieldColors(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Ratings
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("📊 Daily Ratings", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))
                    RatingRow("⚡ Energy", state.energyRating, viewModel::setEnergyRating)
                    Spacer(Modifier.height(12.dp))
                    RatingRow("🧠 Focus", state.focusRating, viewModel::setFocusRating)
                }

                GradientButton(
                    text = "Save Reflection",
                    emoji = "🌙",
                    onClick = viewModel::saveReflection,
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                )

                Spacer(Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun RatingRow(label: String, value: Int, onSelect: (Int) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(label, fontSize = 14.sp, color = TextSecondary)
            Text("$value/5", fontSize = 14.sp, color = PrimaryPurpleLight, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { num ->
                val isSelected = num <= value
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isSelected && num <= 2 -> ErrorRed.copy(0.3f)
                                isSelected && num <= 3 -> WarningAmber.copy(0.3f)
                                isSelected -> SuccessGreen.copy(0.3f)
                                else -> SurfaceDark
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                isSelected && num <= 2 -> ErrorRed
                                isSelected && num <= 3 -> WarningAmber
                                isSelected -> SuccessGreen
                                else -> CardBorder
                            },
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelect(num) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("$num", fontSize = 14.sp, color = if (isSelected) Color.White else TextMuted, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun reflectionFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryPurple,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = PrimaryPurple,
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark
)

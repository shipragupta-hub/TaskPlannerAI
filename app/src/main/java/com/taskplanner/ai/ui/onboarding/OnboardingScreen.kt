package com.taskplanner.ai.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import com.taskplanner.ai.ui.components.GlassCard
import com.taskplanner.ai.ui.components.GradientButton
import com.taskplanner.ai.ui.theme.*

@Composable
fun OnboardingScreen(
    apiKey: String,
    onPlanGenerated: (com.taskplanner.ai.domain.model.DailyPlan) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.generatedPlan) {
        state.generatedPlan?.let { onPlanGenerated(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(BackgroundDark, SurfaceVariantDark, BackgroundDark))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            // Header
            Text("🌅", fontSize = 56.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                "Morning Check-In",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                "Let's plan your perfect day",
                fontSize = 15.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            // Energy Level Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("⚡ Energy Level", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    energyDescription(state.energyLevel),
                    fontSize = 13.sp, color = AccentCyan
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("😴", "😟", "😐", "😊", "🚀").forEachIndexed { index, emoji ->
                        val level = index + 1
                        val isSelected = state.energyLevel == level
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected)
                                        Brush.radialGradient(listOf(PrimaryPurple, PrimaryPurpleDark))
                                    else
                                        Brush.radialGradient(listOf(CardDark, SurfaceVariantDark))
                                )
                                .border(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) PrimaryPurple else CardBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setEnergyLevel(level) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(emoji, fontSize = 20.sp)
                                Text("$level", fontSize = 10.sp, color = if (isSelected) Color.White else TextMuted)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Goals Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("🎯 Today's Goals", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                Text("What do you want to achieve today?", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(12.dp))
                listOf(
                    Triple(state.goal1, "Priority 1 goal", { g: String -> viewModel.setGoal1(g) }),
                    Triple(state.goal2, "Priority 2 goal", { g: String -> viewModel.setGoal2(g) }),
                    Triple(state.goal3, "Priority 3 goal (optional)", { g: String -> viewModel.setGoal3(g) })
                ).forEach { (value, hint, setter) ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = setter,
                        placeholder = { Text(hint, color = TextMuted, fontSize = 14.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = PrimaryPurple,
                            focusedContainerColor = SurfaceVariantDark,
                            unfocusedContainerColor = SurfaceVariantDark
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // API key warning if empty
            if (apiKey.isBlank()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "⚠️ No Gemini API key set",
                        color = WarningAmber,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Go to Settings → Enter your Gemini API key to generate AI plans.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(16.dp))
            }

            // Generate Button
            GradientButton(
                text = if (state.isLoading) "Generating..." else "Generate My Plan",
                emoji = if (!state.isLoading) "✨" else "",
                onClick = { viewModel.generatePlan(apiKey) },
                enabled = !state.isLoading && apiKey.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            // Loading indicator
            AnimatedVisibility(visible = state.isLoading) {
                Column(
                    modifier = Modifier.padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = PrimaryPurple)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Your AI coach is thinking...",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }

            // Error
            state.error?.let { err ->
                Spacer(Modifier.height(16.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("❌ Error", color = ErrorRed, fontWeight = FontWeight.Bold)
                    Text(err, fontSize = 13.sp, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("Dismiss", color = ErrorRed)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

private fun energyDescription(level: Int) = when (level) {
    1 -> "Very Low — Take it easy today"
    2 -> "Low — Light tasks preferred"
    3 -> "Moderate — Balanced workload"
    4 -> "High — Go for the big tasks!"
    5 -> "Peak — Crush your hardest goals!"
    else -> "Moderate"
}

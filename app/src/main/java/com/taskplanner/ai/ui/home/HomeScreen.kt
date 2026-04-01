package com.taskplanner.ai.ui.home

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taskplanner.ai.domain.model.DailyPlan
import com.taskplanner.ai.ui.components.*
import com.taskplanner.ai.ui.theme.*
import java.util.*

@Composable
fun HomeScreen(
    plan: DailyPlan?,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isSpeaking by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refreshStats() }

    // Initialize TTS
    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setSpeechRate(1.0f)
                tts?.setPitch(0.95f)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { tts?.shutdown() }
    }

    val activePlan = plan ?: state.currentPlan

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundDark, SurfaceVariantDark)))
    ) {
        if (activePlan == null) {
            // Empty state
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🤖", fontSize = 64.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "No plan yet",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    "Tap 'Morning Check-In'\nto generate your AI-powered plan",
                    fontSize = 15.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                item {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            activePlan.date,
                            fontSize = 14.sp,
                            color = AccentCyan,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Your Daily Plan",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            "\"${state.motivationalQuote}\"",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Progress + Voice row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val progress = if (state.totalCount > 0)
                            state.completedCount.toFloat() / state.totalCount else 0f
                        ProgressRing(
                            progress = progress,
                            label = "${state.completedCount}/${state.totalCount}",
                            sublabel = "tasks",
                            size = 100.dp
                        )

                        // Voice Summary Button
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(PrimaryPurple.copy(0.3f), SurfaceVariantDark)
                                    )
                                )
                                .border(1.dp, PrimaryPurple.copy(0.5f), RoundedCornerShape(16.dp))
                                .clickable {
                                    if (isSpeaking) {
                                        tts?.stop()
                                        isSpeaking = false
                                    } else {
                                        activePlan.voiceSummary.takeIf { it.isNotBlank() }?.let { summary ->
                                            tts?.speak(summary, TextToSpeech.QUEUE_FLUSH, null, "plan_summary")
                                            isSpeaking = true
                                        }
                                    }
                                }
                                .padding(16.dp)
                        ) {
                            Icon(
                                if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = "Voice Summary",
                                tint = PrimaryPurple,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("Voice\nSummary", fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center)
                        }
                    }
                }

                // Top 3 Priorities
                if (activePlan.top3Priorities.isNotEmpty()) {
                    item { SectionHeader("Top 3 Priorities", "🏆") }
                    items(activePlan.top3Priorities.take(3).mapIndexed { i, p -> Pair(i + 1, p) }) { (idx, p) ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PrimaryPurple),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$idx", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(p, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                // Time-blocked Schedule
                if (activePlan.blocks.isNotEmpty()) {
                    item { SectionHeader("Time-Blocked Schedule", "📅") }
                    items(activePlan.blocks) { block ->
                        TimeBlockCard(block = block)
                    }
                }

                // Additional Tasks
                if (activePlan.additionalTasks.isNotEmpty()) {
                    item { SectionHeader("Additional Tasks", "📋") }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            activePlan.additionalTasks.forEach { task ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("•", color = AccentCyan, fontSize = 18.sp, modifier = Modifier.width(20.dp))
                                    Text(task, color = TextPrimary, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                // Optimization Suggestions
                if (activePlan.optimizationSuggestions.isNotEmpty()) {
                    item { SectionHeader("Optimization Tips", "💡") }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            activePlan.optimizationSuggestions.forEach { tip ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("✦ ", color = PrimaryPurpleLight, fontSize = 14.sp)
                                    Text(tip, color = TextSecondary, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(80.dp)) } // nav bar clearance
            }
        }
    }
}

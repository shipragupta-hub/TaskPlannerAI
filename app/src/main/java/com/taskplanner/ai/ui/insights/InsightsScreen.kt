package com.taskplanner.ai.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taskplanner.ai.data.local.TaskRepository
import com.taskplanner.ai.domain.model.ReflectionEntry
import com.taskplanner.ai.ui.components.GlassCard
import com.taskplanner.ai.ui.components.ProgressRing
import com.taskplanner.ai.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

@HiltViewModel
class InsightsViewModel @Inject constructor(private val repo: TaskRepository) : ViewModel() {
    val reflections = repo.getRecentReflections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun InsightsScreen(viewModel: InsightsViewModel = hiltViewModel()) {
    val reflections by viewModel.reflections.collectAsState()
    val avgEnergy = reflections.map { it.energyRating }.average().takeIf { !it.isNaN() } ?: 0.0
    val avgFocus = reflections.map { it.focusRating }.average().takeIf { !it.isNaN() } ?: 0.0
    val streak = reflections.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundDark, SurfaceVariantDark)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text("📈 Insights", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Your productivity at a glance", fontSize = 14.sp, color = TextSecondary)

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProgressRing(
                    progress = (avgEnergy / 5f).toFloat(),
                    label = String.format("%.1f", avgEnergy),
                    sublabel = "Avg Energy",
                    size = 96.dp,
                    strokeWidth = 8.dp
                )
                ProgressRing(
                    progress = (avgFocus / 5f).toFloat(),
                    label = String.format("%.1f", avgFocus),
                    sublabel = "Avg Focus",
                    size = 96.dp,
                    strokeWidth = 8.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$streak", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                    Text("Day", fontSize = 12.sp, color = TextMuted)
                    Text("Streak", fontSize = 12.sp, color = TextMuted)
                    Text("🔥", fontSize = 20.sp)
                }
            }

            // Weekly heatmap
            if (reflections.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("📊 Weekly Energy & Focus", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    val recent = reflections.take(7).reversed()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        recent.forEach { r ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val energyH = (r.energyRating / 5f * 80).dp
                                val focusH = (r.focusRating / 5f * 80).dp
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .height(energyH)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(
                                                Brush.verticalGradient(listOf(PrimaryPurple, PrimaryPurpleDark))
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .height(focusH)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(
                                                Brush.verticalGradient(listOf(AccentCyan, AccentCyanDim))
                                            )
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
                                    .format(java.util.Date(r.date)),
                                    fontSize = 10.sp, color = TextMuted)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(PrimaryPurple))
                            Spacer(Modifier.width(4.dp))
                            Text("Energy", fontSize = 11.sp, color = TextMuted)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(AccentCyan))
                            Spacer(Modifier.width(4.dp))
                            Text("Focus", fontSize = 11.sp, color = TextMuted)
                        }
                    }
                }
            }

            // Recent Reflections
            if (reflections.isNotEmpty()) {
                Text("📝 Recent Reflections", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                reflections.take(5).forEach { r ->
                    ReflectionHistoryCard(r)
                }
            } else {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("📊", fontSize = 32.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No insights yet", color = TextSecondary, fontSize = 15.sp)
                        Text("Complete end-of-day reflections\nto see your trends here",
                            fontSize = 13.sp, color = TextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ReflectionHistoryCard(entry: ReflectionEntry) {
    val dateStr = java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.getDefault())
        .format(java.util.Date(entry.date))

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(dateStr, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RatingBadge("⚡${entry.energyRating}", PrimaryPurple)
                RatingBadge("🧠${entry.focusRating}", AccentCyanDim)
            }
        }
        if (entry.accomplishments.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(entry.accomplishments, fontSize = 13.sp, color = TextSecondary, maxLines = 2)
        }
    }
}

@Composable
private fun RatingBadge(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = color.copy(0.15f)) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 12.sp, color = color, fontWeight = FontWeight.Bold
        )
    }
}

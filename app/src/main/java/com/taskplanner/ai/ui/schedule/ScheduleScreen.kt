package com.taskplanner.ai.ui.schedule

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
import com.taskplanner.ai.domain.model.DailyPlan
import com.taskplanner.ai.domain.model.DailyPlanBlock
import com.taskplanner.ai.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ScheduleScreen(plan: DailyPlan?) {
    val timeNow = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundDark, SurfaceVariantDark)))
    ) {
        if (plan == null || plan.blocks.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("📅", fontSize = 56.sp)
                Spacer(Modifier.height(12.dp))
                Text("No schedule yet", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("Generate your daily plan first", fontSize = 14.sp, color = TextSecondary)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    Text("📅 Schedule", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(plan.date, fontSize = 14.sp, color = AccentCyan)
                    Spacer(Modifier.height(16.dp))
                }

                // Legend
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        listOf(
                            "Focus" to FocusBlock,
                            "Break" to BreakBlock,
                            "Meeting" to MeetingBlock,
                            "Buffer" to BufferBlock
                        ).forEach { (label, color) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(color)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(label, fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }
                }

                items(plan.blocks) { block ->
                    TimelineBlock(block = block, currentTime = timeNow)
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun TimelineBlock(block: DailyPlanBlock, currentTime: String) {
    val blockColor = when (block.type.lowercase()) {
        "focus" -> FocusBlock
        "break" -> BreakBlock
        "meeting" -> MeetingBlock
        "buffer" -> BufferBlock
        "personal" -> PersonalBlock
        else -> TextMuted
    }

    val isPast = try {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        fmt.parse(block.time)!!.before(fmt.parse(currentTime)!!)
    } catch (e: Exception) { false }

    val typeEmoji = when (block.type.lowercase()) {
        "focus" -> "🎯"
        "break" -> "☕"
        "meeting" -> "📅"
        "buffer" -> "⏳"
        "personal" -> "🌿"
        else -> "📌"
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        // Timeline left side
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(56.dp)
        ) {
            Text(
                block.time,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isPast) TextMuted else blockColor
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (isPast) TextMuted else blockColor)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(60.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (isPast) TextMuted.copy(0.3f) else blockColor.copy(0.5f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Spacer(Modifier.width(8.dp))

        // Block card
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isPast) SurfaceDark.copy(0.5f)
                    else blockColor.copy(0.1f)
                )
                .border(
                    1.dp,
                    if (isPast) CardBorder else blockColor.copy(0.3f),
                    RoundedCornerShape(12.dp)
                )
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$typeEmoji ${block.task}", fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isPast) TextMuted else TextPrimary,
                    modifier = Modifier.weight(1f), maxLines = 2)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = blockColor.copy(if (isPast) 0.1f else 0.2f)
                ) {
                    Text(
                        "${block.durationMinutes}m",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        color = if (isPast) TextMuted else blockColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (block.tip.isNotEmpty() && !isPast) {
                Spacer(Modifier.height(4.dp))
                Text("💡 ${block.tip}", fontSize = 12.sp, color = TextSecondary, maxLines = 2)
            }
        }
    }
}

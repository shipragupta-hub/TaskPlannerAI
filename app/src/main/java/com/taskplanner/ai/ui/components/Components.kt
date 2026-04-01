package com.taskplanner.ai.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskplanner.ai.domain.model.DailyPlanBlock
import com.taskplanner.ai.domain.model.Task
import com.taskplanner.ai.domain.model.EisenhowerQuadrant
import com.taskplanner.ai.ui.theme.*

// ─── Gradient Card ───────────────────────────────────────────────
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseModifier = modifier
        .clip(RoundedCornerShape(16.dp))
        .background(
            brush = Brush.linearGradient(
                listOf(CardDark.copy(alpha = 0.9f), SurfaceVariantDark.copy(alpha = 0.7f))
            )
        )
        .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
        .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
        .padding(16.dp)

    Column(modifier = baseModifier, content = content)
}

// ─── Animated Progress Ring ───────────────────────────────────────
@Composable
fun ProgressRing(
    progress: Float,        // 0f..1f
    size: Dp = 120.dp,
    strokeWidth: Dp = 10.dp,
    label: String = "",
    sublabel: String = ""
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, easing = EaseOutCubic),
        label = "progress"
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val diameter = size.toPx() - stroke
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            val arcSize = Size(diameter, diameter)

            // Background track
            drawArc(
                color = SurfaceVariantDark,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            // Filled arc
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(PrimaryPurple, AccentCyan, PrimaryPurple),
                    center = Offset(size.toPx() / 2, size.toPx() / 2)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (sublabel.isNotEmpty()) {
                Text(sublabel, fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}

// ─── Time Block Card ─────────────────────────────────────────────
@Composable
fun TimeBlockCard(
    block: DailyPlanBlock,
    modifier: Modifier = Modifier
) {
    val blockColor = when (block.type.lowercase()) {
        "focus" -> FocusBlock
        "break" -> BreakBlock
        "meeting" -> MeetingBlock
        "buffer" -> BufferBlock
        "personal" -> PersonalBlock
        else -> TextMuted
    }
    val typeEmoji = when (block.type.lowercase()) {
        "focus" -> "🎯"
        "break" -> "☕"
        "meeting" -> "📅"
        "buffer" -> "⏳"
        "personal" -> "🌿"
        else -> "📌"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Color bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(blockColor)
        )
        Spacer(Modifier.width(12.dp))
        // Time
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(50.dp)) {
            Text(block.time, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = blockColor)
            Text("${block.durationMinutes}m", fontSize = 11.sp, color = TextMuted)
        }
        Spacer(Modifier.width(12.dp))
        // Content
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$typeEmoji ", fontSize = 14.sp)
                Text(
                    block.task, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    color = TextPrimary, maxLines = 2
                )
            }
            if (block.tip.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("💡 ${block.tip}", fontSize = 12.sp, color = TextSecondary, maxLines = 2)
            }
        }
        // Type badge
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = blockColor.copy(alpha = 0.15f),
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text(
                block.type.uppercase(),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = blockColor
            )
        }
    }
}

// ─── Task Card ───────────────────────────────────────────────────
@Composable
fun TaskCard(
    task: Task,
    onComplete: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quadrantColor = when (task.quadrant) {
        EisenhowerQuadrant.DO_FIRST -> UrgentImportant
        EisenhowerQuadrant.SCHEDULE -> NotUrgentImportant
        EisenhowerQuadrant.DELEGATE -> UrgentNotImportant
        EisenhowerQuadrant.ELIMINATE -> NotUrgentNotImportant
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onComplete,
                colors = CheckboxDefaults.colors(
                    checkedColor = PrimaryPurple,
                    uncheckedColor = TextMuted,
                    checkmarkColor = Color.White
                )
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (task.isCompleted) TextMuted else TextPrimary,
                    maxLines = 2
                )
                if (task.description.isNotEmpty()) {
                    Text(task.description, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniChip(task.quadrant.name.replace('_', ' '), quadrantColor)
                    MiniChip("${task.estimatedMinutes}m", TextMuted)
                    MiniChip(task.energyCost.name, AccentCyanDim)
                }
            }
            IconButton(onClick = onDelete) {
                Text("🗑", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun MiniChip(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 10.sp,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

// ─── Section Header ───────────────────────────────────────────────
@Composable
fun SectionHeader(title: String, emoji: String = "") {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        if (emoji.isNotEmpty()) {
            Text("$emoji ", fontSize = 18.sp)
        }
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.width(8.dp))
        Divider(
            modifier = Modifier.weight(1f),
            color = CardBorder,
            thickness = 1.dp
        )
    }
}

// ─── Gradient Button ─────────────────────────────────────────────
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emoji: String = ""
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled)
                    Brush.horizontalGradient(listOf(PrimaryPurple, AccentCyanDim))
                else
                    Brush.horizontalGradient(listOf(TextMuted, TextMuted))
            ),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = TextMuted
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp)
    ) {
        if (emoji.isNotEmpty()) {
            Text("$emoji ", fontSize = 18.sp)
        }
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

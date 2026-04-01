package com.taskplanner.ai.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taskplanner.ai.ui.components.GlassCard
import com.taskplanner.ai.ui.components.GradientButton
import com.taskplanner.ai.ui.theme.*

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val apiKey by viewModel.apiKey.collectAsState()
    val reflectionHour by viewModel.reflectionHour.collectAsState()
    val speechRate by viewModel.speechRate.collectAsState()

    var editingApiKey by remember { mutableStateOf(apiKey) }
    var showKey by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(apiKey) { editingApiKey = apiKey }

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
            Text("⚙️ Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Configure your AI task planner", fontSize = 14.sp, color = TextSecondary)

            // API Key Section
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("🔑 Gemini API Key", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Get your free API key at aistudio.google.com",
                    fontSize = 12.sp, color = AccentCyan
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = editingApiKey,
                    onValueChange = { editingApiKey = it; saved = false },
                    label = { Text("API Key", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = TextMuted
                            )
                        }
                    },
                    colors = settingsFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                GradientButton(
                    text = if (saved) "Saved ✓" else "Save API Key",
                    emoji = if (!saved) "💾" else "",
                    onClick = {
                        viewModel.saveApiKey(editingApiKey.trim())
                        saved = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (apiKey.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SuccessGreen)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("API key is configured", fontSize = 12.sp, color = SuccessGreen)
                    }
                }
            }

            // Voice Settings
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("🔊 Voice Output", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text("Speech Rate", fontSize = 14.sp, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("0.75" to "Slow", "1.0" to "Normal", "1.25" to "Fast").forEach { (rate, label) ->
                        val isSelected = speechRate == rate
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) PrimaryPurple else SurfaceDark,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSelected) PrimaryPurple else CardBorder, RoundedCornerShape(8.dp))
                                .clickable { viewModel.saveSpeechRate(rate) }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(label, fontSize = 13.sp, color = if (isSelected) androidx.compose.ui.graphics.Color.White else TextPrimary, fontWeight = FontWeight.Medium)
                                Text(rate + "x", fontSize = 11.sp, color = if (isSelected) PrimaryPurpleLight else TextMuted)
                            }
                        }
                    }
                }
            }

            // Reflection Notification
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("🔔 Reflection Reminder", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text("Remind me at:", fontSize = 14.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(18 to "6 PM", 19 to "7 PM", 20 to "8 PM", 21 to "9 PM", 22 to "10 PM").forEach { (hour, label) ->
                        val isSelected = reflectionHour == hour
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) PrimaryPurple.copy(0.3f) else SurfaceDark,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSelected) PrimaryPurple else CardBorder, RoundedCornerShape(8.dp))
                                .clickable { viewModel.saveReflectionHour(hour) }
                        ) {
                            Text(
                                label,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                color = if (isSelected) PrimaryPurpleLight else TextSecondary
                            )
                        }
                    }
                }
            }

            // About
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("ℹ️ About", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                InfoRow("App", "Task Planner AI v1.0")
                InfoRow("AI Engine", "Google Gemini 1.5 Flash")
                InfoRow("Voice", "Android TTS")
                InfoRow("Storage", "Local Room Database")
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = TextSecondary)
        Text(value, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryPurple,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = PrimaryPurple,
    focusedLabelColor = PrimaryPurpleLight,
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark
)

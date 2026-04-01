package com.taskplanner.ai.data.ai

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.taskplanner.ai.domain.model.CalendarEvent
import com.taskplanner.ai.domain.model.DailyPlan
import com.taskplanner.ai.domain.model.DailyPlanBlock
import com.taskplanner.ai.domain.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

// -------- Gemini API request / response models --------

data class GeminiRequest(
    val contents: List<GeminiContent>,
    @SerializedName("generationConfig") val generationConfig: GenerationConfig = GenerationConfig()
)

data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String = "user"
)

data class GeminiPart(val text: String)

data class GenerationConfig(
    val temperature: Float = 0.7f,
    @SerializedName("maxOutputTokens") val maxOutputTokens: Int = 8192,
    val responseMimeType: String = "application/json"
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiContent?
)

// The structured JSON we ask Gemini to return
data class PlanResponse(
    @SerializedName("daily_plan") val dailyPlan: List<PlanBlock> = emptyList(),
    @SerializedName("top_3_priorities") val top3Priorities: List<String> = emptyList(),
    @SerializedName("additional_tasks") val additionalTasks: List<String> = emptyList(),
    @SerializedName("optimization_suggestions") val optimizationSuggestions: List<String> = emptyList(),
    @SerializedName("reflection_prompts") val reflectionPrompts: List<String> = emptyList(),
    @SerializedName("voice_summary") val voiceSummary: String = ""
)

data class PlanBlock(
    val time: String = "",
    @SerializedName("duration_min") val durationMin: Int = 30,
    val type: String = "focus",
    val task: String = "",
    val tip: String = ""
)

// -------- Repository --------

@Singleton
class GeminiRepository @Inject constructor() {

    private val gson = Gson()
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val BASE_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    suspend fun generateDailyPlan(
        apiKey: String,
        energyLevel: Int,
        todayGoals: List<String>,
        tasks: List<Task>,
        calendarEvents: List<CalendarEvent>,
        recentReflectionSummary: String
    ): Result<DailyPlan> {
        return try {
            val prompt = buildPrompt(energyLevel, todayGoals, tasks, calendarEvents, recentReflectionSummary)
            val requestBody = buildRequest(prompt)
            val jsonBody = gson.toJson(requestBody)

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            val response = withContext(Dispatchers.IO) {
                client.newCall(request).execute()
            }

            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return Result.failure(Exception("Gemini API error ${response.code}: $responseBody"))
            }

            val geminiResponse = gson.fromJson(responseBody, GeminiResponse::class.java)
            val text = geminiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return Result.failure(Exception("Empty response from Gemini"))

            // Extract JSON block from the response
            val jsonText = extractJsonFromText(text)
            val planResponse = gson.fromJson(jsonText, PlanResponse::class.java)

            val dailyPlan = DailyPlan(
                date = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()),
                blocks = planResponse.dailyPlan.map {
                    DailyPlanBlock(it.time, it.durationMin, it.type, it.task, it.tip)
                },
                top3Priorities = planResponse.top3Priorities,
                additionalTasks = planResponse.additionalTasks,
                optimizationSuggestions = planResponse.optimizationSuggestions,
                reflectionPrompts = planResponse.reflectionPrompts,
                voiceSummary = planResponse.voiceSummary
            )
            Result.success(dailyPlan)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildPrompt(
        energyLevel: Int,
        todayGoals: List<String>,
        tasks: List<Task>,
        calendarEvents: List<CalendarEvent>,
        reflectionSummary: String
    ): String {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val now = SimpleDateFormat("EEEE, MMMM d yyyy HH:mm", Locale.getDefault()).format(Date())

        val taskList = tasks.filter { !it.isCompleted }.joinToString("\n") { t ->
            "- ${t.title} [Urgency:${t.urgency}, Importance:${t.importance}, Est:${t.estimatedMinutes}min, Energy:${t.energyCost}]"
        }.ifEmpty { "No tasks added yet" }

        val eventList = calendarEvents.joinToString("\n") { e ->
            "- ${e.title}: ${timeFmt.format(Date(e.startMillis))} – ${timeFmt.format(Date(e.endMillis))}"
        }.ifEmpty { "No calendar events" }

        val goalList = todayGoals.joinToString("\n") { "- $it" }.ifEmpty { "No goals specified" }

        return """
You are a world-class AI productivity coach. Today is $now.

Generate a comprehensive, realistic daily plan for this user. Consider their energy level, goals, calendar, and tasks.

USER INPUT:
Energy Level: $energyLevel/5 (${energyLevelDescription(energyLevel)})
Today's Goals:
$goalList

Calendar Events (next 24 hours):
$eventList

Task Backlog:
$taskList

Recent Patterns:
$reflectionSummary

INSTRUCTIONS:
1. Create a time-blocked schedule starting from the current time
2. Prioritize tasks using the Eisenhower Matrix (urgent+important first)
3. Schedule deep focus work during peak energy hours (mid-morning / early afternoon for average)
4. Include 5–10 min breaks every 60–90 min of focused work
5. Add buffer blocks between commitments
6. Don't over-schedule — leave 20% buffer time
7. Generate a 60–90 second voice summary in a calm, motivating coaching tone (conversational, suitable for listening)
8. Keep the voice summary under 200 words

RESPOND WITH ONLY VALID JSON in this exact format:
{
  "daily_plan": [
    { "time": "HH:MM", "duration_min": 90, "type": "focus|break|meeting|buffer|personal", "task": "Task description", "tip": "Productivity tip" }
  ],
  "top_3_priorities": ["Priority 1", "Priority 2", "Priority 3"],
  "additional_tasks": ["Task A", "Task B"],
  "optimization_suggestions": ["Suggestion 1", "Suggestion 2", "Suggestion 3"],
  "reflection_prompts": ["Prompt 1", "Prompt 2", "Prompt 3"],
  "voice_summary": "Good morning! Your coaching summary here..."
}
        """.trimIndent()
    }

    private fun energyLevelDescription(level: Int) = when (level) {
        1 -> "Very low — feeling drained"
        2 -> "Low — a bit tired"
        3 -> "Moderate — feeling okay"
        4 -> "High — feeling energized"
        5 -> "Peak — feeling excellent"
        else -> "Moderate"
    }

    private fun buildRequest(prompt: String) = GeminiRequest(
        contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt))))
    )

    private fun extractJsonFromText(text: String): String {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start != -1 && end != -1) text.substring(start, end + 1) else text
    }
}

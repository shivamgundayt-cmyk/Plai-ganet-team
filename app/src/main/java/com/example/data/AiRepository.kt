package com.example.data

import com.example.BuildConfig
import com.example.model.AgentConfigEntity
import com.example.model.AiAgentProfile
import com.example.model.ChatMessageEntity
import com.example.model.PersonalityMode
import com.example.model.PriyaTeamRegistry
import com.example.model.UserSettings
import com.example.model.VoiceLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed interface PriyaCommandAction {
    data object None : PriyaCommandAction
    data object StartTeamMeeting : PriyaCommandAction
    data object GenerateDailyReport : PriyaCommandAction
    data object OpenYouTubeApp : PriyaCommandAction
    data object OpenInstagramApp : PriyaCommandAction
    data object OpenCameraApp : PriyaCommandAction
    data object PlayMusic : PriyaCommandAction
    data object CheckBattery : PriyaCommandAction
    data object ReadNotifications : PriyaCommandAction
    data class SetReminder(val label: String) : PriyaCommandAction
    data object RequestAudioRecording : PriyaCommandAction
    data class CoachAgent(val agentId: String, val complaint: String) : PriyaCommandAction
    data class DelegateTask(val agentId: String, val taskTitle: String) : PriyaCommandAction
    data object CheckInstagramSummary : PriyaCommandAction
    data object CheckYouTubeSummary : PriyaCommandAction
    data class WebSearch(val query: String) : PriyaCommandAction
}

data class AgentOrchestrationResult(
    val respondingAgentId: String,
    val replyText: String,
    val action: PriyaCommandAction,
    val isSampleAi: Boolean = false
)

data class YouTubeContentPackage(
    val title: String,
    val script: String,
    val description: String,
    val tags: List<String>,
    val isSampleAi: Boolean = false
)

data class InstagramContentPackage(
    val reelIdea: String,
    val caption: String,
    val hashtags: List<String>,
    val isSampleAi: Boolean = false
)

data class ThumbnailConceptResult(
    val headlineText: String,
    val visualConcept: String,
    val paletteNotes: String,
    val isSampleAi: Boolean = false
)

data class MeetingTurn(
    val agent: AiAgentProfile,
    val statement: String
)

data class CoachingAdjustment(
    val explanation: String,
    val newGuideline: String,
    val updatedScore: Int
)

// Gemini 2.5 models were retired for most keys (HTTP 404). Newest first.
private val GEMINI_IMAGE_MODELS = listOf("gemini-nano-banana-2.1", "gemini-3.1-flash-image", "gemini-3.1-flash-lite-image", "gemini-2.5-flash-image")
private val GEMINI_MODELS = listOf("gemini-3.5-flash-lite", "gemini-3.6-flash", "gemini-3.5-flash")

fun resolveGeminiApiKey(settings: UserSettings): String {
    val userEntered = settings.geminiApiKey.trim()
    if (userEntered.isNotEmpty()) return userEntered
    val buildKey = try {
        BuildConfig.GEMINI_API_KEY.trim()
    } catch (_: Exception) {
        ""
    }
    return if (buildKey.isNotEmpty() && buildKey != "MY_GEMINI_API_KEY") buildKey else ""
}

interface AiRepository {
    fun hasConfiguredKey(settings: UserSettings): Boolean

    suspend fun routeAndRespond(
        command: String,
        settings: UserSettings,
        agentConfigs: Map<String, AgentConfigEntity>,
        recentHistory: List<ChatMessageEntity>
    ): AgentOrchestrationResult

    suspend fun chatWithAgent(
        agent: AiAgentProfile,
        message: String,
        settings: UserSettings,
        config: AgentConfigEntity?
    ): String

    suspend fun generateYouTubePackage(topic: String, settings: UserSettings): YouTubeContentPackage
    suspend fun generateInstagramPackage(topic: String, settings: UserSettings): InstagramContentPackage
    suspend fun generateResearchBrief(
        topic: String,
        liveWebContext: String,
        settings: UserSettings
    ): String

    suspend fun generateThumbnailConcept(
        topic: String,
        style: String,
        settings: UserSettings
    ): ThumbnailConceptResult

    suspend fun generateMeetingReports(
        settings: UserSettings,
        pendingCount: Int,
        completedCount: Int,
        ytSummary: String,
        igSummary: String
    ): List<MeetingTurn>

    suspend fun evaluateMistakeAndCoach(
        agent: AiAgentProfile,
        complaint: String,
        currentGuidelines: String,
        currentScore: Int,
        settings: UserSettings
    ): CoachingAdjustment

    /** Gemini image model se thumbnail image (PNG/JPEG bytes). */
    suspend fun generateThumbnailImage(prompt: String, settings: UserSettings): Result<ByteArray> =
        Result.failure(IllegalStateException("Gemini key nahi hai"))

    /** Gemini + Google Search se live internet jawab. */
    suspend fun searchWebAnswer(query: String, settings: UserSettings): Result<String> =
        Result.failure(IllegalStateException("Gemini key nahi hai"))
}

/**
 * Uses live Gemini 2.5 Flash REST API whenever a Gemini API key is configured
 * (via Settings > Gemini API Key OR Secrets panel GEMINI_API_KEY), and falls back cleanly
 * to local deterministic routing without repeating user commands or requesting Firebase.
 */
class HybridGeminiAiRepository(
    private val fallback: PlaceholderAiRepository = PlaceholderAiRepository(),
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .callTimeout(100, TimeUnit.SECONDS)
        .build()
) : AiRepository {

    override fun hasConfiguredKey(settings: UserSettings): Boolean =
        resolveGeminiApiKey(settings).isNotBlank()

    private fun styleDescription(mode: PersonalityMode): String = when (mode) {
        PersonalityMode.SWEET -> "warm, polite, caring, friendly female executive"
        PersonalityMode.SPICY -> "witty, confident, sharp, playful female executive"
        PersonalityMode.SAVAGE -> "bold, humorous, unfiltered, confident boss (never abusive)"
    }

    private fun languageInstruction(lang: VoiceLanguage): String = when (lang) {
        VoiceLanguage.HINDI -> "Natural Hindi (Devanagari or easy conversational Hindi)"
        VoiceLanguage.HINGLISH -> "Natural conversational Hinglish (Hindi written in Roman script)"
        VoiceLanguage.ENGLISH -> "Natural Indian English"
    }

    private suspend fun callGemini(
        apiKey: String,
        prompt: String,
        expectJson: Boolean = false,
        useSearch: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
                if (expectJson) {
                    put(
                        "generationConfig",
                        JSONObject().put("responseMimeType", "application/json")
                    )
                }
                if (useSearch) {
                    put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
                }
            }
            val body = root.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            var raw = ""
            var lastCode = 0
            var ok = false
            // 404 = model retired/unavailable -> automatically try the next model
            for (model in GEMINI_MODELS) {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()
                try {
                    httpClient.newCall(request).execute().use { r ->
                        lastCode = r.code
                        raw = r.body?.string().orEmpty()
                        ok = r.isSuccessful
                    }
                } catch (e: java.io.IOException) {
                    // timeout / network error -> try next model
                    lastCode = -1
                    raw = e.message.orEmpty()
                    continue
                }
                if (ok || (lastCode != 404 && lastCode != 503 && lastCode != 429)) break
            }
            run {
                if (!ok) {
                    val detail = try {
                        JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
                    } catch (e: Exception) { "" }
                    return@withContext Result.failure(
                        IllegalStateException(
                            if (lastCode == -1) "Network/timeout: ${raw.take(100)}"
                            else "Gemini HTTP $lastCode ${detail.take(120)}".trim()
                        )
                    )
                }
                val json = JSONObject(raw)
                val partsArr = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                val sb = StringBuilder()
                if (partsArr != null) {
                    for (i in 0 until partsArr.length()) {
                        val part = partsArr.optJSONObject(i) ?: continue
                        if (part.optBoolean("thought", false)) continue
                        sb.append(part.optString("text", ""))
                    }
                }
                val text = sb.toString().trim()
                if (text.isBlank()) {
                    Result.failure(IllegalStateException("Empty Gemini response"))
                } else {
                    Result.success(text)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun routeAndRespond(
        command: String,
        settings: UserSettings,
        agentConfigs: Map<String, AgentConfigEntity>,
        recentHistory: List<ChatMessageEntity>
    ): AgentOrchestrationResult {
        // Fast-match deterministic phone/meeting actions first for instant execution
        val deterministic = fallback.matchDeterministicAction(command, settings)
        if (deterministic != null) {
            return deterministic
        }

        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) {
            return fallback.routeAndRespond(command, settings, agentConfigs, recentHistory)
        }

        val historyBlock = recentHistory.takeLast(6).joinToString("\n") { "${it.senderName}: ${it.message}" }
        val prompt = """
            You are ${settings.assistantName}, the female CEO & Main AI Manager of Shivam's 8-agent AI organization.
            Personality: ${styleDescription(settings.personalityMode)}.
            Language: ${languageInstruction(settings.voiceLanguage)}.
            Owner name: ${settings.userName}.
            Team members:
            - priya (CEO & Coordinator)
            - aarohi (YouTube Manager)
            - meera (Video Editor)
            - kiara (Thumbnail Designer)
            - anaya (Instagram Manager)
            - riya (Reels & Shorts Specialist)
            - sana (Web Research Specialist)
            - nisha (Personal Phone Assistant)

            CRITICAL RULES:
            1. NEVER repeat, quote, or restate the user's question/command at the beginning of your reply. Answer directly!
            2. Keep reply concise (1-3 natural spoken sentences) so it sounds great via Text-to-Speech.
            3. Pick the right intent from: NONE, START_MEETING, GENERATE_REPORT, OPEN_YOUTUBE, OPEN_INSTAGRAM, OPEN_CAMERA, PLAY_MUSIC, CHECK_BATTERY, READ_NOTIFICATIONS, SET_REMINDER, REQUEST_RECORDING, COACH_AGENT, DELEGATE_TASK, CHECK_INSTAGRAM, CHECK_YOUTUBE, WEB_SEARCH.

            Recent context:
            $historyBlock

            User command: $command

            Return strict JSON:
            {
              "respondingAgentId": "priya|aarohi|meera|kiara|anaya|riya|sana|nisha",
              "intent": "NONE|START_MEETING|GENERATE_REPORT|OPEN_YOUTUBE|OPEN_INSTAGRAM|OPEN_CAMERA|PLAY_MUSIC|CHECK_BATTERY|READ_NOTIFICATIONS|SET_REMINDER|REQUEST_RECORDING|COACH_AGENT|DELEGATE_TASK|CHECK_INSTAGRAM|CHECK_YOUTUBE|WEB_SEARCH",
              "taskTitle": "optional short task title if DELEGATE_TASK",
              "replyText": "direct reply without repeating the user's command"
            }
        """.trimIndent()

        val res = callGemini(apiKey, prompt, expectJson = true)
        return res.fold(
            onSuccess = { jsonText ->
                try {
                    val obj = JSONObject(jsonText)
                    val agentId = obj.optString("respondingAgentId", PriyaTeamRegistry.ID_PRIYA)
                    val intentStr = obj.optString("intent", "NONE")
                    val taskTitle = obj.optString("taskTitle", command.take(60))
                    val reply = obj.optString("replyText").ifBlank { "Ji ${settings.userName}, kaam note kar liya hai." }
                    val action = when (intentStr) {
                        "START_MEETING" -> PriyaCommandAction.StartTeamMeeting
                        "GENERATE_REPORT" -> PriyaCommandAction.GenerateDailyReport
                        "OPEN_YOUTUBE" -> PriyaCommandAction.OpenYouTubeApp
                        "OPEN_INSTAGRAM" -> PriyaCommandAction.OpenInstagramApp
                        "OPEN_CAMERA" -> PriyaCommandAction.OpenCameraApp
                        "PLAY_MUSIC" -> PriyaCommandAction.PlayMusic
                        "CHECK_BATTERY" -> PriyaCommandAction.CheckBattery
                        "READ_NOTIFICATIONS" -> PriyaCommandAction.ReadNotifications
                        "SET_REMINDER" -> PriyaCommandAction.SetReminder(taskTitle)
                        "REQUEST_RECORDING" -> PriyaCommandAction.RequestAudioRecording
                        "COACH_AGENT" -> PriyaCommandAction.CoachAgent(agentId, command)
                        "DELEGATE_TASK" -> PriyaCommandAction.DelegateTask(agentId, taskTitle)
                        "CHECK_INSTAGRAM" -> PriyaCommandAction.CheckInstagramSummary
                        "CHECK_YOUTUBE" -> PriyaCommandAction.CheckYouTubeSummary
                        "WEB_SEARCH" -> PriyaCommandAction.WebSearch(command)
                        else -> PriyaCommandAction.None
                    }
                    AgentOrchestrationResult(
                        respondingAgentId = PriyaTeamRegistry.byId(agentId).id,
                        replyText = reply,
                        action = action,
                        isSampleAi = false
                    )
                } catch (_: Exception) {
                    AgentOrchestrationResult(
                        respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                        replyText = jsonText,
                        action = PriyaCommandAction.None,
                        isSampleAi = false
                    )
                }
            },
            onFailure = { err ->
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = "Gemini API error (${err.message}). Settings mein apni Gemini API Key check karein.",
                    action = PriyaCommandAction.None,
                    isSampleAi = true
                )
            }
        )
    }

    override suspend fun searchWebAnswer(query: String, settings: UserSettings): Result<String> {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) return Result.failure(IllegalStateException("Gemini key nahi hai"))
        val prompt = """
            Internet par search karke is sawal ka sahi, taaza jawab do.
            Language: ${languageInstruction(settings.voiceLanguage)}.
            Jawab 3-4 chhote sentences mein do, kyunki ye bolkar sunaya jaayega. No markdown, no emojis.
            Sawal: $query
        """.trimIndent()
        return callGemini(apiKey, prompt, useSearch = true)
    }

    override suspend fun generateThumbnailImage(prompt: String, settings: UserSettings): Result<ByteArray> =
        withContext(Dispatchers.IO) {
            val apiKey = resolveGeminiApiKey(settings)
            if (apiKey.isBlank()) {
                return@withContext Result.failure(IllegalStateException("Gemini key nahi hai"))
            }
            val body = JSONObject().apply {
                put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
                put("generationConfig", JSONObject().put("responseModalities", JSONArray().put("TEXT").put("IMAGE")))
            }
            val imgClient = httpClient.newBuilder()
                .readTimeout(120, TimeUnit.SECONDS)
                .callTimeout(130, TimeUnit.SECONDS)
                .build()
            var lastErr = "image model nahi mila"
            for (model in GEMINI_IMAGE_MODELS) {
                try {
                    val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
                    val req = Request.Builder()
                        .url(url)
                        .post(body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                        .build()
                    imgClient.newCall(req).execute().use { r ->
                        val raw = r.body?.string().orEmpty()
                        if (r.isSuccessful) {
                            val parts = JSONObject(raw).optJSONArray("candidates")
                                ?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                            if (parts != null) {
                                for (i in 0 until parts.length()) {
                                    val part = parts.optJSONObject(i) ?: continue
                                    val inline = part.optJSONObject("inlineData") ?: part.optJSONObject("inline_data")
                                    val data = inline?.optString("data").orEmpty()
                                    if (data.isNotEmpty()) {
                                        val bytes = android.util.Base64.decode(data, android.util.Base64.DEFAULT)
                                        return@withContext Result.success(bytes)
                                    }
                                }
                            }
                            lastErr = "$model: image wapas nahi aayi"
                        } else {
                            val msg = try {
                                JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
                            } catch (e: Exception) { "" }
                            lastErr = "HTTP ${r.code} ${msg.take(100)}".trim()
                        }
                    }
                } catch (e: java.io.IOException) {
                    lastErr = "Network/timeout: ${e.message.orEmpty().take(80)}"
                }
            }
            Result.failure(IllegalStateException(lastErr))
        }

    override suspend fun chatWithAgent(
        agent: AiAgentProfile,
        message: String,
        settings: UserSettings,
        config: AgentConfigEntity?
    ): String {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) {
            return fallback.chatWithAgent(agent, message, settings, config)
        }
        val guidelines = config?.guidelinesText.orEmpty()
        val prompt = """
            You are ${agent.name}, the female ${agent.roleTitle} (${agent.department.title}) on Shivam's AI team.
            Personality: ${agent.personalitySummary}.
            Your active coaching rules:
            $guidelines

            CRITICAL RULES:
            - Language: ${languageInstruction(settings.voiceLanguage)}.
            - NEVER repeat or quote the user's message back before answering. Respond directly with concrete help or next steps.
            - Keep response focused (2-4 sentences).

            ${settings.userName} says: $message
        """.trimIndent()

        return callGemini(apiKey, prompt).getOrElse {
            "Gemini API error (${it.message}). Settings mein Gemini API Key verify karein."
        }
    }

    override suspend fun generateYouTubePackage(topic: String, settings: UserSettings): YouTubeContentPackage {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) return fallback.generateYouTubePackage(topic, settings)
        val prompt = """
            You are Aarohi, YouTube Manager for ${settings.userName}.
            Language: ${languageInstruction(settings.voiceLanguage)}.
            Create a complete high-CTR YouTube content package for topic: "$topic".
            Return strict JSON:
            {
              "title": "compelling title",
              "script": "Hook + Body + Call-to-action script",
              "description": "SEO description",
              "tags": ["tag1", "tag2", "tag3", "tag4", "tag5"]
            }
        """.trimIndent()
        return callGemini(apiKey, prompt, expectJson = true).mapCatching { raw ->
            val obj = JSONObject(raw)
            val tagsArr = obj.optJSONArray("tags") ?: JSONArray()
            val tags = List(tagsArr.length()) { idx -> tagsArr.optString(idx) }.filter { it.isNotBlank() }
            YouTubeContentPackage(
                title = obj.getString("title"),
                script = obj.getString("script"),
                description = obj.getString("description"),
                tags = tags.ifEmpty { listOf(topic, "youtube", "hindi") },
                isSampleAi = false
            )
        }.getOrElse { fallback.generateYouTubePackage(topic, settings) }
    }

    override suspend fun generateInstagramPackage(topic: String, settings: UserSettings): InstagramContentPackage {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) return fallback.generateInstagramPackage(topic, settings)
        val prompt = """
            You are Anaya, Instagram Manager for ${settings.userName}.
            Language: ${languageInstruction(settings.voiceLanguage)}.
            Create an engaging Instagram Reel idea, caption, and hashtags for: "$topic".
            Return strict JSON:
            {
              "reelIdea": "hook + visual concept",
              "caption": "engaging caption",
              "hashtags": ["#tag1", "#tag2", "#tag3", "#tag4"]
            }
        """.trimIndent()
        return callGemini(apiKey, prompt, expectJson = true).mapCatching { raw ->
            val obj = JSONObject(raw)
            val hashArr = obj.optJSONArray("hashtags") ?: JSONArray()
            val hashtags = List(hashArr.length()) { idx -> hashArr.optString(idx) }.filter { it.isNotBlank() }
            InstagramContentPackage(
                reelIdea = obj.getString("reelIdea"),
                caption = obj.getString("caption"),
                hashtags = hashtags.ifEmpty { listOf("#Reels", "#CreatorIndia") },
                isSampleAi = false
            )
        }.getOrElse { fallback.generateInstagramPackage(topic, settings) }
    }

    override suspend fun generateResearchBrief(
        topic: String,
        liveWebContext: String,
        settings: UserSettings
    ): String {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) return fallback.generateResearchBrief(topic, liveWebContext, settings)
        val prompt = """
            You are Sana, Research Specialist for ${settings.userName}.
            Language: ${languageInstruction(settings.voiceLanguage)}.
            Synthesize these live web sources into a crisp, verified creator brief for YouTube & Instagram teams on topic "$topic":
            $liveWebContext
        """.trimIndent()
        return callGemini(apiKey, prompt).getOrElse {
            fallback.generateResearchBrief(topic, liveWebContext, settings)
        }
    }

    override suspend fun generateThumbnailConcept(
        topic: String,
        style: String,
        settings: UserSettings
    ): ThumbnailConceptResult {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) return fallback.generateThumbnailConcept(topic, style, settings)
        val prompt = """
            You are Kiara, Thumbnail Designer.
            Topic: "$topic", Style: "$style".
            Return strict JSON:
            {
              "headlineText": "MAX 3 BOLD WORDS",
              "visualConcept": "short layout & contrast note",
              "paletteNotes": "color palette"
            }
        """.trimIndent()
        return callGemini(apiKey, prompt, expectJson = true).mapCatching { raw ->
            val obj = JSONObject(raw)
            ThumbnailConceptResult(
                headlineText = obj.getString("headlineText"),
                visualConcept = obj.getString("visualConcept"),
                paletteNotes = obj.getString("paletteNotes"),
                isSampleAi = false
            )
        }.getOrElse { fallback.generateThumbnailConcept(topic, style, settings) }
    }

    override suspend fun generateMeetingReports(
        settings: UserSettings,
        pendingCount: Int,
        completedCount: Int,
        ytSummary: String,
        igSummary: String
    ): List<MeetingTurn> {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) {
            return fallback.generateMeetingReports(settings, pendingCount, completedCount, ytSummary, igSummary)
        }
        val prompt = """
            Generate a short 8-person executive standup meeting in ${languageInstruction(settings.voiceLanguage)} for owner ${settings.userName}.
            Current stats: $pendingCount pending tasks, $completedCount completed tasks.
            YouTube: $ytSummary
            Instagram: $igSummary
            Each agent must give ONE crisp spoken status update (1-2 sentences each) in character:
            priya, aarohi, meera, kiara, anaya, riya, sana, nisha.
            Return strict JSON array: [{"agentId": "priya", "statement": "..."}]
        """.trimIndent()

        return callGemini(apiKey, prompt, expectJson = true).mapCatching { raw ->
            val arr = JSONArray(raw)
            val mapped = mutableListOf<MeetingTurn>()
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                val agent = PriyaTeamRegistry.byId(item.optString("agentId"))
                val stmt = item.optString("statement")
                if (stmt.isNotBlank()) mapped += MeetingTurn(agent, stmt)
            }
            if (mapped.size >= 4) mapped else fallback.generateMeetingReports(settings, pendingCount, completedCount, ytSummary, igSummary)
        }.getOrElse {
            fallback.generateMeetingReports(settings, pendingCount, completedCount, ytSummary, igSummary)
        }
    }

    override suspend fun evaluateMistakeAndCoach(
        agent: AiAgentProfile,
        complaint: String,
        currentGuidelines: String,
        currentScore: Int,
        settings: UserSettings
    ): CoachingAdjustment {
        val apiKey = resolveGeminiApiKey(settings)
        if (apiKey.isBlank()) {
            return fallback.evaluateMistakeAndCoach(agent, complaint, currentGuidelines, currentScore, settings)
        }
        val prompt = """
            You are ${settings.assistantName}, coaching ${agent.name} (${agent.roleTitle}).
            Owner complaint: "$complaint".
            Existing guidelines: $currentGuidelines
            Return strict JSON:
            {
              "explanation": "1-2 sentences explaining the mistake and confirming persistent configuration update",
              "newGuideline": "short actionable rule to prevent this next time"
            }
        """.trimIndent()
        return callGemini(apiKey, prompt, expectJson = true).mapCatching { raw ->
            val obj = JSONObject(raw)
            CoachingAdjustment(
                explanation = obj.getString("explanation"),
                newGuideline = obj.getString("newGuideline"),
                updatedScore = (currentScore - 4).coerceAtLeast(70)
            )
        }.getOrElse {
            fallback.evaluateMistakeAndCoach(agent, complaint, currentGuidelines, currentScore, settings)
        }
    }
}

/**
 * Deterministic routing & fallback responses when no Gemini API key is entered yet.
 * Never echoes the user's spoken command back and never nags for Firebase.
 */
class PlaceholderAiRepository : AiRepository {
    override fun hasConfiguredKey(settings: UserSettings): Boolean = false

    private fun stylePrefix(mode: PersonalityMode, userName: String): String = when (mode) {
        PersonalityMode.SWEET -> "Ji $userName! "
        PersonalityMode.SPICY -> "Suno $userName, boss mode on! "
        PersonalityMode.SAVAGE -> "Alright $userName, seedha kaam ki baat— "
    }

    fun matchDeterministicAction(
        command: String,
        settings: UserSettings
    ): AgentOrchestrationResult? {
        val lower = command.lowercase(Locale.ROOT)
        val user = settings.userName
        val prefix = stylePrefix(settings.personalityMode, user)

        return when {
            "meeting" in lower || "sabko bulao" in lower || "sabhi team" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = "${prefix}Main sabhi department heads — Aarohi, Meera, Kiara, Anaya, Riya, Sana aur Nisha — ko meeting mein bula rahi hoon!",
                    action = PriyaCommandAction.StartTeamMeeting
                )
            }
            "report" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = "${prefix}Aaj ki complete 9-section organization report ready kar rahi hoon.",
                    action = PriyaCommandAction.GenerateDailyReport
                )
            }
            "youtube kholo" in lower || "open youtube" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Nisha ko bol diya hai — YouTube app open kar rahi hoon.",
                    action = PriyaCommandAction.OpenYouTubeApp
                )
            }
            "instagram kholo" in lower || "open instagram" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Nisha abhi Instagram app launch kar rahi hai.",
                    action = PriyaCommandAction.OpenInstagramApp
                )
            }
            "camera kholo" in lower || "open camera" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Camera open kar rahi hoon, $user.",
                    action = PriyaCommandAction.OpenCameraApp
                )
            }
            "music" in lower || "gaana" in lower || "play" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Nisha media playback command bhej rahi hai.",
                    action = PriyaCommandAction.PlayMusic
                )
            }
            "battery" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Abhi real-time battery status check karke batati hoon.",
                    action = PriyaCommandAction.CheckBattery
                )
            }
            "notification" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Recent notifications check kar rahi hoon.",
                    action = PriyaCommandAction.ReadNotifications
                )
            }
            "reminder" in lower || "alarm" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Alarm aur Reminder setup open kar rahi hoon.",
                    action = PriyaCommandAction.SetReminder(command)
                )
            }
            "recording" in lower || "record" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Audio recording ke liye Phone Control screen par aapki approval dialog open kar rahi hoon.",
                    action = PriyaCommandAction.RequestAudioRecording
                )
            }
            ("editor" in lower || "meera" in lower) &&
                ("achha nahi" in lower || "improve" in lower || "galti" in lower || "mistake" in lower || "kharab" in lower) -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = "${prefix}Samajh gayi. Main Meera ka kaam review karke uske editing guidelines update kar rahi hoon.",
                    action = PriyaCommandAction.CoachAgent(PriyaTeamRegistry.ID_MEERA, command)
                )
            }
            "instagram" in lower && ("message" in lower || "kya hua" in lower || "comment" in lower) -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_ANAYA,
                    replyText = "${prefix}Anaya ke Instagram dashboard se live status check kar rahi hoon.",
                    action = PriyaCommandAction.CheckInstagramSummary
                )
            }
            "youtube" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_AAROHI,
                    replyText = "${prefix}Aarohi YouTube department ka latest status nikal rahi hai.",
                    action = PriyaCommandAction.CheckYouTubeSummary
                )
            }
            else -> null
        }
    }

    override suspend fun routeAndRespond(
        command: String,
        settings: UserSettings,
        agentConfigs: Map<String, AgentConfigEntity>,
        recentHistory: List<ChatMessageEntity>
    ): AgentOrchestrationResult {
        matchDeterministicAction(command, settings)?.let { return it }

        val prefix = stylePrefix(settings.personalityMode, settings.userName)
        val reply = if (settings.voiceLanguage == VoiceLanguage.ENGLISH) {
            "Got it! I've logged this task for the team. Add your Gemini API Key in Settings for full live AI answers."
        } else {
            "${prefix}Samajh gayi, team ke liye kaam note kar liya hai. Live smart replies ke liye Settings mein apni Gemini API Key paste karein."
        }
        return AgentOrchestrationResult(
            respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
            replyText = reply,
            action = PriyaCommandAction.DelegateTask(
                agentId = PriyaTeamRegistry.ID_PRIYA,
                taskTitle = command.take(64)
            ),
            isSampleAi = true
        )
    }

    override suspend fun chatWithAgent(
        agent: AiAgentProfile,
        message: String,
        settings: UserSettings,
        config: AgentConfigEntity?
    ): String {
        val activeGuideline = config?.guidelinesText?.lines()?.firstOrNull().orEmpty()
        val ruleNote = if (activeGuideline.isNotBlank()) " Active rule: $activeGuideline" else ""
        return "${agent.name} (${agent.roleTitle}): Ji ${settings.userName}, main is par kaam shuru karne ke liye ready hoon!$ruleNote Live Gemini chat ke liye Settings mein Gemini API Key daalein."
    }

    override suspend fun generateYouTubePackage(
        topic: String,
        settings: UserSettings
    ): YouTubeContentPackage {
        val cleanTopic = topic.ifBlank { "AI Tools 2026" }
        return YouTubeContentPackage(
            title = "$cleanTopic: Complete Hindi Guide for Creators",
            script = "HOOK (0:00-0:15): Namaste doston! Aaj hum baat karenge $cleanTopic ke baare mein jo aapka workflow 10x fast kar dega.\n" +
                "BODY (0:15-3:00): Step 1 setup, Step 2 real demo, Step 3 pro creator tips.\n" +
                "OUTRO (3:00-3:30): Comment mein batayein aapko next video kis topic par chahiye!",
            description = "Is video mein ${settings.userName} ke liye $cleanTopic par step-by-step Hindi breakdown share kiya gaya hai.",
            tags = listOf(cleanTopic.lowercase(), "hindi tech", "creator workflow", "priya ai"),
            isSampleAi = true
        )
    }

    override suspend fun generateInstagramPackage(
        topic: String,
        settings: UserSettings
    ): InstagramContentPackage {
        val cleanTopic = topic.ifBlank { "Creator Productivity" }
        return InstagramContentPackage(
            reelIdea = "30-sec fast-cut POV Reel: \"$cleanTopic ka real behind-the-scenes\"",
            caption = "$cleanTopic ko next level par le jaane ka smart tarika! Save & share karein.",
            hashtags = listOf("#HindiCreator", "#TechReelsIndia", "#Workflow", "#CreatorTips"),
            isSampleAi = true
        )
    }

    override suspend fun generateResearchBrief(
        topic: String,
        liveWebContext: String,
        settings: UserSettings
    ): String {
        val webPart = if (liveWebContext.isNotBlank()) {
            "Live Web Findings:\n$liveWebContext\n\n"
        } else {
            "Live Web Findings: Koi direct web summary nahi mili (network check karein).\n\n"
        }
        return webPart + "Topic: $topic — Aarohi (YouTube) aur Anaya (Instagram) ke liye 3 actionable angles ready hain. (Deep Gemini synthesis ke liye Settings mein Gemini API Key add karein.)"
    }

    override suspend fun generateThumbnailConcept(
        topic: String,
        style: String,
        settings: UserSettings
    ): ThumbnailConceptResult {
        val headline = topic.split(" ").take(3).joinToString(" ").uppercase().ifBlank { "NEXT LEVEL" }
        return ThumbnailConceptResult(
            headlineText = headline,
            visualConcept = "High-contrast subject close-up, $style rim lighting, bold 3-word foreground typography.",
            paletteNotes = "Electric Violet + Neon Cyan + Pure White text outline",
            isSampleAi = true
        )
    }

    override suspend fun generateMeetingReports(
        settings: UserSettings,
        pendingCount: Int,
        completedCount: Int,
        ytSummary: String,
        igSummary: String
    ): List<MeetingTurn> {
        return listOf(
            MeetingTurn(
                PriyaTeamRegistry.priya,
                "Namaste ${settings.userName}! Main sabhi departments ko meeting mein bula rahi hoon. Abhi $pendingCount pending aur $completedCount completed tasks tracked hain."
            ),
            MeetingTurn(PriyaTeamRegistry.aarohi, "Priya, main Aarohi hoon YouTube department se. Report ready hai: $ytSummary"),
            MeetingTurn(PriyaTeamRegistry.meera, "Main Meera hoon Video Editor. Media3 Transformer trim aur MP4 export station ready hai."),
            MeetingTurn(PriyaTeamRegistry.kiara, "Main Kiara hoon Thumbnail Designer. 16:9 PNG thumbnails aur bold typography templates ready hain."),
            MeetingTurn(PriyaTeamRegistry.anaya, "Main Anaya hoon Instagram Manager. Update ready hai: $igSummary"),
            MeetingTurn(PriyaTeamRegistry.riya, "Main Riya hoon Reels Specialist. 9:16 vertical Shorts aur Reels export pipeline ready hai."),
            MeetingTurn(PriyaTeamRegistry.sana, "Main Sana hoon Research Analyst. Live Wikipedia aur web research desk ready hai."),
            MeetingTurn(PriyaTeamRegistry.nisha, "Main Nisha hoon Phone Assistant. Apps, alarms, battery telemetry aur permissions ready hain.")
        )
    }

    override suspend fun evaluateMistakeAndCoach(
        agent: AiAgentProfile,
        complaint: String,
        currentGuidelines: String,
        currentScore: Int,
        settings: UserSettings
    ): CoachingAdjustment {
        val newRule = when (agent.id) {
            PriyaTeamRegistry.ID_MEERA -> "Pacing tighten karein, dead pauses trim karein, aur export se pehle audio sync verify karein."
            PriyaTeamRegistry.ID_KIARA -> "Text contrast aur readability check karein; maximum 3 bold words rakhein."
            else -> "Shivam ke feedback par dhyaan dein: $complaint"
        }
        return CoachingAdjustment(
            explanation = "${agent.name} ke pichhle output mein user feedback ke hisaab se sudhar note kiya gaya hai. Persistent agent guidelines update ho gayi hain.",
            newGuideline = newRule,
            updatedScore = (currentScore - 4).coerceAtLeast(70)
        )
    }
}

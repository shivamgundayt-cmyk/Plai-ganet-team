package com.example.data

import com.example.model.AgentConfigEntity
import com.example.model.AiAgentProfile
import com.example.model.ChatMessageEntity
import com.example.model.PersonalityMode
import com.example.model.PriyaTeamRegistry
import com.example.model.UserSettings
import com.example.model.VoiceLanguage
import java.util.Locale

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
}

data class AgentOrchestrationResult(
    val respondingAgentId: String,
    val replyText: String,
    val action: PriyaCommandAction,
    val isSampleAi: Boolean = true
)

data class YouTubeContentPackage(
    val title: String,
    val script: String,
    val description: String,
    val tags: List<String>,
    val isSampleAi: Boolean = true
)

data class InstagramContentPackage(
    val reelIdea: String,
    val caption: String,
    val hashtags: List<String>,
    val isSampleAi: Boolean = true
)

data class ThumbnailConceptResult(
    val headlineText: String,
    val visualConcept: String,
    val paletteNotes: String,
    val isSampleAi: Boolean = true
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

interface AiRepository {
    val isLiveGeminiConnected: Boolean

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

    suspend fun generateThumbnailConcept(topic: String, style: String): ThumbnailConceptResult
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
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Routes deterministic Hindi/Hinglish phone & team commands immediately while clearly labeling
 * generative text/creative responses as Sample AI requiring Firebase AI Logic.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveGeminiConnected: Boolean = false

    private fun stylePrefix(mode: PersonalityMode, userName: String): String = when (mode) {
        PersonalityMode.SWEET -> "Ji $userName! "
        PersonalityMode.SPICY -> "Suno $userName, boss mode on! "
        PersonalityMode.SAVAGE -> "Alright $userName, drama kam aur kaam zyada— "
    }

    override suspend fun routeAndRespond(
        command: String,
        settings: UserSettings,
        agentConfigs: Map<String, AgentConfigEntity>,
        recentHistory: List<ChatMessageEntity>
    ): AgentOrchestrationResult {
        val lower = command.lowercase(Locale.ROOT)
        val user = settings.userName
        val prefix = stylePrefix(settings.personalityMode, user)

        return when {
            "meeting" in lower || "sabko bulao" in lower || "sabhi team" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = "${prefix}Main sabhi department heads — Aarohi, Meera, Kiara, Anaya, Riya, Sana aur Nisha — ko meeting mein bula rahi hoon!",
                    action = PriyaCommandAction.StartTeamMeeting,
                    isSampleAi = false
                )
            }

            "report" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = "${prefix}Aaj ki complete 9-section organization report ready kar rahi hoon.",
                    action = PriyaCommandAction.GenerateDailyReport,
                    isSampleAi = false
                )
            }

            "youtube kholo" in lower || "open youtube" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Nisha ko bol diya hai — YouTube app open kar rahi hoon.",
                    action = PriyaCommandAction.OpenYouTubeApp,
                    isSampleAi = false
                )
            }

            "instagram kholo" in lower || "open instagram" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Nisha abhi Instagram app launch kar rahi hai.",
                    action = PriyaCommandAction.OpenInstagramApp,
                    isSampleAi = false
                )
            }

            "camera kholo" in lower || "open camera" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Camera open kar rahi hoon, $user.",
                    action = PriyaCommandAction.OpenCameraApp,
                    isSampleAi = false
                )
            }

            "music" in lower || "gaana" in lower || "play" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Nisha media playback command bhej rahi hai.",
                    action = PriyaCommandAction.PlayMusic,
                    isSampleAi = false
                )
            }

            "battery" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Abhi real-time battery status check karke batati hoon.",
                    action = PriyaCommandAction.CheckBattery,
                    isSampleAi = false
                )
            }

            "notification" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Recent notifications check kar rahi hoon.",
                    action = PriyaCommandAction.ReadNotifications,
                    isSampleAi = false
                )
            }

            "reminder" in lower || "alarm" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Alarm/Reminder setup intent open kar rahi hoon.",
                    action = PriyaCommandAction.SetReminder(command),
                    isSampleAi = false
                )
            }

            "recording" in lower || "record" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_NISHA,
                    replyText = "${prefix}Audio recording sensitive action hai — Phone Control screen par aapki approval ke baad start hogi.",
                    action = PriyaCommandAction.RequestAudioRecording,
                    isSampleAi = false
                )
            }

            ("editor" in lower || "meera" in lower) &&
                ("achha nahi" in lower || "improve" in lower || "galti" in lower || "mistake" in lower || "kharab" in lower) -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = "${prefix}Samajh gayi. Main Meera ka kaam review karke uske editing guidelines update kar rahi hoon.",
                    action = PriyaCommandAction.CoachAgent(PriyaTeamRegistry.ID_MEERA, command),
                    isSampleAi = false
                )
            }

            "instagram" in lower && ("message" in lower || "kya hua" in lower || "comment" in lower) -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_ANAYA,
                    replyText = "${prefix}Anaya ke Instagram dashboard se live status check kar rahi hoon.",
                    action = PriyaCommandAction.CheckInstagramSummary,
                    isSampleAi = false
                )
            }

            "youtube" in lower -> {
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_AAROHI,
                    replyText = "${prefix}Aarohi YouTube department ka latest status nikal rahi hai.",
                    action = PriyaCommandAction.CheckYouTubeSummary,
                    isSampleAi = false
                )
            }

            else -> {
                val langNote = if (settings.voiceLanguage == VoiceLanguage.ENGLISH) {
                    "[Sample AI — Enable Firebase for live Gemini] Command received: \"$command\". I can coordinate Aarohi (YouTube), Meera (Video Editor), Kiara (Thumbnails), Anaya (Instagram), Riya (Reels), Sana (Research), or Nisha (Phone Control) for this."
                } else {
                    "[Sample AI — Enable Firebase for live Gemini] $prefix Aapka command \"$command\" samajh liya. Main team ke saath task assign karne ke liye ready hoon—live Gemini reasoning ke liye Firebase AI Logic enable karein."
                }
                AgentOrchestrationResult(
                    respondingAgentId = PriyaTeamRegistry.ID_PRIYA,
                    replyText = langNote,
                    action = PriyaCommandAction.DelegateTask(
                        agentId = PriyaTeamRegistry.ID_PRIYA,
                        taskTitle = command.take(64)
                    ),
                    isSampleAi = true
                )
            }
        }
    }

    override suspend fun chatWithAgent(
        agent: AiAgentProfile,
        message: String,
        settings: UserSettings,
        config: AgentConfigEntity?
    ): String {
        val activeGuideline = config?.guidelinesText?.lines()?.firstOrNull().orEmpty()
        return "[Sample AI — Enable Firebase for live Gemini]\n" +
            "${agent.name} (${agent.roleTitle}): Ji ${settings.userName}, \"$message\" par kaam note kar liya hai. " +
            if (activeGuideline.isNotBlank()) "Active guideline: \"$activeGuideline\"." else ""
    }

    override suspend fun generateYouTubePackage(
        topic: String,
        settings: UserSettings
    ): YouTubeContentPackage {
        val cleanTopic = topic.ifBlank { "AI Tools 2026" }
        return YouTubeContentPackage(
            title = "[Sample AI] $cleanTopic: Complete Hindi Guide for Creators",
            script = "[Sample AI — Enable Firebase for live Gemini]\n\n" +
                "HOOK (0:00-0:15): Namaste doston! Aaj hum baat karenge $cleanTopic ke baare mein jo aapka workflow 10x fast kar dega.\n" +
                "BODY (0:15-3:00): Step 1 setup, Step 2 real demo, Step 3 pro creator tips.\n" +
                "OUTRO (3:00-3:30): Comment mein batayein aapko next video kis topic par chahiye!",
            description = "[Sample AI] Is video mein ${settings.userName} ke liye $cleanTopic par step-by-step Hindi breakdown share kiya gaya hai.",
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
            reelIdea = "[Sample AI] 30-sec fast-cut POV Reel: \"$cleanTopic ka real behind-the-scenes\"",
            caption = "[Sample AI — Enable Firebase for live Gemini] $cleanTopic ko next level par le jaane ka smart tarika! Save & share karein.",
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
        return webPart + "[Sample AI Summary — Enable Firebase for deep Gemini synthesis]\n" +
            "Topic: $topic — Aarohi (YouTube) aur Anaya (Instagram) ke liye 3 actionable angles ready hain."
    }

    override suspend fun generateThumbnailConcept(topic: String, style: String): ThumbnailConceptResult {
        val headline = topic.split(" ").take(3).joinToString(" ").uppercase().ifBlank { "NEXT LEVEL" }
        return ThumbnailConceptResult(
            headlineText = headline,
            visualConcept = "[Sample AI — Enable Firebase for Nano Banana image generation] High-contrast subject close-up, $style rim lighting, bold 3-word foreground typography.",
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
            MeetingTurn(PriyaTeamRegistry.aarohi, "Ma'am, YouTube department ki report ready hai: $ytSummary"),
            MeetingTurn(PriyaTeamRegistry.meera, "Video editing station active hai — Media3 Transformer trim aur MP4 export ready hai."),
            MeetingTurn(PriyaTeamRegistry.kiara, "Thumbnail designs aur 16:9 branding templates ready hain."),
            MeetingTurn(PriyaTeamRegistry.anaya, "Instagram status ready hai: $igSummary"),
            MeetingTurn(PriyaTeamRegistry.riya, "Shorts aur 9:16 Reels pipeline ready hai — clips pick karte hi export ho jayengi."),
            MeetingTurn(PriyaTeamRegistry.sana, "Research desk live Wikipedia/DuckDuckGo web sources ke saath ready hai."),
            MeetingTurn(PriyaTeamRegistry.nisha, "Phone Assistant active hai — apps, alarms, battery telemetry aur permissions ke according actions ready hain.")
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
            PriyaTeamRegistry.ID_MEERA -> "Pacing tighten karein, dead pauses trim karein, aur export se pehle audio sync verify karein (Feedback: $complaint)."
            PriyaTeamRegistry.ID_KIARA -> "Text contrast aur readability check karein; maximum 3 bold words rakhein (Feedback: $complaint)."
            else -> "Shivam ke feedback par dhyaan dein: $complaint"
        }
        return CoachingAdjustment(
            explanation = "${agent.name} ke pichhle output mein user feedback ke hisaab se quality gap mila: \"$complaint\". Persistent agent configuration update kar di gayi hai (note: ye configuration rule update hai, model retraining nahi).",
            newGuideline = newRule,
            updatedScore = (currentScore - 4).coerceAtLeast(70)
        )
    }
}

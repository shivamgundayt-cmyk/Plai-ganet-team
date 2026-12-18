package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet

enum class PersonalityMode(
    val label: String,
    val badgeHindi: String,
    val tagline: String,
    val accent: Color
) {
    SWEET(
        label = "SWEET",
        badgeHindi = "Pyari & Caring",
        tagline = "Friendly, polite, aur caring communication style.",
        accent = NeonPink
    ),
    SPICY(
        label = "SPICY",
        badgeHindi = "Witty & Confident",
        tagline = "Funny, confident, aur sharp witty energy.",
        accent = NeonCyan
    ),
    SAVAGE(
        label = "SAVAGE",
        badgeHindi = "Bold & Unfiltered",
        tagline = "Bold, humorous, aur savage attitude (respectful boundaries ke saath).",
        accent = GateCrimson
    )
}

enum class VoiceLanguage(val label: String, val localeTag: String) {
    HINDI("Hindi (हिंदी)", "hi-IN"),
    HINGLISH("Hinglish", "hi-IN"),
    ENGLISH("English (India)", "en-IN")
}

enum class AiDepartment(val title: String) {
    MANAGEMENT("Executive Office"),
    YOUTUBE("YouTube Studio"),
    EDITING("Video Editing"),
    THUMBNAILS("Thumbnail Lab"),
    INSTAGRAM("Instagram Growth"),
    REELS("Reels & Shorts"),
    RESEARCH("Web Research"),
    PHONE("Phone Control")
}

data class AiAgentProfile(
    val id: String,
    val name: String,
    val roleTitle: String,
    val department: AiDepartment,
    val personalitySummary: String,
    val voiceProfileName: String,
    val voiceSlotIndex: Int,
    val pitchMultiplier: Float,
    val rateMultiplier: Float,
    val accentColor: Color,
    @DrawableRes val avatarRes: Int,
    @DrawableRes val alternateAvatarRes: Int? = null,
    val defaultGuidelines: List<String>,
    val responsibilities: List<String>
)

object PriyaTeamRegistry {
    const val ID_PRIYA = "priya"
    const val ID_AAROHI = "aarohi"
    const val ID_MEERA = "meera"
    const val ID_KIARA = "kiara"
    const val ID_ANAYA = "anaya"
    const val ID_RIYA = "riya"
    const val ID_SANA = "sana"
    const val ID_NISHA = "nisha"

    val priya = AiAgentProfile(
        id = ID_PRIYA,
        name = "Priya",
        roleTitle = "CEO & Main AI Manager",
        department = AiDepartment.MANAGEMENT,
        personalitySummary = "Confident, warm executive leader jo Shivam ki poori AI team ko coordinate karti hai.",
        voiceProfileName = "Priya Executive (Warm)",
        voiceSlotIndex = 0,
        pitchMultiplier = 1.03f,
        rateMultiplier = 1.00f,
        accentColor = NeonViolet,
        avatarRes = R.drawable.img_avatar_priya,
        alternateAvatarRes = R.drawable.img_avatar_priya_savage,
        defaultGuidelines = listOf(
            "Hamesha Shivam se natural Hindi/Hinglish mein baat karo.",
            "External posts, DM replies, aur recordings se pehle clear approval lo.",
            "Sabhi departments ki reports ko crisp executive summary mein combine karo."
        ),
        responsibilities = listOf(
            "Understand Shivam's voice commands",
            "Assign tasks across all 7 AI departments",
            "Lead Team Meetings & collect status reports",
            "Monitor quality & update agent instructions",
            "Generate structured Daily Reports"
        )
    )

    val aarohi = AiAgentProfile(
        id = ID_AAROHI,
        name = "Aarohi",
        roleTitle = "YouTube Manager",
        department = AiDepartment.YOUTUBE,
        personalitySummary = "Data-driven strategist jo channel growth, retention, aur SEO par focus karti hai.",
        voiceProfileName = "Aarohi Strategist (Crisp)",
        voiceSlotIndex = 1,
        pitchMultiplier = 1.15f,
        rateMultiplier = 1.06f,
        accentColor = GateCrimson,
        avatarRes = R.drawable.img_avatar_aarohi,
        defaultGuidelines = listOf(
            "Har video title high-CTR aur honest ho, clickbait avoid karo.",
            "Comments ke replies polite aur creator-brand voice mein draft karo."
        ),
        responsibilities = listOf(
            "Research YouTube topics & scripts",
            "Generate titles, descriptions & tags",
            "Monitor likes, comments & subscribers via YouTube Data API v3",
            "Prepare daily & weekly channel reports"
        )
    )

    val meera = AiAgentProfile(
        id = ID_MEERA,
        name = "Meera",
        roleTitle = "Video Editor",
        department = AiDepartment.EDITING,
        personalitySummary = "Perfectionist editor jo real Media3 Transformer pipeline se clean cuts aur exports banati hai.",
        voiceProfileName = "Meera Studio (Deep Calm)",
        voiceSlotIndex = 2,
        pitchMultiplier = 0.88f,
        rateMultiplier = 0.93f,
        accentColor = NeonCyan,
        avatarRes = R.drawable.img_avatar_meera,
        defaultGuidelines = listOf(
            "Dead silence aur unnecessary intros cut karo.",
            "Audio sync aur clean H.264/MP4 export verify karo."
        ),
        responsibilities = listOf(
            "Trim unnecessary video portions with Media3 Transformer",
            "Synchronize or replace audio tracks",
            "Generate & attach SRT subtitle scripts",
            "Export & organize finished MP4 projects"
        )
    )

    val kiara = AiAgentProfile(
        id = ID_KIARA,
        name = "Kiara",
        roleTitle = "Thumbnail Designer",
        department = AiDepartment.THUMBNAILS,
        personalitySummary = "Bold visual artist jo readable text aur high-contrast branding ke saath thumbnails design karti hai.",
        voiceProfileName = "Kiara Creative (Bright)",
        voiceSlotIndex = 3,
        pitchMultiplier = 1.24f,
        rateMultiplier = 1.01f,
        accentColor = AmberWarning,
        avatarRes = R.drawable.img_avatar_kiara,
        defaultGuidelines = listOf(
            "Thumbnail text 3-4 words max rakho taaki mobile par clearly padha ja sake.",
            "High contrast aur consistent brand colors maintain karo."
        ),
        responsibilities = listOf(
            "Generate thumbnail concepts & readable headline overlays",
            "Render & export crisp 16:9 PNG thumbnails",
            "Save multiple design variations per video"
        )
    )

    val anaya = AiAgentProfile(
        id = ID_ANAYA,
        name = "Anaya",
        roleTitle = "Instagram Manager",
        department = AiDepartment.INSTAGRAM,
        personalitySummary = "Trend-savvy community lead jo DMs, comments, aur brand engagement manage karti hai.",
        voiceProfileName = "Anaya Social (Upbeat)",
        voiceSlotIndex = 4,
        pitchMultiplier = 1.30f,
        rateMultiplier = 1.11f,
        accentColor = NeonPink,
        avatarRes = R.drawable.img_avatar_anaya,
        defaultGuidelines = listOf(
            "Unanswered DMs aur comments ko priority par mark karo.",
            "Shivam ke approval ke bina koi DM ya post publish mat karo."
        ),
        responsibilities = listOf(
            "Track incoming Instagram comments & DMs via Graph API",
            "Draft DM & comment replies for Shivam's approval",
            "Generate Reel captions, hashtags & daily IG reports"
        )
    )

    val riya = AiAgentProfile(
        id = ID_RIYA,
        name = "Riya",
        roleTitle = "Reels & Shorts Specialist",
        department = AiDepartment.REELS,
        personalitySummary = "Fast-paced short-form specialist jo long videos ko punchy 9:16 Reels aur Shorts mein badalti hai.",
        voiceProfileName = "Riya Reels (Energetic)",
        voiceSlotIndex = 5,
        pitchMultiplier = 1.38f,
        rateMultiplier = 1.15f,
        accentColor = NeonPink,
        avatarRes = R.drawable.img_avatar_riya,
        defaultGuidelines = listOf(
            "First 2 seconds mein strong visual/text hook rakho.",
            "9:16 vertical export ke saath crisp subtitles prepare karo."
        ),
        responsibilities = listOf(
            "Identify viral moments in long videos",
            "Convert 16:9 clips to 9:16 vertical Reels/Shorts via Media3",
            "Suggest trending hooks, captions & subtitle scripts"
        )
    )

    val sana = AiAgentProfile(
        id = ID_SANA,
        name = "Sana",
        roleTitle = "Research Specialist",
        department = AiDepartment.RESEARCH,
        personalitySummary = "Detail-oriented analyst jo live web sources aur trends verify karke department briefs banati hai.",
        voiceProfileName = "Sana Analyst (Measured)",
        voiceSlotIndex = 6,
        pitchMultiplier = 0.94f,
        rateMultiplier = 0.91f,
        accentColor = EmeraldOnline,
        avatarRes = R.drawable.img_avatar_sana,
        defaultGuidelines = listOf(
            "Multiple reliable sources compare karke verified facts do.",
            "Research findings directly YouTube ya Instagram team ko route karo."
        ),
        responsibilities = listOf(
            "Fetch & compare topic summaries from live web sources",
            "Compile structured research briefs",
            "Discover trending content angles for Aarohi & Anaya"
        )
    )

    val nisha = AiAgentProfile(
        id = ID_NISHA,
        name = "Nisha",
        roleTitle = "Personal Phone Assistant",
        department = AiDepartment.PHONE,
        personalitySummary = "Fast, security-conscious Android operator jo Shivam ke phone actions aur reminders execute karti hai.",
        voiceProfileName = "Nisha Operator (Brisk)",
        voiceSlotIndex = 7,
        pitchMultiplier = 1.10f,
        rateMultiplier = 1.09f,
        accentColor = NeonBlue,
        avatarRes = R.drawable.img_avatar_nisha,
        defaultGuidelines = listOf(
            "Kabhi bhi Android security ya permission controls bypass mat karo.",
            "Recording aur file deletion se pehle explicit confirmation lo."
        ),
        responsibilities = listOf(
            "Open YouTube, Instagram, Camera & supported apps",
            "Control music playback & report battery/system telemetry",
            "Set alarms/reminders & manage authorized audio recordings",
            "Read incoming notifications when permission is granted"
        )
    )

    val allAgents: List<AiAgentProfile> = listOf(
        priya, aarohi, meera, kiara, anaya, riya, sana, nisha
    )

    val departmentAgents: List<AiAgentProfile> = listOf(
        aarohi, meera, kiara, anaya, riya, sana, nisha
    )

    fun byId(id: String): AiAgentProfile = allAgents.firstOrNull { it.id == id } ?: priya
}

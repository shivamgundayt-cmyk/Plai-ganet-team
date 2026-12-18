package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    AWAITING_APPROVAL("Needs Approval"),
    COMPLETED("Completed"),
    REJECTED("Rejected")
}

enum class TaskPriority { HIGH, MEDIUM, LOW }

enum class PriyaSection(val label: String) {
    HOME("Home"),
    AI_TEAM("AI Team"),
    TASKS("Task Manager"),
    YOUTUBE("YouTube"),
    INSTAGRAM("Instagram"),
    PHONE("Phone Control"),
    MEETINGS("Meetings"),
    REPORTS("Reports"),
    SETTINGS("Settings")
}

enum class AvatarState {
    STANDBY,
    LISTENING,
    THINKING,
    SPEAKING
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val agentId: String,
    val department: String,
    val status: String = TaskStatus.PENDING.name,
    val priority: String = TaskPriority.MEDIUM.name,
    val approvalPayload: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "agent_configs")
data class AgentConfigEntity(
    @PrimaryKey val agentId: String,
    val guidelinesText: String,
    val feedbackHistory: String,
    val qualityScore: Int = 90,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelId: String, // "priya_main", "meeting_room", or agentId
    val senderId: String,  // "shivam" or agentId
    val senderName: String,
    val message: String,
    val isSampleAi: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_reports")
data class DailyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateLabel: String,
    val youtubeProgress: String,
    val editingProgress: String,
    val thumbnailProgress: String,
    val instagramProgress: String,
    val reelsProgress: String,
    val pendingTasksSummary: String,
    val completedTasksSummary: String,
    val errorsAndProblems: String,
    val recommendations: String,
    val triggerSource: String, // "VOICE" or "MANUAL"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "access_keys")
data class AccessKeyRecordEntity(
    @PrimaryKey val keyCode: String,
    val planName: String,
    val ownerName: String = "Shivam",
    val active: Boolean = true,
    val expiresAtMillis: Long,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_drafts")
data class SocialDraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platform: String, // "YOUTUBE" or "INSTAGRAM"
    val draftType: String, // "COMMENT_REPLY", "DM_REPLY", "POST_CAPTION", "VIDEO_SCRIPT"
    val targetAuthor: String,
    val originalText: String,
    val proposedReply: String,
    val targetExternalId: String? = null,
    val status: String = TaskStatus.AWAITING_APPROVAL.name,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "media_projects")
data class MediaProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val projectType: String, // "VIDEO_EDIT", "SHORT_REEL", "THUMBNAIL"
    val agentId: String,
    val filePath: String,
    val subtitlePath: String? = null,
    val details: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserSettings(
    val userName: String = "Shivam",
    val assistantName: String = "Priya",
    val personalityMode: PersonalityMode = PersonalityMode.SWEET,
    val voiceLanguage: VoiceLanguage = VoiceLanguage.HINGLISH,
    val voicePitch: Float = 1.05f,
    val speechRate: Float = 1.0f,
    val selectedVoiceName: String = "",
    val continuousVoiceMode: Boolean = false,
    val hapticPulses: Boolean = true,
    val saveAccessKey: Boolean = false,
    val savedAccessKey: String = "",
    val purchaseWebsiteUrl: String = "https://priya-ai.shivam-studio.example/plans",
    val keyValidationEndpointUrl: String = "",
    val youtubeAccessToken: String = "",
    val youtubeChannelId: String = "",
    val instagramAccessToken: String = "",
    val instagramAccountId: String = "",
    val geminiApiKey: String = ""
)

data class AccessValidationResult(
    val isValid: Boolean,
    val statusTitle: String,
    val message: String,
    val planName: String? = null,
    val expiresAtMillis: Long? = null
)

data class DeviceTelemetry(
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val isOnline: Boolean = false,
    val networkLabel: String = "Checking...",
    val isMusicActive: Boolean = false
)

data class CapturedNotification(
    val id: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long
)

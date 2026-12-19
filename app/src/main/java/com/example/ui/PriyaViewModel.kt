package com.example.ui

import android.app.Application
import android.net.Uri
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccessKeyRepository
import com.example.data.AiRepository
import com.example.data.HybridGeminiAiRepository
import com.example.data.InstagramCommentItem
import com.example.data.InstagramContentPackage
import com.example.data.InstagramMediaItem
import com.example.data.InstagramProfileStats
import com.example.data.PriyaCommandAction
import com.example.data.PriyaDatabase
import com.example.data.SettingsRepository
import com.example.data.SocialAndWebRepository
import com.example.data.WebResearchSummary
import com.example.data.resolveGeminiApiKey
import com.example.data.YouTubeChannelStats
import com.example.data.YouTubeCommentItem
import com.example.data.YouTubeContentPackage
import com.example.media.ThumbnailStudioEngine
import com.example.media.VideoExportState
import com.example.media.VideoStudioEngine
import com.example.model.AccessKeyRecordEntity
import com.example.model.AccessValidationResult
import com.example.model.AgentConfigEntity
import com.example.model.AiAgentProfile
import com.example.model.AvatarState
import com.example.model.CapturedNotification
import com.example.model.ChatMessageEntity
import com.example.model.DailyReportEntity
import com.example.model.DeviceTelemetry
import com.example.model.MediaProjectEntity
import com.example.model.PersonalityMode
import com.example.model.PriyaSection
import com.example.model.PriyaTeamRegistry
import com.example.model.SocialDraftEntity
import com.example.model.TaskEntity
import com.example.model.TaskPriority
import com.example.model.TaskStatus
import com.example.model.UserSettings
import com.example.phone.PhoneControlEngine
import com.example.phone.PriyaNotificationListenerService
import com.example.voice.VoiceEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PriyaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PriyaDatabase.getInstance(application)
    private val dao = db.priyaDao()
    private val settingsRepo = SettingsRepository(application)
    private val accessKeyRepo = AccessKeyRepository(dao)
    private val aiRepo: AiRepository = HybridGeminiAiRepository()
    private val socialWebRepo = SocialAndWebRepository()
    private val voiceEngine = VoiceEngine(application)
    private val videoStudioEngine = VideoStudioEngine(application)
    private val thumbnailEngine = ThumbnailStudioEngine(application)
    private val phoneEngine = PhoneControlEngine(application)

    val settings: StateFlow<UserSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    val isLiveGeminiConnected: StateFlow<Boolean> = settings
        .map { resolveGeminiApiKey(it).isNotBlank() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Navigation & Login Gate
    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _activeSection = MutableStateFlow(PriyaSection.HOME)
    val activeSection: StateFlow<PriyaSection> = _activeSection.asStateFlow()

    private val _loginFeedback = MutableStateFlow<AccessValidationResult?>(null)
    val loginFeedback: StateFlow<AccessValidationResult?> = _loginFeedback.asStateFlow()

    private val _isValidatingKey = MutableStateFlow(false)
    val isValidatingKey: StateFlow<Boolean> = _isValidatingKey.asStateFlow()

    val issuedKeys: StateFlow<List<AccessKeyRecordEntity>> = accessKeyRepo.observeAccessKeys()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Voice & Avatar States
    private val _isThinking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = voiceEngine.isSpeaking
    val isListening: StateFlow<Boolean> = voiceEngine.isListening
    val rmsLevel: StateFlow<Float> = voiceEngine.rmsLevel
    val partialTranscript: StateFlow<String> = voiceEngine.partialTranscript
    val availableVoices: StateFlow<List<String>> = voiceEngine.availableVoices

    val avatarState: StateFlow<AvatarState> = combine(
        voiceEngine.isListening,
        _isThinking,
        voiceEngine.isSpeaking
    ) { listening, thinking, speaking ->
        when {
            listening -> AvatarState.LISTENING
            thinking -> AvatarState.THINKING
            speaking -> AvatarState.SPEAKING
            else -> AvatarState.STANDBY
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AvatarState.STANDBY)

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // Persistence Flows
    val tasks: StateFlow<List<TaskEntity>> = dao.observeTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val agentConfigs: StateFlow<Map<String, AgentConfigEntity>> = dao.observeAgentConfigs()
        .map { list -> list.associateBy { it.agentId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val mainMessages: StateFlow<List<ChatMessageEntity>> = dao.observeMessages("priya_main")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val meetingMessages: StateFlow<List<ChatMessageEntity>> = dao.observeMessages("meeting_room")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedAgentId = MutableStateFlow(PriyaTeamRegistry.ID_AAROHI)
    val selectedAgentId: StateFlow<String> = _selectedAgentId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val selectedAgentMessages: StateFlow<List<ChatMessageEntity>> = _selectedAgentId
        .flatMapLatest { id -> dao.observeMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyReports: StateFlow<List<DailyReportEntity>> = dao.observeDailyReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val socialDrafts: StateFlow<List<SocialDraftEntity>> = dao.observeSocialDrafts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mediaProjects: StateFlow<List<MediaProjectEntity>> = dao.observeMediaProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Social API States
    private val _ytLoading = MutableStateFlow(false)
    val ytLoading: StateFlow<Boolean> = _ytLoading.asStateFlow()
    private val _ytStats = MutableStateFlow<YouTubeChannelStats?>(null)
    val ytStats: StateFlow<YouTubeChannelStats?> = _ytStats.asStateFlow()
    private val _ytComments = MutableStateFlow<List<YouTubeCommentItem>>(emptyList())
    val ytComments: StateFlow<List<YouTubeCommentItem>> = _ytComments.asStateFlow()
    private val _ytError = MutableStateFlow<String?>(null)
    val ytError: StateFlow<String?> = _ytError.asStateFlow()
    private val _ytGeneratedPackage = MutableStateFlow<YouTubeContentPackage?>(null)
    val ytGeneratedPackage: StateFlow<YouTubeContentPackage?> = _ytGeneratedPackage.asStateFlow()

    private val _igLoading = MutableStateFlow(false)
    val igLoading: StateFlow<Boolean> = _igLoading.asStateFlow()
    private val _igProfile = MutableStateFlow<InstagramProfileStats?>(null)
    val igProfile: StateFlow<InstagramProfileStats?> = _igProfile.asStateFlow()
    private val _igMedia = MutableStateFlow<List<InstagramMediaItem>>(emptyList())
    val igMedia: StateFlow<List<InstagramMediaItem>> = _igMedia.asStateFlow()
    private val _igComments = MutableStateFlow<List<InstagramCommentItem>>(emptyList())
    val igComments: StateFlow<List<InstagramCommentItem>> = _igComments.asStateFlow()
    private val _igError = MutableStateFlow<String?>(null)
    val igError: StateFlow<String?> = _igError.asStateFlow()
    private val _igGeneratedPackage = MutableStateFlow<InstagramContentPackage?>(null)
    val igGeneratedPackage: StateFlow<InstagramContentPackage?> = _igGeneratedPackage.asStateFlow()

    // Sana Web Research
    private val _researchLoading = MutableStateFlow(false)
    val researchLoading: StateFlow<Boolean> = _researchLoading.asStateFlow()
    private val _researchResults = MutableStateFlow<List<WebResearchSummary>>(emptyList())
    val researchResults: StateFlow<List<WebResearchSummary>> = _researchResults.asStateFlow()
    private val _researchBrief = MutableStateFlow<String?>(null)
    val researchBrief: StateFlow<String?> = _researchBrief.asStateFlow()

    // Video & Thumbnail Studio
    val videoExportState: StateFlow<VideoExportState> = videoStudioEngine.exportState
    private val _pickedVideoUri = MutableStateFlow<Uri?>(null)
    val pickedVideoUri: StateFlow<Uri?> = _pickedVideoUri.asStateFlow()
    private val _pickedVideoDurationMs = MutableStateFlow(0L)
    val pickedVideoDurationMs: StateFlow<Long> = _pickedVideoDurationMs.asStateFlow()
    private val _lastThumbnailPath = MutableStateFlow<String?>(null)
    val lastThumbnailPath: StateFlow<String?> = _lastThumbnailPath.asStateFlow()

    // Voice se bani thumbnail ka preview (save/discard se pehle) aur "ban rahi hai" status
    private val _pendingThumbnailPath = MutableStateFlow<String?>(null)
    val pendingThumbnailPath: StateFlow<String?> = _pendingThumbnailPath.asStateFlow()
    private val _thumbnailBusy = MutableStateFlow(false)
    val thumbnailBusy: StateFlow<Boolean> = _thumbnailBusy.asStateFlow()

    // Phone Control
    private val _telemetry = MutableStateFlow(phoneEngine.readDeviceTelemetry())
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()
    val capturedNotifications: StateFlow<List<CapturedNotification>> =
        PriyaNotificationListenerService.notifications
    private val _notificationAccessEnabled = MutableStateFlow(
        PriyaNotificationListenerService.isNotificationAccessEnabled(application)
    )
    val notificationAccessEnabled: StateFlow<Boolean> = _notificationAccessEnabled.asStateFlow()

    private val _isRecordingAudio = MutableStateFlow(false)
    val isRecordingAudio: StateFlow<Boolean> = _isRecordingAudio.asStateFlow()
    private val _lastRecordingPath = MutableStateFlow<String?>(null)
    val lastRecordingPath: StateFlow<String?> = _lastRecordingPath.asStateFlow()
    private val _showRecordingApprovalDialog = MutableStateFlow(false)
    val showRecordingApprovalDialog: StateFlow<Boolean> = _showRecordingApprovalDialog.asStateFlow()

    private val _isMeetingRunning = MutableStateFlow(false)
    val isMeetingRunning: StateFlow<Boolean> = _isMeetingRunning.asStateFlow()

    private val _activeSpeakerId = MutableStateFlow<String?>(null)
    val activeSpeakerId: StateFlow<String?> = _activeSpeakerId.asStateFlow()

    private var meetingJob: Job? = null

    init {
        viewModelScope.launch {
            seedDefaultAgentConfigsIfNeeded()
        }
        refreshTelemetry()
    }

    private suspend fun seedDefaultAgentConfigsIfNeeded() {
        PriyaTeamRegistry.allAgents.forEach { agent ->
            if (dao.getAgentConfig(agent.id) == null) {
                dao.upsertAgentConfig(
                    AgentConfigEntity(
                        agentId = agent.id,
                        guidelinesText = agent.defaultGuidelines.joinToString("\n"),
                        feedbackHistory = "Initialized with default department guidelines.",
                        qualityScore = 92
                    )
                )
            }
        }
    }

    fun navigateTo(section: PriyaSection) {
        _activeSection.value = section
        if (section == PriyaSection.PHONE || section == PriyaSection.HOME) {
            refreshTelemetry()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    // --- Access Key Gate Actions ---

    fun validateAndLogin(keyInput: String, saveKey: Boolean) {
        viewModelScope.launch {
            _isValidatingKey.value = true
            val currentSettings = settings.value
            val result = accessKeyRepo.validateAccessKey(
                rawKey = keyInput,
                remoteEndpointUrl = currentSettings.keyValidationEndpointUrl
            )
            _loginFeedback.value = result
            _isValidatingKey.value = false
            if (result.isValid) {
                settingsRepo.updateSavedKey(saveKey, keyInput.trim().uppercase())
                _isUnlocked.value = true
                val greeting = "Namaste ${currentSettings.userName}! Priya AI online hai. Aaj team ke liye kya order hai?"
                if (mainMessages.value.isEmpty()) {
                    dao.insertMessage(
                        ChatMessageEntity(
                            channelId = "priya_main",
                            senderId = PriyaTeamRegistry.ID_PRIYA,
                            senderName = currentSettings.assistantName,
                            message = greeting
                        )
                    )
                }
            }
        }
    }

    fun openPurchaseWebsite() {
        val url = settings.value.purchaseWebsiteUrl
        val ok = phoneEngine.openWebsiteUrl(url)
        if (!ok) {
            _statusBanner.value = "Browser open nahi ho paya. URL check karein: $url"
        }
    }

    fun issueSubscriptionKey(planName: String, durationDays: Int, onIssued: (AccessKeyRecordEntity) -> Unit) {
        viewModelScope.launch {
            val record = accessKeyRepo.issueSubscriptionKey(
                planName = planName,
                durationDays = durationDays,
                ownerName = settings.value.userName
            )
            onIssued(record)
        }
    }

    fun renewAccessKey(keyCode: String, extraDays: Int) {
        viewModelScope.launch {
            accessKeyRepo.renewKey(keyCode, extraDays)
        }
    }

    fun toggleAccessKeyActive(keyCode: String, active: Boolean) {
        viewModelScope.launch {
            accessKeyRepo.toggleKeyActive(keyCode, active)
        }
    }

    fun lockSession() {
        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        _isUnlocked.value = false
        _loginFeedback.value = null
    }

    fun updateGatewayUrls(purchaseUrl: String, endpointUrl: String) {
        viewModelScope.launch {
            val updated = settings.value.copy(
                purchaseWebsiteUrl = purchaseUrl.trim().ifBlank { "https://priya-ai.shivam-studio.example/plans" },
                keyValidationEndpointUrl = endpointUrl.trim()
            )
            settingsRepo.saveSettings(updated)
            _statusBanner.value = "Gateway URLs saved."
        }
    }

    // --- Voice & Main Command Center ---

    fun startVoiceListening(hasRecordPermission: Boolean, onNeedPermission: () -> Unit) {
        if (!hasRecordPermission) {
            onNeedPermission()
            return
        }
        val currentSettings = settings.value
        phoneEngine.triggerHapticPulse(currentSettings.hapticPulses)

        if (isListening.value) {
            voiceEngine.stopListening()
            return
        }
        if (isSpeaking.value) {
            voiceEngine.stopSpeaking()
        }

        voiceEngine.startListening(
            localeTag = currentSettings.voiceLanguage.localeTag,
            onResult = { spokenText ->
                sendCommandToPriya(spokenText, speakReply = true)
            },
            onError = { err ->
                _statusBanner.value = err
                if (settings.value.continuousVoiceMode) {
                    // Do not loop aggressively on error
                    viewModelScope.launch {
                        settingsRepo.updateContinuousVoice(false)
                    }
                }
            }
        )
    }

    fun stopAllVoice() {
        meetingJob?.cancel()
        meetingJob = null
        _isMeetingRunning.value = false
        _activeSpeakerId.value = null
        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        viewModelScope.launch {
            settingsRepo.updateContinuousVoice(false)
        }
    }

    fun toggleContinuousVoice() {
        viewModelScope.launch {
            val next = !settings.value.continuousVoiceMode
            settingsRepo.updateContinuousVoice(next)
            _statusBanner.value = if (next) {
                "Continuous Voice Mode ON — Priya agla command sunne ke liye auto-listen karegi."
            } else {
                "Continuous Voice Mode OFF."
            }
        }
    }

    fun sendCommandToPriya(rawText: String, speakReply: Boolean = true) {
        val trimmed = rawText.trim()
        if (trimmed.isBlank()) return
        val currentSettings = settings.value
        phoneEngine.triggerHapticPulse(currentSettings.hapticPulses)

        viewModelScope.launch {
            dao.insertMessage(
                ChatMessageEntity(
                    channelId = "priya_main",
                    senderId = "shivam",
                    senderName = currentSettings.userName,
                    message = trimmed
                )
            )
            if (handleLocalMediaCommand(trimmed, currentSettings, speakReply)) {
                return@launch
            }
            _isThinking.value = true
            val result = aiRepo.routeAndRespond(
                command = trimmed,
                settings = currentSettings,
                agentConfigs = agentConfigs.value,
                recentHistory = mainMessages.value.takeLast(12)
            )
            _isThinking.value = false

            val agent = PriyaTeamRegistry.byId(result.respondingAgentId)
            val finalReply = executeCommandAction(result.action, result.replyText, currentSettings)

            dao.insertMessage(
                ChatMessageEntity(
                    channelId = "priya_main",
                    senderId = agent.id,
                    senderName = if (agent.id == PriyaTeamRegistry.ID_PRIYA) currentSettings.assistantName else agent.name,
                    message = finalReply,
                    isSampleAi = result.isSampleAi
                )
            )

            if (speakReply) {
                speakAsAgent(agent, finalReply) {
                    if (settings.value.continuousVoiceMode) {
                        viewModelScope.launch {
                            delay(350)
                            if (settings.value.continuousVoiceMode) {
                                voiceEngine.startListening(
                                    localeTag = settings.value.voiceLanguage.localeTag,
                                    onResult = { next -> sendCommandToPriya(next, speakReply = true) },
                                    onError = { _statusBanner.value = it }
                                )
                            }
                        }
                    }
                }
            }
        }
    }


    // ---------- Voice se Thumbnail / Save / Web search (seedha, bina AI-routing ke) ----------

    private fun anyOf(text: String, vararg words: String) = words.any { text.contains(it) }

    private fun isThumbnailCommand(t: String) =
        anyOf(t, "thumbnail", "thumbnel", "thumb nail", "थंबनेल", "थम्बनेल", "थंब नेल")

    private fun isSaveCommand(t: String) =
        anyOf(t, "save", "सेव", "sev kar", "gallery", "गैलरी", "रख लो", "rakh lo", "download")

    private fun isDiscardCommand(t: String) =
        anyOf(t, "cancel", "discard", "hata do", "हटा दो", "delete", "डिलीट", "nahi chahiye", "नहीं चाहिए", "rehne do", "रहने दो")

    private fun isWebSearchCommand(t: String) =
        anyOf(t, "search", "सर्च", "dhundh", "dhoondh", "ढूंढ", "ढूँढ", "khoj", "खोज", "google", "गूगल", "internet", "इंटरनेट", "net par", "net pe", "नेट पर", "नेट पे")

    private suspend fun postReply(agentId: String, text: String) {
        val s = settings.value
        val agent = PriyaTeamRegistry.byId(agentId)
        dao.insertMessage(
            ChatMessageEntity(
                channelId = "priya_main",
                senderId = agent.id,
                senderName = if (agent.id == PriyaTeamRegistry.ID_PRIYA) s.assistantName else agent.name,
                message = text
            )
        )
    }

    private fun speakFinal(agentId: String, text: String) {
        val agent = PriyaTeamRegistry.byId(agentId)
        speakAsAgent(agent, text) {
            if (settings.value.continuousVoiceMode) {
                viewModelScope.launch {
                    delay(350)
                    if (settings.value.continuousVoiceMode) {
                        voiceEngine.startListening(
                            localeTag = settings.value.voiceLanguage.localeTag,
                            onResult = { next -> sendCommandToPriya(next, speakReply = true) },
                            onError = { _statusBanner.value = it }
                        )
                    }
                }
            }
        }
    }

    /** true = command yahin handle ho gaya. */
    private suspend fun handleLocalMediaCommand(
        command: String,
        currentSettings: UserSettings,
        speakReply: Boolean
    ): Boolean {
        val t = command.lowercase()
        val pending = _pendingThumbnailPath.value

        if (pending != null && isSaveCommand(t) && !isThumbnailCommand(t)) {
            val ok = saveThumbnailToGallery()
            val msg = if (ok) "Thumbnail aapki Gallery mein save ho gayi hai, Pictures ke PriyaThumbnails folder mein."
            else "Thumbnail save nahi ho payi, dobara try karo."
            postReply(PriyaTeamRegistry.ID_KIARA, msg)
            if (speakReply) speakFinal(PriyaTeamRegistry.ID_KIARA, msg)
            return true
        }
        if (pending != null && isDiscardCommand(t) && !isThumbnailCommand(t)) {
            _pendingThumbnailPath.value = null
            val msg = "Theek hai, thumbnail hata di."
            postReply(PriyaTeamRegistry.ID_KIARA, msg)
            if (speakReply) speakFinal(PriyaTeamRegistry.ID_KIARA, msg)
            return true
        }
        if (isThumbnailCommand(t)) {
            runVoiceThumbnail(command, currentSettings, speakReply)
            return true
        }
        if (isWebSearchCommand(t)) {
            val wait = "Internet par dhundh rahi hoon, ek minute."
            postReply(PriyaTeamRegistry.ID_SANA, wait)
            if (speakReply) speakAsAgent(PriyaTeamRegistry.byId(PriyaTeamRegistry.ID_SANA), wait)
            _isThinking.value = true
            val answer = aiRepo.searchWebAnswer(command, currentSettings).getOrElse {
                "Internet search nahi ho paya (${it.message}). Net aur Gemini key check karo."
            }
            _isThinking.value = false
            postReply(PriyaTeamRegistry.ID_SANA, answer)
            if (speakReply) speakFinal(PriyaTeamRegistry.ID_SANA, answer)
            return true
        }
        return false
    }

    private suspend fun runVoiceThumbnail(command: String, currentSettings: UserSettings, speakReply: Boolean) {
        val wait = "Thumbnail bana rahi hoon, 30 se 60 second lagenge. Ban jaaye to screen par dikha dungi."
        postReply(PriyaTeamRegistry.ID_KIARA, wait)
        if (speakReply) speakAsAgent(PriyaTeamRegistry.byId(PriyaTeamRegistry.ID_KIARA), wait)
        _thumbnailBusy.value = true
        _pendingThumbnailPath.value = null
        var finalMsg = ""
        try {
            val imagePrompt = "Create an eye-catching YouTube thumbnail, 16:9 landscape, 1280x720, " +
                "vibrant high-contrast colors, bold big readable text (max 3-4 words), professional look. " +
                "Request from the creator: $command"
            val img = aiRepo.generateThumbnailImage(imagePrompt, currentSettings)
            var file = img.getOrNull()?.let { thumbnailEngine.saveImageBytes(it) }
            var note = ""
            if (file == null) {
                // AI image na bani to local branded design bana do
                val concept = aiRepo.generateThumbnailConcept(command.take(80), "Bold", currentSettings)
                file = thumbnailEngine.createBrandedThumbnailPng(
                    headline = concept.headlineText,
                    subLabel = "KIARA DESIGN"
                )
                note = " (AI image nahi ban payi: ${img.exceptionOrNull()?.message.orEmpty().take(90)}. Isliye simple design banaya.)"
            }
            val outFile: File = file
            _lastThumbnailPath.value = outFile.absolutePath
            _pendingThumbnailPath.value = outFile.absolutePath
            dao.insertMediaProject(
                MediaProjectEntity(
                    title = command.take(40),
                    projectType = "THUMBNAIL",
                    agentId = PriyaTeamRegistry.ID_KIARA,
                    filePath = outFile.absolutePath,
                    details = "Voice command se bani"
                )
            )
            finalMsg = "Thumbnail ban gayi, screen par preview dekho. Save karna ho to bolo save kar do, nahi chahiye to bolo hata do.$note"
        } catch (e: Exception) {
            finalMsg = "Thumbnail nahi ban payi: ${e.message.orEmpty().take(100)}"
        } finally {
            _thumbnailBusy.value = false
        }
        postReply(PriyaTeamRegistry.ID_KIARA, finalMsg)
        if (speakReply) speakFinal(PriyaTeamRegistry.ID_KIARA, finalMsg)
    }

    fun saveThumbnailToGallery(): Boolean {
        val path = _pendingThumbnailPath.value ?: return false
        val file = File(path)
        if (!file.exists()) return false
        val ok = thumbnailEngine.saveToGallery(file)
        if (ok) {
            _pendingThumbnailPath.value = null
            _statusBanner.value = "Thumbnail Gallery mein save ho gayi."
        }
        return ok
    }

    fun discardPendingThumbnail() {
        _pendingThumbnailPath.value = null
    }

    private suspend fun executeCommandAction(
        action: PriyaCommandAction,
        baseReply: String,
        currentSettings: UserSettings
    ): String {
        return when (action) {
            PriyaCommandAction.None -> baseReply
            PriyaCommandAction.StartTeamMeeting -> {
                _activeSection.value = PriyaSection.MEETINGS
                startTeamMeeting(speakTurns = false)
                baseReply
            }
            PriyaCommandAction.GenerateDailyReport -> {
                _activeSection.value = PriyaSection.REPORTS
                generateDailyReport("VOICE")
                baseReply
            }
            PriyaCommandAction.OpenYouTubeApp -> {
                val ok = phoneEngine.openYouTube()
                if (ok) baseReply else "YouTube app ya browser open nahi ho paya."
            }
            PriyaCommandAction.OpenInstagramApp -> {
                val ok = phoneEngine.openInstagram()
                if (ok) baseReply else "Instagram app ya browser open nahi ho paya."
            }
            PriyaCommandAction.OpenCameraApp -> {
                val ok = phoneEngine.openCamera()
                if (ok) baseReply else "Device par Camera app launch nahi ho paya."
            }
            PriyaCommandAction.PlayMusic -> {
                phoneEngine.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                phoneEngine.openMusicApp()
                baseReply
            }
            PriyaCommandAction.CheckBattery -> {
                refreshTelemetry()
                val t = telemetry.value
                val chargingLabel = if (t.isCharging) "charging ho raha hai" else "battery par chal raha hai"
                "Phone ki battery abhi ${t.batteryPercent}% hai aur device $chargingLabel (${t.networkLabel})."
            }
            PriyaCommandAction.ReadNotifications -> {
                refreshTelemetry()
                val list = capturedNotifications.value
                if (!notificationAccessEnabled.value) {
                    _activeSection.value = PriyaSection.PHONE
                    "Notification Access enable nahi hai. Phone Control screen se permission grant karein."
                } else if (list.isEmpty()) {
                    "Abhi koi active notification nahi hai."
                } else {
                    val summary = list.take(3).joinToString("; ") { "${it.appName}: ${it.title}" }
                    "Latest ${list.size} notifications: $summary"
                }
            }
            is PriyaCommandAction.SetReminder -> {
                phoneEngine.setAlarm(9, 0, action.label)
                baseReply
            }
            PriyaCommandAction.RequestAudioRecording -> {
                _activeSection.value = PriyaSection.PHONE
                _showRecordingApprovalDialog.value = true
                baseReply
            }
            is PriyaCommandAction.CoachAgent -> {
                val agent = PriyaTeamRegistry.byId(action.agentId)
                val existing = agentConfigs.value[agent.id]
                val adj = aiRepo.evaluateMistakeAndCoach(
                    agent = agent,
                    complaint = action.complaint,
                    currentGuidelines = existing?.guidelinesText.orEmpty(),
                    currentScore = existing?.qualityScore ?: 90,
                    settings = currentSettings
                )
                val updatedGuidelines = listOfNotNull(
                    existing?.guidelinesText?.takeIf { it.isNotBlank() },
                    "• ${adj.newGuideline}"
                ).joinToString("\n")
                val stamp = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
                val updatedHistory = "[$stamp] ${adj.explanation}\n" + existing?.feedbackHistory.orEmpty()
                dao.upsertAgentConfig(
                    AgentConfigEntity(
                        agentId = agent.id,
                        guidelinesText = updatedGuidelines,
                        feedbackHistory = updatedHistory,
                        qualityScore = adj.updatedScore
                    )
                )
                "$baseReply\n\n${adj.explanation}"
            }
            is PriyaCommandAction.DelegateTask -> {
                dao.upsertTask(
                    TaskEntity(
                        title = action.taskTitle,
                        description = "Voice command se assign kiya gaya task",
                        agentId = action.agentId,
                        department = PriyaTeamRegistry.byId(action.agentId).department.title,
                        status = TaskStatus.PENDING.name,
                        priority = TaskPriority.MEDIUM.name
                    )
                )
                baseReply
            }
            PriyaCommandAction.CheckInstagramSummary -> {
                val token = currentSettings.instagramAccessToken
                val accId = currentSettings.instagramAccountId
                if (token.isBlank() || accId.isBlank()) {
                    "Instagram API token Settings mein add nahi hai. Settings > Instagram Token configure karein taaki Anaya live DMs aur comments padh sake."
                } else {
                    refreshInstagramDashboard()
                    val count = igComments.value.size
                    val pendingDrafts = socialDrafts.value.count {
                        it.platform == "INSTAGRAM" && it.status == TaskStatus.AWAITING_APPROVAL.name
                    }
                    "Instagram par $count recent comments fetch hue hain aur $pendingDrafts reply approval pending hain."
                }
            }
            is PriyaCommandAction.WebSearch -> {
                aiRepo.searchWebAnswer(action.query, currentSettings).getOrElse {
                    "Internet search nahi ho paya (${it.message}). Net aur Gemini key check karo."
                }
            }
            PriyaCommandAction.CheckYouTubeSummary -> {
                val token = currentSettings.youtubeAccessToken
                if (token.isBlank()) {
                    "YouTube OAuth Access Token Settings mein add nahi hai. Token add karne par Aarohi live subscribers aur comments report karegi."
                } else {
                    refreshYouTubeDashboard()
                    val stats = ytStats.value
                    if (stats != null) {
                        "YouTube Channel '${stats.channelTitle}': ${stats.subscriberCount} subscribers, ${stats.viewCount} views, aur ${ytComments.value.size} recent comments."
                    } else {
                        baseReply
                    }
                }
            }
        }
    }

    private fun speakAsAgent(agent: AiAgentProfile, text: String, onDone: (() -> Unit)? = null) {
        val s = settings.value
        val combinedPitch = (s.voicePitch * agent.pitchMultiplier).coerceIn(0.65f, 1.65f)
        val combinedRate = (s.speechRate * agent.rateMultiplier).coerceIn(0.7f, 1.55f)
        _activeSpeakerId.value = agent.id
        voiceEngine.speak(
            text = text,
            localeTag = s.voiceLanguage.localeTag,
            pitch = combinedPitch,
            rate = combinedRate,
            preferredVoiceName = s.selectedVoiceName,
            agentVoiceSlot = agent.voiceSlotIndex,
            onDone = {
                if (_activeSpeakerId.value == agent.id) {
                    _activeSpeakerId.value = null
                }
                onDone?.invoke()
            }
        )
    }

    private suspend fun speakAsAgentAndAwait(agent: AiAgentProfile, text: String) {
        val s = settings.value
        val combinedPitch = (s.voicePitch * agent.pitchMultiplier).coerceIn(0.65f, 1.65f)
        val combinedRate = (s.speechRate * agent.rateMultiplier).coerceIn(0.7f, 1.55f)
        _activeSpeakerId.value = agent.id
        voiceEngine.speakAndAwait(
            text = text,
            localeTag = s.voiceLanguage.localeTag,
            pitch = combinedPitch,
            rate = combinedRate,
            preferredVoiceName = s.selectedVoiceName,
            agentVoiceSlot = agent.voiceSlotIndex
        )
    }

    fun testAgentVoice(agent: AiAgentProfile) {
        val intro = "Namaste ${settings.value.userName}! Main ${agent.name} hoon, aapki ${agent.roleTitle}. Meri awaaz aur department briefing ready hai."
        speakAsAgent(agent, intro)
    }

    // --- AI Team & Coaching ---

    fun selectAgent(agentId: String) {
        _selectedAgentId.value = agentId
    }

    fun sendAgentDirectMessage(agent: AiAgentProfile, message: String) {
        if (message.isBlank()) return
        val s = settings.value
        viewModelScope.launch {
            dao.insertMessage(
                ChatMessageEntity(
                    channelId = agent.id,
                    senderId = "shivam",
                    senderName = s.userName,
                    message = message.trim()
                )
            )
            val reply = aiRepo.chatWithAgent(agent, message.trim(), s, agentConfigs.value[agent.id])
            dao.insertMessage(
                ChatMessageEntity(
                    channelId = agent.id,
                    senderId = agent.id,
                    senderName = agent.name,
                    message = reply,
                    isSampleAi = !isLiveGeminiConnected.value
                )
            )
            speakAsAgent(agent, reply)
        }
    }

    fun submitAgentFeedback(agent: AiAgentProfile, complaint: String, customGuideline: String) {
        if (complaint.isBlank() && customGuideline.isBlank()) return
        viewModelScope.launch {
            val existing = agentConfigs.value[agent.id]
            val adj = aiRepo.evaluateMistakeAndCoach(
                agent = agent,
                complaint = complaint.ifBlank { customGuideline },
                currentGuidelines = existing?.guidelinesText.orEmpty(),
                currentScore = existing?.qualityScore ?: 90,
                settings = settings.value
            )
            val addedRule = customGuideline.ifBlank { adj.newGuideline }
            val updatedRules = listOfNotNull(
                existing?.guidelinesText?.takeIf { it.isNotBlank() },
                "• $addedRule"
            ).joinToString("\n")
            val stamp = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
            val history = "[$stamp] ${adj.explanation}\n" + existing?.feedbackHistory.orEmpty()
            dao.upsertAgentConfig(
                AgentConfigEntity(
                    agentId = agent.id,
                    guidelinesText = updatedRules,
                    feedbackHistory = history,
                    qualityScore = adj.updatedScore
                )
            )
            _statusBanner.value = "${agent.name} ki persistent guidelines update ho gayi hain."
        }
    }

    // --- Task Manager ---

    fun createTask(title: String, description: String, agentId: String, priority: TaskPriority) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val agent = PriyaTeamRegistry.byId(agentId)
            dao.upsertTask(
                TaskEntity(
                    title = title.trim(),
                    description = description.trim(),
                    agentId = agent.id,
                    department = agent.department.title,
                    status = TaskStatus.PENDING.name,
                    priority = priority.name
                )
            )
        }
    }

    fun updateTaskStatus(taskId: Long, status: TaskStatus) {
        viewModelScope.launch {
            dao.updateTaskStatus(taskId, status.name)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            dao.deleteTask(taskId)
        }
    }

    // --- YouTube & Instagram ---

    fun refreshYouTubeDashboard() {
        val s = settings.value
        viewModelScope.launch {
            _ytLoading.value = true
            _ytError.value = null
            val res = socialWebRepo.fetchYouTubeStats(s.youtubeAccessToken, s.youtubeChannelId)
            res.onSuccess { (stats, comments) ->
                _ytStats.value = stats
                _ytComments.value = comments
                comments.take(3).forEach { c ->
                    dao.upsertSocialDraft(
                        SocialDraftEntity(
                            platform = "YOUTUBE",
                            draftType = "COMMENT_REPLY",
                            targetAuthor = c.authorName,
                            originalText = c.text,
                            proposedReply = "Shukriya ${c.authorName}! Aapka feedback valuable hai.",
                            targetExternalId = c.commentId,
                            status = TaskStatus.AWAITING_APPROVAL.name
                        )
                    )
                }
            }.onFailure { err ->
                _ytError.value = err.message ?: "YouTube API connection error."
            }
            _ytLoading.value = false
        }
    }

    fun generateYouTubeContent(topic: String) {
        viewModelScope.launch {
            val pkg = aiRepo.generateYouTubePackage(topic, settings.value)
            _ytGeneratedPackage.value = pkg
            dao.upsertTask(
                TaskEntity(
                    title = "YouTube Script: ${pkg.title.take(48)}",
                    description = pkg.description,
                    agentId = PriyaTeamRegistry.ID_AAROHI,
                    department = PriyaTeamRegistry.aarohi.department.title,
                    status = TaskStatus.AWAITING_APPROVAL.name,
                    priority = TaskPriority.HIGH.name
                )
            )
        }
    }

    fun refreshInstagramDashboard() {
        val s = settings.value
        viewModelScope.launch {
            _igLoading.value = true
            _igError.value = null
            val res = socialWebRepo.fetchInstagramDashboard(s.instagramAccessToken, s.instagramAccountId)
            res.onSuccess { (profile, media, comments) ->
                _igProfile.value = profile
                _igMedia.value = media
                _igComments.value = comments
                comments.take(3).forEach { c ->
                    dao.upsertSocialDraft(
                        SocialDraftEntity(
                            platform = "INSTAGRAM",
                            draftType = "COMMENT_REPLY",
                            targetAuthor = "@${c.username}",
                            originalText = c.text,
                            proposedReply = "Thank you @${c.username}! Stay tuned for more updates.",
                            targetExternalId = c.id,
                            status = TaskStatus.AWAITING_APPROVAL.name
                        )
                    )
                }
            }.onFailure { err ->
                _igError.value = err.message ?: "Instagram Graph API connection error."
            }
            _igLoading.value = false
        }
    }

    fun generateInstagramContent(topic: String) {
        viewModelScope.launch {
            val pkg = aiRepo.generateInstagramPackage(topic, settings.value)
            _igGeneratedPackage.value = pkg
            dao.upsertSocialDraft(
                SocialDraftEntity(
                    platform = "INSTAGRAM",
                    draftType = "POST_CAPTION",
                    targetAuthor = "Shivam IG Feed",
                    originalText = pkg.reelIdea,
                    proposedReply = "${pkg.caption}\n\n${pkg.hashtags.joinToString(" ")}",
                    status = TaskStatus.AWAITING_APPROVAL.name
                )
            )
        }
    }

    fun approveSocialDraft(draft: SocialDraftEntity) {
        viewModelScope.launch {
            if (draft.platform == "INSTAGRAM" &&
                draft.draftType == "COMMENT_REPLY" &&
                !draft.targetExternalId.isNullOrBlank() &&
                settings.value.instagramAccessToken.isNotBlank()
            ) {
                val res = socialWebRepo.publishInstagramCommentReply(
                    commentId = draft.targetExternalId,
                    replyText = draft.proposedReply,
                    accessToken = settings.value.instagramAccessToken
                )
                res.onSuccess {
                    dao.updateSocialDraftStatus(draft.id, TaskStatus.COMPLETED.name)
                    _statusBanner.value = "Approved reply Instagram par publish ho gaya!"
                }.onFailure { err ->
                    _statusBanner.value = "Publish failed: ${err.message}"
                }
            } else {
                dao.updateSocialDraftStatus(draft.id, TaskStatus.COMPLETED.name)
                _statusBanner.value = "Draft approved & marked ready to publish."
            }
        }
    }

    fun rejectSocialDraft(draftId: Long) {
        viewModelScope.launch {
            dao.updateSocialDraftStatus(draftId, TaskStatus.REJECTED.name)
        }
    }

    // --- Sana Web Research ---

    fun runWebResearch(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _researchLoading.value = true
            val webRes = socialWebRepo.searchLiveWeb(query)
            val summaries = webRes.getOrDefault(emptyList())
            _researchResults.value = summaries
            val contextText = summaries.joinToString("\n\n") { "${it.sourceTitle}: ${it.summary}" }
            _researchBrief.value = aiRepo.generateResearchBrief(query, contextText, settings.value)
            _researchLoading.value = false
        }
    }

    // --- Video & Thumbnail Studios ---

    fun setPickedVideoUri(uri: Uri?) {
        _pickedVideoUri.value = uri
        _pickedVideoDurationMs.value = if (uri != null) videoStudioEngine.probeDurationMs(uri) else 0L
        videoStudioEngine.resetState()
    }

    fun startVideoExport(
        title: String,
        trimStartMs: Long,
        trimEndMs: Long,
        verticalShort9x16: Boolean,
        removeAudio: Boolean,
        subtitleScript: String
    ) {
        val uri = _pickedVideoUri.value ?: return
        val lines = subtitleScript.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val agentId = if (verticalShort9x16) PriyaTeamRegistry.ID_RIYA else PriyaTeamRegistry.ID_MEERA
        val prefix = if (verticalShort9x16) "reel_9x16" else "edit_mp4"

        videoStudioEngine.exportEditedVideo(
            sourceUri = uri,
            trimStartMs = trimStartMs,
            trimEndMs = trimEndMs,
            verticalShort9x16 = verticalShort9x16,
            removeAudio = removeAudio,
            subtitleLines = lines,
            outputPrefix = prefix
        )

        viewModelScope.launch {
            val finalState = videoStudioEngine.exportState.first {
                it is VideoExportState.Completed || it is VideoExportState.Failed
            }
            if (finalState is VideoExportState.Completed) {
                dao.insertMediaProject(
                    MediaProjectEntity(
                        title = title.ifBlank { if (verticalShort9x16) "Instagram Reel 9:16" else "Edited Video" },
                        projectType = if (verticalShort9x16) "SHORT_REEL" else "VIDEO_EDIT",
                        agentId = agentId,
                        filePath = finalState.outputPath,
                        subtitlePath = finalState.subtitlePath,
                        details = "Exported ${finalState.fileSizeKb} KB MP4 via Media3 Transformer"
                    )
                )
            }
        }
    }

    fun cancelVideoExport() {
        videoStudioEngine.cancelExport()
    }

    fun generateKiaraThumbnail(topic: String, headlineOverride: String, styleLabel: String) {
        viewModelScope.launch {
            val concept = aiRepo.generateThumbnailConcept(topic, styleLabel, settings.value)
            val finalHeadline = headlineOverride.ifBlank { concept.headlineText }
            val file = thumbnailEngine.createBrandedThumbnailPng(
                headline = finalHeadline,
                subLabel = styleLabel.ifBlank { "KIARA DESIGN" }
            )
            _lastThumbnailPath.value = file.absolutePath
            dao.insertMediaProject(
                MediaProjectEntity(
                    title = finalHeadline,
                    projectType = "THUMBNAIL",
                    agentId = PriyaTeamRegistry.ID_KIARA,
                    filePath = file.absolutePath,
                    details = concept.visualConcept
                )
            )
        }
    }

    fun shareMediaFile(path: String, mimeType: String) {
        val file = File(path)
        if (file.exists()) {
            phoneEngine.shareFile(file, mimeType)
        }
    }

    fun deleteMediaProject(projectId: Long) {
        viewModelScope.launch {
            dao.deleteMediaProject(projectId)
        }
    }

    // --- Phone Control (Nisha) ---

    fun refreshTelemetry() {
        _telemetry.value = phoneEngine.readDeviceTelemetry()
        _notificationAccessEnabled.value =
            PriyaNotificationListenerService.isNotificationAccessEnabled(getApplication())
    }

    fun openYouTubeApp() = phoneEngine.openYouTube()
    fun openInstagramApp() = phoneEngine.openInstagram()
    fun openCameraApp() = phoneEngine.openCamera()
    fun openMusicApp() = phoneEngine.openMusicApp()
    fun mediaPlayPause() {
        phoneEngine.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        refreshTelemetry()
    }
    fun mediaNext() = phoneEngine.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    fun mediaPrev() = phoneEngine.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun setPhoneAlarm(hour: Int, minute: Int, label: String) = phoneEngine.setAlarm(hour, minute, label)
    fun setPhoneTimer(seconds: Int, label: String) = phoneEngine.setTimer(seconds, label)
    fun openNotificationSettings() = phoneEngine.openNotificationListenerSettings()

    fun requestRecordingApproval() {
        _showRecordingApprovalDialog.value = true
    }

    fun dismissRecordingApproval() {
        _showRecordingApprovalDialog.value = false
    }

    fun confirmStartAudioRecording() {
        _showRecordingApprovalDialog.value = false
        phoneEngine.startAudioRecording()
            .onSuccess { file ->
                _isRecordingAudio.value = true
                _lastRecordingPath.value = file.absolutePath
                _statusBanner.value = "Authorized audio recording started."
            }
            .onFailure { err ->
                _isRecordingAudio.value = false
                _statusBanner.value = "Recording start nahi ho saki: ${err.localizedMessage}"
            }
    }

    fun stopAudioRecording() {
        val saved = phoneEngine.stopAudioRecording()
        _isRecordingAudio.value = false
        if (saved != null) {
            _lastRecordingPath.value = saved.absolutePath
            _statusBanner.value = "Recording saved: ${saved.name}"
        }
    }

    // --- Meetings & Daily Reports ---

    fun startTeamMeeting(speakTurns: Boolean = true) {
        if (_isMeetingRunning.value) return
        meetingJob = viewModelScope.launch {
            try {
                _isMeetingRunning.value = true
                dao.clearChannelMessages("meeting_room")

                val pendingCount = tasks.value.count {
                    it.status == TaskStatus.PENDING.name || it.status == TaskStatus.AWAITING_APPROVAL.name
                }
                val completedCount = tasks.value.count { it.status == TaskStatus.COMPLETED.name }
                val ytSum = ytStats.value?.let {
                    "${it.channelTitle}: ${it.subscriberCount} subs, ${ytComments.value.size} comments."
                } ?: "YouTube API token configured nahi hai (AI Content Studio active)."
                val igSum = igProfile.value?.let {
                    "@${it.username}: ${it.followersCount} followers, ${igComments.value.size} comments."
                } ?: "Instagram Graph token configured nahi hai (Drafts & Reels studio active)."

                val turns = aiRepo.generateMeetingReports(
                    settings = settings.value,
                    pendingCount = pendingCount,
                    completedCount = completedCount,
                    ytSummary = ytSum,
                    igSummary = igSum
                )

                for (turn in turns) {
                    dao.insertMessage(
                        ChatMessageEntity(
                            channelId = "meeting_room",
                            senderId = turn.agent.id,
                            senderName = "${turn.agent.name} • ${turn.agent.roleTitle}",
                            message = turn.statement
                        )
                    )
                    if (speakTurns) {
                        speakAsAgentAndAwait(turn.agent, turn.statement)
                        delay(250)
                    } else {
                        delay(200)
                    }
                }
            } finally {
                _activeSpeakerId.value = null
                _isMeetingRunning.value = false
            }
        }
    }

    fun stopTeamMeeting() {
        meetingJob?.cancel()
        meetingJob = null
        voiceEngine.stopSpeaking()
        _activeSpeakerId.value = null
        _isMeetingRunning.value = false
    }

    fun generateDailyReport(triggerSource: String = "MANUAL") {
        viewModelScope.launch {
            val allTasks = tasks.value
            val pending = allTasks.filter {
                it.status == TaskStatus.PENDING.name || it.status == TaskStatus.AWAITING_APPROVAL.name
            }
            val completed = allTasks.filter { it.status == TaskStatus.COMPLETED.name }
            val projects = mediaProjects.value
            val editsCount = projects.count { it.projectType == "VIDEO_EDIT" }
            val reelsCount = projects.count { it.projectType == "SHORT_REEL" }
            val thumbsCount = projects.count { it.projectType == "THUMBNAIL" }

            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val ytText = ytStats.value?.let {
                "${it.channelTitle}: ${it.subscriberCount} subscribers, ${it.viewCount} views, ${ytComments.value.size} comments fetched."
            } ?: "YouTube API token not connected yet. ${ytGeneratedPackage.value?.let { "1 AI script draft ready." } ?: "Ready in Content Studio."}"

            val igText = igProfile.value?.let {
                "@${it.username}: ${it.followersCount} followers, ${igMedia.value.size} posts, ${igComments.value.size} comments."
            } ?: "Instagram Graph token not connected yet. ${socialDrafts.value.count { it.platform == "INSTAGRAM" }} drafts queued."

            val errors = buildList {
                if (!isLiveGeminiConnected.value) add("Gemini API Key missing — Settings mein Gemini API Key daalein live AI replies ke liye.")
                if (ytError.value != null) add("YouTube: ${ytError.value}")
                if (igError.value != null) add("Instagram: ${igError.value}")
                if (!notificationAccessEnabled.value) add("Notification access not yet enabled in Android Settings.")
            }.ifEmpty { listOf("No critical errors detected.") }.joinToString("\n")

            val report = DailyReportEntity(
                dateLabel = dateStr,
                youtubeProgress = ytText,
                editingProgress = "$editsCount edited MP4 exports completed by Meera via Media3 Transformer.",
                thumbnailProgress = "$thumbsCount branded 16:9 PNG thumbnails saved by Kiara.",
                instagramProgress = igText,
                reelsProgress = "$reelsCount 9:16 vertical Shorts/Reels exported by Riya.",
                pendingTasksSummary = if (pending.isEmpty()) "Zero pending tasks."
                else pending.take(5).joinToString("\n") { "• ${it.title} (${PriyaTeamRegistry.byId(it.agentId).name})" },
                completedTasksSummary = if (completed.isEmpty()) "Abhi koi completed task log nahi hua."
                else completed.take(5).joinToString("\n") { "• ${it.title}" },
                errorsAndProblems = errors,
                recommendations = "1) Settings mein Gemini API Key add karein live AI brain ke liye.\n2) YouTube & Instagram tokens link karein live metrics ke liye.",
                triggerSource = triggerSource
            )
            dao.insertDailyReport(report)
        }
    }

    // --- Settings Persistence ---

    fun saveAllSettings(updated: UserSettings) {
        viewModelScope.launch {
            settingsRepo.saveSettings(updated)
            _statusBanner.value = "Settings successfully saved!"
        }
    }

    fun selectPersonality(mode: PersonalityMode) {
        viewModelScope.launch {
            settingsRepo.updatePersonality(mode)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
        videoStudioEngine.cancelExport()
    }
}

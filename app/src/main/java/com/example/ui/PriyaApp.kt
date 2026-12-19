package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TaskAlt
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PriyaSection
import com.example.ui.screens.AiTeamScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InstagramScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MeetingsScreen
import com.example.ui.screens.PhoneControlScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TaskManagerScreen
import com.example.ui.screens.YouTubeScreen
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private fun sectionIcon(section: PriyaSection): ImageVector = when (section) {
    PriyaSection.HOME -> Icons.Rounded.Home
    PriyaSection.AI_TEAM -> Icons.Rounded.AutoAwesome
    PriyaSection.TASKS -> Icons.Rounded.TaskAlt
    PriyaSection.YOUTUBE -> Icons.Rounded.PlayCircle
    PriyaSection.INSTAGRAM -> Icons.Rounded.CameraAlt
    PriyaSection.PHONE -> Icons.Rounded.PhoneAndroid
    PriyaSection.MEETINGS -> Icons.Rounded.Groups
    PriyaSection.REPORTS -> Icons.Rounded.Assessment
    PriyaSection.SETTINGS -> Icons.Rounded.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriyaApp(
    viewModel: PriyaViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasMicPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                viewModel.refreshTelemetry()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val activeSection by viewModel.activeSection.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val loginFeedback by viewModel.loginFeedback.collectAsStateWithLifecycle()
    val isValidatingKey by viewModel.isValidatingKey.collectAsStateWithLifecycle()
    val issuedKeys by viewModel.issuedKeys.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    if (!isUnlocked) {
        Scaffold(
            containerColor = CosmicVoid,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                LoginScreen(
                    settings = settings,
                    loginFeedback = loginFeedback,
                    isValidating = isValidatingKey,
                    issuedKeys = issuedKeys,
                    onLoginClick = viewModel::validateAndLogin,
                    onOpenPurchaseWebsite = viewModel::openPurchaseWebsite,
                    onIssueKey = viewModel::issueSubscriptionKey,
                    onRenewKey = viewModel::renewAccessKey,
                    onToggleKeyActive = viewModel::toggleAccessKeyActive,
                    onSaveUrls = viewModel::updateGatewayUrls
                )
            }
        }
        return
    }

    BackHandler(enabled = activeSection != PriyaSection.HOME) {
        viewModel.navigateTo(PriyaSection.HOME)
    }

    // Main workspace state
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val avatarState by viewModel.avatarState.collectAsStateWithLifecycle()
    val rmsLevel by viewModel.rmsLevel.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.partialTranscript.collectAsStateWithLifecycle()
    val mainMessages by viewModel.mainMessages.collectAsStateWithLifecycle()
    val availableVoices by viewModel.availableVoices.collectAsStateWithLifecycle()
    val isLiveGeminiConnected by viewModel.isLiveGeminiConnected.collectAsStateWithLifecycle()
    val activeSpeakerId by viewModel.activeSpeakerId.collectAsStateWithLifecycle()

    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val agentConfigs by viewModel.agentConfigs.collectAsStateWithLifecycle()
    val selectedAgentId by viewModel.selectedAgentId.collectAsStateWithLifecycle()
    val selectedAgentMessages by viewModel.selectedAgentMessages.collectAsStateWithLifecycle()
    val meetingMessages by viewModel.meetingMessages.collectAsStateWithLifecycle()
    val isMeetingRunning by viewModel.isMeetingRunning.collectAsStateWithLifecycle()
    val dailyReports by viewModel.dailyReports.collectAsStateWithLifecycle()
    val socialDrafts by viewModel.socialDrafts.collectAsStateWithLifecycle()
    val mediaProjects by viewModel.mediaProjects.collectAsStateWithLifecycle()

    val ytLoading by viewModel.ytLoading.collectAsStateWithLifecycle()
    val ytStats by viewModel.ytStats.collectAsStateWithLifecycle()
    val ytComments by viewModel.ytComments.collectAsStateWithLifecycle()
    val ytError by viewModel.ytError.collectAsStateWithLifecycle()
    val ytGeneratedPackage by viewModel.ytGeneratedPackage.collectAsStateWithLifecycle()

    val igLoading by viewModel.igLoading.collectAsStateWithLifecycle()
    val igProfile by viewModel.igProfile.collectAsStateWithLifecycle()
    val igMedia by viewModel.igMedia.collectAsStateWithLifecycle()
    val igComments by viewModel.igComments.collectAsStateWithLifecycle()
    val igError by viewModel.igError.collectAsStateWithLifecycle()
    val igGeneratedPackage by viewModel.igGeneratedPackage.collectAsStateWithLifecycle()

    val researchLoading by viewModel.researchLoading.collectAsStateWithLifecycle()
    val researchResults by viewModel.researchResults.collectAsStateWithLifecycle()
    val researchBrief by viewModel.researchBrief.collectAsStateWithLifecycle()

    val pickedVideoUri by viewModel.pickedVideoUri.collectAsStateWithLifecycle()
    val pickedVideoDurationMs by viewModel.pickedVideoDurationMs.collectAsStateWithLifecycle()
    val videoExportState by viewModel.videoExportState.collectAsStateWithLifecycle()
    val lastThumbnailPath by viewModel.lastThumbnailPath.collectAsStateWithLifecycle()

    val capturedNotifications by viewModel.capturedNotifications.collectAsStateWithLifecycle()
    val notificationAccessEnabled by viewModel.notificationAccessEnabled.collectAsStateWithLifecycle()
    val isRecordingAudio by viewModel.isRecordingAudio.collectAsStateWithLifecycle()
    val lastRecordingPath by viewModel.lastRecordingPath.collectAsStateWithLifecycle()
    val showRecordingApprovalDialog by viewModel.showRecordingApprovalDialog.collectAsStateWithLifecycle()

    val pendingThumbnailPath by viewModel.pendingThumbnailPath.collectAsStateWithLifecycle()
    val thumbnailBusy by viewModel.thumbnailBusy.collectAsStateWithLifecycle()

    if (thumbnailBusy) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = { },
            title = { Text("Kiara thumbnail bana rahi hai...") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator()
                    Spacer(Modifier.width(16.dp))
                    Text("30-60 second lag sakte hain. Ban jaaye to yahin preview dikhega.")
                }
            }
        )
    }

    pendingThumbnailPath?.let { path ->
        val bitmap = remember(path) { BitmapFactory.decodeFile(path) }
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Thumbnail Preview") },
            text = {
                Column {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Thumbnail preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Save karna ho to \"save kar do\" bolo ya neeche button dabao.")
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.saveThumbnailToGallery() }) { Text("Gallery mein Save") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.discardPendingThumbnail() }) { Text("Hata do") }
            }
        )
    }

    var showMoreDepartmentsSheet by remember { mutableStateOf(false) }

    val primaryCompactSections = remember {
        listOf(
            PriyaSection.HOME,
            PriyaSection.AI_TEAM,
            PriyaSection.YOUTUBE,
            PriyaSection.PHONE
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
    ) {
        val useRail = maxWidth >= 600.dp

        val sectionContent: @Composable () -> Unit = {
            when (activeSection) {
                PriyaSection.HOME -> HomeScreen(
                    settings = settings,
                    telemetry = telemetry,
                    avatarState = avatarState,
                    rmsLevel = rmsLevel,
                    partialTranscript = partialTranscript,
                    hasMicPermission = hasMicPermission,
                    isLiveGeminiConnected = isLiveGeminiConnected,
                    messages = mainMessages,
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onPowerVoiceClick = {
                        viewModel.startVoiceListening(hasMicPermission) {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onStopVoiceClick = viewModel::stopAllVoice,
                    onToggleContinuousVoice = viewModel::toggleContinuousVoice,
                    onSelectPersonality = viewModel::selectPersonality,
                    onSendCommand = { viewModel.sendCommandToPriya(it, speakReply = true) },
                    onOpenSettings = { viewModel.navigateTo(PriyaSection.SETTINGS) }
                )

                PriyaSection.AI_TEAM -> AiTeamScreen(
                    agentConfigs = agentConfigs,
                    selectedAgentId = selectedAgentId,
                    selectedAgentMessages = selectedAgentMessages,
                    isLiveGeminiConnected = isLiveGeminiConnected,
                    activeSpeakerId = activeSpeakerId,
                    researchLoading = researchLoading,
                    researchResults = researchResults,
                    researchBrief = researchBrief,
                    onSelectAgent = viewModel::selectAgent,
                    onSendDirectMessage = viewModel::sendAgentDirectMessage,
                    onSubmitCoaching = viewModel::submitAgentFeedback,
                    onRunResearch = viewModel::runWebResearch,
                    onTestAgentVoice = viewModel::testAgentVoice,
                    onOpenSettings = { viewModel.navigateTo(PriyaSection.SETTINGS) }
                )

                PriyaSection.TASKS -> TaskManagerScreen(
                    tasks = tasks,
                    onCreateTask = viewModel::createTask,
                    onUpdateStatus = viewModel::updateTaskStatus,
                    onDeleteTask = viewModel::deleteTask
                )

                PriyaSection.YOUTUBE -> YouTubeScreen(
                    settings = settings,
                    isLiveGeminiConnected = isLiveGeminiConnected,
                    ytLoading = ytLoading,
                    ytStats = ytStats,
                    ytComments = ytComments,
                    ytError = ytError,
                    ytGeneratedPackage = ytGeneratedPackage,
                    socialDrafts = socialDrafts,
                    pickedVideoUri = pickedVideoUri,
                    pickedVideoDurationMs = pickedVideoDurationMs,
                    videoExportState = videoExportState,
                    lastThumbnailPath = lastThumbnailPath,
                    mediaProjects = mediaProjects,
                    onRefreshYouTube = viewModel::refreshYouTubeDashboard,
                    onGenerateYouTubeContent = viewModel::generateYouTubeContent,
                    onApproveDraft = viewModel::approveSocialDraft,
                    onRejectDraft = viewModel::rejectSocialDraft,
                    onPickVideo = viewModel::setPickedVideoUri,
                    onStartVideoExport = viewModel::startVideoExport,
                    onCancelVideoExport = viewModel::cancelVideoExport,
                    onCreateThumbnail = viewModel::generateKiaraThumbnail,
                    onShareFile = viewModel::shareMediaFile,
                    onOpenSettings = { viewModel.navigateTo(PriyaSection.SETTINGS) }
                )

                PriyaSection.INSTAGRAM -> InstagramScreen(
                    settings = settings,
                    isLiveGeminiConnected = isLiveGeminiConnected,
                    igLoading = igLoading,
                    igProfile = igProfile,
                    igMedia = igMedia,
                    igComments = igComments,
                    igError = igError,
                    igGeneratedPackage = igGeneratedPackage,
                    socialDrafts = socialDrafts,
                    pickedVideoUri = pickedVideoUri,
                    pickedVideoDurationMs = pickedVideoDurationMs,
                    videoExportState = videoExportState,
                    mediaProjects = mediaProjects,
                    onRefreshInstagram = viewModel::refreshInstagramDashboard,
                    onGenerateInstagramContent = viewModel::generateInstagramContent,
                    onApproveDraft = viewModel::approveSocialDraft,
                    onRejectDraft = viewModel::rejectSocialDraft,
                    onPickVideo = viewModel::setPickedVideoUri,
                    onStartReelExport = { title, startMs, endMs, subs ->
                        viewModel.startVideoExport(
                            title = title,
                            trimStartMs = startMs,
                            trimEndMs = endMs,
                            verticalShort9x16 = true,
                            removeAudio = false,
                            subtitleScript = subs
                        )
                    },
                    onCancelVideoExport = viewModel::cancelVideoExport,
                    onShareFile = viewModel::shareMediaFile,
                    onOpenSettings = { viewModel.navigateTo(PriyaSection.SETTINGS) }
                )

                PriyaSection.PHONE -> PhoneControlScreen(
                    telemetry = telemetry,
                    notifications = capturedNotifications,
                    notificationAccessEnabled = notificationAccessEnabled,
                    hasMicPermission = hasMicPermission,
                    isRecordingAudio = isRecordingAudio,
                    lastRecordingPath = lastRecordingPath,
                    showRecordingApprovalDialog = showRecordingApprovalDialog,
                    onRefreshTelemetry = viewModel::refreshTelemetry,
                    onOpenYouTube = { viewModel.openYouTubeApp() },
                    onOpenInstagram = { viewModel.openInstagramApp() },
                    onOpenCamera = { viewModel.openCameraApp() },
                    onOpenMusicApp = { viewModel.openMusicApp() },
                    onMediaPlayPause = viewModel::mediaPlayPause,
                    onMediaPrev = viewModel::mediaPrev,
                    onMediaNext = viewModel::mediaNext,
                    onSetAlarm = { h, m, label -> viewModel.setPhoneAlarm(h, m, label) },
                    onOpenNotificationSettings = viewModel::openNotificationSettings,
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onRequestRecordingApproval = viewModel::requestRecordingApproval,
                    onConfirmStartRecording = viewModel::confirmStartAudioRecording,
                    onDismissRecordingDialog = viewModel::dismissRecordingApproval,
                    onStopRecording = viewModel::stopAudioRecording,
                    onShareFile = viewModel::shareMediaFile
                )

                PriyaSection.MEETINGS -> MeetingsScreen(
                    meetingMessages = meetingMessages,
                    isMeetingRunning = isMeetingRunning,
                    activeSpeakerId = activeSpeakerId,
                    onStartMeeting = { viewModel.startTeamMeeting(speakTurns = true) },
                    onStopMeeting = viewModel::stopTeamMeeting
                )

                PriyaSection.REPORTS -> ReportsScreen(
                    reports = dailyReports,
                    onGenerateReport = { viewModel.generateDailyReport("MANUAL") }
                )

                PriyaSection.SETTINGS -> SettingsScreen(
                    settings = settings,
                    availableVoices = availableVoices,
                    hasMicPermission = hasMicPermission,
                    notificationAccessEnabled = notificationAccessEnabled,
                    isLiveGeminiConnected = isLiveGeminiConnected,
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onOpenNotificationSettings = viewModel::openNotificationSettings,
                    onSaveSettings = viewModel::saveAllSettings,
                    onLockSession = viewModel::lockSession
                )
            }
        }

        if (useRail) {
            Scaffold(
                containerColor = CosmicVoid,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = CosmicSurface,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        PriyaSection.entries.forEach { section ->
                            NavigationRailItem(
                                selected = activeSection == section,
                                onClick = { viewModel.navigateTo(section) },
                                icon = {
                                    Icon(
                                        imageVector = sectionIcon(section),
                                        contentDescription = section.label
                                    )
                                },
                                label = { Text(section.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = CosmicSurfaceHigh,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_rail_${section.name.lowercase()}")
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        sectionContent()
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = CosmicVoid,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    // Quick horizontal department switcher strip for instant 1-tap access to all 9 sections
                    Surface(
                        color = CosmicSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PriyaSection.entries.forEach { section ->
                                val selected = activeSection == section
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(section) },
                                    label = { Text(section.label) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = sectionIcon(section),
                                            contentDescription = null
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonViolet.copy(alpha = 0.25f),
                                        selectedLabelColor = NeonCyan,
                                        selectedLeadingIconColor = NeonCyan,
                                        labelColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("top_tab_${section.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = CosmicSurface,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        primaryCompactSections.forEach { section ->
                            NavigationBarItem(
                                selected = activeSection == section,
                                onClick = { viewModel.navigateTo(section) },
                                icon = {
                                    Icon(
                                        imageVector = sectionIcon(section),
                                        contentDescription = section.label
                                    )
                                },
                                label = { Text(section.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = CosmicSurfaceHigh,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("bottom_nav_${section.name.lowercase()}")
                            )
                        }
                        val inSecondarySection = activeSection !in primaryCompactSections
                        NavigationBarItem(
                            selected = inSecondarySection,
                            onClick = { showMoreDepartmentsSheet = true },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = "All Departments"
                                )
                            },
                            label = { Text("More", maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = CosmicSurfaceHigh,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("bottom_nav_more")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    sectionContent()
                }
            }
        }
    }

    if (showMoreDepartmentsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreDepartmentsSheet = false },
            containerColor = CosmicSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "PRIYA AI DEPARTMENTS",
                    style = MaterialTheme.typography.titleLarge,
                    color = NeonCyan
                )
                PriyaSection.entries.filter { it !in primaryCompactSections }.forEach { section ->
                    Surface(
                        onClick = {
                            viewModel.navigateTo(section)
                            showMoreDepartmentsSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeSection == section) NeonViolet.copy(alpha = 0.2f) else CosmicSurfaceHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_nav_${section.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = sectionIcon(section),
                                contentDescription = null,
                                tint = if (activeSection == section) NeonCyan else TextPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

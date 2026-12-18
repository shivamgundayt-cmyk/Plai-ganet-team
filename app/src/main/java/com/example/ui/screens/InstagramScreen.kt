package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.InstagramCommentItem
import com.example.data.InstagramContentPackage
import com.example.data.InstagramMediaItem
import com.example.data.InstagramProfileStats
import com.example.media.VideoExportState
import com.example.model.MediaProjectEntity
import com.example.model.SocialDraftEntity
import com.example.model.TaskStatus
import com.example.model.UserSettings
import com.example.ui.components.NeonCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun InstagramScreen(
    settings: UserSettings,
    isLiveGeminiConnected: Boolean,
    igLoading: Boolean,
    igProfile: InstagramProfileStats?,
    igMedia: List<InstagramMediaItem>,
    igComments: List<InstagramCommentItem>,
    igError: String?,
    igGeneratedPackage: InstagramContentPackage?,
    socialDrafts: List<SocialDraftEntity>,
    pickedVideoUri: Uri?,
    pickedVideoDurationMs: Long,
    videoExportState: VideoExportState,
    mediaProjects: List<MediaProjectEntity>,
    onRefreshInstagram: () -> Unit,
    onGenerateInstagramContent: (String) -> Unit,
    onApproveDraft: (SocialDraftEntity) -> Unit,
    onRejectDraft: (Long) -> Unit,
    onPickVideo: (Uri?) -> Unit,
    onStartReelExport: (String, Long, Long, String) -> Unit,
    onCancelVideoExport: () -> Unit,
    onShareFile: (String, String) -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> onPickVideo(uri) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("INSTAGRAM & REELS", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("Anaya (IG Manager) • Riya (9:16 Reels Studio)", style = MaterialTheme.typography.bodyMedium, color = NeonPink)
            }
            OutlinedButton(
                onClick = onRefreshInstagram,
                enabled = !igLoading,
                modifier = Modifier.height(48.dp),
                border = BorderStroke(1.dp, NeonPink)
            ) {
                if (igLoading) CircularProgressIndicator(Modifier.size(18.dp), color = NeonPink)
                else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Sync Instagram", tint = NeonPink)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync", color = TextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        SampleAiNoticeBanner(
            isLiveGeminiConnected = isLiveGeminiConnected,
            onOpenSettings = onOpenSettings
        )
        Spacer(modifier = Modifier.height(8.dp))

        TabRow(selectedTabIndex = selectedTab, containerColor = CosmicSurfaceHigh) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Anaya • Feed & DMs") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Riya • 9:16 Reels") })
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == 0) {
            var topicInput by remember { mutableStateOf("") }
            val igDrafts = socialDrafts.filter { it.platform == "INSTAGRAM" && it.status == TaskStatus.AWAITING_APPROVAL.name }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    if (settings.instagramAccessToken.isBlank() || settings.instagramAccountId.isBlank()) {
                        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = AmberWarning.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Instagram Graph API Credentials Required", style = MaterialTheme.typography.titleMedium, color = AmberWarning)
                                Text(
                                    "Live followers, posts, comments aur authorized reply publishing ke liye Settings mein Instagram Graph Token aur Account ID enter karein.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.height(48.dp)) {
                                    Text("Open Settings")
                                }
                            }
                        }
                    } else if (igError != null) {
                        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = GateCrimson) {
                            Text("Instagram Error: $igError", color = GateCrimson, modifier = Modifier.padding(14.dp))
                        }
                    } else if (igProfile != null) {
                        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonPink.copy(alpha = 0.6f)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("@${igProfile.username}", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    Text("Authorized IG Business Account", style = MaterialTheme.typography.labelSmall, color = NeonPink)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${igProfile.followersCount} Followers", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                    Text("${igProfile.mediaCount} Posts", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                        }
                    }
                }

                item {
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Anaya Reel Idea, Caption & Hashtag Generator", style = MaterialTheme.typography.titleMedium, color = NeonPink)
                            OutlinedTextField(
                                value = topicInput,
                                onValueChange = { topicInput = it },
                                label = { Text("Reel / Post Topic") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { onGenerateInstagramContent(topicInput) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("generate_ig_caption_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPink, contentColor = CosmicVoid)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Prepare Reel Caption & Hashtags")
                            }
                            igGeneratedPackage?.let { pkg ->
                                Text(pkg.reelIdea, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(pkg.caption, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text(pkg.hashtags.joinToString(" "), style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            }
                        }
                    }
                }

                if (igMedia.isNotEmpty()) {
                    item { Text("Recent Instagram Posts", style = MaterialTheme.typography.titleMedium, color = TextPrimary) }
                    items(igMedia.take(5), key = { it.id }) { m ->
                        NeonCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${m.mediaType} • ${m.likeCount} likes • ${m.commentsCount} comments", style = MaterialTheme.typography.labelSmall, color = NeonPink)
                                Text(m.caption.ifBlank { "(No caption)" }, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }
                }

                if (igComments.isNotEmpty()) {
                    item { Text("Recent Comments (${igComments.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary) }
                    items(igComments.take(6), key = { it.id }) { c ->
                        NeonCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("@${c.username}", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                Text(c.text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }
                }

                if (igDrafts.isNotEmpty()) {
                    item { Text("Approval Queue (Approve to Publish / Save)", style = MaterialTheme.typography.titleMedium, color = AmberWarning) }
                    items(igDrafts, key = { it.id }) { draft ->
                        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = AmberWarning.copy(alpha = 0.55f)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${draft.draftType} • ${draft.targetAuthor}", style = MaterialTheme.typography.labelSmall, color = AmberWarning)
                                Text("Context: ${draft.originalText}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Prepared Reply: ${draft.proposedReply}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onApproveDraft(draft) },
                                        modifier = Modifier.height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline, contentColor = CosmicVoid)
                                    ) { Text("Approve & Publish") }
                                    OutlinedButton(onClick = { onRejectDraft(draft.id) }, modifier = Modifier.height(48.dp)) {
                                        Text("Reject", color = GateCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        } else {
            // Riya 9:16 Reels & Shorts Converter (Real Media3 Transformer crop & export)
            var reelTitle by remember { mutableStateOf("Viral 9:16 Reel") }
            var clipStartSec by remember { mutableStateOf("0") }
            var clipEndSec by remember(pickedVideoDurationMs) {
                mutableStateOf(((pickedVideoDurationMs / 1000L).coerceIn(5L, 59L)).toString())
            }
            var reelSubtitles by remember { mutableStateOf("Wait for the twist!\nComment PRIYA for full setup.") }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonPink.copy(alpha = 0.6f)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Riya 9:16 Shorts & Reels Converter", style = MaterialTheme.typography.titleMedium, color = NeonPink)
                            Text(
                                "Long video se best segment cut karein aur real 720x1280 (9:16) vertical MP4 + .srt subtitles export karein.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Button(
                                onClick = {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPink, contentColor = CosmicVoid)
                            ) {
                                Icon(Icons.Rounded.VideoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (pickedVideoUri == null) "Pick Long Video" else "Change Video (${pickedVideoDurationMs / 1000}s)")
                            }
                            OutlinedTextField(value = reelTitle, onValueChange = { reelTitle = it }, label = { Text("Reel Title") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = clipStartSec,
                                    onValueChange = { clipStartSec = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Highlight Start (s)") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = clipEndSec,
                                    onValueChange = { clipEndSec = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Highlight End (s)") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = reelSubtitles,
                                onValueChange = { reelSubtitles = it },
                                label = { Text("Reel Subtitles (.srt)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            when (val st = videoExportState) {
                                is VideoExportState.Processing -> {
                                    Text(st.label, color = NeonPink)
                                    LinearProgressIndicator(progress = { st.percent / 100f }, modifier = Modifier.fillMaxWidth())
                                    OutlinedButton(onClick = onCancelVideoExport, modifier = Modifier.height(48.dp)) {
                                        Text("Cancel", color = GateCrimson)
                                    }
                                }
                                is VideoExportState.Completed -> {
                                    Text("Reel ready (${st.fileSizeKb} KB): ${File(st.outputPath).name}", color = EmeraldOnline)
                                    Button(onClick = { onShareFile(st.outputPath, "video/mp4") }, modifier = Modifier.height(48.dp)) {
                                        Icon(Icons.Rounded.Share, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share 9:16 Reel MP4")
                                    }
                                }
                                is VideoExportState.Failed -> Text("Reel Error: ${st.message}", color = GateCrimson)
                                VideoExportState.Idle -> Unit
                            }

                            Button(
                                onClick = {
                                    val sMs = (clipStartSec.toLongOrNull() ?: 0L) * 1000L
                                    val eMs = (clipEndSec.toLongOrNull() ?: 30L) * 1000L
                                    onStartReelExport(reelTitle, sMs, eMs, reelSubtitles)
                                },
                                enabled = pickedVideoUri != null && videoExportState !is VideoExportState.Processing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("convert_reel_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CosmicVoid)
                            ) {
                                Icon(Icons.Rounded.MovieFilter, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Convert to 9:16 Vertical Reel")
                            }
                        }
                    }
                }

                val reelProjects = mediaProjects.filter { it.projectType == "SHORT_REEL" }
                items(reelProjects, key = { it.id }) { proj ->
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(proj.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(proj.details, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            OutlinedButton(onClick = { onShareFile(proj.filePath, "video/mp4") }, modifier = Modifier.height(48.dp)) {
                                Text("Share")
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

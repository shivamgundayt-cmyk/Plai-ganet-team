package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.data.YouTubeChannelStats
import com.example.data.YouTubeCommentItem
import com.example.data.YouTubeContentPackage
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
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun YouTubeScreen(
    settings: UserSettings,
    isLiveGeminiConnected: Boolean,
    ytLoading: Boolean,
    ytStats: YouTubeChannelStats?,
    ytComments: List<YouTubeCommentItem>,
    ytError: String?,
    ytGeneratedPackage: YouTubeContentPackage?,
    socialDrafts: List<SocialDraftEntity>,
    pickedVideoUri: Uri?,
    pickedVideoDurationMs: Long,
    videoExportState: VideoExportState,
    lastThumbnailPath: String?,
    mediaProjects: List<MediaProjectEntity>,
    onRefreshYouTube: () -> Unit,
    onGenerateYouTubeContent: (String) -> Unit,
    onApproveDraft: (SocialDraftEntity) -> Unit,
    onRejectDraft: (Long) -> Unit,
    onPickVideo: (Uri?) -> Unit,
    onStartVideoExport: (String, Long, Long, Boolean, Boolean, String) -> Unit,
    onCancelVideoExport: () -> Unit,
    onCreateThumbnail: (String, String, String) -> Unit,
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
                Text("YOUTUBE DEPARTMENT", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("Aarohi • Meera (Video) • Kiara (Thumbnails)", style = MaterialTheme.typography.bodyMedium, color = GateCrimson)
            }
            OutlinedButton(
                onClick = onRefreshYouTube,
                enabled = !ytLoading,
                modifier = Modifier.height(48.dp),
                border = BorderStroke(1.dp, GateCrimson)
            ) {
                if (ytLoading) CircularProgressIndicator(Modifier.size(18.dp), color = GateCrimson)
                else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Sync YouTube", tint = GateCrimson)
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
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Aarohi • Channel") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Meera • Video") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Kiara • Thumb") })
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedTab) {
            0 -> {
                var topicInput by remember { mutableStateOf("") }
                val ytDrafts = socialDrafts.filter { it.platform == "YOUTUBE" && it.status == TaskStatus.AWAITING_APPROVAL.name }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        if (settings.youtubeAccessToken.isBlank()) {
                            NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = AmberWarning.copy(alpha = 0.6f)) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("YouTube Data API Token Required", style = MaterialTheme.typography.titleMedium, color = AmberWarning)
                                    Text(
                                        "Live subscribers, views aur comments fetch karne ke liye Settings mein YouTube OAuth Access Token add karein.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = onOpenSettings, modifier = Modifier.height(48.dp)) {
                                        Text("Configure in Settings")
                                    }
                                }
                            }
                        } else if (ytError != null) {
                            NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = GateCrimson) {
                                Text("YouTube Error: $ytError", color = GateCrimson, modifier = Modifier.padding(14.dp))
                            }
                        } else if (ytStats != null) {
                            NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = GateCrimson.copy(alpha = 0.6f)) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(ytStats.channelTitle, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        StatChip("Subscribers", ytStats.subscriberCount)
                                        StatChip("Views", ytStats.viewCount)
                                        StatChip("Videos", ytStats.videoCount)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        NeonCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Aarohi Script, Title & Tags Studio", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                OutlinedTextField(
                                    value = topicInput,
                                    onValueChange = { topicInput = it },
                                    label = { Text("Video Topic (Hindi / English)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onGenerateYouTubeContent(topicInput) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("generate_yt_script_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = GateCrimson)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Generate Title, Script & Tags")
                                }
                                ytGeneratedPackage?.let { pkg ->
                                    Text(pkg.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(pkg.script, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    Text("Tags: ${pkg.tags.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                            }
                        }
                    }

                    if (ytComments.isNotEmpty()) {
                        item { Text("Live Channel Comments", style = MaterialTheme.typography.titleMedium, color = TextPrimary) }
                        items(ytComments.take(6), key = { it.commentId }) { c ->
                            NeonCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${c.authorName} • ${c.likeCount} likes", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                    Text(c.text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }
                        }
                    }

                    if (ytDrafts.isNotEmpty()) {
                        item { Text("Pending Reply Approvals", style = MaterialTheme.typography.titleMedium, color = AmberWarning) }
                        items(ytDrafts, key = { it.id }) { draft ->
                            NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = AmberWarning.copy(alpha = 0.5f)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Reply to ${draft.targetAuthor}", style = MaterialTheme.typography.labelSmall, color = AmberWarning)
                                    Text("\"${draft.originalText}\"", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Prepared: ${draft.proposedReply}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onApproveDraft(draft) },
                                            modifier = Modifier.height(48.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline, contentColor = CosmicVoid)
                                        ) { Text("Approve") }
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
            }

            1 -> {
                // Meera Real Video Editor (Media3 Transformer)
                var title by remember { mutableStateOf("YouTube Video Edit") }
                var trimStartSec by remember { mutableStateOf("0") }
                var trimEndSec by remember(pickedVideoDurationMs) {
                    mutableStateOf(((pickedVideoDurationMs / 1000L).coerceAtLeast(10L)).toString())
                }
                var removeAudio by remember { mutableStateOf(false) }
                var subtitleLines by remember { mutableStateOf("Namaste doston!\nAaj ka topic bahut special hai.") }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonCyan.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Meera Real Video Editor (Media3 Transformer)", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                Button(
                                    onClick = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pick_video_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonViolet)
                                ) {
                                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (pickedVideoUri == null) "Pick Video (Photo Picker)" else "Change Selected Video")
                                }
                                if (pickedVideoUri != null) {
                                    Text(
                                        text = "Selected Duration: ${pickedVideoDurationMs / 1000}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldOnline
                                    )
                                }
                                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = trimStartSec,
                                        onValueChange = { trimStartSec = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Start (sec)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = trimEndSec,
                                        onValueChange = { trimEndSec = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("End (sec)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = removeAudio, onCheckedChange = { removeAudio = it })
                                    Text("Mute / Strip original audio", color = TextPrimary)
                                }
                                OutlinedTextField(
                                    value = subtitleLines,
                                    onValueChange = { subtitleLines = it },
                                    label = { Text("Subtitle Lines (exports .srt file)") },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                when (val st = videoExportState) {
                                    is VideoExportState.Processing -> {
                                        Text(st.label, color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                                        LinearProgressIndicator(progress = { st.percent / 100f }, modifier = Modifier.fillMaxWidth())
                                        OutlinedButton(onClick = onCancelVideoExport, modifier = Modifier.height(48.dp)) {
                                            Text("Cancel Export", color = GateCrimson)
                                        }
                                    }
                                    is VideoExportState.Completed -> {
                                        Text(
                                            "Exported ${st.fileSizeKb} KB MP4: ${File(st.outputPath).name}",
                                            color = EmeraldOnline,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Button(
                                            onClick = { onShareFile(st.outputPath, "video/mp4") },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Share Exported MP4")
                                        }
                                    }
                                    is VideoExportState.Failed -> {
                                        Text("Export Error: ${st.message}", color = GateCrimson)
                                    }
                                    VideoExportState.Idle -> Unit
                                }

                                Button(
                                    onClick = {
                                        val sMs = (trimStartSec.toLongOrNull() ?: 0L) * 1000L
                                        val eMs = (trimEndSec.toLongOrNull() ?: 0L) * 1000L
                                        onStartVideoExport(title, sMs, eMs, false, removeAudio, subtitleLines)
                                    },
                                    enabled = pickedVideoUri != null && videoExportState !is VideoExportState.Processing,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("export_video_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CosmicVoid)
                                ) {
                                    Icon(Icons.Rounded.MovieCreation, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Export 720p MP4 + SRT")
                                }
                            }
                        }
                    }

                    val videoProjects = mediaProjects.filter { it.projectType == "VIDEO_EDIT" }
                    items(videoProjects, key = { it.id }) { proj ->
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
                                Button(onClick = { onShareFile(proj.filePath, "video/mp4") }, modifier = Modifier.height(48.dp)) {
                                    Icon(Icons.Rounded.PlayCircle, contentDescription = "Share/Open", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }

            else -> {
                // Kiara Thumbnail Studio
                var thumbTopic by remember { mutableStateOf("") }
                var thumbHeadline by remember { mutableStateOf("") }
                var thumbStyle by remember { mutableStateOf("CYBER NEON TECH") }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = AmberWarning.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Kiara 16:9 Thumbnail Designer", style = MaterialTheme.typography.titleMedium, color = AmberWarning)
                                Text(
                                    "1280x720 high-contrast PNG thumbnails with bold readable text and brand neon accents.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                OutlinedTextField(
                                    value = thumbTopic,
                                    onValueChange = { thumbTopic = it },
                                    label = { Text("Video Topic") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = thumbHeadline,
                                    onValueChange = { thumbHeadline = it },
                                    label = { Text("Bold Thumbnail Headline (3-5 words)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = thumbStyle,
                                    onValueChange = { thumbStyle = it },
                                    label = { Text("Brand Badge / Style Label") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onCreateThumbnail(thumbTopic, thumbHeadline, thumbStyle) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("generate_thumbnail_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = CosmicVoid)
                                ) {
                                    Icon(Icons.Rounded.Brush, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Design & Save 16:9 PNG Thumbnail")
                                }

                                lastThumbnailPath?.let { path ->
                                    val file = File(path)
                                    if (file.exists()) {
                                        Image(
                                            painter = rememberAsyncImagePainter(file),
                                            contentDescription = "Generated Thumbnail Preview",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                        )
                                        OutlinedButton(
                                            onClick = { onShareFile(path, "image/png") },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Share PNG Thumbnail")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val thumbs = mediaProjects.filter { it.projectType == "THUMBNAIL" }
                    items(thumbs, key = { it.id }) { proj ->
                        NeonCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(proj.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(proj.details, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                                }
                                OutlinedButton(onClick = { onShareFile(proj.filePath, "image/png") }, modifier = Modifier.height(48.dp)) {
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
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = NeonCyan)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

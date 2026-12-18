package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CapturedNotification
import com.example.model.DeviceTelemetry
import com.example.ui.components.NeonCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun PhoneControlScreen(
    telemetry: DeviceTelemetry,
    notifications: List<CapturedNotification>,
    notificationAccessEnabled: Boolean,
    hasMicPermission: Boolean,
    isRecordingAudio: Boolean,
    lastRecordingPath: String?,
    showRecordingApprovalDialog: Boolean,
    onRefreshTelemetry: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenInstagram: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenMusicApp: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onSetAlarm: (Int, Int, String) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onRequestRecordingApproval: () -> Unit,
    onConfirmStartRecording: () -> Unit,
    onDismissRecordingDialog: () -> Unit,
    onStopRecording: () -> Unit,
    onShareFile: (String, String) -> Unit
) {
    var alarmHour by remember { mutableStateOf("7") }
    var alarmMinute by remember { mutableStateOf("30") }
    var alarmLabel by remember { mutableStateOf("Priya AI Morning Brief") }
    var pickedMediaUriText by remember { mutableStateOf<String?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedMediaUriText = uri?.toString() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("PHONE CONTROL", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text("Nisha • Authorized Android Device Automation", style = MaterialTheme.typography.bodyMedium, color = NeonBlue)
                }
                IconButton(onClick = onRefreshTelemetry) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh device telemetry", tint = NeonCyan)
                }
            }
        }

        // Live Device Telemetry
        item {
            NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonBlue.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (telemetry.batteryPercent > 20) EmeraldOnline else GateCrimson
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Battery: ${telemetry.batteryPercent}%", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (telemetry.isCharging) "Charging • ${telemetry.networkLabel}" else "Discharging • ${telemetry.networkLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Text(
                        text = if (telemetry.isMusicActive) "Audio Active" else "Audio Idle",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (telemetry.isMusicActive) NeonCyan else TextMuted
                    )
                }
            }
        }

        // App Launchers
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Quick App Launchers", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenYouTube,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("phone_open_youtube"),
                            colors = ButtonDefaults.buttonColors(containerColor = GateCrimson)
                        ) { Text("YouTube") }
                        Button(
                            onClick = onOpenInstagram,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("phone_open_instagram"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPink, contentColor = CosmicVoid)
                        ) { Text("Instagram") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenCamera,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Camera")
                        }
                        OutlinedButton(
                            onClick = onOpenMusicApp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Music App")
                        }
                    }
                }
            }
        }

        // Media Playback Controls
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("MediaSession Playback Control", style = MaterialTheme.typography.titleMedium, color = NeonViolet)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onMediaPrev) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", tint = TextPrimary)
                        }
                        Button(
                            onClick = onMediaPlayPause,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonViolet)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play / Pause")
                        }
                        IconButton(onClick = onMediaNext) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", tint = TextPrimary)
                        }
                    }
                }
            }
        }

        // Alarm & Reminder
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Alarm & Reminder (AlarmClock API)", style = MaterialTheme.typography.titleMedium, color = AmberWarning)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = alarmHour,
                            onValueChange = { alarmHour = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Hour (0-23)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = alarmMinute,
                            onValueChange = { alarmMinute = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Minute") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = alarmLabel,
                        onValueChange = { alarmLabel = it },
                        label = { Text("Reminder Label") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSetAlarm(
                                alarmHour.toIntOrNull() ?: 9,
                                alarmMinute.toIntOrNull() ?: 0,
                                alarmLabel
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberWarning, contentColor = CosmicVoid)
                    ) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Set Alarm / Reminder")
                    }
                }
            }
        }

        // Authorized Audio Recording
        item {
            NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = GateCrimson.copy(alpha = 0.55f)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Authorized Audio Recorder (MediaRecorder)", style = MaterialTheme.typography.titleMedium, color = GateCrimson)
                    Text(
                        "Sensitive action: Recording start karne se pehle microphone permission aur explicit confirmation zaroori hai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    if (!hasMicPermission) {
                        Button(
                            onClick = onRequestMicPermission,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GateCrimson)
                        ) { Text("Grant Microphone Permission") }
                    } else if (isRecordingAudio) {
                        Button(
                            onClick = onStopRecording,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GateCrimson)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Stop & Save Recording")
                        }
                    } else {
                        Button(
                            onClick = onRequestRecordingApproval,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_recording_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CosmicVoid)
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Authorized Recording")
                        }
                    }
                    lastRecordingPath?.let { path ->
                        val file = File(path)
                        if (file.exists()) {
                            OutlinedButton(
                                onClick = { onShareFile(path, "audio/mp4") },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Share Recording (${file.name})")
                            }
                        }
                    }
                }
            }
        }

        // Photo Picker Media / File Access
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Media & File Picker (Zero-Permission Photo Picker)", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                    OutlinedButton(
                        onClick = {
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pick Photo or Video")
                    }
                    pickedMediaUriText?.let {
                        Text("Selected: $it", style = MaterialTheme.typography.bodyMedium, color = EmeraldOnline)
                    }
                }
            }
        }

        // Notifications Reader
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notification Reader", style = MaterialTheme.typography.titleMedium, color = NeonBlue)
                        Text(
                            text = if (notificationAccessEnabled) "Permission Active" else "Not Enabled",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (notificationAccessEnabled) EmeraldOnline else AmberWarning
                        )
                    }
                    if (!notificationAccessEnabled) {
                        OutlinedButton(
                            onClick = onOpenNotificationSettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enable Notification Access in Settings")
                        }
                    } else if (notifications.isEmpty()) {
                        Text("Koi active notification abhi captured nahi hai.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }
            }
        }

        items(notifications, key = { it.id }) { notif ->
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(notif.appName, style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    Text(notif.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(notif.text, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showRecordingApprovalDialog) {
        AlertDialog(
            onDismissRequest = onDismissRecordingDialog,
            title = { Text("Authorize Audio Recording?") },
            text = {
                Text("Nisha aapke microphone se audio recording start karne wali hai. Confirm karein jab aap ready hon.")
            },
            confirmButton = {
                Button(onClick = onConfirmStartRecording) { Text("Authorize & Start") }
            },
            dismissButton = {
                TextButton(onClick = onDismissRecordingDialog) { Text("Cancel") }
            }
        )
    }
}

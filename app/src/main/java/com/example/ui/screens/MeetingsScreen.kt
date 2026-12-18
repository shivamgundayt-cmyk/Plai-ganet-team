package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.model.ChatMessageEntity
import com.example.model.PriyaTeamRegistry
import com.example.ui.components.NeonCard
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MeetingsScreen(
    meetingMessages: List<ChatMessageEntity>,
    isMeetingRunning: Boolean,
    activeSpeakerId: String?,
    onStartMeeting: () -> Unit,
    onStopMeeting: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text("CENTRAL TEAM MEETINGS", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text(
            "Priya aur sabhi 7 AI department leads apni alag-alag female voice mein ek ke baad ek report deti hain.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onStartMeeting,
                enabled = !isMeetingRunning,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("start_meeting_button"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonViolet)
            ) {
                if (isMeetingRunning) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = TextPrimary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    val speakerName = activeSpeakerId?.let { PriyaTeamRegistry.byId(it).name } ?: "Team"
                    Text("SPEAKING: ${speakerName.uppercase()}")
                } else {
                    Icon(Icons.Rounded.Groups, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("START TEAM MEETING")
                }
            }
            if (isMeetingRunning) {
                OutlinedButton(
                    onClick = onStopMeeting,
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("stop_meeting_button"),
                    border = BorderStroke(1.dp, GateCrimson)
                ) {
                    Icon(Icons.Rounded.StopCircle, contentDescription = "Stop meeting", tint = GateCrimson)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("STOP", color = GateCrimson)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (meetingMessages.isEmpty()) {
                item {
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Meeting Room Ready", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "START TEAM MEETING dabayein — Priya, Aarohi, Meera, Kiara, Anaya, Riya, Sana aur Nisha sab apni alag voice mein bolengi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            items(meetingMessages, key = { it.id }) { msg ->
                val agent = PriyaTeamRegistry.byId(msg.senderId)
                val isSpeakingNow = isMeetingRunning && activeSpeakerId == agent.id
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isSpeakingNow) NeonCyan else agent.accentColor.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Image(
                            painter = painterResource(id = agent.avatarRes),
                            contentDescription = agent.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(if (isSpeakingNow) 2.5.dp else 1.5.dp, if (isSpeakingNow) NeonCyan else agent.accentColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelLarge, color = agent.accentColor)
                                if (isSpeakingNow) {
                                    Surface(
                                        color = NeonCyan.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Speaking", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "${agent.voiceProfileName} (${agent.pitchMultiplier}x)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(msg.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

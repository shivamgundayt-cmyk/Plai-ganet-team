package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MeetingsScreen(
    meetingMessages: List<ChatMessageEntity>,
    isMeetingRunning: Boolean,
    onStartMeeting: () -> Unit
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
            "Priya sabhi 7 AI department leads se live status meeting leti hai.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onStartMeeting,
            enabled = !isMeetingRunning,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("start_meeting_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NeonViolet)
        ) {
            if (isMeetingRunning) {
                CircularProgressIndicator(Modifier.size(20.dp), color = TextPrimary)
                Spacer(modifier = Modifier.width(10.dp))
                Text("MEETING IN PROGRESS...")
            } else {
                Icon(Icons.Rounded.Groups, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SABHI TEAM MEMBERS KI MEETING START KARO")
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
                                "Upar button dabayein ya Priya se bolein: \"Priya, sabko meeting mein bulao.\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            items(meetingMessages, key = { it.id }) { msg ->
                val agent = PriyaTeamRegistry.byId(msg.senderId)
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = agent.accentColor.copy(alpha = 0.55f)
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
                                .border(1.5.dp, agent.accentColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(msg.senderName, style = MaterialTheme.typography.labelLarge, color = agent.accentColor)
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

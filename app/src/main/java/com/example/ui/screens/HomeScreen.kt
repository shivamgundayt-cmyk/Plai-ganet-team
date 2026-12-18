package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AvatarState
import com.example.model.ChatMessageEntity
import com.example.model.DeviceTelemetry
import com.example.model.PersonalityMode
import com.example.model.PriyaTeamRegistry
import com.example.model.UserSettings
import com.example.ui.components.AnimatedPriyaAvatar
import com.example.ui.components.NeonCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    settings: UserSettings,
    telemetry: DeviceTelemetry,
    avatarState: AvatarState,
    rmsLevel: Float,
    partialTranscript: String,
    hasMicPermission: Boolean,
    isLiveGeminiConnected: Boolean,
    messages: List<ChatMessageEntity>,
    onRequestMicPermission: () -> Unit,
    onPowerVoiceClick: () -> Unit,
    onStopVoiceClick: () -> Unit,
    onToggleContinuousVoice: () -> Unit,
    onSelectPersonality: (PersonalityMode) -> Unit,
    onSendCommand: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    var commandText by remember { mutableStateOf("") }
    val priyaAvatar = if (settings.personalityMode == PersonalityMode.SAVAGE) {
        R.drawable.img_avatar_priya_savage
    } else {
        R.drawable.img_avatar_priya
    }

    val suggestedCommands = remember {
        listOf(
            "Priya, sabhi team members ko bulao",
            "Priya, aaj ki complete report do",
            "Priya, battery kitni hai?",
            "Priya, YouTube kholo",
            "Priya, editor ko bolo video improve kare",
            "Priya, Instagram par aaj kya hua?"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(CosmicVoid, Color(0xFF100E24), CosmicVoid)
                )
            )
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Top Header: PRIYA AI, Online indicator, Personality selector, Settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "${settings.assistantName.uppercase()} AI",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (telemetry.isOnline) EmeraldOnline else AmberWarning)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (telemetry.isOnline) "Online • ${telemetry.networkLabel}" else "Offline Mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (telemetry.isOnline) EmeraldOnline else AmberWarning
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("personality_pill_button"),
                    onClick = {
                        val next = when (settings.personalityMode) {
                            PersonalityMode.SWEET -> PersonalityMode.SPICY
                            PersonalityMode.SPICY -> PersonalityMode.SAVAGE
                            PersonalityMode.SAVAGE -> PersonalityMode.SWEET
                        }
                        onSelectPersonality(next)
                    },
                    shape = RoundedCornerShape(24.dp),
                    color = settings.personalityMode.accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, settings.personalityMode.accent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = settings.personalityMode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = settings.personalityMode.accent
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Open Settings",
                        tint = TextPrimary
                    )
                }
            }
        }

        AnimatedVisibility(visible = !hasMicPermission) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                color = GateCrimson.copy(alpha = 0.15f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GateCrimson)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.MicOff, contentDescription = null, tint = GateCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Voice commands ke liye Microphone permission zaroori hai.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                    Button(
                        onClick = onRequestMicPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = GateCrimson),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Allow Mic")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        SampleAiNoticeBanner(
            isLiveGeminiConnected = isLiveGeminiConnected,
            onOpenSettings = onOpenSettings
        )

        // Center Hero Avatar & Conversation Feed
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedPriyaAvatar(
                        avatarRes = priyaAvatar,
                        avatarState = avatarState,
                        rmsLevel = rmsLevel,
                        size = 188.dp,
                        accentPrimary = NeonViolet,
                        accentSecondary = NeonCyan
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val statusText = when (avatarState) {
                        AvatarState.STANDBY -> "STANDBY • READY FOR ${settings.userName.uppercase()}"
                        AvatarState.LISTENING -> "LISTENING... ${partialTranscript.ifBlank { "Boliye ${settings.userName}" }}"
                        AvatarState.THINKING -> "COORDINATING AI TEAM..."
                        AvatarState.SPEAKING -> "PRIYA SPEAKING..."
                    }
                    val statusColor = when (avatarState) {
                        AvatarState.STANDBY -> NeonViolet
                        AvatarState.LISTENING -> NeonCyan
                        AvatarState.THINKING -> AmberWarning
                        AvatarState.SPEAKING -> NeonPink
                    }

                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "\"Namaste ${settings.userName}! Main ${settings.assistantName} hoon—aaj team ko kya order dein?\"",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestedCommands.forEach { cmd ->
                        FilterChip(
                            selected = false,
                            onClick = { onSendCommand(cmd) },
                            label = {
                                Text(cmd, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CosmicSurfaceHigh
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = NeonCyan.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }

            items(messages.takeLast(12), key = { it.id }) { msg ->
                val isUser = msg.senderId == "shivam"
                val agent = PriyaTeamRegistry.byId(msg.senderId)
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isUser) NeonBlue.copy(alpha = 0.5f) else agent.accentColor.copy(alpha = 0.5f),
                    containerColor = if (isUser) CosmicSurfaceHigh else CosmicSurface
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = msg.senderName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUser) NeonBlue else agent.accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = msg.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Voice Control Dock & Power Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterChip(
                    selected = settings.continuousVoiceMode,
                    onClick = onToggleContinuousVoice,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(if (settings.continuousVoiceMode) "Continuous ON" else "Continuous")
                    }
                )

                // Large circular glowing Power / Voice button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    if (avatarState == AvatarState.LISTENING) NeonCyan else NeonViolet,
                                    NeonPink.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .border(2.dp, NeonCyan, CircleShape)
                        .clickable { onPowerVoiceClick() }
                        .testTag("power_voice_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (avatarState == AvatarState.LISTENING) Icons.Rounded.Mic else Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Activate Priya Voice",
                        tint = TextPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                OutlinedStopButton(
                    enabled = avatarState == AvatarState.LISTENING || avatarState == AvatarState.SPEAKING || settings.continuousVoiceMode,
                    onClick = onStopVoiceClick
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    placeholder = { Text("Hindi / Hinglish command likhein...", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_command_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CosmicBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (commandText.isNotBlank()) {
                            onSendCommand(commandText)
                            commandText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NeonViolet)
                        .testTag("home_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send command",
                        tint = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun OutlinedStopButton(enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = if (enabled) GateCrimson.copy(alpha = 0.2f) else CosmicSurface,
        border = BorderStroke(1.dp, if (enabled) GateCrimson else CosmicBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.StopCircle,
                contentDescription = "Mute or Stop voice",
                tint = if (enabled) GateCrimson else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Stop",
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) GateCrimson else TextSecondary
            )
        }
    }
}

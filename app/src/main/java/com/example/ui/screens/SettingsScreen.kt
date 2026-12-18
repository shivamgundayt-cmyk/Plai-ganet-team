package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.PersonalityMode
import com.example.model.UserSettings
import com.example.model.VoiceLanguage
import com.example.ui.components.NeonCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: UserSettings,
    availableVoices: List<String>,
    hasMicPermission: Boolean,
    notificationAccessEnabled: Boolean,
    isLiveGeminiConnected: Boolean,
    onRequestMicPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onSaveSettings: (UserSettings) -> Unit,
    onLockSession: () -> Unit
) {
    var userName by remember(settings.userName) { mutableStateOf(settings.userName) }
    var assistantName by remember(settings.assistantName) { mutableStateOf(settings.assistantName) }
    var personality by remember(settings.personalityMode) { mutableStateOf(settings.personalityMode) }
    var language by remember(settings.voiceLanguage) { mutableStateOf(settings.voiceLanguage) }
    var pitch by remember(settings.voicePitch) { mutableFloatStateOf(settings.voicePitch) }
    var rate by remember(settings.speechRate) { mutableFloatStateOf(settings.speechRate) }
    var selectedVoice by remember(settings.selectedVoiceName) { mutableStateOf(settings.selectedVoiceName) }
    var continuousVoice by remember(settings.continuousVoiceMode) { mutableStateOf(settings.continuousVoiceMode) }
    var haptics by remember(settings.hapticPulses) { mutableStateOf(settings.hapticPulses) }
    var purchaseUrl by remember(settings.purchaseWebsiteUrl) { mutableStateOf(settings.purchaseWebsiteUrl) }
    var keyEndpoint by remember(settings.keyValidationEndpointUrl) { mutableStateOf(settings.keyValidationEndpointUrl) }
    var ytToken by remember(settings.youtubeAccessToken) { mutableStateOf(settings.youtubeAccessToken) }
    var ytChannelId by remember(settings.youtubeChannelId) { mutableStateOf(settings.youtubeChannelId) }
    var igToken by remember(settings.instagramAccessToken) { mutableStateOf(settings.instagramAccessToken) }
    var igAccountId by remember(settings.instagramAccountId) { mutableStateOf(settings.instagramAccountId) }
    var geminiApiKey by remember(settings.geminiApiKey) { mutableStateOf(settings.geminiApiKey) }
    var showGeminiKey by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text("PERSONALITY & SETTINGS", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                "Customize Priya's Personality, Female Hindi Voice, Permissions & Social APIs",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            SampleAiNoticeBanner(isLiveGeminiConnected = isLiveGeminiConnected)
        }

        // Personality Modes: SWEET, SPICY, SAVAGE
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI Personality Mode", style = MaterialTheme.typography.titleMedium, color = NeonPink)
                    PersonalityMode.entries.forEach { mode ->
                        val selected = personality == mode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { personality = mode }
                                .testTag("personality_card_${mode.name}"),
                            color = if (selected) mode.accent.copy(alpha = 0.16f) else CosmicSurfaceHigh,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) mode.accent else CosmicSurfaceHigh)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(mode.label, style = MaterialTheme.typography.labelLarge, color = mode.accent)
                                    Text(mode.badgeHindi, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(mode.tagline, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Voice Customization
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Female Voice & Language Customization", style = MaterialTheme.typography.titleMedium, color = NeonCyan)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VoiceLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = language == lang,
                                onClick = { language = lang },
                                label = { Text(lang.label) }
                            )
                        }
                    }

                    Text("Voice Pitch: ${String.format("%.2f", pitch)}x", color = TextPrimary)
                    Slider(
                        value = pitch,
                        onValueChange = { pitch = it },
                        valueRange = 0.6f..1.6f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Speech Rate: ${String.format("%.2f", rate)}x", color = TextPrimary)
                    Slider(
                        value = rate,
                        onValueChange = { rate = it },
                        valueRange = 0.6f..1.6f,
                        colors = SliderDefaults.colors(thumbColor = NeonPink, activeTrackColor = NeonPink)
                    )

                    if (availableVoices.isNotEmpty()) {
                        Text("Installed Female/Regional Voices:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedVoice.isBlank(),
                                onClick = { selectedVoice = "" },
                                label = { Text("Auto Female") }
                            )
                            availableVoices.take(8).forEach { vName ->
                                FilterChip(
                                    selected = selectedVoice == vName,
                                    onClick = { selectedVoice = vName },
                                    label = { Text(vName.takeLast(18)) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Continuous Voice Mode", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Clear listening indicator & Stop button on Home", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        Switch(checked = continuousVoice, onCheckedChange = { continuousVoice = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Haptic Pulses", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Subtle vibration feedback on voice triggers", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        Switch(checked = haptics, onCheckedChange = { haptics = it })
                    }
                }
            }
        }

        // Permissions & Identity
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Identity & Permissions", style = MaterialTheme.typography.titleMedium, color = NeonViolet)
                    OutlinedTextField(value = userName, onValueChange = { userName = it }, label = { Text("Owner Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = assistantName, onValueChange = { assistantName = it }, label = { Text("AI Assistant Name") }, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onRequestMicPermission,
                            enabled = !hasMicPermission,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (hasMicPermission) "Mic Granted" else "Allow Mic", color = if (hasMicPermission) EmeraldOnline else GateCrimson)
                        }
                        OutlinedButton(
                            onClick = onOpenNotificationSettings,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(
                                if (notificationAccessEnabled) "Notifications ON" else "Enable Notifications",
                                color = if (notificationAccessEnabled) EmeraldOnline else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Gemini API Key & Social Backend Config
        item {
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gemini AI Brain & Social APIs", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                    Text(
                        text = if (isLiveGeminiConnected) "Gemini 2.5 Flash: Live & Connected"
                        else "Apni Gemini API Key niche field mein paste karein aur SAVE SETTINGS dabayein (ya AI Studio Secrets panel mein GEMINI_API_KEY set karein).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isLiveGeminiConnected) EmeraldOnline else TextSecondary
                    )
                    OutlinedTextField(
                        value = geminiApiKey,
                        onValueChange = { geminiApiKey = it },
                        label = { Text("Gemini API Key (AIza...)") },
                        placeholder = { Text("Yahan apni Gemini API Key paste karein") },
                        visualTransformation = if (showGeminiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showGeminiKey = !showGeminiKey }) {
                                Icon(
                                    imageVector = if (showGeminiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showGeminiKey) "Hide key" else "Show key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemini_api_key_input"),
                        singleLine = true
                    )
                    OutlinedTextField(value = ytToken, onValueChange = { ytToken = it }, label = { Text("YouTube OAuth Access Token") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = ytChannelId, onValueChange = { ytChannelId = it }, label = { Text("YouTube Channel ID (Optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = igToken, onValueChange = { igToken = it }, label = { Text("Instagram Graph API Access Token") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = igAccountId, onValueChange = { igAccountId = it }, label = { Text("Instagram Business Account ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = purchaseUrl, onValueChange = { purchaseUrl = it }, label = { Text("Official Key Purchase Website URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = keyEndpoint, onValueChange = { keyEndpoint = it }, label = { Text("Remote Key Validation Endpoint URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            }
        }

        item {
            Button(
                onClick = {
                    onSaveSettings(
                        settings.copy(
                            userName = userName.ifBlank { "Shivam" },
                            assistantName = assistantName.ifBlank { "Priya" },
                            personalityMode = personality,
                            voiceLanguage = language,
                            voicePitch = pitch,
                            speechRate = rate,
                            selectedVoiceName = selectedVoice,
                            continuousVoiceMode = continuousVoice,
                            hapticPulses = haptics,
                            purchaseWebsiteUrl = purchaseUrl.trim(),
                            keyValidationEndpointUrl = keyEndpoint.trim(),
                            youtubeAccessToken = ytToken.trim(),
                            youtubeChannelId = ytChannelId.trim(),
                            instagramAccessToken = igToken.trim(),
                            instagramAccountId = igAccountId.trim(),
                            geminiApiKey = geminiApiKey.trim()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_settings_button"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonViolet)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SAVE SETTINGS")
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onLockSession,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                border = BorderStroke(1.dp, GateCrimson)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = GateCrimson)
                Spacer(modifier = Modifier.width(8.dp))
                Text("LOCK APP / RETURN TO ACCESS KEY GATE", color = GateCrimson)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

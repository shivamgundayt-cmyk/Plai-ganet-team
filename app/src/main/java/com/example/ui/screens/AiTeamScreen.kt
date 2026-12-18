package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.WebResearchSummary
import com.example.model.AgentConfigEntity
import com.example.model.AiAgentProfile
import com.example.model.ChatMessageEntity
import com.example.model.PriyaTeamRegistry
import com.example.ui.components.NeonCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTeamScreen(
    agentConfigs: Map<String, AgentConfigEntity>,
    selectedAgentId: String,
    selectedAgentMessages: List<ChatMessageEntity>,
    isLiveGeminiConnected: Boolean,
    activeSpeakerId: String?,
    researchLoading: Boolean,
    researchResults: List<WebResearchSummary>,
    researchBrief: String?,
    onSelectAgent: (String) -> Unit,
    onSendDirectMessage: (AiAgentProfile, String) -> Unit,
    onSubmitCoaching: (AiAgentProfile, String, String) -> Unit,
    onRunResearch: (String) -> Unit,
    onTestAgentVoice: (AiAgentProfile) -> Unit,
    onOpenSettings: () -> Unit
) {
    var openedAgent by remember { mutableStateOf<AiAgentProfile?>(null) }
    var showResearchSheet by remember { mutableStateOf(false) }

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
                Text("AI TEAM & COACHING", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    "Fictional AI Characters • Unique Voices & Guidelines",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            OutlinedButton(
                onClick = { showResearchSheet = true },
                modifier = Modifier.height(48.dp),
                border = BorderStroke(1.dp, EmeraldOnline)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sana Web", color = EmeraldOnline)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        SampleAiNoticeBanner(
            isLiveGeminiConnected = isLiveGeminiConnected,
            onOpenSettings = onOpenSettings
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(PriyaTeamRegistry.allAgents, key = { it.id }) { agent ->
                val cfg = agentConfigs[agent.id]
                val score = cfg?.qualityScore ?: 92
                val isSpeakingNow = activeSpeakerId == agent.id
                NeonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectAgent(agent.id)
                            openedAgent = agent
                        }
                        .testTag("agent_card_${agent.id}"),
                    borderColor = if (isSpeakingNow) NeonCyan else agent.accentColor.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = agent.avatarRes),
                            contentDescription = "${agent.name} Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, if (isSpeakingNow) NeonCyan else agent.accentColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${agent.name} • ${agent.roleTitle}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    color = agent.accentColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isSpeakingNow) "Speaking..." else "$score% Quality",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSpeakingNow) NeonCyan else agent.accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = agent.personalitySummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${agent.voiceProfileName} • ${agent.pitchMultiplier}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                }
                                IconButton(
                                    onClick = { onTestAgentVoice(agent) },
                                    modifier = Modifier.testTag("test_voice_${agent.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "Test ${agent.name} voice",
                                        tint = if (isSpeakingNow) EmeraldOnline else NeonCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    openedAgent?.let { agent ->
        val cfg = agentConfigs[agent.id]
        var activeTab by remember { mutableIntStateOf(0) }
        var chatInput by remember { mutableStateOf("") }
        var complaintInput by remember { mutableStateOf("") }
        var guidelineInput by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { openedAgent = null },
            containerColor = CosmicSurfaceHigh,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Image(
                            painter = painterResource(id = agent.avatarRes),
                            contentDescription = agent.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, agent.accentColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(agent.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(agent.roleTitle, style = MaterialTheme.typography.bodyMedium, color = agent.accentColor)
                        }
                    }
                    OutlinedButton(
                        onClick = { onTestAgentVoice(agent) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Voice", color = NeonCyan)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                TabRow(selectedTabIndex = activeTab, containerColor = CosmicSurfaceHigh) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("1-on-1 Chat") })
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Training & Rules") })
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (activeTab == 0) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedAgentMessages.isEmpty()) {
                            item {
                                Text(
                                    text = "${agent.name} se Hindi/Hinglish mein seedha kaam bolein.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                        items(selectedAgentMessages, key = { it.id }) { msg ->
                            NeonCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = agent.accentColor)
                                    Text(msg.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("${agent.name} ko task dein...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    onSendDirectMessage(agent, chatInput)
                                    chatInput = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(NeonViolet)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = TextPrimary)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Active Persistent Guidelines:", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                        NeonCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = cfg?.guidelinesText ?: agent.defaultGuidelines.joinToString("\n"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        OutlinedTextField(
                            value = complaintInput,
                            onValueChange = { complaintInput = it },
                            label = { Text("Mistake / Improvement Feedback (e.g. Video cuts slow the)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = guidelineInput,
                            onValueChange = { guidelineInput = it },
                            label = { Text("New Permanent Rule (Optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSubmitCoaching(agent, complaintInput, guidelineInput)
                                complaintInput = ""
                                guidelineInput = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = agent.accentColor)
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("UPDATE AGENT GUIDELINES")
                        }
                        Text(
                            text = "Recent Feedback Log:\n${cfg?.feedbackHistory.orEmpty().take(280)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showResearchSheet) {
        var query by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showResearchSheet = false },
            containerColor = CosmicSurfaceHigh,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("SANA LIVE WEB RESEARCH DESK", style = MaterialTheme.typography.titleLarge, color = EmeraldOnline)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Topic search karein (e.g. Artificial Intelligence)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onRunResearch(query) },
                        enabled = !researchLoading && query.isNotBlank(),
                        modifier = Modifier.height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline, contentColor = CosmicVoid)
                    ) {
                        if (researchLoading) CircularProgressIndicator(Modifier.size(20.dp))
                        else Text("Search")
                    }
                }
                researchBrief?.let { brief ->
                    NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = EmeraldOnline.copy(alpha = 0.5f)) {
                        Text(brief, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.padding(12.dp))
                    }
                }
                researchResults.forEach { item ->
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(item.sourceTitle, style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                            Text(item.summary.take(240), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

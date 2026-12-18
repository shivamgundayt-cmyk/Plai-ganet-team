package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.model.PriyaTeamRegistry
import com.example.model.TaskEntity
import com.example.model.TaskPriority
import com.example.model.TaskStatus
import com.example.ui.components.NeonCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TaskManagerScreen(
    tasks: List<TaskEntity>,
    onCreateTask: (String, String, String, TaskPriority) -> Unit,
    onUpdateStatus: (Long, TaskStatus) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<TaskStatus?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filteredTasks = remember(tasks, selectedFilter) {
        if (selectedFilter == null) tasks
        else tasks.filter { it.status == selectedFilter?.name }
    }

    Scaffold(
        containerColor = CosmicVoid,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = NeonViolet,
                contentColor = TextPrimary,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Assign new task")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("TASK MANAGER", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                "Priya Executive Task Delegation & Approval Queue",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All (${tasks.size})") }
                )
                TaskStatus.entries.forEach { st ->
                    FilterChip(
                        selected = selectedFilter == st,
                        onClick = { selectedFilter = st },
                        label = { Text(st.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredTasks.isEmpty()) {
                    item {
                        NeonCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = NeonCyan)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Koi task pending nahi hai", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "Priya ko voice command dein ya + button se naya department task assign karein.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }

                items(filteredTasks, key = { it.id }) { task ->
                    val agent = PriyaTeamRegistry.byId(task.agentId)
                    val statusEnum = enumValues<TaskStatus>().firstOrNull { it.name == task.status } ?: TaskStatus.PENDING
                    val statusColor = when (statusEnum) {
                        TaskStatus.COMPLETED -> EmeraldOnline
                        TaskStatus.AWAITING_APPROVAL -> AmberWarning
                        TaskStatus.REJECTED -> GateCrimson
                        else -> NeonCyan
                    }

                    NeonCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = statusColor.copy(alpha = 0.45f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = agent.accentColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${agent.name} • ${task.department}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = agent.accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = statusEnum.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(task.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            if (task.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(task.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (statusEnum != TaskStatus.COMPLETED) {
                                        Button(
                                            onClick = { onUpdateStatus(task.id, TaskStatus.COMPLETED) },
                                            modifier = Modifier.height(48.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline, contentColor = CosmicVoid)
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Complete")
                                        }
                                    }
                                    if (statusEnum == TaskStatus.AWAITING_APPROVAL) {
                                        OutlinedButton(
                                            onClick = { onUpdateStatus(task.id, TaskStatus.REJECTED) },
                                            modifier = Modifier.height(48.dp),
                                            border = BorderStroke(1.dp, GateCrimson)
                                        ) {
                                            Text("Reject", color = GateCrimson)
                                        }
                                    }
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete task", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var selectedAgentId by remember { mutableStateOf(PriyaTeamRegistry.ID_AAROHI) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Assign New Team Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Details / Instructions") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Assign To:", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PriyaTeamRegistry.departmentAgents.forEach { ag ->
                            FilterChip(
                                selected = selectedAgentId == ag.id,
                                onClick = { selectedAgentId = ag.id },
                                label = { Text(ag.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateTask(title, desc, selectedAgentId, TaskPriority.MEDIUM)
                            showCreateDialog = false
                        }
                    }
                ) {
                    Text("Assign")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

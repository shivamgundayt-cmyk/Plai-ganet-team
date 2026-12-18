package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.DailyReportEntity
import com.example.ui.components.NeonCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ReportsScreen(
    reports: List<DailyReportEntity>,
    onGenerateReport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text("DAILY REPORT SYSTEM", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text(
            "Priya ki 9-Department Daily Executive Summary",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onGenerateReport,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("generate_report_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CosmicVoid)
        ) {
            Icon(Icons.Rounded.Assessment, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("GENERATE COMPLETE DAILY REPORT")
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (reports.isEmpty()) {
                item {
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Assessment, contentDescription = null, tint = NeonCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Abhi koi report generate nahi hui", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Button dabayein ya Priya ko bolein: \"Priya, aaj ki complete report do.\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            items(reports, key = { it.id }) { report ->
                NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonCyan.copy(alpha = 0.5f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(report.dateLabel, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Text(report.triggerSource, style = MaterialTheme.typography.labelSmall, color = NeonViolet)
                        }
                        ReportRow("1. YouTube Progress", report.youtubeProgress, GateCrimson)
                        ReportRow("2. Video Editing Progress", report.editingProgress, NeonCyan)
                        ReportRow("3. Thumbnail Progress", report.thumbnailProgress, AmberWarning)
                        ReportRow("4. Instagram Progress", report.instagramProgress, NeonPink)
                        ReportRow("5. Reels & Shorts Progress", report.reelsProgress, NeonPink)
                        ReportRow("6. Pending Tasks", report.pendingTasksSummary, AmberWarning)
                        ReportRow("7. Completed Tasks", report.completedTasksSummary, EmeraldOnline)
                        ReportRow("8. Errors & Problems", report.errorsAndProblems, GateCrimson)
                        ReportRow("9. Recommendations", report.recommendations, NeonViolet)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ReportRow(label: String, body: String, accent: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = accent)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}

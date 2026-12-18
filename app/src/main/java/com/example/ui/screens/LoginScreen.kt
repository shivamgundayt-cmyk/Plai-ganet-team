package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AccessKeyRecordEntity
import com.example.model.AccessValidationResult
import com.example.model.UserSettings
import com.example.ui.components.HexagonGateBackground
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GateCrimson
import com.example.ui.theme.GateCrimsonBorder
import com.example.ui.theme.GateCrimsonDeep
import com.example.ui.theme.GateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    settings: UserSettings,
    loginFeedback: AccessValidationResult?,
    isValidating: Boolean,
    issuedKeys: List<AccessKeyRecordEntity>,
    onLoginClick: (String, Boolean) -> Unit,
    onOpenPurchaseWebsite: () -> Unit,
    onIssueKey: (String, Int, (AccessKeyRecordEntity) -> Unit) -> Unit,
    onRenewKey: (String, Int) -> Unit,
    onToggleKeyActive: (String, Boolean) -> Unit,
    onSaveUrls: (String, String) -> Unit
) {
    var accessKeyInput by remember(settings.savedAccessKey) {
        mutableStateOf(settings.savedAccessKey)
    }
    var savePassword by remember(settings.saveAccessKey) {
        mutableStateOf(settings.saveAccessKey)
    }
    var maskKey by remember { mutableStateOf(false) }
    var showPurchasePlansSheet by remember { mutableStateOf(false) }
    var showMoreOptionsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(settings.savedAccessKey) {
        if (accessKeyInput.isBlank() && settings.savedAccessKey.isNotBlank()) {
            accessKeyInput = settings.savedAccessKey
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HexagonGateBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(GateCrimson, GateCrimsonDeep, GateCrimson)),
                            shape = CircleShape
                        )
                        .background(GateSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_art),
                        contentDescription = "Priya AI Crest",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PRIYA AI",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SHIVAM COMMAND • ACCESS KEY GATEWAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = GateCrimson,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = GateSurface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, GateCrimsonBorder.copy(alpha = 0.78f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "AUTHENTICATE ACCESS KEY",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )

                        OutlinedTextField(
                            value = accessKeyInput,
                            onValueChange = { accessKeyInput = it.uppercase() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("access_key_input"),
                            label = { Text("Access Key") },
                            placeholder = { Text("PRIYA-XXXX-XXXX") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = GateCrimson
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { maskKey = !maskKey }) {
                                    Icon(
                                        imageVector = if (maskKey) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = "Toggle key visibility",
                                        tint = TextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (maskKey) PasswordVisualTransformation() else VisualTransformation.None,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GateCrimson,
                                unfocusedBorderColor = GateCrimsonDeep,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = GateCrimson,
                                unfocusedLabelColor = TextSecondary,
                                cursorColor = GateCrimson
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { savePassword = !savePassword }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = savePassword,
                                onCheckedChange = { savePassword = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = GateCrimson,
                                    uncheckedColor = GateCrimsonDeep,
                                    checkmarkColor = TextPrimary
                                )
                            )
                            Text(
                                text = "Save Password / Remember Access Key",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        AnimatedVisibility(visible = loginFeedback != null && !loginFeedback.isValid) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = GateCrimson.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GateCrimson)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = "Error",
                                        tint = GateCrimson
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = loginFeedback?.statusTitle ?: "Wrong Access Key",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GateCrimson
                                        )
                                        Text(
                                            text = loginFeedback?.message.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onLoginClick(accessKeyInput, savePassword) },
                            enabled = !isValidating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GateCrimson,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isValidating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = TextPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("LOGIN", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onOpenPurchaseWebsite()
                                showPurchasePlansSheet = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_key_button"),
                            border = BorderStroke(1.5.dp, GateCrimson),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = GateCrimson)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GENERATE KEY (PURCHASE WEBSITE)", style = MaterialTheme.typography.labelLarge)
                        }

                        TextButton(
                            onClick = { showMoreOptionsSheet = true },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .height(48.dp)
                                .testTag("more_options_button")
                        ) {
                            Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = TextSecondary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("MORE OPTIONS • OWNER KEY CONSOLE", color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showPurchasePlansSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPurchasePlansSheet = false },
            containerColor = GateSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "SHIVAM OFFICIAL SUBSCRIPTION PLANS",
                    style = MaterialTheme.typography.titleLarge,
                    color = GateCrimson
                )
                Text(
                    text = "Website portal: ${settings.purchaseWebsiteUrl}\nPurchase complete karne ke baad apni unique Access Key copy karke LOGIN screen par paste karein.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                PlanRow("Starter 30 Days", "₹299 / month • Voice + Phone Control + Team", "30 Days")
                PlanRow("Creator Pro 90 Days", "₹799 / 3 months • YouTube + IG + Video & Thumbnail Studio", "90 Days")
                PlanRow("Executive Annual", "₹2,499 / year • Priority AI Organization + All Updates", "365 Days")
                Button(
                    onClick = onOpenPurchaseWebsite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GateCrimson)
                ) {
                    Text("OPEN PURCHASE WEBSITE IN BROWSER")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showMoreOptionsSheet) {
        val clipboard = LocalClipboardManager.current
        var websiteInput by remember(settings.purchaseWebsiteUrl) {
            mutableStateOf(settings.purchaseWebsiteUrl)
        }
        var validationEndpointInput by remember(settings.keyValidationEndpointUrl) {
            mutableStateOf(settings.keyValidationEndpointUrl)
        }
        var newlyIssuedMessage by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showMoreOptionsSheet = false },
            containerColor = GateSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = GateCrimson)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MORE OPTIONS & OWNER KEY CONSOLE",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                OutlinedTextField(
                    value = websiteInput,
                    onValueChange = { websiteInput = it },
                    label = { Text("Official Purchase Website URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = validationEndpointInput,
                    onValueChange = { validationEndpointInput = it },
                    label = { Text("Remote Key Validation Endpoint (Optional HTTPS POST)") },
                    placeholder = { Text("https://api.yourdomain.com/validate-key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { onSaveUrls(websiteInput.trim(), validationEndpointInput.trim()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    border = BorderStroke(1.dp, GateCrimson)
                ) {
                    Text("SAVE SERVER & WEBSITE URLS", color = TextPrimary)
                }

                Text(
                    text = "SHIVAM OWNER KEY PROVISIONING",
                    style = MaterialTheme.typography.labelLarge,
                    color = GateCrimson
                )
                Text(
                    text = "Issue, renew, ya revoke subscription keys dynamically (koi hardcoded key app mein stored nahi hai).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onIssueKey("Creator Pro", 30) { record ->
                                accessKeyInput = record.keyCode
                                newlyIssuedMessage = "Issued: ${record.keyCode} (30 Days)"
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GateCrimson)
                    ) {
                        Icon(Icons.Rounded.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ISSUE 30D KEY")
                    }
                    OutlinedButton(
                        onClick = {
                            onIssueKey("Executive Annual", 365) { record ->
                                accessKeyInput = record.keyCode
                                newlyIssuedMessage = "Issued: ${record.keyCode} (365 Days)"
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, GateCrimson)
                    ) {
                        Text("ISSUE 1Y KEY", color = TextPrimary)
                    }
                }

                newlyIssuedMessage?.let { msg ->
                    Text(text = msg, color = EmeraldOnline, style = MaterialTheme.typography.bodyMedium)
                }

                if (issuedKeys.isEmpty()) {
                    Text(
                        text = "Abhi koi subscription key issued nahi hai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                } else {
                    issuedKeys.forEach { record ->
                        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            .format(Date(record.expiresAtMillis))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF1A0E13),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GateCrimsonDeep)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = record.keyCode,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${record.planName} • Exp: $dateStr • ${if (record.active) "Active" else "Revoked"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (record.active) EmeraldOnline else GateCrimson
                                    )
                                }
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(record.keyCode))
                                    accessKeyInput = record.keyCode
                                }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Use key", tint = TextSecondary)
                                }
                                IconButton(onClick = { onRenewKey(record.keyCode, 30) }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Renew 30 days", tint = EmeraldOnline)
                                }
                                TextButton(onClick = { onToggleKeyActive(record.keyCode, !record.active) }) {
                                    Text(if (record.active) "Revoke" else "Enable", color = GateCrimson)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun PlanRow(title: String, desc: String, duration: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF1B0D12),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GateCrimsonDeep)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Text(duration, style = MaterialTheme.typography.labelLarge, color = GateCrimson)
        }
    }
}

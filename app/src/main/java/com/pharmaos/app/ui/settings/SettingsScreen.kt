package com.pharmaos.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pharmaos.app.core.theme.NavyPrimary
import com.pharmaos.app.core.theme.StatusDeliveredFg
import com.pharmaos.app.core.theme.StatusRejectedFg
import com.pharmaos.app.core.theme.SurfaceBackground
import com.pharmaos.app.core.theme.TextMuted
import com.pharmaos.app.core.theme.TextSecondary
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.remote.ConnectionDiagnosticsResult
import com.pharmaos.app.ui.common.ConfirmationDialog
import com.pharmaos.app.ui.common.KeyValueRow
import com.pharmaos.app.ui.common.NoticeBanner
import com.pharmaos.app.ui.common.PharmaCard
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    environment: AppEnvironment,
    baseUrl: String,
    nearExpiryThresholdDays: Int,
    currentUser: UserAccount?,
    isTestingConnection: Boolean,
    connectionDiagnostics: ConnectionDiagnosticsResult?,
    onBack: () -> Unit,
    onChangeEnvironment: (AppEnvironment) -> Unit,
    onSaveBaseUrl: (String) -> Unit,
    onTestConnection: (String) -> Unit,
    onSaveThresholdDays: (Int) -> Unit,
    onResetDemoData: () -> Unit,
    onSwitchDemoRole: () -> Unit,
    onLogout: () -> Unit
) {
    var urlInput by remember(baseUrl) { mutableStateOf(baseUrl) }
    var thresholdFloat by remember(nearExpiryThresholdDays) { mutableFloatStateOf(nearExpiryThresholdDays.toFloat()) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Environment & Server Config") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PharmaCard {
                Text("Execution Environment", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "DEMO uses the local shared seeded repository. LIVE communicates with the Spring Boot /api/pharmaos1/ backend with zero silent fallback. Switching environments clears the active session.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = environment == AppEnvironment.DEMO,
                        onClick = { onChangeEnvironment(AppEnvironment.DEMO) },
                        label = { Text("DEMO Mode") }
                    )
                    FilterChip(
                        selected = environment == AppEnvironment.LIVE,
                        onClick = { onChangeEnvironment(AppEnvironment.LIVE) },
                        label = { Text("LIVE Spring Boot") }
                    )
                }
            }

            if (currentUser != null) {
                PharmaCard {
                    Text(
                        text = if (environment == AppEnvironment.LIVE) "Active LIVE Session" else "Active DEMO Session",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    KeyValueRow("User / Org", currentUser.organizationName)
                    KeyValueRow("Role", currentUser.role.displayName)
                    if (environment == AppEnvironment.LIVE) {
                        KeyValueRow("Backend User ID", currentUser.effectiveLiveId)
                        KeyValueRow("Account Status", currentUser.accountStatus)
                        KeyValueRow("Doc Verification", currentUser.verificationStatus.label)
                    } else {
                        KeyValueRow("Demo Email", currentUser.email)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign Out (${currentUser.effectiveLiveId})")
                    }
                }
            }

            PharmaCard {
                Text("Spring Boot API Base URL (LIVE Mode)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Debug builds allow HTTP cleartext to local development hosts; release builds enforce HTTPS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Server Base URL") },
                    placeholder = { Text("http://10.0.2.2:8080/") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Quick Presets", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AssistChip(
                        onClick = { urlInput = "http://10.0.2.2:8080/" },
                        label = { Text("Emulator (10.0.2.2:8080)") }
                    )
                    AssistChip(
                        onClick = { urlInput = "http://127.0.0.1:8080/" },
                        label = { Text("ADB Reverse (127.0.0.1:8080)") }
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onSaveBaseUrl(urlInput) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save URL")
                    }
                    OutlinedButton(
                        onClick = {
                            onSaveBaseUrl(urlInput)
                            onTestConnection(urlInput)
                        },
                        enabled = !isTestingConnection,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isTestingConnection) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Testing...")
                        } else {
                            Text("Test Connection")
                        }
                    }
                }
                if (connectionDiagnostics != null) {
                    Spacer(Modifier.height(10.dp))
                    val statusColor = if (connectionDiagnostics.reachable) StatusDeliveredFg else StatusRejectedFg
                    NoticeBanner(
                        text = buildString {
                            append(connectionDiagnostics.summary)
                            if (!connectionDiagnostics.guidance.isNullOrBlank()) {
                                append("\n")
                                append(connectionDiagnostics.guidance)
                            }
                        },
                        isWarning = !connectionDiagnostics.reachable
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (connectionDiagnostics.reachable) {
                            "Endpoint reachable (${connectionDiagnostics.latencyMs}ms)"
                        } else {
                            "Server unreachable"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor
                    )
                }
            }

            PharmaCard {
                Text("Near-Expiry Alert Threshold", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Batches expiring within ${thresholdFloat.roundToInt()} days are flagged in inventory near-expiry alerts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Slider(
                    value = thresholdFloat,
                    onValueChange = { thresholdFloat = it },
                    valueRange = 7f..120f
                )
                OutlinedButton(onClick = { onSaveThresholdDays(thresholdFloat.roundToInt()) }) {
                    Text("Apply ${thresholdFloat.roundToInt()}-Day Threshold")
                }
            }

            PharmaCard {
                Text("Demonstration Controls", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(8.dp))
                NoticeBanner(
                    text = "Resetting demo data restores all initial seeded manufacturers, brands, batches, reservations, orders, documents, and complaints (does not affect LIVE server data).",
                    isWarning = false
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSwitchDemoRole,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Switch Demo Role")
                    }
                    Button(
                        onClick = { showResetConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusRejectedFg),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset Demo Data")
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        ConfirmationDialog(
            title = "Reset All Demo Data?",
            message = "This will discard any demo orders, batch additions, cart items, document approvals, and complaint updates made during this session.",
            confirmLabel = "Reset Data",
            isDestructive = true,
            onConfirm = {
                showResetConfirm = false
                onResetDemoData()
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

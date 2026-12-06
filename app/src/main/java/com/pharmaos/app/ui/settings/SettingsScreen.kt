package com.pharmaos.app.ui.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.pharmaos.app.core.theme.StatusRejectedFg
import com.pharmaos.app.core.theme.SurfaceBackground
import com.pharmaos.app.core.theme.TextSecondary
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.ui.common.ConfirmationDialog
import com.pharmaos.app.ui.common.NoticeBanner
import com.pharmaos.app.ui.common.PharmaCard
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    environment: AppEnvironment,
    baseUrl: String,
    nearExpiryThresholdDays: Int,
    currentUser: UserAccount?,
    onBack: () -> Unit,
    onChangeEnvironment: (AppEnvironment) -> Unit,
    onSaveBaseUrl: (String) -> Unit,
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
                title = { Text("Environment & Demo Controls") },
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
                    "DEMO uses the local shared seeded repository. LIVE uses the verified Spring Boot /api/pharmaos1/ endpoints without silent demo fallback.",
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

            PharmaCard {
                Text("Spring Boot API Base URL (LIVE Mode)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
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
                Button(onClick = { onSaveBaseUrl(urlInput) }) {
                    Text("Save Base URL")
                }
            }

            PharmaCard {
                Text("Near-Expiry Alert Threshold (Demo Setting)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Batches expiring within ${thresholdFloat.roundToInt()} days are flagged in Stockist & Manufacturer alerts (demonstration threshold).",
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
                    text = "Resetting demo data restores all initial manufacturers, brands, batches, reservations, orders, documents, and complaints.",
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
                if (currentUser != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign Out (${currentUser.organizationName})")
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

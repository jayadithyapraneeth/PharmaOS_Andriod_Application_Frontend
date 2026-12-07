package com.pharmaos.app.ui.admin

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pharmaos.app.core.theme.NavyPrimary
import com.pharmaos.app.core.theme.StatusRejectedFg
import com.pharmaos.app.core.theme.SurfaceBackground
import com.pharmaos.app.core.theme.TealAccent
import com.pharmaos.app.core.theme.TextMuted
import com.pharmaos.app.core.theme.TextSecondary
import com.pharmaos.app.core.theme.WarningFg
import com.pharmaos.app.core.util.Formatters
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.ComplaintPriority
import com.pharmaos.app.data.model.ComplaintStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.VerificationStatus
import com.pharmaos.app.ui.common.ComplaintStatusChip
import com.pharmaos.app.ui.common.ConfirmationDialog
import com.pharmaos.app.ui.common.DocVerificationChip
import com.pharmaos.app.ui.common.EmptyStateCard
import com.pharmaos.app.ui.common.KeyValueRow
import com.pharmaos.app.ui.common.MetricCard
import com.pharmaos.app.ui.common.NoticeBanner
import com.pharmaos.app.ui.common.PharmaCard
import com.pharmaos.app.ui.common.PriorityChip
import com.pharmaos.app.ui.common.ReasonInputDialog
import com.pharmaos.app.ui.common.SectionHeader

private enum class AdminTab { DASHBOARD, DOCUMENTS, COMPLAINTS, PROFILE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: AdminViewModel,
    onOpenDocumentDetail: (String) -> Unit,
    onOpenComplaintDetail: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(AdminTab.DASHBOARD) }

    LaunchedEffect(environment, baseUrl) {
        if (environment == AppEnvironment.LIVE) {
            viewModel.loadPendingApprovalsLive(baseUrl)
        }
    }

    LaunchedEffect(selectedTab, environment, baseUrl) {
        if (environment == AppEnvironment.LIVE && (selectedTab == AdminTab.DASHBOARD || selectedTab == AdminTab.DOCUMENTS)) {
            viewModel.loadPendingApprovalsLive(baseUrl)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.organizationName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            if (environment == AppEnvironment.LIVE) "Administrator Governance • LIVE" else "Administrator Governance",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                },
                actions = {
                    if (environment == AppEnvironment.LIVE) {
                        IconButton(onClick = { viewModel.loadPendingApprovalsLive(baseUrl) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh LIVE Approvals")
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Environment Config")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == AdminTab.DASHBOARD,
                    onClick = { selectedTab = AdminTab.DASHBOARD },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.DOCUMENTS,
                    onClick = { selectedTab = AdminTab.DOCUMENTS },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Approvals") },
                    label = { Text(if (environment == AppEnvironment.LIVE) "Approvals" else "Documents") }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.COMPLAINTS,
                    onClick = { selectedTab = AdminTab.COMPLAINTS },
                    icon = { Icon(Icons.Default.ReportProblem, contentDescription = "Complaints") },
                    label = { Text("Complaints") }
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.PROFILE,
                    onClick = { selectedTab = AdminTab.PROFILE },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
        ) {
            when (selectedTab) {
                AdminTab.DASHBOARD -> AdminDashboardTab(
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    onRetryLive = { viewModel.loadPendingApprovalsLive(baseUrl) },
                    onGoDocuments = { selectedTab = AdminTab.DOCUMENTS },
                    onGoComplaints = { selectedTab = AdminTab.COMPLAINTS }
                )
                AdminTab.DOCUMENTS -> AdminDocumentsTab(
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    onRetryLive = { viewModel.loadPendingApprovalsLive(baseUrl) },
                    onOpenDocumentDetail = onOpenDocumentDetail
                )
                AdminTab.COMPLAINTS -> AdminComplaintsTab(
                    environment = environment,
                    db = db,
                    onOpenComplaintDetail = onOpenComplaintDetail
                )
                AdminTab.PROFILE -> AdminProfileTab(
                    user = user,
                    environment = environment,
                    onFeedback = onFeedback
                )
            }
        }
    }
}

@Composable
private fun AdminDashboardTab(
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: AdminLiveUiState,
    onRetryLive: () -> Unit,
    onGoDocuments: () -> Unit,
    onGoComplaints: () -> Unit
) {
    if (environment == AppEnvironment.LIVE) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            if (liveUi.errorMessage != null) {
                item {
                    PharmaCard(borderColor = StatusRejectedFg.copy(alpha = 0.5f)) {
                        Text(liveUi.errorMessage, style = MaterialTheme.typography.bodySmall, color = StatusRejectedFg)
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(onClick = onRetryLive) { Text("Retry LIVE Sync") }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Pending Approvals",
                        value = liveUi.pendingApprovals.size.toString(),
                        subtitle = "GET /admin/pending-approvals",
                        accentColor = NavyPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onGoDocuments
                    )
                    MetricCard(
                        title = "Complaints",
                        value = "N/A",
                        subtitle = "Not in LIVE backend yet",
                        accentColor = TextMuted,
                        modifier = Modifier.weight(1f),
                        onClick = onGoComplaints
                    )
                }
            }

            item {
                Button(onClick = onGoDocuments, modifier = Modifier.fillMaxWidth()) {
                    Text("Review Pending Account Approvals")
                }
            }

            item {
                NoticeBanner(
                    text = "LIVE Governance Scope: Account approval, rejection, and document verification status updates are connected to Spring Boot. Complaints queue, audit log listing, and all-user directory queries are not available in LIVE mode yet.",
                    isWarning = false
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
        return
    }

    // DEMO mode
    val activeDocs = db.documents.count { it.status == VerificationStatus.PENDING }
    val pendingComplaints = db.complaints.count {
        it.status == ComplaintStatus.OPEN || it.status == ComplaintStatus.UNDER_REVIEW || it.status == ComplaintStatus.ESCALATED
    }
    val resolvedComplaints = db.complaints.count { it.status == ComplaintStatus.RESOLVED }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(
                    title = "Active Doc Requests",
                    value = activeDocs.toString(),
                    subtitle = "${db.documents.size} total submissions",
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = onGoDocuments
                )
                MetricCard(
                    title = "Pending Complaints",
                    value = pendingComplaints.toString(),
                    subtitle = "$resolvedComplaints resolved",
                    accentColor = WarningFg,
                    modifier = Modifier.weight(1f),
                    onClick = onGoComplaints
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onGoDocuments, modifier = Modifier.weight(1f)) { Text("Review Documents") }
                OutlinedButton(onClick = onGoComplaints, modifier = Modifier.weight(1f)) { Text("Manage Complaints") }
            }
        }

        item { SectionHeader("Recent Administrative Activity") }
        if (db.adminLogs.isEmpty()) {
            item { PharmaCard { Text("No administrative actions logged yet.", style = MaterialTheme.typography.bodySmall) } }
        } else {
            items(db.adminLogs, key = { it.id }) { log ->
                PharmaCard {
                    Text(Formatters.date(log.timestamp), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(Modifier.height(2.dp))
                    Text(log.summary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AdminDocumentsTab(
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: AdminLiveUiState,
    onRetryLive: () -> Unit,
    onOpenDocumentDetail: (String) -> Unit
) {
    if (environment == AppEnvironment.LIVE) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            NoticeBanner(
                text = "Showing LIVE accounts currently in PENDING_VERIFICATION from GET /api/pharmaos1/admin/pending-approvals.",
                isWarning = false
            )
            Spacer(Modifier.height(8.dp))
            when {
                liveUi.isLoading && liveUi.pendingApprovals.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                liveUi.errorMessage != null && liveUi.pendingApprovals.isEmpty() -> {
                    EmptyStateCard(
                        icon = Icons.Default.Description,
                        title = "Failed to Load Approvals",
                        message = liveUi.errorMessage,
                        actionLabel = "Retry",
                        onAction = onRetryLive
                    )
                }
                liveUi.pendingApprovals.isEmpty() -> {
                    EmptyStateCard(
                        icon = Icons.Default.Description,
                        title = "No Pending Approvals",
                        message = "All registered LIVE accounts have already been reviewed.",
                        actionLabel = "Refresh",
                        onAction = onRetryLive
                    )
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(liveUi.pendingApprovals, key = { it.liveUserId ?: it.id }) { doc ->
                        val keyId = doc.liveUserId ?: doc.id
                        PharmaCard(onClick = { onOpenDocumentDetail(keyId) }) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.companyName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    Text("${doc.userRole.displayName} • ID: $keyId", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Spacer(Modifier.width(8.dp))
                                DocVerificationChip(doc.status)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Account: ${doc.accountStatus ?: "PENDING_VERIFICATION"} • Registered ${Formatters.date(doc.submittedAt)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
        return
    }

    // DEMO mode
    var statusFilter by remember { mutableStateOf<VerificationStatus?>(null) }
    val filtered = if (statusFilter == null) db.documents else db.documents.filter { it.status == statusFilter }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All (${db.documents.size})") })
            VerificationStatus.entries.forEach { st ->
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { statusFilter = st },
                    label = { Text("${st.label} (${db.documents.count { it.status == st }})") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            EmptyStateCard(Icons.Default.Description, "No Documents", "No document verification records match this filter.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { doc ->
                    PharmaCard(onClick = { onOpenDocumentDetail(doc.id) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.companyName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                Text("${doc.userRole.displayName} • ${doc.documentType}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Spacer(Modifier.width(8.dp))
                            DocVerificationChip(doc.status)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("License: ${doc.licenseNumber} • Submitted ${Formatters.date(doc.submittedAt)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDocumentDetailScreen(
    docId: String,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()

    if (environment == AppEnvironment.LIVE) {
        LaunchedEffect(environment, baseUrl, docId) {
            if (liveUi.pendingApprovals.isEmpty()) {
                viewModel.loadPendingApprovalsLive(baseUrl)
            }
        }
        val doc = liveUi.pendingApprovals.find { it.liveUserId == docId || it.id == docId }
        var comment by remember(doc?.reviewerComment) { mutableStateOf(doc?.reviewerComment ?: "") }
        var confirmApprove by remember { mutableStateOf(false) }
        var showRejectDialog by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Account Review: $docId") },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
                )
            }
        ) { padding ->
            if (liveUi.isLoading && doc == null) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@Scaffold
            }
            if (doc == null) {
                Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Default.Description,
                        title = "Account Not in Pending Queue",
                        message = liveUi.errorMessage ?: "Account $docId was not found in pending approvals (it may already be approved or rejected).",
                        actionLabel = "Back",
                        onAction = onBack
                    )
                }
                return@Scaffold
            }

            val targetUserId = doc.liveUserId ?: doc.id
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceBackground)
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PharmaCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(doc.companyName, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                        DocVerificationChip(doc.status)
                    }
                    Spacer(Modifier.height(8.dp))
                    KeyValueRow("Backend User ID", targetUserId)
                    KeyValueRow("User Role", doc.userRole.displayName)
                    KeyValueRow("Account Status", doc.accountStatus ?: "PENDING_VERIFICATION")
                    KeyValueRow("Registered At", Formatters.dateTime(doc.submittedAt))
                    if (doc.reviewerComment.isNotBlank()) {
                        KeyValueRow("Reviewer Comment", doc.reviewerComment)
                    }
                }

                NoticeBanner(
                    text = "Uploaded regulatory document files/previews are not available in LIVE mode yet (no backend file storage endpoint).",
                    isWarning = false
                )

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Reviewer Comment / Audit Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                PharmaCard {
                    Text("Update Document Verification Status", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        VerificationStatus.entries.forEach { st ->
                            OutlinedButton(
                                onClick = {
                                    viewModel.updateDocumentStatusLive(baseUrl, targetUserId, st, comment.ifBlank { null }) { res ->
                                        res.fold(
                                            onSuccess = { onFeedback("Document status updated to ${st.name}.", false) },
                                            onFailure = { onFeedback(it.message ?: "Failed", true) }
                                        )
                                    }
                                },
                                enabled = !liveUi.isSubmittingAction,
                                modifier = Modifier.weight(1f)
                            ) { Text(st.label) }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showRejectDialog = true },
                        enabled = !liveUi.isSubmittingAction,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                        modifier = Modifier.weight(1f)
                    ) { Text("Reject Account") }
                    Button(
                        onClick = { confirmApprove = true },
                        enabled = !liveUi.isSubmittingAction,
                        modifier = Modifier.weight(1f)
                    ) { Text("Approve Account") }
                }
            }
        }

        if (confirmApprove && doc != null) {
            val targetUserId = doc.liveUserId ?: doc.id
            ConfirmationDialog(
                title = "Approve LIVE Account $targetUserId?",
                message = "Activates ${doc.companyName} (accountStatus -> ACTIVE, documentVerificationStatus -> APPROVED) on the Spring Boot server.",
                confirmLabel = "Approve Account",
                onConfirm = {
                    confirmApprove = false
                    viewModel.approveUserLive(baseUrl, targetUserId, comment.ifBlank { null }) { res ->
                        res.fold(
                            onSuccess = {
                                onFeedback("Account $targetUserId approved.", false)
                                onBack()
                            },
                            onFailure = { onFeedback(it.message ?: "Approval failed", true) }
                        )
                    }
                },
                onDismiss = { confirmApprove = false }
            )
        }

        if (showRejectDialog && doc != null) {
            val targetUserId = doc.liveUserId ?: doc.id
            ReasonInputDialog(
                title = "Reject LIVE Account $targetUserId",
                message = "Marks this account REJECTED on the server and records reviewer comments.",
                fieldLabel = "Rejection Reason *",
                confirmLabel = "Reject Account",
                requireReason = true,
                onConfirm = { reason ->
                    showRejectDialog = false
                    viewModel.rejectUserLive(baseUrl, targetUserId, reason) { res ->
                        res.fold(
                            onSuccess = {
                                onFeedback("Account $targetUserId rejected.", false)
                                onBack()
                            },
                            onFailure = { onFeedback(it.message ?: "Rejection failed", true) }
                        )
                    }
                },
                onDismiss = { showRejectDialog = false }
            )
        }
        return
    }

    // --- DEMO mode ---
    val doc = db.documents.find { it.id == docId }
    var comment by remember(doc?.reviewerComment) { mutableStateOf(doc?.reviewerComment ?: "") }
    var confirmApprove by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Document $docId") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        if (doc == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                EmptyStateCard(Icons.Default.Description, "Document Not Found", "Record $docId not found.", "Back", onBack)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoticeBanner(
                text = "Demonstration Review: Approving here updates the shared demo state only and does not constitute real regulatory/legal verification.",
                isWarning = true
            )
            PharmaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(doc.companyName, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                    DocVerificationChip(doc.status)
                }
                Spacer(Modifier.height(8.dp))
                KeyValueRow("Submission ID", doc.id)
                KeyValueRow("User Role", doc.userRole.displayName)
                KeyValueRow("Document Type", doc.documentType)
                KeyValueRow("License Number", doc.licenseNumber)
                KeyValueRow("Submitted Date", Formatters.date(doc.submittedAt))
                KeyValueRow("Attachment", doc.attachmentName)
                if (doc.reviewerComment.isNotBlank()) {
                    KeyValueRow("Reviewer Comment", doc.reviewerComment)
                }
            }

            PharmaCard {
                Text("Document Preview Placeholder", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    "File: ${doc.attachmentName}\nSimulated PDF/Image inspection panel (real document storage requires backend upload/S3 integration).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Reviewer Comment / Audit Note") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showRejectDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                    modifier = Modifier.weight(1f)
                ) { Text("Reject") }
                Button(
                    onClick = { confirmApprove = true },
                    modifier = Modifier.weight(1f)
                ) { Text("Approve (Demo)") }
            }
        }
    }

    if (confirmApprove) {
        ConfirmationDialog(
            title = "Approve Document $docId?",
            message = "Marks ${doc?.companyName} as Approved in the shared demo directory (not real legal verification).",
            confirmLabel = "Approve",
            onConfirm = {
                confirmApprove = false
                viewModel.approveDocument(environment, docId, comment.ifBlank { "Approved in Demo Review." }).fold(
                    onSuccess = { onFeedback("Document $docId approved (Demo).", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { confirmApprove = false }
        )
    }

    if (showRejectDialog) {
        ReasonInputDialog(
            title = "Reject Document $docId",
            message = "Provide a regulatory reason for rejecting this submission.",
            fieldLabel = "Rejection Reason *",
            confirmLabel = "Reject Document",
            requireReason = true,
            onConfirm = { reason ->
                showRejectDialog = false
                viewModel.rejectDocument(environment, docId, reason).fold(
                    onSuccess = { onFeedback("Document $docId rejected (Demo).", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showRejectDialog = false }
        )
    }
}

@Composable
private fun AdminComplaintsTab(
    environment: AppEnvironment,
    db: DemoDatabaseState,
    onOpenComplaintDetail: (String) -> Unit
) {
    if (environment == AppEnvironment.LIVE) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            EmptyStateCard(
                icon = Icons.Default.ReportProblem,
                title = "Not Available in LIVE Mode Yet",
                message = "Complaint filing and resolution endpoints are not implemented in the Spring Boot backend. Switch to DEMO mode to inspect sample complaints."
            )
        }
        return
    }

    var statusFilter by remember { mutableStateOf<ComplaintStatus?>(null) }
    val filtered = if (statusFilter == null) db.complaints else db.complaints.filter { it.status == statusFilter }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All (${db.complaints.size})") })
            ComplaintStatus.entries.forEach { st ->
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { statusFilter = st },
                    label = { Text("${st.label} (${db.complaints.count { it.status == st }})") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            EmptyStateCard(Icons.Default.ReportProblem, "No Complaints", "No complaints match this status filter.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { cmp ->
                    PharmaCard(onClick = { onOpenComplaintDetail(cmp.id) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${cmp.id} • ${cmp.category}", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                            ComplaintStatusChip(cmp.status)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(cmp.subject, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${cmp.submittedByName} • ${cmp.relatedOrderId?.let { "Order #$it" } ?: "General"} • ${Formatters.date(cmp.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            PriorityChip(cmp.priority)
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminComplaintDetailScreen(
    complaintId: String,
    environment: AppEnvironment,
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val cmp = if (environment == AppEnvironment.DEMO) db.complaints.find { it.id == complaintId } else null
    var noteInput by remember { mutableStateOf("") }
    var resolveTarget by remember { mutableStateOf<ComplaintStatus?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Complaint $complaintId") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        if (environment == AppEnvironment.LIVE) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Default.ReportProblem,
                    title = "Not Available in LIVE Mode Yet",
                    message = "Complaint endpoints are not implemented in the Spring Boot backend.",
                    actionLabel = "Back",
                    onAction = onBack
                )
            }
            return@Scaffold
        }

        if (cmp == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                EmptyStateCard(Icons.Default.ReportProblem, "Complaint Not Found", "Ticket $complaintId not found.", "Back", onBack)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PharmaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(cmp.id, style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriorityChip(cmp.priority)
                        ComplaintStatusChip(cmp.status)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(cmp.subject, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(cmp.description, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                KeyValueRow("Submitted By", "${cmp.submittedByName} (${cmp.submittedByRole.displayName})")
                KeyValueRow("Category", cmp.category)
                KeyValueRow("Related Order", cmp.relatedOrderId?.let { "#$it" } ?: "None")
                KeyValueRow("Evidence", cmp.evidenceSummary)
                KeyValueRow("Filed Date", Formatters.date(cmp.createdAt))
                cmp.resolutionReason?.let { KeyValueRow("Resolution / Reason", it, valueColor = TealAccent) }
            }

            PharmaCard {
                Text("Priority Level", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComplaintPriority.entries.forEach { p ->
                        FilterChip(
                            selected = cmp.priority == p,
                            onClick = {
                                viewModel.changeComplaintPriority(environment, cmp.id, p).fold(
                                    onSuccess = { onFeedback("Priority updated to ${p.label}.", false) },
                                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                                )
                            },
                            label = { Text(p.label) }
                        )
                    }
                }
            }

            PharmaCard {
                Text("Internal Audit Notes (${cmp.internalNotes.size})", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                if (cmp.internalNotes.isEmpty()) {
                    Text("No internal notes yet.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    cmp.internalNotes.forEach { note ->
                        Text("• $note", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Add Internal Note") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.addComplaintNote(environment, cmp.id, noteInput).fold(
                            onSuccess = {
                                noteInput = ""
                                onFeedback("Internal note added.", false)
                            },
                            onFailure = { onFeedback(it.message ?: "Failed", true) }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Internal Note") }
            }

            PharmaCard {
                Text("Workflow Actions (Demo)", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            viewModel.transitionComplaintStatus(environment, cmp.id, ComplaintStatus.UNDER_REVIEW).fold(
                                onSuccess = { onFeedback("Marked Under Review.", false) },
                                onFailure = { onFeedback(it.message ?: "Failed", true) }
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Under Review") }
                    OutlinedButton(
                        onClick = {
                            viewModel.transitionComplaintStatus(environment, cmp.id, ComplaintStatus.ESCALATED).fold(
                                onSuccess = { onFeedback("Escalated in Demo mode.", false) },
                                onFailure = { onFeedback(it.message ?: "Failed", true) }
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Escalate") }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { resolveTarget = ComplaintStatus.REJECTED },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                        modifier = Modifier.weight(1f)
                    ) { Text("Reject") }
                    Button(
                        onClick = { resolveTarget = ComplaintStatus.RESOLVED },
                        modifier = Modifier.weight(1f)
                    ) { Text("Resolve") }
                }
            }
        }
    }

    resolveTarget?.let { target ->
        ReasonInputDialog(
            title = if (target == ComplaintStatus.RESOLVED) "Resolve Complaint $complaintId" else "Reject Complaint $complaintId",
            message = "Enter an official resolution or rejection explanation for the audit trail.",
            fieldLabel = "Reason / Outcome *",
            confirmLabel = if (target == ComplaintStatus.RESOLVED) "Resolve" else "Reject",
            requireReason = true,
            isDestructive = target == ComplaintStatus.REJECTED,
            onConfirm = { reason ->
                resolveTarget = null
                viewModel.transitionComplaintStatus(environment, complaintId, target, reason).fold(
                    onSuccess = { onFeedback("Complaint $complaintId marked ${target.label}.", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { resolveTarget = null }
        )
    }
}

@Composable
private fun AdminProfileTab(
    user: UserAccount,
    environment: AppEnvironment,
    onFeedback: (String, Boolean) -> Unit
) {
    var showPwdDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PharmaCard {
            Text("Administrator Account", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
            Spacer(Modifier.height(8.dp))
            KeyValueRow("Name", user.fullName)
            KeyValueRow("Department", user.organizationName)
            if (environment == AppEnvironment.LIVE) {
                KeyValueRow("Backend User ID", user.effectiveLiveId)
                KeyValueRow("Account Status", user.accountStatus)
            } else {
                KeyValueRow("Auth Code", user.licenseNumber)
            }
            KeyValueRow("Email", user.email)
            KeyValueRow("Role", user.role.displayName)
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { showPwdDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Password Management")
            }
        }
    }

    if (showPwdDialog) {
        var demoNewPwd by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPwdDialog = false },
            title = { Text("Administrator Password Management") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NoticeBanner(
                        text = if (environment == AppEnvironment.LIVE) {
                            "Password changes are not available in LIVE mode yet (no backend password update endpoint)."
                        } else {
                            "Password rotation is not implemented in LIVE backend. Demo mode validates input locally without persisting real server credentials."
                        },
                        isWarning = true
                    )
                    if (environment == AppEnvironment.DEMO) {
                        OutlinedTextField(
                            value = demoNewPwd,
                            onValueChange = { demoNewPwd = it },
                            label = { Text("Simulated New Password (min 8 chars)") },
                            visualTransformation = PasswordVisualTransformation()
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (environment == AppEnvironment.LIVE) {
                        showPwdDialog = false
                        onFeedback("Password change unavailable in LIVE mode.", true)
                    } else if (demoNewPwd.length < 8) {
                        onFeedback("Demo password must be at least 8 characters.", true)
                    } else {
                        showPwdDialog = false
                        onFeedback("Demo password check passed (not sent to backend).", false)
                    }
                }) { Text(if (environment == AppEnvironment.LIVE) "Close" else "Simulate Update") }
            },
            dismissButton = { OutlinedButton(onClick = { showPwdDialog = false }) { Text("Cancel") } }
        )
    }
}

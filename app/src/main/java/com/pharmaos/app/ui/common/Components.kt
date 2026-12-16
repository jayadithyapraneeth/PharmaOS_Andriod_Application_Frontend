package com.pharmaos.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.pharmaos.app.data.model.OrderLineItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pharmaos.app.core.theme.BorderOutline
import com.pharmaos.app.core.theme.NavyPrimary
import com.pharmaos.app.core.theme.StatusCancelledBg
import com.pharmaos.app.core.theme.StatusCancelledFg
import com.pharmaos.app.core.theme.StatusConfirmedBg
import com.pharmaos.app.core.theme.StatusConfirmedFg
import com.pharmaos.app.core.theme.StatusDeliveredBg
import com.pharmaos.app.core.theme.StatusDeliveredFg
import com.pharmaos.app.core.theme.StatusDispatchedBg
import com.pharmaos.app.core.theme.StatusDispatchedFg
import com.pharmaos.app.core.theme.StatusPendingBg
import com.pharmaos.app.core.theme.StatusPendingFg
import com.pharmaos.app.core.theme.StatusRejectedBg
import com.pharmaos.app.core.theme.StatusRejectedFg
import com.pharmaos.app.core.theme.SurfaceCard
import com.pharmaos.app.core.theme.SurfaceMuted
import com.pharmaos.app.core.theme.TealAccent
import com.pharmaos.app.core.theme.TextMuted
import com.pharmaos.app.core.theme.TextPrimary
import com.pharmaos.app.core.theme.TextSecondary
import com.pharmaos.app.core.theme.WarningBg
import com.pharmaos.app.core.theme.WarningFg
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.ComplaintPriority
import com.pharmaos.app.data.model.ComplaintStatus
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.VerificationStatus

@Composable
fun EnvironmentStatusBar(
    environment: AppEnvironment,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (environment == AppEnvironment.DEMO) Color(0xFFEAF2FA) else Color(0xFFE6F4F1)
    val fgColor = if (environment == AppEnvironment.DEMO) NavyPrimary else TealAccent
    val label = if (environment == AppEnvironment.DEMO) {
        "DEMO MODE • Local Seeded Data (Not Live Server)"
    } else {
        "LIVE MODE • Spring Boot API (/api/pharmaos1)"
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenSettings),
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Environment settings",
                    tint = fgColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Config",
                    style = MaterialTheme.typography.labelSmall,
                    color = fgColor
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fgColor,
            maxLines = 1
        )
    }
}

@Composable
fun OrderStatusChip(status: OrderStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        OrderStatus.PENDING -> StatusPendingBg to StatusPendingFg
        OrderStatus.CONFIRMED -> StatusConfirmedBg to StatusConfirmedFg
        OrderStatus.DISPATCHED -> StatusDispatchedBg to StatusDispatchedFg
        OrderStatus.DELIVERED -> StatusDeliveredBg to StatusDeliveredFg
        OrderStatus.CANCELLED -> StatusCancelledBg to StatusCancelledFg
        OrderStatus.REJECTED -> StatusRejectedBg to StatusRejectedFg
    }
    StatusBadge(text = status.label, bgColor = bg, fgColor = fg, modifier = modifier)
}

@Composable
fun DocVerificationChip(status: VerificationStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        VerificationStatus.PENDING -> StatusPendingBg to StatusPendingFg
        VerificationStatus.APPROVED -> StatusDeliveredBg to StatusDeliveredFg
        VerificationStatus.REJECTED -> StatusRejectedBg to StatusRejectedFg
    }
    StatusBadge(text = status.label, bgColor = bg, fgColor = fg, modifier = modifier)
}

@Composable
fun ComplaintStatusChip(status: ComplaintStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ComplaintStatus.OPEN -> StatusPendingBg to StatusPendingFg
        ComplaintStatus.UNDER_REVIEW -> StatusConfirmedBg to StatusConfirmedFg
        ComplaintStatus.ESCALATED -> WarningBg to WarningFg
        ComplaintStatus.RESOLVED -> StatusDeliveredBg to StatusDeliveredFg
        ComplaintStatus.REJECTED -> StatusRejectedBg to StatusRejectedFg
    }
    StatusBadge(text = status.label, bgColor = bg, fgColor = fg, modifier = modifier)
}

@Composable
fun PriorityChip(priority: ComplaintPriority, modifier: Modifier = Modifier) {
    val (bg, fg) = when (priority) {
        ComplaintPriority.LOW -> StatusCancelledBg to StatusCancelledFg
        ComplaintPriority.MEDIUM -> StatusConfirmedBg to StatusConfirmedFg
        ComplaintPriority.HIGH -> WarningBg to WarningFg
        ComplaintPriority.CRITICAL -> StatusRejectedBg to StatusRejectedFg
    }
    StatusBadge(text = priority.label, bgColor = bg, fgColor = fg, modifier = modifier)
}

@Composable
fun PharmaCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderOutline,
    containerColor: Color = SurfaceCard,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier.fillMaxWidth().clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String? = null,
    accentColor: Color = NavyPrimary,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    PharmaCard(modifier = modifier, onClick = onClick) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(0.44f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = valueColor,
            modifier = Modifier.weight(0.56f)
        )
    }
}

@Composable
fun CopyableAddressBox(
    label: String,
    address: String,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceMuted, RoundedCornerShape(8.dp))
            .border(1.dp, BorderOutline, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(address, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        }
        IconButton(
            onClick = {
                clipboard.setText(AnnotatedString(address))
                onCopied("Address copied to clipboard.")
            }
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy $label",
                tint = NavyPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    PharmaCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun FeedbackBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isError) StatusRejectedBg else StatusDeliveredBg
    val fg = if (isError) StatusRejectedFg else StatusDeliveredFg
    val icon = if (isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = fg,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = fg, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun NoticeBanner(
    text: String,
    isWarning: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bg = if (isWarning) WarningBg else SurfaceMuted
    val fg = if (isWarning) WarningFg else TextSecondary
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isWarning) Icons.Default.WarningAmber else Icons.Default.Info,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(text = text, style = MaterialTheme.typography.bodySmall, color = fg)
        }
    }
}

@Composable
fun PendingAccountBanner(
    accountStatus: String,
    reviewerComments: String?,
    onRefreshStatus: () -> Unit,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    val isRejected = accountStatus.equals("REJECTED", ignoreCase = true)
    val bg = if (isRejected) StatusRejectedBg else WarningBg
    val fg = if (isRejected) StatusRejectedFg else WarningFg
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isRejected) {
                        "Account Rejected ($accountStatus)"
                    } else {
                        "Account Verification Pending ($accountStatus)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = fg
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isRejected) {
                    "Your LIVE account cannot trade or manage inventory."
                } else {
                    "Catalog browsing is available, while creating products, managing batches, and submitting checkout orders require Administrator approval (ACTIVE status)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = fg
            )
            if (!reviewerComments.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Reviewer note: $reviewerComments",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = fg
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onRefreshStatus,
                enabled = !isRefreshing
            ) {
                Text(if (isRefreshing) "Refreshing Status..." else "Refresh Account Status")
            }
        }
    }
}

@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(containerColor = StatusRejectedFg)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ReasonInputDialog(
    title: String,
    message: String,
    fieldLabel: String,
    confirmLabel: String,
    requireReason: Boolean = false,
    isDestructive: Boolean = true,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(message, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        showError = false
                    },
                    label = { Text(fieldLabel) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Please provide a reason before continuing.") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (requireReason && reason.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(reason.trim())
                    }
                },
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(containerColor = StatusRejectedFg)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Line Item Card with Product Navigation Callback
@Composable
fun OrderLineItemRow(
    item: OrderLineItem,
    onNavigateToProduct: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToProduct(item.skuId) }
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = item.productName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(text = "SKU: ${item.skuId}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Text(text = "${item.quantity} units @ ₹${item.unitPrice}", style = MaterialTheme.typography.bodyMedium)
    }
}


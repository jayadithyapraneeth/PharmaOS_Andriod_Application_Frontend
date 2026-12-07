package com.pharmaos.app.ui.manufacturer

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pharmaos.app.core.theme.BorderOutline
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
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.DosageFormOffering
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.remote.dto.BatchResponseDto
import com.pharmaos.app.data.remote.dto.MProductResponseDto
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.ui.common.ConfirmationDialog
import com.pharmaos.app.ui.common.CopyableAddressBox
import com.pharmaos.app.ui.common.DocVerificationChip
import com.pharmaos.app.ui.common.EmptyStateCard
import com.pharmaos.app.ui.common.KeyValueRow
import com.pharmaos.app.ui.common.MetricCard
import com.pharmaos.app.ui.common.NoticeBanner
import com.pharmaos.app.ui.common.OrderStatusChip
import com.pharmaos.app.ui.common.PendingAccountBanner
import com.pharmaos.app.ui.common.PharmaCard
import com.pharmaos.app.ui.common.ReasonInputDialog
import com.pharmaos.app.ui.common.SectionHeader
import java.time.LocalDate

private enum class MfgTab(val label: String) {
    HOME("Home"),
    PRODUCTS("My Products"),
    ORDERS("Orders"),
    PROFILE("Profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManufacturerMainScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    nearExpiryThresholdDays: Int,
    isRefreshingAuth: Boolean,
    onRefreshAccountStatus: () -> Unit,
    viewModel: ManufacturerViewModel,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onUpdateProfile: (UserAccount) -> Unit,
    onOpenSettings: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(MfgTab.HOME) }

    LaunchedEffect(environment, baseUrl, user.effectiveLiveId) {
        if (environment == AppEnvironment.LIVE) {
            viewModel.loadLiveManufacturerData(baseUrl, user.effectiveLiveId)
        }
    }

    LaunchedEffect(selectedTab, environment, baseUrl) {
        if (environment == AppEnvironment.LIVE) {
            viewModel.loadLiveManufacturerData(baseUrl, user.effectiveLiveId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.organizationName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            if (environment == AppEnvironment.LIVE) "Manufacturer Portal • LIVE" else "Manufacturer Portal",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                },
                actions = {
                    if (environment == AppEnvironment.LIVE) {
                        IconButton(onClick = { viewModel.loadLiveManufacturerData(baseUrl, user.effectiveLiveId) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh LIVE data")
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings and Demo Switcher")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == MfgTab.HOME,
                    onClick = { selectedTab = MfgTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == MfgTab.PRODUCTS,
                    onClick = { selectedTab = MfgTab.PRODUCTS },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "My Products") },
                    label = { Text("My Products") }
                )
                NavigationBarItem(
                    selected = selectedTab == MfgTab.ORDERS,
                    onClick = { selectedTab = MfgTab.ORDERS },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Orders") },
                    label = { Text("Orders") }
                )
                NavigationBarItem(
                    selected = selectedTab == MfgTab.PROFILE,
                    onClick = { selectedTab = MfgTab.PROFILE },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == MfgTab.PRODUCTS) {
                FloatingActionButton(
                    onClick = onOpenAddProduct,
                    containerColor = NavyPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Generic Medicine")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
        ) {
            if (environment == AppEnvironment.LIVE && !user.accountStatus.equals("ACTIVE", ignoreCase = true)) {
                PendingAccountBanner(
                    accountStatus = user.accountStatus,
                    reviewerComments = user.reviewerComments,
                    onRefreshStatus = onRefreshAccountStatus,
                    isRefreshing = isRefreshingAuth,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            when (selectedTab) {
                MfgTab.HOME -> ManufacturerHomeTab(
                    user = user,
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    nearExpiryThresholdDays = nearExpiryThresholdDays,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.loadLiveManufacturerData(baseUrl, user.effectiveLiveId) },
                    onGoToProducts = { selectedTab = MfgTab.PRODUCTS },
                    onGoToOrders = { selectedTab = MfgTab.ORDERS },
                    onOpenAddProduct = onOpenAddProduct,
                    onOpenOrderDetail = onOpenOrderDetail
                )
                MfgTab.PRODUCTS -> ManufacturerProductsTab(
                    user = user,
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.loadLiveManufacturerData(baseUrl, user.effectiveLiveId) },
                    onOpenProductDetail = onOpenProductDetail,
                    onOpenAddProduct = onOpenAddProduct
                )
                MfgTab.ORDERS -> ManufacturerOrdersTab(
                    user = user,
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.loadLiveManufacturerData(baseUrl, user.effectiveLiveId) },
                    onOpenOrderDetail = onOpenOrderDetail
                )
                MfgTab.PROFILE -> ManufacturerProfileTab(
                    user = user,
                    environment = environment,
                    onSaveProfile = {
                        onUpdateProfile(it)
                        onFeedback("Manufacturer profile updated (Demo).", false)
                    }
                )
            }
        }
    }
}

@Composable
private fun ManufacturerHomeTab(
    user: UserAccount,
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: ManufacturerLiveUiState,
    nearExpiryThresholdDays: Int,
    viewModel: ManufacturerViewModel,
    onRetryLive: () -> Unit,
    onGoToProducts: () -> Unit,
    onGoToOrders: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenOrderDetail: (String) -> Unit
) {
    val myOrders = if (environment == AppEnvironment.LIVE) {
        liveUi.incomingOrders
    } else {
        viewModel.incomingOrdersFor(user.userId, db)
    }
    val activeOrders = myOrders.filter {
        it.status == OrderStatus.PENDING || it.status == OrderStatus.CONFIRMED || it.status == OrderStatus.DISPATCHED
    }
    val productCount = if (environment == AppEnvironment.LIVE) {
        liveUi.products.size
    } else {
        viewModel.productsFor(user.userId, db).size
    }
    val formCount = if (environment == AppEnvironment.LIVE) {
        liveUi.products.size
    } else {
        viewModel.productsFor(user.userId, db).sumOf { it.forms.size }
    }

    val totalAvailable: Long
    val totalReserved: Long
    val totalPhysical: Long
    if (environment == AppEnvironment.LIVE) {
        totalAvailable = liveUi.inventorySummaries.sumOf { it.availableQuantity }
        totalReserved = liveUi.inventorySummaries.sumOf { it.reservedQuantity }
        totalPhysical = liveUi.inventorySummaries.sumOf { it.physicalQuantity }
    } else {
        val allMySkus = viewModel.productsFor(user.userId, db).flatMap { it.forms.map { f -> f.skuId } }
        totalAvailable = allMySkus.sumOf { db.stockFor(it).availableQuantity.toLong() }
        totalReserved = allMySkus.sumOf { db.stockFor(it).reservedQuantity.toLong() }
        totalPhysical = allMySkus.sumOf { db.stockFor(it).physicalQuantity.toLong() }
    }

    val topOrdered = if (environment == AppEnvironment.LIVE) {
        viewModel.topOrderedGenericsFromOrders(myOrders)
    } else {
        viewModel.topOrderedGenerics(user.userId, db)
    }
    val nearExpiry = if (environment == AppEnvironment.LIVE) {
        viewModel.liveNearExpiryAlerts(nearExpiryThresholdDays)
    } else {
        viewModel.nearExpiryAlerts(user.userId, db, nearExpiryThresholdDays)
    }
    val lowStock: List<Pair<String, Int>> = if (environment == AppEnvironment.LIVE) {
        liveUi.lowStockAlerts.map { (it.productName ?: it.productId) to it.aggregateQuantity.toInt() }
    } else {
        viewModel.lowStockSkuAlerts(user.userId, db)
    }

    if (environment == AppEnvironment.LIVE && liveUi.isLoading && liveUi.products.isEmpty() && myOrders.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        if (environment == AppEnvironment.LIVE && liveUi.errorMessage != null) {
            item {
                PharmaCard(borderColor = StatusRejectedFg.copy(alpha = 0.5f)) {
                    Text(liveUi.errorMessage, style = MaterialTheme.typography.bodySmall, color = StatusRejectedFg)
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = onRetryLive) { Text("Retry LIVE Sync") }
                }
            }
        }

        if (productCount == 0 && myOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Inventory2,
                    title = "No Generic Medicines Listed Yet",
                    message = "This manufacturing unit has no active generic medicine SKUs or incoming brand orders. Register your first generic medicine and initial batch to begin supplying.",
                    actionLabel = "Add Generic Medicine",
                    onAction = onOpenAddProduct
                )
            }
            return@LazyColumn
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(
                    title = "Active Orders Received",
                    value = activeOrders.size.toString(),
                    subtitle = "${myOrders.count { it.status == OrderStatus.PENDING }} pending confirmation",
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = onGoToOrders
                )
                MetricCard(
                    title = "Generic Medicines",
                    value = productCount.toString(),
                    subtitle = "$formCount SKU(s)",
                    accentColor = TealAccent,
                    modifier = Modifier.weight(1f),
                    onClick = onGoToProducts
                )
            }
        }

        item {
            PharmaCard(onClick = onGoToProducts) {
                SectionHeader(title = "Inventory Overview", actionLabel = "Manage Inventory", onActionClick = onGoToProducts)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Available Stock", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(Formatters.quantity(totalAvailable.toInt()), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                    }
                    Column {
                        Text("Physical Batches", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(Formatters.quantity(totalPhysical.toInt()), style = MaterialTheme.typography.titleSmall)
                    }
                    Column {
                        Text("Reserved", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(Formatters.quantity(totalReserved.toInt()), style = MaterialTheme.typography.titleSmall, color = WarningFg)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onOpenAddProduct, modifier = Modifier.weight(1f)) {
                    Text("Add Medicine")
                }
                OutlinedButton(onClick = onGoToOrders, modifier = Modifier.weight(1f)) {
                    Text("View Orders")
                }
            }
        }

        if (nearExpiry.isNotEmpty() || lowStock.isNotEmpty()) {
            item {
                PharmaCard(borderColor = WarningFg.copy(alpha = 0.4f)) {
                    Text(
                        if (environment == AppEnvironment.LIVE) "LIVE Stock & Expiry Alerts" else "Stock & Expiry Alerts (Demo)",
                        style = MaterialTheme.typography.titleSmall,
                        color = WarningFg
                    )
                    Spacer(Modifier.height(6.dp))
                    nearExpiry.forEach { alert ->
                        Text(
                            text = "• Near expiry (${alert.daysRemaining}d): ${alert.batch.productName} • Batch ${alert.batch.batchNumber} (${alert.batch.physicalQuantity} units, exp ${Formatters.date(alert.batch.expiryDate)})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    lowStock.forEach { (skuLabel, qty) ->
                        Text(
                            text = "• Low available stock: $skuLabel — $qty units remaining",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Recent Incoming Brand Orders", actionLabel = "All Orders", onActionClick = onGoToOrders)
        }

        if (myOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "No Incoming Orders",
                    message = "Orders placed by pharmaceutical brands for your generic materials will appear here."
                )
            }
        } else {
            items(myOrders.take(4), key = { it.packageKey }) { order ->
                OrderSummaryCard(order = order, partyLabel = order.buyerName, onClick = { onOpenOrderDetail(order.packageKey) })
            }
        }

        item {
            SectionHeader(title = "Top Ordered Generic Medicines")
        }

        if (topOrdered.isEmpty()) {
            item {
                PharmaCard {
                    Text("No active order volume recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else {
            item {
                PharmaCard {
                    topOrdered.forEachIndexed { idx, item ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = BorderOutline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${idx + 1}. ${item.genericName}", style = MaterialTheme.typography.titleSmall)
                                Text("${item.orderCount} brand order(s)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(Formatters.quantity(item.totalUnitsOrdered), style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ManufacturerProductsTab(
    user: UserAccount,
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: ManufacturerLiveUiState,
    viewModel: ManufacturerViewModel,
    onRetryLive: () -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFormFilter by remember { mutableStateOf("All") }
    var inStockOnly by remember { mutableStateOf(false) }

    if (environment == AppEnvironment.LIVE) {
        val summaryByProduct = remember(liveUi.inventorySummaries) {
            liveUi.inventorySummaries.associateBy { it.productId }
        }
        val availableForms = remember(liveUi.products) {
            listOf("All") + liveUi.products.mapNotNull { it.dosageForm?.takeIf { f -> f.isNotBlank() } }.distinct()
        }
        val filtered = liveUi.products.filter { prod ->
            val matchesQuery = query.isBlank() ||
                prod.productName.contains(query, ignoreCase = true) ||
                prod.productId.contains(query, ignoreCase = true) ||
                (prod.casNumber ?: "").contains(query, ignoreCase = true)
            val matchesForm = selectedFormFilter == "All" ||
                (prod.dosageForm ?: "").equals(selectedFormFilter, ignoreCase = true)
            val avail = summaryByProduct[prod.productId]?.availableQuantity ?: prod.availableQuantity.toLong()
            val matchesStock = !inStockOnly || avail > 0L
            matchesQuery && matchesForm && matchesStock
        }

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text("Search generic name, product ID, or CAS") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableForms.forEach { form ->
                    FilterChip(selected = selectedFormFilter == form, onClick = { selectedFormFilter = form }, label = { Text(form) })
                }
                FilterChip(selected = inStockOnly, onClick = { inStockOnly = !inStockOnly }, label = { Text("In Stock Only") })
            }
            Spacer(Modifier.height(8.dp))

            when {
                liveUi.isLoading && liveUi.products.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                liveUi.errorMessage != null && liveUi.products.isEmpty() -> {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = "Failed to Load Generics",
                        message = liveUi.errorMessage,
                        actionLabel = "Retry",
                        onAction = onRetryLive
                    )
                }
                filtered.isEmpty() -> {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = if (liveUi.products.isEmpty()) "No LIVE Generics Registered" else "No Matching Generics",
                        message = "Add your first generic medicine and initial batch on the server.",
                        actionLabel = "Add Generic Medicine",
                        onAction = onOpenAddProduct
                    )
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(filtered, key = { it.productId }) { product ->
                        val summary = summaryByProduct[product.productId]
                        val availSum = summary?.availableQuantity ?: product.availableQuantity.toLong()
                        val reservedSum = summary?.reservedQuantity ?: 0L
                        PharmaCard(onClick = { onOpenProductDetail(product.productId) }) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.productName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    Text(
                                        "ID: ${product.productId} • CAS ${product.casNumber ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        "${product.dosageForm ?: "-"} • ${product.drugStrength ?: "-"} • ${Formatters.currency(product.unitPrice.toDouble())}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    text = if (availSum > 0) "AVAILABLE" else "OUT OF STOCK",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (availSum > 0) TealAccent else StatusRejectedFg
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("MOQ: ${product.minOrderQuantity}", style = MaterialTheme.typography.bodySmall)
                                Text("Available: $availSum (Reserved: $reservedSum)", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
        return
    }

    // DEMO mode
    val myProducts = viewModel.productsFor(user.userId, db)
    val availableForms = remember(myProducts) {
        listOf("All") + myProducts.flatMap { it.forms.map { f -> f.dosageForm } }.distinct()
    }

    val filtered = myProducts.filter { prod ->
        val matchesQuery = query.isBlank() ||
            prod.genericName.contains(query, ignoreCase = true) ||
            prod.saltComposition.contains(query, ignoreCase = true) ||
            prod.casNumber.contains(query, ignoreCase = true)
        val matchesForm = selectedFormFilter == "All" ||
            prod.forms.any { it.dosageForm.equals(selectedFormFilter, ignoreCase = true) }
        val totalAvail = prod.forms.sumOf { db.stockFor(it.skuId).availableQuantity }
        val matchesStock = !inStockOnly || totalAvail > 0
        matchesQuery && matchesForm && matchesStock
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search generic name, salt, or CAS") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableForms.forEach { form ->
                FilterChip(
                    selected = selectedFormFilter == form,
                    onClick = { selectedFormFilter = form },
                    label = { Text(form) }
                )
            }
            FilterChip(
                selected = inStockOnly,
                onClick = { inStockOnly = !inStockOnly },
                label = { Text("In Stock Only") }
            )
        }
        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.Inventory2,
                title = if (myProducts.isEmpty()) "No Products Registered" else "No Matching Generics",
                message = if (myProducts.isEmpty()) {
                    "Add your first generic medicine and initial batch."
                } else {
                    "Try clearing your search or dosage form filter."
                },
                actionLabel = "Add Generic Medicine",
                onAction = onOpenAddProduct
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.productId }) { product ->
                    val formStocks = product.forms.map { db.stockFor(it.skuId) }
                    val availSum = formStocks.sumOf { it.availableQuantity }
                    val reservedSum = formStocks.sumOf { it.reservedQuantity }
                    PharmaCard(onClick = { onOpenProductDetail(product.productId) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.genericName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                Text(
                                    "${product.saltComposition} • CAS ${product.casNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = if (availSum > 0) "AVAILABLE" else "OUT OF STOCK",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (availSum > 0) TealAccent else StatusRejectedFg
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Dosage forms: ${product.forms.size}", style = MaterialTheme.typography.bodySmall)
                            Text("Available: $availSum units (Reserved: $reservedSum)", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                        }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManufacturerProductDetailScreen(
    productId: String,
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: ManufacturerViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()

    LaunchedEffect(productId, environment, baseUrl) {
        if (environment == AppEnvironment.LIVE) {
            viewModel.loadLiveBatchesForProduct(baseUrl, productId)
        }
    }

    if (environment == AppEnvironment.LIVE) {
        val product: MProductResponseDto? = liveUi.products.find { it.productId == productId }
        val summary = liveUi.inventorySummaries.find { it.productId == productId }
        val isActiveAccount = user.accountStatus.equals("ACTIVE", ignoreCase = true)
        var showEditTerms by remember { mutableStateOf(false) }
        var showAddBatch by remember { mutableStateOf(false) }
        var batchToDelete by remember { mutableStateOf<BatchResponseDto?>(null) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(product?.productName ?: productId) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            if (liveUi.isLoading && product == null) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                return@Scaffold
            }
            if (product == null) {
                Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = "Product Not Found",
                        message = liveUi.errorMessage ?: "Generic medicine $productId not found on server.",
                        actionLabel = "Go Back",
                        onAction = onBack
                    )
                }
                return@Scaffold
            }

            val physical = summary?.physicalQuantity ?: liveUi.productBatches.sumOf { it.recordedQuantity.toLong() }
            val reserved = summary?.reservedQuantity ?: 0L
            val available = summary?.availableQuantity ?: product.availableQuantity.toLong()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceBackground)
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                if (!isActiveAccount) {
                    item {
                        NoticeBanner(
                            text = "Account status is ${user.accountStatus}. Price/MOQ updates and batch management require Admin approval (ACTIVE status).",
                            isWarning = true
                        )
                    }
                }
                item {
                    PharmaCard {
                        Text(product.productName, style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                        Spacer(Modifier.height(4.dp))
                        KeyValueRow("Product ID", product.productId)
                        KeyValueRow("CAS Number", product.casNumber ?: "-")
                        KeyValueRow("Strength & Form", "${product.drugStrength ?: "-"} • ${product.dosageForm ?: "-"}")
                        KeyValueRow("Chemical Grade", product.chemicalGrade ?: "Not specified")
                        KeyValueRow("Purity", product.purityPercentage?.let { "$it%" } ?: "Not specified")
                        KeyValueRow("Lead Time", "${product.leadTimeDays} days")
                        KeyValueRow("Unit Price", Formatters.currency(product.unitPrice.toDouble()))
                        KeyValueRow("MOQ", "${product.minOrderQuantity} units")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Physical: $physical", style = MaterialTheme.typography.bodySmall)
                            Text("Reserved: $reserved", style = MaterialTheme.typography.bodySmall, color = WarningFg)
                            Text("Available: $available", style = MaterialTheme.typography.labelLarge, color = TealAccent)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showEditTerms = true },
                                enabled = isActiveAccount && !liveUi.isSubmittingAction,
                                modifier = Modifier.weight(1f)
                            ) { Text("Edit Price / MOQ") }
                            Button(
                                onClick = { showAddBatch = true },
                                enabled = isActiveAccount && !liveUi.isSubmittingAction,
                                modifier = Modifier.weight(1f)
                            ) { Text("Add Batch") }
                        }
                    }
                }

                item { SectionHeader("Server Batch Inventory (${liveUi.productBatches.size})") }
                if (liveUi.productBatches.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Inventory2,
                            title = "No Batches Recorded",
                            message = "Add a batch to allocate available bulk stock.",
                            actionLabel = if (isActiveAccount) "Add Batch" else null,
                            onAction = if (isActiveAccount) { { showAddBatch = true } } else null
                        )
                    }
                } else {
                    items(
                        liveUi.productBatches,
                        key = { "${it.productId}_${it.batchNumber}_${it.unregisteredManufacturerName}" }
                    ) { batch ->
                        PharmaCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Batch ${batch.batchNumber}", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Expiry: ${Formatters.date(batch.expiryDate)} • Source: ${batch.unregisteredManufacturerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text("Recorded Qty: ${batch.recordedQuantity} units", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                                }
                                IconButton(
                                    onClick = { batchToDelete = batch },
                                    enabled = isActiveAccount && !liveUi.isSubmittingAction
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove batch", tint = StatusRejectedFg)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }

        if (showEditTerms && product != null) {
            var priceText by remember { mutableStateOf(product.unitPrice.toPlainString()) }
            var moqText by remember { mutableStateOf(product.minOrderQuantity.toString()) }
            var err by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { showEditTerms = false },
                title = { Text("Update Terms (LIVE)") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = priceText, onValueChange = { priceText = it; err = null }, label = { Text("Unit Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(value = moqText, onValueChange = { moqText = it.filter(Char::isDigit); err = null }, label = { Text("MOQ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        if (err != null) Text(err!!, color = StatusRejectedFg, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val p = priceText.toDoubleOrNull() ?: 0.0
                            val m = moqText.toIntOrNull() ?: 0
                            viewModel.patchManufacturerProductLive(
                                baseUrl = baseUrl,
                                manufacturerId = user.effectiveLiveId,
                                product = product,
                                newPrice = p,
                                newMoq = m
                            ) { res ->
                                res.fold(
                                    onSuccess = {
                                        showEditTerms = false
                                        onFeedback("Updated LIVE price and MOQ.", false)
                                    },
                                    onFailure = { err = it.message ?: "Update failed" }
                                )
                            }
                        },
                        enabled = !liveUi.isSubmittingAction
                    ) { Text("Save") }
                },
                dismissButton = { OutlinedButton(onClick = { showEditTerms = false }) { Text("Cancel") } }
            )
        }

        if (showAddBatch && product != null) {
            AddBatchDialog(
                productLabel = "${product.productName} (Mfg date validated locally; server stores expiry date)",
                onDismiss = { showAddBatch = false },
                onAdd = { batchNum, _, exp, qty ->
                    viewModel.addManufacturerBatchLive(
                        baseUrl = baseUrl,
                        manufacturerId = user.effectiveLiveId,
                        productId = product.productId,
                        batchNumber = batchNum,
                        expiryDate = exp,
                        quantity = qty
                    ) { res ->
                        res.fold(
                            onSuccess = {
                                showAddBatch = false
                                onFeedback("Batch $batchNum added on server.", false)
                            },
                            onFailure = { onFeedback(it.message ?: "Batch addition failed", true) }
                        )
                    }
                }
            )
        }

        batchToDelete?.let { batch ->
            ConfirmationDialog(
                title = "Remove Batch ${batch.batchNumber}?",
                message = "Deletes ${batch.recordedQuantity} units on the server unless required to cover active reservations.",
                confirmLabel = "Remove Batch",
                isDestructive = true,
                onConfirm = {
                    batchToDelete = null
                    viewModel.removeBatchLive(
                        baseUrl = baseUrl,
                        manufacturerId = user.effectiveLiveId,
                        productId = batch.productId,
                        batchNumber = batch.batchNumber,
                        unregisteredManufacturerName = batch.unregisteredManufacturerName
                    ) { res ->
                        res.fold(
                            onSuccess = { onFeedback("Batch ${batch.batchNumber} removed.", false) },
                            onFailure = { onFeedback(it.message ?: "Cannot remove batch", true) }
                        )
                    }
                },
                onDismiss = { batchToDelete = null }
            )
        }
        return
    }

    // --- DEMO mode ---
    val product = db.manufacturerProducts.find { it.productId == productId }
    var priceEditForm by remember { mutableStateOf<DosageFormOffering?>(null) }
    var addBatchForm by remember { mutableStateOf<DosageFormOffering?>(null) }
    var batchToDelete by remember { mutableStateOf<BatchRecord?>(null) }
    var showAddFormDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product?.genericName ?: "Generic Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (product == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Default.Inventory2,
                    title = "Product Not Found",
                    message = "This generic medicine record is not available.",
                    actionLabel = "Go Back",
                    onAction = onBack
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item {
                PharmaCard {
                    Text(product.genericName, style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    Spacer(Modifier.height(4.dp))
                    KeyValueRow("Salt Composition", product.saltComposition)
                    KeyValueRow("CAS Number", product.casNumber)
                    KeyValueRow("Chemical Grade", product.chemicalGrade ?: "Not available yet")
                    KeyValueRow("Purity", product.purityPercentage?.let { "$it%" } ?: "Not available yet")
                    KeyValueRow("Lead Time", product.leadTimeDays?.let { "$it days" } ?: "Not available yet")
                    KeyValueRow("Certificates", product.regulatoryCertificates.joinToString().ifBlank { "None" })
                }
            }

            item {
                SectionHeader(
                    title = "Dosage Forms & Form-Specific Batches",
                    actionLabel = "+ Add Form",
                    onActionClick = { showAddFormDialog = true }
                )
            }

            items(product.forms, key = { it.skuId }) { form ->
                val stock = db.stockFor(form.skuId)
                val formBatches = db.batches.filter { it.skuId == form.skuId }.sortedBy { it.expiryDate }

                PharmaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${form.dosageForm} • ${form.strength}", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                            Text("SKU: ${form.skuId} • MOQ: ${form.minOrderQuantity}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Text(Formatters.currency(form.unitPrice), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Physical: ${stock.physicalQuantity}", style = MaterialTheme.typography.bodySmall)
                        Text("Reserved: ${stock.reservedQuantity}", style = MaterialTheme.typography.bodySmall, color = WarningFg)
                        Text("Available: ${stock.availableQuantity}", style = MaterialTheme.typography.labelMedium, color = TealAccent)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { priceEditForm = form }, modifier = Modifier.weight(1f)) {
                            Text("Edit Price")
                        }
                        Button(onClick = { addBatchForm = form }, modifier = Modifier.weight(1f)) {
                            Text("Add Batch")
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Batches (${formBatches.size})", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                    if (formBatches.isEmpty()) {
                        Text("No batches recorded for this dosage form.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    } else {
                        formBatches.forEach { batch ->
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = BorderOutline)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Batch ${batch.batchNumber}", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Mfg: ${Formatters.date(batch.manufacturingDate)} • Exp: ${Formatters.date(batch.expiryDate)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text("Physical Qty: ${batch.physicalQuantity} units", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                                }
                                IconButton(onClick = { batchToDelete = batch }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove batch ${batch.batchNumber}", tint = StatusRejectedFg)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    priceEditForm?.let { form ->
        EditPriceDialog(
            title = "Edit Price (${form.dosageForm})",
            initialPrice = form.unitPrice,
            onDismiss = { priceEditForm = null },
            onSave = { newPrice ->
                val res = viewModel.updateUnitPrice(environment, productId, form.skuId, newPrice)
                res.fold(
                    onSuccess = {
                        priceEditForm = null
                        onFeedback("Unit price updated to ${Formatters.currency(newPrice)}. Stock was unchanged.", false)
                    },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            }
        )
    }

    addBatchForm?.let { form ->
        AddBatchDialog(
            productLabel = "${product?.genericName} (${form.dosageForm} ${form.strength})",
            onDismiss = { addBatchForm = null },
            onAdd = { batchNum, mfg, exp, qty ->
                val res = viewModel.addBatch(
                    env = environment,
                    owner = user,
                    skuId = form.skuId,
                    productName = "${product?.genericName} ${form.strength} (${form.dosageForm})",
                    batchNumber = batchNum,
                    manufacturingDate = mfg,
                    expiryDate = exp,
                    quantity = qty
                )
                res.fold(
                    onSuccess = {
                        addBatchForm = null
                        onFeedback("Batch $batchNum added (+$qty physical units).", false)
                    },
                    onFailure = { onFeedback(it.message ?: "Validation failed", true) }
                )
            }
        )
    }

    batchToDelete?.let { batch ->
        ConfirmationDialog(
            title = "Remove Batch ${batch.batchNumber}?",
            message = "This will permanently delete ${batch.physicalQuantity} physical units from demo inventory. Batches required to cover active reservations cannot be removed.",
            confirmLabel = "Remove Batch",
            isDestructive = true,
            onConfirm = {
                val res = viewModel.removeBatch(environment, batch.batchId)
                batchToDelete = null
                res.fold(
                    onSuccess = { onFeedback("Batch ${batch.batchNumber} removed.", false) },
                    onFailure = { onFeedback(it.message ?: "Cannot remove batch.", true) }
                )
            },
            onDismiss = { batchToDelete = null }
        )
    }

    if (showAddFormDialog) {
        AddDosageFormDialog(
            onDismiss = { showAddFormDialog = false },
            onAdd = { formName, strength, price, moq ->
                val res = viewModel.addDosageForm(environment, productId, formName, strength, price, moq)
                res.fold(
                    onSuccess = {
                        showAddFormDialog = false
                        onFeedback("Added $formName ($strength). Add a batch to make stock available.", false)
                    },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGenericMedicineWizardScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: ManufacturerViewModel,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val liveUi by viewModel.liveState.collectAsState()
    val isLiveActive = environment != AppEnvironment.LIVE || user.accountStatus.equals("ACTIVE", ignoreCase = true)

    var step by rememberSaveable { mutableIntStateOf(1) }
    var productId by rememberSaveable { mutableStateOf("MPROD_${System.currentTimeMillis() % 100000}") }
    var productCreatedOnServer by rememberSaveable { mutableStateOf(false) }
    var genericName by rememberSaveable { mutableStateOf("") }
    var casNumber by rememberSaveable { mutableStateOf("") }
    var chemicalGrade by rememberSaveable { mutableStateOf("IP / USP") }
    var purityText by rememberSaveable { mutableStateOf("99.5") }
    var leadTimeText by rememberSaveable { mutableStateOf("5") }
    var saltComposition by rememberSaveable { mutableStateOf("") }
    var dosageForm by rememberSaveable { mutableStateOf("Tablet") }
    var strength by rememberSaveable { mutableStateOf("") }
    var unitPriceText by rememberSaveable { mutableStateOf("") }
    var moqText by rememberSaveable { mutableStateOf("25") }
    var batchNumber by rememberSaveable { mutableStateOf("") }
    var mfgDate by rememberSaveable { mutableStateOf(LocalDate.now().minusDays(10).toString()) }
    var expDate by rememberSaveable { mutableStateOf(LocalDate.now().plusYears(2).toString()) }
    var qtyText by rememberSaveable { mutableStateOf("100") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register Generic Medicine (Step $step/6)") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LinearProgressIndicator(progress = { step / 6f }, modifier = Modifier.fillMaxWidth())

            NoticeBanner(
                text = if (environment == AppEnvironment.LIVE) {
                    "LIVE Mode executes 2 sequential requests: POST /products/manufacturer then POST /inventory/batches. Manufacturing date is validated locally as reference only."
                } else {
                    "Product registration + first batch are handled as one logical operation in Demo mode."
                },
                isWarning = false
            )
            if (environment == AppEnvironment.LIVE && !isLiveActive) {
                NoticeBanner(
                    text = "Your account status is ${user.accountStatus}. Submission requires Admin approval (ACTIVE status).",
                    isWarning = true
                )
            }
            if (productCreatedOnServer) {
                NoticeBanner(
                    text = "Product '$productId' is already saved on the server. Tapping below will retry adding the first batch only.",
                    isWarning = true
                )
            }

            when (step) {
                1 -> {
                    Text("Step 1: Generic Medicine Information", style = MaterialTheme.typography.titleMedium)
                    if (environment == AppEnvironment.LIVE) {
                        OutlinedTextField(
                            value = productId,
                            onValueChange = { productId = it },
                            enabled = !productCreatedOnServer,
                            label = { Text("Product ID *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(value = genericName, onValueChange = { genericName = it }, label = { Text("Generic Medicine Name *") }, placeholder = { Text("e.g., Ibuprofen") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = casNumber, onValueChange = { casNumber = it }, label = { Text(if (environment == AppEnvironment.LIVE) "CAS Number *" else "CAS Number") }, placeholder = { Text("e.g., 15687-27-1") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = chemicalGrade, onValueChange = { chemicalGrade = it }, label = { Text("Chemical Grade") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = purityText, onValueChange = { purityText = it }, label = { Text("Purity %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = leadTimeText, onValueChange = { leadTimeText = it }, label = { Text("Lead Time (days)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
                2 -> {
                    Text("Step 2: Salt Composition", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = saltComposition, onValueChange = { saltComposition = it }, label = { Text("Salt Composition *") }, placeholder = { Text("e.g., Ibuprofen IP") }, modifier = Modifier.fillMaxWidth())
                }
                3 -> {
                    Text("Step 3: Dosage Form & Strength", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("Tablet", "Capsule", "Syrup", "Injection", "Chewable").forEach { form ->
                            FilterChip(selected = dosageForm == form, onClick = { dosageForm = form }, label = { Text(form) })
                        }
                    }
                    OutlinedTextField(value = strength, onValueChange = { strength = it }, label = { Text("Strength & Pack Spec *") }, placeholder = { Text("e.g., 400 mg Bulk") }, modifier = Modifier.fillMaxWidth())
                }
                4 -> {
                    Text("Step 4: Pricing & Selling Terms", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = unitPriceText, onValueChange = { unitPriceText = it }, label = { Text("Unit Price (INR) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = moqText, onValueChange = { moqText = it }, label = { Text("Minimum Order Quantity *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                }
                5 -> {
                    Text("Step 5: Initial Production Batch", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = batchNumber, onValueChange = { batchNumber = it }, label = { Text("Batch Number *") }, placeholder = { Text("e.g., VG-IBU-001") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mfgDate, onValueChange = { mfgDate = it }, label = { Text("Manufacturing Date (YYYY-MM-DD) *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = expDate, onValueChange = { expDate = it }, label = { Text("Expiry Date (YYYY-MM-DD) *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qtyText, onValueChange = { qtyText = it }, label = { Text("Recorded Batch Quantity *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                }
                6 -> {
                    Text("Step 6: Review & Submit", style = MaterialTheme.typography.titleMedium)
                    PharmaCard {
                        if (environment == AppEnvironment.LIVE) {
                            KeyValueRow("Product ID", productId)
                        }
                        KeyValueRow("Generic Name", genericName)
                        KeyValueRow("CAS Number", casNumber.ifBlank { "-" })
                        KeyValueRow("Salt Composition", saltComposition)
                        KeyValueRow("Form & Strength", "$dosageForm • $strength")
                        KeyValueRow("Unit Price", "₹$unitPriceText (MOQ $moqText)")
                        KeyValueRow("Initial Batch", "$batchNumber • $qtyText units")
                        KeyValueRow("Mfg / Expiry", "$mfgDate -> $expDate")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (step > 1) {
                    OutlinedButton(onClick = { step-- }, enabled = !liveUi.isSubmittingAction, modifier = Modifier.weight(1f)) {
                        Text("Previous")
                    }
                }
                Button(
                    onClick = {
                        when (step) {
                            1 -> when {
                                genericName.isBlank() -> onError("Generic medicine name is required.")
                                environment == AppEnvironment.LIVE && (productId.isBlank() || casNumber.isBlank()) ->
                                    onError("Product ID and CAS Number are required in LIVE mode.")
                                else -> step++
                            }
                            2 -> if (saltComposition.isBlank()) onError("Salt composition is required.") else step++
                            3 -> if (strength.isBlank()) onError("Strength specification is required.") else step++
                            4 -> {
                                val price = unitPriceText.toDoubleOrNull() ?: 0.0
                                val moq = moqText.toIntOrNull() ?: 0
                                if (price <= 0 || moq <= 0) onError("Enter valid positive price and MOQ.") else step++
                            }
                            5 -> {
                                val qty = qtyText.toIntOrNull() ?: 0
                                val err = InventoryEngine.validateBatchInput(batchNumber, mfgDate, expDate, qty)
                                if (err != null) onError(err) else step++
                            }
                            6 -> {
                                if (environment == AppEnvironment.LIVE) {
                                    viewModel.createManufacturerProductAndBatchLive(
                                        baseUrl = baseUrl,
                                        owner = user,
                                        productAlreadyCreated = productCreatedOnServer,
                                        productId = productId,
                                        genericName = genericName,
                                        casNumber = casNumber,
                                        chemicalGrade = chemicalGrade,
                                        purityPercentage = purityText.toDoubleOrNull(),
                                        leadTimeDays = leadTimeText.toIntOrNull(),
                                        dosageForm = dosageForm,
                                        strength = strength,
                                        unitPrice = unitPriceText.toDoubleOrNull() ?: 0.0,
                                        minOrderQuantity = moqText.toIntOrNull() ?: 1,
                                        batchNumber = batchNumber,
                                        expiryDate = expDate,
                                        initialQuantity = qtyText.toIntOrNull() ?: 0
                                    ) { savedProduct, errMsg ->
                                        if (savedProduct) productCreatedOnServer = true
                                        if (errMsg == null) {
                                            onSuccess("Registered $genericName ($productId) with batch $batchNumber on server.")
                                        } else {
                                            onError(errMsg)
                                        }
                                    }
                                } else {
                                    val res = viewModel.registerNewProductWithBatch(
                                        env = environment,
                                        owner = user,
                                        genericName = genericName,
                                        saltComposition = saltComposition,
                                        casNumber = casNumber,
                                        chemicalGrade = chemicalGrade,
                                        purityPercentage = purityText.toDoubleOrNull(),
                                        leadTimeDays = leadTimeText.toIntOrNull(),
                                        dosageForm = dosageForm,
                                        strength = strength,
                                        unitPrice = unitPriceText.toDoubleOrNull() ?: 0.0,
                                        minOrderQuantity = moqText.toIntOrNull() ?: 1,
                                        batchNumber = batchNumber,
                                        manufacturingDate = mfgDate,
                                        expiryDate = expDate,
                                        initialQuantity = qtyText.toIntOrNull() ?: 0
                                    )
                                    res.fold(
                                        onSuccess = { onSuccess("Registered ${it.genericName} with initial batch $batchNumber.") },
                                        onFailure = { onError(it.message ?: "Submission failed.") }
                                    )
                                }
                            }
                        }
                    },
                    enabled = (step < 6 || isLiveActive) && !liveUi.isSubmittingAction,
                    modifier = Modifier.weight(1f)
                ) {
                    if (liveUi.isSubmittingAction && step == 6) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Submitting...")
                    } else {
                        Text(
                            when {
                                step < 6 -> "Next"
                                productCreatedOnServer -> "Retry Add Initial Batch"
                                else -> "Submit Product & Batch"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManufacturerOrdersTab(
    user: UserAccount,
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: ManufacturerLiveUiState,
    viewModel: ManufacturerViewModel,
    onRetryLive: () -> Unit,
    onOpenOrderDetail: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<OrderStatus?>(null) }
    val orders = if (environment == AppEnvironment.LIVE) liveUi.incomingOrders else viewModel.incomingOrdersFor(user.userId, db)
    val filtered = if (selectedFilter == null) orders else orders.filter { it.status == selectedFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == null,
                onClick = { selectedFilter = null },
                label = { Text("All (${orders.size})") }
            )
            OrderStatus.entries.filter { environment == AppEnvironment.DEMO || it != OrderStatus.REJECTED }.forEach { st ->
                val count = orders.count { it.status == st }
                FilterChip(
                    selected = selectedFilter == st,
                    onClick = { selectedFilter = st },
                    label = { Text("${st.label} ($count)") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        when {
            environment == AppEnvironment.LIVE && liveUi.isLoading && orders.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            environment == AppEnvironment.LIVE && liveUi.errorMessage != null && orders.isEmpty() -> {
                EmptyStateCard(
                    icon = Icons.Default.LocalShipping,
                    title = "Failed to Load Incoming Orders",
                    message = liveUi.errorMessage,
                    actionLabel = "Retry",
                    onAction = onRetryLive
                )
            }
            filtered.isEmpty() -> {
                EmptyStateCard(
                    icon = Icons.Default.LocalShipping,
                    title = "No Orders Found",
                    message = "No incoming brand orders match the selected status filter."
                )
            }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.packageKey }) { order ->
                    OrderSummaryCard(order = order, partyLabel = order.buyerName, onClick = { onOpenOrderDetail(order.packageKey) })
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun OrderSummaryCard(
    order: OrderRecord,
    partyLabel: String,
    onClick: () -> Unit
) {
    PharmaCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Order ${order.displayOrderId}", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
            OrderStatusChip(order.status)
        }
        Spacer(Modifier.height(4.dp))
        Text(partyLabel, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "${order.items.size} item(s) • ${Formatters.date(order.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Text(
                Formatters.currency(order.totalAmount),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = NavyPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManufacturerOrderDetailScreen(
    orderKey: String,
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: ManufacturerViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()

    val (liveOrderId, liveSellerId) = remember(orderKey) {
        val parts = orderKey.split("::", limit = 2)
        parts.firstOrNull().orEmpty() to parts.getOrNull(1).orEmpty()
    }

    LaunchedEffect(orderKey, environment, baseUrl) {
        if (environment == AppEnvironment.LIVE && liveOrderId.isNotBlank() && liveSellerId.isNotBlank()) {
            viewModel.loadLiveOrderDetail(baseUrl, liveOrderId, liveSellerId)
        }
    }

    val order = if (environment == AppEnvironment.DEMO) {
        db.orders.find { it.orderId == orderKey.toIntOrNull() }
    } else {
        liveUi.incomingOrders.find { it.packageKey == orderKey }
            ?: liveUi.selectedOrderDetail?.takeIf { it.packageKey == orderKey }
    }

    var pendingAction by remember { mutableStateOf<String?>(null) }
    var showRejectDialog by remember { mutableStateOf(false) }

    if (order == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Order $orderKey") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                if (environment == AppEnvironment.LIVE && liveUi.isLoading) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    EmptyStateCard(Icons.Default.ReceiptLong, "Order Not Found", liveUi.errorMessage ?: "Order $orderKey could not be located.", "Back", onBack)
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order ${order.displayOrderId}") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PharmaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Order ${order.displayOrderId}", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    OrderStatusChip(order.status)
                }
                Spacer(Modifier.height(6.dp))
                KeyValueRow("Buying Brand", order.buyerName)
                KeyValueRow("Order Date", Formatters.date(order.createdAt))
                KeyValueRow("Requested Delivery", order.requestedDeliveryDate?.let { Formatters.date(it) } ?: "Not specified")
                if (environment == AppEnvironment.DEMO) {
                    KeyValueRow("Est. Delivery (Demo)", order.estimatedDeliveryDate?.let { Formatters.date(it) } ?: "Set upon confirmation")
                }
                order.subtotalAmount?.let { KeyValueRow("Subtotal", Formatters.currency(it)) }
                order.logisticsCost?.let { KeyValueRow("Logistics Cost", Formatters.currency(it)) }
                if (!order.rejectionReason.isNullOrBlank()) {
                    KeyValueRow("Reason / Note", order.rejectionReason, valueColor = StatusRejectedFg)
                }
            }

            CopyableAddressBox(
                label = "Brand Delivery Location",
                address = order.deliveryAddress,
                onCopied = { onFeedback(it, false) }
            )

            PharmaCard {
                Text("Ordered Generic Medicines", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(8.dp))
                order.items.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                    Text("${item.productName} (${item.dosageForm} • ${item.strength})", style = MaterialTheme.typography.titleSmall)
                    if (!item.labelRequirement.isNullOrBlank()) {
                        Text("Label / Pack Spec: ${item.labelRequirement}", style = MaterialTheme.typography.bodySmall, color = TealAccent)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.quantity} x ${Formatters.currency(item.unitPrice)}", style = MaterialTheme.typography.bodySmall)
                        Text(Formatters.currency(item.lineTotal), style = MaterialTheme.typography.titleSmall)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Order Total", style = MaterialTheme.typography.titleMedium)
                    Text(Formatters.currency(order.totalAmount), style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                }
            }

            if (environment == AppEnvironment.LIVE) {
                when (order.status) {
                    OrderStatus.PENDING -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { pendingAction = "CANCEL_LIVE" },
                                enabled = !liveUi.isSubmittingAction,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                                modifier = Modifier.weight(1f)
                            ) { Text("Cancel Package") }
                            Button(
                                onClick = { pendingAction = "CONFIRM_LIVE" },
                                enabled = !liveUi.isSubmittingAction,
                                modifier = Modifier.weight(1f)
                            ) { Text("Accept / Confirm") }
                        }
                        NoticeBanner(
                            text = "REJECTED status is not supported in LIVE backend; use Cancel Package to decline a pending order.",
                            isWarning = false
                        )
                    }
                    OrderStatus.CONFIRMED -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { pendingAction = "CANCEL_LIVE" },
                                enabled = !liveUi.isSubmittingAction,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                                modifier = Modifier.weight(1f)
                            ) { Text("Cancel Package") }
                            Button(
                                onClick = { pendingAction = "DISPATCH_LIVE" },
                                enabled = !liveUi.isSubmittingAction,
                                modifier = Modifier.weight(1f)
                            ) { Text("Mark Dispatched") }
                        }
                    }
                    OrderStatus.DISPATCHED -> Button(
                        onClick = { pendingAction = "DELIVER_LIVE" },
                        enabled = !liveUi.isSubmittingAction,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Mark Delivered (Deduct Physical Stock)") }
                    else -> {}
                }
            } else {
                when (order.status) {
                    OrderStatus.PENDING -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showRejectDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                            modifier = Modifier.weight(1f)
                        ) { Text("Reject Order") }
                        Button(onClick = { pendingAction = "CONFIRM" }, modifier = Modifier.weight(1f)) { Text("Accept / Confirm") }
                    }
                    OrderStatus.CONFIRMED -> Button(onClick = { pendingAction = "DISPATCH" }, modifier = Modifier.fillMaxWidth()) { Text("Mark Dispatched") }
                    OrderStatus.DISPATCHED -> Button(onClick = { pendingAction = "DELIVER" }, modifier = Modifier.fillMaxWidth()) { Text("Mark Delivered (Deduct Physical Stock)") }
                    else -> {}
                }
            }

            PharmaCard {
                Text("Lifecycle Audit Trail", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                order.statusHistory.forEach { evt ->
                    Text(
                        "• ${evt.status.label} (${Formatters.date(evt.timestamp)}): ${evt.note}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }

    pendingAction?.let { act ->
        val (title, msg, targetStatus) = when (act) {
            "CONFIRM_LIVE" -> Triple("Confirm Order ${order.displayOrderId}?", "Confirms fulfillment on server and retains inventory reservation.", OrderStatus.CONFIRMED)
            "DISPATCH_LIVE" -> Triple("Dispatch Order ${order.displayOrderId}?", "Marks package DISPATCHED on Spring Boot server.", OrderStatus.DISPATCHED)
            "DELIVER_LIVE" -> Triple("Deliver Order ${order.displayOrderId}?", "Triggers FEFO batch deduction and releases stock reservation on server.", OrderStatus.DELIVERED)
            "CANCEL_LIVE" -> Triple("Cancel Order ${order.displayOrderId}?", "Cancels package and releases reserved stock on server.", OrderStatus.CANCELLED)
            "CONFIRM" -> Triple("Confirm Order #${order.orderId}?", "Confirming commits to fulfilling this brand indent in DEMO.", OrderStatus.CONFIRMED)
            "DISPATCH" -> Triple("Dispatch Order #${order.orderId}?", "Marks consignment as in-transit in DEMO.", OrderStatus.DISPATCHED)
            else -> Triple("Deliver Order #${order.orderId}?", "Delivery deducts physical batch stock once (FEFO) and releases the reservation.", OrderStatus.DELIVERED)
        }
        ConfirmationDialog(
            title = title,
            message = msg,
            confirmLabel = "Proceed",
            isDestructive = act == "CANCEL_LIVE",
            onConfirm = {
                pendingAction = null
                if (environment == AppEnvironment.LIVE) {
                    viewModel.updateLivePackageStatus(
                        baseUrl = baseUrl,
                        manufacturerId = user.effectiveLiveId,
                        orderId = order.liveOrderId ?: liveOrderId,
                        sellerId = order.liveSellerId ?: liveSellerId,
                        status = targetStatus
                    ) { res ->
                        res.fold(
                            onSuccess = { onFeedback("Package updated to ${targetStatus.label}.", false) },
                            onFailure = { onFeedback(it.message ?: "Action failed", true) }
                        )
                    }
                } else {
                    val res = when (act) {
                        "CONFIRM" -> viewModel.confirmOrder(environment, order.orderId)
                        "DISPATCH" -> viewModel.dispatchOrder(environment, order.orderId)
                        else -> viewModel.deliverOrder(environment, order.orderId)
                    }
                    res.fold(
                        onSuccess = { onFeedback("Order #${order.orderId} updated.", false) },
                        onFailure = { onFeedback(it.message ?: "Action failed", true) }
                    )
                }
            },
            onDismiss = { pendingAction = null }
        )
    }

    if (showRejectDialog) {
        ReasonInputDialog(
            title = "Reject Order #${order.orderId}",
            message = "Rejecting releases the reserved stock immediately without deducting physical batch quantities (simulated in Demo mode).",
            fieldLabel = "Rejection Reason (Optional)",
            confirmLabel = "Reject Order",
            requireReason = false,
            onConfirm = { reason ->
                val res = viewModel.rejectOrder(environment, order.orderId, reason)
                showRejectDialog = false
                res.fold(
                    onSuccess = { onFeedback("Order #${order.orderId} rejected and reservation released.", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showRejectDialog = false }
        )
    }
}

@Composable
private fun ManufacturerProfileTab(
    user: UserAccount,
    environment: AppEnvironment,
    onSaveProfile: (UserAccount) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var unitName by remember(user) { mutableStateOf(user.organizationName) }
    var username by remember(user) { mutableStateOf(user.username) }
    var address by remember(user) { mutableStateOf(user.address) }
    var email by remember(user) { mutableStateOf(user.email) }
    var phone by remember(user) { mutableStateOf(user.phone) }
    var contactName by remember(user) { mutableStateOf(user.contactPersonName) }
    var contactPhone by remember(user) { mutableStateOf(user.contactPersonPhone) }
    var licenseNo by remember(user) { mutableStateOf(user.licenseNumber) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PharmaCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Manufacturing Unit Profile", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                DocVerificationChip(user.verificationStatus)
            }
            Spacer(Modifier.height(6.dp))
            NoticeBanner(
                text = "Document verification is controlled by Compliance Admin.",
                isWarning = false
            )
            Spacer(Modifier.height(10.dp))
            if (!editing) {
                KeyValueRow("Unit Name", user.organizationName)
                if (environment == AppEnvironment.LIVE) {
                    KeyValueRow("Backend User ID", user.effectiveLiveId)
                    KeyValueRow("Account Status", user.accountStatus)
                    KeyValueRow("Email", user.email)
                } else {
                    KeyValueRow("Username", user.username)
                    KeyValueRow("Address", user.address)
                    KeyValueRow("Email", user.email)
                    KeyValueRow("Phone", user.phone)
                    KeyValueRow("Contact Person", "${user.contactPersonName} (${user.contactPersonPhone})")
                    KeyValueRow("Form 25 / GMP ID", user.licenseNumber)
                    KeyValueRow("Attachments", user.attachedDocuments.joinToString())
                }
                Spacer(Modifier.height(10.dp))
                if (environment == AppEnvironment.LIVE) {
                    NoticeBanner(
                        text = "Profile updates and document uploads are not available in LIVE mode yet (no backend endpoints).",
                        isWarning = false
                    )
                } else {
                    Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Edit Profile (Demo)")
                    }
                }
            } else {
                OutlinedTextField(value = unitName, onValueChange = { unitName = it }, label = { Text("Unit Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Registered Email") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(10) }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = contactName, onValueChange = { contactName = it }, label = { Text("Contact Person Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = contactPhone, onValueChange = { contactPhone = it.filter(Char::isDigit).take(10) }, label = { Text("Contact Person Phone") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = licenseNo, onValueChange = { licenseNo = it }, label = { Text("Legal Document ID") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { editing = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = {
                            onSaveProfile(
                                user.copy(
                                    organizationName = unitName.trim(),
                                    username = username.trim(),
                                    address = address.trim(),
                                    email = email.trim(),
                                    phone = phone.trim(),
                                    contactPersonName = contactName.trim(),
                                    contactPersonPhone = contactPhone.trim(),
                                    licenseNumber = licenseNo.trim()
                                )
                            )
                            editing = false
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Save") }
                }
            }
        }
    }
}

@Composable
fun EditPriceDialog(
    title: String,
    initialPrice: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var priceText by remember { mutableStateOf(initialPrice.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it; error = null },
                    label = { Text("Unit Price (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = error != null,
                    supportingText = error?.let { msg -> { Text(msg) } },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val parsed = priceText.toDoubleOrNull()
                if (parsed == null || parsed <= 0.0) error = "Enter a valid positive price." else onSave(parsed)
            }) { Text("Save Price") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AddBatchDialog(
    productLabel: String,
    onDismiss: () -> Unit,
    onAdd: (batchNumber: String, mfgDate: String, expDate: String, qty: Int) -> Unit
) {
    var batchNumber by remember { mutableStateOf("") }
    var mfgDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var expDate by remember { mutableStateOf(LocalDate.now().plusYears(2).toString()) }
    var qtyText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Batch") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(productLabel, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedTextField(value = batchNumber, onValueChange = { batchNumber = it; error = null }, label = { Text("Batch Number") }, singleLine = true)
                OutlinedTextField(value = mfgDate, onValueChange = { mfgDate = it; error = null }, label = { Text("Mfg Date (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(value = expDate, onValueChange = { expDate = it; error = null }, label = { Text("Expiry Date (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(value = qtyText, onValueChange = { qtyText = it.filter(Char::isDigit); error = null }, label = { Text("Recorded Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                if (error != null) Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusRejectedFg)
            }
        },
        confirmButton = {
            Button(onClick = {
                val qty = qtyText.toIntOrNull() ?: 0
                val msg = InventoryEngine.validateBatchInput(batchNumber, mfgDate, expDate, qty)
                if (msg != null) error = msg else onAdd(batchNumber, mfgDate, expDate, qty)
            }) { Text("Add Batch") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddDosageFormDialog(
    onDismiss: () -> Unit,
    onAdd: (formName: String, strength: String, price: Double, moq: Int) -> Unit
) {
    var formName by remember { mutableStateOf("Tablet") }
    var strength by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var moqText by remember { mutableStateOf("25") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Dosage Form") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = formName, onValueChange = { formName = it }, label = { Text("Dosage Form (e.g., Syrup)") }, singleLine = true)
                OutlinedTextField(value = strength, onValueChange = { strength = it }, label = { Text("Strength (e.g., 125 mg/5 ml)") }, singleLine = true)
                OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Unit Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = moqText, onValueChange = { moqText = it.filter(Char::isDigit) }, label = { Text("MOQ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                if (error != null) Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusRejectedFg)
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = priceText.toDoubleOrNull() ?: 0.0
                val m = moqText.toIntOrNull() ?: 0
                if (formName.isBlank() || strength.isBlank() || p <= 0 || m <= 0) {
                    error = "All fields must be valid and positive."
                } else {
                    onAdd(formName, strength, p, m)
                }
            }) { Text("Add Form") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

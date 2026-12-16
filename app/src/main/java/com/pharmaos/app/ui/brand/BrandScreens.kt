package com.pharmaos.app.ui.brand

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
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pharmaos.app.core.theme.BorderOutline
import com.pharmaos.app.core.theme.NavyPrimary
import com.pharmaos.app.core.theme.SlateBlueSecondary
import com.pharmaos.app.core.theme.StatusConfirmedBg
import com.pharmaos.app.core.theme.StatusConfirmedFg
import com.pharmaos.app.core.theme.StatusRejectedFg
import com.pharmaos.app.core.theme.SurfaceBackground
import com.pharmaos.app.core.theme.TealAccent
import com.pharmaos.app.core.theme.TealContainer
import com.pharmaos.app.core.theme.TextMuted
import com.pharmaos.app.core.theme.TextSecondary
import com.pharmaos.app.core.theme.WarningFg
import com.pharmaos.app.core.util.Formatters
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.FactoryOffer
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.remote.dto.BProductResponseDto
import com.pharmaos.app.data.remote.dto.BatchResponseDto
import com.pharmaos.app.data.remote.dto.CheckoutResponseDto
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
import com.pharmaos.app.ui.common.StatusBadge
import com.pharmaos.app.ui.manufacturer.AddBatchDialog
import com.pharmaos.app.ui.manufacturer.OrderSummaryCard
import java.math.BigDecimal
import java.time.LocalDate

private enum class BrandTab { HOME, PRODUCTS, EXPLORE, ORDERS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandMainScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    nearExpiryThresholdDays: Int,
    isRefreshingAuth: Boolean,
    onRefreshAccountStatus: () -> Unit,
    viewModel: BrandViewModel,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenSupplierCompare: (String) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val supplierUi by viewModel.supplierState.collectAsState()
    val liveCart by viewModel.liveCart.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(BrandTab.HOME) }

    val cartCount = if (environment == AppEnvironment.LIVE) liveCart.size else db.brandCart.size

    LaunchedEffect(environment, baseUrl, user.effectiveLiveId) {
        if (environment == AppEnvironment.LIVE) {
            viewModel.loadLiveBrandPortalData(baseUrl, user.effectiveLiveId)
        }
    }

    LaunchedEffect(selectedTab, environment, baseUrl) {
        if (selectedTab == BrandTab.EXPLORE) {
            viewModel.loadGenericMaterials(environment, baseUrl)
        } else if (environment == AppEnvironment.LIVE) {
            viewModel.loadLiveBrandPortalData(baseUrl, user.effectiveLiveId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.organizationName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            if (environment == AppEnvironment.LIVE) "Brand Portal • LIVE Buy & Sell" else "Brand Portal • Buy & Sell",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                },
                actions = {
                    if (environment == AppEnvironment.LIVE) {
                        IconButton(onClick = { viewModel.loadLiveBrandPortalData(baseUrl, user.effectiveLiveId) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh LIVE Data")
                        }
                    }
                    IconButton(onClick = onOpenCart) {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge { Text(cartCount.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Purchasing Cart")
                        }
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Brand Profile")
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
                    selected = selectedTab == BrandTab.HOME,
                    onClick = { selectedTab = BrandTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == BrandTab.PRODUCTS,
                    onClick = { selectedTab = BrandTab.PRODUCTS },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "My Products") },
                    label = { Text("My Products") }
                )
                NavigationBarItem(
                    selected = selectedTab == BrandTab.EXPLORE,
                    onClick = { selectedTab = BrandTab.EXPLORE },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Explore Suppliers") },
                    label = { Text("Suppliers") }
                )
                NavigationBarItem(
                    selected = selectedTab == BrandTab.ORDERS,
                    onClick = { selectedTab = BrandTab.ORDERS },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Orders") },
                    label = { Text("Orders") }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == BrandTab.PRODUCTS) {
                FloatingActionButton(
                    onClick = onOpenAddProduct,
                    containerColor = NavyPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Branded Product")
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
                BrandTab.HOME -> BrandHomeTab(
                    user = user,
                    environment = environment,
                    nearExpiryThresholdDays = nearExpiryThresholdDays,
                    db = db,
                    liveUi = liveUi,
                    cartCount = cartCount,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.loadLiveBrandPortalData(baseUrl, user.effectiveLiveId) },
                    onGoProducts = { selectedTab = BrandTab.PRODUCTS },
                    onGoExplore = { selectedTab = BrandTab.EXPLORE },
                    onGoOrders = { selectedTab = BrandTab.ORDERS },
                    onOpenAddProduct = onOpenAddProduct,
                    onOpenOrderDetail = onOpenOrderDetail
                )
                BrandTab.PRODUCTS -> BrandProductsTab(
                    user = user,
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.loadLiveBrandPortalData(baseUrl, user.effectiveLiveId) },
                    onOpenProductDetail = onOpenProductDetail,
                    onOpenAddProduct = onOpenAddProduct
                )
                BrandTab.EXPLORE -> BrandExploreSuppliersTab(
                    environment = environment,
                    baseUrl = baseUrl,
                    supplierUi = supplierUi,
                    viewModel = viewModel,
                    onRetry = { viewModel.loadGenericMaterials(environment, baseUrl) },
                    onSelectGeneric = onOpenSupplierCompare,
                    onFeedback = onFeedback
                )
                BrandTab.ORDERS -> BrandOrdersTab(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    db = db,
                    liveUi = liveUi,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.loadLiveBrandPortalData(baseUrl, user.effectiveLiveId) },
                    onOpenOrderDetail = onOpenOrderDetail,
                    onFeedback = onFeedback
                )
            }
        }
    }
}

@Composable
private fun BrandHomeTab(
    user: UserAccount,
    environment: AppEnvironment,
    nearExpiryThresholdDays: Int,
    db: DemoDatabaseState,
    liveUi: BrandLiveUiState,
    cartCount: Int,
    viewModel: BrandViewModel,
    onRetryLive: () -> Unit,
    onGoProducts: () -> Unit,
    onGoExplore: () -> Unit,
    onGoOrders: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenOrderDetail: (String) -> Unit
) {
    val activeProductCount = if (environment == AppEnvironment.LIVE) {
        liveUi.products.count { it.isAvailable }
    } else {
        viewModel.myBrandedProducts(user.userId, db).count { it.isAvailable }
    }
    val received = if (environment == AppEnvironment.LIVE) liveUi.incomingOrders else viewModel.ordersReceived(user.userId, db)
    val placed = if (environment == AppEnvironment.LIVE) liveUi.placedOrders else viewModel.ordersPlaced(user.userId, db)
    val activePlaced = placed.filter {
        it.status == OrderStatus.PENDING || it.status == OrderStatus.CONFIRMED || it.status == OrderStatus.DISPATCHED
    }
    val topProducts = if (environment == AppEnvironment.LIVE) {
        viewModel.topOrderedBrandProductsFromOrders(received)
    } else {
        viewModel.topOrderedBrandProducts(user.userId, db)
    }
    val liveNearExpiry = if (environment == AppEnvironment.LIVE) {
        viewModel.liveNearExpiryAlerts(nearExpiryThresholdDays)
    } else emptyList()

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

        item {
            PharmaCard(borderColor = TealAccent.copy(alpha = 0.45f)) {
                StatusBadge("SELLING TO STOCKISTS", TealContainer, TealAccent)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Branded Products",
                        value = activeProductCount.toString(),
                        subtitle = "Active SKUs listed",
                        accentColor = TealAccent,
                        modifier = Modifier.weight(1f),
                        onClick = onGoProducts
                    )
                    MetricCard(
                        title = "Incoming Orders",
                        value = received.size.toString(),
                        subtitle = "${received.count { it.status == OrderStatus.PENDING }} pending review",
                        accentColor = NavyPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onGoOrders
                    )
                }
            }
        }

        item {
            PharmaCard(borderColor = SlateBlueSecondary.copy(alpha = 0.45f)) {
                StatusBadge("PURCHASING FROM MANUFACTURERS", StatusConfirmedBg, StatusConfirmedFg)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Orders Placed",
                        value = placed.size.toString(),
                        subtitle = "${activePlaced.size} active indents",
                        accentColor = SlateBlueSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = onGoOrders
                    )
                    MetricCard(
                        title = "Sourcing Cart",
                        value = "$cartCount SKU(s)",
                        subtitle = "${activePlaced.sumOf { it.items.size }} line(s) in transit/pending",
                        accentColor = NavyPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onGoExplore
                    )
                }
            }
        }

        if (environment == AppEnvironment.LIVE && (liveNearExpiry.isNotEmpty() || liveUi.lowStockAlerts.isNotEmpty())) {
            item {
                PharmaCard(borderColor = WarningFg.copy(alpha = 0.45f)) {
                    Text("LIVE Inventory Alerts", style = MaterialTheme.typography.titleSmall, color = WarningFg)
                    Spacer(Modifier.height(6.dp))
                    liveNearExpiry.forEach { alert ->
                        Text(
                            text = "• Near expiry (${alert.daysRemaining}d): ${alert.batch.productName} • Batch ${alert.batch.batchNumber} (exp ${Formatters.date(alert.batch.expiryDate)})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    liveUi.lowStockAlerts.forEach { low ->
                        Text(
                            text = "• Low stock: ${low.productName ?: low.productId} (${low.aggregateQuantity} remaining)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onGoExplore, modifier = Modifier.weight(1f)) {
                    Text("Source Generics")
                }
                OutlinedButton(onClick = onOpenAddProduct, modifier = Modifier.weight(1f)) {
                    Text("Add Brand SKU")
                }
            }
        }

        item { SectionHeader("Recent Orders Received (From Stockists)", "View All", onGoOrders) }
        if (received.isEmpty()) {
            item { EmptyStateCard(Icons.Default.ReceiptLong, "No Incoming Stockist Orders", "Stockist orders for your branded SKUs will appear here.") }
        } else {
            items(received.take(3), key = { "rec_${it.packageKey}" }) { order ->
                OrderSummaryCard(
                    order = order,
                    partyLabel = "Buyer: ${order.buyerName}",
                    onClick = { onOpenOrderDetail(order.packageKey) }
                )
            }
        }

        item { SectionHeader("Recent Purchasing Activity (To Manufacturers)", "View All", onGoOrders) }
        if (placed.isEmpty()) {
            item { EmptyStateCard(Icons.Default.Explore, "No Manufacturer Orders", "Explore generic suppliers to place bulk sourcing orders.", "Explore Suppliers", onGoExplore) }
        } else {
            items(placed.take(3), key = { "plc_${it.packageKey}" }) { order ->
                OrderSummaryCard(
                    order = order,
                    partyLabel = "Supplier: ${order.sellerName}",
                    onClick = { onOpenOrderDetail(order.packageKey) }
                )
            }
        }

        item { SectionHeader("Top Ordered Branded Products") }
        item {
            PharmaCard {
                if (topProducts.isEmpty()) {
                    Text("No active stockist order volume yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                } else {
                    topProducts.forEachIndexed { idx, stat ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = BorderOutline)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${idx + 1}. ${stat.brandProductName}", style = MaterialTheme.typography.titleSmall)
                                Text("${stat.orderCount} stockist order(s)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(Formatters.quantity(stat.totalUnits), style = MaterialTheme.typography.labelLarge, color = TealAccent)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BrandProductsTab(
    user: UserAccount,
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: BrandLiveUiState,
    viewModel: BrandViewModel,
    onRetryLive: () -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search branded SKU, generic, or salt") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        if (environment == AppEnvironment.LIVE) {
            val summaryByProduct = remember(liveUi.inventorySummaries) {
                liveUi.inventorySummaries.associateBy { it.productId }
            }
            val filtered = liveUi.products.filter { prod ->
                query.isBlank() ||
                    prod.productName.contains(query, ignoreCase = true) ||
                    prod.productId.contains(query, ignoreCase = true) ||
                    (prod.saltComposition ?: "").contains(query, ignoreCase = true) ||
                    (prod.dosageForm ?: "").contains(query, ignoreCase = true)
            }
            when {
                liveUi.isLoading && liveUi.products.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                liveUi.errorMessage != null && liveUi.products.isEmpty() -> {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = "Failed to Load Brand SKUs",
                        message = liveUi.errorMessage,
                        actionLabel = "Retry",
                        onAction = onRetryLive
                    )
                }
                filtered.isEmpty() -> {
                    EmptyStateCard(
                        icon = Icons.Default.Inventory2,
                        title = if (liveUi.products.isEmpty()) "No LIVE Branded Products" else "No Matching Products",
                        message = "Register your first branded formulation and inventory batch on the server.",
                        actionLabel = "Add Branded Product",
                        onAction = onOpenAddProduct
                    )
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(filtered, key = { it.productId }) { prod ->
                        val summary = summaryByProduct[prod.productId]
                        val availableQty = summary?.availableQuantity ?: prod.availableQuantity.toLong()
                        val reservedQty = summary?.reservedQuantity ?: 0L
                        PharmaCard(onClick = { onOpenProductDetail(prod.productId) }) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.productName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    Text(
                                        "ID: ${prod.productId} • ${prod.saltComposition ?: "Salt N/A"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        "${prod.drugStrength?.toString() ?: "-"} mg • ${prod.dosageForm ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(Formatters.currency(prod.unitPrice.toDouble()), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("MOQ: ${prod.minOrderQuantity}", style = MaterialTheme.typography.labelMedium)
                                Text("Available: $availableQty (Res: $reservedQty)", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
            return
        }

        // DEMO mode
        val products = viewModel.myBrandedProducts(user.userId, db).filter {
            query.isBlank() ||
                it.brandProductName.contains(query, ignoreCase = true) ||
                it.genericName.contains(query, ignoreCase = true) ||
                it.saltComposition.contains(query, ignoreCase = true)
        }

        if (products.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.Inventory2,
                title = "No Branded Products",
                message = "Register your first branded formulation and batch.",
                actionLabel = "Add Branded Product",
                onAction = onOpenAddProduct
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(products, key = { it.skuId }) { prod ->
                    val stock = db.stockFor(prod.skuId)
                    PharmaCard(onClick = { onOpenProductDetail(prod.skuId) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.brandProductName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                Text("Generic: ${prod.genericName} • ${prod.saltComposition}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("${prod.drugStrengthMg} mg • ${prod.dosageForm}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(Formatters.currency(prod.unitPrice), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("MOQ: ${prod.minOrderQuantity}", style = MaterialTheme.typography.labelMedium)
                            Text("Available: ${stock.availableQuantity} (Res: ${stock.reservedQuantity})", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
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
fun BrandProductDetailScreen(
    skuId: String,
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()

    LaunchedEffect(skuId, environment, baseUrl) {
        if (environment == AppEnvironment.LIVE) {
            viewModel.loadLiveBatchesForProduct(baseUrl, skuId)
        }
    }

    if (environment == AppEnvironment.LIVE) {
        val product: BProductResponseDto? = liveUi.products.find { it.productId == skuId }
        val summary = liveUi.inventorySummaries.find { it.productId == skuId }
        val isActiveAccount = user.accountStatus.equals("ACTIVE", ignoreCase = true)
        var showEditTerms by remember { mutableStateOf(false) }
        var showAddBatch by remember { mutableStateOf(false) }
        var batchToDelete by remember { mutableStateOf<BatchResponseDto?>(null) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(product?.productName ?: skuId) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            if (liveUi.isLoading && product == null) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }
            if (product == null) {
                Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                    EmptyStateCard(Icons.Default.Inventory2, "Product Not Found", liveUi.errorMessage ?: "Branded SKU $skuId not found on server.", "Back", onBack)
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
                            text = "Account status is ${user.accountStatus}. Editing terms and managing batches require Admin approval (ACTIVE status).",
                            isWarning = true
                        )
                    }
                }
                item {
                    PharmaCard {
                        Text(product.productName, style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                        Spacer(Modifier.height(4.dp))
                        KeyValueRow("Product ID", product.productId)
                        KeyValueRow("Brand Name", product.brandName ?: user.organizationName)
                        KeyValueRow("Salt Composition", product.saltComposition ?: "Not specified")
                        KeyValueRow("Strength & Form", "${product.drugStrength?.toString() ?: "-"} mg • ${product.dosageForm ?: "-"}")
                        KeyValueRow("Category", product.therapeuticCategory ?: "General")
                        KeyValueRow("Unit Price", Formatters.currency(product.unitPrice.toDouble()))
                        KeyValueRow("MOQ", "${product.minOrderQuantity} units")
                        KeyValueRow("Scheme", product.schemeDetails ?: "None")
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
                            ) {
                                Text("Edit Price / MOQ")
                            }
                            Button(
                                onClick = { showAddBatch = true },
                                enabled = isActiveAccount && !liveUi.isSubmittingAction,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Add Batch")
                            }
                        }
                    }
                }

                item {
                    NoticeBanner(
                        text = "Packaging image file upload is not available in LIVE mode yet (metadata URL only: ${product.productLogoUrl ?: "none"}).",
                        isWarning = false
                    )
                }

                item { SectionHeader("Server Batch Inventory (${liveUi.productBatches.size})") }
                if (liveUi.productBatches.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Inventory2,
                            title = "No Batches Recorded",
                            message = "Add a production batch to allocate sellable stock.",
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
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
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
            var schemeText by remember { mutableStateOf(product.schemeDetails.orEmpty()) }
            var err by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { showEditTerms = false },
                title = { Text("Update Selling Terms (LIVE)") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = priceText, onValueChange = { priceText = it; err = null }, label = { Text("Selling Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(value = moqText, onValueChange = { moqText = it.filter(Char::isDigit); err = null }, label = { Text("MOQ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = schemeText, onValueChange = { schemeText = it }, label = { Text("Trade Scheme (Optional)") })
                        if (err != null) Text(err!!, color = StatusRejectedFg, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val p = priceText.toDoubleOrNull() ?: 0.0
                            val m = moqText.toIntOrNull() ?: 0
                            viewModel.patchBrandProductLive(
                                baseUrl = baseUrl,
                                brandId = user.effectiveLiveId,
                                product = product,
                                newPrice = p,
                                newMoq = m,
                                newScheme = schemeText
                            ) { res ->
                                res.fold(
                                    onSuccess = {
                                        showEditTerms = false
                                        onFeedback("Updated LIVE selling price and MOQ.", false)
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
                productLabel = "${product.productName} (Note: Mfg date is validated locally; server stores expiry date)",
                onDismiss = { showAddBatch = false },
                onAdd = { batchNum, _, exp, qty ->
                    viewModel.addBrandBatchLive(
                        baseUrl = baseUrl,
                        brandId = user.effectiveLiveId,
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
                            onFailure = { onFeedback(it.message ?: "Failed to add batch", true) }
                        )
                    }
                }
            )
        }

        batchToDelete?.let { batch ->
            ConfirmationDialog(
                title = "Remove Batch ${batch.batchNumber}?",
                message = "Deletes ${batch.recordedQuantity} units on the server unless required to cover active reservations.",
                confirmLabel = "Remove",
                isDestructive = true,
                onConfirm = {
                    batchToDelete = null
                    viewModel.removeBatchLive(
                        baseUrl = baseUrl,
                        brandId = user.effectiveLiveId,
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
    val product = db.brandProducts.find { it.skuId == skuId }
    var showEditTerms by remember { mutableStateOf(false) }
    var showAddBatch by remember { mutableStateOf(false) }
    var batchToDelete by remember { mutableStateOf<BatchRecord?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product?.brandProductName ?: "Branded Product") },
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
                EmptyStateCard(Icons.Default.Inventory2, "Product Not Found", "Branded SKU $skuId not found.", "Back", onBack)
            }
            return@Scaffold
        }

        val stock = db.stockFor(product.skuId)
        val batches = db.batches.filter { it.skuId == product.skuId }.sortedBy { it.expiryDate }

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
                    Text(product.brandProductName, style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    Spacer(Modifier.height(4.dp))
                    KeyValueRow("Generic Name", product.genericName)
                    KeyValueRow("Salt Composition", product.saltComposition)
                    KeyValueRow("Strength & Form", "${product.drugStrengthMg} mg • ${product.dosageForm}")
                    KeyValueRow("Unit Price", Formatters.currency(product.unitPrice))
                    KeyValueRow("MOQ", "${product.minOrderQuantity} units")
                    KeyValueRow("Scheme", product.schemeDetails ?: "None")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Physical: ${stock.physicalQuantity}", style = MaterialTheme.typography.bodySmall)
                        Text("Reserved: ${stock.reservedQuantity}", style = MaterialTheme.typography.bodySmall, color = WarningFg)
                        Text("Available: ${stock.availableQuantity}", style = MaterialTheme.typography.labelLarge, color = TealAccent)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showEditTerms = true }, modifier = Modifier.weight(1f)) {
                            Text("Edit Price / MOQ")
                        }
                        Button(onClick = { showAddBatch = true }, modifier = Modifier.weight(1f)) {
                            Text("Add Batch")
                        }
                    }
                }
            }

            item {
                PharmaCard {
                    Text("Product Images / Packaging Assets", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        product.imageLabels.forEach { img ->
                            PharmaCard(modifier = Modifier.width(150.dp)) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = SlateBlueSecondary)
                                Spacer(Modifier.height(4.dp))
                                Text(img, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item { SectionHeader("Batch Inventory (${batches.size})") }
            if (batches.isEmpty()) {
                item { EmptyStateCard(Icons.Default.Inventory2, "No Batches", "Add a batch to allocate stock.", "Add Batch", onAction = { showAddBatch = true }) }
            } else {
                items(batches, key = { it.batchId }) { batch ->
                    PharmaCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Batch ${batch.batchNumber}", style = MaterialTheme.typography.titleSmall)
                                Text("Mfg: ${Formatters.date(batch.manufacturingDate)} • Exp: ${Formatters.date(batch.expiryDate)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("Physical Qty: ${batch.physicalQuantity} units", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                            }
                            IconButton(onClick = { batchToDelete = batch }) {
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
        var priceText by remember { mutableStateOf(product.unitPrice.toString()) }
        var moqText by remember { mutableStateOf(product.minOrderQuantity.toString()) }
        var imgText by remember { mutableStateOf(product.imageLabels.joinToString(", ")) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showEditTerms = false },
            title = { Text("Update Selling Terms & Assets") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it; err = null }, label = { Text("Selling Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = moqText, onValueChange = { moqText = it.filter(Char::isDigit); err = null }, label = { Text("MOQ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = imgText, onValueChange = { imgText = it }, label = { Text("Image Placeholders (comma-separated)") })
                    if (err != null) Text(err!!, color = StatusRejectedFg, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = priceText.toDoubleOrNull() ?: 0.0
                    val m = moqText.toIntOrNull() ?: 0
                    val imgs = imgText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    viewModel.updateBrandProduct(environment, product.skuId, p, m, imgs).fold(
                        onSuccess = {
                            showEditTerms = false
                            onFeedback("Updated selling price and MOQ.", false)
                        },
                        onFailure = { err = it.message }
                    )
                }) { Text("Save") }
            },
            dismissButton = { OutlinedButton(onClick = { showEditTerms = false }) { Text("Cancel") } }
        )
    }

    if (showAddBatch && product != null) {
        AddBatchDialog(
            productLabel = product.brandProductName,
            onDismiss = { showAddBatch = false },
            onAdd = { batchNum, mfg, exp, qty ->
                viewModel.addBrandBatch(environment, user, product.skuId, product.brandProductName, batchNum, mfg, exp, qty).fold(
                    onSuccess = {
                        showAddBatch = false
                        onFeedback("Batch $batchNum added.", false)
                    },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            }
        )
    }

    batchToDelete?.let { batch ->
        ConfirmationDialog(
            title = "Remove Batch ${batch.batchNumber}?",
            message = "Removes ${batch.physicalQuantity} physical units unless reserved by active orders.",
            confirmLabel = "Remove",
            isDestructive = true,
            onConfirm = {
                val res = viewModel.removeBatch(environment, batch.batchId)
                batchToDelete = null
                res.fold(
                    onSuccess = { onFeedback("Batch removed.", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { batchToDelete = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBrandProductWizardScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val liveUi by viewModel.liveState.collectAsState()
    val isLiveActive = environment != AppEnvironment.LIVE || user.accountStatus.equals("ACTIVE", ignoreCase = true)

    var step by rememberSaveable { mutableIntStateOf(1) }
    var productId by rememberSaveable { mutableStateOf("BPROD_${System.currentTimeMillis() % 100000}") }
    var productCreatedOnServer by rememberSaveable { mutableStateOf(false) }
    var brandName by rememberSaveable { mutableStateOf("") }
    var genericName by rememberSaveable { mutableStateOf("") }
    var salt by rememberSaveable { mutableStateOf("") }
    var strengthText by rememberSaveable { mutableStateOf("500") }
    var dosageForm by rememberSaveable { mutableStateOf("Tablet") }
    var category by rememberSaveable { mutableStateOf("General Therapeutics") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var moqText by rememberSaveable { mutableStateOf("10") }
    var scheme by rememberSaveable { mutableStateOf("") }
    var imageLabelsText by rememberSaveable { mutableStateOf("Blister Strip Mockup, Outer Carton") }
    var batchNumber by rememberSaveable { mutableStateOf("") }
    var mfgDate by rememberSaveable { mutableStateOf(LocalDate.now().minusDays(15).toString()) }
    var expDate by rememberSaveable { mutableStateOf(LocalDate.now().plusYears(2).toString()) }
    var qtyText by rememberSaveable { mutableStateOf("120") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Branded Product (Step $step/7)") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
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
            LinearProgressIndicator(progress = { step / 7f }, modifier = Modifier.fillMaxWidth())
            NoticeBanner(
                text = if (environment == AppEnvironment.LIVE) {
                    "LIVE Mode runs sequentially: Step 1 creates the product (POST /products/brand), Step 2 adds the initial batch (POST /inventory/batches). Manufacturing date is validated locally as reference only."
                } else {
                    "Product creation + first batch is a single logical operation in Demo mode."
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
                    text = "Product '$productId' is already saved on the server. Tapping below will retry adding the initial batch only.",
                    isWarning = true
                )
            }

            when (step) {
                1 -> {
                    Text("1. Brand-Given Medicine Name", style = MaterialTheme.typography.titleMedium)
                    if (environment == AppEnvironment.LIVE) {
                        OutlinedTextField(
                            value = productId,
                            onValueChange = { productId = it },
                            enabled = !productCreatedOnServer,
                            label = { Text("Product ID *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Brand Product Name *") }, placeholder = { Text("e.g., CoreCet 10") }, modifier = Modifier.fillMaxWidth())
                }
                2 -> {
                    Text("2. Generic Medicine Reference", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = genericName, onValueChange = { genericName = it }, label = { Text("Generic Medicine Name *") }, placeholder = { Text("e.g., Cetirizine") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Therapeutic Category") }, modifier = Modifier.fillMaxWidth())
                }
                3 -> {
                    Text("3. Salt, Strength & Dosage Form", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = salt, onValueChange = { salt = it }, label = { Text("Salt Composition *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = strengthText, onValueChange = { strengthText = it.filter(Char::isDigit) }, label = { Text("Drug Strength (mg integer) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("Tablet", "Capsule", "Syrup", "Injection").forEach { f ->
                            FilterChip(selected = dosageForm == f, onClick = { dosageForm = f }, label = { Text(f) })
                        }
                    }
                }
                4 -> {
                    Text("4. Selling Price, MOQ & Scheme", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Unit Price (INR) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = moqText, onValueChange = { moqText = it.filter(Char::isDigit) }, label = { Text("Minimum Order Quantity *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = scheme, onValueChange = { scheme = it }, label = { Text("Trade Scheme (Optional)") }, modifier = Modifier.fillMaxWidth())
                }
                5 -> {
                    Text("5. Product Image Placeholders", style = MaterialTheme.typography.titleMedium)
                    if (environment == AppEnvironment.LIVE) {
                        NoticeBanner(
                            text = "Binary image upload is not available in LIVE mode yet (no file storage endpoint).",
                            isWarning = false
                        )
                    }
                    OutlinedTextField(value = imageLabelsText, onValueChange = { imageLabelsText = it }, label = { Text("Image Labels (Demo / Reference)") }, modifier = Modifier.fillMaxWidth())
                }
                6 -> {
                    Text("6. First Batch Details", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = batchNumber, onValueChange = { batchNumber = it }, label = { Text("Batch Number *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mfgDate, onValueChange = { mfgDate = it }, label = { Text("Manufacturing Date (YYYY-MM-DD) *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = expDate, onValueChange = { expDate = it }, label = { Text("Expiry Date (YYYY-MM-DD) *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qtyText, onValueChange = { qtyText = it.filter(Char::isDigit) }, label = { Text("Initial Quantity *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                }
                7 -> {
                    Text("7. Review & Submit", style = MaterialTheme.typography.titleMedium)
                    PharmaCard {
                        if (environment == AppEnvironment.LIVE) {
                            KeyValueRow("Product ID", productId)
                        }
                        KeyValueRow("Brand Name", brandName)
                        KeyValueRow("Generic / Salt", "$genericName ($salt)")
                        KeyValueRow("Form / Strength", "$strengthText mg • $dosageForm")
                        KeyValueRow("Price / MOQ", "₹$priceText • MOQ $moqText")
                        KeyValueRow("Batch", "$batchNumber ($qtyText units)")
                        KeyValueRow("Dates", "$mfgDate -> $expDate")
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (step > 1) OutlinedButton(onClick = { step-- }, enabled = !liveUi.isSubmittingAction, modifier = Modifier.weight(1f)) { Text("Previous") }
                Button(
                    onClick = {
                        when (step) {
                            1 -> if (brandName.isBlank() || (environment == AppEnvironment.LIVE && productId.isBlank())) {
                                onError("Product ID and Brand product name are required.")
                            } else step++
                            2 -> if (genericName.isBlank()) onError("Generic name is required.") else step++
                            3 -> if (salt.isBlank() || (strengthText.toIntOrNull() ?: 0) <= 0) onError("Salt and positive strength are required.") else step++
                            4 -> if ((priceText.toDoubleOrNull() ?: 0.0) <= 0 || (moqText.toIntOrNull() ?: 0) <= 0) onError("Price and MOQ must be positive.") else step++
                            5 -> step++
                            6 -> {
                                val err = InventoryEngine.validateBatchInput(batchNumber, mfgDate, expDate, qtyText.toIntOrNull() ?: 0)
                                if (err != null) onError(err) else step++
                            }
                            7 -> {
                                if (environment == AppEnvironment.LIVE) {
                                    viewModel.createBrandProductAndBatchLive(
                                        baseUrl = baseUrl,
                                        owner = user,
                                        productAlreadyCreated = productCreatedOnServer,
                                        productId = productId,
                                        brandProductName = brandName,
                                        saltComposition = salt,
                                        strengthMg = strengthText.toIntOrNull() ?: 500,
                                        dosageForm = dosageForm,
                                        therapeuticCategory = category,
                                        unitPrice = priceText.toDoubleOrNull() ?: 0.0,
                                        moq = moqText.toIntOrNull() ?: 1,
                                        schemeDetails = scheme,
                                        batchNumber = batchNumber,
                                        expiryDate = expDate,
                                        quantity = qtyText.toIntOrNull() ?: 0
                                    ) { savedProduct, errMsg ->
                                        if (savedProduct) productCreatedOnServer = true
                                        if (errMsg == null) {
                                            onSuccess("Registered $brandName ($productId) with batch $batchNumber on server.")
                                        } else {
                                            onError(errMsg)
                                        }
                                    }
                                } else {
                                    val imgs = imageLabelsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                    viewModel.registerBrandProductWithBatch(
                                        env = environment,
                                        owner = user,
                                        brandProductName = brandName,
                                        genericName = genericName,
                                        saltComposition = salt,
                                        strengthMg = strengthText.toIntOrNull() ?: 500,
                                        dosageForm = dosageForm,
                                        therapeuticCategory = category,
                                        unitPrice = priceText.toDoubleOrNull() ?: 0.0,
                                        moq = moqText.toIntOrNull() ?: 1,
                                        schemeDetails = scheme,
                                        imageLabels = imgs,
                                        batchNumber = batchNumber,
                                        mfgDate = mfgDate,
                                        expDate = expDate,
                                        quantity = qtyText.toIntOrNull() ?: 0
                                    ).fold(
                                        onSuccess = { onSuccess("Registered ${it.brandProductName} with batch $batchNumber.") },
                                        onFailure = { onError(it.message ?: "Failed") }
                                    )
                                }
                            }
                        }
                    },
                    enabled = (step < 7 || isLiveActive) && !liveUi.isSubmittingAction,
                    modifier = Modifier.weight(1f)
                ) {
                    if (liveUi.isSubmittingAction && step == 7) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Submitting...")
                    } else {
                        Text(
                            when {
                                step < 7 -> "Next"
                                productCreatedOnServer -> "Retry Add Initial Batch"
                                else -> "Create Product & Batch"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandExploreSuppliersTab(
    environment: AppEnvironment,
    baseUrl: String,
    supplierUi: BrandSupplierUiState,
    viewModel: BrandViewModel,
    onRetry: () -> Unit,
    onSelectGeneric: (String) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFormFilter by remember { mutableStateOf("All") }
    var maxPriceText by remember { mutableStateOf("") }
    var specMode by rememberSaveable { mutableStateOf(false) }
    var casInput by remember { mutableStateOf("") }
    var gradeInput by remember { mutableStateOf("") }
    var purityInput by remember { mutableStateOf("") }
    var specFormInput by remember { mutableStateOf("") }
    var specOfferToAdd by remember { mutableStateOf<FactoryOffer?>(null) }

    val availableForms = remember(supplierUi.materials) {
        listOf("All") + supplierUi.materials.flatMap { it.availableForms }.distinct()
    }
    val maxPrice = maxPriceText.toDoubleOrNull()

    val filtered = supplierUi.materials.filter { mat ->
        val matchesText = searchQuery.isBlank() ||
            mat.genericMaterial.contains(searchQuery, ignoreCase = true) ||
            mat.saltComposition.contains(searchQuery, ignoreCase = true)
        val matchesForm = selectedFormFilter == "All" ||
            mat.availableForms.any { it.equals(selectedFormFilter, ignoreCase = true) }
        val matchesPrice = maxPrice == null || (mat.minPrice != null && mat.minPrice <= maxPrice)
        matchesText && matchesForm && matchesPrice
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        if (environment == AppEnvironment.LIVE) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !specMode, onClick = { specMode = false }, label = { Text("By Generic Material") })
                FilterChip(selected = specMode, onClick = { specMode = true }, label = { Text("Search by Chemical Spec") })
            }
            Spacer(Modifier.height(6.dp))
        }

        if (environment == AppEnvironment.LIVE && specMode) {
            PharmaCard {
                Text("Specification Search (LIVE)", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = casInput, onValueChange = { casInput = it }, label = { Text("CAS Number") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = gradeInput, onValueChange = { gradeInput = it }, label = { Text("Chemical Grade") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = purityInput, onValueChange = { purityInput = it }, label = { Text("Min Purity %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = specFormInput, onValueChange = { specFormInput = it }, label = { Text("Dosage Form") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.searchFactoryOffersBySpecLive(
                            baseUrl = baseUrl,
                            casNumber = casInput,
                            chemicalGrade = gradeInput,
                            purityPercentage = purityInput.toBigDecimalOrNull(),
                            dosageForm = specFormInput
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Run Spec Query") }
            }
            Spacer(Modifier.height(8.dp))
            when {
                supplierUi.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                supplierUi.errorMessage != null -> EmptyStateCard(Icons.Default.Explore, "Spec Query Failed", supplierUi.errorMessage)
                supplierUi.specOffers.isEmpty() -> EmptyStateCard(Icons.Default.Explore, "No Spec Results Yet", "Enter CAS, grade, purity, or dosage form and tap Run Spec Query.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(supplierUi.specOffers, key = { "${it.liveSellerId}_${it.productId}" }) { offer ->
                        PharmaCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(offer.factoryCompanyName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    Text("${offer.dosageForm} • ${offer.strength} • CAS ${offer.casNumber ?: "-"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text(Formatters.currency(offer.unitPrice), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                            }
                            Spacer(Modifier.height(6.dp))
                            KeyValueRow("Grade / Purity", "${offer.chemicalGrade ?: "-"} / ${offer.purityPercentage?.let { "$it%" } ?: "-"}")
                            KeyValueRow("MOQ / Available", "${offer.minOrderQuantity ?: 1} / ${offer.availableStock} units")
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { specOfferToAdd = offer },
                                enabled = offer.availableStock > 0 && !offer.liveSellerId.isNullOrBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    when {
                                        offer.liveSellerId.isNullOrBlank() -> "Seller ID Missing in Projection"
                                        offer.availableStock <= 0L -> "Out of Stock"
                                        else -> "Add to Purchasing Cart"
                                    }
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }

            specOfferToAdd?.let { offer ->
                AddOfferQuantityDialog(
                    offer = offer,
                    maxStock = offer.availableStock,
                    onDismiss = { specOfferToAdd = null },
                    onAdd = { qty ->
                        viewModel.addManufacturerOfferToCart(AppEnvironment.LIVE, offer, qty).fold(
                            onSuccess = {
                                specOfferToAdd = null
                                onFeedback("Added $qty units (${offer.productId}) to Brand cart.", false)
                                Result.success(Unit)
                            },
                            onFailure = { Result.failure(it) }
                        )
                    }
                )
            }
            return
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search generic material or salt") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            availableForms.forEach { f ->
                FilterChip(selected = selectedFormFilter == f, onClick = { selectedFormFilter = f }, label = { Text(f) })
            }
            OutlinedTextField(
                value = maxPriceText,
                onValueChange = { maxPriceText = it },
                label = { Text("Max Price ₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.width(120.dp)
            )
        }
        Spacer(Modifier.height(8.dp))

        when {
            supplierUi.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            supplierUi.errorMessage != null -> EmptyStateCard(
                icon = Icons.Default.Explore,
                title = if (environment == AppEnvironment.LIVE) "Live Backend Unavailable" else "Error Loading Materials",
                message = supplierUi.errorMessage,
                actionLabel = "Retry",
                onAction = onRetry
            )
            filtered.isEmpty() -> EmptyStateCard(
                icon = Icons.Default.Explore,
                title = "No Generic Materials Found",
                message = "Try adjusting your search or filter criteria."
            )
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.genericMaterial }) { mat ->
                    PharmaCard(onClick = { onSelectGeneric(mat.genericMaterial) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(mat.genericMaterial, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                            StatusBadge("${mat.competingFactories} Manufacturer(s)", StatusConfirmedBg, StatusConfirmedFg)
                        }
                        Spacer(Modifier.height(4.dp))
                        if (mat.saltComposition.isNotBlank()) {
                            Text("Salt: ${mat.saltComposition}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        if (mat.availableForms.isNotEmpty()) {
                            Text("Forms: ${mat.availableForms.joinToString()}", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val priceRange = if (mat.minPrice != null && mat.maxPrice != null) {
                                "${Formatters.currency(mat.minPrice)} – ${Formatters.currency(mat.maxPrice)}"
                            } else "Price shown in offers"
                            Text(priceRange, style = MaterialTheme.typography.labelLarge, color = TealAccent)
                            Text("Bulk Pool: ${mat.totalBulkAvailable} units", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

private enum class SupplierSort(val label: String) {
    PRICE("Lowest Price"),
    STOCK("Highest Stock"),
    MANUFACTURER("Manufacturer"),
    MOQ("Lowest MOQ"),
    LEAD_TIME("Lead Time"),
    PURITY("Purity")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandSupplierCompareScreen(
    genericName: String,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val supplierUi by viewModel.supplierState.collectAsState()
    val db by viewModel.demoState.collectAsState()
    val liveCart by viewModel.liveCart.collectAsState()
    val cartCount = if (environment == AppEnvironment.LIVE) liveCart.size else db.brandCart.size

    var sortBy by remember { mutableStateOf(SupplierSort.PRICE) }
    var showAll by remember { mutableStateOf(false) }
    var manufacturerFilter by remember { mutableStateOf("All") }
    var leadTimeFilter by remember { mutableStateOf<Int?>(null) }
    var offerToAdd by remember { mutableStateOf<FactoryOffer?>(null) }

    LaunchedEffect(genericName, environment, baseUrl) {
        viewModel.loadFactoryOffers(environment, baseUrl, genericName)
    }

    val manufacturers = remember(supplierUi.selectedOffers) {
        listOf("All") + supplierUi.selectedOffers.map { it.factoryCompanyName }.distinct()
    }

    val filteredAndSorted = supplierUi.selectedOffers.filter { offer ->
        (manufacturerFilter == "All" || offer.factoryCompanyName == manufacturerFilter) &&
            (leadTimeFilter == null || (offer.leadTimeDays != null && offer.leadTimeDays <= leadTimeFilter!!))
    }.let { list ->
        when (sortBy) {
            SupplierSort.PRICE -> list.sortedBy { it.unitPrice }
            SupplierSort.STOCK -> list.sortedByDescending { it.availableStock }
            SupplierSort.MANUFACTURER -> list.sortedBy { it.factoryCompanyName }
            SupplierSort.MOQ -> list.sortedBy { it.minOrderQuantity ?: Int.MAX_VALUE }
            SupplierSort.LEAD_TIME -> list.sortedBy { it.leadTimeDays ?: Int.MAX_VALUE }
            SupplierSort.PURITY -> list.sortedByDescending { it.purityPercentage ?: 0.0 }
        }
    }

    val displayedOffers = if (showAll) filteredAndSorted else filteredAndSorted.take(5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Suppliers: $genericName") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = onOpenCart) {
                        BadgedBox(badge = { if (cartCount > 0) Badge { Text(cartCount.toString()) } }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        }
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
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SupplierSort.entries.forEach { sort ->
                    FilterChip(selected = sortBy == sort, onClick = { sortBy = sort }, label = { Text("Sort: ${sort.label}") })
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                manufacturers.forEach { m ->
                    FilterChip(selected = manufacturerFilter == m, onClick = { manufacturerFilter = m }, label = { Text(m) })
                }
                FilterChip(
                    selected = leadTimeFilter == 5,
                    onClick = { leadTimeFilter = if (leadTimeFilter == 5) null else 5 },
                    label = { Text("Lead <= 5d") }
                )
            }
            Spacer(Modifier.height(6.dp))

            when {
                supplierUi.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                supplierUi.errorMessage != null -> EmptyStateCard(
                    icon = Icons.Default.Explore,
                    title = "Failed to Load Offers",
                    message = supplierUi.errorMessage!!,
                    actionLabel = "Retry",
                    onAction = { viewModel.loadFactoryOffers(environment, baseUrl, genericName) }
                )
                displayedOffers.isEmpty() -> EmptyStateCard(
                    icon = Icons.Default.Explore,
                    title = "No Matching Manufacturer Offers",
                    message = "Adjust filters or search another generic material."
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (showAll) "All Offers (${filteredAndSorted.size})" else "Top ${displayedOffers.size} of ${filteredAndSorted.size} Offers",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyPrimary
                            )
                            if (filteredAndSorted.size > 5) {
                                TextButton(onClick = { showAll = !showAll }) {
                                    Text(if (showAll) "Show Top 5" else "Explore All")
                                }
                            }
                        }
                    }
                    items(displayedOffers, key = { "${it.liveSellerId}_${it.skuId}" }) { offer ->
                        val liveStock = if (environment == AppEnvironment.DEMO) {
                            db.stockFor(offer.skuId).availableQuantity.toLong()
                        } else offer.availableStock
                        val canAdd = liveStock > 0 && (environment == AppEnvironment.DEMO || !offer.liveSellerId.isNullOrBlank())

                        PharmaCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(offer.factoryCompanyName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    Text("${offer.dosageForm} • ${offer.strength}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text(Formatters.currency(offer.unitPrice), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                            }
                            Spacer(Modifier.height(6.dp))
                            KeyValueRow("Chemical Grade", offer.chemicalGrade ?: "Not available yet")
                            KeyValueRow("Purity", offer.purityPercentage?.let { "$it%" } ?: "Not available yet")
                            KeyValueRow("Lead Time", offer.leadTimeDays?.let { "$it days" } ?: "Not available yet")
                            KeyValueRow("MOQ", offer.minOrderQuantity?.toString() ?: "1")
                            KeyValueRow("Available Stock", "$liveStock units", valueColor = TealAccent)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { offerToAdd = offer },
                                enabled = canAdd,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    when {
                                        environment == AppEnvironment.LIVE && offer.liveSellerId.isNullOrBlank() -> "Seller ID Missing in Projection"
                                        liveStock <= 0L -> "Out of Stock"
                                        else -> "Add to Purchasing Cart"
                                    }
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    offerToAdd?.let { offer ->
        val maxStock = if (environment == AppEnvironment.DEMO) {
            db.stockFor(offer.skuId).availableQuantity.toLong()
        } else offer.availableStock
        AddOfferQuantityDialog(
            offer = offer,
            maxStock = maxStock,
            onDismiss = { offerToAdd = null },
            onAdd = { qty ->
                viewModel.addManufacturerOfferToCart(environment, offer, qty).fold(
                    onSuccess = {
                        offerToAdd = null
                        onFeedback("Added $qty units of ${offer.genericName} to Brand cart.", false)
                        Result.success(Unit)
                    },
                    onFailure = { Result.failure(it) }
                )
            }
        )
    }
}

@Composable
private fun AddOfferQuantityDialog(
    offer: FactoryOffer,
    maxStock: Long,
    onDismiss: () -> Unit,
    onAdd: (Int) -> Result<Unit>
) {
    val minQty = offer.minOrderQuantity ?: 1
    var qtyText by remember { mutableStateOf(minQty.toString()) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Purchasing Cart") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${offer.factoryCompanyName} — ${offer.genericName} (${offer.strength})", style = MaterialTheme.typography.bodySmall)
                Text("Unit Price: ${Formatters.currency(offer.unitPrice)} • MOQ: $minQty • Available: $maxStock", style = MaterialTheme.typography.labelMedium, color = TealAccent)
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit); err = null },
                    label = { Text("Order Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = err != null,
                    supportingText = err?.let { msg -> { Text(msg) } }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val qty = qtyText.toIntOrNull() ?: 0
                onAdd(qty).onFailure { err = it.message ?: "Invalid quantity" }
            }) { Text("Add to Cart") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandPurchasingCartScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onOrdersPlaced: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveCart by viewModel.liveCart.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()

    val cartLines = if (environment == AppEnvironment.LIVE) liveCart else db.brandCart
    val grouped = InventoryEngine.groupCartBySeller(cartLines)
    val isLiveActive = environment != AppEnvironment.LIVE || user.accountStatus.equals("ACTIVE", ignoreCase = true)

    var deliveryAddress by remember(user) { mutableStateOf(user.address) }
    var requestedDate by remember { mutableStateOf(LocalDate.now().plusDays(5).toString()) }
    var submittedLiveCheckout by remember { mutableStateOf<CheckoutResponseDto?>(null) }
    var submittedDemoCount by remember { mutableStateOf<Pair<String?, Int>?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (environment == AppEnvironment.LIVE) "LIVE Purchasing Cart" else "Brand Purchasing Cart") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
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
            if (submittedLiveCheckout != null) {
                val res = submittedLiveCheckout!!
                PharmaCard(borderColor = TealAccent) {
                    StatusBadge("LIVE SERVER CHECKOUT CONFIRMED", TealContainer, TealAccent)
                    Spacer(Modifier.height(8.dp))
                    Text("Order ${res.parentOrderId}", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    Text("Grand Total (Server Computed): ${Formatters.currency(res.totalCheckoutAmount.toDouble())}", style = MaterialTheme.typography.titleSmall, color = TealAccent)
                    Spacer(Modifier.height(8.dp))
                    res.packages.forEach { pkg ->
                        Text(
                            "• Package ${pkg.orderId ?: res.parentOrderId} • Seller ${pkg.sellerId ?: "-"}: ${Formatters.currency((pkg.subtotalAmount ?: BigDecimal.ZERO).toDouble())} [${pkg.status ?: "PENDING"}]",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onOrdersPlaced, modifier = Modifier.fillMaxWidth()) {
                        Text("View Placed Orders")
                    }
                }
                return@Column
            }

            if (submittedDemoCount != null) {
                PharmaCard(borderColor = TealAccent) {
                    Text("Demo Checkout Confirmed", style = MaterialTheme.typography.headlineSmall, color = TealAccent)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Parent Ref: ${submittedDemoCount!!.first ?: "-"} • ${submittedDemoCount!!.second} seller-specific order(s) [PENDING, stock reserved]",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onOrdersPlaced, modifier = Modifier.fillMaxWidth()) {
                        Text("View Placed Orders")
                    }
                }
                return@Column
            }

            if (cartLines.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingCart,
                    title = "Purchasing Cart is Empty",
                    message = "Explore generic suppliers and add manufacturer offers to begin checkout.",
                    actionLabel = "Back to Suppliers",
                    onAction = onBack
                )
                return@Column
            }

            if (!isLiveActive) {
                NoticeBanner(
                    text = "Your LIVE account status is ${user.accountStatus}. Submitting checkout requires Admin approval (ACTIVE status).",
                    isWarning = true
                )
            }

            if (grouped.size > 1) {
                NoticeBanner(
                    text = "Multi-manufacturer grouped checkout: Your cart spans ${grouped.size} manufacturers and submits ${grouped.size} seller packages under one parent checkout.",
                    isWarning = false
                )
            }

            grouped.forEach { (_, lines) ->
                val sellerName = lines.first().sellerName
                val subtotal = lines.sumOf { it.lineTotal }
                PharmaCard {
                    Text("Manufacturer: $sellerName", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    Spacer(Modifier.height(8.dp))
                    lines.forEachIndexed { idx, line ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.productName, style = MaterialTheme.typography.titleSmall)
                                val availNote = if (environment == AppEnvironment.DEMO) " • Avail: ${db.stockFor(line.skuId).availableQuantity}" else ""
                                Text("${line.dosageForm} • MOQ: ${line.minOrderQuantity}$availNote", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("${Formatters.currency(line.unitPrice)} / unit", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.removeCartLine(environment, line.skuId) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove ${line.productName}", tint = StatusRejectedFg)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    viewModel.updateCartQty(environment, line.skuId, line.quantity - 5).onFailure {
                                        onFeedback(it.message ?: "Min MOQ reached", true)
                                    }
                                }) { Text("-5") }
                                Text("${line.quantity}", style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(onClick = {
                                    viewModel.updateCartQty(environment, line.skuId, line.quantity + 5).onFailure {
                                        onFeedback(it.message ?: "Cannot increment", true)
                                    }
                                }) { Text("+5") }
                            }
                            Text(Formatters.currency(line.lineTotal), style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Manufacturer Subtotal", style = MaterialTheme.typography.labelLarge)
                        Text(Formatters.currency(subtotal), style = MaterialTheme.typography.titleSmall, color = TealAccent)
                    }
                }
            }

            PharmaCard {
                Text("Checkout & Delivery Details", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = deliveryAddress,
                    onValueChange = { deliveryAddress = it },
                    label = { Text("Brand Receiving Plant / Warehouse Address *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = requestedDate,
                    onValueChange = { requestedDate = it },
                    label = { Text("Requested Delivery Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                val grandTotal = cartLines.sumOf { it.lineTotal }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        if (environment == AppEnvironment.LIVE) "Estimated Total (Authoritative on Server)" else "Grand Total (${grouped.size} order(s))",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(Formatters.currency(grandTotal), style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (deliveryAddress.isBlank()) {
                            onFeedback("Delivery address is required.", true)
                            return@Button
                        }
                        if (environment == AppEnvironment.LIVE) {
                            viewModel.checkoutBrandCartLive(
                                baseUrl = baseUrl,
                                buyerId = user.effectiveLiveId,
                                deliveryAddress = deliveryAddress,
                                requestedDeliveryDate = requestedDate
                            ) { res ->
                                res.fold(
                                    onSuccess = { created ->
                                        submittedLiveCheckout = created
                                        onFeedback("Checkout ${created.parentOrderId} confirmed on server.", false)
                                    },
                                    onFailure = { onFeedback(it.message ?: "Checkout failed", true) }
                                )
                            }
                        } else {
                            viewModel.checkoutBrandCart(user, deliveryAddress, requestedDate).fold(
                                onSuccess = { created ->
                                    submittedDemoCount = created.firstOrNull()?.parentCheckoutId to created.size
                                    onFeedback("Placed ${created.size} order(s) and reserved stock.", false)
                                },
                                onFailure = { onFeedback(it.message ?: "Checkout failed", true) }
                            )
                        }
                    },
                    enabled = isLiveActive && !liveUi.isSubmittingAction,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (liveUi.isSubmittingAction) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Submitting Checkout...")
                    } else {
                        Text(if (environment == AppEnvironment.LIVE) "Submit Grouped LIVE Checkout" else "Submit Purchasing Order(s)")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrandOrdersTab(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    db: DemoDatabaseState,
    liveUi: BrandLiveUiState,
    viewModel: BrandViewModel,
    onRetryLive: () -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) } // 0=incoming, 1=placed, 2=returns (LIVE)
    val received = if (environment == AppEnvironment.LIVE) liveUi.incomingOrders else viewModel.ordersReceived(user.userId, db)
    val placed = if (environment == AppEnvironment.LIVE) liveUi.placedOrders else viewModel.ordersPlaced(user.userId, db)

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(10.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val count = if (environment == AppEnvironment.LIVE) 3 else 2
            SegmentedButton(
                selected = selectedSegment == 0,
                onClick = { selectedSegment = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = count)
            ) {
                Text("Incoming (${received.size})")
            }
            SegmentedButton(
                selected = selectedSegment == 1,
                onClick = { selectedSegment = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = count)
            ) {
                Text("Placed (${placed.size})")
            }
            if (environment == AppEnvironment.LIVE) {
                SegmentedButton(
                    selected = selectedSegment == 2,
                    onClick = { selectedSegment = 2 },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                ) {
                    Text("Returns (${liveUi.returns.size})")
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        if (environment == AppEnvironment.LIVE && selectedSegment == 2) {
            if (liveUi.returns.isEmpty()) {
                EmptyStateCard(Icons.Default.AssignmentReturn, "No Returns Requested", "Return requests submitted by buyers for your products will appear here.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(liveUi.returns, key = { it.returnOrderId ?: "${it.orderId}_${it.sellerId}_${it.createdAt}" }) { ret ->
                        PharmaCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Return ${ret.returnOrderId ?: "Record"}", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                StatusBadge(ret.status ?: "PENDING", TealContainer, TealAccent)
                            }
                            Spacer(Modifier.height(4.dp))
                            val bId = ret.buyer?.userId ?: ret.buyerId
                            KeyValueRow("Order ID", ret.orderId ?: "-")
                            if (!bId.isNullOrBlank()) {
                                KeyValueRow("Buyer ID", bId)
                            }
                            KeyValueRow("Reason", ret.reason ?: "-")
                            KeyValueRow("Submitted", Formatters.dateTime(ret.createdAt))

                            val retId = ret.returnOrderId?.toLongOrNull()
                            if (retId != null && (ret.status == null || ret.status.equals("PENDING", ignoreCase = true))) {
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.updateReturnStatusLive(baseUrl, user.effectiveLiveId, retId, "APPROVED") { res ->
                                                res.fold(
                                                    onSuccess = { onFeedback("Return #$retId approved.", false) },
                                                    onFailure = { onFeedback("Failed to approve return: ${it.localizedMessage}", true) }
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                                    ) {
                                        Text("Accept Return")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.updateReturnStatusLive(baseUrl, user.effectiveLiveId, retId, "REJECTED") { res ->
                                                res.fold(
                                                    onSuccess = { onFeedback("Return #$retId rejected.", false) },
                                                    onFailure = { onFeedback("Failed to reject return: ${it.localizedMessage}", true) }
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Reject Return")
                                    }
                                }
                            } else if (retId != null && ret.status.equals("APPROVED", ignoreCase = true)) {
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        viewModel.updateReturnStatusLive(baseUrl, user.effectiveLiveId, retId, "COMPLETED") { res ->
                                            res.fold(
                                                onSuccess = { onFeedback("Return #$retId marked completed.", false) },
                                                onFailure = { onFeedback("Failed to complete return: ${it.localizedMessage}", true) }
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Mark Completed (Received)")
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
            return
        }

        val showPlaced = selectedSegment == 1
        NoticeBanner(
            text = if (!showPlaced) {
                "INCOMING SALES: Orders placed by Stockists for your branded medicines."
            } else {
                "OUTGOING PURCHASES: Bulk generic orders placed by your Brand to Manufacturers."
            },
            isWarning = false
        )
        Spacer(Modifier.height(8.dp))

        val activeList = if (showPlaced) placed else received
        when {
            environment == AppEnvironment.LIVE && liveUi.isLoading && activeList.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            environment == AppEnvironment.LIVE && liveUi.errorMessage != null && activeList.isEmpty() -> {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "Failed to Load Orders",
                    message = liveUi.errorMessage,
                    actionLabel = "Retry",
                    onAction = onRetryLive
                )
            }
            activeList.isEmpty() -> {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = if (!showPlaced) "No Incoming Stockist Orders" else "No Outgoing Manufacturer Orders",
                    message = if (!showPlaced) "Stockist orders will appear here." else "Place an order via Suppliers."
                )
            }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(activeList, key = { it.packageKey }) { order ->
                    OrderSummaryCard(
                        order = order,
                        partyLabel = if (!showPlaced) "Stockist: ${order.buyerName}" else "Manufacturer: ${order.sellerName}",
                        onClick = { onOpenOrderDetail(order.packageKey) }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandOrderDetailScreen(
    orderKey: String,
    currentUser: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: BrandViewModel,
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
            ?: liveUi.placedOrders.find { it.packageKey == orderKey }
            ?: liveUi.selectedOrderDetail?.takeIf { it.packageKey == orderKey }
    }

    var confirmAction by remember { mutableStateOf<String?>(null) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showReturnDialog by remember { mutableStateOf(false) }

    if (order == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Order $orderKey") },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                if (environment == AppEnvironment.LIVE && liveUi.isLoading) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    EmptyStateCard(Icons.Default.ReceiptLong, "Order Not Found", liveUi.errorMessage ?: "Order $orderKey unavailable.", "Back", onBack)
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order ${order.displayOrderId}") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->

        val isIncomingSale = if (environment == AppEnvironment.LIVE) {
            order.liveSellerId == currentUser.effectiveLiveId
        } else {
            order.sellerId == currentUser.userId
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
            PharmaCard(borderColor = if (isIncomingSale) TealAccent else SlateBlueSecondary) {
                StatusBadge(
                    text = if (isIncomingSale) "ORDER RECEIVED FROM STOCKIST" else "ORDER PLACED WITH MANUFACTURER",
                    bgColor = if (isIncomingSale) TealContainer else StatusConfirmedBg,
                    fgColor = if (isIncomingSale) TealAccent else StatusConfirmedFg
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Order ${order.displayOrderId}", style = MaterialTheme.typography.headlineSmall)
                    OrderStatusChip(order.status)
                }
                Spacer(Modifier.height(6.dp))
                KeyValueRow(if (isIncomingSale) "Stockist" else "Manufacturer", if (isIncomingSale) order.buyerName else order.sellerName)
                KeyValueRow("Date", Formatters.date(order.createdAt))
                order.parentCheckoutId?.let { KeyValueRow("Parent Checkout Ref", it) }
                order.estimatedDeliveryDate?.let { KeyValueRow("Est. Delivery (Demo)", Formatters.date(it)) }
                order.subtotalAmount?.let { KeyValueRow("Subtotal", Formatters.currency(it)) }
                order.logisticsCost?.let { KeyValueRow("Logistics Cost", Formatters.currency(it)) }
                order.rejectionReason?.let { KeyValueRow("Note / Reason", it, valueColor = StatusRejectedFg) }
            }

            CopyableAddressBox("Delivery Location", order.deliveryAddress, onCopied = { onFeedback(it, false) })

            PharmaCard {
                Text("Line Items", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(8.dp))
                order.items.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                    Text("${item.productName} (${item.dosageForm} • ${item.strength})", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.quantity} x ${Formatters.currency(item.unitPrice)}", style = MaterialTheme.typography.bodySmall)
                        Text(Formatters.currency(item.lineTotal), style = MaterialTheme.typography.titleSmall)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Order Value", style = MaterialTheme.typography.titleMedium)
                    Text(Formatters.currency(order.totalAmount), style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                }
            }

            if (environment == AppEnvironment.LIVE) {
                if (isIncomingSale) {
                    when (order.status) {
                        OrderStatus.PENDING -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { confirmAction = "CANCEL_LIVE" },
                                    enabled = !liveUi.isSubmittingAction,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cancel Package") }
                                Button(
                                    onClick = { confirmAction = "CONFIRM_LIVE" },
                                    enabled = !liveUi.isSubmittingAction,
                                    modifier = Modifier.weight(1f)
                                ) { Text("Confirm Order") }
                            }
                            NoticeBanner(
                                text = "REJECTED order status is not available in LIVE backend (use Cancel Package instead).",
                                isWarning = false
                            )
                        }
                        OrderStatus.CONFIRMED -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { confirmAction = "CANCEL_LIVE" },
                                    enabled = !liveUi.isSubmittingAction,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cancel Package") }
                                Button(
                                    onClick = { confirmAction = "DISPATCH_LIVE" },
                                    enabled = !liveUi.isSubmittingAction,
                                    modifier = Modifier.weight(1f)
                                ) { Text("Mark Dispatched") }
                            }
                        }
                        OrderStatus.DISPATCHED -> Button(
                            onClick = { confirmAction = "DELIVER_LIVE" },
                            enabled = !liveUi.isSubmittingAction,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Mark Delivered (Deduct Physical Stock)") }
                        else -> {}
                    }
                } else {
                    if (order.status == OrderStatus.DELIVERED) {
                        Button(
                            onClick = { showReturnDialog = true },
                            enabled = !liveUi.isSubmittingAction,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AssignmentReturn, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Request Return for Package")
                        }
                    } else if (order.status != OrderStatus.CANCELLED) {
                        NoticeBanner(
                            text = "In LIVE mode, status updates (confirm/dispatch/deliver/cancel) are restricted to the Manufacturer seller or Admin. Returns open after DELIVERED.",
                            isWarning = false
                        )
                    }
                }
            } else {
                // Preserved DEMO controls
                if (isIncomingSale) {
                    when (order.status) {
                        OrderStatus.PENDING -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showRejectDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                                modifier = Modifier.weight(1f)
                            ) { Text("Reject") }
                            Button(onClick = { confirmAction = "CONFIRM" }, modifier = Modifier.weight(1f)) { Text("Confirm Order") }
                        }
                        OrderStatus.CONFIRMED -> Button(onClick = { confirmAction = "DISPATCH" }, modifier = Modifier.fillMaxWidth()) { Text("Dispatch to Stockist") }
                        OrderStatus.DISPATCHED -> Button(onClick = { confirmAction = "DELIVER" }, modifier = Modifier.fillMaxWidth()) { Text("Mark Delivered (Deduct Stock)") }
                        else -> {}
                    }
                } else {
                    if (order.status == OrderStatus.PENDING || order.status == OrderStatus.CONFIRMED) {
                        OutlinedButton(
                            onClick = { showCancelDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Cancel Outgoing Order (Demo)") }
                    }
                }
            }
        }
    }

    confirmAction?.let { act ->
        val (title, msg, targetStatus) = when (act) {
            "CONFIRM_LIVE" -> Triple("Confirm Order ${order.displayOrderId}?", "Commits seller fulfillment and retains inventory reservation.", OrderStatus.CONFIRMED)
            "DISPATCH_LIVE" -> Triple("Dispatch Order ${order.displayOrderId}?", "Marks package DISPATCHED on server.", OrderStatus.DISPATCHED)
            "DELIVER_LIVE" -> Triple("Deliver Order ${order.displayOrderId}?", "Deducts FEFO batch stock on the Spring Boot server.", OrderStatus.DELIVERED)
            "CANCEL_LIVE" -> Triple("Cancel Order ${order.displayOrderId}?", "Cancels package and releases reserved stock on server.", OrderStatus.CANCELLED)
            "CONFIRM" -> Triple("Confirm Stockist Order #${order.orderId}?", "Updates shared DEMO status and retains stock reservation.", OrderStatus.CONFIRMED)
            "DISPATCH" -> Triple("Dispatch Order #${order.orderId}?", "Marks consignment in-transit in DEMO.", OrderStatus.DISPATCHED)
            else -> Triple("Deliver Order #${order.orderId}?", "Deducts physical batch stock once and releases reservation.", OrderStatus.DELIVERED)
        }
        ConfirmationDialog(
            title = title,
            message = msg,
            confirmLabel = "Proceed",
            isDestructive = act == "CANCEL_LIVE",
            onConfirm = {
                confirmAction = null
                if (environment == AppEnvironment.LIVE) {
                    viewModel.updateLivePackageStatus(
                        baseUrl = baseUrl,
                        brandId = currentUser.effectiveLiveId,
                        orderId = order.liveOrderId ?: liveOrderId,
                        sellerId = order.liveSellerId ?: liveSellerId,
                        status = targetStatus
                    ) { res ->
                        res.fold(
                            onSuccess = { onFeedback("Package updated to ${targetStatus.label}.", false) },
                            onFailure = { onFeedback(it.message ?: "Status update failed", true) }
                        )
                    }
                } else {
                    val res = when (act) {
                        "CONFIRM" -> viewModel.confirmIncomingOrder(order.orderId)
                        "DISPATCH" -> viewModel.dispatchIncomingOrder(order.orderId)
                        else -> viewModel.deliverIncomingOrder(order.orderId)
                    }
                    res.fold(
                        onSuccess = { onFeedback("Order #${order.orderId} updated.", false) },
                        onFailure = { onFeedback(it.message ?: "Failed", true) }
                    )
                }
            },
            onDismiss = { confirmAction = null }
        )
    }

    if (showRejectDialog) {
        ReasonInputDialog(
            title = "Reject Stockist Order #${order.orderId}",
            message = "Releases reserved stock immediately (Demo status).",
            fieldLabel = "Rejection Reason",
            confirmLabel = "Reject Order",
            onConfirm = { reason ->
                viewModel.rejectIncomingOrder(order.orderId, reason).fold(
                    onSuccess = { showRejectDialog = false; onFeedback("Order #${order.orderId} rejected.", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showRejectDialog = false }
        )
    }

    if (showCancelDialog) {
        ReasonInputDialog(
            title = "Cancel Outgoing Order #${order.orderId}",
            message = "Cancelling in Demo mode releases reserved manufacturer stock.",
            fieldLabel = "Cancellation Reason (Optional)",
            confirmLabel = "Cancel Order",
            onConfirm = { reason ->
                viewModel.cancelPlacedOrder(order.orderId, reason).fold(
                    onSuccess = { showCancelDialog = false; onFeedback("Order #${order.orderId} cancelled; manufacturer stock released.", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    if (showReturnDialog && !order.liveOrderId.isNullOrBlank() && !order.liveSellerId.isNullOrBlank()) {
        ReasonInputDialog(
            title = "Request Return for ${order.displayOrderId}",
            message = "Submits a return request for all ${order.items.size} line item(s) to POST /api/pharmaos1/orders/returns.",
            fieldLabel = "Return Reason *",
            confirmLabel = "Submit Return",
            requireReason = true,
            isDestructive = false,
            onConfirm = { reason ->
                showReturnDialog = false
                viewModel.submitReturnLive(
                    baseUrl = baseUrl,
                    brandId = currentUser.effectiveLiveId,
                    orderId = order.liveOrderId,
                    sellerId = order.liveSellerId,
                    items = order.items,
                    reason = reason
                ) { res ->
                    res.fold(
                        onSuccess = { ret -> onFeedback("Return ${ret.returnOrderId ?: ""} submitted.", false) },
                        onFailure = { onFeedback(it.message ?: "Return submission failed", true) }
                    )
                }
            },
            onDismiss = { showReturnDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandProfileScreen(
    user: UserAccount,
    environment: AppEnvironment,
    onBack: () -> Unit,
    onSaveProfile: (UserAccount) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var orgName by remember(user) { mutableStateOf(user.organizationName) }
    var username by remember(user) { mutableStateOf(user.username) }
    var address by remember(user) { mutableStateOf(user.address) }
    var email by remember(user) { mutableStateOf(user.email) }
    var phone by remember(user) { mutableStateOf(user.phone) }
    var contactName by remember(user) { mutableStateOf(user.contactPersonName) }
    var contactPhone by remember(user) { mutableStateOf(user.contactPersonPhone) }
    var licenseNo by remember(user) { mutableStateOf(user.licenseNumber) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Brand Profile") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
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
                    Text(user.organizationName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    DocVerificationChip(user.verificationStatus)
                }
                Spacer(Modifier.height(8.dp))
                if (!editing) {
                    KeyValueRow("Brand / Branch Name", user.organizationName)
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
                        KeyValueRow("License ID", user.licenseNumber)
                        KeyValueRow("Documents", user.attachedDocuments.joinToString())
                    }
                    Spacer(Modifier.height(10.dp))
                    if (environment == AppEnvironment.LIVE) {
                        NoticeBanner(
                            text = "Profile updates and document uploads are not available in LIVE mode yet (no backend endpoints).",
                            isWarning = false
                        )
                    } else {
                        Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) { Text("Edit Profile (Demo)") }
                    }
                } else {
                    OutlinedTextField(value = orgName, onValueChange = { orgName = it }, label = { Text("Brand / Branch Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(10) }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = contactName, onValueChange = { contactName = it }, label = { Text("Contact Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = contactPhone, onValueChange = { contactPhone = it.filter(Char::isDigit).take(10) }, label = { Text("Contact Phone") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = licenseNo, onValueChange = { licenseNo = it }, label = { Text("License ID") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { editing = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(onClick = {
                            onSaveProfile(
                                user.copy(
                                    organizationName = orgName.trim(),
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
                        }, modifier = Modifier.weight(1f)) { Text("Save") }
                    }
                }
            }
        }
    }
}

package com.pharmaos.app.ui.manufacturer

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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.DosageFormOffering
import com.pharmaos.app.data.model.ManufacturerProduct
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.ui.common.ConfirmationDialog
import com.pharmaos.app.ui.common.CopyableAddressBox
import com.pharmaos.app.ui.common.DocVerificationChip
import com.pharmaos.app.ui.common.EmptyStateCard
import com.pharmaos.app.ui.common.KeyValueRow
import com.pharmaos.app.ui.common.MetricCard
import com.pharmaos.app.ui.common.NoticeBanner
import com.pharmaos.app.ui.common.OrderStatusChip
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
    nearExpiryThresholdDays: Int,
    viewModel: ManufacturerViewModel,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenOrderDetail: (Int) -> Unit,
    onUpdateProfile: (UserAccount) -> Unit,
    onOpenSettings: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(MfgTab.HOME) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.organizationName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text("Manufacturer Portal", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                actions = {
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
                    contentColor = androidx.compose.ui.graphics.Color.White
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
            if (environment == AppEnvironment.LIVE) {
                NoticeBanner(
                    text = "LIVE Mode: Manufacturer product, batch, and seller incoming-order endpoints are NOT IMPLEMENTED IN CURRENT BACKEND. Switch to DEMO mode in Config to demonstrate full Manufacturer operations.",
                    isWarning = true,
                    modifier = Modifier.padding(12.dp)
                )
            }
            when (selectedTab) {
                MfgTab.HOME -> ManufacturerHomeTab(
                    user = user,
                    db = db,
                    nearExpiryThresholdDays = nearExpiryThresholdDays,
                    viewModel = viewModel,
                    onGoToProducts = { selectedTab = MfgTab.PRODUCTS },
                    onGoToOrders = { selectedTab = MfgTab.ORDERS },
                    onOpenAddProduct = onOpenAddProduct,
                    onOpenOrderDetail = onOpenOrderDetail
                )
                MfgTab.PRODUCTS -> ManufacturerProductsTab(
                    user = user,
                    db = db,
                    viewModel = viewModel,
                    onOpenProductDetail = onOpenProductDetail,
                    onOpenAddProduct = onOpenAddProduct
                )
                MfgTab.ORDERS -> ManufacturerOrdersTab(
                    user = user,
                    db = db,
                    viewModel = viewModel,
                    onOpenOrderDetail = onOpenOrderDetail
                )
                MfgTab.PROFILE -> ManufacturerProfileTab(
                    user = user,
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
    db: DemoDatabaseState,
    nearExpiryThresholdDays: Int,
    viewModel: ManufacturerViewModel,
    onGoToProducts: () -> Unit,
    onGoToOrders: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenOrderDetail: (Int) -> Unit
) {
    val myProducts = viewModel.productsFor(user.userId, db)
    val myOrders = viewModel.incomingOrdersFor(user.userId, db)
    val activeOrders = myOrders.filter {
        it.status == OrderStatus.PENDING || it.status == OrderStatus.CONFIRMED || it.status == OrderStatus.DISPATCHED
    }
    val allMySkus = myProducts.flatMap { it.forms.map { f -> f.skuId } }
    val totalAvailable = allMySkus.sumOf { db.stockFor(it).availableQuantity }
    val totalReserved = allMySkus.sumOf { db.stockFor(it).reservedQuantity }
    val totalPhysical = allMySkus.sumOf { db.stockFor(it).physicalQuantity }
    val topOrdered = viewModel.topOrderedGenerics(user.userId, db)
    val nearExpiry = viewModel.nearExpiryAlerts(user.userId, db, nearExpiryThresholdDays)
    val lowStock = viewModel.lowStockSkuAlerts(user.userId, db)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        if (myProducts.isEmpty() && myOrders.isEmpty()) {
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
                    value = myProducts.size.toString(),
                    subtitle = "${allMySkus.size} dosage forms",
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
                        Text(Formatters.quantity(totalAvailable), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                    }
                    Column {
                        Text("Physical Batches", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(Formatters.quantity(totalPhysical), style = MaterialTheme.typography.titleSmall)
                    }
                    Column {
                        Text("Reserved", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(Formatters.quantity(totalReserved), style = MaterialTheme.typography.titleSmall, color = WarningFg)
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
                    Text("Stock & Expiry Alerts (Demo)", style = MaterialTheme.typography.titleSmall, color = WarningFg)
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
            items(myOrders.take(4), key = { it.orderId }) { order ->
                OrderSummaryCard(order = order, partyLabel = order.buyerName, onClick = { onOpenOrderDetail(order.orderId) })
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
    db: DemoDatabaseState,
    viewModel: ManufacturerViewModel,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFormFilter by remember { mutableStateOf("All") }
    var inStockOnly by remember { mutableStateOf(false) }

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
    viewModel: ManufacturerViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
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
    viewModel: ManufacturerViewModel,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(1) }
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
                text = "Product registration + first batch are handled as one logical operation in Demo mode (atomic backend endpoint is NOT IMPLEMENTED IN CURRENT BACKEND).",
                isWarning = false
            )

            when (step) {
                1 -> {
                    Text("Step 1: Generic Medicine Information", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = genericName, onValueChange = { genericName = it }, label = { Text("Generic Medicine Name *") }, placeholder = { Text("e.g., Ibuprofen") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = casNumber, onValueChange = { casNumber = it }, label = { Text("CAS Number") }, placeholder = { Text("e.g., 15687-27-1") }, modifier = Modifier.fillMaxWidth())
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
                        KeyValueRow("Generic Name", genericName)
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
                    OutlinedButton(onClick = { step-- }, modifier = Modifier.weight(1f)) {
                        Text("Previous")
                    }
                }
                Button(
                    onClick = {
                        when (step) {
                            1 -> if (genericName.isBlank()) onError("Generic medicine name is required.") else step++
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
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (step < 6) "Next" else "Submit Product & Batch")
                }
            }
        }
    }
}

@Composable
private fun ManufacturerOrdersTab(
    user: UserAccount,
    db: DemoDatabaseState,
    viewModel: ManufacturerViewModel,
    onOpenOrderDetail: (Int) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<OrderStatus?>(null) }
    val orders = viewModel.incomingOrdersFor(user.userId, db)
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
            OrderStatus.entries.forEach { st ->
                val count = orders.count { it.status == st }
                FilterChip(
                    selected = selectedFilter == st,
                    onClick = { selectedFilter = st },
                    label = { Text("${st.label} ($count)") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.LocalShipping,
                title = "No Orders Found",
                message = "No incoming brand orders match the selected status filter."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.orderId }) { order ->
                    OrderSummaryCard(order = order, partyLabel = order.buyerName, onClick = { onOpenOrderDetail(order.orderId) })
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
            Text("Order #${order.orderId}", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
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
    orderId: Int,
    environment: AppEnvironment,
    viewModel: ManufacturerViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val order = db.orders.find { it.orderId == orderId }
    var pendingAction by remember { mutableStateOf<String?>(null) }
    var showRejectDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order #$orderId") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (order == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                EmptyStateCard(Icons.Default.ReceiptLong, "Order Not Found", "Order #$orderId could not be located.", "Back", onBack)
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
                    Text("Order #${order.orderId}", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    OrderStatusChip(order.status)
                }
                Spacer(Modifier.height(6.dp))
                KeyValueRow("Buying Brand", order.buyerName)
                KeyValueRow("Order Date", Formatters.date(order.createdAt))
                KeyValueRow("Requested Delivery", order.requestedDeliveryDate?.let { Formatters.date(it) } ?: "Not specified")
                KeyValueRow("Est. Delivery (Demo)", order.estimatedDeliveryDate?.let { Formatters.date(it) } ?: "Set upon confirmation")
                if (order.logisticsCost != null) {
                    KeyValueRow("Logistics Cost (Demo)", Formatters.currency(order.logisticsCost))
                }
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

            // Lifecycle Action Buttons
            when (order.status) {
                OrderStatus.PENDING -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showRejectDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reject Order")
                        }
                        Button(
                            onClick = { pendingAction = "CONFIRM" },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Accept / Confirm")
                        }
                    }
                }
                OrderStatus.CONFIRMED -> {
                    Button(
                        onClick = { pendingAction = "DISPATCH" },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark Dispatched")
                    }
                }
                OrderStatus.DISPATCHED -> {
                    Button(
                        onClick = { pendingAction = "DELIVER" },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark Delivered (Deduct Physical Stock)")
                    }
                }
                else -> {}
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
        val (title, msg, label) = when (act) {
            "CONFIRM" -> Triple("Confirm Order #$orderId?", "Confirming commits to fulfilling this brand indent. Reserved stock remains held.", "Confirm Order")
            "DISPATCH" -> Triple("Dispatch Order #$orderId?", "Marks consignment as in-transit. Stock reservation remains held until delivery.", "Mark Dispatched")
            else -> Triple("Deliver Order #$orderId?", "Delivery deducts physical batch stock once (FEFO) and releases the reservation.", "Confirm Delivery")
        }
        ConfirmationDialog(
            title = title,
            message = msg,
            confirmLabel = label,
            onConfirm = {
                val res = when (act) {
                    "CONFIRM" -> viewModel.confirmOrder(environment, orderId)
                    "DISPATCH" -> viewModel.dispatchOrder(environment, orderId)
                    else -> viewModel.deliverOrder(environment, orderId)
                }
                pendingAction = null
                res.fold(
                    onSuccess = { onFeedback("Order #$orderId updated.", false) },
                    onFailure = { onFeedback(it.message ?: "Action failed", true) }
                )
            },
            onDismiss = { pendingAction = null }
        )
    }

    if (showRejectDialog) {
        ReasonInputDialog(
            title = "Reject Order #$orderId",
            message = "Rejecting releases the reserved stock immediately without deducting physical batch quantities (simulated in Demo mode).",
            fieldLabel = "Rejection Reason (Optional)",
            confirmLabel = "Reject Order",
            requireReason = false,
            onConfirm = { reason ->
                val res = viewModel.rejectOrder(environment, orderId, reason)
                showRejectDialog = false
                res.fold(
                    onSuccess = { onFeedback("Order #$orderId rejected and reservation released.", false) },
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
                text = "Document verification is controlled by Compliance Admin. Uploading or editing legal document IDs here does not mark them verified.",
                isWarning = false
            )
            Spacer(Modifier.height(10.dp))
            if (!editing) {
                KeyValueRow("Unit Name", user.organizationName)
                KeyValueRow("Username", user.username)
                KeyValueRow("Address", user.address)
                KeyValueRow("Email", user.email)
                KeyValueRow("Phone", user.phone)
                KeyValueRow("Contact Person", "${user.contactPersonName} (${user.contactPersonPhone})")
                KeyValueRow("Form 25 / GMP ID", user.licenseNumber)
                KeyValueRow("Attachments", user.attachedDocuments.joinToString())
                Spacer(Modifier.height(10.dp))
                Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Edit Profile (Demo)")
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

// Shared Manufacturer Dialogs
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

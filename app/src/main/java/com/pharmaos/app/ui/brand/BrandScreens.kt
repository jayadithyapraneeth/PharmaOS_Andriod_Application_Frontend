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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.ui.text.font.FontWeight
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
import com.pharmaos.app.data.model.BrandProduct
import com.pharmaos.app.data.model.FactoryOffer
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.domain.InventoryEngine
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
import com.pharmaos.app.ui.common.StatusBadge
import com.pharmaos.app.ui.manufacturer.AddBatchDialog
import com.pharmaos.app.ui.manufacturer.OrderSummaryCard
import java.time.LocalDate

private enum class BrandTab { HOME, PRODUCTS, EXPLORE, ORDERS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandMainScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: BrandViewModel,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenSupplierCompare: (String) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderDetail: (Int) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val supplierUi by viewModel.supplierState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(BrandTab.HOME) }

    LaunchedEffect(selectedTab, environment, baseUrl) {
        if (selectedTab == BrandTab.EXPLORE) {
            viewModel.loadGenericMaterials(environment, baseUrl)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.organizationName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text("Brand Portal • Buy & Sell", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenCart) {
                        BadgedBox(
                            badge = {
                                if (db.brandCart.isNotEmpty()) {
                                    Badge { Text(db.brandCart.size.toString()) }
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
            when (selectedTab) {
                BrandTab.HOME -> BrandHomeTab(
                    user = user,
                    db = db,
                    viewModel = viewModel,
                    onGoProducts = { selectedTab = BrandTab.PRODUCTS },
                    onGoExplore = { selectedTab = BrandTab.EXPLORE },
                    onGoOrders = { selectedTab = BrandTab.ORDERS },
                    onOpenAddProduct = onOpenAddProduct,
                    onOpenOrderDetail = onOpenOrderDetail
                )
                BrandTab.PRODUCTS -> BrandProductsTab(
                    user = user,
                    db = db,
                    viewModel = viewModel,
                    onOpenProductDetail = onOpenProductDetail,
                    onOpenAddProduct = onOpenAddProduct
                )
                BrandTab.EXPLORE -> BrandExploreSuppliersTab(
                    environment = environment,
                    supplierUi = supplierUi,
                    onRetry = { viewModel.loadGenericMaterials(environment, baseUrl) },
                    onSelectGeneric = onOpenSupplierCompare
                )
                BrandTab.ORDERS -> BrandOrdersTab(
                    user = user,
                    db = db,
                    viewModel = viewModel,
                    onOpenOrderDetail = onOpenOrderDetail
                )
            }
        }
    }
}

@Composable
private fun BrandHomeTab(
    user: UserAccount,
    db: DemoDatabaseState,
    viewModel: BrandViewModel,
    onGoProducts: () -> Unit,
    onGoExplore: () -> Unit,
    onGoOrders: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenOrderDetail: (Int) -> Unit
) {
    val myProducts = viewModel.myBrandedProducts(user.userId, db)
    val received = viewModel.ordersReceived(user.userId, db)
    val placed = viewModel.ordersPlaced(user.userId, db)
    val activePlaced = placed.filter { it.status == OrderStatus.PENDING || it.status == OrderStatus.CONFIRMED || it.status == OrderStatus.DISPATCHED }
    val topProducts = viewModel.topOrderedBrandProducts(user.userId, db)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            PharmaCard(borderColor = TealAccent.copy(alpha = 0.45f)) {
                StatusBadge("SELLING TO STOCKISTS", TealContainer, TealAccent)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Branded Products",
                        value = myProducts.count { it.isAvailable }.toString(),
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
                        value = "${db.brandCart.size} SKU(s)",
                        subtitle = "${activePlaced.sumOf { it.items.size }} line(s) in transit/pending",
                        accentColor = NavyPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onGoExplore
                    )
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
            items(received.take(3), key = { "rec_${it.orderId}" }) { order ->
                OrderSummaryCard(order = order, partyLabel = "Buyer: ${order.buyerName}", onClick = { onOpenOrderDetail(order.orderId) })
            }
        }

        item { SectionHeader("Recent Purchasing Activity (To Manufacturers)", "View All", onGoOrders) }
        if (placed.isEmpty()) {
            item { EmptyStateCard(Icons.Default.Explore, "No Manufacturer Orders", "Explore generic suppliers to place bulk sourcing orders.", "Explore Suppliers", onGoExplore) }
        } else {
            items(placed.take(3), key = { "plc_${it.orderId}" }) { order ->
                OrderSummaryCard(order = order, partyLabel = "Supplier: ${order.sellerName}", onClick = { onOpenOrderDetail(order.orderId) })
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
    db: DemoDatabaseState,
    viewModel: BrandViewModel,
    onOpenProductDetail: (String) -> Unit,
    onOpenAddProduct: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val products = viewModel.myBrandedProducts(user.userId, db).filter {
        query.isBlank() ||
            it.brandProductName.contains(query, ignoreCase = true) ||
            it.genericName.contains(query, ignoreCase = true) ||
            it.saltComposition.contains(query, ignoreCase = true)
    }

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
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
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
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(1) }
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
                text = "Product creation + first batch is a single logical operation in Demo mode (future backend transaction).",
                isWarning = false
            )
            when (step) {
                1 -> {
                    Text("1. Brand-Given Medicine Name", style = MaterialTheme.typography.titleMedium)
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
                    OutlinedTextField(value = imageLabelsText, onValueChange = { imageLabelsText = it }, label = { Text("Image Labels (comma-separated)") }, modifier = Modifier.fillMaxWidth())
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
                if (step > 1) OutlinedButton(onClick = { step-- }, modifier = Modifier.weight(1f)) { Text("Previous") }
                Button(
                    onClick = {
                        when (step) {
                            1 -> if (brandName.isBlank()) onError("Brand product name is required.") else step++
                            2 -> if (genericName.isBlank()) onError("Generic name is required.") else step++
                            3 -> if (salt.isBlank() || (strengthText.toIntOrNull() ?: 0) <= 0) onError("Salt and positive strength are required.") else step++
                            4 -> if ((priceText.toDoubleOrNull() ?: 0.0) <= 0 || (moqText.toIntOrNull() ?: 0) <= 0) onError("Price and MOQ must be positive.") else step++
                            5 -> step++
                            6 -> {
                                val err = InventoryEngine.validateBatchInput(batchNumber, mfgDate, expDate, qtyText.toIntOrNull() ?: 0)
                                if (err != null) onError(err) else step++
                            }
                            7 -> {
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
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (step < 7) "Next" else "Create Product & Batch")
                }
            }
        }
    }
}

@Composable
private fun BrandExploreSuppliersTab(
    environment: AppEnvironment,
    supplierUi: BrandSupplierUiState,
    onRetry: () -> Unit,
    onSelectGeneric: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFormFilter by remember { mutableStateOf("All") }
    var maxPriceText by remember { mutableStateOf("") }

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
                        Text("Salt: ${mat.saltComposition}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
                        BadgedBox(badge = { if (db.brandCart.isNotEmpty()) Badge { Text(db.brandCart.size.toString()) } }) {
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
                    items(displayedOffers, key = { it.skuId }) { offer ->
                        val liveStock = if (environment == AppEnvironment.DEMO) {
                            db.stockFor(offer.skuId).availableQuantity.toLong()
                        } else offer.availableStock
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
                            KeyValueRow("MOQ", offer.minOrderQuantity?.toString() ?: "Not available yet")
                            KeyValueRow("Available Stock", "$liveStock units", valueColor = TealAccent)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { offerToAdd = offer },
                                enabled = environment == AppEnvironment.DEMO && liveStock > 0,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (environment == AppEnvironment.DEMO) "Add to Purchasing Cart" else "Switch to DEMO for Cart")
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    offerToAdd?.let { offer ->
        val minQty = offer.minOrderQuantity ?: 1
        var qtyText by remember { mutableStateOf(minQty.toString()) }
        var err by remember { mutableStateOf<String?>(null) }
        val maxStock = db.stockFor(offer.skuId).availableQuantity
        AlertDialog(
            onDismissRequest = { offerToAdd = null },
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
                    viewModel.addManufacturerOfferToCart(offer, qty).fold(
                        onSuccess = {
                            offerToAdd = null
                            onFeedback("Added $qty units of ${offer.genericName} to Brand cart.", false)
                        },
                        onFailure = { err = it.message }
                    )
                }) { Text("Add to Cart") }
            },
            dismissButton = { OutlinedButton(onClick = { offerToAdd = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandPurchasingCartScreen(
    user: UserAccount,
    environment: AppEnvironment,
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onOrdersPlaced: (List<OrderRecord>) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val grouped = InventoryEngine.groupCartBySeller(db.brandCart)
    var deliveryAddress by remember(user) { mutableStateOf(user.address) }
    var requestedDate by remember { mutableStateOf(LocalDate.now().plusDays(5).toString()) }
    var submittedOrders by remember { mutableStateOf<List<OrderRecord>?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Brand Purchasing Cart") },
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
            if (submittedOrders != null) {
                PharmaCard(borderColor = TealAccent) {
                    Text("Demo Checkout Confirmed", style = MaterialTheme.typography.headlineSmall, color = TealAccent)
                    Spacer(Modifier.height(6.dp))
                    submittedOrders!!.firstOrNull()?.parentCheckoutId?.let { chk ->
                        Text("Parent Checkout Reference: $chk (split into ${submittedOrders!!.size} seller-specific orders)", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    submittedOrders!!.forEach { ord ->
                        Text("• Order #${ord.orderId} -> ${ord.sellerName}: ${Formatters.currency(ord.totalAmount)} [PENDING, stock reserved]", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { onOrdersPlaced(submittedOrders!!) }, modifier = Modifier.fillMaxWidth()) {
                        Text("View Placed Orders")
                    }
                }
                return@Column
            }

            if (db.brandCart.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingCart,
                    title = "Purchasing Cart is Empty",
                    message = "Explore generic suppliers and add manufacturer offers to begin checkout.",
                    actionLabel = "Back to Suppliers",
                    onAction = onBack
                )
                return@Column
            }

            if (grouped.size > 1) {
                NoticeBanner(
                    text = "Multi-manufacturer checkout: Your cart spans ${grouped.size} manufacturers. Because the backend order schema supports one seller per order, checkout creates separate seller-specific child orders under a parent checkout reference (Demo).",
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
                        val avail = db.stockFor(line.skuId).availableQuantity
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.productName, style = MaterialTheme.typography.titleSmall)
                                Text("${line.dosageForm} • MOQ: ${line.minOrderQuantity} • Avail: $avail", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("${Formatters.currency(line.unitPrice)} / unit", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.removeCartLine(line.skuId) }) {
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
                                    viewModel.updateCartQty(line.skuId, line.quantity - 5).onFailure {
                                        onFeedback(it.message ?: "Min MOQ reached", true)
                                    }
                                }) { Text("-5") }
                                Text("${line.quantity}", style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(onClick = {
                                    viewModel.updateCartQty(line.skuId, line.quantity + 5).onFailure {
                                        onFeedback(it.message ?: "Exceeds available stock", true)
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
                OutlinedTextField(value = deliveryAddress, onValueChange = { deliveryAddress = it }, label = { Text("Brand Receiving Plant / Warehouse Address *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = requestedDate, onValueChange = { requestedDate = it }, label = { Text("Requested Delivery Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                val grandTotal = db.brandCart.sumOf { it.lineTotal }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Grand Total (${grouped.size} order(s))", style = MaterialTheme.typography.titleMedium)
                    Text(Formatters.currency(grandTotal), style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (environment == AppEnvironment.LIVE) {
                            onFeedback("Multi-manufacturer checkout & address capture require backend upgrades. Switch to DEMO mode.", true)
                        } else {
                            viewModel.checkoutBrandCart(user, deliveryAddress, requestedDate).fold(
                                onSuccess = { created ->
                                    submittedOrders = created
                                    onFeedback("Placed ${created.size} order(s) and reserved stock.", false)
                                },
                                onFailure = { onFeedback(it.message ?: "Checkout failed", true) }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Submit Purchasing Order(s)")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrandOrdersTab(
    user: UserAccount,
    db: DemoDatabaseState,
    viewModel: BrandViewModel,
    onOpenOrderDetail: (Int) -> Unit
) {
    var showPlaced by rememberSaveable { mutableStateOf(false) }
    val received = viewModel.ordersReceived(user.userId, db)
    val placed = viewModel.ordersPlaced(user.userId, db)
    val activeList = if (showPlaced) placed else received

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(10.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !showPlaced,
                onClick = { showPlaced = false },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) {
                Text("Orders Received (${received.size})")
            }
            SegmentedButton(
                selected = showPlaced,
                onClick = { showPlaced = true },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) {
                Text("Orders Placed (${placed.size})")
            }
        }
        Spacer(Modifier.height(8.dp))
        NoticeBanner(
            text = if (!showPlaced) {
                "INCOMING SALES: Orders placed by Stockists for your branded medicines."
            } else {
                "OUTGOING PURCHASES: Bulk generic orders placed by your Brand to Manufacturers."
            },
            isWarning = false
        )
        Spacer(Modifier.height(8.dp))

        if (activeList.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.ReceiptLong,
                title = if (!showPlaced) "No Incoming Stockist Orders" else "No Outgoing Manufacturer Orders",
                message = if (!showPlaced) "Stockist orders will appear here." else "Place an order via Explore Suppliers."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(activeList, key = { it.orderId }) { order ->
                    OrderSummaryCard(
                        order = order,
                        partyLabel = if (!showPlaced) "Stockist: ${order.buyerName}" else "Manufacturer: ${order.sellerName}",
                        onClick = { onOpenOrderDetail(order.orderId) }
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
    orderId: Int,
    currentUser: UserAccount,
    environment: AppEnvironment,
    viewModel: BrandViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val order = db.orders.find { it.orderId == orderId }
    var confirmAction by remember { mutableStateOf<String?>(null) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order #$orderId") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        if (order == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                EmptyStateCard(Icons.Default.ReceiptLong, "Order Not Found", "Order #$orderId unavailable.", "Back", onBack)
            }
            return@Scaffold
        }

        val isIncomingSale = order.sellerId == currentUser.userId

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
                    Text("Order #${order.orderId}", style = MaterialTheme.typography.headlineSmall)
                    OrderStatusChip(order.status)
                }
                Spacer(Modifier.height(6.dp))
                KeyValueRow(if (isIncomingSale) "Stockist" else "Manufacturer", if (isIncomingSale) order.buyerName else order.sellerName)
                KeyValueRow("Date", Formatters.date(order.createdAt))
                order.parentCheckoutId?.let { KeyValueRow("Parent Checkout Ref", it) }
                order.estimatedDeliveryDate?.let { KeyValueRow("Est. Delivery (Demo)", Formatters.date(it)) }
                order.logisticsCost?.let { KeyValueRow("Logistics Cost (Demo)", Formatters.currency(it)) }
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

            if (environment == AppEnvironment.DEMO) {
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
        ConfirmationDialog(
            title = when (act) {
                "CONFIRM" -> "Confirm Stockist Order #$orderId?"
                "DISPATCH" -> "Dispatch Order #$orderId?"
                else -> "Deliver Order #$orderId?"
            },
            message = if (act == "DELIVER") "Deducts physical batch stock once and releases reservation." else "Updates shared order status and retains stock reservation.",
            confirmLabel = "Proceed",
            onConfirm = {
                val res = when (act) {
                    "CONFIRM" -> viewModel.confirmIncomingOrder(orderId)
                    "DISPATCH" -> viewModel.dispatchIncomingOrder(orderId)
                    else -> viewModel.deliverIncomingOrder(orderId)
                }
                confirmAction = null
                res.fold(onSuccess = { onFeedback("Order #$orderId updated.", false) }, onFailure = { onFeedback(it.message ?: "Failed", true) })
            },
            onDismiss = { confirmAction = null }
        )
    }

    if (showRejectDialog) {
        ReasonInputDialog(
            title = "Reject Stockist Order #$orderId",
            message = "Releases reserved stock immediately (Demo status).",
            fieldLabel = "Rejection Reason",
            confirmLabel = "Reject Order",
            onConfirm = { reason ->
                viewModel.rejectIncomingOrder(orderId, reason).fold(
                    onSuccess = { showRejectDialog = false; onFeedback("Order #$orderId rejected.", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showRejectDialog = false }
        )
    }

    if (showCancelDialog) {
        ReasonInputDialog(
            title = "Cancel Outgoing Order #$orderId",
            message = "Note: Real cancellation policies, cutoff windows, and fees require backend support. Cancelling in Demo mode releases reserved manufacturer stock.",
            fieldLabel = "Cancellation Reason (Optional)",
            confirmLabel = "Cancel Order",
            onConfirm = { reason ->
                viewModel.cancelPlacedOrder(orderId, reason).fold(
                    onSuccess = { showCancelDialog = false; onFeedback("Order #$orderId cancelled; manufacturer stock released.", false) },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showCancelDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandProfileScreen(
    user: UserAccount,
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
                    KeyValueRow("Username", user.username)
                    KeyValueRow("Address", user.address)
                    KeyValueRow("Email", user.email)
                    KeyValueRow("Phone", user.phone)
                    KeyValueRow("Contact Person", "${user.contactPersonName} (${user.contactPersonPhone})")
                    KeyValueRow("License ID", user.licenseNumber)
                    KeyValueRow("Documents", user.attachedDocuments.joinToString())
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) { Text("Edit Profile (Demo)") }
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

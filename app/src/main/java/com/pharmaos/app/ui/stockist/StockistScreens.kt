package com.pharmaos.app.ui.stockist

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPharmacy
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pharmaos.app.core.theme.BorderOutline
import com.pharmaos.app.core.theme.NavyPrimary
import com.pharmaos.app.core.theme.StatusConfirmedBg
import com.pharmaos.app.core.theme.StatusConfirmedFg
import com.pharmaos.app.core.theme.StatusRejectedFg
import com.pharmaos.app.core.theme.SurfaceBackground
import com.pharmaos.app.core.theme.TealAccent
import com.pharmaos.app.core.theme.TealContainer
import com.pharmaos.app.core.theme.TextSecondary
import com.pharmaos.app.core.theme.WarningFg
import com.pharmaos.app.core.util.Formatters
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BrandComparisonOffer
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.SaltFormulationSummary
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.domain.InventoryEngine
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
import com.pharmaos.app.ui.manufacturer.OrderSummaryCard
import java.time.LocalDate

private enum class StockistTab { HOME, EXPLORE, ORDERS, PROFILE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockistMainScreen(
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    nearExpiryThresholdDays: Int,
    viewModel: StockistViewModel,
    onOpenBrandCompare: (salt: String, strength: Int, form: String) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderDetail: (Int) -> Unit,
    onUpdateProfile: (UserAccount) -> Unit,
    onOpenSettings: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val exploreUi by viewModel.exploreState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(StockistTab.HOME) }

    LaunchedEffect(selectedTab, environment, baseUrl) {
        if (selectedTab == StockistTab.EXPLORE) {
            viewModel.loadSaltExploration(environment, baseUrl)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.organizationName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text("Stockist / Distributor Portal", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenCart) {
                        BadgedBox(badge = { if (db.stockistCart.isNotEmpty()) Badge { Text(db.stockistCart.size.toString()) } }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Stockist Cart")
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
                    selected = selectedTab == StockistTab.HOME,
                    onClick = { selectedTab = StockistTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == StockistTab.EXPLORE,
                    onClick = { selectedTab = StockistTab.EXPLORE },
                    icon = { Icon(Icons.Default.LocalPharmacy, contentDescription = "Explore Medicines") },
                    label = { Text("Explore") }
                )
                NavigationBarItem(
                    selected = selectedTab == StockistTab.ORDERS,
                    onClick = { selectedTab = StockistTab.ORDERS },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Orders") },
                    label = { Text("Orders") }
                )
                NavigationBarItem(
                    selected = selectedTab == StockistTab.PROFILE,
                    onClick = { selectedTab = StockistTab.PROFILE },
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
                StockistTab.HOME -> StockistHomeTab(
                    user = user,
                    db = db,
                    thresholdDays = nearExpiryThresholdDays,
                    viewModel = viewModel,
                    onGoExplore = { selectedTab = StockistTab.EXPLORE },
                    onGoOrders = { selectedTab = StockistTab.ORDERS },
                    onOpenCart = onOpenCart,
                    onOpenOrderDetail = onOpenOrderDetail
                )
                StockistTab.EXPLORE -> StockistExploreTab(
                    environment = environment,
                    db = db,
                    exploreUi = exploreUi,
                    onRetry = { viewModel.loadSaltExploration(environment, baseUrl) },
                    onSelectFormulation = { form ->
                        onOpenBrandCompare(form.genericSalt, form.drugStrength, form.dosageForm)
                    }
                )
                StockistTab.ORDERS -> StockistOrdersTab(
                    user = user,
                    db = db,
                    viewModel = viewModel,
                    onOpenOrderDetail = onOpenOrderDetail,
                    onGoExplore = { selectedTab = StockistTab.EXPLORE }
                )
                StockistTab.PROFILE -> StockistProfileTab(
                    user = user,
                    onSaveProfile = {
                        onUpdateProfile(it)
                        onFeedback("Stockist profile updated (Demo).", false)
                    }
                )
            }
        }
    }
}

@Composable
private fun StockistHomeTab(
    user: UserAccount,
    db: DemoDatabaseState,
    thresholdDays: Int,
    viewModel: StockistViewModel,
    onGoExplore: () -> Unit,
    onGoOrders: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderDetail: (Int) -> Unit
) {
    val orders = viewModel.myOrders(user.userId, db)
    val activeOrders = orders.filter { it.status == OrderStatus.PENDING || it.status == OrderStatus.CONFIRMED || it.status == OrderStatus.DISPATCHED }
    val nearExpiryAlerts = viewModel.nearExpiryBrandBatches(db, thresholdDays)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(
                    title = "Active Orders Placed",
                    value = activeOrders.size.toString(),
                    subtitle = "${orders.size} total order(s)",
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = onGoOrders
                )
                MetricCard(
                    title = "Near-Expiry Batches",
                    value = nearExpiryAlerts.size.toString(),
                    subtitle = "Demo threshold: <= ${thresholdDays}d",
                    accentColor = WarningFg,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onGoExplore, modifier = Modifier.weight(1f)) { Text("Explore Medicines") }
                OutlinedButton(onClick = onOpenCart, modifier = Modifier.weight(1f)) { Text("View Cart (${db.stockistCart.size})") }
            }
        }

        item { SectionHeader("Near-Expiry Batch Alerts (Demo <= $thresholdDays Days)") }
        if (nearExpiryAlerts.isEmpty()) {
            item {
                PharmaCard { Text("No branded batches approaching expiry within $thresholdDays days.", style = MaterialTheme.typography.bodySmall, color = TextSecondary) }
            }
        } else {
            items(nearExpiryAlerts, key = { it.batch.batchId }) { alert ->
                PharmaCard(borderColor = WarningFg.copy(alpha = 0.45f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(alert.batch.productName, style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                        StatusBadge("${alert.daysRemaining}d left", Color(0xFFFFF7ED), WarningFg)
                    }
                    Text("Brand: ${alert.batch.supplierName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(
                        "Batch ${alert.batch.batchNumber} • Exp: ${Formatters.date(alert.batch.expiryDate)} • Physical Qty: ${alert.batch.physicalQuantity}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item { SectionHeader("Recent Orders", "View Orders", onGoOrders) }
        if (orders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.LocalPharmacy,
                    title = "No Orders Placed Yet",
                    message = "Explore medicines by salt composition and place your first wholesale order.",
                    actionLabel = "Explore Medicines",
                    onAction = onGoExplore
                )
            }
        } else {
            items(orders.take(4), key = { it.orderId }) { order ->
                OrderSummaryCard(order = order, partyLabel = "Brand: ${order.sellerName}", onClick = { onOpenOrderDetail(order.orderId) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun StockistExploreTab(
    environment: AppEnvironment,
    db: DemoDatabaseState,
    exploreUi: StockistExploreUiState,
    onRetry: () -> Unit,
    onSelectFormulation: (SaltFormulationSummary) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedForm by remember { mutableStateOf("All") }
    var selectedStrength by remember { mutableStateOf<Int?>(null) }
    var brandFilter by remember { mutableStateOf("") }
    var maxPriceText by remember { mutableStateOf("") }
    var maxMoqText by remember { mutableStateOf("") }

    val availableForms = remember(exploreUi.formulations) {
        listOf("All") + exploreUi.formulations.map { it.dosageForm }.distinct()
    }
    val availableStrengths = remember(exploreUi.formulations) {
        exploreUi.formulations.map { it.drugStrength }.distinct().sortedDescending()
    }
    val maxPrice = maxPriceText.toDoubleOrNull()
    val maxMoq = maxMoqText.toIntOrNull()

    val filtered = exploreUi.formulations.filter { item ->
        val matchingBrandProducts = db.brandProducts.filter {
            it.saltComposition.equals(item.genericSalt, ignoreCase = true) &&
                it.drugStrengthMg == item.drugStrength &&
                it.dosageForm.equals(item.dosageForm, ignoreCase = true)
        }
        val matchesSearch = query.isBlank() ||
            item.genericSalt.contains(query, ignoreCase = true) ||
            matchingBrandProducts.any {
                it.brandProductName.contains(query, ignoreCase = true) ||
                    it.genericName.contains(query, ignoreCase = true)
            }
        val matchesForm = selectedForm == "All" || item.dosageForm.equals(selectedForm, ignoreCase = true)
        val matchesStrength = selectedStrength == null || item.drugStrength == selectedStrength
        val matchesBrand = brandFilter.isBlank() || matchingBrandProducts.any {
            it.brandOwnerName.contains(brandFilter, ignoreCase = true) ||
                it.brandProductName.contains(brandFilter, ignoreCase = true)
        }
        val matchesPrice = maxPrice == null || item.startingPrice <= maxPrice
        val matchesMoq = maxMoq == null || matchingBrandProducts.any { it.minOrderQuantity <= maxMoq }
        matchesSearch && matchesForm && matchesStrength && matchesBrand && matchesPrice && matchesMoq
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search salt composition, generic, or brand name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableForms.forEach { f ->
                FilterChip(selected = selectedForm == f, onClick = { selectedForm = f }, label = { Text(f) })
            }
            availableStrengths.forEach { mg ->
                FilterChip(
                    selected = selectedStrength == mg,
                    onClick = { selectedStrength = if (selectedStrength == mg) null else mg },
                    label = { Text("$mg mg") }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = brandFilter,
                onValueChange = { brandFilter = it },
                label = { Text("Brand filter") },
                singleLine = true,
                modifier = Modifier.weight(1.2f)
            )
            OutlinedTextField(
                value = maxPriceText,
                onValueChange = { maxPriceText = it },
                label = { Text("Max ₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(0.9f)
            )
            OutlinedTextField(
                value = maxMoqText,
                onValueChange = { maxMoqText = it.filter(Char::isDigit) },
                label = { Text("Max MOQ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.9f)
            )
        }
        Spacer(Modifier.height(8.dp))

        when {
            exploreUi.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            exploreUi.errorMessage != null -> EmptyStateCard(
                icon = Icons.Default.LocalPharmacy,
                title = if (environment == AppEnvironment.LIVE) "Live Backend Unavailable" else "Error",
                message = exploreUi.errorMessage,
                actionLabel = "Retry",
                onAction = onRetry
            )
            filtered.isEmpty() -> EmptyStateCard(
                icon = Icons.Default.LocalPharmacy,
                title = "No Formulations Match",
                message = "Try clearing your search or filter selections."
            )
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { "${it.genericSalt}_${it.drugStrength}_${it.dosageForm}" }) { item ->
                    PharmaCard(onClick = { onSelectFormulation(item) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${item.genericSalt} • ${item.drugStrength} mg", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                Text("Form: ${item.dosageForm}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatusBadge("${item.totalAvailableBrands} Brand(s)", StatusConfirmedBg, StatusConfirmedFg)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("From ${Formatters.currency(item.startingPrice)}", style = MaterialTheme.typography.labelLarge, color = TealAccent)
                            Text("Pool Stock: ${item.totalFormulationStock} units", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

private enum class BrandSort(val label: String) {
    LOWEST_PRICE("Lowest Price"),
    STOCK("Available Stock"),
    BRAND("Brand Name"),
    MOQ("Lowest MOQ")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandComparisonScreen(
    salt: String,
    strength: Int,
    form: String,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: StockistViewModel,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val exploreUi by viewModel.exploreState.collectAsState()
    val db by viewModel.demoState.collectAsState()
    var sortBy by remember { mutableStateOf(BrandSort.LOWEST_PRICE) }
    var selectedOffer by remember { mutableStateOf<BrandComparisonOffer?>(null) }

    LaunchedEffect(salt, strength, form, environment, baseUrl) {
        viewModel.loadBrandComparison(environment, baseUrl, salt, strength, form)
    }

    val sorted = when (sortBy) {
        BrandSort.LOWEST_PRICE -> exploreUi.comparisonOffers.sortedBy { it.unitPrice }
        BrandSort.STOCK -> exploreUi.comparisonOffers.sortedByDescending { it.availableStock }
        BrandSort.BRAND -> exploreUi.comparisonOffers.sortedBy { it.brandProductName }
        BrandSort.MOQ -> exploreUi.comparisonOffers.sortedBy { it.minOrderQuantity }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("$salt $strength mg", style = MaterialTheme.typography.titleMedium)
                        Text("$form • Brand Comparison", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
                actions = {
                    IconButton(onClick = onOpenCart) {
                        BadgedBox(badge = { if (db.stockistCart.isNotEmpty()) Badge { Text(db.stockistCart.size.toString()) } }) {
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
                BrandSort.entries.forEach { s ->
                    FilterChip(selected = sortBy == s, onClick = { sortBy = s }, label = { Text("Sort: ${s.label}") })
                }
            }
            Spacer(Modifier.height(8.dp))

            when {
                exploreUi.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                exploreUi.errorMessage != null -> EmptyStateCard(
                    icon = Icons.Default.LocalPharmacy,
                    title = "Failed to Load Brand Offers",
                    message = exploreUi.errorMessage!!,
                    actionLabel = "Retry",
                    onAction = { viewModel.loadBrandComparison(environment, baseUrl, salt, strength, form) }
                )
                sorted.isEmpty() -> EmptyStateCard(
                    icon = Icons.Default.LocalPharmacy,
                    title = "No Competing Brands Available",
                    message = "No in-stock branded SKUs currently match this formulation."
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(sorted, key = { it.skuId }) { offer ->
                        val liveAvail = if (environment == AppEnvironment.DEMO) {
                            db.stockFor(offer.skuId).availableQuantity.toLong()
                        } else offer.availableStock
                        PharmaCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(offer.brandProductName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    Text("${offer.manufacturingCompany} • Generic: ${offer.genericName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text(Formatters.currency(offer.unitPrice), style = MaterialTheme.typography.titleMedium, color = TealAccent)
                            }
                            Spacer(Modifier.height(6.dp))
                            KeyValueRow("Strength & Form", "${offer.drugStrengthMg} mg • ${offer.dosageForm}")
                            KeyValueRow("MOQ", "${offer.minOrderQuantity} units")
                            KeyValueRow("Available Stock", "$liveAvail units", valueColor = TealAccent)
                            KeyValueRow("Trade Scheme", offer.schemeDetails ?: "No active scheme")
                            if (offer.imageLabels.isNotEmpty()) {
                                KeyValueRow("Pack Visuals", offer.imageLabels.joinToString())
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { selectedOffer = offer },
                                enabled = environment == AppEnvironment.DEMO && liveAvail > 0,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (environment == AppEnvironment.DEMO) "Add to Cart" else "Switch to DEMO for Cart")
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    selectedOffer?.let { offer ->
        var qtyText by remember { mutableStateOf(offer.minOrderQuantity.toString()) }
        var err by remember { mutableStateOf<String?>(null) }
        val avail = db.stockFor(offer.skuId).availableQuantity
        AlertDialog(
            onDismissRequest = { selectedOffer = null },
            title = { Text("Add ${offer.brandProductName} to Cart") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${offer.manufacturingCompany} • ${Formatters.currency(offer.unitPrice)} / unit", style = MaterialTheme.typography.bodySmall)
                    Text("MOQ: ${offer.minOrderQuantity} • Available: $avail units", style = MaterialTheme.typography.labelMedium, color = TealAccent)
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit); err = null },
                        label = { Text("Order Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = err != null,
                        supportingText = err?.let { m -> { Text(m) } }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val qty = qtyText.toIntOrNull() ?: 0
                    viewModel.addBrandOfferToCart(offer, qty).fold(
                        onSuccess = {
                            selectedOffer = null
                            onFeedback("Added $qty units of ${offer.brandProductName} to Stockist cart.", false)
                        },
                        onFailure = { err = it.message }
                    )
                }) { Text("Add to Cart") }
            },
            dismissButton = { OutlinedButton(onClick = { selectedOffer = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockistCartCheckoutScreen(
    user: UserAccount,
    environment: AppEnvironment,
    viewModel: StockistViewModel,
    onBack: () -> Unit,
    onOrdersSubmitted: (List<OrderRecord>) -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val grouped = InventoryEngine.groupCartBySeller(db.stockistCart)
    var address by remember(user) { mutableStateOf(user.address) }
    var requestedDate by remember { mutableStateOf(LocalDate.now().plusDays(4).toString()) }
    var confirmedOrders by remember { mutableStateOf<List<OrderRecord>?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stockist Cart & Checkout") },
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
            if (confirmedOrders != null) {
                PharmaCard(borderColor = TealAccent) {
                    StatusBadge("DEMO ORDER CONFIRMATION", TealContainer, TealAccent)
                    Spacer(Modifier.height(8.dp))
                    Text("Order(s) Submitted & Stock Reserved", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    confirmedOrders!!.firstOrNull()?.parentCheckoutId?.let {
                        Text("Checkout Group Ref: $it", style = MaterialTheme.typography.titleSmall, color = TealAccent)
                    }
                    Spacer(Modifier.height(8.dp))
                    confirmedOrders!!.forEach { ord ->
                        Text(
                            "• Demo Order #${ord.orderId} -> ${ord.sellerName}: ${Formatters.currency(ord.totalAmount)} [PENDING]",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { onOrdersSubmitted(confirmedOrders!!) }, modifier = Modifier.fillMaxWidth()) {
                        Text("View My Orders")
                    }
                }
                return@Column
            }

            if (db.stockistCart.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingCart,
                    title = "Your Procurement Cart is Empty",
                    message = "Explore medicines by salt composition and add branded SKUs to order.",
                    actionLabel = "Explore Medicines",
                    onAction = onBack
                )
                return@Column
            }

            if (grouped.size > 1) {
                NoticeBanner(
                    text = "Multi-brand checkout: Items from ${grouped.size} brands will be split into separate seller-specific orders to align with the backend's single-seller order model.",
                    isWarning = false
                )
            }

            grouped.forEach { (_, lines) ->
                val sellerName = lines.first().sellerName
                val subtotal = lines.sumOf { it.lineTotal }
                PharmaCard {
                    Text("Brand Seller: $sellerName", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    Spacer(Modifier.height(8.dp))
                    lines.forEachIndexed { idx, line ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                        val avail = db.stockFor(line.skuId).availableQuantity
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.productName, style = MaterialTheme.typography.titleSmall)
                                Text("${line.genericName} • ${line.dosageForm} (${line.strength})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("MOQ: ${line.minOrderQuantity} • Avail: $avail • ${Formatters.currency(line.unitPrice)}/u", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.removeCartLine(line.skuId) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = StatusRejectedFg)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    viewModel.updateCartQty(line.skuId, line.quantity - 5).onFailure { onFeedback(it.message ?: "Min MOQ", true) }
                                }) { Text("-5") }
                                Text("${line.quantity}", style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(onClick = {
                                    viewModel.updateCartQty(line.skuId, line.quantity + 5).onFailure { onFeedback(it.message ?: "Exceeds stock", true) }
                                }) { Text("+5") }
                            }
                            Text(Formatters.currency(line.lineTotal), style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderOutline)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Seller Subtotal", style = MaterialTheme.typography.labelLarge)
                        Text(Formatters.currency(subtotal), style = MaterialTheme.typography.titleSmall, color = TealAccent)
                    }
                }
            }

            PharmaCard {
                Text("Delivery & Submission", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Shop / Godown Delivery Address *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = requestedDate, onValueChange = { requestedDate = it }, label = { Text("Requested Delivery Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Overall Total", style = MaterialTheme.typography.titleMedium)
                    Text(Formatters.currency(db.stockistCart.sumOf { it.lineTotal }), style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (environment == AppEnvironment.LIVE) {
                            onFeedback("Live checkout requires backend multi-seller & address support. Switch to DEMO mode.", true)
                        } else {
                            viewModel.checkoutStockistCart(user, address, requestedDate).fold(
                                onSuccess = { created ->
                                    confirmedOrders = created
                                    onFeedback("Submitted ${created.size} order(s) and reserved stock.", false)
                                },
                                onFailure = { onFeedback(it.message ?: "Checkout failed", true) }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Submit Order")
                }
            }
        }
    }
}

@Composable
private fun StockistOrdersTab(
    user: UserAccount,
    db: DemoDatabaseState,
    viewModel: StockistViewModel,
    onOpenOrderDetail: (Int) -> Unit,
    onGoExplore: () -> Unit
) {
    var statusFilter by remember { mutableStateOf<OrderStatus?>(null) }
    val orders = viewModel.myOrders(user.userId, db)
    val filtered = if (statusFilter == null) orders else orders.filter { it.status == statusFilter }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All (${orders.size})") })
            OrderStatus.entries.forEach { st ->
                FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text("${st.label} (${orders.count { it.status == st }})") })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.ReceiptLong,
                title = "No Orders Found",
                message = "No stockist orders match this filter.",
                actionLabel = "Explore Medicines",
                onAction = onGoExplore
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.orderId }) { order ->
                    OrderSummaryCard(order = order, partyLabel = "Brand: ${order.sellerName}", onClick = { onOpenOrderDetail(order.orderId) })
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockistOrderDetailScreen(
    orderId: Int,
    environment: AppEnvironment,
    viewModel: StockistViewModel,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val order = db.orders.find { it.orderId == orderId }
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
                EmptyStateCard(Icons.Default.ReceiptLong, "Order Not Found", "Order #$orderId not found.", "Back", onBack)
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
                KeyValueRow("Brand Seller", order.sellerName)
                KeyValueRow("Order Date", Formatters.date(order.createdAt))
                order.estimatedDeliveryDate?.let { KeyValueRow("Est. Delivery (Demo)", Formatters.date(it)) }
                order.rejectionReason?.let { KeyValueRow("Reason / Note", it, valueColor = StatusRejectedFg) }
            }

            CopyableAddressBox("Delivery Godown Address", order.deliveryAddress, onCopied = { onFeedback(it, false) })

            PharmaCard {
                Text("Ordered Medicines", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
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
                    Text("Total Amount", style = MaterialTheme.typography.titleMedium)
                    Text(Formatters.currency(order.totalAmount), style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                }
            }

            if (order.status == OrderStatus.PENDING || order.status == OrderStatus.CONFIRMED || order.status == OrderStatus.DISPATCHED) {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel Order Before Delivery")
                }
            }

            PharmaCard {
                Text("Status History", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                Spacer(Modifier.height(6.dp))
                order.statusHistory.forEach { evt ->
                    Text("• ${evt.status.label} (${Formatters.date(evt.timestamp)}): ${evt.note}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }

    if (showCancelDialog) {
        ReasonInputDialog(
            title = "Cancel Order #$orderId?",
            message = "Simulated Demo Policy: Orders cancelled before delivery release all reserved brand stock immediately with zero restocking fee (real cancellation rules require backend support).",
            fieldLabel = "Reason for Cancellation (Optional)",
            confirmLabel = "Confirm Cancel",
            onConfirm = { reason ->
                viewModel.cancelOrder(environment, orderId, reason).fold(
                    onSuccess = {
                        showCancelDialog = false
                        onFeedback("Order #$orderId cancelled; reserved brand stock released.", false)
                    },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showCancelDialog = false }
        )
    }
}

@Composable
private fun StockistProfileTab(
    user: UserAccount,
    onSaveProfile: (UserAccount) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var shopName by remember(user) { mutableStateOf(user.organizationName) }
    var ownerName by remember(user) { mutableStateOf(user.fullName) }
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
                Text("Stockist / Distributor Profile", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                DocVerificationChip(user.verificationStatus)
            }
            Spacer(Modifier.height(8.dp))
            if (!editing) {
                KeyValueRow("Shop Name", user.organizationName)
                KeyValueRow("Owner Name", user.fullName)
                KeyValueRow("Shop Address", user.address)
                KeyValueRow("Email", user.email)
                KeyValueRow("Phone", user.phone)
                KeyValueRow("Contact Person", "${user.contactPersonName} (${user.contactPersonPhone})")
                KeyValueRow("Form 20B License", user.licenseNumber)
                KeyValueRow("Attachments", user.attachedDocuments.joinToString())
                Spacer(Modifier.height(10.dp))
                Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) { Text("Edit Profile (Demo)") }
            } else {
                OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Shop Address") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(10) }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = contactName, onValueChange = { contactName = it }, label = { Text("Contact Person") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = contactPhone, onValueChange = { contactPhone = it.filter(Char::isDigit).take(10) }, label = { Text("Contact Phone") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = licenseNo, onValueChange = { licenseNo = it }, label = { Text("Legal Document ID") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { editing = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(onClick = {
                        onSaveProfile(
                            user.copy(
                                organizationName = shopName.trim(),
                                fullName = ownerName.trim(),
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

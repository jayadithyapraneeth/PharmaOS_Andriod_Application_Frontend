package com.pharmaos.app.ui.stockist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPharmacy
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
import androidx.compose.material3.Card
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.pharmaos.app.data.remote.dto.CheckoutResponseDto
import com.pharmaos.app.data.remote.dto.GenericSaltExplorationDto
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
    isRefreshingAuth: Boolean,
    onRefreshAccountStatus: () -> Unit,
    viewModel: StockistViewModel,
    onOpenBrandCompare: (salt: String, strength: Int, form: String) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onUpdateProfile: (UserAccount) -> Unit,
    onOpenSettings: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val exploreUi by viewModel.exploreState.collectAsState()
    val liveCart by viewModel.liveCart.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(StockistTab.HOME) }

    val cartCount = if (environment == AppEnvironment.LIVE) liveCart.size else db.stockistCart.size

    LaunchedEffect(environment, baseUrl, user.effectiveLiveId) {
        if (environment == AppEnvironment.LIVE) {
            viewModel.refreshLiveOrdersAndReturns(baseUrl, user.effectiveLiveId)
        }
    }

    LaunchedEffect(selectedTab, environment, baseUrl) {
        if (selectedTab == StockistTab.EXPLORE) {
            viewModel.loadSaltExploration(environment, baseUrl)
        } else if (selectedTab == StockistTab.ORDERS && environment == AppEnvironment.LIVE) {
            viewModel.refreshLiveOrdersAndReturns(baseUrl, user.effectiveLiveId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(user.organizationName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            if (environment == AppEnvironment.LIVE) "Stockist Portal • LIVE" else "Stockist / Distributor Portal",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                },
                actions = {
                    if (environment == AppEnvironment.LIVE) {
                        IconButton(onClick = { viewModel.refreshLiveOrdersAndReturns(baseUrl, user.effectiveLiveId) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh LIVE data")
                        }
                    }
                    IconButton(onClick = onOpenCart) {
                        BadgedBox(badge = { if (cartCount > 0) Badge { Text(cartCount.toString()) } }) {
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
                StockistTab.HOME -> StockistHomeTab(
                    user = user,
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    cartCount = cartCount,
                    thresholdDays = nearExpiryThresholdDays,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.refreshLiveOrdersAndReturns(baseUrl, user.effectiveLiveId) },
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
                    environment = environment,
                    db = db,
                    liveUi = liveUi,
                    viewModel = viewModel,
                    onRetryLive = { viewModel.refreshLiveOrdersAndReturns(baseUrl, user.effectiveLiveId) },
                    onOpenOrderDetail = onOpenOrderDetail,
                    onGoExplore = { selectedTab = StockistTab.EXPLORE }
                )
                StockistTab.PROFILE -> StockistProfileTab(
                    user = user,
                    environment = environment,
                    onSaveProfile = {
                        onUpdateProfile(it)
                        if (environment == AppEnvironment.DEMO) {
                            onFeedback("Stockist profile updated (Demo).", false)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StockistHomeTab(
    user: UserAccount,
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: StockistLiveUiState,
    cartCount: Int,
    thresholdDays: Int,
    viewModel: StockistViewModel,
    onRetryLive: () -> Unit,
    onGoExplore: () -> Unit,
    onGoOrders: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrderDetail: (String) -> Unit
) {
    val orders = if (environment == AppEnvironment.LIVE) liveUi.orders else viewModel.myOrders(user.userId, db)
    val activeOrders = orders.filter { it.status == OrderStatus.PENDING || it.status == OrderStatus.CONFIRMED || it.status == OrderStatus.DISPATCHED }
    val nearExpiryAlerts = if (environment == AppEnvironment.DEMO) {
        viewModel.nearExpiryBrandBatches(db, thresholdDays)
    } else emptyList()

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
                if (environment == AppEnvironment.LIVE) {
                    MetricCard(
                        title = "Return Requests",
                        value = liveUi.returns.size.toString(),
                        subtitle = "Server return records",
                        accentColor = TealAccent,
                        modifier = Modifier.weight(1f),
                        onClick = onGoOrders
                    )
                } else {
                    MetricCard(
                        title = "Near-Expiry Batches",
                        value = nearExpiryAlerts.size.toString(),
                        subtitle = "Demo threshold: <= ${thresholdDays}d",
                        accentColor = WarningFg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onGoExplore, modifier = Modifier.weight(1f)) { Text("Explore Medicines") }
                OutlinedButton(onClick = onOpenCart, modifier = Modifier.weight(1f)) { Text("View Cart ($cartCount)") }
            }
        }

        if (environment == AppEnvironment.DEMO) {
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
        } else if (liveUi.ordersError != null) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "Unable to Load LIVE Orders",
                    message = liveUi.ordersError,
                    actionLabel = "Retry",
                    onAction = onRetryLive
                )
            }
        }

        item { SectionHeader("Recent Orders", "View Orders", onGoOrders) }
        if (environment == AppEnvironment.LIVE && liveUi.isLoadingOrders && orders.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (orders.isEmpty()) {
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
            items(orders.take(4), key = { it.packageKey }) { order ->
                OrderSummaryCard(
                    order = order,
                    partyLabel = "Brand Seller: ${order.sellerName}",
                    onClick = { onOpenOrderDetail(order.packageKey) }
                )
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
    var isWizardMode by remember { mutableStateOf(false) }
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
        val matchingDemoBrandProducts = if (environment == AppEnvironment.DEMO) {
            db.brandProducts.filter {
                it.saltComposition.equals(item.genericSalt, ignoreCase = true) &&
                    it.drugStrengthMg == item.drugStrength &&
                    it.dosageForm.equals(item.dosageForm, ignoreCase = true)
            }
        } else emptyList()

        val matchesSearch = query.isBlank() ||
            item.genericSalt.contains(query, ignoreCase = true) ||
            item.dosageForm.contains(query, ignoreCase = true) ||
            matchingDemoBrandProducts.any {
                it.brandProductName.contains(query, ignoreCase = true) ||
                    it.genericName.contains(query, ignoreCase = true)
            }
        val matchesForm = selectedForm == "All" || item.dosageForm.equals(selectedForm, ignoreCase = true)
        val matchesStrength = selectedStrength == null || item.drugStrength == selectedStrength
        val matchesBrand = environment == AppEnvironment.LIVE || brandFilter.isBlank() ||
            matchingDemoBrandProducts.any {
                it.brandOwnerName.contains(brandFilter, ignoreCase = true) ||
                    it.brandProductName.contains(brandFilter, ignoreCase = true)
            }
        val matchesPrice = maxPrice == null || item.startingPrice <= maxPrice
        val matchesMoq = environment == AppEnvironment.LIVE || maxMoq == null ||
            matchingDemoBrandProducts.any { it.minOrderQuantity <= maxMoq }
        matchesSearch && matchesForm && matchesStrength && matchesBrand && matchesPrice && matchesMoq
    }

    val discoveryDtos = remember(exploreUi.formulations) {
        exploreUi.formulations.map { f ->
            GenericSaltExplorationDto(
                genericSalt = f.genericSalt,
                drugStrength = f.drugStrength.toShort(),
                dosageForm = f.dosageForm,
                totalAvailableBrands = f.totalAvailableBrands.toLong(),
                startingPrice = java.math.BigDecimal.valueOf(f.startingPrice),
                totalFormulationStock = f.totalFormulationStock
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Exploration View", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = !isWizardMode,
                    onClick = { isWizardMode = false },
                    label = { Text("Search & Filter") }
                )
                FilterChip(
                    selected = isWizardMode,
                    onClick = { isWizardMode = true },
                    label = { Text("3-Step Wizard") }
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        when {
            exploreUi.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            exploreUi.errorMessage != null -> EmptyStateCard(
                icon = Icons.Default.LocalPharmacy,
                title = if (environment == AppEnvironment.LIVE) "Live Backend Error" else "Error",
                message = exploreUi.errorMessage,
                actionLabel = "Retry",
                onAction = onRetry
            )
            exploreUi.formulations.isEmpty() -> EmptyStateCard(
                icon = Icons.Default.LocalPharmacy,
                title = "No Formulations Available",
                message = "No market generic salt formulations found."
            )
            isWizardMode -> {
                GenericDiscoveryHierarchy(
                    saltList = discoveryDtos,
                    onSelectFormulation = { salt, form, strength ->
                        val match = exploreUi.formulations.find {
                            it.genericSalt.equals(salt, ignoreCase = true) &&
                                it.dosageForm.equals(form, ignoreCase = true) &&
                                it.drugStrength == strength.toInt()
                        } ?: SaltFormulationSummary(salt, strength.toInt(), form, 1, 0.0, 0)
                        onSelectFormulation(match)
                    }
                )
            }
            else -> {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text(if (environment == AppEnvironment.LIVE) "Search salt composition or dosage form" else "Search salt composition, generic, or brand name") },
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
                    if (environment == AppEnvironment.DEMO) {
                        OutlinedTextField(
                            value = brandFilter,
                            onValueChange = { brandFilter = it },
                            label = { Text("Brand filter") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                    OutlinedTextField(
                        value = maxPriceText,
                        onValueChange = { maxPriceText = it },
                        label = { Text("Max Starting ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (environment == AppEnvironment.DEMO) {
                        OutlinedTextField(
                            value = maxMoqText,
                            onValueChange = { maxMoqText = it.filter(Char::isDigit) },
                            label = { Text("Max MOQ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                if (filtered.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.LocalPharmacy,
                        title = "No Formulations Match",
                        message = "Try clearing your search or filter selections."
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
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
    }
}


@Composable
fun GenericDiscoveryHierarchy(
    saltList: List<GenericSaltExplorationDto>,
    onSelectFormulation: (String, String, Short) -> Unit
) {
    var selectedSalt by remember { mutableStateOf<String?>(null) }
    var selectedForm by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Step 1: Select Salt Composition", style = MaterialTheme.typography.titleMedium)
        LazyRow {
            items(saltList.map { it.genericSalt }.distinct()) { salt ->
                FilterChip(
                    selected = selectedSalt == salt,
                    onClick = { selectedSalt = salt; selectedForm = null },
                    label = { Text(salt) }
                )
            }
        }

        selectedSalt?.let { salt ->
            Text("Step 2: Select Dosage Form", style = MaterialTheme.typography.titleMedium)
            val availableForms = saltList.filter { it.genericSalt == salt }.map { it.dosageForm }.distinct()
            LazyRow {
                items(availableForms) { form ->
                    FilterChip(
                        selected = selectedForm == form,
                        onClick = { selectedForm = form },
                        label = { Text(form) }
                    )
                }
            }
        }

        if (selectedSalt != null && selectedForm != null) {
            Text("Step 3: Select Drug Strength", style = MaterialTheme.typography.titleMedium)
            val strengths = saltList.filter { it.genericSalt == selectedSalt && it.dosageForm == selectedForm }
            LazyColumn {
                items(strengths) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            onSelectFormulation(item.genericSalt, item.dosageForm, item.drugStrength)
                        }.padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.drugStrength} mg")
                            Text("Brands: ${item.totalAvailableBrands} | From ₹${item.startingPrice}")
                        }
                    }
                }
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
    val liveCart by viewModel.liveCart.collectAsState()
    var sortBy by remember { mutableStateOf(BrandSort.LOWEST_PRICE) }
    var selectedOffer by remember { mutableStateOf<BrandComparisonOffer?>(null) }

    val cartCount = if (environment == AppEnvironment.LIVE) liveCart.size else db.stockistCart.size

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
                    items(sorted, key = { "${it.liveSellerId ?: it.brandUserId}_${it.skuId}" }) { offer ->
                        val liveAvail = if (environment == AppEnvironment.DEMO) {
                            db.stockFor(offer.skuId).availableQuantity.toLong()
                        } else offer.availableStock
                        val canAdd = liveAvail > 0 && (environment == AppEnvironment.DEMO || !offer.liveSellerId.isNullOrBlank())

                        PharmaCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = offer.brandProductName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "By ${offer.manufacturingCompany}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Brand ID: ${offer.liveSellerId ?: offer.brandUserId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                KeyValueRow("Unit Price", Formatters.currency(offer.unitPrice), valueColor = TealAccent)
                                KeyValueRow("Min Order (MOQ)", "${offer.minOrderQuantity} units")
                                KeyValueRow("Scheme", offer.schemeDetails ?: "Standard Terms")
                                KeyValueRow("Strength & Form", "${offer.drugStrengthMg} mg • ${offer.dosageForm}")
                                KeyValueRow("Available Stock", "$liveAvail units", valueColor = TealAccent)
                                if (offer.imageLabels.isNotEmpty()) {
                                    KeyValueRow("Pack Visuals", offer.imageLabels.joinToString())
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { selectedOffer = offer },
                                    enabled = canAdd,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        when {
                                            liveAvail <= 0 -> "Out of Stock"
                                            environment == AppEnvironment.LIVE && offer.liveSellerId.isNullOrBlank() -> "Seller ID Missing on Server"
                                            environment == AppEnvironment.LIVE -> "Add to LIVE Cart"
                                            else -> "Add to Cart"
                                        }
                                    )
                                }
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
        val avail = if (environment == AppEnvironment.DEMO) {
            db.stockFor(offer.skuId).availableQuantity.toLong()
        } else {
            offer.availableStock
        }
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
                    viewModel.addBrandOfferToCart(environment, offer, qty).fold(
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
    baseUrl: String,
    viewModel: StockistViewModel,
    onBack: () -> Unit,
    onOrdersSubmitted: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val db by viewModel.demoState.collectAsState()
    val liveCart by viewModel.liveCart.collectAsState()
    val liveUi by viewModel.liveState.collectAsState()

    val cartLines = if (environment == AppEnvironment.LIVE) liveCart else db.stockistCart
    val grouped = cartLines.groupBy { it.sellerGroupKey }

    var address by remember(user) {
        mutableStateOf(if (environment == AppEnvironment.LIVE) "" else user.address)
    }
    var requestedDate by remember { mutableStateOf(LocalDate.now().plusDays(4).toString()) }
    var confirmedDemoOrders by remember { mutableStateOf<List<OrderRecord>?>(null) }
    var confirmedLiveCheckout by remember { mutableStateOf<CheckoutResponseDto?>(null) }

    val isLiveActive = environment != AppEnvironment.LIVE || user.accountStatus.equals("ACTIVE", ignoreCase = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (environment == AppEnvironment.LIVE) "LIVE Cart & Grouped Checkout" else "Stockist Cart & Checkout") },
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
            if (confirmedLiveCheckout != null) {
                val res = confirmedLiveCheckout!!
                PharmaCard(borderColor = TealAccent) {
                    StatusBadge("LIVE SERVER CHECKOUT CONFIRMED", TealContainer, TealAccent)
                    Spacer(Modifier.height(8.dp))
                    Text("Order ${res.parentOrderId}", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    Text("Grand Total (Server Computed): ${Formatters.currency(res.totalCheckoutAmount.toDouble())}", style = MaterialTheme.typography.titleSmall, color = TealAccent)
                    Spacer(Modifier.height(8.dp))
                    res.packages.forEach { pkg ->
                        Text(
                            "• Package ${pkg.orderId ?: res.parentOrderId} • Seller ${pkg.sellerId ?: "-"}: ${Formatters.currency((pkg.subtotalAmount ?: java.math.BigDecimal.ZERO).toDouble())} [${pkg.status ?: "PENDING"}]",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onOrdersSubmitted, modifier = Modifier.fillMaxWidth()) {
                        Text("View My Orders")
                    }
                }
                return@Column
            }

            if (confirmedDemoOrders != null) {
                PharmaCard(borderColor = TealAccent) {
                    StatusBadge("DEMO ORDER CONFIRMATION", TealContainer, TealAccent)
                    Spacer(Modifier.height(8.dp))
                    Text("Order(s) Submitted & Stock Reserved", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    confirmedDemoOrders!!.firstOrNull()?.parentCheckoutId?.let {
                        Text("Checkout Group Ref: $it", style = MaterialTheme.typography.titleSmall, color = TealAccent)
                    }
                    Spacer(Modifier.height(8.dp))
                    confirmedDemoOrders!!.forEach { ord ->
                        Text(
                            "• Demo Order #${ord.orderId} -> ${ord.sellerName}: ${Formatters.currency(ord.totalAmount)} [PENDING]",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onOrdersSubmitted, modifier = Modifier.fillMaxWidth()) {
                        Text("View My Orders")
                    }
                }
                return@Column
            }

            if (cartLines.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingCart,
                    title = "Your Procurement Cart is Empty",
                    message = "Explore medicines by salt composition and add branded SKUs to order.",
                    actionLabel = "Explore Medicines",
                    onAction = onBack
                )
                return@Column
            }

            if (!isLiveActive) {
                NoticeBanner(
                    text = "Your LIVE account status is ${user.accountStatus}. Spring Boot checkout requires ACTIVE status after Admin approval.",
                    isWarning = true
                )
            }

            if (grouped.size > 1) {
                NoticeBanner(
                    text = if (environment == AppEnvironment.LIVE) {
                        "Multi-brand grouped checkout: Your cart spans ${grouped.size} brand sellers and will submit ${grouped.size} seller packages under one parent Order ID on the Spring Boot server."
                    } else {
                        "Multi-brand checkout: Items from ${grouped.size} brands will be split into separate seller-specific orders."
                    },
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
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.productName, style = MaterialTheme.typography.titleSmall)
                                Text("${line.genericName} • ${line.dosageForm} (${line.strength})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                val availText = if (environment == AppEnvironment.DEMO) {
                                    "Avail: ${db.stockFor(line.skuId).availableQuantity} • "
                                } else ""
                                Text("MOQ: ${line.minOrderQuantity} • $availText${Formatters.currency(line.unitPrice)}/u", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.removeCartLine(environment, line.skuId) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = StatusRejectedFg)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    viewModel.updateCartQty(environment, line.skuId, line.quantity - 5).onFailure { onFeedback(it.message ?: "Min MOQ", true) }
                                }) { Text("-5") }
                                Text("${line.quantity}", style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(onClick = {
                                    viewModel.updateCartQty(environment, line.skuId, line.quantity + 5).onFailure { onFeedback(it.message ?: "Exceeds stock", true) }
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
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Shop / Godown Delivery Address *") },
                    placeholder = { Text("Enter full wholesale delivery address") },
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        if (environment == AppEnvironment.LIVE) "Estimated Total (Authoritative on Server)" else "Overall Total",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(Formatters.currency(cartLines.sumOf { it.lineTotal }), style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (address.isBlank()) {
                            onFeedback("Delivery address is required.", true)
                            return@Button
                        }
                        if (environment == AppEnvironment.LIVE) {
                            viewModel.checkoutStockistCartLive(baseUrl, user.effectiveLiveId, address, requestedDate) { res ->
                                res.fold(
                                    onSuccess = { created ->
                                        confirmedLiveCheckout = created
                                        onFeedback("Checkout ${created.parentOrderId} confirmed on Spring Boot server.", false)
                                    },
                                    onFailure = { onFeedback(it.message ?: "LIVE checkout failed", true) }
                                )
                            }
                        } else {
                            viewModel.checkoutStockistCartDemo(user, address, requestedDate).fold(
                                onSuccess = { created ->
                                    confirmedDemoOrders = created
                                    onFeedback("Submitted ${created.size} order(s) and reserved stock.", false)
                                },
                                onFailure = { onFeedback(it.message ?: "Checkout failed", true) }
                            )
                        }
                    },
                    enabled = isLiveActive && !liveUi.isSubmittingCheckout,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (liveUi.isSubmittingCheckout) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Submitting Checkout...")
                    } else {
                        Text(if (environment == AppEnvironment.LIVE) "Submit Grouped LIVE Order" else "Submit Order")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockistOrdersTab(
    user: UserAccount,
    environment: AppEnvironment,
    db: DemoDatabaseState,
    liveUi: StockistLiveUiState,
    viewModel: StockistViewModel,
    onRetryLive: () -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onGoExplore: () -> Unit
) {
    var statusFilter by remember { mutableStateOf<OrderStatus?>(null) }
    var showReturns by rememberSaveable { mutableStateOf(false) }

    val orders = if (environment == AppEnvironment.LIVE) liveUi.orders else viewModel.myOrders(user.userId, db)
    val filtered = if (statusFilter == null) orders else orders.filter { it.status == statusFilter }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        if (environment == AppEnvironment.LIVE) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !showReturns,
                    onClick = { showReturns = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Orders (${orders.size})") }
                SegmentedButton(
                    selected = showReturns,
                    onClick = { showReturns = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("Returns (${liveUi.returns.size})") }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (environment == AppEnvironment.LIVE && showReturns) {
            if (liveUi.returns.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.AssignmentReturn,
                    title = "No Returns Requested",
                    message = "You can request a return from any DELIVERED order package."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(liveUi.returns, key = { it.returnOrderId ?: "${it.orderId}_${it.sellerId}_${it.createdAt}" }) { ret ->
                        PharmaCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Return ${ret.returnOrderId ?: "Record"}", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                StatusBadge(ret.status ?: "PENDING", TealContainer, TealAccent)
                            }
                            Spacer(Modifier.height(4.dp))
                            KeyValueRow("Order ID", ret.orderId ?: "-")
                            KeyValueRow("Seller ID", ret.sellerId ?: "-")
                            KeyValueRow("Reason", ret.reason ?: "-")
                            KeyValueRow("Received / Resellable", "${ret.received == true} / ${ret.resellable == true}")
                            KeyValueRow("Submitted", Formatters.dateTime(ret.createdAt))
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
            return@Column
        }

        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("All (${orders.size})") })
            OrderStatus.entries.filter { environment == AppEnvironment.DEMO || it != OrderStatus.REJECTED }.forEach { st ->
                FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text("${st.label} (${orders.count { it.status == st }})") })
            }
        }
        Spacer(Modifier.height(8.dp))
        when {
            environment == AppEnvironment.LIVE && liveUi.isLoadingOrders && orders.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            environment == AppEnvironment.LIVE && liveUi.ordersError != null && orders.isEmpty() -> {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "Failed to Load LIVE Orders",
                    message = liveUi.ordersError,
                    actionLabel = "Retry",
                    onAction = onRetryLive
                )
            }
            filtered.isEmpty() -> {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "No Orders Found",
                    message = "No stockist orders match this filter.",
                    actionLabel = "Explore Medicines",
                    onAction = onGoExplore
                )
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(filtered, key = { it.packageKey }) { order ->
                        OrderSummaryCard(
                            order = order,
                            partyLabel = "Brand: ${order.sellerName}",
                            onClick = { onOpenOrderDetail(order.packageKey) }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockistOrderDetailScreen(
    orderKey: String,
    user: UserAccount,
    environment: AppEnvironment,
    baseUrl: String,
    viewModel: StockistViewModel,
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
        liveUi.orders.find { it.packageKey == orderKey }
            ?: liveUi.selectedOrderDetail?.takeIf { it.packageKey == orderKey }
    }

    var showCancelDialog by remember { mutableStateOf(false) }
    var showReturnDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order ${order?.displayOrderId ?: orderKey}") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        if (order == null) {
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                if (environment == AppEnvironment.LIVE && liveUi.isLoadingOrders) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    EmptyStateCard(
                        icon = Icons.Default.ReceiptLong,
                        title = "Order Not Found",
                        message = liveUi.ordersError ?: "Order $orderKey not found.",
                        actionLabel = "Back",
                        onAction = onBack
                    )
                }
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
                    Text("Order ${order.displayOrderId}", style = MaterialTheme.typography.headlineSmall, color = NavyPrimary)
                    OrderStatusChip(order.status)
                }
                Spacer(Modifier.height(6.dp))
                KeyValueRow("Brand Seller", order.sellerName)
                KeyValueRow("Order Date", Formatters.date(order.createdAt))
                order.requestedDeliveryDate?.let { KeyValueRow("Requested Delivery", it) }
                order.estimatedDeliveryDate?.let { KeyValueRow("Est. Delivery (Demo)", Formatters.date(it)) }
                order.subtotalAmount?.let { KeyValueRow("Subtotal", Formatters.currency(it)) }
                order.logisticsCost?.let { KeyValueRow("Logistics Cost", Formatters.currency(it)) }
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

            if (environment == AppEnvironment.DEMO &&
                (order.status == OrderStatus.PENDING || order.status == OrderStatus.CONFIRMED || order.status == OrderStatus.DISPATCHED)
            ) {
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedFg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel Order Before Delivery")
                }
            }

            if (environment == AppEnvironment.LIVE) {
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
                        text = "In LIVE mode, status updates (confirm/dispatch/deliver/cancel) are controlled by the Brand seller or Administrator. Returns are enabled once DELIVERED.",
                        isWarning = false
                    )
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

    if (showCancelDialog && order != null) {
        ReasonInputDialog(
            title = "Cancel Order #${order.orderId}?",
            message = "Simulated Demo Policy: Orders cancelled before delivery release all reserved brand stock immediately.",
            fieldLabel = "Reason for Cancellation (Optional)",
            confirmLabel = "Confirm Cancel",
            onConfirm = { reason ->
                viewModel.cancelOrder(environment, order.orderId, reason).fold(
                    onSuccess = {
                        showCancelDialog = false
                        onFeedback("Order #${order.orderId} cancelled; reserved brand stock released.", false)
                    },
                    onFailure = { onFeedback(it.message ?: "Failed", true) }
                )
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    if (showReturnDialog && order != null && !order.liveOrderId.isNullOrBlank() && !order.liveSellerId.isNullOrBlank()) {
        ReasonInputDialog(
            title = "Request Return for ${order.displayOrderId}",
            message = "Submits a return request for all ${order.items.size} line item(s) in this delivered package to POST /api/pharmaos1/orders/returns.",
            fieldLabel = "Return Reason *",
            confirmLabel = "Submit Return",
            requireReason = true,
            isDestructive = false,
            onConfirm = { reason ->
                showReturnDialog = false
                viewModel.submitReturnLive(
                    baseUrl = baseUrl,
                    buyerId = user.effectiveLiveId,
                    orderId = order.liveOrderId,
                    sellerId = order.liveSellerId,
                    items = order.items,
                    reason = reason
                ) { res ->
                    res.fold(
                        onSuccess = { ret ->
                            onFeedback("Return ${ret.returnOrderId ?: ""} submitted (${ret.status ?: "PENDING"}).", false)
                        },
                        onFailure = { onFeedback(it.message ?: "Return request failed", true) }
                    )
                }
            },
            onDismiss = { showReturnDialog = false }
        )
    }
}

@Composable
private fun StockistProfileTab(
    user: UserAccount,
    environment: AppEnvironment,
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
                if (environment == AppEnvironment.LIVE) {
                    KeyValueRow("Backend User ID", user.effectiveLiveId)
                    KeyValueRow("Account Status", user.accountStatus)
                } else {
                    KeyValueRow("Shop Address", user.address)
                    KeyValueRow("Phone", user.phone)
                    KeyValueRow("Contact Person", "${user.contactPersonName} (${user.contactPersonPhone})")
                    KeyValueRow("Form 20B License", user.licenseNumber)
                    KeyValueRow("Attachments", user.attachedDocuments.joinToString())
                }
                KeyValueRow("Email", user.email)
                Spacer(Modifier.height(10.dp))
                if (environment == AppEnvironment.LIVE) {
                    NoticeBanner(
                        text = "Profile editing and regulatory document upload are not available in LIVE mode yet (no backend endpoints).",
                        isWarning = false
                    )
                } else {
                    Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) { Text("Edit Profile (Demo)") }
                }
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

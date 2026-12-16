package com.pharmaos.app.ui.brand

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.BrandProduct
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.FactoryOffer
import com.pharmaos.app.data.model.GenericMaterialSummary
import com.pharmaos.app.data.model.OrderLineItem
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.remote.dto.BProductRequestDto
import com.pharmaos.app.data.remote.dto.BProductResponseDto
import com.pharmaos.app.data.remote.dto.BatchRequestDto
import com.pharmaos.app.data.remote.dto.BatchResponseDto
import com.pharmaos.app.data.remote.dto.CheckoutResponseDto
import com.pharmaos.app.data.remote.dto.DynamicStockRecordDto
import com.pharmaos.app.data.remote.dto.InventorySummaryDto
import com.pharmaos.app.data.remote.dto.ReturnedOrderDto
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.domain.NearExpiryBatchAlert
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class BrandSupplierUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val materials: List<GenericMaterialSummary> = emptyList(),
    val selectedOffers: List<FactoryOffer> = emptyList(),
    val specOffers: List<FactoryOffer> = emptyList()
)

data class TopBrandedProductStat(
    val skuId: String,
    val brandProductName: String,
    val totalUnits: Int,
    val orderCount: Int
)

data class BrandLiveUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val products: List<BProductResponseDto> = emptyList(),
    val inventorySummaries: List<InventorySummaryDto> = emptyList(),
    val batches: List<BatchResponseDto> = emptyList(),
    val productBatches: List<BatchResponseDto> = emptyList(),
    val lowStockAlerts: List<DynamicStockRecordDto> = emptyList(),
    val incomingOrders: List<OrderRecord> = emptyList(),
    val placedOrders: List<OrderRecord> = emptyList(),
    val returns: List<ReturnedOrderDto> = emptyList(),
    val selectedOrderDetail: OrderRecord? = null,
    val isSubmittingAction: Boolean = false
)

class BrandViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    private val _supplierState = MutableStateFlow(BrandSupplierUiState())
    val supplierState: StateFlow<BrandSupplierUiState> = _supplierState.asStateFlow()

    private val _liveCart = MutableStateFlow<List<CartLine>>(emptyList())
    val liveCart: StateFlow<List<CartLine>> = _liveCart.asStateFlow()

    private val _liveState = MutableStateFlow(BrandLiveUiState())
    val liveState: StateFlow<BrandLiveUiState> = _liveState.asStateFlow()

    fun clearLiveSessionData() {
        _liveCart.value = emptyList()
        _liveState.value = BrandLiveUiState()
        _supplierState.value = BrandSupplierUiState()
    }

    fun myBrandedProducts(brandUserId: Int, db: DemoDatabaseState): List<BrandProduct> =
        db.brandProducts.filter { it.brandUserId == brandUserId }

    fun ordersReceived(brandUserId: Int, db: DemoDatabaseState): List<OrderRecord> =
        db.orders.filter { it.sellerId == brandUserId }

    fun ordersPlaced(brandUserId: Int, db: DemoDatabaseState): List<OrderRecord> =
        db.orders.filter { it.buyerId == brandUserId }

    fun topOrderedBrandProducts(brandUserId: Int, db: DemoDatabaseState): List<TopBrandedProductStat> {
        val incoming = ordersReceived(brandUserId, db).filter {
            it.status != OrderStatus.CANCELLED && it.status != OrderStatus.REJECTED
        }
        return computeTopProducts(incoming)
    }

    fun topOrderedBrandProductsFromOrders(incoming: List<OrderRecord>): List<TopBrandedProductStat> {
        val active = incoming.filter { it.status != OrderStatus.CANCELLED && it.status != OrderStatus.REJECTED }
        return computeTopProducts(active)
    }

    private fun computeTopProducts(orders: List<OrderRecord>): List<TopBrandedProductStat> {
        val totals = mutableMapOf<String, Triple<String, Int, MutableSet<String>>>()
        orders.forEach { order ->
            order.items.forEach { item ->
                val cur = totals[item.skuId] ?: Triple(item.productName, 0, mutableSetOf())
                cur.third.add(order.displayOrderId)
                totals[item.skuId] = Triple(cur.first, cur.second + item.quantity, cur.third)
            }
        }
        return totals.entries
            .map { TopBrandedProductStat(it.key, it.value.first, it.value.second, it.value.third.size) }
            .sortedByDescending { it.totalUnits }
            .take(15)
    }

    fun liveNearExpiryAlerts(thresholdDays: Int): List<NearExpiryBatchAlert> {
        val mapped = _liveState.value.batches.map { b ->
            BatchRecord(
                batchId = "${b.productId}_${b.batchNumber}_${b.unregisteredManufacturerName}",
                skuId = b.productId,
                ownerUserId = b.supplierId.hashCode(),
                ownerRole = UserRole.BRAND,
                productName = _liveState.value.products.find { it.productId == b.productId }?.productName ?: b.productId,
                supplierName = b.unregisteredManufacturerName,
                batchNumber = b.batchNumber,
                manufacturingDate = b.createdAt ?: b.expiryDate,
                expiryDate = b.expiryDate,
                physicalQuantity = b.recordedQuantity,
                unregisteredManufacturerName = b.unregisteredManufacturerName
            )
        }
        return InventoryEngine.findNearExpiryBatches(mapped, thresholdDays = thresholdDays)
    }

    fun loadLiveBrandPortalData(baseUrl: String, brandId: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoading = true, errorMessage = null)
            val productsDef = async { container.inventoryRepository.getBrandProducts(baseUrl, brandId) }
            val summaryDef = async { container.inventoryRepository.getInventorySummary(baseUrl) }
            val batchesDef = async { container.inventoryRepository.getSellerBatches(baseUrl) }
            val alertsDef = async { container.catalogRepository.getLowStockAlerts(baseUrl, brandId) }
            val incomingDef = async { container.orderRepository.getSellerOrdersLive(baseUrl, brandId) }
            val placedDef = async { container.orderRepository.getBuyerOrdersLive(baseUrl, brandId) }
            val returnsDef = async { container.returnRepository.getReturnsForSeller(baseUrl, brandId) }

            val productsRes = productsDef.await()
            val summaryRes = summaryDef.await()
            val batchesRes = batchesDef.await()
            val alertsRes = alertsDef.await()
            val incomingRes = incomingDef.await()
            val placedRes = placedDef.await()
            val returnsRes = returnsDef.await()

            val primaryError = listOf(productsRes, incomingRes, placedRes)
                .firstOrNull { it.isFailure }?.exceptionOrNull()?.message

            _liveState.value = _liveState.value.copy(
                isLoading = false,
                errorMessage = primaryError,
                products = productsRes.getOrDefault(_liveState.value.products),
                inventorySummaries = summaryRes.getOrDefault(_liveState.value.inventorySummaries),
                batches = batchesRes.getOrDefault(_liveState.value.batches),
                lowStockAlerts = alertsRes.getOrDefault(_liveState.value.lowStockAlerts),
                incomingOrders = incomingRes.getOrDefault(_liveState.value.incomingOrders),
                placedOrders = placedRes.getOrDefault(_liveState.value.placedOrders),
                returns = returnsRes.getOrDefault(_liveState.value.returns)
            )
        }
    }

    fun loadLiveBatchesForProduct(baseUrl: String, productId: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoading = true, errorMessage = null)
            val batchesDef = async { container.inventoryRepository.getBatchesForProduct(baseUrl, productId) }
            val summaryDef = async { container.inventoryRepository.getInventorySummary(baseUrl) }
            val productsDef = async { container.inventoryRepository.getBrandProducts(baseUrl, null) }

            val bRes = batchesDef.await()
            val sRes = summaryDef.await()
            val pRes = productsDef.await()

            _liveState.value = _liveState.value.copy(
                isLoading = false,
                errorMessage = bRes.exceptionOrNull()?.message ?: pRes.exceptionOrNull()?.message,
                productBatches = bRes.getOrDefault(_liveState.value.productBatches),
                inventorySummaries = sRes.getOrDefault(_liveState.value.inventorySummaries),
                products = pRes.getOrDefault(_liveState.value.products)
            )
        }
    }

    fun loadGenericMaterials(env: AppEnvironment, baseUrl: String) {
        viewModelScope.launch {
            _supplierState.value = _supplierState.value.copy(isLoading = true, errorMessage = null)
            val res = container.catalogRepository.getGenericMaterialSummaries(env, baseUrl)
            res.fold(
                onSuccess = { list ->
                    _supplierState.value = _supplierState.value.copy(isLoading = false, materials = list)
                },
                onFailure = { err ->
                    _supplierState.value = _supplierState.value.copy(
                        isLoading = false,
                        materials = emptyList(),
                        errorMessage = err.message ?: "Failed to load generic materials."
                    )
                }
            )
        }
    }

    fun searchFactoryOffersBySpecLive(
        baseUrl: String,
        casNumber: String?,
        chemicalGrade: String?,
        purityPercentage: BigDecimal?,
        dosageForm: String?
    ) {
        viewModelScope.launch {
            _supplierState.value = _supplierState.value.copy(isLoading = true, errorMessage = null)
            container.catalogRepository.getFactoryOffersBySpec(
                baseUrl, casNumber, chemicalGrade, purityPercentage, dosageForm
            ).fold(
                onSuccess = { list ->
                    _supplierState.value = _supplierState.value.copy(isLoading = false, specOffers = list)
                },
                onFailure = { err ->
                    _supplierState.value = _supplierState.value.copy(
                        isLoading = false,
                        specOffers = emptyList(),
                        errorMessage = err.message ?: "Spec search failed."
                    )
                }
            )
        }
    }

    fun loadFactoryOffers(env: AppEnvironment, baseUrl: String, genericName: String) {
        viewModelScope.launch {
            _supplierState.value = _supplierState.value.copy(isLoading = true, errorMessage = null)
            val res = container.catalogRepository.getFactoryOffers(env, baseUrl, genericName)
            res.fold(
                onSuccess = { offers ->
                    _supplierState.value = _supplierState.value.copy(isLoading = false, selectedOffers = offers)
                },
                onFailure = { err ->
                    _supplierState.value = _supplierState.value.copy(
                        isLoading = false,
                        selectedOffers = emptyList(),
                        errorMessage = err.message ?: "Failed to load factory offers."
                    )
                }
            )
        }
    }

    fun addManufacturerOfferToCart(env: AppEnvironment, offer: FactoryOffer, quantity: Int): Result<Unit> {
        val moq = offer.minOrderQuantity ?: 1
        if (env == AppEnvironment.DEMO) {
            return container.demoDataStore.addToCart(
                buyerRole = UserRole.BRAND,
                line = CartLine(
                    skuId = offer.skuId,
                    sellerId = offer.manufacturerId,
                    sellerName = offer.factoryCompanyName,
                    sellerRole = UserRole.MANUFACTURER,
                    productName = "${offer.genericName} (${offer.strength})",
                    genericName = offer.genericName,
                    dosageForm = offer.dosageForm,
                    strength = offer.strength,
                    unitPrice = offer.unitPrice,
                    minOrderQuantity = moq,
                    quantity = quantity
                )
            )
        }

        val liveSellerId = offer.liveSellerId?.takeIf { it.isNotBlank() }
            ?: return Result.failure(
                IllegalStateException("Cannot add to LIVE cart: backend projection omitted manufacturerId/sellerId.")
            )
        if (quantity < moq) {
            return Result.failure(IllegalArgumentException("Minimum order quantity is $moq."))
        }
        val current = _liveCart.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.effectiveProductId == offer.productId && it.sellerGroupKey == liveSellerId }
        val newQty = if (existingIdx >= 0) current[existingIdx].quantity + quantity else quantity
        if (newQty > offer.availableStock) {
            return Result.failure(IllegalArgumentException("Requested total ($newQty) exceeds available stock (${offer.availableStock})."))
        }
        val line = CartLine(
            skuId = "${liveSellerId}::${offer.productId}",
            sellerId = liveSellerId.hashCode(),
            sellerName = "${offer.factoryCompanyName} ($liveSellerId)",
            sellerRole = UserRole.MANUFACTURER,
            productName = "${offer.genericName} (${offer.strength})",
            genericName = offer.genericName,
            dosageForm = offer.dosageForm,
            strength = offer.strength,
            unitPrice = offer.unitPrice,
            minOrderQuantity = moq,
            quantity = newQty,
            liveSellerId = liveSellerId,
            productIdRaw = offer.productId
        )
        if (existingIdx >= 0) current[existingIdx] = line else current.add(line)
        _liveCart.value = current
        return Result.success(Unit)
    }

    fun updateCartQty(env: AppEnvironment, skuId: String, qty: Int): Result<Unit> {
        if (env == AppEnvironment.DEMO) {
            return container.demoDataStore.updateCartQuantity(UserRole.BRAND, skuId, qty)
        }
        val current = _liveCart.value.toMutableList()
        val idx = current.indexOfFirst { it.skuId == skuId }
        if (idx < 0) return Result.failure(IllegalArgumentException("Cart line not found."))
        val target = current[idx]
        if (qty < target.minOrderQuantity) {
            return Result.failure(IllegalArgumentException("Quantity cannot be below MOQ (${target.minOrderQuantity})."))
        }
        current[idx] = target.copy(quantity = qty)
        _liveCart.value = current
        return Result.success(Unit)
    }

    fun removeCartLine(env: AppEnvironment, skuId: String) {
        if (env == AppEnvironment.DEMO) {
            container.demoDataStore.removeFromCart(UserRole.BRAND, skuId)
        } else {
            _liveCart.value = _liveCart.value.filterNot { it.skuId == skuId }
        }
    }

    fun checkoutBrandCart(
        buyer: UserAccount,
        deliveryAddress: String,
        requestedDeliveryDate: String?
    ): Result<List<OrderRecord>> =
        container.demoDataStore.checkoutCart(buyer, deliveryAddress, requestedDeliveryDate)

    fun checkoutBrandCartLive(
        baseUrl: String,
        buyerId: String,
        deliveryAddress: String,
        requestedDeliveryDate: String?,
        onResult: (Result<CheckoutResponseDto>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.orderRepository.submitGroupedCheckout(
                baseUrl = baseUrl,
                cartLines = _liveCart.value,
                deliveryAddress = deliveryAddress,
                requestedDeliveryDate = requestedDeliveryDate
            )
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                _liveCart.value = emptyList()
                loadLiveBrandPortalData(baseUrl, buyerId)
            }
            onResult(res)
        }
    }

    fun updateBrandProduct(
        env: AppEnvironment,
        skuId: String,
        price: Double,
        moq: Int,
        imageLabels: List<String>
    ): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE product update."))
        }
        return container.demoDataStore.updateBrandProductTerms(skuId, price, moq, imageLabels)
    }

    fun patchBrandProductLive(
        baseUrl: String,
        brandId: String,
        product: BProductResponseDto,
        newPrice: Double,
        newMoq: Int,
        newScheme: String?,
        onResult: (Result<BProductResponseDto>) -> Unit
    ) {
        if (newPrice <= 0.0 || newMoq <= 0) {
            onResult(Result.failure(IllegalArgumentException("Price and MOQ must be greater than zero.")))
            return
        }
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val req = BProductRequestDto(
                productId = product.productId,
                productName = product.productName,
                brandName = product.brandName,
                saltComposition = product.saltComposition,
                drugStrength = product.drugStrength,
                dosageForm = product.dosageForm,
                therapeuticCategory = product.therapeuticCategory,
                manufacturerId = product.manufacturerId,
                productLogoUrl = product.productLogoUrl,
                unitPrice = BigDecimal.valueOf(newPrice),
                minOrderQuantity = newMoq,
                schemeDetails = newScheme?.takeIf { it.isNotBlank() },
                isAvailable = product.isAvailable
            )
            val res = container.inventoryRepository.patchBrandProduct(baseUrl, product.productId, req)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadLiveBatchesForProduct(baseUrl, product.productId)
                loadLiveBrandPortalData(baseUrl, brandId)
            }
            onResult(res)
        }
    }

    fun addBrandBatch(
        env: AppEnvironment,
        owner: UserAccount,
        skuId: String,
        productName: String,
        batchNumber: String,
        mfgDate: String,
        expDate: String,
        quantity: Int
    ): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE batch submission."))
        }
        return container.demoDataStore.addBatch(
            owner, skuId, productName, batchNumber, mfgDate, expDate, quantity
        ).map { }
    }

    fun addBrandBatchLive(
        baseUrl: String,
        brandId: String,
        productId: String,
        batchNumber: String,
        expiryDate: String,
        quantity: Int,
        onResult: (Result<BatchResponseDto>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.inventoryRepository.addBatch(
                baseUrl,
                BatchRequestDto(
                    productId = productId,
                    batchNumber = batchNumber.trim(),
                    expiryDate = expiryDate.trim(),
                    recordedQuantity = quantity,
                    unregisteredManufacturerName = "Primary_Source"
                )
            )
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadLiveBatchesForProduct(baseUrl, productId)
                loadLiveBrandPortalData(baseUrl, brandId)
            }
            onResult(res)
        }
    }

    fun removeBatch(env: AppEnvironment, batchId: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE batch removal."))
        }
        return container.demoDataStore.removeBatch(batchId)
    }

    fun removeBatchLive(
        baseUrl: String,
        brandId: String,
        productId: String,
        batchNumber: String,
        unregisteredManufacturerName: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.inventoryRepository.removeBatch(
                baseUrl, productId, batchNumber, unregisteredManufacturerName
            )
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadLiveBatchesForProduct(baseUrl, productId)
                loadLiveBrandPortalData(baseUrl, brandId)
            }
            onResult(res)
        }
    }

    fun registerBrandProductWithBatch(
        env: AppEnvironment,
        owner: UserAccount,
        brandProductName: String,
        genericName: String,
        saltComposition: String,
        strengthMg: Int,
        dosageForm: String,
        therapeuticCategory: String,
        unitPrice: Double,
        moq: Int,
        schemeDetails: String?,
        imageLabels: List<String>,
        batchNumber: String,
        mfgDate: String,
        expDate: String,
        quantity: Int
    ): Result<BrandProduct> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE 2-step submission."))
        }
        return container.demoDataStore.addBrandProductWithFirstBatch(
            brandUser = owner,
            brandProductName = brandProductName,
            genericName = genericName,
            saltComposition = saltComposition,
            drugStrengthMg = strengthMg,
            dosageForm = dosageForm,
            therapeuticCategory = therapeuticCategory,
            unitPrice = unitPrice,
            minOrderQuantity = moq,
            schemeDetails = schemeDetails,
            imageLabels = imageLabels,
            batchNumber = batchNumber,
            manufacturingDate = mfgDate,
            expiryDate = expDate,
            initialQuantity = quantity
        )
    }

    fun createBrandProductAndBatchLive(
        baseUrl: String,
        owner: UserAccount,
        productAlreadyCreated: Boolean,
        productId: String,
        brandProductName: String,
        saltComposition: String,
        strengthMg: Int,
        dosageForm: String,
        therapeuticCategory: String,
        unitPrice: Double,
        moq: Int,
        schemeDetails: String?,
        batchNumber: String,
        expiryDate: String,
        quantity: Int,
        onResult: (productSaved: Boolean, errorMessage: String?) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            if (!productAlreadyCreated) {
                val createRes = container.inventoryRepository.createBrandProduct(
                    baseUrl,
                    BProductRequestDto(
                        productId = productId.trim(),
                        productName = brandProductName.trim(),
                        brandName = owner.organizationName,
                        saltComposition = saltComposition.trim(),
                        drugStrength = strengthMg.toShort(),
                        dosageForm = dosageForm.trim(),
                        therapeuticCategory = therapeuticCategory.trim().ifBlank { null },
                        unitPrice = BigDecimal.valueOf(unitPrice),
                        minOrderQuantity = moq,
                        schemeDetails = schemeDetails?.takeIf { it.isNotBlank() },
                        isAvailable = true
                    )
                )
                if (createRes.isFailure) {
                    _liveState.value = _liveState.value.copy(isSubmittingAction = false)
                    onResult(false, createRes.exceptionOrNull()?.message ?: "Failed to create product.")
                    return@launch
                }
            }

            val batchRes = container.inventoryRepository.addBatch(
                baseUrl,
                BatchRequestDto(
                    productId = productId.trim(),
                    batchNumber = batchNumber.trim(),
                    expiryDate = expiryDate.trim(),
                    recordedQuantity = quantity,
                    unregisteredManufacturerName = "Primary_Source"
                )
            )
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (batchRes.isSuccess) {
                loadLiveBrandPortalData(baseUrl, owner.effectiveLiveId)
                onResult(true, null)
            } else {
                loadLiveBrandPortalData(baseUrl, owner.effectiveLiveId)
                onResult(
                    true,
                    "Product '$productId' was created on the server, but adding the first batch failed: " +
                        "${batchRes.exceptionOrNull()?.message}. You can retry adding the batch now or manage it under My Products."
                )
            }
        }
    }

    fun loadLiveOrderDetail(baseUrl: String, orderId: String, sellerId: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoading = true, errorMessage = null)
            container.orderRepository.getOrderPackageByIdLive(baseUrl, orderId, sellerId).fold(
                onSuccess = { rec ->
                    _liveState.value = _liveState.value.copy(isLoading = false, selectedOrderDetail = rec)
                },
                onFailure = { err ->
                    _liveState.value = _liveState.value.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Failed to load order package."
                    )
                }
            )
        }
    }

    fun updateLivePackageStatus(
        baseUrl: String,
        brandId: String,
        orderId: String,
        sellerId: String,
        status: OrderStatus,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.orderRepository.updatePackageStatusLive(baseUrl, orderId, sellerId, status)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadLiveOrderDetail(baseUrl, orderId, sellerId)
                loadLiveBrandPortalData(baseUrl, brandId)
            }
            onResult(res.map { })
        }
    }

    fun submitReturnLive(
        baseUrl: String,
        brandId: String,
        orderId: String,
        sellerId: String,
        items: List<OrderLineItem>,
        reason: String,
        onResult: (Result<ReturnedOrderDto>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.returnRepository.requestReturn(baseUrl, orderId, sellerId, items, reason)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadLiveBrandPortalData(baseUrl, brandId)
            }
            onResult(res)
        }
    }

    fun updateReturnStatusLive(
        baseUrl: String,
        brandId: String,
        returnId: Long,
        newStatus: String,
        comments: String? = null,
        onResult: (Result<ReturnedOrderDto>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.returnRepository.updateReturnStatus(baseUrl, returnId, newStatus, comments)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadLiveBrandPortalData(baseUrl, brandId)
            }
            onResult(res)
        }
    }

    fun confirmIncomingOrder(orderId: Int): Result<Unit> = container.demoDataStore.confirmOrder(orderId)
    fun dispatchIncomingOrder(orderId: Int): Result<Unit> = container.demoDataStore.dispatchOrder(orderId)
    fun deliverIncomingOrder(orderId: Int): Result<Unit> = container.demoDataStore.deliverOrder(orderId)
    fun rejectIncomingOrder(orderId: Int, reason: String): Result<Unit> = container.demoDataStore.rejectOrder(orderId, reason)
    fun cancelPlacedOrder(orderId: Int, reason: String?): Result<Unit> = container.demoDataStore.cancelOrder(orderId, reason)

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BrandViewModel(container) as T
        }
    }
}

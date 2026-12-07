package com.pharmaos.app.ui.manufacturer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.ManufacturerProduct
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.remote.dto.BatchRequestDto
import com.pharmaos.app.data.remote.dto.BatchResponseDto
import com.pharmaos.app.data.remote.dto.DynamicStockRecordDto
import com.pharmaos.app.data.remote.dto.InventorySummaryDto
import com.pharmaos.app.data.remote.dto.MProductRequestDto
import com.pharmaos.app.data.remote.dto.MProductResponseDto
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.domain.NearExpiryBatchAlert
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class TopOrderedGenericItem(
    val genericName: String,
    val totalUnitsOrdered: Int,
    val orderCount: Int
)

data class ManufacturerLiveUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val products: List<MProductResponseDto> = emptyList(),
    val inventorySummaries: List<InventorySummaryDto> = emptyList(),
    val batches: List<BatchResponseDto> = emptyList(),
    val productBatches: List<BatchResponseDto> = emptyList(),
    val lowStockAlerts: List<DynamicStockRecordDto> = emptyList(),
    val incomingOrders: List<OrderRecord> = emptyList(),
    val selectedOrderDetail: OrderRecord? = null,
    val isSubmittingAction: Boolean = false
)

class ManufacturerViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    private val _liveState = MutableStateFlow(ManufacturerLiveUiState())
    val liveState: StateFlow<ManufacturerLiveUiState> = _liveState.asStateFlow()

    fun clearLiveSessionData() {
        _liveState.value = ManufacturerLiveUiState()
    }

    fun productsFor(manufacturerId: Int, db: DemoDatabaseState): List<ManufacturerProduct> =
        db.manufacturerProducts.filter { it.manufacturerId == manufacturerId }

    fun incomingOrdersFor(manufacturerId: Int, db: DemoDatabaseState): List<OrderRecord> =
        db.orders.filter { it.sellerId == manufacturerId }

    fun batchesFor(manufacturerId: Int, db: DemoDatabaseState): List<BatchRecord> =
        db.batches.filter { it.ownerUserId == manufacturerId }

    fun nearExpiryAlerts(
        manufacturerId: Int,
        db: DemoDatabaseState,
        thresholdDays: Int
    ): List<NearExpiryBatchAlert> {
        return InventoryEngine.findNearExpiryBatches(
            batches = batchesFor(manufacturerId, db),
            thresholdDays = thresholdDays
        )
    }

    fun liveNearExpiryAlerts(thresholdDays: Int): List<NearExpiryBatchAlert> {
        val mapped = _liveState.value.batches.map { b ->
            BatchRecord(
                batchId = "${b.productId}_${b.batchNumber}_${b.unregisteredManufacturerName}",
                skuId = b.productId,
                ownerUserId = b.supplierId.hashCode(),
                ownerRole = UserRole.MANUFACTURER,
                productName = _liveState.value.products.find { it.productId == b.productId }?.productName ?: b.productId,
                supplierName = b.unregisteredManufacturerName,
                batchNumber = b.batchNumber,
                manufacturingDate = b.createdAt ?: b.expiryDate,
                expiryDate = b.expiryDate,
                physicalQuantity = b.recordedQuantity,
                unregisteredManufacturerName = b.unregisteredManufacturerName
            )
        }
        return InventoryEngine.findNearExpiryBatches(batches = mapped, thresholdDays = thresholdDays)
    }

    fun lowStockSkuAlerts(manufacturerId: Int, db: DemoDatabaseState): List<Pair<String, Int>> {
        return productsFor(manufacturerId, db).flatMap { prod ->
            prod.forms.mapNotNull { form ->
                val available = db.stockFor(form.skuId).availableQuantity
                if (available <= form.minOrderQuantity * 2) {
                    "${prod.genericName} (${form.dosageForm} ${form.strength})" to available
                } else null
            }
        }
    }

    fun topOrderedGenerics(manufacturerId: Int, db: DemoDatabaseState): List<TopOrderedGenericItem> {
        val orders = incomingOrdersFor(manufacturerId, db).filter {
            it.status != OrderStatus.CANCELLED && it.status != OrderStatus.REJECTED
        }
        return computeTopGenerics(orders)
    }

    fun topOrderedGenericsFromOrders(orders: List<OrderRecord>): List<TopOrderedGenericItem> {
        val active = orders.filter { it.status != OrderStatus.CANCELLED && it.status != OrderStatus.REJECTED }
        return computeTopGenerics(active)
    }

    private fun computeTopGenerics(orders: List<OrderRecord>): List<TopOrderedGenericItem> {
        val map = mutableMapOf<String, Pair<Int, MutableSet<String>>>()
        orders.forEach { order ->
            order.items.forEach { item ->
                val current = map[item.genericName] ?: (0 to mutableSetOf())
                current.second.add(order.displayOrderId)
                map[item.genericName] = (current.first + item.quantity) to current.second
            }
        }
        return map.entries
            .map { TopOrderedGenericItem(it.key, it.value.first, it.value.second.size) }
            .sortedByDescending { it.totalUnitsOrdered }
            .take(5)
    }

    fun loadLiveManufacturerData(baseUrl: String, manufacturerId: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoading = true, errorMessage = null)
            val productsDef = async { container.inventoryRepository.getManufacturerProducts(baseUrl, manufacturerId) }
            val summaryDef = async { container.inventoryRepository.getInventorySummary(baseUrl) }
            val batchesDef = async { container.inventoryRepository.getSellerBatches(baseUrl) }
            val alertsDef = async { container.catalogRepository.getLowStockAlerts(baseUrl, manufacturerId) }
            val ordersDef = async { container.orderRepository.getSellerOrdersLive(baseUrl, manufacturerId) }

            val pRes = productsDef.await()
            val sRes = summaryDef.await()
            val bRes = batchesDef.await()
            val aRes = alertsDef.await()
            val oRes = ordersDef.await()

            val primaryError = listOf(pRes, oRes).firstOrNull { it.isFailure }?.exceptionOrNull()?.message

            _liveState.value = _liveState.value.copy(
                isLoading = false,
                errorMessage = primaryError,
                products = pRes.getOrDefault(_liveState.value.products),
                inventorySummaries = sRes.getOrDefault(_liveState.value.inventorySummaries),
                batches = bRes.getOrDefault(_liveState.value.batches),
                lowStockAlerts = aRes.getOrDefault(_liveState.value.lowStockAlerts),
                incomingOrders = oRes.getOrDefault(_liveState.value.incomingOrders)
            )
        }
    }

    fun loadLiveBatchesForProduct(baseUrl: String, productId: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoading = true, errorMessage = null)
            val bDef = async { container.inventoryRepository.getBatchesForProduct(baseUrl, productId) }
            val sDef = async { container.inventoryRepository.getInventorySummary(baseUrl) }
            val pDef = async { container.inventoryRepository.getManufacturerProducts(baseUrl, null) }

            val bRes = bDef.await()
            val sRes = sDef.await()
            val pRes = pDef.await()

            _liveState.value = _liveState.value.copy(
                isLoading = false,
                errorMessage = bRes.exceptionOrNull()?.message ?: pRes.exceptionOrNull()?.message,
                productBatches = bRes.getOrDefault(_liveState.value.productBatches),
                inventorySummaries = sRes.getOrDefault(_liveState.value.inventorySummaries),
                products = pRes.getOrDefault(_liveState.value.products)
            )
        }
    }

    fun patchManufacturerProductLive(
        baseUrl: String,
        manufacturerId: String,
        product: MProductResponseDto,
        newPrice: Double,
        newMoq: Int,
        onResult: (Result<MProductResponseDto>) -> Unit
    ) {
        if (newPrice <= 0.0 || newMoq <= 0) {
            onResult(Result.failure(IllegalArgumentException("Price and MOQ must be positive.")))
            return
        }
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val req = MProductRequestDto(
                productId = product.productId,
                productName = product.productName,
                casNumber = product.casNumber ?: "00-00-0",
                drugStrength = product.drugStrength,
                dosageForm = product.dosageForm,
                chemicalGrade = product.chemicalGrade,
                purityPercentage = product.purityPercentage,
                unitPrice = BigDecimal.valueOf(newPrice),
                minOrderQuantity = newMoq,
                leadTimeDays = product.leadTimeDays,
                regulatoryCertificates = product.regulatoryCertificates,
                availabilityStatus = product.availabilityStatus
            )
            val res = container.inventoryRepository.patchManufacturerProduct(baseUrl, product.productId, req)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadLiveBatchesForProduct(baseUrl, product.productId)
                loadLiveManufacturerData(baseUrl, manufacturerId)
            }
            onResult(res)
        }
    }

    fun addManufacturerBatchLive(
        baseUrl: String,
        manufacturerId: String,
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
                loadLiveManufacturerData(baseUrl, manufacturerId)
            }
            onResult(res)
        }
    }

    fun removeBatchLive(
        baseUrl: String,
        manufacturerId: String,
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
                loadLiveManufacturerData(baseUrl, manufacturerId)
            }
            onResult(res)
        }
    }

    fun createManufacturerProductAndBatchLive(
        baseUrl: String,
        owner: UserAccount,
        productAlreadyCreated: Boolean,
        productId: String,
        genericName: String,
        casNumber: String,
        chemicalGrade: String?,
        purityPercentage: Double?,
        leadTimeDays: Int?,
        dosageForm: String,
        strength: String,
        unitPrice: Double,
        minOrderQuantity: Int,
        batchNumber: String,
        expiryDate: String,
        initialQuantity: Int,
        onResult: (productSaved: Boolean, errorMessage: String?) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            if (!productAlreadyCreated) {
                val createRes = container.inventoryRepository.createManufacturerProduct(
                    baseUrl,
                    MProductRequestDto(
                        productId = productId.trim(),
                        productName = genericName.trim(),
                        casNumber = casNumber.trim(),
                        drugStrength = strength.trim(),
                        dosageForm = dosageForm.trim(),
                        chemicalGrade = chemicalGrade?.takeIf { it.isNotBlank() },
                        purityPercentage = purityPercentage?.let { BigDecimal.valueOf(it) },
                        unitPrice = BigDecimal.valueOf(unitPrice),
                        minOrderQuantity = minOrderQuantity,
                        leadTimeDays = leadTimeDays,
                        availabilityStatus = true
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
                    recordedQuantity = initialQuantity,
                    unregisteredManufacturerName = "Primary_Source"
                )
            )
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (batchRes.isSuccess) {
                loadLiveManufacturerData(baseUrl, owner.effectiveLiveId)
                onResult(true, null)
            } else {
                loadLiveManufacturerData(baseUrl, owner.effectiveLiveId)
                onResult(
                    true,
                    "Product '$productId' was created on the server, but adding the first batch failed: " +
                        "${batchRes.exceptionOrNull()?.message}. You can retry adding the batch now or finish in My Products."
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
        manufacturerId: String,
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
                loadLiveManufacturerData(baseUrl, manufacturerId)
            }
            onResult(res.map { })
        }
    }

    // --- Preserved DEMO mutations ---
    fun updateUnitPrice(
        env: AppEnvironment,
        productId: String,
        skuId: String,
        newPrice: Double
    ): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE product update."))
        }
        return container.demoDataStore.updateManufacturerFormPrice(productId, skuId, newPrice)
    }

    fun addBatch(
        env: AppEnvironment,
        owner: UserAccount,
        skuId: String,
        productName: String,
        batchNumber: String,
        manufacturingDate: String,
        expiryDate: String,
        quantity: Int
    ): Result<BatchRecord> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE batch submission."))
        }
        return container.demoDataStore.addBatch(
            owner, skuId, productName, batchNumber, manufacturingDate, expiryDate, quantity
        )
    }

    fun removeBatch(env: AppEnvironment, batchId: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE batch deletion."))
        }
        return container.demoDataStore.removeBatch(batchId)
    }

    fun addDosageForm(
        env: AppEnvironment,
        productId: String,
        dosageForm: String,
        strength: String,
        unitPrice: Double,
        minOrderQuantity: Int
    ): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("In LIVE mode, create each dosage form as a distinct Product ID via Add Generic Medicine."))
        }
        return container.demoDataStore.addManufacturerDosageForm(
            productId, dosageForm, strength, unitPrice, minOrderQuantity
        ).map { }
    }

    fun registerNewProductWithBatch(
        env: AppEnvironment,
        owner: UserAccount,
        genericName: String,
        saltComposition: String,
        casNumber: String,
        chemicalGrade: String?,
        purityPercentage: Double?,
        leadTimeDays: Int?,
        dosageForm: String,
        strength: String,
        unitPrice: Double,
        minOrderQuantity: Int,
        batchNumber: String,
        manufacturingDate: String,
        expiryDate: String,
        initialQuantity: Int
    ): Result<ManufacturerProduct> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async LIVE 2-step creation."))
        }
        return container.demoDataStore.addManufacturerProductWithFirstBatch(
            manufacturer = owner,
            genericName = genericName,
            saltComposition = saltComposition,
            casNumber = casNumber,
            chemicalGrade = chemicalGrade,
            purityPercentage = purityPercentage,
            leadTimeDays = leadTimeDays,
            dosageForm = dosageForm,
            strength = strength,
            unitPrice = unitPrice,
            minOrderQuantity = minOrderQuantity,
            batchNumber = batchNumber,
            manufacturingDate = manufacturingDate,
            expiryDate = expiryDate,
            initialQuantity = initialQuantity
        )
    }

    fun confirmOrder(env: AppEnvironment, orderId: Int): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use updateLivePackageStatus."))
        }
        return container.demoDataStore.confirmOrder(orderId)
    }

    fun dispatchOrder(env: AppEnvironment, orderId: Int): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use updateLivePackageStatus."))
        }
        return container.demoDataStore.dispatchOrder(orderId)
    }

    fun deliverOrder(env: AppEnvironment, orderId: Int): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use updateLivePackageStatus."))
        }
        return container.demoDataStore.deliverOrder(orderId)
    }

    fun rejectOrder(env: AppEnvironment, orderId: Int, reason: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("REJECTED order status is not supported in LIVE backend."))
        }
        return container.demoDataStore.rejectOrder(orderId, reason)
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ManufacturerViewModel(container) as T
        }
    }
}

package com.pharmaos.app.ui.manufacturer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.ManufacturerProduct
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.domain.NearExpiryBatchAlert
import kotlinx.coroutines.flow.StateFlow

data class TopOrderedGenericItem(
    val genericName: String,
    val totalUnitsOrdered: Int,
    val orderCount: Int
)

class ManufacturerViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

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
        val map = mutableMapOf<String, Pair<Int, MutableSet<Int>>>()
        orders.forEach { order ->
            order.items.forEach { item ->
                val current = map[item.genericName] ?: (0 to mutableSetOf())
                current.second.add(order.orderId)
                map[item.genericName] = (current.first + item.quantity) to current.second
            }
        }
        return map.entries
            .map { TopOrderedGenericItem(it.key, it.value.first, it.value.second.size) }
            .sortedByDescending { it.totalUnitsOrdered }
            .take(5)
    }

    fun updateUnitPrice(
        env: AppEnvironment,
        productId: String,
        skuId: String,
        newPrice: Double
    ): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Manufacturer product price update is NOT IMPLEMENTED IN CURRENT BACKEND."))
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
            return Result.failure(UnsupportedOperationException("Batch registration API is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        return container.demoDataStore.addBatch(
            owner, skuId, productName, batchNumber, manufacturingDate, expiryDate, quantity
        )
    }

    fun removeBatch(env: AppEnvironment, batchId: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Batch deletion API is NOT IMPLEMENTED IN CURRENT BACKEND."))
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
            return Result.failure(UnsupportedOperationException("Manufacturer product mutation API is NOT IMPLEMENTED IN CURRENT BACKEND."))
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
            return Result.failure(
                UnsupportedOperationException("Atomic product-plus-batch creation is NOT IMPLEMENTED IN CURRENT BACKEND.")
            )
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
            return Result.failure(UnsupportedOperationException("Use live PATCH /api/pharmaos1/orders/{orderId}/status when seller auth is ready."))
        }
        return container.demoDataStore.confirmOrder(orderId)
    }

    fun dispatchOrder(env: AppEnvironment, orderId: Int): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use live PATCH /api/pharmaos1/orders/{orderId}/status when seller auth is ready."))
        }
        return container.demoDataStore.dispatchOrder(orderId)
    }

    fun deliverOrder(env: AppEnvironment, orderId: Int): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Live delivery batch deduction is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        return container.demoDataStore.deliverOrder(orderId)
    }

    fun rejectOrder(env: AppEnvironment, orderId: Int, reason: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("REJECTED order status is NOT IMPLEMENTED IN CURRENT BACKEND."))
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

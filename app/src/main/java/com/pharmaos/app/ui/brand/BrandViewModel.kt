package com.pharmaos.app.ui.brand

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BrandProduct
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.FactoryOffer
import com.pharmaos.app.data.model.GenericMaterialSummary
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BrandSupplierUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val materials: List<GenericMaterialSummary> = emptyList(),
    val selectedOffers: List<FactoryOffer> = emptyList()
)

data class TopBrandedProductStat(
    val skuId: String,
    val brandProductName: String,
    val totalUnits: Int,
    val orderCount: Int
)

class BrandViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    private val _supplierState = MutableStateFlow(BrandSupplierUiState())
    val supplierState: StateFlow<BrandSupplierUiState> = _supplierState.asStateFlow()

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
        val totals = mutableMapOf<String, Triple<String, Int, MutableSet<Int>>>()
        incoming.forEach { order ->
            order.items.forEach { item ->
                val cur = totals[item.skuId] ?: Triple(item.productName, 0, mutableSetOf())
                cur.third.add(order.orderId)
                totals[item.skuId] = Triple(cur.first, cur.second + item.quantity, cur.third)
            }
        }
        return totals.entries
            .map { TopBrandedProductStat(it.key, it.value.first, it.value.second, it.value.third.size) }
            .sortedByDescending { it.totalUnits }
            .take(15)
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

    fun addManufacturerOfferToCart(offer: FactoryOffer, quantity: Int): Result<Unit> {
        val moq = offer.minOrderQuantity ?: 1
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

    fun updateCartQty(skuId: String, qty: Int): Result<Unit> =
        container.demoDataStore.updateCartQuantity(UserRole.BRAND, skuId, qty)

    fun removeCartLine(skuId: String) =
        container.demoDataStore.removeFromCart(UserRole.BRAND, skuId)

    fun checkoutBrandCart(
        buyer: UserAccount,
        deliveryAddress: String,
        requestedDeliveryDate: String?
    ): Result<List<OrderRecord>> =
        container.demoDataStore.checkoutCart(buyer, deliveryAddress, requestedDeliveryDate)

    fun updateBrandProduct(
        env: AppEnvironment,
        skuId: String,
        price: Double,
        moq: Int,
        imageLabels: List<String>
    ): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Brand product editing is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        return container.demoDataStore.updateBrandProductTerms(skuId, price, moq, imageLabels)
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
            return Result.failure(UnsupportedOperationException("Batch registration is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        return container.demoDataStore.addBatch(
            owner, skuId, productName, batchNumber, mfgDate, expDate, quantity
        ).map { }
    }

    fun removeBatch(env: AppEnvironment, batchId: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Batch removal is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        return container.demoDataStore.removeBatch(batchId)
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
            return Result.failure(UnsupportedOperationException("Brand product + batch creation is NOT IMPLEMENTED IN CURRENT BACKEND."))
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

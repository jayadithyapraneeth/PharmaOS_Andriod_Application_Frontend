package com.pharmaos.app.ui.stockist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BrandComparisonOffer
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.OrderLineItem
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.SaltFormulationSummary
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.remote.dto.CheckoutResponseDto
import com.pharmaos.app.data.remote.dto.ReturnedOrderDto
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.domain.NearExpiryBatchAlert
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StockistExploreUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val formulations: List<SaltFormulationSummary> = emptyList(),
    val comparisonOffers: List<BrandComparisonOffer> = emptyList()
)

data class StockistLiveUiState(
    val isLoadingOrders: Boolean = false,
    val ordersError: String? = null,
    val orders: List<OrderRecord> = emptyList(),
    val returns: List<ReturnedOrderDto> = emptyList(),
    val selectedOrderDetail: OrderRecord? = null,
    val isSubmittingCheckout: Boolean = false,
    val isSubmittingAction: Boolean = false
)

class StockistViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    private val _exploreState = MutableStateFlow(StockistExploreUiState())
    val exploreState: StateFlow<StockistExploreUiState> = _exploreState.asStateFlow()

    private val _liveCart = MutableStateFlow<List<CartLine>>(emptyList())
    val liveCart: StateFlow<List<CartLine>> = _liveCart.asStateFlow()

    private val _liveState = MutableStateFlow(StockistLiveUiState())
    val liveState: StateFlow<StockistLiveUiState> = _liveState.asStateFlow()

    fun clearLiveSessionData() {
        _liveCart.value = emptyList()
        _liveState.value = StockistLiveUiState()
        _exploreState.value = StockistExploreUiState()
    }

    fun myOrders(stockistId: Int, db: DemoDatabaseState): List<OrderRecord> =
        db.orders.filter { it.buyerId == stockistId }

    fun nearExpiryBrandBatches(db: DemoDatabaseState, thresholdDays: Int): List<NearExpiryBatchAlert> {
        val brandBatches = db.batches.filter { it.ownerRole == UserRole.BRAND }
        return InventoryEngine.findNearExpiryBatches(brandBatches, thresholdDays = thresholdDays)
    }

    fun loadSaltExploration(env: AppEnvironment, baseUrl: String) {
        viewModelScope.launch {
            _exploreState.value = _exploreState.value.copy(isLoading = true, errorMessage = null)
            container.catalogRepository.exploreSaltFormulations(env, baseUrl).fold(
                onSuccess = { list ->
                    _exploreState.value = _exploreState.value.copy(isLoading = false, formulations = list)
                },
                onFailure = { err ->
                    _exploreState.value = _exploreState.value.copy(
                        isLoading = false,
                        formulations = emptyList(),
                        errorMessage = err.message ?: "Failed to load medicines."
                    )
                }
            )
        }
    }

    fun loadBrandComparison(
        env: AppEnvironment,
        baseUrl: String,
        salt: String,
        strength: Int,
        form: String
    ) {
        viewModelScope.launch {
            _exploreState.value = _exploreState.value.copy(isLoading = true, errorMessage = null)
            container.catalogRepository.compareBrands(env, baseUrl, salt, strength, form).fold(
                onSuccess = { offers ->
                    _exploreState.value = _exploreState.value.copy(isLoading = false, comparisonOffers = offers)
                },
                onFailure = { err ->
                    _exploreState.value = _exploreState.value.copy(
                        isLoading = false,
                        comparisonOffers = emptyList(),
                        errorMessage = err.message ?: "Failed to compare brands."
                    )
                }
            )
        }
    }

    fun refreshLiveOrdersAndReturns(baseUrl: String, buyerId: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoadingOrders = true, ordersError = null)
            val ordersDeferred = async { container.orderRepository.getBuyerOrdersLive(baseUrl, buyerId) }
            val returnsDeferred = async { container.returnRepository.getReturnsForBuyer(baseUrl, buyerId) }
            val ordersRes = ordersDeferred.await()
            val returnsRes = returnsDeferred.await()

            ordersRes.fold(
                onSuccess = { orders ->
                    _liveState.value = _liveState.value.copy(
                        isLoadingOrders = false,
                        orders = orders,
                        returns = returnsRes.getOrDefault(_liveState.value.returns)
                    )
                },
                onFailure = { err ->
                    _liveState.value = _liveState.value.copy(
                        isLoadingOrders = false,
                        ordersError = err.message ?: "Failed to load LIVE orders."
                    )
                }
            )
        }
    }

    fun loadLiveOrderDetail(baseUrl: String, orderId: String, sellerId: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoadingOrders = true, ordersError = null)
            container.orderRepository.getOrderPackageByIdLive(baseUrl, orderId, sellerId).fold(
                onSuccess = { record ->
                    _liveState.value = _liveState.value.copy(
                        isLoadingOrders = false,
                        selectedOrderDetail = record
                    )
                },
                onFailure = { err ->
                    _liveState.value = _liveState.value.copy(
                        isLoadingOrders = false,
                        ordersError = err.message ?: "Failed to load order details."
                    )
                }
            )
        }
    }

    fun addBrandOfferToCart(env: AppEnvironment, offer: BrandComparisonOffer, quantity: Int): Result<Unit> {
        if (env == AppEnvironment.DEMO) {
            return container.demoDataStore.addToCart(
                buyerRole = UserRole.STOCKIST,
                line = CartLine(
                    skuId = offer.skuId,
                    sellerId = offer.brandUserId,
                    sellerName = offer.manufacturingCompany,
                    sellerRole = UserRole.BRAND,
                    productName = offer.brandProductName,
                    genericName = offer.genericName,
                    dosageForm = offer.dosageForm,
                    strength = "${offer.drugStrengthMg} mg",
                    unitPrice = offer.unitPrice,
                    minOrderQuantity = offer.minOrderQuantity,
                    quantity = quantity
                )
            )
        }

        val liveSellerId = offer.liveSellerId?.takeIf { it.isNotBlank() }
            ?: return Result.failure(
                IllegalStateException("Cannot add to LIVE cart: backend projection omitted brandId/sellerId.")
            )
        if (quantity < offer.minOrderQuantity) {
            return Result.failure(IllegalArgumentException("Minimum order quantity is ${offer.minOrderQuantity}."))
        }
        val current = _liveCart.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.effectiveProductId == offer.skuId && it.sellerGroupKey == liveSellerId }
        val newQty = if (existingIdx >= 0) current[existingIdx].quantity + quantity else quantity
        if (newQty > offer.availableStock) {
            return Result.failure(IllegalArgumentException("Requested total ($newQty) exceeds available stock (${offer.availableStock})."))
        }
        val line = CartLine(
            skuId = "${liveSellerId}::${offer.skuId}",
            sellerId = liveSellerId.hashCode(),
            sellerName = "${offer.manufacturingCompany} ($liveSellerId)",
            sellerRole = UserRole.BRAND,
            productName = offer.brandProductName,
            genericName = offer.genericName,
            dosageForm = offer.dosageForm,
            strength = "${offer.drugStrengthMg} mg",
            unitPrice = offer.unitPrice,
            minOrderQuantity = offer.minOrderQuantity,
            quantity = newQty,
            liveSellerId = liveSellerId,
            productIdRaw = offer.skuId
        )
        if (existingIdx >= 0) current[existingIdx] = line else current.add(line)
        _liveCart.value = current
        return Result.success(Unit)
    }

    fun updateCartQty(env: AppEnvironment, skuId: String, newQty: Int): Result<Unit> {
        if (env == AppEnvironment.DEMO) {
            return container.demoDataStore.updateCartQuantity(UserRole.STOCKIST, skuId, newQty)
        }
        val current = _liveCart.value.toMutableList()
        val idx = current.indexOfFirst { it.skuId == skuId }
        if (idx < 0) return Result.failure(IllegalArgumentException("Cart line not found."))
        val target = current[idx]
        if (newQty < target.minOrderQuantity) {
            return Result.failure(IllegalArgumentException("Quantity cannot be below MOQ (${target.minOrderQuantity})."))
        }
        current[idx] = target.copy(quantity = newQty)
        _liveCart.value = current
        return Result.success(Unit)
    }

    fun removeCartLine(env: AppEnvironment, skuId: String) {
        if (env == AppEnvironment.DEMO) {
            container.demoDataStore.removeFromCart(UserRole.STOCKIST, skuId)
        } else {
            _liveCart.value = _liveCart.value.filterNot { it.skuId == skuId }
        }
    }

    fun checkoutStockistCartDemo(
        buyer: UserAccount,
        deliveryAddress: String,
        requestedDeliveryDate: String?
    ): Result<List<OrderRecord>> =
        container.demoDataStore.checkoutCart(buyer, deliveryAddress, requestedDeliveryDate)

    fun checkoutStockistCartLive(
        baseUrl: String,
        buyerId: String,
        deliveryAddress: String,
        requestedDeliveryDate: String?,
        onResult: (Result<CheckoutResponseDto>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingCheckout = true)
            val res = container.orderRepository.submitGroupedCheckout(
                baseUrl = baseUrl,
                cartLines = _liveCart.value,
                deliveryAddress = deliveryAddress,
                requestedDeliveryDate = requestedDeliveryDate
            )
            _liveState.value = _liveState.value.copy(isSubmittingCheckout = false)
            if (res.isSuccess) {
                _liveCart.value = emptyList()
                refreshLiveOrdersAndReturns(baseUrl, buyerId)
            }
            onResult(res)
        }
    }

    fun submitReturnLive(
        baseUrl: String,
        buyerId: String,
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
                refreshLiveOrdersAndReturns(baseUrl, buyerId)
            }
            onResult(res)
        }
    }

    fun cancelOrder(env: AppEnvironment, orderId: Int, reason: String?): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(
                UnsupportedOperationException("Buyer order cancellation is not permitted by Spring Boot OrderService (only seller/admin can transition order status).")
            )
        }
        return container.demoDataStore.cancelOrder(orderId, reason)
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StockistViewModel(container) as T
        }
    }
}

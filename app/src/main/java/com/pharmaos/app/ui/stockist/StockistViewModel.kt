package com.pharmaos.app.ui.stockist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BrandComparisonOffer
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.SaltFormulationSummary
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.domain.NearExpiryBatchAlert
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

class StockistViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    private val _exploreState = MutableStateFlow(StockistExploreUiState())
    val exploreState: StateFlow<StockistExploreUiState> = _exploreState.asStateFlow()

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

    fun addBrandOfferToCart(offer: BrandComparisonOffer, quantity: Int): Result<Unit> {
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

    fun updateCartQty(skuId: String, newQty: Int): Result<Unit> =
        container.demoDataStore.updateCartQuantity(UserRole.STOCKIST, skuId, newQty)

    fun removeCartLine(skuId: String) =
        container.demoDataStore.removeFromCart(UserRole.STOCKIST, skuId)

    fun checkoutStockistCart(
        buyer: UserAccount,
        deliveryAddress: String,
        requestedDeliveryDate: String?
    ): Result<List<OrderRecord>> =
        container.demoDataStore.checkoutCart(buyer, deliveryAddress, requestedDeliveryDate)

    fun cancelOrder(env: AppEnvironment, orderId: Int, reason: String?): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use live PATCH /api/pharmaos1/orders/$orderId/status?status=CANCELLED with backend auth."))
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

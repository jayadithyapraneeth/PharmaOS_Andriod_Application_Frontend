package com.pharmaos.app.data.repository

import com.pharmaos.app.data.demo.DemoDataStore
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BrandComparisonOffer
import com.pharmaos.app.data.model.FactoryOffer
import com.pharmaos.app.data.model.GenericMaterialSummary
import com.pharmaos.app.data.model.OrderLineItem
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.SaltFormulationSummary
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.remote.PharmaOsApi
import com.pharmaos.app.data.remote.RetrofitClient
import com.pharmaos.app.data.remote.dto.OrderItemDto
import com.pharmaos.app.data.remote.dto.OrderRequestDto
import java.math.BigDecimal

interface CatalogRepository {
    suspend fun getGenericMaterialSummaries(env: AppEnvironment, baseUrl: String): Result<List<GenericMaterialSummary>>
    suspend fun getFactoryOffers(env: AppEnvironment, baseUrl: String, productName: String): Result<List<FactoryOffer>>
    suspend fun exploreSaltFormulations(env: AppEnvironment, baseUrl: String): Result<List<SaltFormulationSummary>>
    suspend fun compareBrands(
        env: AppEnvironment,
        baseUrl: String,
        saltComposition: String,
        drugStrength: Int,
        dosageForm: String
    ): Result<List<BrandComparisonOffer>>
    suspend fun checkAvailableStock(env: AppEnvironment, baseUrl: String, productId: String): Result<Long>
}

interface OrderRepository {
    suspend fun getBuyerOrders(env: AppEnvironment, baseUrl: String, buyerId: Int): Result<List<OrderRecord>>
    suspend fun submitSingleSellerLiveOrder(
        baseUrl: String,
        buyer: UserAccount,
        sellerRole: UserRole,
        items: List<OrderLineItem>
    ): Result<OrderRecord>
    suspend fun updateLiveOrderStatus(baseUrl: String, orderId: Int, status: OrderStatus): Result<OrderStatus>
}

class PharmaCatalogRepository(
    private val demoDataStore: DemoDataStore
) : CatalogRepository {

    private fun api(baseUrl: String): PharmaOsApi = RetrofitClient.create(baseUrl)

    override suspend fun getGenericMaterialSummaries(
        env: AppEnvironment,
        baseUrl: String
    ): Result<List<GenericMaterialSummary>> {
        if (env == AppEnvironment.DEMO) {
            val db = demoDataStore.state.value
            val grouped = db.manufacturerProducts.groupBy { it.genericName.lowercase() }
            val summaries = grouped.map { (_, products) ->
                val allForms = products.flatMap { it.forms }
                val stocks = allForms.map { db.stockFor(it.skuId).availableQuantity }
                val totalBulk = stocks.sum().toLong()
                val prices = allForms.map { it.unitPrice }
                GenericMaterialSummary(
                    genericMaterial = products.first().genericName,
                    saltComposition = products.first().saltComposition,
                    availableForms = allForms.map { it.dosageForm }.distinct(),
                    totalBulkAvailable = totalBulk,
                    competingFactories = products.map { it.manufacturerId }.distinct().size,
                    minPrice = prices.minOrNull(),
                    maxPrice = prices.maxOrNull()
                )
            }.filter { it.totalBulkAvailable > 0 }.sortedBy { it.genericMaterial }
            return Result.success(summaries)
        }

        return try {
            val response = api(baseUrl).getGenericMaterials()
            if (response.isSuccessful) {
                val body = response.body().orEmpty().map { dto ->
                    GenericMaterialSummary(
                        genericMaterial = dto.genericMaterial.replaceFirstChar { it.uppercase() },
                        saltComposition = "Not provided by current backend projection",
                        availableForms = emptyList(),
                        totalBulkAvailable = dto.totalBulkAvailable,
                        competingFactories = dto.competingFactories.toInt(),
                        minPrice = null,
                        maxPrice = null
                    )
                }
                Result.success(body)
            } else {
                Result.failure(IllegalStateException("Live API HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Unable to reach Spring Boot server at $baseUrl (${e.localizedMessage})"))
        }
    }

    override suspend fun getFactoryOffers(
        env: AppEnvironment,
        baseUrl: String,
        productName: String
    ): Result<List<FactoryOffer>> {
        if (env == AppEnvironment.DEMO) {
            val db = demoDataStore.state.value
            val matching = db.manufacturerProducts.filter {
                it.genericName.equals(productName, ignoreCase = true)
            }
            val offers = matching.flatMap { prod ->
                prod.forms.mapNotNull { form ->
                    val available = db.stockFor(form.skuId).availableQuantity.toLong()
                    if (available > 0) {
                        FactoryOffer(
                            skuId = form.skuId,
                            productId = prod.productId,
                            manufacturerId = prod.manufacturerId,
                            factoryCompanyName = prod.manufacturerName,
                            genericName = prod.genericName,
                            saltComposition = prod.saltComposition,
                            dosageForm = form.dosageForm,
                            strength = form.strength,
                            chemicalGrade = prod.chemicalGrade,
                            purityPercentage = prod.purityPercentage,
                            unitPrice = form.unitPrice,
                            minOrderQuantity = form.minOrderQuantity,
                            leadTimeDays = prod.leadTimeDays,
                            availableStock = available
                        )
                    } else null
                }
            }.sortedBy { it.unitPrice }
            return Result.success(offers)
        }

        return try {
            val response = api(baseUrl).getFactoryOffers(productName)
            if (response.isSuccessful) {
                val list = response.body().orEmpty().map { dto ->
                    FactoryOffer(
                        skuId = dto.productId,
                        productId = dto.productId,
                        manufacturerId = -1,
                        factoryCompanyName = dto.factoryCompanyName,
                        genericName = productName,
                        saltComposition = "Not available yet",
                        dosageForm = "Not available yet",
                        strength = "Not available yet",
                        chemicalGrade = null,
                        purityPercentage = null,
                        unitPrice = dto.unitPrice.toDouble(),
                        minOrderQuantity = null,
                        leadTimeDays = null,
                        availableStock = dto.factoryAvailableStock
                    )
                }
                Result.success(list)
            } else {
                Result.failure(IllegalStateException("Live API HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Live API connection failed: ${e.localizedMessage}"))
        }
    }

    override suspend fun exploreSaltFormulations(
        env: AppEnvironment,
        baseUrl: String
    ): Result<List<SaltFormulationSummary>> {
        if (env == AppEnvironment.DEMO) {
            val db = demoDataStore.state.value
            val availableBrandProducts = db.brandProducts.filter {
                it.isAvailable && db.stockFor(it.skuId).availableQuantity > 0
            }
            val grouped = availableBrandProducts.groupBy {
                Triple(it.saltComposition.lowercase(), it.drugStrengthMg, it.dosageForm)
            }
            val summaries = grouped.map { (_, items) ->
                val stockSum = items.sumOf { db.stockFor(it.skuId).availableQuantity.toLong() }
                SaltFormulationSummary(
                    genericSalt = items.first().saltComposition,
                    drugStrength = items.first().drugStrengthMg,
                    dosageForm = items.first().dosageForm,
                    totalAvailableBrands = items.size,
                    startingPrice = items.minOf { it.unitPrice },
                    totalFormulationStock = stockSum
                )
            }.sortedWith(compareBy<SaltFormulationSummary> { it.genericSalt }.thenByDescending { it.drugStrength })
            return Result.success(summaries)
        }

        return try {
            val response = api(baseUrl).exploreProductsBySaltComposition()
            if (response.isSuccessful) {
                val list = response.body().orEmpty().map { dto ->
                    SaltFormulationSummary(
                        genericSalt = dto.genericSalt,
                        drugStrength = dto.drugStrength.toInt(),
                        dosageForm = dto.dosageForm,
                        totalAvailableBrands = dto.totalAvailableBrands.toInt(),
                        startingPrice = dto.startingPrice.toDouble(),
                        totalFormulationStock = dto.totalFormulationStock
                    )
                }
                Result.success(list)
            } else {
                Result.failure(IllegalStateException("Live API HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Live API connection failed: ${e.localizedMessage}"))
        }
    }

    override suspend fun compareBrands(
        env: AppEnvironment,
        baseUrl: String,
        saltComposition: String,
        drugStrength: Int,
        dosageForm: String
    ): Result<List<BrandComparisonOffer>> {
        if (env == AppEnvironment.DEMO) {
            val db = demoDataStore.state.value
            val offers = db.brandProducts.filter {
                it.saltComposition.equals(saltComposition, ignoreCase = true) &&
                    it.drugStrengthMg == drugStrength &&
                    it.dosageForm.equals(dosageForm, ignoreCase = true) &&
                    it.isAvailable &&
                    db.stockFor(it.skuId).availableQuantity > 0
            }.map { prod ->
                BrandComparisonOffer(
                    skuId = prod.skuId,
                    brandUserId = prod.brandUserId,
                    brandProductName = prod.brandProductName,
                    genericName = prod.genericName,
                    manufacturingCompany = prod.brandOwnerName,
                    saltComposition = prod.saltComposition,
                    drugStrengthMg = prod.drugStrengthMg,
                    dosageForm = prod.dosageForm,
                    unitPrice = prod.unitPrice,
                    minOrderQuantity = prod.minOrderQuantity,
                    availableStock = db.stockFor(prod.skuId).availableQuantity.toLong(),
                    schemeDetails = prod.schemeDetails,
                    imageLabels = prod.imageLabels
                )
            }.sortedBy { it.unitPrice }
            return Result.success(offers)
        }

        return try {
            val response = api(baseUrl).compareBrands(saltComposition, drugStrength.toShort(), dosageForm)
            if (response.isSuccessful) {
                val list = response.body().orEmpty().map { dto ->
                    BrandComparisonOffer(
                        skuId = dto.productId,
                        brandUserId = -1,
                        brandProductName = dto.brandName,
                        genericName = saltComposition,
                        manufacturingCompany = dto.manufacturingCompany,
                        saltComposition = saltComposition,
                        drugStrengthMg = drugStrength,
                        dosageForm = dosageForm,
                        unitPrice = dto.unitPrice.toDouble(),
                        minOrderQuantity = dto.minOrderQuantity,
                        availableStock = dto.brandSpecificStock,
                        schemeDetails = dto.schemeDetails,
                        imageLabels = emptyList()
                    )
                }
                Result.success(list)
            } else {
                Result.failure(IllegalStateException("Live API HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Live API connection failed: ${e.localizedMessage}"))
        }
    }

    override suspend fun checkAvailableStock(
        env: AppEnvironment,
        baseUrl: String,
        productId: String
    ): Result<Long> {
        if (env == AppEnvironment.DEMO) {
            return Result.success(demoDataStore.state.value.stockFor(productId).availableQuantity.toLong())
        }
        return try {
            val response = api(baseUrl).getAvailableStock(productId)
            if (response.isSuccessful) {
                Result.success(response.body()?.availableQuantity ?: 0L)
            } else {
                Result.failure(IllegalStateException("Live API HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Live API connection failed: ${e.localizedMessage}"))
        }
    }
}

class PharmaOrderRepository(
    private val demoDataStore: DemoDataStore
) : OrderRepository {

    private fun api(baseUrl: String): PharmaOsApi = RetrofitClient.create(baseUrl)

    override suspend fun getBuyerOrders(
        env: AppEnvironment,
        baseUrl: String,
        buyerId: Int
    ): Result<List<OrderRecord>> {
        if (env == AppEnvironment.DEMO) {
            val orders = demoDataStore.state.value.orders.filter { it.buyerId == buyerId }
            return Result.success(orders)
        }
        return try {
            val response = api(baseUrl).getOrderHistoryForBuyer(buyerId)
            if (response.isSuccessful) {
                val mapped = response.body().orEmpty().map { dto ->
                    val status = runCatching { OrderStatus.valueOf(dto.status ?: "PENDING") }
                        .getOrDefault(OrderStatus.PENDING)
                    val sellerRole = runCatching { UserRole.valueOf(dto.sellerRole ?: "BRAND") }
                        .getOrDefault(UserRole.BRAND)
                    OrderRecord(
                        orderId = dto.orderId,
                        parentCheckoutId = null,
                        buyerId = dto.buyer?.userId ?: buyerId,
                        buyerName = dto.buyer?.fullName ?: "Live Buyer #$buyerId",
                        buyerRole = UserRole.STOCKIST,
                        sellerId = -1,
                        sellerName = "Live ${sellerRole.displayName} (Seller ID not returned by current backend)",
                        sellerRole = sellerRole,
                        items = dto.orderItems.orEmpty().map { item ->
                            OrderLineItem(
                                skuId = item.productId,
                                productName = item.productId,
                                genericName = "Live SKU",
                                dosageForm = "-",
                                strength = "-",
                                quantity = item.quantity,
                                unitPrice = item.unitPrice.toDouble()
                            )
                        },
                        totalAmount = dto.totalAmount?.toDouble() ?: 0.0,
                        status = status,
                        createdAt = "Server Timestamp",
                        updatedAt = "Server Timestamp",
                        deliveryAddress = "Not stored in current backend schema",
                        requestedDeliveryDate = null,
                        estimatedDeliveryDate = null,
                        logisticsCost = null
                    )
                }
                Result.success(mapped)
            } else {
                Result.failure(IllegalStateException("Live API HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Live API connection failed: ${e.localizedMessage}"))
        }
    }

    override suspend fun submitSingleSellerLiveOrder(
        baseUrl: String,
        buyer: UserAccount,
        sellerRole: UserRole,
        items: List<OrderLineItem>
    ): Result<OrderRecord> {
        return try {
            val total = items.sumOf { BigDecimal.valueOf(it.unitPrice).multiply(BigDecimal.valueOf(it.quantity.toLong())) }
            val req = OrderRequestDto(
                buyerId = buyer.userId,
                sellerRole = sellerRole.name,
                items = items.map {
                    OrderItemDto(
                        productId = it.skuId,
                        quantity = it.quantity,
                        unitPrice = BigDecimal.valueOf(it.unitPrice)
                    )
                },
                totalAmount = total
            )
            val response = api(baseUrl).placeOrder(req)
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                Result.success(
                    OrderRecord(
                        orderId = dto.orderId,
                        parentCheckoutId = null,
                        buyerId = buyer.userId,
                        buyerName = buyer.organizationName,
                        buyerRole = buyer.role,
                        sellerId = -1,
                        sellerName = "Live ${sellerRole.displayName}",
                        sellerRole = sellerRole,
                        items = items,
                        totalAmount = dto.totalAmount?.toDouble() ?: total.toDouble(),
                        status = OrderStatus.PENDING,
                        createdAt = "Live Server",
                        updatedAt = "Live Server",
                        deliveryAddress = buyer.address,
                        requestedDeliveryDate = null,
                        estimatedDeliveryDate = null,
                        logisticsCost = null
                    )
                )
            } else {
                Result.failure(IllegalStateException("Live Order Failed HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Live API error: ${e.localizedMessage}"))
        }
    }

    override suspend fun updateLiveOrderStatus(
        baseUrl: String,
        orderId: Int,
        status: OrderStatus
    ): Result<OrderStatus> {
        if (status == OrderStatus.REJECTED) {
            return Result.failure(
                UnsupportedOperationException("REJECTED status is NOT IMPLEMENTED IN CURRENT BACKEND.")
            )
        }
        return try {
            val response = api(baseUrl).updateOrderStatus(orderId, status.name)
            if (response.isSuccessful) {
                Result.success(status)
            } else {
                Result.failure(IllegalStateException("Live API HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Live API error: ${e.localizedMessage}"))
        }
    }
}

package com.pharmaos.app.data.repository

import com.google.gson.JsonParser
import com.pharmaos.app.core.util.Formatters
import com.pharmaos.app.data.demo.DemoDataStore
import com.pharmaos.app.data.local.LiveAuthStore
import com.pharmaos.app.data.local.LiveSessionSnapshot
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.BrandComparisonOffer
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.DocumentSubmission
import com.pharmaos.app.data.model.FactoryOffer
import com.pharmaos.app.data.model.GenericMaterialSummary
import com.pharmaos.app.data.model.OrderLineItem
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.OrderStatusEvent
import com.pharmaos.app.data.model.SaltFormulationSummary
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.model.VerificationStatus
import com.pharmaos.app.data.remote.JwtClaimsParser
import com.pharmaos.app.data.remote.PharmaOsApi
import com.pharmaos.app.data.remote.RetrofitClient
import com.pharmaos.app.data.remote.dto.AdminReviewActionRequestDto
import com.pharmaos.app.data.remote.dto.BProductRequestDto
import com.pharmaos.app.data.remote.dto.BProductResponseDto
import com.pharmaos.app.data.remote.dto.BatchRequestDto
import com.pharmaos.app.data.remote.dto.BatchResponseDto
import com.pharmaos.app.data.remote.dto.CheckoutRequestDto
import com.pharmaos.app.data.remote.dto.CheckoutResponseDto
import com.pharmaos.app.data.remote.dto.DynamicStockRecordDto
import com.pharmaos.app.data.remote.dto.InventorySummaryDto
import com.pharmaos.app.data.remote.dto.LiveUserDto
import com.pharmaos.app.data.remote.dto.LoginRequestDto
import com.pharmaos.app.data.remote.dto.MProductRequestDto
import com.pharmaos.app.data.remote.dto.MProductResponseDto
import com.pharmaos.app.data.remote.dto.OrderHistoryDto
import com.pharmaos.app.data.remote.dto.OrderItemDto
import com.pharmaos.app.data.remote.dto.OrderPackageResponseDto
import com.pharmaos.app.data.remote.dto.RefreshTokenRequestDto
import com.pharmaos.app.data.remote.dto.RegisterRequestDto
import com.pharmaos.app.data.remote.dto.ReturnOrderRequestDto
import com.pharmaos.app.data.remote.dto.ReturnedOrderDto
import com.pharmaos.app.data.remote.dto.SellerOrderPackageRequestDto
import retrofit2.Response
import java.math.BigDecimal
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

internal object RemoteErrorFormatter {
    fun extractHttpError(response: Response<*>): String {
        val code = response.code()
        val raw = runCatching { response.errorBody()?.string()?.trim() }.getOrNull().orEmpty()
        val parsed = if (raw.startsWith("{")) {
            runCatching {
                val obj = JsonParser.parseString(raw).asJsonObject
                listOf("message", "error", "detail", "title")
                    .firstNotNullOfOrNull { key ->
                        obj.get(key)?.takeIf { !it.isJsonNull && it.asString.isNotBlank() }?.asString
                    }
            }.getOrNull()
        } else {
            raw.takeIf { it.isNotBlank() && it.length <= 240 }
        }
        val reason = parsed ?: response.message().ifBlank { "Request failed" }
        return when (code) {
            401 -> "Unauthorized (HTTP 401): $reason"
            403 -> "Forbidden (HTTP 403): $reason"
            else -> "HTTP $code: $reason"
        }
    }

    fun formatThrowable(baseUrl: String, t: Throwable): String {
        return when (t) {
            is ConnectException -> "Cannot connect to Spring Boot server at $baseUrl. Check server & Environment settings."
            is SocketTimeoutException -> "Request timed out contacting $baseUrl."
            is UnknownHostException -> "Unknown server host in $baseUrl."
            else -> t.localizedMessage ?: "Network request failed."
        }
    }
}

interface AuthRepository {
    suspend fun login(baseUrl: String, identifier: String, password: String): Result<UserAccount>
    suspend fun register(
        baseUrl: String,
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole
    ): Result<LiveUserDto>
    suspend fun refreshSession(baseUrl: String): Result<UserAccount>
    suspend fun logout()
}

interface CatalogRepository {
    suspend fun getGenericMaterialSummaries(env: AppEnvironment, baseUrl: String): Result<List<GenericMaterialSummary>>
    suspend fun getFactoryOffers(env: AppEnvironment, baseUrl: String, productName: String): Result<List<FactoryOffer>>
    suspend fun getFactoryOffersBySpec(
        baseUrl: String,
        casNumber: String? = null,
        chemicalGrade: String? = null,
        purityPercentage: BigDecimal? = null,
        dosageForm: String? = null
    ): Result<List<FactoryOffer>>
    suspend fun exploreSaltFormulations(env: AppEnvironment, baseUrl: String): Result<List<SaltFormulationSummary>>
    suspend fun compareBrands(
        env: AppEnvironment,
        baseUrl: String,
        saltComposition: String,
        drugStrength: Int,
        dosageForm: String
    ): Result<List<BrandComparisonOffer>>
    suspend fun checkAvailableStock(env: AppEnvironment, baseUrl: String, productId: String): Result<Long>
    suspend fun checkSellerAvailableStock(baseUrl: String, sellerId: String, productId: String): Result<Long>
    suspend fun getLowStockAlerts(baseUrl: String, sellerId: String? = null): Result<List<DynamicStockRecordDto>>
}

interface InventoryRepository {
    suspend fun getManufacturerProducts(baseUrl: String, manufacturerId: String? = null): Result<List<MProductResponseDto>>
    suspend fun createManufacturerProduct(baseUrl: String, request: MProductRequestDto): Result<MProductResponseDto>
    suspend fun patchManufacturerProduct(baseUrl: String, productId: String, request: MProductRequestDto): Result<MProductResponseDto>

    suspend fun getBrandProducts(baseUrl: String, brandId: String? = null): Result<List<BProductResponseDto>>
    suspend fun createBrandProduct(baseUrl: String, request: BProductRequestDto): Result<BProductResponseDto>
    suspend fun patchBrandProduct(baseUrl: String, productId: String, request: BProductRequestDto): Result<BProductResponseDto>

    suspend fun getSellerBatches(baseUrl: String): Result<List<BatchResponseDto>>
    suspend fun getBatchesForProduct(baseUrl: String, productId: String): Result<List<BatchResponseDto>>
    suspend fun addBatch(baseUrl: String, request: BatchRequestDto): Result<BatchResponseDto>
    suspend fun removeBatch(
        baseUrl: String,
        productId: String,
        batchNumber: String,
        unregisteredManufacturerName: String = "Primary_Source"
    ): Result<Unit>
    suspend fun getInventorySummary(baseUrl: String): Result<List<InventorySummaryDto>>
}

interface OrderRepository {
    suspend fun getBuyerOrders(env: AppEnvironment, baseUrl: String, buyerId: Int): Result<List<OrderRecord>>
    suspend fun getBuyerOrdersLive(baseUrl: String, buyerId: String): Result<List<OrderRecord>>
    suspend fun getSellerOrdersLive(baseUrl: String, sellerId: String): Result<List<OrderRecord>>
    suspend fun getOrderPackageByIdLive(baseUrl: String, orderId: String, sellerId: String): Result<OrderRecord>
    suspend fun submitGroupedCheckout(
        baseUrl: String,
        cartLines: List<CartLine>,
        deliveryAddress: String,
        requestedDeliveryDate: String?
    ): Result<CheckoutResponseDto>
    suspend fun updatePackageStatusLive(
        baseUrl: String,
        orderId: String,
        sellerId: String,
        status: OrderStatus
    ): Result<OrderPackageResponseDto>
}

interface ReturnRepository {
    suspend fun requestReturn(
        baseUrl: String,
        orderId: String,
        sellerId: String,
        returnedItems: List<OrderLineItem>,
        reason: String
    ): Result<ReturnedOrderDto>
    suspend fun getReturnsForBuyer(baseUrl: String, buyerId: String): Result<List<ReturnedOrderDto>>
}

interface AdminRepository {
    suspend fun getPendingApprovals(baseUrl: String): Result<List<DocumentSubmission>>
    suspend fun approveUser(baseUrl: String, userId: String, comments: String?): Result<LiveUserDto>
    suspend fun rejectUser(baseUrl: String, userId: String, comments: String?): Result<LiveUserDto>
    suspend fun updateDocumentStatus(
        baseUrl: String,
        userId: String,
        status: VerificationStatus,
        comments: String?
    ): Result<LiveUserDto>
}

class PharmaAuthRepository(
    private val liveAuthStore: LiveAuthStore,
    private val onSessionExpired: () -> Unit
) : AuthRepository {

    private fun api(baseUrl: String): PharmaOsApi =
        RetrofitClient.create(baseUrl, liveAuthStore, onSessionExpired)

    override suspend fun login(baseUrl: String, identifier: String, password: String): Result<UserAccount> {
        val cleanId = identifier.trim()
        if (cleanId.isEmpty() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both registered email/ID and password."))
        }
        return try {
            // Send identifier in both emailId and userId so Spring Data findByEmailid().or(() -> findById(userId)) never hits findById(null).
            val resp = api(baseUrl).login(
                LoginRequestDto(
                    emailId = cleanId,
                    userId = cleanId,
                    passwordHash = password
                )
            )
            if (!resp.isSuccessful || resp.body() == null) {
                return Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
            val tokenBody = resp.body()!!
            val claims = JwtClaimsParser.parse(tokenBody.accessToken)
                ?: return Result.failure(IllegalStateException("Received invalid JWT access token from server."))

            val userId = claims.userId?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("JWT payload does not contain user identity (sub/userId)."))
            val role = claims.role
                ?: return Result.failure(IllegalStateException("JWT payload missing valid role claim."))
            val accountStatus = claims.accountStatus ?: "PENDING_VERIFICATION"
            val docStatus = when {
                accountStatus.equals("ACTIVE", ignoreCase = true) -> "APPROVED"
                accountStatus.equals("REJECTED", ignoreCase = true) -> "REJECTED"
                else -> "PENDING"
            }
            val expiresAt = claims.expiresAtEpochSeconds
                ?: ((System.currentTimeMillis() / 1000L) + (tokenBody.expiresInSeconds ?: 3600L))

            val snapshot = LiveSessionSnapshot(
                accessToken = tokenBody.accessToken,
                refreshToken = tokenBody.refreshToken,
                expiresAtEpochSec = expiresAt,
                userId = userId,
                role = role,
                email = if (cleanId.contains("@")) cleanId else null,
                fullName = userId,
                phone = null,
                accountStatus = accountStatus,
                documentVerificationStatus = docStatus
            )
            liveAuthStore.saveSession(snapshot)
            val account = snapshot.toUserAccountOrNull()
                ?: return Result.failure(IllegalStateException("Failed to build authenticated session."))
            Result.success(account)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun register(
        baseUrl: String,
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole
    ): Result<LiveUserDto> {
        if (role == UserRole.ADMINISTRATOR) {
            return Result.failure(IllegalArgumentException("Administrator self-registration is not permitted."))
        }
        return try {
            val resp = api(baseUrl).register(
                RegisterRequestDto(
                    fullname = fullName.trim(),
                    emailid = email.trim(),
                    passwordHash = password,
                    phoneno = phone.trim(),
                    role = role.name
                )
            )
            if (resp.isSuccessful && resp.body() != null) {
                Result.success(resp.body()!!)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun refreshSession(baseUrl: String): Result<UserAccount> {
        val currentRefresh = liveAuthStore.currentRefreshToken()
            ?: return Result.failure(IllegalStateException("No refresh token available."))
        return try {
            val resp = api(baseUrl).refreshToken(RefreshTokenRequestDto(currentRefresh))
            if (!resp.isSuccessful || resp.body() == null) {
                liveAuthStore.clear()
                return Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
            val body = resp.body()!!
            val claims = JwtClaimsParser.parse(body.accessToken)
            val expiresAt = claims?.expiresAtEpochSeconds
                ?: ((System.currentTimeMillis() / 1000L) + (body.expiresInSeconds ?: 3600L))
            liveAuthStore.updateTokens(
                accessToken = body.accessToken,
                refreshToken = body.refreshToken,
                expiresAtEpochSec = expiresAt,
                userId = claims?.userId,
                role = claims?.role,
                accountStatus = claims?.accountStatus
            )
            val account = liveAuthStore.snapshotFlow.value.toUserAccountOrNull()
                ?: return Result.failure(IllegalStateException("Refreshed session missing user claims."))
            Result.success(account)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun logout() {
        liveAuthStore.clear()
    }
}

class PharmaCatalogRepository(
    private val demoDataStore: DemoDataStore,
    private val liveAuthStore: LiveAuthStore,
    private val onSessionExpired: () -> Unit
) : CatalogRepository {

    private fun api(baseUrl: String): PharmaOsApi =
        RetrofitClient.create(baseUrl, liveAuthStore, onSessionExpired)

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
                        saltComposition = dto.saltComposition ?: "See factory offer specifications",
                        availableForms = dto.availableForms.orEmpty(),
                        totalBulkAvailable = dto.totalBulkAvailable,
                        competingFactories = dto.competingFactories.toInt(),
                        minPrice = dto.minPrice?.toDouble(),
                        maxPrice = dto.maxPrice?.toDouble()
                    )
                }
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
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
                            availableStock = available,
                            casNumber = prod.casNumber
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
                    val sellerStr = dto.manufacturerId?.takeIf { it.isNotBlank() }
                    FactoryOffer(
                        skuId = dto.productId,
                        productId = dto.productId,
                        manufacturerId = sellerStr?.hashCode() ?: -1,
                        factoryCompanyName = dto.factoryCompanyName,
                        genericName = productName,
                        saltComposition = dto.saltComposition ?: dto.casNumber ?: "Bulk API / Formulation",
                        dosageForm = dto.dosageForm ?: "Bulk Pack",
                        strength = dto.drugStrength ?: "Standard Grade",
                        chemicalGrade = dto.chemicalGrade,
                        purityPercentage = dto.purityPercentage?.toDouble(),
                        unitPrice = dto.unitPrice.toDouble(),
                        minOrderQuantity = dto.minOrderQuantity ?: 1,
                        leadTimeDays = dto.leadTimeDays,
                        availableStock = dto.factoryAvailableStock,
                        liveSellerId = sellerStr,
                        casNumber = dto.casNumber
                    )
                }
                Result.success(list)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getFactoryOffersBySpec(
        baseUrl: String,
        casNumber: String?,
        chemicalGrade: String?,
        purityPercentage: BigDecimal?,
        dosageForm: String?
    ): Result<List<FactoryOffer>> {
        return try {
            val response = api(baseUrl).getFactoryOffersBySpec(
                casNumber = casNumber?.takeIf { it.isNotBlank() },
                chemicalGrade = chemicalGrade?.takeIf { it.isNotBlank() },
                purityPercentage = purityPercentage,
                dosageForm = dosageForm?.takeIf { it.isNotBlank() }
            )
            if (response.isSuccessful) {
                val list = response.body().orEmpty().map { dto ->
                    val sellerStr = dto.manufacturerId?.takeIf { it.isNotBlank() }
                    FactoryOffer(
                        skuId = dto.productId,
                        productId = dto.productId,
                        manufacturerId = sellerStr?.hashCode() ?: -1,
                        factoryCompanyName = dto.factoryCompanyName,
                        genericName = dto.casNumber ?: dto.productId,
                        saltComposition = dto.saltComposition ?: dto.casNumber ?: "Specification Match",
                        dosageForm = dto.dosageForm ?: dosageForm ?: "Bulk",
                        strength = dto.drugStrength ?: "Standard",
                        chemicalGrade = dto.chemicalGrade ?: chemicalGrade,
                        purityPercentage = dto.purityPercentage?.toDouble() ?: purityPercentage?.toDouble(),
                        unitPrice = dto.unitPrice.toDouble(),
                        minOrderQuantity = dto.minOrderQuantity ?: 1,
                        leadTimeDays = dto.leadTimeDays,
                        availableStock = dto.factoryAvailableStock,
                        liveSellerId = sellerStr,
                        casNumber = dto.casNumber ?: casNumber
                    )
                }
                Result.success(list)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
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
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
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
                    val sellerStr = dto.brandId?.takeIf { it.isNotBlank() }
                    BrandComparisonOffer(
                        skuId = dto.productId,
                        brandUserId = sellerStr?.hashCode() ?: -1,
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
                        imageLabels = emptyList(),
                        liveSellerId = sellerStr
                    )
                }
                Result.success(list)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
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
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun checkSellerAvailableStock(baseUrl: String, sellerId: String, productId: String): Result<Long> {
        return try {
            val response = api(baseUrl).getAvailableStockForSeller(sellerId, productId)
            if (response.isSuccessful) {
                Result.success(response.body()?.availableQuantity ?: 0L)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getLowStockAlerts(baseUrl: String, sellerId: String?): Result<List<DynamicStockRecordDto>> {
        return try {
            val response = api(baseUrl).getLowStockAlerts(sellerId)
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }
}

class PharmaInventoryRepository(
    private val liveAuthStore: LiveAuthStore,
    private val onSessionExpired: () -> Unit
) : InventoryRepository {

    private fun api(baseUrl: String): PharmaOsApi =
        RetrofitClient.create(baseUrl, liveAuthStore, onSessionExpired)

    override suspend fun getManufacturerProducts(
        baseUrl: String,
        manufacturerId: String?
    ): Result<List<MProductResponseDto>> = runRemoteCall(baseUrl) {
        api(baseUrl).getManufacturerProducts(manufacturerId)
    }

    override suspend fun createManufacturerProduct(
        baseUrl: String,
        request: MProductRequestDto
    ): Result<MProductResponseDto> = runRemoteCall(baseUrl) {
        api(baseUrl).createManufacturerProduct(request)
    }

    override suspend fun patchManufacturerProduct(
        baseUrl: String,
        productId: String,
        request: MProductRequestDto
    ): Result<MProductResponseDto> = runRemoteCall(baseUrl) {
        api(baseUrl).patchManufacturerProduct(productId, request)
    }

    override suspend fun getBrandProducts(
        baseUrl: String,
        brandId: String?
    ): Result<List<BProductResponseDto>> = runRemoteCall(baseUrl) {
        api(baseUrl).getBrandProducts(brandId)
    }

    override suspend fun createBrandProduct(
        baseUrl: String,
        request: BProductRequestDto
    ): Result<BProductResponseDto> = runRemoteCall(baseUrl) {
        api(baseUrl).createBrandProduct(request)
    }

    override suspend fun patchBrandProduct(
        baseUrl: String,
        productId: String,
        request: BProductRequestDto
    ): Result<BProductResponseDto> = runRemoteCall(baseUrl) {
        api(baseUrl).patchBrandProduct(productId, request)
    }

    override suspend fun getSellerBatches(baseUrl: String): Result<List<BatchResponseDto>> = runRemoteCall(baseUrl) {
        api(baseUrl).getSellerBatches()
    }

    override suspend fun getBatchesForProduct(baseUrl: String, productId: String): Result<List<BatchResponseDto>> =
        runRemoteCall(baseUrl) { api(baseUrl).getBatchesForProduct(productId) }

    override suspend fun addBatch(baseUrl: String, request: BatchRequestDto): Result<BatchResponseDto> =
        runRemoteCall(baseUrl) { api(baseUrl).addBatch(request) }

    override suspend fun removeBatch(
        baseUrl: String,
        productId: String,
        batchNumber: String,
        unregisteredManufacturerName: String
    ): Result<Unit> {
        return try {
            val resp = api(baseUrl).removeBatch(productId, batchNumber, unregisteredManufacturerName)
            if (resp.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getInventorySummary(baseUrl: String): Result<List<InventorySummaryDto>> =
        runRemoteCall(baseUrl) { api(baseUrl).getInventorySummary() }

    private suspend fun <T> runRemoteCall(baseUrl: String, block: suspend () -> Response<T>): Result<T> {
        return try {
            val resp = block()
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }
}

class PharmaOrderRepository(
    private val demoDataStore: DemoDataStore,
    private val liveAuthStore: LiveAuthStore,
    private val onSessionExpired: () -> Unit
) : OrderRepository {

    private fun api(baseUrl: String): PharmaOsApi =
        RetrofitClient.create(baseUrl, liveAuthStore, onSessionExpired)

    override suspend fun getBuyerOrders(
        env: AppEnvironment,
        baseUrl: String,
        buyerId: Int
    ): Result<List<OrderRecord>> {
        if (env == AppEnvironment.DEMO) {
            val orders = demoDataStore.state.value.orders.filter { it.buyerId == buyerId }
            return Result.success(orders)
        }
        val liveBuyerId = liveAuthStore.currentUserId()
            ?: return Result.failure(IllegalStateException("LIVE buyer session not active. Sign in first."))
        return getBuyerOrdersLive(baseUrl, liveBuyerId)
    }

    override suspend fun getBuyerOrdersLive(baseUrl: String, buyerId: String): Result<List<OrderRecord>> {
        return try {
            val response = api(baseUrl).getOrderHistoryForBuyer(buyerId)
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty().map(::mapOrderHistoryDto))
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getSellerOrdersLive(baseUrl: String, sellerId: String): Result<List<OrderRecord>> {
        return try {
            val response = api(baseUrl).getOrderHistoryForSeller(sellerId)
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty().map(::mapOrderHistoryDto))
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getOrderPackageByIdLive(
        baseUrl: String,
        orderId: String,
        sellerId: String
    ): Result<OrderRecord> {
        return try {
            val response = api(baseUrl).getOrderPackageById(orderId, sellerId)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(mapOrderHistoryDto(body))
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun submitGroupedCheckout(
        baseUrl: String,
        cartLines: List<CartLine>,
        deliveryAddress: String,
        requestedDeliveryDate: String?
    ): Result<CheckoutResponseDto> {
        if (cartLines.isEmpty()) {
            return Result.failure(IllegalArgumentException("Cart is empty."))
        }
        if (deliveryAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("Delivery address is required."))
        }
        val missingSellerLines = cartLines.filter { it.liveSellerId.isNullOrBlank() }
        if (missingSellerLines.isNotEmpty()) {
            return Result.failure(
                IllegalStateException(
                    "Cannot submit LIVE checkout: backend projection did not include sellerId for ${missingSellerLines.joinToString { it.productName }}."
                )
            )
        }

        val grouped = cartLines.groupBy { it.liveSellerId!! }
        val packages = grouped.entries.map { (sellerId, lines) ->
            SellerOrderPackageRequestDto(
                sellerId = sellerId,
                sellerRole = lines.first().sellerRole.name,
                items = lines.map { line ->
                    OrderItemDto(
                        productId = line.effectiveProductId,
                        quantity = line.quantity,
                        unitPrice = BigDecimal.valueOf(line.unitPrice)
                    )
                },
                logisticsCost = BigDecimal.ZERO,
                deliveryAddress = deliveryAddress.trim(),
                requestedDeliveryDate = requestedDeliveryDate?.takeIf { it.isNotBlank() }
            )
        }
        return try {
            val response = api(baseUrl).groupedCheckout(CheckoutRequestDto(packages = packages))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun updatePackageStatusLive(
        baseUrl: String,
        orderId: String,
        sellerId: String,
        status: OrderStatus
    ): Result<OrderPackageResponseDto> {
        if (status == OrderStatus.REJECTED) {
            return Result.failure(
                UnsupportedOperationException("REJECTED status is not supported by the Spring Boot OrderStatus enum.")
            )
        }
        return try {
            val response = api(baseUrl).updatePackageStatus(orderId, sellerId, status.name)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(response)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    private fun mapOrderHistoryDto(dto: OrderHistoryDto): OrderRecord {
        val resolvedOrderId = dto.id?.orderId ?: dto.orderId ?: "ORD_UNKNOWN"
        val resolvedSellerId = dto.id?.sellerId ?: dto.sellerId ?: "SELLER_UNKNOWN"
        val resolvedBuyerId = dto.buyer?.userId ?: liveAuthStore.currentUserId()
        val resolvedBuyerRole = dto.buyer?.role?.let { r -> runCatching { UserRole.valueOf(r) }.getOrNull() }
            ?: UserRole.STOCKIST
        val resolvedSellerRole = dto.sellerRole?.let { r -> runCatching { UserRole.valueOf(r) }.getOrNull() }
            ?: UserRole.BRAND
        val status = dto.status?.let { s -> runCatching { OrderStatus.valueOf(s) }.getOrNull() }
            ?: OrderStatus.PENDING
        val subtotal = dto.subtotalAmount?.toDouble() ?: 0.0
        val logistics = dto.logisticsCost?.toDouble() ?: 0.0
        val total = subtotal + logistics
        val createdLabel = Formatters.dateTime(dto.createdAt)
        val updatedLabel = Formatters.dateTime(dto.updatedAt ?: dto.createdAt)

        return OrderRecord(
            orderId = resolvedOrderId.hashCode(),
            parentCheckoutId = resolvedOrderId,
            buyerId = resolvedBuyerId?.hashCode() ?: -1,
            buyerName = dto.buyer?.fullName ?: resolvedBuyerId ?: "Live Buyer",
            buyerRole = resolvedBuyerRole,
            sellerId = resolvedSellerId.hashCode(),
            sellerName = resolvedSellerId,
            sellerRole = resolvedSellerRole,
            items = dto.orderItems.orEmpty().map { item ->
                OrderLineItem(
                    skuId = item.productId,
                    productName = item.productId,
                    genericName = "Product ID: ${item.productId}",
                    dosageForm = "-",
                    strength = "-",
                    quantity = item.quantity,
                    unitPrice = item.unitPrice.toDouble()
                )
            },
            totalAmount = total,
            status = status,
            createdAt = createdLabel,
            updatedAt = updatedLabel,
            deliveryAddress = dto.deliveryAddress ?: "Server managed",
            requestedDeliveryDate = dto.requestedDeliveryDate?.let { Formatters.date(it) },
            estimatedDeliveryDate = null,
            logisticsCost = dto.logisticsCost?.toDouble(),
            rejectionReason = null,
            deliveryDeducted = dto.deliveryDeducted ?: false,
            statusHistory = listOf(
                OrderStatusEvent(
                    status = status,
                    timestamp = updatedLabel,
                    note = "Current status on Spring Boot server"
                )
            ),
            liveOrderId = resolvedOrderId,
            liveSellerId = resolvedSellerId,
            liveBuyerId = resolvedBuyerId,
            subtotalAmount = subtotal
        )
    }
}

class PharmaReturnRepository(
    private val liveAuthStore: LiveAuthStore,
    private val onSessionExpired: () -> Unit
) : ReturnRepository {

    private fun api(baseUrl: String): PharmaOsApi =
        RetrofitClient.create(baseUrl, liveAuthStore, onSessionExpired)

    override suspend fun requestReturn(
        baseUrl: String,
        orderId: String,
        sellerId: String,
        returnedItems: List<OrderLineItem>,
        reason: String
    ): Result<ReturnedOrderDto> {
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("Return reason is required."))
        }
        return try {
            val req = ReturnOrderRequestDto(
                orderId = orderId,
                sellerId = sellerId,
                returnedItems = returnedItems.map {
                    OrderItemDto(
                        productId = it.skuId,
                        quantity = it.quantity,
                        unitPrice = BigDecimal.valueOf(it.unitPrice)
                    )
                },
                reason = reason.trim()
            )
            val resp = api(baseUrl).requestReturn(req)
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getReturnsForBuyer(baseUrl: String, buyerId: String): Result<List<ReturnedOrderDto>> {
        return try {
            val resp = api(baseUrl).getReturnsForBuyer(buyerId)
            if (resp.isSuccessful) {
                Result.success(resp.body().orEmpty())
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }
}

class PharmaAdminRepository(
    private val liveAuthStore: LiveAuthStore,
    private val onSessionExpired: () -> Unit
) : AdminRepository {

    private fun api(baseUrl: String): PharmaOsApi =
        RetrofitClient.create(baseUrl, liveAuthStore, onSessionExpired)

    override suspend fun getPendingApprovals(baseUrl: String): Result<List<DocumentSubmission>> {
        return try {
            val resp = api(baseUrl).getPendingApprovals()
            if (resp.isSuccessful) {
                val mapped = resp.body().orEmpty().map { dto ->
                    val uid = dto.userId ?: "UNKNOWN_ID"
                    val role = dto.role?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
                        ?: UserRole.STOCKIST
                    val docStatus = when (dto.documentVerificationStatus?.uppercase()) {
                        "APPROVED" -> VerificationStatus.APPROVED
                        "REJECTED" -> VerificationStatus.REJECTED
                        else -> VerificationStatus.PENDING
                    }
                    DocumentSubmission(
                        id = uid,
                        userId = uid.hashCode(),
                        companyName = dto.fullName ?: uid,
                        userRole = role,
                        documentType = "Account & Regulatory Verification (${role.displayName})",
                        licenseNumber = dto.emailId ?: uid,
                        attachmentName = "Server Account Verification Record ($uid)",
                        submittedAt = Formatters.dateTime(dto.createdAt),
                        status = docStatus,
                        reviewerComment = dto.reviewerComments.orEmpty(),
                        liveUserId = uid,
                        accountStatus = dto.accountStatus ?: "PENDING_VERIFICATION"
                    )
                }
                Result.success(mapped)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun approveUser(baseUrl: String, userId: String, comments: String?): Result<LiveUserDto> {
        return try {
            val c = comments?.takeIf { it.isNotBlank() }
            val resp = api(baseUrl).approveUserAccount(
                userId = userId,
                comments = c,
                body = AdminReviewActionRequestDto(reviewerId = "ADM_2026_001", reviewerComments = c, comments = c)
            )
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun rejectUser(baseUrl: String, userId: String, comments: String?): Result<LiveUserDto> {
        return try {
            val c = comments?.takeIf { it.isNotBlank() }
            val resp = api(baseUrl).rejectUserAccount(
                userId = userId,
                comments = c,
                body = AdminReviewActionRequestDto(reviewerId = "ADM_2026_001", reviewerComments = c, comments = c)
            )
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun updateDocumentStatus(
        baseUrl: String,
        userId: String,
        status: VerificationStatus,
        comments: String?
    ): Result<LiveUserDto> {
        return try {
            val resp = api(baseUrl).updateDocumentVerificationStatus(
                userId = userId,
                status = status.name,
                comments = comments?.takeIf { it.isNotBlank() },
                body = AdminReviewActionRequestDto(comments?.takeIf { it.isNotBlank() })
            )
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }
}

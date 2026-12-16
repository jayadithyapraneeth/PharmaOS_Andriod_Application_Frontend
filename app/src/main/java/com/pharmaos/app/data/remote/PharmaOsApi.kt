package com.pharmaos.app.data.remote

import com.pharmaos.app.data.remote.dto.AdminReviewActionRequestDto
import com.pharmaos.app.data.remote.dto.AvailableStockDto
import com.pharmaos.app.data.remote.dto.BProductRequestDto
import com.pharmaos.app.data.remote.dto.BProductResponseDto
import com.pharmaos.app.data.remote.dto.BatchRequestDto
import com.pharmaos.app.data.remote.dto.BatchResponseDto
import com.pharmaos.app.data.remote.dto.BrandComparisonDto
import com.pharmaos.app.data.remote.dto.CheckoutRequestDto
import com.pharmaos.app.data.remote.dto.CheckoutResponseDto
import com.pharmaos.app.data.remote.dto.DynamicStockRecordDto
import com.pharmaos.app.data.remote.dto.FactoryProductDetailDto
import com.pharmaos.app.data.remote.dto.GenericMaterialSummaryDto
import com.pharmaos.app.data.remote.dto.GenericSaltExplorationDto
import com.pharmaos.app.data.remote.dto.InventorySummaryDto
import com.pharmaos.app.data.remote.dto.LiveUserDto
import com.pharmaos.app.data.remote.dto.LoginRequestDto
import com.pharmaos.app.data.remote.dto.MProductRequestDto
import com.pharmaos.app.data.remote.dto.MProductResponseDto
import com.pharmaos.app.data.remote.dto.OrderHistoryDto
import com.pharmaos.app.data.remote.dto.OrderPackageResponseDto
import com.pharmaos.app.data.remote.dto.RefreshTokenRequestDto
import com.pharmaos.app.data.remote.dto.RegisterRequestDto
import com.pharmaos.app.data.remote.dto.ReturnOrderRequestDto
import com.pharmaos.app.data.remote.dto.ReturnedOrderDto
import com.pharmaos.app.data.remote.dto.TokenResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.math.BigDecimal

/**
 * Retrofit contract aligned with Spring Boot /api/pharmaos1/ services:
 * - AuthService (/api/pharmaos1/auth/...)
 * - ProductCatalogService (/api/pharmaos1/products/...)
 * - InventoryService (/api/pharmaos1/inventory/...)
 * - OrderService & ReturnService (/api/pharmaos1/orders/...)
 * - AdminService (/api/pharmaos1/admin/...)
 */
interface PharmaOsApi {

    // --- Wave 1: Auth ---
    @POST("api/pharmaos1/auth/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): Response<LiveUserDto>

    @POST("api/pharmaos1/auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<TokenResponseDto>

    @POST("api/pharmaos1/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequestDto
    ): Response<TokenResponseDto>

    // --- Wave 2: Marketplace Catalogue & Discovery ---
    @GET("api/pharmaos1/products/generic-materials")
    suspend fun getGenericMaterials(): Response<List<GenericMaterialSummaryDto>>

    @GET("api/pharmaos1/products/factory-offers")
    suspend fun getFactoryOffers(
        @Query("productName") productName: String
    ): Response<List<FactoryProductDetailDto>>

    @GET("api/pharmaos1/products/factory-offers-by-spec")
    suspend fun getFactoryOffersBySpec(
        @Query("casNumber") casNumber: String? = null,
        @Query("chemicalGrade") chemicalGrade: String? = null,
        @Query("purityPercentage") purityPercentage: BigDecimal? = null,
        @Query("dosageForm") dosageForm: String? = null
    ): Response<List<FactoryProductDetailDto>>

    @GET("api/pharmaos1/products/salt-exploration")
    suspend fun exploreProductsBySaltComposition(): Response<List<GenericSaltExplorationDto>>

    @GET("api/pharmaos1/products/brand-comparison")
    suspend fun compareBrands(
        @Query("saltComposition") saltComposition: String,
        @Query("drugStrength") drugStrength: Short,
        @Query("dosageForm") dosageForm: String
    ): Response<List<BrandComparisonDto>>

    @GET("api/pharmaos1/products/{productId}/available-stock")
    suspend fun getAvailableStock(
        @Path("productId") productId: String
    ): Response<AvailableStockDto>

    @GET("api/pharmaos1/products/seller-stock")
    suspend fun getAvailableStockForSeller(
        @Query("sellerId") sellerId: String,
        @Query("productId") productId: String
    ): Response<AvailableStockDto>

    @GET("api/pharmaos1/products/low-stock-alerts")
    suspend fun getLowStockAlerts(
        @Query("sellerId") sellerId: String? = null
    ): Response<List<DynamicStockRecordDto>>

    // --- Wave 3: Seller Product & Inventory Management ---
    @POST("api/pharmaos1/products/manufacturer")
    suspend fun createManufacturerProduct(
        @Body request: MProductRequestDto
    ): Response<MProductResponseDto>

    @PATCH("api/pharmaos1/products/manufacturer/{productId}")
    suspend fun patchManufacturerProduct(
        @Path("productId") productId: String,
        @Body request: MProductRequestDto
    ): Response<MProductResponseDto>

    @GET("api/pharmaos1/products/manufacturer")
    suspend fun getManufacturerProducts(
        @Query("manufacturerId") manufacturerId: String? = null
    ): Response<List<MProductResponseDto>>

    @POST("api/pharmaos1/products/brand")
    suspend fun createBrandProduct(
        @Body request: BProductRequestDto
    ): Response<BProductResponseDto>

    @PATCH("api/pharmaos1/products/brand/{productId}")
    suspend fun patchBrandProduct(
        @Path("productId") productId: String,
        @Body request: BProductRequestDto
    ): Response<BProductResponseDto>

    @GET("api/pharmaos1/products/brand")
    suspend fun getBrandProducts(
        @Query("brandId") brandId: String? = null
    ): Response<List<BProductResponseDto>>

    @POST("api/pharmaos1/inventory/batches")
    suspend fun addBatch(
        @Body request: BatchRequestDto
    ): Response<BatchResponseDto>

    @GET("api/pharmaos1/inventory/batches")
    suspend fun getSellerBatches(): Response<List<BatchResponseDto>>

    @GET("api/pharmaos1/inventory/batches/{productId}")
    suspend fun getBatchesForProduct(
        @Path("productId") productId: String
    ): Response<List<BatchResponseDto>>

    @DELETE("api/pharmaos1/inventory/batches")
    suspend fun removeBatch(
        @Query("productId") productId: String,
        @Query("batchNumber") batchNumber: String,
        @Query("unregisteredManufacturerName") unregisteredManufacturerName: String = "Primary_Source"
    ): Response<Unit>

    @GET("api/pharmaos1/inventory/summary")
    suspend fun getInventorySummary(): Response<List<InventorySummaryDto>>

    // --- Wave 4: Grouped Checkout, Orders & Returns ---
    @POST("api/pharmaos1/orders/checkout")
    suspend fun groupedCheckout(
        @Body request: CheckoutRequestDto
    ): Response<CheckoutResponseDto>

    @GET("api/pharmaos1/orders/{orderId}")
    suspend fun getOrderPackageById(
        @Path("orderId") orderId: String,
        @Query("sellerId") sellerId: String
    ): Response<OrderHistoryDto>

    @GET("api/pharmaos1/orders/buyer/{buyerId}")
    suspend fun getOrderHistoryForBuyer(
        @Path("buyerId") buyerId: String
    ): Response<List<OrderHistoryDto>>

    @GET("api/pharmaos1/orders/seller/{sellerId}")
    suspend fun getOrderHistoryForSeller(
        @Path("sellerId") sellerId: String
    ): Response<List<OrderHistoryDto>>

    @PATCH("api/pharmaos1/orders/{orderId}/status")
    suspend fun updatePackageStatus(
        @Path("orderId") orderId: String,
        @Query("sellerId") sellerId: String,
        @Query("status") status: String,
        @Query("cancellationReason") cancellationReason: String? = null
    ): Response<OrderPackageResponseDto>

    @POST("api/pharmaos1/orders/returns")
    suspend fun requestReturn(
        @Body request: ReturnOrderRequestDto
    ): Response<ReturnedOrderDto>

    @GET("api/pharmaos1/orders/returns/buyer/{buyerId}")
    suspend fun getReturnsForBuyer(
        @Path("buyerId") buyerId: String
    ): Response<List<ReturnedOrderDto>>

    // --- Wave 5: Admin Verification ---
    @GET("api/pharmaos1/admin/pending-approvals")
    suspend fun getPendingApprovals(): Response<List<LiveUserDto>>

    @POST("api/pharmaos1/admin/users/{userId}/approve")
    suspend fun approveUserAccount(
        @Path("userId") userId: String,
        @Query("comments") comments: String? = null,
        @Body body: AdminReviewActionRequestDto = AdminReviewActionRequestDto(comments)
    ): Response<LiveUserDto>

    @POST("api/pharmaos1/admin/users/{userId}/reject")
    suspend fun rejectUserAccount(
        @Path("userId") userId: String,
        @Query("comments") comments: String? = null,
        @Body body: AdminReviewActionRequestDto = AdminReviewActionRequestDto(comments)
    ): Response<LiveUserDto>

    @PATCH("api/pharmaos1/admin/users/{userId}/document-status")
    suspend fun updateDocumentVerificationStatus(
        @Path("userId") userId: String,
        @Query("status") status: String,
        @Query("comments") comments: String? = null,
        @Body body: AdminReviewActionRequestDto = AdminReviewActionRequestDto(comments)
    ): Response<LiveUserDto>

    @GET("api/pharmaos1/orders/returns/seller/{sellerId}")
    suspend fun getReturnsForSeller(
        @Path("sellerId") sellerId: String
    ): Response<List<ReturnedOrderDto>>

    @PATCH("api/pharmaos1/orders/returns/{returnId}/status")
    suspend fun updateReturnStatus(
        @Path("returnId") returnId: Long,
        @Query("status") status: String,
        @Query("comments") comments: String? = null
    ): Response<ReturnedOrderDto>

}

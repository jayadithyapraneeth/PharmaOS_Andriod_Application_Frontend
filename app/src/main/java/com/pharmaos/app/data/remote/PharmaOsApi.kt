package com.pharmaos.app.data.remote

import com.pharmaos.app.data.remote.dto.AvailableStockDto
import com.pharmaos.app.data.remote.dto.BrandComparisonDto
import com.pharmaos.app.data.remote.dto.FactoryProductDetailDto
import com.pharmaos.app.data.remote.dto.GenericMaterialSummaryDto
import com.pharmaos.app.data.remote.dto.GenericSaltExplorationDto
import com.pharmaos.app.data.remote.dto.OrderHistoryDto
import com.pharmaos.app.data.remote.dto.OrderRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Strictly verified endpoints from Spring Boot source:
 * - ProductCatalogController (/api/pharmaos1/products)
 * - OrderController (/api/pharmaos1/orders)
 *
 * Operations NOT listed here (e.g., product/batch CRUD, seller incoming orders,
 * document verification queue, complaint management, JWT login) are
 * NOT IMPLEMENTED IN CURRENT BACKEND — see ApiContract.md and BACKEND_GAP_REGISTER.md.
 */
interface PharmaOsApi {

    @GET("api/pharmaos1/products/generic-materials")
    suspend fun getGenericMaterials(): Response<List<GenericMaterialSummaryDto>>

    @GET("api/pharmaos1/products/factory-offers")
    suspend fun getFactoryOffers(
        @Query("productName") productName: String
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

    @POST("api/pharmaos1/orders")
    suspend fun placeOrder(
        @Body request: OrderRequestDto
    ): Response<OrderHistoryDto>

    @GET("api/pharmaos1/orders/{orderId}")
    suspend fun getOrderById(
        @Path("orderId") orderId: Int
    ): Response<OrderHistoryDto>

    @GET("api/pharmaos1/orders/buyer/{buyerId}")
    suspend fun getOrderHistoryForBuyer(
        @Path("buyerId") buyerId: Int
    ): Response<List<OrderHistoryDto>>

    @PATCH("api/pharmaos1/orders/{orderId}/status")
    suspend fun updateOrderStatus(
        @Path("orderId") orderId: Int,
        @Query("status") status: String
    ): Response<OrderHistoryDto>
}

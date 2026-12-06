package com.pharmaos.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

// Mirrors GenericMaterialSummaryProjection.java
data class GenericMaterialSummaryDto(
    @SerializedName("genericMaterial") val genericMaterial: String,
    @SerializedName("totalBulkAvailable") val totalBulkAvailable: Long,
    @SerializedName("competingFactories") val competingFactories: Long
)

// Mirrors FactoryProductDetailProjection.java
data class FactoryProductDetailDto(
    @SerializedName("productId") val productId: String,
    @SerializedName("factoryCompanyName") val factoryCompanyName: String,
    @SerializedName("unitPrice") val unitPrice: BigDecimal,
    @SerializedName("factoryAvailableStock") val factoryAvailableStock: Long
)

// Mirrors GenericSaltExplorationProjection.java
data class GenericSaltExplorationDto(
    @SerializedName("genericSalt") val genericSalt: String,
    @SerializedName("drugStrength") val drugStrength: Short,
    @SerializedName("dosageForm") val dosageForm: String,
    @SerializedName("totalAvailableBrands") val totalAvailableBrands: Long,
    @SerializedName("startingPrice") val startingPrice: BigDecimal,
    @SerializedName("totalFormulationStock") val totalFormulationStock: Long
)

// Mirrors BrandComparisonProjection.java
// Note: backend aliases b.productname AS brandName and b.brandname AS manufacturingCompany
data class BrandComparisonDto(
    @SerializedName("productId") val productId: String,
    @SerializedName("brandName") val brandName: String,
    @SerializedName("manufacturingCompany") val manufacturingCompany: String,
    @SerializedName("unitPrice") val unitPrice: BigDecimal,
    @SerializedName("minOrderQuantity") val minOrderQuantity: Int,
    @SerializedName("brandSpecificStock") val brandSpecificStock: Long,
    @SerializedName("schemeDetails") val schemeDetails: String?
)

// Mirrors ProductCatalogController.getAvailableStock response Map
data class AvailableStockDto(
    @SerializedName("productId") val productId: String,
    @SerializedName("availableQuantity") val availableQuantity: Long
)

// Mirrors OrderItemStructure.java
data class OrderItemDto(
    @SerializedName("productid") val productId: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unitprice") val unitPrice: BigDecimal
)

// Mirrors OrderRequestDTO.java
data class OrderRequestDto(
    @SerializedName("buyerId") val buyerId: Int,
    @SerializedName("sellerRole") val sellerRole: String,
    @SerializedName("items") val items: List<OrderItemDto>,
    @SerializedName("totalAmount") val totalAmount: BigDecimal
)

// Mirrors UserDetails.java (partial fields serialized by Jackson)
data class UserSummaryDto(
    @SerializedName("userid") val userId: Int?,
    @SerializedName("fullname") val fullName: String?,
    @SerializedName("emailid") val emailId: String?,
    @SerializedName("phoneno") val phoneNo: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("accountstatus") val accountStatus: String?
)

// Mirrors OrderHistory.java
data class OrderHistoryDto(
    @SerializedName("orderid") val orderId: Int,
    @SerializedName("buyer") val buyer: UserSummaryDto?,
    @SerializedName("status") val status: String?,
    @SerializedName("orderitems") val orderItems: List<OrderItemDto>?,
    @SerializedName("totalamount") val totalAmount: BigDecimal?,
    @SerializedName("sellerrole") val sellerRole: String?
)

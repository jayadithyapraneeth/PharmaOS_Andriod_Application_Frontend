package com.pharmaos.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

// =========================================================================
// WAVE 1: AUTH & USER ACCOUNT DTOs (AuthService.java, AdminService.java)
// =========================================================================

data class LoginRequestDto(
    @SerializedName("emailId") val emailId: String?,
    @SerializedName("userId") val userId: String?,
    @SerializedName("passwordHash") val passwordHash: String
)

data class RegisterRequestDto(
    @SerializedName("fullname") val fullname: String,
    @SerializedName("emailid") val emailid: String,
    @SerializedName("passwordHash") val passwordHash: String,
    @SerializedName("phoneno") val phoneno: String,
    @SerializedName("role") val role: String
)

data class RefreshTokenRequestDto(
    @SerializedName("refreshToken") val refreshToken: String
)

data class TokenResponseDto(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    @SerializedName("tokenType") val tokenType: String? = "Bearer",
    @SerializedName(value = "expiresInSeconds", alternate = ["expiresIn", "expires_in"])
    val expiresInSeconds: Long? = 3600L
)

data class LiveUserDto(
    @SerializedName(value = "userid", alternate = ["userId"]) val userId: String? = null,
    @SerializedName(value = "fullname", alternate = ["fullName"]) val fullName: String? = null,
    @SerializedName(value = "emailid", alternate = ["emailId"]) val emailId: String? = null,
    @SerializedName(value = "phoneno", alternate = ["phoneNo"]) val phoneNo: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName(value = "accountstatus", alternate = ["accountStatus"]) val accountStatus: String? = null,
    @SerializedName(value = "documentverificationstatus", alternate = ["documentVerificationStatus"])
    val documentVerificationStatus: String? = null,
    @SerializedName(value = "reviewerComments", alternate = ["reviewercomments"])
    val reviewerComments: String? = null,
    @SerializedName(value = "createdat", alternate = ["createdAt"])
    val createdAt: String? = null
)

data class AdminReviewActionRequestDto(
    @SerializedName("reviewerId") val reviewerId: String? = null,
    @SerializedName("reviewerComments") val reviewerComments: String? = null,
    @SerializedName("comments") val comments: String? = null
)

// =========================================================================
// WAVE 2: MARKETPLACE CATALOGUE PROJECTIONS (ProductCatalogService.java)
// =========================================================================

data class GenericMaterialSummaryDto(
    @SerializedName("genericMaterial") val genericMaterial: String,
    @SerializedName("totalBulkAvailable") val totalBulkAvailable: Long,
    @SerializedName("competingFactories") val competingFactories: Long,
    @SerializedName("saltComposition") val saltComposition: String? = null,
    @SerializedName("availableForms") val availableForms: List<String>? = null,
    @SerializedName("minPrice") val minPrice: BigDecimal? = null,
    @SerializedName("maxPrice") val maxPrice: BigDecimal? = null
)

data class FactoryProductDetailDto(
    @SerializedName("productId") val productId: String,
    @SerializedName(value = "manufacturerId", alternate = ["sellerId", "factoryId"])
    val manufacturerId: String? = null,
    @SerializedName("factoryCompanyName") val factoryCompanyName: String,
    @SerializedName("unitPrice") val unitPrice: BigDecimal,
    @SerializedName("factoryAvailableStock") val factoryAvailableStock: Long,
    @SerializedName("casNumber") val casNumber: String? = null,
    @SerializedName("drugStrength") val drugStrength: String? = null,
    @SerializedName("dosageForm") val dosageForm: String? = null,
    @SerializedName("chemicalGrade") val chemicalGrade: String? = null,
    @SerializedName("purityPercentage") val purityPercentage: BigDecimal? = null,
    @SerializedName("minOrderQuantity") val minOrderQuantity: Int? = null,
    @SerializedName("leadTimeDays") val leadTimeDays: Int? = null,
    @SerializedName("saltComposition") val saltComposition: String? = null
)

data class GenericSaltExplorationDto(
    @SerializedName("genericSalt") val genericSalt: String,
    @SerializedName("drugStrength") val drugStrength: Short,
    @SerializedName("dosageForm") val dosageForm: String,
    @SerializedName("totalAvailableBrands") val totalAvailableBrands: Long,
    @SerializedName("startingPrice") val startingPrice: BigDecimal,
    @SerializedName("totalFormulationStock") val totalFormulationStock: Long
)

data class BrandComparisonDto(
    @SerializedName("productId") val productId: String,
    @SerializedName(value = "brandId", alternate = ["sellerId"]) val brandId: String? = null,
    @SerializedName(value = "brandProductName", alternate = ["brandName", "productName"]) val brandName: String? = null,
    @SerializedName(value = "manufacturingCompany", alternate = ["brandOwnerName", "companyName"]) val manufacturingCompany: String? = null,
    @SerializedName("unitPrice") val unitPrice: BigDecimal? = BigDecimal.ZERO,
    @SerializedName("minOrderQuantity") val minOrderQuantity: Int? = 1,
    @SerializedName("brandSpecificStock") val brandSpecificStock: Long? = 0L,
    @SerializedName("schemeDetails") val schemeDetails: String? = null
)

data class AvailableStockDto(
    @SerializedName("productId") val productId: String? = null,
    @SerializedName("sellerId") val sellerId: String? = null,
    @SerializedName(value = "availableQuantity", alternate = ["availableStock"]) val availableQuantity: Long = 0L
)

data class DynamicStockRecordDto(
    @SerializedName(value = "productid", alternate = ["productId"]) val productId: String,
    @SerializedName(value = "productname", alternate = ["productName"]) val productName: String? = null,
    @SerializedName(value = "productsource", alternate = ["productSource"]) val productSource: String? = null,
    @SerializedName(value = "aggregatequantity", alternate = ["aggregateQuantity"]) val aggregateQuantity: Long = 0L
)

// =========================================================================
// WAVE 3: SELLER PRODUCTS & BATCH INVENTORY (ProductCatalogService, InventoryService)
// =========================================================================

data class BProductRequestDto(
    @SerializedName("productId") val productId: String,
    @SerializedName("productName") val productName: String,
    @SerializedName("brandName") val brandName: String? = null,
    @SerializedName("saltComposition") val saltComposition: String? = null,
    @SerializedName("drugStrength") val drugStrength: Short? = null,
    @SerializedName("dosageForm") val dosageForm: String? = null,
    @SerializedName("therapeuticCategory") val therapeuticCategory: String? = null,
    @SerializedName("manufacturerId") val manufacturerId: String? = null,
    @SerializedName("productLogoUrl") val productLogoUrl: String? = null,
    @SerializedName("unitPrice") val unitPrice: BigDecimal,
    @SerializedName("minOrderQuantity") val minOrderQuantity: Int? = null,
    @SerializedName("schemeDetails") val schemeDetails: String? = null,
    @SerializedName("isAvailable") val isAvailable: Boolean? = true
)

data class BProductResponseDto(
    @SerializedName(value = "brandId", alternate = ["brandid"]) val brandId: String,
    @SerializedName(value = "productId", alternate = ["productid"]) val productId: String,
    @SerializedName(value = "productName", alternate = ["productname"]) val productName: String,
    @SerializedName(value = "brandName", alternate = ["brandname"]) val brandName: String? = null,
    @SerializedName(value = "saltComposition", alternate = ["saltcomposition"]) val saltComposition: String? = null,
    @SerializedName(value = "drugStrength", alternate = ["drugstrength"]) val drugStrength: Short? = null,
    @SerializedName(value = "dosageForm", alternate = ["dosageform"]) val dosageForm: String? = null,
    @SerializedName(value = "therapeuticCategory", alternate = ["therapeuticcategory"]) val therapeuticCategory: String? = null,
    @SerializedName(value = "manufacturerId", alternate = ["manufacturerid"]) val manufacturerId: String? = null,
    @SerializedName(value = "productLogoUrl", alternate = ["productlogourl"]) val productLogoUrl: String? = null,
    @SerializedName(value = "unitPrice", alternate = ["unitprice"]) val unitPrice: BigDecimal,
    @SerializedName(value = "minOrderQuantity", alternate = ["minorderquantity"]) val minOrderQuantity: Int = 1,
    @SerializedName(value = "schemeDetails", alternate = ["schemedetails"]) val schemeDetails: String? = null,
    @SerializedName(value = "availableQuantity", alternate = ["availablequantity"]) val availableQuantity: Int = 0,
    @SerializedName(value = "isAvailable", alternate = ["isavailable"]) val isAvailable: Boolean = true,
    @SerializedName(value = "createdAt", alternate = ["createdat"]) val createdAt: String? = null,
    @SerializedName(value = "updatedAt", alternate = ["updatedat"]) val updatedAt: String? = null
)

data class MProductRequestDto(
    @SerializedName("productId") val productId: String,
    @SerializedName("productName") val productName: String,
    @SerializedName("casNumber") val casNumber: String,
    @SerializedName("drugStrength") val drugStrength: String? = null,
    @SerializedName("dosageForm") val dosageForm: String? = null,
    @SerializedName("chemicalGrade") val chemicalGrade: String? = null,
    @SerializedName("purityPercentage") val purityPercentage: BigDecimal? = null,
    @SerializedName("unitPrice") val unitPrice: BigDecimal,
    @SerializedName("minOrderQuantity") val minOrderQuantity: Int? = null,
    @SerializedName("leadTimeDays") val leadTimeDays: Int? = null,
    @SerializedName("regulatoryCertificates") val regulatoryCertificates: List<String>? = null,
    @SerializedName("availabilityStatus") val availabilityStatus: Boolean? = true
)

data class MProductResponseDto(
    @SerializedName(value = "manufacturerId", alternate = ["manufacturerid"]) val manufacturerId: String,
    @SerializedName(value = "productId", alternate = ["productid"]) val productId: String,
    @SerializedName(value = "productName", alternate = ["productname"]) val productName: String,
    @SerializedName(value = "casNumber", alternate = ["casnumber"]) val casNumber: String? = null,
    @SerializedName(value = "drugStrength", alternate = ["drugstrength"]) val drugStrength: String? = null,
    @SerializedName(value = "dosageForm", alternate = ["dosageform"]) val dosageForm: String? = null,
    @SerializedName(value = "chemicalGrade", alternate = ["chemicalgrade"]) val chemicalGrade: String? = null,
    @SerializedName(value = "purityPercentage", alternate = ["puritypercentage"]) val purityPercentage: BigDecimal? = null,
    @SerializedName(value = "unitPrice", alternate = ["unitprice"]) val unitPrice: BigDecimal,
    @SerializedName(value = "minOrderQuantity", alternate = ["minorderquantity"]) val minOrderQuantity: Int = 1,
    @SerializedName(value = "availableQuantity", alternate = ["availablequantity"]) val availableQuantity: Int = 0,
    @SerializedName(value = "availabilityStatus", alternate = ["availabilitystatus"]) val availabilityStatus: Boolean = true,
    @SerializedName(value = "leadTimeDays", alternate = ["leadtimedays"]) val leadTimeDays: Int = 7,
    @SerializedName(value = "regulatoryCertificates", alternate = ["regulatorycertificates"]) val regulatoryCertificates: List<String>? = null,
    @SerializedName(value = "createdAt", alternate = ["createdat"]) val createdAt: String? = null,
    @SerializedName(value = "updatedAt", alternate = ["updatedat"]) val updatedAt: String? = null
)

data class BatchRequestDto(
    @SerializedName("productId") val productId: String,
    @SerializedName("batchNumber") val batchNumber: String,
    @SerializedName("expiryDate") val expiryDate: String,
    @SerializedName("recordedQuantity") val recordedQuantity: Int,
    @SerializedName("unregisteredManufacturerName") val unregisteredManufacturerName: String = "Primary_Source",
    @SerializedName("manufacturerId") val manufacturerId: String? = null
)

data class BatchResponseDto(
    @SerializedName(value = "supplierId", alternate = ["supplierid"]) val supplierId: String,
    @SerializedName(value = "supplierRole", alternate = ["supplierrole"]) val supplierRole: String,
    @SerializedName(value = "productId", alternate = ["productid"]) val productId: String,
    @SerializedName(value = "batchNumber", alternate = ["batchnumber"]) val batchNumber: String,
    @SerializedName(value = "expiryDate", alternate = ["expirydate"]) val expiryDate: String,
    @SerializedName(value = "recordedQuantity", alternate = ["recordedquantity"]) val recordedQuantity: Int,
    @SerializedName(value = "unregisteredManufacturerName", alternate = ["unregisteredmanufacturername"])
    val unregisteredManufacturerName: String = "Primary_Source",
    @SerializedName(value = "manufacturerId", alternate = ["manufacturerid"]) val manufacturerId: String? = null,
    @SerializedName(value = "createdAt", alternate = ["createdat"]) val createdAt: String? = null,
    @SerializedName(value = "updatedAt", alternate = ["updatedat"]) val updatedAt: String? = null
)

data class InventorySummaryDto(
    @SerializedName(value = "productId", alternate = ["productid"]) val productId: String,
    @SerializedName(value = "productName", alternate = ["productname"]) val productName: String,
    @SerializedName(value = "sellerRole", alternate = ["role", "supplierRole"]) val sellerRole: String? = null,
    @SerializedName(value = "unitPrice", alternate = ["unitprice"]) val unitPrice: BigDecimal = BigDecimal.ZERO,
    @SerializedName(value = "minOrderQuantity", alternate = ["minorderquantity"]) val minOrderQuantity: Int = 1,
    @SerializedName(value = "physicalQuantity", alternate = ["physical"]) val physicalQuantity: Long = 0L,
    @SerializedName(value = "reservedQuantity", alternate = ["reserved"]) val reservedQuantity: Long = 0L,
    @SerializedName(value = "availableQuantity", alternate = ["available"]) val availableQuantity: Long = 0L,
    @SerializedName(value = "isAvailable", alternate = ["availableStatus", "availabilitystatus"]) val isAvailable: Boolean = true
)

// =========================================================================
// WAVE 4: GROUPED CHECKOUT, ORDERS & RETURNS (OrderService, ReturnService)
// =========================================================================

data class OrderItemDto(
    @SerializedName(value = "productid", alternate = ["productId"]) val productId: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName(value = "unitprice", alternate = ["unitPrice"]) val unitPrice: BigDecimal
)

data class SellerOrderPackageRequestDto(
    @SerializedName("sellerId") val sellerId: String,
    @SerializedName("sellerRole") val sellerRole: String,
    @SerializedName("items") val items: List<OrderItemDto>,
    @SerializedName("subtotalAmount") val subtotalAmount: BigDecimal? = BigDecimal.ZERO,
    @SerializedName("logisticsCost") val logisticsCost: BigDecimal? = BigDecimal.ZERO,
    @SerializedName("deliveryAddress") val deliveryAddress: String,
    @SerializedName("requestedDeliveryDate") val requestedDeliveryDate: String? = null
)

data class CheckoutRequestDto(
    @SerializedName("buyerId") val buyerId: String? = null,
    @SerializedName("packages") val packages: List<SellerOrderPackageRequestDto>,
    @SerializedName("totalCheckoutAmount") val totalCheckoutAmount: BigDecimal? = null
)

data class OrderPackageResponseDto(
    @SerializedName(value = "orderId", alternate = ["orderid"]) val orderId: String? = null,
    @SerializedName(value = "sellerId", alternate = ["sellerid"]) val sellerId: String? = null,
    @SerializedName(value = "sellerRole", alternate = ["sellerrole"]) val sellerRole: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName(value = "subtotalAmount", alternate = ["subtotalamount", "totalamount"]) val subtotalAmount: BigDecimal? = null,
    @SerializedName(value = "logisticsCost", alternate = ["logisticscost"]) val logisticsCost: BigDecimal? = null,
    @SerializedName(value = "items", alternate = ["orderitems", "orderItems"]) val items: List<OrderItemDto>? = null,
    @SerializedName(value = "deliveryAddress", alternate = ["deliveryaddress"]) val deliveryAddress: String? = null,
    @SerializedName(value = "requestedDeliveryDate", alternate = ["requesteddeliverydate"]) val requestedDeliveryDate: String? = null,
    @SerializedName(value = "deliveryDeducted", alternate = ["deliverydeducted"]) val deliveryDeducted: Boolean? = null
)

data class CheckoutResponseDto(
    @SerializedName(value = "parentOrderId", alternate = ["orderId", "orderid"]) val parentOrderId: String,
    @SerializedName("buyerId") val buyerId: String? = null,
    @SerializedName(value = "totalCheckoutAmount", alternate = ["totalAmount", "grandTotal"]) val totalCheckoutAmount: BigDecimal = BigDecimal.ZERO,
    @SerializedName("packages") val packages: List<OrderPackageResponseDto> = emptyList(),
    @SerializedName("createdAt") val createdAt: String? = null
)

data class OrderHistoryIdDto(
    @SerializedName(value = "orderId", alternate = ["orderid"]) val orderId: String? = null,
    @SerializedName(value = "sellerId", alternate = ["sellerid"]) val sellerId: String? = null
)

data class OrderHistoryDto(
    @SerializedName("id") val id: OrderHistoryIdDto? = null,
    @SerializedName(value = "orderId", alternate = ["orderid"]) val orderId: String? = null,
    @SerializedName(value = "sellerId", alternate = ["sellerid"]) val sellerId: String? = null,
    @SerializedName("buyer") val buyer: LiveUserDto? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName(value = "orderitems", alternate = ["orderItems", "items"]) val orderItems: List<OrderItemDto>? = null,
    @SerializedName(value = "subtotalAmount", alternate = ["subtotalamount", "totalamount"]) val subtotalAmount: BigDecimal? = null,
    @SerializedName(value = "logisticsCost", alternate = ["logisticscost"]) val logisticsCost: BigDecimal? = null,
    @SerializedName(value = "sellerrole", alternate = ["sellerRole"]) val sellerRole: String? = null,
    @SerializedName(value = "deliveryAddress", alternate = ["deliveryaddress"]) val deliveryAddress: String? = null,
    @SerializedName(value = "requestedDeliveryDate", alternate = ["requesteddeliverydate"]) val requestedDeliveryDate: String? = null,
    @SerializedName(value = "deliveryDeducted", alternate = ["deliverydeducted"]) val deliveryDeducted: Boolean? = null,
    @SerializedName(value = "date", alternate = ["createdAt", "createdat"]) val createdAt: String? = null,
    @SerializedName(value = "updatedat", alternate = ["updatedAt"]) val updatedAt: String? = null
)

data class ReturnOrderRequestDto(
    @SerializedName("orderId") val orderId: String,
    @SerializedName("sellerId") val sellerId: String,
    @SerializedName("returnedItems") val returnedItems: List<OrderItemDto>,
    @SerializedName("reason") val reason: String
)

data class ReturnedOrderDto(
    @SerializedName(value = "returnOrderId", alternate = ["return_order_id", "id"]) val returnOrderId: String? = null,
    @SerializedName(value = "orderId", alternate = ["orderid"]) val orderId: String? = null,
    @SerializedName(value = "sellerId", alternate = ["sellerid"]) val sellerId: String? = null,
    @SerializedName("buyer") val buyer: LiveUserDto? = null,
    @SerializedName("buyerId") val buyerId: String? = null,
    @SerializedName(value = "returnedItems", alternate = ["returneditems"]) val returnedItems: List<OrderItemDto>? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("received") val received: Boolean? = null,
    @SerializedName("resellable") val resellable: Boolean? = null,
    @SerializedName(value = "createdAt", alternate = ["createdat"]) val createdAt: String? = null
)

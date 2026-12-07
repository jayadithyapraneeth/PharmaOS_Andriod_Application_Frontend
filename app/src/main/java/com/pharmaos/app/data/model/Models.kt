package com.pharmaos.app.data.model

data class UserAccount(
    val userId: Int,
    val fullName: String,
    val organizationName: String,
    val username: String,
    val email: String,
    val phone: String,
    val address: String,
    val contactPersonName: String,
    val contactPersonPhone: String,
    val role: UserRole,
    val licenseNumber: String,
    val secondaryRegistrationId: String,
    val attachedDocuments: List<String>,
    val verificationStatus: VerificationStatus,
    val accountStatus: String = "ACTIVE",
    val isEmptyDemoProfile: Boolean = false,
    val liveUserId: String? = null,
    val liveDocVerificationStatus: String? = null,
    val reviewerComments: String? = null
) {
    val effectiveLiveId: String get() = liveUserId ?: userId.toString()
}

data class DosageFormOffering(
    val skuId: String,
    val productId: String,
    val dosageForm: String,
    val strength: String,
    val unitPrice: Double,
    val minOrderQuantity: Int,
    val isAvailable: Boolean = true
)

data class ManufacturerProduct(
    val productId: String,
    val manufacturerId: Int,
    val manufacturerName: String,
    val genericName: String,
    val saltComposition: String,
    val casNumber: String,
    val chemicalGrade: String?,
    val purityPercentage: Double?,
    val leadTimeDays: Int?,
    val regulatoryCertificates: List<String>,
    val forms: List<DosageFormOffering>
)

data class BrandProduct(
    val skuId: String,
    val brandUserId: Int,
    val brandOwnerName: String,
    val brandProductName: String,
    val genericName: String,
    val saltComposition: String,
    val drugStrengthMg: Int,
    val dosageForm: String,
    val therapeuticCategory: String,
    val unitPrice: Double,
    val minOrderQuantity: Int,
    val schemeDetails: String?,
    val imageLabels: List<String>,
    val isAvailable: Boolean = true
)

data class BatchRecord(
    val batchId: String,
    val skuId: String,
    val ownerUserId: Int,
    val ownerRole: UserRole,
    val productName: String,
    val supplierName: String,
    val batchNumber: String,
    val manufacturingDate: String,
    val expiryDate: String,
    val physicalQuantity: Int,
    val unregisteredManufacturerName: String = "Primary_Source"
)

data class StockReservation(
    val reservationId: String,
    val orderId: Int,
    val skuId: String,
    val quantity: Int,
    val active: Boolean
)

data class StockBreakdown(
    val skuId: String,
    val physicalQuantity: Int,
    val reservedQuantity: Int,
    val availableQuantity: Int
)

data class OrderLineItem(
    val skuId: String,
    val productName: String,
    val genericName: String,
    val dosageForm: String,
    val strength: String,
    val quantity: Int,
    val unitPrice: Double,
    val labelRequirement: String? = null
) {
    val lineTotal: Double get() = quantity * unitPrice
}

data class OrderStatusEvent(
    val status: OrderStatus,
    val timestamp: String,
    val note: String
)

data class OrderRecord(
    val orderId: Int,
    val parentCheckoutId: String?,
    val buyerId: Int,
    val buyerName: String,
    val buyerRole: UserRole,
    val sellerId: Int,
    val sellerName: String,
    val sellerRole: UserRole,
    val items: List<OrderLineItem>,
    val totalAmount: Double,
    val status: OrderStatus,
    val createdAt: String,
    val updatedAt: String,
    val deliveryAddress: String,
    val requestedDeliveryDate: String?,
    val estimatedDeliveryDate: String?,
    val logisticsCost: Double?,
    val rejectionReason: String? = null,
    val deliveryDeducted: Boolean = false,
    val statusHistory: List<OrderStatusEvent> = emptyList(),
    val liveOrderId: String? = null,
    val liveSellerId: String? = null,
    val liveBuyerId: String? = null,
    val subtotalAmount: Double? = null
) {
    val displayOrderId: String get() = liveOrderId ?: orderId.toString()
    val packageKey: String get() = if (liveOrderId != null) "${liveOrderId}::${liveSellerId.orEmpty()}" else orderId.toString()
}

data class CartLine(
    val skuId: String,
    val sellerId: Int,
    val sellerName: String,
    val sellerRole: UserRole,
    val productName: String,
    val genericName: String,
    val dosageForm: String,
    val strength: String,
    val unitPrice: Double,
    val minOrderQuantity: Int,
    val quantity: Int,
    val liveSellerId: String? = null,
    val productIdRaw: String? = null
) {
    val lineTotal: Double get() = quantity * unitPrice
    val effectiveProductId: String get() = productIdRaw ?: skuId
    val sellerGroupKey: String get() = liveSellerId ?: sellerId.toString()
}

data class DocumentSubmission(
    val id: String,
    val userId: Int,
    val companyName: String,
    val userRole: UserRole,
    val documentType: String,
    val licenseNumber: String,
    val attachmentName: String,
    val submittedAt: String,
    val status: VerificationStatus,
    val reviewerComment: String = "",
    val liveUserId: String? = null,
    val accountStatus: String? = null
)

data class ComplaintTicket(
    val id: String,
    val submittedByUserId: Int,
    val submittedByName: String,
    val submittedByRole: UserRole,
    val relatedOrderId: Int?,
    val category: String,
    val subject: String,
    val description: String,
    val evidenceSummary: String,
    val createdAt: String,
    val priority: ComplaintPriority,
    val status: ComplaintStatus,
    val internalNotes: List<String> = emptyList(),
    val resolutionReason: String? = null
)

data class AdminActivityLog(
    val id: String,
    val timestamp: String,
    val summary: String
)

// Exploration & comparison summary models (shared across DEMO and LIVE layers)
data class GenericMaterialSummary(
    val genericMaterial: String,
    val saltComposition: String,
    val availableForms: List<String>,
    val totalBulkAvailable: Long,
    val competingFactories: Int,
    val minPrice: Double?,
    val maxPrice: Double?
)

data class FactoryOffer(
    val skuId: String,
    val productId: String,
    val manufacturerId: Int,
    val factoryCompanyName: String,
    val genericName: String,
    val saltComposition: String,
    val dosageForm: String,
    val strength: String,
    val chemicalGrade: String?,
    val purityPercentage: Double?,
    val unitPrice: Double,
    val minOrderQuantity: Int?,
    val leadTimeDays: Int?,
    val availableStock: Long,
    val liveSellerId: String? = null,
    val casNumber: String? = null
)

data class SaltFormulationSummary(
    val genericSalt: String,
    val drugStrength: Int,
    val dosageForm: String,
    val totalAvailableBrands: Int,
    val startingPrice: Double,
    val totalFormulationStock: Long
)

data class BrandComparisonOffer(
    val skuId: String,
    val brandUserId: Int,
    val brandProductName: String,
    val genericName: String,
    val manufacturingCompany: String,
    val saltComposition: String,
    val drugStrengthMg: Int,
    val dosageForm: String,
    val unitPrice: Double,
    val minOrderQuantity: Int,
    val availableStock: Long,
    val schemeDetails: String?,
    val imageLabels: List<String>,
    val liveSellerId: String? = null
)

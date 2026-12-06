package com.pharmaos.app.data.demo

import com.pharmaos.app.data.model.AdminActivityLog
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.BrandProduct
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.ComplaintPriority
import com.pharmaos.app.data.model.ComplaintStatus
import com.pharmaos.app.data.model.ComplaintTicket
import com.pharmaos.app.data.model.DocumentSubmission
import com.pharmaos.app.data.model.DosageFormOffering
import com.pharmaos.app.data.model.ManufacturerProduct
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.StockBreakdown
import com.pharmaos.app.data.model.StockReservation
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.model.VerificationStatus
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.domain.InventoryStateSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class DemoDatabaseState(
    val accounts: List<UserAccount> = DemoSeedData.demoAccounts,
    val manufacturerProducts: List<ManufacturerProduct> = DemoSeedData.manufacturerProducts,
    val brandProducts: List<BrandProduct> = DemoSeedData.brandProducts,
    val batches: List<BatchRecord> = DemoSeedData.batches,
    val reservations: List<StockReservation> = DemoSeedData.reservations,
    val orders: List<OrderRecord> = DemoSeedData.orders,
    val documents: List<DocumentSubmission> = DemoSeedData.documentSubmissions,
    val complaints: List<ComplaintTicket> = DemoSeedData.complaints,
    val adminLogs: List<AdminActivityLog> = DemoSeedData.adminActivityLogs,
    val brandCart: List<CartLine> = emptyList(),
    val stockistCart: List<CartLine> = emptyList()
) {
    val stockMap: Map<String, StockBreakdown>
        get() = InventoryEngine.calculateAllStockBreakdowns(batches, reservations)

    fun stockFor(skuId: String): StockBreakdown =
        InventoryEngine.calculateStockBreakdown(skuId, batches, reservations)
}

class DemoDataStore {
    private val _state = MutableStateFlow(DemoDatabaseState())
    val state: StateFlow<DemoDatabaseState> = _state.asStateFlow()

    fun resetDemoData() {
        _state.value = DemoDatabaseState()
    }

    fun registerDemoUser(
        fullName: String,
        organizationName: String,
        email: String,
        phone: String,
        address: String,
        licenseNumber: String,
        role: UserRole
    ): Result<UserAccount> {
        val current = _state.value
        if (current.accounts.any { it.email.equals(email.trim(), ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Email already registered in demo directory."))
        }
        if (current.accounts.any { it.phone == phone.trim() }) {
            return Result.failure(IllegalArgumentException("Phone number already registered in demo directory."))
        }
        val nextId = (current.accounts.maxOfOrNull { it.userId } ?: 1000) + 1
        val newAccount = UserAccount(
            userId = nextId,
            fullName = fullName.trim(),
            organizationName = organizationName.trim(),
            username = email.substringBefore("@").lowercase().replace("[^a-z0-9_]".toRegex(), "_"),
            email = email.trim(),
            phone = phone.trim(),
            address = address.trim(),
            contactPersonName = fullName.trim(),
            contactPersonPhone = phone.trim(),
            role = role,
            licenseNumber = licenseNumber.trim(),
            secondaryRegistrationId = "DEMO-REG-$nextId",
            attachedDocuments = listOf("${role.name.lowercase()}_submitted_doc.pdf"),
            verificationStatus = VerificationStatus.PENDING,
            isEmptyDemoProfile = role == UserRole.MANUFACTURER
        )
        val newDoc = DocumentSubmission(
            id = "DOC-$nextId",
            userId = nextId,
            companyName = newAccount.organizationName,
            userRole = role,
            documentType = "${role.displayName} Regulatory Registration",
            licenseNumber = newAccount.licenseNumber,
            attachmentName = newAccount.attachedDocuments.first(),
            submittedAt = LocalDate.now().toString(),
            status = VerificationStatus.PENDING
        )
        _state.update {
            it.copy(
                accounts = it.accounts + newAccount,
                documents = listOf(newDoc) + it.documents
            )
        }
        return Result.success(newAccount)
    }

    fun updateProfile(updated: UserAccount): UserAccount {
        _state.update { db ->
            db.copy(
                accounts = db.accounts.map { if (it.userId == updated.userId) updated else it }
            )
        }
        return updated
    }

    // --- Manufacturer Product & Batch Operations ---

    fun addManufacturerProductWithFirstBatch(
        manufacturer: UserAccount,
        genericName: String,
        saltComposition: String,
        casNumber: String,
        chemicalGrade: String?,
        purityPercentage: Double?,
        leadTimeDays: Int?,
        dosageForm: String,
        strength: String,
        unitPrice: Double,
        minOrderQuantity: Int,
        batchNumber: String,
        manufacturingDate: String,
        expiryDate: String,
        initialQuantity: Int
    ): Result<ManufacturerProduct> {
        val batchError = InventoryEngine.validateBatchInput(
            batchNumber, manufacturingDate, expiryDate, initialQuantity
        )
        if (batchError != null) return Result.failure(IllegalArgumentException(batchError))
        if (genericName.isBlank() || saltComposition.isBlank() || dosageForm.isBlank() || strength.isBlank()) {
            return Result.failure(IllegalArgumentException("Product name, salt composition, form, and strength are required."))
        }
        if (unitPrice <= 0.0 || minOrderQuantity <= 0) {
            return Result.failure(IllegalArgumentException("Unit price and MOQ must be positive."))
        }

        val ts = System.currentTimeMillis().toString().takeLast(5)
        val productId = "MFG_${manufacturer.userId}_$ts"
        val skuId = "${productId}_${dosageForm.take(3).uppercase()}"

        val newProduct = ManufacturerProduct(
            productId = productId,
            manufacturerId = manufacturer.userId,
            manufacturerName = manufacturer.organizationName,
            genericName = genericName.trim(),
            saltComposition = saltComposition.trim(),
            casNumber = casNumber.trim().ifBlank { "Pending CAS" },
            chemicalGrade = chemicalGrade?.takeIf { it.isNotBlank() },
            purityPercentage = purityPercentage,
            leadTimeDays = leadTimeDays,
            regulatoryCertificates = listOf("Demo-GMP"),
            forms = listOf(
                DosageFormOffering(
                    skuId = skuId,
                    productId = productId,
                    dosageForm = dosageForm.trim(),
                    strength = strength.trim(),
                    unitPrice = unitPrice,
                    minOrderQuantity = minOrderQuantity
                )
            )
        )
        val newBatch = BatchRecord(
            batchId = "B_${skuId}_$ts",
            skuId = skuId,
            ownerUserId = manufacturer.userId,
            ownerRole = UserRole.MANUFACTURER,
            productName = "${genericName.trim()} ${strength.trim()} (${dosageForm.trim()})",
            supplierName = manufacturer.organizationName,
            batchNumber = batchNumber.trim(),
            manufacturingDate = manufacturingDate.trim(),
            expiryDate = expiryDate.trim(),
            physicalQuantity = initialQuantity
        )

        _state.update { db ->
            db.copy(
                manufacturerProducts = listOf(newProduct) + db.manufacturerProducts,
                batches = listOf(newBatch) + db.batches
            )
        }
        return Result.success(newProduct)
    }

    fun updateManufacturerFormPrice(productId: String, skuId: String, newPrice: Double): Result<Unit> {
        if (newPrice <= 0.0) return Result.failure(IllegalArgumentException("Unit price must be greater than zero."))
        _state.update { db ->
            db.copy(
                manufacturerProducts = db.manufacturerProducts.map { prod ->
                    if (prod.productId == productId) {
                        prod.copy(
                            forms = prod.forms.map { form ->
                                if (form.skuId == skuId) form.copy(unitPrice = newPrice) else form
                            }
                        )
                    } else prod
                }
            )
        }
        return Result.success(Unit)
    }

    fun addManufacturerDosageForm(
        productId: String,
        dosageForm: String,
        strength: String,
        unitPrice: Double,
        minOrderQuantity: Int
    ): Result<DosageFormOffering> {
        if (dosageForm.isBlank() || strength.isBlank() || unitPrice <= 0.0 || minOrderQuantity <= 0) {
            return Result.failure(IllegalArgumentException("Provide valid form, strength, price, and MOQ."))
        }
        val skuId = "${productId}_${dosageForm.take(3).uppercase()}_${System.currentTimeMillis().toString().takeLast(3)}"
        val offering = DosageFormOffering(skuId, productId, dosageForm.trim(), strength.trim(), unitPrice, minOrderQuantity)
        _state.update { db ->
            db.copy(
                manufacturerProducts = db.manufacturerProducts.map { prod ->
                    if (prod.productId == productId) prod.copy(forms = prod.forms + offering) else prod
                }
            )
        }
        return Result.success(offering)
    }

    // --- Brand Product Operations ---

    fun addBrandProductWithFirstBatch(
        brandUser: UserAccount,
        brandProductName: String,
        genericName: String,
        saltComposition: String,
        drugStrengthMg: Int,
        dosageForm: String,
        therapeuticCategory: String,
        unitPrice: Double,
        minOrderQuantity: Int,
        schemeDetails: String?,
        imageLabels: List<String>,
        batchNumber: String,
        manufacturingDate: String,
        expiryDate: String,
        initialQuantity: Int
    ): Result<BrandProduct> {
        val batchError = InventoryEngine.validateBatchInput(
            batchNumber, manufacturingDate, expiryDate, initialQuantity
        )
        if (batchError != null) return Result.failure(IllegalArgumentException(batchError))
        if (brandProductName.isBlank() || genericName.isBlank() || saltComposition.isBlank() || drugStrengthMg <= 0) {
            return Result.failure(IllegalArgumentException("Brand name, generic name, salt, and strength are required."))
        }
        if (unitPrice <= 0.0 || minOrderQuantity <= 0) {
            return Result.failure(IllegalArgumentException("Unit price and MOQ must be greater than zero."))
        }

        val ts = System.currentTimeMillis().toString().takeLast(5)
        val skuId = "BR_${brandUser.userId}_$ts"
        val newProduct = BrandProduct(
            skuId = skuId,
            brandUserId = brandUser.userId,
            brandOwnerName = brandUser.organizationName,
            brandProductName = brandProductName.trim(),
            genericName = genericName.trim(),
            saltComposition = saltComposition.trim(),
            drugStrengthMg = drugStrengthMg,
            dosageForm = dosageForm.trim(),
            therapeuticCategory = therapeuticCategory.trim().ifBlank { "General Formulations" },
            unitPrice = unitPrice,
            minOrderQuantity = minOrderQuantity,
            schemeDetails = schemeDetails?.takeIf { it.isNotBlank() },
            imageLabels = imageLabels.ifEmpty { listOf("Standard Pack Placeholder") }
        )
        val newBatch = BatchRecord(
            batchId = "B_${skuId}_$ts",
            skuId = skuId,
            ownerUserId = brandUser.userId,
            ownerRole = UserRole.BRAND,
            productName = brandProductName.trim(),
            supplierName = brandUser.organizationName,
            batchNumber = batchNumber.trim(),
            manufacturingDate = manufacturingDate.trim(),
            expiryDate = expiryDate.trim(),
            physicalQuantity = initialQuantity
        )
        _state.update { db ->
            db.copy(
                brandProducts = listOf(newProduct) + db.brandProducts,
                batches = listOf(newBatch) + db.batches
            )
        }
        return Result.success(newProduct)
    }

    fun updateBrandProductTerms(
        skuId: String,
        newPrice: Double,
        newMoq: Int,
        imageLabels: List<String>
    ): Result<Unit> {
        if (newPrice <= 0.0 || newMoq <= 0) {
            return Result.failure(IllegalArgumentException("Price and MOQ must be positive."))
        }
        _state.update { db ->
            db.copy(
                brandProducts = db.brandProducts.map { prod ->
                    if (prod.skuId == skuId) {
                        prod.copy(
                            unitPrice = newPrice,
                            minOrderQuantity = newMoq,
                            imageLabels = imageLabels
                        )
                    } else prod
                }
            )
        }
        return Result.success(Unit)
    }

    // --- Shared Batch Operations ---

    fun addBatch(
        ownerUser: UserAccount,
        skuId: String,
        productName: String,
        batchNumber: String,
        manufacturingDate: String,
        expiryDate: String,
        quantity: Int
    ): Result<BatchRecord> {
        val err = InventoryEngine.validateBatchInput(batchNumber, manufacturingDate, expiryDate, quantity)
        if (err != null) return Result.failure(IllegalArgumentException(err))

        val duplicate = _state.value.batches.any {
            it.skuId == skuId && it.batchNumber.equals(batchNumber.trim(), ignoreCase = true)
        }
        if (duplicate) {
            return Result.failure(IllegalArgumentException("Batch $batchNumber already exists for this SKU."))
        }
        val batch = BatchRecord(
            batchId = "B_${skuId}_${System.currentTimeMillis().toString().takeLast(5)}",
            skuId = skuId,
            ownerUserId = ownerUser.userId,
            ownerRole = ownerUser.role,
            productName = productName,
            supplierName = ownerUser.organizationName,
            batchNumber = batchNumber.trim(),
            manufacturingDate = manufacturingDate.trim(),
            expiryDate = expiryDate.trim(),
            physicalQuantity = quantity
        )
        _state.update { db -> db.copy(batches = listOf(batch) + db.batches) }
        return Result.success(batch)
    }

    fun removeBatch(batchId: String): Result<Unit> {
        val db = _state.value
        val check = InventoryEngine.canRemoveBatch(batchId, db.batches, db.reservations)
        if (check.isFailure) return Result.failure(check.exceptionOrNull()!!)
        _state.update { current ->
            current.copy(batches = current.batches.filterNot { it.batchId == batchId })
        }
        return Result.success(Unit)
    }

    // --- Cart Operations (Separate for Brand Purchasing vs Stockist Procurement) ---

    fun addToCart(buyerRole: UserRole, line: CartLine): Result<Unit> {
        val available = _state.value.stockFor(line.skuId).availableQuantity
        if (line.quantity <= 0) return Result.failure(IllegalArgumentException("Quantity must be greater than zero."))
        if (line.quantity < line.minOrderQuantity) {
            return Result.failure(IllegalArgumentException("Minimum order quantity is ${line.minOrderQuantity}."))
        }
        val currentCart = if (buyerRole == UserRole.BRAND) _state.value.brandCart else _state.value.stockistCart
        val existingQty = currentCart.find { it.skuId == line.skuId }?.quantity ?: 0
        if (existingQty + line.quantity > available) {
            return Result.failure(
                IllegalArgumentException("Cannot add ${line.quantity}: total exceeds available stock ($available).")
            )
        }
        val updatedCart = if (existingQty > 0) {
            currentCart.map {
                if (it.skuId == line.skuId) it.copy(quantity = it.quantity + line.quantity) else it
            }
        } else {
            currentCart + line
        }
        _state.update { db ->
            if (buyerRole == UserRole.BRAND) db.copy(brandCart = updatedCart) else db.copy(stockistCart = updatedCart)
        }
        return Result.success(Unit)
    }

    fun updateCartQuantity(buyerRole: UserRole, skuId: String, newQty: Int): Result<Unit> {
        val currentCart = if (buyerRole == UserRole.BRAND) _state.value.brandCart else _state.value.stockistCart
        val item = currentCart.find { it.skuId == skuId }
            ?: return Result.failure(IllegalArgumentException("Cart item not found."))
        if (newQty < item.minOrderQuantity) {
            return Result.failure(IllegalArgumentException("MOQ is ${item.minOrderQuantity} units."))
        }
        val available = _state.value.stockFor(skuId).availableQuantity
        if (newQty > available) {
            return Result.failure(IllegalArgumentException("Only $available units available."))
        }
        val updated = currentCart.map { if (it.skuId == skuId) it.copy(quantity = newQty) else it }
        _state.update { db ->
            if (buyerRole == UserRole.BRAND) db.copy(brandCart = updated) else db.copy(stockistCart = updated)
        }
        return Result.success(Unit)
    }

    fun removeFromCart(buyerRole: UserRole, skuId: String) {
        _state.update { db ->
            if (buyerRole == UserRole.BRAND) {
                db.copy(brandCart = db.brandCart.filterNot { it.skuId == skuId })
            } else {
                db.copy(stockistCart = db.stockistCart.filterNot { it.skuId == skuId })
            }
        }
    }

    fun checkoutCart(
        buyer: UserAccount,
        deliveryAddress: String,
        requestedDeliveryDate: String?
    ): Result<List<OrderRecord>> {
        val db = _state.value
        val cart = if (buyer.role == UserRole.BRAND) db.brandCart else db.stockistCart
        val snapshot = InventoryStateSnapshot(db.batches, db.reservations, db.orders)
        val sellerMap = db.accounts.associateBy { it.userId }
        val result = InventoryEngine.submitOrders(
            snapshot = snapshot,
            buyer = buyer,
            sellerLookup = sellerMap,
            cartLines = cart,
            deliveryAddress = deliveryAddress,
            requestedDeliveryDate = requestedDeliveryDate
        )
        return result.map { (newSnapshot, createdOrders) ->
            _state.update { current ->
                current.copy(
                    batches = newSnapshot.batches,
                    reservations = newSnapshot.reservations,
                    orders = newSnapshot.orders,
                    brandCart = if (buyer.role == UserRole.BRAND) emptyList() else current.brandCart,
                    stockistCart = if (buyer.role == UserRole.STOCKIST) emptyList() else current.stockistCart
                )
            }
            createdOrders
        }
    }

    // --- Order Lifecycle Mutations ---

    fun confirmOrder(orderId: Int): Result<Unit> = applySnapshotMutation {
        InventoryEngine.confirmOrder(it, orderId)
    }

    fun dispatchOrder(orderId: Int): Result<Unit> = applySnapshotMutation {
        InventoryEngine.dispatchOrder(it, orderId)
    }

    fun deliverOrder(orderId: Int): Result<Unit> = applySnapshotMutation {
        InventoryEngine.deliverOrder(it, orderId)
    }

    fun cancelOrder(orderId: Int, reason: String? = null): Result<Unit> = applySnapshotMutation {
        InventoryEngine.cancelOrder(it, orderId, reason)
    }

    fun rejectOrder(orderId: Int, reason: String): Result<Unit> = applySnapshotMutation {
        InventoryEngine.rejectOrder(it, orderId, reason)
    }

    private fun applySnapshotMutation(
        op: (InventoryStateSnapshot) -> Result<InventoryStateSnapshot>
    ): Result<Unit> {
        val db = _state.value
        val snapshot = InventoryStateSnapshot(db.batches, db.reservations, db.orders)
        return op(snapshot).map { updated ->
            _state.update { current ->
                current.copy(
                    batches = updated.batches,
                    reservations = updated.reservations,
                    orders = updated.orders
                )
            }
        }
    }

    // --- Admin Document & Complaint Actions ---

    fun updateDocumentVerification(
        documentId: String,
        newStatus: VerificationStatus,
        comment: String
    ) {
        val today = LocalDate.now().toString()
        _state.update { db ->
            val targetDoc = db.documents.find { it.id == documentId }
            val updatedDocs = db.documents.map { doc ->
                if (doc.id == documentId) {
                    doc.copy(status = newStatus, reviewerComment = comment.trim())
                } else doc
            }
            val updatedAccounts = if (targetDoc != null) {
                db.accounts.map { acc ->
                    if (acc.userId == targetDoc.userId) acc.copy(verificationStatus = newStatus) else acc
                }
            } else db.accounts
            val logEntry = AdminActivityLog(
                id = "LOG-${System.currentTimeMillis().toString().takeLast(5)}",
                timestamp = today,
                summary = "Document $documentId marked ${newStatus.label} (Demo verification)."
            )
            db.copy(
                documents = updatedDocs,
                accounts = updatedAccounts,
                adminLogs = listOf(logEntry) + db.adminLogs
            )
        }
    }

    fun updateComplaintPriority(complaintId: String, priority: ComplaintPriority) {
        _state.update { db ->
            db.copy(
                complaints = db.complaints.map {
                    if (it.id == complaintId) it.copy(priority = priority) else it
                }
            )
        }
    }

    fun addComplaintInternalNote(complaintId: String, note: String) {
        if (note.isBlank()) return
        _state.update { db ->
            db.copy(
                complaints = db.complaints.map {
                    if (it.id == complaintId) {
                        it.copy(internalNotes = it.internalNotes + "[${LocalDate.now()}] ${note.trim()}")
                    } else it
                }
            )
        }
    }

    fun updateComplaintStatus(
        complaintId: String,
        newStatus: ComplaintStatus,
        reason: String? = null
    ) {
        val today = LocalDate.now().toString()
        _state.update { db ->
            val updated = db.complaints.map { c ->
                if (c.id == complaintId) {
                    val note = when (newStatus) {
                        ComplaintStatus.ESCALATED -> "[$today] Escalated to Senior Compliance Board (Demo)."
                        ComplaintStatus.UNDER_REVIEW -> "[$today] Moved to Under Review."
                        ComplaintStatus.RESOLVED -> "[$today] Resolved: ${reason?.trim().orEmpty()}"
                        ComplaintStatus.REJECTED -> "[$today] Rejected: ${reason?.trim().orEmpty()}"
                        ComplaintStatus.OPEN -> "[$today] Reopened."
                    }
                    c.copy(
                        status = newStatus,
                        resolutionReason = reason?.takeIf { it.isNotBlank() } ?: c.resolutionReason,
                        internalNotes = c.internalNotes + note
                    )
                } else c
            }
            val log = AdminActivityLog(
                id = "LOG-${System.currentTimeMillis().toString().takeLast(5)}",
                timestamp = today,
                summary = "Complaint $complaintId transitioned to ${newStatus.label}."
            )
            db.copy(complaints = updated, adminLogs = listOf(log) + db.adminLogs)
        }
    }
}

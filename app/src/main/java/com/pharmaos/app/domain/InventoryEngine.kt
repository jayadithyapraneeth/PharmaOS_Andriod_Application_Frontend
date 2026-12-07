package com.pharmaos.app.domain

import com.pharmaos.app.core.util.Formatters
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.OrderLineItem
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.OrderStatusEvent
import com.pharmaos.app.data.model.StockBreakdown
import com.pharmaos.app.data.model.StockReservation
import com.pharmaos.app.data.model.UserAccount
import java.time.LocalDate

data class InventoryStateSnapshot(
    val batches: List<BatchRecord>,
    val reservations: List<StockReservation>,
    val orders: List<OrderRecord>
)

data class NearExpiryBatchAlert(
    val batch: BatchRecord,
    val daysRemaining: Long
)

object InventoryEngine {

    fun calculateStockBreakdown(
        skuId: String,
        batches: List<BatchRecord>,
        reservations: List<StockReservation>
    ): StockBreakdown {
        val physical = batches.asSequence()
            .filter { it.skuId == skuId }
            .sumOf { it.physicalQuantity }
        val reserved = reservations.asSequence()
            .filter { it.skuId == skuId && it.active }
            .sumOf { it.quantity }
        val available = (physical - reserved).coerceAtLeast(0)
        return StockBreakdown(
            skuId = skuId,
            physicalQuantity = physical,
            reservedQuantity = reserved,
            availableQuantity = available
        )
    }

    fun calculateAllStockBreakdowns(
        batches: List<BatchRecord>,
        reservations: List<StockReservation>
    ): Map<String, StockBreakdown> {
        val skuIds = (batches.map { it.skuId } + reservations.map { it.skuId }).toSet()
        return skuIds.associateWith { skuId ->
            calculateStockBreakdown(skuId, batches, reservations)
        }
    }

    fun groupCartBySeller(cartLines: List<CartLine>): Map<String, List<CartLine>> {
        return cartLines.groupBy { it.sellerGroupKey }
    }

    fun validateCartLines(
        cartLines: List<CartLine>,
        batches: List<BatchRecord>,
        reservations: List<StockReservation>
    ): List<String> {
        if (cartLines.isEmpty()) return listOf("Cart is empty.")
        val errors = mutableListOf<String>()
        cartLines.forEach { line ->
            if (line.quantity <= 0) {
                errors += "${line.productName}: quantity must be greater than zero."
            }
            if (line.quantity < line.minOrderQuantity) {
                errors += "${line.productName}: minimum order quantity is ${line.minOrderQuantity}."
            }
            val breakdown = calculateStockBreakdown(line.skuId, batches, reservations)
            if (line.quantity > breakdown.availableQuantity) {
                errors += "${line.productName}: requested ${line.quantity} exceeds available stock (${breakdown.availableQuantity})."
            }
        }
        return errors
    }

    fun submitOrders(
        snapshot: InventoryStateSnapshot,
        buyer: UserAccount,
        sellerLookup: Map<Int, UserAccount>,
        cartLines: List<CartLine>,
        deliveryAddress: String,
        requestedDeliveryDate: String?,
        todayIso: String = LocalDate.now().toString()
    ): Result<Pair<InventoryStateSnapshot, List<OrderRecord>>> {
        if (deliveryAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("Delivery address is required."))
        }
        val validationErrors = validateCartLines(cartLines, snapshot.batches, snapshot.reservations)
        if (validationErrors.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(validationErrors.joinToString("\n")))
        }

        val grouped = groupCartBySeller(cartLines)
        val nextOrderStartId = (snapshot.orders.maxOfOrNull { it.orderId } ?: 5000) + 1
        val parentCheckoutId = if (grouped.size > 1) {
            "CHK-${nextOrderStartId}"
        } else {
            null
        }

        val newOrders = mutableListOf<OrderRecord>()
        val newReservations = snapshot.reservations.toMutableList()

        grouped.entries.forEachIndexed { index, (_, lines) ->
            val orderId = nextOrderStartId + index
            val firstLine = lines.first()
            val sellerAccount = sellerLookup[firstLine.sellerId]
            val items = lines.map { line ->
                OrderLineItem(
                    skuId = line.skuId,
                    productName = line.productName,
                    genericName = line.genericName,
                    dosageForm = line.dosageForm,
                    strength = line.strength,
                    quantity = line.quantity,
                    unitPrice = line.unitPrice,
                    labelRequirement = if (buyer.role.name == "BRAND") {
                        "B2B Bulk Drum / HDPE Seal (${buyer.organizationName})"
                    } else null
                )
            }
            val total = items.sumOf { it.lineTotal }
            val order = OrderRecord(
                orderId = orderId,
                parentCheckoutId = parentCheckoutId,
                buyerId = buyer.userId,
                buyerName = buyer.organizationName,
                buyerRole = buyer.role,
                sellerId = firstLine.sellerId,
                sellerName = sellerAccount?.organizationName ?: firstLine.sellerName,
                sellerRole = firstLine.sellerRole,
                items = items,
                totalAmount = total,
                status = OrderStatus.PENDING,
                createdAt = todayIso,
                updatedAt = todayIso,
                deliveryAddress = deliveryAddress.trim(),
                requestedDeliveryDate = requestedDeliveryDate?.takeIf { it.isNotBlank() },
                estimatedDeliveryDate = null,
                logisticsCost = null,
                rejectionReason = null,
                deliveryDeducted = false,
                statusHistory = listOf(
                    OrderStatusEvent(
                        status = OrderStatus.PENDING,
                        timestamp = todayIso,
                        note = "Order submitted; stock reserved immediately (Demo rule)."
                    )
                )
            )
            newOrders += order
            items.forEachIndexed { itemIdx, item ->
                newReservations += StockReservation(
                    reservationId = "RES-$orderId-$itemIdx-${item.skuId}",
                    orderId = orderId,
                    skuId = item.skuId,
                    quantity = item.quantity,
                    active = true
                )
            }
        }

        val updatedSnapshot = snapshot.copy(
            reservations = newReservations,
            orders = newOrders + snapshot.orders
        )
        return Result.success(updatedSnapshot to newOrders)
    }

    fun confirmOrder(
        snapshot: InventoryStateSnapshot,
        orderId: Int,
        todayIso: String = LocalDate.now().toString()
    ): Result<InventoryStateSnapshot> {
        val target = snapshot.orders.find { it.orderId == orderId }
            ?: return Result.failure(IllegalArgumentException("Order #$orderId not found."))
        if (target.status != OrderStatus.PENDING) {
            return Result.failure(IllegalStateException("Only PENDING orders can be confirmed."))
        }
        val estDate = LocalDate.parse(todayIso).plusDays(4).toString()
        val updatedOrder = target.copy(
            status = OrderStatus.CONFIRMED,
            updatedAt = todayIso,
            estimatedDeliveryDate = target.estimatedDeliveryDate ?: estDate,
            statusHistory = target.statusHistory + OrderStatusEvent(
                status = OrderStatus.CONFIRMED,
                timestamp = todayIso,
                note = "Confirmed by seller; stock reservation retained."
            )
        )
        return Result.success(
            snapshot.copy(
                orders = snapshot.orders.map { if (it.orderId == orderId) updatedOrder else it }
            )
        )
    }

    fun dispatchOrder(
        snapshot: InventoryStateSnapshot,
        orderId: Int,
        todayIso: String = LocalDate.now().toString()
    ): Result<InventoryStateSnapshot> {
        val target = snapshot.orders.find { it.orderId == orderId }
            ?: return Result.failure(IllegalArgumentException("Order #$orderId not found."))
        if (target.status != OrderStatus.CONFIRMED) {
            return Result.failure(IllegalStateException("Only CONFIRMED orders can be dispatched."))
        }
        val updatedOrder = target.copy(
            status = OrderStatus.DISPATCHED,
            updatedAt = todayIso,
            statusHistory = target.statusHistory + OrderStatusEvent(
                status = OrderStatus.DISPATCHED,
                timestamp = todayIso,
                note = "Dispatched for transit; stock reservation retained until delivery."
            )
        )
        return Result.success(
            snapshot.copy(
                orders = snapshot.orders.map { if (it.orderId == orderId) updatedOrder else it }
            )
        )
    }

    /**
     * Decision 2: Deduct physical batch quantity on DELIVERED and release reservation.
     * Guaranteed idempotent via [OrderRecord.deliveryDeducted].
     */
    fun deliverOrder(
        snapshot: InventoryStateSnapshot,
        orderId: Int,
        todayIso: String = LocalDate.now().toString()
    ): Result<InventoryStateSnapshot> {
        val target = snapshot.orders.find { it.orderId == orderId }
            ?: return Result.failure(IllegalArgumentException("Order #$orderId not found."))

        if (target.status == OrderStatus.DELIVERED && target.deliveryDeducted) {
            return Result.success(snapshot)
        }
        if (target.status != OrderStatus.DISPATCHED && target.status != OrderStatus.CONFIRMED) {
            return Result.failure(IllegalStateException("Order must be CONFIRMED or DISPATCHED before delivery."))
        }

        val mutableBatches = snapshot.batches.toMutableList()
        if (!target.deliveryDeducted) {
            for (item in target.items) {
                var remainingToDeduct = item.quantity
                val matchingIndices = mutableBatches.indices
                    .filter { mutableBatches[it].skuId == item.skuId && mutableBatches[it].physicalQuantity > 0 }
                    .sortedBy { mutableBatches[it].expiryDate }

                val totalPhysicalAvailable = matchingIndices.sumOf { mutableBatches[it].physicalQuantity }
                if (totalPhysicalAvailable < remainingToDeduct) {
                    return Result.failure(
                        IllegalStateException(
                            "Insufficient physical batch stock for ${item.productName} on delivery: " +
                                "needed $remainingToDeduct, physical=$totalPhysicalAvailable."
                        )
                    )
                }

                for (idx in matchingIndices) {
                    if (remainingToDeduct <= 0) break
                    val batch = mutableBatches[idx]
                    val take = minOf(batch.physicalQuantity, remainingToDeduct)
                    mutableBatches[idx] = batch.copy(physicalQuantity = batch.physicalQuantity - take)
                    remainingToDeduct -= take
                }
            }
        }

        val updatedReservations = snapshot.reservations.map { res ->
            if (res.orderId == orderId && res.active) res.copy(active = false) else res
        }

        val updatedOrder = target.copy(
            status = OrderStatus.DELIVERED,
            updatedAt = todayIso,
            deliveryDeducted = true,
            statusHistory = target.statusHistory + OrderStatusEvent(
                status = OrderStatus.DELIVERED,
                timestamp = todayIso,
                note = "Delivered: physical batch stock deducted once and reservation released."
            )
        )

        return Result.success(
            snapshot.copy(
                batches = mutableBatches,
                reservations = updatedReservations,
                orders = snapshot.orders.map { if (it.orderId == orderId) updatedOrder else it }
            )
        )
    }

    fun cancelOrder(
        snapshot: InventoryStateSnapshot,
        orderId: Int,
        reason: String? = null,
        todayIso: String = LocalDate.now().toString()
    ): Result<InventoryStateSnapshot> {
        val target = snapshot.orders.find { it.orderId == orderId }
            ?: return Result.failure(IllegalArgumentException("Order #$orderId not found."))
        if (target.status == OrderStatus.DELIVERED ||
            target.status == OrderStatus.CANCELLED ||
            target.status == OrderStatus.REJECTED
        ) {
            return Result.failure(IllegalStateException("Cannot cancel an order in ${target.status.label} state."))
        }

        val updatedReservations = snapshot.reservations.map { res ->
            if (res.orderId == orderId && res.active) res.copy(active = false) else res
        }
        val noteSuffix = reason?.takeIf { it.isNotBlank() }?.let { " Reason: $it" } ?: ""
        val updatedOrder = target.copy(
            status = OrderStatus.CANCELLED,
            updatedAt = todayIso,
            rejectionReason = reason?.takeIf { it.isNotBlank() },
            statusHistory = target.statusHistory + OrderStatusEvent(
                status = OrderStatus.CANCELLED,
                timestamp = todayIso,
                note = "Cancelled before delivery; reservation released, physical stock unchanged.$noteSuffix"
            )
        )
        return Result.success(
            snapshot.copy(
                reservations = updatedReservations,
                orders = snapshot.orders.map { if (it.orderId == orderId) updatedOrder else it }
            )
        )
    }

    fun rejectOrder(
        snapshot: InventoryStateSnapshot,
        orderId: Int,
        reason: String,
        todayIso: String = LocalDate.now().toString()
    ): Result<InventoryStateSnapshot> {
        val target = snapshot.orders.find { it.orderId == orderId }
            ?: return Result.failure(IllegalArgumentException("Order #$orderId not found."))
        if (target.status != OrderStatus.PENDING && target.status != OrderStatus.CONFIRMED) {
            return Result.failure(IllegalStateException("Only PENDING or CONFIRMED orders can be rejected."))
        }

        val updatedReservations = snapshot.reservations.map { res ->
            if (res.orderId == orderId && res.active) res.copy(active = false) else res
        }
        val cleanReason = reason.trim().ifBlank { "Rejected by seller during order review" }
        val updatedOrder = target.copy(
            status = OrderStatus.REJECTED,
            updatedAt = todayIso,
            rejectionReason = cleanReason,
            statusHistory = target.statusHistory + OrderStatusEvent(
                status = OrderStatus.REJECTED,
                timestamp = todayIso,
                note = "Rejected by seller (Demo status); reservation released. Reason: $cleanReason"
            )
        )
        return Result.success(
            snapshot.copy(
                reservations = updatedReservations,
                orders = snapshot.orders.map { if (it.orderId == orderId) updatedOrder else it }
            )
        )
    }

    fun validateBatchInput(
        batchNumber: String,
        manufacturingDate: String,
        expiryDate: String,
        quantity: Int
    ): String? {
        if (batchNumber.isBlank()) return "Batch number is required."
        if (!Formatters.isValidIsoDate(manufacturingDate)) return "Manufacturing date must be YYYY-MM-DD."
        if (!Formatters.isValidIsoDate(expiryDate)) return "Expiry date must be YYYY-MM-DD."
        val mfg = LocalDate.parse(manufacturingDate)
        val exp = LocalDate.parse(expiryDate)
        if (!exp.isAfter(mfg)) return "Expiry date must be after manufacturing date."
        if (quantity <= 0) return "Recorded quantity must be greater than zero."
        return null
    }

    fun canRemoveBatch(
        batchId: String,
        batches: List<BatchRecord>,
        reservations: List<StockReservation>
    ): Result<BatchRecord> {
        val target = batches.find { it.batchId == batchId }
            ?: return Result.failure(IllegalArgumentException("Batch not found."))
        val remainingPhysical = batches
            .filter { it.skuId == target.skuId && it.batchId != batchId }
            .sumOf { it.physicalQuantity }
        val activeReserved = reservations
            .filter { it.skuId == target.skuId && it.active }
            .sumOf { it.quantity }
        if (remainingPhysical < activeReserved) {
            return Result.failure(
                IllegalStateException(
                    "Cannot remove batch ${target.batchNumber}: $activeReserved units are reserved by active orders, " +
                        "and removing this batch would leave only $remainingPhysical physical units."
                )
            )
        }
        return Result.success(target)
    }

    fun findNearExpiryBatches(
        batches: List<BatchRecord>,
        referenceDateIso: String = LocalDate.now().toString(),
        thresholdDays: Int = 30
    ): List<NearExpiryBatchAlert> {
        return batches.asSequence()
            .filter { it.physicalQuantity > 0 }
            .mapNotNull { batch ->
                val days = Formatters.daysBetween(referenceDateIso, batch.expiryDate)
                if (days != null && days <= thresholdDays) {
                    NearExpiryBatchAlert(batch = batch, daysRemaining = days)
                } else null
            }
            .sortedBy { it.daysRemaining }
            .toList()
    }
}

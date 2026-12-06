package com.pharmaos.app

import com.pharmaos.app.data.demo.DemoDataStore
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.ComplaintPriority
import com.pharmaos.app.data.model.ComplaintStatus
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.model.VerificationStatus
import com.pharmaos.app.domain.InventoryEngine
import com.pharmaos.app.domain.InventoryStateSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryEngineTest {

    @Test
    fun `100-unit batch with 30-unit order follows exact reservation and idempotent delivery deduction`() {
        val store = DemoDataStore()
        val initialDb = store.state.value
        val skuId = "MFG_101_TAB" // Seeded with 100 physical units, 0 reserved

        val before = initialDb.stockFor(skuId)
        assertEquals(100, before.physicalQuantity)
        assertEquals(0, before.reservedQuantity)
        assertEquals(100, before.availableQuantity)

        val brandBuyer = initialDb.accounts.first { it.userId == 201 }
        val manufacturer = initialDb.accounts.first { it.userId == 101 }
        val cart = listOf(
            CartLine(
                skuId = skuId,
                sellerId = manufacturer.userId,
                sellerName = manufacturer.organizationName,
                sellerRole = UserRole.MANUFACTURER,
                productName = "Paracetamol (650 mg)",
                genericName = "Paracetamol",
                dosageForm = "Tablet",
                strength = "650 mg",
                unitPrice = 18.50,
                minOrderQuantity = 10,
                quantity = 30
            )
        )

        val submitResult = InventoryEngine.submitOrders(
            snapshot = InventoryStateSnapshot(initialDb.batches, initialDb.reservations, initialDb.orders),
            buyer = brandBuyer,
            sellerLookup = initialDb.accounts.associateBy { it.userId },
            cartLines = cart,
            deliveryAddress = brandBuyer.address,
            requestedDeliveryDate = "2026-12-20",
            todayIso = "2026-12-01"
        )
        assertTrue(submitResult.isSuccess)
        val (afterSubmit, createdOrders) = submitResult.getOrThrow()
        val orderId = createdOrders.single().orderId

        // After submission: physical=100, reserved=30, available=70
        val onPending = InventoryEngine.calculateStockBreakdown(skuId, afterSubmit.batches, afterSubmit.reservations)
        assertEquals(100, onPending.physicalQuantity)
        assertEquals(30, onPending.reservedQuantity)
        assertEquals(70, onPending.availableQuantity)

        // Seller confirms -> reservation retained
        val afterConfirm = InventoryEngine.confirmOrder(afterSubmit, orderId, "2026-12-02").getOrThrow()
        val onConfirmed = InventoryEngine.calculateStockBreakdown(skuId, afterConfirm.batches, afterConfirm.reservations)
        assertEquals(100, onConfirmed.physicalQuantity)
        assertEquals(30, onConfirmed.reservedQuantity)
        assertEquals(70, onConfirmed.availableQuantity)

        // Seller dispatches -> reservation retained
        val afterDispatch = InventoryEngine.dispatchOrder(afterConfirm, orderId, "2026-12-03").getOrThrow()
        val onDispatched = InventoryEngine.calculateStockBreakdown(skuId, afterDispatch.batches, afterDispatch.reservations)
        assertEquals(100, onDispatched.physicalQuantity)
        assertEquals(30, onDispatched.reservedQuantity)
        assertEquals(70, onDispatched.availableQuantity)

        // Seller delivers -> physical=70, reserved=0, available=70
        val afterDeliver = InventoryEngine.deliverOrder(afterDispatch, orderId, "2026-12-04").getOrThrow()
        val onDelivered = InventoryEngine.calculateStockBreakdown(skuId, afterDeliver.batches, afterDeliver.reservations)
        assertEquals(70, onDelivered.physicalQuantity)
        assertEquals(0, onDelivered.reservedQuantity)
        assertEquals(70, onDelivered.availableQuantity)

        // Idempotent second deliver call -> no double deduction
        val afterSecondDeliver = InventoryEngine.deliverOrder(afterDeliver, orderId, "2026-12-04").getOrThrow()
        val onSecondDeliver = InventoryEngine.calculateStockBreakdown(skuId, afterSecondDeliver.batches, afterSecondDeliver.reservations)
        assertEquals(70, onSecondDeliver.physicalQuantity)
        assertEquals(0, onSecondDeliver.reservedQuantity)
        assertEquals(70, onSecondDeliver.availableQuantity)
    }

    @Test
    fun `cancellation and rejection release reservation without physical deduction`() {
        val store = DemoDataStore()
        val db = store.state.value
        val skuId = "MFG_101_TAB"
        val brandBuyer = db.accounts.first { it.userId == 201 }
        val manufacturer = db.accounts.first { it.userId == 101 }

        val cart = listOf(
            CartLine(
                skuId = skuId,
                sellerId = manufacturer.userId,
                sellerName = manufacturer.organizationName,
                sellerRole = UserRole.MANUFACTURER,
                productName = "Paracetamol (650 mg)",
                genericName = "Paracetamol",
                dosageForm = "Tablet",
                strength = "650 mg",
                unitPrice = 18.50,
                minOrderQuantity = 10,
                quantity = 30
            )
        )

        val (pendingSnap, created) = InventoryEngine.submitOrders(
            snapshot = InventoryStateSnapshot(db.batches, db.reservations, db.orders),
            buyer = brandBuyer,
            sellerLookup = db.accounts.associateBy { it.userId },
            cartLines = cart,
            deliveryAddress = brandBuyer.address,
            requestedDeliveryDate = null,
            todayIso = "2026-12-01"
        ).getOrThrow()

        val cancelledSnap = InventoryEngine.cancelOrder(pendingSnap, created.single().orderId, "Changed plan", "2026-12-02").getOrThrow()
        val stockAfterCancel = InventoryEngine.calculateStockBreakdown(skuId, cancelledSnap.batches, cancelledSnap.reservations)
        assertEquals(100, stockAfterCancel.physicalQuantity)
        assertEquals(0, stockAfterCancel.reservedQuantity)
        assertEquals(100, stockAfterCancel.availableQuantity)

        val (pendingSnap2, created2) = InventoryEngine.submitOrders(
            snapshot = cancelledSnap,
            buyer = brandBuyer,
            sellerLookup = db.accounts.associateBy { it.userId },
            cartLines = cart,
            deliveryAddress = brandBuyer.address,
            requestedDeliveryDate = null,
            todayIso = "2026-12-02"
        ).getOrThrow()

        val rejectedSnap = InventoryEngine.rejectOrder(pendingSnap2, created2.single().orderId, "Quality hold", "2026-12-02").getOrThrow()
        val stockAfterReject = InventoryEngine.calculateStockBreakdown(skuId, rejectedSnap.batches, rejectedSnap.reservations)
        assertEquals(100, stockAfterReject.physicalQuantity)
        assertEquals(0, stockAfterReject.reservedQuantity)
        assertEquals(100, stockAfterReject.availableQuantity)
    }

    @Test
    fun `multi-seller cart checkout splits into separate seller-specific orders and shares state across roles`() {
        val store = DemoDataStore()
        val stockist = store.state.value.accounts.first { it.userId == 301 }

        // Add items from Brand 201 (BR_101) and Brand 202 (BR_102)
        assertTrue(
            store.addToCart(
                UserRole.STOCKIST,
                CartLine("BR_101", 201, "MedCore Formulations Ltd.", UserRole.BRAND, "CorePara 650", "Paracetamol", "Tablet", "650 mg", 28.50, 10, 15)
            ).isSuccess
        )
        assertTrue(
            store.addToCart(
                UserRole.STOCKIST,
                CartLine("BR_102", 202, "Zenith BioCare Pharma", UserRole.BRAND, "ZeniMol 650", "Paracetamol", "Tablet", "650 mg", 26.80, 20, 20)
            ).isSuccess
        )

        val createdOrders = store.checkoutCart(stockist, stockist.address, null).getOrThrow()
        assertEquals(2, createdOrders.size)
        assertNotNull(createdOrders[0].parentCheckoutId)
        assertEquals(createdOrders[0].parentCheckoutId, createdOrders[1].parentCheckoutId)
        assertTrue(store.state.value.stockistCart.isEmpty())

        // Brand 201 sees its incoming order and confirms it; Stockist sees CONFIRMED
        val brand201Order = store.state.value.orders.first { it.sellerId == 201 && it.parentCheckoutId == createdOrders[0].parentCheckoutId }
        assertTrue(store.confirmOrder(brand201Order.orderId).isSuccess)
        val refreshedOrder = store.state.value.orders.first { it.orderId == brand201Order.orderId }
        assertEquals(OrderStatus.CONFIRMED, refreshedOrder.status)
    }

    @Test
    fun `batch removal is blocked if active reservations depend on it and admin updates reflect on shared store`() {
        val store = DemoDataStore()
        // Batch B_M101_4 covers MFG_101_AMOX_CAP (220 physical, 50 reserved by order 5001)
        val removeResult = store.removeBatch("B_M101_4")
        assertFalse(removeResult.isSuccess)

        store.updateDocumentVerification("DOC-901", VerificationStatus.APPROVED, "Verified in unit test")
        assertEquals(VerificationStatus.APPROVED, store.state.value.documents.first { it.id == "DOC-901" }.status)
        assertEquals(VerificationStatus.APPROVED, store.state.value.accounts.first { it.userId == 103 }.verificationStatus)

        store.updateComplaintPriority("CMP-301", ComplaintPriority.CRITICAL)
        store.updateComplaintStatus("CMP-301", ComplaintStatus.RESOLVED, "Replaced damaged outer cartons")
        val resolved = store.state.value.complaints.first { it.id == "CMP-301" }
        assertEquals(ComplaintPriority.CRITICAL, resolved.priority)
        assertEquals(ComplaintStatus.RESOLVED, resolved.status)
    }
}

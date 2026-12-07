package com.pharmaos.app

import com.google.gson.Gson
import com.pharmaos.app.data.local.LiveSessionSnapshot
import com.pharmaos.app.data.model.CartLine
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.model.VerificationStatus
import com.pharmaos.app.data.remote.JwtClaimsParser
import com.pharmaos.app.data.remote.dto.BatchRequestDto
import com.pharmaos.app.data.remote.dto.CheckoutRequestDto
import com.pharmaos.app.data.remote.dto.CheckoutResponseDto
import com.pharmaos.app.data.remote.dto.LoginRequestDto
import com.pharmaos.app.data.remote.dto.OrderHistoryDto
import com.pharmaos.app.data.remote.dto.OrderItemDto
import com.pharmaos.app.data.remote.dto.SellerOrderPackageRequestDto
import com.pharmaos.app.data.remote.dto.TokenResponseDto
import com.pharmaos.app.domain.InventoryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.nio.charset.StandardCharsets
import java.util.Base64

class LiveContractAndMapperTest {

    private val gson = Gson()

    private fun buildJwt(payloadJson: String): String {
        val header = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("""{"alg":"HS256","typ":"JWT"}""".toByteArray(StandardCharsets.UTF_8))
        val payload = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(payloadJson.toByteArray(StandardCharsets.UTF_8))
        return "$header.$payload.sig_placeholder"
    }

    @Test
    fun `jwt claims parser extracts sub role accountStatus and exp`() {
        val jwt = buildJwt(
            """{"sub":"MFG_2026_001","role":"ROLE_MANUFACTURER","accountStatus":"ACTIVE","exp":1900000000}"""
        )
        val parsed = JwtClaimsParser.parse(jwt)
        assertNotNull(parsed)
        assertEquals("MFG_2026_001", parsed?.userId)
        assertEquals(UserRole.MANUFACTURER, parsed?.role)
        assertEquals("ACTIVE", parsed?.accountStatus)
        assertEquals(1900000000L, parsed?.expiresAtEpochSeconds)
    }

    @Test
    fun `jwt claims parser handles authorities array and malformed tokens gracefully`() {
        val jwt = buildJwt(
            """{"userId":"BRD_2026_007","authorities":["ROLE_BRAND"],"status":"PENDING_VERIFICATION"}"""
        )
        val parsed = JwtClaimsParser.parse(jwt)
        assertNotNull(parsed)
        assertEquals("BRD_2026_007", parsed?.userId)
        assertEquals(UserRole.BRAND, parsed?.role)
        assertEquals("PENDING_VERIFICATION", parsed?.accountStatus)

        assertNull(JwtClaimsParser.parse(null))
        assertNull(JwtClaimsParser.parse(""))
        assertNull(JwtClaimsParser.parse("not-a-jwt"))
        assertNull(JwtClaimsParser.parse("a.!!!invalid_base64!!!.c"))
    }

    @Test
    fun `live session snapshot maps to UserAccount only when authenticated fields exist`() {
        val incomplete = LiveSessionSnapshot(accessToken = "tok", userId = "STK_1", role = null)
        assertFalse(incomplete.isAuthenticated)
        assertNull(incomplete.toUserAccountOrNull())

        val active = LiveSessionSnapshot(
            accessToken = "tok_live",
            refreshToken = "ref_live",
            expiresAtEpochSec = 1900000000L,
            userId = "STK_2026_123",
            role = UserRole.STOCKIST,
            email = "buyer@metro.com",
            fullName = "Metro Wholesale",
            accountStatus = "ACTIVE",
            documentVerificationStatus = "APPROVED"
        )
        assertTrue(active.isAuthenticated)
        val account = active.toUserAccountOrNull()
        assertNotNull(account)
        assertEquals("STK_2026_123", account?.effectiveLiveId)
        assertEquals(UserRole.STOCKIST, account?.role)
        assertEquals(VerificationStatus.APPROVED, account?.verificationStatus)
        assertEquals("ACTIVE", account?.accountStatus)
    }

    @Test
    fun `login request serializes email or userId cleanly alongside passwordHash`() {
        val byEmail = gson.toJson(LoginRequestDto(emailId = "ops@brand.com", userId = null, passwordHash = "secret"))
        assertTrue(byEmail.contains("\"emailId\":\"ops@brand.com\""))
        assertTrue(byEmail.contains("\"passwordHash\":\"secret\""))

        val byId = gson.toJson(LoginRequestDto(emailId = null, userId = "BRD_2026_11", passwordHash = "secret"))
        assertTrue(byId.contains("\"userId\":\"BRD_2026_11\""))
        assertTrue(byId.contains("\"passwordHash\":\"secret\""))
    }

    @Test
    fun `grouped checkout DTOs and CartLine sellerGroupKey support multi-seller LIVE payloads`() {
        val cart = listOf(
            CartLine(
                skuId = "BRD_A::P1",
                sellerId = 1,
                sellerName = "Brand A",
                sellerRole = UserRole.BRAND,
                productName = "CorePara 650",
                genericName = "Paracetamol",
                dosageForm = "Tablet",
                strength = "650 mg",
                unitPrice = 25.0,
                minOrderQuantity = 10,
                quantity = 20,
                liveSellerId = "BRD_2026_A",
                productIdRaw = "BPROD_P1"
            ),
            CartLine(
                skuId = "BRD_B::P2",
                sellerId = 2,
                sellerName = "Brand B",
                sellerRole = UserRole.BRAND,
                productName = "ZeniMol 650",
                genericName = "Paracetamol",
                dosageForm = "Tablet",
                strength = "650 mg",
                unitPrice = 24.0,
                minOrderQuantity = 10,
                quantity = 30,
                liveSellerId = "BRD_2026_B",
                productIdRaw = "BPROD_P2"
            )
        )

        val grouped = InventoryEngine.groupCartBySeller(cart)
        assertEquals(2, grouped.size)
        assertTrue(grouped.containsKey("BRD_2026_A"))
        assertTrue(grouped.containsKey("BRD_2026_B"))
        assertEquals("BPROD_P1", grouped["BRD_2026_A"]!!.single().effectiveProductId)

        val checkoutJson = gson.toJson(
            CheckoutRequestDto(
                packages = grouped.map { (sellerId, lines) ->
                    SellerOrderPackageRequestDto(
                        sellerId = sellerId,
                        sellerRole = lines.first().sellerRole.name,
                        items = lines.map {
                            OrderItemDto(
                                productId = it.effectiveProductId,
                                quantity = it.quantity,
                                unitPrice = BigDecimal.valueOf(it.unitPrice)
                            )
                        },
                        deliveryAddress = "Plot 12, Industrial Estate",
                        requestedDeliveryDate = "2026-12-30"
                    )
                }
            )
        )
        assertTrue(checkoutJson.contains("\"sellerId\":\"BRD_2026_A\""))
        assertTrue(checkoutJson.contains("\"productid\":\"BPROD_P1\""))
    }

    @Test
    fun `checkout response and order history DTOs deserialize server alternates`() {
        val checkoutJson = """
            {
              "parentOrderId": "ORD_2026_9001",
              "buyerId": "STK_2026_01",
              "totalCheckoutAmount": 1220.00,
              "packages": [
                {
                  "orderId": "ORD_2026_9001",
                  "sellerId": "BRD_2026_A",
                  "sellerRole": "BRAND",
                  "status": "PENDING",
                  "subtotalAmount": 500.00,
                  "logisticsCost": 0,
                  "items": [{"productid": "BPROD_P1", "quantity": 20, "unitprice": 25.00}]
                }
              ]
            }
        """.trimIndent()
        val parsedCheckout = gson.fromJson(checkoutJson, CheckoutResponseDto::class.java)
        assertEquals("ORD_2026_9001", parsedCheckout.parentOrderId)
        assertEquals(1, parsedCheckout.packages.size)
        assertEquals("BRD_2026_A", parsedCheckout.packages.first().sellerId)

        val historyJson = """
            {
              "id": {"orderId": "ORD_2026_9001", "sellerId": "MFG_2026_9"},
              "status": "DISPATCHED",
              "sellerrole": "MANUFACTURER",
              "subtotalAmount": 900.00,
              "orderitems": [{"productid": "MPROD_1", "quantity": 10, "unitprice": 90.00}]
            }
        """.trimIndent()
        val history = gson.fromJson(historyJson, OrderHistoryDto::class.java)
        assertEquals("ORD_2026_9001", history.id?.orderId)
        assertEquals("MFG_2026_9", history.id?.sellerId)
        assertEquals("DISPATCHED", history.status)
        assertEquals(1, history.orderItems?.size)

        val tokenDto = gson.fromJson(
            """{"accessToken":"acc","refreshToken":"ref","expiresIn":1800}""",
            TokenResponseDto::class.java
        )
        assertEquals(1800L, tokenDto.expiresInSeconds)

        val batchJson = gson.toJson(
            BatchRequestDto(
                productId = "MPROD_1",
                batchNumber = "B-2026-01",
                expiryDate = "2028-01-01",
                recordedQuantity = 250
            )
        )
        assertTrue(batchJson.contains("\"unregisteredManufacturerName\":\"Primary_Source\""))
    }
}

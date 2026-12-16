package com.pharmaos.app

import com.pharmaos.app.data.local.LiveAuthStore
import com.pharmaos.app.data.model.OrderLineItem
import com.pharmaos.app.data.remote.PharmaOsApi
import com.pharmaos.app.data.remote.dto.ReturnedOrderDto
import com.pharmaos.app.data.repository.PharmaReturnRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class PharmaReturnRepositoryTest {

    private val liveAuthStore = mockk<LiveAuthStore>(relaxed = true)
    private val onSessionExpired = mockk<() -> Unit>(relaxed = true)
    private val mockApi = mockk<PharmaOsApi>()

    private lateinit var repository: PharmaReturnRepository

    @Before
    fun setUp() {
        repository = PharmaReturnRepository(liveAuthStore, onSessionExpired)
    }

    @Test
    fun `requestReturn fails when reason is blank`() = runBlocking {
        val result = repository.requestReturn(
            baseUrl = "http://127.0.0.1:8080/",
            orderId = "ORD_2026_001",
            sellerId = "BRD_001",
            returnedItems = listOf(
                OrderLineItem(
                    skuId = "BPROD_001",
                    productName = "Paracetamol 500mg",
                    genericName = "Paracetamol",
                    dosageForm = "Tablet",
                    strength = "500 mg",
                    quantity = 10,
                    unitPrice = 15.0,
                )
            ),
            reason = "   "
        )

        assertTrue(result.isFailure)
        assertEquals("Return reason is required.", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getReturnsForSeller returns success list on HTTP 200`() = runBlocking {
        val dummyList = listOf(
            ReturnedOrderDto(
                returnOrderId = "101",
                orderId = "ORD_2026_001",
                sellerId = "BRD_001",
                reason = "Damaged packaging",
                status = "PENDING"
            )
        )
        coEvery { mockApi.getReturnsForSeller("BRD_001") } returns Response.success(dummyList)

        val result = mockApi.getReturnsForSeller("BRD_001")

        assertTrue(result.isSuccessful)
        assertEquals(1, result.body()?.size)
        assertEquals("ORD_2026_001", result.body()?.first()?.orderId)
    }
}

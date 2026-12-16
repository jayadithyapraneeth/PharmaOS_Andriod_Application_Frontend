package com.pharmaos.app.data.repository

import com.pharmaos.app.data.remote.PharmaOsApi
import com.pharmaos.app.data.remote.RetrofitClient
import com.pharmaos.app.data.remote.dto.OrderItemDto
import com.pharmaos.app.data.remote.dto.ReturnOrderRequestDto
import com.pharmaos.app.data.remote.dto.ReturnedOrderDto
import com.pharmaos.app.data.local.LiveAuthStore
import com.pharmaos.app.data.model.OrderLineItem
import java.math.BigDecimal

class PharmaReturnRepository(
    private val liveAuthStore: LiveAuthStore,
    private val onSessionExpired: () -> Unit
) : ReturnRepository {

    private fun api(baseUrl: String): PharmaOsApi =
        RetrofitClient.create(baseUrl, liveAuthStore, onSessionExpired)

    override suspend fun requestReturn(
        baseUrl: String,
        orderId: String,
        sellerId: String,
        returnedItems: List<OrderLineItem>,
        reason: String
    ): Result<ReturnedOrderDto> {
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("Return reason is required."))
        }
        return try {
            val req = ReturnOrderRequestDto(
                orderId = orderId,
                sellerId = sellerId,
                returnedItems = returnedItems.map {
                    OrderItemDto(
                        productId = it.skuId,
                        quantity = it.quantity,
                        unitPrice = BigDecimal.valueOf(it.unitPrice)
                    )
                },
                reason = reason.trim()
            )
            val resp = api(baseUrl).requestReturn(req)
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getReturnsForBuyer(baseUrl: String, buyerId: String): Result<List<ReturnedOrderDto>> {
        return try {
            val resp = api(baseUrl).getReturnsForBuyer(buyerId)
            if (resp.isSuccessful) {
                Result.success(resp.body().orEmpty())
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun getReturnsForSeller(baseUrl: String, sellerId: String): Result<List<ReturnedOrderDto>> {
        return try {
            val resp = api(baseUrl).getReturnsForSeller(sellerId)
            if (resp.isSuccessful) {
                Result.success(resp.body().orEmpty())
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }

    override suspend fun updateReturnStatus(baseUrl: String, returnId: Long, status: String, comments: String?): Result<ReturnedOrderDto> {
        return try {
            val resp = api(baseUrl).updateReturnStatus(returnId, status, comments)
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException(RemoteErrorFormatter.extractHttpError(resp)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(RemoteErrorFormatter.formatThrowable(baseUrl, e)))
        }
    }
}
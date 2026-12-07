package com.pharmaos.app.data

import android.content.Context
import com.pharmaos.app.data.demo.DemoDataStore
import com.pharmaos.app.data.local.AppPreferences
import com.pharmaos.app.data.local.LiveAuthStore
import com.pharmaos.app.data.repository.AdminRepository
import com.pharmaos.app.data.repository.AuthRepository
import com.pharmaos.app.data.repository.CatalogRepository
import com.pharmaos.app.data.repository.InventoryRepository
import com.pharmaos.app.data.repository.OrderRepository
import com.pharmaos.app.data.repository.PharmaAdminRepository
import com.pharmaos.app.data.repository.PharmaAuthRepository
import com.pharmaos.app.data.repository.PharmaCatalogRepository
import com.pharmaos.app.data.repository.PharmaInventoryRepository
import com.pharmaos.app.data.repository.PharmaOrderRepository
import com.pharmaos.app.data.repository.PharmaReturnRepository
import com.pharmaos.app.data.repository.ReturnRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val preferences = AppPreferences(appContext)
    val liveAuthStore = LiveAuthStore(appContext)
    val demoDataStore = DemoDataStore()

    @Volatile
    var onLiveSessionExpired: (() -> Unit)? = null

    private val sessionExpiredCallback: () -> Unit = {
        onLiveSessionExpired?.invoke()
    }

    val authRepository: AuthRepository = PharmaAuthRepository(liveAuthStore, sessionExpiredCallback)
    val catalogRepository: CatalogRepository = PharmaCatalogRepository(demoDataStore, liveAuthStore, sessionExpiredCallback)
    val inventoryRepository: InventoryRepository = PharmaInventoryRepository(liveAuthStore, sessionExpiredCallback)
    val orderRepository: OrderRepository = PharmaOrderRepository(demoDataStore, liveAuthStore, sessionExpiredCallback)
    val returnRepository: ReturnRepository = PharmaReturnRepository(liveAuthStore, sessionExpiredCallback)
    val adminRepository: AdminRepository = PharmaAdminRepository(liveAuthStore, sessionExpiredCallback)
}

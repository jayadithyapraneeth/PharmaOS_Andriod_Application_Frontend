package com.pharmaos.app.data

import android.content.Context
import com.pharmaos.app.data.demo.DemoDataStore
import com.pharmaos.app.data.local.AppPreferences
import com.pharmaos.app.data.repository.CatalogRepository
import com.pharmaos.app.data.repository.OrderRepository
import com.pharmaos.app.data.repository.PharmaCatalogRepository
import com.pharmaos.app.data.repository.PharmaOrderRepository

class AppContainer(context: Context) {
    val preferences = AppPreferences(context.applicationContext)
    val demoDataStore = DemoDataStore()
    val catalogRepository: CatalogRepository = PharmaCatalogRepository(demoDataStore)
    val orderRepository: OrderRepository = PharmaOrderRepository(demoDataStore)
}

package com.pharmaos.app.navigation

import android.net.Uri
import com.pharmaos.app.data.model.UserRole

sealed class Route(val path: String) {
    data object Welcome : Route("welcome")
    data object Login : Route("login")
    data object RegisterRoleSelect : Route("register_role_select")
    data class RegisterForm(val role: UserRole) : Route("register_form/${role.name}") {
        companion object {
            const val PATTERN = "register_form/{role}"
        }
    }
    data object DemoSelector : Route("demo_selector")
    data object Settings : Route("settings")

    // Role roots
    data object ManufacturerRoot : Route("manufacturer_root")
    data class ManufacturerProductDetail(val productId: String) : Route("mfg_product/$productId") {
        companion object {
            const val PATTERN = "mfg_product/{productId}"
        }
    }
    data object ManufacturerAddProduct : Route("mfg_add_product")
    data class ManufacturerOrderDetail(val orderKey: String) : Route("mfg_order/${Uri.encode(orderKey)}") {
        companion object {
            const val PATTERN = "mfg_order/{orderKey}"
        }
    }

    data object BrandRoot : Route("brand_root")
    data class BrandProductDetail(val skuId: String) : Route("brand_product/$skuId") {
        companion object {
            const val PATTERN = "brand_product/{skuId}"
        }
    }
    data object BrandAddProduct : Route("brand_add_product")
    data class BrandSupplierCompare(val genericName: String) : Route("brand_supplier_compare/$genericName") {
        companion object {
            const val PATTERN = "brand_supplier_compare/{genericName}"
        }
    }
    data object BrandCart : Route("brand_cart")
    data class BrandOrderDetail(val orderKey: String) : Route("brand_order/${Uri.encode(orderKey)}") {
        companion object {
            const val PATTERN = "brand_order/{orderKey}"
        }
    }
    data object BrandProfile : Route("brand_profile")

    data object StockistRoot : Route("stockist_root")
    data class StockistBrandCompare(
        val salt: String,
        val strength: Int,
        val form: String
    ) : Route("stockist_compare/$salt/$strength/$form") {
        companion object {
            const val PATTERN = "stockist_compare/{salt}/{strength}/{form}"
        }
    }
    data object StockistCart : Route("stockist_cart")
    data class StockistOrderDetail(val orderKey: String) : Route("stockist_order/${Uri.encode(orderKey)}") {
        companion object {
            const val PATTERN = "stockist_order/{orderKey}"
        }
    }

    data object AdminRoot : Route("admin_root")
    data class AdminDocumentDetail(val docId: String) : Route("admin_doc/$docId") {
        companion object {
            const val PATTERN = "admin_doc/{docId}"
        }
    }
    data class AdminComplaintDetail(val complaintId: String) : Route("admin_complaint/$complaintId") {
        companion object {
            const val PATTERN = "admin_complaint/{complaintId}"
        }
    }
}

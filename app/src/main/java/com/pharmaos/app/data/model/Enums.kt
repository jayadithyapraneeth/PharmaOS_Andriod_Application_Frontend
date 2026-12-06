package com.pharmaos.app.data.model

enum class AppEnvironment {
    DEMO,
    LIVE
}

enum class UserRole(val displayName: String) {
    MANUFACTURER("Manufacturer"),
    BRAND("Brand"),
    STOCKIST("Stockist / Distributor"),
    ADMINISTRATOR("Administrator")
}

/**
 * Intended PharmaOS order lifecycle.
 * Note: PostgreSQL orderstatus enum currently supports PENDING, CONFIRMED, DISPATCHED, DELIVERED, CANCELLED.
 * REJECTED is simulated locally in DEMO mode and flagged in BACKEND_GAP_REGISTER.md.
 */
enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    DISPATCHED("Dispatched"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
    REJECTED("Rejected")
}

enum class VerificationStatus(val label: String) {
    PENDING("Pending Review"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class ComplaintPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical")
}

enum class ComplaintStatus(val label: String) {
    OPEN("Open"),
    UNDER_REVIEW("Under Review"),
    ESCALATED("Escalated"),
    RESOLVED("Resolved"),
    REJECTED("Rejected")
}

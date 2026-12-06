package com.pharmaos.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.ComplaintPriority
import com.pharmaos.app.data.model.ComplaintStatus
import com.pharmaos.app.data.model.VerificationStatus
import kotlinx.coroutines.flow.StateFlow

class AdminViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    fun approveDocument(env: AppEnvironment, docId: String, comment: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Admin document verification API is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        container.demoDataStore.updateDocumentVerification(docId, VerificationStatus.APPROVED, comment)
        return Result.success(Unit)
    }

    fun rejectDocument(env: AppEnvironment, docId: String, reason: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Admin document verification API is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("A rejection reason is required."))
        }
        container.demoDataStore.updateDocumentVerification(docId, VerificationStatus.REJECTED, reason)
        return Result.success(Unit)
    }

    fun changeComplaintPriority(env: AppEnvironment, complaintId: String, priority: ComplaintPriority): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Complaint management API is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        container.demoDataStore.updateComplaintPriority(complaintId, priority)
        return Result.success(Unit)
    }

    fun addComplaintNote(env: AppEnvironment, complaintId: String, note: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Complaint management API is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        if (note.isBlank()) return Result.failure(IllegalArgumentException("Internal note cannot be blank."))
        container.demoDataStore.addComplaintInternalNote(complaintId, note)
        return Result.success(Unit)
    }

    fun transitionComplaintStatus(
        env: AppEnvironment,
        complaintId: String,
        newStatus: ComplaintStatus,
        reason: String? = null
    ): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Complaint management API is NOT IMPLEMENTED IN CURRENT BACKEND."))
        }
        if ((newStatus == ComplaintStatus.RESOLVED || newStatus == ComplaintStatus.REJECTED) && reason.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Provide a resolution or rejection reason."))
        }
        container.demoDataStore.updateComplaintStatus(complaintId, newStatus, reason)
        return Result.success(Unit)
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(container) as T
        }
    }
}

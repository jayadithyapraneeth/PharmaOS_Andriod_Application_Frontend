package com.pharmaos.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.ComplaintPriority
import com.pharmaos.app.data.model.ComplaintStatus
import com.pharmaos.app.data.model.DocumentSubmission
import com.pharmaos.app.data.model.VerificationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminLiveUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pendingApprovals: List<DocumentSubmission> = emptyList(),
    val isSubmittingAction: Boolean = false
)

class AdminViewModel(
    private val container: AppContainer
) : ViewModel() {

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    private val _liveState = MutableStateFlow(AdminLiveUiState())
    val liveState: StateFlow<AdminLiveUiState> = _liveState.asStateFlow()

    fun clearLiveSessionData() {
        _liveState.value = AdminLiveUiState()
    }

    fun loadPendingApprovalsLive(baseUrl: String) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isLoading = true, errorMessage = null)
            container.adminRepository.getPendingApprovals(baseUrl).fold(
                onSuccess = { list ->
                    _liveState.value = _liveState.value.copy(
                        isLoading = false,
                        pendingApprovals = list
                    )
                },
                onFailure = { err ->
                    _liveState.value = _liveState.value.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Failed to load pending approvals."
                    )
                }
            )
        }
    }

    fun approveUserLive(
        baseUrl: String,
        userId: String,
        comments: String?,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.adminRepository.approveUser(baseUrl, userId, comments)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadPendingApprovalsLive(baseUrl)
            }
            onResult(res.map { })
        }
    }

    fun rejectUserLive(
        baseUrl: String,
        userId: String,
        comments: String?,
        onResult: (Result<Unit>) -> Unit
    ) {
        if (comments.isNullOrBlank()) {
            onResult(Result.failure(IllegalArgumentException("A rejection reason is required.")))
            return
        }
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.adminRepository.rejectUser(baseUrl, userId, comments)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadPendingApprovalsLive(baseUrl)
            }
            onResult(res.map { })
        }
    }

    fun updateDocumentStatusLive(
        baseUrl: String,
        userId: String,
        status: VerificationStatus,
        comments: String?,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _liveState.value = _liveState.value.copy(isSubmittingAction = true)
            val res = container.adminRepository.updateDocumentStatus(baseUrl, userId, status, comments)
            _liveState.value = _liveState.value.copy(isSubmittingAction = false)
            if (res.isSuccess) {
                loadPendingApprovalsLive(baseUrl)
            }
            onResult(res.map { })
        }
    }

    // --- Preserved DEMO operations ---
    fun approveDocument(env: AppEnvironment, docId: String, comment: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async approveUserLive in LIVE mode."))
        }
        container.demoDataStore.updateDocumentVerification(docId, VerificationStatus.APPROVED, comment)
        return Result.success(Unit)
    }

    fun rejectDocument(env: AppEnvironment, docId: String, reason: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Use async rejectUserLive in LIVE mode."))
        }
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("A rejection reason is required."))
        }
        container.demoDataStore.updateDocumentVerification(docId, VerificationStatus.REJECTED, reason)
        return Result.success(Unit)
    }

    fun changeComplaintPriority(env: AppEnvironment, complaintId: String, priority: ComplaintPriority): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Complaint management is not available in LIVE mode yet (no backend endpoint)."))
        }
        container.demoDataStore.updateComplaintPriority(complaintId, priority)
        return Result.success(Unit)
    }

    fun addComplaintNote(env: AppEnvironment, complaintId: String, note: String): Result<Unit> {
        if (env == AppEnvironment.LIVE) {
            return Result.failure(UnsupportedOperationException("Complaint management is not available in LIVE mode yet (no backend endpoint)."))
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
            return Result.failure(UnsupportedOperationException("Complaint management is not available in LIVE mode yet (no backend endpoint)."))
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

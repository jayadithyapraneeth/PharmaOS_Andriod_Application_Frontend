package com.pharmaos.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.local.AppPreferences
import com.pharmaos.app.data.local.LiveSessionSnapshot
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.remote.ConnectionDiagnosticsResult
import com.pharmaos.app.data.remote.RetrofitClient
import com.pharmaos.app.data.remote.dto.LiveUserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiFeedback(
    val message: String,
    val isError: Boolean = false
)

data class LiveRegistrationReceipt(
    val userId: String,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val accountStatus: String,
    val documentVerificationStatus: String
)

class SessionViewModel(
    private val container: AppContainer
) : ViewModel() {

    val environment: StateFlow<AppEnvironment> = container.preferences.environmentFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppEnvironment.DEMO)

    val baseUrl: StateFlow<String> = container.preferences.baseUrlFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences.DEFAULT_BASE_URL)

    val nearExpiryThresholdDays: StateFlow<Int> = container.preferences.nearExpiryThresholdDaysFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences.DEFAULT_EXPIRY_THRESHOLD_DAYS)

    val demoState: StateFlow<DemoDatabaseState> = container.demoDataStore.state

    val liveAuthSnapshot: StateFlow<LiveSessionSnapshot> = container.liveAuthStore.snapshotFlow

    private val _demoActiveUserId = MutableStateFlow<Int?>(null)

    val currentUser: StateFlow<UserAccount?> = combine(
        environment,
        _demoActiveUserId,
        container.demoDataStore.state,
        container.liveAuthStore.snapshotFlow
    ) { env, demoUserId, db, liveSnap ->
        when (env) {
            AppEnvironment.DEMO -> if (demoUserId == null) null else db.accounts.find { it.userId == demoUserId }
            AppEnvironment.LIVE -> liveSnap.toUserAccountOrNull()
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _feedback = MutableStateFlow<UiFeedback?>(null)
    val feedback: StateFlow<UiFeedback?> = _feedback.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    private val _liveRegistrationReceipt = MutableStateFlow<LiveRegistrationReceipt?>(null)
    val liveRegistrationReceipt: StateFlow<LiveRegistrationReceipt?> = _liveRegistrationReceipt.asStateFlow()

    private val _isTestingConnection = MutableStateFlow(false)
    val isTestingConnection: StateFlow<Boolean> = _isTestingConnection.asStateFlow()

    private val _connectionDiagnostics = MutableStateFlow<ConnectionDiagnosticsResult?>(null)
    val connectionDiagnostics: StateFlow<ConnectionDiagnosticsResult?> = _connectionDiagnostics.asStateFlow()

    private var sessionResetListeners = mutableListOf<() -> Unit>()

    init {
        container.onLiveSessionExpired = {
            viewModelScope.launch {
                notifySessionResetListeners()
                showMessage("Your LIVE session expired or token refresh was rejected. Please sign in again.", isError = true)
            }
        }
    }

    fun registerSessionResetListener(listener: () -> Unit) {
        if (!sessionResetListeners.contains(listener)) {
            sessionResetListeners.add(listener)
        }
    }

    private fun notifySessionResetListeners() {
        sessionResetListeners.forEach { it.invoke() }
    }

    fun showMessage(message: String, isError: Boolean = false) {
        _feedback.value = UiFeedback(message, isError)
    }

    fun clearMessage() {
        _feedback.value = null
    }

    fun clearRegistrationReceipt() {
        _liveRegistrationReceipt.value = null
    }

    fun loginWithCredentials(
        identifier: String,
        password: String,
        onResult: (UserAccount?) -> Unit
    ) {
        if (identifier.isBlank() || password.isBlank()) {
            showMessage("Enter both registered email/user ID and password.", isError = true)
            onResult(null)
            return
        }
        if (environment.value == AppEnvironment.DEMO) {
            val match = demoState.value.accounts.find {
                it.email.equals(identifier.trim(), ignoreCase = true) ||
                    it.username.equals(identifier.trim(), ignoreCase = true)
            }
            if (match == null) {
                showMessage("No demo account found matching '$identifier'. Use Demo Role Access to pick a seeded account.", isError = true)
                onResult(null)
                return
            }
            if (password.length < 4) {
                showMessage("Password must be at least 4 characters.", isError = true)
                onResult(null)
                return
            }
            _demoActiveUserId.value = match.userId
            showMessage("Signed in (DEMO) as ${match.organizationName} [${match.role.displayName}].")
            onResult(match)
            return
        }

        // LIVE Spring Boot JWT login
        viewModelScope.launch {
            _isAuthLoading.value = true
            val res = container.authRepository.login(baseUrl.value, identifier, password)
            _isAuthLoading.value = false
            res.fold(
                onSuccess = { account ->
                    _demoActiveUserId.value = null
                    val statusNote = if (!account.accountStatus.equals("ACTIVE", ignoreCase = true)) {
                        " (Account status: ${account.accountStatus})"
                    } else ""
                    showMessage("Signed in (LIVE) as ${account.effectiveLiveId} [${account.role.displayName}]$statusNote.")
                    onResult(account)
                },
                onFailure = { err ->
                    showMessage(err.message ?: "LIVE login failed.", isError = true)
                    onResult(null)
                }
            )
        }
    }

    fun refreshLiveSession() {
        if (environment.value != AppEnvironment.LIVE) return
        viewModelScope.launch {
            _isAuthLoading.value = true
            val res = container.authRepository.refreshSession(baseUrl.value)
            _isAuthLoading.value = false
            res.fold(
                onSuccess = { account ->
                    showMessage("LIVE session refreshed. Account status: ${account.accountStatus}.")
                },
                onFailure = { err ->
                    notifySessionResetListeners()
                    showMessage(err.message ?: "Could not refresh LIVE session.", isError = true)
                }
            )
        }
    }

    fun enterDemoAccount(userId: Int): UserAccount? {
        val account = demoState.value.accounts.find { it.userId == userId } ?: return null
        viewModelScope.launch {
            if (environment.value == AppEnvironment.LIVE) {
                container.authRepository.logout()
                notifySessionResetListeners()
            }
            container.preferences.setEnvironment(AppEnvironment.DEMO)
        }
        _demoActiveUserId.value = account.userId
        showMessage("Demo session active: ${account.organizationName} (${account.role.displayName}).")
        return account
    }

    fun registerAccount(
        fullName: String,
        organizationName: String,
        email: String,
        phone: String,
        address: String,
        licenseNumber: String,
        password: String,
        role: UserRole,
        onDemoCreated: (UserAccount) -> Unit
    ) {
        if (environment.value == AppEnvironment.DEMO) {
            val result = container.demoDataStore.registerDemoUser(
                fullName, organizationName, email, phone, address, licenseNumber, role
            )
            result.fold(
                onSuccess = { created ->
                    _demoActiveUserId.value = created.userId
                    showMessage("Demo account registered for ${created.organizationName}. Document submitted as PENDING.")
                    onDemoCreated(created)
                },
                onFailure = {
                    showMessage(it.message ?: "Registration failed.", isError = true)
                }
            )
            return
        }

        // LIVE Spring Boot Registration
        viewModelScope.launch {
            _isAuthLoading.value = true
            val effectiveFullName = if (organizationName.isNotBlank() && !organizationName.equals(fullName, ignoreCase = true)) {
                "$fullName ($organizationName)"
            } else {
                fullName
            }
            val res = container.authRepository.register(
                baseUrl = baseUrl.value,
                fullName = effectiveFullName,
                email = email,
                phone = phone,
                password = password,
                role = role
            )
            _isAuthLoading.value = false
            res.fold(
                onSuccess = { dto: LiveUserDto ->
                    val generatedId = dto.userId ?: "Pending ID"
                    _liveRegistrationReceipt.value = LiveRegistrationReceipt(
                        userId = generatedId,
                        fullName = dto.fullName ?: effectiveFullName,
                        email = dto.emailId ?: email,
                        role = role,
                        accountStatus = dto.accountStatus ?: "PENDING_VERIFICATION",
                        documentVerificationStatus = dto.documentVerificationStatus ?: "PENDING"
                    )
                    showMessage("LIVE account registered ($generatedId). Sign in with your email or User ID.")
                },
                onFailure = { err ->
                    showMessage(err.message ?: "LIVE registration failed.", isError = true)
                }
            )
        }
    }

    fun logout() {
        _demoActiveUserId.value = null
        viewModelScope.launch {
            container.authRepository.logout()
            notifySessionResetListeners()
            clearMessage()
        }
    }

    fun setEnvironment(env: AppEnvironment) {
        if (environment.value == env) return
        viewModelScope.launch {
            _demoActiveUserId.value = null
            container.authRepository.logout()
            notifySessionResetListeners()
            _connectionDiagnostics.value = null
            container.preferences.setEnvironment(env)
            showMessage("Switched to ${env.name} mode. Active session cleared for environment isolation.")
        }
    }

    fun setBaseUrl(url: String) {
        if (url.isBlank() || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            showMessage("Base URL must start with http:// or https://", isError = true)
            return
        }
        viewModelScope.launch {
            container.preferences.setBaseUrl(url.trim())
            _connectionDiagnostics.value = null
            showMessage("Backend base URL updated.")
        }
    }

    fun testServerConnection(candidateUrl: String? = null) {
        val target = candidateUrl?.trim().takeIf { !it.isNullOrBlank() } ?: baseUrl.value
        if (!target.startsWith("http://") && !target.startsWith("https://")) {
            showMessage("Base URL must start with http:// or https://", isError = true)
            return
        }
        viewModelScope.launch {
            _isTestingConnection.value = true
            val result = RetrofitClient.probeServer(target, container.liveAuthStore)
            _connectionDiagnostics.value = result
            _isTestingConnection.value = false
        }
    }

    fun setNearExpiryThresholdDays(days: Int) {
        viewModelScope.launch {
            container.preferences.setNearExpiryThresholdDays(days)
            showMessage("Near-expiry threshold set to $days days.")
        }
    }

    fun resetDemoData() {
        val currentId = _demoActiveUserId.value
        container.demoDataStore.resetDemoData()
        if (currentId != null && container.demoDataStore.state.value.accounts.none { it.userId == currentId }) {
            _demoActiveUserId.value = null
        }
        showMessage("All demo inventories, orders, documents, and complaints reset to initial seed state.")
    }

    fun updateProfile(updated: UserAccount) {
        if (environment.value == AppEnvironment.LIVE) {
            showMessage(
                "Profile updates are not available in LIVE mode yet (no backend user profile update endpoint).",
                isError = true
            )
            return
        }
        container.demoDataStore.updateProfile(updated)
        showMessage("Demo profile saved. Note: uploaded documents remain unverified until reviewed by Admin.")
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SessionViewModel(container) as T
        }
    }
}

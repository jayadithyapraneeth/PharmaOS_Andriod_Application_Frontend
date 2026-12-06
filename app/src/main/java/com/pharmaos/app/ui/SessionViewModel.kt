package com.pharmaos.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.demo.DemoDatabaseState
import com.pharmaos.app.data.local.AppPreferences
import com.pharmaos.app.data.model.AppEnvironment
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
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

    private val _activeUserId = MutableStateFlow<Int?>(null)

    val currentUser: StateFlow<UserAccount?> = combine(
        _activeUserId,
        container.demoDataStore.state
    ) { userId, db ->
        if (userId == null) null else db.accounts.find { it.userId == userId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _feedback = MutableStateFlow<UiFeedback?>(null)
    val feedback: StateFlow<UiFeedback?> = _feedback.asStateFlow()

    fun showMessage(message: String, isError: Boolean = false) {
        _feedback.value = UiFeedback(message, isError)
    }

    fun clearMessage() {
        _feedback.value = null
    }

    fun loginWithCredentials(identifier: String, password: String): UserAccount? {
        if (identifier.isBlank() || password.isBlank()) {
            showMessage("Enter both registered email/username and password.", isError = true)
            return null
        }
        if (environment.value == AppEnvironment.LIVE) {
            showMessage(
                "LIVE mode login is NOT IMPLEMENTED IN CURRENT BACKEND (UserController/SecurityConfig lack JWT login). Switch to DEMO mode or use Demo Access.",
                isError = true
            )
            return null
        }
        val match = demoState.value.accounts.find {
            it.email.equals(identifier.trim(), ignoreCase = true) ||
                it.username.equals(identifier.trim(), ignoreCase = true)
        }
        if (match == null) {
            showMessage("No demo account found matching '$identifier'. Use Demo Role Access to pick a seeded account.", isError = true)
            return null
        }
        if (password.length < 4) {
            showMessage("Password must be at least 4 characters.", isError = true)
            return null
        }
        _activeUserId.value = match.userId
        showMessage("Signed in (DEMO) as ${match.organizationName} [${match.role.displayName}].")
        return match
    }

    fun enterDemoAccount(userId: Int): UserAccount? {
        val account = demoState.value.accounts.find { it.userId == userId } ?: return null
        viewModelScope.launch {
            container.preferences.setEnvironment(AppEnvironment.DEMO)
        }
        _activeUserId.value = account.userId
        showMessage("Demo session active: ${account.organizationName} (${account.role.displayName}).")
        return account
    }

    fun registerDemoAccount(
        fullName: String,
        organizationName: String,
        email: String,
        phone: String,
        address: String,
        licenseNumber: String,
        role: UserRole
    ): UserAccount? {
        if (environment.value == AppEnvironment.LIVE) {
            showMessage(
                "LIVE registration requires backend SecurityConfig fix (/api/pharmaos1/** permit & password hashing). Use DEMO mode to test registration.",
                isError = true
            )
            return null
        }
        val result = container.demoDataStore.registerDemoUser(
            fullName, organizationName, email, phone, address, licenseNumber, role
        )
        return result.fold(
            onSuccess = { created ->
                _activeUserId.value = created.userId
                showMessage("Demo account registered for ${created.organizationName}. Document submitted as PENDING.")
                created
            },
            onFailure = {
                showMessage(it.message ?: "Registration failed.", isError = true)
                null
            }
        )
    }

    fun logout() {
        _activeUserId.value = null
        clearMessage()
    }

    fun setEnvironment(env: AppEnvironment) {
        viewModelScope.launch {
            container.preferences.setEnvironment(env)
            showMessage("Environment switched to ${env.name} mode.")
        }
    }

    fun setBaseUrl(url: String) {
        if (url.isBlank() || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            showMessage("Base URL must start with http:// or https://", isError = true)
            return
        }
        viewModelScope.launch {
            container.preferences.setBaseUrl(url.trim())
            showMessage("Backend base URL updated.")
        }
    }

    fun setNearExpiryThresholdDays(days: Int) {
        viewModelScope.launch {
            container.preferences.setNearExpiryThresholdDays(days)
            showMessage("Demo near-expiry threshold set to $days days.")
        }
    }

    fun resetDemoData() {
        val currentId = _activeUserId.value
        container.demoDataStore.resetDemoData()
        if (currentId != null && container.demoDataStore.state.value.accounts.none { it.userId == currentId }) {
            _activeUserId.value = null
        }
        showMessage("All demo inventories, orders, documents, and complaints reset to initial seed state.")
    }

    fun updateProfile(updated: UserAccount) {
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

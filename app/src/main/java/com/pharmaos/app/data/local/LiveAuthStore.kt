package com.pharmaos.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.liveAuthDataStore: DataStore<Preferences> by preferencesDataStore(name = "pharmaos_live_session")

data class LiveSessionSnapshot(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAtEpochSec: Long = 0L,
    val userId: String? = null,
    val role: UserRole? = null,
    val email: String? = null,
    val fullName: String? = null,
    val phone: String? = null,
    val accountStatus: String? = null,
    val documentVerificationStatus: String? = null
) {
    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank() && !userId.isNullOrBlank() && role != null

    fun toUserAccountOrNull(): UserAccount? {
        val id = userId ?: return null
        val r = role ?: return null
        val docStatus = when (documentVerificationStatus?.uppercase()) {
            "APPROVED" -> VerificationStatus.APPROVED
            "REJECTED" -> VerificationStatus.REJECTED
            else -> VerificationStatus.PENDING
        }
        return UserAccount(
            userId = id.hashCode(),
            fullName = fullName ?: id,
            organizationName = fullName ?: "$id (${r.displayName})",
            username = id,
            email = email ?: id,
            phone = phone ?: "",
            address = "LIVE Server Account ($id)",
            contactPersonName = fullName ?: id,
            contactPersonPhone = phone ?: "",
            role = r,
            licenseNumber = "Server Managed",
            secondaryRegistrationId = id,
            attachedDocuments = emptyList(),
            verificationStatus = docStatus,
            accountStatus = accountStatus ?: "PENDING_VERIFICATION",
            isEmptyDemoProfile = false,
            liveUserId = id,
            liveDocVerificationStatus = documentVerificationStatus
        )
    }
}

class LiveAuthStore(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("live_access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("live_refresh_token")
        private val KEY_EXPIRES_AT = longPreferencesKey("live_expires_at")
        private val KEY_USER_ID = stringPreferencesKey("live_user_id")
        private val KEY_ROLE = stringPreferencesKey("live_role")
        private val KEY_EMAIL = stringPreferencesKey("live_email")
        private val KEY_FULL_NAME = stringPreferencesKey("live_full_name")
        private val KEY_PHONE = stringPreferencesKey("live_phone")
        private val KEY_ACCOUNT_STATUS = stringPreferencesKey("live_account_status")
        private val KEY_DOC_STATUS = stringPreferencesKey("live_doc_status")
    }

    private val _snapshot = MutableStateFlow(LiveSessionSnapshot())
    val snapshotFlow: StateFlow<LiveSessionSnapshot> = _snapshot.asStateFlow()

    val persistedFlow: Flow<LiveSessionSnapshot> = context.liveAuthDataStore.data.map { prefs ->
        prefs.toSnapshot()
    }

    init {
        runBlocking {
            _snapshot.value = context.liveAuthDataStore.data.first().toSnapshot()
        }
    }

    fun currentAccessToken(): String? = _snapshot.value.accessToken

    fun currentRefreshToken(): String? = _snapshot.value.refreshToken

    fun currentUserId(): String? = _snapshot.value.userId

    suspend fun saveSession(session: LiveSessionSnapshot) {
        context.liveAuthDataStore.edit { prefs ->
            fun putOrRemove(key: Preferences.Key<String>, value: String?) {
                if (value.isNullOrBlank()) prefs.remove(key) else prefs[key] = value
            }
            putOrRemove(KEY_ACCESS_TOKEN, session.accessToken)
            putOrRemove(KEY_REFRESH_TOKEN, session.refreshToken)
            prefs[KEY_EXPIRES_AT] = session.expiresAtEpochSec
            putOrRemove(KEY_USER_ID, session.userId)
            putOrRemove(KEY_ROLE, session.role?.name)
            putOrRemove(KEY_EMAIL, session.email)
            putOrRemove(KEY_FULL_NAME, session.fullName)
            putOrRemove(KEY_PHONE, session.phone)
            putOrRemove(KEY_ACCOUNT_STATUS, session.accountStatus)
            putOrRemove(KEY_DOC_STATUS, session.documentVerificationStatus)
        }
        _snapshot.value = session
    }

    suspend fun updateTokens(
        accessToken: String,
        refreshToken: String,
        expiresAtEpochSec: Long,
        userId: String?,
        role: UserRole?,
        accountStatus: String?
    ) {
        val current = _snapshot.value
        val updated = current.copy(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAtEpochSec = expiresAtEpochSec,
            userId = userId ?: current.userId,
            role = role ?: current.role,
            accountStatus = accountStatus ?: current.accountStatus,
            documentVerificationStatus = when {
                accountStatus.equals("ACTIVE", ignoreCase = true) -> "APPROVED"
                accountStatus.equals("REJECTED", ignoreCase = true) -> "REJECTED"
                else -> current.documentVerificationStatus ?: "PENDING"
            }
        )
        saveSession(updated)
    }

    suspend fun clear() {
        context.liveAuthDataStore.edit { it.clear() }
        _snapshot.value = LiveSessionSnapshot()
    }

    private fun Preferences.toSnapshot(): LiveSessionSnapshot {
        val role = this[KEY_ROLE]?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
        return LiveSessionSnapshot(
            accessToken = this[KEY_ACCESS_TOKEN],
            refreshToken = this[KEY_REFRESH_TOKEN],
            expiresAtEpochSec = this[KEY_EXPIRES_AT] ?: 0L,
            userId = this[KEY_USER_ID],
            role = role,
            email = this[KEY_EMAIL],
            fullName = this[KEY_FULL_NAME],
            phone = this[KEY_PHONE],
            accountStatus = this[KEY_ACCOUNT_STATUS],
            documentVerificationStatus = this[KEY_DOC_STATUS]
        )
    }
}

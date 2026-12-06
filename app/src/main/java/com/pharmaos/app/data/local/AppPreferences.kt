package com.pharmaos.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pharmaos.app.data.model.AppEnvironment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pharmaos_prefs")

class AppPreferences(private val context: Context) {

    companion object {
        private val KEY_ENVIRONMENT = stringPreferencesKey("app_environment")
        private val KEY_BASE_URL = stringPreferencesKey("backend_base_url")
        private val KEY_EXPIRY_THRESHOLD_DAYS = intPreferencesKey("near_expiry_threshold_days")
        const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"
        const val DEFAULT_EXPIRY_THRESHOLD_DAYS = 30
    }

    val environmentFlow: Flow<AppEnvironment> = context.dataStore.data.map { prefs ->
        when (prefs[KEY_ENVIRONMENT]) {
            AppEnvironment.LIVE.name -> AppEnvironment.LIVE
            else -> AppEnvironment.DEMO
        }
    }

    val baseUrlFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BASE_URL] ?: DEFAULT_BASE_URL
    }

    val nearExpiryThresholdDaysFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_EXPIRY_THRESHOLD_DAYS] ?: DEFAULT_EXPIRY_THRESHOLD_DAYS
    }

    suspend fun setEnvironment(environment: AppEnvironment) {
        context.dataStore.edit { it[KEY_ENVIRONMENT] = environment.name }
    }

    suspend fun setBaseUrl(url: String) {
        val normalized = if (url.endsWith("/")) url else "$url/"
        context.dataStore.edit { it[KEY_BASE_URL] = normalized }
    }

    suspend fun setNearExpiryThresholdDays(days: Int) {
        context.dataStore.edit { it[KEY_EXPIRY_THRESHOLD_DAYS] = days.coerceIn(7, 180) }
    }
}

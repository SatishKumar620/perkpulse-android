package com.codeera.perkpulse.data.storage

import android.content.Context
import com.codeera.perkpulse.data.model.PersistedAppData
import kotlinx.serialization.json.Json

class LocalStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun load(): PersistedAppData {
        val raw = prefs.getString(KEY_STATE, null) ?: return PersistedAppData()
        return runCatching {
            json.decodeFromString<PersistedAppData>(raw)
        }.getOrDefault(PersistedAppData())
    }

    fun save(data: PersistedAppData) {
        val encoded = json.encodeToString(PersistedAppData.serializer(), data)
        prefs.edit().putString(KEY_STATE, encoded).apply()
    }

    /**
     * Permanently deletes all local account, profile, wallet, and history data.
     * Supports Google Play's mandatory in-app Account Deletion requirement.
     */
    fun deleteAllUserData() {
        val existingCustomConfig = load().customAdConfig
        val existingRemoteUrl = load().remoteConfigUrl
        val wiped = PersistedAppData(
            userProfile = null,
            customAdConfig = existingCustomConfig,
            remoteConfigUrl = existingRemoteUrl
        )
        save(wiped)
    }

    companion object {
        private const val PREFS_NAME = "perkpulse_secure_store"
        private const val KEY_STATE = "app_state_v1"
    }
}

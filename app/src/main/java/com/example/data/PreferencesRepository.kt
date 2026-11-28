package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arenaDataStore: DataStore<Preferences> by preferencesDataStore(name = "arena_prefs")

data class UserPreferences(
    val isBengali: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val callsign: String = "Commander_01"
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_BENGALI = booleanPreferencesKey("is_bengali")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val CALLSIGN = stringPreferencesKey("player_callsign")
    }

    val preferences: Flow<UserPreferences> = context.arenaDataStore.data.map { prefs ->
        UserPreferences(
            isBengali = prefs[Keys.IS_BENGALI] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            callsign = prefs[Keys.CALLSIGN] ?: "Commander_01"
        )
    }

    suspend fun setLanguage(isBengali: Boolean) {
        context.arenaDataStore.edit { it[Keys.IS_BENGALI] = isBengali }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.arenaDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setCallsign(name: String) {
        val cleaned = name.trim().take(18).ifEmpty { "Commander_01" }
        context.arenaDataStore.edit { it[Keys.CALLSIGN] = cleaned }
    }
}

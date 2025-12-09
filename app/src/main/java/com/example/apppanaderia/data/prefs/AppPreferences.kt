package com.example.apppanaderia.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit // 🟢 IMPORTACIÓN CLAVE
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val PREFS_NAME = "app_prefs"
private val Context.dataStore by preferencesDataStore(name = PREFS_NAME)

class AppPreferences(private val context: Context) {

    private val TICKET_COUNTER = intPreferencesKey("ticket_counter")

    val ticketCounterFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[TICKET_COUNTER] ?: 0 }

    suspend fun incrementTicketCounter() {
        context.dataStore.edit { prefs ->
            val current = prefs[TICKET_COUNTER] ?: 0
            prefs[TICKET_COUNTER] = current + 1
        }
    }

    suspend fun resetTicketCounter() {
        context.dataStore.edit { prefs ->
            prefs[TICKET_COUNTER] = 0
        }
    }
}
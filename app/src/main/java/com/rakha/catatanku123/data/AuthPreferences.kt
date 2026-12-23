package com.rakha.catatanku123.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "catatanku_auth_prefs")

class AuthPreferences(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val NAMA_KEY = stringPreferencesKey("user_nama")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
    }

    val tokenFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    val namaUserFlow: Flow<String> = context.authDataStore.data.map { prefs ->
        prefs[NAMA_KEY] ?: "Pengguna"
    }

    suspend fun simpanSesi(token: String, nama: String, email: String) {
        context.authDataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[NAMA_KEY] = nama
            prefs[EMAIL_KEY] = email
        }
    }

    suspend fun hapusSesi() {
        context.authDataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
            prefs.remove(NAMA_KEY)
            prefs.remove(EMAIL_KEY)
        }
    }
}
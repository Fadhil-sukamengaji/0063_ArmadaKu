package com.example.armadaku.network

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.armadaku.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore(name = "armadaku_prefs")

class TokenManager(private val context: Context) {
    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_ID = intPreferencesKey("user_id")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val USER_PHONE = stringPreferencesKey("user_phone")
        private val USER_ROLE = stringPreferencesKey("user_role")
    }

    suspend fun saveSession(access: String, refresh: String, user: UserDto) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = access
            prefs[REFRESH_TOKEN] = refresh
            prefs[USER_ID] = user.id
            prefs[USER_NAME] = user.nama_lengkap
            prefs[USER_EMAIL] = user.email
            prefs[USER_PHONE] = user.no_telepon
            prefs[USER_ROLE] = user.role
        }
    }

    suspend fun updateTokens(access: String, refresh: String) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = access
            prefs[REFRESH_TOKEN] = refresh
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    fun getAccessTokenSync(): String? = runBlocking {
        context.dataStore.data.map { it[ACCESS_TOKEN] }.first()
    }

    fun getRefreshTokenSync(): String? = runBlocking {
        context.dataStore.data.map { it[REFRESH_TOKEN] }.first()
    }

    val userFlow: Flow<UserDto?> = context.dataStore.data.map { prefs ->
        val id = prefs[USER_ID] ?: return@map null
        UserDto(
            id = id,
            nama_lengkap = prefs[USER_NAME] ?: "",
            email = prefs[USER_EMAIL] ?: "",
            no_telepon = prefs[USER_PHONE] ?: "",
            role = prefs[USER_ROLE] ?: "DRIVER"
        )
    }
}
package com.nuestroviaje.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

data class Session(val accessToken: String, val refreshToken: String, val username: String)

/** Keeps the login tokens on the phone so she only logs in once. */
class SessionStore(context: Context) {
    private val store = context.applicationContext.sessionDataStore

    /** Read by the HTTP client on every request, so kept in memory too. */
    @Volatile var accessToken: String? = null
        private set

    @Volatile var refreshToken: String? = null
        private set

    val session: Flow<Session?> = store.data.map { prefs ->
        val access = prefs[ACCESS]
        val refresh = prefs[REFRESH]
        if (access == null || refresh == null) null else Session(access, refresh, prefs[USERNAME].orEmpty())
    }

    /** Call once at startup, before the first request. */
    suspend fun load() {
        val current = session.first()
        accessToken = current?.accessToken
        refreshToken = current?.refreshToken
    }

    suspend fun save(access: String, refresh: String, username: String) {
        accessToken = access
        refreshToken = refresh
        store.edit {
            it[ACCESS] = access
            it[REFRESH] = refresh
            it[USERNAME] = username
        }
    }

    suspend fun updateAccessToken(access: String) {
        accessToken = access
        store.edit { it[ACCESS] = access }
    }

    suspend fun clear() {
        accessToken = null
        refreshToken = null
        store.edit { it.clear() }
    }

    private companion object {
        val ACCESS = stringPreferencesKey("access")
        val REFRESH = stringPreferencesKey("refresh")
        val USERNAME = stringPreferencesKey("username")
    }
}

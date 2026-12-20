package com.nuestroviaje.app.data.remote

import com.nuestroviaje.app.data.SessionStore
import com.nuestroviaje.app.data.model.AccessToken
import com.nuestroviaje.app.data.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

/**
 * When the server answers 401 because the access token expired, trades the
 * refresh token for a new one and retries once. If that fails too, logs out.
 */
class TokenAuthenticator(
    private val sessionStore: SessionStore,
    private val baseUrl: String,
    private val json: Json,
) : Authenticator {
    private val plainClient = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        if (request.header(RETRIED) != null) return null
        if (request.url.encodedPath.endsWith("auth/login/")) return null
        val refresh = sessionStore.refreshToken ?: return null

        synchronized(this) {
            // Another request may have refreshed the token while this one waited.
            val sent = request.header("Authorization")?.removePrefix("Bearer ")
            val current = sessionStore.accessToken
            if (current != null && current != sent) return request.withToken(current)

            val fresh = requestNewAccessToken(refresh)
            if (fresh == null) {
                runBlocking { sessionStore.clear() }
                return null
            }
            runBlocking { sessionStore.updateAccessToken(fresh) }
            return request.withToken(fresh)
        }
    }

    private fun requestNewAccessToken(refresh: String): String? = runCatching {
        val body = json.encodeToString(RefreshRequest.serializer(), RefreshRequest(refresh))
            .toRequestBody("application/json".toMediaType())
        val call = Request.Builder().url(baseUrl + "auth/refresh/").post(body).build()
        plainClient.newCall(call).execute().use { res ->
            if (!res.isSuccessful) return null
            json.decodeFromString(AccessToken.serializer(), res.body.string()).access
        }
    }.getOrNull()

    private fun Request.withToken(token: String) =
        newBuilder().header("Authorization", "Bearer $token").header(RETRIED, "1").build()

    private companion object {
        const val RETRIED = "X-Auth-Retried"
    }
}

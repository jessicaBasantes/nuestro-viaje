package com.nuestroviaje.app.data.remote

import com.nuestroviaje.app.BuildConfig
import com.nuestroviaje.app.data.SessionStore
import com.nuestroviaje.app.data.model.AccessToken
import com.nuestroviaje.app.data.model.LoginRequest
import com.nuestroviaje.app.data.model.Memory
import com.nuestroviaje.app.data.model.RefreshRequest
import com.nuestroviaje.app.data.model.TokenPair
import com.nuestroviaje.app.data.model.Traveler
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** The Django REST API (see backend/memories/urls.py). */
interface ApiService {
    @POST("auth/login/")
    suspend fun login(@Body body: LoginRequest): TokenPair

    @POST("auth/refresh/")
    suspend fun refresh(@Body body: RefreshRequest): AccessToken

    @GET("me/")
    suspend fun me(): Traveler

    @GET("memories/")
    suspend fun memories(): List<Memory>

    /** Add a wagon. Send the same clientId again on retry: the server won't duplicate it. */
    @Multipart
    @POST("memories/")
    suspend fun addMemory(
        @Part("client_id") clientId: RequestBody,
        @Part("title") title: RequestBody,
        @Part("quote") quote: RequestBody,
        @Part("theme") theme: RequestBody,
        @Part("memory_date") memoryDate: RequestBody?,
        @Part photo: MultipartBody.Part?,
    ): Memory

    /** Change a wagon. A null part leaves that field as it was (the photo too). */
    @Multipart
    @PATCH("memories/{id}/")
    suspend fun updateMemory(
        @Path("id") id: String,
        @Part("title") title: RequestBody,
        @Part("quote") quote: RequestBody,
        @Part("theme") theme: RequestBody,
        @Part("memory_date") memoryDate: RequestBody?,
        @Part photo: MultipartBody.Part?,
    ): Memory

    @DELETE("memories/{id}/")
    suspend fun deleteMemory(@Path("id") id: String)

    companion object {
        val json = Json { ignoreUnknownKeys = true }

        /** One HTTP client for the API and for loading photos (both need the login token). */
        fun httpClient(sessionStore: SessionStore): OkHttpClient =
            OkHttpClient.Builder()
                // The free server sleeps when idle and takes about a minute to wake up.
                .connectTimeout(90, TimeUnit.SECONDS)
                .readTimeout(90, TimeUnit.SECONDS)
                .writeTimeout(90, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val token = sessionStore.accessToken
                    val request = if (token != null && chain.request().header("Authorization") == null) {
                        chain.request().newBuilder().header("Authorization", "Bearer $token").build()
                    } else {
                        chain.request()
                    }
                    chain.proceed(request)
                }
                .authenticator(TokenAuthenticator(sessionStore, BuildConfig.API_BASE_URL, json))
                .apply {
                    if (BuildConfig.DEBUG) {
                        addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                    }
                }
                .build()

        fun create(client: OkHttpClient): ApiService =
            Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(ApiService::class.java)
    }
}

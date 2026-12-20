package com.nuestroviaje.app.data.remote

import com.nuestroviaje.app.BuildConfig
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
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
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

    @DELETE("memories/{id}/")
    suspend fun deleteMemory(@Path("id") id: String)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** [tokenProvider] returns the current access token, or null when logged out. */
        fun create(tokenProvider: () -> String?): ApiService {
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val token = tokenProvider()
                    val request = if (token != null) {
                        chain.request().newBuilder().header("Authorization", "Bearer $token").build()
                    } else {
                        chain.request()
                    }
                    chain.proceed(request)
                }
                .apply {
                    if (BuildConfig.DEBUG) {
                        addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                    }
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(ApiService::class.java)
        }
    }
}

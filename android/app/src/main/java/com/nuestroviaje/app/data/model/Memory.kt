package com.nuestroviaje.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One wagon of the train, as the Django API returns it. */
@Serializable
data class Memory(
    val id: String,
    @SerialName("client_id") val clientId: String,
    val title: String,
    val quote: String = "",
    @SerialName("memory_date") val memoryDate: String? = null,
    val theme: String = "pastel",
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("created_by") val createdBy: String = "",
)

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class TokenPair(val access: String, val refresh: String)

@Serializable
data class RefreshRequest(val refresh: String)

@Serializable
data class AccessToken(val access: String)

@Serializable
data class Traveler(
    val id: String,
    val username: String,
    @SerialName("first_name") val firstName: String = "",
)

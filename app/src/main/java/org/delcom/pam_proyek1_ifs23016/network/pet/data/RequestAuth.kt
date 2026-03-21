package org.delcom.pam_proyek1_ifs23016.network.pet.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class RequestAuthRegister (
    @SerializedName("name")
    val name: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String
)

@Serializable
data class RequestAuthLogin (
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String
)

@Serializable
data class RequestAuthLogout (
    @SerializedName("auth_token")
    val authToken: String
)

@Serializable
data class RequestAuthRefreshToken (
    @SerializedName("auth_token")
    val authToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String,
)

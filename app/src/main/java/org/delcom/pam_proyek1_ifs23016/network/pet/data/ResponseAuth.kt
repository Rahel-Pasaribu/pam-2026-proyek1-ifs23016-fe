package org.delcom.pam_proyek1_ifs23016.network.pet.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ResponseAuthRegister (
    @SerializedName("userId")
    val userId: String
)

@Serializable
data class ResponseAuthLogin (
    @SerializedName("userId")
    val userId: String = "",
    @SerializedName("authToken")
    val authToken: String,
    @SerializedName("refreshToken")
    val refreshToken: String
)

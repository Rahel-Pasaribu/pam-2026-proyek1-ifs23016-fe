package org.delcom.pam_proyek1_ifs23016.network.pet.service

import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23016.network.data.ResponseMessage
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestAuthLogin
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestAuthLogout
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestAuthRefreshToken
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestAuthRegister
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestPet
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestUserChange
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestUserChangePassword
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseAuthLogin
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseAuthRegister
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePet
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetAdd
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetStats
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePets
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseUser
import retrofit2.http.*

interface PetApiService {

    // Auth
    @POST("auth/register")
    suspend fun postRegister(@Body request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>

    @POST("auth/login")
    suspend fun postLogin(@Body request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(@Body request: RequestAuthLogout): ResponseMessage<String?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(@Body request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    // Users
    @GET("users/me")
    suspend fun getUserMe(@Header("Authorization") authToken: String): ResponseMessage<ResponseUser?>

    @PUT("users/me")
    suspend fun putUserMe(@Header("Authorization") authToken: String, @Body request: RequestUserChange): ResponseMessage<String?>

    @PUT("users/me/password")
    suspend fun putUserMePassword(@Header("Authorization") authToken: String, @Body request: RequestUserChangePassword): ResponseMessage<String?>

    @Multipart
    @PUT("users/me/photo")
    suspend fun putUserMePhoto(@Header("Authorization") authToken: String, @Part file: MultipartBody.Part): ResponseMessage<String?>

    // Pets (via /events)
    @GET("pets")
    suspend fun getPets(
        @Header("Authorization") authToken: String,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("perPage") perPage: Int = 10,
        @Query("status") status: String? = null,
        @Query("listingType") listingType: String? = null
    ): ResponseMessage<ResponsePets?>

    @GET("pets/stats")
    suspend fun getPetStats(@Header("Authorization") authToken: String): ResponseMessage<ResponsePetStats?>

    @POST("pets")
    suspend fun postPet(@Header("Authorization") authToken: String, @Body request: RequestPet): ResponseMessage<ResponsePetAdd?>

    @GET("pets/{id}")
    suspend fun getPetById(@Header("Authorization") authToken: String, @Path("id") petId: String): ResponseMessage<ResponsePet?>

    @PUT("pets/{id}")
    suspend fun putPet(@Header("Authorization") authToken: String, @Path("id") petId: String, @Body request: RequestPet): ResponseMessage<String?>

    @Multipart
    @PUT("pets/{id}/cover")
    suspend fun putPetCover(@Header("Authorization") authToken: String, @Path("id") petId: String, @Part file: MultipartBody.Part): ResponseMessage<String?>

    @DELETE("pets/{id}")
    suspend fun deletePet(@Header("Authorization") authToken: String, @Path("id") petId: String): ResponseMessage<String?>
}

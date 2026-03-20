package org.delcom.pam_proyek1_ifs23016.network.pet.service

import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23016.network.data.ResponseMessage
import org.delcom.pam_proyek1_ifs23016.network.pet.data.*

interface IPetApiRepository {

    // Auth
    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    // Users
    suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?>
    suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?>
    suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?>
    suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?>

    // Pets (via /events)
    suspend fun getPets(
        authToken: String,
        search: String? = null,
        page: Int = 1,
        perPage: Int = 10,
        status: String? = null,
        listingType: String? = null
    ): ResponseMessage<ResponsePets?>

    suspend fun getPetStats(authToken: String): ResponseMessage<ResponsePetStats?>
    suspend fun postPet(authToken: String, request: RequestPet): ResponseMessage<ResponsePetAdd?>
    suspend fun getPetById(authToken: String, petId: String): ResponseMessage<ResponsePet?>
    suspend fun putPet(authToken: String, petId: String, request: RequestPet): ResponseMessage<String?>
    suspend fun putPetCover(authToken: String, petId: String, file: MultipartBody.Part): ResponseMessage<String?>
    suspend fun deletePet(authToken: String, petId: String): ResponseMessage<String?>
}

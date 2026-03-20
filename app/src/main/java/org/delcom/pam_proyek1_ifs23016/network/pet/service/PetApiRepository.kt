package org.delcom.pam_proyek1_ifs23016.network.pet.service

import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23016.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23016.network.data.ResponseMessage
// Import disesuaikan ke package events/data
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
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetStats
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetAdd
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePets
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseUser

class PetApiRepository(
    private val apiService: PetApiService
) : IPetApiRepository {

    // ----------------------------------
    // Auth
    // ----------------------------------

    override suspend fun postRegister(
        request: RequestAuthRegister
    ): ResponseMessage<ResponseAuthRegister?> {
        return SuspendHelper.safeApiCall {
            apiService.postRegister(request)
        }
    }

    override suspend fun postLogin(
        request: RequestAuthLogin
    ): ResponseMessage<ResponseAuthLogin?> {
        return SuspendHelper.safeApiCall {
            apiService.postLogin(request)
        }
    }

    override suspend fun postLogout(
        request: RequestAuthLogout
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            apiService.postLogout(request)
        }
    }

    override suspend fun postRefreshToken(
        request: RequestAuthRefreshToken
    ): ResponseMessage<ResponseAuthLogin?> {
        return SuspendHelper.safeApiCall {
            apiService.postRefreshToken(request)
        }
    }

    // ----------------------------------
    // Users
    // ----------------------------------

    override suspend fun getUserMe(
        authToken: String
    ): ResponseMessage<ResponseUser?> {
        return SuspendHelper.safeApiCall {
            apiService.getUserMe("Bearer $authToken")
        }
    }

    override suspend fun putUserMe(
        authToken: String,
        request: RequestUserChange
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            apiService.putUserMe("Bearer $authToken", request)
        }
    }

    override suspend fun putUserMePassword(
        authToken: String,
        request: RequestUserChangePassword
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            apiService.putUserMePassword("Bearer $authToken", request)
        }
    }

    override suspend fun putUserMePhoto(
        authToken: String,
        file: MultipartBody.Part
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            apiService.putUserMePhoto("Bearer $authToken", file)
        }
    }

    // ----------------------------------
    // Pet Adoption & Marketplace
    // ----------------------------------

    override suspend fun getPets(
        authToken: String,
        search: String?,
        page: Int,
        perPage: Int,
        status: String?,
        listingType: String?
    ): ResponseMessage<ResponsePets?> {
        return SuspendHelper.safeApiCall {
            // Memanggil getEvents dari apiService dengan parameter baru
            apiService.getPets("Bearer $authToken", search, page, perPage, status, listingType)
        }
    }

    override suspend fun getPetStats(
        authToken: String
    ): ResponseMessage<ResponsePetStats?> {
        return SuspendHelper.safeApiCall {
            apiService.getPetStats("Bearer $authToken")
        }
    }

    override suspend fun postPet(
        authToken: String,
        request: RequestPet
    ): ResponseMessage<ResponsePetAdd?> {
        return SuspendHelper.safeApiCall {
            apiService.postPet("Bearer $authToken", request)
        }
    }

    override suspend fun getPetById(
        authToken: String,
        petId: String
    ): ResponseMessage<ResponsePet?> {
        return SuspendHelper.safeApiCall {
            apiService.getPetById("Bearer $authToken", petId)
        }
    }

    override suspend fun putPet(
        authToken: String,
        petId: String,
        request: RequestPet
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            apiService.putPet("Bearer $authToken", petId, request)
        }
    }

    override suspend fun putPetCover(
        authToken: String,
        petId: String,
        file: MultipartBody.Part
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            apiService.putPetCover("Bearer $authToken", petId, file)
        }
    }

    override suspend fun deletePet(
        authToken: String,
        petId: String
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            apiService.deletePet("Bearer $authToken", petId)
        }
    }
}
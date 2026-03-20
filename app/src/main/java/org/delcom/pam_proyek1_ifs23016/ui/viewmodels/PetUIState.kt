package org.delcom.pam_proyek1_ifs23016.ui.viewmodels

import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetData
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetStatsData
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseUserData

// Shared UI States
sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
    object Idle : ProfileUIState
}

sealed interface PetsUIState {
    data class Success(val data: List<ResponsePetData>) : PetsUIState
    data class Error(val message: String) : PetsUIState
    object Loading : PetsUIState
}

sealed interface PetUIState {
    data class Success(val data: ResponsePetData) : PetUIState
    data class Error(val message: String) : PetUIState
    object Loading : PetUIState
}

sealed interface PetActionUIState {
    data class Success(val message: String, val data: String? = null) : PetActionUIState
    data class Error(val message: String) : PetActionUIState
    object Loading : PetActionUIState
    object Idle : PetActionUIState
}

sealed interface StatsUIState {
    data class Success(val data: ResponsePetStatsData) : StatsUIState
    data class Error(val message: String) : StatsUIState
    object Loading : StatsUIState
}

data class UIStatePet(
    val profile: ProfileUIState = ProfileUIState.Idle, // Default ke Idle agar tidak langsung Loading
    val stats: StatsUIState = StatsUIState.Loading,
    val pets: PetsUIState = PetsUIState.Loading,
    val pet: PetUIState = PetUIState.Loading,
    val petAdd: PetActionUIState = PetActionUIState.Idle,
    val petChange: PetActionUIState = PetActionUIState.Idle,
    val petDelete: PetActionUIState = PetActionUIState.Idle,
    val petChangeCover: PetActionUIState = PetActionUIState.Idle,
    val profileChange: PetActionUIState = PetActionUIState.Idle,
    val profileChangePassword: PetActionUIState = PetActionUIState.Idle,
    val profileChangePhoto: PetActionUIState = PetActionUIState.Idle
)

package org.delcom.pam_proyek1_ifs23016.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestPet
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestUserChange
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestUserChangePassword
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetData
import org.delcom.pam_proyek1_ifs23016.network.pet.service.IPetApiRepository
import javax.inject.Inject

@HiltViewModel
@Keep
class PetViewModel @Inject constructor(
    private val repository: IPetApiRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStatePet())
    val uiState = _uiState.asStateFlow()

    private var currentPage = 1
    private var isLastPage = false
    private var currentStatus: String? = null
    private var currentListingType: String? = null
    private val currentPetsList = mutableListOf<ResponsePetData>()
    private var isFetching = false

    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            try {
                val response = repository.getUserMe(authToken)
                if (response.status == "success") {
                    _uiState.update { it.copy(profile = ProfileUIState.Success(response.data!!.user)) }
                } else {
                    _uiState.update { it.copy(profile = ProfileUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(profile = ProfileUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun resetAndGetAllPets(
        authToken: String,
        search: String? = null,
        status: String? = null,
        listingType: String? = null
    ) {
        currentPage = 1
        isLastPage = false
        isFetching = false
        currentStatus = status
        currentListingType = listingType
        currentPetsList.clear()
        getAllPets(authToken, search, currentStatus, currentListingType)
    }

    fun getAllPets(
        authToken: String,
        search: String? = null,
        status: String? = currentStatus,
        listingType: String? = currentListingType
    ) {
        if (isLastPage || isFetching) return
        isFetching = true

        viewModelScope.launch {
            if (currentPage == 1) {
                _uiState.update { it.copy(pets = PetsUIState.Loading) }
            }

            try {
                val response = repository.getPets(authToken, search, currentPage, 10, status, listingType)
                if (response.status == "success") {
                    val newPets = response.data?.pets ?: emptyList()
                    if (newPets.size < 10) isLastPage = true
                    
                    val uniquePets = newPets.filter { newPet ->
                        currentPetsList.none { it.id == newPet.id }
                    }
                    currentPetsList.addAll(uniquePets)
                    currentPage++
                    
                    _uiState.update { it.copy(pets = PetsUIState.Success(currentPetsList.toList())) }
                } else {
                    _uiState.update { it.copy(pets = PetsUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(pets = PetsUIState.Error(e.message ?: "Gagal memuat data")) }
            } finally {
                isFetching = false
            }
        }
    }

    fun getPetStats(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(stats = StatsUIState.Loading) }
            try {
                val response = repository.getPetStats(authToken)
                if (response.status == "success") {
                    _uiState.update { it.copy(stats = StatsUIState.Success(response.data!!.stats)) }
                } else {
                    _uiState.update { it.copy(stats = StatsUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(stats = StatsUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun postPet(
        authToken: String,
        title: String, description: String, status: String,
        species: String, breed: String, age: String,
        price: String, location: String, listingType: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(petAdd = PetActionUIState.Loading) }
            try {
                val response = repository.postPet(authToken, RequestPet(title, description, status, species, breed, age, price, location, listingType))
                if (response.status == "success") {
                    _uiState.update { it.copy(petAdd = PetActionUIState.Success(response.message, response.data?.petId)) }
                } else {
                    _uiState.update { it.copy(petAdd = PetActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(petAdd = PetActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun getPetById(authToken: String, petId: String) {
        viewModelScope.launch {
            // Hindari Loading state jika data sudah ada untuk mencegah flicker
            val currentState = _uiState.value.pet
            if (currentState !is PetUIState.Success) {
                _uiState.update { it.copy(pet = PetUIState.Loading) }
            }
            try {
                val response = repository.getPetById(authToken, petId)
                if (response.status == "success") {
                    _uiState.update { it.copy(pet = PetUIState.Success(response.data!!.pet)) }
                } else {
                    _uiState.update { it.copy(pet = PetUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(pet = PetUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun putPet(
        authToken: String, petId: String,
        title: String, description: String, status: String,
        species: String, breed: String, age: String,
        price: String, location: String, listingType: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(petChange = PetActionUIState.Loading) }
            try {
                val response = repository.putPet(authToken, petId, RequestPet(title, description, status, species, breed, age, price, location, listingType))
                if (response.status == "success") {
                    _uiState.update { it.copy(petChange = PetActionUIState.Success(response.message)) }
                } else {
                    _uiState.update { it.copy(petChange = PetActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(petChange = PetActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun putPetCover(authToken: String, petId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(petChangeCover = PetActionUIState.Loading) }
            try {
                val response = repository.putPetCover(authToken, petId, file)
                if (response.status == "success") {
                    val newCover = response.data
                    // Optimasi: Update state pet secara lokal agar gambar langsung berubah di UI
                    _uiState.update { current ->
                        val updatedPetState = if (newCover != null) {
                            val currentPet = (current.pet as? PetUIState.Success)?.data
                            if (currentPet != null && currentPet.id == petId) {
                                PetUIState.Success(currentPet.copy(cover = newCover))
                            } else current.pet
                        } else current.pet

                        current.copy(
                            pet = updatedPetState,
                            petChangeCover = PetActionUIState.Success(response.message, newCover)
                        )
                    }
                } else {
                    _uiState.update { it.copy(petChangeCover = PetActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(petChangeCover = PetActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun deletePet(authToken: String, petId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(petDelete = PetActionUIState.Loading) }
            try {
                val response = repository.deletePet(authToken, petId)
                if (response.status == "success") {
                    _uiState.update { it.copy(petDelete = PetActionUIState.Success(response.message)) }
                } else {
                    _uiState.update { it.copy(petDelete = PetActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(petDelete = PetActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun putUserMe(authToken: String, name: String, username: String, about: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChange = PetActionUIState.Loading) }
            try {
                val response = repository.putUserMe(authToken, RequestUserChange(name, username, about))
                if (response.status == "success") {
                    _uiState.update { it.copy(profileChange = PetActionUIState.Success(response.message)) }
                } else {
                    _uiState.update { it.copy(profileChange = PetActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(profileChange = PetActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun putUserMePassword(authToken: String, oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangePassword = PetActionUIState.Loading) }
            try {
                val response = repository.putUserMePassword(authToken, RequestUserChangePassword(oldPassword, newPassword))
                if (response.status == "success") {
                    _uiState.update { it.copy(profileChangePassword = PetActionUIState.Success(response.message)) }
                } else {
                    _uiState.update { it.copy(profileChangePassword = PetActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(profileChangePassword = PetActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun putUserMePhoto(authToken: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangePhoto = PetActionUIState.Loading) }
            try {
                val response = repository.putUserMePhoto(authToken, file)
                if (response.status == "success") {
                    _uiState.update { it.copy(profileChangePhoto = PetActionUIState.Success(response.message)) }
                } else {
                    _uiState.update { it.copy(profileChangePhoto = PetActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(profileChangePhoto = PetActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun resetProfileActions() {
        _uiState.update {
            it.copy(
                profileChange = PetActionUIState.Idle,
                profileChangePassword = PetActionUIState.Idle,
                profileChangePhoto = PetActionUIState.Idle
            )
        }
    }

    fun resetPetActions() {
        _uiState.update {
            it.copy(
                petAdd = PetActionUIState.Idle,
                petChange = PetActionUIState.Idle,
                petDelete = PetActionUIState.Idle,
                petChangeCover = PetActionUIState.Idle
            )
        }
    }
}

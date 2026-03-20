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

// Note: State interfaces (ProfileUIState, PetsUIState, etc.) are now shared and located in PetUIState.kt

@HiltViewModel
@Keep
class EventViewModel @Inject constructor(
    private val repository: IPetApiRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStatePet())
    val uiState = _uiState.asStateFlow()

    private var currentPage = 1
    private var isLastPage = false
    private var currentStatus: String? = null
    private var currentListingType: String? = null
    private val currentEventsList = mutableListOf<ResponsePetData>()
    private var isFetching = false

    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.getUserMe(authToken)
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") ProfileUIState.Success(response.data!!.user)
                        else ProfileUIState.Error(response.message)
                    },
                    onFailure = { error -> ProfileUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(profile = tmpState)
            }
        }
    }

    fun resetAndGetAllEvents(
        authToken: String,
        search: String? = null,
        status: String? = null,
        listingType: String? = null
    ) {
        isFetching = false
        currentPage = 1
        isLastPage = false
        currentStatus = status
        currentListingType = listingType
        currentEventsList.clear()
        getAllEvents(authToken, search, currentStatus, currentListingType)
    }

    fun getAllEvents(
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

            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.getPets(authToken, search, currentPage, 10, status, listingType)
                }.fold(
                    onSuccess = { response ->
                        isFetching = false
                        if (response.status == "success") {
                            val newEvents = response.data?.pets ?: emptyList()
                            if (newEvents.size < 10) isLastPage = true
                            val uniqueEvents = newEvents.filter { newEvent ->
                                currentEventsList.none { it.id == newEvent.id }
                            }
                            currentEventsList.addAll(uniqueEvents)
                            currentPage++
                            PetsUIState.Success(currentEventsList.toList())
                        } else {
                            PetsUIState.Error(response.message)
                        }
                    },
                    onFailure = { error ->
                        isFetching = false
                        PetsUIState.Error(error.message ?: "Unknown error")
                    }
                )
                state.copy(pets = tmpState)
            }
        }
    }

    fun getEventStats(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(stats = StatsUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.getPetStats(authToken)
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") StatsUIState.Success(response.data!!.stats)
                        else StatsUIState.Error(response.message)
                    },
                    onFailure = { error -> StatsUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(stats = tmpState)
            }
        }
    }

    fun postEvent(
        authToken: String,
        title: String, description: String, status: String,
        species: String, breed: String, age: String,
        price: String, location: String, listingType: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(petAdd = PetActionUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.postPet(
                        authToken = authToken,
                        RequestPet(title, description, status, species, breed, age, price, location, listingType)
                    )
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetActionUIState.Success(response.message)
                        else PetActionUIState.Error(response.message)
                    },
                    onFailure = { error -> PetActionUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(petAdd = tmpState)
            }
        }
    }

    fun getEventById(authToken: String, eventId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(pet = PetUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.getPetById(authToken, eventId)
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetUIState.Success(response.data!!.pet)
                        else PetUIState.Error(response.message)
                    },
                    onFailure = { error -> PetUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(pet = tmpState)
            }
        }
    }

    fun putEvent(
        authToken: String, eventId: String,
        title: String, description: String, status: String,
        species: String, breed: String, age: String,
        price: String, location: String, listingType: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(petChange = PetActionUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.putPet(
                        authToken = authToken, petId = eventId,
                        RequestPet(title, description, status, species, breed, age, price, location, listingType)
                    )
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetActionUIState.Success(response.message)
                        else PetActionUIState.Error(response.message)
                    },
                    onFailure = { error -> PetActionUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(petChange = tmpState)
            }
        }
    }

    fun putEventCover(authToken: String, eventId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(petChangeCover = PetActionUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.putPetCover(authToken, eventId, file)
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetActionUIState.Success(response.message)
                        else PetActionUIState.Error(response.message)
                    },
                    onFailure = { error -> PetActionUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(petChangeCover = tmpState)
            }
        }
    }

    fun deleteEvent(authToken: String, eventId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(petDelete = PetActionUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.deletePet(authToken, eventId)
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetActionUIState.Success(response.message)
                        else PetActionUIState.Error(response.message)
                    },
                    onFailure = { error -> PetActionUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(petDelete = tmpState)
            }
        }
    }

    fun putUserMe(authToken: String, name: String, username: String, about: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChange = PetActionUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.putUserMe(authToken, RequestUserChange(name, username, about))
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetActionUIState.Success(response.message)
                        else PetActionUIState.Error(response.message)
                    },
                    onFailure = { error -> PetActionUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(profileChange = tmpState)
            }
        }
    }

    fun putUserMePassword(authToken: String, oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangePassword = PetActionUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.putUserMePassword(authToken, RequestUserChangePassword(oldPassword, newPassword))
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetActionUIState.Success(response.message)
                        else PetActionUIState.Error(response.message)
                    },
                    onFailure = { error -> PetActionUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(profileChangePassword = tmpState)
            }
        }
    }

    fun putUserMePhoto(authToken: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangePhoto = PetActionUIState.Loading) }
            _uiState.update { state ->
                val tmpState = runCatching {
                    repository.putUserMePhoto(authToken, file)
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") PetActionUIState.Success(response.message)
                        else PetActionUIState.Error(response.message)
                    },
                    onFailure = { error -> PetActionUIState.Error(error.message ?: "Unknown error") }
                )
                state.copy(profileChangePhoto = tmpState)
            }
        }
    }
}

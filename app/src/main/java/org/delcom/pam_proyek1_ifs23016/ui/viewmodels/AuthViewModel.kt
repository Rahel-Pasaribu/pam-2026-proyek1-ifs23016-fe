package org.delcom.pam_proyek1_ifs23016.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestAuthLogin
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestAuthLogout
import org.delcom.pam_proyek1_ifs23016.network.pet.data.RequestAuthRegister
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseAuthLogin
import org.delcom.pam_proyek1_ifs23016.network.pet.service.IPetApiRepository
import org.delcom.pam_proyek1_ifs23016.prefs.AuthTokenPref
import javax.inject.Inject

@HiltViewModel
@Keep
class AuthViewModel @Inject constructor(
    private val repository: IPetApiRepository,
    private val authTokenPref: AuthTokenPref
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateAuth())
    val uiState = _uiState.asStateFlow()

    init {
        checkInitialAuth()
    }

    private fun checkInitialAuth() {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            val token = authTokenPref.getAuthToken().firstOrNull()
            if (token.isNullOrEmpty()) {
                _uiState.update { it.copy(auth = AuthUIState.Idle) }
            } else {
                val refresh = authTokenPref.getRefreshToken().firstOrNull() ?: ""
                val userId = authTokenPref.getUserId().firstOrNull() ?: ""
                _uiState.update { it.copy(auth = AuthUIState.Success(ResponseAuthLogin(userId = userId, authToken = token, refreshToken = refresh))) }
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            try {
                val response = repository.postLogin(RequestAuthLogin(username, password))
                if (response.status == "success" && response.data != null) {
                    authTokenPref.saveTokens(
                        authToken = response.data.authToken,
                        refreshToken = response.data.refreshToken,
                        userId = response.data.userId
                    )
                    _uiState.update { it.copy(auth = AuthUIState.Success(response.data)) }
                } else {
                    _uiState.update { it.copy(auth = AuthUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(auth = AuthUIState.Error("Gagal terhubung ke server")) }
            }
        }
    }

    fun register(name: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authRegister = AuthActionUIState.Loading) }
            try {
                val response = repository.postRegister(RequestAuthRegister(name, username, password))
                if (response.status == "success") {
                    _uiState.update { it.copy(authRegister = AuthActionUIState.Success(response.message)) }
                } else {
                    _uiState.update { it.copy(authRegister = AuthActionUIState.Error(response.message)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(authRegister = AuthActionUIState.Error("Registrasi gagal: Periksa koneksi")) }
            }
        }
    }

    fun logout(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLogout = AuthLogoutUIState.Loading) }
            authTokenPref.clearAllTokens()
            try {
                if (authToken.isNotEmpty()) {
                    repository.postLogout(RequestAuthLogout(authToken))
                }
            } catch (e: Exception) { /* ignore */ }
            _uiState.update { it.copy(authLogout = AuthLogoutUIState.Success("Logged out"), auth = AuthUIState.Idle) }
        }
    }

    fun forceLogout() {
        viewModelScope.launch {
            authTokenPref.clearAllTokens()
            _uiState.update { it.copy(auth = AuthUIState.Idle) }
        }
    }

    fun resetAndClearAll() {
        viewModelScope.launch {
            authTokenPref.clearAllTokens()
            _uiState.update { UIStateAuth(auth = AuthUIState.Idle) }
        }
    }
}

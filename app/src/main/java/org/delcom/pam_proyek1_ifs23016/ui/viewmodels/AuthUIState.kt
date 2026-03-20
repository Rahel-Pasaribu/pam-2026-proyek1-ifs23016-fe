package org.delcom.pam_proyek1_ifs23016.ui.viewmodels

import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseAuthLogin

sealed interface AuthUIState {
    data class Success(val data: ResponseAuthLogin) : AuthUIState
    data class Error(val message: String) : AuthUIState
    object Loading : AuthUIState
    object Idle : AuthUIState
}

sealed interface AuthActionUIState {
    data class Success(val message: String) : AuthActionUIState
    data class Error(val message: String) : AuthActionUIState
    object Loading : AuthActionUIState
    object Idle : AuthActionUIState
}

sealed interface AuthLogoutUIState {
    data class Success(val message: String) : AuthLogoutUIState
    data class Error(val message: String) : AuthLogoutUIState
    object Loading : AuthLogoutUIState
    object Idle : AuthLogoutUIState
}

data class UIStateAuth(
    // UBAH KE IDLE: Agar aplikasi tidak langsung loading saat baru dibuka
    val auth: AuthUIState = AuthUIState.Idle,
    val authRegister: AuthActionUIState = AuthActionUIState.Idle,
    val authLogout: AuthLogoutUIState = AuthLogoutUIState.Idle,
    val authRefreshToken: AuthActionUIState = AuthActionUIState.Idle,
)

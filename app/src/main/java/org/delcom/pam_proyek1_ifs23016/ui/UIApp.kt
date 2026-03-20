package org.delcom.pam_proyek1_ifs23016.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.delcom.pam_proyek1_ifs23016.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23016.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23016.ui.components.CustomSnackbar
import org.delcom.pam_proyek1_ifs23016.ui.components.LoadingUI
import org.delcom.pam_proyek1_ifs23016.ui.screens.HomeScreen
import org.delcom.pam_proyek1_ifs23016.ui.screens.ProfileScreen
import org.delcom.pam_proyek1_ifs23016.ui.screens.auth.AuthLoginScreen
import org.delcom.pam_proyek1_ifs23016.ui.screens.auth.AuthRegisterScreen
import org.delcom.pam_proyek1_ifs23016.ui.screens.pet.*
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.AuthUIState
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.AuthViewModel
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.PetViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun UIApp(
    navController: NavHostController = rememberNavController(),
    petViewModel: PetViewModel,
    authViewModel: AuthViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uiStateAuth by authViewModel.uiState.collectAsState()

    LaunchedEffect(uiStateAuth.auth) {
        when (val auth = uiStateAuth.auth) {
            is AuthUIState.Success -> {
                val currentRoute = navController.currentDestination?.route
                if (currentRoute == ConstHelper.RouteNames.AuthLogin.path || 
                    currentRoute == ConstHelper.RouteNames.AuthRegister.path ||
                    currentRoute == null) {
                    navController.navigate(ConstHelper.RouteNames.Home.path) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            is AuthUIState.Idle -> {
                val currentRoute = navController.currentDestination?.route
                if (currentRoute != null && 
                    currentRoute != ConstHelper.RouteNames.AuthLogin.path && 
                    currentRoute != ConstHelper.RouteNames.AuthRegister.path) {
                    navController.navigate(ConstHelper.RouteNames.AuthLogin.path) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) { snackbarData ->
            CustomSnackbar(snackbarData, onDismiss = { snackbarHostState.currentSnackbarData?.dismiss() })
        } },
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = ConstHelper.RouteNames.AuthLogin.path,
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
        ) {
            composable(route = ConstHelper.RouteNames.AuthLogin.path) {
                AuthLoginScreen(navController = navController, snackbarHost = snackbarHostState, authViewModel = authViewModel)
            }
            composable(route = ConstHelper.RouteNames.AuthRegister.path) {
                AuthRegisterScreen(navController = navController, snackbarHost = snackbarHostState, authViewModel = authViewModel)
            }
            composable(route = ConstHelper.RouteNames.Home.path) {
                HomeScreen(navController = navController, authViewModel = authViewModel, petViewModel = petViewModel)
            }
            composable(route = ConstHelper.RouteNames.Profile.path) {
                ProfileScreen(navController = navController, authViewModel = authViewModel, petViewModel = petViewModel)
            }
            composable(route = ConstHelper.RouteNames.Pets.path) {
                PetListScreen(navController = navController, authViewModel = authViewModel, petViewModel = petViewModel)
            }
            composable(route = ConstHelper.RouteNames.PetsSearch.path) {
                PetSearchScreen(navController = navController)
            }
            composable(route = ConstHelper.RouteNames.DogBreeds.path) {
                DogBreedScreen(navController = navController)
            }
            composable(route = ConstHelper.RouteNames.DogGallery.path) {
                DogGalleryScreen(navController = navController)
            }
            composable(
                route = ConstHelper.RouteNames.PetsDetail.path,
                arguments = listOf(navArgument("petId") { type = NavType.StringType })
            ) { backStackEntry ->
                PetDetailScreen(
                    navController = navController, snackbarHost = snackbarHostState,
                    authViewModel = authViewModel, petViewModel = petViewModel,
                    petId = backStackEntry.arguments?.getString("petId") ?: ""
                )
            }
            composable(route = ConstHelper.RouteNames.PetsAdd.path) {
                PetAddScreen(navController = navController, authViewModel = authViewModel, petViewModel = petViewModel, snackbarHost = snackbarHostState)
            }
            // TAMBAHKAN RUTE EDIT DI SINI
            composable(
                route = ConstHelper.RouteNames.PetsEdit.path,
                arguments = listOf(navArgument("petId") { type = NavType.StringType })
            ) { backStackEntry ->
                PetEditScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    petViewModel = petViewModel,
                    petId = backStackEntry.arguments?.getString("petId") ?: ""
                )
            }
        }
    }
}

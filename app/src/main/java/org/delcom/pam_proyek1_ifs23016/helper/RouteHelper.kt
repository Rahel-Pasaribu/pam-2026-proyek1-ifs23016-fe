package org.delcom.pam_proyek1_ifs23016.helper

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

object RouteHelper {
    fun to(
        navController: NavHostController,
        destination: String,
        removeBackStack: Boolean = false,
        popUpTo: String? = null,
    ) {
        if (removeBackStack) {
            navController.navigate(destination) {
                if(popUpTo == null){
                    // Gunakan findStartDestination agar navigasi BottomNav lebih stabil
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = (destination == ConstHelper.RouteNames.AuthLogin.path)
                    }
                }else{
                    popUpTo(popUpTo) { inclusive = true }
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(destination) {
                // Untuk menu utama, pastikan tidak menumpuk stack
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun back(
        navController: NavHostController,
    ) {
        navController.popBackStack()
    }
}

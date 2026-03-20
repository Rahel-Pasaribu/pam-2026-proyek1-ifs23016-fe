package org.delcom.pam_proyek1_ifs23016.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.delcom.pam_proyek1_ifs23016.R
import org.delcom.pam_proyek1_ifs23016.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23016.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23016.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23016.ui.components.LoadingUI
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.AuthUIState
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.AuthViewModel

@Composable
fun AuthLoginScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
) {
    var isProcessLogin by remember { mutableStateOf(false) }
    val uiStateAuth by authViewModel.uiState.collectAsState()

    val onLogin: (username: String, password: String) -> Unit = { username, password ->
        if (!isProcessLogin) {
            if (username.isEmpty() || password.isEmpty()) {
                CoroutineScope(Dispatchers.Main).launch {
                    SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Data tidak boleh kosong")
                }
            } else {
                isProcessLogin = true
                authViewModel.login(username, password)
            }
        }
    }

    LaunchedEffect(uiStateAuth.auth) {
        val auth = uiStateAuth.auth
        if (auth is AuthUIState.Success) {
            isProcessLogin = false
            navController.navigate(ConstHelper.RouteNames.Home.path) {
                popUpTo(0) { inclusive = true }
            }
        } else if (auth is AuthUIState.Error) {
            // PERBAIKAN: isProcessLogin langsung diset false agar spinner hilang
            isProcessLogin = false
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, auth.message)
        }
    }

    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        if (isProcessLogin) {
            LoadingUI()
        } else {
            AuthLoginUI(navController = navController, onLogin = onLogin)
        }
    }
}

@Composable
private fun AuthLoginUI(navController: NavHostController, onLogin: (String, String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    val passwordFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(40.dp))
        Image(painter = painterResource(id = R.drawable.img_logo), contentDescription = null, modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Text("Selamat Datang", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Masuk ke akun Anda", color = Color.Gray)
        Spacer(modifier = Modifier.height(40.dp))
        
        OutlinedTextField(
            value = username, onValueChange = { username = it },
            label = { Text("Username") }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() })
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") }, modifier = Modifier.fillMaxWidth().focusRequester(passwordFocus),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onLogin(username, password) })
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onLogin(username, password) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.AuthRegister.path) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Register")
        }
    }
}

package org.delcom.pam_proyek1_ifs23016.ui.screens.auth

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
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
import org.delcom.pam_proyek1_ifs23016.ui.theme.DelcomTheme
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.AuthActionUIState
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthRegisterScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
) {
    var isProcessRegister by remember { mutableStateOf(false) }
    val uiStateAuth by authViewModel.uiState.collectAsState()

    val onRegister: (String, String, String) -> Unit = { name, username, password ->
        if (!isProcessRegister) {
            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                CoroutineScope(Dispatchers.Main).launch {
                    SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Tidak boleh ada data yang kosong")
                }
            } else {
                isProcessRegister = true
                authViewModel.register(name, username, password)
            }
        }
    }

    LaunchedEffect(uiStateAuth.authRegister) {
        val state = uiStateAuth.authRegister
        if (state is AuthActionUIState.Success) {
            isProcessRegister = false
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        } else if (state is AuthActionUIState.Error && isProcessRegister) {
            SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
            isProcessRegister = false
        }
    }

    Scaffold { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isProcessRegister) {
                LoadingUI()
            } else {
                AuthRegisterUI(onRegister = onRegister)
            }
        }
    }
}

@Composable
private fun AuthRegisterUI(onRegister: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }
    val usernameFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(40.dp))
        Image(painter = painterResource(id = R.drawable.img_logo), contentDescription = null, modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Text("Buat Akun", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Lengkapi data diri Anda", color = Color.Gray)
        Spacer(modifier = Modifier.height(40.dp))
        
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth().focusRequester(nameFocus), shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { usernameFocus.requestFocus() }))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth().focusRequester(usernameFocus), shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() }))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth().focusRequester(passwordFocus), shape = RoundedCornerShape(12.dp), visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) { Icon(imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null) } }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onRegister(name, username, password) }))
        
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { onRegister(name, username, password) }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp)) { Text("Daftar Sekarang", fontWeight = FontWeight.Bold) }
    }
}

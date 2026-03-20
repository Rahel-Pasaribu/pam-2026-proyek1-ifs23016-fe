package org.delcom.pam_proyek1_ifs23016.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.delcom.pam_proyek1_ifs23016.R
import org.delcom.pam_proyek1_ifs23016.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23016.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23016.helper.ToolsHelper
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponseUserData
import org.delcom.pam_proyek1_ifs23016.ui.components.BottomNavComponent
import org.delcom.pam_proyek1_ifs23016.ui.components.LoadingUI
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.*
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProfileScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    petViewModel: PetViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStatePet by petViewModel.uiState.collectAsState()

    val context = LocalContext.current
    var authToken by remember { mutableStateOf<String?>(null) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showEditPasswordDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            val filePart = getMultipartFromUri(context, it)
            if (filePart != null && authToken != null) {
                petViewModel.putUserMePhoto(authToken!!, filePart)
            }
        }
    }

    LaunchedEffect(uiStateAuth.auth) {
        when (val auth = uiStateAuth.auth) {
            is AuthUIState.Success -> {
                authToken = auth.data.authToken
                if (uiStatePet.profile is ProfileUIState.Idle) {
                    petViewModel.getProfile(auth.data.authToken)
                }
            }
            is AuthUIState.Error, is AuthUIState.Idle -> {
                RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            }
            else -> Unit
        }
    }

    // OTOMATIS LOGOUT JIKA TOKEN TIDAK VALID
    LaunchedEffect(uiStatePet.profile) {
        val state = uiStatePet.profile
        if (state is ProfileUIState.Error && state.message.contains("Token tidak valid", true)) {
            authViewModel.forceLogout()
        }
    }

    LaunchedEffect(uiStatePet.profileChange, uiStatePet.profileChangePassword, uiStatePet.profileChangePhoto) {
        val states = listOf(uiStatePet.profileChange, uiStatePet.profileChangePassword, uiStatePet.profileChangePhoto)
        if (states.any { it is PetActionUIState.Success }) {
            Toast.makeText(context, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            petViewModel.resetProfileActions()
            authToken?.let { petViewModel.getProfile(it) }
        } else if (states.any { it is PetActionUIState.Error }) {
            val error = states.filterIsInstance<PetActionUIState.Error>().firstOrNull()
            Toast.makeText(context, error?.message ?: "Gagal memperbarui", Toast.LENGTH_SHORT).show()
            petViewModel.resetProfileActions()
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout is AuthLogoutUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    val isInitialLoading = uiStateAuth.auth is AuthUIState.Loading ||
            (uiStatePet.profile is ProfileUIState.Idle && uiStateAuth.auth is AuthUIState.Success) ||
            uiStatePet.profile is ProfileUIState.Loading

    if (isInitialLoading) {
        LoadingUI()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F5))
    ) {
        Surface(color = Color(0xFFFFE0B2)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200))
                IconButton(onClick = { authToken?.let { authViewModel.logout(it) } }) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color(0xFF3E1200))
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (val profileState = uiStatePet.profile) {
                is ProfileUIState.Success -> {
                    ProfileUI(
                        profile = profileState.data,
                        onEditPhotoClick = {
                            photoPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onEditProfileClick = { showEditProfileDialog = true },
                        onEditPasswordClick = { showEditPasswordDialog = true }
                    )
                }
                is ProfileUIState.Error -> {
                    ErrorProfileUI(message = profileState.message) {
                        authToken?.let { petViewModel.getProfile(it) }
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFFF6D00))
                    }
                }
            }
        }
        BottomNavComponent(navController = navController)
    }

    if (showEditProfileDialog && uiStatePet.profile is ProfileUIState.Success) {
        val currentProfile = (uiStatePet.profile as ProfileUIState.Success).data
        EditProfileDialog(
            initialName = currentProfile.name,
            initialUsername = currentProfile.username,
            initialAbout = currentProfile.about ?: "",
            onDismiss = { showEditProfileDialog = false },
            onConfirm = { name, user, about ->
                petViewModel.putUserMe(authToken ?: "", name, user, about)
                showEditProfileDialog = false
            }
        )
    }

    if (showEditPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showEditPasswordDialog = false },
            onConfirm = { old, new ->
                petViewModel.putUserMePassword(authToken ?: "", old, new)
                showEditPasswordDialog = false
            }
        )
    }
}

@Composable
fun ErrorProfileUI(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, color = Color.Red, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Coba Lagi")
        }
    }
}

@Composable
fun ProfileUI(
    profile: ResponseUserData,
    onEditPhotoClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onEditPasswordClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Box(contentAlignment = Alignment.BottomEnd) {
            AsyncImage(
                model = ToolsHelper.getUserImage(profile.id) + "?t=${System.currentTimeMillis()}",
                contentDescription = "Photo",
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color(0xFFFF6D00), CircleShape)
                    .clickable { onEditPhotoClick() },
                contentScale = ContentScale.Crop
            )
            IconButton(
                onClick = onEditPhotoClick,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF6D00))
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = profile.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200))
        Text(text = "@${profile.username}", fontSize = 16.sp, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onEditProfileClick, 
            modifier = Modifier.fillMaxWidth(0.8f).height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Person, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Edit Profile", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedButton(
            onClick = onEditPasswordClick, 
            modifier = Modifier.fillMaxWidth(0.8f).height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF3E1200)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
        ) {
            Icon(Icons.Default.Lock, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Change Password", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EditProfileDialog(
    initialName: String,
    initialUsername: String,
    initialAbout: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var user by remember { mutableStateOf(initialUsername) }
    var about by remember { mutableStateOf(initialAbout) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama") })
                OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("Username") })
                OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text("Tentang") }, minLines = 3)
            }
        },
        confirmButton = { Button(onClick = { onConfirm(name, user, about) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Kata Sandi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = old,
                    onValueChange = { old = it },
                    label = { Text("Sandi Lama") },
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = new,
                    onValueChange = { new = it },
                    label = { Text("Sandi Baru") },
                    visualTransformation = PasswordVisualTransformation()
                )
            }
        },
        confirmButton = { Button(onClick = { onConfirm(old, new) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))) { Text("Ubah") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

fun getMultipartFromUri(context: Context, uri: Uri): MultipartBody.Part? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val tempFile = File.createTempFile("profile_", ".jpg", context.cacheDir)
        val outputStream = FileOutputStream(tempFile)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        val reqFile = tempFile.asRequestBody("image/*".toMediaTypeOrNull())
        MultipartBody.Part.createFormData("file", tempFile.name, reqFile)
    } catch (e: Exception) {
        null
    }
}

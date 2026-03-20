package org.delcom.pam_proyek1_ifs23016.ui.screens.pet

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_proyek1_ifs23016.R
import org.delcom.pam_proyek1_ifs23016.helper.*
import org.delcom.pam_proyek1_ifs23016.helper.SuspendHelper.SnackBarType
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetData
import org.delcom.pam_proyek1_ifs23016.ui.components.LoadingUI
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.*

@Composable
fun PetDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    petViewModel: PetViewModel,
    petId: String
) {
    val uiStatePet by petViewModel.uiState.collectAsState()
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var pet by remember { mutableStateOf<ResponsePetData?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && pet != null && uiStateAuth.auth is AuthUIState.Success) {
            val authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
            val multipart = ToolsHelper.uriToMultipart(context, uri, "cover")
            petViewModel.putPetCover(authToken, pet!!.id, multipart)
            isLoading = true
        }
    }

    LaunchedEffect(uiStateAuth.auth) {
        val auth = uiStateAuth.auth
        if (auth is AuthUIState.Success) {
            petViewModel.getPetById(auth.data.authToken, petId)
            petViewModel.getProfile(auth.data.authToken)
        } else if (auth is AuthUIState.Idle || auth is AuthUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    LaunchedEffect(uiStatePet.pet) {
        if (uiStatePet.pet is PetUIState.Success) {
            pet = (uiStatePet.pet as PetUIState.Success).data
        }
    }

    LaunchedEffect(uiStatePet.petChangeCover) {
        when (val state = uiStatePet.petChangeCover) {
            is PetActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                isLoading = false
                if (uiStateAuth.auth is AuthUIState.Success) {
                    petViewModel.getPetById((uiStateAuth.auth as AuthUIState.Success).data.authToken, petId)
                }
                petViewModel.resetPetActions()
            }
            is PetActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
                petViewModel.resetPetActions()
            }
            else -> {}
        }
    }

    if (pet == null || isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LoadingUI()
        }
        return
    }

    val loggedInUserId = (uiStateAuth.auth as? AuthUIState.Success)?.data?.userId
    val profileUserId = (uiStatePet.profile as? ProfileUIState.Success)?.data?.id
    val currentUserId = loggedInUserId?.takeIf { it.isNotEmpty() } ?: profileUserId
    val isOwner = currentUserId != null && currentUserId == pet?.userId

    Scaffold(
        bottomBar = {
            BottomActionBar(onAdoptClick = { /* Adopt */ }, onFavoriteClick = { /* Fav */ })
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8F9FA))) {
            PetDetailUI(
                pet = pet!!,
                isOwner = isOwner,
                onBack = { RouteHelper.back(navController) },
                onEdit = {
                    RouteHelper.to(navController, ConstHelper.RouteNames.PetsEdit.path.replace("{petId}", petId))
                },
                onUploadPhoto = { launcher.launch("image/*") }
            )
        }
    }
}

@Composable
fun PetDetailUI(
    pet: ResponsePetData,
    isOwner: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onUploadPhoto: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
            AsyncImage(
                model = ToolsHelper.getPetImage(pet.id, pet.updatedAt),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.img_placeholder)
            )
            IconButton(onClick = onBack, modifier = Modifier.padding(16.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.2f))) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
            }
            
            if (isOwner) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.Edit, null, tint = Color.White)
                }
            }
            
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionBtn(Icons.Default.Phone, Color(0xFF4CAF50))
                ActionBtn(Icons.Default.Email, Color(0xFFFFEB3B))
                
                if (isOwner) {
                    ActionBtn(Icons.Default.Image, Color(0xFFFF9800), onClick = onUploadPhoto)
                    ActionBtn(Icons.Default.EditNote, Color(0xFF2196F3), onClick = onEdit)
                }
                
                ActionBtn(Icons.Default.Share, Color(0xFF1B4965))
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(pet.title ?: "", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4965))
            Text(pet.breed ?: "", fontSize = 16.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailChip("Age", pet.age ?: "", Color(0xFFEDF2FB))
                DetailChip("Type", (pet.listingType ?: "adopsi").replaceFirstChar { it.uppercase() }, Color(0xFFF9E5E5))
                DetailChip("Status", (pet.status ?: "tersedia").replaceFirstChar { it.uppercase() }, Color(0xFFFDF0D5))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Meet ${pet.title ?: ""}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4965))
            Text(pet.description ?: "", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))

            Spacer(modifier = Modifier.height(24.dp))
            Text("Location", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4965))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.Default.LocationOn, null, tint = Color.Red, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(pet.location ?: "", color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ActionBtn(icon: ImageVector, color: Color, onClick: () -> Unit = {}) {
    Surface(
        modifier = Modifier.size(48.dp).clickable { onClick() },
        shape = CircleShape,
        color = color,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = if (color == Color(0xFFFFEB3B)) Color.Black else Color.White, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun DetailChip(label: String, value: String, color: Color) {
    Surface(modifier = Modifier.width(90.dp), shape = RoundedCornerShape(12.dp), color = color) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, color = Color.Gray)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4965), maxLines = 1)
        }
    }
}

@Composable
fun BottomActionBar(onAdoptClick: () -> Unit, onFavoriteClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), color = Color.White, shadowElevation = 16.dp) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(modifier = Modifier.size(56.dp).clickable { onFavoriteClick() }, shape = RoundedCornerShape(16.dp), color = Color(0xFFF25C54)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.FavoriteBorder, null, tint = Color.White) }
            }
            Button(onClick = onAdoptClick, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4965))) {
                Text("Adopt Now", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

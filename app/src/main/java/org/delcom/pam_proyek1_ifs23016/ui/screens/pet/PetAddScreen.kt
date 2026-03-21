package org.delcom.pam_proyek1_ifs23016.ui.screens.pet

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_proyek1_ifs23016.R
import org.delcom.pam_proyek1_ifs23016.helper.*
import org.delcom.pam_proyek1_ifs23016.helper.SuspendHelper.SnackBarType
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetData
import org.delcom.pam_proyek1_ifs23016.ui.components.*
import org.delcom.pam_proyek1_ifs23016.ui.theme.DelcomTheme
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.*

@Composable
fun PetAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    petViewModel: PetViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStatePet by petViewModel.uiState.collectAsState()
    val context = LocalContext.current

    var isLoading by remember { mutableStateOf(false) }
    var tmpPet by remember { mutableStateOf<ResponsePetData?>(null) }
    val authToken = remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        petViewModel.resetPetActions()
    }

    fun onSave(
        title: String, description: String, status: String,
        species: String, breed: String, age: String,
        price: String, location: String, listingType: String,
        imageUri: Uri?
    ) {
        if (authToken.value == null) return
        isLoading = true
        selectedImageUri = imageUri
        tmpPet = ResponsePetData(
            title = title, description = description, status = status,
            species = species, breed = breed, age = age,
            price = price, location = location, listingType = listingType
        )
        petViewModel.postPet(
            authToken = authToken.value!!, title = title, description = description,
            status = status, species = species, breed = breed, age = age,
            price = price, location = location, listingType = listingType
        )
    }

    LaunchedEffect(uiStatePet.petAdd) {
        when (val state = uiStatePet.petAdd) {
            is PetActionUIState.Success -> {
                val petId = state.data
                if (petId != null && selectedImageUri != null) {
                    val multipart = ToolsHelper.uriToMultipart(context, selectedImageUri!!, "cover")
                    if (multipart != null) {
                        petViewModel.putPetCover(authToken.value!!, petId, multipart)
                    } else {
                        SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                        RouteHelper.to(navController, ConstHelper.RouteNames.Pets.path, true)
                        isLoading = false
                    }
                } else {
                    SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                    RouteHelper.to(navController, ConstHelper.RouteNames.Pets.path, true)
                    isLoading = false
                }
            }
            is PetActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    LaunchedEffect(uiStatePet.petChangeCover) {
        when (val state = uiStatePet.petChangeCover) {
            is PetActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, "Berhasil menambahkan hewan dengan foto")
                RouteHelper.to(navController, ConstHelper.RouteNames.Pets.path, true)
                isLoading = false
            }
            is PetActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, "Data tersimpan, tapi gagal mengunggah foto: ${state.message}")
                RouteHelper.to(navController, ConstHelper.RouteNames.Pets.path, true)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Tambah Hewan", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) {
            PetAddUI(tmpPet = tmpPet, onSave = ::onSave)
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun PetAddUI(
    tmpPet: ResponsePetData?,
    onSave: (String, String, String, String, String, String, String, String, String, Uri?) -> Unit
) {
    val alertState = remember { mutableStateOf(AlertState()) }

    var dataTitle by remember { mutableStateOf(tmpPet?.title ?: "") }
    var dataDescription by remember { mutableStateOf(tmpPet?.description ?: "") }
    var dataSpecies by remember { mutableStateOf(tmpPet?.species ?: "") }
    var dataBreed by remember { mutableStateOf(tmpPet?.breed ?: "") }
    var dataAge by remember { mutableStateOf(tmpPet?.age ?: "") }
    var dataPrice by remember { mutableStateOf(tmpPet?.price ?: "") }
    var dataLocation by remember { mutableStateOf(tmpPet?.location ?: "") }
    var dataStatus by remember { mutableStateOf(tmpPet?.status ?: "tersedia") }
    var dataListingType by remember { mutableStateOf(tmpPet?.listingType ?: "adopsi") }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Image Picker
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { launcher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(48.dp))
                    Text("Pilih Foto Hewan", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        OutlinedTextField(
            value = dataTitle, onValueChange = { dataTitle = it },
            label = { Text("Nama Hewan") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = dataSpecies, onValueChange = { dataSpecies = it },
            label = { Text("Jenis Hewan") },
            placeholder = { Text("Contoh: Kucing, Anjing, Kelinci") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = dataBreed, onValueChange = { dataBreed = it },
            label = { Text("Ras / Jenis") },
            placeholder = { Text("Contoh: Persian, Golden Retriever") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = dataAge, onValueChange = { dataAge = it },
            label = { Text("Usia") },
            placeholder = { Text("Contoh: 3 bulan, 1 tahun") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = dataPrice, onValueChange = { dataPrice = it },
            label = { Text("Harga (0 = Gratis/Adopsi)") },
            placeholder = { Text("Contoh: 0, 500000") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = dataLocation, onValueChange = { dataLocation = it },
            label = { Text("Lokasi") },
            placeholder = { Text("Contoh: Jakarta Selatan") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = dataDescription, onValueChange = { dataDescription = it },
            label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth().height(100.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
            maxLines = 5, minLines = 3
        )

        // Tipe Listing
        Text(text = "Tipe Listing", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf("adopsi" to "Adopsi", "jual" to "Jual").forEach { (key, label) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { dataListingType = key }) {
                    RadioButton(selected = (dataListingType == key), onClick = { dataListingType = key })
                    Text(text = label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Status
        Text(text = "Status Hewan", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("tersedia" to "Tersedia", "diadopsi" to "Diadopsi", "terjual" to "Terjual").forEach { (key, label) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { dataStatus = key }) {
                    RadioButton(selected = (dataStatus == key), onClick = { dataStatus = key })
                    Text(text = label, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if (dataTitle.isBlank() || dataSpecies.isBlank() || dataBreed.isBlank() ||
                    dataAge.isBlank() || dataPrice.isBlank() || dataLocation.isBlank() || dataDescription.isBlank()
                ) {
                    AlertHelper.show(alertState, AlertType.ERROR, "Semua data wajib diisi!")
                    return@FloatingActionButton
                }
                onSave(dataTitle, dataDescription, dataStatus, dataSpecies, dataBreed, dataAge, dataPrice, dataLocation, dataListingType, selectedImageUri)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = "Simpan")
        }
    }

    if (alertState.value.isVisible) {
        AlertDialog(
            onDismissRequest = { AlertHelper.dismiss(alertState) },
            title = { Text(alertState.value.type.title) },
            text = { Text(alertState.value.message) },
            confirmButton = { TextButton(onClick = { AlertHelper.dismiss(alertState) }) { Text("OK") } }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPetAddUI() {}

@Preview(showBackground = true, name = "Dark Mode", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewPetAddUIDark() {
    DelcomTheme(darkTheme = true) {
        PetAddUI(tmpPet = null, onSave = { _, _, _, _, _, _, _, _, _, _ -> })
    }
}

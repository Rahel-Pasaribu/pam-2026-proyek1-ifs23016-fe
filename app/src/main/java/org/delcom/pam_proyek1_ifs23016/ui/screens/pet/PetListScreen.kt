package org.delcom.pam_proyek1_ifs23016.ui.screens.pet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_proyek1_ifs23016.R
import org.delcom.pam_proyek1_ifs23016.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23016.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23016.helper.ToolsHelper
import org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetData
import org.delcom.pam_proyek1_ifs23016.ui.components.BottomNavComponent
import org.delcom.pam_proyek1_ifs23016.ui.components.LoadingUI
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetListScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    petViewModel: PetViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStatePet by petViewModel.uiState.collectAsState()

    // State untuk kategori dan ukuran (Size: All, Species: Dogs/Cats/dst)
    var selectedCategory by remember { mutableStateOf("Dogs") }
    var selectedSize by remember { mutableStateOf("All") }

    LaunchedEffect(uiStateAuth.auth) {
        val auth = uiStateAuth.auth
        if (auth is AuthUIState.Success) {
            petViewModel.resetAndGetAllPets(auth.data.authToken)
        }
    }

    LaunchedEffect(uiStatePet.pets) {
        val state = uiStatePet.pets
        if (state is PetsUIState.Error && state.message.contains("Token tidak valid", true)) {
            authViewModel.forceLogout()
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFFFFE0B2),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Pet Adoption &", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3E1200))
                            Text("Marketplace", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3E1200))
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = { /* Filter */ }) {
                                Icon(Icons.Default.FilterList, null, tint = Color(0xFF3E1200), modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Baris Kategori Hewan
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(listOf("Dogs", "Cats", "Birds", "Rabbits")) { category ->
                            FilterChipItem(
                                text = category, 
                                isSelected = category == selectedCategory,
                                onClick = { selectedCategory = category }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Baris Ukuran/Filter Lain
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(listOf("Large", "Small", "All")) { size ->
                            FilterChipItem(
                                text = size, 
                                isSelected = size == selectedSize, 
                                bgColor = Color(0xFFB2DFDB), 
                                textColor = Color(0xFF004D40),
                                onClick = { selectedSize = size }
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.PetsAdd.path) },
                containerColor = Color(0xFFFF6D00),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(64.dp)
            ) {
                Icon(Icons.Default.Add, "Add Pet", modifier = Modifier.size(32.dp))
            }
        },
        bottomBar = { BottomNavComponent(navController = navController) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFFFF8F5))) {
            when (val petsState = uiStatePet.pets) {
                is PetsUIState.Loading -> LoadingUI()
                is PetsUIState.Success -> {
                    // Logika Filter: Memetakan kategori UI (English) ke data (Indonesian/English)
                    val filteredPets = remember(selectedCategory, selectedSize, petsState.data) {
                        petsState.data.filter { pet ->
                            val petSpecies = pet.species ?: ""
                            val matchesSpecies = when (selectedCategory) {
                                "Dogs" -> petSpecies.contains("anjing", true) || petSpecies.contains("dog", true)
                                "Cats" -> petSpecies.contains("kucing", true) || petSpecies.contains("cat", true)
                                "Birds" -> petSpecies.contains("burung", true) || petSpecies.contains("bird", true)
                                "Rabbits" -> petSpecies.contains("kelinci", true) || petSpecies.contains("rabbit", true)
                                else -> true
                            }
                            
                            // Jika size "All" dipilih, abaikan filter size. 
                            // Catatan: Karena ResponsePetData belum memiliki field size, filter size lain akan mengembalikan list kosong.
                            val matchesSize = if (selectedSize == "All") true else false
                            
                            matchesSpecies && matchesSize
                        }
                    }

                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Found ${filteredPets.size} results", 
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 100.dp)
                        ) {
                            items(filteredPets) { pet ->
                                PetListItem(pet) { RouteHelper.to(navController, "pets/${pet.id}") }
                            }
                        }
                    }
                }
                is PetsUIState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(petsState.message, color = Color.Red, textAlign = TextAlign.Center, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { 
                                (uiStateAuth.auth as? AuthUIState.Success)?.data?.authToken?.let {
                                    petViewModel.resetAndGetAllPets(it)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Retry", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(
    text: String, 
    isSelected: Boolean, 
    bgColor: Color = Color.White, 
    textColor: Color = Color.Gray,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) (if (bgColor == Color.White) Color(0xFFB2DFDB) else bgColor) else Color.White,
        modifier = Modifier.height(44.dp),
        shadowElevation = if (isSelected) 0.dp else 2.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = text, 
                fontSize = 15.sp, 
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) (if (textColor == Color.Gray) Color(0xFF004D40) else textColor) else Color.Gray
            )
        }
    }
}

@Composable
fun PetListItem(pet: ResponsePetData, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ToolsHelper.getPetImage(pet.id, pet.updatedAt),
                contentDescription = null,
                placeholder = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = pet.title ?: "", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "${pet.species ?: ""} | ${pet.breed ?: ""}", fontSize = 14.sp, color = Color.Gray)
            }
            Surface(
                shape = CircleShape,
                color = Color(0xFFB2DFDB).copy(alpha = 0.3f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Pets, null, modifier = Modifier.size(20.dp), tint = Color(0xFF00796B))
                }
            }
        }
    }
}

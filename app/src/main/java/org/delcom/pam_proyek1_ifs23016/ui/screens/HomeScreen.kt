package org.delcom.pam_proyek1_ifs23016.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import org.delcom.pam_proyek1_ifs23016.ui.components.BottomNavComponent
import org.delcom.pam_proyek1_ifs23016.ui.viewmodels.*

@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    petViewModel: PetViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStatePet by petViewModel.uiState.collectAsState()

    LaunchedEffect(uiStateAuth.auth) {
        val auth = uiStateAuth.auth
        if (auth is AuthUIState.Success) {
            val token = auth.data.authToken
            petViewModel.getPetStats(token)
            petViewModel.resetAndGetAllPets(token)
        }
    }

    // OTOMATIS LOGOUT JIKA TOKEN TIDAK VALID
    LaunchedEffect(uiStatePet.pets, uiStatePet.stats) {
        val states = listOf(uiStatePet.pets, uiStatePet.stats)
        val isUnauthorized = states.any { state ->
            (state is PetsUIState.Error && state.message.contains("Token tidak valid", true)) ||
            (state is StatsUIState.Error && state.message.contains("Token tidak valid", true))
        }
        if (isUnauthorized) {
            authViewModel.forceLogout()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F5))) {
        HomeHeader(onSearchClick = { RouteHelper.to(navController, ConstHelper.RouteNames.PetsSearch.path) })

        Box(modifier = Modifier.weight(1f)) {
            HomeContent(
                navController = navController,
                petsState = uiStatePet.pets,
                onAdoptNowClick = { RouteHelper.to(navController, ConstHelper.RouteNames.PetsSearch.path) },
                onRetry = {
                    (uiStateAuth.auth as? AuthUIState.Success)?.data?.authToken?.let {
                        petViewModel.resetAndGetAllPets(it)
                    }
                }
            )
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HomeHeader(onSearchClick: () -> Unit) {
    Surface(color = Color(0xFFFFE0B2)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Color(0xFFE65100), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Location", fontSize = 10.sp, color = Color.Gray)
                    Text("California, USA", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200))
                }
            }
            IconButton(onClick = onSearchClick) {
                Icon(Icons.Default.Search, null, tint = Color(0xFF3E1200))
            }
        }
    }
}

@Composable
fun HomeContent(
    navController: NavHostController, 
    petsState: PetsUIState, 
    onAdoptNowClick: () -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
        ) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Pets, null, tint = Color(0xFFE65100), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Pet Adoption & Marketplace", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200), textAlign = TextAlign.Center)
                Text("Find your best friend here and the pet's breed, age, size, and gender.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 4.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Search by Category", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200))
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            CategoryIconItem("Dog", Icons.Default.Pets, Color(0xFFFFE0B2)) { RouteHelper.to(navController, ConstHelper.RouteNames.PetsSearch.path) }
            CategoryIconItem("Cat", Icons.Default.ContentCut, Color(0xFFFFE0B2)) { /* Filter */ }
            CategoryIconItem("Rabbit", Icons.Default.HealthAndSafety, Color(0xFFFFE0B2)) { /* Filter */ }
            CategoryIconItem("Bird", Icons.Default.ShoppingBag, Color(0xFFFFE0B2)) { /* Filter */ }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFB2DFDB))) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = Color(0xFF00796B), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("JOIN OUR RESCUE TEAM", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF004D40))
                    Text("Join our rescue team and find your best friend here.", fontSize = 10.sp, color = Color(0xFF00695C))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Nearby Pets", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200))
        Spacer(modifier = Modifier.height(16.dp))

        when (petsState) {
            is PetsUIState.Success -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(petsState.data.take(5)) { pet ->
                        NearbyPetCard(pet) { RouteHelper.to(navController, "pets/${pet.id}") }
                    }
                }
            }
            is PetsUIState.Error -> {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(petsState.message, color = Color.Red, fontSize = 12.sp, textAlign = TextAlign.Center)
                    TextButton(onClick = onRetry) { Text("Coba Lagi") }
                }
            }
            else -> {
                Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFE65100))
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CategoryIconItem(title: String, icon: ImageVector, bgColor: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(modifier = Modifier.size(60.dp).clickable { onClick() }, shape = RoundedCornerShape(12.dp), color = bgColor) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Color(0xFFE65100), modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun NearbyPetCard(pet: org.delcom.pam_proyek1_ifs23016.network.pet.data.ResponsePetData, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(160.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            AsyncImage(model = ToolsHelper.getPetImage(pet.id, pet.updatedAt), contentDescription = null, modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(20.dp)), contentScale = ContentScale.Crop, placeholder = painterResource(R.drawable.img_placeholder))
            Column(modifier = Modifier.padding(12.dp)) {
                Text(pet.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200), maxLines = 1)
                Text(pet.breed, fontSize = 11.sp, color = Color.Gray, maxLines = 1)
            }
        }
    }
}

package org.delcom.pam_proyek1_ifs23016.ui.screens.pet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_proyek1_ifs23016.R
import org.delcom.pam_proyek1_ifs23016.helper.RouteHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DogBreedScreen(navController: NavHostController) {
    // Mock data for breeds
    val breeds = listOf(
        BreedData("Affenpinscher", "Toy", "12-15"),
        BreedData("Afghan Hound", "Hound", "12-18"),
        BreedData("Airedale Terrier", "Terrier", "11-14"),
        BreedData("Akita", "Working", "10-13"),
        BreedData("Alaskan Malamute", "Working", "10-14")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dog Breeds", color = Color(0xFF1B4965), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { RouteHelper.back(navController) }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1B4965))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF1F4F8)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(breeds) { breed ->
                BreedItem(breed = breed, onClick = { /* Navigate to Breed Detail */ })
            }
        }
    }
}

@Composable
fun BreedItem(breed: BreedData, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = null, // Replace with breed image
                contentDescription = breed.name,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = breed.name, fontWeight = FontWeight.Bold, color = Color(0xFF1B4965))
                Text(text = breed.type, fontSize = 12.sp, color = Color.Gray)
                Row {
                    Text(text = "Life span: ", fontSize = 12.sp, color = Color.Gray)
                    Text(text = breed.lifeSpan, fontSize = 12.sp, color = Color(0xFF1B4965))
                }
            }
        }
    }
}

data class BreedData(val name: String, val type: String, val lifeSpan: String)

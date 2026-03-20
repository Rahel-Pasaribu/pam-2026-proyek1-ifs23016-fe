package org.delcom.pam_proyek1_ifs23016.ui.screens.pet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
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

@Composable
fun DogBreedDetailScreen(navController: NavHostController, breedId: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F4F8))
            .verticalScroll(rememberScrollState())
    ) {
        // Image Section
        Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
            AsyncImage(
                model = null,
                contentDescription = "Breed Image",
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            IconButton(
                onClick = { RouteHelper.back(navController) },
                modifier = Modifier.padding(16.dp).align(Alignment.TopStart).clip(CircleShape).background(Color.Black.copy(alpha = 0.3f))
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            // Search icon at bottom right of image
            IconButton(
                onClick = { /* Zoom/Search */ },
                modifier = Modifier.padding(16.dp).align(Alignment.BottomEnd).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF25C54)).size(32.dp)
            ) {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Zoom", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Akita", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1B4965))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Traits Grid
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Type", value = "Working")
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Size", value = "Medium")
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Coat", value = "Puffy double coat")
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Life", value = "10-13 years")
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Weight", value = "65-115 lb")
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Height", value = "23-28\"")
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Family", value = "Northern")
                            BreedTraitItem(modifier = Modifier.weight(1f), label = "Color", value = "White, Brindle, Fawn, Red Fawn, Red, Pinto, Sesame")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bars Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    TraitBar(label = "Playfulness", progress = 3, total = 5)
                    TraitBar(label = "Vocality", progress = 5, total = 5)
                    TraitBar(label = "Heat Sensitivity", progress = 4, total = 5)
                    TraitBar(label = "Training", progress = 3, total = 5)
                    TraitBar(label = "Energy Level", progress = 3, total = 5)
                    TraitBar(label = "Friendliness to Dog", progress = 1, total = 5)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun BreedTraitItem(modifier: Modifier, label: String, value: String) {
    Column(modifier = modifier) {
        Text(text = label, fontWeight = FontWeight.Bold, color = Color(0xFF1B4965), fontSize = 14.sp)
        Text(text = value, color = Color.Gray, fontSize = 13.sp)
    }
}

@Composable
fun TraitBar(label: String, progress: Int, total: Int) {
    Column {
        Text(text = label, color = Color(0xFF1B4965), fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 1..total) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .background(if (i <= progress) Color(0xFFF25C54) else Color(0xFFF25C54).copy(alpha = 0.1f))
                )
            }
        }
    }
}

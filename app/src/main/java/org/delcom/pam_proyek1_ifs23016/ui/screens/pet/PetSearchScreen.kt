package org.delcom.pam_proyek1_ifs23016.ui.screens.pet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import org.delcom.pam_proyek1_ifs23016.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23016.helper.RouteHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetSearchScreen(navController: NavHostController) {
    var location by remember { mutableStateOf("California, USA") }
    var selectedType by remember { mutableStateOf("Dog") }
    var selectedGender by remember { mutableStateOf("Female") }
    var selectedSize by remember { mutableStateOf("Large") }
    var selectedAge by remember { mutableStateOf("Baby") }

    Scaffold(
        topBar = {
            Surface(color = Color(0xFFFFE0B2)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { RouteHelper.back(navController) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color(0xFF3E1200))
                    }
                    Text("Pet Search", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFFFF8F5))
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SearchSectionTitle(title = "Location", isRequired = true)
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFF1F4F8),
                            focusedContainerColor = Color(0xFFF1F4F8),
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        )
                    )

                    SearchSectionTitle(title = "Pet Types", isRequired = true)
                    FilterButtonGroup(
                        options = listOf("Dog", "Cat", "Rabbit", "Bird"),
                        selectedOption = selectedType,
                        onOptionSelected = { selectedType = it },
                        selectedColor = Color(0xFFFF6D00)
                    )

                    SearchSectionTitle(title = "Gender", isOptional = true)
                    FilterButtonGroup(
                        options = listOf("Male", "Female"),
                        selectedOption = selectedGender,
                        onOptionSelected = { selectedGender = it },
                        selectedColor = Color(0xFF00897B)
                    )

                    SearchSectionTitle(title = "Size", isOptional = true)
                    FilterButtonGroup(
                        options = listOf("Small", "Medium", "Large"),
                        selectedOption = selectedSize,
                        onOptionSelected = { selectedSize = it },
                        selectedColor = Color(0xFFFFA000)
                    )

                    SearchSectionTitle(title = "Age", isOptional = true)
                    FilterButtonGroup(
                        options = listOf("Baby", "Young", "Adult", "Senior"),
                        selectedOption = selectedAge,
                        onOptionSelected = { selectedAge = it },
                        selectedColor = Color(0xFFFF6D00)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.Pets.path) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
                    ) {
                        Text("SEARCH NOW", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchSectionTitle(title: String, isRequired: Boolean = false, isOptional: Boolean = false) {
    Row(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)) {
        Text(text = title, fontWeight = FontWeight.Bold, color = Color(0xFF3E1200), fontSize = 14.sp)
        if (isRequired) Text(text = " *", color = Color.Red)
        if (isOptional) Text(text = " (Optional)", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun FilterButtonGroup(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    selectedColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) selectedColor else Color(0xFFF1F4F8))
                    .clickable { onOptionSelected(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    color = if (isSelected) Color.White else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

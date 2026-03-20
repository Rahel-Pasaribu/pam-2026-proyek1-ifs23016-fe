package org.delcom.pam_proyek1_ifs23016.network.pet.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestPet(
    val title: String,
    val description: String,
    val status: String = "tersedia",
    val species: String,       // Jenis hewan
    val breed: String,         // Ras hewan
    val age: String,           // Usia
    val price: String,         // Harga (0 = gratis/adopsi)
    val location: String,      // Lokasi
    val listingType: String    // "adopsi" atau "jual"
)

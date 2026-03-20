package org.delcom.pam_proyek1_ifs23016.network.pet.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponsePets(
    val pets: List<ResponsePetData>
)

@Serializable
data class ResponsePet(
    val pet: ResponsePetData
)

@Serializable
data class ResponsePetData(
    val id: String = "",
    val userId: String = "",
    val title: String,
    val description: String,

    // Field Pet Adoption & Marketplace
    val status: String = "tersedia",
    val species: String = "",
    val breed: String = "",
    val age: String = "",
    val price: String = "",
    val location: String = "",
    val listingType: String = "adopsi",

    val cover: String? = null,
    val createdAt: String = "",
    var updatedAt: String = ""
)

@Serializable
data class ResponsePetAdd(
    val petId: String
)

@Serializable
data class ResponsePetStats(
    val stats: ResponsePetStatsData
)

@Serializable
data class ResponsePetStatsData(
    val total: Long = 0,
    val available: Long = 0,
    val adopted: Long = 0,
    val sold: Long = 0
)

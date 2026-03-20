package org.delcom.pam_proyek1_ifs23016.helper

class ConstHelper {
    enum class RouteNames(val path: String) {
        AuthLogin(path = "auth/login"),
        AuthRegister(path = "auth/register"),
        Home(path = "home"),
        Profile(path = "profile"),
        Pets(path = "pets"),
        PetsAdd(path = "pets/add"),
        PetsDetail(path = "pets/{petId}"),
        PetsEdit(path = "pets/{petId}/edit"),
        PetsSearch(path = "pets/search"),
        DogBreeds(path = "dog-breeds"),
        DogBreedsDetail(path = "dog-breeds/{breedId}"),
        DogGallery(path = "dog-gallery"),
        OrgDetail(path = "org/{orgId}")
    }
}

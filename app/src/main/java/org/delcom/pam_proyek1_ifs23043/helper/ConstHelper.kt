package org.delcom.pam_proyek1_ifs23043.helper

class ConstHelper {
    enum class RouteNames(val path: String) {
        AuthLogin(path = "auth/login"),
        AuthRegister(path = "auth/register"),

        Home(path = "home"),
        Profile(path = "profile"),

        Recipes(path = "recipes"),
        RecipesAdd(path = "recipes/add"),
        RecipesDetail(path = "recipes/{recipeId}"),
        RecipesEdit(path = "recipes/{recipeId}/edit"),
    }
}

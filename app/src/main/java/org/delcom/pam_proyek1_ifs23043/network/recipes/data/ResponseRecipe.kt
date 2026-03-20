package org.delcom.pam_proyek1_ifs23043.network.recipes.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseRecipes(
    val recipes: List<ResponseRecipeData>
)

@Serializable
data class ResponseRecipe(
    val recipe: ResponseRecipeData
)

@Serializable
data class ResponseRecipeData(
    val id: String = "",
    val userId: String = "",
    val title: String,
    val description: String,
    val ingredients: String = "",
    val steps: String = "",
    val category: String? = "makanan",
    val difficulty: String? = "mudah",
    val cookingTime: Int = 0,
    val servings: Int = 1,
    val cover: String? = null,
    val createdAt: String = "",
    var updatedAt: String = ""
)

@Serializable
data class ResponseRecipeAdd(
    val recipeId: String
)

@Serializable
data class ResponseRecipeStats(
    val total: Long = 0,
    val makanan: Long = 0,
    val minuman: Long = 0,
    val snack: Long = 0,
    val dessert: Long = 0,
)

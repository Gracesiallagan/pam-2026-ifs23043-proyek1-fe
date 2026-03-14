package org.delcom.pam_proyek1_ifs23043.network.recipes.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestRecipe(
    val title: String,
    val description: String,
    val ingredients: String,
    val steps: String,
    val category: String = "makanan",
    val difficulty: String = "mudah",
    val cookingTime: Int = 0,
    val servings: Int = 1,
)

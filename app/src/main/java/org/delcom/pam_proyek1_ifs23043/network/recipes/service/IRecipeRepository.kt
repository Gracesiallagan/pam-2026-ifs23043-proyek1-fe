package org.delcom.pam_proyek1_ifs23043.network.recipes.service

import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23043.network.data.ResponseMessage
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestAuthLogin
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestAuthLogout
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestAuthRefreshToken
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestAuthRegister
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestRecipe
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestUserChange
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestUserChangePassword
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseAuthLogin
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseAuthRegister
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipe
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipeAdd
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipeStats
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipes
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseUser

interface IRecipeRepository {
    // Auth
    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    // Users
    suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?>
    suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?>
    suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?>
    suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?>

    // Recipes
    suspend fun getRecipes(authToken: String, search: String? = null, category: String? = null, difficulty: String? = null, page: Int = 1, perPage: Int = 10): ResponseMessage<ResponseRecipes?>
    suspend fun getRecipeStats(authToken: String): ResponseMessage<ResponseRecipeStats?>
    suspend fun postRecipe(authToken: String, request: RequestRecipe): ResponseMessage<ResponseRecipeAdd?>
    suspend fun getRecipeById(authToken: String, recipeId: String): ResponseMessage<ResponseRecipe?>
    suspend fun putRecipe(authToken: String, recipeId: String, request: RequestRecipe): ResponseMessage<String?>
    suspend fun putRecipeCover(authToken: String, recipeId: String, file: MultipartBody.Part): ResponseMessage<String?>
    suspend fun deleteRecipe(authToken: String, recipeId: String): ResponseMessage<String?>
}

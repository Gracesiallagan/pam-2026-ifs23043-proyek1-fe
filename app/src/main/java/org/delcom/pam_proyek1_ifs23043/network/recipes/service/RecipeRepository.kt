package org.delcom.pam_proyek1_ifs23043.network.recipes.service

import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23043.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.*

class RecipeRepository(
    private val apiService: RecipeApiService
) : IRecipeRepository {

    override suspend fun postRegister(request: RequestAuthRegister) =
        SuspendHelper.safeApiCall { apiService.postRegister(request) }

    override suspend fun postLogin(request: RequestAuthLogin) =
        SuspendHelper.safeApiCall { apiService.postLogin(request) }

    override suspend fun postLogout(request: RequestAuthLogout) =
        SuspendHelper.safeApiCall { apiService.postLogout(request) }

    override suspend fun postRefreshToken(request: RequestAuthRefreshToken) =
        SuspendHelper.safeApiCall { apiService.postRefreshToken(request) }

    override suspend fun getUserMe(authToken: String) =
        SuspendHelper.safeApiCall { apiService.getUserMe("Bearer $authToken") }

    override suspend fun putUserMe(authToken: String, request: RequestUserChange) =
        SuspendHelper.safeApiCall { apiService.putUserMe("Bearer $authToken", request) }

    override suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword) =
        SuspendHelper.safeApiCall { apiService.putUserMePassword("Bearer $authToken", request) }

    override suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part) =
        SuspendHelper.safeApiCall { apiService.putUserMePhoto("Bearer $authToken", file) }

    override suspend fun getRecipes(authToken: String, search: String?, category: String?, difficulty: String?, page: Int, perPage: Int) =
        SuspendHelper.safeApiCall { apiService.getRecipes("Bearer $authToken", search, category, difficulty, page, perPage) }

    override suspend fun getRecipeStats(authToken: String) =
        SuspendHelper.safeApiCall { apiService.getRecipeStats("Bearer $authToken") }

    override suspend fun postRecipe(authToken: String, request: RequestRecipe) =
        SuspendHelper.safeApiCall { apiService.postRecipe("Bearer $authToken", request) }

    override suspend fun getRecipeById(authToken: String, recipeId: String) =
        SuspendHelper.safeApiCall { apiService.getRecipeById("Bearer $authToken", recipeId) }

    override suspend fun putRecipe(authToken: String, recipeId: String, request: RequestRecipe) =
        SuspendHelper.safeApiCall { apiService.putRecipe("Bearer $authToken", recipeId, request) }

    override suspend fun putRecipeCover(authToken: String, recipeId: String, file: MultipartBody.Part) =
        SuspendHelper.safeApiCall { apiService.putRecipeCover("Bearer $authToken", recipeId, file) }

    override suspend fun deleteRecipe(authToken: String, recipeId: String) =
        SuspendHelper.safeApiCall { apiService.deleteRecipe("Bearer $authToken", recipeId) }
}

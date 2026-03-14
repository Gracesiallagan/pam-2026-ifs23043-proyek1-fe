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
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeApiService {

    // ----------------------------------
    // Auth
    // ----------------------------------

    @POST("auth/register")
    suspend fun postRegister(@Body request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>

    @POST("auth/login")
    suspend fun postLogin(@Body request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(@Body request: RequestAuthLogout): ResponseMessage<String?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(@Body request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    // ----------------------------------
    // Users
    // ----------------------------------

    @GET("users/me")
    suspend fun getUserMe(@Header("Authorization") authToken: String): ResponseMessage<ResponseUser?>

    @PUT("users/me")
    suspend fun putUserMe(
        @Header("Authorization") authToken: String,
        @Body request: RequestUserChange,
    ): ResponseMessage<String?>

    @PUT("users/me/password")
    suspend fun putUserMePassword(
        @Header("Authorization") authToken: String,
        @Body request: RequestUserChangePassword,
    ): ResponseMessage<String?>

    @Multipart
    @PUT("users/me/photo")
    suspend fun putUserMePhoto(
        @Header("Authorization") authToken: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<String?>

    // ----------------------------------
    // Recipes
    // ----------------------------------

    @GET("recipes")
    suspend fun getRecipes(
        @Header("Authorization") authToken: String,
        @Query("search") search: String? = null,
        @Query("category") category: String? = null,
        @Query("difficulty") difficulty: String? = null,
        @Query("page") page: Int = 1,
        @Query("perPage") perPage: Int = 10,
    ): ResponseMessage<ResponseRecipes?>

    @GET("recipes/stats")
    suspend fun getRecipeStats(
        @Header("Authorization") authToken: String
    ): ResponseMessage<ResponseRecipeStats?>

    @POST("recipes")
    suspend fun postRecipe(
        @Header("Authorization") authToken: String,
        @Body request: RequestRecipe
    ): ResponseMessage<ResponseRecipeAdd?>

    @GET("recipes/{recipeId}")
    suspend fun getRecipeById(
        @Header("Authorization") authToken: String,
        @Path("recipeId") recipeId: String
    ): ResponseMessage<ResponseRecipe?>

    @PUT("recipes/{recipeId}")
    suspend fun putRecipe(
        @Header("Authorization") authToken: String,
        @Path("recipeId") recipeId: String,
        @Body request: RequestRecipe
    ): ResponseMessage<String?>

    @Multipart
    @PUT("recipes/{recipeId}/cover")
    suspend fun putRecipeCover(
        @Header("Authorization") authToken: String,
        @Path("recipeId") recipeId: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<String?>

    @DELETE("recipes/{recipeId}")
    suspend fun deleteRecipe(
        @Header("Authorization") authToken: String,
        @Path("recipeId") recipeId: String
    ): ResponseMessage<String?>
}

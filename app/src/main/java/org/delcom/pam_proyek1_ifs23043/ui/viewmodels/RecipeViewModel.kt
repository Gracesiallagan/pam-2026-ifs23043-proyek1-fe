package org.delcom.pam_proyek1_ifs23043.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestRecipe
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestUserChange
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.RequestUserChangePassword
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipeData
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipeStats
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseUserData
import org.delcom.pam_proyek1_ifs23043.network.recipes.service.IRecipeRepository
import javax.inject.Inject

sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
}

sealed interface RecipesUIState {
    data class Success(val data: List<ResponseRecipeData>) : RecipesUIState
    data class Error(val message: String) : RecipesUIState
    object Loading : RecipesUIState
}

sealed interface RecipeUIState {
    data class Success(val data: ResponseRecipeData) : RecipeUIState
    data class Error(val message: String) : RecipeUIState
    object Loading : RecipeUIState
}

sealed interface RecipeActionUIState {
    data class Success(val message: String) : RecipeActionUIState
    data class Error(val message: String) : RecipeActionUIState
    object Loading : RecipeActionUIState
}

sealed interface RecipeStatsUIState {
    data class Success(val data: ResponseRecipeStats) : RecipeStatsUIState
    data class Error(val message: String) : RecipeStatsUIState
    object Loading : RecipeStatsUIState
}

data class UIStateRecipe(
    val profile: ProfileUIState = ProfileUIState.Loading,
    val profileChange: RecipeActionUIState = RecipeActionUIState.Loading,
    val profileChangeCover: RecipeActionUIState = RecipeActionUIState.Loading,
    val profileChangePassword: RecipeActionUIState = RecipeActionUIState.Loading,
    val recipes: RecipesUIState = RecipesUIState.Loading,
    val recipe: RecipeUIState = RecipeUIState.Loading,
    val recipeStats: RecipeStatsUIState = RecipeStatsUIState.Loading,
    val recipeAdd: RecipeActionUIState = RecipeActionUIState.Loading,
    val recipeChange: RecipeActionUIState = RecipeActionUIState.Loading,
    val recipeDelete: RecipeActionUIState = RecipeActionUIState.Loading,
    val recipeChangeCover: RecipeActionUIState = RecipeActionUIState.Loading,
    val currentPage: Int = 1,
    val hasMore: Boolean = false,
    val allRecipes: List<ResponseRecipeData> = emptyList(),
)

@HiltViewModel
@Keep
class RecipeViewModel @Inject constructor(
    private val repository: IRecipeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateRecipe())
    val uiState = _uiState.asStateFlow()

    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching { repository.getUserMe(authToken) }.fold(
                    onSuccess = { if (it.status == "success") ProfileUIState.Success(it.data!!.user) else ProfileUIState.Error(it.message) },
                    onFailure = { ProfileUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profile = tmp)
            }
        }
    }

    fun putProfile(authToken: String, name: String, username: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChange = RecipeActionUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching {
                    repository.putUserMe(authToken, RequestUserChange(name, username))
                }.fold(
                    onSuccess = { if (it.status == "success") RecipeActionUIState.Success(it.message) else RecipeActionUIState.Error(it.message) },
                    onFailure = { RecipeActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileChange = tmp)
            }
        }
    }

    fun putProfilePhoto(authToken: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangeCover = RecipeActionUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching {
                    repository.putUserMePhoto(authToken, file)
                }.fold(
                    onSuccess = { if (it.status == "success") RecipeActionUIState.Success(it.message) else RecipeActionUIState.Error(it.message) },
                    onFailure = { RecipeActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileChangeCover = tmp)
            }
        }
    }

    fun putProfilePassword(authToken: String, password: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileChangePassword = RecipeActionUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching {
                    repository.putUserMePassword(authToken, RequestUserChangePassword(password, newPassword))
                }.fold(
                    onSuccess = { if (it.status == "success") RecipeActionUIState.Success(it.message) else RecipeActionUIState.Error(it.message) },
                    onFailure = { RecipeActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(profileChangePassword = tmp)
            }
        }
    }

    fun getAllRecipes(
        authToken: String, search: String? = null, category: String? = null,
        difficulty: String? = null, page: Int = 1, perPage: Int = 10, append: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipes = RecipesUIState.Loading) }
            _uiState.update { state ->
                val result = runCatching {
                    repository.getRecipes(authToken, search, category, difficulty, page, perPage)
                }.fold(
                    onSuccess = { response ->
                        if (response.status == "success") {
                            val newData = response.data?.recipes ?: emptyList()
                            val merged = if (append) state.allRecipes + newData else newData
                            RecipesUIState.Success(merged)
                        } else RecipesUIState.Error(response.message)
                    },
                    onFailure = { RecipesUIState.Error(it.message ?: "Unknown error") }
                )
                val newAll = if (result is RecipesUIState.Success) result.data else state.allRecipes
                val lastBatch = if (result is RecipesUIState.Success) {
                    if (append) result.data.size - state.allRecipes.size else result.data.size
                } else 0
                state.copy(recipes = result, currentPage = page, hasMore = lastBatch >= perPage, allRecipes = newAll)
            }
        }
    }

    fun getRecipeStats(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeStats = RecipeStatsUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching { repository.getRecipeStats(authToken) }.fold(
                    onSuccess = { if (it.status == "success" && it.data != null) RecipeStatsUIState.Success(it.data) else RecipeStatsUIState.Error(it.message) },
                    onFailure = { RecipeStatsUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(recipeStats = tmp)
            }
        }
    }

    fun postRecipe(
        authToken: String, title: String, description: String, ingredients: String,
        steps: String, category: String, difficulty: String, cookingTime: Int, servings: Int,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeAdd = RecipeActionUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching {
                    repository.postRecipe(authToken, RequestRecipe(title, description, ingredients, steps, category, difficulty, cookingTime, servings))
                }.fold(
                    onSuccess = { if (it.status == "success") RecipeActionUIState.Success(it.message) else RecipeActionUIState.Error(it.message) },
                    onFailure = { RecipeActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(recipeAdd = tmp)
            }
        }
    }

    fun getRecipeById(authToken: String, recipeId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipe = RecipeUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching { repository.getRecipeById(authToken, recipeId) }.fold(
                    onSuccess = { if (it.status == "success") RecipeUIState.Success(it.data!!.recipe) else RecipeUIState.Error(it.message) },
                    onFailure = { RecipeUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(recipe = tmp)
            }
        }
    }

    fun putRecipe(
        authToken: String, recipeId: String, title: String, description: String,
        ingredients: String, steps: String, category: String, difficulty: String,
        cookingTime: Int, servings: Int,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeChange = RecipeActionUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching {
                    repository.putRecipe(authToken, recipeId, RequestRecipe(title, description, ingredients, steps, category, difficulty, cookingTime, servings))
                }.fold(
                    onSuccess = { if (it.status == "success") RecipeActionUIState.Success(it.message) else RecipeActionUIState.Error(it.message) },
                    onFailure = { RecipeActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(recipeChange = tmp)
            }
        }
    }

    fun putRecipeCover(authToken: String, recipeId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeChangeCover = RecipeActionUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching { repository.putRecipeCover(authToken, recipeId, file) }.fold(
                    onSuccess = { if (it.status == "success") RecipeActionUIState.Success(it.message) else RecipeActionUIState.Error(it.message) },
                    onFailure = { RecipeActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(recipeChangeCover = tmp)
            }
        }
    }

    fun deleteRecipe(authToken: String, recipeId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(recipeDelete = RecipeActionUIState.Loading) }
            _uiState.update { state ->
                val tmp = runCatching { repository.deleteRecipe(authToken, recipeId) }.fold(
                    onSuccess = { if (it.status == "success") RecipeActionUIState.Success(it.message) else RecipeActionUIState.Error(it.message) },
                    onFailure = { RecipeActionUIState.Error(it.message ?: "Unknown error") }
                )
                state.copy(recipeDelete = tmp)
            }
        }
    }

    fun resetRecipeAction() { _uiState.update { it.copy(recipeAdd = RecipeActionUIState.Loading) } }
    fun resetRecipeChangeAction() { _uiState.update { it.copy(recipeChange = RecipeActionUIState.Loading) } }
    fun resetRecipe() { _uiState.update { it.copy(recipe = RecipeUIState.Loading) } }
    fun resetProfileChange() { _uiState.update { it.copy(profileChange = RecipeActionUIState.Loading) } }
    fun resetProfileChangeCover() { _uiState.update { it.copy(profileChangeCover = RecipeActionUIState.Loading) } }
    fun resetProfileChangePassword() { _uiState.update { it.copy(profileChangePassword = RecipeActionUIState.Loading) } }
}
package org.delcom.pam_proyek1_ifs23043.ui.screens.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_proyek1_ifs23043.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23043.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23043.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipeData
import org.delcom.pam_proyek1_ifs23043.ui.components.*
import org.delcom.pam_proyek1_ifs23043.ui.viewmodels.*

@Composable
fun RecipesEditScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel,
    recipeId: String
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(true) }
    var recipe by remember { mutableStateOf<ResponseRecipeData?>(null) }
    var authToken by remember { mutableStateOf("") }
    var isInitialized by remember { mutableStateOf(false) }
    var hasSaved by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val authState = uiStateAuth.auth
        if (authState !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken = authState.data.authToken
        // BUG FIX: reset via ViewModel function, BUKAN mutasi langsung
        recipeViewModel.resetRecipe()
        recipeViewModel.resetRecipeChangeAction()
        recipeViewModel.getRecipeById(authToken, recipeId)
        isInitialized = true
    }

    LaunchedEffect(uiStateRecipe.recipe) {
        if (!isInitialized) return@LaunchedEffect
        when (val state = uiStateRecipe.recipe) {
            is RecipeUIState.Success -> {
                recipe = state.data
                isLoading = false
            }
            is RecipeUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                RouteHelper.back(navController)
            }
            else -> {}
        }
    }

    LaunchedEffect(uiStateRecipe.recipeChange) {
        if (!hasSaved) return@LaunchedEffect
        when (val state = uiStateRecipe.recipeChange) {
            is RecipeActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                // BUG FIX: refresh detail & list setelah edit
                recipeViewModel.getRecipeById(authToken, recipeId)
                recipeViewModel.getAllRecipes(authToken, null, null, null, 1, 10, false)
                RouteHelper.back(navController)
                isLoading = false
            }
            is RecipeActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                isLoading = false
                hasSaved = false
            }
            else -> {}
        }
    }

    if (isLoading || recipe == null) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Edit Resep", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) {
            RecipesEditUI(recipe = recipe!!, onSave = { title, desc, ingredients, steps, category, difficulty, cookingTime, servings ->
                isLoading = true
                hasSaved = true
                recipeViewModel.putRecipe(authToken, recipeId, title, desc, ingredients, steps, category, difficulty, cookingTime, servings)
            })
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun RecipesEditUI(recipe: ResponseRecipeData, onSave: (String, String, String, String, String, String, Int, Int) -> Unit) {
    var title by remember { mutableStateOf(recipe.title) }
    var description by remember { mutableStateOf(recipe.description) }
    var ingredients by remember { mutableStateOf(recipe.ingredients) }
    var steps by remember { mutableStateOf(recipe.steps) }
    var category by remember { mutableStateOf(recipe.category?.ifBlank { "makanan" } ?: "makanan") }
    var difficulty by remember { mutableStateOf(recipe.difficulty?.ifBlank { "mudah" } ?: "mudah") }
    var cookingTime by remember { mutableStateOf(recipe.cookingTime.toString()) }
    var servings by remember { mutableStateOf(recipe.servings.toString()) }

    val categories = listOf("makanan" to "🍛 Makanan", "minuman" to "🥤 Minuman", "snack" to "🍿 Snack", "dessert" to "🍰 Dessert")
    val difficulties = listOf("mudah" to "😊 Mudah", "sedang" to "😐 Sedang", "sulit" to "😓 Sulit")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RecipeFormField("Judul Resep *", title, { title = it })
            RecipeFormField("Deskripsi *", description, { description = it }, minLines = 3)

            SectionLabel("Kategori")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                categories.forEach { (value, label) ->
                    FilterChip(
                        selected = category == value, onClick = { category = value },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            SectionLabel("Tingkat Kesulitan")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                difficulties.forEach { (value, label) ->
                    FilterChip(
                        selected = difficulty == value, onClick = { difficulty = value },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RecipeFormField("⏱ Waktu (menit)", cookingTime, { cookingTime = it }, modifier = Modifier.weight(1f))
                RecipeFormField("🍽 Porsi", servings, { servings = it }, modifier = Modifier.weight(1f))
            }

            RecipeFormField("Bahan-bahan *", ingredients, { ingredients = it }, minLines = 4)
            RecipeFormField("Cara Memasak *", steps, { steps = it }, minLines = 5)
            Spacer(Modifier.height(80.dp))
        }

        FloatingActionButton(
            onClick = { onSave(title, description, ingredients, steps, category, difficulty, cookingTime.toIntOrNull() ?: 0, servings.toIntOrNull() ?: 1) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Icon(Icons.Default.Save, "Simpan") }
    }
}

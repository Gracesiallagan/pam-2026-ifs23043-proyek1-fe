package org.delcom.pam_proyek1_ifs23043.ui.screens.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_proyek1_ifs23043.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23043.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23043.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23043.ui.components.*
import org.delcom.pam_proyek1_ifs23043.ui.viewmodels.*

@Composable
fun RecipesAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var authToken by remember { mutableStateOf("") }
    var hasSaved by remember { mutableStateOf(false) } // BUG FIX: guard agar tidak trigger saat pertama masuk

    LaunchedEffect(Unit) {
        val authState = uiStateAuth.auth
        if (authState !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken = authState.data.authToken
        // BUG FIX: reset state di ViewModel, TIDAK mutasi uiStateRecipe langsung
        recipeViewModel.resetRecipeAction()
    }

    // BUG FIX: hanya pantau recipeAdd jika user sudah tekan tombol simpan
    LaunchedEffect(uiStateRecipe.recipeAdd) {
        if (!hasSaved) return@LaunchedEffect
        when (val state = uiStateRecipe.recipeAdd) {
            is RecipeActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                // BUG FIX: refresh daftar resep setelah tambah
                recipeViewModel.getAllRecipes(authToken, null, null, null, 1, 10, false)
                RouteHelper.to(navController, ConstHelper.RouteNames.Recipes.path, true)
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

    if (isLoading) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Tambah Resep", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) {
            RecipesAddUI(onSave = { title, desc, ingredients, steps, category, difficulty, cookingTime, servings ->
                if (authToken.isEmpty()) return@RecipesAddUI
                isLoading = true
                hasSaved = true
                recipeViewModel.postRecipe(authToken, title, desc, ingredients, steps, category, difficulty, cookingTime, servings)
            })
        }
        BottomNavComponent(navController = navController)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesAddUI(onSave: (String, String, String, String, String, String, Int, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("makanan") }
    var difficulty by remember { mutableStateOf("mudah") }
    var cookingTime by remember { mutableStateOf("") }
    var servings by remember { mutableStateOf("1") }

    val categories = listOf("makanan" to "🍛 Makanan", "minuman" to "🥤 Minuman", "snack" to "🍿 Snack", "dessert" to "🍰 Dessert")
    val difficulties = listOf("mudah" to "😊 Mudah", "sedang" to "😐 Sedang", "sulit" to "😓 Sulit")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RecipeFormField("Judul Resep *", title, { title = it }, "Contoh: Nasi Goreng Spesial")
            RecipeFormField("Deskripsi Singkat *", description, { description = it }, "Ceritakan sedikit tentang resep ini...", minLines = 3)

            SectionLabel("Kategori")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                categories.forEach { (value, label) ->
                    FilterChip(
                        selected = category == value,
                        onClick = { category = value },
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
                        selected = difficulty == value,
                        onClick = { difficulty = value },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RecipeFormField("⏱ Waktu (menit)", cookingTime, { cookingTime = it }, "0", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                RecipeFormField("🍽 Porsi", servings, { servings = it }, "1", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
            }

            RecipeFormField("Bahan-bahan *", ingredients, { ingredients = it },
                "Tulis bahan satu per baris:\n- 2 piring nasi\n- 2 siung bawang putih", minLines = 4)

            RecipeFormField("Langkah Memasak *", steps, { steps = it },
                "Tulis langkah satu per baris:\n1. Panaskan minyak\n2. Tumis bawang...", minLines = 5)

            Spacer(Modifier.height(80.dp))
        }

        FloatingActionButton(
            onClick = {
                if (title.isBlank() || description.isBlank() || ingredients.isBlank() || steps.isBlank()) return@FloatingActionButton
                onSave(title, description, ingredients, steps, category, difficulty, cookingTime.toIntOrNull() ?: 0, servings.toIntOrNull() ?: 1)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Icon(Icons.Default.Save, "Simpan Resep") }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun RecipeFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = {
            Text(placeholder, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        },
        modifier = modifier,
        minLines = minLines,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Default),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        )
    )
}

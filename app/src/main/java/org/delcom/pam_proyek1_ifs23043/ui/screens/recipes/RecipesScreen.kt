package org.delcom.pam_proyek1_ifs23043.ui.screens.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_proyek1_ifs23043.R
import org.delcom.pam_proyek1_ifs23043.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23043.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23043.helper.ToolsHelper
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipeData
import org.delcom.pam_proyek1_ifs23043.ui.components.*
import org.delcom.pam_proyek1_ifs23043.ui.viewmodels.*

@Composable
fun RecipesScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(true) }
    var authToken by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedDifficulty by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    val categories = listOf(null to "Semua", "makanan" to "🍛 Makanan", "minuman" to "🥤 Minuman", "snack" to "🍿 Snack", "dessert" to "🍰 Dessert")
    val difficulties = listOf(null to "Semua", "mudah" to "Mudah", "sedang" to "Sedang", "sulit" to "Sulit")

    // BUG FIX 1: ambil token dulu baru fetch
    LaunchedEffect(Unit) {
        val authState = uiStateAuth.auth
        if (authState !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken = authState.data.authToken
        recipeViewModel.getAllRecipes(authToken, null, null, null, 1, 10, false)
    }

    // BUG FIX 2: pantau state recipes dengan benar
    LaunchedEffect(uiStateRecipe.recipes) {
        when (uiStateRecipe.recipes) {
            is RecipesUIState.Loading -> isLoading = true
            else -> isLoading = false
        }
    }

    // Infinite scroll
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            lastVisible >= total - 3 && uiStateRecipe.hasMore && !isLoading
        }
    }
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && authToken.isNotEmpty()) {
            recipeViewModel.getAllRecipes(authToken, searchQuery.text.ifBlank { null }, selectedCategory, selectedDifficulty, uiStateRecipe.currentPage + 1, 10, true)
        }
    }

    // BUG FIX 3: logout hanya redirect jika memang sudah logout (bukan saat loading awal)
    var hasInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasInitialized = true }
    LaunchedEffect(uiStateAuth.authLogout) {
        if (hasInitialized && uiStateAuth.authLogout is AuthLogoutUIState.Success)
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
    }

    // BUG FIX 4: ambil data dari allRecipes bukan dari recipes state langsung
    val recipes = uiStateRecipe.allRecipes

    val menuItems = listOf(
        TopAppBarMenuItem("Profil", Icons.Filled.Person, ConstHelper.RouteNames.Profile.path),
        TopAppBarMenuItem("Keluar", Icons.AutoMirrored.Filled.Logout, null, onClick = {
            authViewModel.logout(authToken)
        })
    )

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(
            navController = navController, title = "Resep Saya", showBackButton = false,
            customMenuItems = menuItems, withSearch = true, searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSearchAction = {
                recipeViewModel.getAllRecipes(authToken, searchQuery.text.ifBlank { null }, selectedCategory, selectedDifficulty, 1, 10, false)
            }
        )

        ScrollableFilterRow(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = {
                selectedCategory = it
                recipeViewModel.getAllRecipes(authToken, searchQuery.text.ifBlank { null }, it, selectedDifficulty, 1, 10, false)
            },
            difficulties = difficulties,
            selectedDifficulty = selectedDifficulty,
            onDifficultySelected = {
                selectedDifficulty = it
                recipeViewModel.getAllRecipes(authToken, searchQuery.text.ifBlank { null }, selectedCategory, it, 1, 10, false)
            }
        )

        Box(modifier = Modifier.weight(1f)) {
            when {
                isLoading && recipes.isEmpty() -> LoadingUI()
                recipes.isEmpty() -> EmptyRecipesUI()
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(recipes, key = { it.id }) { recipe ->
                            RecipeItemCard(recipe) {
                                RouteHelper.to(navController, "recipes/${recipe.id}")
                            }
                        }
                        if (uiStateRecipe.hasMore) {
                            item {
                                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.RecipesAdd.path) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) { Icon(Icons.Default.Add, "Tambah Resep") }
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun ScrollableFilterRow(
    categories: List<Pair<String?, String>>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    difficulties: List<Pair<String?, String>>,
    selectedDifficulty: String?,
    onDifficultySelected: (String?) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(bottom = 8.dp)) {
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories.size) { i ->
                val (value, label) = categories[i]
                FilterChip(
                    selected = selectedCategory == value,
                    onClick = { onCategorySelected(value) },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    )
                )
            }
        }
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(difficulties.size) { i ->
                val (value, label) = difficulties[i]
                FilterChip(
                    selected = selectedDifficulty == value,
                    onClick = { onDifficultySelected(value) },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                    )
                )
            }
        }
    }
}

@Composable
fun RecipeItemCard(recipe: ResponseRecipeData, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ToolsHelper.getRecipeImage(recipe.id, recipe.updatedAt),
                contentDescription = recipe.title,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(recipe.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(recipe.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecipeBadge((recipe.category?.ifBlank { "makanan" } ?: "makanan").replaceFirstChar { it.uppercase() }, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    RecipeBadge(
                        (recipe.difficulty?.ifBlank { "mudah" } ?: "mudah").replaceFirstChar { it.uppercase() },
                        when (recipe.difficulty?.ifBlank { "mudah" }) {
                            "mudah" -> MaterialTheme.colorScheme.secondaryContainer
                            "sedang" -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.errorContainer
                        },
                        when (recipe.difficulty?.ifBlank { "mudah" }) {
                            "mudah" -> MaterialTheme.colorScheme.onSecondaryContainer
                            "sedang" -> MaterialTheme.colorScheme.onTertiaryContainer
                            else -> MaterialTheme.colorScheme.onErrorContainer
                        }
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(Icons.Filled.Timer, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${recipe.cookingTime}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun RecipeBadge(text: String, containerColor: androidx.compose.ui.graphics.Color, contentColor: androidx.compose.ui.graphics.Color) {
    Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(containerColor).padding(horizontal = 10.dp, vertical = 3.dp)) {
        Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = contentColor)
    }
}

@Composable
fun EmptyRecipesUI() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🍽️", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(16.dp))
            Text("Belum ada resep", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Mulai tambahkan resep pertamamu!", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

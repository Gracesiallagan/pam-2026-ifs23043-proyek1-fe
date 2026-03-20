package org.delcom.pam_proyek1_ifs23043.ui.screens.recipes

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import org.delcom.pam_proyek1_ifs23043.R
import org.delcom.pam_proyek1_ifs23043.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23043.helper.RouteHelper
import org.delcom.pam_proyek1_ifs23043.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23043.helper.ToolsHelper
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseRecipeData
import org.delcom.pam_proyek1_ifs23043.ui.components.*
import org.delcom.pam_proyek1_ifs23043.ui.viewmodels.*

@Composable
fun RecipesDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel,
    recipeId: String
) {
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()
    val uiStateAuth by authViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(true) }
    var isConfirmDelete by remember { mutableStateOf(false) }
    var recipe by remember { mutableStateOf<ResponseRecipeData?>(null) }
    var authToken by remember { mutableStateOf("") }
    // untuk track apakah ini pertama kali load atau sudah ada action
    var isInitialized by remember { mutableStateOf(false) }

    // BUG FIX: reset state dulu di ViewModel, BUKAN langsung mutasi uiStateRecipe
    LaunchedEffect(Unit) {
        val authState = uiStateAuth.auth
        if (authState !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken = authState.data.authToken
        recipeViewModel.resetRecipe()  // pakai fungsi reset, bukan mutasi langsung
        recipeViewModel.getRecipeById(authToken, recipeId)
        isInitialized = true
    }

    // Pantau state recipe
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

    // Pantau delete
    LaunchedEffect(uiStateRecipe.recipeDelete) {
        if (!isInitialized) return@LaunchedEffect
        when (val state = uiStateRecipe.recipeDelete) {
            is RecipeActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                // Refresh list lalu balik
                recipeViewModel.getAllRecipes(authToken, null, null, null, 1, 10, false)
                RouteHelper.to(navController, ConstHelper.RouteNames.Recipes.path, true)
                isLoading = false
            }
            is RecipeActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    // Pantau ganti cover
    LaunchedEffect(uiStateRecipe.recipeChangeCover) {
        if (!isInitialized) return@LaunchedEffect
        when (val state = uiStateRecipe.recipeChangeCover) {
            is RecipeActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                isLoading = false
            }
            is RecipeActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading || recipe == null) { LoadingUI(); return }

    val detailMenuItems = listOf(
        TopAppBarMenuItem("Ubah Resep", Icons.Filled.Edit, null, onClick = {
            RouteHelper.to(navController, ConstHelper.RouteNames.RecipesEdit.path.replace("{recipeId}", recipe!!.id))
        }),
        TopAppBarMenuItem("Hapus Resep", Icons.Filled.Delete, null, onClick = {
            isConfirmDelete = true
        }, isDestructive = true),
    )

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = recipe!!.title, showBackButton = true, customMenuItems = detailMenuItems)
        Box(modifier = Modifier.weight(1f)) {
            RecipesDetailUI(recipe = recipe!!, onChangeCover = { context, file ->
                isLoading = true
                recipeViewModel.putRecipeCover(authToken, recipeId, ToolsHelper.uriToMultipart(context, file, "file"))
            })
            BottomDialog(
                type = BottomDialogType.ERROR,
                show = isConfirmDelete,
                onDismiss = { isConfirmDelete = false },
                title = "Hapus Resep?",
                message = "Resep \"${recipe!!.title}\" akan dihapus permanen.",
                confirmText = "Ya, Hapus",
                onConfirm = {
                    isLoading = true
                    recipeViewModel.deleteRecipe(authToken, recipeId)
                },
                cancelText = "Batal",
                destructiveAction = true
            )
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun RecipesDetailUI(recipe: ResponseRecipeData, onChangeCover: (Context, Uri) -> Unit) {
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    // BUG FIX: imageKey untuk force reload image setelah cover diupload
    var imageKey by remember(recipe.updatedAt) { mutableStateOf(recipe.updatedAt) }
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        dataFile = uri
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Hero Image
        Box(
            modifier = Modifier.fillMaxWidth().height(260.dp)
                .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        ) {
            AsyncImage(
                model = if (dataFile != null) dataFile
                else ImageRequest.Builder(context)
                    .data(ToolsHelper.getRecipeImage(recipe.id, imageKey))
                    .diskCachePolicy(CachePolicy.DISABLED)
                    .memoryCachePolicy(CachePolicy.DISABLED)
                    .build(),
                contentDescription = recipe.title,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)
                    .clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    if (dataFile == null) "📷 Ganti Foto" else "✅ Foto Dipilih",
                    style = MaterialTheme.typography.labelMedium, color = Color.White
                )
            }
        }

        if (dataFile != null) {
            Button(
                onClick = {
                    onChangeCover(context, dataFile!!)
                    imageKey = System.currentTimeMillis().toString()
                    dataFile = null
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Simpan Foto Resep", fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(recipe.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RecipeBadge(
                    (recipe.category?.ifBlank { "makanan" } ?: "makanan").replaceFirstChar { it.uppercase() },
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer
                )
                RecipeBadge(
                    (recipe.difficulty?.ifBlank { "mudah" } ?: "mudah").replaceFirstChar { it.uppercase() },
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                MetaItem("⏱", "${recipe.cookingTime} menit")
                MetaItem("🍽", "${recipe.servings} porsi")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            SectionCard(title = "📝 Deskripsi", content = recipe.description)
            SectionCard(title = "🛒 Bahan-bahan", content = recipe.ingredients)
            SectionCard(title = "👨‍🍳 Cara Memasak", content = recipe.steps)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun MetaItem(emoji: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(emoji, style = MaterialTheme.typography.bodyMedium)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SectionCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(content, style = MaterialTheme.typography.bodyMedium, lineHeight = MaterialTheme.typography.bodyMedium.lineHeight)
        }
    }
}

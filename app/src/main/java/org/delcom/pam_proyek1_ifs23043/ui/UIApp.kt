package org.delcom.pam_proyek1_ifs23043.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.delcom.pam_proyek1_ifs23043.helper.ConstHelper
import org.delcom.pam_proyek1_ifs23043.ui.components.CustomSnackbar
import org.delcom.pam_proyek1_ifs23043.ui.screens.HomeScreen
import org.delcom.pam_proyek1_ifs23043.ui.screens.ProfileScreen
import org.delcom.pam_proyek1_ifs23043.ui.screens.auth.AuthLoginScreen
import org.delcom.pam_proyek1_ifs23043.ui.screens.auth.AuthRegisterScreen
import org.delcom.pam_proyek1_ifs23043.ui.screens.recipes.RecipesAddScreen
import org.delcom.pam_proyek1_ifs23043.ui.screens.recipes.RecipesDetailScreen
import org.delcom.pam_proyek1_ifs23043.ui.screens.recipes.RecipesEditScreen
import org.delcom.pam_proyek1_ifs23043.ui.screens.recipes.RecipesScreen
import org.delcom.pam_proyek1_ifs23043.ui.viewmodels.AuthViewModel
import org.delcom.pam_proyek1_ifs23043.ui.viewmodels.RecipeViewModel
import org.delcom.pam_proyek1_ifs23043.ui.screens.ProfileEditScreen

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun UIApp(
    navController: NavHostController = rememberNavController(),
    recipeViewModel: RecipeViewModel,
    authViewModel: AuthViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) { snackbarData ->
            CustomSnackbar(snackbarData, onDismiss = { snackbarHostState.currentSnackbarData?.dismiss() })
        }}
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = ConstHelper.RouteNames.Home.path,
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
        ) {
            composable(ConstHelper.RouteNames.AuthLogin.path) {
                AuthLoginScreen(navController = navController, snackbarHost = snackbarHostState, authViewModel = authViewModel)
            }
            composable(ConstHelper.RouteNames.AuthRegister.path) {
                AuthRegisterScreen(navController = navController, snackbarHost = snackbarHostState, authViewModel = authViewModel)
            }
            composable(ConstHelper.RouteNames.Home.path) {
                HomeScreen(navController = navController, authViewModel = authViewModel, recipeViewModel = recipeViewModel)
            }
            composable(ConstHelper.RouteNames.Profile.path) {
                ProfileScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel
                )
            }
            composable(ConstHelper.RouteNames.ProfileEdit.path) {
                ProfileEditScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel
                )
            }

            composable(ConstHelper.RouteNames.Recipes.path) {
                RecipesScreen(navController = navController, authViewModel = authViewModel, recipeViewModel = recipeViewModel)
            }
            composable(ConstHelper.RouteNames.RecipesAdd.path) {
                RecipesAddScreen(navController = navController, snackbarHost = snackbarHostState, authViewModel = authViewModel, recipeViewModel = recipeViewModel)
            }
            composable(
                route = ConstHelper.RouteNames.RecipesDetail.path,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
                RecipesDetailScreen(navController = navController, snackbarHost = snackbarHostState, authViewModel = authViewModel, recipeViewModel = recipeViewModel, recipeId = recipeId)
            }
            composable(
                route = ConstHelper.RouteNames.RecipesEdit.path,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
                RecipesEditScreen(navController = navController, snackbarHost = snackbarHostState, authViewModel = authViewModel, recipeViewModel = recipeViewModel, recipeId = recipeId)
            }
        }
    }
}

package org.delcom.pam_proyek1_ifs23043.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import org.delcom.pam_proyek1_ifs23043.network.recipes.data.ResponseUserData
import org.delcom.pam_proyek1_ifs23043.ui.components.*
import org.delcom.pam_proyek1_ifs23043.ui.viewmodels.*

@Composable
fun ProfileEditScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    recipeViewModel: RecipeViewModel,
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateRecipe by recipeViewModel.uiState.collectAsState()

    var authToken by remember { mutableStateOf("") }
    var profile by remember { mutableStateOf<ResponseUserData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val authState = uiStateAuth.auth
        if (authState !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken = authState.data.authToken
        recipeViewModel.resetProfileChange()
        recipeViewModel.resetProfileChangeCover()
        recipeViewModel.resetProfileChangePassword()
        recipeViewModel.getProfile(authToken)
        isInitialized = true
    }

    LaunchedEffect(uiStateRecipe.profile) {
        if (!isInitialized) return@LaunchedEffect
        when (val state = uiStateRecipe.profile) {
            is ProfileUIState.Success -> {
                profile = state.data
                isLoading = false  // ← ini yang akan menutup loading setelah foto baru datang
            }
            is ProfileUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                RouteHelper.back(navController)
            }
            else -> {}
        }
    }

    LaunchedEffect(uiStateRecipe.profileChange) {
        if (!isInitialized) return@LaunchedEffect
        when (val state = uiStateRecipe.profileChange) {
            is RecipeActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                recipeViewModel.getProfile(authToken)
                // isLoading akan di-set false oleh LaunchedEffect(profile) saat profile baru datang
            }
            is RecipeActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    LaunchedEffect(uiStateRecipe.profileChangeCover) {
        if (!isInitialized) return@LaunchedEffect
        when (val state = uiStateRecipe.profileChangeCover) {
            is RecipeActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                recipeViewModel.getProfile(authToken)
                isLoading = false
            }
            is RecipeActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    LaunchedEffect(uiStateRecipe.profileChangePassword) {
        if (!isInitialized) return@LaunchedEffect
        when (val state = uiStateRecipe.profileChangePassword) {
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

    if (isLoading || profile == null) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(
            navController = navController,
            title = "Edit Profil",
            showBackButton = true
        )
        Box(modifier = Modifier.weight(1f)) {
            ProfileEditUI(
                profile = profile!!,
                onSaveProfile = { name, username ->
                    isLoading = true
                    recipeViewModel.putProfile(authToken, name, username)
                },
                onSavePhoto = { uri ->
                    isLoading = true
                    val context = navController.context
                    recipeViewModel.putProfilePhoto(
                        authToken,
                        ToolsHelper.uriToMultipart(context, uri, "file")
                    )
                },
                onSavePassword = { oldPass, newPass ->
                    isLoading = true
                    recipeViewModel.putProfilePassword(authToken, oldPass, newPass)
                }
            )
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun ProfileEditUI(
    profile: ResponseUserData,
    onSaveProfile: (String, String) -> Unit,
    onSavePhoto: (Uri) -> Unit,
    onSavePassword: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(profile.name) }
    var username by remember { mutableStateOf(profile.username) }

    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showOldPass by remember { mutableStateOf(false) }
    var showNewPass by remember { mutableStateOf(false) }
    var showConfirmPass by remember { mutableStateOf(false) }

    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var imageKey by remember(profile.updatedAt) { mutableStateOf(profile.updatedAt) }

    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selectedPhotoUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ─── Foto Profil ───────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Foto Profil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    AsyncImage(
                        model = if (selectedPhotoUri != null) selectedPhotoUri
                        else ImageRequest.Builder(context)
                            .data(ToolsHelper.getUserImage(profile.id, imageKey))
                            .diskCachePolicy(CachePolicy.DISABLED)
                            .memoryCachePolicy(CachePolicy.DISABLED)
                            .build(),
                        contentDescription = "Foto Profil",
                        placeholder = painterResource(R.drawable.img_placeholder),
                        error = painterResource(R.drawable.img_placeholder),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Ketuk foto untuk mengganti", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (selectedPhotoUri != null) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSavePhoto(selectedPhotoUri!!)
                            imageKey = System.currentTimeMillis().toString()
                            selectedPhotoUri = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Foto", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ─── Info Profil ───────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Informasi Profil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Default.AlternateEmail, null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Button(
                    onClick = { onSaveProfile(name, username) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = name.isNotBlank() && username.isNotBlank()
                ) {
                    Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Profil", fontWeight = FontWeight.Bold)
                }
            }
        }

        // ─── Ganti Password ───────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Ganti Password", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = { Text("Password Lama") },
                    leadingIcon = { Icon(Icons.Default.Lock, null) },
                    trailingIcon = {
                        IconButton(onClick = { showOldPass = !showOldPass }) {
                            Icon(if (showOldPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                        }
                    },
                    visualTransformation = if (showOldPass) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Password Baru") },
                    leadingIcon = { Icon(Icons.Default.LockOpen, null) },
                    trailingIcon = {
                        IconButton(onClick = { showNewPass = !showNewPass }) {
                            Icon(if (showNewPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                        }
                    },
                    visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Konfirmasi Password Baru") },
                    leadingIcon = { Icon(Icons.Default.LockOpen, null) },
                    trailingIcon = {
                        IconButton(onClick = { showConfirmPass = !showConfirmPass }) {
                            Icon(if (showConfirmPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                        }
                    },
                    visualTransformation = if (showConfirmPass) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = confirmPassword.isNotBlank() && confirmPassword != newPassword,
                    supportingText = {
                        if (confirmPassword.isNotBlank() && confirmPassword != newPassword)
                            Text("Password tidak cocok", color = MaterialTheme.colorScheme.error)
                    }
                )

                Button(
                    onClick = {
                        onSavePassword(oldPassword, newPassword)
                        oldPassword = ""
                        newPassword = ""
                        confirmPassword = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = oldPassword.isNotBlank() && newPassword.isNotBlank() && newPassword == confirmPassword,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Password, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ganti Password", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
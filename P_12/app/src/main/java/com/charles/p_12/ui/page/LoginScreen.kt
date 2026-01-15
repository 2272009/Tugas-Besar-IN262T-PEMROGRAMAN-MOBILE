package com.charles.p_12.ui.page

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.navigation.NavController
import com.charles.p_12.ui.navigation.Route
import com.charles.p_12.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(authViewModel: AuthViewModel, navController: NavController) {
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val credentialManager = CredentialManager.create(context)

    // PROTEKSI & NAVIGASI: Jika user berhasil login, pindah ke Home
    val currentUser = authViewModel.user
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            navController.navigate(Route.Home.name) {
                // Hapus layar login dari backstack agar tidak bisa kembali ke login via tombol back
                popUpTo(Route.Login.name) { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome Back",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Input Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            enabled = !authViewModel.isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Input Password
        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passVisible = !passVisible }) {
                    Icon(if (passVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            enabled = !authViewModel.isLoading
        )

        // Loading Indicator
        if (authViewModel.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.padding(16.dp),
                strokeWidth = 3.dp
            )
        }

        // Pesan Error
        authViewModel.errMsg?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tombol Login Email
        Button(
            onClick = { authViewModel.signInEmailPassword(email, pass) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !authViewModel.isLoading && email.isNotBlank() && pass.isNotBlank(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login", fontWeight = FontWeight.Bold)
        }

        Text(
            text = "OR",
            modifier = Modifier.padding(vertical = 16.dp),
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Google Login
            OutlinedButton(
                onClick = {
                    val googleIdOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        // Client ID Anda
                        .setServerClientId("297001422420-vn19lh4moboqbnbbil8s352at80a83t2.apps.googleusercontent.com")
                        .build()

                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()

                    scope.launch {
                        try {
                            val result = credentialManager.getCredential(context, request)
                            authViewModel.signInWithGoogle(result)
                        } catch (e: Exception) {
                            authViewModel.setErrorMessage(e.localizedMessage)
                        }
                    }
                },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !authViewModel.isLoading
            ) {
                Icon(Icons.Default.AccountCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Google", fontSize = 12.sp)
            }

            // GitHub Login
            OutlinedButton(
                onClick = {
                    activity?.let { authViewModel.signInWithGithub(it) }
                },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !authViewModel.isLoading
            ) {
                Icon(Icons.Default.Code, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("GitHub", fontSize = 12.sp)
            }
        }
    }
}
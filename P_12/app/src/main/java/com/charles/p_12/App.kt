package com.charles.p_12

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.charles.p_12.ui.navigation.AppNavigation
import com.charles.p_12.ui.page.LoginScreen
import com.charles.p_12.viewmodel.AuthViewModel

@Composable
fun App() {
    val authViewModel: AuthViewModel = viewModel()

    AppNavigation(authViewModel = authViewModel)
}
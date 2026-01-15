package com.charles.p_12.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.charles.p_12.ui.page.*
import com.charles.p_12.viewmodel.*

@Composable
fun AppNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    // Mengamati status user secara real-time untuk proteksi rute
    val currentUser = authViewModel.user

    NavHost(
        navController = navController,
        startDestination = if (currentUser == null) Route.Login.name else Route.Home.name
    ) {
        // 1. Halaman Login
        composable(Route.Login.name) {
            LoginScreen(authViewModel, navController)
        }

        // 2. Halaman Home
        composable(Route.Home.name) {
            HomeScreen(authViewModel, navController)
        }

        // 3. Halaman Daftar Kategori (Index)
        composable(Route.CategoryIndex.name) {
            val categoryViewModel: CategoryViewModel = viewModel()
            val categories by categoryViewModel.categories.collectAsState()

            CategoryIndexScreen(
                categories = categories,
                navController = navController
            )
        }

        // 4. Halaman Tambah Kategori (Create)
        composable(Route.CategoryCreate.name) {
            // Memanggil ViewModel.
            // Karena CategoryFormViewModel menggunakan 'by lazy',
            // database tidak akan diinisialisasi secara prematur saat test.
            val categoryFormViewModel: CategoryFormViewModel = viewModel()
            val categoryViewModel: CategoryViewModel = viewModel()

            CategoryCreateScreen(
                categoryFormViewModel = categoryFormViewModel,
                categoryViewModel = categoryViewModel, // Kirim ViewModel untuk mengamati state categories
                navController = navController
            )
        }
    }
}
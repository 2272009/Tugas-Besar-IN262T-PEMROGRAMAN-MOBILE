package com.charles.p_12.ui.page

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.charles.p_12.viewmodel.CategoryFormViewModel
import com.charles.p_12.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryCreateScreen(
    categoryFormViewModel: CategoryFormViewModel,
    categoryViewModel: CategoryViewModel,
    navController: NavController
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Create Category", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        CategoryCreateContent(
            categoryFormViewModel = categoryFormViewModel,
            categoryViewModel = categoryViewModel,
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun CategoryCreateContent(
    categoryFormViewModel: CategoryFormViewModel,
    categoryViewModel: CategoryViewModel,
    modifier: Modifier = Modifier,
    navController: NavController
) {
    // Mengamati data kategori dari Firebase/Lokal untuk validasi duplikasi ID
    val existingCategories by categoryViewModel.categories.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Category Details",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Input untuk ID Kategori
        OutlinedTextField(
            value = categoryFormViewModel.idText,
            onValueChange = { categoryFormViewModel.idText = it }, // Update langsung ke properti ViewModel
            label = { Text("Category ID") },
            placeholder = { Text("Enter numeric ID") },
            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
            isError = categoryFormViewModel.errorMessage != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Menampilkan pesan error jika validasi gagal
        categoryFormViewModel.errorMessage?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input untuk Nama Kategori
        OutlinedTextField(
            value = categoryFormViewModel.nameText,
            onValueChange = { categoryFormViewModel.nameText = it }, // Update langsung ke properti ViewModel
            label = { Text("Category Name") },
            placeholder = { Text("Enter name") },
            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Tombol Simpan
        Button(
            onClick = {
                categoryFormViewModel.saveCategory(
                    existingCategories = existingCategories,
                    onSuccess = {
                        // Kembali ke halaman sebelumnya jika berhasil simpan
                        navController.popBackStack()
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            // Tombol aktif hanya jika ID dan Nama tidak kosong
            enabled = categoryFormViewModel.idText.isNotBlank() &&
                    categoryFormViewModel.nameText.isNotBlank()
        ) {
            Text(
                text = "Save Category",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
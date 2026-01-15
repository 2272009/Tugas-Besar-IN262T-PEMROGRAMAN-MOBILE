package com.charles.p_12.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import com.charles.p_12.entity.Category
import com.charles.p_12.local.AppDatabase
import com.charles.p_12.repository.CategoryRepository

class CategoryFormViewModel(application: Application) : AndroidViewModel(application) {

    // Variabel ini bisa kita ganti saat testing
    var repository: CategoryRepository? = null

    // Fungsi helper untuk mengambil repo yang tersedia
    private fun getRepo(): CategoryRepository {
        return repository ?: CategoryRepository(
            AppDatabase.getDatabase(getApplication()).categoryDao()
        )
    }

    var idText by mutableStateOf("")
    var nameText by mutableStateOf("")
    var errorMessage by mutableStateOf<String?>(null)

    fun saveCategory(existingCategories: List<Category>, onSuccess: () -> Unit) {
        val id = idText.toIntOrNull()

        if (id == null) {
            errorMessage = "ID harus berupa angka!"
            return
        }

        if (existingCategories.any { it.id == id }) {
            errorMessage = "ID $id sudah terdaftar!"
            return
        }

        // Jalankan penyimpanan
        getRepo().addCategory(Category(id, nameText))

        errorMessage = null
        idText = ""
        nameText = ""
        onSuccess()
    }
}
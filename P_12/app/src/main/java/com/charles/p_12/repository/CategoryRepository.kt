package com.charles.p_12.repository

import android.util.Log
import com.charles.p_12.entity.Category
import com.charles.p_12.local.CategoryDao
import com.charles.p_12.local.CategoryEntity
import com.charles.p_12.util.FirebaseHelper
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CategoryRepository(private val categoryDao: CategoryDao) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    fun getAllCategories(onResult: (List<Category>) -> Unit) {
        FirebaseHelper.getCategoryRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val categories = snapshot.children.mapNotNull { it.getValue(Category::class.java) }
                Log.d("REPO", "Data berhasil diambil: ${categories.size} item")
                onResult(categories)

                repositoryScope.launch {
                    val entities = categories.map { CategoryEntity(it.id, it.name) }
                    categoryDao.deleteAllCategories()
                    categoryDao.insertCategories(entities)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("REPO", "Firebase Error: ${error.message}")
            }
        })
    }

    fun addCategory(category: Category) {
        FirebaseHelper.getCategoryRef().child(category.id.toString()).setValue(category)
            .addOnSuccessListener { Log.d("REPO", "Simpan sukses") }
            .addOnFailureListener { Log.e("REPO", "Simpan gagal: ${it.message}") }

        repositoryScope.launch {
            categoryDao.insertCategory(CategoryEntity(category.id, category.name))
        }
    }
}
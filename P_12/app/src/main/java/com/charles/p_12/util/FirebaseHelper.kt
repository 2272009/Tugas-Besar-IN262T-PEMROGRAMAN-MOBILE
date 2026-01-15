package com.charles.p_12.util

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

object FirebaseHelper {
    // URL disesuaikan dengan gambar konsol Firebase Anda (Singapore Region)
    private val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance("https://pertemuan12-9ff83-default-rtdb.asia-southeast1.firebasedatabase.app/")
    }

    fun getCategoryRef(): DatabaseReference {
        return database.getReference("categories")
    }
}
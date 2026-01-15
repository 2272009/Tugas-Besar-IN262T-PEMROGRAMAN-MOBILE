package com.charles.p_12.viewmodel

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialResponse
import androidx.lifecycle.ViewModel
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider

class AuthViewModel : ViewModel() {
    // Menggunakan lazy agar tidak langsung memicu Firebase saat inisialisasi di Unit Test
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    var user by mutableStateOf<FirebaseUser?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set // Menjaga agar loading hanya bisa diubah dari dalam ViewModel

    var errMsg by mutableStateOf<String?>(null)
        private set

    // Listener disimpan dalam variabel agar bisa dilepas saat ViewModel dihancurkan
    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        user = firebaseAuth.currentUser
    }

    init {
        // Inisialisasi awal status user
        user = FirebaseAuth.getInstance().currentUser
        auth.addAuthStateListener(authStateListener)
    }

    fun setErrorMessage(message: String?) {
        errMsg = message
    }

    fun signInWithGoogle(result: GetCredentialResponse) {
        isLoading = true
        errMsg = null
        try {
            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val authCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

                auth.signInWithCredential(authCredential).addOnCompleteListener { task ->
                    isLoading = false
                    if (!task.isSuccessful) {
                        errMsg = task.exception?.localizedMessage
                    }
                }
            } else {
                isLoading = false
                errMsg = "Tipe kredensial tidak didukung."
            }
        } catch (e: Exception) {
            isLoading = false
            errMsg = "Google Login Failed: ${e.localizedMessage}"
        }
    }

    fun signInEmailPassword(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            errMsg = "Email dan password tidak boleh kosong."
            return
        }

        isLoading = true
        errMsg = null
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            isLoading = false
            if (!task.isSuccessful) {
                errMsg = task.exception?.localizedMessage
            }
        }
    }

    fun signInWithGithub(activity: Activity) {
        isLoading = true
        errMsg = null
        val provider = OAuthProvider.newBuilder("github.com")

        auth.startActivityForSignInWithProvider(activity, provider.build())
            .addOnSuccessListener {
                isLoading = false
                // User otomatis terupdate melalui AuthStateListener
            }
            .addOnFailureListener { e ->
                isLoading = false
                errMsg = e.localizedMessage
            }
    }

    fun signOut() {
        auth.signOut()
        // State user akan otomatis menjadi null via listener
    }

    override fun onCleared() {
        super.onCleared()
        // WAJIB: Lepas listener saat ViewModel dihancurkan untuk mencegah kebocoran memori
        auth.removeAuthStateListener(authStateListener)
    }
}
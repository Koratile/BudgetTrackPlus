package com.example.budgettrackplus.auth

import com.google.firebase.auth.FirebaseAuth
import com.example.budgettrackplus.data.models.FirebaseUser
import com.example.budgettrackplus.data.repository.UserFirestoreRepository

class FirebaseAuthManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun register(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val uid = auth.currentUser?.uid ?: return@addOnCompleteListener

                    // CREATE FIRESTORE USER
                    val firestoreRepo = UserFirestoreRepository()

                    val user = FirebaseUser(
                        uid = uid,
                        email = email,
                        username = email.split("@")[0]
                    )

                    firestoreRepo.createUser(user, uid) { }

                    onResult(true, null)

                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun logout() {
        auth.signOut()
    }

    fun getCurrentUser() = auth.currentUser
}
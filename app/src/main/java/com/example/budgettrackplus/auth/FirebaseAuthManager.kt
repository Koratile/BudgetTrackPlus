package com.example.budgettrackplus.auth

import android.content.Context
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.dao.UserDao
import com.example.budgettrackplus.data.entities.FirebaseUser
import com.google.firebase.auth.FirebaseAuth
import com.example.budgettrackplus.data.repositories.UserRepo

class FirebaseAuthManager(private val context: Context) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun register(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(username, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid ?: return@addOnCompleteListener

                    val db = AppDatabase.getDatabase(context)
                    val userDao = db.userDao()
                    val expenseDao = db.expenseDao()
                    val firestoreRepo = UserRepo(userDao, expenseDao)

                    val user = FirebaseUser(
                        uid = uid,
                        username = username
                    )

                    firestoreRepo.createUser(user, uid) { success, error ->
                        onResult(success, error)
                    }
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
}

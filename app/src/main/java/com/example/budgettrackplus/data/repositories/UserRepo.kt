package com.example.budgettrackplus.data.repositories

import com.example.budgettrackplus.data.dao.ExpenseDao
import com.example.budgettrackplus.data.dao.*
import com.example.budgettrackplus.data.entities.FirebaseUser
import com.example.budgettrackplus.data.entities.User
import java.security.MessageDigest
import com.google.firebase.firestore.FirebaseFirestore



class UserRepo(
    private val userDao: UserDao,
    private val expenseDao: ExpenseDao // <-- add this

) {

    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun register(uid: String, username: String, password: String): Boolean {
        if (username.isBlank() || password.length < 6) return false

        // Check if username already exists
        val existingUser = userDao.getUserByUsername(username)
        if (existingUser != null) return false

        val hashedPassword = hashPassword(password)
        val newUser = User(
            uid = uid,
            username = username,
            passwordHash = hashedPassword
        )

        return try {
            userDao.insertUser(newUser)

            // Also push to Firebase
            val firebaseUser = FirebaseUser(
                uid = uid,
                email = "", // add email if you collect it
                username = username
            )
            usersCollection.document(uid).set(firebaseUser)

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun login(username: String, password: String): Boolean {
        val user = userDao.getUserByUsername(username) ?: return false
        val hashedInput = hashPassword(password)
        return hashedInput == user.passwordHash
    }

    suspend fun calculateBalance(uid: String): Double {
        val expenses = expenseDao.getExpensesByUserId(uid)
        val totalSpent = expenses.sumOf { it.amount }
        return -totalSpent
    }

    fun createUser(user: FirebaseUser, uid: String, onResult: (Boolean, String?) -> Unit) {
        usersCollection.document(uid).set(user)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

}

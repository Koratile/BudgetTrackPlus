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

    suspend fun register(userID: String, inUsername: String, pswd: String): Boolean {
        if (inUsername.isBlank() || pswd.length < 6) return false

        // Check if username already exists
        val existingUser = userDao.getUserByUsername(inUsername)
        if (existingUser != null) return false

        val hashedPassword = hashPassword(pswd)
        val newUser = User(
            uid = userID,
            username = inUsername,
            passwordHash = hashedPassword
        )

        return try {
            userDao.insertUser(newUser)

            // Also push to Firebase
            val firebaseUser = FirebaseUser(
                uid = userID,
                username = inUsername,
                passwordHash = hashedPassword
            )

            usersCollection.document(userID).set(firebaseUser)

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

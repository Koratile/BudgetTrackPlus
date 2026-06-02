package com.example.budgettrackplus.data.repositories

import com.example.budgettrackplus.data.dao.UserDao
import com.example.budgettrackplus.data.entities.User
import java.security.MessageDigest

class UserRepo(private val userDao: UserDao) {

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun register(username: String, password: String): Boolean {
        if (username.isBlank() || password.length < 6) return false
        val hashedPassword = hashPassword(password)
        val user = User(username = username, passwordHash = hashedPassword)
        return try {
            userDao.insert(user)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun login(username: String, password: String): Boolean {
        val user = userDao.getUserByUsername(username) ?: return false
        val hashedInput = hashPassword(password)
        return hashedInput == user.passwordHash

    }
}

class UserRepo(private val userDao: UserDao) {

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun register(uid: String, username: String, password: String): Boolean {
        if (username.isBlank() || password.length < 6) return false
        val hashedPassword = hashPassword(password)
        val user = User(uid = uid, username = username, passwordHash = hashedPassword)
        return try {
            userDao.insert(user)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun login(username: String, password: String): Boolean {
        val user = userDao.getUserByUsername(username) ?: return false
        val hashedInput = hashPassword(password)
        return hashedInput == user.passwordHash

    }
}
package com.example.budgettrackplus.data.models

data class FirebaseUser(
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
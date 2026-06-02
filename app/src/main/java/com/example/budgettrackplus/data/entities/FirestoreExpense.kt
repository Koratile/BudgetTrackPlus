package com.example.budgettrackplus.data.entities

data class FirestoreExpense(
    val id: String = "",
    val uid: String = "",
    val amount: Double = 0.0,
    val date: Long = 0L,
    val description: String = "",
    val categoryId: String = "",
    val month: Int = 0,
    val year: Int = 0,
    val receiptPath: String? = null
)
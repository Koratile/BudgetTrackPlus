package com.example.budgettrackplus.data.entities

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class RemoteExpense(
    @DocumentId
    val id: String = "",
    val amount: Double,
    val date: Timestamp,
    val description: String,
    val categoryId: String,
    val categoryName: String,
    val userId: String,
    val receiptUrl: String? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)
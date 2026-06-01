package com.example.budgettrackplus.data.entities

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class SharedExpense(
    @DocumentId
    val id: String = "",
    val amount: Double,
    val description: String,
    val paidByUserId: String,
    val paidByName: String,
    val splitBetween: List<String> = emptyList(),
    val groupId: String,
    val date: Timestamp = Timestamp.now(),
    val category: String = "General"
)
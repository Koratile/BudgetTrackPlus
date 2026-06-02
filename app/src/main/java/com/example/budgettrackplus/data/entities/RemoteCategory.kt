package com.example.budgettrackplus.data.entities

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class RemoteCategory(
    @DocumentId
    val id: String = "",
    val name: String,
    val color: String = "#1A6B5A",
    val icon: String = "shopping_cart",
    val userId: String,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)
package com.example.budgettrackplus.data.entities

data class FirestoreCategory(
    val id: String = "",
    val name: String = "",
    val color: String = "#1A6B5A",
    val icon: String = "shopping_cart",
    val createdAt: Long = System.currentTimeMillis()
)
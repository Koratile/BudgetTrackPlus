package com.example.budgettrackplus.data.entities

data class CategorySpending(
    val categoryId: Long,
    val uid: String,
    val categoryName: String,
    val categoryIcon: Int,
    val categoryColor: Int,
    val totalSpent: Double,
    val percentageOfTotal: Float,
    val limit: Double = 0.0,
    val budgetLimit: Double = 0.0,  // Add this line with default value
    val isOverspent: Boolean = false
)
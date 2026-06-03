package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

import com.google.firebase.Timestamp

// Local Room entity
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uid: String,
    val name: String,
    val color: String = "#1A6B5A",
    val icon: String = "shopping_cart"
)

// Local Room entity
@Entity(tableName = "category_limits")
data class CategoryLimit(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val uid: String,
    val categoryId: Long,
    val minLimit: Double,
    val maxLimit: Double,
    val month: Int,
    val year: Int
)

// Remote Firestore model
data class FirestoreCategory(
    val id: String = "",
    val name: String = "",
    val color: String = "#1A6B5A",
    val icon: String = "shopping_cart",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Timestamp = Timestamp.now()

)

// Aggregated model (for analytics/UI)
data class CategorySpending(
    val categoryId: Long,
    val uid: String = "",
    val categoryName: String,
    val categoryIcon: Int = 0,
    val categoryColor: Int = 0,
    val totalSpent: Double,
    val percentageOfTotal: Float = 0f,
    val limit: Double = 0.0,
    val isOverspent: Boolean = false
)


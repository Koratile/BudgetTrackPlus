package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_limits")
data class CategoryLimit(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val categoryId: Long,
    val minLimit: Double,
    val maxLimit: Double,
    val month: Int,
    val year: Int,
    val userId: Int
)
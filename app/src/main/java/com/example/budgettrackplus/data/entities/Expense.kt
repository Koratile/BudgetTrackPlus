package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Int,
    val amount: Double,
    val date: Date,
    val description: String,
    val categoryId: Long,
    val month: Int,
    val year: Int,

    val receiptPath: String? = null  // Path to stored receipt image
)
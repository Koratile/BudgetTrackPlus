package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey
    val id: Long = 0,
    val uid: String,
    val amount: Double,
    val date: Date,
    val description: String,
    val categoryId: Long,
    val month: Int,
    val year: Int,
    val receiptPath: String? = null
)
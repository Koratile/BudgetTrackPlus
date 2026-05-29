package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Int,
    val month: Int,
    val year: Int,
    val minGoal: Double,
    val maxGoal: Double,
    val payDay: Int = 1
)

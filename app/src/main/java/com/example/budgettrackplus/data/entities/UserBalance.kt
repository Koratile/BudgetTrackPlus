package com.example.budgettrackplus.data.entities

data class UserBalance(
    val userId: String,
    val userName: String,
    val balance: Double  // positive = they owe you, negative = you owe them
)
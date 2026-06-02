package com.example.budgettrackplus.data.repositories

import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.data.entities.FirestoreCategory

fun Category.toFirestore(firebaseId: String = ""): FirestoreCategory {
    return FirestoreCategory(
        id = firebaseId,   // Firestore ID ONLY
        name = name,
        color = color,
        icon = icon
    )
}

fun FirestoreCategory.toEntity(): Category {
    return Category(
        id = 0, // Room will auto-generate OR you manage locally
        uid = id,
        name = name,
        color = color,
        icon = icon
    )
}
package com.example.budgettrackplus.data.repositories

import com.example.budgettrackplus.data.entities.*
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

    fun FirebaseUser.toLocalUser(passwordHash: String = ""): User {
        return User(
            uid = this.uid,
            username = this.username,
            passwordHash = passwordHash
        )
    }

    fun User.toFirebaseUser(email: String = ""): FirebaseUser {
        return FirebaseUser(
            uid = this.uid,
            email = email,
            username = this.username,
            createdAt = System.currentTimeMillis()
        )
    }


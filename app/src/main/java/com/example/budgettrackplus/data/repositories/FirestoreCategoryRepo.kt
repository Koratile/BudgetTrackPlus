package com.example.budgettrackplus.data.repositories

import com.example.budgettrackplus.data.entities.FirestoreCategory
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreCategoryRepo {

    private val db = FirebaseFirestore.getInstance()

    private fun categoryRef(userId: String) =
        db.collection("users")
            .document(userId)
            .collection("categories")

    // CREATE
    suspend fun addCategory(userId: String, name: String) {

        val doc = categoryRef(userId).document()

        val category = FirestoreCategory(
            id = doc.id,
            name = name
        )

        doc.set(category).await()
    }

    // READ
    suspend fun getCategories(userId: String): List<FirestoreCategory> {
        return categoryRef(userId)
            .get()
            .await()
            .documents
            .mapNotNull { it.toObject(FirestoreCategory::class.java) }
    }

    // UPDATE
    suspend fun updateCategory(userId: String, category: FirestoreCategory) {
        categoryRef(userId)
            .document(category.id)
            .set(category)
            .await()
    }

    // DELETE
    suspend fun deleteCategory(userId: String, categoryId: String) {
        categoryRef(userId)
            .document(categoryId)
            .delete()
            .await()
    }
}
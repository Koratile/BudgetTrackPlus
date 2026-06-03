package com.example.budgettrackplus.data.repositories

import android.net.Uri
import com.example.budgettrackplus.data.entities.RemoteCategory
import com.example.budgettrackplus.data.entities.RemoteExpense
import com.example.budgettrackplus.data.entities.SharedBudgetGroup
import com.example.budgettrackplus.data.entities.SharedExpense
import com.example.budgettrackplus.data.entities.UserBalance
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.*

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance().reference

    // ==================== AUTHENTICATION ====================

    val currentUserId: String?
        get() = auth.currentUser?.uid

    val currentUser: com.google.firebase.auth.FirebaseUser?
        get() = auth.currentUser

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user?.uid ?: "")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, password: String, name: String): Result<String> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: ""
            // Save user name to Firestore
            val userMap = hashMapOf(
                "name" to name,
                "email" to email,
                "createdAt" to Timestamp.now()
            )
            db.collection("users").document(userId).set(userMap).await()
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    // ==================== CATEGORIES (Firebase Sync) ====================

    suspend fun addCategoryToFirebase(name: String, color: String = "#1A6B5A", icon: String = "shopping_cart"): Result<String> {
        val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
        return try {
            val category = RemoteCategory(
                name = name,
                color = color,
                icon = icon,
                userId = userId
            )
            val docRef = db.collection("categories").add(category).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCategoriesFromFirebase(): Flow<List<RemoteCategory>> = callbackFlow {
        val userId = currentUserId ?: return@callbackFlow
        val subscription = db.collection("categories")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val categories = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(RemoteCategory::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(categories)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun deleteCategoryFromFirebase(categoryId: String): Result<Unit> {
        return try {
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== EXPENSES (Firebase Sync) ====================

    // Coroutine-based version (for use with lifecycleScope)
    suspend fun addExpenseToFirebaseSuspend(
        amount: Double,
        date: Date,
        description: String,
        categoryId: String,
        categoryName: String,
        receiptImageUri: Uri? = null
    ): Result<String> {
        val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
        return try {
            var receiptUrl: String? = null

            // Upload receipt image if exists
            receiptImageUri?.let { uri ->
                val fileName = "receipts/${userId}/${System.currentTimeMillis()}.jpg"
                val imageRef = storage.child(fileName)
                imageRef.putFile(uri).await()
                receiptUrl = imageRef.downloadUrl.await().toString()
            }

            val expense = RemoteExpense(
                amount = amount,
                date = Timestamp(date),
                description = description,
                categoryId = categoryId,
                categoryName = categoryName,
                userId = userId,
                receiptUrl = receiptUrl
            )
            val docRef = db.collection("expenses").add(expense).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Task-based version (for use with addOnSuccessListener/addOnFailureListener)
    fun addExpenseToFirebase(
        amount: Double,
        date: Date,
        description: String,
        categoryId: String,
        categoryName: String,
        receiptImageUri: Uri?
    ): com.google.android.gms.tasks.Task<String> {
        val userId = auth.currentUser?.uid
            ?: return com.google.android.gms.tasks.Tasks.forException(Exception("User not logged in"))

        val expenseData = hashMapOf(
            "amount" to amount,
            "date" to Timestamp(date),
            "description" to description,
            "categoryId" to categoryId,
            "categoryName" to categoryName,
            "userId" to userId,
            "createdAt" to System.currentTimeMillis()
        )

        // If there's a receipt image, upload it first
        return if (receiptImageUri != null) {
            uploadReceiptImage(receiptImageUri, userId).continueWithTask { uploadTask ->
                if (uploadTask.isSuccessful) {
                    val imageUrl = uploadTask.result
                    expenseData["receiptImageUrl"] = imageUrl
                    db.collection("expenses").add(expenseData)
                } else {
                    com.google.android.gms.tasks.Tasks.forException(
                        uploadTask.exception ?: Exception("Upload failed")
                    )
                }
            }.continueWith { task ->
                if (task.isSuccessful) {
                    task.result.id
                } else {
                    throw task.exception ?: Exception("Failed to add expense")
                }
            }
        } else {
            db.collection("expenses").add(expenseData).continueWith { task ->
                if (task.isSuccessful) {
                    task.result.id
                } else {
                    throw task.exception ?: Exception("Failed to add expense")
                }
            }
        }
    }

    private fun uploadReceiptImage(uri: Uri, userId: String): com.google.android.gms.tasks.Task<String> {
        val storageRef = FirebaseStorage.getInstance().reference
        val imageRef = storageRef.child("receipts/$userId/${System.currentTimeMillis()}.jpg")

        return imageRef.putFile(uri).continueWithTask { task ->
            if (task.isSuccessful) {
                imageRef.downloadUrl
            } else {
                com.google.android.gms.tasks.Tasks.forException(
                    task.exception ?: Exception("Upload failed")
                )
            }
        }.continueWith { task ->
            task.result.toString()
        }
    }

    fun getExpensesFromFirebase(): Flow<List<RemoteExpense>> = callbackFlow {
        val userId = currentUserId ?: return@callbackFlow
        val subscription = db.collection("expenses")
            .whereEqualTo("userId", userId)
            .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val expenses = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(RemoteExpense::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(expenses)
            }
        awaitClose { subscription.remove() }
    }

    fun getExpensesBetweenDates(startDate: Date, endDate: Date): Flow<List<RemoteExpense>> = callbackFlow {
        val userId = currentUserId ?: return@callbackFlow
        val startTimestamp = Timestamp(startDate)
        val endTimestamp = Timestamp(endDate)
        val subscription = db.collection("expenses")
            .whereEqualTo("userId", userId)
            .whereGreaterThanOrEqualTo("date", startTimestamp)
            .whereLessThanOrEqualTo("date", endTimestamp)
            .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val expenses = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(RemoteExpense::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(expenses)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun deleteExpenseFromFirebase(expenseId: String): Result<Unit> {
        return try {
            db.collection("expenses").document(expenseId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== SHARED BUDGETING (YOUR CUSTOM FEATURE) ====================

    suspend fun createSharedBudgetGroup(groupName: String): Result<String> {
        val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
        val userName = getUserName(userId) ?: "User"
        return try {
            val inviteCode = generateInviteCode()
            val group = SharedBudgetGroup(
                groupName = groupName,
                inviteCode = inviteCode,
                createdBy = userId,
                members = listOf(userId),
                memberNames = mapOf(userId to userName)
            )
            val docRef = db.collection("sharedGroups").add(group).await()
            Result.success(inviteCode)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinSharedBudgetGroup(inviteCode: String): Result<String> {
        val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
        val userName = getUserName(userId) ?: "User"
        return try {
            val query = db.collection("sharedGroups")
                .whereEqualTo("inviteCode", inviteCode)
                .limit(1)
                .get()
                .await()

            val document = query.documents.firstOrNull()
            if (document == null) {
                return Result.failure(Exception("Invalid invite code"))
            }

            val group = document.toObject(SharedBudgetGroup::class.java) ?: return Result.failure(Exception("Group not found"))
            val updatedMembers = group.members.toMutableList()
            val updatedMemberNames = group.memberNames.toMutableMap()

            if (!updatedMembers.contains(userId)) {
                updatedMembers.add(userId)
                updatedMemberNames[userId] = userName
            }

            db.collection("sharedGroups").document(document.id)
                .update("members", updatedMembers, "memberNames", updatedMemberNames)
                .await()

            Result.success(document.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMySharedGroups(): Flow<List<SharedBudgetGroup>> = callbackFlow {
        val userId = currentUserId ?: return@callbackFlow
        val subscription = db.collection("sharedGroups")
            .whereArrayContains("members", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val groups = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(SharedBudgetGroup::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(groups)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addSharedExpense(
        amount: Double,
        description: String,
        groupId: String,
        splitBetween: List<String>,
        category: String = "General"
    ): Result<String> {
        val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
        val userName = getUserName(userId) ?: "Unknown"
        return try {
            val expense = SharedExpense(
                amount = amount,
                description = description,
                paidByUserId = userId,
                paidByName = userName,
                splitBetween = splitBetween,
                groupId = groupId,
                category = category
            )
            val docRef = db.collection("sharedExpenses").add(expense).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getSharedExpenses(groupId: String): Flow<List<SharedExpense>> = callbackFlow {
        val subscription = db.collection("sharedExpenses")
            .whereEqualTo("groupId", groupId)
            .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val expenses = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(SharedExpense::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(expenses)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun calculateBalances(groupId: String): List<UserBalance> {
        val groupDoc = db.collection("sharedGroups").document(groupId).get().await()
        val group = groupDoc.toObject(SharedBudgetGroup::class.java) ?: return emptyList()
        val members = group.members
        val expenses = db.collection("sharedExpenses")
            .whereEqualTo("groupId", groupId)
            .get()
            .await()
            .documents
            .mapNotNull { it.toObject(SharedExpense::class.java) }

        val balances = mutableMapOf<String, Double>()
        members.forEach { member ->
            balances[member] = 0.0
        }

        for (expense in expenses) {
            val amountPerPerson = expense.amount / expense.splitBetween.size
            for (userId in expense.splitBetween) {
                if (userId != expense.paidByUserId) {
                    balances[userId] = (balances[userId] ?: 0.0) + amountPerPerson
                    balances[expense.paidByUserId] = (balances[expense.paidByUserId] ?: 0.0) - amountPerPerson
                }
            }
        }

        return balances.map { (userId, balance) ->
            UserBalance(
                userId = userId,
                userName = group.memberNames[userId] ?: userId,
                balance = balance
            )
        }.sortedByDescending { it.balance }
    }

    // ==================== HELPER METHODS ====================

    private suspend fun getUserName(userId: String): String? {
        return try {
            val doc = db.collection("users").document(userId).get().await()
            doc.getString("name")
        } catch (e: Exception) {
            null
        }
    }

    private fun generateInviteCode(): String {
        return UUID.randomUUID().toString().take(8).uppercase()
    }

    // ==================== SYNC LOCAL TO FIREBASE ====================

    suspend fun syncLocalDataToFirebase(
        localCategories: List<Any>, // Replace Any with your local Category class
        localExpenses: List<Any>  // Replace Any with your local Expense class
    ) {
        val userId = currentUserId ?: return
        // Delete all existing remote data for this user
        val existingCategories = db.collection("categories").whereEqualTo("userId", userId).get().await()
        existingCategories.documents.forEach { doc ->
            db.collection("categories").document(doc.id).delete()
        }
        val existingExpenses = db.collection("expenses").whereEqualTo("userId", userId).get().await()
        existingExpenses.documents.forEach { doc ->
            db.collection("expenses").document(doc.id).delete()
        }

        // Upload local categories
        localCategories.forEach { category ->
            // Add your category upload logic here
        }

        // Upload local expenses
        localExpenses.forEach { expense ->
            // Add your expense upload logic here
        }
    }
}
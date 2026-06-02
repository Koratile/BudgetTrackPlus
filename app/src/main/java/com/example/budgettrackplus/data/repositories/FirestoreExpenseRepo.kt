package com.example.budgettrackplus.data.repositories

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.data.entities.Expense
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date

class FirestoreExpenseRepo(context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val expenseDao = database.expenseDao()
    private val categoryDao = database.categoryDao()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun addCategory(
        name: String,
        color: String = "#1A6B5A",
        icon: String = "shopping_cart"
    ): Long {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw Exception("User not logged in")

        val category = Category(uid = uid, name = name, color = color, icon = icon)
        return categoryDao.insertCategory(category)
    }

    fun getAllCategories(): Flow<List<Category>> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return kotlinx.coroutines.flow.flowOf(emptyList())
        return categoryDao.getAllCategories(uid)
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    // -------------------------
    // EXPENSE (Room + Firebase)
    // -------------------------

    suspend fun addExpense(
        amount: Double,
        date: Date,
        description: String,
        categoryId: Long,
        receiptPath: String? = null,
    ): Long {

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val calendar = Calendar.getInstance()
        calendar.time = date

        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)

        // 1. Save locally first (Room)
        val expense = Expense(
            uid = uid,
            amount = amount,
            date = date,
            description = description,
            categoryId = categoryId,
            month = month,
            year = year,
            receiptPath = receiptPath
        )

        val localId: Long = expenseDao.insertExpense(expense)
        val firestore = FirebaseFirestore.getInstance()

        // 2. Save to Firestore
        val expenseMap = hashMapOf(
            "uid" to uid,
            "amount" to amount,
            "date" to date.time,
            "description" to description,
            "categoryId" to categoryId,
            "month" to month,
            "year" to year,
            "receiptPath" to receiptPath
        )

        firestore.collection("users")
            .document(uid.toString())
            .collection("expenses")
            .document(localId.toString())
            .set(expenseMap)

        return localId
    }

    fun getAllExpenses(): Flow<List<Expense>> =
        expenseDao.getAllExpenses()

    fun getExpensesBetweenDates(startDate: Date, endDate: Date): Flow<List<Expense>> =
        expenseDao.getExpensesBetweenDates(startDate, endDate)

    fun searchExpenses(query: String): Flow<List<Expense>> =
        expenseDao.searchExpenses(query)

    suspend fun updateExpense(expense: Expense) {

        expenseDao.updateExpense(expense)

        val updatedMap = hashMapOf(
            "uid" to expense.uid,
            "amount" to expense.amount,
            "date" to expense.date.time,
            "description" to expense.description,
            "categoryId" to expense.categoryId,
            "month" to expense.month,
            "year" to expense.year,
            "receiptPath" to expense.receiptPath
        )

        firestore.collection("users")
            .document(expense.uid.toString())
            .collection("expenses")
            .document(expense.id.toString())
            .set(updatedMap)
    }

    suspend fun deleteExpense(expense: Expense) {

        expenseDao.deleteExpense(expense)

        firestore.collection("users")
            .document(expense.uid.toString())
            .collection("expenses")
            .document(expense.id.toString())
            .delete()
    }

    // -------------------------
    // JOIN (Room)
    // -------------------------

    fun getExpensesWithCategories(): Flow<List<ExpenseWithCategory>> {
        return getAllExpenses().map { expenses ->
            expenses.mapNotNull { expense ->
                val category = categoryDao.getCategoryById(expense.categoryId)
                if (category != null) {
                    _root_ide_package_.com.example.budgettrackplus.data.repositories.ExpenseWithCategory(
                        expense,
                        category
                    )
                } else null
            }
        }
    }

    fun getExpensesWithCategoriesBetweenDates(
        startDate: Date,
        endDate: Date
    ): Flow<List<ExpenseWithCategory>> {
        return getExpensesBetweenDates(startDate, endDate).map { expenses ->
            expenses.mapNotNull { expense ->
                val category = categoryDao.getCategoryById(expense.categoryId)
                if (category != null) {
                    _root_ide_package_.com.example.budgettrackplus.data.repositories.ExpenseWithCategory(
                        expense,
                        category
                    )
                } else null
            }
        }
    }

    // -------------------------
    // FIREBASE SYNC
    // -------------------------

    suspend fun syncExpensesFromFirebase(userId: Int) {

        val snapshot = firestore.collection("users")
            .document(userId.toString())
            .collection("expenses")
            .get()
            .await()

        for (doc in snapshot.documents) {

            val expense = Expense(
                id = doc.id.toLongOrNull() ?: 0,
                uid = userId.toString(),
                amount = doc.getDouble("amount") ?: 0.0,
                date = Date(doc.getLong("date") ?: 0),
                description = doc.getString("description") ?: "",
                categoryId = doc.getLong("categoryId") ?: 0,
                month = doc.getLong("month")?.toInt() ?: 0,
                year = doc.getLong("year")?.toInt() ?: 0,
                receiptPath = doc.getString("receiptPath")
            )

            expenseDao.insertExpense(expense)
        }
    }
}

// -------------------------
// JOIN MODEL
// -------------------------

data class ExpenseWithCategory(
    val expense: Expense,
    val category: Category
)
package com.example.budgettrackplus.fragments.transactions

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.adapters.CategoryWithSpendingAdapter
import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.data.repositories.ExpenseRepository
import com.example.budgettrackplus.data.repositories.ExpenseWithCategory
import com.example.budgettrackplus.repositories.FirebaseRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.util.*

class CategoriesFragment : Fragment() {

    private lateinit var repository: ExpenseRepository
    private lateinit var firebaseRepo: FirebaseRepository
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CategoryWithSpendingAdapter
    private lateinit var categoryNameInput: TextInputEditText
    private lateinit var btnAdd: MaterialButton

    private var categoriesWithSpending = mutableListOf<CategoryWithSpending>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_categories_new, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepository(requireContext())
        firebaseRepo = FirebaseRepository()

        setupViews(view)
        setupRecyclerView()
        setupAddButton()
        loadCategoriesWithSpending()
    }

    private fun setupViews(view: View) {
        recyclerView = view.findViewById(R.id.categoryRecyclerView)
        categoryNameInput = view.findViewById(R.id.categoryNameInput)
        btnAdd = view.findViewById(R.id.btnAddCategory)
    }

    private fun setupRecyclerView() {
        adapter = CategoryWithSpendingAdapter(categoriesWithSpending) { category ->
            showDeleteConfirmation(category)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupAddButton() {
        btnAdd.setOnClickListener {
            val name = categoryNameInput.text.toString().trim()
            if (name.isEmpty()) {
                categoryNameInput.error = "Category name is required"
                return@setOnClickListener
            }
            addCategoryToBoth(name)
        }
    }

    private fun addCategoryToBoth(name: String) {
        lifecycleScope.launch {
            // Show loading state
            btnAdd.isEnabled = false
            btnAdd.text = "Adding..."

            try {
                // 1. Add to local RoomDB first
                val localId = repository.addCategory(name)

                if (localId > 0) {
                    // 2. Add to Firebase
                    val result = firebaseRepo.addCategoryToFirebase(name)

                    result.onSuccess { firebaseId ->
                        Log.d("Categories", "Category synced to Firebase with ID: $firebaseId")
                        Toast.makeText(context, "Category added and synced to cloud!", Toast.LENGTH_SHORT).show()

                        // Clear input and refresh
                        categoryNameInput.text?.clear()
                        loadCategoriesWithSpending()
                    }.onFailure { error ->
                        Log.e("Categories", "Firebase sync failed: ${error.message}")
                        Toast.makeText(
                            context,
                            "Category saved locally but cloud sync failed. Will retry later.",
                            Toast.LENGTH_LONG
                        ).show()
                        categoryNameInput.text?.clear()
                        loadCategoriesWithSpending()
                    }
                } else {
                    Toast.makeText(context, "Failed to add category", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("Categories", "Error adding category", e)
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                btnAdd.isEnabled = true
                btnAdd.text = "Add"
            }
        }
    }

    private fun loadCategoriesWithSpending() {
        lifecycleScope.launch {
            try {
                // Get current month expenses
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                val startOfMonth = calendar.time
                val now = Date()

                // Get all categories from local DB
                val categories = mutableListOf<Category>()
                repository.getAllCategories().collect { cats ->
                    categories.clear()
                    categories.addAll(cats)
                }

                // Get expenses for current month
                val expenses = mutableListOf<ExpenseWithCategory>()
                repository.getExpensesWithCategoriesBetweenDates(startOfMonth, now).collect { exps ->
                    expenses.clear()
                    expenses.addAll(exps)
                }

                // Calculate spending per category
                val spendingMap = mutableMapOf<Long, Double>()
                for (expense in expenses) {
                    val categoryId = expense.expense.categoryId
                    spendingMap[categoryId] = (spendingMap[categoryId] ?: 0.0) + expense.expense.amount
                }

                // Build list with default limits
                categoriesWithSpending.clear()
                for (category in categories) {
                    val spent = spendingMap[category.id] ?: 0.0
                    val limit = getDefaultLimit(category.name)
                    categoriesWithSpending.add(
                        CategoryWithSpending(
                            category = category,
                            spent = spent,
                            limit = limit
                        )
                    )
                }

                adapter.updateList(categoriesWithSpending)

                // Also load from Firebase in background for sync verification
                loadCategoriesFromFirebase()

            } catch (e: Exception) {
                Log.e("Categories", "Error loading categories", e)
                Toast.makeText(context, "Error loading data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadCategoriesFromFirebase() {
        lifecycleScope.launch {
            try {
                firebaseRepo.getCategoriesFromFirebase().collect { firebaseCategories ->
                    Log.d("Categories", "Firebase has ${firebaseCategories.size} categories")
                    // You can use this to sync IDs or check for conflicts
                    firebaseCategories.forEach { fbCategory ->
                        Log.d("Categories", "Firebase category: ${fbCategory.name} (${fbCategory.id})")
                    }
                }
            } catch (e: Exception) {
                Log.e("Categories", "Error loading from Firebase", e)
            }
        }
    }

    private fun getDefaultLimit(categoryName: String): Double {
        return when (categoryName.lowercase()) {
            "groceries" -> 500.0
            "dining", "restaurant" -> 300.0
            "transport" -> 200.0
            "housing", "rent" -> 900.0
            "shopping" -> 200.0
            "utilities" -> 150.0
            "entertainment" -> 250.0
            "health" -> 300.0
            else -> 500.0
        }
    }

    private fun showDeleteConfirmation(category: CategoryWithSpending) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Category")
            .setMessage("Delete '${category.category.name}'? Expenses will remain but show as uncategorized.")
            .setPositiveButton("Delete") { _, _ ->
                deleteCategoryFromBoth(category)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteCategoryFromBoth(category: CategoryWithSpending) {
        lifecycleScope.launch {
            try {
                // 1. Delete from local RoomDB
                repository.deleteCategory(category.category)

                // 2. Try to delete from Firebase (all categories with this name for current user)
                // Note: This requires knowing the Firebase document ID
                // Since we don't store firebaseId locally, we'll log this
                Log.d("Categories", "Category '${category.category.name}' deleted from local DB")

                Toast.makeText(context, "Category deleted locally", Toast.LENGTH_SHORT).show()

                // 3. Refresh the list
                loadCategoriesWithSpending()

            } catch (e: Exception) {
                Log.e("Categories", "Error deleting category", e)
                Toast.makeText(context, "Error deleting category: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun refreshCategories() {
        loadCategoriesWithSpending()
    }

    data class CategoryWithSpending(
        val category: Category,
        val spent: Double,
        val limit: Double
    )
}
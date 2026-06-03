package com.example.budgettrackplus.fragments.transactions

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.adapters.CategorySpendingAdapter
import com.example.budgettrackplus.data.entities.CategorySpending
import com.example.budgettrackplus.data.repositories.ExpenseRepo
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class CategoriesFragment : Fragment() {

    private lateinit var repository: ExpenseRepo
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CategorySpendingAdapter
    private lateinit var categoryNameInput: TextInputEditText
    private lateinit var btnAdd: MaterialButton

    private var categoriesWithSpending = mutableListOf<CategorySpending>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_categories_new, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepo(requireContext())

        setupViews(view)
        setupAddButton()
        loadCategoriesWithSpending()
    }

    private fun setupViews(view: View) {
        recyclerView = view.findViewById(R.id.categoryRecyclerView)
        categoryNameInput = view.findViewById(R.id.categoryNameInput)
        btnAdd = view.findViewById(R.id.btnAddCategory)
    }

    private fun setupAddButton() {
        btnAdd.setOnClickListener {
            val name = categoryNameInput.text.toString().trim()
            if (name.isEmpty()) {
                categoryNameInput.error = "Category name is required"
                return@setOnClickListener
            }
            addCategory(name)
        }
    }

    private fun addCategory(name: String) {
        lifecycleScope.launch {
            btnAdd.isEnabled = false
            btnAdd.text = "Adding..."
            try {
                val localId = repository.addCategory(name)
                if (localId > 0) {
                    Toast.makeText(context, "Category added!", Toast.LENGTH_SHORT).show()
                    categoryNameInput.text?.clear()
                    loadCategoriesWithSpending()
                }
            } catch (e: Exception) {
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
                val calendar = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                }
                val startOfMonth = calendar.time
                val now = Date()

                repository.getAllCategories().collectLatest { categories ->
                    repository.getExpensesWithCategoriesBetweenDates(startOfMonth, now)
                        .collectLatest { expenses ->
                            val spendingMap = expenses.groupBy { it.expense.categoryId }
                                .mapValues { entry -> entry.value.sumOf { it.expense.amount } }

                            categoriesWithSpending.clear()
                            for (category in categories) {
                                val spent = spendingMap[category.id] ?: 0.0
                                val limit = getDefaultLimit(category.name)
                                categoriesWithSpending.add(
                                    CategorySpending(
                                        categoryId = category.id,
                                        categoryName = category.name,
                                        totalSpent = spent,
                                        budgetLimit = limit,
                                        isOverspent = spent > limit
                                    )
                                )
                            }
                            adapter.updateData(categoriesWithSpending)
                        }
                }
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    getString(R.string.error_loading_categories),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    fun refreshCategories() {
        lifecycleScope.launch {
            try {
                // Clear current list to avoid stale data
                categoriesWithSpending.clear()
                adapter.updateData(categoriesWithSpending)

                // Reload categories with spending calculation
                loadCategoriesWithSpending()

                Toast.makeText(context, "Categories refreshed", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Error refreshing categories: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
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
}

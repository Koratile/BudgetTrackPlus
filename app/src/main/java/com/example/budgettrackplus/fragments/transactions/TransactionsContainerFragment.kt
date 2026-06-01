package com.example.budgettrackplus.fragments.transactions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.budgettrackplus.R
import com.example.budgettrackplus.ExpenseRepository
import com.example.budgettrackplus.adapters.TransactionsPagerAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class TransactionsContainerFragment : Fragment() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var repository: ExpenseRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_transactions_container, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepository(requireContext())

        viewPager = view.findViewById(R.id.viewPager)
        tabLayout = view.findViewById(R.id.tabLayout)
        fabAdd = view.findViewById(R.id.fabAdd)

        setupViewPager()
        setupFAB()
    }

    private fun setupViewPager() {
        val adapter = TransactionsPagerAdapter(requireActivity())
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Categories"
                1 -> "Expenses"
                else -> ""
            }
        }.attach()
    }

    private fun setupFAB() {
        fabAdd.setOnClickListener {
            val currentTab = viewPager.currentItem

            when (currentTab) {
                0 -> showAddCategoryDialog()
                1 -> showAddExpenseDialog()
            }
        }
    }

    private fun showAddCategoryDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_category, null)
        val etCategoryName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCategoryName)

        AlertDialog.Builder(requireContext())
            .setTitle("Add Category")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etCategoryName.text.toString().trim()
                if (name.isNotEmpty()) {
                    lifecycleScope.launch {
                        val id = repository.addCategory(name)
                        if (id > 0) {
                            Toast.makeText(requireContext(), "Category added", Toast.LENGTH_SHORT).show()
                            refreshCategoriesFragment()
                        } else {
                            Toast.makeText(requireContext(), "Failed to add category", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(requireContext(), "Category name required", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddExpenseDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_expense_quick, null)
        val etAmount = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAmount)
        val etDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDescription)
        val etCategory = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCategory)

        AlertDialog.Builder(requireContext())
            .setTitle("Add Expense")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val amount = etAmount.text.toString().toDoubleOrNull()
                val description = etDescription.text.toString().trim()
                val categoryName = etCategory.text.toString().trim()

                if (amount != null && amount > 0 && categoryName.isNotEmpty()) {
                    lifecycleScope.launch {
                        try {
                            var categoryId = -1L
                            repository.getAllCategories().collect { categories ->
                                val existingCategory = categories.find {
                                    it.name.equals(categoryName, ignoreCase = true)
                                }
                                categoryId = existingCategory?.id ?: repository.addCategory(categoryName)
                            }

                            if (categoryId > 0) {
                                val expenseId = repository.addExpense(
                                    amount = amount,
                                    date = java.util.Date(),
                                    description = description,
                                    categoryId = categoryId
                                )
                                if (expenseId > 0) {
                                    Toast.makeText(requireContext(), "Expense added", Toast.LENGTH_SHORT).show()
                                    refreshExpensesFragment()
                                }
                            }
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(requireContext(), "Valid amount and category required", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun refreshCategoriesFragment() {
        val adapter = viewPager.adapter as? TransactionsPagerAdapter
        val categoriesFragment = adapter?.getFragment(0) as? CategoriesFragment
        categoriesFragment?.refreshCategories()
    }

    private fun refreshExpensesFragment() {
        val adapter = viewPager.adapter as? TransactionsPagerAdapter
        val expensesFragment = adapter?.getFragment(1) as? com.example.budgettrackplus.ExpensesFragment
        // Call a public method - you need to add this method to ExpensesFragment
        expensesFragment?.let {
            // Option 1: If you added refreshExpenses() method
            // it.refreshExpenses()

            // Option 2: If you made loadExpenses() public
            it.loadExpenses()
        }
    }
}
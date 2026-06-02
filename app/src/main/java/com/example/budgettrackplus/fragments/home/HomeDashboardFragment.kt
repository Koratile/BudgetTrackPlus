package com.example.budgettrackplus.fragments.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.repositories.ExpenseRepository
import com.example.budgettrackplus.data.repositories.ExpenseWithCategory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HomeDashboardFragment : Fragment() {

    private lateinit var repository: ExpenseRepository
    private lateinit var tvMonthlyBudget: TextView
    private lateinit var tvRemaining: TextView
    private lateinit var tvSpent: TextView
    private lateinit var tvWeeklyInsight: TextView
    private lateinit var categoryRecyclerView: RecyclerView
    private lateinit var tvGreetingName: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepository(requireContext())

        tvMonthlyBudget = view.findViewById(R.id.tvMonthlyBudget)
        tvRemaining = view.findViewById(R.id.tvRemaining)
        tvSpent = view.findViewById(R.id.tvSpent)
        tvWeeklyInsight = view.findViewById(R.id.tvWeeklyInsight)
        categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView)
        tvGreetingName = view.findViewById(R.id.tvGreetingName)

        // Set greeting name (you can get from Firebase later)
        tvGreetingName.text = "User"

        setupCategoryRecyclerView()
        observeExpenseChanges()  // ← This watches for real-time changes
    }

    private fun setupCategoryRecyclerView() {
        categoryRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun observeExpenseChanges() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startOfMonth = calendar.time
            val now = Date()

            // This will automatically update whenever expenses change
            repository.getExpensesWithCategoriesBetweenDates(startOfMonth, now)
                .collect { expenses ->
                    Log.d("HomeDashboard", "Updating dashboard with ${expenses.size} expenses")
                    updateDashboard(expenses)
                }
        }
    }

    private fun updateDashboard(expenses: List<ExpenseWithCategory>) {
        // Calculate totals
        val totalSpent = expenses.sumOf { it.expense.amount }
        val monthlyBudget = 3500.0 // Get from budget settings
        val remaining = monthlyBudget - totalSpent
        val percentageUsed = if (monthlyBudget > 0) (totalSpent / monthlyBudget) * 100 else 0.0

        // Update TextViews
        tvMonthlyBudget.text = String.format("R %.2f", monthlyBudget)
        tvRemaining.text = String.format("R %.2f remaining", remaining)
        tvSpent.text = String.format("R %.2f spent (%.0f%%)", totalSpent, percentageUsed)

        // Calculate spending by category
        val categoryTotals = mutableMapOf<String, Double>()
        for (expense in expenses) {
            val categoryName = expense.category.name
            categoryTotals[categoryName] = (categoryTotals[categoryName] ?: 0.0) + expense.expense.amount
        }

        // Find highest spending category for insight
        val highestCategory = categoryTotals.maxByOrNull { it.value }
        if (highestCategory != null && expenses.isNotEmpty()) {
            tvWeeklyInsight.text = "Highest spend: ${highestCategory.key} (R${String.format("%.0f", highestCategory.value)}). " +
                    "On track to save R${String.format("%.0f", remaining)} this month!"
        } else if (expenses.isEmpty()) {
            tvWeeklyInsight.text = "No expenses yet. Go to Transactions tab to add your first expense!"
        } else {
            tvWeeklyInsight.text = "Keep tracking your expenses to see insights!"
        }

        // Update category spending list (you can create an adapter for this)
        updateCategoryList(categoryTotals)
    }

    private fun updateCategoryList(categoryTotals: MutableMap<String, Double>) {
        // Sort by highest spending first
        val sortedCategories = categoryTotals.toList().sortedByDescending { it.second }.take(5)

        // For now, just log it. You can create a proper adapter here.
        Log.d("HomeDashboard", "Top categories: $sortedCategories")

        // If you want to display them in the RecyclerView, create an adapter:
        // val adapter = CategorySummaryAdapter(sortedCategories)
        // categoryRecyclerView.adapter = adapter
    }
}
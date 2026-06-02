package com.example.budgettrackplus.fragments.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.ExpenseRepository
import com.example.budgettrackplus.data.ExpenseWithCategory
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

    private val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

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

        setupCategoryRecyclerView()
        loadDashboardData()
    }

    private fun setupCategoryRecyclerView() {
        categoryRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun loadDashboardData() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            val startOfMonth = calendar.time
            val now = Date()

            repository.getExpensesWithCategoriesBetweenDates(startOfMonth, now)
                .collect { expenses ->
                    updateUI(expenses)
                }
        }
    }

    private fun updateUI(expenses: List<ExpenseWithCategory>) {
        val totalSpent = expenses.sumOf { it.expense.amount }
        val monthlyBudget = 3500.0 // Get from shared prefs or budget settings
        val remaining = monthlyBudget - totalSpent

        tvMonthlyBudget.text = String.format("R %.2f", monthlyBudget)
        tvRemaining.text = String.format("R %.2f remaining", remaining)
        tvSpent.text = String.format("R %.2f spent", totalSpent)

        // Calculate highest category
        val categoryTotals = mutableMapOf<String, Double>()
        for (expense in expenses) {
            val categoryName = expense.category.name
            categoryTotals[categoryName] = (categoryTotals[categoryName] ?: 0.0) + expense.expense.amount
        }

        val highestCategory = categoryTotals.maxByOrNull { it.value }
        if (highestCategory != null) {
            tvWeeklyInsight.text = "Highest spend: ${highestCategory.key} (R${String.format("%.0f", highestCategory.value)}). On track to save R${String.format("%.0f", remaining)} this month!"
        }
    }
}
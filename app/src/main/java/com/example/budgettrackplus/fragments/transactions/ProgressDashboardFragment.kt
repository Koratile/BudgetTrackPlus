package com.example.budgettrackplus.fragments.transactions

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.*
import com.example.budgettrackplus.utils.Constants
import com.example.budgettrackplus.utils.DateUtils
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import androidx.core.graphics.toColorInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class ProgressDashboardFragment : Fragment() {

    private lateinit var circularProgress: CircularProgressBar
    private lateinit var tvPercentageUsed: TextView
    private lateinit var tvBudgetStatus: TextView
    private lateinit var tvTotalBudget: TextView
    private lateinit var tvTotalSpent: TextView
    private lateinit var tvRemaining: TextView
    private lateinit var tvDaysLeft: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoData: TextView
    private lateinit var btnRefresh: ImageButton

    private lateinit var database: AppDatabase
    private lateinit var categoryProgressAdapter: CategoryProgressAdapter

    private lateinit var currentUserId: String
    private var currentBudget: Budget? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_category_spendchart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentUserId =
            com.google.firebase.auth.FirebaseAuth
                .getInstance()
                .currentUser?.uid ?: ""

        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadDashboardData()
    }

    private fun initViews(view: View) {
        circularProgress = view.findViewById(R.id.circularProgress)
        tvPercentageUsed = view.findViewById(R.id.tvPercentageUsed)
        tvBudgetStatus = view.findViewById(R.id.tvBudgetStatus)
        tvTotalBudget = view.findViewById(R.id.tvTotalBudget)
        tvTotalSpent = view.findViewById(R.id.tvTotalSpent)
        tvRemaining = view.findViewById(R.id.tvRemaining)
        tvDaysLeft = view.findViewById(R.id.tvDaysLeft)
        recyclerView = view.findViewById(R.id.rvCategoryProgress)
        progressBar = view.findViewById(R.id.progressBar)
        tvNoData = view.findViewById(R.id.tvNoData)
        btnRefresh = view.findViewById(R.id.btnRefresh)

        database = AppDatabase.getDatabase(requireContext())
    }

    private fun setupRecyclerView() {
        categoryProgressAdapter = CategoryProgressAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = categoryProgressAdapter
    }

    private fun setupListeners() {
        btnRefresh.setOnClickListener {
            loadDashboardData()
        }
    }

    private fun loadDashboardData() {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                val currentMonth = DateUtils.getCurrentMonth()
                val currentYear = DateUtils.getCurrentYear()

                // Get budget - FIXED: Pass all three parameters
                currentBudget = database.budgetDao().getBudget(
                    userId = currentUserId,  // Add userId
                    month = currentMonth,    // Add month
                    year = currentYear       // Add year
                )

                // Get expenses
                val expenses = database.expenseDao().getExpensesByMonth(
                    uid = currentUserId,   // Add userId
                    month = currentMonth,     // Add month
                    year = currentYear        // Add year
                )

                // Get categories and limits
                val categories = database.categoryDao()
                    .getAllCategories(currentUserId)
                    .first()
                val limits = database.categoryDao().getAllLimitsForMonth(
                    month = currentMonth,
                    year = currentYear,
                    userId = currentUserId
                ).first()

                if (currentBudget == null && limits.isEmpty()) {
                    tvNoData.visibility = View.VISIBLE
                    tvNoData.text = "No budget set.\nGo to Budget Goals to set your monthly budget"
                } else {
                    tvNoData.visibility = View.GONE
                    updateOverallProgress(expenses as List<Expense>, currentBudget)
                    updateCategoryProgress(expenses, categories, limits, currentBudget)
                    updateDaysLeft()
                }

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
    private fun updateOverallProgress(expenses: List<Expense>, budget: Budget?) {
        if (budget == null) {
            circularProgress.progress = 0f
            tvPercentageUsed.text = "0%"
            tvBudgetStatus.text = "No Budget Set"
            tvTotalBudget.text = formatCurrency(0.0)
            tvTotalSpent.text = formatCurrency(0.0)
            tvRemaining.text = formatCurrency(0.0)
            return
        }

        val totalSpent = expenses.sumOf { it.amount }
        val totalBudget = budget.maxGoal
        val percentage = if (totalBudget > 0) ((totalSpent / totalBudget) * 100).toFloat() else 0f

        circularProgress.progress = percentage
        tvPercentageUsed.text = String.format(Locale.getDefault(), "%.1f%%", percentage)

        val remaining = (totalBudget - totalSpent).coerceAtLeast(0.0)
        tvTotalBudget.text = formatCurrency(totalBudget)
        tvTotalSpent.text = formatCurrency(totalSpent)
        tvRemaining.text = formatCurrency(remaining)

        when {
            percentage >= 100 -> {
                tvBudgetStatus.text = "Over Budget!"
                tvBudgetStatus.setTextColor(Constants.COLOR_DANGER.toColorInt())
                circularProgress.progressBarColor = Constants.COLOR_DANGER.toColorInt()
            }
            percentage >= 75 -> {
                tvBudgetStatus.text = "Getting Close!"
                tvBudgetStatus.setTextColor(Constants.COLOR_WARNING.toColorInt())
                circularProgress.progressBarColor = Constants.COLOR_WARNING.toColorInt()
            }
            else -> {
                tvBudgetStatus.text = "On Track!"
                tvBudgetStatus.setTextColor(Constants.COLOR_SUCCESS.toColorInt())
                circularProgress.progressBarColor = Constants.COLOR_SUCCESS.toColorInt()
            }
        }
    }

    private fun updateCategoryProgress(
        expenses: List<Expense>,
        categories: List<Category>,
        limits: List<CategoryLimit>,
        budget: Budget?
    ) {
        val spentByCategory = expenses.groupBy { it.categoryId }
            .mapValues { it.value.sumOf { expense -> expense.amount } }

        val progressItems = mutableListOf<CategoryProgressItem>()

        // Process categories with limits
        limits.forEach { limit ->
            val category = categories.find { it.id == limit.categoryId }
            val spent = spentByCategory[limit.categoryId] ?: 0.0
            val percentage = if (limit.maxLimit > 0) ((spent / limit.maxLimit) * 100).toFloat() else 0f

            progressItems.add(
                CategoryProgressItem(
                    categoryName = category?.name ?: "Unknown",
                    categoryColor = category?.color ?: "#999999",
                    spent = spent,
                    limit = limit.maxLimit,
                    percentage = percentage,
                    isOverBudget = percentage >= 100
                )
            )
        }

        // Also show categories without limits if they have expenses
        val categoriesWithLimits = limits.map { it.categoryId }.toSet()
        spentByCategory.filter { it.key !in categoriesWithLimits }.forEach { (categoryId, spent) ->
            val category = categories.find { it.id == categoryId }
            progressItems.add(
                CategoryProgressItem(
                    categoryName = category?.name ?: "Unknown",
                    categoryColor = category?.color ?: "#999999",
                    spent = spent,
                    limit = budget?.maxGoal ?: spent,
                    percentage = if ((budget?.maxGoal ?: spent) > 0) ((spent / (budget?.maxGoal ?: spent)) * 100).toFloat() else 0f,
                    isOverBudget = false,
                    isUnlimited = true
                )
            )
        }

        categoryProgressAdapter.submitList(progressItems.sortedByDescending { it.percentage })
    }

    private fun updateDaysLeft() {
        val payDay = requireContext().getSharedPreferences(Constants.PREFS_NAME, 0)
            .getInt(Constants.KEY_PAY_DAY, Constants.DEFAULT_PAY_DAY)

        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)

        val daysLeft = if (currentDay <= payDay) {
            payDay - currentDay
        } else {
            val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            (daysInMonth - currentDay) + payDay
        }

        tvDaysLeft.text = if (daysLeft == 0) {
            "Budget cycle ends today"
        } else {
            "$daysLeft days left in budget cycle"
        }
    }

    private fun formatCurrency(amount: Double): String {
        val currencySymbol = NumberFormat.getCurrencyInstance().currency?.symbol ?: "R"
        return String.format(Locale.getDefault(), "%s %,.2f", currencySymbol, amount)
    }


    data class CategoryProgressItem(
        val categoryName: String,
        val categoryColor: String,
        val spent: Double,
        val limit: Double,
        val percentage: Float,
        val isOverBudget: Boolean,
        val isUnlimited: Boolean = false
    )

    inner class CategoryProgressAdapter : RecyclerView.Adapter<CategoryProgressAdapter.ViewHolder>() {

        private var items = listOf<CategoryProgressItem>()

        fun submitList(newItems: List<CategoryProgressItem>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category_progress, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val viewColor: View = itemView.findViewById(R.id.viewCategoryColor)
            private val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
            private val tvSpent: TextView = itemView.findViewById(R.id.tvSpent)
            private val tvLimit: TextView = itemView.findViewById(R.id.tvLimit)
            private val progressBar: ProgressBar = itemView.findViewById(R.id.progressCategory)
            private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
            private val tvPercentage: TextView = itemView.findViewById(R.id.tvPercentage)

            fun bind(item: CategoryProgressItem) {
                viewColor.setBackgroundColor(item.categoryColor.toColorInt())
                tvCategoryName.text = item.categoryName
                tvSpent.text = formatCurrency(item.spent)

                if (item.isUnlimited) {
                    tvLimit.text = "No limit set"
                    tvStatus.text = "No Limit"
                    tvStatus.setTextColor(Constants.COLOR_ACCENT.toColorInt())
                } else {
                    tvLimit.text = "Limit: ${formatCurrency(item.limit)}"

                    val percentageInt = item.percentage.toInt()
                    tvPercentage.text = String.format(Locale.getDefault(), "%d%%", percentageInt)
                    progressBar.progress = percentageInt.coerceAtMost(100)

                    if (item.isOverBudget) {
                        tvStatus.text = "Over Budget!"
                        tvStatus.setTextColor(Constants.COLOR_DANGER.toColorInt())
                        progressBar.progressTintList = ColorStateList.valueOf(Constants.COLOR_DANGER.toColorInt())
                    } else {
                        tvStatus.text = "On Track"
                        tvStatus.setTextColor(Constants.COLOR_SUCCESS.toColorInt())
                        progressBar.progressTintList = ColorStateList.valueOf(Constants.COLOR_SUCCESS.toColorInt())
                    }
                }
            }
        }
    }
}
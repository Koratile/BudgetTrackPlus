package com.example.budgettrackplus.fragments.dashboard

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

    private var currentUserId: Int = 1 // TODO: Replace with actual logged-in user ID
    private var currentBudget: Budget? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_category_spendchart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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

                val data = withContext(Dispatchers.IO) {
                    // Get budget
                    val budget = database.budgetDao().getBudget(
                        userId = currentUserId,
                        month = currentMonth,
                        year = currentYear
                    )

                    // Get expenses
                    val expenses = database.expenseDao().getExpensesByMonth(
                        userId = currentUserId,
                        month = currentMonth,
                        year = currentYear
                    ).first()

                    // Get categories and limits
                    val categories = database.categoryDao().getAllCategories().first()
                    val limits = database.categoryLimitDao().getAllLimitsForMonth(
                        month = currentMonth,
                        year = currentYear,
                        userId = currentUserId
                    ).first()

                    Triple(budget, expenses, Pair(categories, limits))
                }

                currentBudget = data.first
                val expenses = data.second
                val categories = data.third.first
                val limits = data.third.second

                if (currentBudget == null && limits.isEmpty()) {
                    tvNoData.visibility = View.VISIBLE
                    tvNoData.text = "No budget set.\nGo to Budget Goals to set your monthly budget"
                } else {
                    tvNoData.visibility = View.GONE
                    updateOverallProgress(expenses, currentBudget)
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

    // Enhanced overall progress with minGoal awareness and richer status messages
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
        val minGoal = budget.minGoal
        val percentage = if (totalBudget > 0) ((totalSpent / totalBudget) * 100).toFloat() else 0f

        circularProgress.progress = percentage
        tvPercentageUsed.text = String.format(Locale.getDefault(), "%.1f%%", percentage)

        val remaining = (totalBudget - totalSpent).coerceAtLeast(0.0)
        tvTotalBudget.text = formatCurrency(totalBudget)
        tvTotalSpent.text = formatCurrency(totalSpent)
        tvRemaining.text = formatCurrency(remaining)

        // Enhanced status messages
        val statusMessage = when {
            totalSpent > totalBudget -> {
                val overspent = totalSpent - totalBudget
                "⚠️ Over budget by ${formatCurrency(overspent)}!"
            }
            percentage >= 90f -> {
                val left = totalBudget - totalSpent
                "⚠️ Near limit! Only ${formatCurrency(left)} left"
            }
            totalSpent < minGoal -> {
                val under = minGoal - totalSpent
                "💡 You're ${formatCurrency(under)} below your minimum goal"
            }
            else -> {
                "✅ On track! ${formatCurrency(remaining)} remaining"
            }
        }
        tvBudgetStatus.text = statusMessage

        // Set colors based on progress
        when {
            percentage >= 100 -> {
                tvBudgetStatus.setTextColor(Constants.COLOR_DANGER.toColorInt())
                circularProgress.progressBarColor = Constants.COLOR_DANGER.toColorInt()
            }
            percentage >= 75 -> {
                tvBudgetStatus.setTextColor(Constants.COLOR_WARNING.toColorInt())
                circularProgress.progressBarColor = Constants.COLOR_WARNING.toColorInt()
            }
            else -> {
                tvBudgetStatus.setTextColor(Constants.COLOR_SUCCESS.toColorInt())
                circularProgress.progressBarColor = Constants.COLOR_SUCCESS.toColorInt()
            }
        }
    }

    // Refactored category progress with richer status messages and unlimited handling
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

            // Enhanced status message
            val statusMessage = when {
                spent > limit.maxLimit -> {
                    val overspent = spent - limit.maxLimit
                    "⚠️ Over by ${formatCurrency(overspent)}!"
                }
                percentage >= 90f -> {
                    val left = limit.maxLimit - spent
                    "⚠️ Near limit! Only ${formatCurrency(left)} left"
                }
                spent == 0.0 -> {
                    "💡 No spending yet"
                }
                else -> {
                    "✅ On track"
                }
            }

            progressItems.add(
                CategoryProgressItem(
                    categoryName = category?.name ?: "Unknown",
                    categoryColor = category?.color ?: "#999999",
                    spent = spent,
                    limit = limit.maxLimit,
                    percentage = percentage,
                    isOverBudget = spent > limit.maxLimit,
                    statusMessage = statusMessage
                )
            )
        }

        // Also show categories without limits if they have expenses
        val categoriesWithLimits = limits.map { it.categoryId }.toSet()
        spentByCategory.filter { it.key !in categoriesWithLimits }.forEach { (categoryId, spent) ->
            val category = categories.find { it.id == categoryId }
            val statusMessage = if (spent == 0.0) {
                "💡 No spending yet"
            } else {
                "ℹ️ Unlimited category"
            }

            val limitForDisplay = budget?.maxGoal ?: spent
            val percentage = if (limitForDisplay > 0) ((spent / limitForDisplay) * 100).toFloat() else 0f

            progressItems.add(
                CategoryProgressItem(
                    categoryName = category?.name ?: "Unknown",
                    categoryColor = category?.color ?: "#999999",
                    spent = spent,
                    limit = limitForDisplay,
                    percentage = percentage,
                    isOverBudget = false,
                    isUnlimited = true,
                    statusMessage = statusMessage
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
        val isUnlimited: Boolean = false,
        val statusMessage: String = ""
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
                } else {
                    tvLimit.text = "Limit: ${formatCurrency(item.limit)}"
                }

                val percentageInt = item.percentage.toInt().coerceAtLeast(0)
                tvPercentage.text = String.format(Locale.getDefault(), "%d%%", percentageInt)
                progressBar.progress = percentageInt.coerceAtMost(100)

                // Display the provided status message
                tvStatus.text = item.statusMessage

                // Color the status and progress bar according to state
                when {
                    item.isUnlimited -> {
                        tvStatus.setTextColor(Constants.COLOR_ACCENT.toColorInt())
                        progressBar.progressTintList = ColorStateList.valueOf(Constants.COLOR_ACCENT.toColorInt())
                    }
                    item.isOverBudget -> {
                        tvStatus.setTextColor(Constants.COLOR_DANGER.toColorInt())
                        progressBar.progressTintList = ColorStateList.valueOf(Constants.COLOR_DANGER.toColorInt())
                    }
                    item.percentage >= 90f -> {
                        tvStatus.setTextColor(Constants.COLOR_WARNING.toColorInt())
                        progressBar.progressTintList = ColorStateList.valueOf(Constants.COLOR_WARNING.toColorInt())
                    }
                    else -> {
                        tvStatus.setTextColor(Constants.COLOR_SUCCESS.toColorInt())
                        progressBar.progressTintList = ColorStateList.valueOf(Constants.COLOR_SUCCESS.toColorInt())
                    }
                }
            }
        }
    }
}

package com.example.budgettrackplus.fragments.reports

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.data.entities.Expense
import com.example.budgettrackplus.utils.DateUtils
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class CategorySpendingFragment : Fragment() {

    private lateinit var pieChart: PieChart
    private lateinit var recyclerView: RecyclerView
    private lateinit var tabLayout: TabLayout
    private lateinit var spinnerPeriod: Spinner
    private lateinit var btnFilter: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvTotalSpent: TextView
    private lateinit var tvNoData: TextView

    private lateinit var database: AppDatabase
    private lateinit var spendingAdapter: CategorySpendingAdapter

    private var currentViewMode = 0 // 0 = Chart, 1 = List
    private var currentMonth = DateUtils.getCurrentMonth()
    private var currentYear = DateUtils.getCurrentYear()
    private var currentUserId: Int = 1 // TODO: Get from login

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_category_spending, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        setupTabLayout()
        setupPeriodSpinner()
        setupListeners()
        loadData()
    }

    private fun initViews(view: View) {
        pieChart = view.findViewById(R.id.pieChart)
        recyclerView = view.findViewById(R.id.rvCategorySpending)
        tabLayout = view.findViewById(R.id.tabLayout)
        spinnerPeriod = view.findViewById(R.id.spinnerPeriod)
        btnFilter = view.findViewById(R.id.btnApplyFilter)
        progressBar = view.findViewById(R.id.progressBar)
        tvTotalSpent = view.findViewById(R.id.tvTotalSpent)
        tvNoData = view.findViewById(R.id.tvNoData)

        database = AppDatabase.Companion.getDatabase(requireContext())
    }

    private fun setupRecyclerView() {
        spendingAdapter = CategorySpendingAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = spendingAdapter
    }

    private fun setupTabLayout() {
        tabLayout.addTab(tabLayout.newTab().setText("Chart View"))
        tabLayout.addTab(tabLayout.newTab().setText("List View"))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentViewMode = tab?.position ?: 0
                if (currentViewMode == 0) {
                    pieChart.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    pieChart.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
                loadData()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupPeriodSpinner() {
        val periods = arrayOf("This Month", "Last Month", "This Year", "Custom")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, periods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPeriod.adapter = adapter
    }

    private fun setupListeners() {
        btnFilter.setOnClickListener {
            updatePeriod()
        }
    }

    private fun updatePeriod() {
        val selectedPeriod = spinnerPeriod.selectedItemPosition
        val calendar = Calendar.getInstance()

        when (selectedPeriod) {
            0 -> { // This Month
                currentMonth = calendar.get(Calendar.MONTH) + 1
                currentYear = calendar.get(Calendar.YEAR)
            }
            1 -> { // Last Month
                calendar.add(Calendar.MONTH, -1)
                currentMonth = calendar.get(Calendar.MONTH) + 1
                currentYear = calendar.get(Calendar.YEAR)
            }
            2 -> { // This Year
                currentMonth = 0 // All months
                currentYear = calendar.get(Calendar.YEAR)
            }
            3 -> { // Custom - show dialog
                showCustomDatePicker()
                return
            }
        }
        loadData()
    }

    private fun showCustomDatePicker() {
        // Simple implementation - can be enhanced with DatePickerDialog
        Toast.makeText(requireContext(), "Date picker coming soon", Toast.LENGTH_SHORT).show()
    }

    private fun loadData() {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                val expenses = if (currentMonth == 0) {
                    database.expenseDao().getExpensesByYear(currentUserId, currentYear).first()
                } else {
                    database.expenseDao().getExpensesByMonth(currentUserId, currentMonth, currentYear).first()
                }

                val categories = database.categoryDao().getAllCategories().first()

                // Limits currently unused in this view but kept for future expansion
                if (currentMonth != 0) {
                    database.categoryLimitDao().getAllLimitsForMonth(currentMonth, currentYear, currentUserId).first()
                }

                val spendingData = calculateSpendingByCategory(expenses, categories)
                val totalSpent = spendingData.sumOf { it.spent }

                val currencySymbol = "R"
                tvTotalSpent.text = String.Companion.format(
                    Locale.getDefault(), "%s %,.2f",
                    currencySymbol,
                    totalSpent)

                if (spendingData.isEmpty()) {
                    tvNoData.visibility = View.VISIBLE
                    pieChart.visibility = View.GONE
                    recyclerView.visibility = View.GONE
                } else {
                    tvNoData.visibility = View.GONE
                    if (currentViewMode == 0) {
                        setupPieChart(spendingData)
                    } else {
                        spendingAdapter.submitList(spendingData)
                    }
                }

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun calculateSpendingByCategory(
        expenses: List<Expense>,
        categories: List<Category>
    ): List<CategorySpending> {
        val spendingMap = mutableMapOf<Long, Double>()

        expenses.forEach { expense ->
            spendingMap[expense.categoryId] = spendingMap.getOrDefault(expense.categoryId, 0.0) + expense.amount
        }

        val totalAllSpent = spendingMap.values.sum()
        if (totalAllSpent == 0.0) return emptyList()

        return spendingMap.map { (categoryId, spent) ->
            val category = categories.find { it.id == categoryId }
            CategorySpending(
                categoryId = categoryId.toInt(),
                categoryName = category?.name ?: "Unknown",
                categoryColor = category?.color ?: "#999999",
                spent = spent,
                percentage = (spent / totalAllSpent) * 100
            )
        }.sortedByDescending { it.spent }
    }

    private fun setupPieChart(data: List<CategorySpending>) {
        val entries = mutableListOf<PieEntry>()
        val colors = mutableListOf<Int>()

        data.forEach { spending ->
            entries.add(PieEntry(spending.percentage.toFloat(), spending.categoryName))
            colors.add(spending.categoryColor.toColorInt())
        }

        val dataSet = PieDataSet(entries, "Categories")
        dataSet.colors = colors
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueFormatter = PercentFormatter(pieChart)

        pieChart.data = PieData(dataSet)
        pieChart.setUsePercentValues(true)
        pieChart.description.isEnabled = false
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.TRANSPARENT)
        pieChart.holeRadius = 40f
        pieChart.transparentCircleRadius = 45f
        pieChart.legend.isEnabled = true
        pieChart.animateY(1000)
        pieChart.invalidate()
    }

    data class CategorySpending(
        val categoryId: Int,
        val categoryName: String,
        val categoryColor: String,
        val spent: Double,
        val percentage: Double
    )

    inner class CategorySpendingAdapter : RecyclerView.Adapter<CategorySpendingAdapter.ViewHolder>() {

        private var items = listOf<CategorySpending>()

        fun submitList(newItems: List<CategorySpending>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category_spending, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val viewColor: View = itemView.findViewById(R.id.viewCategoryColor)
            private val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
            private val tvSpent: TextView = itemView.findViewById(R.id.tvSpentAmount)
            private val progressBar: ProgressBar = itemView.findViewById(R.id.progressSpending)
            private val tvPercentage: TextView = itemView.findViewById(R.id.tvPercentage)

            fun bind(item: CategorySpending) {
                viewColor.setBackgroundColor(item.categoryColor.toColorInt())
                tvCategoryName.text = item.categoryName

                val currencySymbol = "R"
                tvSpent.text = String.Companion.format(Locale.getDefault(), "%s %,.2f", currencySymbol, item.spent)

                val percentage = item.percentage.toInt()
                tvPercentage.text = String.Companion.format(Locale.getDefault(), "%d%%", percentage)
                progressBar.progress = percentage
            }
        }
    }
}
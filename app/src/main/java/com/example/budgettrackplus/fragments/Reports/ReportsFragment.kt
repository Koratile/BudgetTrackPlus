package com.example.budgettrackplus.fragments.reports

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.DonutChartView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.adapters.CategorySpendingAdapter
import com.example.budgettrackplus.data.entities.CategorySpending
import com.example.budgettrackplus.utils.CurrencyUtils
import com.example.budgettrackplus.utils.PeriodFilter
import com.example.budgettrackplus.viewmodels.ReportsViewModel
import kotlinx.coroutines.launch

class ReportsFragment : Fragment() {

    private val viewModel: ReportsViewModel by viewModels()

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CategorySpendingAdapter
    private lateinit var tvTotalSpent: TextView
    private lateinit var tvPeriodRange: TextView
    private lateinit var spinnerPeriod: Spinner
    private lateinit var btnToggleView: Button
    private lateinit var donutChartView: DonutChartView
    private lateinit var linearLayoutList: LinearLayout
    private lateinit var tvTopCategory: TextView
    private lateinit var tvMotivation: TextView

    private var isChartView = false

    companion object {
        private const val TAG = "ReportsFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView - Creating reports screen")
        return inflater.inflate(R.layout.fragment_reports, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated - Initializing reports UI")

        initViews(view)
        setupRecyclerView()
        setupPeriodSpinner()
        observeSpendingData()

        btnToggleView.setOnClickListener {
            toggleViewMode()
        }
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recycler_category_spending)
        tvTotalSpent = view.findViewById(R.id.tv_total_spent_value)
        tvPeriodRange = view.findViewById(R.id.tv_period_range)
        spinnerPeriod = view.findViewById(R.id.spinner_period)
        btnToggleView = view.findViewById(R.id.btn_toggle_view)
        donutChartView = view.findViewById(R.id.donut_chart_view)
        linearLayoutList = view.findViewById(R.id.linear_layout_list)
        tvTopCategory = view.findViewById(R.id.tv_top_category)
        tvMotivation = view.findViewById(R.id.tv_motivation)

        donutChartView.visibility = View.GONE
        linearLayoutList.visibility = View.VISIBLE
        Log.d(TAG, "Views initialized successfully")
    }

    private fun setupRecyclerView() {
        adapter = CategorySpendingAdapter(emptyList()) { category ->
            Log.d(TAG, "Category selected: ${category.categoryName}")
            Toast.makeText(
                requireContext(),
                "Showing ${category.categoryName} expenses",
                Toast.LENGTH_SHORT
            ).show()
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        Log.d(TAG, "RecyclerView setup complete")
    }

    private fun setupPeriodSpinner() {
        val periods = arrayOf("This Week", "This Month", "Last 30 Days")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, periods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPeriod.adapter = adapter

        spinnerPeriod.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val period = when (position) {
                    0 -> PeriodFilter.Period.THIS_WEEK
                    1 -> PeriodFilter.Period.THIS_MONTH
                    2 -> PeriodFilter.Period.LAST_30_DAYS
                    else -> PeriodFilter.Period.THIS_MONTH
                }
                loadSpendingForPeriod(period)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        Log.d(TAG, "Period spinner setup complete")
    }

    private fun loadSpendingForPeriod(period: PeriodFilter.Period) {
        val dateRange = PeriodFilter.getDateRange(period)
        tvPeriodRange.text = "${PeriodFilter.formatDate(dateRange.first)} - ${PeriodFilter.formatDate(dateRange.second)}"

        lifecycleScope.launch {
            try {
                Log.d(TAG, "Loading spending for period: $period")
                viewModel.loadSpendingForPeriod(dateRange.first, dateRange.second)
            } catch (e: Exception) {
                Log.e(TAG, "Error loading spending", e)
            }
        }
    }

    private fun observeSpendingData() {
        lifecycleScope.launch {
            viewModel.categorySpending.collect { spending ->
                if (spending.isNotEmpty()) {
                    Log.d(TAG, "Received ${spending.size} spending items")
                    updateUI(spending)
                } else {
                    Log.d(TAG, "No spending data for period")
                    tvTotalSpent.text = CurrencyUtils.format(0.0)
                    tvTopCategory.text = "No expenses logged"
                    tvMotivation.text = "Add some expenses to see your spending breakdown"
                    adapter.updateData(emptyList())
                    donutChartView.setData(emptyMap())
                }
            }
        }

        lifecycleScope.launch {
            viewModel.totalSpent.collect { total ->
                tvTotalSpent.text = CurrencyUtils.format(total)
                Log.d(TAG, "Total spent updated: ${CurrencyUtils.format(total)}")
            }
        }
    }

    private fun updateUI(spending: List<CategorySpending>) {
        adapter.updateData(spending)

        val chartData = spending.associate { it.categoryName to it.totalSpent }
        donutChartView.setData(chartData)

        val topCategory = spending.maxByOrNull { it.totalSpent }
        if (topCategory != null) {
            tvTopCategory.text = "Top category: ${topCategory.categoryName} (${CurrencyUtils.format(topCategory.totalSpent)})"

            val total = viewModel.totalSpent.value
            val percentage = if (total > 0) (topCategory.totalSpent / total * 100).toInt() else 0
            tvMotivation.text = generateMotivationMessage(topCategory, percentage)
        }
    }

    private fun generateMotivationMessage(topCategory: CategorySpending, percentage: Int): String {
        return when {
            percentage > 50 -> "⚠️ Most of your budget goes to ${topCategory.categoryName}."
            topCategory.isOverspent -> "⚠️ You've exceeded your limit for ${topCategory.categoryName}!"
            percentage > 30 -> "📊 ${topCategory.categoryName} is your biggest expense at $percentage%"
            else -> "✅ Great job keeping your spending balanced!"
        }
    }

    private fun toggleViewMode() {
        isChartView = !isChartView
        if (isChartView) {
            donutChartView.visibility = View.VISIBLE
            linearLayoutList.visibility = View.GONE
            btnToggleView.text = "Show List View"
            Log.d(TAG, "Switched to Chart View")
        } else {
            donutChartView.visibility = View.GONE
            linearLayoutList.visibility = View.VISIBLE
            btnToggleView.text = "Show Chart View"
            Log.d(TAG, "Switched to List View")
        }
    }
}
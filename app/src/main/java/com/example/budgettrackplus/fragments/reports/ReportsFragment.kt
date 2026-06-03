package com.example.budgettrackplus.fragments.reports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.viewmodels.ReportsViewModel

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.adapters.CategorySpendingAdapter
import com.example.budgettrackplus.data.entities.*
import com.example.budgettrackplus.utils.CurrencyUtils
import com.example.budgettrackplus.utils.PeriodFilter
import com.example.budgettrackplus.viewmodels.DonutChartView
import kotlinx.coroutines.launch
import kotlin.collections.emptyList
import kotlin.collections.isNotEmpty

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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_reports, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        setupPeriodSpinner()
        observeSpendingData()

        btnToggleView.setOnClickListener { toggleViewMode() }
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
    }

    private fun setupRecyclerView() {
        adapter = CategorySpendingAdapter(emptyList()) { category ->
            Toast.makeText(requireContext(), "Showing ${category.categoryName} expenses", Toast.LENGTH_SHORT).show()
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupPeriodSpinner() {
        val periods = arrayOf("This Week", "This Month", "Last 30 Days")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, periods)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPeriod.adapter = spinnerAdapter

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
    }

    private fun loadSpendingForPeriod(period: PeriodFilter.Period) {
        val dateRange = PeriodFilter.getDateRange(period)
        tvPeriodRange.text = "${PeriodFilter.formatDate(dateRange.first)} - ${PeriodFilter.formatDate(dateRange.second)}"

        lifecycleScope.launch {
            try {
                viewModel.loadSpendingForPeriod(dateRange.first, dateRange.second)
            } catch (e: Exception) {
                tvTotalSpent.text = CurrencyUtils.format(0.0)
                tvTopCategory.text = getString(R.string.error_loading_data)
                tvMotivation.text = getString(R.string.please_try_again)
            }
        }
    }

    private fun observeSpendingData() {
        lifecycleScope.launch {
            viewModel.categorySpending.collect { spending ->
                if (spending.isNotEmpty()) {
                    updateUI(spending)
                } else {
                    tvTotalSpent.text = CurrencyUtils.format(0.0)
                    tvTopCategory.text = getString(R.string.no_expenses_logged)
                    tvMotivation.text = getString(R.string.add_expenses_prompt)
                    adapter.updateData(emptyList())
                    donutChartView.setData(emptyMap())
                }
            }
        }

        lifecycleScope.launch {
            viewModel.totalSpent.collect { total ->
                tvTotalSpent.text = CurrencyUtils.format(total)
            }
        }
    }

    private fun updateUI(spending: List<CategorySpending>) {
        adapter.updateData(spending)

        val chartData = spending.associate { it.categoryName to it.totalSpent }
        donutChartView.setData(chartData)

        val topCategory = spending.maxByOrNull { it.totalSpent }
        if (topCategory != null) {
            tvTopCategory.text = getString(R.string.top_category, topCategory.categoryName, CurrencyUtils.format(topCategory.totalSpent))
            val total = viewModel.totalSpent.value
            val percentage = if (total > 0) (topCategory.totalSpent / total * 100).toInt() else 0
            tvMotivation.text = generateMotivationMessage(topCategory, percentage)
        }
    }

    private fun generateMotivationMessage(topCategory: CategorySpending, percentage: Int): String {
        return when {
            percentage > 50 -> getString(R.string.most_budget_goes, topCategory.categoryName)
            topCategory.isOverspent -> getString(R.string.exceeded_limit, topCategory.categoryName)
            percentage > 30 -> getString(R.string.biggest_expense, topCategory.categoryName, percentage)
            else -> getString(R.string.spending_balanced)
        }
    }

    private fun toggleViewMode() {
        isChartView = !isChartView
        if (isChartView) {
            donutChartView.visibility = View.VISIBLE
            linearLayoutList.visibility = View.GONE
            btnToggleView.text = getString(R.string.show_list_view)
        } else {
            donutChartView.visibility = View.GONE
            linearLayoutList.visibility = View.VISIBLE
            btnToggleView.text = getString(R.string.show_chart_view)
        }
    }
}

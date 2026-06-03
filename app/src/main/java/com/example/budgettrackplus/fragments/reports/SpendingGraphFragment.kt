package com.example.budgettrackplus.fragments.reports

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.budgettrackplus.R
import com.example.budgettrackplus.utils.Constants
import com.example.budgettrackplus.utils.CurrencyUtils
import com.example.budgettrackplus.viewmodels.SpendingGraphViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener

class SpendingGraphFragment : Fragment() {

    private lateinit var lineChart: LineChart
    private lateinit var spinnerPeriod: Spinner
    private lateinit var tvInsight: TextView
    private lateinit var tvSelectedDate: TextView
    private lateinit var tvSelectedAmount: TextView

    private val viewModel: SpendingGraphViewModel by viewModels()
    private var currentUserId: String = "default_user"

    companion object {
        private const val TAG = "SpendingGraphFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_spending_graph, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupSpinner()
        setupChart()
        observeData()

        // Load initial data (last 30 days)
        viewModel.loadDataForPeriod(30, currentUserId)
    }

    private fun initViews(view: View) {
        lineChart = view.findViewById(R.id.line_chart_spending)
        spinnerPeriod = view.findViewById(R.id.spinner_graph_period)
        tvInsight = view.findViewById(R.id.tv_graph_insight)
        tvSelectedDate = view.findViewById(R.id.tv_selected_date)
        tvSelectedAmount = view.findViewById(R.id.tv_selected_amount)
    }

    private fun setupSpinner() {
        val periods = arrayOf("Last 7 Days", "Last 30 Days", "Last 90 Days", "This Month", "Last Month")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, periods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPeriod.adapter = adapter

        spinnerPeriod.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val days = when (position) {
                    0 -> 7
                    1 -> 30
                    2 -> 90
                    3 -> 0 // This Month
                    4 -> -1 // Last Month
                    else -> 30
                }
                viewModel.loadDataForPeriod(days, currentUserId)
                Log.d(TAG, "Period selected: ${periods[position]} ($days days)")
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupChart() {
        lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setDragEnabled(true)
            setScaleEnabled(true)
            setPinchZoom(true)
            legend.isEnabled = true
            legend.textColor = Color.WHITE

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
                textColor = Color.WHITE
                textSize = 10f
            }

            axisLeft.apply {
                setDrawGridLines(true)
                axisMinimum = 0f
                textColor = Color.WHITE
                textSize = 10f
            }
            axisRight.isEnabled = false

            // Add selection listener
            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    e?.let {
                        tvSelectedDate.visibility = View.VISIBLE
                        tvSelectedAmount.visibility = View.VISIBLE
                        // The x-value label will be set in updateChart
                    }
                }

                override fun onNothingSelected() {
                    tvSelectedDate.visibility = View.GONE
                    tvSelectedAmount.visibility = View.GONE
                }
            })
        }
    }

    private fun observeData() {
        viewModel.graphData.observe(viewLifecycleOwner) { data ->
            data?.let { (dates, totals, dateStrings) ->
                updateChart(dates, totals, dateStrings)
            }
        }

        viewModel.budgetLimits.observe(viewLifecycleOwner) { limits ->
            limits?.let { (minGoal, maxGoal) ->
                addGoalLines(minGoal, maxGoal)
                Log.d(TAG, "Added goal lines: Min=$minGoal, Max=$maxGoal")
            }
        }

        viewModel.insightText.observe(viewLifecycleOwner) { insight ->
            tvInsight.text = insight
        }
    }

    private fun updateChart(dates: List<Float>, totals: List<Double>, dateStrings: List<String>) {
        if (totals.isEmpty()) {
            lineChart.clear()
            lineChart.setNoDataText("No expenses in this period")
            lineChart.invalidate()
            return
        }

        val entries = totals.mapIndexed { index, total ->
            Entry(dates[index], total.toFloat())
        }

        val dataSet = LineDataSet(entries, "Daily Spending").apply {
            color = Constants.COLOR_PRIMARY.toColorInt()
            setCircleColor(Constants.COLOR_ACCENT.toColorInt())
            lineWidth = 2f
            circleRadius = 5f
            setDrawCircleHole(false)
            valueTextSize = 9f
            valueTextColor = Color.WHITE
            setDrawFilled(true)
            fillColor = Constants.COLOR_PRIMARY.toColorInt()
            fillAlpha = 80
            setDrawValues(true)
        }

        lineChart.data = LineData(dataSet)

        // Format X-axis labels
        lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(dateStrings)

        // Set the number of labels to show based on data size
        val labelCount = when {
            dateStrings.size <= 7 -> dateStrings.size
            dateStrings.size <= 14 -> 7
            else -> 5
        }
        lineChart.xAxis.setLabelCount(labelCount, true)

        lineChart.invalidate()

        // Update selected date display if we have data
        if (entries.isNotEmpty()) {
            tvSelectedDate.text = "Tap a point on the graph"
            tvSelectedAmount.text = ""
        }

        // Set up better selection display
        lineChart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                e?.let {
                    val index = it.x.toInt()
                    if (index < dateStrings.size) {
                        tvSelectedDate.text = dateStrings[index]
                        tvSelectedAmount.text = "Spent: ${CurrencyUtils.format(it.y.toDouble())}"
                    }
                }
            }

            override fun onNothingSelected() {
                tvSelectedDate.text = "Select a date to see details"
                tvSelectedAmount.text = ""
            }
        })
    }

    private fun addGoalLines(minGoal: Double, maxGoal: Double) {
        val lineData = lineChart.data
        if (lineData == null || lineData.dataSetCount == 0) return

        val entryCount = lineData.entryCount
        if (entryCount == 0) return

        // Remove existing goal lines if present
        val dataSets = lineData.dataSets
        val setsToRemove = mutableListOf<LineDataSet>()
        for (i in 0 until dataSets.size) {
            val set = dataSets[i]
            if (set.label == "Min Goal" || set.label == "Max Goal") {
                setsToRemove.add(set as LineDataSet)
            }
        }
        setsToRemove.forEach { lineData.removeDataSet(it) }

        // Create min goal line
        val minEntries = ArrayList<Entry>().apply {
            add(Entry(0f, minGoal.toFloat()))
            add(Entry((entryCount - 1).toFloat(), minGoal.toFloat()))
        }
        val minDataSet = LineDataSet(minEntries, "Min Goal").apply {
            color = Constants.COLOR_SUCCESS.toColorInt()
            lineWidth = 2f
            setDrawCircles(false)
            setDrawValues(false)
            enableDashedLine(10f, 5f, 0f)
        }

        // Create max goal line
        val maxEntries = ArrayList<Entry>().apply {
            add(Entry(0f, maxGoal.toFloat()))
            add(Entry((entryCount - 1).toFloat(), maxGoal.toFloat()))
        }
        val maxDataSet = LineDataSet(maxEntries, "Max Goal").apply {
            color = Constants.COLOR_DANGER.toColorInt()
            lineWidth = 2f
            setDrawCircles(false)
            setDrawValues(false)
            enableDashedLine(10f, 5f, 0f)
        }

        lineData.addDataSet(minDataSet)
        lineData.addDataSet(maxDataSet)
        lineChart.invalidate()
    }
}
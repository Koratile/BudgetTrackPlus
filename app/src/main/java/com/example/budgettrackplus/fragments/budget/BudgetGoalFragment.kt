package com.example.budgettrackplus.fragments.budget

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.asLiveData
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.entities.Budget
import com.example.budgettrackplus.data.entities.CategoryLimit
import com.example.budgettrackplus.utils.BudgetCalculator
import com.example.budgettrackplus.viewmodels.BudgetViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class BudgetGoalFragment : Fragment() {

    private val viewModel: BudgetViewModel by viewModels()

    // UI Elements
    private lateinit var etMonthlyMin: EditText
    private lateinit var etMonthlyMax: EditText
    private lateinit var spinnerPayDay: Spinner
    private lateinit var btnSaveBudget: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvCurrencySymbolMin: TextView
    private lateinit var tvCurrencySymbolMax: TextView

    private lateinit var seekBarProgress: SeekBar
    private lateinit var tvProgressPercentage: TextView
    private lateinit var tvTotalSpent: TextView
    private lateinit var tvRemaining: TextView
    private lateinit var tvStatusMessage: TextView
    private lateinit var categoryLimitsContainer: LinearLayout
    private lateinit var progressBarLoading: ProgressBar

    private var currentTotalSpent = 0.0

    companion object {
        private const val TAG = "BudgetGoalFragment"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_budget_goals, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupPayDaySpinner()
        setupSeekBar()
        setupObservers()
        setupListeners()
        observeTotalSpent()
        observeCategoryLimits()
    }

    private fun initViews(view: View) {
        etMonthlyMin = view.findViewById(R.id.etMonthlyMin)
        etMonthlyMax = view.findViewById(R.id.etMonthlyMax)
        spinnerPayDay = view.findViewById(R.id.spinnerPayDay)
        btnSaveBudget = view.findViewById(R.id.btnSaveBudget)
        progressBar = view.findViewById(R.id.progressBar)
        tvCurrencySymbolMin = view.findViewById(R.id.tvCurrencySymbolMin)
        tvCurrencySymbolMax = view.findViewById(R.id.tvCurrencySymbolMax)

        seekBarProgress = view.findViewById(R.id.seekBarProgress)
        tvProgressPercentage = view.findViewById(R.id.tvProgressPercentage)
        tvTotalSpent = view.findViewById(R.id.tvTotalSpent)
        tvRemaining = view.findViewById(R.id.tvRemaining)
        tvStatusMessage = view.findViewById(R.id.tvStatusMessage)
        categoryLimitsContainer = view.findViewById(R.id.categoryLimitsContainer)
        progressBarLoading = view.findViewById(R.id.progressBarLoading)

        tvCurrencySymbolMin.text = "R"
        tvCurrencySymbolMax.text = "R"
    }

    private fun setupPayDaySpinner() {
        val options = mutableListOf("Select pay day...")
        for (day in 1..28) {
            val suffix = when (day) {
                1, 21 -> "st"
                2, 22 -> "nd"
                3, 23 -> "rd"
                else -> "th"
            }
            options.add("$day$suffix")
        }

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPayDay.adapter = adapter

        lifecycleScope.launch {
            val savedPayDay = viewModel.getPayDay()
            if (savedPayDay in 1..28) {
                spinnerPayDay.setSelection(savedPayDay)
            }
        }
    }

    private fun setupSeekBar() {
        seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && currentTotalSpent > 0) {
                    tvProgressPercentage.text = getString(R.string.percentage_format, progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupObservers() {
        viewModel.budget.asLiveData().observe(viewLifecycleOwner) { budget: Budget? ->
            budget?.let {
                etMonthlyMin.setText(it.minGoal.toInt().toString())
                etMonthlyMax.setText(it.maxGoal.toInt().toString())
                if (it.payDay in 1..28) {
                    spinnerPayDay.setSelection(it.payDay)
                }
                updateBudgetProgress()
            }
        }

        viewModel.isLoading.asLiveData().observe(viewLifecycleOwner) { isLoading ->
            progressBarLoading.visibility = if (isLoading == true) View.VISIBLE else View.GONE
            btnSaveBudget.isEnabled = isLoading == false
        }

        viewModel.saveSuccess.asLiveData().observe(viewLifecycleOwner) { success ->
            if (success == true) {
                Snackbar.make(requireView(), "Budget saved successfully!", Snackbar.LENGTH_SHORT).show()
                viewModel.clearSaveSuccess()
            }
        }

        viewModel.error.asLiveData().observe(viewLifecycleOwner) { error ->
            error?.let {
                Snackbar.make(requireView(), it, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun observeTotalSpent() {
        lifecycleScope.launch {
            viewModel.currentMonthTotalSpent.collect { total ->
                currentTotalSpent = total
                tvTotalSpent.text = formatCurrency(total)
                updateBudgetProgress()
            }
        }
    }

    private fun observeCategoryLimits() {
        lifecycleScope.launch {
            viewModel.categoryLimits.collect { limits ->
                if (limits.isNotEmpty()) {
                    displayCategoryLimits(limits)
                }
            }
        }
    }

    private fun updateBudgetProgress() {
        val maxText = etMonthlyMax.text.toString()
        val minText = etMonthlyMin.text.toString()

        if (maxText.isNotEmpty()) {
            val max = maxText.toDoubleOrNull() ?: return
            val min = minText.toDoubleOrNull() ?: 0.0

            val progress = BudgetCalculator.calculateBudgetProgress(currentTotalSpent, min, max)

            tvRemaining.text = formatCurrency(progress.remainingBudget)
            tvProgressPercentage.text = getString(R.string.percentage_used_format, progress.percentageUsed.toInt())
            tvStatusMessage.text = progress.statusMessage
            seekBarProgress.progress = progress.percentageUsed.toInt()

            val progressDrawableRes = when {
                progress.isOverMaximum -> R.drawable.progress_bar_red
                progress.percentageUsed >= 75f -> R.drawable.progress_bar_amber
                else -> R.drawable.progress_bar_green
            }

            try {
                progressBar.progressDrawable = ResourcesCompat.getDrawable(resources, progressDrawableRes, null)
                progressBar.progress = progress.percentageUsed.toInt()
            } catch (e: Exception) {
                Log.w(TAG, "Progress bar drawable error", e)
            }
        }
    }

    private fun displayCategoryLimits(limits: List<CategoryLimit>) {
        categoryLimitsContainer.removeAllViews()

        lifecycleScope.launch {
            limits.forEach { limit ->
                try {
                    val categoryName = viewModel.getCategoryName(limit.categoryId)
                    val spent = viewModel.getCategorySpent(limit.categoryId)
                    
                    val rowView = layoutInflater.inflate(R.layout.item_category_limit, categoryLimitsContainer, false)
                    val tvCategoryName = rowView.findViewById<TextView>(R.id.tvCategoryName)
                    val tvSpentAmount = rowView.findViewById<TextView>(R.id.tvSpentAmount)
                    val tvLimitAmount = rowView.findViewById<TextView>(R.id.tvLimitAmount)
                    val tvPercentage = rowView.findViewById<TextView>(R.id.tvPercentage)
                    val categoryProgressBar = rowView.findViewById<ProgressBar>(R.id.progressSpending)
                    val btnSetLimit = rowView.findViewById<Button>(R.id.btnSetLimit)

                    val categoryProgress = BudgetCalculator.calculateCategoryProgress(spent, limit.maxLimit)

                    tvCategoryName.text = categoryName ?: "Category ${limit.categoryId}"
                    tvSpentAmount.text = formatCurrency(spent)
                    tvLimitAmount.text = formatCurrency(limit.maxLimit)
                    
                    val pct = (categoryProgress.percentage * 100).toInt()
                    tvPercentage.text = getString(R.string.percentage_format, pct)
                    categoryProgressBar.progress = pct.coerceIn(0, 100)

                    if (categoryProgress.isOverspent) {
                        tvCategoryName.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark))
                    }

                    btnSetLimit.setOnClickListener {
                        showSetCategoryLimitDialog(limit.categoryId, categoryName ?: "Category", limit.maxLimit)
                    }
                    
                    categoryLimitsContainer.addView(rowView)
                } catch (e: Exception) {
                    Log.e(TAG, "Error displaying category limit", e)
                }
            }
        }
    }

    private fun showSetCategoryLimitDialog(categoryId: Long, categoryName: String, currentLimit: Double) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_category_limit, null)
        val etLimit = dialogView.findViewById<EditText>(R.id.etMaxLimit)

        etLimit.setText(if (currentLimit > 0) currentLimit.toInt().toString() else "")

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Set Limit for $categoryName")
            .setView(dialogView)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
                val limitText = etLimit.text.toString()
                if (limitText.isNotEmpty()) {
                    val limit = limitText.toDoubleOrNull()
                    if (limit != null && limit > 0) {
                        lifecycleScope.launch {
                            try {
                                viewModel.saveCategoryLimit(categoryId, limit)
                                Toast.makeText(requireContext(), "Limit set to ${formatCurrency(limit)}", Toast.LENGTH_SHORT).show()
                                // The ViewModel should ideally be reactive, but since it's using .first(), 
                                // we just need to tell it to reload.
                                viewModel.loadCategoryLimits()
                            } catch (e: Exception) {
                                Toast.makeText(requireContext(), "Error saving limit: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                        dialog.dismiss()
                    } else {
                        etLimit.error = "Enter valid amount"
                    }
                } else {
                    etLimit.error = "Enter limit amount"
                }
            }
        }

        dialog.show()
    }

    private fun setupListeners() {
        btnSaveBudget.setOnClickListener { saveBudget() }

        val focusListener = View.OnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) validateAndUpdateProgress()
        }
        etMonthlyMax.onFocusChangeListener = focusListener
        etMonthlyMin.onFocusChangeListener = focusListener
    }

    private fun validateAndUpdateProgress() {
        val maxText = etMonthlyMax.text.toString()
        val minText = etMonthlyMin.text.toString()

        if (maxText.isNotEmpty() && minText.isNotEmpty()) {
            val max = maxText.toDoubleOrNull()
            val min = minText.toDoubleOrNull()
            if (max != null && min != null && max > 0) {
                updateBudgetProgress()
            }
        }
    }

    private fun saveBudget() {
        val minText = etMonthlyMin.text.toString().trim()
        val maxText = etMonthlyMax.text.toString().trim()
        val payDayPosition = spinnerPayDay.selectedItemPosition

        if (minText.isEmpty()) {
            etMonthlyMin.error = "Enter minimum goal"
            return
        }
        if (maxText.isEmpty()) {
            etMonthlyMax.error = "Enter maximum budget"
            return
        }
        if (payDayPosition == 0) {
            Toast.makeText(context, "Please select pay day", Toast.LENGTH_SHORT).show()
            return
        }

        val min = minText.replace(",", ".").toDoubleOrNull()
        val max = maxText.replace(",", ".").toDoubleOrNull()

        if (min == null) {
            etMonthlyMin.error = "Enter a valid number (e.g., 100 or 100.50)"
            return
        }
        if (max == null) {
            etMonthlyMax.error = "Enter a valid number (e.g., 100 or 100.50)"
            return
        }
        if (min < 0) {
            etMonthlyMin.error = "Minimum cannot be negative"
            return
        }
        if (max <= 0) {
            etMonthlyMax.error = "Maximum must be greater than 0"
            return
        }
        if (min > max) {
            etMonthlyMax.error = "Maximum must be greater than minimum"
            return
        }

        viewModel.saveBudget(min, max, payDayPosition)
    }

    private fun formatCurrency(amount: Double): String {
        return com.example.budgettrackplus.utils.CurrencyUtils.format(amount)
    }
}
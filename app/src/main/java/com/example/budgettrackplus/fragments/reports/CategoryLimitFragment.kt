package com.example.budgettrackplus.fragments.reports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.dao.CategoryLimitDao
import com.example.budgettrackplus.data.entities.CategoryLimit
import com.example.budgettrackplus.utils.Constants
import com.example.budgettrackplus.utils.DateUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import androidx.core.graphics.toColorInt
import com.example.budgettrackplus.data.entities.Category
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat

class CategoryLimitFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnResetAll: MaterialButton
    private lateinit var tvEmptyState: TextView

    private lateinit var categoryLimitAdapter: CategoryLimitAdapter
    private lateinit var database: AppDatabase
    private lateinit var categoryLimitDao: CategoryLimitDao

    private var categories = mutableListOf<Category>()
    private var limits = mutableMapOf<Long, CategoryLimit>()
    private val currentMonth = DateUtils.getCurrentMonth()
    private val currentYear = DateUtils.getCurrentYear()
    private lateinit var currentUserId: String

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_category_limit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        loadData()
        setupListeners()
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.rvCategoryLimits)
        progressBar = view.findViewById(R.id.progressBar)
        btnResetAll = view.findViewById(R.id.btnResetAllLimits)
        tvEmptyState = view.findViewById(R.id.tvEmptyState)

        database = AppDatabase.getDatabase(requireContext())
        categoryLimitDao = database.categoryLimitDao()
    }

    private fun setupRecyclerView() {
        categoryLimitAdapter = CategoryLimitAdapter(
            onLimitClick = { category -> showSetLimitDialog(category) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = categoryLimitAdapter
    }

    private fun loadData() {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                // Get all categories from Member 2's database
                categories = database.categoryDao()
                    .getAllCategories(currentUserId)
                    .first().toMutableList()

                // Get existing limits for current month
                val existingLimits = categoryLimitDao.getAllLimitsForMonth(currentMonth, currentYear, currentUserId).first()
                limits.clear()
                existingLimits.forEach { limit ->
                    limits[limit.categoryId] = limit
                }

                // Prepare data for adapter
                val items = categories.map { category ->
                    CategoryLimitItem(
                        category = category,
                        currentLimit = limits[category.id]?.maxLimit ?: 0.0,
                        hasLimit = limits.containsKey(category.id)
                    )
                }

                categoryLimitAdapter.submitList(items)
                tvEmptyState.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE

            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error loading categories: ${e.message}", Snackbar.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun showSetLimitDialog(category: Category) {
        val existingLimit = limits[category.id]

        val dialogView = layoutInflater.inflate(R.layout.dialog_category_limit, null)
        val tvCategoryName = dialogView.findViewById<TextView>(R.id.tvDialogCategoryName)
        val etMinLimit = dialogView.findViewById<EditText>(R.id.etMinLimit)
        val etMaxLimit = dialogView.findViewById<EditText>(R.id.etMaxLimit)
        val tvCurrencySymbol = dialogView.findViewById<TextView>(R.id.tvDialogCurrencySymbol)

        tvCategoryName.text = category.name
        tvCurrencySymbol.text = "R"

        if (existingLimit != null) {
            etMinLimit.setText(existingLimit.minLimit.toInt().toString())
            etMaxLimit.setText(existingLimit.maxLimit.toInt().toString())
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Budget Limit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val minText = etMinLimit.text.toString().trim()
                val maxText = etMaxLimit.text.toString().trim()

                if (minText.isEmpty() || maxText.isEmpty()) {
                    Snackbar.make(requireView(), "Please enter both min and max limits", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val minLimit = minText.toDoubleOrNull()
                val maxLimit = maxText.toDoubleOrNull()

                if (minLimit == null || maxLimit == null) {
                    Snackbar.make(requireView(), "Please enter valid numbers", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (minLimit > maxLimit) {
                    Snackbar.make(requireView(), "Min cannot exceed Max", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                saveCategoryLimit(category.id, minLimit, maxLimit)
            }
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Remove") { _, _ ->
                if (existingLimit != null) {
                    removeCategoryLimit(category.id)
                }
            }
            .show()
    }

    private fun saveCategoryLimit(categoryId: Long, minLimit: Double, maxLimit: Double) {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                val existingLimit = categoryLimitDao.getLimitByCategory(categoryId, currentMonth, currentYear, currentUserId)

                val limit = CategoryLimit(
                    id = existingLimit?.id ?: 0,
                    categoryId = categoryId,
                    minLimit = minLimit,
                    maxLimit = maxLimit,
                    month = currentMonth,
                    year = currentYear,
                    uid = currentUserId.toString()
                )

                if (existingLimit == null) {
                    categoryLimitDao.insertLimit(limit)
                } else {
                    categoryLimitDao.updateLimit(limit)
                }

                Snackbar.make(requireView(), "Limit saved for category", Snackbar.LENGTH_SHORT).show()
                loadData() // Refresh

            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun removeCategoryLimit(categoryId: Long) {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                categoryLimitDao.deleteLimit(categoryId, currentMonth, currentYear, currentUserId)
                Snackbar.make(requireView(), "Limit removed", Snackbar.LENGTH_SHORT).show()
                loadData()
            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun setupListeners() {
        btnResetAll.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Reset All Limits")
                .setMessage("Remove all category budget limits for this month?")
                .setPositiveButton("Reset") { _, _ -> resetAllLimits() }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun resetAllLimits() {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                categoryLimitDao.deleteAllLimitsForMonth(currentMonth, currentYear, currentUserId)
                Snackbar.make(requireView(), "All limits reset", Snackbar.LENGTH_SHORT).show()
                loadData()
            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    // Data class for adapter
    data class CategoryLimitItem(
        val category: Category,
        val currentLimit: Double,
        val hasLimit: Boolean
    )

    // RecyclerView Adapter
    inner class CategoryLimitAdapter(
        private val onLimitClick: (Category) -> Unit
    ) : RecyclerView.Adapter<CategoryLimitAdapter.ViewHolder>() {

        private var items = listOf<CategoryLimitItem>()

        fun submitList(newItems: List<CategoryLimitItem>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category_limit, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val card: MaterialCardView = itemView.findViewById(R.id.cardCategoryLimit)
            private val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
            private val tvLimitAmount: TextView = itemView.findViewById(R.id.tvLimitAmount)
            private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
            private val viewColorIndicator: View = itemView.findViewById(R.id.viewColorIndicator)

            fun bind(item: CategoryLimitItem) {
                tvCategoryName.text = item.category.name
                viewColorIndicator.setBackgroundColor(item.category.color.toColorInt())

                val currencySymbol = NumberFormat.getCurrencyInstance().currency?.symbol ?: "R"
                tvLimitAmount.text = if (item.hasLimit) {
                    "$currencySymbol ${item.currentLimit.toInt()}"
                } else {
                    "No limit set"
                }

                tvStatus.text = if (item.hasLimit) "Limit set" else "Tap to set"
                tvStatus.setTextColor(if (item.hasLimit) Constants.COLOR_SUCCESS.toColorInt() else Constants.COLOR_ACCENT.toColorInt())

                card.setOnClickListener { onLimitClick(item.category) }
            }
        }
    }
}

package com.example.budgettrackplus.adapters

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.entities.CategorySpending
import com.example.budgettrackplus.utils.CurrencyUtils

class CategorySpendingAdapter(
    private var categories: List<CategorySpending>,
    private val onCategoryClick: (CategorySpending) -> Unit
) : RecyclerView.Adapter<CategorySpendingAdapter.ViewHolder>() {

    companion object {
        private const val TAG = "CategorySpendingAdapter"
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_spending, parent, false)
        return ViewHolder(view, onCategoryClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    override fun getItemCount(): Int = categories.size

    fun updateData(newCategories: List<CategorySpending>) {
        categories = newCategories
        notifyDataSetChanged()
        Log.d(TAG, "Adapter data updated with ${categories.size} categories")
    }

    class ViewHolder(
        itemView: View,
        private val onCategoryClick: (CategorySpending) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        // Make sure these IDs match EXACTLY what's in your item_category_spending.xml
        private val categoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
        private val amountSpent: TextView = itemView.findViewById(R.id.tvSpentAmount)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progressSpending)
        private val percentageText: TextView = itemView.findViewById(R.id.tvPercentage)
        private val budgetLimit: TextView = itemView.findViewById(R.id.tvBudgetLimit)

        fun bind(category: CategorySpending) {
            categoryName.text = category.categoryName
            amountSpent.text = CurrencyUtils.format(category.totalSpent)

            // Show budget limit if available
            if (category.budgetLimit > 0) {
                budgetLimit.visibility = View.VISIBLE
                budgetLimit.text = "Limit: ${CurrencyUtils.format(category.budgetLimit)}"

                val percentage = ((category.totalSpent / category.budgetLimit) * 100).toInt()
                percentageText.text = "$percentage%"
                progressBar.progress = percentage.coerceAtMost(100)

                // Change color if overspent
                if (category.isOverspent) {
                    amountSpent.setTextColor(Color.parseColor("#E8A020"))
                    percentageText.setTextColor(Color.parseColor("#E8A020"))
                } else {
                    amountSpent.setTextColor(Color.parseColor("#1A6B5A"))
                    percentageText.setTextColor(Color.parseColor("#666666"))
                }
            } else {
                budgetLimit.visibility = View.GONE
                percentageText.text = ""
                progressBar.progress = 0
            }

            itemView.setOnClickListener { onCategoryClick(category) }
        }
    }
}
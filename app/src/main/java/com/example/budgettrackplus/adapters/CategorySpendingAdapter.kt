package com.example.budgettrackplus.adapters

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
    private var items: List<CategorySpending>,
    private val onItemClick: (CategorySpending) -> Unit
) : RecyclerView.Adapter<CategorySpendingAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
        val tvSpent: TextView = itemView.findViewById(R.id.tvSpentAmount)
        val tvLimit: TextView = itemView.findViewById(R.id.tvLimitAmount)
        val tvRemaining: TextView = itemView.findViewById(R.id.tvRemainingAmount)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progressSpending)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_spending, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvCategoryName.text = item.categoryName
        holder.tvSpent.text = "Spent: ${CurrencyUtils.format(item.totalSpent)}"
        holder.tvLimit.text = "Limit: ${CurrencyUtils.format(item.budgetLimit)}"

        val remaining = item.budgetLimit - item.totalSpent
        holder.tvRemaining.text = if (remaining < 0) {
            "Over by: ${CurrencyUtils.format(-remaining)}"
        } else {
            "Remaining: ${CurrencyUtils.format(remaining)}"
        }

        val percentage = if (item.budgetLimit > 0) {
            (item.totalSpent / item.budgetLimit * 100).toInt().coerceIn(0, 100)
        } else 0

        holder.progressBar.progress = percentage

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<CategorySpending>) {
        items = newItems
        notifyDataSetChanged()
    }
}

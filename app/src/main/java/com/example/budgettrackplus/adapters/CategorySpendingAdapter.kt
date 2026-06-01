package com.example.budgettrackplus.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.fragments.transactions.CategoriesFragment

class CategoryWithSpendingAdapter(
    private var items: List<CategoriesFragment.CategoryWithSpending>,
    private val onDeleteClick: (CategoriesFragment.CategoryWithSpending) -> Unit
) : RecyclerView.Adapter<CategoryWithSpendingAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
        val tvSpent: TextView = itemView.findViewById(R.id.tvSpent)
        val tvLimit: TextView = itemView.findViewById(R.id.tvLimit)
        val tvRemaining: TextView = itemView.findViewById(R.id.tvRemaining)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)
        val btnDelete: View = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_spending_new, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val spent = item.spent
        val limit = item.limit
        val percentage = if (limit > 0) (spent / limit * 100).toInt().coerceIn(0, 100) else 0
        val remaining = limit - spent

        holder.tvCategoryName.text = item.category.name
        holder.tvSpent.text = String.format("Spent: R %.2f", spent)
        holder.tvLimit.text = String.format("Limit: R %.2f", limit)
        holder.tvRemaining.text = when {
            remaining < 0 -> String.format("Over by: R %.2f", -remaining)
            else -> String.format("Remaining: R %.2f", remaining)
        }

        holder.progressBar.progress = percentage

        // Change color based on percentage
        when {
            percentage >= 100 -> {
                holder.tvRemaining.setTextColor(0xFFF44336.toInt())
            }
            percentage >= 80 -> {
                holder.tvRemaining.setTextColor(0xFFFF9800.toInt())
            }
            else -> {
                holder.tvRemaining.setTextColor(0xFF4CAF50.toInt())
            }
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<CategoriesFragment.CategoryWithSpending>) {
        items = newItems
        notifyDataSetChanged()
    }
}
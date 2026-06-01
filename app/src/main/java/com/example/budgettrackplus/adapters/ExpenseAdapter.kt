package com.example.budgettrackplus.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.repositories.ExpenseWithCategory
import java.text.SimpleDateFormat
import java.util.*

class ExpenseAdapter(
    private var expenses: List<ExpenseWithCategory>,
    private val onItemClick: (ExpenseWithCategory) -> Unit,
    private val onReceiptClick: (String?) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val ivReceipt: ImageView = itemView.findViewById(R.id.ivReceipt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = expenses[position]

        holder.tvDate.text = dateFormat.format(item.expense.date)
        holder.tvCategory.text = item.category.name
        holder.tvDescription.text = item.expense.description.takeIf { it.isNotBlank() } ?: "No description"
        holder.tvAmount.text = String.format("R %.2f", item.expense.amount)

        // Show receipt icon if receipt exists
        if (item.expense.receiptPath != null) {
            holder.ivReceipt.visibility = View.VISIBLE
            holder.ivReceipt.setOnClickListener { onReceiptClick(item.expense.receiptPath) }
        } else {
            holder.ivReceipt.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = expenses.size

    fun updateData(newExpenses: List<ExpenseWithCategory>) {
        expenses = newExpenses
        notifyDataSetChanged()
    }
}
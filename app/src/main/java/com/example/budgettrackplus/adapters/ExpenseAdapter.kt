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
    private val expenses: List<ExpenseWithCategory>,
    private val onItemClick: (ExpenseWithCategory) -> Unit,
    private val onReceiptClick: (String?) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val item = expenses[position]
        holder.bind(item)
    }

    override fun getItemCount(): Int = expenses.size

    inner class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val ivReceipt: ImageView = itemView.findViewById(R.id.ivReceipt)

        fun bind(item: ExpenseWithCategory) {
            tvDate.text = dateFormat.format(item.expense.date)
            tvCategory.text = item.category.name
            tvDescription.text = item.expense.description.takeIf { it.isNotBlank() } ?: "No description"
            tvAmount.text = String.format("R %.2f", item.expense.amount)

            // Show receipt icon if receipt exists
            ivReceipt.visibility = if (item.expense.receiptPath != null) View.VISIBLE else View.GONE
            ivReceipt.setOnClickListener { onReceiptClick(item.expense.receiptPath) }

            itemView.setOnClickListener { onItemClick(item) }
        }
    }
}
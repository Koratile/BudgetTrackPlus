package com.example.budgettrackplus.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.entities.Category

class CategoryAdapter(
    private val categories: List<Category>,
    private val onDeleteClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    override fun getItemCount(): Int = categories.size

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvCategoryName)
        private val btnDelete: ImageView = itemView.findViewById(R.id.btnDeleteCategory)
        private val colorIndicator: View = itemView.findViewById(R.id.colorIndicator)

        fun bind(category: Category) {
            tvName.text = category.name
            colorIndicator.setBackgroundColor(Color.parseColor(category.color))
            btnDelete.setOnClickListener { onDeleteClick(category) }
        }
    }
}
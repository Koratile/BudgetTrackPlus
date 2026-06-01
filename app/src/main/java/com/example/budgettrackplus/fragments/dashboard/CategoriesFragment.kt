package com.example.budgettrackplus

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.adapters.CategoryAdapter
import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.data.repositories.ExpenseRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class CategoriesFragment : Fragment() {

    private lateinit var repository: ExpenseRepository
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var categoryRecyclerView: RecyclerView
    private lateinit var categoryNameInput: TextInputEditText

    private var categories = listOf<Category>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_categories, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepository(requireContext())
        setupRecyclerView(view)
        setupAddButton(view)
        loadCategories()
    }

    private fun setupRecyclerView(view: View) {
        categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView)
        categoryAdapter = CategoryAdapter(
            categories = emptyList(),
            onDeleteClick = { category -> showDeleteConfirmation(category) }
        )
        categoryRecyclerView.layoutManager = LinearLayoutManager(context)
        categoryRecyclerView.adapter = categoryAdapter
    }

    private fun setupAddButton(view: View) {
        categoryNameInput = view.findViewById(R.id.categoryNameInput)
        val btnAdd = view.findViewById<MaterialButton>(R.id.btnAddCategory)

        btnAdd.setOnClickListener {
            val name = categoryNameInput.text.toString().trim()
            if (name.isEmpty()) {
                categoryNameInput.error = "Category name is required"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val id = repository.addCategory(name)
                if (id > 0) {
                    Toast.makeText(context, "Category added", Toast.LENGTH_SHORT).show()
                    categoryNameInput.text?.clear()
                    loadCategories()
                } else {
                    Toast.makeText(context, "Failed to add category", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            repository.getAllCategories().collect { categoryList ->
                categories = categoryList
                categoryAdapter = CategoryAdapter(
                    categories = categoryList,
                    onDeleteClick = { category -> showDeleteConfirmation(category) }
                )
                categoryRecyclerView.adapter = categoryAdapter
            }
        }
    }

    private fun showDeleteConfirmation(category: Category) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Category")
            .setMessage("Delete '${category.name}'? This will NOT delete existing expenses.")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    repository.deleteCategory(category)
                    loadCategories()
                    Toast.makeText(context, "Category deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
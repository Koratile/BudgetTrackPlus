package com.example.budgettrackplus

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.repositories.FirebaseRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class CategoriesFragment : Fragment() {

    private lateinit var repository: ExpenseRepository
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var categoryRecyclerView: RecyclerView
    private lateinit var categoryNameInput: TextInputEditText
    private lateinit var firebaseRepo: FirebaseRepository
    private var categories = listOf<Category>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_categories, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepository(requireContext())
        firebaseRepo = FirebaseRepository()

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

            addCategoryToBoth(name)
        }
    }

    private fun addCategoryToBoth(name: String) {
        lifecycleScope.launch {
            // Add to local RoomDB first
            val localId = repository.addCategory(name)

            if (localId > 0) {
                Toast.makeText(context, "Category added locally", Toast.LENGTH_SHORT).show()
                categoryNameInput.text?.clear()
                loadCategories()

                // Add to Firebase (async) - Using Result type
                val result = firebaseRepo.addCategoryToFirebase(name)
                result.onSuccess { firebaseId ->
                    Log.d("Categories", "Synced to Firebase with ID: $firebaseId")
                    Toast.makeText(context, "Category synced to cloud", Toast.LENGTH_SHORT).show()
                }.onFailure { error ->
                    Log.e("Categories", "Firebase sync failed: ${error.message}")
                    Toast.makeText(context, "Category saved locally but cloud sync failed", Toast.LENGTH_LONG).show()
                    // Will retry later - you can implement a sync queue here
                }
            } else {
                Toast.makeText(context, "Failed to add category", Toast.LENGTH_SHORT).show()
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
                    // Delete from local RoomDB
                    repository.deleteCategory(category)
                    loadCategories()
                    Toast.makeText(context, "Category deleted locally", Toast.LENGTH_SHORT).show()

                    // Also delete from Firebase if it has a remote ID
                    // Note: You'll need to store the Firebase ID in your local Category entity
                    // For now, this is optional
                    if (category.id > 0) {
                        // You would need to call deleteCategoryFromFirebase here
                        // val deleteResult = firebaseRepo.deleteCategoryFromFirebase(category.firebaseId)
                        // deleteResult.onSuccess {
                        //     Log.d("Categories", "Deleted from Firebase")
                        // }.onFailure { error ->
                        //     Log.e("Categories", "Failed to delete from Firebase", error)
                        // }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
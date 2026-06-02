package com.example.budgettrackplus.fragments.transactions

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.budgettrackplus.activities.AddExpenseActivity
import com.example.budgettrackplus.adapters.ExpenseAdapter
import com.example.budgettrackplus.data.repositories.ExpenseRepository
import com.example.budgettrackplus.data.repositories.ExpenseWithCategory
import com.example.budgettrackplus.repositories.FirebaseRepository  // ADD THIS
import kotlinx.coroutines.launch
import java.util.*

class ExpensesFragment : Fragment() {

    private lateinit var repository: ExpenseRepository
    private lateinit var firebaseRepo: FirebaseRepository  // ADD THIS
    private lateinit var expenseAdapter: ExpenseAdapter
    private lateinit var expenseRecyclerView: RecyclerView
    private lateinit var totalAmountText: TextView

    private var currentExpenses = listOf<ExpenseWithCategory>()
    private var currentFilter: String = "month"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_expenses, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepository(requireContext())
        firebaseRepo = FirebaseRepository()  // ADD THIS

        setupRecyclerView(view)
        setupSearchView(view)
        setupFilterChips(view)
        setupFab(view)
        loadExpenses()
        loadExpensesFromFirebase()  // ADD THIS
    }

    // ADD THIS METHOD - Load expenses from Firebase
    private fun loadExpensesFromFirebase() {
        lifecycleScope.launch {
            firebaseRepo.getExpensesFromFirebase().collect { firebaseExpenses ->
                Log.d("ExpensesFragment", "Loaded ${firebaseExpenses.size} expenses from Firebase")
                // You can merge or display Firebase data as needed
                // For now, just log it
                firebaseExpenses.forEach { expense ->
                    Log.d("ExpensesFragment", "Firebase Expense: ${expense.amount} - ${expense.description}")
                }
            }
        }
    }

    // Rest of your existing code remains the same...
    private fun setupRecyclerView(view: View) {
        expenseRecyclerView = view.findViewById(R.id.expenseRecyclerView)
        totalAmountText = view.findViewById(R.id.totalAmount)

        expenseAdapter = ExpenseAdapter(
            expenses = emptyList(),
            onItemClick = { item -> showExpenseOptionsDialog(item) },
            onReceiptClick = { path -> showReceiptDialog(path) }
        )

        expenseRecyclerView.layoutManager = LinearLayoutManager(context)
        expenseRecyclerView.adapter = expenseAdapter
    }

    private fun setupSearchView(view: View) {
        val searchView = view.findViewById<SearchView>(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filterExpenses(newText ?: "")
                return true
            }
        })
    }

    private fun setupFilterChips(view: View) {
        val chipToday = view.findViewById<Chip>(R.id.chipToday)
        val chipThisWeek = view.findViewById<Chip>(R.id.chipThisWeek)
        val chipThisMonth = view.findViewById<Chip>(R.id.chipThisMonth)
        val chipCustom = view.findViewById<Chip>(R.id.chipCustom)

        chipToday.setOnClickListener { setFilter("today") }
        chipThisWeek.setOnClickListener { setFilter("week") }
        chipThisMonth.setOnClickListener { setFilter("month") }
        chipCustom.setOnClickListener { showCustomDatePicker() }

        chipThisMonth.isChecked = true
        setFilter("month")
    }

    private fun setupFab(view: View) {
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddExpense)
        fab.setOnClickListener {
            startActivity(Intent(requireContext(), AddExpenseActivity::class.java))
        }
    }

    private fun setFilter(filter: String) {
        currentFilter = filter
        val calendar = Calendar.getInstance()
        val endDate = Date()
        val startDate = when (filter) {
            "today" -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.time
            }
            "week" -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                calendar.time
            }
            else -> {
                calendar.add(Calendar.MONTH, -1)
                calendar.time
            }
        }

        lifecycleScope.launch {
            repository.getExpensesWithCategoriesBetweenDates(startDate, endDate)
                .collect { expenses ->
                    currentExpenses = expenses
                    updateExpenseList(expenses)
                    updateTotalAmount(expenses)
                }
        }
    }

    private fun showCustomDatePicker() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val startDate = GregorianCalendar(year, month, dayOfMonth).time
                DatePickerDialog(
                    requireContext(),
                    { _, year2, month2, dayOfMonth2 ->
                        val endDate = GregorianCalendar(year2, month2, dayOfMonth2).time
                        lifecycleScope.launch {
                            repository.getExpensesWithCategoriesBetweenDates(startDate, endDate)
                                .collect { expenses ->
                                    currentExpenses = expenses
                                    updateExpenseList(expenses)
                                    updateTotalAmount(expenses)
                                }
                        }
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun filterExpenses(query: String) {
        if (query.isEmpty()) {
            updateExpenseList(currentExpenses)
        } else {
            val filtered = currentExpenses.filter {
                it.expense.description.contains(query, ignoreCase = true) ||
                        it.category.name.contains(query, ignoreCase = true)
            }
            updateExpenseList(filtered)
        }
    }

    private fun updateExpenseList(expenses: List<ExpenseWithCategory>) {
        expenseAdapter.updateData(expenses)
    }

    private fun updateTotalAmount(expenses: List<ExpenseWithCategory>) {
        val total = expenses.sumOf { it.expense.amount }
        totalAmountText.text = String.format("R %.2f", total)
    }

    fun loadExpenses() {
        lifecycleScope.launch {
            repository.getExpensesWithCategories().collect { expenses ->
                currentExpenses = expenses
                updateExpenseList(expenses)
                updateTotalAmount(expenses)
            }
        }
    }

    private fun showExpenseOptionsDialog(item: ExpenseWithCategory) {
        AlertDialog.Builder(requireContext())
            .setTitle("Expense Options")
            .setMessage("What would you like to do with this expense?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    // Delete from local
                    repository.deleteExpense(item.expense)

                    // Also delete from Firebase if you have the firebaseId
                    // firebaseRepo.deleteExpenseFromFirebase(item.expense.firebaseId)

                    loadExpenses()
                    Toast.makeText(context, "Expense deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showReceiptDialog(receiptPath: String?) {
        if (receiptPath == null) {
            Toast.makeText(context, "No receipt attached", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Receipt")
            .setMessage("Receipt stored at: $receiptPath")
            .setPositiveButton("OK", null)
            .show()
    }
}
package com.example.budgettrackplus.fragments.transactions

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.repositories.ExpenseRepo
import kotlinx.coroutines.launch
import java.util.*

class AddExpenseFragment : Fragment() {

    private lateinit var repo: ExpenseRepo
    private lateinit var etAmount: EditText
    private lateinit var etDescription: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var tvDate: TextView
    private lateinit var btnSave: Button
    private var selectedDate: Date = Date()
    private var selectedCategoryId: Long = 0L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_add_expense, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repo = ExpenseRepo(requireContext())

        etAmount = view.findViewById(R.id.etAmount)
        etDescription = view.findViewById(R.id.etDescription)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        tvDate = view.findViewById(R.id.tvDate)
        btnSave = view.findViewById(R.id.btnSaveExpense)

        setupCategorySpinner()
        setupDatePicker()
        setupSaveButton()
    }

    private fun setupCategorySpinner() {
        lifecycleScope.launch {
            repo.getAllCategories().collect { categories ->
                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    categories.map { it.name }
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerCategory.adapter = adapter

                spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>, view: View?, position: Int, id: Long
                    ) {
                        selectedCategoryId = categories[position].id.toLong()
                    }
                    override fun onNothingSelected(parent: AdapterView<*>) {}
                }
            }
        }
    }

    private fun setupDatePicker() {
        tvDate.text = selectedDate.toString()
        tvDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val dialog = DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    selectedDate = GregorianCalendar(year, month, day).time
                    tvDate.text = selectedDate.toString()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dialog.show()
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            val amount = etAmount.text.toString().toDoubleOrNull()
            val description = etDescription.text.toString()

            if (amount == null || description.isBlank() || selectedCategoryId == 0L) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    repo.addExpense(
                        amount = amount,
                        date = selectedDate,
                        description = description,
                        categoryId = selectedCategoryId
                    )
                    Toast.makeText(requireContext(), "Expense added", Toast.LENGTH_SHORT).show()
                    clearForm()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun clearForm() {
        etAmount.text.clear()
        etDescription.text.clear()
        selectedDate = Date()
        tvDate.text = selectedDate.toString()
        spinnerCategory.setSelection(0)
    }
}

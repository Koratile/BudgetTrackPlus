package com.example.budgettrackplus.ui.dashboard

import android.Manifest
import android.app.DatePickerDialog
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.ExpenseRepository
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.repositories.FirebaseRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

class AddExpenseFragment : Fragment() {

    private lateinit var repository: ExpenseRepository
    private lateinit var firebaseRepo: FirebaseRepository
    private lateinit var etAmount: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnDate: MaterialButton
    private lateinit var btnTakePhoto: MaterialButton
    private lateinit var btnSelectPhoto: MaterialButton
    private lateinit var receiptPreview: ImageView
    private lateinit var btnSave: MaterialButton

    private var selectedDate: Date = Date()
    private var selectedCategoryId: Long = -1
    private var selectedCategoryName: String = ""
    private var receiptImagePath: String? = null
    private var receiptImageUri: Uri? = null
    private var categories = listOf<Category>()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    // Permission launcher for camera
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    // Image capture launcher
    private var currentPhotoUri: Uri? = null
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            receiptImagePath = currentPhotoUri?.path
            receiptImageUri = currentPhotoUri
            receiptPreview.setImageURI(currentPhotoUri)
            receiptPreview.visibility = View.VISIBLE
        }
    }

    // Gallery picker launcher
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            receiptImagePath = saveImageToInternalStorage(it)
            receiptImageUri = it
            receiptPreview.setImageURI(it)
            receiptPreview.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_expense, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ExpenseRepository(requireContext())
        firebaseRepo = FirebaseRepository()
        initializeViews(view)
        setupDatePicker()
        setupPhotoButtons()
        loadCategories()
        setupSaveButton()
    }

    private fun initializeViews(view: View) {
        etAmount = view.findViewById(R.id.etAmount)
        etDescription = view.findViewById(R.id.etDescription)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        btnDate = view.findViewById(R.id.btnDate)
        btnTakePhoto = view.findViewById(R.id.btnTakePhoto)
        btnSelectPhoto = view.findViewById(R.id.btnSelectPhoto)
        receiptPreview = view.findViewById(R.id.receiptPreview)
        btnSave = view.findViewById(R.id.btnSaveExpense)
    }

    private fun setupDatePicker() {
        btnDate.text = dateFormat.format(selectedDate)
        btnDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.time = selectedDate
            val datePicker = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    selectedDate = GregorianCalendar(year, month, dayOfMonth).time
                    btnDate.text = dateFormat.format(selectedDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }
    }

    private fun setupPhotoButtons() {
        btnTakePhoto.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                when {
                    ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        openCamera()
                    }
                    else -> {
                        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            } else {
                openCamera()
            }
        }

        btnSelectPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    private fun openCamera() {
        val photoFile = File(requireContext().filesDir, "receipt_${System.currentTimeMillis()}.jpg")
        currentPhotoUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            photoFile
        )
        takePictureLauncher.launch(currentPhotoUri)
    }

    private fun saveImageToInternalStorage(uri: Uri): String {
        val inputStream: InputStream? = requireContext().contentResolver.openInputStream(uri)
        val fileName = "receipt_${System.currentTimeMillis()}.jpg"
        val file = File(requireContext().filesDir, fileName)

        FileOutputStream(file).use { outputStream ->
            inputStream?.copyTo(outputStream)
        }

        inputStream?.close()
        return file.absolutePath
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            repository.getAllCategories().collect { categoryList ->
                categories = categoryList
                setupCategorySpinner()
            }
        }
    }

    private fun setupCategorySpinner() {
        val categoryNames = categories.map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categoryNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (categories.isNotEmpty()) {
                    selectedCategoryId = categories[position].id
                    selectedCategoryName = categories[position].name
                } else {
                    selectedCategoryId = -1
                    selectedCategoryName = ""
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedCategoryId = -1
                selectedCategoryName = ""
            }
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            saveExpenseToBoth()
        }
    }

    private fun saveExpenseToBoth() {
        // Validate amount
        val amountStr = etAmount.text.toString().trim()
        if (amountStr.isEmpty()) {
            etAmount.error = "Amount is required"
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            etAmount.error = "Please enter a valid amount greater than 0"
            return
        }

        // Validate category
        if (selectedCategoryId == -1L || categories.isEmpty()) {
            Toast.makeText(context, "Please add a category first in Categories tab", Toast.LENGTH_SHORT).show()
            return
        }

        // Get description (optional)
        val description = etDescription.text.toString().trim()

        // Save expense
        lifecycleScope.launch {
            try {
                // Save to local RoomDB first
                val expenseId = repository.addExpense(
                    amount = amount,
                    date = selectedDate,
                    description = description,
                    categoryId = selectedCategoryId,
                    receiptPath = receiptImagePath
                )

                if (expenseId > 0) {
                    // Upload to Firebase with photo
                    firebaseRepo.addExpenseToFirebase(
                        amount = amount,
                        date = selectedDate,
                        description = description,
                        categoryId = selectedCategoryId.toString(),
                        categoryName = selectedCategoryName,
                        receiptImageUri = receiptImageUri
                    ).addOnSuccessListener { firebaseId ->
                        Log.d("AddExpense", "Synced to Firebase with ID: $firebaseId")
                        Toast.makeText(context, "Expense saved and synced!", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    }.addOnFailureListener { error ->
                        Log.e("AddExpense", "Firebase sync failed: ${error.message}")
                        Toast.makeText(context, "Expense saved locally but sync failed. Will retry.", Toast.LENGTH_LONG).show()
                        parentFragmentManager.popBackStack()
                    }
                } else {
                    Toast.makeText(context, "Failed to save expense", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("AddExpense", "Error saving expense", e)
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
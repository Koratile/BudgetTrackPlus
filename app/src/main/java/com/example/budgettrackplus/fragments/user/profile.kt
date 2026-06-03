package com.example.budgettrackplus.fragments.user

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.R
import com.example.budgettrackplus.activities.DashboardActivity
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.dao.ExpenseDao
import com.example.budgettrackplus.data.repositories.UserRepo
import kotlinx.coroutines.launch
import java.util.UUID

class profile : Fragment(R.layout.fragment_profile) {

    private lateinit var usernameField: EditText
    private lateinit var passwordField: EditText
    private lateinit var registerButton: Button
    private lateinit var loginButton: Button
    private lateinit var userRepo: UserRepo
    private lateinit var expenseDao: ExpenseDao


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        usernameField = view.findViewById(R.id.usernameField)
        passwordField = view.findViewById(R.id.passwordField)
        registerButton = view.findViewById(R.id.registerButton)
        loginButton = view.findViewById(R.id.loginButton)

        // Initialize Room + Repo + Firebase
        val userDao = AppDatabase.Companion.getDatabase(requireContext()).userDao()
        userRepo = UserRepo(userDao, expenseDao )

        registerButton.setOnClickListener {
            val username = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()


            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter all fields", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    val passwordHash = (password)
                    val success = userRepo.register(uid = UUID.randomUUID().toString(), username, passwordHash)

                    if (success) {
                        Toast.makeText(requireContext(), "Registration successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(requireContext(), DashboardActivity::class.java))
                        requireActivity().finish()
                    } else {
                        Toast.makeText(requireContext(), "Username already exists", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }


        loginButton.setOnClickListener {
            val username = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter all fields", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    val success = userRepo.login(username, password)
                    if (success) {
                        val intent = Intent(requireContext(), DashboardActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        Toast.makeText(requireContext(), "Invalid credentials", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
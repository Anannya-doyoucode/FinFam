package com.example.finfam.ui

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.ActivitySignupBinding
import com.example.finfam.model.User

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnCreateAccount.setOnClickListener {
            attemptSignup()
        }

        binding.tvLoginLink.setOnClickListener {
            finish()
        }
    }

    private fun attemptSignup() {
        val fullName = binding.etFullName.text?.toString()?.trim() ?: ""
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString() ?: ""
        val confirmPassword = binding.etConfirmPassword.text?.toString() ?: ""

        // Reset error
        binding.tvErrorMessage.visibility = View.GONE

        // Validation
        if (fullName.isEmpty()) {
            showError("Please enter your full name.")
            binding.etFullName.requestFocus()
            return
        }

        if (email.isEmpty()) {
            showError("Please enter your email address.")
            binding.etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Please enter a valid email address.")
            binding.etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            showError("Please enter a password.")
            binding.etPassword.requestFocus()
            return
        }

        if (password.length < 4) {
            showError("Password must be at least 4 characters.")
            binding.etPassword.requestFocus()
            return
        }

        if (password != confirmPassword) {
            showError("Passwords do not match.")
            binding.etConfirmPassword.requestFocus()
            return
        }

        // Check if email already exists in SQLite
        val existingUser = dbHelper.getUserByEmail(email)
        if (existingUser != null) {
            showError("An account with this email already exists.")
            return
        }

        // Insert new user into SQLite
        val newUser = User(
            fullName = fullName,
            email = email,
            password = password
        )
        val insertedId = dbHelper.insertUser(newUser)

        if (insertedId > 0) {
            Toast.makeText(this, "Account created successfully.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            showError("Failed to create account. Please try again.")
        }
    }

    private fun showError(message: String) {
        binding.tvErrorMessage.text = message
        binding.tvErrorMessage.visibility = View.VISIBLE
    }
}

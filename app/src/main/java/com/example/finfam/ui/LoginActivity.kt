package com.example.finfam.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.finfam.MainActivity
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.ActivityLoginBinding
import com.example.finfam.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.tvSignUpLink.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString() ?: ""

        // Reset error message
        binding.tvErrorMessage.visibility = View.GONE

        // Validation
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
            showError("Please enter your password.")
            binding.etPassword.requestFocus()
            return
        }

        // Validate against SQLite database
        val user = dbHelper.validateLogin(email, password)
        if (user != null) {
            // Save session
            sessionManager.saveUserSession(user.id, user.fullName, user.email)

            // Navigate to Main Dashboard
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            showError("Invalid email or password. Please try again.")
        }
    }

    private fun showError(message: String) {
        binding.tvErrorMessage.text = message
        binding.tvErrorMessage.visibility = View.VISIBLE
    }
}

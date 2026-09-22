package com.example.finfam.ui.savings

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.ActivityCreateGoalBinding
import com.example.finfam.model.SavingsGoal
import com.example.finfam.utils.SessionManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateGoalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateGoalBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private var selectedDeadline: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGoalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        setupDatePicker()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSubmitGoal.setOnClickListener {
            saveGoal()
        }
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            selectedDeadline = sdf.format(calendar.time)
            binding.etDeadline.setText(selectedDeadline)
        }

        binding.etDeadline.setOnClickListener {
            DatePickerDialog(
                this,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun saveGoal() {
        val userId = sessionManager.getUserId()
        if (userId <= 0) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val name = binding.etGoalName.text?.toString()?.trim() ?: ""
        val targetAmountStr = binding.etTargetAmount.text?.toString()?.trim() ?: ""
        val initialAmountStr = binding.etInitialAmount.text?.toString()?.trim() ?: "0"

        binding.tvErrorMessage.visibility = View.GONE

        // Validations
        if (name.isEmpty()) {
            showError("Please enter a goal name.")
            binding.etGoalName.requestFocus()
            return
        }

        val targetAmount = targetAmountStr.toDoubleOrNull()
        if (targetAmount == null || targetAmount <= 0) {
            showError("Please enter a valid positive target amount.")
            binding.etTargetAmount.requestFocus()
            return
        }

        val initialAmount = initialAmountStr.toDoubleOrNull() ?: 0.0
        if (initialAmount < 0) {
            showError("Initial amount cannot be negative.")
            binding.etInitialAmount.requestFocus()
            return
        }

        // Insert into SQLite
        val newGoal = SavingsGoal(
            userId = userId,
            name = name,
            targetAmount = targetAmount,
            savedAmount = initialAmount,
            deadline = if (selectedDeadline.isEmpty()) null else selectedDeadline
        )

        val id = dbHelper.addSavingsGoal(newGoal)
        if (id > 0) {
            Toast.makeText(this, "Savings goal created successfully.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            showError("Failed to create savings goal. Please try again.")
        }
    }

    private fun showError(message: String) {
        binding.tvErrorMessage.text = message
        binding.tvErrorMessage.visibility = View.VISIBLE
    }
}

package com.example.finfam.ui.transactions

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finfam.R
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.ActivityAddTransactionBinding
import com.example.finfam.model.Transaction
import com.example.finfam.utils.SessionManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DEFAULT_TYPE = "extra_default_type"
    }

    private lateinit var binding: ActivityAddTransactionBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private val categories = arrayOf(
        "Food",
        "Transport",
        "Education",
        "Bills",
        "Shopping",
        "Entertainment",
        "Healthcare",
        "Salary",
        "Freelance",
        "Other"
    )

    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        setupCategoriesSpinner()
        setupDatePicker()
        setupTypeToggle()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSaveTransaction.setOnClickListener {
            saveTransaction()
        }

        // Handle initial type passed via intent
        val defaultType = intent.getStringExtra(EXTRA_DEFAULT_TYPE) ?: "EXPENSE"
        if (defaultType.equals("INCOME", ignoreCase = true)) {
            binding.toggleType.check(R.id.btnTypeIncome)
            binding.spinnerCategory.setSelection(categories.indexOf("Salary").coerceAtLeast(0))
        } else {
            binding.toggleType.check(R.id.btnTypeExpense)
        }
    }

    private fun setupCategoriesSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedDate = sdf.format(Date())
        binding.etDate.setText(selectedDate)

        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            selectedDate = sdf.format(calendar.time)
            binding.etDate.setText(selectedDate)
        }

        binding.etDate.setOnClickListener {
            DatePickerDialog(
                this,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupTypeToggle() {
        binding.toggleType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnTypeIncome) {
                    val salaryIndex = categories.indexOf("Salary")
                    if (salaryIndex >= 0) binding.spinnerCategory.setSelection(salaryIndex)
                } else {
                    val foodIndex = categories.indexOf("Food")
                    if (foodIndex >= 0) binding.spinnerCategory.setSelection(foodIndex)
                }
            }
        }
    }

    private fun saveTransaction() {
        val userId = sessionManager.getUserId()
        if (userId <= 0) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val title = binding.etTitle.text?.toString()?.trim() ?: ""
        val amountStr = binding.etAmount.text?.toString()?.trim() ?: ""
        val category = binding.spinnerCategory.selectedItem?.toString() ?: "Other"
        val description = binding.etDescription.text?.toString()?.trim()
        val type = if (binding.toggleType.checkedButtonId == R.id.btnTypeIncome) "INCOME" else "EXPENSE"

        binding.tvErrorMessage.visibility = View.GONE

        // Validations
        if (title.isEmpty()) {
            showError("Please enter a transaction title.")
            binding.etTitle.requestFocus()
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            showError("Please enter a valid positive amount.")
            binding.etAmount.requestFocus()
            return
        }

        if (selectedDate.isEmpty()) {
            showError("Please select a date.")
            return
        }

        // Insert transaction into SQLite
        val transaction = Transaction(
            userId = userId,
            title = title,
            amount = amount,
            type = type,
            category = category,
            date = selectedDate,
            description = if (description.isNullOrEmpty()) null else description
        )

        val id = dbHelper.addTransaction(transaction)
        if (id > 0) {
            Toast.makeText(this, "Transaction saved successfully.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            showError("Failed to save transaction. Please try again.")
        }
    }

    private fun showError(message: String) {
        binding.tvErrorMessage.text = message
        binding.tvErrorMessage.visibility = View.VISIBLE
    }
}

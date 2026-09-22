package com.example.finfam.ui.transactions

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finfam.R
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.ActivityEditTransactionBinding
import com.example.finfam.model.Transaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTransactionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    }

    private lateinit var binding: ActivityEditTransactionBinding
    private lateinit var dbHelper: DatabaseHelper
    private var transactionId: Long = -1L
    private var currentTransaction: Transaction? = null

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
        binding = ActivityEditTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        transactionId = intent.getLongExtra(EXTRA_TRANSACTION_ID, -1L)

        setupCategoriesSpinner()
        setupDatePicker()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnUpdateTransaction.setOnClickListener {
            updateTransaction()
        }

        loadTransactionData()
    }

    private fun setupCategoriesSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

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

    // Pre-fill existing SQLite values
    private fun loadTransactionData() {
        currentTransaction = dbHelper.getTransactionById(transactionId)
        val transaction = currentTransaction

        if (transaction == null) {
            Toast.makeText(this, "Transaction not found.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.etTitle.setText(transaction.title)
        binding.etAmount.setText(transaction.amount.toString())
        selectedDate = transaction.date
        binding.etDate.setText(selectedDate)
        binding.etDescription.setText(transaction.description ?: "")

        val categoryIndex = categories.indexOf(transaction.category)
        if (categoryIndex >= 0) {
            binding.spinnerCategory.setSelection(categoryIndex)
        }

        if (transaction.type.equals("INCOME", ignoreCase = true)) {
            binding.toggleType.check(R.id.btnTypeIncome)
        } else {
            binding.toggleType.check(R.id.btnTypeExpense)
        }
    }

    private fun updateTransaction() {
        val transaction = currentTransaction ?: return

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

        // Update transaction in SQLite
        val updated = transaction.copy(
            title = title,
            amount = amount,
            type = type,
            category = category,
            date = selectedDate,
            description = if (description.isNullOrEmpty()) null else description
        )

        val success = dbHelper.updateTransaction(updated)
        if (success) {
            Toast.makeText(this, "Transaction updated successfully.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            showError("Failed to update transaction in database.")
        }
    }

    private fun showError(message: String) {
        binding.tvErrorMessage.text = message
        binding.tvErrorMessage.visibility = View.VISIBLE
    }
}

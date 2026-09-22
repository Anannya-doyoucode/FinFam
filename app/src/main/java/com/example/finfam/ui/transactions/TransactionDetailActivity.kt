package com.example.finfam.ui.transactions

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.finfam.R
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.ActivityTransactionDetailBinding
import com.example.finfam.model.Transaction
import com.example.finfam.utils.FormatUtils

class TransactionDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    }

    private lateinit var binding: ActivityTransactionDetailBinding
    private lateinit var dbHelper: DatabaseHelper
    private var transactionId: Long = -1L
    private var currentTransaction: Transaction? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        transactionId = intent.getLongExtra(EXTRA_TRANSACTION_ID, -1L)

        if (transactionId <= 0) {
            Toast.makeText(this, "Transaction not found.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, EditTransactionActivity::class.java)
            intent.putExtra(EditTransactionActivity.EXTRA_TRANSACTION_ID, transactionId)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            confirmDelete()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTransactionDetails()
    }

    private fun loadTransactionDetails() {
        currentTransaction = dbHelper.getTransactionById(transactionId)
        val transaction = currentTransaction

        if (transaction == null) {
            // Might have been deleted or not found
            finish()
            return
        }

        val isIncome = transaction.type.equals("INCOME", ignoreCase = true)
        val formattedAmount = FormatUtils.formatCurrency(transaction.amount)

        if (isIncome) {
            binding.tvAmount.text = "+ $formattedAmount"
            binding.tvAmount.setTextColor(ContextCompat.getColor(this, R.color.income_green))
            binding.tvTypeBadge.text = "INCOME"
            binding.tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.income_green))
            binding.tvTypeBadge.setBackgroundResource(R.drawable.bg_pill_income)
            binding.iconContainer.setBackgroundResource(R.drawable.bg_circle_income)
            binding.ivTypeIcon.setImageResource(R.drawable.ic_income)
            binding.ivTypeIcon.setColorFilter(ContextCompat.getColor(this, R.color.income_green))
        } else {
            binding.tvAmount.text = "- $formattedAmount"
            binding.tvAmount.setTextColor(ContextCompat.getColor(this, R.color.expense_red))
            binding.tvTypeBadge.text = "EXPENSE"
            binding.tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.expense_red))
            binding.tvTypeBadge.setBackgroundResource(R.drawable.bg_pill_expense)
            binding.iconContainer.setBackgroundResource(R.drawable.bg_circle_expense)
            binding.ivTypeIcon.setImageResource(R.drawable.ic_expense)
            binding.ivTypeIcon.setColorFilter(ContextCompat.getColor(this, R.color.expense_red))
        }

        binding.tvTitle.text = transaction.title
        binding.tvCategory.text = transaction.category
        binding.tvDate.text = transaction.date
        binding.tvDescription.text = if (!transaction.description.isNullOrEmpty()) transaction.description else "No description provided."
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Delete Transaction")
            .setMessage("Are you sure you want to permanently delete this transaction?")
            .setPositiveButton("Delete") { _, _ ->
                // Delete record from SQLite
                val success = dbHelper.deleteTransaction(transactionId)
                if (success) {
                    Toast.makeText(this, "Transaction deleted successfully.", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Failed to delete transaction.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

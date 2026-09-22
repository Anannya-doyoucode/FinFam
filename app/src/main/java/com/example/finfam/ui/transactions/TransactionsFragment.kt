package com.example.finfam.ui.transactions

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finfam.R
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.FragmentTransactionsBinding
import com.example.finfam.ui.adapters.TransactionAdapter
import com.example.finfam.utils.SessionManager

class TransactionsFragment : Fragment() {

    private var _binding: FragmentTransactionsBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var userId: Long = -1L

    private lateinit var transactionAdapter: TransactionAdapter
    private var currentFilter: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransactionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())
        userId = sessionManager.getUserId()

        setupRecyclerView()
        setupFilters()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadTransactions()
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter(emptyList()) { transaction ->
            val intent = Intent(requireContext(), TransactionDetailActivity::class.java)
            intent.putExtra(TransactionDetailActivity.EXTRA_TRANSACTION_ID, transaction.id)
            startActivity(intent)
        }
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionAdapter
        }
    }

    private fun setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilter = when {
                checkedIds.contains(R.id.chipIncome) -> "INCOME"
                checkedIds.contains(R.id.chipExpense) -> "EXPENSE"
                else -> "ALL"
            }
            loadTransactions()
        }
    }

    private fun setupListeners() {
        binding.fabAddTransaction.setOnClickListener {
            val intent = Intent(requireContext(), AddTransactionActivity::class.java)
            val defaultType = if (currentFilter == "INCOME") "INCOME" else "EXPENSE"
            intent.putExtra(AddTransactionActivity.EXTRA_DEFAULT_TYPE, defaultType)
            startActivity(intent)
        }
    }

    // Retrieve transactions from SQLite with active filter
    private fun loadTransactions() {
        if (userId <= 0) return

        val transactions = dbHelper.getTransactionsForUser(userId, currentFilter)

        if (transactions.isEmpty()) {
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.rvTransactions.visibility = View.GONE
            binding.tvTransactionSummary.text = "No transactions found"
        } else {
            binding.layoutEmptyState.visibility = View.GONE
            binding.rvTransactions.visibility = View.VISIBLE
            transactionAdapter.updateList(transactions)
            val filterLabel = when (currentFilter) {
                "INCOME" -> "income"
                "EXPENSE" -> "expense"
                else -> ""
            }
            binding.tvTransactionSummary.text = "Showing ${transactions.size} $filterLabel transaction${if (transactions.size > 1) "s" else ""}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

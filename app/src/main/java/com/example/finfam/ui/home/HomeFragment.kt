package com.example.finfam.ui.home

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finfam.MainActivity
import com.example.finfam.R
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.DialogAddMoneyBinding
import com.example.finfam.databinding.DialogEditGoalBinding
import com.example.finfam.databinding.FragmentHomeBinding
import com.example.finfam.model.SavingsGoal
import com.example.finfam.model.Transaction
import com.example.finfam.ui.adapters.SavingsGoalAdapter
import com.example.finfam.ui.adapters.TransactionAdapter
import com.example.finfam.ui.insights.InsightsActivity
import com.example.finfam.ui.savings.CreateGoalActivity
import com.example.finfam.ui.transactions.AddTransactionActivity
import com.example.finfam.ui.transactions.TransactionDetailActivity
import com.example.finfam.utils.FormatUtils
import com.example.finfam.utils.SessionManager

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var userId: Long = -1L

    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var savingsGoalAdapter: SavingsGoalAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())
        userId = sessionManager.getUserId()

        setupRecyclerViews()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        // Switching tabs uses hide/show, so the fragment can stay resumed.
        if (!hidden && isResumed) loadSavingsGoals()
    }

    private fun setupRecyclerViews() {
        // Recent transactions adapter
        transactionAdapter = TransactionAdapter(emptyList()) { transaction ->
            val intent = Intent(requireContext(), TransactionDetailActivity::class.java)
            intent.putExtra(TransactionDetailActivity.EXTRA_TRANSACTION_ID, transaction.id)
            startActivity(intent)
        }
        binding.rvRecentTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionAdapter
        }

        // Savings goals adapter
        savingsGoalAdapter = SavingsGoalAdapter(
            goals = emptyList(),
            onAddMoneyClick = { goal -> showAddMoneyDialog(goal) },
            onEditClick = { goal -> showEditGoalDialog(goal) },
            onDeleteClick = { goal -> confirmDeleteGoal(goal) }
        )
        binding.rvDashboardSavings.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = savingsGoalAdapter
        }
    }

    private fun setupListeners() {
        // Quick add income
        binding.btnQuickAddIncome.setOnClickListener {
            val intent = Intent(requireContext(), AddTransactionActivity::class.java)
            intent.putExtra(AddTransactionActivity.EXTRA_DEFAULT_TYPE, "INCOME")
            startActivity(intent)
        }

        // Quick add expense
        binding.btnQuickAddExpense.setOnClickListener {
            val intent = Intent(requireContext(), AddTransactionActivity::class.java)
            intent.putExtra(AddTransactionActivity.EXTRA_DEFAULT_TYPE, "EXPENSE")
            startActivity(intent)
        }

        // Quick new goal
        binding.btnQuickNewGoal.setOnClickListener {
            startActivity(Intent(requireContext(), CreateGoalActivity::class.java))
        }

        // Quick insights
        binding.btnQuickInsights.setOnClickListener {
            startActivity(Intent(requireContext(), InsightsActivity::class.java))
        }

        // View All Transactions
        binding.tvViewAllTransactions.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.menu_transactions)
        }

        // View All Savings
        binding.tvViewAllSavings.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.menu_savings)
        }
    }

    // Load and calculate all dashboard metrics directly from SQLite
    private fun loadDashboardData() {
        if (userId <= 0) return

        // 1. User Greeting
        val userName = sessionManager.getUserName()
        binding.tvGreeting.text = "Good morning, $userName"

        // 2. Financial Balance & Totals from SQLite
        val totalIncome = dbHelper.getTotalIncome(userId)
        val totalExpenses = dbHelper.getTotalExpense(userId)
        val balance = dbHelper.getBalance(userId)

        binding.tvTotalBalance.text = FormatUtils.formatCurrency(balance)
        binding.tvTotalIncome.text = FormatUtils.formatCurrency(totalIncome)
        binding.tvTotalExpenses.text = FormatUtils.formatCurrency(totalExpenses)

        // 3. Recent Transactions (latest 5)
        val recentTransactions = dbHelper.getRecentTransactionsForUser(userId, 5)
        if (recentTransactions.isEmpty()) {
            binding.layoutEmptyTransactions.visibility = View.VISIBLE
            binding.rvRecentTransactions.visibility = View.GONE
        } else {
            binding.layoutEmptyTransactions.visibility = View.GONE
            binding.rvRecentTransactions.visibility = View.VISIBLE
            transactionAdapter.updateList(recentTransactions)
        }

        // 4. Savings Goals
        loadSavingsGoals()
    }

    private fun loadSavingsGoals() {
        if (userId <= 0) return

        val savingsGoals = dbHelper.getSavingsGoals(userId)
        if (savingsGoals.isEmpty()) {
            binding.layoutEmptySavings.visibility = View.VISIBLE
            binding.rvDashboardSavings.visibility = View.GONE
        } else {
            binding.layoutEmptySavings.visibility = View.GONE
            binding.rvDashboardSavings.visibility = View.VISIBLE
            savingsGoalAdapter.updateList(savingsGoals)
        }
    }

    private fun showAddMoneyDialog(goal: SavingsGoal) {
        val dialogBinding = DialogAddMoneyBinding.inflate(layoutInflater)
        dialogBinding.tvGoalInfo.text = "${goal.name} (Current: ${FormatUtils.formatCurrency(goal.savedAmount)} / ${FormatUtils.formatCurrency(goal.targetAmount)})"

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancelAddMoney.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnConfirmAddMoney.setOnClickListener {
            val amountStr = dialogBinding.etAddAmount.text?.toString()?.trim() ?: ""
            val amount = amountStr.toDoubleOrNull()

            if (amount == null || amount <= 0) {
                dialogBinding.tvAddMoneyError.visibility = View.VISIBLE
                dialogBinding.tvAddMoneyError.text = "Please enter a valid positive amount."
            } else {
                val success = dbHelper.addSavingsAmount(goal.id, amount)
                if (success) {
                    Toast.makeText(requireContext(), "Added ${FormatUtils.formatCurrency(amount)} to ${goal.name}", Toast.LENGTH_SHORT).show()
                    loadDashboardData()
                    dialog.dismiss()
                } else {
                    dialogBinding.tvAddMoneyError.visibility = View.VISIBLE
                    dialogBinding.tvAddMoneyError.text = "Failed to update savings in database."
                }
            }
        }

        dialog.show()
    }

    private fun showEditGoalDialog(goal: SavingsGoal) {
        val dialogBinding = DialogEditGoalBinding.inflate(layoutInflater)
        dialogBinding.etEditGoalName.setText(goal.name)
        dialogBinding.etEditTargetAmount.setText(goal.targetAmount.toString())
        dialogBinding.etEditDeadline.setText(goal.deadline ?: "")

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancelEditGoal.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnConfirmEditGoal.setOnClickListener {
            val name = dialogBinding.etEditGoalName.text?.toString()?.trim() ?: ""
            val targetAmountStr = dialogBinding.etEditTargetAmount.text?.toString()?.trim() ?: ""
            val targetAmount = targetAmountStr.toDoubleOrNull()
            val deadline = dialogBinding.etEditDeadline.text?.toString()?.trim()

            if (name.isEmpty()) {
                dialogBinding.tvEditGoalError.visibility = View.VISIBLE
                dialogBinding.tvEditGoalError.text = "Please enter a goal name."
                return@setOnClickListener
            }

            if (targetAmount == null || targetAmount <= 0) {
                dialogBinding.tvEditGoalError.visibility = View.VISIBLE
                dialogBinding.tvEditGoalError.text = "Please enter a valid target amount."
                return@setOnClickListener
            }

            val updatedGoal = goal.copy(
                name = name,
                targetAmount = targetAmount,
                deadline = if (deadline.isNullOrEmpty()) null else deadline
            )

            val success = dbHelper.updateSavingsGoal(updatedGoal)
            if (success) {
                Toast.makeText(requireContext(), "Savings goal updated.", Toast.LENGTH_SHORT).show()
                loadDashboardData()
                dialog.dismiss()
            } else {
                dialogBinding.tvEditGoalError.visibility = View.VISIBLE
                dialogBinding.tvEditGoalError.text = "Failed to update goal in database."
            }
        }

        dialog.show()
    }

    private fun confirmDeleteGoal(goal: SavingsGoal) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Goal")
            .setMessage("Are you sure you want to delete the goal '${goal.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                val success = dbHelper.deleteSavingsGoal(goal.id)
                if (success) {
                    Toast.makeText(requireContext(), "Goal deleted.", Toast.LENGTH_SHORT).show()
                    loadDashboardData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

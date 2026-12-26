package com.example.finfam.ui.savings

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.DialogAddMoneyBinding
import com.example.finfam.databinding.DialogEditGoalBinding
import com.example.finfam.databinding.FragmentSavingsBinding
import com.example.finfam.model.SavingsGoal
import com.example.finfam.ui.adapters.SavingsGoalAdapter
import com.example.finfam.utils.FormatUtils
import com.example.finfam.utils.SessionManager

class SavingsFragment : Fragment() {

    private var _binding: FragmentSavingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var userId: Long = -1L

    private lateinit var savingsGoalAdapter: SavingsGoalAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())
        userId = sessionManager.getUserId()

        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadSavingsGoals()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        // Switching tabs uses hide/show, so the fragment can stay resumed.
        if (!hidden && isResumed) loadSavingsGoals()
    }

    private fun setupRecyclerView() {
        savingsGoalAdapter = SavingsGoalAdapter(
            goals = emptyList(),
            onAddMoneyClick = { goal -> showAddMoneyDialog(goal) },
            onEditClick = { goal -> showEditGoalDialog(goal) },
            onDeleteClick = { goal -> confirmDeleteGoal(goal) }
        )
        binding.rvSavingsGoals.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = savingsGoalAdapter
        }
    }

    private fun setupListeners() {
        binding.fabAddGoal.setOnClickListener {
            startActivity(Intent(requireContext(), CreateGoalActivity::class.java))
        }
    }

    // Retrieve savings goals from SQLite
    private fun loadSavingsGoals() {
        if (userId <= 0) return

        val goals = dbHelper.getSavingsGoals(userId)
        if (goals.isEmpty()) {
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.rvSavingsGoals.visibility = View.GONE
        } else {
            binding.layoutEmptyState.visibility = View.GONE
            binding.rvSavingsGoals.visibility = View.VISIBLE
            savingsGoalAdapter.updateList(goals)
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
                    loadSavingsGoals()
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
                loadSavingsGoals()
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
                    loadSavingsGoals()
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

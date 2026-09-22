package com.example.finfam.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finfam.databinding.ItemSavingsGoalBinding
import com.example.finfam.model.SavingsGoal
import com.example.finfam.utils.FormatUtils

class SavingsGoalAdapter(
    private var goals: List<SavingsGoal>,
    private val onAddMoneyClick: (SavingsGoal) -> Unit,
    private val onEditClick: (SavingsGoal) -> Unit,
    private val onDeleteClick: (SavingsGoal) -> Unit
) : RecyclerView.Adapter<SavingsGoalAdapter.GoalViewHolder>() {

    fun updateList(newList: List<SavingsGoal>) {
        goals = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val binding = ItemSavingsGoalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GoalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        holder.bind(goals[position])
    }

    override fun getItemCount(): Int = goals.size

    inner class GoalViewHolder(private val binding: ItemSavingsGoalBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SavingsGoal) {
            binding.tvGoalName.text = item.name

            if (!item.deadline.isNullOrEmpty()) {
                binding.tvDeadline.visibility = View.VISIBLE
                binding.tvDeadline.text = "Target date: ${item.deadline}"
            } else {
                binding.tvDeadline.visibility = View.GONE
            }

            val savedStr = FormatUtils.formatCurrency(item.savedAmount)
            val targetStr = FormatUtils.formatCurrency(item.targetAmount)
            binding.tvSavedTarget.text = "$savedStr / $targetStr"

            val pct = item.progressPercentage
            binding.tvPercentage.text = "$pct%"
            binding.progressBar.progress = pct

            binding.btnAddMoney.setOnClickListener {
                onAddMoneyClick(item)
            }

            binding.btnEditGoal.setOnClickListener {
                onEditClick(item)
            }

            binding.btnDeleteGoal.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }
}

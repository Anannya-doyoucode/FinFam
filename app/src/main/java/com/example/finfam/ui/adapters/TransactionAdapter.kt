package com.example.finfam.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.finfam.R
import com.example.finfam.databinding.ItemTransactionBinding
import com.example.finfam.model.Transaction
import com.example.finfam.utils.FormatUtils

class TransactionAdapter(
    private var transactions: List<Transaction>,
    private val onItemClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    fun updateList(newList: List<Transaction>) {
        transactions = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(transactions[position])
    }

    override fun getItemCount(): Int = transactions.size

    inner class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Transaction) {
            val context = binding.root.context
            binding.tvTitle.text = item.title
            binding.tvCategoryDate.text = "${item.category} • ${item.date}"

            val isIncome = item.type.equals("INCOME", ignoreCase = true)
            val formattedAmount = FormatUtils.formatCurrency(item.amount)

            if (isIncome) {
                binding.tvAmount.text = "+ $formattedAmount"
                binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.income_green))
                binding.iconContainer.setBackgroundResource(R.drawable.bg_circle_income)
                binding.ivTypeIcon.setImageResource(R.drawable.ic_income)
                binding.ivTypeIcon.setColorFilter(ContextCompat.getColor(context, R.color.income_green))
            } else {
                binding.tvAmount.text = "- $formattedAmount"
                binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.expense_red))
                binding.iconContainer.setBackgroundResource(R.drawable.bg_circle_expense)
                binding.ivTypeIcon.setImageResource(R.drawable.ic_expense)
                binding.ivTypeIcon.setColorFilter(ContextCompat.getColor(context, R.color.expense_red))
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}

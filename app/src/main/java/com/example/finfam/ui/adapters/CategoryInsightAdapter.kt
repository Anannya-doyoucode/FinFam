package com.example.finfam.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finfam.databinding.ItemCategoryInsightBinding
import com.example.finfam.utils.FormatUtils

data class CategorySpending(
    val category: String,
    val amount: Double,
    val percentage: Int
)

class CategoryInsightAdapter(
    private var items: List<CategorySpending>
) : RecyclerView.Adapter<CategoryInsightAdapter.CategoryViewHolder>() {

    fun updateList(newItems: List<CategorySpending>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryInsightBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class CategoryViewHolder(private val binding: ItemCategoryInsightBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CategorySpending) {
            binding.tvCategoryName.text = item.category
            val formatted = FormatUtils.formatCurrency(item.amount)
            binding.tvCategoryAmount.text = "$formatted (${item.percentage}%)"
            binding.pbCategoryPercent.progress = item.percentage
        }
    }
}

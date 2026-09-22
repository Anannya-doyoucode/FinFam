package com.example.finfam.ui.insights

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finfam.data.DatabaseHelper
import com.example.finfam.databinding.ActivityInsightsBinding
import com.example.finfam.ui.adapters.CategoryInsightAdapter
import com.example.finfam.ui.adapters.CategorySpending
import com.example.finfam.utils.FormatUtils
import com.example.finfam.utils.SessionManager

class InsightsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInsightsBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private var userId: Long = -1L

    private lateinit var categoryAdapter: CategoryInsightAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInsightsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)
        userId = sessionManager.getUserId()

        binding.btnBack.setOnClickListener {
            finish()
        }

        setupRecyclerView()
        loadInsights()
    }

    private fun setupRecyclerView() {
        categoryAdapter = CategoryInsightAdapter(emptyList())
        binding.rvCategoryInsights.apply {
            layoutManager = LinearLayoutManager(this@InsightsActivity)
            adapter = categoryAdapter
        }
    }

    // Perform database-based calculations for insights
    private fun loadInsights() {
        if (userId <= 0) return

        // 1. Calculations from SQLite
        val totalIncome = dbHelper.getTotalIncome(userId)
        val totalExpense = dbHelper.getTotalExpense(userId)
        val netBalance = dbHelper.getBalance(userId)

        binding.tvNetBalance.text = FormatUtils.formatCurrency(netBalance)
        binding.tvTotalIncome.text = FormatUtils.formatCurrency(totalIncome)
        binding.tvTotalExpenses.text = FormatUtils.formatCurrency(totalExpense)

        // 2. Category spending breakdown
        val categoryTotals = dbHelper.getCategoryTotals(userId)
        if (categoryTotals.isEmpty()) {
            binding.tvEmptyCategories.visibility = View.VISIBLE
            binding.cardCategoryList.visibility = View.GONE
            binding.tvInsightTopCategory.text = "• No expense transactions recorded yet."
        } else {
            binding.tvEmptyCategories.visibility = View.GONE
            binding.cardCategoryList.visibility = View.VISIBLE

            val spendingList = mutableListOf<CategorySpending>()
            var topCategory = ""
            var topAmount = 0.0

            for ((category, amount) in categoryTotals) {
                val percentage = if (totalExpense > 0) {
                    ((amount / totalExpense) * 100).toInt().coerceIn(0, 100)
                } else 0

                spendingList.add(CategorySpending(category, amount, percentage))

                if (amount > topAmount) {
                    topAmount = amount
                    topCategory = category
                }
            }

            categoryAdapter.updateList(spendingList)
            binding.tvInsightTopCategory.text = "• Your highest spending category is $topCategory (${FormatUtils.formatCurrency(topAmount)})."
        }

        // 3. Overall expense & savings rate insights
        val formattedExpenses = FormatUtils.formatCurrency(totalExpense)
        if (totalIncome > 0) {
            val expenseRatio = ((totalExpense / totalIncome) * 100).toInt()
            binding.tvInsightExpenseSummary.text = "• Your total expenses are $formattedExpenses ($expenseRatio% of total income)."
        } else {
            binding.tvInsightExpenseSummary.text = "• Your total expenses are $formattedExpenses."
        }

        // 4. Savings goals progress calculation
        val goals = dbHelper.getSavingsGoals(userId)
        if (goals.isNotEmpty()) {
            var totalTarget = 0.0
            var totalSaved = 0.0
            for (goal in goals) {
                totalTarget += goal.targetAmount
                totalSaved += goal.savedAmount
            }
            val overallProgress = if (totalTarget > 0) {
                ((totalSaved / totalTarget) * 100).toInt().coerceIn(0, 100)
            } else 0
            binding.tvInsightSavingsProgress.text = "• Your total savings progress across ${goals.size} goal${if (goals.size > 1) "s" else ""} is $overallProgress%."
        } else {
            binding.tvInsightSavingsProgress.text = "• You currently have no active savings goals."
        }
    }
}

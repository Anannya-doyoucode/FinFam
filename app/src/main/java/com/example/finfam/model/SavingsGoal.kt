package com.example.finfam.model

data class SavingsGoal(
    val id: Long = 0,
    val userId: Long,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val deadline: String? = null,
    val createdAt: String = ""
) {
    val progressPercentage: Int
        get() = if (targetAmount > 0) {
            ((savedAmount / targetAmount) * 100).toInt().coerceIn(0, 100)
        } else 0
}

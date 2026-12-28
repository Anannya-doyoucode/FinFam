package com.example.finfam.model

import java.math.RoundingMode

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
        get() = when {
            !targetAmount.isFinite() || !savedAmount.isFinite() -> 0
            targetAmount <= 0 || savedAmount <= 0 -> 0
            savedAmount >= targetAmount -> 100
            else -> savedAmount.toBigDecimal().movePointRight(2)
                .divide(targetAmount.toBigDecimal(), 0, RoundingMode.DOWN).toInt()
        }
}

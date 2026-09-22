package com.example.finfam.model

data class Transaction(
    val id: Long = 0,
    val userId: Long,
    val title: String,
    val amount: Double,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String,
    val date: String,
    val description: String? = null,
    val createdAt: String = ""
)

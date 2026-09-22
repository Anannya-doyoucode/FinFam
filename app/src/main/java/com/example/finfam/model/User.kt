package com.example.finfam.model

data class User(
    val id: Long = 0,
    val fullName: String,
    val email: String,
    val password: String,
    val createdAt: String = ""
)

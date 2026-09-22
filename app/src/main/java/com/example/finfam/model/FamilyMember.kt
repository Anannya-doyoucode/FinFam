package com.example.finfam.model

data class FamilyMember(
    val id: Long = 0,
    val groupId: Long,
    val name: String,
    val email: String? = null,
    val role: String, // Parent, Child, Sibling, Other
    val createdAt: String = ""
)

package com.example.finfam.model

data class FamilyGroup(
    val id: Long = 0,
    val ownerUserId: Long,
    val groupName: String,
    val createdAt: String = ""
)

package com.example.listasmart.model

data class User(
    val id: Long,
    val email: String,
    val createdAt: Long,
    val name: String = "",
)

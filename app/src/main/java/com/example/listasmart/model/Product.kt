package com.example.listasmart.model

data class Product(
    val id: Long,
    val name: String,
    val category: String? = null,
    val barcode: String? = null,
    val createdAt: Long = 0L,
    val brand: String? = null,
    val favorite: Boolean = false,
    val apiId: String? = null,
    val imageUrl: String? = null,
)

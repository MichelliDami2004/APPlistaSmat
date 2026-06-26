package com.example.listasmart.model

data class ShoppingList(
    val id: Long = UNSAVED_ID,
    val name: String,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
) {
    companion object {
        const val UNSAVED_ID: Long = 0L
    }
}

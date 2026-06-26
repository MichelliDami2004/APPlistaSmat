package com.example.listasmart.model

data class ListItem(
    val id: Long = UNSAVED_ID,
    val listId: Long,
    val name: String,
    val quantity: Int = 1,
    val unitPriceCents: Long = 0L,
    val supermarket: String? = null,
    val favorite: Boolean = false,
    val purchased: Boolean = false,
) {
    val totalPriceCents: Long
        get() = unitPriceCents * quantity

    companion object {
        const val UNSAVED_ID: Long = 0L
    }
}

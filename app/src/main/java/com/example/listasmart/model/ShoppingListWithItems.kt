package com.example.listasmart.model

data class ShoppingListWithItems(
    val shoppingList: ShoppingList,
    val items: List<ListItem> = emptyList(),
    val totalEstimatedCents: Long = items.sumOf { it.totalPriceCents },
)

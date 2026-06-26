package com.example.listasmart.ui

import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ShoppingListWithItems

interface ListDetailView {

    fun showListName(name: String)

    fun showItems(items: List<ListItem>)

    fun showEmptyItems()

    fun showTotal(totalCents: Long)

    fun showItemCount(totalItems: Int)

    fun showListNotFound()

    fun showInvalidItem()
}

class ListDetailPresenter(
    private val repository: ShoppingListRepository,
    private val view: ListDetailView,
    private val listId: Long,
) {

    private var current: ShoppingListWithItems? = null

    fun load() {
        val detail = repository.getListWithItems(listId)
        if (detail == null) {
            current = null
            view.showListNotFound()
            return
        }
        current = detail
        view.showListName(detail.shoppingList.name)
        if (detail.items.isEmpty()) {
            view.showEmptyItems()
        } else {
            view.showItems(detail.items)
        }
        view.showTotal(detail.totalEstimatedCents)
        view.showItemCount(detail.items.sumOf { it.quantity })
    }

    fun incrementQuantity(itemId: Long) = changeQuantity(itemId, +1)

    fun decrementQuantity(itemId: Long) = changeQuantity(itemId, -1)

    private fun changeQuantity(itemId: Long, delta: Int) {
        val item = current?.items?.firstOrNull { it.id == itemId } ?: return
        val newQuantity = (item.quantity + delta).coerceAtLeast(1)
        if (newQuantity == item.quantity) return
        if (repository.updateItem(item.copy(quantity = newQuantity))) load()
    }

    fun renameList(rawName: String): Boolean {
        val name = rawName.trim()
        if (name.isEmpty()) {
            view.showInvalidItem()
            return false
        }
        val renamed = repository.updateListName(listId, name)
        if (renamed) load()
        return renamed
    }

    fun saveItem(
        itemId: Long,
        rawName: String,
        rawQuantity: String,
        rawPrice: String,
        rawSupermarket: String,
        favorite: Boolean,
    ): Boolean {
        val name = rawName.trim()
        val quantity = parseQuantity(rawQuantity)
        val priceCents = parsePriceCents(rawPrice)
        if (name.isEmpty() || quantity == null || priceCents == null) {
            view.showInvalidItem()
            return false
        }

        val supermarket = rawSupermarket.trim().ifEmpty { null }
        val existing = current?.items?.firstOrNull { it.id == itemId }
        val item = ListItem(
            id = itemId,
            listId = listId,
            name = name,
            quantity = quantity,
            unitPriceCents = priceCents,
            supermarket = supermarket,
            favorite = favorite,
            purchased = existing?.purchased ?: false,
        )

        val saved = if (itemId == ListItem.UNSAVED_ID) {
            repository.addItem(item) > 0
        } else {
            repository.updateItem(item)
        }
        if (saved) load()
        return saved
    }

    fun deleteItem(itemId: Long): Boolean {
        val removed = repository.deleteItem(itemId)
        if (removed) load()
        return removed
    }

    private fun parseQuantity(raw: String): Int? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return 1
        val quantity = trimmed.toIntOrNull() ?: return null
        return if (quantity >= 1) quantity else null
    }

    private fun parsePriceCents(raw: String): Long? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return 0L
        val value = trimmed.replace(',', '.').toDoubleOrNull() ?: return null
        if (value < 0) return null
        return Math.round(value * 100)
    }
}

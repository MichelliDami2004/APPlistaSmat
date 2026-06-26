package com.example.listasmart.ui

import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ShoppingList

data class ShoppingListSummary(
    val list: ShoppingList,
    val itemCount: Int,
    val totalCents: Long,
)

interface ListBrowserView {

    fun showHeader(listCount: Int, totalCents: Long)

    fun showLists(lists: List<ShoppingListSummary>)

    fun showEmptyState()
}

class ListBrowserPresenter(
    private val repository: ShoppingListRepository,
    private val view: ListBrowserView,
) {

    fun load() {
        val summaries = repository.getAllLists().map { list ->
            val detail = repository.getListWithItems(list.id)
            ShoppingListSummary(
                list = list,
                itemCount = detail?.items?.size ?: 0,
                totalCents = detail?.totalEstimatedCents ?: 0L,
            )
        }

        view.showHeader(summaries.size, summaries.sumOf { it.totalCents })

        if (summaries.isEmpty()) {
            view.showEmptyState()
        } else {
            view.showLists(summaries)
        }
    }

    fun createList(rawName: String): Boolean {
        val name = rawName.trim()
        if (name.isEmpty()) return false
        repository.createList(name)
        load()
        return true
    }

    fun deleteList(listId: Long): Boolean {
        val removed = repository.deleteList(listId)
        if (removed) load()
        return removed
    }
}

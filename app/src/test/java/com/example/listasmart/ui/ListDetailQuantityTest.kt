package com.example.listasmart.ui

import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ShoppingList
import com.example.listasmart.model.ShoppingListWithItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListDetailQuantityTest {

    private class RecordingView : ListDetailView {
        var name: String? = null
        var itemCount: Int? = null
        var invalidShown = false

        override fun showListName(name: String) { this.name = name }
        override fun showItems(items: List<ListItem>) = Unit
        override fun showEmptyItems() = Unit
        override fun showTotal(totalCents: Long) = Unit
        override fun showItemCount(totalItems: Int) { itemCount = totalItems }
        override fun showListNotFound() = Unit
        override fun showInvalidItem() { invalidShown = true }
    }

    private class FakeRepository(
        var listName: String = "Compras da Semana",
        val items: MutableList<ListItem> = mutableListOf(),
    ) : ShoppingListRepository {
        override fun getAllLists(): List<ShoppingList> =
            listOf(ShoppingList(LIST_ID, listName, 0, 0))

        override fun getListWithItems(listId: Long): ShoppingListWithItems? =
            if (listId == LIST_ID) {
                ShoppingListWithItems(
                    shoppingList = ShoppingList(LIST_ID, listName, 0, 0),
                    items = items.toList(),
                    totalEstimatedCents = items.sumOf { it.totalPriceCents },
                )
            } else {
                null
            }

        override fun createList(name: String): Long = LIST_ID
        override fun updateListName(listId: Long, name: String): Boolean {
            listName = name
            return true
        }
        override fun deleteList(listId: Long): Boolean = false
        override fun addItem(item: ListItem): Long = 0L
        override fun updateItem(item: ListItem): Boolean {
            val index = items.indexOfFirst { it.id == item.id }
            if (index < 0) return false
            items[index] = item
            return true
        }
        override fun deleteItem(itemId: Long): Boolean = items.removeIf { it.id == itemId }

        companion object {
            const val LIST_ID = 1L
        }
    }

    private val view = RecordingView()

    private fun item(id: Long, quantity: Int) =
        ListItem(id = id, listId = FakeRepository.LIST_ID, name = "Item $id", quantity = quantity)

    @Test
    fun `total de itens soma as quantidades`() {
        val repo = FakeRepository(items = mutableListOf(item(1, 1), item(2, 2), item(3, 3)))
        ListDetailPresenter(repo, view, FakeRepository.LIST_ID).load()

        assertEquals(6, view.itemCount)
    }

    @Test
    fun `incrementar aumenta a quantidade e recarrega o contador`() {
        val repo = FakeRepository(items = mutableListOf(item(1, 1)))
        val presenter = ListDetailPresenter(repo, view, FakeRepository.LIST_ID)
        presenter.load()

        presenter.incrementQuantity(1)

        assertEquals(2, repo.items.first().quantity)
        assertEquals(2, view.itemCount)
    }

    @Test
    fun `decrementar respeita o minimo de 1`() {
        val repo = FakeRepository(items = mutableListOf(item(1, 1)))
        val presenter = ListDetailPresenter(repo, view, FakeRepository.LIST_ID)
        presenter.load()

        presenter.decrementQuantity(1)

        assertEquals(1, repo.items.first().quantity)
    }

    @Test
    fun `decrementar reduz quando acima do minimo`() {
        val repo = FakeRepository(items = mutableListOf(item(1, 3)))
        val presenter = ListDetailPresenter(repo, view, FakeRepository.LIST_ID)
        presenter.load()

        presenter.decrementQuantity(1)

        assertEquals(2, repo.items.first().quantity)
        assertEquals(2, view.itemCount)
    }

    @Test
    fun `renomear lista atualiza o nome exibido`() {
        val repo = FakeRepository(items = mutableListOf(item(1, 1)))
        val presenter = ListDetailPresenter(repo, view, FakeRepository.LIST_ID)
        presenter.load()

        assertTrue(presenter.renameList("Feira do Mês"))

        assertEquals("Feira do Mês", repo.listName)
        assertEquals("Feira do Mês", view.name)
    }

    @Test
    fun `renomear com nome em branco e rejeitado`() {
        val repo = FakeRepository(items = mutableListOf(item(1, 1)))
        val presenter = ListDetailPresenter(repo, view, FakeRepository.LIST_ID)
        presenter.load()

        assertFalse(presenter.renameList("   "))

        assertTrue(view.invalidShown)
        assertEquals("Compras da Semana", repo.listName)
    }
}

package com.example.listasmart.ui

import com.example.listasmart.data.JdbcDatabase
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.data.SqliteShoppingListRepository
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ShoppingList
import com.example.listasmart.model.ShoppingListWithItems
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListDetailPresenterTest {

    private class RecordingView : ListDetailView {
        var name: String? = null
        var shownItems: List<ListItem>? = null
        var emptyShown = false
        var totalCents: Long? = null
        var itemCount: Int? = null
        var notFoundShown = false
        var invalidShown = false

        override fun showListName(name: String) {
            this.name = name
        }

        override fun showItems(items: List<ListItem>) {
            shownItems = items
            emptyShown = false
        }

        override fun showEmptyItems() {
            emptyShown = true
            shownItems = null
        }

        override fun showTotal(totalCents: Long) {
            this.totalCents = totalCents
        }

        override fun showItemCount(totalItems: Int) {
            itemCount = totalItems
        }

        override fun showListNotFound() {
            notFoundShown = true
        }

        override fun showInvalidItem() {
            invalidShown = true
        }
    }

    private val view = RecordingView()

    private class FakeRepository : ShoppingListRepository {
        val items = mutableListOf<ListItem>()
        var addCalls = 0
        var updateCalls = 0
        var deleteCalls = 0
        private var nextId = 1L

        override fun getListWithItems(listId: Long): ShoppingListWithItems? {
            if (listId != LIST_ID) return null
            return ShoppingListWithItems(
                shoppingList = ShoppingList(id = LIST_ID, name = "Mercado"),
                items = items.toList(),
            )
        }

        override fun addItem(item: ListItem): Long {
            addCalls++
            val id = nextId++
            items.add(item.copy(id = id))
            return id
        }

        override fun updateItem(item: ListItem): Boolean {
            updateCalls++
            val index = items.indexOfFirst { it.id == item.id }
            if (index < 0) return false
            items[index] = item
            return true
        }

        override fun deleteItem(itemId: Long): Boolean {
            deleteCalls++
            return items.removeAll { it.id == itemId }
        }

        override fun getAllLists(): List<ShoppingList> = emptyList()
        override fun createList(name: String): Long = 0
        override fun updateListName(listId: Long, name: String): Boolean = false
        override fun deleteList(listId: Long): Boolean = false

        companion object {
            const val LIST_ID = 1L
        }
    }

    @Test
    fun `load exibe nome, itens e total`() {
        val repository = FakeRepository().apply {
            addItem(ListItem(listId = FakeRepository.LIST_ID, name = "Arroz", quantity = 2, unitPriceCents = 500L))
        }
        val presenter = ListDetailPresenter(repository, view, FakeRepository.LIST_ID)

        presenter.load()

        assertEquals("Mercado", view.name)
        assertEquals(listOf("Arroz"), view.shownItems?.map { it.name })
        assertFalse(view.emptyShown)
        assertEquals(1000L, view.totalCents)
    }

    @Test
    fun `load exibe estado vazio quando a lista nao tem itens`() {
        val presenter = ListDetailPresenter(FakeRepository(), view, FakeRepository.LIST_ID)

        presenter.load()

        assertTrue(view.emptyShown)
        assertEquals(0L, view.totalCents)
    }

    @Test
    fun `load sinaliza lista inexistente`() {
        val presenter = ListDetailPresenter(FakeRepository(), view, listId = 999L)

        presenter.load()

        assertTrue(view.notFoundShown)
    }

    @Test
    fun `saveItem adiciona um novo item e recarrega a view`() {
        val repository = FakeRepository()
        val presenter = ListDetailPresenter(repository, view, FakeRepository.LIST_ID)

        val saved = presenter.saveItem(
            itemId = ListItem.UNSAVED_ID,
            rawName = "Café",
            rawQuantity = "3",
            rawPrice = "12,90",
            rawSupermarket = "Mercado X",
            favorite = true,
        )

        assertTrue(saved)
        assertEquals(1, repository.addCalls)
        val item = repository.items.single()
        assertEquals("Café", item.name)
        assertEquals(3, item.quantity)
        assertEquals(1290L, item.unitPriceCents)
        assertEquals("Mercado X", item.supermarket)
        assertTrue(item.favorite)

        assertEquals(listOf("Café"), view.shownItems?.map { it.name })
        assertEquals(3870L, view.totalCents)
    }

    @Test
    fun `saveItem usa quantidade 1 e preco 0 para campos vazios`() {
        val repository = FakeRepository()
        val presenter = ListDetailPresenter(repository, view, FakeRepository.LIST_ID)

        assertTrue(
            presenter.saveItem(ListItem.UNSAVED_ID, "Sal", "", "", "", favorite = false),
        )
        val item = repository.items.single()
        assertEquals(1, item.quantity)
        assertEquals(0L, item.unitPriceCents)
        assertNull(item.supermarket)
    }

    @Test
    fun `saveItem atualiza item existente e preserva o campo purchased`() {
        val repository = FakeRepository()
        val id = repository.addItem(
            ListItem(listId = FakeRepository.LIST_ID, name = "Leite", purchased = true),
        )
        val presenter = ListDetailPresenter(repository, view, FakeRepository.LIST_ID)
        presenter.load()

        val saved = presenter.saveItem(
            itemId = id,
            rawName = "Leite integral",
            rawQuantity = "2",
            rawPrice = "4.50",
            rawSupermarket = "",
            favorite = false,
        )

        assertTrue(saved)
        assertEquals(1, repository.updateCalls)
        val item = repository.items.single()
        assertEquals("Leite integral", item.name)
        assertEquals(2, item.quantity)
        assertEquals(450L, item.unitPriceCents)
        assertTrue("purchased deve ser preservado ao editar", item.purchased)
    }

    @Test
    fun `saveItem rejeita nome em branco sem tocar no repositorio`() {
        val repository = FakeRepository()
        val presenter = ListDetailPresenter(repository, view, FakeRepository.LIST_ID)

        assertFalse(presenter.saveItem(ListItem.UNSAVED_ID, "   ", "1", "0", "", favorite = false))
        assertEquals(0, repository.addCalls)
        assertTrue(view.invalidShown)
    }

    @Test
    fun `saveItem rejeita quantidade e preco invalidos`() {
        val repository = FakeRepository()
        val presenter = ListDetailPresenter(repository, view, FakeRepository.LIST_ID)

        assertFalse(presenter.saveItem(ListItem.UNSAVED_ID, "X", "0", "1", "", favorite = false))
        assertFalse(presenter.saveItem(ListItem.UNSAVED_ID, "X", "abc", "1", "", favorite = false))
        assertFalse(presenter.saveItem(ListItem.UNSAVED_ID, "X", "1", "-5", "", favorite = false))
        assertEquals(0, repository.addCalls)
    }

    @Test
    fun `deleteItem remove o item e recarrega a view`() {
        val repository = FakeRepository()
        val keep = repository.addItem(ListItem(listId = FakeRepository.LIST_ID, name = "Manter"))
        val remove = repository.addItem(ListItem(listId = FakeRepository.LIST_ID, name = "Remover"))
        val presenter = ListDetailPresenter(repository, view, FakeRepository.LIST_ID)

        assertTrue(presenter.deleteItem(remove))

        assertEquals(1, repository.deleteCalls)
        assertEquals(listOf(keep), repository.items.map { it.id })
        assertEquals(listOf("Manter"), view.shownItems?.map { it.name })
    }

    private var db: JdbcDatabase? = null

    @After
    fun tearDown() {
        db?.close()
    }

    @Test
    fun `fluxo completo adiciona editar e excluir item persistindo no repositorio`() {
        val database = JdbcDatabase.inMemoryWithSchema().also { db = it }
        val repository = SqliteShoppingListRepository(database)
        val listId = repository.createList("Compras")
        val presenter = ListDetailPresenter(repository, view, listId)

        assertTrue(presenter.saveItem(ListItem.UNSAVED_ID, "Arroz", "2", "5,00", "", favorite = false))
        assertTrue(presenter.saveItem(ListItem.UNSAVED_ID, "Feijão", "1", "8,50", "", favorite = true))
        assertEquals(1850L, view.totalCents)

        val arroz = repository.getListWithItems(listId)!!.items.first { it.name == "Arroz" }
        assertTrue(presenter.saveItem(arroz.id, "Arroz", "3", "5,00", "Mercado Y", favorite = false))
        assertEquals(2350L, view.totalCents)

        val feijao = repository.getListWithItems(listId)!!.items.first { it.name == "Feijão" }
        assertTrue(presenter.deleteItem(feijao.id))
        assertEquals(1500L, view.totalCents)

        val reloadView = RecordingView()
        ListDetailPresenter(repository, reloadView, listId).load()
        assertEquals(listOf("Arroz"), reloadView.shownItems?.map { it.name })
        assertEquals("Mercado Y", reloadView.shownItems?.single()?.supermarket)
        assertEquals(1500L, reloadView.totalCents)
    }
}

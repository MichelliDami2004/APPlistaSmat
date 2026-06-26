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
import org.junit.Assert.assertTrue
import org.junit.Test

class ListBrowserPresenterTest {

    private class RecordingView : ListBrowserView {
        var headerCount: Int? = null
        var headerTotal: Long? = null
        var shownLists: List<ShoppingListSummary>? = null
        var emptyShown = false

        override fun showHeader(listCount: Int, totalCents: Long) {
            headerCount = listCount
            headerTotal = totalCents
        }

        override fun showLists(lists: List<ShoppingListSummary>) {
            shownLists = lists
            emptyShown = false
        }

        override fun showEmptyState() {
            emptyShown = true
            shownLists = null
        }

        val shownNames: List<String>? get() = shownLists?.map { it.list.name }
    }

    private class FakeRepository : ShoppingListRepository {
        val lists = mutableListOf<ShoppingList>()
        var createCalls = 0
        private var nextId = 1L

        override fun getAllLists(): List<ShoppingList> = lists.toList()

        override fun createList(name: String): Long {
            createCalls++
            val id = nextId++
            lists.add(0, ShoppingList(id = id, name = name, createdAt = id, updatedAt = id))
            return id
        }

        override fun getListWithItems(listId: Long): ShoppingListWithItems? = null
        override fun updateListName(listId: Long, name: String): Boolean = false
        override fun deleteList(listId: Long): Boolean = lists.removeAll { it.id == listId }
        override fun addItem(item: ListItem): Long = 0
        override fun updateItem(item: ListItem): Boolean = false
        override fun deleteItem(itemId: Long): Boolean = false
    }

    private val view = RecordingView()

    @Test
    fun `load exibe as listas e o resumo no cabecalho`() {
        val repository = FakeRepository().apply {
            createList("Mercado")
            createList("Farmácia")
        }

        ListBrowserPresenter(repository, view).load()

        assertFalse(view.emptyShown)
        assertEquals(listOf("Farmácia", "Mercado"), view.shownNames)
        assertEquals(2, view.headerCount)
        assertEquals(0L, view.headerTotal)
    }

    @Test
    fun `load exibe o estado vazio quando nao ha listas`() {
        ListBrowserPresenter(FakeRepository(), view).load()

        assertTrue(view.emptyShown)
        assertEquals(0, view.headerCount)
    }

    @Test
    fun `createList chama o repositorio e atualiza a view`() {
        val repository = FakeRepository()
        val presenter = ListBrowserPresenter(repository, view)

        val created = presenter.createList("Compras do mês")

        assertTrue(created)
        assertEquals(1, repository.createCalls)
        assertEquals(listOf("Compras do mês"), view.shownNames)
        assertFalse(view.emptyShown)
    }

    @Test
    fun `createList rejeita nome em branco sem chamar o repositorio`() {
        val repository = FakeRepository()
        val presenter = ListBrowserPresenter(repository, view)

        assertFalse(presenter.createList("   "))
        assertEquals(0, repository.createCalls)
    }

    @Test
    fun `deleteList remove a lista e atualiza a view`() {
        val repository = FakeRepository().apply {
            createList("Mercado")
            createList("Farmácia")
        }
        val alvo = repository.lists.first { it.name == "Mercado" }.id

        val removed = ListBrowserPresenter(repository, view).deleteList(alvo)

        assertTrue(removed)
        assertEquals(listOf("Farmácia"), view.shownNames)
    }

    @Test
    fun `deleteList da ultima lista cai no estado vazio`() {
        val repository = FakeRepository().apply { createList("Única") }
        val alvo = repository.lists.single().id

        ListBrowserPresenter(repository, view).deleteList(alvo)

        assertTrue(view.emptyShown)
    }

    private var db: JdbcDatabase? = null

    @After
    fun tearDown() {
        db?.close()
    }

    @Test
    fun `fluxo completo cria a lista e persiste atraves do repositorio`() {
        val database = JdbcDatabase.inMemoryWithSchema().also { db = it }
        val repository = SqliteShoppingListRepository(database)
        val presenter = ListBrowserPresenter(repository, view)

        presenter.createList("Lista persistida")

        assertEquals(listOf("Lista persistida"), view.shownNames)

        val reloadView = RecordingView()
        ListBrowserPresenter(repository, reloadView).load()
        assertEquals(listOf("Lista persistida"), reloadView.shownNames)
        assertFalse(reloadView.emptyShown)
    }
}

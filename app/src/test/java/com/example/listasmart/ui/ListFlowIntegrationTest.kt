package com.example.listasmart.ui

import com.example.listasmart.data.JdbcDatabase
import com.example.listasmart.data.SqliteShoppingListRepository
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ShoppingList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ListFlowIntegrationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private class BrowserView : ListBrowserView {
        var lists: List<ShoppingListSummary> = emptyList()
        var emptyShown = false

        override fun showHeader(listCount: Int, totalCents: Long) = Unit

        override fun showLists(lists: List<ShoppingListSummary>) {
            this.lists = lists
            emptyShown = false
        }

        override fun showEmptyState() {
            lists = emptyList()
            emptyShown = true
        }

        val names: List<String> get() = lists.map { it.list.name }
    }

    private class DetailView : ListDetailView {
        var name: String? = null
        var items: List<ListItem> = emptyList()
        var emptyShown = false
        var totalCents: Long = -1
        var notFound = false
        var invalid = false

        override fun showListName(name: String) { this.name = name }
        override fun showItems(items: List<ListItem>) { this.items = items; emptyShown = false }
        override fun showEmptyItems() { items = emptyList(); emptyShown = true }
        override fun showTotal(totalCents: Long) { this.totalCents = totalCents }
        override fun showItemCount(totalItems: Int) = Unit
        override fun showListNotFound() { notFound = true }
        override fun showInvalidItem() { invalid = true }
    }

    private fun dbPath(): String = File(tempFolder.root, "lista_smart_flow.db").absolutePath

    @Test
    fun `criar lista, adicionar itens e refletir o total da UI ate a persistencia`() {
        val path = dbPath()
        val listId: Long

        JdbcDatabase.onFile(path, createSchema = true).let { db ->
            val repository = SqliteShoppingListRepository(db)

            val browserView = BrowserView()
            val browser = ListBrowserPresenter(repository, browserView)
            browser.load()
            assertTrue("inicia sem listas", browserView.emptyShown)

            assertTrue(browser.createList("Mercado"))
            assertEquals(listOf("Mercado"), browserView.names)
            listId = browserView.lists.single().list.id

            val detailView = DetailView()
            val detail = ListDetailPresenter(repository, detailView, listId)
            detail.load()
            assertEquals("Mercado", detailView.name)
            assertTrue(detailView.emptyShown)
            assertEquals(0L, detailView.totalCents)

            assertTrue(detail.saveItem(ListItem.UNSAVED_ID, "Arroz", "2", "5,00", "", favorite = false))
            assertEquals(1000L, detailView.totalCents)
            assertTrue(detail.saveItem(ListItem.UNSAVED_ID, "Feijão", "1", "8,50", "Mercado X", favorite = true))
            assertEquals(1850L, detailView.totalCents)
            assertEquals(listOf("Arroz", "Feijão"), detailView.items.map { it.name })

            val arroz = detailView.items.first { it.name == "Arroz" }
            assertTrue(detail.saveItem(arroz.id, "Arroz", "3", "5,00", "", favorite = false))
            assertEquals(2350L, detailView.totalCents)

            val feijao = detailView.items.first { it.name == "Feijão" }
            assertTrue(detail.deleteItem(feijao.id))
            assertEquals(1500L, detailView.totalCents)
            assertEquals(listOf("Arroz"), detailView.items.map { it.name })

            db.close()
        }

        JdbcDatabase.onFile(path, createSchema = false).let { db ->
            val repository = SqliteShoppingListRepository(db)

            val browserView = BrowserView()
            ListBrowserPresenter(repository, browserView).load()
            assertFalse(browserView.emptyShown)
            assertEquals(listOf("Mercado"), browserView.names)

            val detailView = DetailView()
            ListDetailPresenter(repository, detailView, listId).load()
            assertEquals("Mercado", detailView.name)
            assertEquals(listOf("Arroz"), detailView.items.map { it.name })
            assertEquals(3, detailView.items.single().quantity)
            assertEquals(1500L, detailView.totalCents)

            db.close()
        }
    }
}

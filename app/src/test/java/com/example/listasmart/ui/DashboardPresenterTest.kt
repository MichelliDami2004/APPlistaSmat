package com.example.listasmart.ui

import com.example.listasmart.data.DashboardListInput
import com.example.listasmart.data.DashboardSource
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.DashboardData
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ShoppingList
import com.example.listasmart.model.ShoppingListWithItems
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardPresenterTest {

    private class FakeLists(
        private val lists: List<ShoppingList>,
        private val detailsById: Map<Long, ShoppingListWithItems>,
    ) : ShoppingListRepository {
        override fun getAllLists(): List<ShoppingList> = lists
        override fun getListWithItems(listId: Long): ShoppingListWithItems? = detailsById[listId]
        override fun createList(name: String): Long = 0L
        override fun updateListName(listId: Long, name: String): Boolean = false
        override fun deleteList(listId: Long): Boolean = false
        override fun addItem(item: ListItem): Long = 0L
        override fun updateItem(item: ListItem): Boolean = false
        override fun deleteItem(itemId: Long): Boolean = false
    }

    private class FakeSource(private val data: DashboardData) : DashboardSource {
        var receivedInputs: List<DashboardListInput>? = null
        override suspend fun load(lists: List<DashboardListInput>): DashboardData {
            receivedInputs = lists
            return data
        }
    }

    private class RecordingView : DashboardView {
        var loading = false
        var data: DashboardData? = null
        var error = false
        override fun showLoading() { loading = true }
        override fun showData(data: DashboardData) { this.data = data }
        override fun showError() { error = true }
    }

    private val emptyData = DashboardData(1, 2500L, 2500L, 300L, 1, emptyList(), emptyList(), emptyList())

    @Test
    fun `monta inputs das listas locais e repassa ao source`() = runTest {
        val list = ShoppingList(id = 1L, name = "Mês")
        val detail = ShoppingListWithItems(
            shoppingList = list,
            items = listOf(
                ListItem(id = 1L, listId = 1L, name = "Arroz", quantity = 2, unitPriceCents = 1000L),
                ListItem(id = 2L, listId = 1L, name = "Feijão", quantity = 1, unitPriceCents = 500L),
            ),
        )
        val source = FakeSource(emptyData)
        val view = RecordingView()

        DashboardPresenter(FakeLists(listOf(list), mapOf(1L to detail)), source, view, this).load()
        advanceUntilIdle()

        assertTrue(view.loading)
        assertEquals(emptyData, view.data)
        val inputs = source.receivedInputs!!
        assertEquals(1, inputs.size)
        assertEquals("Mês", inputs[0].name)
        assertEquals(2500L, inputs[0].localTotalCents)
        assertEquals(listOf("Arroz", "Feijão"), inputs[0].demands.map { it.productName })
        assertEquals(2, inputs[0].demands[0].quantity)
    }

    @Test
    fun `erro do source mostra erro`() = runTest {
        val source = object : DashboardSource {
            override suspend fun load(lists: List<DashboardListInput>): DashboardData =
                throw RuntimeException("boom")
        }
        val view = RecordingView()

        DashboardPresenter(FakeLists(emptyList(), emptyMap()), source, view, this).load()
        advanceUntilIdle()

        assertTrue(view.error)
        assertNull(view.data)
    }
}

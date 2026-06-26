package com.example.listasmart.ui

import com.example.listasmart.data.ComparisonSource
import com.example.listasmart.data.ListComparisonData
import com.example.listasmart.data.MarketBreakdown
import com.example.listasmart.data.ProductCheapest
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ProductDemand
import com.example.listasmart.model.ShoppingList
import com.example.listasmart.model.ShoppingListWithItems
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ComparisonPresenterTest {

    private class RecordingView : ComparisonView {
        var name: String? = null
        var markets: List<MarketBreakdown>? = null
        var cheapestName: String? = null
        var savings: Long? = null
        var splitEntries: List<BestSplitEntry>? = null
        var splitTotal: Long? = null
        var splitSavings: Long? = null
        var uncovered: Int? = null
        var noPrices = false
        var emptyList = false
        var notFound = false
        var errorShown = false

        override fun showListName(name: String) { this.name = name }
        override fun showComparison(
            markets: List<MarketBreakdown>,
            cheapestMarketName: String?,
            savingsCents: Long,
        ) {
            this.markets = markets
            cheapestName = cheapestMarketName
            savings = savingsCents
        }
        override fun showBestSplit(
            entries: List<BestSplitEntry>,
            totalCents: Long,
            savingsVsSingleCents: Long,
            uncoveredProducts: Int,
        ) {
            splitEntries = entries
            splitTotal = totalCents
            splitSavings = savingsVsSingleCents
            uncovered = uncoveredProducts
        }
        override fun showNoPrices() { noPrices = true }
        override fun showEmptyList() { emptyList = true }
        override fun showListNotFound() { notFound = true }
        override fun showError() { errorShown = true }
    }

    private class FakeListRepository(
        private val detail: ShoppingListWithItems?,
    ) : ShoppingListRepository {
        override fun getAllLists(): List<ShoppingList> = emptyList()
        override fun getListWithItems(listId: Long): ShoppingListWithItems? = detail
        override fun createList(name: String): Long = 0L
        override fun updateListName(listId: Long, name: String): Boolean = false
        override fun deleteList(listId: Long): Boolean = false
        override fun addItem(item: ListItem): Long = 0L
        override fun updateItem(item: ListItem): Boolean = true
        override fun deleteItem(itemId: Long): Boolean = false
    }

    private class FakeComparisonSource(
        private val data: ListComparisonData? = null,
    ) : ComparisonSource {
        override suspend fun compareList(demands: List<ProductDemand>): ListComparisonData =
            data ?: throw RuntimeException("falha simulada de rede")
    }

    private val view = RecordingView()

    private fun detailWith(vararg items: ListItem) = ShoppingListWithItems(
        shoppingList = ShoppingList(1, "Compras da Semana", 0, 0),
        items = items.toList(),
        totalEstimatedCents = 0L,
    )

    private fun item(name: String, quantity: Int = 1) =
        ListItem(id = 1, listId = 1, name = name, quantity = quantity)

    private fun market(name: String, totalCents: Long) =
        MarketBreakdown(name, totalCents, coveredProducts = 2, totalProducts = 2, lines = emptyList())

    private fun presenter(
        scope: CoroutineScope,
        listRepo: FakeListRepository,
        source: FakeComparisonSource,
    ) = ComparisonPresenter(listRepo, source, view, listId = 1, scope = scope)

    @Test
    fun `mercado unico repassa ranking, melhor mercado e economia`() = runTest {
        val data = ListComparisonData(
            markets = listOf(market("Giassi", 11240L), market("Fort", 12950L)),
            savingsCents = 1710L,
            perProductCheapest = emptyList(),
            requestedProductCount = 2,
        )
        presenter(this, FakeListRepository(detailWith(item("Arroz"), item("Café"))), FakeComparisonSource(data)).load()
        advanceUntilIdle()

        assertEquals(2, view.markets?.size)
        assertEquals("Giassi", view.cheapestName)
        assertEquals(1710L, view.savings)
    }

    @Test
    fun `economia maxima escolhe o mercado mais barato por produto`() = runTest {
        val data = ListComparisonData(
            markets = listOf(market("Giassi", 2789L)),
            savingsCents = 0L,
            perProductCheapest = listOf(
                ProductCheapest("Arroz", 1, "Giassi", 1890L),
                ProductCheapest("Café", 1, "Bistek", 799L),
            ),
            requestedProductCount = 2,
        )
        presenter(this, FakeListRepository(detailWith(item("Arroz"), item("Café"))), FakeComparisonSource(data)).load()
        advanceUntilIdle()

        val entries = view.splitEntries.orEmpty()
        assertEquals(2, entries.size)
        assertEquals("Bistek", entries.first { it.productName == "Café" }.marketName)
        assertEquals(1890L + 799L, view.splitTotal)
        assertEquals(2789L - 2689L, view.splitSavings)
        assertEquals(0, view.uncovered)
    }

    @Test
    fun `economia maxima multiplica pela quantidade e conta produtos sem preco`() = runTest {
        val data = ListComparisonData(
            markets = listOf(market("Giassi", 3780L)),
            savingsCents = 0L,
            perProductCheapest = listOf(ProductCheapest("Arroz", 2, "Giassi", 1890L)),
            requestedProductCount = 2,
        )
        presenter(this, FakeListRepository(detailWith(item("Arroz", 2), item("Sabão"))), FakeComparisonSource(data)).load()
        advanceUntilIdle()

        assertEquals(3780L, view.splitTotal)
        assertEquals(1, view.uncovered)
    }

    @Test
    fun `lista vazia mostra estado vazio`() = runTest {
        presenter(this, FakeListRepository(detailWith()), FakeComparisonSource(null)).load()
        advanceUntilIdle()

        assertTrue(view.emptyList)
        assertNull(view.markets)
    }

    @Test
    fun `sem precos mostra o aviso correspondente`() = runTest {
        val data = ListComparisonData(emptyList(), 0L, emptyList(), 1)
        presenter(this, FakeListRepository(detailWith(item("Arroz"))), FakeComparisonSource(data)).load()
        advanceUntilIdle()

        assertTrue(view.noPrices)
        assertNull(view.markets)
    }

    @Test
    fun `lista inexistente encerra a tela`() = runTest {
        presenter(this, FakeListRepository(detail = null), FakeComparisonSource(null)).load()
        advanceUntilIdle()

        assertTrue(view.notFound)
    }

    @Test
    fun `falha de rede mostra erro`() = runTest {
        presenter(this, FakeListRepository(detailWith(item("Arroz"))), FakeComparisonSource(null)).load()
        advanceUntilIdle()

        assertTrue(view.errorShown)
    }
}

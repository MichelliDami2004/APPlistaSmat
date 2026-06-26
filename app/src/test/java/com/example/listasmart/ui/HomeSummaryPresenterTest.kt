package com.example.listasmart.ui

import com.example.listasmart.data.ColaboracaoResumo
import com.example.listasmart.data.ColaboracaoSource
import com.example.listasmart.data.Contribuicao
import com.example.listasmart.data.DashboardListInput
import com.example.listasmart.data.DashboardSource
import com.example.listasmart.data.RankingItem
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.DashboardData
import com.example.listasmart.model.ListItem
import com.example.listasmart.model.ListSaving
import com.example.listasmart.model.MarketRank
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
class HomeSummaryPresenterTest {

    private val now = 1_700_000_000_000L

    private class FakeLists(private val list: ShoppingList) : ShoppingListRepository {
        override fun getAllLists(): List<ShoppingList> = listOf(list)
        override fun getListWithItems(listId: Long): ShoppingListWithItems =
            ShoppingListWithItems(
                shoppingList = list,
                items = listOf(ListItem(1L, list.id, "Arroz", 1, 1000L)),
            )
        override fun createList(name: String): Long = 0L
        override fun updateListName(listId: Long, name: String): Boolean = false
        override fun deleteList(listId: Long): Boolean = false
        override fun addItem(item: ListItem): Long = 0L
        override fun updateItem(item: ListItem): Boolean = false
        override fun deleteItem(itemId: Long): Boolean = false
    }

    private class FakeDashboard(private val data: DashboardData) : DashboardSource {
        override suspend fun load(lists: List<DashboardListInput>): DashboardData = data
    }

    private class FakeColaboracao(
        private val resumo: ColaboracaoResumo?,
        private val ranking: List<RankingItem>,
    ) : ColaboracaoSource {
        override suspend fun resumo(userId: String): ColaboracaoResumo? = resumo
        override suspend fun contribuicoes(userId: String): List<Contribuicao> = emptyList()
        override suspend fun ranking(): List<RankingItem> = ranking
    }

    private class RecordingView : HomeSummaryView {
        var loading = false
        var summary: HomeSummary? = null
        var error = false
        override fun showSummaryLoading() { loading = true }
        override fun showSummary(summary: HomeSummary) { this.summary = summary }
        override fun showSummaryError() { error = true }
    }

    @Test
    fun `agrega economia, mercado, contribuicoes e ranking`() = runTest {
        val lists = FakeLists(ShoppingList(id = 1L, name = "Mês", createdAt = now))
        val data = DashboardData(
            listCount = 1,
            totalEstimatedCents = 10000L,
            averagePerListCents = 10000L,
            totalSavingsCents = 31280L,
            comparedListCount = 1,
            listSavings = listOf(
                ListSaving("Mês", "Fort Atacadista", 9000L, 4350L, createdAtMillis = now),
                ListSaving("Antiga", "Giassi", 5000L, 1000L, createdAtMillis = 0L),
            ),
            cheapestMarkets = listOf(MarketRank("Fort Atacadista", 3), MarketRank("Giassi", 1)),
            priceTrends = emptyList(),
        )
        val colaboracao = FakeColaboracao(
            resumo = ColaboracaoResumo(points = 1270, prices = 127, products = 2, level = "Ouro"),
            ranking = listOf(
                RankingItem(13, "Outro", 1300),
                RankingItem(14, "Michelli", 1270),
                RankingItem(15, "Mais um", 1200),
            ),
        )
        val view = RecordingView()

        HomeSummaryPresenter(lists, FakeDashboard(data), colaboracao, view, this, clock = { now })
            .load(userId = "u1", userName = "Michelli")
        advanceUntilIdle()

        assertTrue(view.loading)
        val summary = view.summary!!
        assertEquals(4350L, summary.savedThisMonthCents)
        assertEquals(31280L, summary.savedThisYearCents)
        assertEquals("Fort Atacadista", summary.topMarketName)
        assertEquals(127, summary.contributedPrices)
        assertEquals(14, summary.rankingPosition)
        assertEquals(3, summary.rankingTotal)
    }

    @Test
    fun `usuario fora do ranking fica com posicao nula`() = runTest {
        val lists = FakeLists(ShoppingList(id = 1L, name = "Mês", createdAt = now))
        val data = DashboardData(0, 0L, 0L, 0L, 0, emptyList(), emptyList(), emptyList())
        val colaboracao = FakeColaboracao(
            resumo = ColaboracaoResumo(0, 0, 0, "Bronze"),
            ranking = listOf(RankingItem(1, "Outra Pessoa", 500)),
        )
        val view = RecordingView()

        HomeSummaryPresenter(lists, FakeDashboard(data), colaboracao, view, this, clock = { now })
            .load(userId = "u1", userName = "Michelli")
        advanceUntilIdle()

        assertNull(view.summary!!.rankingPosition)
        assertEquals(1, view.summary!!.rankingTotal)
    }
}

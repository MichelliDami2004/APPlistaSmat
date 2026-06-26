package com.example.listasmart.ui

import com.example.listasmart.data.ColaboracaoSource
import com.example.listasmart.data.DashboardListInput
import com.example.listasmart.data.DashboardSource
import com.example.listasmart.data.ShoppingListRepository
import com.example.listasmart.model.ProductDemand
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeSummary(
    val savedThisMonthCents: Long,
    val savedThisYearCents: Long,
    val topMarketName: String?,
    val contributedPrices: Int,
    val rankingPosition: Int?,
    val rankingTotal: Int,
)

interface HomeSummaryView {
    fun showSummaryLoading()
    fun showSummary(summary: HomeSummary)
    fun showSummaryError()
}

class HomeSummaryPresenter(
    private val lists: ShoppingListRepository,
    private val dashboard: DashboardSource,
    private val colaboracao: ColaboracaoSource,
    private val view: HomeSummaryView,
    private val scope: CoroutineScope,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {

    fun load(userId: String?, userName: String?) {
        view.showSummaryLoading()
        scope.launch {
            try {
                val inputs = lists.getAllLists().map { list ->
                    val detail = lists.getListWithItems(list.id)
                    DashboardListInput(
                        name = list.name,
                        demands = detail?.items.orEmpty().map { ProductDemand(it.name, it.quantity) },
                        localTotalCents = detail?.totalEstimatedCents ?: 0L,
                        createdAtMillis = if (list.createdAt > 0L) list.createdAt else list.updatedAt,
                    )
                }
                val data = dashboard.load(inputs)

                val resumo = userId?.let { colaboracao.resumo(it) }
                val ranking = colaboracao.ranking()
                val mine = userName?.trim()?.lowercase()?.let { target ->
                    ranking.firstOrNull { it.name.trim().lowercase() == target }
                }

                view.showSummary(
                    HomeSummary(
                        savedThisMonthCents = data.listSavings
                            .filter { inCurrentMonth(it.createdAtMillis) }
                            .sumOf { it.savingsCents },
                        savedThisYearCents = data.totalSavingsCents,
                        topMarketName = data.cheapestMarkets.firstOrNull()?.marketName,
                        contributedPrices = resumo?.prices ?: 0,
                        rankingPosition = mine?.position,
                        rankingTotal = ranking.size,
                    ),
                )
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                view.showSummaryError()
            }
        }
    }

    private fun inCurrentMonth(millis: Long): Boolean {
        if (millis <= 0L) return false
        val now = Calendar.getInstance().apply { timeInMillis = clock() }
        val then = Calendar.getInstance().apply { timeInMillis = millis }
        return now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            now.get(Calendar.MONTH) == then.get(Calendar.MONTH)
    }
}

package com.example.listasmart.data

import com.example.listasmart.model.DashboardData
import com.example.listasmart.model.ListSaving
import com.example.listasmart.model.MarketRank
import com.example.listasmart.model.PriceTrend
import com.example.listasmart.model.ProductDemand
import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.CatalogApi
import com.example.listasmart.network.dto.PrecoDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.math.roundToLong

data class DashboardListInput(
    val name: String,
    val demands: List<ProductDemand>,
    val localTotalCents: Long,
    val createdAtMillis: Long = 0L,
)

interface DashboardSource {
    suspend fun load(lists: List<DashboardListInput>): DashboardData
}

class ApiDashboardRepository(
    private val comparison: ComparisonSource = ApiComparisonRepository(),
    private val api: CatalogApi = ApiClient.catalog,
) : DashboardSource {

    override suspend fun load(lists: List<DashboardListInput>): DashboardData = coroutineScope {
        val listCount = lists.size
        val totalEstimated = lists.sumOf { it.localTotalCents }
        val average = if (listCount > 0) totalEstimated / listCount else 0L

        val savingsDeferred = lists
            .filter { it.demands.isNotEmpty() }
            .map { input ->
                async {
                    val data = runCatching { comparison.compareList(input.demands) }.getOrNull()
                    val best = data?.markets?.firstOrNull()
                    ListSaving(
                        listName = input.name,
                        cheapestMarketName = best?.marketName,
                        cheapestTotalCents = best?.totalCents ?: 0L,
                        savingsCents = data?.savingsCents ?: 0L,
                        createdAtMillis = input.createdAtMillis,
                    )
                }
            }
        val trendsDeferred = async { priceTrends(lists) }

        val savings = savingsDeferred.map { it.await() }

        val cheapestCount = LinkedHashMap<String, Int>()
        for (saving in savings) {
            val market = saving.cheapestMarketName ?: continue
            cheapestCount[market] = (cheapestCount[market] ?: 0) + 1
        }
        val ranks = cheapestCount.entries
            .map { MarketRank(it.key, it.value) }
            .sortedByDescending { it.timesCheapest }

        DashboardData(
            listCount = listCount,
            totalEstimatedCents = totalEstimated,
            averagePerListCents = average,
            totalSavingsCents = savings.sumOf { it.savingsCents },
            comparedListCount = savings.count { it.cheapestMarketName != null },
            listSavings = savings,
            cheapestMarkets = ranks,
            priceTrends = trendsDeferred.await(),
        )
    }

    private suspend fun priceTrends(lists: List<DashboardListInput>): List<PriceTrend> = coroutineScope {
        val names = lists
            .flatMap { it.demands }
            .map { it.productName.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
        if (names.isEmpty()) return@coroutineScope emptyList()

        val catalog = runCatching { api.buscarProdutos(null) }.getOrNull().orEmpty()
            .associateBy { it.nome.trim().lowercase() }

        val candidates = names.mapNotNull { catalog[it.lowercase()] }
        val deferred = candidates.map { produto ->
            async {
                val historico = runCatching { api.precosDoProduto(produto.id) }.getOrNull().orEmpty()
                trendFor(produto.nome, historico)
            }
        }
        deferred.mapNotNull { it.await() }.take(MAX_TRENDS)
    }

    private fun trendFor(productName: String, historico: List<PrecoDto>): PriceTrend? {
        val byMarket = historico
            .groupBy { it.mercadoId }
            .filter { it.value.size >= 2 }
            .values
            .map { regs -> regs.sortedBy { it.dataCadastro } }
        val chosen = byMarket.minByOrNull { it.last().preco } ?: return null
        val current = chosen.last().preco.toCents()
        val previous = chosen[chosen.size - 2].preco.toCents()
        if (current == previous) return null
        return PriceTrend(
            productName = productName,
            marketName = chosen.last().mercado,
            currentCents = current,
            previousCents = previous,
            points = chosen.map { it.preco.toCents() },
        )
    }

    private fun Double.toCents(): Long = (this * 100).roundToLong()

    private companion object {
        const val MAX_TRENDS = 8
    }
}

package com.example.listasmart.data

import com.example.listasmart.model.ProductDemand
import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.CatalogApi
import com.example.listasmart.network.dto.CompararListaRequest
import com.example.listasmart.network.dto.ItemComparacaoDto
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.math.roundToLong

data class ProductCheapest(
    val productName: String,
    val quantity: Int,
    val marketName: String,
    val unitPriceCents: Long,
)

data class MarketProductLine(
    val productName: String,
    val quantity: Int,
    val unitPriceCents: Long?,
    val lineTotalCents: Long?,
    val cheapestHere: Boolean,
)

data class MarketBreakdown(
    val marketName: String,
    val totalCents: Long,
    val coveredProducts: Int,
    val totalProducts: Int,
    val lines: List<MarketProductLine>,
) {
    val isComplete: Boolean get() = coveredProducts == totalProducts
}

data class ListComparisonData(
    val markets: List<MarketBreakdown>,
    val savingsCents: Long,
    val perProductCheapest: List<ProductCheapest>,
    val requestedProductCount: Int,
) {
    val cheapestMarketName: String? get() = markets.firstOrNull()?.marketName
}

interface ComparisonSource {
    suspend fun compareList(demands: List<ProductDemand>): ListComparisonData
}

class ApiComparisonRepository(
    private val api: CatalogApi = ApiClient.catalog,
) : ComparisonSource {

    private data class Matched(val id: String, val name: String, val quantity: Int)

    override suspend fun compareList(demands: List<ProductDemand>): ListComparisonData {
        val grouped = demands
            .filter { it.productName.isNotBlank() }
            .groupBy { normalize(it.productName) }
        val requestedProductCount = grouped.size

        val catalogByName = api.buscarProdutos(null).associateBy { normalize(it.nome) }
        val matched = grouped.mapNotNull { (norm, items) ->
            val produto = catalogByName[norm] ?: return@mapNotNull null
            Matched(produto.id, produto.nome, items.sumOf { it.quantity })
        }

        if (matched.isEmpty()) {
            return ListComparisonData(emptyList(), 0L, emptyList(), requestedProductCount)
        }

        val response = api.compararLista(
            CompararListaRequest(matched.map { ItemComparacaoDto(it.id, it.quantity) }),
        )

        val priceMatrix: Map<String, Map<String, Long>> = coroutineScope {
            matched.map { m ->
                async { m.name to api.compararProduto(m.id).associate { it.mercado to it.preco.toCents() } }
            }.awaitAll().toMap()
        }
        val cheapestMarketByProduct: Map<String, Pair<String, Long>?> = matched.associate { m ->
            m.name to priceMatrix[m.name]?.minByOrNull { it.value }?.toPair()
        }

        val markets = response.mercadoUnico.map { mt ->
            MarketBreakdown(
                marketName = mt.mercado,
                totalCents = mt.total.toCents(),
                coveredProducts = mt.produtosCobertos,
                totalProducts = mt.totalProdutos,
                lines = matched.map { m ->
                    val unit = priceMatrix[m.name]?.get(mt.mercado)
                    MarketProductLine(
                        productName = m.name,
                        quantity = m.quantity,
                        unitPriceCents = unit,
                        lineTotalCents = unit?.let { it * m.quantity },
                        cheapestHere = cheapestMarketByProduct[m.name]?.first == mt.mercado,
                    )
                },
            )
        }

        val savings = if (markets.isEmpty()) 0L
        else markets.maxOf { it.totalCents } - markets.first().totalCents

        val perProductCheapest = matched.mapNotNull { m ->
            val cheapest = cheapestMarketByProduct[m.name] ?: return@mapNotNull null
            ProductCheapest(m.name, m.quantity, cheapest.first, cheapest.second)
        }

        return ListComparisonData(markets, savings, perProductCheapest, requestedProductCount)
    }

    private fun normalize(value: String): String = value.trim().lowercase()

    private fun Double.toCents(): Long = (this * 100).roundToLong()
}

package com.example.listasmart.data

import com.example.listasmart.network.ApiClient
import com.example.listasmart.network.CatalogApi
import com.example.listasmart.network.dto.ContribuirPrecoRequest
import retrofit2.HttpException

data class CatalogOption(
    val id: String,
    val name: String,
    val brand: String? = null,
    val imageUrl: String? = null,
)

data class MarketPriceRef(val marketId: String, val priceCents: Long)

data class ContributionOptions(
    val products: List<CatalogOption>,
    val markets: List<CatalogOption>,
)

sealed interface ContributeResult {
    data object Success : ContributeResult
    data object NotLoggedIn : ContributeResult
    data object ProductOrMarketMissing : ContributeResult
    data object NetworkError : ContributeResult
}

interface PriceContributionSource {
    suspend fun loadOptions(): ContributionOptions

    suspend fun latestPrices(productId: String): List<MarketPriceRef>

    suspend fun contribute(
        productId: String,
        marketId: String,
        priceCents: Long,
        userId: String?,
    ): ContributeResult
}

class ApiPriceContributionRepository(
    private val api: CatalogApi = ApiClient.catalog,
) : PriceContributionSource {

    override suspend fun loadOptions(): ContributionOptions =
        ContributionOptions(
            products = api.buscarProdutos(null).map { CatalogOption(it.id, it.nome, it.marca, it.urlImagem) },
            markets = api.mercados().map { CatalogOption(it.id, it.nome) },
        )

    override suspend fun latestPrices(productId: String): List<MarketPriceRef> =
        api.precosDoProduto(productId)
            .groupBy { it.mercadoId }
            .map { (mercadoId, grupo) ->
                val recente = grupo.maxBy { it.dataCadastro }
                MarketPriceRef(mercadoId, Math.round(recente.preco * 100))
            }

    override suspend fun contribute(
        productId: String,
        marketId: String,
        priceCents: Long,
        userId: String?,
    ): ContributeResult {
        if (userId.isNullOrBlank()) return ContributeResult.NotLoggedIn
        return try {
            api.contribuirPreco(
                usuarioId = userId,
                req = ContribuirPrecoRequest(productId, marketId, priceCents / 100.0),
            )
            ContributeResult.Success
        } catch (e: HttpException) {
            when (e.code()) {
                401 -> ContributeResult.NotLoggedIn
                404 -> ContributeResult.ProductOrMarketMissing
                else -> ContributeResult.NetworkError
            }
        } catch (e: Exception) {
            ContributeResult.NetworkError
        }
    }
}
